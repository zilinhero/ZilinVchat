package io.github.zilinhero.zilinvchat;

import static io.github.zilinhero.zilinvchat.RuntimeProbe.Event.*;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import java.io.File;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Native-only forwarding coordinator, WeChat 8.0.79 (versionCode 3183).
 * WeChat's own SelectConversationUI chooses the recipient; its native xm.y0
 * controller creates and finalizes an authentic voice task. The proven
 * VoiceForwardRelay substitutes SILK bytes before nk0.x#E proceeds.
 *
 * No MotionEvent, accessibility automation, performClick, contacts.db reads,
 * fabricated network packets or synthetic message database writes.
 * All account identifiers and paths remain in the WeChat process; logs contain
 * only bounded, nonidentifying status flags.
 */
final class VoiceRelayNativeForward {
    private static final String TAG = "ZilinVchat";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final int REQUEST_CODE = 0x76A1;
    private static final int MAX_CONTROLLERS = 16;
    private static final long PICKER_TIMEOUT_MS = 90_000L;
    private static final long RECORD_MS = 1800L;
    private static final long RECORD_TIMEOUT_MS = 6500L;
    // Retry only while waiting for an authentic recorder controller. No recording,
    // fake task or upload is started during this interval.
    private static final long[] CONTROLLER_RETRY_MS = {350L, 700L, 1200L};
    private static final String SELECTOR = "com.tencent.mm.ui.transmit.SelectConversationUI";
    private static final List<WeakReference<Object>> CONTROLLERS = new ArrayList<>();
    private static ClassLoader hostLoader;
    private static WeakReference<Activity> origin = new WeakReference<>(null);
    private static File pendingSource;
    private static File pendingTemporary;
    private static String pendingRecipient;
    private static int pendingDurationMs;
    private static boolean durationSpoofEnabled;
    private static boolean resolvingSource;
    private static Object activeController;
    private static Object menuController;
    private static long pickerAt;
    private static long recorderAt;
    private static long pickedAt;
    private static int generation;
    private static boolean activeRecorder;
    private static boolean controllerResolving;
    private static boolean environmentLogged;
    private static boolean resultAccepted;
    private static boolean awaitingUpload;
    private static boolean ending;
    private static boolean recordConstructed;
    private static String lastStatus = "none";

    private VoiceRelayNativeForward() {}
    static synchronized void configureDurationSpoof(boolean enabled) {
        durationSpoofEnabled=enabled;
    }

    static synchronized void init(ClassLoader loader) {
        // A later onPackageReady callback must not overwrite the verified host
        // loader with a loader unable to see WeChat's recorder class.
        if (loader == null) return;
        try {
            Class.forName(VoiceCompatibility.current().controller, false, loader);
            hostLoader = loader;
            log("VOICE_NATIVE_LOADER status=verified class="+VoiceCompatibility.current().controller);
        } catch (Throwable t) {
            if (hostLoader == null) hostLoader = loader;
            log("VOICE_NATIVE_LOADER status=deferred kind=" + t.getClass().getSimpleName());
        }
    }

    /** Constructor hook calls this only AFTER WeChat finishes constructing xm.y0. */
    static synchronized void controllerConstructed(Object controller) {
        if (controller == null || !VoiceCompatibility.current().controller.equals(controller.getClass().getName())) return;
        for (WeakReference<Object> old : CONTROLLERS) if (old.get() == controller) return;
        CONTROLLERS.add(new WeakReference<>(controller));
        while (CONTROLLERS.size() > MAX_CONTROLLERS) CONTROLLERS.remove(0);
    }

    static synchronized void controllerUsed(Object controller) {
        controllerConstructed(controller);
    }

