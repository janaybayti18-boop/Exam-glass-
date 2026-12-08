package com.examglass.widget;
import android.content.Context;
import android.content.SharedPreferences;
final class ExamSettings {
    static Countdown load(Context c){
        SharedPreferences p=c.getSharedPreferences("exam_settings",Context.MODE_PRIVATE);
        return new Countdown(p.getLong("end",Countdown.END),p.getLong("start",Countdown.START));
    }
    static void save(Context c,long end){
        Countdown previous=load(c);
        if(previous.end!=end) c.getSharedPreferences("exam_settings",Context.MODE_PRIVATE).edit().putLong("end",end).putLong("start",System.currentTimeMillis()).apply();
    }
}
