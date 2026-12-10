package io.github.zilinhero.zilinvchat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.Context;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.net.Uri;
import android.provider.MediaStore;
import android.app.ProgressDialog;
import android.app.DatePickerDialog;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;
import java.time.LocalDate;
import java.time.ZoneId;
import java.io.BufferedWriter;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.util.Log;
import android.view.View;
import android.view.LayoutInflater;
import android.widget.Button;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Date;
import java.util.Locale;
import java.text.SimpleDateFormat;
import java.util.concurrent.atomic.AtomicBoolean;

/** Chat history TXT export: native preference row and bounded core database capture. */
final class ChatExportHook {
    static final String TAG = "ZilinChatExport";
    // Retain the original preference key for upgrade compatibility.
    static final String KEY = "chat_export_phase1_enabled";
    private static final String UI_TAG = "zilinvchat_chat_export_button";
    private static final int MAX_HANDLES = 8;
    private static final ChatExportSourceGuard source = new ChatExportSourceGuard();
    private static volatile Method pathMethod;
    private static final List<WeakReference<Object>> handles = new ArrayList<>();
    private static final AtomicBoolean running = new AtomicBoolean(false);
    private static final ThreadLocal<Boolean> probing = new ThreadLocal<>();
    private static final String[] MESSAGE_FIELDS = {"msgId", "msgSvrId", "type", "isSend", "createTime", "talker", "content"};

    private static final Map<ListView,Boolean> footerLists = new java.util.WeakHashMap<>();
    private ChatExportHook() {}
    private static int dp(Activity a, int value) {
        return Math.round(value * a.getResources().getDisplayMetrics().density);
    }

    static boolean enabled(SharedPreferences prefs) {
        return prefs != null && prefs.getBoolean(KEY, false);
    }

    /** Observe only the core chat database after a successful host query.
     * Never retain SQL arguments, keys or message data. Never log a database path. */
    static void capture(Object db) {
        if (db == null || Boolean.TRUE.equals(probing.get())) return;
        final String path;
        try { path = databasePath(db); }
        catch (ReflectiveOperationException | RuntimeException ignored) { return; }
        if (!ChatExportSourceGuard.isCorePath(path)) return;
        synchronized (ChatExportHook.class) {
            boolean first = source.unbound();
            boolean changed = source.ambiguous();
            if (!source.observe(path)) {
                handles.clear();
                if (!changed) Log.w(TAG, "SOURCE_AMBIGUOUS restartRequired=true");
                return;
            }
            if (first) Log.i(TAG, "SOURCE_CAPTURED core=true");
            for (int i = handles.size() - 1; i >= 0; i--) {
                Object previous = handles.get(i).get();
                if (previous == null || previous == db) handles.remove(i);
            }
            handles.add(new WeakReference<>(db));
            while (handles.size() > MAX_HANDLES) handles.remove(0);
        }
    }

    private static String databasePath(Object db) throws ReflectiveOperationException {
        Method method = pathMethod;
        if (method == null || !method.getDeclaringClass().isInstance(db)) {
            method = db.getClass().getMethod("getPath");
            pathMethod = method;
        }
        Object value = method.invoke(db);
        return value instanceof String ? (String) value : null;
    }

    private static synchronized List<Object> snapshot() throws IOException {
        if (source.ambiguous()) throw new SourceUnavailable(true);
        List<Object> result = new ArrayList<>();
        for (int i = handles.size() - 1; i >= 0; i--) {
            Object db = handles.get(i).get();
            if (db != null) result.add(db);
            else handles.remove(i);
        }
        return result;
    }

    private static final class SourceUnavailable extends IOException {
        final boolean restart;
        SourceUnavailable(boolean restart) { super("Chat source unavailable"); this.restart = restart; }
    }

    private static void requireSource(Object db) throws Exception {
        String path = databasePath(db);
        synchronized (ChatExportHook.class) {
            if (source.ambiguous()) throw new SourceUnavailable(true);
            if (!source.matches(path)) throw new SourceUnavailable(false);
        }
        if (!Boolean.TRUE.equals(db.getClass().getMethod("isOpen").invoke(db)))
            throw new SourceUnavailable(false);
    }

