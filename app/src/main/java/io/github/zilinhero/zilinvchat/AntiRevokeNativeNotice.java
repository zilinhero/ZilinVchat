package io.github.zilinhero.zilinvchat;

import static io.github.zilinhero.zilinvchat.RuntimeProbe.Event.*;

import android.content.Context;
import android.content.ContentValues;
import android.content.pm.ApplicationInfo;
import android.database.Cursor;
import android.util.Log;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.LinkedHashSet;
import java.util.IdentityHashMap;
import java.util.Collection;
import java.util.Map;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Host-native type=10000 system notice for a blocked incoming recall.
 * Classify the ORIGINAL database row before running the handler: own recalls are
 * delegated to WeChat, remote recalls are blocked, unknown recalls pass through.
 * Read-only SQL; only verified incoming events permit the native notice insert.
 */
final class AntiRevokeNativeNotice {
    interface Installer { void install(Method method) throws Throwable; }
    private static final String TAG="ZilinVchat";
    static final String INSERT_ANCHOR="MsgInfo processAddMsg insert db error";
    private static final Pattern MSG_ID=Pattern.compile("(?i)<\\s*newmsgid\\s*>\\s*(\\d{6,20})\\s*</\\s*newmsgid\\s*>");
    private static final Pattern MSG_ID_KV=Pattern.compile("(?i)(?:^|[\\s\\{,])['\"]?newmsgid['\"]?\\s*[:=]\\s*['\"]?(\\d{6,20})");
    // Revoke notifications may be delivered after WeChat has rewritten the
    // original record, including isSend=0. The host's "replacemsg" is therefore
    // a stronger indication of a *local* recall than the rewritten DB flag.
    private static final Pattern REPLACE_MSG=Pattern.compile(
        "(?is)<\\s*replacemsg(?:\\s+[^>]*)?\\s*>(.*?)</\\s*replacemsg\\s*>");
    private static final Pattern SELF_RECALL_ZH=Pattern.compile(
        "^(?:你|我)(?:已)?撤回(?:了|的|本次|消息|一条|一則|一则|\\s|$)");
    private static final Pattern SELF_RECALL_EN=Pattern.compile(
        "(?i)^(?:you|i)\\s+(?:recalled|unsent|removed)\\b");
    private static final AtomicBoolean STARTED=new AtomicBoolean();
    private static final AtomicBoolean DB_READY_LOGGED=new AtomicBoolean();
    private static volatile Method nativeInsert;
    private static volatile WeakReference<Object> storage=new WeakReference<>(null);
    private static volatile WeakReference<Object> wcdb=new WeakReference<>(null);
    private static volatile Class<?> msgClass;
    private static final LinkedHashSet<Long> seen=new LinkedHashSet<>();
    private static final LinkedHashSet<Long> committed=new LinkedHashSet<>();
    private static final int CACHE_MAX=256;

    private AntiRevokeNativeNotice(){}

