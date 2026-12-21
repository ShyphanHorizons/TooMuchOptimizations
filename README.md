# Too Much Optimizations

A combined distribution for Minecraft 1.21.1 / NeoForge / Java 21.

## Included

- **Collections Of Optimizations NeoForge 1.1.1** is bundled as a Jar-in-Jar mod dependency. This is the available NeoForge 1.21.1 port of the original Collections Of Optimizations project, with its own mod metadata and license retained inside the outer jar.
- **GregTech CEu lifecycle cleanup** is provided by this project. After the initial server recipe load and when the server stops, it clears GTCEu's temporary `MapIngredientPool` interning index. The recipe lookup database retains its own ingredient references; the pool is used while the lookup database is populated to canonicalize duplicate ingredient objects. It is deliberately not cleared on per-player datapack synchronization, because that event is not a global reload boundary.
- GTCEu remains optional. The mod does not bundle GregTech itself.

The outer file is named `TooMuchOptimizations.jar`. NeoForge will discover both mod entries from that single file; the bundled Collections port keeps its own mod ID so its existing config and mixin registration continue to work.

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
