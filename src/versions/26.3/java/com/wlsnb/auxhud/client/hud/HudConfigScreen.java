package com.wlsnb.auxhud.client.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Small built-in settings screen for the inventory, effects and equipment HUDs.
 *
 * <p>26.3 replaced {@code Screen.render(GuiGraphics, ...)} with
 * {@code extractRenderState(GuiGraphicsExtractor, DeltaTracker)}, so the override and the
 * canvas type differ from the 1.21.1 copy; the widget layout is identical.</p>
 */
public final class HudConfigScreen extends Screen {
    private static final int WIDTH = 150;
    private static final int HEIGHT = 18;
    private final HudConfig config = HudConfig.get();

    public HudConfigScreen() {
        super(Component.translatable("hud.auxhud.config_title"));
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 155;
        int right = this.width / 2 + 5;
        int y = 30;

        addToggle(left, y, "hud.auxhud.option.enabled", () -> config.enabled, v -> config.enabled = v);
        addToggle(right, y, "hud.auxhud.option.inventory", () -> config.inventoryEnabled, v -> config.inventoryEnabled = v);
        y += 24;
        addToggle(left, y, "hud.auxhud.option.inventory_mini", () -> config.inventoryMini, v -> config.inventoryMini = v);
        addToggle(right, y, "hud.auxhud.option.inventory_vertical", () -> config.inventoryVertical, v -> config.inventoryVertical = v);
        y += 24;
        addToggle(left, y, "hud.auxhud.option.potion", () -> config.potionEnabled, v -> config.potionEnabled = v);
        addToggle(right, y, "hud.auxhud.option.show_empty", () -> config.showEmpty, v -> config.showEmpty = v);
        y += 24;
        addToggle(left, y, "hud.auxhud.option.show_durability", () -> config.showDurability, v -> config.showDurability = v);
        addToggle(right, y, "hud.auxhud.option.armor_hud", () -> config.armorHudEnabled, v -> config.armorHudEnabled = v);
        y += 24;
        addToggle(left, y, "hud.auxhud.option.hands_hud", () -> config.handsHudEnabled, v -> config.handsHudEnabled = v);
        addToggle(right, y, "hud.auxhud.option.equipment_mini", () -> config.equipmentMini, v -> config.equipmentMini = v);
        y += 22;

        this.addRenderableWidget(Button.builder(
                Component.translatable("hud.auxhud.option.edit_positions"),
                // 26.2 moved screen switching from Minecraft onto Minecraft.gui.
                button -> this.minecraft.gui.setScreen(new HudPositionScreen())
        ).bounds(this.width / 2 - 75, y, WIDTH, HEIGHT).build());
        y += 24;
        this.addRenderableWidget(Button.builder(
                Component.translatable("hud.auxhud.option.reset_positions"),
                button -> {
                    config.resetPositions();
                    config.save();
                }
        ).bounds(this.width / 2 - 75, y, WIDTH, HEIGHT).build());
    }

    private void addToggle(int x, int y, String key, BooleanSupplier getter, Consumer<Boolean> setter) {
        Button button = Button.builder(label(key, getter.getAsBoolean()), pressed -> {
            boolean value = !getter.getAsBoolean();
            setter.accept(value);
            pressed.setMessage(label(key, value));
            config.save();
        }).bounds(x, y, WIDTH, HEIGHT).build();
        this.addRenderableWidget(button);
    }

    private static Component label(String key, boolean value) {
        return Component.translatable(key)
                .append(": ")
                .append(Component.translatable(value ? "options.on" : "options.off"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(extractor, mouseX, mouseY, partialTick);
        extractor.centeredText(this.font, this.title, this.width / 2, 18, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        config.save();
        super.onClose();
    }
}
