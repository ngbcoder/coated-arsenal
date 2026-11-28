# Todo — Coated Arsenal (weaponsreworked)

## Phase 0 — Project Scaffolding
- [x] Clone Fabric example mod (26.3 branch) into project root
- [x] Update `settings.gradle` (rootProject.name = weaponsreworked)
- [x] Update `gradle.properties` (group com.hoid, mod id, versions)
- [x] Update `build.gradle` (release 25, source/target 25)
- [x] Add `gradle/wrapper/gradle-wrapper.properties` (Gradle 9.8.2)
- [x] Download gradle wrapper (gradlew, gradlew.bat, wrapper jar)
- [x] Add `.gitignore`
- [x] Add `LICENSE` (MIT)
- [x] Create `fabric.mod.json` (id weaponsreworked, name Coated Arsenal, entrypoints)
- [x] Create main class `com.hoid.weaponsreworked.CoatedArsenalMod`
- [x] Create client class `com.hoid.weaponsreworked.client.CoatedArsenalModClient`
- [x] Create mixin configs (`weaponsreworked.mixins.json`, `weaponsreworked.client.mixins.json`)
- [x] Verify `./gradlew build` succeeds (Java 25)
- [x] Initial commit + push

## Phase 1 — Core Items & Recipe Overrides (Sword only)
- [x] Create `ModItems` registration class
- [x] Register `stone_clad_sword` item
- [x] Register `iron_coated_sword` item
- [x] Register `gold_gilded_sword` item
- [x] Register `diamond_infused_sword` item
- [x] Register `netherite_forged_sword` item
- [x] Add item models/textures (placeholder)
- [x] Add lang entries (en_us) for all new items
- [x] Add vanilla recipe overrides to disable `stone_sword`
- [x] Add vanilla recipe override to disable `iron_sword`
- [x] Add vanilla recipe override to disable `golden_sword`
- [x] Add vanilla recipe override to disable `diamond_sword`
- [x] Add vanilla recipe override to disable `netherite_sword` (smithing)
- [x] Add vanilla recipe override to disable `copper_sword`
- [ ] Verify wooden sword recipe remains (in-game check)
- [x] Commit + push (items)

## Phase 2 — Coating Recipe System
- [x] Define `CoatingRecipe` JSON schema (input weapon, melted material, min heat, output weapon)
- [x] Implement `CoatingRecipe` class + serializer
- [x] Register recipe type & serializer
- [x] Add coating recipes JSON for all 5 tiers (sword)
- [x] Commit + push

## Phase 3 — 2-Wide Casting Foundry Block
- [ ] Implement `FoundryBlock` (LEFT/RIGHT blockstate, facing, synchronized breaking)
- [ ] Implement `FoundryBlockEntity` (4 slots, meltTime, coatTime, NBT)
- [ ] Create Blockbench model (32x16x16, left crucible + right basin)
- [ ] Add block states / block model JSON
- [ ] Register block + block entity
- [ ] Add LIT blockstate (light 13)
- [ ] Commit + push

## Phase 4 — Foundry GUI & Logic
- [ ] Implement `FoundryScreenHandler` (4 slots + progress sync)
- [ ] Implement `FoundryScreen` client GUI + progress bar
- [ ] Wire melt timer + coat timer logic in block entity
- [ ] Consume fuel based on tier min heat
- [ ] Output coated weapon preserving enchantments/durability
- [ ] Add smoke/spark particles on completion
- [ ] Add sounds (sizzle, anvil clang, steam hiss)
- [ ] Commit + push

## Phase 5 — Polish & Combat (deferred)
- [ ] Custom weapon types (Spear, Warhammer, Dagger)
- [ ] Reach/speed stats
- [ ] Dynamic textures showing wood core
- [ ] Config / balance tuning
- [ ] Commit + push
