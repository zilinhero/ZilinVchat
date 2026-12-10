package io.github.zilinhero.zilinvchat;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.os.Bundle;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.io.File;
import java.util.Map;

/** Main-process diagnostic observations only. Never selects or changes a business hook. */
final class RuntimeDiagnostics {
    static final String VERSION = "4.3.1";
    static final String TAG = "ZilinVchat";
    static final String[] FEATURES = {"HIDE_ME","FLOATING_NAV","WXID_PROFILE","ORIGINAL_IMAGE",
            "CHAT_LIST","GALLERY_LIMIT","VOICE_SPEED","VIDEO_SPEED","READ_ALL","BLOCK_TYPING",
            "VOICE_FORWARD","VOICE_DURATION","ANTI_REVOKE","CHAT_EXPORT","PRIORITY_CHAT"};
    private final ConcurrentHashMap<String,String> states = new ConcurrentHashMap<>();
    private final AtomicBoolean started = new AtomicBoolean();
    private final AtomicBoolean queued = new AtomicBoolean();
    private final RuntimeProbe probe = new RuntimeProbe();
    private static volatile RuntimeDiagnostics active;
    private volatile SharedPreferences diagnosticPrefs;
    private volatile ScheduledThreadPoolExecutor worker;
    private volatile long lastWriteElapsed;
    private boolean loggedStartup;
    static void attach(RuntimeDiagnostics d) { active=d; }
    static void event(RuntimeProbe.Event event) {
        try { RuntimeDiagnostics d=active; if(d!=null){d.probe.record(event);d.schedule();} } catch(Throwable ignored) { }
    }
    static void revokeReason(String reason) {
        try {
            RuntimeProbe.Event e;
            switch(reason){
                case "db_not_captured":e=RuntimeProbe.Event.REVOKE_DB_MISSING;break;
                case "original_missing":e=RuntimeProbe.Event.REVOKE_ORIGINAL_MISSING;break;
                case "query_failed":e=RuntimeProbe.Event.REVOKE_QUERY_FAILED;break;
                case "target_id_unavailable":e=RuntimeProbe.Event.REVOKE_TARGET_ID_MISSING;break;
                default:e=RuntimeProbe.Event.REVOKE_DIRECTION_UNVERIFIED;
            }
            event(e);
        }catch(Throwable ignored){}
    }
    private void schedule() {
        ScheduledThreadPoolExecutor w=worker;
        if(w==null || !queued.compareAndSet(false,true)) return;
        try {
            long delay=Math.max(0,2000-(SystemClock.elapsedRealtime()-lastWriteElapsed));
            w.schedule(()->{queued.set(false);lastWriteElapsed=SystemClock.elapsedRealtime();write(context,diagnosticPrefs);},delay,TimeUnit.MILLISECONDS);
        } catch(Throwable ignored) { queued.set(false); }
    }
    // A filesystem marker only, never evidence that a patch is loaded (or absent).
    private static String hotUpdateMarker(Context ctx) {
        try {
            File directory=new File(ctx.getApplicationInfo().dataDir,"tinker");
            return directory.isDirectory()?"tinker_dir_present":"tinker_dir_not_observed";
        } catch(Throwable ignored){return "marker_check_error";}
    }
    private final long startupElapsed = SystemClock.elapsedRealtime();
    volatile String fingerprint = "unavailable", fingerprintError = "none", adapter = "UNKNOWN", route = "BLOCKED";
    volatile String routeState = "not_evaluated", uiHook = "not_observed";
    volatile Context context;

