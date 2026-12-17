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
        if(ids.length==0) { WallpaperTheme.stopWatching(); return; }
        WallpaperTheme.watch(c);
        AdaptivePalette palette=WallpaperTheme.palette(c);
        Countdown exam=ExamSettings.load(c);
        long now=System.currentTimeMillis(), remaining=exam.remaining(now);
        String phase=exam.phase(now);
        for(int id:ids) {
            RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_exam);
            v.setOnClickPendingIntent(R.id.card,PendingIntent.getActivity(c,1,new Intent(c,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
            WallpaperTheme.apply(c,v,m.getAppWidgetOptions(id),palette,exam.progress(now));
            v.setTextViewText(R.id.date,exam.format("dd MMM  ·  h:mm a").toUpperCase(java.util.Locale.ENGLISH)+" IST");
            if("FINAL".equals(phase)) {
                v.setViewVisibility(R.id.days,View.GONE); v.setViewVisibility(R.id.clock,View.VISIBLE);
                v.setTextViewText(R.id.heading,"THE FINAL COUNTDOWN");
                v.setTextViewText(R.id.unit,"HOURS : MIN : SEC");
                v.setChronometerCountDown(R.id.clock,true);
                v.setChronometer(R.id.clock,SystemClock.elapsedRealtime()+remaining,exam.clockFormat(now),true);
            } else {
                v.setViewVisibility(R.id.days,View.VISIBLE); v.setViewVisibility(R.id.clock,View.GONE);
                v.setChronometer(R.id.clock,SystemClock.elapsedRealtime(),null,false);
                if("DONE".equals(phase)) {
                    v.setTextViewText(R.id.heading,"BOARD EXAM "+exam.format("yyyy")); v.setTextViewText(R.id.days,"All the best!");
                    v.setTextViewText(R.id.unit,"YOU'VE GOT THIS");
                } else {
                    v.setTextViewText(R.id.heading,"BOARD EXAM "+exam.format("yyyy")); v.setTextViewText(R.id.days,Long.toString(exam.days(now)));
                    v.setTextViewText(R.id.unit,"DAYS LEFT");
                }
            }
            m.updateAppWidget(id,v);
        }
        schedule(c,exam.next(now));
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
