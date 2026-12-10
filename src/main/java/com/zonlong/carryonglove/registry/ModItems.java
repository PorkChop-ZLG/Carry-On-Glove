package com.zonlong.carryonglove.registry;

import com.zonlong.carryonglove.CarryOnGlove;
import com.zonlong.carryonglove.item.CarryingGloveItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CarryOnGlove.MOD_ID);
    public static final DeferredItem<CarryingGloveItem> CARRYON_GLOVE = ITEMS.registerItem(
            "carryon_glove", CarryingGloveItem::new, new Item.Properties().stacksTo(1));

    private ModItems() {
    }
}
