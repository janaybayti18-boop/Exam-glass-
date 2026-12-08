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
    long days(long now) { long r=remaining(now); return (r+DAY-1)/DAY; }
    String phase(long now) { long r=remaining(now); return r==0?"DONE":r<=DAY?"FINAL":"DAYS"; }
    String clockFormat(long now) { long r=remaining(now); return r<HOUR?"00:%s":r<10*HOUR?"0%s":"%s"; }
    long next(long now) {
        long r=remaining(now);
        if(r==0) return -1;
        if(r>DAY) return end-(days(now)-1)*DAY;
        if(r>=10*HOUR) return end-10*HOUR+1000;
        if(r>=HOUR) return end-HOUR+1000;
        return end;
    }
    int progress(long now) { if(end<=start)return now>=end?1000:0; return (int)Math.max(0,Math.min(1000,1000.0*(now-start)/(end-start))); }
}
