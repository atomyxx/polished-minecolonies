package dev.afana.minecoloniesbeauty.migration;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;
import java.util.Set;
import java.util.zip.ZipFile;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;

class IdentityContractTest {
    @Test void everyPackagedSubscriberUsesTheMigratedModId() throws Exception {
        int subscribers = 0;
        try (var jar = new ZipFile(System.getProperty("addonJar"))) {
            for (var entry : jar.stream().filter(e -> e.getName().startsWith("dev/afana/minecoloniesbeauty/")
                && e.getName().endsWith(".class")).toList()) {
                var node = new ClassNode();
                new ClassReader(jar.getInputStream(entry)).accept(node, ClassReader.SKIP_CODE);
                if (node.visibleAnnotations == null) continue;
                for (var annotation : node.visibleAnnotations) {
                    if (!annotation.desc.equals("Lnet/minecraftforge/fml/common/Mod$EventBusSubscriber;")) continue;
                    int index = annotation.values.indexOf("modid");
                    assertTrue(index >= 0, entry.getName());
                    assertEquals("polishedminecolonies", annotation.values.get(index + 1), entry.getName());
                    subscribers++;
                }
            }
        }
        assertTrue(subscribers > 10, "Missing subscriber coverage");
    }

    @Test void newResourcesExistAndLegacyStorageNamesRemain() throws Exception {
        try (var jar = new ZipFile(System.getProperty("addonJar"))) {
            assertNotNull(jar.getEntry("assets/polishedminecolonies/gui/composter.xml"));
            assertNotNull(jar.getEntry("assets/polishedminecolonies/wiki/NOTICE.txt"));
            assertNotNull(jar.getEntry("data/polishedminecolonies/recipes/colony_map_2.json"));
            assertFalse(jar.stream().anyMatch(e -> e.getName().startsWith("assets/minecoloniesbeauty/")
                || e.getName().startsWith("data/minecoloniesbeauty/")));
            for (String[] spec : new String[][]{
                {"mixin/ComposterBuildingMixin", "minecoloniesbeauty_stock"},
                {"mixin/CrusherBuildingMixin", "minecoloniesbeauty_crusher"},
                {"composter/StockSaveFormat", "minecoloniesbeauty_override"},
                {"history/HistoryStore", "minecoloniesbeauty_citizen_history"}}) {
                var node = new ClassNode();
                new ClassReader(jar.getInputStream(jar.getEntry("dev/afana/minecoloniesbeauty/" + spec[0] + ".class"))).accept(node, 0);
                boolean legacy = false;
                for (var method : node.methods) for (var instruction : method.instructions) {
                    if (instruction instanceof LdcInsnNode constant) {
                        if (spec[1].equals(constant.cst)) legacy = true;
                        assertNotEquals(spec[1].replace("minecoloniesbeauty_", "polishedminecolonies_"), constant.cst);
                    }
                }
                assertTrue(legacy, spec[0]);
            }
            String language = new String(jar.getInputStream(jar.getEntry("assets/polishedminecolonies/lang/en_us.json")).readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(language.contains("key.categories.polishedminecolonies"));
            assertFalse(language.contains("key.categories.minecoloniesbeauty"));
        }
    }
}
