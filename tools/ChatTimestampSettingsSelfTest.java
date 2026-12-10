package io.github.zilinhero.zilinvchat;
import android.content.SharedPreferences;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/** JVM config/mirroring checks; no Android layout or hook behavior is asserted. */
public final class ChatTimestampSettingsSelfTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    static SharedPreferences prefs(Map<String,Object> data){
        return (SharedPreferences)Proxy.newProxyInstance(SharedPreferences.class.getClassLoader(),new Class<?>[]{SharedPreferences.class},(proxy,m,a)->{
            switch(m.getName()){
                case "getBoolean": case "getInt":return data.getOrDefault((String)a[0],a[1]);
                case "edit":return Proxy.newProxyInstance(SharedPreferences.Editor.class.getClassLoader(),new Class<?>[]{SharedPreferences.Editor.class},(e,method,args)->{
                    if(method.getName().equals("putBoolean") || method.getName().equals("putInt")){data.put((String)args[0],args[1]);return e;}
                    throw new UnsupportedOperationException(method.getName());
                });
                default:throw new UnsupportedOperationException(m.getName());
            }
        });
    }
    public static void main(String[] args){
        Map<String,Object> data=new HashMap<>();SharedPreferences p=prefs(data);
        ChatTimestampSettings s=ChatTimestampSettings.read(p,false);
        check(!s.exact && s.nativeTime && s.seconds && !s.top && s.level==0 && s.gap==1 && s.showDate && !s.needsHook(),"defaults");
        data.put(ChatTimestampSettings.EXACT,true);
        s=ChatTimestampSettings.read(p,false);check(s.exact && s.nativeTime,"upgrade preserves exact and restores native");
        for(boolean exact:new boolean[]{false,true})for(boolean nativeTime:new boolean[]{false,true})
            for(boolean seconds:new boolean[]{false,true})for(boolean top:new boolean[]{false,true})for(int level=0;level<3;level++)
            for(int gap=0;gap<3;gap++)for(boolean date:new boolean[]{false,true}){
                data.put(ChatTimestampSettings.EXACT,exact);data.put(ChatTimestampSettings.NATIVE,nativeTime);
                data.put(ChatTimestampSettings.GAP,gap);data.put(ChatTimestampSettings.DATE,date);
                data.put(ChatTimestampSettings.SECONDS,seconds);data.put(ChatTimestampSettings.TOP,top);data.put(ChatTimestampSettings.LEVEL,level);
                Map<String,Object> remote=new HashMap<>();SharedPreferences r=prefs(remote);
                ChatTimestampSettings.mirror(p,r.edit());s=ChatTimestampSettings.read(r,false);
                check(s.exact==exact && s.nativeTime==nativeTime && s.seconds==seconds && s.top==top && s.level==level && s.gap==gap && s.showDate==date,"mirror all 288 combinations");
                check(s.needsHook()==(exact || !nativeTime),"hook gating");
                ChatTimestampSettings old=ChatTimestampSettings.read(r,true);
                check(old.exact==exact && old.nativeTime!=exact && old.seconds && !old.top && old.gap==1 && old.showDate && old.tint(false,123)==123,"legacy fallback");
            }
        data.put(ChatTimestampSettings.LEVEL,999);check(ChatTimestampSettings.read(p,false).level==0,"invalid level");
        data.put(ChatTimestampSettings.GAP,999);check(ChatTimestampSettings.read(p,false).gap==1,"invalid gap");
        check(ChatTimestampStyle.gapDp(0)==0 && ChatTimestampStyle.gapDp(1)==2 && ChatTimestampStyle.gapDp(2)==6 && ChatTimestampStyle.gapDp(-1)==2,"gap levels");
        check(ChatTimestampStyle.color(false,0)==0xffb0b0b0 && ChatTimestampStyle.color(false,1)==0xff888888 && ChatTimestampStyle.color(false,2)==0xff555555,"light palette");
        check(ChatTimestampStyle.color(true,0)==0xff777777 && ChatTimestampStyle.color(true,1)==0xffa0a0a0 && ChatTimestampStyle.color(true,2)==0xffcccccc,"dark palette");
        System.out.println("ChatTimestampSettingsSelfTest OK (288 combinations)");
    }
}