    /** User clicked menu once. Resolve message-file path if it wasn't played. */
    static void openSelected(View sourceView) {
        Activity a=activity(sourceView==null?null:sourceView.getContext());
        Object message=VoiceMessageProbe.selectedVoiceMessage();
        if(a==null || message==null) {RuntimeDiagnostics.event(VOICE_SELECTION_LOST);if(a!=null)toast(a,"无法识别这条语音");return;}
        synchronized (VoiceRelayNativeForward.class) {
            if(resolvingSource || pendingSource!=null || activeRecorder || controllerResolving) {
                RuntimeDiagnostics.event(VOICE_BUSY);toast(a,"上一条语音转发还未结束");return;
            }
            resolvingSource=true;
        }
        // Resolve both received and sent voice metadata off the main thread.
        final File played=VoiceSourceFileBridgeProbe.forwardSource();
        final boolean spoofEnabled;
        synchronized(VoiceRelayNativeForward.class){spoofEnabled=durationSpoofEnabled;}
        new Thread(()->{
            int ms=VoiceRelaySourceMetadata.durationMs(message);
            File found=null,temporary=null;boolean preparationFailed=false;
            try {
                if(VoiceCompatibility.localAudioEnabled()){
                    Object raw=sourceField(message,"field_imgPath");String key=raw instanceof String?((String)raw).trim():null;
                    VoiceLocalSource selected=VoiceLocalSource.resolve(a,key,played,ms);
                    if(selected!=null){found=selected.forForward(a);if(found!=selected.file)temporary=found;}
                }else found=played!=null?played:VoiceRelayReceivedResolver.resolve(a,message);
            }catch(Throwable t){preparationFailed=true;log("VOICE_SOURCE_PREPARE_FAILED kind="+t.getClass().getSimpleName()+" reason="+(t instanceof java.io.IOException&&t.getMessage()!=null&&t.getMessage().matches("[A-Za-z0-9_-]{1,80}")?t.getMessage():"normalization"));}
            final File source=found, staged=temporary;
            final boolean conversionFailed=preparationFailed;
            final int sourceMs=ms;
            MAIN.post(()->{
                synchronized(VoiceRelayNativeForward.class){resolvingSource=false;}
                if(source==null) {
                    RuntimeDiagnostics.event(conversionFailed?VOICE_SOURCE_CONVERSION_FAILED:VOICE_SOURCE_MISSING);
                    if(staged!=null)staged.delete();
                    toast(a,conversionFailed?"语音格式转换失败，未发送":"找不到可转发的语音文件；请先播放后重试");
                    return;
                }
                if(!spoofEnabled && sourceMs<=0) {
                    // Fail closed: otherwise the native 1.8-second placeholder
                    // would silently create an incorrect displayed duration.
                    if(staged!=null)staged.delete();
                    RuntimeDiagnostics.event(VOICE_DURATION_MISSING);
                    toast(a,"无法读取原语音时长，未发送；请导出 VOICE_SOURCE_DURATION 日志");
                    return;
                }
                RuntimeDiagnostics.event(VOICE_SOURCE_READY);
                open(sourceView,source,sourceMs,staged);
            });
        },"ZilinVchat-voice-source-metadata").start();
    }

    /** Snapshot selected favorite bytes and measure real decoded duration before native picker. */
    static void openFavorite(Activity a,File original,java.util.function.BooleanSupplier selected){
        RuntimeDiagnostics.event(VOICE_FAVORITE_REQUEST);
        if(a==null||!FavoriteVoiceProbe.DETAIL.equals(a.getClass().getName())||!selected.getAsBoolean())return;
        synchronized(VoiceRelayNativeForward.class){
            if(resolvingSource||pendingSource!=null||activeRecorder||controllerResolving){RuntimeDiagnostics.event(VOICE_BUSY);toast(a,"上一条语音转发还未结束");return;}
            resolvingSource=true;
        }
        final long bytes=original.length(),modified=original.lastModified();
        new Thread(()->{
            File snapshot=null,pcm=null,prepared=null;int ms=-1;boolean ok=false;
            try{
                if(!FavoriteVoiceRules.validSize(bytes))throw new java.io.IOException("favorite_size");
                snapshot=File.createTempFile("zilin_fav_",".amr",a.getCacheDir());
                try(java.io.InputStream in=new java.io.FileInputStream(original);java.io.OutputStream out=new java.io.FileOutputStream(snapshot)){
                    byte[] buffer=new byte[32768];int n;long total=0;
                    while((n=in.read(buffer))!=-1){if((total+=n)>bytes)throw new java.io.IOException("favorite_changed");out.write(buffer,0,n);}
                    if(total!=bytes||original.length()!=bytes||original.lastModified()!=modified)throw new java.io.IOException("favorite_changed");
                }
                VoiceLocalSource local=VoiceLocalSource.favoriteSnapshot(snapshot);
                pcm=File.createTempFile("zilin_fav_duration_",".pcm",a.getCacheDir());
                int rate=local.decode(a,pcm);ms=FavoriteVoiceRules.duration(pcm.length(),rate);
                if(ms<1)throw new java.io.IOException("favorite_duration");
                log("FAV_SOURCE_VERIFIED codec="+local.codec+" durationMs="+ms);
                prepared=local.forForward(a);ok=VoiceForwardRelay.isPrefixedSilk(prepared);
                if(!ok)throw new java.io.IOException("favorite_silk_invalid");
            }catch(Throwable t){Log.w(FavoriteVoiceProbe.TAG,"FAV_PREPARE_FAILED kind="+t.getClass().getSimpleName()+" reason="+(t instanceof java.io.IOException&&t.getMessage()!=null&&t.getMessage().matches("[A-Za-z0-9_-]{1,80}")?t.getMessage():"normalization"));}
            finally{if(pcm!=null)pcm.delete();if(snapshot!=null&&(!ok||!snapshot.equals(prepared)))snapshot.delete();if(!ok&&prepared!=null)prepared.delete();}
            final File send=ok?prepared:null;final int duration=ms;
            MAIN.post(()->{
                synchronized(VoiceRelayNativeForward.class){resolvingSource=false;}
                if(send==null){RuntimeDiagnostics.event(VOICE_SOURCE_CONVERSION_FAILED);toast(a,"收藏语音转换失败，未发送");return;}
                if(!selected.getAsBoolean()||a.isFinishing()||a.isDestroyed()){send.delete();RuntimeDiagnostics.event(VOICE_SELECTION_LOST);Log.i(FavoriteVoiceProbe.TAG,"FAV_FORWARD_SKIP reason=selection_changed");return;}
                Log.i(FavoriteVoiceProbe.TAG,"FAV_FORWARD_PREPARED durationMs="+duration);
                RuntimeDiagnostics.event(VOICE_SOURCE_READY);
                open(a,send,duration,send);
            });
        },"ZilinVchat-favorite-source").start();
    }

