package dev.afana.minecoloniesbeauty.composter;

import com.minecolonies.api.colony.buildings.IBuilding;
import com.minecolonies.api.crafting.ItemStorage;
import com.minecolonies.api.util.InventoryUtils;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingWareHouse;

public final class WarehouseReserve {
    private WarehouseReserve() { }
    public static boolean satisfied(IBuilding building, ItemStorage input, int reserve) {
        if (reserve <= 0) return true;
        int stored = 0;
        for (var other : building.getColony().getServerBuildingManager().getBuildings().values()) {
            if (other instanceof BuildingWareHouse warehouse) {
                int count = InventoryUtils.hasBuildingEnoughElseCount(warehouse, input, reserve - stored);
                stored = (int) Math.min(reserve, (long) stored + count);
                if (StockRules.mayProcessLocal(stored, reserve)) return true;
            }
        }
        return false;
    }
}
