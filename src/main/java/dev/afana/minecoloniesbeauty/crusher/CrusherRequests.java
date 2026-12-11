package dev.afana.minecoloniesbeauty.crusher;

import com.minecolonies.api.colony.ICitizenData;
import com.minecolonies.api.colony.requestsystem.request.RequestState;
import com.minecolonies.api.colony.requestsystem.requestable.StackList;
import com.minecolonies.api.crafting.ItemStorage;
import com.minecolonies.api.util.InventoryUtils;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingCrusher;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingWareHouse;
import dev.afana.minecoloniesbeauty.composter.StockRules;
import java.util.List;

public final class CrusherRequests {
    public static final String DESCRIPTION = "Crusher automatic processing materials";
    public static boolean reserveSatisfied(BuildingCrusher building, ItemStorage input, int reserve) {
        return dev.afana.minecoloniesbeauty.composter.WarehouseReserve.satisfied(building, input, reserve);
    }
    public static int surplus(BuildingCrusher building, ItemStorage input, int reserve) {
        long available = 0;
        for (var other : building.getColony().getServerBuildingManager().getBuildings().values()) {
            if (other instanceof BuildingWareHouse warehouse) {
                int stored = InventoryUtils.hasBuildingEnoughElseCount(warehouse, input, reserve + 64);
                available += StockRules.surplus(stored, reserve);
            }
        }
        return (int) Math.min(64, available);
    }
    public static boolean pending(BuildingCrusher building, ICitizenData citizen) {
        return java.util.stream.Stream.concat(openRequests(building).stream(),
                building.getCompletedRequestsOfCitizenOrBuilding(citizen).stream())
            .anyMatch(r -> r.getRequest() instanceof StackList list && DESCRIPTION.equals(list.getDescription()));
    }
    public static void request(BuildingCrusher building, ICitizenData citizen, ItemStorage input, int reserve) {
        if (pending(building, citizen)) return;
        int batch = input.getAmount();
        int count = CrusherAmounts.requestCount(surplus(building, input, reserve), batch);
        if (count == 0) return;
        citizen.createRequestAsync(new StackList(List.of(input.getItemStack().copy()), DESCRIPTION, count, batch, reserve));
    }
    public static void cancel(BuildingCrusher building) {
        for (var request : openRequests(building)) {
            if (request.getRequest() instanceof StackList list
                && CrusherRequestRetirement.mayCancel(list.getDescription(), request.hasParent(), request.hasChildren(),
                    !request.getDeliveries().isEmpty(), request.getState()))
                building.getColony().getRequestManager().updateRequestState(request.getId(), RequestState.CANCELLED);
        }
    }
    private static List<com.minecolonies.api.colony.requestsystem.request.IRequest<?>> openRequests(BuildingCrusher building) {
        // Building records also cover requests left by a worker who was fired, is asleep or is unloaded.
        var manager = building.getColony().getRequestManager();
        return building.getOpenRequestsByRequestableType().values().stream().flatMap(java.util.Collection::stream)
            .distinct().map(manager::getRequestForToken).filter(java.util.Objects::nonNull).toList();
    }
    private CrusherRequests() { }
}
