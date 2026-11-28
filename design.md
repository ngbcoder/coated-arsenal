# Mod Design Document: Molten Forged

## 1. Overview
* **Mod Name:** (Working Title) *Molten Forged* / *Coated Arsenal*
* **Platform & Loader:** Minecraft Java Edition (1.21+), Fabric API
* **Core Concept:** Replaces traditional tiered weapon crafting. Every weapon starts as a **wooden base** and is upgraded sequentially by melting raw materials in a custom **2-wide Foundry Station** and physically coating the weapon.

---

## 2. Gameplay Loop & Progression

### Core Loop
1. **Craft Base Weapon:** The player crafts a standard wooden weapon (Sword, Axe, Spear, Warhammer, etc.) on a Crafting Table.
2. **Gather & Fuel:** The player places raw ore/ingots and fuel (Coal, Blaze Powder, Lava Bucket) into the left crucible of the **Casting Foundry**.
3. **Melt & Coat:** Once the metal liquefies, the player places their current weapon into the right-side casting basin. After a short timer, the molten material coats the weapon, advancing it one tier while preserving existing enchantments and durability.

### Progression Tiers
| Tier | Base Weapon Required | Melting Material | Fuel Requirement | Visual Change |
| :--- | :--- | :--- | :--- | :--- |
| **0. Base** | None (Crafted) | Sticks + Planks | None | Raw wood |
| **1. Stone-Clad** | Wood Weapon | Cobblestone / Stone | Low (Coal) | Rough stone edges strapped to wood |
| **2. Iron-Coated** | Stone-Clad Weapon | Iron Ingot | Medium (Coal) | Smooth metallic sheen over wood core |
| **3. Gold-Gilded** | Iron-Coated Weapon | Gold Ingot | Medium (Coal) | Ornate gold plating |
| **4. Diamond-Infused** | Gold-Gilded Weapon | Diamond | High (Blaze Powder) | Crystalline blue edge encasing the blade |
| **5. Netherite-Forged** | Diamond-Infused Weapon | Netherite Ingot | Extreme (Lava Bucket) | Dark, charred obsidian-alloy finish |

---

## 3. Custom Workstation: The Casting Foundry (2-Wide)

### Physical Structure
* **Dimensions:** 2 blocks wide × 1 block tall × 1 block deep ($32 \times 16 \times 16$ pixels in Blockbench).
* **Left Block (Smelting Crucible):** Features a firebox, bellows, and a basin where solid ingots visibly melt into glowing liquid.
* **Right Block (Casting Anvil/Trough):** Features a weapon rack/mold where the weapon lies flat while molten metal pours over it.

### UI & Slots (`FoundryScreenHandler`)
* **Slot 0 (Material Input):** Accepts raw ingots, gems, or cobblestone.
* **Slot 1 (Fuel Input):** Accepts furnace fuels (higher tiers require hotter fuels).
* **Slot 2 (Weapon Input):** Accepts the valid lower-tier weapon.
* **Slot 3 (Output):** Displays the newly coated weapon once the progress bar finishes.

### Audio & Visual Feedback
* **Particles:** Smoke rising from the left chimney; orange/yellow lava-like sparks when coating completes.
* **Sound Effects:** Bubble/sizzle sounds during melting; a heavy anvil clang + steam hiss (`block.lava.extinguish`) when the coated weapon finishes.
* **Block States:** `LIT` (boolean) to illuminate the firebox and emit light level 13 while active.

---

## 4. Weapon Rework Mechanics

### Vanilla Recipe Overrides
* All standard tiered weapon recipes (`stone_sword`, `iron_sword`, `diamond_sword`, etc.) are disabled via data pack overrides (`data/minecraft/recipe/`).
* Only wooden base recipes remain craftable on a standard Crafting Table.

