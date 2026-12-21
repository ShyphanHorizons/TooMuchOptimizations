# Too Much Optimizations

A combined optimization distribution for Minecraft 1.21.1 / NeoForge / Java 21.

## Included

- **Collections Of Optimizations NeoForge 1.1.1** is bundled as a Jar-in-Jar mod dependency. This provides a set of targeted vanilla and optional-mod optimizations. Its own mod metadata and license are retained inside the outer jar.
- **GTCEu ingredient type lookup cache.** GTCEu resolves the runtime ingredient class hierarchy repeatedly while converting recipe ingredients. This mod caches the resolved function chain by ingredient class and capability content class, and invalidates the cache whenever GTCEu registers another ingredient function.
- **GTCEu class-lifecycle-safe cache storage.** The lookup cache uses `ClassValue` rather than a global map with strong `Class<?>` keys. Cache generations are replaced at registration and reset at server start/stop, avoiding a long-lived global key map across integrated-server sessions.
- **GTCEu temporary ingredient-pool cleanup.** GTCEu's `MapIngredientPool` is an interning aid used while building recipe lookup databases, not the recipe database itself. The pool is cleared after initial recipe loading and when a server stops. Existing recipes retain their own ingredient references and remain usable.
- GTCEu remains optional. The mod does not bundle GregTech itself.

## Compatibility notes

This is an additive optimization layer, not a replacement for the performance mods already in a pack. The supplied 1.21.1 mod-list log already contains **FerriteCore 7.0.3**, **ModernFix 5.28.0**, and **C2ME 0.4.0-alpha.0.124**. They are intentionally not bundled again: duplicate mod IDs and overlapping mixins can cause loader conflicts. Collections Of Optimizations is included as the existing targeted integration set.

The GTCEu integration is optional and uses reflection so packs without GTCEu can load the same jar. No machine ticking, recipe semantics, world generation, or machine behavior is disabled or throttled.

## What this mod cannot do

- It cannot change the launcher's `-Xmx` heap limit after the JVM has started.
- It cannot guarantee that an entire large modpack fits in 4 GB. Actual peak heap depends on loaded content, resource packs, world data, active machines, entities, and player activity.
- It does not patch unrelated Create, Mekanism, AE2, or world-generation internals without a version-specific implementation and compatibility test. Those mods must not be modified through speculative mixins.

## Build

Requires Java 21 and Gradle 8.10.2+.

```bash
gradle build
```

Output: `build/libs/TooMuchOptimizations-0.1.0.jar`.

## Upstream attribution

- Original Forge project: Misanthropy, [Collections Of Optimizations](https://github.com/Linggango/Collections-Of-Optimizations).
- NeoForge 1.21.1 port bundled here: [GLDYM/Collections-Of-Optimizations-Neoforge](https://github.com/GLDYM/Collections-Of-Optimizations-Neoforge), packaged from the published 1.1.1 NeoForge release. Its own license notices are preserved in the nested jar.
- GregTech CEu integration uses the public GTCEu API reflectively and does not redistribute GTCEu.
