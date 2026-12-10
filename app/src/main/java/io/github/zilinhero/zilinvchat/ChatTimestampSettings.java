package io.github.zilinhero.zilinvchat;

import android.content.SharedPreferences;

/** Immutable startup snapshot. Keep the original exact-time key for upgrades. */
final class ChatTimestampSettings {
    static final String EXACT="chat_exact_timestamp", NATIVE="chat_native_timestamp", SECONDS="chat_timestamp_seconds",
            TOP="chat_timestamp_top", LEVEL="chat_timestamp_level",
            GAP="chat_timestamp_gap", DATE="chat_timestamp_date";
    final boolean exact,nativeTime,seconds,top,legacy,showDate;
    final int level,gap;
    private ChatTimestampSettings(boolean exact,boolean nativeTime,boolean seconds,boolean top,int level,boolean legacy,int gap,boolean showDate){
        this.exact=exact;this.nativeTime=nativeTime;this.seconds=seconds;this.top=top;
        this.level=ChatTimestampStyle.level(level);this.legacy=legacy;
        this.gap=ChatTimestampStyle.gapLevel(gap);this.showDate=showDate;
    }
    static ChatTimestampSettings read(SharedPreferences p,boolean legacy){
        boolean exact=p!=null && p.getBoolean(EXACT,false);
        // Legacy snapshot retained for isolated compatibility tests; 8.0.80 uses custom settings.
        if(legacy)return new ChatTimestampSettings(exact,!exact,true,false,0,true,1,true);
        if(p==null)return new ChatTimestampSettings(false,true,true,false,0,false,1,true);
        return new ChatTimestampSettings(exact,p.getBoolean(NATIVE,true),p.getBoolean(SECONDS,true),
                p.getBoolean(TOP,false),p.getInt(LEVEL,0),false,p.getInt(GAP,1),p.getBoolean(DATE,true));
    }
    boolean needsHook(){return exact || !nativeTime;}
    static void mirror(SharedPreferences local,SharedPreferences.Editor remote){
        ChatTimestampSettings s=read(local,false);
        remote.putBoolean(EXACT,s.exact).putBoolean(NATIVE,s.nativeTime)
                .putBoolean(SECONDS,s.seconds).putBoolean(TOP,s.top).putInt(LEVEL,s.level).putInt(GAP,s.gap).putBoolean(DATE,s.showDate);
    }
    int tint(boolean night,int nativeColor){return legacy?nativeColor:ChatTimestampStyle.color(night,level);}
}
