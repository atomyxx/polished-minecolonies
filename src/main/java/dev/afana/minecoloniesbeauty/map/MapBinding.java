package dev.afana.minecoloniesbeauty.map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
public final class MapBinding {
    public static void copy(CompoundTag source,CompoundTag destination){
        if(source==null)return;
        if(source.contains("colony",Tag.TAG_INT))destination.putInt("colony",source.getInt("colony"));
        if(source.contains("beauty_dimension",Tag.TAG_STRING))destination.putString("beauty_dimension",source.getString("beauty_dimension"));
    }
    public static boolean matches(CompoundTag tag,int colony,String dimension){
        return colony>0&&tag!=null&&tag.contains("colony",Tag.TAG_INT)&&tag.getInt("colony")==colony
            &&(!tag.contains("beauty_dimension")||tag.getString("beauty_dimension").equals(dimension));
    }
    private MapBinding(){}
}
