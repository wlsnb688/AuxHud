package com.wlsnb.auxhud.client;

import com.wlsnb.auxhud.AuxHudMod;
import com.wlsnb.auxhud.client.hud.HudConfigScreen;
import com.wlsnb.auxhud.client.hud.HudOverlay;
import com.wlsnb.auxhud.client.render.ClientHudEnvironment;
import com.wlsnb.auxhud.client.render.GuiGraphicsExtractorCanvas;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

/**
 * Client-side wiring for the auxiliary HUD on Minecraft 26.3.
 *
 * <p>Two API shapes differ from 1.21.1. The HUD layer is a
 * {@code net.neoforged.neoforge.client.gui.GuiLayer} — a single-method interface taking
 * {@code GuiGraphicsExtractor} — rather than {@code LayeredDraw.Layer}; and opening a screen
 * goes through {@code Minecraft.gui} because 26.2 moved it off {@code Minecraft} itself.</p>
 */
@EventBusSubscriber(modid = AuxHudMod.MOD_ID, value = Dist.CLIENT)
public final class AuxHudClientEvents {
    /** Layer id for the HUD, also used by other mods to order against it. */
    public static final Identifier INVENTORY_HUD_LAYER =
            Identifier.fromNamespaceAndPath(AuxHudMod.MOD_ID, "inventory_hud");

    /**
     * Client-state reader. It holds no state: every accessor looks up {@code Minecraft} when
     * called, so it is safe to create during mod loading, before the client exists.
     */
    private static final ClientHudEnvironment ENVIRONMENT = new ClientHudEnvironment();

    private AuxHudClientEvents() {
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        AuxHudKeyBindings.register(event);
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        // Inventory, vanilla-style effects, armor and hands/counters panels, on top of every
        // other layer so the panels are not covered by vanilla HUD elements.
        event.registerAboveAll(INVENTORY_HUD_LAYER, AuxHudClientEvents::renderHud);
    }

    /** The HUD layer body: adapts the 26.3 extractor to the version-independent canvas. */
    private static void renderHud(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        HudOverlay.render(ENVIRONMENT,
                new GuiGraphicsExtractorCanvas(extractor, Minecraft.getInstance().font));
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        while (AuxHudKeyBindings.HUD_CONFIG.consumeClick()) {
            minecraft.gui.setScreen(new HudConfigScreen());
        }
    }
}
