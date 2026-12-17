package com.examglass.widget;
import java.util.Random;
public class AdaptivePaletteTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        check(AdaptivePalette.from(0xffeeeeee).light);check(!AdaptivePalette.from(0xff101010).light);
        check(AdaptivePalette.from(0xff224488).top!=AdaptivePalette.from(0xff882244).top);
        AdaptivePalette space=AdaptivePalette.from(0xff0b0d10,0xffaa7954,0xffddd2c2);
        check(space.tint==0xffaa7954);check(space.alpha<225);
        Random random=new Random(13);
        for(int i=0;i<6000;i++){
            AdaptivePalette p=AdaptivePalette.from(random.nextInt(),random.nextInt(),random.nextInt());
            check(p.alpha>=163&&p.alpha<=238);
            for(int color:new int[]{p.text,p.label})
                check(AdaptivePalette.worstContrast(color,p.top,p.bottom,p.alpha)>=4.5);
            check(AdaptivePalette.worstContrast(p.accent,p.top,p.bottom,p.alpha)>=3.0);
        }
        System.out.println("Multi-color adaptive glass: transparency and contrast tests passed.");
    }
}
