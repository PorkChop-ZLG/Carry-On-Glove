package com.zonlong.carryonglove.item;

import java.util.List;

import com.zonlong.carryonglove.CarryOnGlove;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public final class CarryingGloveItem extends Item {
    public CarryingGloveItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.carryon_glove.carryon_glove.tooltip.held")
                .withStyle(ChatFormatting.GRAY));
        if (CarryOnGlove.CURIOS_LOADED) {
            tooltip.add(Component.translatable("item.carryon_glove.carryon_glove.tooltip.equipped")
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
