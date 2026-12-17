package com.examglass.widget;
import java.time.ZoneId;
public class CountdownTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        long e=Countdown.target(2028,3,15,14,30,ZoneId.of("Asia/Kolkata")),d=Countdown.DAY,h=Countdown.HOUR;
        Countdown c=new Countdown(e,e-5*d);
        Countdown unset=new Countdown(0,0);
        check(!unset.configured());check(unset.remaining(e)==0);check(unset.next(Countdown.DAYS_AND_TIME,e)==-1);
        check(c.configured());check(c.days(e-d-1)==2);check(c.fullDays(e-d-1)==1);
        check(c.next(Countdown.DAYS_ONLY,e-d-1)==e-d);
        check(c.days(e-d)==1);check(c.fullDays(e-d)==1);check(c.clockRemaining(Countdown.DAYS_AND_TIME,e-d)==0);
        check(c.next(Countdown.DAYS_AND_TIME,e-d)==e-d+1);
        check(c.fullDays(e-d+1)==0);check(c.clockRemaining(Countdown.DAYS_AND_TIME,e-d+1)==d-1);
        check(c.clockRemaining(Countdown.DAYS_AND_TIME,e-2*d-5*h)==5*h);
        check(c.clockRemaining(Countdown.TOTAL_HOURS,e-2*d-5*h)==2*d+5*h);
        check(Countdown.clockFormat(9*h).equals("0%s"));check(Countdown.clockFormat(h-1000).equals("00:%s"));
        check(c.next(Countdown.TOTAL_HOURS,e-12*h)==e-10*h+1);
        check(c.next(Countdown.DAYS_AND_TIME,e-2*d-12*h)==e-2*d-10*h+1);
        check(c.next(Countdown.DAYS_AND_TIME,e-2*d-1000)==e-2*d+1);
        check(c.progress(e-5*d)==0);check(c.progress(e)==1000);
        check(c.next(Countdown.DAYS_ONLY,e)==-1);check(c.next(Countdown.TOTAL_HOURS,e)==-1);
        check(WidgetSize.of(100,85)==WidgetSize.COMPACT);check(WidgetSize.of(300,90)==WidgetSize.COMPACT);
        check(WidgetSize.of(250,135)==WidgetSize.REGULAR);check(WidgetSize.of(330,180)==WidgetSize.LARGE);
        System.out.println("User-selected countdown modes, day boundaries and responsive sizes: all tests passed.");
    }
}
