package dev.afana.minecoloniesbeauty.death;
public final class DeathLocationText {
    public static String coordinates(int x,int y,int z){return "X: "+x+", Y: "+y+", Z: "+z;}
    public static String grave(int x,int y,int z,int distance){return coordinates(x,y,z)+" ("+distance+" m)";}
    private DeathLocationText(){}
}
