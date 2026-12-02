package com.wlsnb.auxhud.client.render;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * The client state the HUD reads, abstracted away from {@code Minecraft} and the screen
 * classes.
 *
 * <p>Reaching into {@code Minecraft} directly is what made the 1.21.1 overlay unable to
 * build for later targets: {@code Options.hideGui}, {@code Minecraft.screen} and the
 * loading-screen classes were all renamed or removed, and {@code Inventory.items} became
 * private behind {@code getNonEquipmentItems()}. Each version supplies one implementation of
 * this interface, so {@link com.wlsnb.auxhud.client.hud.HudOverlay} only ever sees booleans
 * and plain values.</p>
 *
 * <p>All methods must be called on the client render thread.</p>
 */
public interface HudEnvironment {
    /** True when the local player and level exist and no loading overlay is up. */
    boolean inGame();

    /** True when the player asked to hide the whole GUI (the F1 toggle). */
    boolean guiHidden();

    /** Scaled GUI width in GUI pixels. */
    int guiWidth();

    /** Scaled GUI height in GUI pixels. */
    int guiHeight();

    /** The local player; only valid when {@link #inGame()} is true. */
    Player player();

    /**
     * The 27 main-inventory slots above the hotbar, in reading order (index 0 is the
     * top-left cell), or an empty list when no player is available.
     *
     * <p>Vanilla keeps these at {@code items[9..35]} of the inventory list; implementations
     * slice that range so the overlay can index the result from zero. 1.21.11 and later made
     * the backing list private and expose {@code getNonEquipmentItems()} instead.</p>
     */
    List<ItemStack> mainInventory();

    /** Visible active effects of the player, in vanilla iteration order. */
    List<MobEffectInstance> activeEffects();

    /** True while a container screen is open, where the inventory grid would overlap. */
    boolean containerScreenOpen();

    /**
     * True while the screen that renders vanilla effect icons is open.
     *
     * <p>Later versions removed that screen entirely, in which case this returns false and
     * the effect readout stays visible.</p>
     */
    boolean vanillaEffectsScreenOpen();

    /** True when the demo-mode banner shifts the vanilla HUD downward. */
    boolean demoMode();
}
