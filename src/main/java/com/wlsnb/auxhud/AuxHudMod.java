package com.wlsnb.auxhud;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * Aux HUD: a client-side auxiliary HUD with an optional inventory overview, a vanilla-style
 * effect readout with duration and amplifier text, and movable armor and hands/counters panels.
 *
 * <p>The server does not need this mod and it has no effect there. Other mods add their own
 * counter cells to the hands/counters panel through the public API in
 * {@code com.wlsnb.auxhud.api}.</p>
 */
@Mod(AuxHudMod.MOD_ID)
public final class AuxHudMod {
    public static final String MOD_ID = "auxhud";

    public AuxHudMod(IEventBus modBus) {
        // Client behaviour is registered through @EventBusSubscriber and the mixin config.
    }
}
