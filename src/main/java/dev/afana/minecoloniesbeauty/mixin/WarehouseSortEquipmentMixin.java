package dev.afana.minecoloniesbeauty.mixin;
import com.minecolonies.core.network.messages.server.colony.building.warehouse.SortBuildingMessage;
import com.minecolonies.api.colony.buildings.IBuilding;
import com.minecolonies.api.inventory.api.CombinedItemHandler;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingWareHouse;
import dev.afana.minecoloniesbeauty.warehouse.WarehouseEquipment;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(value=SortBuildingMessage.class,remap=false)
public abstract class WarehouseSortEquipmentMixin {
    @Redirect(method="onExecute",at=@At(value="INVOKE",target="Lcom/minecolonies/api/colony/buildings/IBuilding;sort(Lnet/minecraft/core/HolderLookup$Provider;Lcom/minecolonies/api/inventory/api/CombinedItemHandler;)V"))
    private void beauty$protectEquipment(IBuilding building,net.minecraft.core.HolderLookup.Provider access,CombinedItemHandler inventory){
        if(!dev.afana.minecoloniesbeauty.ServerConfig.WAREHOUSE_INVENTORY.get() || !(building instanceof BuildingWareHouse)||building.getTileEntity()==null){building.sort(access,inventory);return;}
        var hut=building.getTileEntity().getInventory();
        java.util.Set<ItemStack> protectedStacks=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        for(int i=0;i<hut.getSlots();i++){var stack=hut.getStackInSlot(i);if(WarehouseEquipment.matches(0,stack)||WarehouseEquipment.matches(1,stack))protectedStacks.add(stack);}
        if(protectedStacks.isEmpty()){building.sort(access,inventory);return;}
        var filtered=new dev.afana.minecoloniesbeauty.warehouse.FilteredWarehouseInventory(inventory,protectedStacks);
        building.sort(access,new CombinedItemHandler("Warehouse",filtered));
    }
}
