package dev.afana.minecoloniesbeauty.map;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.nio.file.*;
import com.google.gson.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.zip.ZipFile;
class ColonyMapTest {
    @Test void craftingCopiesOnlyColonyBinding(){
        var input=new CompoundTag();input.putInt("colony",7);input.putString("beauty_dimension","minecraft:overworld");input.putString("unrelated","data");var output=new CompoundTag();MapBinding.copy(input,output);
        assertEquals(7,output.getInt("colony"));assertEquals("minecraft:overworld",output.getString("beauty_dimension"));assertFalse(output.contains("unrelated"));output.putInt("colony",9);assertEquals(7,input.getInt("colony"));
    }
    @Test void mapMustBeBoundToRequestedColonyAndDimension(){
        var tag=new CompoundTag();assertFalse(MapBinding.matches(tag,0,"minecraft:overworld"));tag.putInt("colony",7);
        assertTrue(MapBinding.matches(tag,7,"minecraft:overworld"));assertFalse(MapBinding.matches(tag,8,"minecraft:overworld"));
        tag.putString("beauty_dimension","minecraft:the_nether");assertFalse(MapBinding.matches(tag,7,"minecraft:overworld"));assertTrue(MapBinding.matches(tag,7,"minecraft:the_nether"));
        assertFalse(MapBinding.matches(null,7,"minecraft:overworld"));
    }
    @Test void landingSearchIsBoundedUniqueAndNearestFirst(){
        var offsets=LandingOffsets.NEARBY;assertEquals(4913,offsets.size());assertEquals(offsets.size(),new HashSet<>(offsets).size());assertEquals(new LandingOffsets.Offset(0,0,0),offsets.get(0));
        int last=-1;for(var o:offsets){assertTrue(Math.abs(o.x())<=8&&Math.abs(o.y())<=8&&Math.abs(o.z())<=8);assertTrue(o.distanceSquared()>=last);last=o.distanceSquared();}
        assertTrue(offsets.indexOf(new LandingOffsets.Offset(1,0,0))<offsets.indexOf(new LandingOffsets.Offset(0,8,0)));
    }
    @Test void recipeMatchesTheRequestedNineSlots()throws Exception{
        var json=JsonParser.parseString(Files.readString(Path.of("src/main/resources/data/polishedminecolonies/recipes/colony_map_2.json"))).getAsJsonObject();
        assertEquals("DBD",json.getAsJsonArray("pattern").get(0).getAsString());assertEquals("DMD",json.getAsJsonArray("pattern").get(1).getAsString());assertEquals("DTD",json.getAsJsonArray("pattern").get(2).getAsString());
        var key=json.getAsJsonObject("key");assertEquals("structurize:sceptergold",key.getAsJsonObject("B").get("item").getAsString());assertEquals("minecolonies:colonymap",key.getAsJsonObject("M").get("item").getAsString());assertEquals("minecolonies:ancienttome",key.getAsJsonObject("T").get("item").getAsString());assertEquals("minecraft:diamond",key.getAsJsonObject("D").get("item").getAsString());
    }
    @Test void nativeMapDecorationsAreAvailableToAccessor()throws Exception{
        try(var jar=new ZipFile(System.getProperty("minecoloniesJar"))){
            var node=new ClassNode();new ClassReader(jar.getInputStream(jar.getEntry("com/minecolonies/core/client/gui/map/WindowColonyMap.class"))).accept(node,0);
            for(String name:List.of("citizens","buildings"))assertTrue(node.fields.stream().anyMatch(f->f.name.equals(name)&&f.desc.equals("Ljava/util/Map;")));
            var decoration=new ClassNode();new ClassReader(jar.getInputStream(jar.getEntry("com/minecolonies/core/client/gui/map/WindowColonyMap$MapDecoration.class"))).accept(decoration,0);
            assertTrue(decoration.fields.stream().anyMatch(f->f.name.equals("icon")&&f.desc.equals("Lcom/ldtteam/blockui/controls/ItemIcon;")));
        }
    }
}
