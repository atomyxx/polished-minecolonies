package dev.afana.minecoloniesbeauty.warehouse;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.zip.ZipFile;
class WarehouseSortHookTest {
    @Test void sortWrapperRetainsNativeBackupAndRestore()throws Exception{
        try(var jar=new ZipFile(System.getProperty("addonJar"))){
            var node=new ClassNode();new ClassReader(jar.getInputStream(jar.getEntry("dev/afana/minecoloniesbeauty/warehouse/FilteredWarehouseInventory.class"))).accept(node,0);
            assertTrue(node.interfaces.contains("net/neoforged/neoforge/common/util/INBTSerializable"));
            for(String name:new String[]{"serializeNBT","deserializeNBT"}){
                boolean delegates=false;
                for(var method:node.methods)if(method.name.equals(name))for(var instruction:method.instructions)
                    if(instruction instanceof MethodInsnNode call&&call.owner.equals("com/minecolonies/api/inventory/api/CombinedItemHandler")&&call.name.equals(name))delegates=true;
                assertTrue(delegates,name);
            }
        }
    }
    @Test void nativeSortCallMatchesExactlyOnce()throws Exception{
        try(var jar=new ZipFile(System.getProperty("minecoloniesJar"))){
            var node=new ClassNode();new ClassReader(jar.getInputStream(jar.getEntry("com/minecolonies/core/network/messages/server/colony/building/warehouse/SortBuildingMessage.class"))).accept(node,0);
            int count=0;for(var method:node.methods)if(method.name.equals("onExecute"))for(var instruction:method.instructions)
                if(instruction instanceof MethodInsnNode call && call.owner.equals("com/minecolonies/api/colony/buildings/IBuilding") && call.name.equals("sort") && call.desc.equals("(Lnet/minecraft/core/HolderLookup$Provider;Lcom/minecolonies/api/inventory/api/CombinedItemHandler;)V"))count++;
            assertEquals(1,count);
        }
    }
}
