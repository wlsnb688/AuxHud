package com.wlsnb.auxhud.client.hud;

import com.wlsnb.auxhud.client.render.GuiGraphicsExtractorCanvas;
import com.wlsnb.auxhud.client.render.HudCanvas;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * Drag editor for the inventory, armor and hands/counter panels.
 *
 * <p>26.3 changed the screen draw entry point to
 * {@code extractRenderState(GuiGraphicsExtractor, DeltaTracker)}; the drag logic and the
 * canvas-based chrome drawing are shared with the 1.21.1 copy.</p>
 */
public final class HudPositionScreen extends Screen {
    private final HudConfig config = HudConfig.get();
    private int dragging = -1;
    private int dragOffsetX;
    private int dragOffsetY;

    public HudPositionScreen() {
        super(Component.translatable("hud.auxhud.position_title"));
    }

    @Override
    protected void init() {
        // Keep both buttons at the top, clear of the bottom HUD boxes.
        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.done"),
                button -> this.onClose()
        ).bounds(this.width / 2 - 155, 50, 150, 20).build());
        this.addRenderableWidget(Button.builder(
                Component.translatable("hud.auxhud.option.reset_positions"),
                button -> {
                    config.resetPositions();
                    config.save();
                }
        ).bounds(this.width / 2 + 5, 50, 150, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(extractor, mouseX, mouseY, partialTick);
        drawEditorContent(new GuiGraphicsExtractorCanvas(extractor, this.font),
                this.font, this.title, this.width, this.height);
    }

    /**
     * Draws the drag-editor chrome: the three panel boxes, the title and the hint.
     *
     * <p>Canvas-based so the body is identical on every target; only the screen override that
     * calls it changes shape.</p>
     */
    public static void drawEditorContent(HudCanvas canvas, Font font, Component title,
                                         int width, int height) {
        int[] inventory = HudOverlay.inventoryBox(HudConfig.get(), width, height);
        int[] left = HudOverlay.leftInfoBox(HudConfig.get(), width, height);
        int[] right = HudOverlay.rightInfoBox(HudConfig.get(), Minecraft.getInstance().player,
                width, height);
        drawBox(canvas, "hud.auxhud.inventory", inventory[0], inventory[1], inventory[2], inventory[3]);
        drawBox(canvas, "hud.auxhud.armor_info", left[0], left[1], left[2], left[3]);
        drawBox(canvas, "hud.auxhud.hands_counters", right[0], right[1], right[2], right[3]);

        canvas.text(title.getString(), width / 2 - font.width(title) / 2, 18, 0xFFFFFFFF);
        Component hint = Component.translatable("hud.auxhud.position_hint");
        canvas.text(hint.getString(), width / 2 - font.width(hint) / 2, 32, 0xFFA0A0A0);
    }

    private static void drawBox(HudCanvas canvas, String key, int x, int y, int width, int height) {
        canvas.fill(x, y, x + width, y + height, 0x80303030);
        canvas.fill(x, y, x + width, y + 1, 0xFFFFFFFF);
        canvas.fill(x, y, x + 1, y + height, 0xFFFFFFFF);
        canvas.fill(x, y + height - 1, x + width, y + height, 0xFF808080);
        canvas.fill(x + width - 1, y, x + width, y + height, 0xFF808080);
        canvas.text(Component.translatable(key).getString(), x + 3, y + 3, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        // Let the Done and Reset buttons win when a HUD box overlaps them.
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        double mouseX = event.x();
        double mouseY = event.y();
        if (event.button() == 0) {
            int[] inventory = HudOverlay.inventoryBox(config, this.width, this.height);
            int[] left = HudOverlay.leftInfoBox(config, this.width, this.height);
            int[] right = HudOverlay.rightInfoBox(config, Minecraft.getInstance().player,
                    this.width, this.height);
            if (inside(mouseX, mouseY, inventory[0], inventory[1], inventory[2], inventory[3])) {
                dragging = 0;
                dragOffsetX = (int) mouseX - inventory[0];
                dragOffsetY = (int) mouseY - inventory[1];
            } else if (inside(mouseX, mouseY, left[0], left[1], left[2], left[3])) {
                dragging = 1;
                dragOffsetX = (int) mouseX - left[0];
                dragOffsetY = (int) mouseY - left[1];
            } else if (inside(mouseX, mouseY, right[0], right[1], right[2], right[3])) {
                dragging = 2;
                dragOffsetX = (int) mouseX - right[0];
                dragOffsetY = (int) mouseY - right[1];
            }
            if (dragging >= 0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging >= 0) {
            int[] box = dragging == 0
                    ? HudOverlay.inventoryBox(config, this.width, this.height)
                    : dragging == 1
                    ? HudOverlay.leftInfoBox(config, this.width, this.height)
                    : HudOverlay.rightInfoBox(config, Minecraft.getInstance().player,
                    this.width, this.height);
            // Clamp against the panel's own size so a drag to the edge does not snap back.
            int x = clamp((int) event.x() - dragOffsetX, 0, Math.max(0, this.width - box[2]));
            int y = clamp((int) event.y() - dragOffsetY, 0, Math.max(0, this.height - box[3]));
            if (dragging == 0) {
                config.inventoryAnchored = false;
                config.inventoryX = x;
                config.inventoryY = y;
            } else if (dragging == 1) {
                config.leftInfoAnchored = false;
                config.leftInfoX = x;
                config.leftInfoY = y;
            } else {
                config.rightInfoAnchored = false;
                config.rightInfoX = x;
                config.rightInfoY = y;
            }
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging >= 0) {
            dragging = -1;
            config.save();
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        config.save();
        super.onClose();
    }

    private static boolean inside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
