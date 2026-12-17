package com.examglass.widget;

import android.app.WallpaperColors;
import android.app.WallpaperManager;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.RemoteViews;

/** Uses only Android's wallpaper color summary; never loads the wallpaper image. */
final class WallpaperTheme {
    private WallpaperTheme() {}

    static AdaptivePalette palette(Context context) {
        if(Build.VERSION.SDK_INT>=27) {
            Integer seed=Api27.seed(context);
            if(seed!=null) return AdaptivePalette.from(seed);
        }
        if(Build.VERSION.SDK_INT>=31) {
            try { return AdaptivePalette.from(context.getColor(android.R.color.system_accent1_500)); }
            catch(RuntimeException ignored) { }
        }
        return AdaptivePalette.neutral();
    }

    /** Immediate updates when the process is alive; periodic widget updates cover process death. */
    static void watch(Context context) {
        if(Build.VERSION.SDK_INT>=27) Api27.watch(context);
    }
    static void stopWatching() {
        if(Build.VERSION.SDK_INT>=27) Api27.stop();
    }

    // Isolate API 27 types so Android 8.0 can safely use the neutral fallback.
    private static final class Api27 {
        private static WallpaperManager manager;
        private static WallpaperManager.OnColorsChangedListener listener;
        static Integer seed(Context context) {
            try {
                WallpaperColors colors=WallpaperManager.getInstance(context)
                        .getWallpaperColors(WallpaperManager.FLAG_SYSTEM);
                if(colors!=null && colors.getPrimaryColor()!=null) return colors.getPrimaryColor().toArgb();
            } catch(RuntimeException ignored) { }
            return null;
        }
        static synchronized void watch(Context context) {
            if(listener!=null) return;
            try {
                Context app=context.getApplicationContext();
                WallpaperManager wm=WallpaperManager.getInstance(app);
                WallpaperManager.OnColorsChangedListener next=(colors,which)->{
                    if((which & WallpaperManager.FLAG_SYSTEM)!=0) ExamWidget.refreshAsync(app);
                };
                wm.addOnColorsChangedListener(next,new Handler(Looper.getMainLooper()));
                manager=wm;listener=next;
            } catch(RuntimeException ignored) { }
        }
        static synchronized void stop() {
            if(listener==null)return;
            try { manager.removeOnColorsChangedListener(listener); } catch(RuntimeException ignored) { }
            listener=null;manager=null;
        }
    }

    static void apply(Context c,RemoteViews views,Bundle options,AdaptivePalette p,int progress) {
        int widthDp=Math.max(230,options==null?250:options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,250));
        int heightDp=Math.max(110,options==null?115:options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,115));
        // Bound bitmap memory; render with the requested widget proportions.
        float scale=Math.min(2f,Math.min(600f/widthDp,400f/heightDp));
        int width=Math.max(1,Math.round(widthDp*scale)),height=Math.max(1,Math.round(heightDp*scale));
        views.setImageViewBitmap(R.id.glass_background,glass(p,width,height,scale));
        views.setTextColor(R.id.days,p.text);
        views.setTextColor(R.id.clock,p.text);
        views.setTextColor(R.id.heading,p.label);
        views.setTextColor(R.id.unit,p.label);
        views.setTextColor(R.id.date,p.label);
        views.setImageViewBitmap(R.id.progress,progress(p,progress));
        views.setContentDescription(R.id.progress,"Countdown progress "+Math.round(progress/10f)+"%");
    }

    private static Bitmap glass(AdaptivePalette p,int w,int h,float scale) {
        Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(b);
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        float radius=Math.min(24*scale,Math.min(w,h)/2f);
        float inset=Math.max(0.5f,scale/2f);
        RectF rect=new RectF(inset,inset,w-inset,h-inset);
        paint.setShader(new LinearGradient(0,0,0,h,
                AdaptivePalette.translucent(p.top),AdaptivePalette.translucent(p.bottom),Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect,radius,radius,paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1,scale));
        paint.setColor(p.border);
        canvas.drawRoundRect(rect,radius,radius,paint);
        return b;
    }

    private static Bitmap progress(AdaptivePalette p,int value) {
        int w=480,h=6;
        Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(b);
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(p.track);
        canvas.drawRoundRect(new RectF(0,0,w,h),3,3,paint);
        int filled=Math.max(0,Math.min(w,Math.round(w*value/1000f)));
        if(filled>0) {
            paint.setColor(p.accent);
            canvas.drawRoundRect(new RectF(0,0,filled,h),3,3,paint);
        }
        return b;
    }
}
