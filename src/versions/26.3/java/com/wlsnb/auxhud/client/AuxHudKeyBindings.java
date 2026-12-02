package com.wlsnb.auxhud.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

/**
 * Key bindings owned by the auxiliary HUD.
 *
 * <p>26.3 reshaped three things this file touches. {@code InputConstants.Type} lost its
 * {@code KEYSYM} constant, so the keyboard type is now {@code KEYBOARD}; key codes come from
 * {@code InputConstants.KEY_*} rather than the LWJGL {@code GLFW} class, which is no longer on
 * the compile classpath; and the key category became a record that has to be registered
 * through {@code RegisterKeyMappingsEvent.registerCategory} so it is placed in the controls
 * screen's ordering.</p>
 */
public final class AuxHudKeyBindings {
    /** Category id, also the translation key prefix for the controls screen section. */
    private static final Identifier CATEGORY_ID =
            Identifier.fromNamespaceAndPath("auxhud", "auxhud");

    /** Built through the record constructor; ordering is handled by registerCategory. */
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(CATEGORY_ID);

    public static final KeyMapping HUD_CONFIG = new KeyMapping(
            "key.auxhud.hud_config",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_O,
            CATEGORY
    );

    private AuxHudKeyBindings() {
    }

    public static void register(RegisterKeyMappingsEvent event) {
        // Registering the category first keeps the section's position stable in the list.
        event.registerCategory(CATEGORY);
        event.register(HUD_CONFIG);
    }
}
