package com.shyphanhorizons.tmo;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * Optional GTCEu integration. GTCEu's MapIngredientPool is only an interning
 * optimization used while its recipe lookup database is populated. The recipe
 * database stores its own references, so releasing the temporary interning
 * index after the server has finished loading recipes is safe.
 *
 * Reflection keeps GTCEu optional and avoids loading its classes when absent.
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
        clearGtceuIngredientPool("server recipe load completed");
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
