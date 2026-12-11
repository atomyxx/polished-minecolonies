package dev.afana.minecoloniesbeauty.mixin;

import dev.afana.minecoloniesbeauty.migration.ConfigMigration;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MinecraftServer.class, remap = false)
public abstract class ServerConfigMigrationMixin {
    // Forge loads SERVER config later, in handleServerAboutToStart. Import before defaults are created.
    @Inject(method = "<init>", at = @At("RETURN"))
    private void beauty$importWorldConfig(CallbackInfo callback) {
        ConfigMigration.migrate(((MinecraftServer) (Object) this).getWorldPath(new LevelResource("serverconfig")), "server");
    }
}
