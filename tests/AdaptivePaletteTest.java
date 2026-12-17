package com.examglass.widget;
import java.util.Random;
public class AdaptivePaletteTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args) {
        check(AdaptivePalette.from(0xffeeeeee).light);
        check(!AdaptivePalette.from(0xff101010).light);
        check(AdaptivePalette.from(0xff224488).top!=AdaptivePalette.from(0xff882244).top);
        Random random=new Random(13);
        for(int i=0;i<4096;i++) {
            AdaptivePalette p=AdaptivePalette.from(random.nextInt());
            for(int color:new int[]{p.text,p.label,p.accent})
                check(AdaptivePalette.worstContrast(color,p.top,p.bottom)>=4.5);
        }
        System.out.println("Adaptive wallpaper palette: contrast and light/dark tests passed.");
    }
}
