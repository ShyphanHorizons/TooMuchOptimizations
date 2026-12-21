package com.shyphanhorizons.tmo;

import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * Optional GTCEu integration.
 *
 * GTCEu's MapIngredientPool is a static WeakHashMap whose values are also
 * WeakReferences. It is an interning aid for recipe ingredient construction,
 * not the recipe database itself. Clearing it after the initial recipe load
 * and after the server stops releases its weak-map bookkeeping without
 * touching recipes already stored in GTCEu's RecipeDB.
 *
 * Do not clear this pool from OnDatapackSyncEvent: that event is also emitted
 * for individual player synchronization and is not a reliable global
 * datapack-reload boundary. Clearing it there can repeatedly discard the
 * interning cache while the server is otherwise running.
 *
 * Reflection keeps GTCEu optional and avoids linking against a particular
 * GTCEu build at compile time.
 */
final class GregTechMemoryHooks {
    private static final String POOL_CLASS =
            "com.gregtechceu.gtceu.api.recipe.lookup.MapIngredientPool";

    private GregTechMemoryHooks() {}

    static void register() {
        NeoForge.EVENT_BUS.addListener(GregTechMemoryHooks::onServerStarted);
        NeoForge.EVENT_BUS.addListener(GregTechMemoryHooks::onServerStopped);
    }

    private static void onServerStarted(ServerStartedEvent event) {
        clearGtceuIngredientPool("initial server recipe load completed");
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        clearGtceuIngredientPool("server stopped");
    }

    private static void clearGtceuIngredientPool(String reason) {
        if (!ModList.get().isLoaded("gtceu")) return;
        try {
            Class<?> pool = Class.forName(POOL_CLASS, false,
                    GregTechMemoryHooks.class.getClassLoader());
            pool.getMethod("clear").invoke(null);
            TooMuchOptimizations.LOGGER.debug(
                    "Cleared GTCEu's temporary map-ingredient pool ({})", reason);
        } catch (ClassNotFoundException | NoSuchMethodException ignored) {
            TooMuchOptimizations.LOGGER.debug(
                    "GTCEu ingredient pool API not present; skipping optional cleanup.");
        } catch (ReflectiveOperationException | LinkageError error) {
            TooMuchOptimizations.LOGGER.warn(
                    "Could not clear GTCEu's temporary ingredient pool; continuing safely.", error);
        }
    }
}
