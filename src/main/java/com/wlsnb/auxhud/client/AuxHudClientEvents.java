package com.wlsnb.auxhud.client;

import com.wlsnb.auxhud.AuxHudMod;
import com.wlsnb.auxhud.client.hud.HudConfigScreen;
import com.wlsnb.auxhud.client.hud.HudOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

/**
 * Client-side wiring for the auxiliary HUD: the settings key and the HUD render layer.
 */
@EventBusSubscriber(modid = AuxHudMod.MOD_ID, value = Dist.CLIENT)
public final class AuxHudClientEvents {
    private AuxHudClientEvents() {
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        AuxHudKeyBindings.register(event);
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        // Inventory, vanilla-style effects, armor and hands/counters panels.
        event.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(AuxHudMod.MOD_ID, "inventory_hud"),
                (guiGraphics, deltaTracker) -> HudOverlay.render(guiGraphics)
        );
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        while (AuxHudKeyBindings.HUD_CONFIG.consumeClick()) {
            minecraft.setScreen(new HudConfigScreen());
        }
    }
}