    private static void open(View sourceView, File voice, int durationMs,File staged) {
        open(activity(sourceView == null ? null : sourceView.getContext()),voice,durationMs,staged);
    }

    private static void open(Activity a, File voice, int durationMs,File staged) {
        if (a == null || voice == null || !voice.isFile() || !voice.canRead()) {
            if(staged!=null)staged.delete();
            RuntimeDiagnostics.event(VOICE_SOURCE_MISSING);
                log("VOICE_NATIVE_PICKER status=source_or_activity_unavailable");
            if (a != null) toast(a, "未找到原始语音，请先播放这条语音再长按转发");
            return;
        }
        synchronized (VoiceRelayNativeForward.class) {
            if (pendingSource != null || activeRecorder || controllerResolving) {
                if(staged!=null)staged.delete();
                toast(a, "上一条语音转发还未结束");
                return;
            }
            pendingSource = voice;pendingTemporary=staged;
            pendingDurationMs=durationMs;
            menuController = scanUi(a);
            pickerAt = SystemClock.elapsedRealtime();
            pickedAt = 0;
            generation++;
            origin = new WeakReference<>(a);
            pendingRecipient = null;
            resultAccepted = false;
            lastStatus = "picker_requested";
        }
        reportHostVersionOnce(a);
        try {
            Intent intent = new Intent();
            intent.setComponent(new ComponentName("com.tencent.mm", SELECTOR));
            intent.putExtra("select_is_ret", true);
            intent.putExtra("Select_Conv_Type", 3);
            intent.putExtra("Select_Conv_From", 0);
            intent.putExtra("Select_Conv_User", "");
            intent.putExtra("Select_Conv_Forward", false);
            a.startActivityForResult(intent, REQUEST_CODE);
            RuntimeDiagnostics.event(VOICE_PICKER_LAUNCHED);
                log("VOICE_NATIVE_PICKER status=launched ui=WeChat.SelectConversationUI");
            final int token;
            synchronized (VoiceRelayNativeForward.class) { token = generation; }
            MAIN.postDelayed(() -> {
                synchronized (VoiceRelayNativeForward.class) {
                    if (token == generation && pendingSource != null && !resultAccepted
                            && SystemClock.elapsedRealtime() - pickerAt >= PICKER_TIMEOUT_MS)
                        reset("picker_timeout");
                }
            }, PICKER_TIMEOUT_MS + 500);
        } catch (Throwable t) {
            synchronized (VoiceRelayNativeForward.class) { reset("picker_launch_failed"); }
            log("VOICE_NATIVE_PICKER status=launch_failed kind=" + t.getClass().getSimpleName());
            toast(a, "微信原生联系人选择页无法启动，未发送语音");
        }
    }

