package dev.afana.minecoloniesbeauty.herders;

import com.minecolonies.api.entity.citizen.AbstractEntityCitizen;
import com.minecolonies.core.colony.buildings.modules.AnimalHerdingModule;
import dev.afana.minecoloniesbeauty.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;

public final class HerderGateAccess {
    private HerderGateAccess() { }

    /** Called on the server; no block states or persistent citizen properties are changed. */
    public static boolean mayPass(Entity entity, BlockPos gate) {
        if (!(entity instanceof AbstractEntityCitizen citizen) || entity.level().isClientSide
            || !ServerConfig.HERDER_GATE_PASSAGE.get()) return false;
        var data = citizen.getCitizenData();
        if (data == null || data.getJob() == null) return false;
        var workplace = data.getWorkBuilding();
        return workplace != null && workplace.hasModule(AnimalHerdingModule.class)
            && workplace.isInBuilding(gate);
    }
}
