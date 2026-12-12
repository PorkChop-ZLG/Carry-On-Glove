package com.zonlong.carryonglove.client;

import com.zonlong.carryonglove.CarryOnGlove;
import com.zonlong.carryonglove.registry.ModItems;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = CarryOnGlove.MOD_ID, dist = Dist.CLIENT)
public final class CarryOnGloveClient {
    public CarryOnGloveClient(ModContainer container, IEventBus modBus) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modBus.addListener(GloveLayer::addLayers);
        modBus.addListener(this::setup);
    }

    private void setup(FMLClientSetupEvent event) {
        // Match the actual stack so a second pair in the offhand keeps its normal model.
        event.enqueueWork(() -> ItemProperties.register(ModItems.CARRYON_GLOVE.get(),
                ResourceLocation.fromNamespaceAndPath(CarryOnGlove.MOD_ID, "main_hand"),
                (stack, level, entity, seed) ->
                        entity instanceof AbstractClientPlayer && entity.getMainHandItem() == stack ? 1F : 0F));
    }
}
