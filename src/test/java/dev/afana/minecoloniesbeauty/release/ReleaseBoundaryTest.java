package dev.afana.minecoloniesbeauty.release;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;
class ReleaseBoundaryTest {
    @Test void distributionIncludesLicenseNoticesAndBuildableSourceInputs() throws Exception {
        assertEquals("polished-minecolonies-" + System.getProperty("addonVersion") + "-mc1.21.1-neoforge-source.zip",
            java.nio.file.Path.of(System.getProperty("releaseSourceZip")).getFileName().toString());
        try (var jar = new ZipFile(System.getProperty("addonJar"));
             var source = new ZipFile(System.getProperty("releaseSourceZip"))) {
            for (String name : List.of("LICENSE", "NOTICE")) {
                assertNotNull(jar.getEntry(name), name);
                assertNotNull(source.getEntry(name), name);
                assertArrayEquals(source.getInputStream(source.getEntry(name)).readAllBytes(),
                    jar.getInputStream(jar.getEntry(name)).readAllBytes());
            }
            String metadata = new String(jar.getInputStream(jar.getEntry("META-INF/neoforge.mods.toml")).readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            assertTrue(metadata.contains("license=\"GPL-3.0-only\""));
            for (String name : List.of("build.gradle", "settings.gradle", "gradle.properties", "gradlew", "gradlew.bat", ".gitattributes", ".gitignore",
                "gradle/wrapper/gradle-wrapper.jar", "gradle/wrapper/gradle-wrapper.properties", "gradle/baseline-mods.json",
                "legal/GRADLE-LICENSE.txt", "legal/GRADLE-NOTICE.txt", "tools/wiki/build.cjs", "tools/wiki/lookups.json",
                "src/main/java/dev/afana/minecoloniesbeauty/BeautyAddon.java",
                "src/main/resources/assets/polishedminecolonies/wiki/NOTICE.txt",
                "src/main/resources/assets/polishedminecolonies/wiki/LICENSE.txt")) assertNotNull(source.getEntry(name), name);
            long wikiSources = source.stream().filter(e -> e.getName().startsWith("src/main/resources/assets/polishedminecolonies/wiki/source/")
                && e.getName().endsWith(".mdoc")).count();
            assertEquals(51, wikiSources);
            assertTrue(source.stream().noneMatch(e -> e.getName().matches("(?:\\.tools|\\.gradle[^/]*|run|build|logs|\\.git)/.*")));
            assertTrue(source.stream().noneMatch(e -> e.getName().startsWith("docs/release-audit/")
                || e.getName().startsWith("docs/RELEASE-") || e.getName().equals("docs/WIKI-PUBLISHING.md")
                || e.getName().equals("docs/development/RUNTIME-PROBES.md")));
            assertTrue(source.stream().filter(e -> e.getName().endsWith(".jar"))
                .allMatch(e -> e.getName().equals("gradle/wrapper/gradle-wrapper.jar")));
        }
    }
    @Test void runtimeProbesAreNeverBundledInPublicJar() throws Exception {
        try (var jar = new ZipFile(System.getProperty("addonJar"))) {
            assertFalse(jar.stream().anyMatch(entry -> entry.getName().startsWith("dev/afana/beautytests/")));
            assertFalse(jar.stream().anyMatch(entry -> entry.getName().startsWith("dev/afana/beautyloginprobe/")));
            String metadata = new String(jar.getInputStream(jar.getEntry("META-INF/neoforge.mods.toml")).readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            assertFalse(metadata.contains("beautytests"));
            assertFalse(metadata.contains("beautyloginprobe"));
        }
    }
    @Test void packagedVersionMatchesBuildAndIdentityIsUnchanged() throws Exception {
        assertEquals("polished-minecolonies-" + System.getProperty("addonVersion") + "-mc1.21.1-neoforge.jar",
            java.nio.file.Path.of(System.getProperty("addonJar")).getFileName().toString());
        try(var jar=new ZipFile(System.getProperty("addonJar"))) {
            String metadata=new String(jar.getInputStream(jar.getEntry("META-INF/neoforge.mods.toml")).readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);
            assertTrue(metadata.contains("version=\""+System.getProperty("addonVersion")+"\""));
            assertFalse(metadata.contains("${modVersion}"));
            assertTrue(metadata.contains("modId=\"polishedminecolonies\""));
            assertTrue(metadata.contains("versionRange=\"[1.1.1420-1.21.1,1.1.1445-1.21.1-snapshot]\""));
        }
    }
    private MethodNode hook(String type,String method) throws Exception {
        try(var jar=new ZipFile(System.getProperty("addonJar"))) {
            var node=new ClassNode();new ClassReader(jar.getInputStream(jar.getEntry("dev/afana/minecoloniesbeauty/mixin/"+type+".class"))).accept(node,0);
            return node.methods.stream().filter(m->m.name.equals(method)).findFirst().orElseThrow();
        }
    }
    @Test void pendingReserveHookTargetsNativeGetterAndSaveKeepsRawOverride() throws Exception {
        try (var jar = new ZipFile(System.getProperty("minecoloniesJar"))) {
            var node = new ClassNode();
            new ClassReader(jar.getInputStream(jar.getEntry("com/minecolonies/api/colony/requestsystem/requestable/StackList.class"))).accept(node, 0);
            assertTrue(node.methods.stream().anyMatch(m -> m.name.equals("getLeftOver") && m.desc.equals("()I")));
        }
        var save = hook("SafeStockRequestMixin", "beauty$save");
        boolean raw = false;
        for (var instruction : save.instructions) {
            if (instruction instanceof FieldInsnNode field && field.name.equals("leftOver")) raw = true;
            if (instruction instanceof MethodInsnNode call) assertNotEquals("getLeftOver", call.name,
                "Saving while disabled must not overwrite the stored override with the effective fallback");
        }
        assertTrue(raw);
    }
    @Test void visitorAndWarehouseHooksCheckServerPolicyBeforeTheirWork() throws Exception {
        for(String[] spec:new String[][]{{"VisitorSyncMixin","beauty$sendRemoval","TAVERN_GUEST_SYNC"},{"VisitorSyncMixin","beauty$sendEmptySnapshot","TAVERN_GUEST_SYNC"},{"WarehouseSortEquipmentMixin","beauty$protectEquipment","WAREHOUSE_INVENTORY"}}) {
            var method=hook(spec[0],spec[1]);
            FieldInsnNode first=null;boolean branch=false;
            for(var instruction:method.instructions) {
                if(first==null && instruction instanceof FieldInsnNode f)first=f;
                if(instruction instanceof JumpInsnNode)branch=true;
            }
            assertNotNull(first);assertEquals(spec[2],first.name);assertTrue(branch);
        }
    }
    @Test void sharedUiHooksRetainSeparateOwnerFlags() throws Exception {
        var tooltip=hook("ListTooltipLifecycleMixin","beauty$discardDetachedSource");
        var fields=new HashSet<String>();for(var insn:tooltip.instructions)if(insn instanceof FieldInsnNode f)fields.add(f.name);
        assertTrue(fields.containsAll(List.of("RESOURCE_SCROLL","DINING_MENU","STUDENTS","MINIMUM_STOCK")));
        var nav=hook("CitizenNavigationMixin","beauty$tabs");fields.clear();for(var insn:nav.instructions)if(insn instanceof FieldInsnNode f)fields.add(f.name);
        assertTrue(fields.containsAll(List.of("CITIZEN_MENU","CITIZEN_HISTORY")));
    }
}
