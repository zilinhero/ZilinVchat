package io.github.zilinhero.zilinvchat;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Process;
import android.util.Log;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

/** Read-only settings UI. Fresh package scan and historical startup snapshot are deliberately separate. */
final class CompatibilityReportDialog {
    private static final String TAG = "ZilinVchat";
    private static final String NA = "unavailable";
    private static final String[] LABELS = {"隐藏我的页面入口","悬浮底部导航","好友 WXID","默认发送原图",
            "聊天列表美化","突破九图限制","语音倍速","视频倍速","全部已读","屏蔽正在输入",
            "语音转发","伪装语音时长","防撤回","聊天记录导出","重要会话提醒"};
    private CompatibilityReportDialog() {}

    static void show(MainActivity activity) {
        TextView text = new TextView(activity);
        int pad = (int)(20 * activity.getResources().getDisplayMetrics().density + .5f);
        text.setPadding(pad, pad, pad, pad);
        text.setTextColor(activity.inkColor());
        text.setTextSize(13);
        text.setLineSpacing(3, 1f);
        text.setTextIsSelectable(true);
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(text);
        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle("兼容性诊断")
                .setView(scroll).setPositiveButton("导出报告", null)
                .setNeutralButton("刷新", null).setNegativeButton("关闭", null).create();
        dialog.show();
        final String[] report = {null};
        Runnable refresh = () -> {
            report[0] = null;
            text.setText("正在读取本空间微信构建及最近运行记录…");
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setEnabled(false);
            new Thread(() -> {
                String result;
                try { result = collect(activity); }
                catch (Throwable t) {
                    result = "诊断读取失败：" + t.getClass().getSimpleName() + "\n请尝试刷新。";
                    Log.w(TAG,"DIAG_REPORT status=failed kind="+t.getClass().getSimpleName());
                }
                final String value = result;
                activity.runOnUiThread(() -> {
                    if (!dialog.isShowing() || activity.isFinishing() || activity.isDestroyed()) return;
                    report[0] = value;
                    text.setText(value); scroll.scrollTo(0,0);
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                    dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setEnabled(true);
                });
            }, "ZilinDiagnosticsReport").start();
        };
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> refresh.run());
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (report[0] == null) return;
            final String value=report[0];
            new AlertDialog.Builder(activity).setTitle("导出诊断报告").setItems(new String[]{"复制报告","保存 TXT 到 Logs"},(d,which)->{
                if(which==1){saveTxt(activity,value);return;}
            try {
                ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard == null) throw new IllegalStateException("clipboard");
                clipboard.setPrimaryClip(ClipData.newPlainText("ZilinVchat 兼容性诊断", value));
                Toast.makeText(activity,"已复制完整诊断报告",Toast.LENGTH_SHORT).show();
                Log.i(TAG,"DIAG_REPORT_COPY status=ok");
            } catch (RuntimeException e) {
                Toast.makeText(activity,"复制失败，可长按报告手动复制",Toast.LENGTH_SHORT).show();
                Log.w(TAG,"DIAG_REPORT_COPY status=failed");
            }
            }).show();
        });
        refresh.run();
    }

    private static void saveTxt(MainActivity activity,String report) {
        new Thread(()->{
            android.net.Uri uri=null;boolean saved=false;
            Context ctx=activity.getApplicationContext();
            try {
                android.content.ContentValues values=new android.content.ContentValues();
                values.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME,"ZilinVchat-Diagnostics-"+new SimpleDateFormat("yyyyMMdd-HHmmss-SSS",Locale.ROOT).format(new Date())+".txt");
                values.put(android.provider.MediaStore.MediaColumns.MIME_TYPE,"text/plain");
                values.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,ExportPaths.LOGS);
                values.put(android.provider.MediaStore.MediaColumns.IS_PENDING,1);
                uri=ctx.getContentResolver().insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,values);
                if(uri==null)throw new java.io.IOException("insert");
                try(java.io.OutputStream stream=ctx.getContentResolver().openOutputStream(uri,"w")){
                    if(stream==null)throw new java.io.IOException("stream");
                    stream.write(report.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                }
                values.clear();values.put(android.provider.MediaStore.MediaColumns.IS_PENDING,0);
                if(ctx.getContentResolver().update(uri,values,null,null)!=1)throw new java.io.IOException("publish");
                saved=true;
            }catch(Throwable ignored){if(uri!=null)try{ctx.getContentResolver().delete(uri,null,null);}catch(Throwable ignoredAgain){}}
            final boolean ok=saved;
            activity.runOnUiThread(()->Toast.makeText(ctx,ok?"已保存 TXT 至 "+ExportPaths.LOGS:"保存失败，请尝试复制报告",Toast.LENGTH_SHORT).show());
        },"ZilinDiagnosticsExport").start();
    }
    private static String collect(Context context) {
        String name = NA, code = NA, fp = NA, scan = "not_checked", error = "none";
        String user = Process.myUserHandle().toString();
        WeChatCompatibility.Adapter adapter = WeChatCompatibility.Adapter.UNKNOWN;
        try {
            PackageInfo pi = context.getPackageManager().getPackageInfo("com.tencent.mm",0);
            name = pi.versionName == null ? NA : pi.versionName;
            code = Long.toString(pi.getLongVersionCode());
            try {
                fp = WeChatBuildFingerprint.of(pi.applicationInfo.sourceDir,pi.applicationInfo.splitSourceDirs);
                adapter = WeChatCompatibility.resolve(fp, name, pi.getLongVersionCode());
                scan = adapter == WeChatCompatibility.Adapter.UNKNOWN ? "unknown_build" : "matched";
            } catch (Exception e) {
                scan = "fingerprint_error";
                String m = e.getMessage();
                if (m != null && m.matches("missing_base|missing_zip_metadata|incomplete_base|unmapped_split_dex|digest_unavailable")) error = m;
                else error = e.getClass().getSimpleName();
            }
        } catch (PackageManager.NameNotFoundException e) { scan = "package_not_found"; }
        catch (Exception e) { scan = "package_read_error"; error = e.getClass().getSimpleName(); }
        Map<String,?> snapshot = context.getSharedPreferences(DiagnosticsBridge.STORE,Context.MODE_PRIVATE).getAll();
        boolean present = snapshot.get("received_wall") instanceof Long && (Long)snapshot.get("received_wall") > 0;
        String match = DiagnosticSnapshotMatch.classify(present, RuntimeDiagnostics.VERSION, get(snapshot,"module"),
                user,get(snapshot,"user"),name,get(snapshot,"version_name"),code,get(snapshot,"version_code"),fp,get(snapshot,"fingerprint"));
        StringBuilder out = new StringBuilder("ZilinVchat 兼容性诊断\n");
        line(out,"模块版本",RuntimeDiagnostics.VERSION);
        line(out,"报告生成时间",date(System.currentTimeMillis()));
        line(out,"设备",Build.MANUFACTURER+" "+Build.MODEL);
        line(out,"Android",Build.VERSION.RELEASE+" (API "+Build.VERSION.SDK_INT+")");
        line(out,"当前空间",user);
        line(out,"设置端框架同步状态",((ModuleApp)context.getApplicationContext()).getStatus());
        out.append("\n【当前安装构建】\n");
        line(out,"微信版本",name); line(out,"VersionCode",code); line(out,"构建指纹",fp);
        line(out,"指纹读取错误",error); line(out,"构建识别",scanLabel(scan)+" ("+scan+")");
        line(out,"适配器",adapter.name()); line(out,"预期路由",WeChatCompatibility.routeFor(adapter).name());
        out.append("\n【最近微信运行快照】\n");
        line(out,"记录关联",matchLabel(match)+" ("+match+")");
        if (present) {
            line(out,"最近更新时间",date((Long)snapshot.get("received_wall")));
            line(out,"快照模块版本",get(snapshot,"module")); line(out,"快照空间",get(snapshot,"user"));
            line(out,"快照微信版本",get(snapshot,"version_name")); line(out,"快照 VersionCode",get(snapshot,"version_code"));
            line(out,"快照指纹",get(snapshot,"fingerprint")); line(out,"快照指纹错误",get(snapshot,"fingerprint_error"));
            line(out,"快照适配器",get(snapshot,"adapter")); line(out,"进程",get(snapshot,"process"));
            line(out,"注入证据","已收到该次微信运行报告（非实时状态）");
            line(out,"运行路由",get(snapshot,"route")); line(out,"路由状态",get(snapshot,"route_state"));
            line(out,"元数据匹配",get(snapshot,"metadata_match")); line(out,"远程配置读取",get(snapshot,"prefs"));
            line(out,"UI Hook",get(snapshot,"ui_hook")); line(out,"热更新目录线索",get(snapshot,"hot_update"));
            line(out,"进程 PID",get(snapshot,"pid"));
            out.append("\n【该次进程功能预检状态】\n");
            for (int i=0;i<RuntimeDiagnostics.FEATURES.length;i++) {
                String key=RuntimeDiagnostics.FEATURES[i], state=get(snapshot,"feature_"+key);
                line(out,LABELS[i],featureLabel(state)+" ("+state+")");
            }
            if("matched".equals(match)) {
                out.append("\n【语音转发运行观测】\n");
                line(out,"核心 Hook",count(snapshot,"VOICE_CORE_INSTALLED")>0?"已通过现有安装流程（不保证所有子 Hook 成功）":"尚无安装成功记录");
                line(out,"长按识别语音次数",get(snapshot,"event_VOICE_LONG_PRESS_VOICE_FOUND"));
                line(out,"语音菜单注入次数",get(snapshot,"event_VOICE_MENU_READY"));
                line(out,"模块转发按钮点击次数",get(snapshot,"event_VOICE_MENU_CLICK"));
                line(out,"原生上传 Hook 命中次数",get(snapshot,"event_VOICE_UPLOAD_HIT"));
                line(out,"本地载荷提交次数",get(snapshot,"event_VOICE_PAYLOAD_SUBMITTED"));
                line(out,"最近流程事件",get(snapshot,"voice_last"));
                for(RuntimeProbe.Event e:RuntimeProbe.Event.values())if(e.name().startsWith("VOICE_"))line(out,e.name(),get(snapshot,"event_"+e.name()));
                out.append("\n【防撤回运行观测】\n");
                line(out,"核心 Hook",count(snapshot,"REVOKE_HOOK_INSTALLED")>0?"已安装":count(snapshot,"REVOKE_HOOK_FAILED")+count(snapshot,"REVOKE_TARGET_MISSING")>0?"安装或发现失败":"尚无安装成功记录");
                line(out,"撤回回调命中次数",get(snapshot,"event_REVOKE_CALLBACK"));
                line(out,"主动拦截次数",get(snapshot,"event_REVOKE_BLOCKED"));
                line(out,"未知方向放行次数",get(snapshot,"event_REVOKE_UNKNOWN"));
                line(out,"最近处理结果",get(snapshot,"revoke_last"));line(out,"未知方向原因",get(snapshot,"revoke_reason"));
                for(RuntimeProbe.Event e:RuntimeProbe.Event.values())if(e.name().startsWith("REVOKE_"))line(out,e.name(),get(snapshot,"event_"+e.name()));
            } else out.append("\n当前安装与记录未确认一致，运行计数不展示；请重启微信后刷新。\n");
        } else out.append("尚未收到诊断记录。请确认模块已启用且作用域包含本空间微信，彻底结束微信进程后重新打开，再返回此页刷新。没有记录不等于模块未注入。\n");
        out.append("\n说明：报告仅包含本空间安装信息及最近一次进程快照；不能证明微信当前仍在运行。构建指纹是 ZIP 元数据摘要，不是整个 APK 的 SHA-256。计数为该进程累计观察次数（同一次操作可能多次触发），0 表示尚未观察到，不代表失效。语音 PAYLOAD_SUBMITTED 仅代表本地载荷替换成功、准备交给原生上传流程，不证明对端收到；防撤回 BLOCKED 表示回调选择拦截，不证明界面最终状态。热更新目录仅是线索，不能证明补丁已加载或不存在。报告不含聊天内容、联系人或账号标识，不会自动上传。\n");
        Log.i(TAG,"DIAG_REPORT status=ready current="+scan+" snapshot="+match);
        return out.toString();
    }
    private static int count(Map<String,?> m,String key){try{return Integer.parseInt(get(m,"event_"+key));}catch(NumberFormatException ignored){return 0;}}
    private static String get(Map<String,?> m,String key) { Object v=m.get(key); return v instanceof String?(String)v:NA; }
    private static void line(StringBuilder b,String label,String value) { b.append(label).append('：').append(value).append('\n'); }
    private static String date(long ms) { return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z",Locale.ROOT).format(new Date(ms)); }
    private static String scanLabel(String s) {
        switch(s){case "matched":return "已匹配";case "unknown_build":return "未知构建，增强 Hook 不开放";case "fingerprint_error":return "指纹读取失败";case "package_not_found":return "本空间未找到微信";default:return "无法确认";}
    }
    private static String matchLabel(String s) {
        switch(s){case "matched":return "与当前安装构建和模块版本一致（历史快照）";case "stale":return "与当前安装信息不一致，请重启微信";case "unverified":return "无法核对当前安装构建，以下仅为历史记录";default:return "无启动记录";}
    }
    private static String featureLabel(String s) {
        switch(s){case "preflight_ready":return "启动预检通过";case "hook_installed":return "Hook 已安装";case "disabled":return "未启用";case "disabled_or_unavailable":return "未启用或不可用";case "install_error":return "安装错误";case "not_observed":return "未观测";case "configured_enabled":return "设置开启";case "configured_disabled":return "设置关闭";default:return "状态未确认";}
    }
}
