package com.wlsnb.auxhud.client.render;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;

/**
 * Drawing operations the HUD needs, abstracted away from the Minecraft GUI API.
 *
 * <p>Minecraft reshaped its client rendering API more than once: 1.21.1 hands panels a
 * {@code GuiGraphics} carrying a {@code PoseStack} with {@code render*} methods, while
 * later versions replace it with {@code GuiGraphicsExtractor} and {@code extract*}
 * methods, change the transform stack type, and change the shape of the HUD entry point
 * itself. Rather than scattering version checks through
 * {@link com.wlsnb.auxhud.client.hud.HudOverlay}, the overlay draws through this
 * interface and each supported version supplies one implementation in its own source
 * overlay.</p>
 *
 * <p>Coordinates and sizes are in GUI space. One instance is created per frame and
 * passed down the call stack; it is not thread-safe and must not be retained between
 * frames.</p>
 */
public interface HudCanvas {
    /** Saves the current transform. */
    void push();

    /** Restores the transform saved by the matching {@link #push()}. */
    void pop();

    /** Translates subsequent drawing. */
    void translate(float x, float y);

    /** Scales subsequent drawing uniformly. */
    void scale(float scale);

    /** Fills an axis-aligned rectangle with a packed ARGB colour. */
    void fill(int x1, int y1, int x2, int y2, int argb);

    /** Draws an item together with its stack count and durability decorations. */
    void item(ItemStack stack, int x, int y);

    /**
     * Draws an item with its durability decorations but without the corner stack count.
     *
     * <p>Used by the equipment cells, which already print the count to the right of the
     * icon; drawing the vanilla corner number as well would show the same number twice. The
     * inventory grid keeps using {@link #item} because it has no text of its own.</p>
     */
    void itemWithoutCount(ItemStack stack, int x, int y);

    /**
     * The colour vanilla would use for this stack's durability bar, packed as {@code ARGB}.
     *
     * <p>Vanilla derives the bar colour from the item itself, so the colour can differ per
     * item and per loader: the base formula sweeps hue from red to green, but items are
     * free to override {@code getBarColor}. Each version overlay asks its own
     * {@code Item#getBarColor} so the text here always matches the bar the player would see
     * in the same game version, rather than approximating the formula in shared code.</p>
     *
     * <p>Returns an opaque colour; the alpha byte is always {@code 0xFF}.</p>
     */
    int durabilityColor(ItemStack stack);

    /**
     * Draws a full 16x16 icon texture at {@code x, y}.
     *
     * <p>{@code texture} is a resource path in {@code namespace:path} form, for example
     * {@code auxhud:textures/gui/empty/helmet.png}. It is passed as a string rather than as
     * the identifier type because that type was renamed between supported targets
     * ({@code ResourceLocation} became {@code Identifier}); the implementation parses it.</p>
     */
    void icon(String texture, int x, int y);

    /** Draws a text string with a drop shadow. */
    void text(String text, int x, int y, int argb);

    /**
     * Draws the vanilla effect background sprite with the effect icon on top.
     *
     * <p>Vanilla lays this out as a 24x24 background plus an 18x18 inset icon, which is
     * the same geometry on every supported version; only the atlas lookup differs.</p>
     *
     * @param effect the effect to draw
     * @param x      left edge of the 24x24 cell
     * @param y      top edge of the 24x24 cell
     */
    void effectIcon(MobEffectInstance effect, int x, int y);

    /** Width of {@code text} in GUI pixels, used to keep cells from overlapping. */
    int textWidth(String text);
}