    static void maybeStart(Context context,ClassLoader loader,Installer installer){
        maybeStart(context,loader,null,installer);
    }
    static void maybeStart(Context context,ClassLoader loader,AntiRevokeCompatibility mapping,Installer installer){
        if(context==null||loader==null||installer==null)return;
        if(!"com.tencent.mm".equals(context.getPackageName()))return;
        if(!STARTED.compareAndSet(false,true))return;
        Thread bg=new Thread(()->{
            try {
                ApplicationInfo app=context.getApplicationInfo();
                String[] split=app.splitSourceDirs;
                String[] apks=new String[1+(split==null?0:split.length)];
                apks[0]=app.sourceDir;
                if(split!=null)System.arraycopy(split,0,apks,1,split.length);
                List<AntiRevokeDexFinder.Target> targets=AntiRevokeDexFinder.scanPaths(apks,INSERT_ANCHOR);
                if(targets.size()!=1){
                    Log.w(TAG,"ANTI_REVOKE_NOTICE_NATIVE status=unavailable reason="+
                        (targets.isEmpty()?"insert_anchor_missing":"insert_anchor_ambiguous")+" count="+targets.size());
                    return;
                }
                AntiRevokeDexFinder.Target t=targets.get(0);
                Class<?> owner=Class.forName(t.className,false,loader);
                if(mapping!=null&&!mapping.matchesInsert(t)){
                    Log.w(TAG,"ANTI_REVOKE_NOTICE_NATIVE status=unavailable reason=unvalidated_target");return;
                }
                Class<?> message=Class.forName(mapping==null?"com.tencent.mm.storage.e9":mapping.message,false,loader);
                Method match=null;
                for(Method m:owner.getDeclaredMethods()){
                    if(!m.getName().equals(t.methodName)||!descriptor(m).equals(t.descriptor))continue;
                    if(match!=null){Log.w(TAG,"ANTI_REVOKE_NOTICE_NATIVE status=ambiguous_reflection");return;}
                    match=m;
                }
                if(match==null||Modifier.isStatic(match.getModifiers())||match.getParameterCount()!=1
                     ||!match.getParameterTypes()[0].isAssignableFrom(message)
                     ||match.getParameterTypes()[0]==Object.class){
                    Log.w(TAG,"ANTI_REVOKE_NOTICE_NATIVE status=unsupported_insert_signature");return;
                }
                if(mapping!=null){
                    if(match.getReturnType()!=long.class||match.getParameterTypes()[0]!=message
                        ||Modifier.isAbstract(match.getModifiers())||Modifier.isNative(match.getModifiers())){
                        Log.w(TAG,"ANTI_REVOKE_NOTICE_NATIVE status=unavailable reason=unvalidated_signature");return;
                    }
                    message.getDeclaredConstructor();
                    boolean converter=false;
                    for(Class<?> c=message;c!=null;c=c.getSuperclass())try{
                        c.getDeclaredMethod("convertFrom",ContentValues.class,boolean.class);converter=true;break;
                    }catch(NoSuchMethodException ignored){}
                    if(!converter){Log.w(TAG,"ANTI_REVOKE_NOTICE_NATIVE status=unavailable reason=convertFrom_missing");return;}
                }
                final Method method=match;
                installer.install(method);
                msgClass=message;
                nativeInsert=method;
                Log.i(TAG,"ANTI_REVOKE_NOTICE_NATIVE status=hooked storage="+owner.getName()
                    +" method="+method.getName()+" args=1");
            }catch(Throwable e){
                Log.w(TAG,"ANTI_REVOKE_NOTICE_NATIVE status=failed kind="+e.getClass().getSimpleName());
            }
        },"ZilinRecallNativeTipResolve");
        bg.setDaemon(true);bg.start();
    }

    static void captureStore(Object receiver){
        Method m=nativeInsert;
        if(receiver==null||m==null||!m.getDeclaringClass().isInstance(receiver))return;
        rememberStore(receiver,"native_insert");
    }

    // Passive observation only: the host has already completed its own getter.
    // This may run before the background insertion-method scan has finished.
    static void captureGetterStore(Object result,Class<?> expected){
        if(result==null||expected==null||!expected.isInstance(result))return;
        rememberStore(result,"native_getter");
    }

    private static synchronized void rememberStore(Object receiver,String source){
        if(storage.get()==receiver)return;
        storage=new WeakReference<>(receiver);
        Log.i(TAG,"ANTI_REVOKE_NOTICE_NATIVE status=storage_ready source="+source);
    }

    static void captureDatabase(Object receiver,Object[] args){
        if(receiver==null||args==null)return;
        boolean looksSql=false;
        for(Object arg:args)if(arg instanceof String){
            String s=((String)arg).toLowerCase(Locale.ROOT);
            if(s.contains("message")||s.contains("rconversation")){looksSql=true;break;}
        }
        if(!looksSql)return;
        for(Class<?> c=receiver.getClass();c!=null;c=c.getSuperclass()){
            if(c.getName().equals("com.tencent.wcdb.database.SQLiteDatabase")){
                if(wcdb.get()!=receiver){
                    wcdb=new WeakReference<>(receiver);
                    if (DB_READY_LOGGED.compareAndSet(false, true)) {
                        RuntimeDiagnostics.event(REVOKE_DB_READY);
                        Log.i(TAG,"ANTI_REVOKE_NOTICE_DB status=ready");
                    }
                    else if (Log.isLoggable(TAG, Log.DEBUG))
                        Log.d(TAG,"ANTI_REVOKE_NOTICE_DB status=ready");
                }
                return;
            }
        }
    }

    private static synchronized boolean take(LinkedHashSet<Long> s,long key){
        if(!s.add(key))return false;
        if(s.size()>CACHE_MAX)s.remove(s.iterator().next());
        return true;
    }
    private static synchronized void release(long key){seen.remove(key);}
    private static final class TargetId {
        final long id;
        final String source;
        final boolean fallback;
        TargetId(long id,String source,boolean fallback){
            this.id=id;this.source=source;this.fallback=fallback;
        }
    }

