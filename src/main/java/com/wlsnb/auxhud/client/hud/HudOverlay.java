package com.wlsnb.auxhud.client.hud;

import com.wlsnb.auxhud.AuxHudMod;
import com.wlsnb.auxhud.api.AuxHudApi;
import com.wlsnb.auxhud.api.HudCounter;
import com.wlsnb.auxhud.client.render.HudCanvas;
import com.wlsnb.auxhud.client.render.HudEnvironment;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Built-in auxiliary HUD: optional inventory grid, a vanilla-style top-right effect readout,
 * and two flat equipment panels in the bottom corners.
 *
 * <p>This class reads every piece of client state through {@link HudEnvironment} and draws
 * entirely through {@link HudCanvas}, so it compiles unchanged for every supported Minecraft
 * version. Version-specific API differences live in the overlay that supplies those two
 * objects.</p>
 */
public final class HudOverlay {
    private static final int SLOT = 18;
    private static final int INV_COLS = 9;
    private static final int INV_ROWS = 3;
    private static final int INV_SLOTS = INV_COLS * INV_ROWS;

    private static final int WHITE = 0xFFFFFFFF;
    private static final int NORMAL_WIDTH = 46;
    private static final int NORMAL_HEIGHT = 72;
    private static final int MINI_WIDTH = 74;
    private static final int MINI_HEIGHT = 36;
    private static final int MINI_CELL_WIDTH = 36;
    private static final int MINI_GAP = 2;
    private static final int ROW = 18;
    private static final float MINI_TEXT_SCALE = 0.75F;

    /** Vanilla reserves this much vertical space for the hotbar. */
    private static final int HOTBAR_HEIGHT = 24;

    private static final String EMPTY_HELMET = tex("empty/helmet");
    private static final String EMPTY_CHESTPLATE = tex("empty/chestplate");
    private static final String EMPTY_LEGGINGS = tex("empty/leggings");
    private static final String EMPTY_BOOTS = tex("empty/boots");
    private static final String EMPTY_SHIELD = tex("empty/shield");
    private static final String EMPTY_MAINHAND = tex("empty/mainhand");

    private HudOverlay() {
    }

    private static String tex(String path) {
        return AuxHudMod.MOD_ID + ":textures/gui/" + path + ".png";
    }

    /**
     * Whether the effect readout should replace the vanilla one.
     *
     * <p>The mixin that suppresses vanilla effect rendering asks this same question, so the
     * vanilla HUD and the Aux HUD readout can never both be hidden or both be drawn.</p>
     */
    public static boolean effectsVisible(HudEnvironment env) {
        HudConfig config = HudConfig.get();
        return config.enabled
                && config.potionEnabled
                && env.inGame()
                && !env.guiHidden()
                && !env.vanillaEffectsScreenOpen();
    }

    /**
     * Draws every enabled panel. Callers pass the environment and canvas for their Minecraft
     * version; nothing here reaches into {@code Minecraft} directly.
     */
    public static void render(HudEnvironment env, HudCanvas canvas) {
        if (!env.inGame()) {
            return;
        }
        HudConfig config = HudConfig.get();
        if (env.guiHidden() || !config.enabled) {
            return;
        }
        Player player = env.player();
        if (player == null) {
            return;
        }

        int width = env.guiWidth();
        int height = env.guiHeight();
        if (config.inventoryEnabled) {
            renderInventory(env, canvas, player, config, width, height);
        }
        if (config.potionEnabled) {
            renderEffects(env, canvas, player, config, width);
        }
        if (config.armorHudEnabled) {
            renderArmorPanel(env, canvas, player, config, width, height);
        }
        if (config.handsHudEnabled) {
            renderHandsPanel(env, canvas, player, config, width, height);
        }
    }

    // -------------------------------------------------------------------------
    // Inventory: 27 main slots, centred above the hotbar by default.
    // -------------------------------------------------------------------------

