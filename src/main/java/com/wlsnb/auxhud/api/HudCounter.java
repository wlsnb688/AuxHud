package com.wlsnb.auxhud.api;

import com.wlsnb.auxhud.client.render.HudCanvas;
import net.minecraft.world.entity.player.Player;

/**
 * One counter cell drawn in the Aux HUD hands/counters panel.
 *
 * <p>A cell is a 16x16 icon plus a short text value, laid out under the main-hand and
 * off-hand cells. Aux HUD uses this same interface for its own counter cells, so a
 * third-party counter looks and behaves exactly like a built-in one.</p>
 *
 * <h2>Contract</h2>
 * <ul>
 *     <li>All methods are called on the client render thread, once per frame.</li>
 *     <li>{@link #id()} must be stable; registering the same id again replaces the counter.</li>
 *     <li>{@link #order()} sorts cells; lower values are drawn first. Values below the
 *     default 1000 are reserved for the cells Aux HUD ships with.</li>
 *     <li>Returning {@code false} from {@link #isVisible(Player)} removes the cell for that
 *     frame, and the panel shrinks accordingly.</li>
 *     <li>Exceptions thrown from a counter are caught by Aux HUD and only that cell is
 *     skipped, so a broken add-on cannot crash the game.</li>
 * </ul>
 *
 * <p>This interface is client-only. Register counters from client setup code, as described
 * in {@link AuxHudApi}.</p>
 */
public interface HudCounter {
    /**
     * Unique, namespaced identifier of this counter, in {@code namespace:path} form, for
     * example {@code "examplemod:xp_level"}.
     *
     * <p>The identifier is a string rather than the game's identifier type because that type
     * was renamed between supported Minecraft versions ({@code ResourceLocation} became
     * {@code Identifier}); a string keeps the API source-compatible on both.</p>
     */
    String id();

    /**
     * Draw order of this counter. Lower values are drawn first (closer to the hands).
     */
    default int order() {
        return 1000;
    }

    /**
     * Whether this counter is currently shown. Use this for player-dependent visibility
     * instead of returning a blank text, so the panel does not reserve an empty cell.
     */
    default boolean isVisible(Player player) {
        return true;
    }

    /**
     * Text drawn to the right of the icon, for example a count or a duration.
     * Return an empty string to draw no text.
     */
    String text(Player player);

    /**
     * Draws the 16x16 icon at {@code (x, y)}.
     *
     * <p>Use {@link HudCanvas#item(net.minecraft.world.item.ItemStack, int, int)} for an
     * item icon, or {@link HudCanvas#icon(ResourceLocation, int, int)} for a texture. Do
     * not translate or scale the canvas; Aux HUD owns the layout.</p>
     *
     * <p>The canvas is an abstraction rather than a raw {@code GuiGraphics} so a counter
     * keeps compiling across supported Minecraft versions, whose GUI APIs differ.</p>
     */
    void renderIcon(HudCanvas canvas, Player player, int x, int y);
}
