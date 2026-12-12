package dev.afana.minecoloniesbeauty.warehouse;
import dev.afana.minecoloniesbeauty.network.PayloadGroup;
import net.minecraft.core.registries.BuiltInRegistries;

import dev.afana.minecoloniesbeauty.BeautyAddon;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.*;

import net.neoforged.neoforge.registries.*;

/** Loaded only when SSN is present. No blocks, items or saved world data are registered. */
public final class WarehouseIntegration {
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(BuiltInRegistries.MENU, BeautyAddon.MOD_ID);
    public static final java.util.function.Supplier<MenuType<WarehouseSsnMenu>> MENU = MENUS.register("warehouse_ssn",
        () -> IMenuTypeExtension.create((id, inventory, data) -> WarehouseSsnMenu.create(id, inventory, data.readBlockPos())));
    public static final java.util.function.Supplier<MenuType<WarehouseEquipmentMenu>> EQUIPMENT = MENUS.register("warehouse_equipment",
        () -> IMenuTypeExtension.create((id, inventory, data) -> new WarehouseEquipmentMenu(id, inventory, data.readBlockPos())));
    public static final PayloadGroup CHANNEL = new PayloadGroup(ResourceLocation.fromNamespaceAndPath(BeautyAddon.MOD_ID, "warehouse"), "3");
    
    public record Configure(BlockPos pos) { }
    public record Open(BlockPos pos) { }
    public record TryOpen(BlockPos pos) { }
    public record Status(BlockPos pos, String message) { }
    public static java.util.function.Consumer<Status> clientReceiver = status -> { };
    public static void register(IEventBus bus) {
        for (String path : java.util.List.of("warehouse_ssn", "warehouse_equipment"))
            MENUS.addAlias(ResourceLocation.fromNamespaceAndPath("minecoloniesbeauty",path),ResourceLocation.fromNamespaceAndPath(BeautyAddon.MOD_ID,path));
        MENUS.register(bus);
        CHANNEL.messageBuilder(Configure.class,3,PayloadGroup.Flow.SERVER)
            .encoder((msg,buf)->buf.writeBlockPos(msg.pos())).decoder(buf->new Configure(buf.readBlockPos()))
            .consumerMainThread((msg,context)->{
                var player=(context.player() instanceof net.minecraft.server.level.ServerPlayer sender ? sender : null);
                if(player!=null&&WarehouseAccess.allowed(player,msg.pos()))openEquipment(player,msg.pos());
            }).add();
        CHANNEL.messageBuilder(TryOpen.class, 2, PayloadGroup.Flow.SERVER)
            .encoder((msg, buf) -> buf.writeBlockPos(msg.pos())).decoder(buf -> new TryOpen(buf.readBlockPos()))
            .consumerMainThread((msg, context) -> {
                var player = (context.player() instanceof net.minecraft.server.level.ServerPlayer sender ? sender : null); if (player == null) return;
                if (!WarehouseAccess.allowed(player, msg.pos()) || !WarehouseAccess.equipped(player.level(), msg.pos())) {
                    CHANNEL.send(player, new Status(msg.pos(), "")); return;
                }
                if (player.containerMenu instanceof WarehouseSsnMenu) return;
                player.openMenu( new SimpleMenuProvider((id, inventory, ignored) -> WarehouseSsnMenu.create(id, inventory, msg.pos()),
                    Component.literal("Inventory")), msg.pos());
            }).add();
        CHANNEL.messageBuilder(Open.class, 0, PayloadGroup.Flow.SERVER)
            .encoder((msg, buf) -> buf.writeBlockPos(msg.pos())).decoder(buf -> new Open(buf.readBlockPos()))
            .consumerMainThread((msg, context) -> {
                var player = (context.player() instanceof net.minecraft.server.level.ServerPlayer sender ? sender : null);
                if (player == null) return;
                String error = !dev.afana.minecoloniesbeauty.ServerConfig.WAREHOUSE_INVENTORY.get() ? "Warehouse integration is disabled on this server."
                    : !WarehouseAccess.allowed(player, msg.pos()) ? "Move closer to the warehouse. Colony access permission is required." : null;
                if (error != null) { CHANNEL.send(player, new Status(msg.pos(), error)); return; }
                if(!WarehouseAccess.equipped(player.level(),msg.pos())) {openEquipment(player,msg.pos());return;}
                if (player.containerMenu instanceof WarehouseSsnMenu) return;
                player.openMenu( new SimpleMenuProvider((id, inventory, ignored) -> WarehouseSsnMenu.create(id, inventory, msg.pos()),
                    Component.literal("Inventory")), msg.pos());
            }).add();
        CHANNEL.messageBuilder(Status.class, 1, PayloadGroup.Flow.CLIENT)
            .encoder((msg, buf) -> { buf.writeBlockPos(msg.pos()); buf.writeUtf(msg.message(), 512); })
            .decoder(buf -> new Status(buf.readBlockPos(), buf.readUtf(512)))
            .consumerMainThread((msg, context) -> clientReceiver.accept(msg)).add();
    }
    private static void openEquipment(net.minecraft.server.level.ServerPlayer player,BlockPos pos) {
        if(player.containerMenu instanceof WarehouseEquipmentMenu)return;
        player.openMenu(new SimpleMenuProvider((id,inventory,ignored)->new WarehouseEquipmentMenu(id,inventory,pos),Component.literal("Inventory")),pos);
    }
    private WarehouseIntegration() { }
}

