package dev.afana.beautytests;

import dev.afana.minecoloniesbeauty.ServiceCapabilities;
import dev.afana.minecoloniesbeauty.client.ClientServices;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Only enabled by an explicit test JVM property. Never included in the public artifact. */
@Mod.EventBusSubscriber(modid = "beautytests", value = Dist.CLIENT)
public final class ClientServiceProbe {
    private static int ticks;
    private static boolean finished;
    private static int titleTicks;
    private static boolean connectionStarted;

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        String expectedText = System.getProperty("beautytest.services", "");
        if (event.phase != TickEvent.Phase.END || expectedText.isEmpty() || finished) return;
        var mc = Minecraft.getInstance();
        String port = System.getProperty("beautytest.connectPort", "");
        if (!port.isEmpty() && !connectionStarted) {
            if (!(mc.screen instanceof net.minecraft.client.gui.screens.TitleScreen) || mc.getOverlay() != null) {
                titleTicks = 0;
            } else if (++titleTicks >= 40) {
                int targetPort = Integer.parseInt(port);
                if (targetPort < 1 || targetPort > 65535) throw new IllegalArgumentException("Invalid test port");
                connectionStarted = true;
                String address = "127.0.0.1:" + targetPort;
                com.mojang.logging.LogUtils.getLogger().info("CLIENT_SERVICES connecting after title screen: {}", address);
                net.minecraft.client.gui.screens.ConnectScreen.startConnecting(mc.screen, mc,
                    net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(address),
                    new net.minecraft.client.multiplayer.ServerData("Local probe", address, false), false);
            }
        }
        var snapshot = ServiceCapabilities.remote;
        if (mc.level != null && mc.getConnection() != null && expectedText.equals("absent")) {
            var connection = mc.getConnection().getConnection();
            boolean valid = snapshot == null && !ServiceCapabilities.CHANNEL.isRemotePresent(connection)
                && !dev.afana.minecoloniesbeauty.recipes.RecipeOrderNetwork.CHANNEL.isRemotePresent(connection)
                && !dev.afana.minecoloniesbeauty.students.StudentsNetwork.CHANNEL.isRemotePresent(connection)
                && !ClientServices.students()
                && !dev.afana.minecoloniesbeauty.client.recipes.RecipeMoveWindow.available();
            if (valid) com.mojang.logging.LogUtils.getLogger().info(
                "PASS CLIENT_SERVICES world loaded without server addon; recipe and student gates unavailable");
            else com.mojang.logging.LogUtils.getLogger().error("FAIL CLIENT_SERVICES expected absent server addon");
            finished = true;
            mc.stop();
        } else if (mc.level != null && snapshot != null) {
            if (Boolean.getBoolean("beautytest.brewing")) {
                try { BrewingRuntimeChecks.check(); }
                catch (Throwable error) {
                    com.mojang.logging.LogUtils.getLogger().error("FAIL BREWING", error);
                    finished = true; mc.stop(); return;
                }
            }
            boolean expected = Boolean.parseBoolean(expectedText);
            boolean valid = (expectedText.equals("true") || expectedText.equals("false"))
                && snapshot.recipeReorder() == expected && snapshot.studentProgress() == expected
                && ClientServices.recipes() == expected && ClientServices.students() == expected;
            if (valid) com.mojang.logging.LogUtils.getLogger().info(
                "PASS CLIENT_SERVICES world loaded, received snapshot and client gates: recipes={}, students={}",
                snapshot.recipeReorder(), snapshot.studentProgress());
            else com.mojang.logging.LogUtils.getLogger().error("FAIL CLIENT_SERVICES expected={}, received={}", expectedText, snapshot);
            finished = true;
            mc.stop();
        } else if (++ticks > 3600) {
            com.mojang.logging.LogUtils.getLogger().error("FAIL CLIENT_SERVICES timed out before world/snapshot");
            finished = true;
            mc.stop();
        }
    }
    private ClientServiceProbe() { }
}
