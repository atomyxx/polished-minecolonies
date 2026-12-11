package dev.afana.minecoloniesbeauty.research;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;

class MineGuardFireResistanceTest {
    private ClassNode read(String jar, String name) throws Exception {
        try (var zip = new ZipFile(jar)) {
            var node = new ClassNode();
            new ClassReader(zip.getInputStream(zip.getEntry(name + ".class"))).accept(node, 0);
            return node;
        }
    }

    @Test void nativeGuardJobsInheritOrDelegateToTheHook() throws Exception {
        String jar = System.getProperty("minecoloniesJar");
        String base = "com/minecolonies/core/colony/jobs/";
        var job = read(jar, base + "AbstractJob");
        assertTrue(job.methods.stream().anyMatch(m -> m.name.equals("ignoresDamage")
            && m.desc.equals("(Lnet/minecraft/world/damagesource/DamageSource;)Z")));
        try (var zip = new ZipFile(jar)) {
            for (var entry : zip.stream().filter(e -> e.getName().startsWith(base) && e.getName().endsWith(".class")).toList()) {
                var type = read(jar, entry.getName().replace(".class", ""));
                if (type.name.equals(base + "AbstractJobGuard") || type.superName.equals(base + "AbstractJobGuard")) {
                    for (var method : type.methods) if (method.name.equals("ignoresDamage")) {
                        boolean delegates = false;
                        for (var insn : method.instructions) {
                            if (insn instanceof MethodInsnNode call && call.name.equals("ignoresDamage")
                                && call.owner.equals(type.superName)
                                && call.getOpcode() == org.objectweb.asm.Opcodes.INVOKESPECIAL) delegates = true;
                        }
                        assertTrue(delegates, type.name + " must preserve the base immunity check");
                    }
                }
            }
        }
    }

    @Test void addonUsesBothNativeMinerResearchAndDamagePredicate() throws Exception {
        var mixin = read(System.getProperty("addonJar"), "dev/afana/minecoloniesbeauty/mixin/MineGuardFireResistanceMixin");
        var fields = new java.util.HashSet<String>();
        boolean mineTask = false;
        for (var method : mixin.methods) for (var instruction : method.instructions) {
            if (instruction instanceof FieldInsnNode field) fields.add(field.name);
            if (instruction instanceof LdcInsnNode literal
                && "com.minecolonies.core.guard.setting.patrol_mine".equals(literal.cst)) mineTask = true;
        }
        assertTrue(fields.contains("FIRE_RES"));
        assertTrue(fields.contains("FIRE_DAMAGE_PREDICATE"));
        assertTrue(fields.contains("MINE_GUARD_FIRE_RESISTANCE"));
        assertTrue(mineTask);
    }
}