    /** Observes actual Activity.setResult(int,Intent), not a guessed click. */
    static synchronized void activityResultSet(Activity a, int code, Intent data) {
        if (a == null || !a.getClass().getName().contains("SelectConversationUI") || pendingSource == null) return;
        if (code != Activity.RESULT_OK) {
            reset("picker_cancelled");
            log("VOICE_NATIVE_PICKER status=cancelled");
            return;
        }
        String recipient = parseRecipient(data);
        if (recipient == null) {
            log("VOICE_NATIVE_PICKER status=result_missing_recipient extras=" + safeExtraKeys(data));
            return;
        }
        acceptRecipient(recipient);
    }

    /** Secondary catch for versions that use Activity.onActivityResult instead. */
    static synchronized void activityResultReceived(Activity a,int request,int result,Intent data) {
        if (request != REQUEST_CODE || pendingSource == null || resultAccepted) return;
        if (result != Activity.RESULT_OK) {
            reset("picker_cancelled");
            return;
        }
        String recipient = parseRecipient(data);
        if (recipient == null) {
            log("VOICE_NATIVE_PICKER status=activity_result_missing_recipient extras=" + safeExtraKeys(data));
            reset("picker_incompatible");
        } else acceptRecipient(recipient);
    }

    private static void acceptRecipient(String recipient) {
        if (resultAccepted || pendingSource == null || activeRecorder) return;
        pendingRecipient = recipient;
        resultAccepted = true;
        pickedAt = SystemClock.elapsedRealtime();
        lastStatus = "recipient_selected";
        RuntimeDiagnostics.event(VOICE_PICKER_SELECTED);
                log("VOICE_NATIVE_PICKER status=selected nativeResult=true recipientValid=true");
        // Wait for WeChat's original chat Activity to resume. The selector
        // itself must finish before its controller can start recording.
    }

    private static String parseRecipient(Intent intent) {
        if (intent == null) return null;
        String[] extras = {"Select_Conv_User", "Select_Contact", "Select_Contact_User", "select_user", "Select_Conv_UserName"};
        for (String key : extras) {
            try {
                String s = intent.getStringExtra(key);
                if (s == null) continue;
                s = s.trim();
                // Native selector may support multiple; explicitly allow one only.
                if (s.contains(",") || s.contains(";") || s.contains("\n") || s.length() < 2
                        || s.length() > 180 || s.contains("/")) return null;
                return s;
            } catch (Throwable ignored) { }
        }
        return null;
    }

    private static String safeExtraKeys(Intent i) {
        if (i == null) return "none";
        try {
            java.util.Set<String> keys=i.getExtras()==null?null:i.getExtras().keySet();
            if (keys==null) return "empty";
            StringBuilder out=new StringBuilder(); int n=0;
            for (String k:keys) {
                // Only fixed selector-related key *names*, never raw text or values.
                if (k.startsWith("Select_") || k.equals("select_is_ret")) {
                    if(out.length()>0)out.append(',');out.append(k.replaceAll("[^A-Za-z0-9_]", ""));
                    if (++n >= 12) break;
                }
            }
            return out.length()==0?"other":out.toString();
        } catch (Throwable t) { return "unavailable"; }
    }

    static synchronized void onResumed(Activity activity) {
        if (activity == null) return;
        // Called after the native selector returns; no UI action is synthesized.
        if (resultAccepted && pendingSource != null && !activeRecorder
                && activity==origin.get()
                && !activity.getClass().getName().contains("SelectConversationUI"))
            MAIN.postDelayed(VoiceRelayNativeForward::startSelected, 200L);
    }

    /**
     * Directly call the same WeChat method observed in normal recording:
     * xm.y0#e(String,com.tencent.mm.storage.e9,String), then xm.y0#stop().
     * The host itself creates fk0.d and nk0.x, writes the DB and uploads.
     */
    private static void startSelected() {
        final File source;
        final String to;
        final int token;
        synchronized (VoiceRelayNativeForward.class) {
            if (!resultAccepted || activeRecorder || controllerResolving
                    || pendingSource == null || pendingRecipient == null) return;
            source = pendingSource;
            to = pendingRecipient;
            token = generation;
            if (SystemClock.elapsedRealtime() - pickedAt > 25_000L) {
                reset("selection_expired");
                return;
            }
            // Reserve the transaction without claiming that an upload has started.
            controllerResolving = true;
        }
        resolveAndStart(token, source, to, 0);
    }

