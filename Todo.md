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

## Phase 3 — Vertical Casting Station Block (2-tall) [DEPRECATED in favor of pipe system]
- [x] Implement `CastingStationBlock` (UPPER/LOWER DoubleBlockHalf, FACING, POURING, LIT, MOLD_TYPE)
- [x] Override `getPlacementState` / `setPlacedBy` to place both halves
- [x] Override `playerWillDestroy` to destroy both halves
- [x] Delegate interactions on either half to LOWER block entity
- [x] Implement `CastingStationBlockEntity` (stored on LOWER; 4 slots, melt/pour progress, molten fluid)
- [x] NBT save/load for block entity
- [x] Sync state to clients (getUpdateTag / getUpdatePacket)
- [x] Add LIT light level 13
- [x] Register block + block entity + BlockItem
- [x] Commit + push (phase 3)

## Phase 4 — Molds & Base Items
- [x] Register `weapon_mold` item
- [x] Register `mechanical_mold` item
- [x] Register coated trident items (stone-clad ... netherite-forged)
- [x] Add item models/textures (placeholder)
- [x] Add lang entries
- [x] Add Coated Arsenal creative tab
- [ ] Register wooden piston base item (`wooden_piston`) (deferred to Phase 6)
- [ ] Register coated piston items (deferred to Phase 6)
- [x] Commit + push

## Phase 5 — Station GUI / Interaction Logic
- [x] Right-click lower block to insert mold + base item
- [x] Right-click upper block to insert fuel + material (via same useItemOn)
- [x] Liquefaction timer (3s) -> molten ready
- [x] Pour trigger (right-click empty) -> POURING true for 2s
- [ ] Mismatched fluid/mold handling (clunk sound, no pour) (partial: recipe match check)
- [x] Cooling & extraction: retrieve coated item preserving enchantments/durability
- [ ] Hopper support (feed top, extract bottom) (deferred)
- [x] Commit + push

## Phase 6 — Custom Piston Behavior
- [x] Implement `CastPistonBlock` extending PistonBaseBlock with maxPushLimit + canPushObsidian
- [x] Implement `PistonPushLimitMixin` for push cap (MAX_PUSH_DEPTH override)
- [ ] Implement obsidian push (netherite) — deferred (requires isPushable mixin)
- [x] Sticky piston conversion via slime/honey (right-click)
- [x] Register coated sticky piston blocks + items + creative tab
- [x] Register coated piston blocks + items + creative tab
- [x] Commit + push

## Phase 7 — Rendering, Particles, Sounds
- [x] Implement floating name-tag GUI above mold (melt/extract status)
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

## Phase 9 — Pipe-Based Casting System (new)
- [x] Add Melter, Mold, Pipe blocks
- [x] Melter delegates to Mold BE through pipes (gravity flow)
- [x] MoldBlockEntity reuses casting logic
- [x] MOLD_TYPE syncs with inserted mold
- [ ] Add dedicated models for Melter/Pipe/Mold (currently iron_block placeholders)
- [ ] Redstone trigger for pour
- [ ] Hopper support
- [ ] Commit + push
