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

## 6. Development Milestones

1. **Phase 1: Core Items & Recipe Overrides**
   * Register custom coated weapon items and disable vanilla stone/iron/diamond weapon recipes.
2. **Phase 2: 2-Wide Foundry Block & Model**
   * Build the $32 \times 16 \times 16$ Blockbench model, implement left/right multi-block placement logic, and attach the Block Entity.
3. **Phase 3: GUI & Custom Recipe System**
   * Code the 4-slot `ScreenHandler`, draw the GUI texture, and implement JSON-based coating recipes so new tiers are easy to add.
4. **Phase 4: Polish & Combat Feel**
   * Add custom weapon stats (reach/speed), particle effects, sounds, and dynamic textures showing wood cores beneath metal coatings.