package com.zonlong.carryonglove;

import com.zonlong.carryonglove.config.CarryOnGloveConfig;
import com.zonlong.carryonglove.registry.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(CarryOnGlove.MOD_ID)
public final class CarryOnGlove {
    public static final String MOD_ID = "carryon_glove";
    public static final boolean CURIOS_LOADED = ModList.get().isLoaded("curios");

    public CarryOnGlove(IEventBus modBus, ModContainer modContainer) {
        ModItems.ITEMS.register(modBus);
        modContainer.registerConfig(ModConfig.Type.COMMON, CarryOnGloveConfig.SPEC);
        modBus.addListener(this::addCreativeItems);
    }

    private void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (CreativeModeTabs.TOOLS_AND_UTILITIES.equals(event.getTabKey())) {
            event.accept(ModItems.CARRYON_GLOVE.get());
        }
    }
}
