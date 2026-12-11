package dev.afana.minecoloniesbeauty.mixin;
import com.minecolonies.core.colony.eventhooks.citizenEvents.CitizenDiedEvent;
import dev.afana.minecoloniesbeauty.ServerConfig;
import dev.afana.minecoloniesbeauty.death.DeathLocationText;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=CitizenDiedEvent.class,remap=false)
public abstract class DeathEventLocationMixin {
    @Shadow private String deathCause;
    @Inject(method="<init>(Lnet/minecraft/core/BlockPos;Ljava/lang/String;Ljava/lang/String;)V",at=@At("TAIL"))
    private void beauty$eventPosition(BlockPos pos,String name,String cause,CallbackInfo ci){
        if(ServerConfig.DEATH_LOCATIONS.get())deathCause=cause+" ["+DeathLocationText.coordinates(pos.getX(),pos.getY(),pos.getZ())+"]";
    }
}
