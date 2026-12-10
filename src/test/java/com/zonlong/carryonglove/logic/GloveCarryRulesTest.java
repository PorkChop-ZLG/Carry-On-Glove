package com.zonlong.carryonglove.logic;

import java.util.function.BooleanSupplier;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class GloveCarryRulesTest {
    private static final BooleanSupplier UNEXPECTED_CURIOS_LOOKUP =
            () -> fail("Curios should only be queried when sneaking with an empty main hand");

    @ParameterizedTest
    @CsvSource({"true, false, true", "false, true, true", "false, false, false", "true, true, true"})
    void allowsAnEmptyMainHandOrAGlove(boolean empty, boolean glove, boolean allowed) {
        assertEquals(allowed, GloveCarryRules.mainHandEmptyCheck(empty, glove));
    }

    @ParameterizedTest
    @CsvSource({"false, false", "false, true", "true, false", "true, true"})
    void holdingAGloveBypassesTheKeyGate(boolean originalKeyPressed, boolean sneaking) {
        assertTrue(GloveCarryRules.keyGate(originalKeyPressed, true, false, sneaking,
                UNEXPECTED_CURIOS_LOOKUP, true));
    }

    @ParameterizedTest
    @CsvSource({"true, true", "false, false"})
    void sneakingWithAnEmptyMainHandUsesTheEquippedGlove(boolean equipped, boolean allowed) {
        int[] queries = {0};
        assertEquals(allowed, GloveCarryRules.keyGate(false, false, true, true, () -> {
            queries[0]++;
            return equipped;
        }, true));
        assertEquals(1, queries[0]);
    }

    @ParameterizedTest
    @CsvSource({"true, false", "false, true", "false, false"})
    void skipsCuriosWhenNotSneakingOrHoldingAnotherItem(boolean empty, boolean sneaking) {
        assertFalse(GloveCarryRules.keyGate(false, false, empty, sneaking,
                UNEXPECTED_CURIOS_LOOKUP, true));
    }

    @ParameterizedTest
    @CsvSource({"false, false, false", "false, true, false", "true, false, true", "true, true, false"})
    void withoutAGlovePreservesTheOriginalKeyOnlyWhenEnabled(boolean originalKeyPressed,
            boolean disableVanilla, boolean allowed) {
        assertEquals(allowed, GloveCarryRules.keyGate(originalKeyPressed, false, true, true,
                () -> false, disableVanilla));
    }
}
