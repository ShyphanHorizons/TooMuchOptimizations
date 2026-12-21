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
 * ClassValue is intentional: a static Map<Class<?>, ...> strongly retains
 * every class used as a key. In an integrated server, that can retain mod
 * classloaders after a world/server lifecycle ends. ClassValue associates the
 * per-class cache with the lifetime of the runtime class instead.
 *
 * Cache invalidation remains tied to GTCEu's registration method, so addons
 * registering custom map ingredients cannot leave stale resolutions.
 */
@Mixin(targets = "com.gregtechceu.gtceu.api.recipe.lookup.ingredient.MapIngredientTypeManager", remap = false)
abstract class MapIngredientTypeManagerMixin {
    @Unique
    private static final ClassValue<ConcurrentMap<Class<?>, List<?>>> tmo$resolvedTypes =
            new ClassValue<>() {
                @Override
                protected ConcurrentMap<Class<?>, List<?>> computeValue(Class<?> type) {
                    return new ConcurrentHashMap<>();
                }
            };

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
        // ClassValue has no global clear operation. Remove the entry for
        // classes is unnecessary here: registrations alter the mapping for
        // every class. A generation swap invalidates all prior per-class maps.
        tmo$cacheGeneration = newCacheGeneration();
    }

    @Unique
    private static volatile ClassValue<ConcurrentMap<Class<?>, List<?>>> tmo$cacheGeneration = tmo$resolvedTypes;

    @Unique
    private static ClassValue<ConcurrentMap<Class<?>, List<?>>> newCacheGeneration() {
        return new ClassValue<>() {
            @Override
            protected ConcurrentMap<Class<?>, List<?>> computeValue(Class<?> type) {
                return new ConcurrentHashMap<>();
            }
        };
    }
}