### Custom Weapon Roster (Optional Expansion)
| Weapon Type | Attack Speed | Reach | Special Mechanic |
| :--- | :--- | :--- | :--- |
| **Sword** | Balanced ($1.6$) | Standard ($3.0$) | Classic sweeping edge attack |
| **Spear** | Fast ($2.0$) | Extended ($+1.5$) | Bonus damage while sprinting or mounted |
| **Warhammer** | Slow ($0.9$) | Standard ($3.0$) | High knockback; ignores a percentage of armor |
| **Dagger** | Very Fast ($2.8$) | Short ($-0.5$) | Bonus backstab damage when hitting from behind |

---

## 5. Technical Architecture (Fabric Java)

### Key Packages & Classes
* `com.yourname.mod.block`:
  * `FoundryBlock.java`: Handles 2-wide placement (`LEFT`/`RIGHT` blockstate property), directional facing, and synchronized breaking so destroying either half drops the whole block.
* `com.yourname.mod.block.entity`:
  * `FoundryBlockEntity.java`: Stores the 4-slot inventory, tracks `meltTime` and `coatTime`, and reads/writes NBT data.
* `com.yourname.mod.screen`:
  * `FoundryScreenHandler.java` & `FoundryScreen.java`: Syncs server progress bars to the client GUI.
* `com.yourname.mod.recipe`:
  * `CoatingRecipe.java`: Custom JSON recipe serializer defining `[Input Weapon] + [Melted Material] + [Min Heat] -> [Output Weapon]`.
* `com.yourname.mod.item`:
  * `ModItems.java`: Registers coated weapon variants and custom weapon types.

---

## 6. Development Milestones (Updated)

1. **Phase 1: Core Items & Recipe Overrides**
   * Register custom coated weapon items and disable vanilla stone/iron/diamond weapon recipes.
2. **Phase 2: 2-Wide Foundry Block & Model**
   * Build the $32 \times 16 \times 16$ Blockbench model, implement left/right multi-block placement logic, and attach the Block Entity.
3. **Phase 3: GUI & Custom Recipe System**
   * Code the 4-slot `ScreenHandler`, draw the GUI texture, and implement JSON-based coating recipes so new tiers are easy to add.
4. **Phase 4: Polish & Combat Feel**
   * Add custom weapon stats (reach/speed), particle effects, sounds, and dynamic textures showing wood cores beneath metal coatings.

---

# Update: Vertical Casting Station (from v2.md)

# Feature Design Document: 2-Block Tall Vertical Casting Mold

## 1. Overview

* **Feature Name:** Vertical Casting Station (Crucible & Pouring Mold)

* **Platform & Loader:** Minecraft Java Edition (1.21+), Fabric API

* **Core Concept:** Replaces standard horizontal furnace GUIs with a tactile, 2-block tall vertical multi-block station. Players melt raw materials in the top crucible and physically pour the molten liquid down into specialized molds on the bottom block to coat wooden and lower-tier weapons, tools, and mechanical blocks like Pistons.

## 2. Physical Structure & Multi-Block Layout

* **Dimensions:** 1 block wide × 2 blocks tall × 1 block deep ($16 \times 32 \times 16$ pixels in Blockbench).

* **Block State Properties:**

  * `HALF`: `DoubleBlockHalf` (`UPPER` / `LOWER`)

  * `FACING`: `Direction` (`NORTH`, `SOUTH`, `EAST`, `WEST`)

  * `POURING`: `Boolean` (Tracks active liquid stream animation)

  * `LIT`: `Boolean` (Controls firebox glow and light level 13)

  * `MOLD_TYPE`: `Enum` (`WEAPON`, `MECHANICAL`, `NONE`)

### Component Breakdown

1. **Upper Block (The Smelting Crucible):**

   * Houses the firebox, fuel intake, and open-top melting basin.

   * Features a front-facing spout/valve aligned directly over the center of the lower block.

   * Displays a rising dynamic fluid plane inside the crucible as solid ingots liquefy.

