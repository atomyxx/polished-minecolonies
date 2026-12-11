package dev.afana.minecoloniesbeauty.buildings;

import java.util.Locale;

public final class BlueprintNames {
    /** Native packs use hut+level and prefixes such as alt+hut+level. Avoid cook matching cookery. */
    public static boolean matches(String file,String hut,int level) {
        return level>0 && file.toLowerCase(Locale.ROOT).endsWith(hut.toLowerCase(Locale.ROOT)+level+".blueprint");
    }
    private BlueprintNames() {}
}
