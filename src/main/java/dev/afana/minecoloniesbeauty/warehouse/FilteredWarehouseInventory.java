package dev.afana.minecoloniesbeauty.warehouse;
import com.minecolonies.api.inventory.api.CombinedItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
/** Excludes installed equipment while preserving native sorting's full inventory rollback. */
public final class FilteredWarehouseInventory implements IItemHandlerModifiable,INBTSerializable<CompoundTag> {
    private final CombinedItemHandler inventory;
    private final int[] indices;
    public FilteredWarehouseInventory(CombinedItemHandler inventory,java.util.Set<ItemStack> protectedStacks){
        this.inventory=inventory;
        indices=java.util.stream.IntStream.range(0,inventory.getSlots()).filter(i->!protectedStacks.contains(inventory.getStackInSlot(i))).toArray();
    }
    public int getSlots(){return indices.length;}
    public ItemStack getStackInSlot(int slot){return inventory.getStackInSlot(indices[slot]);}
    public void setStackInSlot(int slot,ItemStack stack){inventory.setStackInSlot(indices[slot],stack);}
    public ItemStack insertItem(int slot,ItemStack stack,boolean simulate){return inventory.insertItem(indices[slot],stack,simulate);}
    public ItemStack extractItem(int slot,int count,boolean simulate){return inventory.extractItem(indices[slot],count,simulate);}
    public int getSlotLimit(int slot){return inventory.getSlotLimit(indices[slot]);}
    public boolean isItemValid(int slot,ItemStack stack){return inventory.isItemValid(indices[slot],stack);}
    public CompoundTag serializeNBT(){return inventory.serializeNBT();}
    public void deserializeNBT(CompoundTag data){inventory.deserializeNBT(data);}
}
