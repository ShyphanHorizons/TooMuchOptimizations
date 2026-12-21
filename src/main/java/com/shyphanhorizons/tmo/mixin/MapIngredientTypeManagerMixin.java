package com.shyphanhorizons.tmo.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Caches GTCEu's resolved ingredient-function chain for each runtime
 * ingredient class and capability content class.
 *
 * ClassValue avoids a global strong-key map of runtime Class objects, which
 * could otherwise retain mod classes/classloaders across integrated-server
 * lifecycle changes. Replacing the ClassValue on registration invalidates
 * every cached resolution without retaining the old cache globally.
 */
@Mixin(targets = "com.gregtechceu.gtceu.api.recipe.lookup.ingredient.MapIngredientTypeManager", remap = false)
abstract class MapIngredientTypeManagerMixin {
    @Unique
    private static volatile ClassValue<ConcurrentMap<Class<?>, List<?>>> tmo$resolvedTypes =
            tmo$newCacheGeneration();

    @Unique
    private static ClassValue<ConcurrentMap<Class<?>, List<?>>> tmo$newCacheGeneration() {
        return new ClassValue<>() {
            @Override
            protected ConcurrentMap<Class<?>, List<?>> computeValue(Class<?> type) {
                return new ConcurrentHashMap<>();
            }
        };
    }

    /**
     * Called reflectively by the optional GTCEu lifecycle hook after a world
     * session ends (and before a fresh session starts).
     */
    @Unique
    public static void tmo$clearCache() {
        tmo$resolvedTypes = tmo$newCacheGeneration();
    }

    @Inject(method = "getTypesForClass", at = @At("HEAD"), cancellable = true, remap = false)
    private static void tmo$useCachedTypes(
            Class<?> objectClass,
            Class<?> stopAt,
            CallbackInfoReturnable<List<?>> cir) {
        List<?> cached = tmo$resolvedTypes.get(objectClass).get(stopAt);
        if (cached != null) {
            cir.setReturnValue(cached);
        }
    }

    @Inject(method = "getTypesForClass", at = @At("RETURN"), remap = false)
    private static void tmo$rememberResolvedTypes(
            Class<?> objectClass,
            Class<?> stopAt,
            CallbackInfoReturnable<List<?>> cir) {
        List<?> resolved = cir.getReturnValue();
        if (resolved != null) {
            tmo$resolvedTypes.get(objectClass).put(stopAt, resolved);
        }
    }

    @Inject(method = "registerMapIngredient", at = @At("RETURN"), remap = false)
    private static void tmo$invalidateAfterRegistration(CallbackInfo ci) {
        tmo$clearCache();
    }
}
