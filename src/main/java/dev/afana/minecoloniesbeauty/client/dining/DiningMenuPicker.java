package dev.afana.minecoloniesbeauty.client.dining;

import com.ldtteam.blockui.Pane;
import com.ldtteam.blockui.PaneBuilders;
import com.ldtteam.blockui.controls.*;
import com.ldtteam.blockui.views.*;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.buildings.views.IBuildingView;
import com.minecolonies.api.crafting.ItemStorage;
import com.minecolonies.api.util.FoodUtils;

import com.minecolonies.core.colony.buildings.moduleviews.RestaurantMenuModuleView;
import com.minecolonies.core.colony.buildings.workerbuildings.*;
import com.minecolonies.core.network.messages.server.colony.building.AlterRestaurantMenuItemMessage;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.*;

public final class DiningMenuPicker extends BOWindow {
    public static void install(BOWindow window, com.minecolonies.core.colony.buildings.moduleviews.CraftingModuleView module) {
        var list = window.findPaneOfTypeByID("recipes", ScrollingList.class);
        var original = ((dev.afana.minecoloniesbeauty.mixin.RecipeListProviderAccessor)list).beauty$provider();
        list.setDataProvider(new ScrollingList.DataProvider() {
            public int getElementCount() { return original.getElementCount(); }
            public void updateElement(int index, Pane row) {
                // Vanilla leaves stale ingredient icons in recycled rows (notably 4-input recipes).
                for (int i = 1; i <= 9; i++) row.findPaneOfTypeByID("res" + i, ItemIcon.class).setItem(ItemStack.EMPTY);
                original.updateElement(index, row);
                if (dev.afana.minecoloniesbeauty.ClientConfig.DINING_MENU.get() && supports(module.getBuildingView()))
                    addButton(window, row, module.getBuildingView(), module.getRecipes().get(index).getPrimaryOutput());
                dev.afana.minecoloniesbeauty.client.recipes.RecipeMoveWindow.addButton(row, module, index);
            }
        });
    }
    public static boolean supports(IBuildingView building) {
        return building.getBuildingType() == com.minecolonies.api.colony.buildings.ModBuildings.kitchen.get()
            || building.getBuildingType() == com.minecolonies.api.colony.buildings.ModBuildings.bakery.get();
    }
    public static void addButton(BOWindow previous, Pane row, IBuildingView source, ItemStack output) {
        var button = row.findPaneOfTypeByID("beautyDining", ButtonImage.class);
        if (button == null) {
            button = new ButtonImage(); button.setID("beautyDining"); button.setPosition(105, 33); button.setSize(45, 15);
            button.setTextOffset(0, 0);
            button.setTextRenderBox(45, 15);
            button.setTextAlignment(com.ldtteam.blockui.Alignment.MIDDLE);
            button.setText(Component.literal("Menu..."));
            ((View)row).addChild(button);
            PaneBuilders.tooltipBuilder().hoverPane(button).append(Component.literal("Add or remove this dish in a Dining Hall menu.")).build();
        }
        boolean food = FoodUtils.EDIBLE.test(output);
        button.setVisible(food);
        if (food) {
            row.findPaneByID("intermediate").hide();
            ItemStack dish = output.copyWithCount(1);
            button.setHandler(b -> new DiningMenuPicker(previous, source, dish).open());
        }
    }
    private DiningMenuPicker(BOWindow previous, IBuildingView source, ItemStack dish) {
        super(ResourceLocation.fromNamespaceAndPath("polishedminecolonies", "gui/dining_picker.xml"));
        findPaneOfTypeByID("dish", Text.class).setText(dish.getHoverName());
        findPaneOfTypeByID("back", Button.class).setHandler(b -> previous.open());
        var halls = source.getColony().getClientBuildingManager().getBuildings().values().stream()
            .filter(b -> b instanceof BuildingCook.View && b.getBuildingLevel() > 0)
            .sorted(Comparator.comparingLong(b -> b.getID().asLong()))
            .flatMap(b -> b.getModuleViews(RestaurantMenuModuleView.class).stream()).toList();
        var list = findPaneOfTypeByID("halls", ScrollingList.class);
        var status = findPaneOfTypeByID("status", Text.class);
        status.setText(Component.literal(halls.isEmpty() ? "No Dining Hall found in this colony." : "Choose a Dining Hall."));
        list.setDataProvider(new ScrollingList.DataProvider() {
            public int getElementCount() { return halls.size(); }
            public void updateElement(int index, Pane row) {
                var menu = halls.get(index); var hall = menu.getBuildingView(); var pos = hall.getID();
                row.findPaneOfTypeByID("name", Text.class).setText(Component.translatable(hall.getBuildingDisplayName())
                    .append(" (" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")"));
                var storage = new ItemStorage(dish);
                boolean selected = menu.getMenu().contains(storage);
                boolean allowed = IColonyManager.getInstance().getCompatibilityManager().getEdibles(hall.getBuildingLevel() - 1).contains(storage);
                var action = row.findPaneOfTypeByID("action", Button.class);
                action.setText(Component.literal(selected ? "Remove" : "Add"));
                action.setEnabled(selected || (allowed && !menu.hasReachedLimit()));
                action.setHoverPane(null);
                if (!selected && (!allowed || menu.hasReachedLimit())) PaneBuilders.tooltipBuilder().hoverPane(action)
                    .append(Component.literal(!allowed ? "This Dining Hall needs a higher level for this dish." : "This Dining Hall's menu is full.")).build();
                action.setHandler(b -> {
                    boolean remove = menu.getMenu().contains(storage);
                    if (remove) {
                        net.neoforged.neoforge.network.PacketDistributor.sendToServer(AlterRestaurantMenuItemMessage.removeMenuItem(hall, dish, menu.getProducer().getRuntimeID()));
                        menu.getMenu().remove(storage);
                    } else if (!menu.hasReachedLimit()) {
                        net.neoforged.neoforge.network.PacketDistributor.sendToServer(AlterRestaurantMenuItemMessage.addMenuItem(hall, dish, menu.getProducer().getRuntimeID()));
                        menu.getMenu().add(storage);
                    }
                    status.setText(Component.literal("Menu change requested.")); list.refreshElementPanes();
                });
            }
        });
    }
}

