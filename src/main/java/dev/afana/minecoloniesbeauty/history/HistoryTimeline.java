package dev.afana.minecoloniesbeauty.history;
import java.util.*;
/** Day-based observations. Initial states never imply a known real start date. */
public final class HistoryTimeline {
    public record State(String job, String homeId, String home, boolean sick, int homeLevel) {
        public State(String job, String homeId, String home, boolean sick) {
            this(job,homeId,home,sick,legacyHomeLevel(home));
        }
    }
    private static int legacyHomeLevel(String home) {
        var match=java.util.regex.Pattern.compile("\\[level (\\d+); ").matcher(home);
        if(match.find())try{return Integer.parseInt(match.group(1));}catch(NumberFormatException ignored) { }
        return -1;
    }
    public record Entry(String kind, int start, int end, String text, boolean initial) { }
    public int started = -1;
    /** True only when recording was enabled when this citizen was created, never inferred for old saves. */
    public boolean recordedFromArrival;
    public boolean paused;
    public State state;
    public final List<Entry> entries = new ArrayList<>();
    public boolean observe(int day, State next) {
        day = Math.max(0,day);
        if (started < 0 || paused) {
            if (started < 0) started = day;
            else entries.add(new Entry("note",day,day,"Recording resumed; changes during the gap are unknown.",false));
            paused = false; state = next;
            entries.add(new Entry("job",day,-1,next.job(),true));
            entries.add(new Entry("home",day,day,"Home when recording started: " + next.home(),true));
            if (next.sick()) entries.add(new Entry("illness",day,-1,"Illness",true));
            return true;
        }
        if (state.equals(next)) return false;
        if (!state.job().equals(next.job())) {
            close("job",day); entries.add(new Entry("job",day,-1,next.job(),false));
        }
        if (!state.homeId().equals(next.homeId())) entries.add(new Entry("home",day,day,next.homeId().equals("none") ? "Became homeless" : "Moved to " + next.home(),false));
        else if (!next.homeId().equals("none") && state.homeLevel() >= 0 && next.homeLevel() > state.homeLevel())
            entries.add(new Entry("home_upgrade",day,day,"Home upgraded: " + next.home(),false));
        if (state.sick() != next.sick()) {
            if (next.sick()) entries.add(new Entry("illness",day,-1,"Illness",false)); else close("illness",day);
        }
        state = next; return true;
    }
    public boolean pause(int day) {
        if (started < 0 || paused) return false;
        close("job",day); close("illness",day); paused = true;
        entries.add(new Entry("note",day,day,"Recording paused. Interval ends mark the last observation, not a confirmed change.",false));
        return true;
    }
    private void close(String kind, int day) {
        for (int i = entries.size()-1; i >= 0; i--) {
            var e = entries.get(i);
            if (e.kind().equals(kind) && e.end() < 0) {
                entries.set(i,new Entry(e.kind(),e.start(),Math.max(e.start(),day),e.text(),e.initial())); return;
            }
        }
    }
}
