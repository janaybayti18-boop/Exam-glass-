package com.examglass.widget;
public class CountdownTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        long e=Countdown.END,d=Countdown.DAY,h=Countdown.HOUR;
        check(Countdown.days(java.time.ZonedDateTime.parse("2026-12-08T22:32:00+05:30[Asia/Kolkata]").toInstant().toEpochMilli())==77);
        check(Countdown.days(e-d-1)==2);check(Countdown.phase(e-d-1).equals("DAYS"));
        check(Countdown.next(e-d-1)==e-d);check(Countdown.phase(e-d).equals("FINAL"));
        check(Countdown.clockFormat(e-9*h).equals("0%s"));check(Countdown.clockFormat(e-h+1000).equals("00:%s"));
        check(Countdown.phase(e).equals("DONE"));check(Countdown.next(e)==-1);check(Countdown.progress(e)==1000);
        System.out.println("Countdown logic: all tests passed.");
    }
}