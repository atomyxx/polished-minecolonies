package dev.afana.minecoloniesbeauty.warehouse;

import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.permissions.Action;
import com.minecolonies.api.tileentities.AbstractTileEntityRack;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingWareHouse;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;

/** Resolves real, loaded warehouse racks on every operation; never stores inventory copies. */
public final class WarehouseAccess {
    public static BuildingWareHouse building(Level level, BlockPos pos) {
        if (level.isClientSide || !level.hasChunkAt(pos)) return null;
        return IColonyManager.getInstance().getBuilding(level, pos) instanceof BuildingWareHouse warehouse ? warehouse : null;
    }
    public static boolean allowed(Player player, BlockPos pos) {
        var building = building(player.level(), pos);
        return dev.afana.minecoloniesbeauty.ServerConfig.WAREHOUSE_INVENTORY.get() && building != null && player.isAlive() && player.distanceToSqr(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5) <= 64
            && building.getColony().getPermissions().hasPermission(player, Action.ACCESS_HUTS)
            && building.getTileEntity() != null && building.getTileEntity().hasAccessPermission(player);
    }
    public static boolean equipped(Level level, BlockPos pos) {
        if (!level.hasChunkAt(pos) || !(level.getBlockEntity(pos) instanceof com.minecolonies.api.tileentities.AbstractTileEntityColonyBuilding hut)) return false;
        var inv = hut.getInventory(); boolean table = false, root = false;
        for (int i = 0; i < inv.getSlots(); i++) {
            var id = ForgeRegistries.ITEMS.getKey(inv.getStackInSlot(i).getItem());
            table |= new net.minecraft.resources.ResourceLocation("storagenetwork", "inventory").equals(id);
            root |= new net.minecraft.resources.ResourceLocation("storagenetwork", "master").equals(id);
        }
        return table && root;
    }
    public static List<IItemHandler> racks(Player player, BlockPos pos) {
        if (!allowed(player, pos) || !equipped(player.level(), pos)) return List.of();
        var warehouse = building(player.level(), pos);
        List<IItemHandler> result = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        for (BlockPos rackPos : warehouse.getContainers()) {
            if (rackPos.equals(pos) || !seen.add(rackPos) || !player.level().hasChunkAt(rackPos)) continue;
            if (player.level().getBlockEntity(rackPos) instanceof AbstractTileEntityRack rack) result.add(rack.getInventory());
        }
        return result;
    }
    private WarehouseAccess() { }
}


