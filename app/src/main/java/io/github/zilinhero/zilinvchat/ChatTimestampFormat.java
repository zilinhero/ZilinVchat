package io.github.zilinhero.zilinvchat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
/** Compact, local time, preserving the date on historical messages. */
final class ChatTimestampFormat {
    private ChatTimestampFormat(){}
    static String[] avatarLines(String formatted){return formatted.split(" ",2);}
    static String format(long time,long now){
        return format(time,now,true);
    }
    static String format(long time,long now,boolean seconds){
        return format(time,now,seconds,true);
    }
    static String format(long time,long now,boolean seconds,boolean showDate){
        if(!showDate)return new SimpleDateFormat(seconds?"HH:mm:ss":"HH:mm",Locale.ROOT).format(new Date(time));
        Calendar a=Calendar.getInstance(),b=Calendar.getInstance();a.setTimeInMillis(time);b.setTimeInMillis(now);
        boolean year=a.get(Calendar.YEAR)==b.get(Calendar.YEAR);
        String clock=seconds?"HH:mm:ss":"HH:mm";
        String pattern=year && a.get(Calendar.DAY_OF_YEAR)==b.get(Calendar.DAY_OF_YEAR)?clock:year?"MM-dd "+clock:"yyyy-MM-dd "+clock;
        return new SimpleDateFormat(pattern,Locale.ROOT).format(new Date(time));
    }
}
