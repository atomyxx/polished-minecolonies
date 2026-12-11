package dev.afana.minecoloniesbeauty.crusher;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CrusherPolicyTest {
    private static final String RECIPE = "a".repeat(64);
    @Test void blankInheritsAndExplicitZeroOverridesGeneral() {
        var policy = new CrusherPolicy(); policy.general = 128;
        assertFalse(policy.rule(RECIPE).enabled()); assertEquals(128, policy.reserve(RECIPE));
        policy.rules.put(RECIPE, new CrusherPolicy.Rule(true, 0)); assertEquals(0, policy.reserve(RECIPE));
        policy.rules.put(RECIPE, new CrusherPolicy.Rule(true, -1)); assertEquals(128, policy.reserve(RECIPE));
        policy.general = 64; assertEquals(64, policy.reserve(RECIPE));
    }
    @Test void allOffAndIndividualValuesSurviveReloadWithoutReinitialization() {
        var before = new CrusherPolicy(); before.initialized = true; before.general = 128;
        before.rules.put(RECIPE, new CrusherPolicy.Rule(false, 256));
        var after = new CrusherPolicy(); after.load(before.save());
        assertTrue(after.initialized); assertFalse(after.rule(RECIPE).enabled());
        assertEquals(256, after.reserve(RECIPE)); assertEquals(128, after.general);
        after.rules.put(RECIPE, new CrusherPolicy.Rule(true, after.rule(RECIPE).reserve()));
        assertEquals(256, after.reserve(RECIPE));
    }
    @Test void malformedSavedRulesAreIgnoredAndGeneralIsBounded() {
        var tag = new CompoundTag(); tag.putInt("general", Integer.MAX_VALUE);
        var rules = new CompoundTag(); var invalid = new CompoundTag(); invalid.putInt("reserve", -3);
        rules.put(RECIPE, invalid); rules.put("invalid-id", new CompoundTag()); tag.put("recipes", rules);
        var policy = new CrusherPolicy(); policy.load(tag);
        assertEquals(1_000_000, policy.general); assertTrue(policy.rules.isEmpty());
    }
    @Test void requestNeverExceedsSurplusAndUsesWholeBatches() {
        assertEquals(0, CrusherAmounts.requestCount(1, 2));
        assertEquals(2, CrusherAmounts.requestCount(3, 2));
        assertEquals(63, CrusherAmounts.requestCount(100, 3));
        assertEquals(64, CrusherAmounts.requestCount(Integer.MAX_VALUE, 2));
        assertEquals(0, CrusherAmounts.requestCount(-1, 2));
        assertEquals(0, CrusherAmounts.requestCount(64, 0));
    }
    @Test void locallyProducedInputsCannotBypassInheritedGeneralReserve() {
        var policy = new CrusherPolicy(); policy.general = 128;
        policy.rules.put(RECIPE, new CrusherPolicy.Rule(true, -1));
        assertFalse(dev.afana.minecoloniesbeauty.composter.StockRules.mayProcessLocal(0, policy.reserve(RECIPE)));
        assertFalse(dev.afana.minecoloniesbeauty.composter.StockRules.mayProcessLocal(127, policy.reserve(RECIPE)));
        assertTrue(dev.afana.minecoloniesbeauty.composter.StockRules.mayProcessLocal(128, policy.reserve(RECIPE)));
        assertTrue(dev.afana.minecoloniesbeauty.composter.StockRules.mayProcessLocal(200, policy.reserve(RECIPE)));
    }
    @Test void individualReserveAppliesToDeliveredInputsAndBlankRestoresGeneral() {
        var policy = new CrusherPolicy(); policy.general = 64;
        policy.rules.put(RECIPE, new CrusherPolicy.Rule(true, 256));
        assertFalse(dev.afana.minecoloniesbeauty.composter.StockRules.mayProcessLocal(64, policy.reserve(RECIPE)));
        assertTrue(dev.afana.minecoloniesbeauty.composter.StockRules.mayProcessLocal(256, policy.reserve(RECIPE)));
        policy.rules.put(RECIPE, new CrusherPolicy.Rule(true, -1));
        assertTrue(dev.afana.minecoloniesbeauty.composter.StockRules.mayProcessLocal(64, policy.reserve(RECIPE)));
        policy.general = 128;
        assertFalse(dev.afana.minecoloniesbeauty.composter.StockRules.mayProcessLocal(64, policy.reserve(RECIPE)));
    }
    @Test void explicitZeroStillAllowsUnrestrictedProcessingOfLocalInputs() {
        var policy = new CrusherPolicy(); policy.general = 512;
        policy.rules.put(RECIPE, new CrusherPolicy.Rule(true, 0));
        assertTrue(dev.afana.minecoloniesbeauty.composter.StockRules.mayProcessLocal(0, policy.reserve(RECIPE)));
    }
}
