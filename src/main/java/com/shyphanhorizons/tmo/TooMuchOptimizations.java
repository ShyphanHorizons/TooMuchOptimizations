package com.shyphanhorizons.tmo;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(TooMuchOptimizations.MOD_ID)
public final class TooMuchOptimizations {
    public static final String MOD_ID = "too_much_optimizations";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TooMuchOptimizations(ModContainer container) {
        LOGGER.info("Too Much Optimizations initialized.");
        GregTechMemoryHooks.register();
    }
}
