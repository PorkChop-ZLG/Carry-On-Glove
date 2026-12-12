package com.zonlong.carryonglove.compat;

import java.util.List;

import com.zonlong.carryonglove.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

public final class CuriosCompat {
    private CuriosCompat() {
    }

    public static void registerGlove() {
        CuriosApi.registerCurio(ModItems.CARRYON_GLOVE.get(), new ICurioItem() {
            @Override
            public List<Component> getAttributesTooltip(List<Component> lines, Item.TooltipContext context,
                                                        ItemStack stack) {
                lines.add(Component.empty());
                lines.add(Component.translatable("item.carryon_glove.carryon_glove.tooltip.hands")
                        .withStyle(ChatFormatting.GOLD));
                lines.add(Component.translatable("item.carryon_glove.carryon_glove.tooltip.equipped")
                        .withStyle(ChatFormatting.BLUE));
                return lines;
            }
        });
    }

    public static boolean hasVisibleGlove(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .flatMap(inventory -> inventory.getStacksHandler("hands"))
                .map(CuriosCompat::hasVisibleGlove)
                .orElse(false);
    }

    private static boolean hasVisibleGlove(ICurioStacksHandler hands) {
        var equipped = hands.getStacks();
        var cosmetics = hands.getCosmeticStacks();
        var visible = hands.getRenders();
        for (int i = 0; i < equipped.getSlots(); i++) {
            // Curios gives a cosmetic stack priority over the functional slot's toggle.
            ItemStack stack = cosmetics.getStackInSlot(i);
            if (stack.isEmpty() && i < visible.size() && visible.get(i)) {
                stack = equipped.getStackInSlot(i);
            }
            if (stack.is(ModItems.CARRYON_GLOVE.get())) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasGloveInHandsSlot(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .map(inventory -> inventory.findCurios("hands").stream()
                        .anyMatch(result -> result.stack().is(ModItems.CARRYON_GLOVE.get())))
                .orElse(false);
    }
}
