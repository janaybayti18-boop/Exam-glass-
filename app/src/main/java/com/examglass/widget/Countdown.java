package com.examglass.widget;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** No forced final phase: the user chooses the display mode. */
final class Countdown {
    static final long HOUR=3_600_000L,DAY=24*HOUR;
    static final int DAYS_ONLY=0,DAYS_AND_TIME=1,TOTAL_HOURS=2;
    final long end,start;
    Countdown(long end,long start){this.end=end;this.start=start;}
    static ZonedDateTime local(long millis){return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault());}
    static long target(int year,int month,int day,int hour,int minute){
        return target(year,month,day,hour,minute,ZoneId.systemDefault());
    }
    static long target(int year,int month,int day,int hour,int minute,ZoneId zone){
        return ZonedDateTime.of(year,month,day,hour,minute,0,0,zone).toInstant().toEpochMilli();
    }
    boolean configured(){return end>0;}
    String format(String pattern){return local(end).format(DateTimeFormatter.ofPattern(pattern,Locale.ENGLISH));}
    String widgetDate() {
        String zone=ZoneId.systemDefault().getId();
        String abbreviation=("Asia/Kolkata".equals(zone)||"Asia/Calcutta".equals(zone))?"IST":format("z");
        return format("dd MMM · h:mm a")+" "+abbreviation;
    }
    long remaining(long now){return configured()?Math.max(0,end-now):0;}
    long days(long now){long r=remaining(now);return (r+DAY-1)/DAY;}
    long fullDays(long now){return remaining(now)/DAY;}
    long clockRemaining(int mode,long now){long r=remaining(now);return mode==DAYS_AND_TIME?r%DAY:r;}
    static String clockFormat(long r){return r<HOUR?"00:%s":r<10*HOUR?"0%s":"%s";}
    long next(int mode,long now){
        long r=remaining(now);
        if(r==0)return -1;
        if(mode==DAYS_ONLY)return end-(days(now)-1)*DAY;
        long part=clockRemaining(mode,now);
        long target=now+part;
        if(mode==DAYS_AND_TIME && part==0)return Math.min(end,now+1);
        long next=target;
        if(part>=10*HOUR)next=target-10*HOUR+1;
        else if(part>=HOUR)next=target-HOUR+1;
        // Refresh just after a day boundary, when the days count has changed.
        else if(mode==DAYS_AND_TIME && target<end)next=target+1;
        return Math.min(end,Math.max(now+1,next));
    }
    int progress(long now){
        if(!configured())return 0;
        if(end<=start)return now>=end?1000:0;
        return (int)Math.max(0,Math.min(1000,1000.0*(now-start)/(end-start)));
    }
}
