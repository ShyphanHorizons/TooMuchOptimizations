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
 * The companion type-resolution cache is also reset at these world lifecycle
 * boundaries. It uses ClassValue rather than global Class-keyed maps, and the
 * reset releases per-world lookup entries without touching GTCEu's recipe DB.
 *
 * Do not clear either cache from OnDatapackSyncEvent: that event is also
 * emitted for individual player synchronization and is not a reliable global
 * datapack-reload boundary.
 *
 * Reflection keeps GTCEu optional and avoids linking against a particular
 * GTCEu build at compile time.
 */
final class GregTechMemoryHooks {
    private static final String POOL_CLASS =
            "com.gregtechceu.gtceu.api.recipe.lookup.MapIngredientPool";
    private static final String TYPE_MANAGER_CLASS =
            "com.gregtechceu.gtceu.api.recipe.lookup.ingredient.MapIngredientTypeManager";

    private GregTechMemoryHooks() {}

    static void register() {
        NeoForge.EVENT_BUS.addListener(GregTechMemoryHooks::onServerStarted);
        NeoForge.EVENT_BUS.addListener(GregTechMemoryHooks::onServerStopped);
    }

    private static void onServerStarted(ServerStartedEvent event) {
        clearGtceuTemporaryCaches("initial server recipe load completed");
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        clearGtceuTemporaryCaches("server stopped");
    }

    private static void clearGtceuTemporaryCaches(String reason) {
        if (!ModList.get().isLoaded("gtceu")) return;
        ClassLoader loader = GregTechMemoryHooks.class.getClassLoader();
        clearStaticPool(loader, reason);
        clearTypeResolutionCache(loader, reason);
    }

    private static void clearStaticPool(ClassLoader loader, String reason) {
        try {
            Class<?> pool = Class.forName(POOL_CLASS, false, loader);
            pool.getMethod("clear").invoke(null);
            TooMuchOptimizations.LOGGER.debug(
                    "Cleared GTCEu's temporary map-ingredient pool ({})", reason);
        } catch (ClassNotFoundException | NoSuchMethodException ignored) {
            TooMuchOptimizations.LOGGER.debug(
                    "GTCEu ingredient pool API not present; skipping optional pool cleanup.");
        } catch (ReflectiveOperationException | LinkageError error) {
            TooMuchOptimizations.LOGGER.warn(
                    "Could not clear GTCEu's temporary ingredient pool; continuing safely.", error);
        }
    }

    private static void clearTypeResolutionCache(ClassLoader loader, String reason) {
        try {
            Class<?> manager = Class.forName(TYPE_MANAGER_CLASS, false, loader);
            manager.getMethod("tmo$clearCache").invoke(null);
            TooMuchOptimizations.LOGGER.debug(
                    "Cleared GTCEu's ingredient type-resolution cache ({})", reason);
        } catch (ClassNotFoundException | NoSuchMethodException ignored) {
            TooMuchOptimizations.LOGGER.debug(
                    "GTCEu type manager cache hook not present; skipping optional cache cleanup.");
        } catch (ReflectiveOperationException | LinkageError error) {
            TooMuchOptimizations.LOGGER.warn(
                    "Could not clear GTCEu's type-resolution cache; continuing safely.", error);
        }
    }
}