    private static void resolveAndStart(int token, File source, String to, int attempt) {
        synchronized (VoiceRelayNativeForward.class) {
            if (token != generation || !controllerResolving || activeRecorder || !resultAccepted
                    || pendingSource != source || !to.equals(pendingRecipient)) return;
        }
        Activity a = origin.get();
        Object controller = findController(a);
        if (controller == null) {
            if (attempt < CONTROLLER_RETRY_MS.length) {
                final int next = attempt + 1;
                log("VOICE_NATIVE_CONTROLLER status=retry attempt=" + next
                        + " max=" + CONTROLLER_RETRY_MS.length);
                MAIN.postDelayed(() -> resolveAndStart(token, source, to, next),
                        CONTROLLER_RETRY_MS[attempt]);
                return;
            }
            synchronized (VoiceRelayNativeForward.class) {
                if (token != generation || !controllerResolving) return;
                reset("controller_unavailable_after_retries");
            }
            log("VOICE_NATIVE_SEND status=controller_missing attempts="
                    + (CONTROLLER_RETRY_MS.length + 1));
            toast(a, "微信录音控制器无法初始化；请确认微信版本兼容并导出日志");
            return;
        }
        synchronized (VoiceRelayNativeForward.class) {
            if (token != generation || !controllerResolving || !resultAccepted
                    || pendingSource != source || !to.equals(pendingRecipient)) return;
            controllerResolving = false;
            activeRecorder = true;
            recordConstructed = false;
            ending = false;
            recorderAt = SystemClock.elapsedRealtime();
        }
        try {
            // Do not create native send state until the exact controller exists.
            if(!durationSpoofEnabled) VoiceRelayDurationBridge.arm(pendingDurationMs,to);
            VoiceForwardRelay.armForNative(source, to);
            if (!VoiceForwardRelay.isNativeArmed()) throw new IllegalStateException("source_rejected");
            Class<?> cls = controller.getClass();
            Class<?> e9 = Class.forName(VoiceCompatibility.current().message, false, cls.getClassLoader());
            Method method = cls.getDeclaredMethod("e", String.class, e9, String.class);
            method.setAccessible(true);
            synchronized (VoiceRelayNativeForward.class) {
                if (token != generation || !activeRecorder) return;
                activeController = controller;
            }
            log("VOICE_NATIVE_SEND status=controller_ready class="+VoiceCompatibility.current().controller+" attempts=" + (attempt + 1));
            Object ret = method.invoke(controller, to, null, null);
            if (Boolean.FALSE.equals(ret)) {
                abortController(controller, "native_e_returned_false");
                return;
            }
            RuntimeDiagnostics.event(VOICE_RECORDER_STARTED);
                log("VOICE_NATIVE_SEND status=recorder_started method="+VoiceCompatibility.current().controller+"#e resultType="
                    + (ret == null ? "void" : ret.getClass().getSimpleName()));
            MAIN.postDelayed(() -> finishRecording(token), RECORD_MS);
        } catch (Throwable t) {
            synchronized (VoiceRelayNativeForward.class) { reset("native_record_start_failed"); }
            Throwable root = t instanceof java.lang.reflect.InvocationTargetException
                    && t.getCause() != null ? t.getCause() : t;
            log("VOICE_NATIVE_SEND status=start_failed kind=" + root.getClass().getSimpleName());
            toast(a, "微信原生语音发送初始化失败，未发送");
        }
    }

    private static void reportHostVersionOnce(Activity activity) {
        if (activity == null || environmentLogged) return;
        environmentLogged = true;
        try {
            android.content.pm.PackageInfo info = activity.getPackageManager()
                    .getPackageInfo("com.tencent.mm", 0);
            log("VOICE_NATIVE_ENV version=" + info.versionName
                    + " code=" + info.getLongVersionCode() + " selectedCode="+VoiceCompatibility.current().versionCode);
        } catch (Throwable t) {
            log("VOICE_NATIVE_ENV version=unknown kind=" + t.getClass().getSimpleName());
        }
    }

