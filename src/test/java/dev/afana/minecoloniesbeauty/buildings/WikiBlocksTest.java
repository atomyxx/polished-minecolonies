package dev.afana.minecoloniesbeauty.buildings;
import org.junit.jupiter.api.Test;
import java.nio.file.*;
import com.google.gson.JsonParser;
import static org.junit.jupiter.api.Assertions.*;
class WikiBlocksTest {
    @Test void separatesTableExplanationAndFollowingText() {
        var blocks=WikiBlocks.parse("Intro one.\n\nIntro two.\n\nExplanation:\nOre    |    Level\nIron    |    16\nAfter table.");
        assertEquals(5,blocks.size());assertEquals("Explanation:",blocks.get(2).text());
        assertTrue(blocks.get(3).table());assertEquals("16",blocks.get(3).rows().get(1).get(1));
        assertEquals("After table.",blocks.get(4).text());
    }
    @Test void bundledTablesHaveConsistentColumnsAndMinerKeepsCaption() throws Exception {
        var data=JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/polishedminecolonies/wiki/introductions.json"))).getAsJsonObject();
        for(var entry:data.entrySet())for(var block:WikiBlocks.parse(entry.getValue().getAsString()))if(block.table()) {
            assertTrue(block.rows().size()>1,entry.getKey());
            int columns=block.rows().get(0).size();
            for(var row:block.rows())assertEquals(columns,row.size(),entry.getKey());
        }
        var miner=WikiBlocks.parse(data.get("miner").getAsString());
        int first=java.util.stream.IntStream.range(0,miner.size()).filter(i->miner.get(i).table()).findFirst().orElseThrow();
        assertEquals("These mining levels are based on the ores you can find there most:",miner.get(first-1).text());
        assertEquals(2,miner.stream().filter(WikiBlocks.Block::table).count());
    }
}
