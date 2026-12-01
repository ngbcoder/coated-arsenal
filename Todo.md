# Todo — Coated Arsenal (weaponsreworked)

## M0 — Project Scaffolding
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

## M1 — Core Items & Recipe Overrides (Sword only)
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

## M2 — Coating/Casting Recipe System
- [x] Define `CoatingRecipe` JSON schema (input weapon, melted material, min heat, output weapon)
- [x] Implement `CoatingRecipe` class + serializer
- [x] Register recipe type & serializer
- [x] Add coating recipes JSON for all 5 tiers (sword)
- [x] Adapt recipe to v2 schema (required_mold, base_item, molten_material, min_heat_tier, result)
- [x] Add mold item requirements (weapon_mold, mechanical_mold)
- [x] Commit + push

## M3 — Vertical Casting Station Block (2-tall) [DEPRECATED in favor of pipe system]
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

## M4 — Molds & Base Items
- [x] Register `weapon_mold` item
- [x] Register `mechanical_mold` item
- [x] Register coated trident items (stone-clad ... netherite-forged)
- [x] Add item models/textures (placeholder)
- [x] Add lang entries
- [x] Add Coated Arsenal creative tab
- [ ] Register wooden piston base item (`wooden_piston`) (deferred to Phase 6)
- [ ] Register coated piston items (deferred to Phase 6)
- [x] Commit + push

## M5 — Station GUI / Interaction Logic
- [x] Right-click lower block to insert mold + base item
- [x] Right-click upper block to insert fuel + material (via same useItemOn)
- [x] Liquefaction timer (3s) -> molten ready
- [x] Pour trigger (right-click empty) -> POURING true for 2s
- [x] Mismatched fluid/mold handling (clunk sound, no pour) (partial: recipe match check)
- [x] Cooling & extraction: retrieve coated item preserving enchantments/durability
- [x] Hopper support (feed top, extract bottom)
- [x] Commit + push

## M6 — Custom Piston Behavior
- [x] Implement `CastPistonBlock` extending PistonBaseBlock with maxPushLimit + canPushObsidian
- [x] Implement `PistonPushLimitMixin` for push cap (MAX_PUSH_DEPTH override)
- [x] Implement obsidian push (netherite)
- [x] Sticky piston conversion via slime/honey (right-click)
- [x] Register coated sticky piston blocks + items + creative tab
- [x] Register coated piston blocks + items + creative tab
- [x] Commit + push

## M7 — Rendering, Particles, Sounds
- [x] Implement floating name-tag GUI above mold (melt/extract status)
- [x] Implement `CastingStationRenderer` (BER): upper fluid quad, pouring stream quad, in-mold item render
- [x] Melting particles (smoke/flame) + sounds
- [x] Pouring particles (dripping lava) + sounds
- [x] Hardening particles (steam cloud) + sounds (anvil land + lava extinguish)
- [x] Commit + push

## M8 — Polish
- [ ] Enchantment & durability transfer verification
- [ ] Redstone automation testing
- [ ] Config/balance tuning
- [ ] Commit + push

## M9 — Pipe-Based Casting System (new)
- [x] Add Melter, Mold, Pipe blocks
- [x] Melter delegates to Mold BE through pipes (gravity flow)
- [x] MoldBlockEntity reuses casting logic
- [x] MOLD_TYPE syncs with inserted mold
- [ ] Add dedicated models for Melter/Pipe/Mold (currently iron_block placeholders)
- [ ] Redstone trigger for pour
- [ ] Hopper support
- [ ] Commit + push

## M10 — Coated Tools
- [x] Register coated pickaxe items (stone-clad ... netherite-forged) with proper mining levels/speeds
- [x] Register coated shovel items
- [x] Register coated axe items
- [x] Register coated hoe items
- [x] Add item models/textures (placeholder)
- [x] Add lang entries
- [x] Add to creative tab (TOOLS)
- [x] Add coating recipes (weapon_mold? new tool_mold?) for all tiers x tool types
- [x] Disable vanilla stone/iron/gold/diamond/netherite tool recipes (data overrides)
- [x] Verify wooden tool recipes remain
- [x] Durability/enchantment transfer on cast
- [x] Commit + push

