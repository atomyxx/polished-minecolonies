package dev.afana.minecoloniesbeauty.mixin;
import com.minecolonies.core.entity.citizen.EntityCitizen;
import dev.afana.minecoloniesbeauty.ServerConfig;
import dev.afana.minecoloniesbeauty.death.DeathLocationText;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(value=EntityCitizen.class,remap=false)
public abstract class CitizenDeathLocationMixin {
    @ModifyArg(method={"die","m_6667_"},at=@At(value="INVOKE",target="Lcom/minecolonies/api/util/MessageUtils$MessageBuilder;append(Lnet/minecraft/network/chat/Component;)Lcom/minecolonies/api/util/MessageUtils$MessageBuilder;",ordinal=1),index=0)
    private Component beauty$visiblePosition(Component message){
        if(!ServerConfig.DEATH_LOCATIONS.get())return message;
        var pos=((EntityCitizen)(Object)this).blockPosition();
        return message.copy().append(" ["+DeathLocationText.coordinates(pos.getX(),pos.getY(),pos.getZ())+"]");
    }
}
