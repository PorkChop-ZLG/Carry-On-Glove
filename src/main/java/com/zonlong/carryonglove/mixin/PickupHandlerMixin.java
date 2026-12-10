package com.zonlong.carryonglove.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zonlong.carryonglove.CarryOnGlove;
import com.zonlong.carryonglove.compat.CuriosCompat;
import com.zonlong.carryonglove.config.CarryOnGloveConfig;
import com.zonlong.carryonglove.logic.GloveCarryRules;
import com.zonlong.carryonglove.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tschipp.carryon.common.carry.PickupHandler;

@Mixin(value = PickupHandler.class, remap = false)
abstract class PickupHandlerMixin {
    // Older Carry On builds check distance inside canCarryGeneral and take the pickup location.
    private static final String WITH_PICKUP_LOCATION =
            "canCarryGeneral(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/phys/Vec3;)Z";
    private static final String WITHOUT_PICKUP_LOCATION =
            "canCarryGeneral(Lnet/minecraft/server/level/ServerPlayer;)Z";

    @ModifyExpressionValue(method = {WITH_PICKUP_LOCATION, WITHOUT_PICKUP_LOCATION},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 0))
    private static boolean allowGloveInMainHand(boolean originalEmpty, @Local(argsOnly = true) ServerPlayer player) {
        return GloveCarryRules.mainHandEmptyCheck(originalEmpty,
                player.getMainHandItem().is(ModItems.CARRYON_GLOVE.get()));
    }

    @ModifyExpressionValue(method = {WITH_PICKUP_LOCATION, WITHOUT_PICKUP_LOCATION},
            at = @At(value = "INVOKE", target = "Ltschipp/carryon/common/carry/CarryOnData;isKeyPressed()Z"))
    private static boolean allowGlovePickup(boolean originalKeyPressed, @Local(argsOnly = true) ServerPlayer player) {
        ItemStack mainHand = player.getMainHandItem();
        return GloveCarryRules.keyGate(originalKeyPressed, mainHand.is(ModItems.CARRYON_GLOVE.get()),
                mainHand.isEmpty(), player.isShiftKeyDown(),
                () -> CarryOnGlove.CURIOS_LOADED && CuriosCompat.hasGloveInHandsSlot(player),
                CarryOnGloveConfig.isVanillaCarryDisabled());
    }
}
