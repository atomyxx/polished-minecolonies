package dev.afana.minecoloniesbeauty.crusher;

import com.minecolonies.api.crafting.IRecipeStorage;
import com.minecolonies.api.crafting.ItemStorage;
import com.minecolonies.api.util.InventoryUtils;
import com.minecolonies.api.util.constant.TypeConstants;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingCrusher;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import java.util.*;

/** Use native dumping and Pickup requests; never transfer or cancel deliveries ourselves. */
public final class CrusherPickup {
    public static boolean aboveThreshold(int count,int stackSize) { return count>2L*stackSize; }
    public static List<ItemStack> terminalOutputs(List<IRecipeStorage> enabled) {
        var result=new ArrayList<ItemStack>();
        for(var recipe:enabled) {
            var output=recipe.getPrimaryOutput();
            if(enabled.stream().anyMatch(r->r.getCleanedInput().stream().anyMatch(i->i.equals(new ItemStorage(output)))))continue;
            if(result.stream().noneMatch(s->ItemStack.isSameItemSameComponents(s,output)))result.add(output);
        }
        return result;
    }
    public static boolean needsDump(IItemHandler inventory,List<ItemStack> outputs) {
        return outputs.stream().anyMatch(output->aboveThreshold(InventoryUtils.getItemCountInItemHandler(inventory,
            s->ItemStack.isSameItemSameComponents(s,output)),output.getMaxStackSize()));
    }
    public static void request(BuildingCrusher building,List<ItemStack> outputs) {
        if(building.getPickUpPriority()<=0 || !building.getOpenRequestsByRequestableType()
            .getOrDefault(TypeConstants.PICKUP,Collections.emptyList()).isEmpty())return;
        for(var output:outputs) {
            int count=InventoryUtils.hasBuildingEnoughElseCount(building,new ItemStorage(output),2*output.getMaxStackSize()+1);
            if(aboveThreshold(count,output.getMaxStackSize())) {
                building.createPickupRequest(count,false); return;
            }
        }
    }
    private CrusherPickup() { }
}
