package dev.afana.minecoloniesbeauty.client.buildings;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
final class BuildingWiki {
    private static final JsonObject INTRODUCTIONS=load();
    private static JsonObject load(){
        try(var stream=BuildingWiki.class.getResourceAsStream("/assets/polishedminecolonies/wiki/introductions.json")){
            if(stream==null)return new JsonObject();
            return JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
        }catch(Exception ex){com.mojang.logging.LogUtils.getLogger().warn("Cannot load building introductions",ex);return new JsonObject();}
    }
    static String introduction(String id){return INTRODUCTIONS.has(id)?INTRODUCTIONS.get(id).getAsString():"No introduction is available for this building in the official wiki.";}
    private static final java.util.Map<String,java.util.List<dev.afana.minecoloniesbeauty.buildings.WikiBlocks.Block>> BLOCKS=new java.util.HashMap<>();
    static java.util.List<dev.afana.minecoloniesbeauty.buildings.WikiBlocks.Block> blocks(String id) {
        return BLOCKS.computeIfAbsent(id,key->dev.afana.minecoloniesbeauty.buildings.WikiBlocks.parse(introduction(key)));
    }
    private BuildingWiki(){}
}
