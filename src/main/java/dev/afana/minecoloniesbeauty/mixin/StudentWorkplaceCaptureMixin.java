package dev.afana.minecoloniesbeauty.mixin;

import com.minecolonies.api.colony.ICitizenData;
import com.minecolonies.core.colony.buildings.modules.*;
import dev.afana.minecoloniesbeauty.ServerConfig;
import dev.afana.minecoloniesbeauty.students.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=AbstractAssignedCitizenModule.class,remap=false)
public abstract class StudentWorkplaceCaptureMixin {
    @Inject(method="removeCitizen",at=@At("HEAD"))
    private void beauty$remember(ICitizenData citizen,CallbackInfoReturnable<Boolean> ci) {
        if(ServerConfig.STUDENT_PROGRESS.get() && (Object)this instanceof WorkerBuildingModule module
            && module.hasAssignedCitizen(citizen) && !StudentsNetwork.supports(module.getBuilding().getBuildingType())
            && citizen instanceof PreviousWorkplace.Access data)
            data.beauty$previousWorkplace(new PreviousWorkplace(module.getBuilding().getPosition(),module.getJobEntry().getKey().toString()));
    }
}
