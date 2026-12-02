package com.wlsnb.auxhud.api;

import com.wlsnb.auxhud.client.render.HudCanvas;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Public registration API of Aux HUD.
 *
 * <p>Aux HUD renders a small hands/counters panel in the bottom-right corner. The main-hand
 * and off-hand cells always exist; every {@link HudCounter} registered here adds one more
 * cell below them. The cells Aux HUD ships with are registered the same way, and this is the
 * supported way for other mods to show their own values in the HUD.</p>
 *
 * <h2>Quick start</h2>
 * <pre>{@code
 * AuxHudApi.registerCounter(SimpleHudCounter
 *         .builder("examplemod:xp_level")
 *         .order(200)
 *         .icon(player -> new ItemStack(Items.EXPERIENCE_BOTTLE))
 *         .value(player -> player.experienceLevel)
 *         .build());
 * }</pre>
 *
 * <h2>Lifecycle and threading</h2>
 * <ul>
 *     <li>Call {@link #registerCounter(HudCounter)} from client setup (for example
 *     {@code FMLClientSetupEvent}) or later. Registration is thread-safe and takes effect on
 *     the next frame.</li>
 *     <li>Registering the same {@link HudCounter#id() id} twice replaces the previous
 *     counter. Use {@link #unregisterCounter(String)} to remove one.</li>
 *     <li>Counters are stored per client and are not synchronized to the server. Only client
 *     code may call this API.</li>
 * </ul>
 *
 * <h2>Optional integration</h2>
 * <p>Mods that want to work without Aux HUD should declare it as an {@code optional}
 * dependency, check {@code ModList.get().isLoaded("auxhud")} and only touch this package from
 * a class that is loaded when Aux HUD is present. See {@code API.md} for a complete
 * example.</p>
 *
 * <p>{@link #API_VERSION} is bumped when the binary contract changes; source compatibility is
 * kept inside one major game version.</p>
 */
public final class AuxHudApi {
    /**
     * Version of the public API contract.
     *
     * <p>2: counter ids and icon textures are strings rather than game identifier objects,
     * and {@link HudCounter#renderIcon} takes a {@link HudCanvas} instead of the game's GUI
     * graphics type. Both changes keep the API source-compatible across the Minecraft
     * versions Aux HUD supports.</p>
     */
    public static final int API_VERSION = 2;

    private static final Map<String, HudCounter> COUNTERS = new ConcurrentHashMap<>();
    private static volatile List<HudCounter> orderedCounters = List.of();

    private AuxHudApi() {
    }

    /**
     * The public API version. Add-ons can compare this with the version they compiled
     * against when they need to support several Aux HUD releases.
     */
    public static int apiVersion() {
        return API_VERSION;
    }

    /**
     * Registers a counter cell, replacing any counter already registered with the same
     * {@link HudCounter#id() id}.
     *
     * @param counter the counter to show; must not be {@code null}
     */
    public static void registerCounter(HudCounter counter) {
        Objects.requireNonNull(counter, "counter");
        Objects.requireNonNull(counter.id(), "counter id");
        COUNTERS.put(counter.id(), counter);
        rebuild();
    }

    /**
     * Removes a previously registered counter. Unknown ids are ignored.
     *
     * @param id identifier of the counter to remove, in {@code namespace:path} form
     */
    public static void unregisterCounter(String id) {
        if (id == null) {
            return;
        }
        if (COUNTERS.remove(id) != null) {
            rebuild();
        }
    }

    /**
     * Immutable snapshot of the registered counters, sorted by {@link HudCounter#order()}
     * and then by id. Safe to iterate from the render thread.
     */
    public static List<HudCounter> counters() {
        return orderedCounters;
    }

    private static void rebuild() {
        orderedCounters = COUNTERS.values().stream()
                .sorted(Comparator.comparingInt(HudCounter::order)
                        .thenComparing(counter -> counter.id().toString()))
                .toList();
    }
}
