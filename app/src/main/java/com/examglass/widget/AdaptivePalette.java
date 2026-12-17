package com.examglass.widget;

/** Pure color math, independent of Android, so contrast can be tested on the JVM. */
final class AdaptivePalette {
    static final int ALPHA=240;
    final int top,bottom,border,text,label,accent,track;
    final boolean light;
    private AdaptivePalette(int top,int bottom,int border,int text,int label,int accent,int track,boolean light) {
        this.top=top;this.bottom=bottom;this.border=border;this.text=text;this.label=label;
        this.accent=accent;this.track=track;this.light=light;
    }
    static AdaptivePalette from(int seed) {
        seed=seed|0xff000000;
        boolean light=luminance(seed)>=0.44;
        int base=light?0xfff6f7f8:0xff101216;
        int top=blend(base,seed,light?0.23:0.31);
        int bottom=blend(base,seed,light?0.13:0.18);
        int foreground=light?0xff101216:0xfff9fafc;
        int text=readable(blend(foreground,seed,0.20),foreground,top,bottom);
        int label=readable(blend(foreground,seed,0.32),foreground,top,bottom);
        int accent=readable(seed,foreground,top,bottom);
        int border=blend(top,foreground,0.24);
        int track=blend(bottom,foreground,0.20);
        return new AdaptivePalette(top,bottom,border,text,label,accent,track,light);
    }
    static AdaptivePalette neutral() { return from(0xff30343b); }
    static int blend(int a,int b,double weight) {
        return 0xff000000 | (channel(a,b,16,weight)<<16) | (channel(a,b,8,weight)<<8) | channel(a,b,0,weight);
    }
    private static int channel(int a,int b,int shift,double weight) {
        return (int)Math.round(((a>>>shift)&255)*(1-weight)+((b>>>shift)&255)*weight);
    }
    static int translucent(int color) { return (ALPHA<<24)|(color&0xffffff); }
    private static double linear(int c) {
        double v=c/255.0;
        return v<=0.04045?v/12.92:Math.pow((v+0.055)/1.055,2.4);
    }
    static double luminance(int c) {
        return 0.2126*linear((c>>>16)&255)+0.7152*linear((c>>>8)&255)+0.0722*linear(c&255);
    }
    static double contrast(int a,int b) {
        double x=luminance(a),y=luminance(b);
        return (Math.max(x,y)+0.05)/(Math.min(x,y)+0.05);
    }
    /** Check both endpoints over very dark and very bright underlying wallpaper. */
    static double worstContrast(int ink,int top,int bottom) {
        double worst=Double.POSITIVE_INFINITY;
        for(int surface:new int[]{top,bottom})
            for(int backdrop:new int[]{0xff000000,0xffffffff})
                worst=Math.min(worst,contrast(ink,blend(backdrop,surface,ALPHA/255.0)));
        return worst;
    }
    private static int readable(int preferred,int foreground,int top,int bottom) {
        for(int step=0;step<=20;step++) {
            int candidate=blend(preferred,foreground,step/20.0);
            if(worstContrast(candidate,top,bottom)>=4.5) return candidate;
        }
        return foreground;
    }
}