2. **Lower Block (The Casting Basin):**

   * Features a recessed stone/sand cavity that accepts swappable mold inserts (**Weapon Mold** for swords/tridents, **Mechanical Mold** for pistons/gears).

   * Displays the 3D base item resting inside the basin before, during, and after coating.

## 3. Gameplay & Pouring Workflow

### Step-by-Step Player Interaction

1. **Insert Mold & Base Item:** The player places the appropriate mold (Weapon or Mechanical) into the **Lower Block**, then right-clicks while holding a valid base item (e.g., Wooden Trident or Wooden Piston). The item visually snaps into the cavity.

2. **Load Fuel & Metal:** The player interacts with the **Upper Block** (either via right-click insertion or a compact Crucible UI) to insert fuel (Coal, Blaze Powder, Lava Bucket) and raw material (Cobblestone, Iron Ingot, Gold Ingot, Diamond, Netherite).

3. **Liquefaction Phase:**

   * The crucible ignites (`LIT = true`), emitting smoke particles from the upper vents.

   * Over $3\text{--}5\text{ seconds}$, the raw item melts into **Molten Fluid Units** (e.g., $1\text{ Ingot} = 144\text{ mB}$ of molten metal).

4. **The Pour (Triggering the Coat):**

   * Once enough molten fluid is ready and a valid base item sits in the lower mold, the player right-clicks the crucible spout (or applies a Redstone signal) to open the valve.

   * `POURING` switches to `true` for $2\text{ seconds}$.

5. **Cooling & Extraction:**

   * A glowing stream of liquid metal pours from the upper spout into the lower basin, filling the mold around the item.

   * Upon completion, steam particles burst from the lower block (`block.lava.extinguish`), the liquid hardens, and the player right-clicks the lower basin to retrieve their upgraded, coated item (preserving all existing enchantments and durability).

## 4. Castable Item Progression: Pistons (Mechanical Mold)

In addition to weapons and tridents, players can swap in a **Mechanical Mold** to cast tiered **Pistons**, replacing vanilla grid-crafted pistons with a progressive mechanical system.

### Piston Progression Tiers

| Tier | Piston Variant | Push Limit (Blocks) | Special Mechanic / Behavior | 
| ----- | ----- | ----- | ----- | 
| **0. Base** | **Wooden Piston** | $4$ blocks | Crafted on a Crafting Table (Planks + Cobblestone + Redstone). Slow extension; burns if placed next to lava. | 
| **1. Stone-Clad** | **Stone-Clad Piston** | $8$ blocks | Reinforced stone head; resists explosion damage better than wood. | 
| **2. Iron-Coated** | **Iron-Coated Piston** | $12$ blocks | Matches vanilla Minecraft Piston stats; standard push speed and push limit. | 
| **3. Gold-Gilded** | **Gold-Gilded Piston** | $12$ blocks | **Hyper-Speed:** Extends and retracts twice as fast ($1$ game tick instead of $2$) for high-speed redstone contraptions. | 
| **4. Diamond-Infused** | **Diamond-Infused Piston** | $24$ blocks | Doubles the vanilla push limit; capable of moving heavy multi-block walls or large slime-block flying machines. | 
| **5. Netherite-Forged** | **Netherite-Forged Piston** | $32$ blocks | Can push **Obsidian** and **Crying Obsidian** (normally immovable); immune to lava and TNT. | 

* **Sticky Piston Conversion:** Right-clicking any cast piston with a **Slimeball** (or combining in a crafting grid) coats the piston head into its Sticky variant while retaining its tier push limit and perks.

## 5. Visuals, Audio & Rendering (`BlockEntityRenderer`)

### Custom Dynamic Rendering

Because the station displays live items, rising liquid, and a falling pour stream, it uses a custom `BlockEntityRenderer` (`CastingStationRenderer.java`) attached to the lower `BlockEntity`:

* **Upper Fluid Quad:** Renders a tinted molten texture inside the upper basin whose Y-height scales with `moltenAmount / maxMoltenCapacity`.

