package dev.afana.minecoloniesbeauty.history;

import java.util.*;

/** Display projection only: never deletes events from the saved journal. */
public final class HistoryPresentation {
    public record Day(int day, List<HistoryTimeline.Entry> entries) { }
    public static List<Day> groups(List<HistoryTimeline.Entry> entries) {
        return groups(entries, Integer.MAX_VALUE);
    }
    public static boolean unemployed(HistoryTimeline.Entry entry) {
        return entry.kind().equals("job") && entry.text().equalsIgnoreCase("Unemployed");
    }
    public static String jobLabel(String job) {
        String school=switch(job) {
            case "com.minecolonies.job.student" -> "block.minecolonies.blockhutlibrary";
            case "com.minecolonies.job.archertraining" -> "block.minecolonies.blockhutarchery";
            case "com.minecolonies.job.combattraining" -> "block.minecolonies.blockhutcombatacademy";
            default -> job.startsWith("Student at ") ? job.substring("Student at ".length()) : null;
        };
        if(school!=null)return "Became a student at "+school;
        if(job.equalsIgnoreCase("Unemployed"))return "Became unemployed";
        return job.equals("Child") ? job : "New Job: "+job;
    }
    public static List<Day> groups(List<HistoryTimeline.Entry> entries, int currentDay) {
        var days = new TreeMap<Integer,List<HistoryTimeline.Entry>>();
        for (var e : entries) {
            // Keep raw observations intact. Show unemployment only after a full day,
            // never as the initial state or an intermediate same-day reassignment.
            if (unemployed(e) && (e.initial() || e.start() >= currentDay || e.end() == e.start())) continue;
            days.computeIfAbsent(e.start(), d -> new ArrayList<>()).add(e);
        }
        var result = new ArrayList<Day>();
        for (var day : days.entrySet()) {
            var visible = new ArrayList<HistoryTimeline.Entry>();
            boolean laterHome = false;
            var events = day.getValue();
            for (int i=events.size()-1; i>=0; i--) {
                var e=events.get(i);
                boolean homeless=e.kind().equals("home") && (e.text().equals("Became homeless")
                    || e.text().equals("Home when recording started: no home")
                    || e.text().equals("Home: no home"));
                if (!homeless || !laterHome) visible.add(e);
                if (e.kind().equals("home") && !homeless) laterHome=true;
            }
            Collections.reverse(visible);
            if (!visible.isEmpty()) result.add(new Day(day.getKey(),List.copyOf(visible)));
        }
        return List.copyOf(result);
    }
    /** Keep days together where possible, retaining the existing 40-entry wire limit. */
    public static List<List<HistoryTimeline.Entry>> pages(List<HistoryTimeline.Entry> entries) {
        return pages(entries, Integer.MAX_VALUE);
    }
    public static List<List<HistoryTimeline.Entry>> pages(List<HistoryTimeline.Entry> entries, int currentDay) {
        var pages=new ArrayList<List<HistoryTimeline.Entry>>();
        var page=new ArrayList<HistoryTimeline.Entry>();
        for(var day:groups(entries,currentDay)) {
            if(!page.isEmpty() && page.size()+day.entries().size()>40) {
                pages.add(List.copyOf(page)); page.clear();
            }
            for(var e:day.entries()) {
                if(page.size()==40){pages.add(List.copyOf(page));page.clear();}
                page.add(e);
            }
        }
        if(!page.isEmpty() || pages.isEmpty()) pages.add(List.copyOf(page));
        return List.copyOf(pages);
    }
    private HistoryPresentation() { }
}
