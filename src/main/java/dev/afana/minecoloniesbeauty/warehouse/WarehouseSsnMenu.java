package dev.afana.minecoloniesbeauty.warehouse;

import com.lothrazar.storagenetwork.block.inventory.ContainerNetworkInventory;
import com.lothrazar.storagenetwork.block.inventory.TileInventory;
import com.lothrazar.storagenetwork.block.main.TileMain;
import com.lothrazar.storagenetwork.block.main.NetworkModuleDefault;
import com.lothrazar.storagenetwork.api.capabilities.ItemStackMatcherDefault;
import com.lothrazar.storagenetwork.registry.SsnRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import java.util.*;

public final class WarehouseSsnMenu extends ContainerNetworkInventory {
    public record Context(TileInventory table, TileMain root) { }
    public static final ThreadLocal<Context> CONSTRUCTION = new ThreadLocal<>();
    public final BlockPos warehousePos;
    private final TileMain root;
    private final Player owner;
    private int ticks;
    public static WarehouseSsnMenu create(int id, Inventory inventory, BlockPos pos) {
        Level level = inventory.player.level();
        TileInventory table = new TileInventory(pos, SsnRegistry.Blocks.INVENTORY.get().defaultBlockState());
        table.setLevel(level);
        NetworkModuleDefault network = new RackNetwork(inventory.player, pos);
        TileMain root = new TileMain(pos, SsnRegistry.Blocks.MASTER.get().defaultBlockState()) {
            @Override public NetworkModuleDefault getNetwork() { return network; }
            @Override public int insertStack(ItemStack stack, boolean simulate) { return network.insertStack(stack, simulate); }
            @Override public ItemStack request(ItemStackMatcherDefault matcher, int count, boolean simulate) { return network.request(matcher, count, simulate); }
        };
        root.setLevel(level);
        CONSTRUCTION.set(new Context(table, root));
        try { return new WarehouseSsnMenu(id, inventory, pos, root); }
        finally { CONSTRUCTION.remove(); }
    }
    private WarehouseSsnMenu(int id, Inventory inventory, BlockPos pos, TileMain root) {
        super(id, inventory.player.level(), pos, inventory, inventory.player);
        this.warehousePos = pos; this.owner = inventory.player; this.root = root;
    }
    @Override public MenuType<?> getType() { return WarehouseIntegration.MENU.get(); }
    @Override public TileMain getTileMain() { return root != null ? root : CONSTRUCTION.get().root(); }
    @Override public boolean stillValid(Player player) {
        return player.level().isClientSide || WarehouseAccess.allowed(player, warehousePos) && WarehouseAccess.equipped(player.level(), warehousePos);
    }
    @Override public void broadcastChanges() {
        super.broadcastChanges();
        if (owner instanceof net.minecraft.server.level.ServerPlayer server && ++ticks % 10 == 0 && stillValid(owner)) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(server,
                new com.lothrazar.storagenetwork.network.StackRefreshClientMessage(root.getNetwork().getStacks(), new ArrayList<>()));
        }
    }
    private static final class RackNetwork extends NetworkModuleDefault {
        private record StackKey(net.minecraft.world.item.Item item, net.minecraft.core.component.DataComponentMap tag) { }
        private final Player player;
        private final BlockPos pos;
        RackNetwork(Player player, BlockPos pos) { this.player = player; this.pos = pos; }
        @Override public List<ItemStack> getStacks() {
            Map<StackKey, ItemStack> stacks = new LinkedHashMap<>();
            for (var rack : WarehouseAccess.racks(player, pos)) for (int i = 0; i < rack.getSlots(); i++) {
                var stack = rack.getStackInSlot(i);
                if (stack.isEmpty()) continue;
                var key = new StackKey(stack.getItem(), stack.getComponents());
                var existing = stacks.get(key);
                if (existing != null) existing.setCount((int) Math.min(Integer.MAX_VALUE, (long) existing.getCount() + stack.getCount()));
                else stacks.put(key, stack.copy());
            }
            return new ArrayList<>(stacks.values());
        }
        @Override public List<ItemStack> getStacks(boolean filtered) { return getStacks(); }
        @Override public List<ItemStack> getSortedStacks() { return getStacks(); }
        @Override public int getAmount(ItemStackMatcherDefault matcher) {
            return (int) Math.min(Integer.MAX_VALUE, getStacks().stream().filter(matcher::match).mapToLong(ItemStack::getCount).sum());
        }
        @Override public int insertStack(ItemStack stack, boolean simulate) {
            ItemStack remaining = stack.copy();
            for (var rack : WarehouseAccess.racks(player, pos)) {
                remaining = ItemHandlerHelper.insertItemStacked(rack, remaining, simulate);
                if (remaining.isEmpty()) break;
            }
            return remaining.getCount();
        }
        @Override public ItemStack request(ItemStackMatcherDefault matcher, int count, boolean simulate) {
            if (matcher == null || count <= 0) return ItemStack.EMPTY;
            ItemStack result = ItemStack.EMPTY;
            for (var rack : WarehouseAccess.racks(player, pos)) for (int i = 0; i < rack.getSlots(); i++) {
                var stack = rack.getStackInSlot(i);
                if (!matcher.match(stack) || !result.isEmpty() && !ItemStack.isSameItemSameComponents(result, stack)) continue;
                int target = Math.min(count, stack.getMaxStackSize());
                var taken = rack.extractItem(i, target - result.getCount(), simulate);
                if (result.isEmpty()) result = taken.copy(); else result.grow(taken.getCount());
                if (result.getCount() >= target) return result;
            }
            return result;
        }
    }
}


