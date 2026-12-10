package io.github.zilinhero.zilinvchat;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/** User-initiated local export of the exact selected chat voice; no network or sending. */
final class VoiceSave {
    static final String KEY="save_voice_file", TAG="ZilinVoiceSave";
    private static final String PATH=ExportPaths.VOICE;
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static final AtomicBoolean BUSY=new AtomicBoolean();
    private VoiceSave(){}
    static boolean enabled(SharedPreferences p){return p!=null&&p.getBoolean(KEY,false);}
    static boolean chatTarget(View v){
        if(!VoiceCompatibility.localAudioEnabled())return false;
        boolean row=false;
        for(int i=0;v!=null&&i<24;i++,v=v.getParent() instanceof View?(View)v.getParent():null){
            if(ChatTimestamp.row(v))row=true;
            if(row&&v.getId()==ChatBuildMapping.current().host&&"com.tencent.mm.ui.chatting.view.MMChattingListView".equals(v.getClass().getName()))return true;
        }
        return false;
    }
    static void save(Context context,Object message){
        if(!VoiceCompatibility.localAudioEnabled()||context==null||message==null||message!=VoiceMessageProbe.selectedVoiceMessage()||!valid(message))return;
        Object raw=field(message,"field_imgPath");
        final String key=raw instanceof String?((String)raw).trim():null;
        if(!VoiceSaveRules.validKey(key)){toast(context,"无法识别这条语音的文件标识");Log.i(TAG,"VOICE_SAVE_SKIP reason=invalid_key");return;}
        if(!BUSY.compareAndSet(false,true)){toast(context,"上一条语音正在保存");return;}
        Context app=context.getApplicationContext();if(app==null)app=context;
        final Context ctx=app;
        final File played=VoiceSourceFileBridgeProbe.forwardSource();
        final long started=System.currentTimeMillis();
        Log.i(TAG,"VOICE_SAVE_REQUEST direction="+(((Number)field(message,"field_isSend")).intValue()==1?"sent":"received"));
        try{
            new Thread(()->{
                try{
                    int duration=VoiceRelaySourceMetadata.durationMs(message);
                    VoiceLocalSource source=VoiceLocalSource.resolve(ctx,key,played,duration);
                    if(source==null){Log.i(TAG,"VOICE_SAVE_SKIP reason=source_or_codec_unavailable");toast(ctx,"未找到可识别的原始语音，请先播放后重试");return;}
                    Log.i(TAG,"VOICE_SAVE_SOURCE status=verified source="+(source.playback?"playback":"storage")+" codec="+source.codec);
                    write(ctx,source,started);
                    Log.i(TAG,"VOICE_SAVE_OK codec=wav");
                    toast(ctx,"已保存至 "+ExportPaths.VOICE+"（WAV）");
                }catch(Throwable t){Log.w(TAG,"VOICE_SAVE_FAILED kind="+t.getClass().getSimpleName()+" reason="+(t instanceof IOException && t.getMessage()!=null && t.getMessage().matches("[A-Za-z0-9_-]{1,80}")?t.getMessage():"decode_or_write"));toast(ctx,"保存 WAV 失败，原文件未修改");}
                finally{BUSY.set(false);}
            },"ZilinVchat-voice-save").start();
        }catch(Throwable t){BUSY.set(false);Log.w(TAG,"VOICE_SAVE_FAILED kind="+t.getClass().getSimpleName());toast(ctx,"无法启动语音保存");}
    }
    private static void write(Context ctx,VoiceLocalSource source,long started)throws IOException{
        ContentResolver resolver=ctx.getContentResolver();Uri uri=null;boolean committed=false;File pcm=null;
        try{
            String codec=source.codec;
            pcm=File.createTempFile("zilin_voice_",".pcm",ctx.getCacheDir());
            Log.i(TAG,"VOICE_SAVE_DECODE_START codec="+codec);
            int rate=source.decode(ctx,pcm);
            long size=pcm.length();Log.i(TAG,"VOICE_SAVE_DECODE_OK codec="+codec+" rate="+rate+" pcmBytes="+size);
            String name="voice_"+new SimpleDateFormat("yyyyMMdd_HHmmss_SSS",Locale.ROOT).format(new Date(started))+".wav";
            ContentValues values=new ContentValues();values.put(MediaStore.Downloads.DISPLAY_NAME,name);values.put(MediaStore.Downloads.MIME_TYPE,"audio/wav");values.put(MediaStore.Downloads.RELATIVE_PATH,PATH);values.put(MediaStore.Downloads.IS_PENDING,1);
            uri=resolver.insert(MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),values);if(uri==null)throw new IOException("insert_failed");
            long copied=0;
            try(FileInputStream in=new FileInputStream(pcm);OutputStream out=resolver.openOutputStream(uri,"w")){
                if(out==null)throw new IOException("open_failed");VoiceWavRules.header(out,rate,size);byte[] buffer=new byte[32768];int count;
                while((count=in.read(buffer))!=-1){copied+=count;if(copied>size)throw new IOException("pcm_changed");out.write(buffer,0,count);}out.flush();
            }
            if(copied!=size||pcm.length()!=size)throw new IOException("pcm_changed");
            ContentValues ready=new ContentValues();ready.put(MediaStore.Downloads.IS_PENDING,0);
            if(resolver.update(uri,ready,null,null)!=1)throw new IOException("publish_failed");committed=true;
        }finally{if(pcm!=null)pcm.delete();if(!committed&&uri!=null)try{resolver.delete(uri,null,null);}catch(Throwable ignored){}}
    }
    private static boolean valid(Object message){
        if(!VoiceCompatibility.current().message.equals(message.getClass().getName()))return false;
        Object type=field(message,"field_type"),direction=field(message,"field_isSend");
        return type instanceof Number&&((Number)type).intValue()==34&&direction instanceof Number&&(((Number)direction).intValue()==0||((Number)direction).intValue()==1);
    }
    private static Object field(Object obj,String name){
        for(Class<?> c=obj==null?null:obj.getClass();c!=null&&c!=Object.class;c=c.getSuperclass())try{Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(obj);}catch(NoSuchFieldException ignored){}catch(Throwable t){return null;}
        return null;
    }
    private static void toast(Context ctx,String msg){MAIN.post(()->{try{Toast.makeText(ctx,msg,Toast.LENGTH_SHORT).show();}catch(Throwable ignored){}});}
}
