package com.shyphanhorizons.tmo;

import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * Optional GTCEu integration. GTCEu's MapIngredientPool is an interning index
 * used while recipe lookup databases are populated. Once a datapack reload has
 * completed, the recipe lookup database retains its own ingredient references;
 * releasing the temporary index avoids keeping a second set of weak-map
 * bookkeeping alive for the lifetime of the server.
 *
 * Reflection keeps GTCEu optional and supports compatible GTCEu builds without
 * linking this mod against one specific GTCEu release.
 */
final class GregTechMemoryHooks {
    private static final String POOL_CLASS =
            "com.gregtechceu.gtceu.api.recipe.lookup.MapIngredientPool";

    private GregTechMemoryHooks() {}

    static void register() {
        NeoForge.EVENT_BUS.addListener(GregTechMemoryHooks::onServerStarted);
        NeoForge.EVENT_BUS.addListener(GregTechMemoryHooks::onDatapackSync);
        NeoForge.EVENT_BUS.addListener(GregTechMemoryHooks::onServerStopped);
    }

    private static void onServerStarted(ServerStartedEvent event) {
        clearGtceuIngredientPool("initial server recipe load completed");
    }

    private static void onDatapackSync(OnDatapackSyncEvent event) {
        // This event fires after datapack synchronization. Re-clearing is safe
        // if it occurs for a joining player; the GT recipe DB owns its entries.
        clearGtceuIngredientPool("datapack synchronization completed");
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
