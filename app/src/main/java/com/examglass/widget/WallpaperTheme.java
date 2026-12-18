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
            AdaptivePalette palette=Api27.colors(context);
            if(palette!=null) return palette;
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
        static AdaptivePalette colors(Context context) {
            try {
                WallpaperColors colors=WallpaperManager.getInstance(context).getWallpaperColors(WallpaperManager.FLAG_SYSTEM);
                if(colors!=null && colors.getPrimaryColor()!=null) {
                    int p=colors.getPrimaryColor().toArgb();
                    int s=colors.getSecondaryColor()==null?p:colors.getSecondaryColor().toArgb();
                    int t=colors.getTertiaryColor()==null?p:colors.getTertiaryColor().toArgb();
                    return AdaptivePalette.from(p,s,t);
                }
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
        int widthDp=Math.max(100,options==null?250:options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,250));
        int heightDp=Math.max(85,options==null?135:options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,135));
        // Bound bitmap memory; render with the requested widget proportions.
        float scale=Math.min(2f,Math.min(600f/widthDp,400f/heightDp));
        int width=Math.max(1,Math.round(widthDp*scale)),height=Math.max(1,Math.round(heightDp*scale));
        views.setImageViewBitmap(R.id.glass_background,glass(p,width,height,scale));
        int size=WidgetSize.of(widthDp,heightDp);
        int padding=size==WidgetSize.COMPACT?7:size==WidgetSize.LARGE?18:16;
        int panelDp=size==WidgetSize.COMPACT?28:size==WidgetSize.LARGE?43:38;
        int panelWidth=Math.max(1,Math.round((widthDp-2*padding)*scale));
        int panelHeight=Math.max(1,Math.round(panelDp*scale));
        views.setImageViewBitmap(R.id.clock_glass,clockGlass(p,panelWidth,panelHeight,scale));
        views.setTextColor(R.id.days,p.text);
        views.setTextColor(R.id.clock,p.text);
        views.setTextColor(R.id.heading,p.label);
        views.setTextColor(R.id.unit,p.label);
        views.setTextColor(R.id.date,p.label);
        views.setImageViewBitmap(R.id.progress,progress(p,progress));
        views.setContentDescription(R.id.progress,"Countdown progress "+Math.round(progress/10f)+"%");
    }

    /** Premium 2.0's double rim and vertical glass, tinted with the wallpaper palette. */
    private static Bitmap glass(AdaptivePalette p,int w,int h,float scale) {
        Bitmap bitmap=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(bitmap);
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        float radius=Math.min(26*scale,Math.min(w,h)/2f);
        float stroke=Math.max(1,scale);
        float inset=stroke/2f;
        RectF rect=new RectF(inset,inset,w-inset,h-inset);
        int mid=AdaptivePalette.blend(p.top,p.bottom,.78);
        paint.setShader(new LinearGradient(0,0,0,h,
            new int[]{p.translucent(p.top),p.translucent(mid),p.translucent(p.bottom)},
            new float[]{0f,.55f,1f},Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect,radius,radius,paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(stroke);
        int rim=AdaptivePalette.blend(p.border,p.text,.28);
        paint.setColor((190<<24)|(rim&0xffffff));
        canvas.drawRoundRect(rect,radius,radius,paint);
        float inner=2*scale+inset;
        RectF second=new RectF(inner,inner,w-inner,h-inner);
        paint.setColor((100<<24)|(rim&0xffffff));
        canvas.drawRoundRect(second,Math.max(1,radius-2*scale),Math.max(1,radius-2*scale),paint);
        return bitmap;
    }

    /** A distinct inset timer panel, not a second opaque widget. */
    private static Bitmap clockGlass(AdaptivePalette p,int w,int h,float scale) {
        Bitmap bitmap=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(bitmap);
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        float stroke=Math.max(1,scale),radius=Math.min(11*scale,h/2f);
        RectF rect=new RectF(stroke/2,stroke/2,w-stroke/2,h-stroke/2);
        int top=(176<<24)|(p.top&0xffffff);
        int middle=(80<<24)|(AdaptivePalette.blend(p.top,p.bottom,.65)&0xffffff);
        int bottom=(180<<24)|(p.bottom&0xffffff);
        paint.setShader(new LinearGradient(0,0,0,h,new int[]{top,middle,bottom},
                new float[]{0f,.5f,1f},Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect,radius,radius,paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(stroke);
        int rim=AdaptivePalette.blend(p.border,p.text,.20);
        paint.setColor((150<<24)|(rim&0xffffff));
        canvas.drawRoundRect(rect,radius,radius,paint);
        return bitmap;
    }

    private static Bitmap progress(AdaptivePalette p,int value) {
        int w=480,h=6;
        Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(b);
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor((148<<24)|(p.track&0xffffff));
        canvas.drawRoundRect(new RectF(0,0,w,h),3,3,paint);
        int filled=Math.max(0,Math.min(w,Math.round(w*value/1000f)));
        if(filled>0) {
            paint.setColor(p.accent);
            canvas.drawRoundRect(new RectF(0,0,filled,h),3,3,paint);
        }
        return b;
    }
}
