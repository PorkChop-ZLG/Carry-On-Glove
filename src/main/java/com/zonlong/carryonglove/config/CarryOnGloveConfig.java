package com.zonlong.carryonglove.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class CarryOnGloveConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue DISABLE_VANILLA_CARRY;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        DISABLE_VANILLA_CARRY = builder
                .comment("When true, picking up blocks and entities requires a held or equipped Carry On Glove.",
                        "When false, Carry On's original pickup controls also work without a glove.")
                .translation("carryon_glove.configuration.disableVanillaCarry")
                .define("disableVanillaCarry", true);
        SPEC = builder.build();
    }

    private CarryOnGloveConfig() {
    }

    public static boolean isVanillaCarryDisabled() {
        return !SPEC.isLoaded() || DISABLE_VANILLA_CARRY.get();
    }
}
