package dev.afana.minecoloniesbeauty.warehouse;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.*;
public final class WarehouseEquipmentMenu extends AbstractContainerMenu {
    public final BlockPos pos;
    public WarehouseEquipmentMenu(int id,Inventory inventory,BlockPos pos){
        super(WarehouseIntegration.EQUIPMENT.get(),id);this.pos=pos;
        IItemHandler handler=new ItemStackHandler(2);
        if(!inventory.player.level().isClientSide){
            var building=WarehouseAccess.building(inventory.player.level(),pos);
            if(building==null||building.getTileEntity()==null)throw new IllegalStateException("Warehouse unavailable");
            var tile=building.getTileEntity();handler=new WarehouseEquipment(tile.getInventory(),tile::setChanged);
        }
        for(int i=0;i<2;i++){final int type=i;
            addSlot(new SlotItemHandler(handler,i,56+i*60,79){
                @Override public boolean mayPlace(ItemStack stack){return WarehouseEquipment.matches(type,stack)&&super.mayPlace(stack);}
                @Override public int getMaxStackSize(){return 1;}
            });
        }
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)addSlot(new Slot(inventory,c+r*9+9,14+c*18,141+r*18));
        for(int c=0;c<9;c++)addSlot(new Slot(inventory,c,14+c*18,199));
    }
    @Override public boolean stillValid(Player player){return player.level().isClientSide||WarehouseAccess.allowed(player,pos);}
    @Override public ItemStack quickMoveStack(Player player,int index){
        var slot=slots.get(index);if(!slot.hasItem())return ItemStack.EMPTY;
        var stack=slot.getItem();var before=stack.copy();
        if(index<2){if(!moveItemStackTo(stack,2,slots.size(),true))return ItemStack.EMPTY;}
        else if(!moveItemStackTo(stack,0,2,false))return ItemStack.EMPTY;
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        slot.onTake(player,stack);return before;
    }
}
