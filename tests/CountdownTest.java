package com.examglass.widget;
public class CountdownTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        long e=Countdown.END,d=Countdown.DAY,h=Countdown.HOUR;
        Countdown c=new Countdown(e,Countdown.START);
        long now=e-76*d-11*h-27*60_000-15_000;
        check(c.days(now)==76);check(c.clockSeconds(now)==11*3600+27*60+15);
        check(c.clockMillis(now)==11*h+27*60_000+15_000);
        check(c.days(e-2*d)==2);check(c.clockSeconds(e-2*d)==0);
        check(c.next(e-2*d)==e-2*d+1000);
        check(c.days(e-2*d+1000)==1);check(c.clockSeconds(e-2*d+1000)==86399);
        check(c.clockFormat(e-2*d+1000).equals("%s"));
        check(c.clockFormat(e-9*h).equals("0%s"));
        check(c.clockFormat(e-h+1000).equals("00:%s"));
        check(c.next(e-9*h)==e-h+1000);
        check(c.next(e-59*60_000)==e);
        check(c.days(e)==0);check(c.clockSeconds(e)==0);check(c.next(e)==-1);check(c.progress(e)==1000);
        long custom=Countdown.target(2028,3,15,14,30);
        Countdown x=new Countdown(custom,custom-5*d);
        check(x.format("dd MMM yyyy h:mm a").equals("15 Mar 2028 2:30 PM"));
        check(x.days(custom-3*d-1000)==3);check(x.clockSeconds(custom-3*d-1000)==1);
        System.out.println("Continuous countdown and date rollover tests passed.");
    }
}