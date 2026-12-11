package dev.afana.minecoloniesbeauty.research;

/** Regular research progress is limited by assigned researchers, not the start limit. */
public record ResearchStaffing(int researchers, int capacity, int started) {
    public int active() { return Math.min(Math.max(0, researchers), Math.max(0, started)); }
    public int waiting() { return Math.max(0, started) - active(); }
    public String summary() {
        return "Researchers: " + researchers + "/" + capacity + "  Researches active: " + active() + "  waiting: " + waiting();
    }
}
