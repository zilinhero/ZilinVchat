package io.github.zilinhero.zilinvchat;
import java.time.Instant;
import java.util.TimeZone;
public final class ChatTimestampFormatSelfTest {
    static long t(String s){return Instant.parse(s).toEpochMilli();}
    static void check(String expected,String actual){if(!expected.equals(actual))throw new AssertionError(expected+" != "+actual);}
    public static void main(String[] args){
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Shanghai"));
        long now=t("2026-12-07T13:00:00Z");
        check("21:00:01",ChatTimestampFormat.format(t("2026-12-07T13:00:01Z"),now));
        check("12-06 23:59:59",ChatTimestampFormat.format(t("2026-12-06T15:59:59Z"),now));
        check("2025-12-07 21:00:00",ChatTimestampFormat.format(t("2025-12-07T13:00:00Z"),now));
        check("00:00:00",ChatTimestampFormat.format(t("2026-12-06T16:00:00Z"),now));
        check("21:00:01",String.join("|",ChatTimestampFormat.avatarLines("21:00:01")));
        check("12-06|23:59:59",String.join("|",ChatTimestampFormat.avatarLines("12-06 23:59:59")));
        check("2025-12-07|21:00:00",String.join("|",ChatTimestampFormat.avatarLines("2025-12-07 21:00:00")));
        check("21:00",ChatTimestampFormat.format(t("2026-12-07T13:00:59Z"),now,false));
        check("12-06 23:59",ChatTimestampFormat.format(t("2026-12-06T15:59:59Z"),now,false));
        check("2025-12-07 21:00",ChatTimestampFormat.format(t("2025-12-07T13:00:59Z"),now,false));
        check("00:00",ChatTimestampFormat.format(t("2026-12-06T16:00:00Z"),now,false));
        check("2025-12-07|21:00",String.join("|",ChatTimestampFormat.avatarLines("2025-12-07 21:00")));
        for(String instant:new String[]{"2026-12-07T13:00:59Z","2026-12-06T13:00:59Z","2025-12-07T13:00:59Z"}){
            check("21:00",ChatTimestampFormat.format(t(instant),now,false,false));
            check("21:00:59",ChatTimestampFormat.format(t(instant),now,true,false));
            check("21:00:59",String.join("|",ChatTimestampFormat.avatarLines(ChatTimestampFormat.format(t(instant),now,true,false))));
        }
        check("2025-12-07 21:00",ChatTimestampFormat.format(t("2025-12-07T13:00:59Z"),now,false,true));
        System.out.println("ChatTimestampFormatSelfTest OK");
    }
}
