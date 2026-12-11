package dev.afana.minecoloniesbeauty.composter;

import java.util.Map;

/** Persisted on each composter building, never globally across colonies. Keys are item registry IDs. */
public interface ComposterStock {
    Map<String, Integer> beautyStock();
}
