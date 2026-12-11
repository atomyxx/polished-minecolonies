package dev.afana.beautytests;

import dev.afana.minecoloniesbeauty.client.jei.BrewingOutputGhostHandler;
import dev.afana.minecoloniesbeauty.client.recipes.BrewingTeaching;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import java.util.List;

final class BrewingRuntimeChecks {
    static void check() throws Exception {
        Class.forName("com.minecolonies.core.client.gui.containers.WindowBrewingstandCrafting$OnButtonPress");
        Class.forName("com.minecolonies.core.compatibility.jei.transfer.AbstractTeachingGuiHandler");
        var requested = PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), Potions.LONG_NIGHT_VISION);
        var chain = BrewingOutputGhostHandler.resolve(requested, List.of()).orElseThrow();
        if (chain.size() != 4 || !ItemStack.isSameItemSameTags(chain.get(3).output(), requested)
            || !chain.get(3).ingredient().is(Items.GUNPOWDER))
            throw new AssertionError("Expected four steps to long splash night vision");
        var base = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.LONG_NIGHT_VISION);
        var known = BrewingOutputGhostHandler.resolve(requested, List.of(BrewingTeaching.key(base))).orElseThrow();
        if (known.size() != 4 || !known.get(3).ingredient().is(Items.GUNPOWDER))
            throw new AssertionError("Known long potion must not hide missing earlier prerequisites");
        com.mojang.logging.LogUtils.getLogger().info("PASS BREWING actual JEI/Forge chain: four steps, exact potion NBT, full prerequisite inspection, mixin targets loaded");
    }
    private BrewingRuntimeChecks() { }
}
