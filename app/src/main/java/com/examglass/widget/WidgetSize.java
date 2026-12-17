package com.examglass.widget;
/** Choose content density from launcher-reported widget dimensions, in dp. */
final class WidgetSize {
    static final int COMPACT=0,REGULAR=1,LARGE=2;
    static int of(int width,int height){
        if(width<210||height<125)return COMPACT;
        if(width>=290&&height>=160)return LARGE;
        return REGULAR;
    }
}
