package dev.afana.minecoloniesbeauty.client.recipes;
import com.minecolonies.api.crafting.ItemStorage;
import net.neoforged.neoforge.network.PacketDistributor;
import com.minecolonies.core.client.gui.containers.WindowBrewingstandCrafting;
import com.minecolonies.core.colony.buildings.moduleviews.CraftingModuleView;
import com.minecolonies.core.network.messages.server.TransferRecipeCraftingTeachingMessage;
import com.minecolonies.core.network.messages.server.colony.building.worker.AddRemoveRecipeMessage;
import dev.afana.minecoloniesbeauty.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import java.util.*;

@net.neoforged.fml.common.EventBusSubscriber(modid = "polishedminecolonies", value = net.neoforged.api.distmarker.Dist.CLIENT)
public final class BrewingTeaching {
    public static final int BOTTLE_COUNT = 3;
    private static final int INGREDIENT_SLOT = 3;

    public record Step(ItemStack input, ItemStack ingredient, ItemStack output) { }
    private record Draft(List<Step> steps, boolean sent) { }
    private static final Map<WindowBrewingstandCrafting, Draft> drafts = new WeakHashMap<>();

    public static CraftingModuleView module(WindowBrewingstandCrafting screen) {
        return (CraftingModuleView) screen.getBuildingView().getModuleView(screen.getMenu().getModuleId());
    }
    public static String key(ItemStack stack) {
        if (stack.isEmpty()) return "";
        ItemStack one = stack.copy(); one.setCount(1);
        return one.save(Minecraft.getInstance().level.registryAccess()).toString();
    }
    public static void preview(WindowBrewingstandCrafting screen, List<Step> steps) {
        Step last = steps.get(steps.size() - 1);
        screen.getMenu().setInput(last.ingredient());
        screen.getMenu().setContainer(last.input());
        // Transfer keys are not menu indices: 0 is the ingredient, 1 is the shared bottle.
        PacketDistributor.sendToServer(new TransferRecipeCraftingTeachingMessage(Map.of(0, last.ingredient(), 1, last.input()), false));
        drafts.put(screen, new Draft(List.copyOf(steps), false));
    }
    /** Return true only when this draft owns Done; ordinary manually edited recipes stay native. */
    public static boolean confirm(WindowBrewingstandCrafting screen) {
        Draft draft = drafts.get(screen);
        if (!ClientConfig.RECIPE_TEACHING.get() || draft == null) { drafts.remove(screen); return false; }
        Step last = draft.steps().get(draft.steps().size() - 1);
        if (!matchesPreview(screen, last)) { drafts.remove(screen); return false; }
        if (draft.sent()) return true;
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.containerMenu != screen.getMenu()) return true;
        var module = module(screen);
        Set<String> known = new HashSet<>();
        Set<String> enabled = new HashSet<>();
        for (var recipe : module.getRecipes()) {
            known.add(key(recipe.getPrimaryOutput()));
            if (!module.isDisabled(recipe)) enabled.add(key(recipe.getPrimaryOutput()));
        }
        if (draft.steps().stream().anyMatch(step -> known.contains(key(step.output())) && !enabled.contains(key(step.output())))) {
            message("Enable the existing disabled brewing recipe before teaching this chain."); return true;
        }
        List<Step> missing = draft.steps().stream().filter(step -> !known.contains(key(step.output()))).toList();
        var optional = missing.stream().filter(s -> s != last).toList();
        if (ClientConfig.RECIPE_CHAINS.get() && !optional.isEmpty()) {
            var rows = optional.stream().map(s -> new TeachingReview.Row(s.output().copyWithCount(3),
                List.of(s.input().copyWithCount(3), single(s.ingredient())), 0)).toList();
            mc.pushGuiLayer(new TeachingReview(last.output(), rows, module.getMaxRecipes() - module.getActiveRecipes(),
                known.contains(key(last.output())), selected -> {
                    if (mc.screen != screen || drafts.get(screen) != draft || mc.player == null
                            || mc.player.containerMenu != screen.getMenu() || !ClientConfig.RECIPE_CHAINS.get()
                            || !ClientConfig.RECIPE_TEACHING.get()) return;
                    if (!matchesPreview(screen, last)) return;
                    var chosen = new ArrayList<Step>();
                    selected.stream().forEach(i -> chosen.add(optional.get(i)));
                    if (missing.contains(last)) chosen.add(last);
                    var now = module(screen);
                    for (var recipe : now.getRecipes()) {
                        var output = recipe.getPrimaryOutput();
                        if (now.isDisabled(recipe) && draft.steps().stream().anyMatch(s -> same(s.output(), output))) {
                            message("Check disabled brewing recipes before teaching this chain.");
                            return;
                        }
                        chosen.removeIf(s -> same(s.output(), output));
                    }
                    if (teach(screen, draft, now, chosen)) TeachingReview.returnToList(screen, now);
                }));
            return true;
        }
        teach(screen, draft, module, missing);
        return true;
    }

    private static boolean matchesPreview(WindowBrewingstandCrafting screen, Step last) {
        var menu = screen.getMenu();
        if (!same(menu.getSlot(INGREDIENT_SLOT).getItem(), last.ingredient())) return false;
        for (int i = 0; i < BOTTLE_COUNT; i++) {
            if (!same(menu.getSlot(i).getItem(), last.input())) return false;
        }
        return true;
    }

    private static boolean teach(WindowBrewingstandCrafting screen, Draft draft, CraftingModuleView module, List<Step> missing) {
        if (module.getActiveRecipes() + missing.size() > module.getMaxRecipes()) {
            message("Not enough recipe slots. This selection needs " + missing.size() + ".");
            return false;
        }
        for (Step step : missing) if (!same(Minecraft.getInstance().level.potionBrewing().mix(step.ingredient(), step.input()), step.output())) {
            message("Brewing recipes changed. Drag the requested potion again."); return false;
        }
        // Native messages retain MineColonies permissions, recipe validation and capacity enforcement.
        for (Step step : missing) {
            ItemStack output = step.output().copy(); output.setCount(3);
            var input = List.of(new ItemStorage(single(step.input()), BOTTLE_COUNT, false),
                new ItemStorage(single(step.ingredient())));
            PacketDistributor.sendToServer(new AddRemoveRecipeMessage(screen.getBuildingView(), input, 1, output,
                false, Blocks.BREWING_STAND, module.getProducer().getRuntimeID()));
        }
        drafts.put(screen, new Draft(draft.steps(), true));
        return true;
    }
    public static void forget(WindowBrewingstandCrafting screen) { drafts.remove(screen); }
    @net.neoforged.bus.api.SubscribeEvent
    public static void closed(net.neoforged.neoforge.client.event.ScreenEvent.Closing event) {
        if (event.getScreen() instanceof WindowBrewingstandCrafting screen) forget(screen);
    }
    private static ItemStack single(ItemStack stack) { var copy = stack.copy(); copy.setCount(1); return copy; }
    private static boolean same(ItemStack first, ItemStack second) { return ItemStack.isSameItemSameComponents(first, second); }
    public static void message(String text) {
        var player = Minecraft.getInstance().player;
        if (player != null) player.displayClientMessage(Component.literal(text), false);
    }
    private BrewingTeaching() { }
}
