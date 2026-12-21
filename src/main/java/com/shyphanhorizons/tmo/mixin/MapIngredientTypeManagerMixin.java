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
 * Caches the resolved ingredient-function chain for each (runtime ingredient
 * class, capability content class) pair. GTCEu resolves this class hierarchy
 * for every ingredient it converts during machine recipe searches, although
 * addon registrations are normally static after common setup.
 *
 * Cache invalidation is tied to GTCEu's public registration method, so addons
 * that register custom map ingredients later do not leave stale results.
 */
@Mixin(targets = "com.gregtechceu.gtceu.api.recipe.lookup.ingredient.MapIngredientTypeManager", remap = false)
abstract class MapIngredientTypeManagerMixin {
    @Unique
    private static final ConcurrentMap<Class<?>, ConcurrentMap<Class<?>, List<?>>> tmo$resolvedTypes =
            new ConcurrentHashMap<>();

    @Inject(method = "getTypesForClass", at = @At("HEAD"), cancellable = true, remap = false)
    private static void tmo$useCachedTypes(
            Class<?> objectClass,
            Class<?> stopAt,
            CallbackInfoReturnable<List<?>> cir) {
        ConcurrentMap<Class<?>, List<?>> byStopClass = tmo$resolvedTypes.get(objectClass);
        if (byStopClass == null) {
            return;
        }
        List<?> cached = byStopClass.get(stopAt);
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
            tmo$resolvedTypes
                    .computeIfAbsent(objectClass, ignored -> new ConcurrentHashMap<>())
                    .put(stopAt, resolved);
        }
    }

    @Inject(method = "registerMapIngredient", at = @At("RETURN"), remap = false)
    private static void tmo$invalidateAfterRegistration(CallbackInfo ci) {
        tmo$resolvedTypes.clear();
    }
}
