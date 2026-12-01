package com.wlsnb.auxhud.api;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

/**
 * Builder-backed {@link HudCounter} for the common case: an item icon plus a short text
 * value.
 *
 * <pre>{@code
 * AuxHudApi.registerCounter(SimpleHudCounter
 *         .builder(ResourceLocation.fromNamespaceAndPath("examplemod", "souls"))
 *         .order(150)
 *         .icon(player -> new ItemStack(Items.SOUL_LANTERN))
 *         .value(player -> MyModData.souls(player))
 *         .visibleWhen(player -> MyModData.showsSoulCounter(player))
 *         .build());
 * }</pre>
 *
 * <p>For a custom icon (a texture, a custom renderer, an animation) implement
 * {@link HudCounter} directly and draw inside {@link HudCounter#renderIcon}.</p>
 */
public final class SimpleHudCounter implements HudCounter {
    private final ResourceLocation id;
    private final int order;
    private final Predicate<Player> visible;
    private final Function<Player, ItemStack> icon;
    private final Function<Player, String> text;

    private SimpleHudCounter(Builder builder) {
        this.id = builder.id;
        this.order = builder.order;
        this.visible = builder.visible;
        this.icon = builder.icon;
        this.text = builder.text;
    }

    /**
     * Starts a builder for a counter with the given id.
     */
    public static Builder builder(ResourceLocation id) {
        return new Builder(id);
    }

    @Override
    public ResourceLocation id() {
        return id;
    }

    @Override
    public int order() {
        return order;
    }

    @Override
    public boolean isVisible(Player player) {
        return visible.test(player);
    }

    @Override
    public String text(Player player) {
        return text.apply(player);
    }

    @Override
    public void renderIcon(GuiGraphics graphics, Player player, int x, int y) {
        ItemStack stack = icon.apply(player);
        if (stack != null && !stack.isEmpty()) {
            graphics.renderItem(stack, x, y);
        }
    }

    /**
     * Mutable builder returned by {@link #builder(ResourceLocation)}. Every setter returns
     * the builder. Calling {@link #text} or {@link #value} more than once keeps the last
     * call.
     */
    public static final class Builder {
        private final ResourceLocation id;
        private int order = 1000;
        private Predicate<Player> visible = player -> true;
        private Function<Player, ItemStack> icon = player -> ItemStack.EMPTY;
        private Function<Player, String> text = player -> "";

        private Builder(ResourceLocation id) {
            this.id = Objects.requireNonNull(id, "id");
        }

        /** Draw order; lower values are drawn first. Defaults to 1000. */
        public Builder order(int order) {
            this.order = order;
            return this;
        }

        /** Item drawn as the 16x16 icon. Return {@link ItemStack#EMPTY} to draw no icon. */
        public Builder icon(Function<Player, ItemStack> icon) {
            this.icon = Objects.requireNonNull(icon, "icon");
            return this;
        }

        /** Text drawn to the right of the icon. */
        public Builder text(Function<Player, String> text) {
            this.text = Objects.requireNonNull(text, "text");
            return this;
        }

        /** Convenience for numeric values; the text becomes {@code Integer.toString(value)}. */
        public Builder value(ToIntFunction<Player> value) {
            Objects.requireNonNull(value, "value");
            this.text = player -> Integer.toString(value.applyAsInt(player));
            return this;
        }

        /** Player-dependent visibility; hidden counters do not reserve a cell. */
        public Builder visibleWhen(Predicate<Player> visible) {
            this.visible = Objects.requireNonNull(visible, "visible");
            return this;
        }

        /** Builds the immutable counter. */
        public HudCounter build() {
            return new SimpleHudCounter(this);
        }
    }
}
