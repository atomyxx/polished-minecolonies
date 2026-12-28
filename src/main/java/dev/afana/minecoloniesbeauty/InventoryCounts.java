package dev.afana.minecoloniesbeauty;

import com.minecolonies.api.colony.buildings.ICommonBuilding;
import com.minecolonies.api.crafting.ItemStorage;
import com.minecolonies.api.util.InventoryUtils;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.function.Predicate;

/** Resolve the native inventory API once. Later snapshots moved the capped count to the building. */
public final class InventoryCounts {
    private static final MethodHandle BUILDING = resolveBuilding();

    private static MethodHandle resolveBuilding() {
        var lookup = MethodHandles.publicLookup();
        var type = MethodType.methodType(int.class, ItemStorage.class, int.class);
        try {
            try {
                return lookup.findVirtual(ICommonBuilding.class, "hasEnoughElseCount", type);
            } catch (NoSuchMethodException legacy) {
                return lookup.findStatic(InventoryUtils.class, "hasBuildingEnoughElseCount",
                    type.insertParameterTypes(0, ICommonBuilding.class));
            }
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static int inBuilding(ICommonBuilding building, ItemStorage item, int limit) {
        try {
            return (int) BUILDING.invokeExact(building, item, limit);
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable e) {
            throw new IllegalStateException("Cannot count building inventory", e);
        }
    }

    public static int inHandler(IItemHandler handler, Predicate<ItemStack> predicate) {
        int count = 0;
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack stack = handler.getStackInSlot(i);
            if (!stack.isEmpty() && predicate.test(stack)) count += stack.getCount();
        }
        return count;
    }

    private InventoryCounts() {}
}