    enum Direction { INCOMING, SELF, UNKNOWN }

    /** Immutable snapshot of a row BEFORE WeChat can rewrite it as a recall notice. */
    static final class RevokeEvent {
        final Direction direction;
        final long serverId;
        final long localMsgId;
        final long originalTime;
        final String talker;
        final String reason;
        private RevokeEvent(Direction direction,long serverId,long localMsgId,
                            long originalTime,String talker,String reason){
            this.direction=direction;
            this.serverId=serverId;
            this.localMsgId=localMsgId;
            this.originalTime=originalTime;
            this.talker=talker;
            this.reason=reason;
        }
        static RevokeEvent unknown(String why){
            return new RevokeEvent(Direction.UNKNOWN,0,0,0,null,why);
        }
    }

    /**
     * Determine direction before invoking doRevokeMsg; never examine the already
     * rewritten message afterward. This runs even when the notice switch is off.
     * A clear self-recall notice overrides isSend, which the host may rewrite.
     * Unknown direction must not cause a user's own revoke to be intercepted.
     */
    static RevokeEvent classify(Object[] args){
        // The revoke actor is best identified from the revoke event itself.
        // In particular WeChat may turn a self-recalled row's isSend into 0,
        // so looking only at the post-rewrite row can add a false "other" tip.
        if(hasSelfRecallNotice(args)){
            Log.i(TAG,"ANTI_REVOKE_ACTOR status=self source=event_replacemsg");
            return selfEvent("event_replacemsg");
        }
        TargetId target=resolveTarget(args);
        if(target==null)return RevokeEvent.unknown("target_id_unavailable");
        Object db=wcdb.get();
        if(db==null)return RevokeEvent.unknown("db_not_captured");
        Cursor c=null;
        try {
            c=ReadAllAction.queryRawCompat(db,
                "SELECT msgId,type,talker,createTime,isSend,content FROM message WHERE msgSvrId="
                    +target.id+" LIMIT 2",false);
            if(c==null||!c.moveToFirst())return RevokeEvent.unknown("original_missing");
            long localId=c.getLong(0);
            int type=c.getInt(1);
            String talker=c.getString(2);
            long time=c.getLong(3);
            int isSend=c.getInt(4);
            String originalText=c.getString(5);
            boolean duplicated=c.moveToNext();
            // A rewritten local recall may already have isSend=0. A verified
            // self-recall *system* notice takes priority over that flag.
            if(isSelfRecallText(originalText)){
                Log.i(TAG,"ANTI_REVOKE_ACTOR status=self source=host_record");
                return selfEvent("host_record");
            }
            if(duplicated||localId<=0||type==10000||talker==null||talker.isEmpty()
                    ||talker.length()>256||talker.indexOf('\n')>=0)
                return RevokeEvent.unknown("original_unverified");
            if(target.fallback&&!talkerInArgs(talker,args))
                return RevokeEvent.unknown("fallback_talker_unverified");
            // isSend belongs to the original row (not a generated revoke notice).
            if(isSend!=0&&isSend!=1)return RevokeEvent.unknown("direction_unverified");
            Direction d=isSend==1?Direction.SELF:Direction.INCOMING;
            return new RevokeEvent(d,target.id,localId,time,talker,target.source);
        } catch(Throwable e){
            Log.w(TAG,"ANTI_REVOKE_DIRECTION status=unavailable kind="+e.getClass().getSimpleName());
            return RevokeEvent.unknown("query_failed");
        } finally {
            if(c!=null)try {c.close();}catch(Throwable ignored){}
        }
    }

    private static RevokeEvent selfEvent(String reason){
        return new RevokeEvent(Direction.SELF,0,0,0,null,reason);
    }

    /** Only positive self evidence is actionable. No broad text or chat logging. */
    static boolean hasSelfRecallNotice(Object[] args){
        if(args==null)return false;
        java.util.IdentityHashMap<Object,Boolean> visited=new java.util.IdentityHashMap<>();
        int[] budget={128};
        for(Object arg:args){
            if(selfNoticeIn(arg,0,visited,budget))return true;
        }
        return false;
    }

