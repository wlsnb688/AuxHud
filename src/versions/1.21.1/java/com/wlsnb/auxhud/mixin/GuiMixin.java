package com.wlsnb.auxhud.mixin;

import com.wlsnb.auxhud.client.hud.HudOverlay;
import com.wlsnb.auxhud.client.render.ClientHudEnvironment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Removes the vanilla top-right effect icons while Aux HUD draws its own readout there.
 *
 * <p>The decision comes from {@link HudOverlay#effectsVisible()} rather than from the
 * config alone, so the cancel can never fire while the replacement readout is suppressed
 * for another reason (hidden GUI, no level, the inventory effect list).</p>
 */
@Mixin(Gui.class)
public abstract class GuiMixin {
    private static final ClientHudEnvironment ENVIRONMENT = new ClientHudEnvironment();

    @Inject(method = "renderEffects", at = @At("HEAD"), cancellable = true)
    private void auxhud$replaceVanillaEffects(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (HudOverlay.effectsVisible(ENVIRONMENT)) {
            ci.cancel();
        }
    }
}
