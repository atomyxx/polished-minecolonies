package dev.afana.minecoloniesbeauty.warehouse;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;

class SsnContractTest {
    @Test void packagedRedirectsSelectExactlyOneLookupInTheCorrectConstructor() throws Exception {
        var target = new ClassNode();
        new ClassReader(read("block/inventory/ContainerNetworkInventory")).accept(target, 0);
        var mixin = new ClassNode();
        try (var jar = new ZipFile(System.getProperty("addonJar"))) {
            new ClassReader(jar.getInputStream(jar.getEntry("dev/afana/minecoloniesbeauty/mixin/SsnInventoryMixin.class")))
                .accept(mixin, 0);
        }
        int hits = 0, handlers = 0;
        for (var handler : mixin.methods) {
            if (handler.visibleAnnotations == null) continue;
            for (var annotation : handler.visibleAnnotations) {
                if (!annotation.desc.equals("Lorg/spongepowered/asm/mixin/injection/Redirect;")) continue;
                handlers++;
                @SuppressWarnings("unchecked") var selectors = (List<String>) value(annotation, "method");
                var at = (AnnotationNode) value(annotation, "at");
                String invocation = (String) value(at, "target");
                for (String selector : selectors) {
                    assertTrue(selector.startsWith("<init>(Lnet/minecraft/world/inventory/MenuType;"),
                        "A bare <init> can select the delegating constructor rather than the world lookup");
                    var constructors = target.methods.stream().filter(m -> (m.name + m.desc).equals(selector)).toList();
                    assertEquals(1, constructors.size());
                    for (var instruction : constructors.get(0).instructions) {
                        if (instruction instanceof MethodInsnNode call
                            && invocation.equals("L" + call.owner + ";" + call.name + call.desc)) hits++;
                    }
                }
            }
        }
        assertEquals(2, handlers);
        assertEquals(1, hits, "Exactly one redirect must match the production SSN bytecode");
    }
    private static Object value(AnnotationNode annotation, String key) {
        int index = annotation.values.indexOf(key);
        assertTrue(index >= 0, key);
        return annotation.values.get(index + 1);
    }
    private static byte[] read(String type) throws Exception {
        try (var jar = new ZipFile(System.getProperty("ssnJar"))) {
            return jar.getInputStream(jar.getEntry("com/lothrazar/storagenetwork/" + type + ".class")).readAllBytes();
        }
    }
    @Test void inventoryConstructorHasExactlyOneWorldLookupToReplace() throws Exception {
        List<String> lookups = new ArrayList<>();
        new ClassReader(read("block/inventory/ContainerNetworkInventory")).accept(new ClassVisitor(Opcodes.ASM9) {
            @Override public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                return new MethodVisitor(Opcodes.ASM9) {
                    @Override public void visitMethodInsn(int opcode, String owner, String method, String descriptor, boolean itf) {
                        if (name.equals("<init>") && owner.equals("net/minecraft/world/level/Level")
                            && descriptor.equals("(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;")) lookups.add(method);
                    }
                };
            }
        }, 0);
        assertEquals(List.of("getBlockEntity"), lookups);
    }
    @Test void nativeRequestsResolveRootFromOpenMenuRatherThanWorldPosition() throws Exception {
        for (String type : List.of("RequestMessage", "InsertMessage")) {
            List<String> roots = new ArrayList<>();
            new ClassReader(read("network/" + type)).accept(new ClassVisitor(Opcodes.ASM9) {
                @Override public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                    return new MethodVisitor(Opcodes.ASM9) {
                        @Override public void visitMethodInsn(int opcode, String owner, String method, String descriptor, boolean itf) {
                            if (method.equals("getTileMain")) roots.add(owner);
                        }
                    };
                }
            }, 0);
            assertFalse(roots.isEmpty(), type);
            assertTrue(roots.stream().allMatch(owner -> owner.endsWith("/ContainerNetwork")), type);
        }
    }
}


