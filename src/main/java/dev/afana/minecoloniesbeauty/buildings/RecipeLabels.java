package dev.afana.minecoloniesbeauty.buildings;
import java.util.List;
public final class RecipeLabels {
    public static String label(String name,List<String> ids){
        var mods=ids.stream().filter(id->id!=null&&!id.equals("null"))
            .map(id->id.split(":",2)[0]).filter(id->!id.isBlank()&&!id.equals("minecraft"))
            .distinct().sorted().map(id->Character.toUpperCase(id.charAt(0))+id.substring(1)).toList();
        return mods.isEmpty()?name:name+" — "+String.join(", ",mods);
    }
    private RecipeLabels(){}
}
