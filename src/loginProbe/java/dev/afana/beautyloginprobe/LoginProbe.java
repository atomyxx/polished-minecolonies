package dev.afana.beautyloginprobe;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

/** Independent test client: deliberately has no addon imports or resources. */
@Mod("beautyloginprobe")
public final class LoginProbe {
    private int ticks, ready;
    private boolean started, finished;
    public LoginProbe() { MinecraftForge.EVENT_BUS.addListener(this::tick); }
    private void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || finished) return;
        var mc = Minecraft.getInstance();
        if (ModList.get().isLoaded("polishedminecolonies")) { finish("FAIL BARE_LOGIN addon unexpectedly loaded"); return; }
        if (started && (mc.screen instanceof DisconnectedScreen
            || mc.screen instanceof net.minecraftforge.client.gui.ModMismatchDisconnectedScreen)) {
            finish("FAIL BARE_LOGIN disconnected; inspect registry/channel errors in the client log"); return;
        }
        if (++ticks > 3600) { finish("FAIL BARE_LOGIN timed out"); return; }
        if (!started && mc.screen instanceof TitleScreen && mc.getOverlay() == null && ++ready >= 40) {
            started = true;
            String address = "127.0.0.1:" + Integer.parseInt(System.getProperty("beautytest.connectPort", "25577"));
            com.mojang.logging.LogUtils.getLogger().info("BARE_LOGIN connecting without addon to {}", address);
            ConnectScreen.startConnecting(mc.screen, mc, ServerAddress.parseString(address), new ServerData("Local probe", address, false), false);
        }
        if (mc.level != null) finish("PASS BARE_LOGIN world loaded without client addon");
    }
    private void finish(String result) {
        finished = true;
        com.mojang.logging.LogUtils.getLogger().info(result);
        Minecraft.getInstance().stop();
    }
}
