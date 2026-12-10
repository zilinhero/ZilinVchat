package io.github.zilinhero.zilinvchat;

import static io.github.zilinhero.zilinvchat.RuntimeProbe.Event.*;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.util.Log;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/** Stops the verified native doRevokeMsg handler before it replaces stored message bubbles. */
final class AntiRevokeHook {
    interface Installer { void install(Method method) throws Throwable; }
    private static final String TAG = "ZilinVchat";
    private static final AtomicBoolean STARTED = new AtomicBoolean();
    private static final AtomicBoolean ACTIVE = new AtomicBoolean();
    private static final AtomicInteger BLOCKED = new AtomicInteger();
    private AntiRevokeHook() {}

    static void maybeStart(Context context, ClassLoader loader, Installer installer) {
        maybeStart(context,loader,false,installer);
    }

    static void maybeStart(Context context, ClassLoader loader, boolean loaderProbe, Installer installer) {
        if(context==null||loader==null||installer==null)return;
        try {
            if(!"com.tencent.mm".equals(context.getPackageName()))return;
            String process=android.app.Application.getProcessName();
            if(process!=null&&!"com.tencent.mm".equals(process))return;
            if(!STARTED.compareAndSet(false,true))return;
            ApplicationInfo info=context.getApplicationInfo();
            String[] splits=info.splitSourceDirs;
            int extra=splits==null?0:splits.length;
            String[] apks=new String[1+extra];
            apks[0]=info.sourceDir;
            if(extra>0)System.arraycopy(splits,0,apks,1,extra);
            RuntimeDiagnostics.event(REVOKE_DISCOVERY_STARTED);
                Thread worker=new Thread(()->discover(apks,loader,installer,loaderProbe?context:null),"ZilinAntiRevokeResolve");
            worker.setDaemon(true);
            worker.start();
            Log.i(TAG,"ANTI_REVOKE_DISCOVERY status=started mainProcess=true anchor=doRevokeMsg");
        } catch(Throwable t) {
            RuntimeDiagnostics.event(REVOKE_HOOK_FAILED);
                Log.w(TAG,"ANTI_REVOKE_DISCOVERY status=start_failed kind="+t.getClass().getSimpleName());
        }
    }

    private static void discover(String[] apks,ClassLoader loader,Installer installer,Context probeContext) {
        try {
            List<AntiRevokeDexFinder.Target> found=AntiRevokeDexFinder.scanPaths(apks);
            if(found.size()!=1) {
                RuntimeDiagnostics.event(REVOKE_TARGET_MISSING);
                Log.w(TAG,"ANTI_REVOKE_DISCOVERY status=unavailable candidates="+found.size()
                        +" reason="+(found.isEmpty()?"anchor_not_found":"ambiguous"));
                return;
            }
            AntiRevokeDexFinder.Target t=found.get(0);
            Class<?> owner=Class.forName(t.className,false,loader);
            Method method=null;
            for(Method m:owner.getDeclaredMethods()) {
                if(!m.getName().equals(t.methodName)||!descriptor(m).equals(t.descriptor))continue;
                if(method!=null){RuntimeDiagnostics.event(REVOKE_TARGET_MISSING);
                Log.w(TAG,"ANTI_REVOKE_DISCOVERY status=ambiguous_reflection");return;}
                method=m;
            }
            if(method==null){RuntimeDiagnostics.event(REVOKE_TARGET_MISSING);
                Log.w(TAG,"ANTI_REVOKE_DISCOVERY status=reflection_missing");return;}
            int flags=method.getModifiers();
            // The concrete WAuxiliary approach short-circuits with null. Only
            // void methods have an unambiguous valid null-equivalent in Vector.
            if(Modifier.isAbstract(flags)||Modifier.isNative(flags)||method.getReturnType()!=void.class) {
                RuntimeDiagnostics.event(REVOKE_TARGET_MISSING);
                Log.w(TAG,"ANTI_REVOKE_DISCOVERY status=unsupported_signature returnType="
                        +method.getReturnType().getSimpleName());
                return;
            }
            RuntimeDiagnostics.event(REVOKE_TARGET_FOUND);
                installer.install(method);
            ACTIVE.set(true);
            RuntimeDiagnostics.event(REVOKE_HOOK_INSTALLED);
                Log.i(TAG,"ANTI_REVOKE_HOOK status=ok target="+t.className+"#"+t.methodName
                    +" desc="+t.descriptor+" methodStatic="+Modifier.isStatic(flags));
            if(probeContext!=null) AntiRevokeLoaderProbe.inspect(probeContext,loader,method);
        } catch(Throwable t) {
            RuntimeDiagnostics.event(REVOKE_HOOK_FAILED);
                Log.w(TAG,"ANTI_REVOKE_HOOK status=failed kind="+t.getClass().getSimpleName());
        }
    }

    private static String descriptor(Method m){
        StringBuilder b=new StringBuilder("(");
        for(Class<?> p:m.getParameterTypes())b.append(type(p));
        return b.append(')').append(type(m.getReturnType())).toString();
    }
    private static String type(Class<?> c){
        if(c==void.class)return "V";
        if(c==boolean.class)return "Z";
        if(c==byte.class)return "B";
        if(c==char.class)return "C";
        if(c==short.class)return "S";
        if(c==int.class)return "I";
        if(c==long.class)return "J";
        if(c==float.class)return "F";
        if(c==double.class)return "D";
        if(c.isArray())return c.getName().replace('.','/');
        return "L"+c.getName().replace('.','/')+";";
    }
    static void blocked() {
        RuntimeDiagnostics.event(REVOKE_BLOCKED);
        if(!ACTIVE.get())return;
        int n=BLOCKED.incrementAndGet();
        if(n<=16 || n%50==0)
            Log.i(TAG,"ANTI_REVOKE_EVENT blocked=true count="+n+" messageContentLogged=false");
    }
}