    static void onResumed(Activity activity, boolean exportEnabled, boolean priorityEnabled) {
        onResumed(activity, exportEnabled, priorityEnabled,
                ChatExportCompatibility.forAdapter(WeChatCompatibility.Adapter.PLAY_8079));
    }

    static void onResumed(Activity activity, boolean exportEnabled, boolean priorityEnabled, ChatExportCompatibility mapping) {
        if (mapping == null) return;
        PriorityChatCompatibility priorityMapping=PriorityChatCompatibility.forCode(mapping.versionCode);
        String name = activity.getClass().getName();
        boolean group = name.equals(mapping.groupActivity);
        if (!group && !name.equals(mapping.singleActivity)) return;
        try {
            Object result = activity.getClass().getMethod("getListView").invoke(activity);
            if (!(result instanceof ListView)) throw new IllegalStateException("No list");
            ListView list = (ListView) result;
            // ListView may detach an off-screen footer. Track the list rather than
            // searching the visible view tree, which would add duplicate footers.
            synchronized (footerLists) {
                if (footerLists.containsKey(list)) { if(priorityEnabled)PriorityChatUi.refresh(activity,list.findViewWithTag("zilinvchat_priority_chat_switch"),group,priorityMapping); return; }
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.VERTICAL);
                // Native full-width preference row, not an Android system Button.
                // Keep the working footer mount and isolate the export click from the host adapter.
                row.setPadding(0, dp(activity, 8), 0, dp(activity, 16));
                if (exportEnabled) {
                    try {
                        View entry = createNativeExportRow(activity, list, mapping);
                        entry.setTag(UI_TAG);
                        row.addView(entry, new LinearLayout.LayoutParams(-1, -2));
                        entry.setOnClickListener(v -> start(activity, group, mapping));
                        entry.setFocusable(true);
                    } catch (Throwable t) {
                        Log.w(TAG, "UI_SKIPPED group=" + group + " kind=" + kind(t));
                    }
                }
                if (priorityEnabled) {
                    try {
                        View priority = PriorityChatUi.create(activity, list, group, priorityMapping);
                        row.addView(priority, new LinearLayout.LayoutParams(-1, -2));
                    } catch (Throwable t) {
                        Log.w(PriorityChatUi.TAG, "UI_SKIPPED group=" + group + " kind=" + kind(t));
                    }
                }
                if (row.getChildCount() == 0) return;
                list.addFooterView(row, null, false);
                footerLists.put(list, Boolean.TRUE);
            }
        } catch (Throwable t) {
            Log.w(TAG, "UI_SKIPPED group=" + group + " kind=" + kind(t));
            return;
        }
        if (exportEnabled) Log.i(TAG, "FOOTER_READY group=" + group + " versionCode=" + mapping.versionCode);
    }

    /** Use the same host resource as "Search chat history" / "Chat background".
     *  In GP 3183 both preference XMLs (res/am/bt.xml, res/am/bu.xml) declare
     *  room_search_chatting_content with layout 0x7f0e15a4 (layout/db2).
     *  Its host title, spacing, background and WeImageView chevron resolve through
     *  WeChat's own theme. Never mutate or reuse a live host preference/view. */
    private static View createNativeExportRow(Activity activity, ListView list, ChatExportCompatibility mapping) throws Exception {
        int layoutId = activity.getResources().getIdentifier(mapping.layoutName, "layout", activity.getPackageName());
        if ((mapping.versionCode == 3202 || mapping.versionCode == 3220) && layoutId != mapping.layoutId)
            throw new IllegalStateException("Unexpected export layout mapping");
        // Prefer the live template's declared layout if the adapter is ready.
        // The fixed name below is the verified GP 3183 resource, not a generic guess.
        if (mapping.versionCode == 3183) try {
            Object screen = activity.getClass().getMethod("getPreferenceScreen").invoke(activity);
            if (screen != null) {
                Method find = screen.getClass().getMethod("h", String.class);
                find.setAccessible(true);
                Object template = find.invoke(screen, "room_search_chatting_content");
                if (template != null) {
                    Method getLayout = template.getClass().getMethod("l");
                    getLayout.setAccessible(true);
                    Object value = getLayout.invoke(template);
                    if (value instanceof Integer && (Integer) value != 0) layoutId = (Integer) value;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // The exact resource name is already verified in the supported APK.
        }
        if (layoutId == 0 || !"layout".equals(activity.getResources().getResourceTypeName(layoutId))) {
            throw new IllegalStateException("Native preference layout unavailable");
        }
        LayoutInflater inflater = activity.getLayoutInflater();
        try {
            // Same inflater helper used by Preference.C(ViewGroup) in the supplied APK.
            Class<?> helper = Class.forName(mapping.inflaterClass, false, activity.getClassLoader());
            Method method = helper.getMethod("b", Context.class);
            method.setAccessible(true);
            Object result = method.invoke(null, activity);
            if (result instanceof LayoutInflater) inflater = (LayoutInflater) result;
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        View entry = inflater.inflate(layoutId, list, false);
        View title = entry.findViewById(android.R.id.title);
        View arrow = entry.findViewById(mapping.arrowId);
        if (!(title instanceof TextView) || arrow == null || ((mapping.versionCode == 3202 || mapping.versionCode == 3220) && !"com.tencent.mm.ui.widget.imageview.WeImageView".equals(arrow.getClass().getName()))) {
            throw new IllegalStateException("Unexpected native preference row");
        }
        ((TextView) title).setText("导出聊天记录 (TXT)");
        View summary = entry.findViewById(android.R.id.summary);
        if (summary != null) summary.setVisibility(View.GONE);
        View widget = entry.findViewById(android.R.id.widget_frame);
        if (widget != null) widget.setVisibility(View.GONE);
        arrow.setVisibility(View.VISIBLE);
        return entry;
    }

    private static void start(Activity activity, boolean group, ChatExportCompatibility mapping) {
        // Exact extra names verified in the respective 3183 activity onCreate DEX.
        // Never guess a target from arbitrary extras, UI text or an unfiltered DB query.
        final String talker;
        try {
            Intent intent = activity.getIntent();
            talker = intent == null ? null : intent.getStringExtra(group ? mapping.groupExtra : mapping.singleExtra);
        } catch (Throwable t) {
            Log.w(TAG, "TARGET_FAILED kind=" + kind(t));
            Toast.makeText(activity, "无法识别当前会话", Toast.LENGTH_SHORT).show();
            return;
        }
        if (talker == null || talker.trim().isEmpty() || talker.length() > 512
                || talker.endsWith("@chatroom") != group) {
            Log.w(TAG, "TARGET_INVALID group=" + group);
            Toast.makeText(activity, "无法识别当前会话", Toast.LENGTH_SHORT).show();
            return;
        }
        if (running.get()) return;
        showOptions(activity, group, talker);
    }

    private static void showOptions(Activity activity, boolean group, String talker) {
        final ZoneId zone = ZoneId.systemDefault();
        final LocalDate today = LocalDate.now(zone);
        final LocalDate[] dates = {today.minusDays(29), today};
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(activity, 20), dp(activity, 8), dp(activity, 20), dp(activity, 8));
        TextView rangeLabel = new TextView(activity);
        rangeLabel.setText("时间范围"); body.addView(rangeLabel);
        RadioGroup ranges = new RadioGroup(activity);
        String[] labels = {"全部历史记录", "最近 7 天", "最近 30 天", "最近 90 天", "最近一年", "自定义时间范围"};
        int[] ids = new int[labels.length];
        for (int i=0; i<labels.length; i++) {
            RadioButton r = new RadioButton(activity); ids[i]=View.generateViewId();
            r.setId(ids[i]); r.setText(labels[i]); ranges.addView(r);
        }
        ranges.check(ids[0]); body.addView(ranges);
        LinearLayout custom = new LinearLayout(activity);
        custom.setOrientation(LinearLayout.VERTICAL); custom.setVisibility(View.GONE);
        Button start = new Button(activity), end = new Button(activity);
        start.setAllCaps(false); end.setAllCaps(false);
        start.setText("开始日期：" + dates[0]); end.setText("结束日期：" + dates[1]);
        custom.addView(start); custom.addView(end); body.addView(custom);
        start.setOnClickListener(v -> pickDate(activity, zone, dates, 0, start));
        end.setOnClickListener(v -> pickDate(activity, zone, dates, 1, end));
        ranges.setOnCheckedChangeListener((g,id) -> custom.setVisibility(id==ids[5]?View.VISIBLE:View.GONE));
        TextView scopeLabel = new TextView(activity);
        scopeLabel.setPadding(0,dp(activity,12),0,0); scopeLabel.setText("消息范围"); body.addView(scopeLabel);
        RadioGroup scopes = new RadioGroup(activity);
        RadioButton all = new RadioButton(activity), text = new RadioButton(activity);
        all.setId(View.generateViewId()); text.setId(View.generateViewId());
        all.setText("全部消息（文字化）"); text.setText("仅文字消息");
        scopes.addView(all); scopes.addView(text); scopes.check(all.getId()); body.addView(scopes);
        TextView note = new TextView(activity);
        note.setPadding(0,dp(activity,12),0,0);
        note.setText("保存至 "+ExportPaths.CHAT+"，TXT 为明文文件。导出期间请勿切换账号。"); body.addView(note);
        ScrollView scroll = new ScrollView(activity); scroll.addView(body);
        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle("导出聊天记录")
                .setView(scroll).setNegativeButton("取消",null).setPositiveButton("导出",null).create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            try {
                int selected=0;
                for (int i=0;i<ids.length;i++) if (ranges.getCheckedRadioButtonId()==ids[i]) selected=i;
                ChatExportFilter filter=ChatExportFilter.of(selected, LocalDate.now(zone), dates[0], dates[1], zone,
                        scopes.getCheckedRadioButtonId()==text.getId());
                dialog.dismiss(); launch(activity,group,talker,filter);
            } catch (IllegalArgumentException e) {
                Toast.makeText(activity,"开始日期不能晚于结束日期，且不能选择未来日期",Toast.LENGTH_SHORT).show();
            }
        });
    }

    private static void pickDate(Activity activity, ZoneId zone, LocalDate[] dates, int index, Button button) {
        LocalDate d=dates[index];
        DatePickerDialog picker=new DatePickerDialog(activity,(view,y,m,day)->{
            dates[index]=LocalDate.of(y,m+1,day);
            button.setText((index==0?"开始日期：":"结束日期：")+dates[index]);
        },d.getYear(),d.getMonthValue()-1,d.getDayOfMonth());
        // DatePicker uses the device local zone; filter uses the dialog's captured zone.
        picker.getDatePicker().setMaxDate(LocalDate.now(zone).plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()-1);
        picker.show();
    }

    private static final class Job {
        private boolean canceled, committing;
        synchronized void cancel() { if (!committing) canceled = true; }
        synchronized void check() throws IOException { if (canceled) throw new IOException("Canceled"); }
        synchronized boolean canceled() { return canceled; }
        void publish(ContentResolver resolver, Uri uri, Object db) throws Exception {
            // Recheck immediately before publication; serialize against observed source changes.
            requireSource(db);
            synchronized (ChatExportHook.class) {
                if (source.ambiguous()) throw new SourceUnavailable(true);
                synchronized (this) { check(); committing = true; }
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.IS_PENDING, 0);
                if (resolver.update(uri, values, null, null) != 1) throw new IOException("Publish failed");
            }
        }
    }
    private static final class Result {
        final long count, missing, unknown;
        final String file;
        Result(long count, long missing, long unknown, String file) {
            this.count=count; this.missing=missing; this.unknown=unknown; this.file=file;
        }
    }

    private static void launch(Activity activity, boolean group, String talker, ChatExportFilter filter) {
        if (!running.compareAndSet(false, true)) return;
        Job job = new Job();
        ProgressDialog progress = new ProgressDialog(activity);
        progress.setTitle("正在导出聊天记录");
        progress.setMessage("正在读取当前会话，请勿切换账号…");
        progress.setIndeterminate(true);
        progress.setCancelable(false);
        progress.setButton(ProgressDialog.BUTTON_NEGATIVE, "取消", (d,w) -> job.cancel());
        try {
            progress.show();
            // Override the default dismiss-on-click behavior; wait for cleanup.
            progress.getButton(ProgressDialog.BUTTON_NEGATIVE).setOnClickListener(v -> {
                job.cancel(); v.setEnabled(false); progress.setMessage("正在取消…");
            });
            new Thread(() -> {
                Result result = null;
                boolean success = false;
                String failureMessage = "未确认生成完整文件。";
                probing.set(true);
                try { result = export(activity, group, talker, filter, job); success = true; }
                catch (SourceUnavailable t) {
                    failureMessage = t.restart ? "检测到不同的聊天数据库，请彻底重启微信后再试。" : "聊天数据库未就绪，请稍后手动重试。";
                    Log.w(TAG, "EXPORT_SOURCE_UNAVAILABLE restartRequired=" + t.restart);
                }
                catch (Throwable t) { Log.w(TAG, "EXPORT_FAILED kind=" + kind(t) + " canceled=" + job.canceled()); }
                finally { probing.remove(); running.set(false); }
                final Result stats = result;
                final boolean ok = success;
                final String error = failureMessage;
                activity.runOnUiThread(() -> {
                    try { if (progress.isShowing()) progress.dismiss(); } catch (RuntimeException ignored) { }
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    String title = !ok ? (job.canceled() ? "已取消导出" : "导出失败") : stats.count == 0 ? "没有符合条件的聊天记录" : "导出成功";
                    String message = !ok ? (job.canceled() ? "未确认生成完整文件。" : error) : stats.count == 0 ? "未生成文件。" : "共导出 " + stats.count + " 条消息\n" + ExportPaths.CHAT + stats.file
                            + (stats.missing > 0 ? "\n未识别群成员的消息：" + stats.missing : "");
                    try {
                        new AlertDialog.Builder(activity).setTitle(title).setMessage(message)
                                .setPositiveButton("确定", null).show();
                    } catch (RuntimeException t) { Log.w(TAG,"RESULT_UI_FAILED kind="+kind(t)); }
                });
            }, "ZilinChatExportWorker").start();
        } catch (Throwable t) {
            running.set(false);
            try { progress.dismiss(); } catch (Throwable ignored) { }
            Log.w(TAG, "THREAD_FAILED kind=" + kind(t));
        }
    }

    private static final class Name {
        final String value;
        final boolean resolved;
        Name(String value, boolean resolved) { this.value = value; this.resolved = resolved; }
    }

    private static Name nameFor(Method raw, Object db, String id, Map<String,Name> cache) throws Exception {
        Name cached = cache.get(id);
        if (cached != null) return cached;
        String value = null;
        try (Cursor c = query(raw, db, "SELECT conRemark,nickname FROM rcontact WHERE username=? LIMIT 1", id)) {
            if (c.moveToFirst()) {
                value = c.getString(0);
                if (value == null || value.trim().isEmpty()) value = c.getString(1);
            }
        } catch (Exception ignored) { /* Name lookup is optional; preserve the ID. */ }
        boolean resolved = value != null && !value.trim().isEmpty();
        Name result = new Name(ChatExportFormatter.singleLine(resolved ? value : id, 128), resolved);
        cache.put(id, result);
        return result;
    }

    private static Result export(Activity activity, boolean group, String talker, ChatExportFilter filter, Job job) throws Exception {
        List<Object> candidates = snapshot();
        Log.i(TAG, "EXPORT_START group=" + group + " candidates=" + candidates.size() + " mode=" + filter.mode + " textOnly=" + filter.textOnly);
        int index = 0;
        for (Object db : candidates) {
            job.check(); index++;
            Method raw;
            try {
                requireSource(db);
                raw = db.getClass().getMethod("rawQuery", String.class, Object[].class);
                if (!report("message", columns(raw, db, "SELECT * FROM message LIMIT 0"), MESSAGE_FIELDS)) continue;
                if (!report("rconversation", columns(raw, db, "SELECT * FROM rconversation LIMIT 0"), new String[]{"username"})) continue;
                if (!report("rcontact", columns(raw, db, "SELECT * FROM rcontact LIMIT 0"), new String[]{"username", "conRemark", "nickname"})) continue;
            } catch (Throwable t) {
                if (t instanceof SourceUnavailable && ((SourceUnavailable)t).restart) throw (SourceUnavailable)t;
                Log.i(TAG, "CANDIDATE_SKIPPED index=" + index + " kind=" + kind(t)); continue;
            }
            // Only one observed core path is allowed in this process. Do not
            // search another database if this source does not contain the session.
            try (Cursor c = query(raw, db, "SELECT 1 FROM rconversation WHERE username=? LIMIT 1", talker)) {
                if (!c.moveToFirst()) throw new IOException("Current conversation absent");
            }
            requireSource(db);
            Result result = writeSession(activity, raw, db, talker, group, filter, job);
            Log.i(TAG, "EXPORT_PASS index=" + index + " group=" + group + " count=" + result.count
                    + " missingSender=" + result.missing + " unknown=" + result.unknown + " published=" + (result.count > 0));
            return result;
        }
        throw new SourceUnavailable(false);
    }

    private static Result writeSession(Activity activity, Method raw, Object db, String talker, boolean group, ChatExportFilter filter, Job job) throws Exception {
        final long count, first, last, cutoff;
        try (Cursor c = query(raw, db, "SELECT count(*),min(createTime),max(createTime),max(msgId) FROM message WHERE " + filter.where(), filter.args(talker))) {
            if (!c.moveToFirst()) throw new IOException("No aggregate result");
            count = c.getLong(0);
            if (count == 0) return new Result(0,0,0,"");
            first = c.getLong(1); last = c.getLong(2); cutoff = c.getLong(3);
        }
        job.check();
        requireSource(db);
        Map<String,Name> names = new LinkedHashMap<String,Name>(64,0.75f,true) {
            @Override protected boolean removeEldestEntry(Map.Entry<String,Name> eldest) { return size()>2048; }
        };
        String sessionName = nameFor(raw,db,talker,names).value;
        SimpleDateFormat date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT);
        SimpleDateFormat shortDate = new SimpleDateFormat("yyyyMMdd", Locale.ROOT);
        date.setTimeZone(java.util.TimeZone.getTimeZone(filter.zone));
        shortDate.setTimeZone(java.util.TimeZone.getTimeZone(filter.zone));
        String filename = ChatExportFileName.build(sessionName, filter.fileStart(shortDate.format(new Date(first))), filter.fileEnd(shortDate.format(new Date(last))));
        ContentResolver resolver = activity.getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.Downloads.DISPLAY_NAME, filename);
        values.put(MediaStore.Downloads.MIME_TYPE, "text/plain");
        values.put(MediaStore.Downloads.RELATIVE_PATH, ExportPaths.CHAT);
        values.put(MediaStore.Downloads.IS_PENDING, 1);
        Uri uri = resolver.insert(MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), values);
        if (uri == null) throw new IOException("Could not create pending file");
        boolean published = false;
        long written=0, missing=0, unknown=0, metadata=0, firstWritten=0,lastWritten=0;
        try {
            OutputStream stream = resolver.openOutputStream(uri,"w");
            if (stream == null) throw new IOException("No output stream");
            try (BufferedWriter out = new BufferedWriter(new OutputStreamWriter(stream, StandardCharsets.UTF_8), 32768)) {
                out.write("聊天对象：" + sessionName + "\n" + (group?"群聊ID：":"微信ID：") + talker
                        + "\n会话类型：" + (group?"群聊":"好友聊天")
                        + "\n记录范围：" + date.format(new Date(first)) + " 至 " + date.format(new Date(last))
                        + "\n导出时间：" + date.format(new Date()) + "\n消息范围：" + (filter.textOnly ? "仅文字消息" : "全部消息") + "\n消息数量：" + count
                        + "\n\n========================================\n\n");
                try (Cursor c = query(raw, db, "SELECT type,isSend,createTime,content FROM message WHERE " + filter.where() + " AND msgId<=? ORDER BY createTime ASC,msgId ASC", filter.args(talker, cutoff))) {
                    while (c.moveToNext()) {
                        job.check();
                        if (activity.isFinishing() || activity.isDestroyed()) throw new IOException("Page closed");
                        long type=c.getLong(0), timestamp=c.getLong(2);
                        int direction=c.isNull(1)?-1:c.getInt(1), base=ChatExportFormatter.baseType(type);
                        ChatExportFormatter.Sender split=ChatExportFormatter.splitSender(group,direction,base,c.getString(3));
                        String sender;
                        if (base==10000 || base==10002 || direction!=0 && direction!=1) sender="系统";
                        else if (direction==1) sender="我";
                        else if (group && split.id==null) { sender="未知群成员"; missing++; }
                        else sender=nameFor(raw,db,group?split.id:talker,names).value;
                        ChatExportFormatter.Formatted item;
                        try { item=ChatExportFormatter.format(type,split.body); }
                        catch (RuntimeException ignored) {
                            if (base==1) throw ignored; // never silently lose a text message
                            item=new ChatExportFormatter.Formatted("「未知消息："+type+"」",false,true);
                        }
                        if (item.unknown) unknown++;
                        if (item.metadata) metadata++;
                        if (written==0) firstWritten=timestamp;
                        lastWritten=timestamp;
                        out.write(date.format(new Date(timestamp))); out.write(' '); out.write(sender);
                        out.write('\n'); out.write(item.text); out.write("\n\n");
                        written++;
                        if (written%1000==0) { requireSource(db); }
                    }
                }
            }
            if (written!=count || firstWritten!=first || lastWritten!=last) throw new IOException("Snapshot count or bounds changed");
            if (activity.isFinishing() || activity.isDestroyed() || !Boolean.TRUE.equals(db.getClass().getMethod("isOpen").invoke(db))) throw new IOException("Source closed");
            String actual;
            try (Cursor c=resolver.query(uri,new String[]{MediaStore.Downloads.DISPLAY_NAME,MediaStore.Downloads.RELATIVE_PATH},null,null,null)) {
                if (c==null || !c.moveToFirst() || c.getString(0)==null || !ExportPaths.CHAT.equals(c.getString(1))) throw new IOException("Unexpected destination");
                actual=c.getString(0);
            }
            job.publish(resolver,uri,db); published=true;
            Log.i(TAG,"EXPORT_WRITE_OK expected="+count+" written="+written+" metadata="+metadata+" missingSender="+missing+" unknown="+unknown);
            return new Result(written,missing,unknown,actual);
        } finally {
            if (!published) {
                try { Log.i(TAG,"EXPORT_CLEANUP removed="+resolver.delete(uri,null,null)); }
                catch (Throwable t) { Log.w(TAG,"EXPORT_CLEANUP_FAILED kind="+kind(t)); }
            }
        }
    }

    private static Cursor query(Method raw, Object db, String sql, Object... args) throws Exception {
        Object result = raw.invoke(db, sql, args);
        if (!(result instanceof Cursor)) throw new IllegalStateException("Unexpected cursor interface");
        return (Cursor) result;
    }

    private static String[] columns(Method raw, Object db, String sql) throws Exception {
        try (Cursor cursor = query(raw, db, sql)) {
            return cursor.getColumnNames();
        }
    }

    /** Output only known, hardcoded schema field names and presence flags. */
    private static boolean report(String table, String[] actual, String[] expected) {
        StringBuilder status = new StringBuilder();
        boolean complete = true;
        for (String field : expected) {
            boolean present = false;
            for (String col : actual) if (field.equalsIgnoreCase(col)) { present = true; break; }
            status.append(' ').append(field).append('=').append(present);
            complete &= present;
        }
        return complete;
    }

    private static String kind(Throwable t) {
        if (t instanceof InvocationTargetException && t.getCause() != null) t = t.getCause();
        return t.getClass().getSimpleName();
    }
}
