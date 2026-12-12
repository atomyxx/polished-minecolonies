package dev.afana.minecoloniesbeauty.client.buildings;

import com.minecolonies.api.IMinecoloniesAPI;
import com.minecolonies.api.colony.buildings.registry.BuildingEntry;
import com.minecolonies.api.colony.buildings.modules.ICraftingBuildingModule;
import com.minecolonies.api.crafting.IGenericRecipe;
import com.minecolonies.api.crafting.registry.CraftingType;
import com.minecolonies.api.research.IGlobalResearch;
import com.minecolonies.core.colony.crafting.RecipeAnalyzer;
import com.minecolonies.core.colony.buildings.modules.AnimalHerdingModule;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.*;

/** Uses the same recipe analyzer and module predicates as MineColonies' JEI integration. */
public final class BuildingCatalog {
    public static final List<String> GROUPS = List.of("Foundations", "Food & farming", "Animal husbandry", "Materials & crafting", "Military", "Education & services", "Other");
    private static final List<List<String>> IDS = List.of(
        List.of("townhall", "builder", "residence", "tavern", "lumberjack", "miner", "warehouse", "deliveryman"),
        List.of("farmer", "plantation", "fisherman", "baker", "cookery", "cook", "composter", "florist"),
        List.of("chickenherder", "cowboy", "swineherder", "shepherd", "rabbithutch", "beekeeper"),
        List.of("sawmill", "stonemason", "sifter", "crusher", "smeltery", "stonesmeltery", "blacksmith", "fletcher", "mechanic", "glassblower", "dyer", "concretemixer", "alchemist", "netherworker"),
        List.of("guardtower", "barracks", "barrackstower", "archery", "combatacademy"),
        List.of("university", "library", "school", "hospital", "graveyard", "enchanter", "mysticalsite"));
    public final List<BuildingEntry> buildings;
    private final Map<String,String> folders=new HashMap<>();
    private static final List<String> ROOTS=List.of("fundamentals","agriculture","craftsmanship","decorations","education","infrastructure","military","mystic","walls");
    private static int rank(String folder){int i=ROOTS.indexOf(folder.split("/")[0]);return i<0?ROOTS.size():i;}
    public List<String> groups(){return buildings.stream().map(this::folder).distinct().sorted(Comparator.comparingInt(BuildingCatalog::rank).thenComparing(v->v)).toList();}
    public String folder(BuildingEntry building){return folders.getOrDefault(id(building),"other");}
    public static String title(String folder){String value=folder.substring(folder.lastIndexOf('/')+1).replace('_',' ');return value.isEmpty()?"Other":Character.toUpperCase(value.charAt(0))+value.substring(1);}
    public void loadGroups(com.ldtteam.structurize.storage.StructurePackMeta pack){
        if(pack==null)return;
        java.util.concurrent.CompletableFuture.supplyAsync(()->{
            var result=new HashMap<String,String>();
            try(var paths=java.nio.file.Files.walk(pack.getPath())){
                paths.filter(java.nio.file.Files::isRegularFile).sorted().forEach(path->{
                    String file=path.getFileName().toString();
                    if(!file.endsWith("1.blueprint"))return;
                    var blueprint=com.ldtteam.structurize.storage.StructurePacks.getBlueprint(pack.getName(),path,net.minecraft.client.Minecraft.getInstance().level.registryAccess());
                    if(blueprint==null)return;
                    var block=blueprint.getBlockState(blueprint.getPrimaryBlockOffset()).getBlock();
                    String folder=pack.getSubPath(path.getParent()).replace('\\','/');
                    for(var building:buildings)if(building.getBuildingBlock()==block){
                        result.merge(id(building),folder,(old,next)->rank(old)<rank(next)||rank(old)==rank(next)&&old.compareTo(next)<=0?old:next);
                    }
                });
            }catch(java.io.IOException ex){com.mojang.logging.LogUtils.getLogger().warn("Cannot read building categories",ex);}
            return result;
        }).thenAccept(result->Minecraft.getInstance().execute(()->{folders.clear();folders.putAll(result);}));
    }
    private Map<CraftingType, List<IGenericRecipe>> vanilla;
    private final Map<BuildingEntry, List<IGenericRecipe>> recipes = new HashMap<>();
    public BuildingCatalog() {
        buildings = IMinecoloniesAPI.getInstance().getBuildingRegistry().stream()
            .filter(b -> b.getBuildingBlock() != null && !new ItemStack(b.getBuildingBlock()).isEmpty())
            .sorted(Comparator.comparingInt(BuildingCatalog::group).thenComparingInt(b -> research(b).isEmpty() ? 0 : 1)
                .thenComparingInt(BuildingCatalog::order).thenComparing(BuildingCatalog::name)).toList();
    }
    public static String id(BuildingEntry b) { return b.getRegistryName().getPath(); }
    public static String name(BuildingEntry b) { return new ItemStack(b.getBuildingBlock()).getHoverName().getString(); }
    public static int group(BuildingEntry b) { for (int i=0;i<IDS.size();i++) if(IDS.get(i).contains(id(b))) return i; return 6; }
    private static int order(BuildingEntry b) { int g=group(b); return g<IDS.size()?IDS.get(g).indexOf(id(b)):0; }
    public static List<IGlobalResearch> research(BuildingEntry b) {
        var block = BuiltInRegistries.BLOCK.getKey(b.getBuildingBlock());
        if (block == null) return List.of();
        var found = IMinecoloniesAPI.getInstance().getGlobalResearchTree().getResearchForEffect(ResourceLocation.fromNamespaceAndPath(block.getNamespace(), "effects/"+block.getPath()));
        return found == null ? List.of() : found.stream().sorted(Comparator.comparing(r -> r.getId().toString())).toList();
    }
    public List<IGenericRecipe> recipes(BuildingEntry b) {
        return recipes.computeIfAbsent(b, key -> {
            var level = Minecraft.getInstance().level;
            if (level == null) return List.of();
            if (vanilla == null) vanilla = RecipeAnalyzer.buildVanillaRecipesMap(level.getRecipeManager(), level);
            List<IGenericRecipe> found = new ArrayList<>();
            for (var producer : b.getModuleProducers()) {
                if (!producer.hasServerModule()) continue;
                var module = BuildingEntry.produceModuleWithoutBuilding(producer.key);
                if (module instanceof ICraftingBuildingModule crafting && crafting.getCraftingJob()!=null) found.addAll(RecipeAnalyzer.findRecipes(vanilla, crafting, level));
                if (module instanceof AnimalHerdingModule herding) found.addAll(RecipeAnalyzer.findRecipes(RecipeAnalyzer.createAnimals(level), herding));
            }
            return found.stream().sorted(Comparator.comparingInt(IGenericRecipe::getLevelSort)
                .thenComparing(r -> r.getPrimaryOutput().getHoverName().getString())).toList();
        });
    }
}
