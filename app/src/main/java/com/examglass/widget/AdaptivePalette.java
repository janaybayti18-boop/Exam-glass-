package com.examglass.widget;

/** Pure color math: multiple wallpaper swatches, tint and adaptive opacity. */
final class AdaptivePalette {
    final int top,bottom,border,text,label,accent,track,alpha,tint;
    final boolean light;
    private AdaptivePalette(int top,int bottom,int border,int text,int label,int accent,int track,int alpha,int tint,boolean light) {
        this.top=top;this.bottom=bottom;this.border=border;this.text=text;this.label=label;
        this.accent=accent;this.track=track;this.alpha=alpha;this.tint=tint;this.light=light;
    }
    static AdaptivePalette from(int primary,int... others) {
        int seed=primary|0xff000000;
        int[] colors=new int[1+others.length];
        colors[0]=seed;
        for(int i=0;i<others.length;i++) colors[i+1]=others[i]|0xff000000;
        boolean light=luminance(seed)>=0.44;
        int tint=seed;
        double best=-1;
        for(int value:colors) if(luminance(value)>.035 && score(value)>best) {
            best=score(value);tint=value;
        }
        int secondary=tint;
        best=-1;
        for(int value:colors) if(distance(value,tint)>48 && luminance(value)>.025 && score(value)>best) {
            best=score(value);secondary=value;
        }
        int base=light?0xfff6f7f8:0xff101216;
        int foreground=light?0xff101216:0xffffffff;
        int top=blend(base,tint,light?.25:.36);
        int bottom=blend(base,secondary,light?.17:.23);
        int alpha=163; // start near 64% opacity, increase only to preserve contrast
        while(alpha<238 && worstContrast(foreground,top,bottom,alpha)<4.7) alpha++;
        if(worstContrast(foreground,top,bottom,alpha)<4.5) {
            top=blend(top,base,.40);bottom=blend(bottom,base,.40);alpha=212;
        }
        int text=readable(blend(foreground,tint,.25),foreground,top,bottom,alpha,4.5);
        int label=readable(blend(foreground,secondary,.30),foreground,top,bottom,alpha,4.5);
        int accent=readable(tint,foreground,top,bottom,alpha,3.0);
        int border=blend(top,accent,.40),track=blend(bottom,foreground,.20);
        return new AdaptivePalette(top,bottom,border,text,label,accent,track,alpha,tint,light);
    }
    static AdaptivePalette neutral(){return from(0xff30343b);}
    private static double score(int c){return 1.2*saturation(c)+.46*Math.sqrt(luminance(c));}
    private static double saturation(int c){
        int r=(c>>>16)&255,g=(c>>>8)&255,b=c&255;
        int max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b));
        return max==0?0:(double)(max-min)/max;
    }
    private static double distance(int a,int b) {
        int r=((a>>>16)&255)-((b>>>16)&255),g=((a>>>8)&255)-((b>>>8)&255),z=(a&255)-(b&255);
        return Math.sqrt(r*r+g*g+z*z);
    }
    static int blend(int a,int b,double weight) {
        return 0xff000000|(channel(a,b,16,weight)<<16)|(channel(a,b,8,weight)<<8)|channel(a,b,0,weight);
    }
    private static int channel(int a,int b,int shift,double weight) {
        return (int)Math.round(((a>>>shift)&255)*(1-weight)+((b>>>shift)&255)*weight);
    }
    int translucent(int color){return (alpha<<24)|(color&0xffffff);}
    private static double linear(int c){double v=c/255.0;return v<=.04045?v/12.92:Math.pow((v+.055)/1.055,2.4);}
    static double luminance(int c){return .2126*linear((c>>>16)&255)+.7152*linear((c>>>8)&255)+.0722*linear(c&255);}
    static double contrast(int a,int b){
        double x=luminance(a),y=luminance(b);return (Math.max(x,y)+.05)/(Math.min(x,y)+.05);
    }
    static double worstContrast(int ink,int top,int bottom,int alpha) {
        double worst=Double.POSITIVE_INFINITY;
        for(int surface:new int[]{top,bottom})
            for(int backdrop:new int[]{0xff000000,0xffffffff})
                worst=Math.min(worst,contrast(ink,blend(backdrop,surface,alpha/255.0)));
        return worst;
    }
    private static int readable(int preferred,int foreground,int top,int bottom,int alpha,double target){
        for(int step=0;step<=20;step++){
            int candidate=blend(preferred,foreground,step/20.0);
            if(worstContrast(candidate,top,bottom,alpha)>=target)return candidate;
        }
        return foreground;
    }
}
