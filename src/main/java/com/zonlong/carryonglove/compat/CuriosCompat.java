package com.zonlong.carryonglove.compat;

import com.zonlong.carryonglove.registry.ModItems;
import net.minecraft.world.entity.player.Player;
import top.theillusivec4.curios.api.CuriosApi;

public final class CuriosCompat {
    private CuriosCompat() {
    }

    public static boolean hasGloveInHandsSlot(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .map(inventory -> inventory.findCurios("hands").stream()
                        .anyMatch(result -> result.stack().is(ModItems.CARRYON_GLOVE.get())))
                .orElse(false);
    }
}
