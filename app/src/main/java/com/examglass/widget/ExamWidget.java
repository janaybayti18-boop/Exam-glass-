package com.examglass.widget;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.RemoteViews;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
public class ExamWidget extends AppWidgetProvider {
    static final String REFRESH="com.examglass.widget.REFRESH";
    static PendingIntent alarmIntent(Context c) { return PendingIntent.getBroadcast(c,10,new Intent(c,ExamWidget.class).setAction(REFRESH),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE); }
    private static final ExecutorService WORKER=Executors.newSingleThreadExecutor();
    static void refreshAsync(Context context) {
        Context app=context.getApplicationContext();
        WORKER.execute(()->refresh(app));
    }
    @Override public void onDisabled(Context c) {
        WallpaperTheme.stopWatching();
        ((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).cancel(alarmIntent(c));
    }
    @Override public void onReceive(Context c,Intent i) {
        super.onReceive(c,i);
        String a=i.getAction();
        if(REFRESH.equals(a)||Intent.ACTION_BOOT_COMPLETED.equals(a)||Intent.ACTION_TIME_CHANGED.equals(a)||
                Intent.ACTION_TIMEZONE_CHANGED.equals(a)||Intent.ACTION_MY_PACKAGE_REPLACED.equals(a)||
                AppWidgetManager.ACTION_APPWIDGET_UPDATE.equals(a)||AppWidgetManager.ACTION_APPWIDGET_ENABLED.equals(a)||
                AppWidgetManager.ACTION_APPWIDGET_OPTIONS_CHANGED.equals(a)||AppWidgetManager.ACTION_APPWIDGET_RESTORED.equals(a)||
                "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED".equals(a)) {
            Context app=c.getApplicationContext();
            PendingResult pending=goAsync();
            WORKER.execute(()->{try{refresh(app);}finally{if(pending!=null)pending.finish();}});
        }
    }
    static void refresh(Context c) {
        AppWidgetManager m=AppWidgetManager.getInstance(c);
        int[] ids=m.getAppWidgetIds(new ComponentName(c,ExamWidget.class));
        if(ids.length==0){WallpaperTheme.stopWatching();return;}
        WallpaperTheme.watch(c);
        AdaptivePalette palette=WallpaperTheme.palette(c);
        ExamSettings settings=ExamSettings.load(c);
        Countdown exam=settings.countdown;
        long now=System.currentTimeMillis(),remaining=exam.remaining(now);
        int mode=settings.mode;
        for(int id:ids) {
            Bundle options=m.getAppWidgetOptions(id);
            int width=options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,250);
            int height=options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,135);
            int size=WidgetSize.of(width,height);
            int layout=size==WidgetSize.COMPACT?R.layout.widget_exam_compact:size==WidgetSize.LARGE?R.layout.widget_exam_large:R.layout.widget_exam;
            RemoteViews v=new RemoteViews(c.getPackageName(),layout);
            v.setOnClickPendingIntent(R.id.card,PendingIntent.getActivity(c,1,new Intent(c,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
            WallpaperTheme.apply(c,v,options,palette,exam.progress(now));
            boolean details=size!=WidgetSize.COMPACT;
            v.setViewVisibility(R.id.heading,details&&settings.showTitle?View.VISIBLE:View.GONE);
            v.setTextViewText(R.id.heading,settings.title.toUpperCase(java.util.Locale.ENGLISH));
            v.setViewVisibility(R.id.date,details&&settings.showDate&&exam.configured()?View.VISIBLE:View.GONE);
            v.setViewVisibility(R.id.progress,details&&settings.showProgress&&exam.configured()?View.VISIBLE:View.GONE);
            v.setTextViewText(R.id.date,exam.configured()?exam.widgetDate().toUpperCase(java.util.Locale.ENGLISH):"");
            v.setViewVisibility(R.id.unit,View.GONE);
            v.setViewVisibility(R.id.days,View.VISIBLE);
            v.setViewVisibility(R.id.clock_panel,View.GONE);
            v.setChronometer(R.id.clock,SystemClock.elapsedRealtime(),null,false);

            if(!exam.configured()){
                v.setTextViewText(R.id.days,"Set timer");
                v.setViewVisibility(R.id.unit,View.VISIBLE);
                v.setTextViewText(R.id.unit,"TAP TO EDIT");
            }else if(remaining==0){
                v.setTextViewText(R.id.days,"Time!");
                v.setViewVisibility(R.id.unit,View.VISIBLE);
                v.setTextViewText(R.id.unit,"COUNTDOWN COMPLETE");
            }else if(mode==Countdown.DAYS_ONLY){
                v.setTextViewText(R.id.days,Long.toString(exam.days(now)));
                v.setViewVisibility(R.id.unit,View.VISIBLE);
                v.setTextViewText(R.id.unit,"DAYS LEFT");
            }else {
                if(mode==Countdown.DAYS_AND_TIME){
                    long d=exam.fullDays(now);
                    v.setTextViewText(R.id.days,Long.toString(d));
                    v.setViewVisibility(R.id.unit,View.VISIBLE);
                    v.setTextViewText(R.id.unit,"DAYS LEFT");
                }else v.setViewVisibility(R.id.days,View.GONE);
                v.setViewVisibility(R.id.clock_panel,View.VISIBLE);
                long part=exam.clockRemaining(mode,now);
                v.setChronometerCountDown(R.id.clock,true);
                v.setChronometer(R.id.clock,SystemClock.elapsedRealtime()+part,Countdown.clockFormat(part),true);
            }
            m.updateAppWidget(id,v);
        }
        schedule(c,exam.next(mode,now));
    }
    static void schedule(Context c,long at) {
        AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent p=alarmIntent(c); a.cancel(p);
        if(at<0) return;
        try {
            if(Build.VERSION.SDK_INT<31 || a.canScheduleExactAlarms()) { a.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,p); return; }
        } catch(SecurityException ignored) { }
        a.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,p);
    }
}
