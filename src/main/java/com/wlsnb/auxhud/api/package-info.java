/**
 * Public, client-side API for Aux HUD.
 *
 * <p>Aux HUD draws a hands/counters panel in the bottom-right corner. The main-hand and
 * off-hand cells always exist; every registered
 * {@link com.wlsnb.auxhud.api.HudCounter} adds one counter cell below them (icon plus text).
 * All counters, including the ones Aux HUD ships with, go through this same API, so add-ons
 * are first-class citizens of the HUD.</p>
 *
 * <h2>Registering a counter</h2>
 * <pre>{@code
 * @EventBusSubscriber(modid = "examplemod", value = Dist.CLIENT)
 * public final class ClientSetup {
 *     @SubscribeEvent
 *     public static void onClientSetup(FMLClientSetupEvent event) {
 *         if (!ModList.get().isLoaded("auxhud")) {
 *             return;
 *         }
 *         AuxHudApi.registerCounter(SimpleHudCounter
 *                 .builder(ResourceLocation.fromNamespaceAndPath("examplemod", "xp_level"))
 *                 .icon(player -> new ItemStack(Items.EXPERIENCE_BOTTLE))
 *                 .value(player -> player.experienceLevel)
 *                 .build());
 *     }
 * }
 * }</pre>
 *
 * <p>Declare Aux HUD as an {@code optional} dependency and keep the above code in a class
 * that is only loaded when the mod is present, or guard the call with
 * {@code ModList.get().isLoaded("auxhud")} as shown. See the {@code API.md} in the Aux HUD
 * repository for the full guide.</p>
 *
 * @since 1.0.0
 */
package com.wlsnb.auxhud.api;
