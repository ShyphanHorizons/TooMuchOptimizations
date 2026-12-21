package com.shyphanhorizons.tmo.cache;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * GTCEu ingredient-type lookup cache.
 *
 * Kept outside the Mixin package so its ClassValue implementation classes are
 * ordinary classes and are not processed by Mixin's inner-class generator.
 */
public final class IngredientTypeCache {
    private static volatile ClassValue<ClassValue<AtomicReference<List<?>>>> resolvedTypes =
            newCacheGeneration();

    private IngredientTypeCache() {
    }

    private static ClassValue<ClassValue<AtomicReference<List<?>>>> newCacheGeneration() {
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

    public static List<?> get(Class<?> ingredientClass, Class<?> stopAtClass) {
        return resolvedTypes.get(ingredientClass).get(stopAtClass).get();
    }

    public static void put(Class<?> ingredientClass, Class<?> stopAtClass, List<?> value) {
        if (value != null) {
            resolvedTypes.get(ingredientClass).get(stopAtClass).set(value);
        }
    }

    /** Replaces the cache generation, releasing all prior ClassValue associations. */
    public static void clear() {
        resolvedTypes = newCacheGeneration();
    }
}
