package dev.afana.minecoloniesbeauty.mixin;
import com.minecolonies.api.colony.*;
import com.minecolonies.core.colony.managers.VisitorManager;

import com.minecolonies.core.network.messages.client.colony.ColonyVisitorViewDataMessage;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.*;
@Mixin(value=VisitorManager.class,remap=false)
public abstract class VisitorSyncMixin {
    @Shadow @Final private IColony colony;
    @Shadow private Map<Integer,IVisitorData> visitorMap;
    @Shadow private boolean isDirty;
    @Inject(method="removeCivilian",at=@At("TAIL"))
    private void beauty$sendRemoval(ICivilianData citizen,CallbackInfo ci) {
        if (!dev.afana.minecoloniesbeauty.ServerConfig.TAVERN_GUEST_SYNC.get()) return;
        isDirty=true;
        var message=new ColonyVisitorViewDataMessage(colony,new HashSet<>(visitorMap.values()),true);
        for(var player:colony.getPackageManager().getCloseSubscribers())net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,message);
    }
    @Inject(method="sendPackets",at=@At("HEAD"),cancellable=true)
    private void beauty$sendEmptySnapshot(Set<ServerPlayer> close,Set<ServerPlayer> fresh,CallbackInfo ci) {
        if (!dev.afana.minecoloniesbeauty.ServerConfig.TAVERN_GUEST_SYNC.get()) return;
        if(!visitorMap.isEmpty() || (!isDirty && fresh.isEmpty()))return;
        var recipients=new HashSet<>(close);recipients.addAll(fresh);
        var message=new ColonyVisitorViewDataMessage(colony,new HashSet<>(),true);
        for(var player:recipients)net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,message);
        isDirty=false;ci.cancel();
    }
}
