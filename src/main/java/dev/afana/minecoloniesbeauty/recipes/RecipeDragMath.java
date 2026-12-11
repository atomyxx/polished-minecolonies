package dev.afana.minecoloniesbeauty.recipes;
public final class RecipeDragMath {
    public static int target(int count, double pitch, double scroll, double localY, double height) {
        if (count <= 0) return -1;
        double y = Math.max(0, Math.min(Math.max(0,height - 1),localY));
        return Math.max(0,Math.min(count - 1,(int)Math.floor((y + scroll) / Math.max(1,pitch))));
    }
    public record Drop(int index,int boundary){}
    public static Drop drop(int count,double pitch,double scroll,double localY,double height,int from,boolean down){
        int row=target(count,pitch,scroll,localY,height);
        int boundary=Math.max(0,Math.min(count,row+(down?1:0)));
        return new Drop(Math.max(0,Math.min(count-1,boundary>from?boundary-1:boundary)),boundary);
    }
    public static double speed(double localY,double height){
        if(localY<14)return -Math.min(1000,100+Math.max(0,-localY)*6);
        if(localY>height-14)return Math.min(1000,100+Math.max(0,localY-height)*6);
        return 0;
    }
    private RecipeDragMath() { }
}
