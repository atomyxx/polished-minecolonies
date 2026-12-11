package dev.afana.minecoloniesbeauty.mixin;

import com.minecolonies.core.colony.buildings.modules.WorkerBuildingModule;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = WorkerBuildingModule.class, remap = false)
public interface WorkerResearchAccessor {
    @Accessor("researchRequirement") ResourceLocation beauty$researchRequirement();
}
