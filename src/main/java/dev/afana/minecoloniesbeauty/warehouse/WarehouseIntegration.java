package dev.afana.minecoloniesbeauty.warehouse;

import dev.afana.minecoloniesbeauty.BeautyAddon;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.*;

/** Loaded only when SSN is present. No blocks, items or saved world data are registered. */
public final class WarehouseIntegration {
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, BeautyAddon.MOD_ID);
    public static final RegistryObject<MenuType<WarehouseSsnMenu>> MENU = MENUS.register("warehouse_ssn",
        () -> IForgeMenuType.create((id, inventory, data) -> WarehouseSsnMenu.create(id, inventory, data.readBlockPos())));
    public static final RegistryObject<MenuType<WarehouseEquipmentMenu>> EQUIPMENT = MENUS.register("warehouse_equipment",
        () -> IForgeMenuType.create((id, inventory, data) -> new WarehouseEquipmentMenu(id, inventory, data.readBlockPos())));
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(BeautyAddon.MOD_ID, "warehouse"),
        () -> "3", WarehouseIntegration::compatible, WarehouseIntegration::compatible);
    private static boolean compatible(String version) { return version.equals("3") || version.equals(NetworkRegistry.ABSENT.version()) || version.equals(NetworkRegistry.ACCEPTVANILLA); }
    public record Configure(BlockPos pos) { }
    public record Open(BlockPos pos) { }
    public record TryOpen(BlockPos pos) { }
    public record Status(BlockPos pos, String message) { }
    public static java.util.function.Consumer<Status> clientReceiver = status -> { };
    public static void register(IEventBus bus) {
        MENUS.register(bus);
        CHANNEL.messageBuilder(Configure.class,3,NetworkDirection.PLAY_TO_SERVER)
            .encoder((msg,buf)->buf.writeBlockPos(msg.pos())).decoder(buf->new Configure(buf.readBlockPos()))
            .consumerMainThread((msg,context)->{
                var player=context.get().getSender();
                if(player!=null&&WarehouseAccess.allowed(player,msg.pos()))openEquipment(player,msg.pos());
            }).add();
        CHANNEL.messageBuilder(TryOpen.class, 2, NetworkDirection.PLAY_TO_SERVER)
            .encoder((msg, buf) -> buf.writeBlockPos(msg.pos())).decoder(buf -> new TryOpen(buf.readBlockPos()))
            .consumerMainThread((msg, context) -> {
                var player = context.get().getSender(); if (player == null) return;
                if (!WarehouseAccess.allowed(player, msg.pos()) || !WarehouseAccess.equipped(player.level(), msg.pos())) {
                    CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Status(msg.pos(), "")); return;
                }
                if (player.containerMenu instanceof WarehouseSsnMenu) return;
                NetworkHooks.openScreen(player, new SimpleMenuProvider((id, inventory, ignored) -> WarehouseSsnMenu.create(id, inventory, msg.pos()),
                    Component.literal("Inventory")), msg.pos());
            }).add();
        CHANNEL.messageBuilder(Open.class, 0, NetworkDirection.PLAY_TO_SERVER)
            .encoder((msg, buf) -> buf.writeBlockPos(msg.pos())).decoder(buf -> new Open(buf.readBlockPos()))
            .consumerMainThread((msg, context) -> {
                var player = context.get().getSender();
                if (player == null) return;
                String error = !dev.afana.minecoloniesbeauty.ServerConfig.WAREHOUSE_INVENTORY.get() ? "Warehouse integration is disabled on this server."
                    : !WarehouseAccess.allowed(player, msg.pos()) ? "Move closer to the warehouse. Colony access permission is required." : null;
                if (error != null) { CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Status(msg.pos(), error)); return; }
                if(!WarehouseAccess.equipped(player.level(),msg.pos())) {openEquipment(player,msg.pos());return;}
                if (player.containerMenu instanceof WarehouseSsnMenu) return;
                NetworkHooks.openScreen(player, new SimpleMenuProvider((id, inventory, ignored) -> WarehouseSsnMenu.create(id, inventory, msg.pos()),
                    Component.literal("Inventory")), msg.pos());
            }).add();
        CHANNEL.messageBuilder(Status.class, 1, NetworkDirection.PLAY_TO_CLIENT)
            .encoder((msg, buf) -> { buf.writeBlockPos(msg.pos()); buf.writeUtf(msg.message(), 512); })
            .decoder(buf -> new Status(buf.readBlockPos(), buf.readUtf(512)))
            .consumerMainThread((msg, context) -> clientReceiver.accept(msg)).add();
    }
    private static void openEquipment(net.minecraft.server.level.ServerPlayer player,BlockPos pos) {
        if(player.containerMenu instanceof WarehouseEquipmentMenu)return;
        NetworkHooks.openScreen(player,new SimpleMenuProvider((id,inventory,ignored)->new WarehouseEquipmentMenu(id,inventory,pos),Component.literal("Inventory")),pos);
    }
    private WarehouseIntegration() { }
}

