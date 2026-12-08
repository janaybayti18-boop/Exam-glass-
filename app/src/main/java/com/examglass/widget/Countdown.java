package com.examglass.widget;
import java.time.ZonedDateTime;
import java.time.ZoneId;
final class Countdown {
    static final long HOUR=3_600_000L, DAY=24*HOUR;
    static final long END=ZonedDateTime.of(2027,2,23,10,0,0,0,ZoneId.of("Asia/Kolkata")).toInstant().toEpochMilli();
    static final long START=ZonedDateTime.of(2026,12,8,0,0,0,0,ZoneId.of("Asia/Kolkata")).toInstant().toEpochMilli();
    static long remaining(long now) { return Math.max(0,END-now); }
    static long days(long now) { long r=remaining(now); return (r+DAY-1)/DAY; }
    static String phase(long now) { long r=remaining(now); return r==0?"DONE":r<=DAY?"FINAL":"DAYS"; }
    static String clockFormat(long now) { long r=remaining(now); return r<HOUR?"00:%s":r<10*HOUR?"0%s":"%s"; }
    static long next(long now) {
        long r=remaining(now);
        if(r==0) return -1;
        if(r>DAY) return END-(days(now)-1)*DAY;
        if(r>=10*HOUR) return END-10*HOUR+1000;
        if(r>=HOUR) return END-HOUR+1000;
        return END;
    }
    static int progress(long now) { return (int)Math.max(0,Math.min(1000,1000.0*(now-START)/(END-START))); }
}
