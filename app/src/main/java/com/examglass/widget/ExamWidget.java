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
public class ExamWidget extends AppWidgetProvider {
    static final String REFRESH="com.examglass.discipline.REFRESH";
    static PendingIntent alarmIntent(Context c) { return PendingIntent.getBroadcast(c,10,new Intent(c,ExamWidget.class).setAction(REFRESH),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE); }
    @Override public void onUpdate(Context c,AppWidgetManager manager,int[] ids) { refresh(c); }
    @Override public void onAppWidgetOptionsChanged(Context c,AppWidgetManager m,int id,Bundle options) { refresh(c); }
    @Override public void onEnabled(Context c) { refresh(c); }
    @Override public void onDisabled(Context c) { ((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).cancel(alarmIntent(c)); }
    @Override public void onReceive(Context c,Intent i) {
        super.onReceive(c,i);
        String a=i.getAction();
        if(REFRESH.equals(a)||Intent.ACTION_BOOT_COMPLETED.equals(a)||Intent.ACTION_TIME_CHANGED.equals(a)||Intent.ACTION_TIMEZONE_CHANGED.equals(a)||Intent.ACTION_MY_PACKAGE_REPLACED.equals(a)||"android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED".equals(a)) refresh(c);
    }
    static void refresh(Context c) {
        AppWidgetManager m=AppWidgetManager.getInstance(c);
        int[] ids=m.getAppWidgetIds(new ComponentName(c,ExamWidget.class));
        if(ids.length==0) return;
        Countdown exam=ExamSettings.load(c);
        long now=System.currentTimeMillis(), remaining=exam.remaining(now);
        String phase=exam.phase(now);
        for(int id:ids) {
            RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_exam);
            v.setOnClickPendingIntent(R.id.card,PendingIntent.getActivity(c,1,new Intent(c,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
            v.setProgressBar(R.id.progress,1000,exam.progress(now),false);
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