    /** Constructor hook: verify authentic fk0.d target was created by xm.y0.e. */
    static synchronized void nativeStateConstructed(Object state) {
        if (!activeRecorder || pendingRecipient == null || state==null) return;
        try {
            Field f=state.getClass().getDeclaredField("a"); f.setAccessible(true);
            if (pendingRecipient.equals(f.get(state))) {
                recordConstructed=true;
                VoiceRelayDurationBridge.bindNativeState(state);
                log("VOICE_NATIVE_SEND status=state_verified state="+VoiceCompatibility.current().state+" targetMatches=true");
            }
        } catch (Throwable t) { log("VOICE_NATIVE_SEND status=state_check_failed"); }
    }

    private static void finishRecording(int token) {
        final Object ctrl;
        synchronized (VoiceRelayNativeForward.class) {
            if (token!=generation || !activeRecorder || ending) return;
            ending=true; ctrl=activeController;
        }
        if (ctrl==null || !recordConstructed) {
            abortController(ctrl,"state_not_verified");
            return;
        }
        // WeChat itself recorded a small SILK placeholder. By existing 3.9.42
        // code that file is synchronously replaced before the native upload.
        new Thread(() -> {
            try {
                Method stop=ctrl.getClass().getDeclaredMethod("stop");
                stop.setAccessible(true);
                stop.invoke(ctrl);
                log("VOICE_NATIVE_SEND status=native_stop_invoked awaiting_upload=true");
            } catch (Throwable t) {
                log("VOICE_NATIVE_SEND status=native_stop_failed kind="+t.getClass().getSimpleName());
                abortController(ctrl,"stop_failed");
            }
        },"ZilinVchat-native-voice-stop").start();
        MAIN.postDelayed(() -> {
            synchronized (VoiceRelayNativeForward.class) {
                if(token==generation && activeRecorder) reset("upload_not_observed");
            }
        },RECORD_TIMEOUT_MS);
    }

    private static void abortController(Object ctrl,String reason) {
        log("VOICE_NATIVE_SEND status=aborted reason="+reason);
        synchronized (VoiceRelayNativeForward.class) { reset(reason); }
        if (ctrl==null) return;
        // e() should have created the controller's native recorder. g() is
        // observed alongside stop() in this precise WeChat version; try cancel
        // instead of stop to prevent sending a placeholder message.
        new Thread(() -> {
            try { Method cancel=ctrl.getClass().getDeclaredMethod("g");cancel.setAccessible(true);cancel.invoke(ctrl); }
            catch (Throwable t) { log("VOICE_NATIVE_SEND status=cancel_failed kind="+t.getClass().getSimpleName()); }
        },"ZilinVchat-native-voice-abort").start();
    }

    /** Native E-hook uses exact target matching in VoiceForwardRelay. */
    static synchronized boolean isAwaitingUpload() { return activeRecorder && resultAccepted; }

    static synchronized void onPayloadResult(boolean success) {
        if (!activeRecorder) return;
        RuntimeDiagnostics.event(success?VOICE_PAYLOAD_SUBMITTED:VOICE_PAYLOAD_REJECTED);
        log("VOICE_NATIVE_SEND status="+(success?"payload_substituted":"payload_rejected")
                +" exactRecipient=true");
        if(success) VoiceRelayDurationBridge.uploadSubmitted();
        reset(success?"submitted_to_native_upload":"payload_rejected");
    }

    private static synchronized void reset(String why) {
        switch(why){
            case "submitted_to_native_upload":case "payload_rejected":break;
            case "picker_cancelled":RuntimeDiagnostics.event(VOICE_PICKER_CANCELLED);break;
            case "picker_timeout":case "picker_launch_failed":case "picker_incompatible":case "selection_expired":RuntimeDiagnostics.event(VOICE_PICKER_FAILED);break;
            case "controller_unavailable_after_retries":RuntimeDiagnostics.event(VOICE_CONTROLLER_FAILED);break;
            case "upload_not_observed":RuntimeDiagnostics.event(VOICE_UPLOAD_TIMEOUT);break;
            default:RuntimeDiagnostics.event(VOICE_FLOW_FAILED);
        }
        pendingSource=null; pendingRecipient=null;pendingDurationMs=0;
        activeController=null;menuController=null;
        if(!"submitted_to_native_upload".equals(why))VoiceRelayDurationBridge.cancel();
        activeRecorder=false;controllerResolving=false;resultAccepted=false;awaitingUpload=false;
        ending=false;recordConstructed=false;
        generation++;lastStatus=why;
        VoiceForwardRelay.cancelNative();
        if(pendingTemporary!=null){pendingTemporary.delete();pendingTemporary=null;}
        log("VOICE_NATIVE_SEND status=reset reason="+why);
    }

