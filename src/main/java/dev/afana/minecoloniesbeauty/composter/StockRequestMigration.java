package dev.afana.minecoloniesbeauty.composter;

import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.requestsystem.request.IRequest;
import com.minecolonies.api.colony.requestsystem.requestable.StackList;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingComposter;
import dev.afana.minecoloniesbeauty.BeautyAddon;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Marks pending requests from 0.4 saves as well as newly created request children. */
@Mod.EventBusSubscriber(modid = BeautyAddon.MOD_ID)
public final class StockRequestMigration {
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.getServer().getTickCount() % 20 == 0) mark();
    }
    @SubscribeEvent public static void stopping(ServerStoppingEvent event) { mark(); }
    private static void mark() {
        for (var colony : IColonyManager.getInstance().getAllColonies()) {
            var seen = new java.util.HashSet<Object>();
            for (var candidate : colony.getServerBuildingManager().getBuildings().values()) {
                if (candidate instanceof com.minecolonies.core.colony.buildings.workerbuildings.BuildingCrusher crusher
                    && !dev.afana.minecoloniesbeauty.ServerConfig.CRUSHER_PROCESSING.get())
                    dev.afana.minecoloniesbeauty.crusher.CrusherRequests.cancel(crusher);
                if (!(candidate instanceof BuildingComposter building)) continue;
                int general = building.getSetting(BuildingComposter.MIN).getValue();
                var tokens = building.getOpenRequestsByRequestableType().values().stream()
                    .flatMap(java.util.Collection::stream).distinct().toList();
                for (var token : tokens) visit(colony.getRequestManager().getRequestForToken(token), general, colony.getRequestManager(), seen);
            }
        }
    }
    private static void visit(IRequest<?> request, int fallback,
            com.minecolonies.api.colony.requestsystem.manager.IRequestManager manager, java.util.Set<Object> seen) {
        if (request == null || !seen.add(request.getId())) return;
        if (request.getRequest() instanceof StackList list && "com.minecolonies.coremod.request.compostable".equals(list.getDescription()))
            ((SafeStockRequest) list).beautyFallback(fallback);
        for (var child : request.getChildren()) visit(manager.getRequestForToken(child), fallback, manager, seen);
    }
    private StockRequestMigration() { }
}
