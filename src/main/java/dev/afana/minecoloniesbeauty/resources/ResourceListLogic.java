package dev.afana.minecoloniesbeauty.resources;

import java.text.Normalizer;
import java.util.Locale;

/** GUI-independent rules shared by the scroll and the pinned panel. */
public final class ResourceListLogic {
    public static boolean matches(String name, String query) {
        return normalize(name).contains(normalize(query).strip());
    }
    private static String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
    }
    public static int toCollect(int required, int atBuilder, int inInventory) {
        return (int) Math.max(0L, (long) required - atBuilder - inInventory);
    }
    public static int clampOffset(int offset, int count, int visibleRows) {
        return Math.max(0, Math.min(offset, Math.max(0, count - Math.max(1, visibleRows))));
    }
    public static int pinnedWidth(int screenWidth) {
        return Math.min(210, Math.max(100, screenWidth / 3));
    }
    public static int pinnedPaperLeft(int width) {
        // Halve the visible edge gap, including the texture's transparent left margin.
        int transparent = (int) Math.ceil(width * 6.0 / 190);
        return Math.round((4 + transparent) / 2.0f) - transparent;
    }
    public static int paperContentBottom(int top, int height) {
        return top + (int) Math.floor(height * 235.0 / 244);
    }
    private ResourceListLogic() { }
}
