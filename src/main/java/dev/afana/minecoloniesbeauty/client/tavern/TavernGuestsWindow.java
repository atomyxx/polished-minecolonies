package dev.afana.minecoloniesbeauty.client.tavern;
import com.ldtteam.blockui.Pane;
import com.ldtteam.blockui.controls.*;
import com.ldtteam.blockui.views.ScrollingList;
import com.minecolonies.api.colony.IVisitorViewData;
import com.minecolonies.api.colony.buildings.views.IBuildingView;
import com.minecolonies.core.client.gui.AbstractBuildingWindow;
import com.minecolonies.core.client.gui.WindowInteraction;
import dev.afana.minecoloniesbeauty.mixin.ColonyVisitorsAccessor;
import dev.afana.minecoloniesbeauty.resources.ResourceListLogic;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.util.*;

public final class TavernGuestsWindow extends AbstractBuildingWindow<IBuildingView> {
    private List<IVisitorViewData> visitors = List.of();
    private final ScrollingList list;
    private int ticks;
    public TavernGuestsWindow(IBuildingView building) {
        super(building, ResourceLocation.fromNamespaceAndPath("polishedminecolonies", "gui/tavern_guests.xml"));
        list = findPaneOfTypeByID("guests", ScrollingList.class);
        list.setDataProvider(new ScrollingList.DataProvider() {
            public int getElementCount() { return visitors.size(); }
            public void updateElement(int index, Pane row) {
                var guest = visitors.get(index);
                var button = row.findPaneOfTypeByID("guest", Button.class);
                button.setText(Component.literal(guest.getName()));
                var hint = com.ldtteam.blockui.PaneBuilders.tooltipBuilder().hoverPane(button);
                for (var skill : com.minecolonies.api.entity.citizen.Skill.values())
                    hint.appendNL(Component.literal(skill.name() + ": " + guest.getCitizenSkillHandler().getLevel(skill)));
                hint.build();
                row.findPaneOfTypeByID("cost", ItemIcon.class).setItem(guest.getRecruitCost());
                button.setHandler(b -> {
                    var current = buildingView.getColony().getVisitor(guest.getId());
                    if (current != null) {
                        var dialog = new WindowInteraction(current);
                        ((dev.afana.minecoloniesbeauty.mixin.GuestWindowParentAccessor)dialog).beauty$parent(TavernGuestsWindow.this);
                        dialog.open();
                    }
                    else refresh();
                });
            }
        });
        refresh();
    }
    private void refresh() {
        visitors = ((ColonyVisitorsAccessor)buildingView.getColony()).beauty$visitors().values().stream()
            .sorted(Comparator.comparing(IVisitorViewData::getName).thenComparingInt(IVisitorViewData::getId)).toList();
        findPaneOfTypeByID("status", Text.class).setText(Component.literal(visitors.isEmpty()
            ? "No guests currently visiting." : visitors.size() + " guests"));
        list.refreshElementPanes();
    }
    @Override public void onOpened() { super.onOpened(); refresh(); }
    @Override public void onUpdate() {
        super.onUpdate();
        var current=((ColonyVisitorsAccessor)buildingView.getColony()).beauty$visitors();
        if(current.size()!=visitors.size() || visitors.stream().anyMatch(v->current.get(v.getId())!=v) || ++ticks%20==0)refresh();
    }
}

