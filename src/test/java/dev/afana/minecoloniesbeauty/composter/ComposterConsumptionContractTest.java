package dev.afana.minecoloniesbeauty.composter;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;
import java.util.List;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;

class ComposterConsumptionContractTest {
    private ClassNode read(String jar, String name) throws Exception {
        try (var zip = new ZipFile(jar)) {
            var node = new ClassNode();
            new ClassReader(zip.getInputStream(zip.getEntry(name + ".class"))).accept(node, 0);
            return node;
        }
    }
    private Object value(AnnotationNode annotation, String key) {
        if (annotation.values == null) return null;
        int index = annotation.values.indexOf(key);
        return index < 0 ? null : annotation.values.get(index + 1);
    }
    @Test void selectionAndFinalBarrelCheckMatchProductionInvocations() throws Exception {
        var target = read(System.getProperty("minecoloniesJar"), "com/minecolonies/core/entity/ai/workers/production/agriculture/EntityAIWorkComposter");
        var mixin = read(System.getProperty("addonJar"), "dev/afana/minecoloniesbeauty/mixin/ComposterAiMixin");
        int checked = 0;
        for (var method : mixin.methods) if (method.visibleAnnotations != null) for (var annotation : method.visibleAnnotations) {
            Object atValue = value(annotation, "at");
            if (atValue == null) continue;
            var at = (AnnotationNode) (atValue instanceof List<?> list ? list.get(0) : atValue);
            String invoke = (String) value(at, "target");
            if (invoke == null) continue;
            var names = (List<?>) value(annotation, "method");
            int hits = 0;
            for (var nativeMethod : target.methods) if (names.contains(nativeMethod.name))
                for (var instruction : nativeMethod.instructions) if (instruction instanceof MethodInsnNode call
                    && invoke.equals("L" + call.owner + ";" + call.name + call.desc)) hits++;
            int expected = value(annotation, "require") instanceof Integer required ? required.intValue() : 1;
            assertEquals(expected, hits, method.name);
            checked++;
        }
        assertEquals(5, checked);
    }
    @Test void generalAndPerItemReservesBothGateLocalConsumption() {
        assertFalse(StockRules.mayProcessLocal(10, StockRules.effective(-1, 64)));
        assertTrue(StockRules.mayProcessLocal(64, StockRules.effective(-1, 64)));
        assertFalse(StockRules.mayProcessLocal(64, StockRules.effective(128, 64)));
        assertTrue(StockRules.mayProcessLocal(10, StockRules.effective(10, 64)));
        assertTrue(StockRules.mayProcessLocal(0, StockRules.effective(0, 64)));
    }
}