    private static void renderInventory(HudEnvironment env, HudCanvas canvas, Player player,
                                        HudConfig config, int screenWidth, int screenHeight) {
        if (env.containerScreenOpen()) {
            return;
        }
        List<ItemStack> items = env.mainInventory();
        if (items.size() < INV_SLOTS) {
            return;
        }
        boolean anyItem = false;
        for (int i = 0; i < INV_SLOTS; i++) {
            if (!items.get(i).isEmpty()) {
                anyItem = true;
                break;
            }
        }
        if (!anyItem && config.inventoryAlpha <= 0) {
            return;
        }

        int[] box = inventoryBox(config, screenWidth, screenHeight);
        float scale = config.inventoryMini ? 0.75F : 1.0F;
        int columns = config.inventoryVertical ? 3 : INV_COLS;
        int rows = config.inventoryVertical ? 9 : INV_ROWS;
        int contentWidth = columns * SLOT - 2;
        int contentHeight = rows * SLOT - 2;

        canvas.push();
        canvas.translate(box[0], box[1]);
        canvas.scale(scale);

        if (config.inventoryAlpha > 0) {
            drawInventoryBackground(canvas, config, contentWidth, contentHeight, columns, rows);
        }

        for (int column = 0; column < columns; column++) {
            for (int row = 0; row < rows; row++) {
                // Horizontal: row-major reading order. Vertical: the three inventory rows
                // become columns read right-to-left, so row 0 stays nearest the hotbar.
                int index = config.inventoryVertical
                        ? (columns - 1 - column) * INV_COLS + row
                        : row * INV_COLS + column;
                if (index < 0 || index >= items.size()) {
                    continue;
                }
                ItemStack stack = items.get(index);
                if (!stack.isEmpty()) {
                    canvas.item(stack, column * SLOT, row * SLOT);
                }
            }
        }
        canvas.pop();
    }

    private static void drawInventoryBackground(HudCanvas canvas, HudConfig config,
                                                int width, int height, int columns, int rows) {
        int alpha = alphaByte(config.inventoryAlpha);
        if (alpha <= 0) {
            return;
        }
        canvas.fill(-8, -8, width + 8, height + 8, argb(alpha, 0x161616));
        canvas.fill(-8, -8, width + 8, -7, argb(alpha, 0x3A3A3A));
        canvas.fill(-8, -8, -7, height + 8, argb(alpha, 0x3A3A3A));
        canvas.fill(-8, height + 7, width + 8, height + 8, argb(alpha, 0x0E0E0E));
        canvas.fill(width + 7, -8, width + 8, height + 8, argb(alpha, 0x0E0E0E));
        for (int column = 0; column < columns; column++) {
            for (int row = 0; row < rows; row++) {
                int x = column * SLOT;
                int y = row * SLOT;
                canvas.fill(x + 1, y + 1, x + 17, y + 17, argb(alpha, 0x202020));
            }
        }
    }

    // -------------------------------------------------------------------------
    // Effects: same top-right placement as the vanilla effect HUD.
    // -------------------------------------------------------------------------

    private static void renderEffects(HudEnvironment env, HudCanvas canvas, Player player,
                                      HudConfig config, int screenWidth) {
        if (env.vanillaEffectsScreenOpen()) {
            return;
        }
        List<MobEffectInstance> effects = new ArrayList<>();
        for (MobEffectInstance effect : env.activeEffects()) {
            if (showIcon(effect)) {
                effects.add(effect);
            }
        }
        if (effects.isEmpty()) {
            return;
        }
        effects.sort((a, b) -> b.compareTo(a));

        int beneficial = 0;
        int harmful = 0;
        for (MobEffectInstance effect : effects) {
            boolean good = isBeneficial(effect);
            int column = good ? ++beneficial : ++harmful;
            int y = good ? 1 : 27;
            if (env.demoMode()) {
                y += 15;
            }
            int x = screenWidth - 25 * column;
            drawEffect(canvas, effect, x, y);
        }
    }

    private static void drawEffect(HudCanvas canvas, MobEffectInstance effect, int x, int y) {
        canvas.effectIcon(effect, x, y);

        int level = effect.getAmplifier() + 1;
        if (level > 1) {
            drawScaledString(canvas, roman(level), x + 3, y + 2, WHITE, MINI_TEXT_SCALE);
        }

        String duration = formatDuration(effect);
        int color = isShortDuration(effect) ? 0xFFFF5555 : WHITE;
        canvas.fill(x + 2, y + 13, x + 22, y + 22, 0x66000000);
        drawScaledString(canvas, duration, x + 4, y + 14, color, MINI_TEXT_SCALE);
    }

    /** Effect icon visibility. Present on every supported version. */
    private static boolean showIcon(MobEffectInstance effect) {
        return effect.showIcon();
    }

    private static boolean isBeneficial(MobEffectInstance effect) {
        return effect.getEffect().value().isBeneficial();
    }

