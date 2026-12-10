package io.github.zilinhero.zilinvchat;

import static io.github.zilinhero.zilinvchat.RuntimeProbe.Event.*;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

/** Voice-only popup decoration. Never defer insertion to a visible frame. */
final class VoiceForwardMenu {
    private static final String TAG = "ZilinVchat";
    private static final String ITEM_TAG = "zilin_voice_forward_demo";
    private static final String SAVE_TAG = "zilin_voice_save";
    private VoiceForwardMenu() { }

    static boolean matches(View root) {
        return root != null && VoiceCompatibility.current().popupRoot().equals(root.getClass().getName());
    }

    // Only the module's exact injected forward control for the currently selected voice.
    static View verifiedSwipeForwardItem(View root,Object expected){
        if(!matches(root)||expected==null||expected!=VoiceMessageProbe.selectedVoiceMessage())return null;
        View v=root.findViewWithTag(ITEM_TAG);
        return v instanceof MatchedWidthItem&&((MatchedWidthItem)v).boundMessage==expected&&v.getVisibility()==View.VISIBLE&&v.isEnabled()&&v.isClickable()&&v.hasOnClickListeners()?v:null;
    }
    /** True if there is nothing left to insert, false if native content is not ready. */
    static boolean prepare(View root, PopupWindow popup, Object selected, String stage, boolean forward, Object saveSelected) {
        boolean a = !forward || prepareAction(root,popup,selected,stage,false);
        boolean b = prepareAction(root,popup,saveSelected,stage,true);
        return a && b;
    }
    private static boolean prepareAction(View root, PopupWindow popup, Object selected, String stage, boolean save) {
        String itemTag=save?SAVE_TAG:ITEM_TAG;
        if (!matches(root)) return false;
        try {
            View old = root.findViewWithTag(itemTag);
            if (old != null) {
                if (selected != null && selected == VoiceMessageProbe.selectedVoiceMessage()) {
                    bindClick(old, root, popup, selected,save);
                    return true;
                }
                if (old.getParent() instanceof ViewGroup) ((ViewGroup)old.getParent()).removeView(old);
            }
            if (selected == null || selected != VoiceMessageProbe.selectedVoiceMessage()) return true;
            TextView favorite = findLabel(root, "收藏", new int[]{0});
            if (favorite == null) {if(!save && "pre_draw".equals(stage))RuntimeDiagnostics.event(VOICE_MENU_ERROR);return false;}
            ViewGroup nativeItem = clickableAncestor(favorite);
            if (nativeItem == null || !(nativeItem.getParent() instanceof LinearLayout)) {if(!save && "pre_draw".equals(stage))RuntimeDiagnostics.event(VOICE_MENU_ERROR);return false;}
            LinearLayout group = (LinearLayout)nativeItem.getParent();
            // Do not add a second action if this particular voice menu already has a native one.
            if (!save && findLabel(root, "转发", new int[]{0}) != null) {RuntimeDiagnostics.event(VOICE_NATIVE_MENU);return true;}
            ImageView modelIcon = findIcon(nativeItem, new int[]{0});
            Drawable top = favorite.getCompoundDrawables()[1];
            LinearLayout item = new MatchedWidthItem(nativeItem, group);
            item.setTag(itemTag);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(nativeItem instanceof LinearLayout
                    ? ((LinearLayout)nativeItem).getGravity() : Gravity.CENTER);
            if (item.getGravity() == Gravity.NO_GRAVITY) item.setGravity(Gravity.CENTER);
            item.setMinimumWidth(nativeItem.getMinimumWidth());
            item.setMinimumHeight(nativeItem.getMinimumHeight());
            Drawable bg = nativeItem.getBackground();
            try {
                if (bg != null && bg.getConstantState() != null)
                    item.setBackground(bg.getConstantState().newDrawable(root.getResources()).mutate());
            } catch (RuntimeException ignored) { }
            copyPadding(nativeItem,item);
            item.setClickable(true);
            item.setEnabled(true);
            item.setFocusable(true);
            item.setContentDescription(save?"保存语音":"转发语音");

            TextView title = new TextView(root.getContext());
            title.setText(save?"保存":"转发");
            title.setTextColor(favorite.getTextColors());
            title.setTextSize(TypedValue.COMPLEX_UNIT_PX, favorite.getTextSize());
            title.setTypeface(favorite.getTypeface());
            title.setGravity(favorite.getGravity());
            title.setIncludeFontPadding(favorite.getIncludeFontPadding());
            title.setMaxLines(1);
            title.setMinHeight(favorite.getMinimumHeight());
            title.setMinWidth(favorite.getMinimumWidth());
            title.setLineSpacing(favorite.getLineSpacingExtra(),favorite.getLineSpacingMultiplier());
            title.setLetterSpacing(favorite.getLetterSpacing());
            copyPadding(favorite,title);
            LinearLayout.LayoutParams titleParams = childParams(favorite, nativeItem,
                    ViewGroup.LayoutParams.WRAP_CONTENT,ViewGroup.LayoutParams.WRAP_CONTENT);
            int color = favorite.getCurrentTextColor();
            IconResult icon = save?new IconResult(new SaveArrow(dp(root,24),color),"local_download"):loadIcon(root, color);
            if (modelIcon == null && top != null) {
                Rect bounds = top.getBounds();
                int w = bounds.width() > 0 ? bounds.width() : dp(root,24);
                int h = bounds.height() > 0 ? bounds.height() : dp(root,24);
                icon.drawable.setBounds(0,0,w,h);
                title.setCompoundDrawablePadding(favorite.getCompoundDrawablePadding());
                title.setCompoundDrawables(null,icon.drawable,null,null);
            } else {
                ImageView image = new ImageView(root.getContext());
                image.setImageDrawable(icon.drawable);
                int w = dp(root,24), h = dp(root,24);
                LinearLayout.LayoutParams ip;
                if (modelIcon != null) {
                    image.setScaleType(modelIcon.getScaleType());
                    image.setAdjustViewBounds(modelIcon.getAdjustViewBounds());
                    image.setMinimumWidth(modelIcon.getMinimumWidth());
                    image.setMinimumHeight(modelIcon.getMinimumHeight());
                    copyPadding(modelIcon,image);
                    ViewGroup.LayoutParams source = modelIcon.getLayoutParams();
                    if (source != null && source.width > 0) w = source.width;
                    if (source != null && source.height > 0) h = source.height;
                    Drawable originalIcon = modelIcon.getDrawable();
                    if (originalIcon != null) {
                        if (originalIcon.getIntrinsicWidth() > 0 && (source == null || source.width <= 0)) w = originalIcon.getIntrinsicWidth();
                        if (originalIcon.getIntrinsicHeight() > 0 && (source == null || source.height <= 0)) h = originalIcon.getIntrinsicHeight();
                    }
                    ip = childParams(modelIcon,nativeItem,w,h);
                    // WRAP_CONTENT must not inherit an unrelated fallback drawable intrinsic size.
                    if (ip.width == ViewGroup.LayoutParams.WRAP_CONTENT) ip.width = w + image.getPaddingLeft() + image.getPaddingRight();
                    if (ip.height == ViewGroup.LayoutParams.WRAP_CONTENT) ip.height = h + image.getPaddingTop() + image.getPaddingBottom();
                    ColorStateList tint = modelIcon.getImageTintList();
                    if (tint != null) image.setImageTintList(tint);
                } else {
                    image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    ip = new LinearLayout.LayoutParams(w,h);
                    ip.bottomMargin = dp(root,4);
                }
                if (ip.gravity == -1) ip.gravity = Gravity.CENTER_HORIZONTAL;
                item.addView(image,ip);
            }
            if (titleParams.gravity == -1) titleParams.gravity = Gravity.CENTER_HORIZONTAL;
            item.addView(title,titleParams);
            bindClick(item,root,popup,selected,save);
            ViewGroup.LayoutParams source = nativeItem.getLayoutParams();
            LinearLayout.LayoutParams params = source instanceof LinearLayout.LayoutParams
                    ? new LinearLayout.LayoutParams((LinearLayout.LayoutParams)source)
                    : new LinearLayout.LayoutParams(dp(root,65),ViewGroup.LayoutParams.WRAP_CONTENT);
            group.addView(item,group.indexOfChild(nativeItem)+1,params);
            if(!save)RuntimeDiagnostics.event(VOICE_MENU_READY);
            Log.i(save?VoiceSave.TAG:TAG,(save?"VOICE_SAVE_MENU_READY stage=":"VOICE_FORWARD_MENU_READY stage=")+stage+" icon="+icon.source
                    +" template="+(modelIcon!=null?"image":top!=null?"compound":"fallback"));
            return true;
        } catch (Throwable t) {
            if(!save)RuntimeDiagnostics.event(VOICE_MENU_ERROR);
            Log.w(TAG,"VOICE_FORWARD_MENU_INJECTION_FAILED kind="+t.getClass().getSimpleName());
            return false;
        }
    }

