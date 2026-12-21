# Too Much Optimizations

A native NeoForge 1.21.1 / Java 21 optimization mod.

## Current implementation

- Optional GregTech CEu integration: after datapack synchronization completes, release GTCEu's temporary `MapIngredientPool` interning index. The recipe lookup database retains its own ingredient references; the pool is used while the lookup database is populated to canonicalize duplicate ingredient objects.
- Clear that temporary pool again when the integrated/dedicated server stops.
- GTCEu is optional at runtime. The mod does not bundle GregTech and does not require one exact GTCEu version.

## Build

Requires Gradle 8.10.2+ and Java 21.

```bash
gradle build
```

Output: `build/libs/TooMuchOptimizations-0.1.0.jar`.

## Scope / provenance

This is a native NeoForge implementation, not a binary merge. The original Collections Of Optimizations project targets Forge 1.20.1 and contains a large set of mod-specific mixins; those mixins are not copied blindly into a different Minecraft/loader version. They must be ported and verified individually.

GregTech CEu is an optional integration target. This project does not redistribute GTCEu.
