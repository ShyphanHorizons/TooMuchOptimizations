# Too Much Optimizations

A combined optimization distribution for Minecraft 1.21.1 / NeoForge 21.1.265 / Java 21.

## Included optimizations

- **Collections Of Optimizations NeoForge** is bundled as a Jar-in-Jar dependency. The packaged build contains 270 mixin entries, including 82 vanilla mixins and targeted integrations for installed optional mods such as Create, Curios, Alex's Mobs, Cataclysm, and others. The upstream mod keeps its own mod ID, metadata, mixins, and license notices.
- **GTCEu ingredient type lookup cache.** Caches the resolved ingredient-function chain by runtime ingredient class and capability content class. The cache stores resolved lists rather than repeatedly walking the superclass chain.
- **Classloader-safe cache keys.** Both class dimensions use nested `ClassValue` instances; there is no global strong-key `Map<Class<?>, ...>` retaining stop-at classes. Cache generations are swapped atomically when GTCEu registers another ingredient function.
- **GTCEu lifecycle cleanup.** Replaces the lookup-cache generation and clears GTCEu's temporary `MapIngredientPool` after the initial server recipe load and when the server stops. It does not clear GTCEu's recipe database or recipe ingredients.
- **Optional integration.** GTCEu is not bundled and remains optional; reflection keeps the mod loadable without GTCEu.

## Existing performance-mod compatibility

This project is additive. It does not bundle duplicate copies of FerriteCore, ModernFix, or C2ME when those are already installed. Do not install overlapping performance mods blindly: compare mod IDs and mixin coverage first.

## Scope and known gaps

This build includes the bundled Collections Of Optimizations patches and the GTCEu lookup/lifecycle integration. It is **not** a universal patch set for every mod in a pack. In particular, this repository currently has no dedicated implementation for AE2, Mekanism, MineColonies, or every other optional mod. Those require exact target versions, source/API inspection, and runtime compatibility tests; speculative mixins are intentionally not enabled.

No gameplay content, machines, recipes, or world generation is removed or throttled. The mod does not change the launcher's `-Xmx` heap limit. Lower memory use and higher TPS are workload-dependent and must be measured in the target pack.

## Build

Requires Java 21 and Gradle 8.10.2+.

```bash
gradle build
```

Output: `build/libs/TooMuchOptimizations-0.2.0.jar`.

## Upstream attribution

- Original Forge project: Misanthropy, [Collections Of Optimizations](https://github.com/Linggango/Collections-Of-Optimizations).
- NeoForge 1.21.1 port bundled here: [GLDYM/Collections-Of-Optimizations-Neoforge](https://github.com/GLDYM/Collections-Of-Optimizations-Neoforge). Its own license notices are preserved in the nested jar.
- GregTech CEu integration uses the public GTCEu API reflectively and does not redistribute GTCEu.
