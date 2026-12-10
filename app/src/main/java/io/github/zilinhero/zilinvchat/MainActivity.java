package io.github.zilinhero.zilinvchat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

/** Two-level native settings UI; existing preference keys and sync contract are retained. */
public final class MainActivity extends Activity {
    private static final String[] PAGES = {"界面美化", "聊天增强", "播放增强", "聊天隐私", "重要会话提醒", "聊天记录导出", "关于 ZilinVchat", "消息时间自定义"};
    private static final String[] DESCRIPTIONS = {"我的页面、悬浮导航、聊天列表", "图片、语音转发、全部已读、WXID", "语音与视频默认倍速", "正在输入、防止撤回", "提醒周期、振动、名单管理", "本地聊天记录、TXT 导出", "版本信息、桌面图标、支持开发"};
    private int INK, SUBTLE, ACCENT, CARD, BACKGROUND, LINE;
    private boolean night;
    private SharedPreferences prefs;
    private LinearLayout root, base;
    private ScrollView scroll;
    private TextView connection, compatCard;
    private Button retry;
    private Switch launcherIconSwitch, usageStatsSwitch;
    private int page = -1;
    private String compatTitle = "正在识别本空间微信版本…";
    private String compatSummary = "";
    private String compatDetails = "尚未完成识别。";
    private boolean compatKnown;
    private boolean compatFinished;
    private int compatGeneration;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        INK = night ? Color.rgb(235,238,237) : Color.rgb(26,35,40);
        SUBTLE = night ? Color.rgb(166,175,173) : Color.rgb(107,117,122);
        ACCENT = night ? Color.rgb(48,200,126) : Color.rgb(7,164,86);
        CARD = night ? Color.rgb(35,39,39) : Color.WHITE;
        BACKGROUND = night ? Color.rgb(20,23,23) : Color.rgb(244,246,245);
        LINE = night ? Color.rgb(57,63,62) : Color.rgb(237,240,239);
        prefs = getSharedPreferences(HideSettings.LOCAL_PREFS, MODE_PRIVATE);
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);
        getWindow().getDecorView().setSystemUiVisibility(night ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        if (state != null) page = state.getInt("settings_page", -1);
        if (page < -1 || page >= PAGES.length) page = -1;
        showPage(page);
    }

    @Override protected void onResume() {
        super.onResume();
        if (launcherIconSwitch != null) bindLauncherIconSwitch(launcherIconSwitch);
        if (usageStatsSwitch != null) bindUsageStatsSwitch(usageStatsSwitch);
        try { UsageStatsReporter.request(this, false); } catch (RuntimeException ignored) { }
        identifyWeChat();
    }
    @Override protected void onSaveInstanceState(Bundle out) {
        out.putInt("settings_page", page);
        super.onSaveInstanceState(out);
    }
    @Override public void onBackPressed() {
        if (page == 7) showPage(1); else if (page != -1) showPage(-1); else super.onBackPressed();
    }
    @Override protected void onStart() {
        super.onStart();
        ((ModuleApp)getApplication()).setCurrentActivity(this);
    }
    @Override protected void onStop() {
        ((ModuleApp)getApplication()).clearCurrentActivity(this);
        super.onStop();
    }
    int inkColor() { return INK; }
    int subtleColor() { return SUBTLE; }
    int accentColor() { return ACCENT; }
    int cardColor() { return CARD; }
    int lineColor() { return LINE; }

    private void showPage(int next) {
        page = next;
        connection = null; retry = null; compatCard = null; launcherIconSwitch = null; usageStatsSwitch = null;
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BACKGROUND);
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                int bottom = Math.max(bars.bottom, insets.getInsets(WindowInsets.Type.ime()).bottom);
                v.setPadding(bars.left, bars.top, bars.right, bottom);
                return insets;
            });
        }
        if (page >= 0) {
            LinearLayout toolbar = new LinearLayout(this);
            toolbar.setGravity(Gravity.CENTER_VERTICAL);
            toolbar.setPadding(dp(12),0,dp(16),0);
            TextView back = makeText("‹", 34, INK, Typeface.NORMAL);
            back.setGravity(Gravity.CENTER); back.setContentDescription(page==7?"返回聊天增强":"返回设置首页");
            toolbar.addView(back,new LinearLayout.LayoutParams(dp(48),dp(52)));
            back.setOnClickListener(v -> showPage(page==7?1:-1));
            toolbar.addView(makeText(PAGES[page],20,INK,Typeface.BOLD),new LinearLayout.LayoutParams(0,-2,1));
            root.addView(toolbar,new LinearLayout.LayoutParams(-1,dp(56)));
        }
        scroll = new ScrollView(this); scroll.setFillViewport(true);
        base = new LinearLayout(this); base.setOrientation(LinearLayout.VERTICAL);
        base.setPadding(dp(16),dp(page == -1 ? 16 : 4),dp(16),dp(22));
        base.setFocusableInTouchMode(true);
        scroll.addView(base,new ScrollView.LayoutParams(-1,-2));
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        switch (page) {
            case 0: appearance(); break;
            case 1: chat(); break;
            case 2: playback(); break;
            case 3: privacy(); break;
            case 4: PriorityChatPanel.append(this,base,prefs); break;
            case 5: exportSettings(); break;
            case 6: about(); break;
            case 7: timestampSettings(); break;
            default: home(); break;
        }
        if ((page >= 0 && page <= 5 && page != 4) || page==7) note(base,"修改设置后重启微信生效。");
        if (page != 6) addConnection();
        setContentView(root);
        root.requestApplyInsets();
        base.requestFocus();
    }

    private void identifyWeChat() {
        final int generation = ++compatGeneration;
        new Thread(() -> {
            String title, summary, details; boolean known = false;
            try {
                android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo("com.tencent.mm",0);
                String fp = WeChatBuildFingerprint.of(pi.applicationInfo.sourceDir,pi.applicationInfo.splitSourceDirs);
                WeChatCompatibility.Adapter a = WeChatCompatibility.resolve(fp,pi.versionName,pi.getLongVersionCode());
                boolean cn = a == WeChatCompatibility.Adapter.CN_8080;
                boolean oem = a == WeChatCompatibility.Adapter.OEM_8080;
                known = a != WeChatCompatibility.Adapter.UNKNOWN;
                title = "微信 " + pi.versionName + " (" + pi.getLongVersionCode() + ")";
                summary = oem ? "已匹配 OEM 版 8.0.80" : cn ? "已匹配国内 / 官网版 8.0.80" : known ? "已匹配适配版本" : "尚未适配，增强功能已暂停";
                details = "本空间" + title + "\n适配器：" + a.name() + "\n" + (known
                    ? "构建指纹已匹配；功能支持及实际运行状态以当前适配器和运行日志为准。"
                    : "未知构建：增强 Hook 暂停，原有设置保留。") + "\n\n构建指纹：\n" + fp;
            } catch (Throwable t) {
                title = "本空间微信无法识别"; summary = "请确认微信已安装"; details = "未能读取本空间微信构建信息，请确认安装后重新打开设置。";
            }
            final String t = title, s = summary, d = details; final boolean k = known;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed() || generation != compatGeneration) return;
                compatTitle=t; compatSummary=s; compatDetails=d; compatKnown=k; compatFinished=true;
                updateCompatCard();
            });
        },"ZilinCompatSettings").start();
    }
    private void updateCompatCard() {
        if (compatCard == null) return;
        compatCard.setText(compatTitle + (compatSummary.isEmpty() ? "" : "\n" + compatSummary));
        compatCard.setTextColor(!compatFinished ? INK : compatKnown ? ACCENT : (night ? 0xffffb86a : 0xffa85a00));
    }
    private void compatibilityDialog() {
        CompatibilityReportDialog.show(this);
    }
    private void home() {
        base.addView(makeText("ZilinVchat",28,INK,Typeface.BOLD));
        TextView motto=makeText("Make WeChat Yours. · v" + RuntimeDiagnostics.VERSION,13,SUBTLE,Typeface.NORMAL);
        motto.setPadding(0,dp(2),0,dp(14)); base.addView(motto);
        LinearLayout status = group(base);
        compatCard = makeText(compatTitle,15,INK,Typeface.NORMAL);
        compatCard.setLineSpacing(dp(4),1f); compatCard.setPadding(dp(14),dp(10),dp(8),dp(10));
        LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);
        r.addView(compatCard,new LinearLayout.LayoutParams(0,-2,1));
        TextView arrow=makeText("›",24,SUBTLE,Typeface.NORMAL);arrow.setPadding(0,0,dp(14),0);r.addView(arrow);
        status.addView(r,new LinearLayout.LayoutParams(-1,-2));r.setOnClickListener(v->compatibilityDialog()); updateCompatCard();
        LinearLayout categories=group(base);
        for(int i=0;i<6;i++){final int dest=i; action(categories,PAGES[i],DESCRIPTIONS[i],()->showPage(dest));}
        action(group(base),PAGES[6],DESCRIPTIONS[6],()->showPage(6));
    }
    private void addConnection() {
        connection=makeText("",12,SUBTLE,Typeface.NORMAL); connection.setGravity(Gravity.CENTER);connection.setPadding(0,dp(10),0,dp(4));base.addView(connection);
        retry=new Button(this);retry.setText("重新同步设置");retry.setAllCaps(false);retry.setOnClickListener(v->sync());base.addView(retry,new LinearLayout.LayoutParams(-1,-2));
        updateConnectionStatus(((ModuleApp)getApplication()).getStatus());
    }
    void updateConnectionStatus(String message) {
        if(connection==null)return;
        boolean ok=message!=null && message.startsWith("已同步到框架");
        connection.setText(ok ? "设置已同步到框架" : message);
        connection.setVisibility(ok && page >= 0 && page != 6 ? View.GONE : View.VISIBLE);
        connection.setTextColor(ok ? SUBTLE : (night ? 0xffffb86a : 0xffa85a00));
        if(retry!=null) retry.setVisibility(page==6 || !ok ? View.VISIBLE : View.GONE);
    }
    private boolean sync(){return ((ModuleApp)getApplication()).sync();}
    private LinearLayout group(LinearLayout parent) {
        LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setBackground(makeBg(CARD,dp(13)));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(10);parent.addView(card,lp);return card;
    }
    private LinearLayout section(String name){TextView title=makeText(name,14,SUBTLE,Typeface.BOLD);title.setPadding(dp(4),dp(7),0,dp(7));base.addView(title);return group(base);}
    private void divider(LinearLayout parent){if(parent.getChildCount()==0)return;View line=new View(this);line.setBackgroundColor(LINE);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(1));lp.leftMargin=dp(14);lp.rightMargin=dp(14);parent.addView(line,lp);}
    private LinearLayout row(LinearLayout parent){divider(parent);LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setMinimumHeight(dp(52));row.setPadding(dp(14),dp(8),dp(14),dp(8));parent.addView(row,new LinearLayout.LayoutParams(-1,-2));return row;}
    private void labels(LinearLayout row,String title,String desc){LinearLayout labels=new LinearLayout(this);labels.setOrientation(LinearLayout.VERTICAL);labels.addView(makeText(title,16,INK,Typeface.NORMAL));if(desc!=null&&!desc.isEmpty()){TextView d=makeText(desc,12,SUBTLE,Typeface.NORMAL);d.setPadding(0,dp(2),0,0);labels.addView(d);}row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));}
    private void action(LinearLayout parent,String title,String desc,Runnable click){LinearLayout r=row(parent);labels(r,title,desc);r.addView(makeText("›",24,SUBTLE,Typeface.NORMAL));r.setOnClickListener(v->click.run());}
    private Switch toggle(LinearLayout parent,String title,String desc,String key,boolean initial){
        LinearLayout r=row(parent);labels(r,title,desc);Switch s=new Switch(this);s.setContentDescription(title);s.setChecked(initial);
        s.setThumbTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{ACCENT,night?0xffa9b2af:0xffeeeeee}));
        r.addView(s);r.setOnClickListener(v->s.setChecked(!s.isChecked()));
        s.setOnCheckedChangeListener((b,on)->{prefs.edit().putBoolean(key,on).apply();sync();});return s;
    }
    private LinearLayout tuning(LinearLayout parent){LinearLayout block=new LinearLayout(this);block.setOrientation(LinearLayout.VERTICAL);block.setPadding(dp(14),dp(10),dp(14),dp(8));parent.addView(block,new LinearLayout.LayoutParams(-1,-2));return block;}
    private void dependent(Switch parent,LinearLayout block,String key){block.setVisibility(parent.isChecked()?View.VISIBLE:View.GONE);parent.setOnCheckedChangeListener((b,on)->{prefs.edit().putBoolean(key,on).apply();block.setVisibility(on?View.VISIBLE:View.GONE);sync();});}
    private void note(LinearLayout parent,String msg){TextView t=makeText(msg,12,SUBTLE,Typeface.NORMAL);t.setPadding(dp(4),dp(3),dp(4),dp(8));parent.addView(t);}
    private void reset(LinearLayout parent,String title,Runnable click){Button b=new Button(this);b.setAllCaps(false);b.setText(title);b.setOnClickListener(v->click.run());parent.addView(b,new LinearLayout.LayoutParams(-1,-2));}
    private void resetFeedback(){boolean ok=sync();Toast.makeText(this,ok?"已恢复默认；重启微信生效":"已保存，等待框架同步",Toast.LENGTH_SHORT).show();}
    private void appearance(){
        LinearLayout me=section("我的页面");
        for(int i=0;i<HideSettings.KEYS.length;i++)toggle(me,"隐藏"+HideSettings.TITLES[i],null,HideSettings.KEYS[i],HideSettings.enabled(prefs,i));
        note(base,"仅影响「我的」页面，不影响发现页。");
        LinearLayout nav=section("底部导航");
        Switch navOn=toggle(nav,"悬浮底部导航",null,FloatingNavSettings.KEY,FloatingNavSettings.enabled(prefs));
        LinearLayout tune=tuning(nav);
        addReadAllSlider(tune,"大小","悬浮导航大小",FloatingNavSettings.KEY_SCALE_PERCENT,FloatingNavSettings.MIN_SCALE_PERCENT,FloatingNavSettings.MAX_SCALE_PERCENT,FloatingNavSettings.scalePercent(prefs),"%");
        addReadAllSlider(tune,"整体不透明度","悬浮导航整体不透明度",FloatingNavSettings.KEY_ALPHA_PERCENT,FloatingNavSettings.MIN_ALPHA_PERCENT,FloatingNavSettings.MAX_ALPHA_PERCENT,FloatingNavSettings.alphaPercent(prefs),"%");
        action(tune,"导航栏外观",NavAppearance.LABELS[NavAppearanceSettings.read(prefs).preset],()->NavAppearanceEditor.show(this,prefs,night,()->showPage(0)));
        note(tune,"整体不透明度 0% 完全不可见，过大尺寸可能超出屏幕。");
        reset(tune,"恢复导航栏默认外观与大小",()->{SharedPreferences.Editor ed=prefs.edit();NavAppearanceSettings.write(ed,NavAppearance.defaults(0));ed.putInt(FloatingNavSettings.KEY_ALPHA_PERCENT,FloatingNavSettings.DEFAULT_ALPHA_PERCENT).putInt(FloatingNavSettings.KEY_SCALE_PERCENT,FloatingNavSettings.DEFAULT_SCALE_PERCENT).apply();resetFeedback();showPage(0);});
        dependent(navOn,tune,FloatingNavSettings.KEY);
        LinearLayout list=section("聊天列表");
        for(int i:new int[]{0,1,3,2})toggle(list,ChatListCustomization.TITLES[i],ChatListCustomization.DESCRIPTIONS[i],ChatListCustomization.KEYS[i],ChatListCustomization.enabled(prefs,i));
        toggle(list,"精简设备登录提示","将设备登录横幅缩减为标题栏图标；重启微信后生效。",DeviceLoginSettings.KEY,DeviceLoginSettings.enabled(prefs));
        LinearLayout listTune=tuning(list);
        addReadAllSlider(listTune,"聊天条目高度","聊天条目高度",ChatListCustomization.HEIGHT_KEY,50,150,ChatListCustomization.percent(prefs,ChatListCustomization.HEIGHT_KEY),"%");
        addReadAllSlider(listTune,"聊天头像大小","聊天头像大小",ChatListCustomization.AVATAR_KEY,50,150,ChatListCustomization.percent(prefs,ChatListCustomization.AVATAR_KEY),"%");
        reset(listTune,"恢复默认设置",()->{SharedPreferences.Editor ed=prefs.edit();for(String key:ChatListCustomization.KEYS)ed.putBoolean(key,false);ed.putBoolean(DeviceLoginSettings.KEY,false);ed.putInt(ChatListCustomization.HEIGHT_KEY,100).putInt(ChatListCustomization.AVATAR_KEY,100).apply();resetFeedback();showPage(0);});
        note(base,"条目高度不足时自动保护头像和文字。");
    }
    private void chat(){
        LinearLayout messages=section("消息显示");
        action(messages,"消息时间自定义",null,()->showPage(7));
        toggle(messages,"禁用双击拍一拍","阻止聊天头像的连续双击；重启微信后生效。",AvatarDoubleTapGuard.KEY,AvatarDoubleTapGuard.enabled(prefs));
        toggle(messages,"圆角头像","聊天列表及聊天界面头像显示为圆形；重启微信后生效。",RoundedAvatar.KEY,RoundedAvatar.enabled(prefs));
        toggle(messages,"左滑消息实现引用","在消息同一高度左滑，触发引用；重启微信后生效。",SwipeQuote.KEY,SwipeQuote.enabled(prefs));
        toggle(messages,"右滑消息实现转发","在支持的消息同一高度右滑，打开转发选择页；重启微信后生效。",SwipeQuote.FORWARD_KEY,SwipeQuote.forwardEnabled(prefs));
        LinearLayout imageView=section("图片查看");
        toggle(imageView,"自动查看原图","打开聊天图片时自动查看原图，可能增加流量消耗；重启微信后生效。",AutoOriginalImage.KEY,AutoOriginalImage.enabled(prefs));
        LinearLayout image=section("图片发送");
        toggle(image,"默认发送原图","可手动取消原图。",OriginalImageSettings.KEY,OriginalImageSettings.enabled(prefs));
        toggle(image,"突破九图限制","实际发送上限以微信处理能力为准。",GalleryLimitSettings.KEY,GalleryLimitSettings.enabled(prefs));
        LinearLayout voice=section("语音消息");
        toggle(voice,"启用语音转发","长按语音 → 转发 → 选择好友。",VoiceForwardSettings.KEY,VoiceForwardSettings.enabled(prefs));
        toggle(voice,"保存语音文件","长按语音 → 保存，WAV 音频保存至 "+ExportPaths.VOICE+"；重启微信后生效。",VoiceSave.KEY,VoiceSave.enabled(prefs));
        toggle(voice,"收藏语音转发","收藏语音详情页先播放一次，再长按转发；重启微信后生效。",FavoriteVoiceProbe.KEY,FavoriteVoiceProbe.enabled(prefs));
        Switch duration=toggle(voice,"伪装语音时长","仅改变新发送语音的显示时长，不改变实际音频。",VoiceDurationSpoofSettings.KEY_ENABLED,VoiceDurationSpoofSettings.enabled(prefs));
        LinearLayout durationTune=tuning(voice);
        addReadAllSlider(durationTune,"显示时长","语音显示时长",VoiceDurationSpoofSettings.KEY_SECONDS,1,60,VoiceDurationSpoofSettings.seconds(prefs)," 秒");
        dependent(duration,durationTune,VoiceDurationSpoofSettings.KEY_ENABLED);
        LinearLayout tools=section("会话工具");
        Switch read=toggle(tools,"一键全部已读","微信首页悬浮按钮。",ReadAllSettings.KEY,ReadAllSettings.enabled(prefs));
        LinearLayout readTune=tuning(tools);
        addReadAllSlider(readTune,"大小","全部已读按钮大小",ReadAllSettings.KEY_SCALE_PERCENT,ReadAllSettings.MIN_SCALE_PERCENT,ReadAllSettings.MAX_SCALE_PERCENT,ReadAllSettings.scalePercent(prefs),"%");
        addReadAllSlider(readTune,"整体不透明度","全部已读按钮整体不透明度",ReadAllSettings.KEY_ALPHA_PERCENT,ReadAllSettings.MIN_ALPHA_PERCENT,ReadAllSettings.MAX_ALPHA_PERCENT,ReadAllSettings.alphaPercent(prefs),"%");
        addReadAllSlider(readTune,"水平位置 · 距右侧","全部已读按钮距右侧",ReadAllSettings.KEY_RIGHT_DP,ReadAllSettings.MIN_RIGHT_DP,ReadAllSettings.MAX_RIGHT_DP,ReadAllSettings.rightDp(prefs)," dp");
        addReadAllSlider(readTune,"垂直位置 · 距底部","全部已读按钮距底部",ReadAllSettings.KEY_BOTTOM_DP,ReadAllSettings.MIN_BOTTOM_DP,ReadAllSettings.MAX_BOTTOM_DP,ReadAllSettings.bottomDp(prefs)," dp");
        action(readTune,"按钮外观",ReadAllAppearance.LABELS[ReadAllAppearanceSettings.read(prefs).preset],()->ReadAllAppearanceEditor.show(this,prefs,night,()->showPage(1)));
        note(readTune,"整体不透明度 0% 仍保留点击区域。");
        reset(readTune,"恢复按钮默认外观与位置",()->{SharedPreferences.Editor appearanceReset=prefs.edit();ReadAllAppearanceSettings.write(appearanceReset,ReadAllAppearance.defaults(0));appearanceReset.putInt(ReadAllSettings.KEY_ALPHA_PERCENT,ReadAllSettings.DEFAULT_ALPHA_PERCENT).putInt(ReadAllSettings.KEY_SCALE_PERCENT,ReadAllSettings.DEFAULT_SCALE_PERCENT).putInt(ReadAllSettings.KEY_RIGHT_DP,ReadAllSettings.DEFAULT_RIGHT_DP).putInt(ReadAllSettings.KEY_BOTTOM_DP,ReadAllSettings.DEFAULT_BOTTOM_DP).apply();resetFeedback();showPage(1);});
        dependent(read,readTune,ReadAllSettings.KEY);
        toggle(tools,"查看 / 复制好友 WXID","好友资料页显示入口。",WxidSettings.KEY,WxidSettings.enabled(prefs));
    }
    private void timestampSettings(){
        ChatTimestampSettings config=ChatTimestampSettings.read(prefs,false);
        LinearLayout card=section("精确时间");
        Switch exact=toggle(card,"显示精确时间",null,ChatTimestamp.KEY,config.exact);
        LinearLayout options=new LinearLayout(this);options.setOrientation(LinearLayout.VERTICAL);
        card.addView(options,new LinearLayout.LayoutParams(-1,-2));
        timeChoice(options,"精确时间格式",new String[]{"到分 · 15:23","到秒 · 15:23:50"},config.seconds?1:0,
                choice->prefs.edit().putBoolean(ChatTimestampSettings.SECONDS,choice==1).apply());
        timeChoice(options,"精确时间位置",new String[]{"头像上方","头像下方"},config.top?0:1,
                choice->prefs.edit().putBoolean(ChatTimestampSettings.TOP,choice==0).apply());
        timeChoice(options,"精确时间与头像间距",new String[]{"近","中","远"},config.gap,
                choice->prefs.edit().putInt(ChatTimestampSettings.GAP,choice).apply());
        timeChoice(options,"历史消息日期",new String[]{"仅显示时间","显示日期与时间"},config.showDate?1:0,
                choice->prefs.edit().putBoolean(ChatTimestampSettings.DATE,choice==1).apply());
        timeChoice(options,"精确时间显眼程度",new String[]{"低","中","高"},config.level,
                choice->prefs.edit().putInt(ChatTimestampSettings.LEVEL,choice).apply());
        dependent(exact,options,ChatTimestamp.KEY);
        toggle(section("原生时间"),"显示原生时间","保留微信原生聚合时间及会话分割。",ChatTimestampSettings.NATIVE,config.nativeTime);
        note(base,"适用于已适配的 8.0.80 构建；重启微信后生效。");
    }
    private void timeChoice(LinearLayout parent,String title,String[] choices,int selected,java.util.function.IntConsumer save){
        action(parent,title,choices[selected],()->new AlertDialog.Builder(this).setTitle(title)
                .setSingleChoiceItems(choices,selected,(dialog,which)->{
                    save.accept(which);sync();dialog.dismiss();showPage(7);
                }).setNegativeButton("取消",null).show());
    }
    private void playback(){LinearLayout c=section("默认播放速度");toggle(c,"语音默认2倍速","收到的语音默认2倍速。",PlaybackSpeedSettings.KEY_VOICE,PlaybackSpeedSettings.voiceEnabled(prefs));toggle(c,"视频默认2倍速","聊天视频，保留手动调速。",PlaybackSpeedSettings.KEY_VIDEO,PlaybackSpeedSettings.videoEnabled(prefs));}
    private void privacy(){
        toggle(section("输入状态"),"屏蔽我的正在输入状态","不影响正常输入、发送消息及查看对方状态。",TypingStatusSettings.KEY,TypingStatusSettings.enabled(prefs));
        LinearLayout c=section("消息撤回");Switch revoke=toggle(c,"防止消息撤回","保留新收到的原消息，不影响自己撤回。",AntiRevokeSettings.KEY,AntiRevokeSettings.enabled(prefs));
        LinearLayout extra=new LinearLayout(this);extra.setOrientation(LinearLayout.VERTICAL);c.addView(extra,new LinearLayout.LayoutParams(-1,-2));
        Switch notice=toggle(extra,"显示撤回提示","原生灰色提示。",AntiRevokeNoticeSettings.KEY,AntiRevokeNoticeSettings.enabled(prefs));
        LinearLayout noticeOptions=new LinearLayout(this);noticeOptions.setOrientation(LinearLayout.VERTICAL);
        extra.addView(noticeOptions,new LinearLayout.LayoutParams(-1,-2));
        String custom=AntiRevokeNoticeSettings.customText(prefs);
        action(noticeOptions,"撤回提示内容",(custom.isEmpty()?"默认 · ":"自定义 · ")+AntiRevokeNoticeSettings.text(prefs),this::editRecallNotice);
        dependent(notice,noticeOptions,AntiRevokeNoticeSettings.KEY);
        dependent(revoke,extra,AntiRevokeSettings.KEY);
    }
    private void editRecallNotice(){
        LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(24),dp(8),dp(24),dp(4));
        TextView explanation=makeText("默认提示："+AntiRevokeNoticeText.DEFAULT+"\n最多120个字符；留空恢复默认。重启微信后生效。",13,SUBTLE,Typeface.NORMAL);
        content.addView(explanation,new LinearLayout.LayoutParams(-1,-2));
        android.widget.EditText input=new android.widget.EditText(this);
        input.setTextColor(INK);input.setHintTextColor(SUBTLE);input.setHint("输入自定义提示");
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setSingleLine(true);
        input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(2*AntiRevokeNoticeText.MAX_CODE_POINTS)});
        input.setText(AntiRevokeNoticeSettings.customText(prefs));input.setSelection(input.length());
        content.addView(input,new LinearLayout.LayoutParams(-1,-2));
        TextView preview=makeText(AntiRevokeNoticeText.resolve(input.getText().toString()),13,SUBTLE,Typeface.NORMAL);
        preview.setGravity(Gravity.CENTER);preview.setPadding(dp(8),dp(12),dp(8),dp(12));
        content.addView(preview,new LinearLayout.LayoutParams(-1,-2));
        input.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){preview.setText(AntiRevokeNoticeText.resolve(s.toString()));}
            public void afterTextChanged(android.text.Editable s){}
        });
        new AlertDialog.Builder(this).setTitle("撤回提示内容").setView(content)
            .setNegativeButton("取消",null)
            .setNeutralButton("恢复默认",(dialog,which)->saveRecallNotice(""))
            .setPositiveButton("保存",(dialog,which)->saveRecallNotice(input.getText().toString())).show();
    }
    private void saveRecallNotice(String raw){
        String custom=AntiRevokeNoticeText.normalize(raw);
        prefs.edit().putString(AntiRevokeNoticeSettings.KEY_CUSTOM_TEXT,custom).apply();
        boolean synced=sync();
        android.util.Log.i("ZilinVchat","ANTI_REVOKE_NOTICE_SETTINGS mode="+(custom.isEmpty()?"default":"custom")+" synced="+synced);
        Toast.makeText(this,synced?"已保存，重启微信后生效":"已保存在本机，等待框架同步",Toast.LENGTH_SHORT).show();
        showPage(3);
    }
    private void exportSettings(){toggle(section("导出设置"),"启用聊天记录导出","好友及群聊信息页导出 TXT，可筛选时间及消息范围，保存至 "+ExportPaths.CHAT+"。",ChatExportHook.KEY,ChatExportHook.enabled(prefs));}
    private void external(String uri){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(uri)));}catch(Exception e){Toast.makeText(this,"无法打开链接",Toast.LENGTH_SHORT).show();}}
    private void about(){
        LinearLayout info=section("应用信息");labels(row(info),"当前版本",RuntimeDiagnostics.VERSION);
        action(info,"兼容性诊断","查看本空间构建、语音转发和防撤回诊断",this::compatibilityDialog);
        labels(row(info),"适配版本","Play 8.0.79 / 8.0.80；国内 / 官网 / OEM 8.0.80（指定构建）");
        action(info,"开源协议","MIT / 第三方 Apache-2.0",()->external("https://github.com/zilinhero/ZilinVchat/blob/main/LICENSE"));
        action(info,"GitHub","项目主页",()->external("https://github.com/zilinhero/ZilinVchat"));
        action(info,"Telegram","交流社区",()->external("https://t.me/zilinvchat"));
        action(info,"QQ群","186569587 · 点击复制",this::copyQqGroup);
        addLauncherIconSetting(section("应用设置"));
        //addUsageStatsSetting(section("隐私与统计"));
        addConnection();
        addSupport(base);
    }
    private void addLauncherIconSetting(LinearLayout parent) {
        LinearLayout r = row(parent);
        labels(r, "隐藏桌面图标", "实时生效；隐藏后可从 Vector/LSPosed 打开设置恢复。部分 Android 系统可能仍保留一个指向系统应用详情页面的图标。");
        Switch s = new Switch(this);
        s.setContentDescription("隐藏桌面图标");
        s.setThumbTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{ACCENT, night ? 0xffa9b2af : 0xffeeeeee}));
        r.addView(s);
        r.setOnClickListener(v -> { if (s.isEnabled()) s.setChecked(!s.isChecked()); });
        launcherIconSwitch = s;
        bindLauncherIconSwitch(s);
    }

    private void bindLauncherIconSwitch(Switch s) {
        // PackageManager is the single source of truth; no remote preference or WeChat restart.
        s.setOnCheckedChangeListener(null);
        try {
            s.setChecked(LauncherIconSettings.isHidden(this));
            s.setEnabled(true);
        } catch (RuntimeException e) {
            s.setEnabled(false);
            android.util.Log.e("ZilinVchat", "LAUNCHER_ICON_READ_FAILED", e);
            return;
        }
        s.setOnCheckedChangeListener((button, hidden) -> {
            try {
                LauncherIconSettings.setHidden(this, hidden);
            } catch (RuntimeException e) {
                android.util.Log.e("ZilinVchat", "LAUNCHER_ICON_CHANGE_FAILED", e);
                Toast.makeText(this, "桌面图标设置失败，请重试", Toast.LENGTH_SHORT).show();
            }
            bindLauncherIconSwitch(s);
        });
    }

    private void addUsageStatsSetting(LinearLayout parent) {
        LinearLayout r = row(parent);
        labels(r, "参与使用统计", "帮助开发者持续改进 ZilinVchat。仅统计随机安装标识及版本信息。默认开启，随时关闭，不影响任何功能。");
        Switch s = new Switch(this);
        s.setContentDescription("参与使用统计");
        s.setThumbTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{ACCENT, night ? 0xffa9b2af : 0xffeeeeee}));
        r.addView(s);
        r.setOnClickListener(v -> { if (s.isEnabled()) s.setChecked(!s.isChecked()); });
        usageStatsSwitch = s;
        bindUsageStatsSwitch(s);
    }

    private void bindUsageStatsSwitch(Switch s) {
        s.setOnCheckedChangeListener(null);
        s.setChecked(UsageStatsSettings.read(this).enabled);
        s.setOnCheckedChangeListener((button, enabled) -> {
            if (!UsageStatsSettings.setEnabled(this, enabled)) {
                Toast.makeText(this, "统计设置保存失败，请重试", Toast.LENGTH_SHORT).show();
            }
            try { UsageStatsReporter.consentChanged(this); } catch (RuntimeException ignored) { }
            bindUsageStatsSwitch(s);
        });
    }

    private void copyQqGroup() {
        android.content.ClipboardManager clipboard = (android.content.ClipboardManager)
                getSystemService(android.content.Context.CLIPBOARD_SERVICE);
        if (clipboard == null) {
            Toast.makeText(this, "请手动复制群号：186569587", Toast.LENGTH_SHORT).show();
            return;
        }
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("QQ群号", "186569587"));
        Toast.makeText(this, "已复制QQ群号：186569587", Toast.LENGTH_SHORT).show();
    }
    private void addSupport(LinearLayout base){
        // Optional support; the original QR code is bundled as an offline resource.
        LinearLayout support = new LinearLayout(this);
        support.setOrientation(LinearLayout.VERTICAL);
        support.setGravity(Gravity.CENTER_HORIZONTAL);
        support.setPadding(dp(16), dp(24), dp(16), dp(20));
        support.setBackground(makeBg(CARD, dp(15)));
        LinearLayout.LayoutParams supportParams = new LinearLayout.LayoutParams(-1, -2);
        supportParams.topMargin = dp(16);
        base.addView(support, supportParams);
        TextView motto = makeText("我的微信我做主", 21, INK, Typeface.BOLD);
        motto.setGravity(Gravity.CENTER);
        support.addView(motto);
        TextView englishMotto = makeText("Make WeChat Yours.", 15, SUBTLE, Typeface.NORMAL);
        englishMotto.setGravity(Gravity.CENTER);
        englishMotto.setPadding(0, dp(5), 0, dp(16));
        support.addView(englishMotto);
        TextView donate = makeText("开发不易，欢迎打赏。", 15, INK, Typeface.NORMAL);
        donate.setGravity(Gravity.CENTER);
        support.addView(donate);
        android.widget.ImageView qr = new android.widget.ImageView(this);
        qr.setImageResource(R.drawable.donate_wechat);
        qr.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        qr.setAdjustViewBounds(true);
        qr.setContentDescription("微信收款码，点击放大");
        LinearLayout.LayoutParams qrParams = new LinearLayout.LayoutParams(dp(204), -2);
        qrParams.topMargin = dp(14);
        support.addView(qr, qrParams);
        qr.setOnClickListener(v -> {
            android.widget.ImageView full = new android.widget.ImageView(this);
            full.setImageResource(R.drawable.donate_wechat);
            full.setAdjustViewBounds(true);
            full.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
            full.setContentDescription("微信收款码");
            new android.app.AlertDialog.Builder(this).setTitle("微信打赏")
                    .setView(full).setPositiveButton("关闭", null).show();
        });
        TextView supportHint = makeText("点击放大 · 可截图后使用微信扫一扫\n自愿打赏，不影响任何功能。", 12, SUBTLE, Typeface.NORMAL);
        supportHint.setGravity(Gravity.CENTER);
        supportHint.setPadding(0, dp(12), 0, 0);
        support.addView(supportHint);

    }

    /** Each slider persists locally; cross-process sync happens once the gesture ends. */
    private SeekBar addReadAllSlider(LinearLayout parent, String title, String description,
                                     String key, int min, int max, int initial, String suffix) {
        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.addView(makeText(title, 16, INK, Typeface.NORMAL),
                new LinearLayout.LayoutParams(0, -2, 1));
        TextView number = makeText(initial + suffix, 15, ACCENT, Typeface.BOLD);
        heading.addView(number);
        parent.addView(heading);
        SeekBar slider = new SeekBar(this);
        slider.setContentDescription(description + "，范围 " + min + " 到 " + max + suffix);
        slider.setMax(max - min);
        slider.setProgress(initial - min);
        slider.setProgressTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        slider.setThumbTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        parent.addView(slider, new LinearLayout.LayoutParams(-1, dp(44)));
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                int value = ReadAllSettings.clamp(progress + min, min, max);
                number.setText(value + suffix);
                if (fromUser) {
                    prefs.edit().putInt(key, value).apply();
                    if (!bar.isPressed()) ((ModuleApp) getApplication()).sync();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {
                ((ModuleApp) getApplication()).sync();
            }
        });
        return slider;
    }

    private TextView makeText(String value, int size, int color, int typefaceStyle) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(Typeface.DEFAULT, typefaceStyle);
        return view;
    }

    private android.graphics.drawable.GradientDrawable makeBg(int color, int radius) {
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(radius);
        return bg;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
