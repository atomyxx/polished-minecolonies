package dev.afana.minecoloniesbeauty.warehouse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.items.*;
import net.minecraft.core.registries.BuiltInRegistries;
/** Two filtered views of real hut inventory slots; no separate saved item storage. */
public final class WarehouseEquipment implements IItemHandlerModifiable {
    private final IItemHandlerModifiable hut;
    private final Runnable changed;
    private final java.util.function.BiPredicate<Integer,ItemStack> accepts;
    public WarehouseEquipment(IItemHandlerModifiable hut,Runnable changed){this(hut,changed,WarehouseEquipment::matches);}
    WarehouseEquipment(IItemHandlerModifiable hut,Runnable changed,java.util.function.BiPredicate<Integer,ItemStack> accepts){this.hut=hut;this.changed=changed;this.accepts=accepts;}
    public static boolean matches(int slot,ItemStack stack){return !stack.isEmpty() && ResourceLocation.fromNamespaceAndPath("storagenetwork",slot==0?"inventory":"master").equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));}
    private int find(int slot){return EquipmentSlots.find(hut.getSlots(),i->accepts.test(slot,hut.getStackInSlot(i)));}
    @Override public int getSlots(){return 2;}
    @Override public ItemStack getStackInSlot(int slot){int index=find(slot);return index<0?ItemStack.EMPTY:hut.getStackInSlot(index);}
    @Override public int getSlotLimit(int slot){return 1;}
    @Override public boolean isItemValid(int slot,ItemStack stack){
        if(slot<0||slot>=2||!accepts.test(slot,stack))return false;
        if(find(slot)>=0)return true;
        for(int i=0;i<hut.getSlots();i++)if(hut.getStackInSlot(i).isEmpty()&&hut.isItemValid(i,stack))return true;
        return false;
    }
    @Override public ItemStack insertItem(int slot,ItemStack stack,boolean simulate){
        int i=EquipmentSlots.insertionSlot(hut.getSlots(),isItemValid(slot,stack),
            n->accepts.test(slot,hut.getStackInSlot(n)),n->hut.getStackInSlot(n).isEmpty()&&hut.isItemValid(n,stack));
        if(i>=0){
            var remainder=hut.insertItem(i,stack.copyWithCount(1),simulate);
            if(remainder.isEmpty()){var result=stack.copy();result.shrink(1);if(!simulate)changed.run();return result;}
        }return stack;
    }
    @Override public ItemStack extractItem(int slot,int amount,boolean simulate){int index=find(slot);if(index<0)return ItemStack.EMPTY;var result=hut.extractItem(index,amount,simulate);if(!simulate&&!result.isEmpty())changed.run();return result;}
    @Override public void setStackInSlot(int slot,ItemStack stack){
        changed.run();
        int index=find(slot);
        if(index>=0){if(stack.isEmpty()||isItemValid(slot,stack)){hut.setStackInSlot(index,stack);changed.run();}}
        else if(!stack.isEmpty())insertItem(slot,stack,false);
    }
}