    private static String roman(int value) {
        return switch (value) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            case 7 -> "VII";
            case 8 -> "VIII";
            case 9 -> "IX";
            case 10 -> "X";
            default -> Integer.toString(value);
        };
    }

    // -------------------------------------------------------------------------
    // Equipment panels.
    // -------------------------------------------------------------------------

    public static int[] leftInfoBox(HudConfig config, int screenWidth, int screenHeight) {
        int width = config.equipmentMini ? MINI_WIDTH : NORMAL_WIDTH;
        int height = config.equipmentMini ? MINI_HEIGHT : NORMAL_HEIGHT;
        int x = config.leftInfoAnchored ? 4 + config.leftInfoX : config.leftInfoX;
        int y = config.leftInfoAnchored
                ? screenHeight - height - 4 + config.leftInfoY
                : config.leftInfoY;
        return clampBox(x, y, width, height, screenWidth, screenHeight);
    }

    public static int[] rightInfoBox(HudConfig config, Player player,
                                     int screenWidth, int screenHeight) {
        int cells = 2 + visibleCounters(player).size();
        int width = panelWidth(config);
        int height = panelHeight(config, cells);
        int x = config.rightInfoAnchored
                ? screenWidth - width - 4 + config.rightInfoX
                : config.rightInfoX;
        int y = config.rightInfoAnchored
                ? screenHeight - height - 4 + config.rightInfoY
                : config.rightInfoY;
        return clampBox(x, y, width, height, screenWidth, screenHeight);
    }

    private static int[] clampBox(int x, int y, int width, int height,
                                  int screenWidth, int screenHeight) {
        x = clamp(x, 0, Math.max(0, screenWidth - width));
        y = clamp(y, 0, Math.max(0, screenHeight - height));
        return new int[]{x, y, width, height};
    }

    private static void renderArmorPanel(HudEnvironment env, HudCanvas canvas, Player player,
                                         HudConfig config, int screenWidth, int screenHeight) {
        int[] box = leftInfoBox(config, screenWidth, screenHeight);
        int x = box[0];
        int y = box[1];
        if (config.equipmentMini) {
            drawGearCell(canvas, config, player.getItemBySlot(EquipmentSlot.HEAD),
                    EMPTY_HELMET, x, y, true);
            drawGearCell(canvas, config, player.getItemBySlot(EquipmentSlot.CHEST),
                    EMPTY_CHESTPLATE, x + MINI_CELL_WIDTH + MINI_GAP, y, true);
            drawGearCell(canvas, config, player.getItemBySlot(EquipmentSlot.LEGS),
                    EMPTY_LEGGINGS, x, y + ROW, true);
            drawGearCell(canvas, config, player.getItemBySlot(EquipmentSlot.FEET),
                    EMPTY_BOOTS, x + MINI_CELL_WIDTH + MINI_GAP, y + ROW, true);
        } else {
            drawGearCell(canvas, config, player.getItemBySlot(EquipmentSlot.HEAD),
                    EMPTY_HELMET, x, y, false);
            drawGearCell(canvas, config, player.getItemBySlot(EquipmentSlot.CHEST),
                    EMPTY_CHESTPLATE, x, y + ROW, false);
            drawGearCell(canvas, config, player.getItemBySlot(EquipmentSlot.LEGS),
                    EMPTY_LEGGINGS, x, y + 2 * ROW, false);
            drawGearCell(canvas, config, player.getItemBySlot(EquipmentSlot.FEET),
                    EMPTY_BOOTS, x, y + 3 * ROW, false);
        }
    }

    private static void renderHandsPanel(HudEnvironment env, HudCanvas canvas, Player player,
                                         HudConfig config, int screenWidth, int screenHeight) {
        List<HudCounter> counters = visibleCounters(player);
        int[] box = rightInfoBox(config, player, screenWidth, screenHeight);
        int x = box[0];
        int y = box[1];
        boolean mini = config.equipmentMini;
        int columns = mini ? 2 : 1;
        int cellStep = mini ? MINI_CELL_WIDTH + MINI_GAP : 0;

        // Cell 0 and 1 are the hands; every registered counter takes one more cell.
        for (int index = 0; index < 2 + counters.size(); index++) {
            int cellX = x + (index % columns) * cellStep;
            int cellY = y + (index / columns) * ROW;
            if (index == 0) {
                drawGearCell(canvas, config, player.getMainHandItem(), EMPTY_MAINHAND,
                        cellX, cellY, mini);
            } else if (index == 1) {
                drawGearCell(canvas, config, player.getOffhandItem(), EMPTY_SHIELD,
                        cellX, cellY, mini);
            } else {
                drawCounterCell(canvas, counters.get(index - 2), player, cellX, cellY, mini);
            }
        }
    }

    private static void drawCounterCell(HudCanvas canvas, HudCounter counter,
                                        Player player, int x, int y, boolean mini) {
        try {
            counter.renderIcon(canvas, player, x, y);
            drawValueText(canvas, counter.text(player), x, y, WHITE, mini);
        } catch (RuntimeException ignored) {
            // A broken third-party counter must not break the rest of the HUD.
        }
    }

    private static List<HudCounter> visibleCounters(Player player) {
        List<HudCounter> all = AuxHudApi.counters();
        if (all.isEmpty()) {
            return List.of();
        }
        List<HudCounter> visible = new ArrayList<>(all.size());
        for (HudCounter counter : all) {
            try {
                if (player == null || counter.isVisible(player)) {
                    visible.add(counter);
                }
            } catch (RuntimeException ignored) {
                // Skip counters that fail their visibility check.
            }
        }
        return visible;
    }

    private static int panelWidth(HudConfig config) {
        return config.equipmentMini ? MINI_WIDTH : NORMAL_WIDTH;
    }

    private static int panelHeight(HudConfig config, int cells) {
        int rows = config.equipmentMini ? (cells + 1) / 2 : cells;
        return rows * ROW;
    }

    private static void drawValueText(HudCanvas canvas, String text, int x, int y,
                                      int color, boolean mini) {
        if (mini) {
            drawScaledString(canvas, text, x + 18, y + 5, color, MINI_TEXT_SCALE);
        } else {
            canvas.text(text, x + 18, y + 4, color);
        }
    }

    private static void drawGearCell(HudCanvas canvas, HudConfig config, ItemStack stack,
                                     String emptyIcon, int x, int y, boolean mini) {
        if (stack.isEmpty()) {
            if (config.showEmpty) {
                canvas.icon(emptyIcon, x, y);
            }
            return;
        }

        // The cell prints its value to the right of the icon, so the icon itself is drawn
        // without the vanilla corner count to avoid showing the same number twice.
        canvas.itemWithoutCount(stack, x, y);
        if (!stack.isDamageableItem()) {
            if (stack.isStackable() && stack.getCount() > 1) {
                drawValueText(canvas, Integer.toString(stack.getCount()), x, y, WHITE, mini);
            }
            return;
        }
        if (!config.showDurability || stack.getMaxDamage() <= 0) {
            return;
        }
        int percent = (stack.getMaxDamage() - stack.getDamageValue()) * 100 / stack.getMaxDamage();
        drawValueText(canvas, percent + "%", x, y, canvas.durabilityColor(stack), mini);
    }

    private static void drawScaledString(HudCanvas canvas, String text,
                                         int x, int y, int color, float scale) {
        canvas.push();
        canvas.translate(x, y);
        canvas.scale(scale);
        canvas.text(text, 0, 0, color);
        canvas.pop();
    }

    // -------------------------------------------------------------------------
    // Geometry shared with the drag editor.
    // -------------------------------------------------------------------------

    /**
     * The inventory panel rectangle for a given screen size. The drag editor uses the same
     * function so its box can never disagree with the drawn grid.
     */
    public static int[] inventoryBox(HudConfig config, int screenWidth, int screenHeight) {
        float scale = config.inventoryMini ? 0.75F : 1.0F;
        int width = Math.round(((config.inventoryVertical ? 3 : INV_COLS) * SLOT - 2) * scale);
        int height = Math.round(((config.inventoryVertical ? 9 : INV_ROWS) * SLOT - 2) * scale);
        int x = config.inventoryAnchored
                ? Math.round((screenWidth - width) / 2.0F) + config.inventoryX
                : config.inventoryX;
        int y = config.inventoryAnchored
                ? screenHeight - HOTBAR_HEIGHT - height + config.inventoryY
                : config.inventoryY;
        if (config.inventoryAnchored) {
            y = Math.max(0, Math.min(y, screenHeight - HOTBAR_HEIGHT - height));
        }
        x = clamp(x, 0, Math.max(0, screenWidth - width));
        y = clamp(y, 0, Math.max(0, screenHeight - height));
        return new int[]{x, y, width, height};
    }

    // -------------------------------------------------------------------------
    // Utilities.
    // -------------------------------------------------------------------------

    private static String formatDuration(MobEffectInstance effect) {
        if (isInfinite(effect)) {
            return "**:**";
        }
        int seconds = Math.max(0, effect.getDuration() / 20);
        if (seconds >= 1600) {
            return "**:**";
        }
        return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
    }

    private static boolean isShortDuration(MobEffectInstance effect) {
        return !isInfinite(effect) && effect.getDuration() / 20 <= 10;
    }

    /** Infinite-duration accessor. Present on every supported version. */
    private static boolean isInfinite(MobEffectInstance effect) {
        return effect.isInfiniteDuration();
    }

    private static int alphaByte(int percent) {
        return Math.round(255.0F * clamp(percent, 0, 100) / 100.0F);
    }

    private static int argb(int alpha, int rgb) {
        return (alpha << 24) | (rgb & 0xFFFFFF);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