    private static boolean selfNoticeIn(Object value,int depth,
                  IdentityHashMap<Object,Boolean> visited,int[] budget){
        if(value==null||depth>3||budget[0]--<=0)return false;
        if(value instanceof String)return isSelfRecallText((String)value);
        if(value instanceof Number||value instanceof Boolean||value instanceof Character)return false;
        if(visited.put(value,Boolean.TRUE)!=null)return false;
        try {
            if(value instanceof Map<?,?>){
                for(Map.Entry<?,?> e:((Map<?,?>)value).entrySet()){
                    if(e.getKey() instanceof String && "replacemsg".equalsIgnoreCase(((String)e.getKey()).trim())
                            &&e.getValue() instanceof String &&isSelfRecallText((String)e.getValue()))return true;
                    if(selfNoticeIn(e.getValue(),depth+1,visited,budget))return true;
                    if(budget[0]<=0)break;
                }
                return false;
            }
            if(value instanceof Collection<?>){
                for(Object v:(Collection<?>)value){
                    if(selfNoticeIn(v,depth+1,visited,budget))return true;
                    if(budget[0]<=0)break;
                }
                return false;
            }
            Class<?> cls=value.getClass();
            if(cls.isArray()){
                for(int i=0;i<Math.min(Array.getLength(value),20);i++)
                    if(selfNoticeIn(Array.get(value,i),depth+1,visited,budget))return true;
                return false;
            }
            // The hook supplies a WeChat event object; do not introspect other
            // applications' objects, invoke getters, or serialize chat content.
            if(!cls.getName().startsWith("com.tencent.")
                    &&!cls.getName().startsWith("l51.")&&!cls.getName().startsWith("c61."))return false;
            for(Class<?> owner=cls;owner!=null&&owner!=Object.class;owner=owner.getSuperclass()){
                for(Field field:owner.getDeclaredFields()){
                    if(budget[0]--<=0)return false;
                    if(Modifier.isStatic(field.getModifiers()))continue;
                    try {
                        field.setAccessible(true);
                        Object member=field.get(value);
                        if(member instanceof String&&isSelfRecallText((String)member))return true;
                        if(selfNoticeIn(member,depth+1,visited,budget))return true;
                    }catch(Throwable ignored){}
                }
            }
        }catch(Throwable ignored){}
        return false;
    }

    /** A strict self-actor notice, not arbitrary chat text mentioning a recall. */
    static boolean isSelfRecallText(String raw){
        if(raw==null||raw.length()>65536)return false;
        java.util.regex.Matcher m=REPLACE_MSG.matcher(raw);
        if(m.find())return isSelfRecallLabel(m.group(1));
        // Some WeChat builds pass the already-decoded replacemsg separately.
        if(raw.length()<220 && raw.indexOf('<')<0)return isSelfRecallLabel(raw);
        return false;
    }

    private static boolean isSelfRecallLabel(String value){
        if(value==null)return false;
        String text=value.trim().replace("<![CDATA[","").replace("]]>","")
                .replace("&quot;","\"").replace("&lt;","<").replace("&gt;",">")
                .replace("“","").replace("”","").trim();
        return SELF_RECALL_ZH.matcher(text).find()||SELF_RECALL_EN.matcher(text).find();
    }

    static void onBlocked(RevokeEvent original,String noticeText){
        if(original==null||original.direction!=Direction.INCOMING)return;
        try {
            if(!take(seen,original.serverId)){
                Log.i(TAG,"ANTI_REVOKE_NOTICE status=skip reason=duplicate");return;
            }
            if(!insertFor(original,noticeText)){RuntimeDiagnostics.event(REVOKE_NOTICE_FAILED);release(original.serverId);}
        }catch(Throwable e){
            RuntimeDiagnostics.event(REVOKE_NOTICE_FAILED);
            release(original.serverId);
            Log.w(TAG,"ANTI_REVOKE_NOTICE status=skip reason=exception kind="
                +e.getClass().getSimpleName());
        }
    }

    /**
     * A parsed doRevokeMsg invocation need not contain raw <revokemsg> XML.
     * Prefer the actual <newmsgid> tag (or parsed equivalent) wherever it still
     * exists in the six arguments, including the host's p0 payload object.
     */
    static long parseServerId(Object[] args){
        if(args==null)return 0;
        IdentityHashMap<Object,Boolean> visited=new IdentityHashMap<>();
        int[] budget=new int[]{96};
        for(Object arg:args){
            if(arg instanceof Number)continue;
            long id=findTaggedId(arg,0,visited,budget);
            if(id>0)return id;
        }
        return 0;
    }

