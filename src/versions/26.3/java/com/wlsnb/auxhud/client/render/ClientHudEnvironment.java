package com.wlsnb.auxhud.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * {@link HudEnvironment} for Minecraft 26.3.
 *
 * <p>26.x moved the client state off {@code Minecraft} itself: the open screen and the
 * loading overlay now live on {@code Minecraft.gui}, the F1 flag became
 * {@code Gui.hud.isHidden()}, and the inventory's backing list became private behind
 * {@code getNonEquipmentItems()}. {@code EffectRenderingInventoryScreen} no longer exists, so
 * the vanilla effect list is never open and the readout stays visible.</p>
 *
 * <p>The {@code Minecraft} instance is looked up on every call rather than cached in a field.
 * This object is created while the mod loads, which happens before {@code Minecraft} has
 * assigned its singleton; caching the value there stores null forever and crashes the first
 * frame that draws the HUD.</p>
 */
public final class ClientHudEnvironment implements HudEnvironment {
    private static Minecraft minecraft() {
        return Minecraft.getInstance();
    }

    private static Screen screen() {
        Minecraft minecraft = minecraft();
        if (minecraft == null || minecraft.gui == null) {
            return null;
        }
        return minecraft.gui.screen();
    }

    private static boolean overlayOpen() {
        Minecraft minecraft = minecraft();
        return minecraft != null && minecraft.gui != null && minecraft.gui.overlay() != null;
    }

    @Override
    public boolean inGame() {
        Minecraft minecraft = minecraft();
        if (minecraft == null || minecraft.player == null || minecraft.level == null) {
            return false;
        }
        return !overlayOpen() && !(screen() instanceof LevelLoadingScreen);
    }

    @Override
    public boolean guiHidden() {
        Minecraft minecraft = minecraft();
        return minecraft != null
                && minecraft.gui != null
                && minecraft.gui.hud != null
                && minecraft.gui.hud.isHidden();
    }

    @Override
    public int guiWidth() {
        Minecraft minecraft = minecraft();
        return minecraft == null ? 0 : minecraft.getWindow().getGuiScaledWidth();
    }

    @Override
    public int guiHeight() {
        Minecraft minecraft = minecraft();
        return minecraft == null ? 0 : minecraft.getWindow().getGuiScaledHeight();
    }

    @Override
    public Player player() {
        Minecraft minecraft = minecraft();
        return minecraft == null ? null : minecraft.player;
    }

    /**
     * The 27 main-inventory slots, sliced out of {@code getNonEquipmentItems()}.
     *
     * <p>That list holds the 27 main slots followed by the 9 hotbar slots, which is the same
     * layout 1.21.1 exposes as {@code Inventory.items[0..35]}.</p>
     */
    @Override
    public List<ItemStack> mainInventory() {
        Player player = player();
        if (player == null) {
            return Collections.emptyList();
        }
        List<ItemStack> all = player.getInventory().getNonEquipmentItems();
        if (all.size() < 36) {
            return Collections.emptyList();
        }
        List<ItemStack> main = new ArrayList<>(27);
        for (int i = 0; i < 27; i++) {
            main.add(all.get(i));
        }
        return main;
    }

    @Override
    public List<MobEffectInstance> activeEffects() {
        Player player = player();
        if (player == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(player.getActiveEffects());
    }

    @Override
    public boolean containerScreenOpen() {
        return screen() instanceof AbstractContainerScreen<?>;
    }

    @Override
    public boolean vanillaEffectsScreenOpen() {
        // 26.x removed the screen that rendered vanilla effect icons next to the inventory.
        return false;
    }

    @Override
    public boolean demoMode() {
        Minecraft minecraft = minecraft();
        return minecraft != null && minecraft.isDemo();
    }
}
