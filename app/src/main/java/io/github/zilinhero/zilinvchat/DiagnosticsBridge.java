package io.github.zilinhero.zilinvchat;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import android.os.SystemClock;

/** Write-only IPC from the same-space WeChat UID. One bounded process snapshot, no chat data. */
public final class DiagnosticsBridge extends ContentProvider {
    static final Uri URI = Uri.parse("content://io.github.zilinhero.zilinvchat.diagnostics");
    static final String STORE = "zilin_runtime_diagnostics_v1";
    static final String[] FIELDS = {"module","user","process","pid","startup_elapsed","fingerprint","fingerprint_error",
            "adapter","route","route_state","ui_hook","version_name","version_code","metadata_match","prefs","hot_update"};
    @Override public boolean onCreate(){return true;}
    @Override public Bundle call(String method,String arg,Bundle extras){
        Context c=getContext();
        if(c==null || !"com.tencent.mm".equals(getCallingPackage())) throw new SecurityException("WeChat only");
        try { if(c.getPackageManager().getApplicationInfo("com.tencent.mm",0).uid!=Binder.getCallingUid()) throw new SecurityException("UID mismatch"); }
        catch(android.content.pm.PackageManager.NameNotFoundException e){throw new SecurityException("Unknown caller");}
        if(!"publish".equals(method)||extras==null) throw new IllegalArgumentException("Unsupported method");
        SharedPreferences store=c.getSharedPreferences(STORE,Context.MODE_PRIVATE);
        synchronized(DiagnosticsBridge.class){
            SharedPreferences.Editor ed=store.edit().clear();
            for(String key:FIELDS) ed.putString(key,clean(key,extras.getString(key)));
            for(String f:RuntimeDiagnostics.FEATURES) ed.putString("feature_"+f,clean("feature_"+f,extras.getString("feature_"+f)));
            for(RuntimeProbe.Event e:RuntimeProbe.Event.values()) {
                String key="event_"+e.name(), value=extras.getString(key);
                ed.putString(key,value!=null&&value.matches("[0-9]{1,7}")?value:"unavailable");
            }
            for(String key:new String[]{"voice_last","revoke_last","revoke_reason"}) {
                String value=extras.getString(key);boolean valid="not_observed".equals(value);
                if(value!=null)for(RuntimeProbe.Event e:RuntimeProbe.Event.values())if(e.name().equals(value)){valid=true;break;}
                ed.putString(key,valid?value:"unavailable");
            }
            ed.putLong("received_wall",System.currentTimeMillis()).putLong("received_elapsed",SystemClock.elapsedRealtime());
            Bundle result=new Bundle();result.putBoolean("saved",ed.commit());return result;
        }
    }
    private static String clean(String key,String value){
        if(value==null||value.length()>100)return "unavailable";
        if("fingerprint".equals(key))return value.matches("[a-f0-9]{64}")?value:"unavailable";
        if("user".equals(key))return value.matches("UserHandle\\{[0-9]+\\}")?value:"unavailable";
        return value.matches("[A-Za-z0-9_.-]+")?value:"unavailable";
    }
    @Override public Cursor query(Uri u,String[] p,String s,String[] a,String o){throw new SecurityException("No query");}
    @Override public String getType(Uri u){return null;}
    @Override public Uri insert(Uri u,ContentValues v){throw new SecurityException("No insert");}
    @Override public int delete(Uri u,String s,String[] a){throw new SecurityException("No delete");}
    @Override public int update(Uri u,ContentValues v,String s,String[] a){throw new SecurityException("No update");}
}
