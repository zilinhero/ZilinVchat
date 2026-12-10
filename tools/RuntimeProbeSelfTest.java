package io.github.zilinhero.zilinvchat;
import static io.github.zilinhero.zilinvchat.RuntimeProbe.Event.*;
import java.util.Map;
public final class RuntimeProbeSelfTest {
    private static void eq(String expected,String actual){if(!expected.equals(actual))throw new AssertionError(expected+" != "+actual);}
    public static void main(String[] args)throws Exception{
        RuntimeProbe p=new RuntimeProbe();
        eq("0",p.snapshot().get("event_VOICE_MENU_CLICK"));
        eq("not_observed",p.snapshot().get("voice_last"));
        p.record(VOICE_CORE_INSTALLED);p.record(VOICE_MENU_CLICK);p.record(VOICE_SOURCE_MISSING);
        eq("VOICE_SOURCE_MISSING",p.snapshot().get("voice_last"));
        p.record(VOICE_MENU_CLICK);p.record(VOICE_SOURCE_READY);p.record(VOICE_PICKER_SELECTED);p.record(VOICE_UPLOAD_HIT);p.record(VOICE_PAYLOAD_SUBMITTED);
        eq("2",p.snapshot().get("event_VOICE_MENU_CLICK"));eq("VOICE_PAYLOAD_SUBMITTED",p.snapshot().get("voice_last"));
        p.record(REVOKE_HOOK_INSTALLED);p.record(REVOKE_CALLBACK);p.record(REVOKE_UNKNOWN);p.record(REVOKE_DB_MISSING);
        eq("REVOKE_UNKNOWN",p.snapshot().get("revoke_last"));eq("REVOKE_DB_MISSING",p.snapshot().get("revoke_reason"));
        p.record(REVOKE_CALLBACK);p.record(REVOKE_BLOCKED);
        eq("2",p.snapshot().get("event_REVOKE_CALLBACK"));eq("REVOKE_BLOCKED",p.snapshot().get("revoke_last"));eq("not_observed",p.snapshot().get("revoke_reason"));
        eq("VOICE_PAYLOAD_SUBMITTED",p.snapshot().get("voice_last"));
        Map<String,String> old=p.snapshot();p.record(REVOKE_SELF);eq("REVOKE_BLOCKED",old.get("revoke_last"));
        Thread a=new Thread(()->{for(int i=0;i<10000;i++)p.record(VOICE_POPUP_MATCH);});Thread b=new Thread(()->{for(int i=0;i<10000;i++)p.record(VOICE_POPUP_MATCH);});a.start();b.start();a.join();b.join();
        eq("20000",p.snapshot().get("event_VOICE_POPUP_MATCH"));
        for(int i=0;i<1000005;i++)p.record(VOICE_UPLOAD_HIT);eq("1000000",p.snapshot().get("event_VOICE_UPLOAD_HIT"));
        eq("0",new RuntimeProbe().snapshot().get("event_VOICE_MENU_CLICK"));
        eq(Integer.toString(RuntimeProbe.Event.values().length+3),Integer.toString(p.snapshot().size()));
        System.out.println("PASS runtime probe: initial, stages, cumulative counts, unknown direction, independent flows, snapshot copy, concurrent counts, saturation, new process");
    }
}