    private static Object sourceField(Object obj,String name){
        for(Class<?> c=obj==null?null:obj.getClass();c!=null&&c!=Object.class;c=c.getSuperclass()){
            try{Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(obj);}
            catch(NoSuchFieldException ignored){}catch(Throwable ignored){return null;}
        }
        return null;
    }
    private static Object findController(Activity a) {
        // Prefer the controller actually attached to the current ChatFooter.
        Object ui=menuController;
        if(ui!=null){log("VOICE_NATIVE_CONTROLLER status=ready source=menu_snapshot");return ui;}
        ui=scanUi(a);
        if(ui!=null){log("VOICE_NATIVE_CONTROLLER status=ready source=chat_footer");return ui;}
        synchronized (VoiceRelayNativeForward.class) {
            for(int i=CONTROLLERS.size()-1;i>=0;i--) {
                Object o=CONTROLLERS.get(i).get();
                if(o!=null && VoiceCompatibility.current().controller.equals(o.getClass().getName())){
                    log("VOICE_NATIVE_CONTROLLER status=ready source=observed_recording");
                    return o;
                }
            }
        }
        // No recording controller is born when the chat is in keyboard mode.
        // Resolve or initialize the actual WeChat class, not the unrelated
        // com.tencent.mm.ui.chatting.x0 voice *player* in the same screen.
        Object created=VoiceRelayControllerResolver.resolve(a,hostLoader);
        if(created!=null)controllerConstructed(created);
        return created;
    }

    private static Object scanUi(Activity a) {
        if(a==null)return null;
        try {
            View v=a.getWindow().getDecorView();
            List<View> q=new ArrayList<>();q.add(v);
            int visited=0;
            for(int p=0;p<q.size() && visited++<2800;p++) {
                View cur=q.get(p);
                if(cur.getClass().getName().contains("ChatFooter")) {
                    Object result=searchFields(cur,0,new ArrayList<>());
                    if(result!=null) return result;
                }
                if(cur instanceof ViewGroup) {
                    ViewGroup group=(ViewGroup)cur;
                    for(int j=0;j<group.getChildCount();j++) q.add(group.getChildAt(j));
                }
            }
        }catch(Throwable t){log("VOICE_NATIVE_SEND status=controller_scan_failed");}
        return null;
    }

    private static Object searchFields(Object obj,int depth,List<Object> seen) {
        if(obj==null || depth>2 || seen.size()>90)return null;
        for(Object it:seen)if(it==obj)return null;
        seen.add(obj);
        Class<?> c=obj.getClass();
        if(VoiceCompatibility.current().controller.equals(c.getName()))return obj;
        for(Class<?> cl=c;cl!=null && cl!=Object.class;cl=cl.getSuperclass()) {
            for(Field f:cl.getDeclaredFields()) {
                if(Modifier.isStatic(f.getModifiers()) || f.isSynthetic())continue;
                Class<?> declared=f.getType();
                if(declared.isPrimitive() || declared==String.class || declared.isArray()
                        || declared.isInterface() || declared.getName().startsWith("java.")
                        || declared.getName().startsWith("android."))continue;
                try{
                    f.setAccessible(true);Object value=f.get(obj);
                    if(value!=null) {
                        if(VoiceCompatibility.current().controller.equals(value.getClass().getName()))return value;
                        if(depth<2 && (value.getClass().getName().startsWith("com.tencent.mm")
                            || value.getClass().getName().startsWith(VoiceCompatibility.current().controllerPrefix))) {
                            Object nested=searchFields(value,depth+1,seen);
                            if(nested!=null)return nested;
                        }
                    }
                }catch(Throwable ignored){}
            }
        }
        return null;
    }

    private static Activity activity(Context ctx) {
        for(int n=0;ctx!=null && n<14;n++) {
            if(ctx instanceof Activity) return (Activity)ctx;
            if(ctx instanceof ContextWrapper)ctx=((ContextWrapper)ctx).getBaseContext();
            else break;
        }
        return null;
    }
    private static void log(String s) {Log.i(TAG,s);}
    private static void toast(Activity a,String m) {
        if(a!=null) MAIN.post(()->{try{Toast.makeText(a,m,Toast.LENGTH_LONG).show();}catch(Throwable ignored){}});
    }
}
