package dev.afana.minecoloniesbeauty.release;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.*;

/** Checks published dependency bytecode without loading Minecraft classes. */
class PublishedMixinTargetsTest {
    @Test void registeredDependencyInjectionsHaveProductionTargets() throws Exception {
        var dependencies = new ArrayList<ZipFile>();
        try (var addon = new ZipFile(System.getProperty("addonJar"))) {
            for (String id : List.of("minecolonies", "blockui", "structurize", "ssn")) {
                dependencies.add(new ZipFile(System.getProperty(id + "Jar")));
            }
            var config = JsonParser.parseString(new String(addon.getInputStream(
                addon.getEntry("minecoloniesbeauty.mixins.json")).readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
            int checked = 0;
            var excluded = new HashSet<String>();
            for (String section : List.of("mixins", "client")) {
                for (var entry : config.getAsJsonArray(section)) {
                    String name = entry.getAsString();
                    var mixin = read(addon, config.get("package").getAsString().replace('.', '/') + "/" + name);
                    var metadata = annotations(mixin.visibleAnnotations, mixin.invisibleAnnotations).stream()
                        .filter(a -> a.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;")).findFirst().orElseThrow();
                    var targets = new ArrayList<String>();
                    for (Object type : list(value(metadata, "value", List.of()))) targets.add(((Type) type).getInternalName());
                    for (Object type : list(value(metadata, "targets", List.of()))) targets.add(type.toString().replace('.', '/'));
                    assertFalse(targets.isEmpty(), name);
                    for (String targetName : targets) {
                        if (targetName.equals("net/minecraft/world/level/block/FenceGateBlock") || targetName.equals("net/minecraft/server/MinecraftServer")) {
                            excluded.add(name);
                            continue; // Vanilla SRG bytecode is not supplied by baseline mod artifacts.
                        }
                        ClassNode target = null;
                        if (targetName.equals("net/minecraft/world/item/CreativeModeTab$ItemDisplayParameters")) {
                            // Vanilla is on the test classpath, outside the four dependency JARs.
                            target = new ClassNode();
                            try (var input = getClass().getResourceAsStream("/" + targetName + ".class")) {
                                assertNotNull(input, targetName);
                                new ClassReader(input).accept(target, 0);
                            }
                        }
                        for (var dependency : dependencies) {
                            if (dependency.getEntry(targetName + ".class") != null) target = read(dependency, targetName);
                        }
                        assertNotNull(target, name + " missing published target " + targetName);
                        for (var hook : mixin.methods) {
                            for (var annotation : annotations(hook.visibleAnnotations, hook.invisibleAnnotations)) {
                                if (!annotation.desc.startsWith("Lorg/spongepowered/asm/mixin/injection/")) continue;
                                Object selectorsValue = value(annotation, "method", null);
                                if (selectorsValue == null) continue;
                                var selectors = list(selectorsValue);
                                var methods = target.methods.stream().filter(m -> selectors.stream()
                                    .anyMatch(s -> matches(s.toString(), m))).toList();
                                String context = name + "." + hook.name + " -> " + targetName;
                                assertFalse(methods.isEmpty(), context + " has no production method for " + selectors);
                                checked++;
                                int require = (int) value(annotation, "require", 1);
                                if (require == 0) continue; // Optional mapped/SRG alternatives have separate contracts.
                                Object atValue = value(annotation, "at", List.of());
                                for (Object rawAt : atValue instanceof List<?> ? list(atValue) : List.of(atValue)) {
                                    var at = (AnnotationNode) rawAt;
                                    if (!value(at, "value", "").equals("INVOKE")) continue;
                                    String invocation = (String) value(at, "target", "");
                                    int ordinal = (int) value(at, "ordinal", -1);
                                    int hits = 0;
                                    for (var method : methods) {
                                        int calls = 0;
                                        for (var instruction : method.instructions) {
                                            if (instruction instanceof MethodInsnNode call && invocation.equals(
                                                "L" + call.owner + ";" + call.name + call.desc)) calls++;
                                        }
                                        hits += ordinal < 0 ? calls : (calls > ordinal ? 1 : 0);
                                    }
                                    assertTrue(hits >= require, context + " missing required invocation " + invocation);
                                }
                            }
                        }
                    }
                }
            }
            assertEquals(Set.of("HerderFenceCollisionMixin", "ServerConfigMigrationMixin"), excluded);
            assertTrue(checked > 40, "Unexpectedly incomplete injection coverage: " + checked);
            System.out.println("Published dependency injection handlers checked: " + checked);
        } finally {
            for (var dependency : dependencies) dependency.close();
        }
    }

    private static boolean matches(String selector, MethodNode method) {
        int descriptor = selector.indexOf('(');
        return descriptor < 0 ? selector.equals(method.name)
            : selector.substring(0, descriptor).equals(method.name) && selector.substring(descriptor).equals(method.desc);
    }

    private static ClassNode read(ZipFile jar, String name) throws Exception {
        var node = new ClassNode();
        try (var stream = jar.getInputStream(jar.getEntry(name + ".class"))) {
            new ClassReader(stream).accept(node, 0);
        }
        return node;
    }

    private static List<?> list(Object value) { return (List<?>) value; }

    private static Object value(AnnotationNode annotation, String key, Object fallback) {
        if (annotation.values != null) {
            for (int i = 0; i < annotation.values.size(); i += 2) {
                if (annotation.values.get(i).equals(key)) return annotation.values.get(i + 1);
            }
        }
        return fallback;
    }

    private static List<AnnotationNode> annotations(List<AnnotationNode> visible, List<AnnotationNode> invisible) {
        var result = new ArrayList<AnnotationNode>();
        if (visible != null) result.addAll(visible);
        if (invisible != null) result.addAll(invisible);
        return result;
    }
}
