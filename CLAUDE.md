# LivestreamMod

A Minecraft Java Edition 26.1.2 Fabric mod. TODO: one or two sentences on what the mod actually does.

## Stack

- Minecraft: 26.1.2
- Fabric Loader: 0.19.2 (the mod declares `>=0.19.2` in `fabric.mod.json` to match the loader version actually installed in the target launcher profile; 0.19.3 is the newer "stable" build but isn't required by anything this mod uses)
- Fabric API: 0.154.2+26.1.2
- Fabric Loom: 1.17-SNAPSHOT (plugin id `net.fabricmc.fabric-loom` — **not** `-remap`, see Mappings section)
- Java: 25 — `org.gradle.java.home` in `gradle.properties` pins the Gradle daemon to a JDK 25 install regardless of the shell default `java`
- Mod id: `livestreammod` — package root: `com.livestreammod`

This project was originally scaffolded for Minecraft 1.21.4, then migrated to 26.1.2 after discovering the actual installed game/launcher was on 26.1.2. That migration touched more than version numbers — see Mappings section below for what actually changed.

## Commands

- `./gradlew build` — compile and run checks, no game window. Use this to verify changes, not `runClient`.
- `./gradlew runClient` — launch a dev client with the mod loaded.
- `./gradlew runServer` — launch a dev server.
- `./gradlew genSources` — generate readable decompiled MC source for IDE navigation.

## Project structure

This project uses Loom's **split environment source sets** (`splitEnvironmentSourceSets()` in `build.gradle`), so client-only code is physically separated rather than gated by `@Environment` annotations:

```
src/main/java/com/livestreammod/
  LivestreamModMod.java          ModInitializer — server+client common setup
  init/ModBlocks.java            block registration
  init/ModItems.java             item registration
  block/                         custom Block subclasses
  mixin/                         mixins (only if fabric.mod.json declares livestreammod.mixins.json)
  world/                         world generation (configured/placed features hookup)
src/client/java/com/livestreammod/client/
  LivestreamModClientMod.java    ClientModInitializer — client-only setup (rendering, keybinds)
  mixin/                         client-only mixins (declared separately in fabric.mod.json with "environment": "client")
src/main/resources/
  fabric.mod.json                mod metadata, entrypoints, dependencies
  assets/livestreammod/
    blockstates/                 block → model mapping per state
    models/block/                block geometry/textures (also parented by item definitions)
    items/                       item model *definitions* — see gotcha below, NOT models/item/
    textures/block/, textures/item/
    lang/en_us.json
  data/livestreammod/
    loot_table/blocks/
    worldgen/configured_feature/, worldgen/placed_feature/
```

Registration convention: new blocks/items go through `init/ModBlocks.java` / `init/ModItems.java`, called once from `LivestreamModMod.onInitialize()`. Don't scatter registry calls across feature classes.

Anything server-usable (blocks, items, world features) must live under `src/main/java`, not `src/client/java` — the client source set is only loaded on the client and won't exist on a dedicated server.

## Mappings & Mojang API notes

As of 26.1.2, Minecraft ships **fully unobfuscated** — there is no obfuscated-to-Mojang remapping step at all. Fabric's intermediary layer is `net.fabricmc:intermediary:0.0.0`, a pure identity passthrough. That's why the Loom plugin id is `net.fabricmc.fabric-loom` (not `-remap`), dependencies use `implementation` instead of `modImplementation`, and `./gradlew build` produces no `remapJar`/`remapSourcesJar` tasks — the compiled jar already has final names, nothing to remap.

**API names have moved since 1.21.4** — verify against the actual jar rather than assuming an older Yarn/Mojang-mapped name still applies. Known renames encountered so far:
- `ResourceLocation` → `Identifier` (yes, this reverses the old Yarn-vs-Mojang naming — Mojang's own class is now called `Identifier`). Same static factory: `Identifier.fromNamespaceAndPath(ns, path)`.
- Fabric API's creative-tab hookup moved modules: `net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents` (module `fabric-item-group-api-v1`) → `net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents` (module `fabric-creative-tab-api-v1`). `.modifyEntriesEvent(key)` → `.modifyOutputEvent(key)`, callback type `FabricCreativeModeTabOutput` (still has `.accept(ItemLike)` via `CreativeModeTab.Output`'s default methods).
- `net.minecraft.world.level.block.LeavesBlock` is now **abstract** (`codec()` and `spawnFallingLeavesParticle(...)` are abstract members) — don't instantiate it directly. Use a concrete subclass:
  - `UntintedParticleLeavesBlock(float leafParticleChance, ParticleOptions leafParticle, BlockBehaviour.Properties)` — fixed-color leaves with no biome tint (used for `livestreammod:brown_leaves`, reusing `ParticleTypes.PALE_OAK_LEAVES` for the falling-leaf particle since there's no dedicated "brown" particle).
  - `TintedParticleLeavesBlock(float, BlockBehaviour.Properties)` — biome-tinted leaves (oak/birch/spruce-style), uses `ParticleTypes.TINTED_LEAVES` internally.
  - `MangroveLeavesBlock` — mangrove-specific propagule behavior.
- `BlockBehaviour.Properties` builder methods (`of()`, `mapColor()`, `strength()`, `sound()`, `noOcclusion()`, `randomTicks()`, `ignitedByLava()`, `setId(ResourceKey<Block>)`) are unchanged from 1.21.4.
- `Registries.BLOCK` / `Registries.ITEM` / `Registries.CREATIVE_MODE_TAB` (in `net.minecraft.core.registries.Registries`) and `BuiltInRegistries.BLOCK` / `.ITEM` (in `net.minecraft.core.registries.BuiltInRegistries`) are unchanged.
- Some vanilla `ResourceKey` constants (e.g. `CreativeModeTabs.NATURAL_BLOCKS`) are **private** — reconstruct the equivalent key yourself via `ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("minecraft", "<tab_id>"))`. `ResourceKey` interns by `(registry, location)`, so the reconstructed key is reference-equal to vanilla's internal one.
- **Block/Item ids must be set in `Properties` at construction time.** A missing id throws `NullPointerException: Block id not set` — define the `ResourceKey<Block>` (or `ResourceKey<Item>`) constant *before* the block/item field, and pass it via `.setId(key)`.
- **`models/item/<id>.json` is dead — it is never read.** As of this era, every item needs an entry at `assets/<namespace>/items/<id>.json` (a top-level `items/` folder, not nested under `models/`) using the new item-definition format:
  ```json
  { "model": { "type": "minecraft:model", "model": "<namespace>:block/<id>" } }
  ```
  Confirmed by extracting vanilla's own client jar — there is no `models/item/oak_leaves.json` anywhere in it, only `items/oak_leaves.json`. A block-item whose model only exists under `models/item/` will compile and place fine in-world but render with **no icon at all** in inventory/hand/hotbar. If the block has a biome tint (grass-colored leaves, tinted glass, etc.), add a `"tints"` array to the definition (see vanilla `items/oak_leaves.json`); untinted blocks (see `items/pale_oak_leaves.json`) omit it.

To check any class/method that isn't listed above, don't guess from memory — extract and `javap` the actual mapped jar (`~/.gradle/caches/fabric-loom/minecraftMaven/net/minecraft/minecraft-common-deobf/26.1.2/minecraft-common-deobf-26.1.2.jar`, and for Fabric API modules the versioned jars under `~/.gradle/caches/modules-2/files-2.1/net.fabricmc.fabric-api/`), or run `./gradlew genSources` and read the decompiled source.

## Verifying changes

- `./gradlew build` compiles and validates resources (datapack JSON schema errors surface here) — run this before considering a change done.
- To actually see a block/item/feature in-game, `./gradlew runClient`, open a world, and check it directly (F3+H for advanced tooltips, `/give`, creative inventory search). Compiling clean doesn't mean the block state/model JSON is wired correctly — a missing blockstate or model shows up as the purple/black "missing texture" model only at runtime.
- Dev-environment mods folder is separate from any regular launcher profile — don't confuse `run/mods/` (dev sandbox, auto-managed by Loom) with a real launcher's `mods/` folder when testing against the released jar.
- To install in a real (non-dev) launcher profile: `./gradlew build` produces `build/libs/livestreammod-<version>.jar` — copy that (not anything under `build/devlibs/`) into the profile's `mods` folder, alongside a matching Fabric API jar. The launcher profile needs Fabric Loader ≥ 0.19.2 and Minecraft 26.1.2 or the mod will refuse to load with an "Incompatible mods found" error.

## Conventions

- Don't add mixins speculatively — only create `livestreammod.mixins.json` (or `livestreammod.client.mixins.json` for client-only) and a `mixin/` class when Fabric API has no non-mixin hook for the behavior needed. Check Fabric API's events/callbacks first.
- Keep registry classes (`ModBlocks`, `ModItems`) as flat lists of `public static final` fields plus one `register()` method — no abstraction beyond that until there's an actual second mod's worth of duplication to justify it.
