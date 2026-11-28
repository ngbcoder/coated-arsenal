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
- [x] Add vanilla recipe overrides to disable `stone_sword`, `iron_sword`, `golden_sword`, `diamond_sword`, `copper_sword`
- [x] Add vanilla recipe override to disable `netherite_sword` (smithing)
- [ ] Verify wooden sword recipe remains (in-game check)
- [x] Commit + push (items)

## Phase 2 — Coating/Casting Recipe System
- [x] Define `CoatingRecipe` JSON schema (input weapon, melted material, min heat, output weapon)
- [x] Implement `CoatingRecipe` class + serializer
- [x] Register recipe type & serializer
- [x] Add coating recipes JSON for all 5 tiers (sword)
- [ ] Adapt recipe to v2 schema (required_mold, base_item, molten_material, min_heat_tier, result)
- [ ] Add mold item requirements (weapon_mold, mechanical_mold)
- [x] Commit + push

## Phase 3 — Vertical Casting Station Block (2-tall)
- [ ] Implement `CastingStationBlock` (UPPER/LOWER DoubleBlockHalf, FACING, POURING, LIT, MOLD_TYPE)
- [ ] Override `getPlacementState` / `onPlaced` to place both halves
- [ ] Override `onBreak` to destroy both halves and drop inventory
- [ ] Delegate interactions on either half to LOWER block entity
- [ ] Implement `CastingStationBlockEntity` (stored on LOWER; moldSlot, baseItemSlot, materialSlot, fuelSlot, meltProgress, pourProgress, moltenFluidAmount, moltenFluidType)
- [ ] NBT save/load for block entity
- [ ] Sync state to clients (toUpdateTag / BlockEntityUpdateS2CPacket)
- [ ] Add LIT light level 13
- [ ] Register block + block entity + BlockItem
- [ ] Commit + push

## Phase 4 — Molds & Base Items
- [ ] Register `weapon_mold` item
- [ ] Register `mechanical_mold` item
- [ ] Register wooden trident item (if not vanilla) / use vanilla wooden trident
- [ ] Register wooden piston base item (`wooden_piston`)
- [ ] Register coated trident items (stone-clad ... netherite-forged)
- [ ] Register coated piston items (stone-clad ... netherite-forged) with tier push limits
- [ ] Add item models/textures (placeholder)
- [ ] Add lang entries
- [ ] Commit + push

## Phase 5 — Station GUI / Interaction Logic
- [ ] Right-click lower block to insert mold + base item
- [ ] Right-click upper block to insert fuel + material
- [ ] Liquefaction timer (3-5s) -> molten fluid amount
- [ ] Pour trigger (right-click spout or redstone) -> POURING true for 2s
- [ ] Mismatched fluid/mold handling (clunk sound, no pour)
- [ ] Cooling & extraction: retrieve coated item preserving enchantments/durability
- [ ] Hopper support (feed top, extract bottom)
- [ ] Commit + push

## Phase 6 — Custom Piston Behavior
- [ ] Implement `CastPistonBlock` extending PistonBlock with maxPushLimit + canPushObsidian
- [ ] Implement `PistonHandlerMixin` for push cap + obsidian push
- [ ] Sticky piston conversion via slimeball
- [ ] Commit + push

## Phase 7 — Rendering, Particles, Sounds
- [ ] Implement `CastingStationRenderer` (BER): upper fluid quad, pouring stream quad, in-mold item render
- [ ] Melting particles (smoke/flame) + sounds
- [ ] Pouring particles (dripping lava) + sounds
- [ ] Hardening particles (steam cloud) + sounds (anvil land + lava extinguish)
- [ ] Commit + push

## Phase 8 — Polish
- [ ] Enchantment & durability transfer verification
- [ ] Redstone automation testing
- [ ] Config/balance tuning
- [ ] Commit + push
