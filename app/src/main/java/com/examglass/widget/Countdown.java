package com.examglass.widget;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
final class Countdown {
    static final long HOUR=3_600_000L, DAY=24*HOUR;
    static final ZoneId ZONE=ZoneId.of("Asia/Kolkata");
    static final long END=ZonedDateTime.of(2027,2,23,10,0,0,0,ZONE).toInstant().toEpochMilli();
    static final long START=ZonedDateTime.of(2026,12,8,0,0,0,0,ZONE).toInstant().toEpochMilli();
    final long end,start;
    Countdown(long end,long start){this.end=end;this.start=start;}
    static ZonedDateTime local(long millis){return Instant.ofEpochMilli(millis).atZone(ZONE);}
    static long target(int year,int month,int day,int hour,int minute){return ZonedDateTime.of(year,month,day,hour,minute,0,0,ZONE).toInstant().toEpochMilli();}
    String format(String pattern){return local(end).format(DateTimeFormatter.ofPattern(pattern,Locale.ENGLISH));}
    long remaining(long now) { return Math.max(0,end-now); }
    long seconds(long now){return (remaining(now)+999)/1000;}
    long days(long now){return seconds(now)/86400;}
    long clockSeconds(long now){return seconds(now)%86400;}
    long clockMillis(long now){return Math.max(0,remaining(now)-days(now)*DAY);}
    String clockFormat(long now){long h=clockSeconds(now)/3600;return h==0?"00:%s":h<10?"0%s":"%s";}
    long next(long now){
        if(remaining(now)==0)return -1;
        long day=days(now),sec=clockSeconds(now);
        if(sec==0&&day>0)return end-day*DAY+1000;
        if(sec>=36000)return end-day*DAY-36000*1000L+1000;
        if(sec>=3600)return end-day*DAY-3600*1000L+1000;
        return end-day*DAY;
    }
    int progress(long now) { if(end<=start)return now>=end?1000:0; return (int)Math.max(0,Math.min(1000,1000.0*(now-start)/(end-start))); }
}
