package dev.afana.minecoloniesbeauty.crusher;

import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.buildings.modules.ICraftingBuildingModule;
import com.minecolonies.api.crafting.IRecipeStorage;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingCrusher;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

public final class CrusherRecipes {
    public static List<IRecipeStorage> available(BuildingCrusher building) {
        var module = building.getFirstModuleOccurance(ICraftingBuildingModule.class);
        if (module == null) return List.of();
        return module.getRecipes().stream().filter(module::holdsRecipe)
            .map(token -> IColonyManager.getInstance().getRecipeManager().getRecipe(token))
            .filter(Objects::nonNull).filter(recipe -> recipe.getCleanedInput().size() == 1
                && recipe.getCleanedInput().get(0).getAmount() > 0 && !recipe.getPrimaryOutput().isEmpty()).toList();
    }
    public static String key(IRecipeStorage recipe) {
        // Recipe tokens are runtime IDs. Canonical stack data survives world reloads and token changes.
        var input = recipe.getCleanedInput().get(0);
        String canonical = input.getItemStack().save(net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer().registryAccess()) + ":" + input.getAmount()
            + ":" + recipe.getPrimaryOutput().save(net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer().registryAccess()) + ":" + recipe.getRecipeSource();
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(canonical.getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException exception) { throw new IllegalStateException(exception); }
    }
    public static CrusherPolicy policy(BuildingCrusher building) {
        var policy = ((CrusherAccess) building).beautyCrusher();
        if (!policy.initialized) {
            var recipes = available(building);
            // Wait for the standard module to finish loading its unlocked recipes.
            if (!recipes.isEmpty()) {
                var selected = building.getSetting(BuildingCrusher.MODE).getValue();
                var recipe = recipes.stream().filter(r -> r.getToken().equals(selected)).findFirst().orElse(recipes.get(0));
                policy.rules.put(key(recipe), new CrusherPolicy.Rule(building.getSetting(BuildingCrusher.DAILY_LIMIT).getValue() > 0, -1));
                policy.initialized = true; building.markDirty();
            }
        }
        return policy;
    }
    private CrusherRecipes() { }
}
