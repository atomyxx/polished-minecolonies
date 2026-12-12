package dev.afana.minecoloniesbeauty.composter;

import com.minecolonies.api.colony.ICitizenData;
import com.minecolonies.api.colony.requestsystem.requestable.IRequestable;
import com.minecolonies.api.colony.requestsystem.requestable.StackList;
import com.minecolonies.api.colony.requestsystem.token.IToken;
import com.minecolonies.api.crafting.ItemStorage;
import com.minecolonies.api.util.InventoryUtils;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingComposter;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingWareHouse;
import dev.afana.minecoloniesbeauty.ServerConfig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.List;

public final class ComposterRequests {
    public static boolean mayConsume(BuildingComposter building, ItemStack stack) {
        if (!ServerConfig.COMPOSTER_STOCK.get()) return true;
        if (stack.isEmpty()) return false;
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        int reserve = StockRules.effective(((ComposterStock) building).beautyStock().getOrDefault(id, -1),
            building.getSetting(BuildingComposter.MIN).getValue());
        return WarehouseReserve.satisfied(building, new ItemStorage(stack), reserve);
    }
    public static IToken<?> request(ICitizenData citizen, IRequestable request) {
        if (!ServerConfig.COMPOSTER_STOCK.get() || !(request instanceof StackList list)
            || !(citizen.getWorkBuilding() instanceof BuildingComposter building)
            || ((ComposterStock) building).beautyStock().isEmpty()) return citizen.createRequestAsync(request);
        // A standard StackList only has ONE reserve. Issue a single-item request with that item's
        // reserve; all warehouse counting, partial fulfilment and delivery continue using vanilla
        // MineColonies code, including persistence of pending requests across a restart.
        ItemStack selected = ItemStack.EMPTY;
        int best = 0, selectedReserve = 0;
        for (ItemStack item : list.getRequestedItems()) {
            String id = BuiltInRegistries.ITEM.getKey(item.getItem()).toString();
            int reserve = StockRules.effective(((ComposterStock) building).beautyStock().getOrDefault(id, -1), list.getLeftOver());
            int available = 0;
            for (var candidate : citizen.getColony().getServerBuildingManager().getBuildings().values()) {
                if (!(candidate instanceof BuildingWareHouse warehouse)) continue;
                int cap = (int) Math.min(Integer.MAX_VALUE, (long) reserve + list.getCount());
                int stored = InventoryUtils.hasBuildingEnoughElseCount(warehouse, new ItemStorage(item), cap);
                available = (int) Math.min(Integer.MAX_VALUE, (long) available + StockRules.surplus(stored, reserve));
            }
            if (available > best) { selected = item; best = available; selectedReserve = reserve; }
        }
        // Do not leave an unfulfillable request for one item blocking another item that arrives later.
        // The existing AI retries getMaterials while there is no open request.
        if (selected.isEmpty()) return null;
        var selectedRequest = new StackList(List.of(selected.copy()), list.getDescription(),
            Math.min(list.getCount(), best), list.getMinimumCount(), selectedReserve);
        ((SafeStockRequest) selectedRequest).beautyFallback(list.getLeftOver());
        return citizen.createRequestAsync(selectedRequest);
    }
    private ComposterRequests() { }
}
