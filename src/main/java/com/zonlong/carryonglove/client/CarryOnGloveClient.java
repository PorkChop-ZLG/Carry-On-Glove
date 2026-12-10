package com.zonlong.carryonglove.client;

import com.zonlong.carryonglove.CarryOnGlove;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = CarryOnGlove.MOD_ID, dist = Dist.CLIENT)
public final class CarryOnGloveClient {
    public CarryOnGloveClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
