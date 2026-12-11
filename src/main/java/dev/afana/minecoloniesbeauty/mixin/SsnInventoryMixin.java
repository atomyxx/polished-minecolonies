package dev.afana.minecoloniesbeauty.mixin;

import dev.afana.minecoloniesbeauty.warehouse.WarehouseSsnMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.lothrazar.storagenetwork.block.inventory.ContainerNetworkInventory", remap = false)
public abstract class SsnInventoryMixin {
    @org.spongepowered.asm.mixin.injection.Group(name = "warehouseLookup", min = 1, max = 1)
    @Redirect(method = "<init>(Lnet/minecraft/world/inventory/MenuType;ILnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/entity/player/Player;)V", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private BlockEntity beauty$warehouseInventory(Level level, BlockPos pos) {
        var context = WarehouseSsnMenu.CONSTRUCTION.get();
        return context == null ? level.getBlockEntity(pos) : context.table();
    }
    @org.spongepowered.asm.mixin.injection.Group(name = "warehouseLookup", min = 1, max = 1)
    @Redirect(method = "<init>(Lnet/minecraft/world/inventory/MenuType;ILnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/entity/player/Player;)V", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;m_7702_(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private BlockEntity beauty$warehouseInventoryProduction(Level level, BlockPos pos) {
        var context = WarehouseSsnMenu.CONSTRUCTION.get();
        return context == null ? level.getBlockEntity(pos) : context.table();
    }
}


