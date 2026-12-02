package com.wlsnb.auxhud.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;

/**
 * {@link HudCanvas} for Minecraft 1.21.1.
 *
 * <p>1.21.1 draws through {@code GuiGraphics} with a {@code PoseStack} and the
 * {@code render*} family of methods, so this implementation forwards almost directly.
 * It lives in the 1.21.1 overlay because every method touches version-specific types.</p>
 */
public final class GuiGraphicsCanvas implements HudCanvas {
    private static final ResourceLocation EFFECT_BACKGROUND =
            ResourceLocation.withDefaultNamespace("hud/effect_background");
    private static final ResourceLocation EFFECT_BACKGROUND_AMBIENT =
            ResourceLocation.withDefaultNamespace("hud/effect_background_ambient");

    private final GuiGraphics graphics;
    private final Font font;

    public GuiGraphicsCanvas(GuiGraphics graphics, Font font) {
        this.graphics = graphics;
        this.font = font;
    }

    /** The wrapped 1.21.1 drawing context, for code that cannot go through the interface. */
    public GuiGraphics graphics() {
        return graphics;
    }

    @Override
    public void push() {
        graphics.pose().pushPose();
    }

    @Override
    public void pop() {
        graphics.pose().popPose();
    }

    @Override
    public void translate(float x, float y) {
        graphics.pose().translate(x, y, 0.0F);
    }

    @Override
    public void scale(float scale) {
        graphics.pose().scale(scale, scale, 1.0F);
    }

    @Override
    public void fill(int x1, int y1, int x2, int y2, int argb) {
        graphics.fill(x1, y1, x2, y2, argb);
    }

    @Override
    public void item(ItemStack stack, int x, int y) {
        graphics.renderItem(stack, x, y);
        graphics.renderItemDecorations(font, stack, x, y);
    }

    @Override
    public void itemWithoutCount(ItemStack stack, int x, int y) {
        // The icon alone. The corner count is intentionally omitted because the cell prints
        // its value as text to the right, and no durability bar is drawn either: the HUD
        // reports wear as a percentage in coloured text, so a second bar-shaped indicator
        // would be redundant clutter.
        graphics.renderItem(stack, x, y);
    }

    @Override
    public void icon(String texture, int x, int y) {
        graphics.blit(ResourceLocation.parse(texture), x, y, 0.0F, 0.0F, 16, 16, 16, 16);
    }

    @Override
    public int durabilityColor(ItemStack stack) {
        // Ask 1.21.1's own Item#getBarColor so the text matches this version's bar exactly,
        // including items that override the colour. getBarColor returns 0xRRGGBB.
        return 0xFF000000 | stack.getItem().getBarColor(stack);
    }

    @Override
    public void text(String text, int x, int y, int argb) {
        graphics.drawString(font, text, x, y, argb, true);
    }

    @Override
    public void effectIcon(MobEffectInstance effect, int x, int y) {
        ResourceLocation background =
                effect.isAmbient() ? EFFECT_BACKGROUND_AMBIENT : EFFECT_BACKGROUND;
        graphics.blitSprite(background, x, y, 24, 24);

        TextureAtlasSprite sprite =
                Minecraft.getInstance().getMobEffectTextures().get(effect.getEffect());
        graphics.blit(x + 3, y + 3, 0, 18, 18, sprite);
    }

    @Override
    public int textWidth(String text) {
        return font.width(text);
    }
}
