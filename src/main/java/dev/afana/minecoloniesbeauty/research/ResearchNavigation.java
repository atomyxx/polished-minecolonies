package dev.afana.minecoloniesbeauty.research;

import java.util.Locale;

public final class ResearchNavigation {
    public static double minimumZoom(String branch, int width, int height, int contentWidth, int contentHeight) {
        return branch.toLowerCase(Locale.ROOT).contains("unlock") ? fit(width, height, contentWidth, contentHeight) : 0.29;
    }
    public static boolean matches(String text, String query) {
        String normalized = text.toLowerCase(Locale.ROOT);
        for (String word : query.toLowerCase(Locale.ROOT).trim().split("\\s+")) if (!normalized.contains(word)) return false;
        return true;
    }
    public static double fit(int viewportWidth, int viewportHeight, int contentWidth, int contentHeight) {
        return Math.max(0.01, Math.min(1.0, Math.min((double) Math.max(1, viewportWidth - 12) / Math.max(1, contentWidth),
            (double) Math.max(1, viewportHeight - 12) / Math.max(1, contentHeight))));
    }
    public static int nextIndex(int current, int direction, int count) { return count == 0 ? -1 : Math.floorMod(current + direction, count); }
    public static int columnWidth(int left, int contentRight) { return Math.max(0, Math.min(215, contentRight - left)); }
    private ResearchNavigation() { }
}

