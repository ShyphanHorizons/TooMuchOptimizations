# Too Much Optimizations

A NeoForge 1.21.1 / Java 21 optimization mod.

## Current implementation

- Optional GregTech CEu integration: after the server finishes loading its datapack recipes, release GTCEu's temporary `MapIngredientPool` interning index. The recipe lookup database retains its own ingredient references; the pool is only used during population to canonicalize duplicate ingredient objects.
- Clear that temporary pool again when the integrated/dedicated server stops.
- GTCEu is optional at runtime. The mod does not bundle GregTech.

## Build

```bash
./gradlew build
```

Output: `build/libs/TooMuchOptimizations-0.1.0.jar`.

## Scope / provenance

This is a native NeoForge implementation, not a binary merge. The original Collections Of Optimizations project targets Forge 1.20.1 and contains a large set of mod-specific mixins; those mixins are not copied blindly into a different Minecraft/loader version. More optimizations will be ported individually with version-specific verification.

GregTech CEu is an optional integration target. This project does not redistribute GTCEu.
