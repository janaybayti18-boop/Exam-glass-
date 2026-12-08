package com.examglass.widget;
public class CountdownTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        long e=Countdown.END,d=Countdown.DAY,h=Countdown.HOUR;
        Countdown original=new Countdown(e,Countdown.START);
        check(original.days(java.time.ZonedDateTime.parse("2026-12-08T22:32:00+05:30[Asia/Kolkata]").toInstant().toEpochMilli())==77);
        check(original.days(e-d-1)==2);check(original.phase(e-d-1).equals("DAYS"));
        check(original.next(e-d-1)==e-d);check(original.phase(e-d).equals("FINAL"));
        check(original.clockFormat(e-9*h).equals("0%s"));check(original.clockFormat(e-h+1000).equals("00:%s"));
        check(original.phase(e).equals("DONE"));check(original.next(e)==-1);check(original.progress(e)==1000);
        long custom=Countdown.target(2028,3,15,14,30);
        Countdown c=new Countdown(custom,custom-5*d);
        check(c.format("dd MMM yyyy h:mm a").equals("15 Mar 2028 2:30 PM"));
        check(c.days(custom-2*d)==2);check(c.phase(custom-d).equals("FINAL"));check(c.remaining(custom-10_000)==10_000);
        check(c.next(custom-2*d)==custom-d);check(c.progress(custom-5*d)==0);check(c.progress(custom)==1000);check(c.phase(custom).equals("DONE"));
        System.out.println("Default and custom countdown logic: all tests passed.");
    }
}