    /** Only when synchronous preparation cannot find the native item. No timer or visible retry. */
    static void beforeFirstDraw(View root,PopupWindow popup,Object selected,boolean forward,Object saveSelected) {
        if (!matches(root) || selected == null) return;
        ViewTreeObserver observer = root.getViewTreeObserver();
        if (!observer.isAlive()) return;
        final class FirstDraw implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
            void remove() {
                ViewTreeObserver now = root.getViewTreeObserver();
                if (now.isAlive()) now.removeOnPreDrawListener(this);
                if (observer != now && observer.isAlive()) observer.removeOnPreDrawListener(this);
                root.removeOnAttachStateChangeListener(this);
            }
            @Override public boolean onPreDraw() {
                remove();
                if (!popup.isShowing() || selected != VoiceMessageProbe.selectedVoiceMessage()) return true;
                boolean ready = prepare(root,popup,selected,"pre_draw",forward,saveSelected);
                if (!ready) {
                    Log.w(TAG,"VOICE_FORWARD_MENU_SKIPPED reason=template_not_ready");
                    return true; // Fail open: never block the native popup.
                }
                // The new child needs layout before the first visible frame. Suppress only this frame.
                return root.findViewWithTag(ITEM_TAG) == null && root.findViewWithTag(SAVE_TAG) == null;
            }
            @Override public void onViewAttachedToWindow(View v) { }
            @Override public void onViewDetachedFromWindow(View v) { remove(); }
        }
        FirstDraw listener = new FirstDraw();
        root.addOnAttachStateChangeListener(listener);
        observer.addOnPreDrawListener(listener);
    }

    private static void bindClick(View item,View root,PopupWindow popup,Object selected,boolean save) {
        if(item instanceof MatchedWidthItem)((MatchedWidthItem)item).boundMessage=selected;
        item.setOnClickListener(v -> {
            try { popup.dismiss(); } catch (Throwable ignored) { }
            if(!save)RuntimeDiagnostics.event(VOICE_MENU_CLICK);
            if (selected != VoiceMessageProbe.selectedVoiceMessage()) {
                if(!save)RuntimeDiagnostics.event(VOICE_SELECTION_LOST);
                Toast.makeText(root.getContext(),save?"请重新长按语音后保存":"请重新长按语音后转发",Toast.LENGTH_SHORT).show();
                return;
            }
            if(save){ VoiceSave.save(root.getContext(),selected); return; }
            try { VoiceRelayNativeForward.openSelected(root); }
            catch (Throwable t) {
                RuntimeDiagnostics.event(VOICE_FLOW_FAILED);
                Log.w(TAG,"VOICE_FORWARD_MENU_FAILED "+t.getClass().getSimpleName());
                Toast.makeText(root.getContext(),"转发准备失败，请重新打开菜单",Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * A WRAP_CONTENT native item can enforce its width inside its own layout or
     * onMeasure. Copying its outer LayoutParams alone loses that behavior.
     * The favorite item precedes us in the same horizontal row, so its measured
     * width is normally available in the same measurement pass. Respect exact
     * and weighted parent allocations and the available width on small screens.
     */
    private static final class MatchedWidthItem extends LinearLayout {
        private final View template;
        private final LinearLayout row;
        private Object boundMessage;
        MatchedWidthItem(View template, LinearLayout row) {
            super(template.getContext());
            this.template = template;
            this.row = row;
        }
        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            ViewGroup.LayoutParams own = getLayoutParams();
            if (row.getOrientation() == LinearLayout.HORIZONTAL
                    && template.getParent() == row
                    && own instanceof LinearLayout.LayoutParams
                    && own.width == ViewGroup.LayoutParams.WRAP_CONTENT
                    && ((LinearLayout.LayoutParams) own).weight == 0f
                    && View.MeasureSpec.getMode(widthSpec) != View.MeasureSpec.EXACTLY) {
                int width = template.getMeasuredWidth();
                if (width > 0) {
                    if (View.MeasureSpec.getMode(widthSpec) == View.MeasureSpec.AT_MOST)
                        width = Math.min(width, View.MeasureSpec.getSize(widthSpec));
                    if (width > 0)
                        widthSpec = View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY);
                }
            }
            super.onMeasure(widthSpec, heightSpec);
        }
    }

    private static void copyPadding(View from, View to) {
        to.setPadding(from.getPaddingLeft(),from.getPaddingTop(),from.getPaddingRight(),from.getPaddingBottom());
    }
    private static LinearLayout.LayoutParams childParams(View source,ViewGroup nativeItem,int w,int h) {
        ViewGroup.LayoutParams lp = source.getLayoutParams();
        if (source.getParent()==nativeItem && nativeItem instanceof LinearLayout
                && ((LinearLayout)nativeItem).getOrientation()==LinearLayout.VERTICAL
                && lp instanceof LinearLayout.LayoutParams) {
            return new LinearLayout.LayoutParams((LinearLayout.LayoutParams)lp);
        }
        LinearLayout.LayoutParams result = new LinearLayout.LayoutParams(w,h);
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams)lp;
            result.setMargins(m.leftMargin,m.topMargin,m.rightMargin,m.bottomMargin);
        }
        return result;
    }
    private static ViewGroup clickableAncestor(View view) {
        for (int i=0;i<4 && view!=null;i++) {
            if (view.isClickable() && view instanceof ViewGroup) return (ViewGroup)view;
            ViewParent p = view.getParent(); view = p instanceof View ? (View)p : null;
        }
        return null;
    }
    private static TextView findLabel(View view,String label,int[] visited) {
        if (view == null || visited[0]++ >= 110) return null;
        if (view instanceof TextView && label.contentEquals(((TextView)view).getText())) return (TextView)view;
        if (view instanceof ViewGroup) {
            ViewGroup group=(ViewGroup)view;
            for (int i=0;i<group.getChildCount();i++) {
                TextView found=findLabel(group.getChildAt(i),label,visited);
                if (found!=null) return found;
            }
        }
        return null;
    }
    private static ImageView findIcon(View view,int[] visited) {
        if (view==null || visited[0]++>=48 || view.getVisibility()!=View.VISIBLE) return null;
        if (view instanceof ImageView && ((ImageView)view).getDrawable()!=null) return (ImageView)view;
        if (view instanceof ViewGroup) {
            ViewGroup group=(ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++) {
                ImageView found=findIcon(group.getChildAt(i),visited);
                if(found!=null)return found;
            }
        }
        return null;
    }
    private static int dp(View v,float n) { return (int)(v.getResources().getDisplayMetrics().density*n+.5f); }
    private static final class IconResult {
        final Drawable drawable; final String source;
        IconResult(Drawable drawable,String source){this.drawable=drawable;this.source=source;}
    }
    private static IconResult loadIcon(View root,int color) {
        for (String name:new String[]{"icons_filled_share","icons_outlined_share","bottomsheet_icon_transmit","share_filled"}) {
            for (String type:new String[]{"drawable","mipmap"}) {
                try {
                    int id=root.getResources().getIdentifier(name,type,"com.tencent.mm");
                    if (id==0) continue;
                    Drawable icon=root.getContext().getDrawable(id);
                    if (icon==null) continue;
                    icon=icon.mutate(); icon.setTint(color);
                    return new IconResult(icon,"native:"+name);
                } catch (Throwable ignored) { }
            }
        }
        return new IconResult(new ForwardArrow(dp(root,24),color),"local_arrow");
    }
    private static final class SaveArrow extends Drawable {
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int size;
        SaveArrow(int size,int color){this.size=size;paint.setColor(color);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.8f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);}
        @Override public void draw(Canvas canvas){
            Rect b=getBounds();if(b.isEmpty())return;int n=canvas.save();
            canvas.translate(b.left,b.top);canvas.scale(b.width()/24f,b.height()/24f);
            canvas.drawLine(12,3,12,15,paint);canvas.drawLine(7,10,12,15,paint);canvas.drawLine(12,15,17,10,paint);
            Path p=new Path();p.moveTo(4,15);p.lineTo(4,21);p.lineTo(20,21);p.lineTo(20,15);canvas.drawPath(p,paint);canvas.restoreToCount(n);
        }
        @Override public int getIntrinsicWidth(){return size;}
        @Override public int getIntrinsicHeight(){return size;}
        @Override public void setAlpha(int a){paint.setAlpha(a);invalidateSelf();}
        @Override public void setColorFilter(ColorFilter c){paint.setColorFilter(c);invalidateSelf();}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
    /** Monochrome forward arrow when an APK does not expose a named drawable. */
    private static final class ForwardArrow extends Drawable {
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path=new Path();
        private final int size;
        ForwardArrow(int size,int color){this.size=size;paint.setColor(color);paint.setStyle(Paint.Style.FILL);}
        @Override public void draw(Canvas canvas) {
            Rect b=getBounds(); if(b.isEmpty())return;
            int saved=canvas.save();
            canvas.translate(b.left,b.top);canvas.scale(b.width()/24f,b.height()/24f);
            path.reset();path.moveTo(13,3);path.lineTo(22,11);path.lineTo(13,19);path.lineTo(13,14);
            path.cubicTo(8,14,4,15.5f,2,20);path.cubicTo(2.4f,10.8f,6.1f,7.8f,13,7.8f);
            path.close();canvas.drawPath(path,paint);canvas.restoreToCount(saved);
        }
        @Override public int getIntrinsicWidth(){return size;}
        @Override public int getIntrinsicHeight(){return size;}
        @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
        @Override public void setColorFilter(ColorFilter cf){paint.setColorFilter(cf);invalidateSelf();}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
}
