package com.wlsnb.auxhud.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * {@link HudEnvironment} for Minecraft 1.21.1.
 *
 * <p>On 1.21.1 the client state lives on {@code Minecraft} itself: {@code options.hideGui} is
 * the F1 flag, {@code screen} is the open screen, {@code getOverlay()} is the loading overlay,
 * and the main inventory is the readable {@code getInventory().items} list.</p>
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

    @Override
    public boolean inGame() {
        Minecraft minecraft = minecraft();
        if (minecraft == null || minecraft.player == null || minecraft.level == null) {
            return false;
        }
        return minecraft.getOverlay() == null
                && !(minecraft.screen instanceof LevelLoadingScreen)
                && !(minecraft.screen instanceof ReceivingLevelScreen);
    }

    @Override
    public boolean guiHidden() {
        Minecraft minecraft = minecraft();
        return minecraft != null && minecraft.options != null && minecraft.options.hideGui;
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
     * The 27 main-inventory slots.
     *
     * <p>1.21.1 keeps them at {@code items[9..35]} of the readable {@code Inventory.items}
     * list; the HUD never wants the hotbar, the armor slots or the offhand slot.</p>
     */
    @Override
    public List<ItemStack> mainInventory() {
        Player player = player();
        if (player == null) {
            return Collections.emptyList();
        }
        List<ItemStack> all = player.getInventory().items;
        if (all.size() < 36) {
            return Collections.emptyList();
        }
        List<ItemStack> main = new ArrayList<>(27);
        for (int i = 9; i < 36; i++) {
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
        Minecraft minecraft = minecraft();
        return minecraft != null && minecraft.screen instanceof AbstractContainerScreen<?>;
    }

    @Override
    public boolean vanillaEffectsScreenOpen() {
        Minecraft minecraft = minecraft();
        return minecraft != null
                && minecraft.screen instanceof EffectRenderingInventoryScreen<?>;
    }

    @Override
    public boolean demoMode() {
        Minecraft minecraft = minecraft();
        return minecraft != null && minecraft.isDemo();
    }
}
