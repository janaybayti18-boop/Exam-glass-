package com.examglass.widget;
import android.content.Context;
import android.content.SharedPreferences;

final class ExamSettings {
    final Countdown countdown;
    final int mode;
    final String title;
    final boolean showDate,showProgress,showTitle;
    private ExamSettings(Countdown countdown,int mode,String title,boolean showDate,boolean showProgress,boolean showTitle){
        this.countdown=countdown;this.mode=mode;this.title=title;this.showDate=showDate;this.showProgress=showProgress;this.showTitle=showTitle;
    }
    static ExamSettings load(Context c){
        SharedPreferences p=c.getSharedPreferences("exam_settings",Context.MODE_PRIVATE);
        // Previously explicitly saved countdowns remain intact. New installs have no fixed date.
        long end=p.getLong("end",0),start=p.getLong("start",0);
        int mode=p.getInt("mode",Countdown.DAYS_AND_TIME);
        if(mode<Countdown.DAYS_ONLY||mode>Countdown.TOTAL_HOURS)mode=Countdown.DAYS_AND_TIME;
        return new ExamSettings(new Countdown(end,start),mode,p.getString("title","Exam countdown"),
                p.getBoolean("show_date",true),p.getBoolean("show_progress",true),p.getBoolean("show_title",true));
    }
    static void save(Context c,long end,int mode,String title,boolean date,boolean progress,boolean showTitle){
        ExamSettings previous=load(c);
        SharedPreferences.Editor e=c.getSharedPreferences("exam_settings",Context.MODE_PRIVATE).edit();
        if(previous.countdown.end!=end)e.putLong("end",end).putLong("start",System.currentTimeMillis());
        e.putInt("mode",mode).putString("title",title.trim().isEmpty()?"Exam countdown":title.trim())
                .putBoolean("show_date",date).putBoolean("show_progress",progress).putBoolean("show_title",showTitle).apply();
    }
    static void clear(Context c){c.getSharedPreferences("exam_settings",Context.MODE_PRIVATE).edit().remove("end").remove("start").apply();}
}