* **Pouring Stream Quad:** When `isPouring == true`, renders a vertical animated flowing fluid column stretching from the upper spout ($Y = 1.25$) down into the lower mold ($Y = 0.35$).

* **In-Mold Item Render:** Uses Minecraft's `ItemRenderer` to render the stored weapon or piston block inside the lower basin, smoothly transitioning from the base texture to the newly coated texture as the pour completes.

### Particles & Sound Effects

* **Melting:** `ParticleTypes.SMOKE` and `ParticleTypes.FLAME` around the upper firebox; subtle `block.lava.pop` sounds.

* **Pouring:** `ParticleTypes.DRIPPING_LAVA` / custom molten sparks splashing inside the lower mold; continuous `item.bucket.empty_lava` audio.

* **Hardening:** Burst of `ParticleTypes.CLOUD` (steam) + crisp anvil/quench sound (`block.anvil.land` pitched up + `block.lava.extinguish`).

## 6. Technical Architecture (Fabric 1.21+)

### Core Classes

* `CastingStationBlock.java`:

  * Overrides `getPlacementState()` and `onPlaced()` to verify space above and place both `LOWER` and `UPPER` blocks simultaneously.

  * Overrides `onBreak()` so breaking either half destroys both blocks cleanly and drops inventory contents.

  * Delegates `onUse()` interactions on *either* half to the single `CastingStationBlockEntity` located at the `LOWER` block's `BlockPos`.

* `CastingStationBlockEntity.java`:

  * Stored exclusively on the `LOWER` block to avoid duplicate data.

  * Tracks: `ItemStack moldSlot`, `ItemStack baseItemSlot`, `ItemStack materialSlot`, `ItemStack fuelSlot`, `int meltProgress`, `int pourProgress`, `int moltenFluidAmount`, and `Identifier moltenFluidType`.

  * Syncs state to clients via `toUpdateTag()` and `BlockEntityUpdateS2CPacket` so the `BlockEntityRenderer` renders fluid levels and pouring streams accurately in multiplayer.

* `CastingRecipe.java`:

  * Data-driven JSON recipe format (`data/yourmod/recipe/casting/*.json`) defining:

    * `required_mold`: Required mold insert (`weapon_mold` or `mechanical_mold`)

    * `base_item`: Input item (e.g., `minecraft:wooden_trident` or `yourmod:wooden_piston`)

    * `molten_material`: Required molten fluid type & amount (e.g., $144\text{ mB}$ of `molten_iron`)

    * `min_heat_tier`: Minimum fuel heat required ($1$ = Coal, $2$ = Blaze, $3$ = Lava)

    * `result`: Output coated item (e.g., `yourmod:iron_coated_trident` or `yourmod:iron_coated_piston`)

* `CastPistonBlock.java` & `PistonHandlerMixin.java`:

  * `CastPistonBlock` extends vanilla `PistonBlock` with custom `maxPushLimit` and `canPushObsidian` properties.

  * `PistonHandlerMixin` injects into `PistonHandler#calculatePush` and `PistonBlock#isMovable` to replace the hardcoded $12$-block push cap with the piston tier's custom limit and permit pushing obsidian at the Netherite tier.

## 7. Edge Cases & Polish Rules

* **Redstone Automation:** Powering the upper block triggers the pour automatically; Hoppers can feed fuel/ingots into the top block and extract finished items from the bottom block.

* **Mismatched Fluid or Mold:** If the upper crucible contains Molten Gold, but the lower basin holds a Wooden Piston (which requires Stone first) or has the wrong mold installed, the valve refuses to pour and emits a dull clunk sound.

* **Enchantment & Durability Transfer:** When `result` is crafted, all `DataComponentTypes` (`ENCHANTMENTS`, `CUSTOM_NAME`, `DAMAGE`) are copied directly from `base_item` onto the new coated item.