    private static TargetId resolveTarget(Object[] args){
        long tagged=parseServerId(args);
        if(tagged>0)return new TargetId(tagged,"newmsgid",false);
        // Verified real WeChat 8.0.79 signature:
        // l51.u#c(String,long,com.tencent.mm.modelbase.p0,String,String,String):void.
        // The long argument might refer to the revoke *event*, not the original;
        // therefore accept it only as a candidate and require exact DB/talker
        // verification before touching the message store.
        if(args!=null&&args.length==6&&args[0] instanceof String
            &&args[1] instanceof Long&&args[2]!=null){
            long candidate=((Long)args[1]).longValue();
            if(candidate>0)return new TargetId(candidate,"long_arg_candidate",true);
        }
        return null;
    }

    private static long parsePositive(Object value){
        try {
            if(value instanceof Number){long n=((Number)value).longValue();return n>0?n:0;}
            if(value instanceof String){
                String s=((String)value).trim();
                if(s.matches("[0-9]{6,20}")){long n=Long.parseLong(s);return n>0?n:0;}
            }
        }catch(NumberFormatException ignored){}
        return 0;
    }

    private static long parseTaggedString(String text){
        if(text==null||text.length()>65536)return 0;
        if(!text.toLowerCase(Locale.ROOT).contains("newmsgid"))return 0;
        Matcher m=MSG_ID.matcher(text);
        if(!m.find())m=MSG_ID_KV.matcher(text);
        if(m.find(0)){
            try {long id=Long.parseLong(m.group(1));return id>0?id:0;}
            catch(NumberFormatException ignored){}
        }
        return 0;
    }

    private static long findTaggedId(Object value,int depth,
                                     IdentityHashMap<Object,Boolean> seen,int[] budget){
        if(value==null||depth>3||budget[0]--<=0)return 0;
        if(value instanceof String)return parseTaggedString((String)value);
        if(value instanceof Number||value instanceof Boolean||value instanceof Character)return 0;
        if(seen.put(value,Boolean.TRUE)!=null)return 0;
        try {
            if(value instanceof Map<?,?>){
                for(Map.Entry<?,?> entry:((Map<?,?>)value).entrySet()){
                    Object key=entry.getKey();
                    if(key instanceof String&&"newmsgid".equalsIgnoreCase(((String)key).trim())){
                        long id=parsePositive(entry.getValue());if(id>0)return id;
                    }
                    long id=findTaggedId(entry.getValue(),depth+1,seen,budget);
                    if(id>0)return id;
                    if(budget[0]<=0)break;
                }
                return 0;
            }
            if(value instanceof Collection<?>){
                for(Object item:(Collection<?>)value){
                    long id=findTaggedId(item,depth+1,seen,budget);
                    if(id>0)return id;
                    if(budget[0]<=0)break;
                }
                return 0;
            }
            Class<?> owner=value.getClass();
            if(owner.isArray()){
                int max=Math.min(Array.getLength(value),24);
                for(int i=0;i<max;i++){
                    long id=findTaggedId(Array.get(value,i),depth+1,seen,budget);
                    if(id>0)return id;
                }
                return 0;
            }
            // Only inspect data fields of loaded WeChat classes, no getters, no
            // arbitrary toString(), no external API calls or message text logs.
            if(!owner.getName().startsWith("com.tencent.") &&
               !owner.getName().startsWith("l51.") &&
               !owner.getName().startsWith("c61.") &&
               !owner.getName().startsWith("modelbase."))return 0;
            for(Class<?> c=owner;c!=null&&c!=Object.class;c=c.getSuperclass()){
                for(Field field:c.getDeclaredFields()){
                    if(budget[0]--<=0)return 0;
                    if(Modifier.isStatic(field.getModifiers()))continue;
                    try {
                        field.setAccessible(true);
                        Object child=field.get(value);
                        if("newmsgid".equalsIgnoreCase(field.getName())){
                            long id=parsePositive(child);if(id>0)return id;
                        }
                        long id=findTaggedId(child,depth+1,seen,budget);
                        if(id>0)return id;
                    }catch(Throwable ignored){}
                }
            }
        }catch(Throwable ignored){}
        return 0;
    }

    /** Mandatory for the fallback long candidate, to avoid wrong-chat notices. */
    private static boolean talkerInArgs(String talker,Object[] args){
        if(talker==null||args==null)return false;
        for(Object a:args)if(a instanceof String&&talker.equals(a))return true;
        return false;
    }

