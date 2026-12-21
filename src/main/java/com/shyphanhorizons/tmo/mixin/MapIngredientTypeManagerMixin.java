package com.shyphanhorizons.tmo.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Caches GTCEu's resolved ingredient-function chain for each ingredient class
 * and capability content class. Both class dimensions use ClassValue, so a
 * long-lived outer class cannot pin a stopAt class or its defining mod
 * classloader through a strong Class-keyed map.
 */
@Mixin(targets = "com.gregtechceu.gtceu.api.recipe.lookup.ingredient.MapIngredientTypeManager", remap = false)
abstract class MapIngredientTypeManagerMixin {
    @Unique
    private static volatile ClassValue<ClassValue<AtomicReference<List<?>>>> tmo$resolvedTypes =
            tmo$newCacheGeneration();

    @Unique
    private static ClassValue<ClassValue<AtomicReference<List<?>>>> tmo$newCacheGeneration() {
        return new ClassValue<>() {
            @Override
            protected ClassValue<AtomicReference<List<?>>> computeValue(Class<?> ingredientClass) {
                return new ClassValue<>() {
                    @Override
                    protected AtomicReference<List<?>> computeValue(Class<?> stopAtClass) {
                        return new AtomicReference<>();
                    }
                };
            }
        };
    }

    /** Called reflectively by the optional GTCEu lifecycle hook. */
    @Unique
    public static void tmo$clearCache() {
        tmo$resolvedTypes = tmo$newCacheGeneration();
    }

    @Inject(method = "getTypesForClass", at = @At("HEAD"), cancellable = true, remap = false)
    private static void tmo$useCachedTypes(
            Class<?> objectClass,
            Class<?> stopAt,
            CallbackInfoReturnable<List<?>> cir) {
        List<?> cached = tmo$resolvedTypes.get(objectClass).get(stopAt).get();
        if (cached != null) {
            cir.setReturnValue((List) cached);
        }
    }

    @Inject(method = "getTypesForClass", at = @At("RETURN"), remap = false)
    private static void tmo$rememberResolvedTypes(
            Class<?> objectClass,
            Class<?> stopAt,
            CallbackInfoReturnable<List<?>> cir) {
        List<?> resolved = cir.getReturnValue();
        if (resolved != null) {
            tmo$resolvedTypes.get(objectClass).get(stopAt).set(resolved);
        }
    }

    @Inject(method = "registerMapIngredient", at = @At("RETURN"), remap = false)
    private static void tmo$invalidateAfterRegistration(CallbackInfo ci) {
        tmo$clearCache();
    }
}
