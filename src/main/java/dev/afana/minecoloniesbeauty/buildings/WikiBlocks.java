package dev.afana.minecoloniesbeauty.buildings;

import java.util.*;

/** Structured display of the bundled, expanded wiki introductions. */
public final class WikiBlocks {
    public record Block(String text, List<List<String>> rows) {
        public boolean table() { return !rows.isEmpty(); }
    }
    public static List<Block> parse(String text) {
        var blocks=new ArrayList<Block>();
        var paragraph=new ArrayList<String>();
        var rows=new ArrayList<List<String>>();
        for(String line:text.split("\\R",-1)) {
            if(line.contains("    |    ")) {
                flushText(blocks,paragraph);
                rows.add(Arrays.stream(line.split("\\|",-1)).map(String::strip).toList());
            } else {
                if(!rows.isEmpty()){blocks.add(new Block("",List.copyOf(rows)));rows.clear();}
                if(line.isBlank())flushText(blocks,paragraph);else paragraph.add(line);
            }
        }
        flushText(blocks,paragraph);
        if(!rows.isEmpty())blocks.add(new Block("",List.copyOf(rows)));
        return List.copyOf(blocks);
    }
    private static void flushText(List<Block> blocks,List<String> lines) {
        if(!lines.isEmpty()){blocks.add(new Block(String.join("\n",lines),List.of()));lines.clear();}
    }
    private WikiBlocks() { }
}
