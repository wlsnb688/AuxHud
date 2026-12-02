package com.wlsnb.auxhud.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

/**
 * Key bindings owned by the auxiliary HUD. Only the HUD settings key lives here; it has its
 * own key category, so it shows up in its own section of the controls screen.
 */
public final class AuxHudKeyBindings {
    public static final String CATEGORY = "key.categories.auxhud";

    public static final KeyMapping HUD_CONFIG = new KeyMapping(
            "key.auxhud.hud_config",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_O,
            CATEGORY
    );

    private AuxHudKeyBindings() {
    }

    public static void register(RegisterKeyMappingsEvent event) {
        event.register(HUD_CONFIG);
    }
}
