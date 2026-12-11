package dev.afana.minecoloniesbeauty.map;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class MapDowngradeTest {
    @Test void conversionPreservesCountBindingAndCustomDataWithoutMutatingSource() {
        var source=new CompoundTag();source.putString("id","polishedminecolonies:colony_map_2");source.putByte("Count",(byte)1);
        var tag=new CompoundTag();tag.putInt("colony",417);tag.putString("beauty_dimension","minecraft:overworld");tag.putString("custom","sentinel");source.put("tag",tag);
        var converted=MapDowngrade.convertData(source);
        assertEquals("minecolonies:colonymap",converted.getString("id"));
        assertEquals(1,converted.getByte("Count"));assertEquals(tag,converted.getCompound("tag"));
        assertEquals("polishedminecolonies:colony_map_2",source.getString("id"));
        assertEquals(converted,MapDowngrade.convertData(converted));
    }
    @Test void unrelatedItemsAreUnchanged() {
        var source=new CompoundTag();source.putString("id","minecraft:map");source.putByte("Count",(byte)3);
        assertEquals(source,MapDowngrade.convertData(source));
    }
}
