package com.shyphanhorizons.tmo.mixin;

import com.shyphanhorizons.tmo.cache.IngredientTypeCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Caches GTCEu's resolved ingredient-function chain for each ingredient class
 * and capability content class. The cache implementation is deliberately kept
 * outside the Mixin package to avoid unsupported nested generated inner classes.
 */
@Mixin(targets = "com.gregtechceu.gtceu.api.recipe.lookup.ingredient.MapIngredientTypeManager", remap = false)
abstract class MapIngredientTypeManagerMixin {

    /** Called reflectively by the optional GTCEu lifecycle hook. */
    public static void tmo$clearCache() {
        IngredientTypeCache.clear();
    }

    @Inject(method = "getTypesForClass", at = @At("HEAD"), cancellable = true, remap = false)
    private static void tmo$useCachedTypes(
            Class<?> objectClass,
            Class<?> stopAt,
            CallbackInfoReturnable<List<?>> cir) {
        List<?> cached = IngredientTypeCache.get(objectClass, stopAt);
        if (cached != null) {
            cir.setReturnValue((List) cached);
        }
    }

    @Inject(method = "getTypesForClass", at = @At("RETURN"), remap = false)
    private static void tmo$rememberResolvedTypes(
            Class<?> objectClass,
            Class<?> stopAt,
            CallbackInfoReturnable<List<?>> cir) {
        IngredientTypeCache.put(objectClass, stopAt, cir.getReturnValue());
    }

    @Inject(method = "registerMapIngredient", at = @At("RETURN"), remap = false)
    private static void tmo$invalidateAfterRegistration(CallbackInfo ci) {
        IngredientTypeCache.clear();
    }
}