    private static boolean insertFor(RevokeEvent original,String noticeText){
        Object store=storage.get();
        Method insert=nativeInsert;
        Class<?> msg=msgClass;
        if(store==null||insert==null||msg==null||!insert.getDeclaringClass().isInstance(store)){
            Log.i(TAG,"ANTI_REVOKE_NOTICE status=skip reason=host_store_not_ready");
            return false;
        }
        long pendingMsgId=0;
        boolean inserted=false;
        try {
            if(original.localMsgId<=0||original.originalTime<=0||original.talker==null)
                return false;
            if(!take(committed,original.localMsgId)){
                Log.i(TAG,"ANTI_REVOKE_NOTICE status=skip reason=already_inserted");return true;
            }
            pendingMsgId=original.localMsgId;
            long now=System.currentTimeMillis();
            // WeChat orders the conversation by createTime. The previous version
            // used max(now, originalTime + 1), incorrectly placing an older recall
            // notice at the end of the conversation. Keep the original row intact.
            // A +1 ms timestamp normally positions the tip immediately after the
            // recalled bubble without changing any existing message timestamps.
            if(original.originalTime>=Long.MAX_VALUE-1
                    ||original.originalTime>now+86_400_000L){
                Log.w(TAG,"ANTI_REVOKE_NOTICE status=skip reason=invalid_original_time");
                return false;
            }
            long displayTime=original.originalTime+1;
            ContentValues v=new ContentValues();
            v.put("msgid",0);
            v.put("msgSvrId",now+java.util.concurrent.ThreadLocalRandom.current().nextInt(1,10000000));
            v.put("type",10000);
            v.put("status",3);
            v.put("createTime",displayTime);
            v.put("talker",original.talker);
            String content=AntiRevokeNoticeText.resolve(noticeText);
            v.put("content",content);
            Constructor<?> ctor=msg.getDeclaredConstructor();
            ctor.setAccessible(true);
            Object record=ctor.newInstance();
            Method from=null;
            for(Class<?> base=msg;base!=null;base=base.getSuperclass()){
                try {from=base.getDeclaredMethod("convertFrom",ContentValues.class,boolean.class);break;}
                catch(NoSuchMethodException ignored){}
            }
            if(from==null){
                Log.i(TAG,"ANTI_REVOKE_NOTICE status=skip reason=convertFrom_missing");return false;
            }
            from.setAccessible(true);
            from.invoke(record,v,true);
            insert.setAccessible(true);
            Object result=insert.invoke(store,record);
            boolean accepted=!(result instanceof Number)||((Number)result).longValue()>0;
            if(result instanceof Boolean&&!((Boolean)result))accepted=false;
            if(!accepted){
                Log.w(TAG,"ANTI_REVOKE_NOTICE status=not_inserted kind=host_return_nonpositive");
                return false;
            }
            inserted=true;
            RuntimeDiagnostics.event(REVOKE_NOTICE_INSERTED);
            Log.i(TAG,"ANTI_REVOKE_NOTICE status=inserted native=true type=10000"
                +" placement=original_time_plus_1ms originalPreserved=true"
                +" noticeMode="+(AntiRevokeNoticeText.DEFAULT.equals(content)?"default":"custom"));
            return true;
        }catch(Throwable e){
            Log.w(TAG,"ANTI_REVOKE_NOTICE status=skip reason=native_insertion_failed kind="
                +e.getClass().getSimpleName());
            return false;
        }finally{
            if(!inserted&&pendingMsgId>0){
                synchronized(AntiRevokeNativeNotice.class){committed.remove(pendingMsgId);}
            }
        }
    }
    private static String descriptor(Method m){
        StringBuilder b=new StringBuilder("(");
        for(Class<?> p:m.getParameterTypes())b.append(desc(p));
        return b.append(')').append(desc(m.getReturnType())).toString();
    }
    private static String desc(Class<?> c){
        if(c==void.class)return "V";if(c==boolean.class)return "Z";
        if(c==byte.class)return "B";if(c==short.class)return "S";
        if(c==char.class)return "C";if(c==int.class)return "I";
        if(c==long.class)return "J";if(c==float.class)return "F";
        if(c==double.class)return "D";
        if(c.isArray())return c.getName().replace('.','/');
        return "L"+c.getName().replace('.','/')+";";
    }
}
