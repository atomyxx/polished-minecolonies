package dev.afana.minecoloniesbeauty.client.dining;
import com.ldtteam.blockui.Pane;
import com.ldtteam.blockui.controls.ItemIcon;
import com.ldtteam.blockui.views.ScrollingList;
import com.ldtteam.blockui.views.ScrollingListContainer;
import java.util.Map;
import java.util.WeakHashMap;
/** Install after native row updates, which replace quality tooltips during rendering. */
public final class DiningTooltipProvider implements ScrollingList.DataProvider {
    private final ScrollingList.DataProvider original;
    private final Map<Pane,DishTooltip> tips=new WeakHashMap<>();
    public DiningTooltipProvider(ScrollingList.DataProvider original){this.original=original;}
    @Override public int getElementCount(){return original.getElementCount();}
    @Override public boolean shouldUpdate(){return original.shouldUpdate();}
    @Override public boolean shouldUpdate(int index){return original.shouldUpdate(index);}
    @Override public void modifyRowSize(int index,ScrollingListContainer.RowSizeModifier size){original.modifyRowSize(index,size);}
    @Override public void updateElement(int index,Pane row){
        original.updateElement(index,row);
        var icon=row.findPaneOfTypeByID("resourceIcon",ItemIcon.class);
        if(icon==null || icon.getItem()==null || icon.getItem().isEmpty())return;
        var tip=tips.get(row);
        if(tip==null || !tip.matches(icon.getItem())){tip=new DishTooltip(icon);tips.put(row,tip);}
        var gradient=row.findPaneByID("gradient");
        if(gradient!=null)gradient.setHoverPane(null);
        if(icon.getHoverPane()==null || icon.getHoverPane().isEnabled()) {
            var suppressed=new Pane();suppressed.off();icon.setHoverPane(suppressed);
        }
        if(row.getHoverPane()!=tip)row.setHoverPane(tip);
    }
}
