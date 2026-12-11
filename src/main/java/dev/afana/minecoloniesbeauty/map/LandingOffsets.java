package dev.afana.minecoloniesbeauty.map;
import java.util.*;
public final class LandingOffsets {
    public record Offset(int x,int y,int z){public int distanceSquared(){return x*x+y*y+z*z;}}
    public static final List<Offset> NEARBY;
    static{
        List<Offset> offsets=new ArrayList<>();
        for(int x=-8;x<=8;x++)for(int y=-8;y<=8;y++)for(int z=-8;z<=8;z++)offsets.add(new Offset(x,y,z));
        offsets.sort(Comparator.comparingInt(Offset::distanceSquared).thenComparingInt(o->Math.abs(o.y())).thenComparingInt(Offset::y));
        NEARBY=List.copyOf(offsets);
    }
    private LandingOffsets(){}
}