    void state(String feature, String state) {
        for (String f : FEATURES) if (f.equals(feature)) { states.put(f,state); schedule(); return; }
    }
    // Accept only fixed status tokens, never retain arbitrary log strings or exception messages.
    void observe(String tag, String message) {
        if (message.startsWith("COMPAT_FEATURE id=")) {
            String[] parts = message.split(" ", 4);
            if (parts.length >= 3 && parts[2].startsWith("state="))
                state(parts[1].substring(3),parts[2].substring(6));
        } else if (message.startsWith("COMPAT_UI_HOOK status=installed") || message.startsWith("CN_COMPAT_READY") || message.equals("HOOK_OK Activity.onPostResume")) uiHook="installed";
        else if (message.startsWith("COMPAT_UI_HOOK status=failed") || message.startsWith("CN3_UI_FAILED") || message.equals("HOOK_FAILED Activity.onPostResume")) uiHook="failed";
        else if (message.startsWith("COMPAT_UI_GATE status=blocked") || message.startsWith("CN3_GATE status=blocked")) routeState="prefs_unavailable";
        else if (message.startsWith("VOICE_DEFAULT_SPEED INSTALL")) state("VOICE_SPEED",message.equals("VOICE_DEFAULT_SPEED INSTALL OK")?"hook_installed":"install_error");
        else if (message.startsWith("VIDEO_DEFAULT_SPEED INSTALL")) state("VIDEO_SPEED",message.equals("VIDEO_DEFAULT_SPEED INSTALL OK")?"hook_installed":"install_error");
        else if ("ZilinChatList".equals(tag)) {
            if (message.startsWith("ADAPTER_HOOK_OK") || message.startsWith("RECYCLER_BIND_HOOK_OK")) state("CHAT_LIST","hook_installed");
            else if (message.contains("HOOK_FAILED")) state("CHAT_LIST","install_error");
        }
        schedule();
    }
    void publish(Context ctx, SharedPreferences prefs) {
        if (ctx == null) return;
        diagnosticPrefs=prefs;
        if (!started.compareAndSet(false,true)) {schedule();return;}
        try {
            worker=new ScheduledThreadPoolExecutor(1,r->{Thread t=new Thread(r,"ZilinDiagnostics");t.setDaemon(true);return t;});
            worker.setKeepAliveTime(10,TimeUnit.SECONDS);
            worker.allowCoreThreadTimeOut(true);
            schedule();
        } catch (Throwable t) { Log.w(TAG,"DIAG_WORKER_FAILED kind="+t.getClass().getSimpleName()); }
    }
    private void write(Context ctx, SharedPreferences prefs) {
                try {
                    Bundle data = new Bundle();
                    data.putString("module",VERSION);
                    data.putString("user",Process.myUserHandle().toString());
                    data.putString("process","com.tencent.mm");
                    data.putString("pid",Integer.toString(Process.myPid()));
                    data.putString("startup_elapsed",Long.toString(startupElapsed));
                    data.putString("fingerprint",fingerprint);
                    data.putString("fingerprint_error",fingerprintError);
                    data.putString("adapter",adapter);
                    data.putString("route",route);
                    data.putString("route_state",routeState);
                    data.putString("ui_hook",uiHook);
                    data.putString("version_name","unavailable");
                    data.putString("version_code","unavailable");
                    data.putString("metadata_match","unknown");
                    try {
                        PackageInfo info = ctx.getPackageManager().getPackageInfo("com.tencent.mm",0);
                        data.putString("version_name",info.versionName==null?"unavailable":info.versionName);
                        data.putString("version_code",Long.toString(info.getLongVersionCode()));
                        if (!"UNKNOWN".equals(adapter)) data.putString("metadata_match",
                                WeChatCompatibility.resolve(fingerprint,info.versionName,info.getLongVersionCode()).name().equals(adapter)?"yes":"no");
                    } catch (Throwable t) { Log.w(TAG,"DIAG_PACKAGE_READ_FAILED kind="+t.getClass().getSimpleName()); }
                    data.putString("prefs",prefs==null?"unavailable":"opened");
                    if (prefs!=null) try {
                        // Read only a non-sensitive existing setting; opening is not proof of sync.
                        boolean mirrored = prefs.contains(FloatingNavSettings.KEY);
                        prefs.getBoolean(FloatingNavSettings.KEY,FloatingNavSettings.DEFAULT);
                        data.putString("prefs",mirrored?"readable_key_present":"readable_key_absent");
                    } catch (Throwable t) { data.putString("prefs","read_error"); }
                    for (String f:FEATURES) data.putString("feature_"+f,states.getOrDefault(f,"not_observed"));
                    data.putString("hot_update",hotUpdateMarker(ctx));
                    for(Map.Entry<String,String> e:probe.snapshot().entrySet()) data.putString(e.getKey(),e.getValue());
                    if(!loggedStartup){loggedStartup=true;
                    Log.i(TAG,"DIAG_BUILD module="+VERSION+" versionName="+data.getString("version_name")+" versionCode="+data.getString("version_code")+" fingerprint="+fingerprint+" fingerprintError="+fingerprintError+" adapter="+adapter+" metadataMatch="+data.getString("metadata_match")+" user="+data.getString("user"));
                    Log.i(TAG,"DIAG_RUNTIME process=com.tencent.mm route="+route+" state="+routeState+" prefs="+data.getString("prefs")+" uiHook="+uiHook+" hotUpdate="+data.getString("hot_update"));
                    for (String f:FEATURES) Log.i(TAG,"DIAG_FEATURE id="+f+" state="+data.getString("feature_"+f));
                    }
                    Log.i(TAG,"DIAG_FLOW voice="+data.getString("voice_last")+" revoke="+data.getString("revoke_last")+" reason="+data.getString("revoke_reason"));
                    try {
                        Bundle ack = ctx.getContentResolver().call(DiagnosticsBridge.URI,"publish",null,data);
                        Log.i(TAG,"DIAG_BRIDGE status="+(ack!=null&&ack.getBoolean("saved")?"saved":"not_acknowledged"));
                    } catch (Throwable t) { Log.w(TAG,"DIAG_BRIDGE status=failed kind="+t.getClass().getSimpleName()); }
                } catch (Throwable t) { Log.w(TAG,"DIAG_SNAPSHOT_FAILED kind="+t.getClass().getSimpleName()); }
    }
}
