package com.wlsnb.auxhud.client.render;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;

/**
 * {@link HudCanvas} for Minecraft 26.3.
 *
 * <p>Signatures here were read from the 26.3 artifact, not guessed. The drawing type is
 * {@code GuiGraphicsExtractor} (renamed from {@code GuiGraphics} in 26.1), the resource id
 * type is {@code Identifier} (renamed from {@code ResourceLocation} in 25w45a), the methods
 * use {@code fill}/{@code text}/{@code item}/{@code itemDecorations}/{@code blit}, and the
 * transform stack is a {@code Matrix3x2fStack} whose {@code translate}/{@code scale} take no
 * {@code z} component.</p>
 *
 * <p>Every {@code blitSprite} overload on 26.3 requires a leading {@code RenderPipeline}, so
 * sprite draws pass {@link RenderPipelines#GUI_TEXTURED} explicitly.</p>
 */
public final class GuiGraphicsExtractorCanvas implements HudCanvas {
    private static final Identifier EFFECT_BACKGROUND =
            Identifier.withDefaultNamespace("hud/effect_background");
    private static final Identifier EFFECT_BACKGROUND_AMBIENT =
            Identifier.withDefaultNamespace("hud/effect_background_ambient");

    private final GuiGraphicsExtractor extractor;
    private final Font font;

    public GuiGraphicsExtractorCanvas(GuiGraphicsExtractor extractor, Font font) {
        this.extractor = extractor;
        this.font = font;
    }

    /** The wrapped 26.3 drawing context. */
    public GuiGraphicsExtractor extractor() {
        return extractor;
    }

    @Override
    public void push() {
        extractor.pose().pushMatrix();
    }

    @Override
    public void pop() {
        extractor.pose().popMatrix();
    }

    @Override
    public void translate(float x, float y) {
        extractor.pose().translate(x, y);
    }

    @Override
    public void scale(float scale) {
        extractor.pose().scale(scale);
    }

    @Override
    public void fill(int x1, int y1, int x2, int y2, int argb) {
        extractor.fill(x1, y1, x2, y2, argb);
    }

    @Override
    public void item(ItemStack stack, int x, int y) {
        extractor.item(stack, x, y);
        extractor.itemDecorations(font, stack, x, y);
    }

    @Override
    public void itemWithoutCount(ItemStack stack, int x, int y) {
        // The icon alone. The corner count is intentionally omitted because the cell prints
        // its value as text to the right, and no durability bar is drawn either: the HUD
        // reports wear as a percentage in coloured text, so a second bar-shaped indicator
        // would be redundant clutter.
        extractor.item(stack, x, y);
    }

    @Override
    public void icon(String texture, int x, int y) {
        // blit(Identifier, x, y, width, height, u, v, uWidth, vHeight, ...) maps the whole
        // 16x16 source onto a 16x16 quad.
        extractor.blit(RenderPipelines.GUI_TEXTURED, Identifier.parse(texture),
                x, y, 0.0F, 0.0F, 16, 16, 16, 16);
    }

    @Override
    public int durabilityColor(ItemStack stack) {
        // Ask 26.3's own Item#getBarColor so the text matches this version's bar exactly,
        // including items that override the colour. javap confirms getBarColor(ItemStack)
        // keeps the same signature here, so this version decides the colour, not shared code.
        return 0xFF000000 | stack.getItem().getBarColor(stack);
    }

    @Override
    public void text(String text, int x, int y, int argb) {
        extractor.text(font, text, x, y, argb, true);
    }

    @Override
    public void effectIcon(MobEffectInstance effect, int x, int y) {
        Identifier background = effect.isAmbient() ? EFFECT_BACKGROUND_AMBIENT : EFFECT_BACKGROUND;
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, background, x, y, 24, 24);

        Identifier sprite = net.minecraft.client.gui.Hud.getMobEffectSprite(effect.getEffect());
        if (sprite != null) {
            extractor.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x + 3, y + 3, 18, 18);
        }
    }

    @Override
    public int textWidth(String text) {
        return font.width(text);
    }
}
