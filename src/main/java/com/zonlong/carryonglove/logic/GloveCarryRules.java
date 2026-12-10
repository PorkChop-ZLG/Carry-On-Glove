package com.zonlong.carryonglove.logic;

import java.util.function.BooleanSupplier;

public final class GloveCarryRules {
    private GloveCarryRules() {
    }

    public static boolean mainHandEmptyCheck(boolean originalEmpty, boolean mainIsGlove) {
        return originalEmpty || mainIsGlove;
    }

    public static boolean keyGate(boolean originalKeyPressed, boolean mainIsGlove, boolean mainEmpty,
            boolean sneaking, BooleanSupplier curiosGlove, boolean disableVanilla) {
        return mainIsGlove
                || (mainEmpty && sneaking && curiosGlove.getAsBoolean())
                || (!disableVanilla && originalKeyPressed);
    }
}
