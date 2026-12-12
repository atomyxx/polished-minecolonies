package dev.afana.minecoloniesbeauty;

import com.mojang.brigadier.arguments.BoolArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

/** Explicit server-thread updates avoid relying on coalesced filesystem notifications. */
@net.neoforged.fml.common.EventBusSubscriber(modid = BeautyAddon.MOD_ID)
public final class StockConfigCommands {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        var root = Commands.literal("polishedminecolonies").requires(source -> source.hasPermission(4));
        var config = Commands.literal("stockconfig").executes(context -> {
            context.getSource().sendSuccess(() -> Component.literal("composterStock=" + ServerConfig.COMPOSTER_STOCK.get()
                + ", crusherProcessing=" + ServerConfig.CRUSHER_PROCESSING.get()), false);
            return 1;
        });
        add(config, "composterStock", ServerConfig.COMPOSTER_STOCK);
        add(config, "crusherProcessing", ServerConfig.CRUSHER_PROCESSING);
        var command = event.getDispatcher().register(root.then(config));
        event.getDispatcher().register(Commands.literal("minecoloniesbeauty")
            .requires(source -> source.hasPermission(4)).redirect(command));
    }

    private static void add(com.mojang.brigadier.builder.LiteralArgumentBuilder<net.minecraft.commands.CommandSourceStack> parent,
                            String name, ModConfigSpec.BooleanValue setting) {
        parent.then(Commands.literal(name).then(Commands.argument("enabled", BoolArgumentType.bool()).executes(context -> {
            boolean enabled = BoolArgumentType.getBool(context, "enabled");
            setting.set(enabled);
            ServerConfig.SPEC.save();
            context.getSource().sendSuccess(() -> Component.literal(name + "=" + enabled
                + ". Server setting saved. Existing deliveries may finish; stored policies are preserved."), true);
            return 1;
        })));
    }

    private StockConfigCommands() { }
}
