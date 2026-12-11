package dev.afana.minecoloniesbeauty.mixin;

import com.minecolonies.api.research.util.ResearchConstants;
import com.minecolonies.core.colony.buildings.AbstractBuildingGuards;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingMiner;
import com.minecolonies.core.colony.jobs.AbstractJob;
import com.minecolonies.core.colony.jobs.AbstractJobGuard;
import dev.afana.minecoloniesbeauty.ServerConfig;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Uses the miner's native damage immunity without applying or persisting a potion effect. */
@Mixin(value = AbstractJob.class, remap = false)
public abstract class MineGuardFireResistanceMixin {
    @Inject(method = "ignoresDamage", at = @At("RETURN"), cancellable = true)
    private void beauty$protectMinePatrol(DamageSource source, CallbackInfoReturnable<Boolean> result) {
        if (result.getReturnValueZ() || !ServerConfig.MINE_GUARD_FIRE_RESISTANCE.get()
            || !((Object) this instanceof AbstractJobGuard<?> guard)
            || !source.typeHolder().is(ResearchConstants.FIRE_DAMAGE_PREDICATE)) {
            return;
        }
        if (!(guard.getCitizen().getWorkBuilding() instanceof AbstractBuildingGuards building)
            || !"com.minecolonies.core.guard.setting.patrol_mine".equals(building.getTask())
            || building.getMinePos() == null
            || !(guard.getColony().getServerBuildingManager().getBuilding(building.getMinePos()) instanceof BuildingMiner)) {
            return;
        }
        if (guard.getColony().getResearchManager().getResearchEffects()
            .getEffectStrength(ResearchConstants.FIRE_RES) > 0.0) {
            result.setReturnValue(true);
        }
    }
}
