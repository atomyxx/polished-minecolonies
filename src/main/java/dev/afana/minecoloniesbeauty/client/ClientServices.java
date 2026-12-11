package dev.afana.minecoloniesbeauty.client;

import dev.afana.minecoloniesbeauty.*;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BeautyAddon.MOD_ID, value = Dist.CLIENT)
public final class ClientServices {
    private static boolean allows(boolean recipes) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) return false;
        // Older addon servers have no advertisement; retain their existing channel behavior.
        if (!ServiceCapabilities.CHANNEL.isRemotePresent(connection.getConnection())) return true;
        var snapshot = ServiceCapabilities.remote;
        return snapshot != null && (recipes ? snapshot.recipeReorder() : snapshot.studentProgress());
    }

    public static boolean recipes() { return allows(true); }
    public static boolean students() {
        var connection = Minecraft.getInstance().getConnection();
        return ClientConfig.STUDENTS.get() && allows(false) && connection != null
            && dev.afana.minecoloniesbeauty.students.StudentsNetwork.CHANNEL.isRemotePresent(connection.getConnection());
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        ServiceCapabilities.remote = null;
        dev.afana.minecoloniesbeauty.recipes.RecipeOrderNetwork.receiver = result -> { };
        dev.afana.minecoloniesbeauty.students.StudentsNetwork.receiver = snapshot -> { };
    }
    private ClientServices() { }
}