## M11 — Custom Weapon Types (Spear / Warhammer / Dagger)
- [ ] Register spear item class with extended reach (+1.5) and sprint/mount bonus damage
- [ ] Register warhammer item class with high knockback and armor-pierce %
- [ ] Register dagger item class with very fast speed, short reach, backstab bonus (hit from behind)
- [ ] Add coated variants for each custom weapon across all 5 tiers
- [ ] Add base wooden recipes on crafting table
- [ ] Add coating recipes (weapon_mold) for each tier
- [ ] Add item models/textures
- [ ] Add lang entries
- [ ] Add to creative tab (COMBAT)
- [ ] Tuning pass on attack speeds/reach/damage
- [ ] Commit + push

## M12 — Coated Armor
- [ ] Register coated helmet/chestplate/leggings/boots for all 5 tiers
- [ ] Create armor material definitions (defense, toughness, knockback resistance, enchantability)
- [ ] Add armor textures (layer_1/layer_2) per tier
- [ ] Add armor mold item (armor_mold) and mechanical? reuse mold
- [ ] Add coating recipes (armor_mold) for all tiers x slots
- [ ] Disable vanilla tiered armor recipes
- [ ] Durability/enchantment transfer on cast
- [ ] Commit + push

## M13 — Per-Tier Special Abilities
- [ ] Stone-Clad: explosion resistance / knockback resistance
- [ ] Iron-Coated: standard, +durability
- [ ] Gold-Gilded: speed boost on hit / faster attack recovery
- [ ] Diamond-Infused: bonus knockback / extra reach
- [ ] Netherite-Forged: fire aspect / lava immunity / knockback resistance
- [ ] Implement via attribute modifiers or mixins on coated items
- [ ] Balance tuning
- [ ] Commit + push

## M14 — New Casting Tiers (Copper / Amethyst / Echo)
- [ ] Add COPPER tier (between wood and stone? or after stone) with copper ingot + low fuel
- [ ] Add AMETHYST tier (mid-high) with amethyst shards + medium fuel
- [ ] Add ECHO (sculk/echo shard) end-game tier beyond netherite
- [ ] Register coated item variants for all applicable types for new tiers
- [ ] Add recipes, lang, textures, creative tab entries
- [ ] Rebalance existing tiers if needed
- [ ] Commit + push

## M15 — Enchantment Transfer & Upgrade Recipes
- [ ] Preserve enchantments/durability on every cast (verify all paths)
- [ ] Add lapis-based enchantment upgrade pour (pour lapis to add enchantability/random enchant)
- [ ] Add repair pour (pour iron/gold nuggets to repair durability)
- [ ] Add "re-coat" to change tier without losing enchants
- [ ] Handle cursed enchantments correctly
- [ ] Commit + push

## M16 — Automation & Redstone Enhancements
- [ ] Redstone trigger for pour (power upper block)
- [ ] Hopper support: feed top (fuel/material), extract bottom (result)
- [ ] Mold auto-swap / eject on completion
- [ ] Multi-output casting chains via pipes (gravity flow routing)
- [ ] Comparator output for progress (melt/pour state)
- [ ] Pipe placement rules (directional, junctions)
- [ ] Commit + push

## M17 — Cosmetic Upgrades
- [ ] Tier-based particle trails on weapons
- [ ] Glowing weapon effect for diamond/netherite/echo tiers
- [ ] Dynamic textures showing wood core beneath coating
- [ ] Custom model variants per tier
- [ ] Casting station animations polish (pour stream, fluid rise)
- [ ] Sound design pass (melting, pouring, hardening)
- [ ] Commit + push

## M18 — Advancements & Progression Tracking
- [x] Create advancement tree JSON (root: craft wooden weapon)
- [x] Advancements for each tier reached
- [x] Advancements for casting first piston
- [x] Advancements for coated armor set (piston/foundry path)
- [x] Advancements for redstone automation
- [x] Custom advancement icons
- [x] Commit + push

## M19 — Config & Balance
- [ ] Data-driven config for stats, push limits, durability, fuel requirements
- [ ] Expose tier stats as data (JSON) for easy modpack tuning
- [ ] Add config validation
- [ ] Document config options
- [ ] Commit + push
