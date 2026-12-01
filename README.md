# Coated Arsenal (weaponsreworked)

**Coated Arsenal** is a Fabric Minecraft mod that overhauls item upgrading by replacing direct crafting table recipes with a metallurgical casting and coating system. Instead of crafting tier-based weapons directly from ore ingots, weapons start as a wooden base item and are progressively coated in molten materials across five distinct tiers.

---

## 🌟 Key Features

### ⚔️ Progressive Weapon & Tool Tiering
- **Preserves Enchantments & Durability**: Upgrading a weapon in the casting mold preserves its current enchantments, custom item name, and relative damage/durability state.
- **5 Progressive Tiers**:
  - 🪨 **Stone-Clad** (Durability: 131, Heat Tier: 1)
  - ⚙️ **Iron-Coated** (Durability: 250, Heat Tier: 1)
  - ✨ **Gold-Gilded** (Durability: 32, Attack Speed Bonus / Enchantability, Heat Tier: 1)
  - 💎 **Diamond-Infused** (Durability: 1561, Heat Tier: 2)
  - 🔥 **Netherite-Forged** (Durability: 2031, Fire Resistant, Heat Tier: 3)
- Supports **Swords**, **Tridents**, and **Custom Pistons**.

---

### 🧱 Metallurgical Casting Stations & Pipe Networks

#### 1. Casting Station (Integrated 2-Tall Block)
- **Upper Basin**: Accepts fuel (Coal, Charcoal, Blaze Powder, Lava Bucket) and raw melt material (Stone/Cobblestone, Iron Ingot, Gold Ingot, Diamond, Netherite Ingot).
- **Lower Basin**: Holds the casting mold (`Weapon Mold` or `Mechanical Mold`) and the base item to be coated.

#### 2. Pipe & Foundry Network
- **Melter Block**: Melts raw metals and fuels, outputting molten liquid.
- **Pipe Block**: Transfers molten liquid downwards via gravity.
- **Mold Block**: Holds molds and base items for casting operations.

---

### ⚡ Custom Coated Pistons & Mechanical Upgrades
Coated pistons feature extended push limits and special block interactions:

| Tier | Push Limit | Can Push Obsidian? | Heat Tier |
| :--- | :---: | :---: | :---: |
| **Stone-Clad Piston** | 8 blocks | ❌ | Tier 1 |
| **Iron-Coated Piston** | 12 blocks | ❌ | Tier 1 |
| **Gold-Gilded Piston** | 12 blocks | ❌ | Tier 1 |
| **Diamond-Infused Piston** | 24 blocks | ❌ | Tier 2 |
| **Netherite-Forged Piston** | 32 blocks | ✅ (Obsidian, Crying Obsidian, Respawn Anchors) | Tier 3 |

- **Sticky Piston Conversion**: Right-click any coated piston with a **Slime Ball** or **Honey Bottle** to instantly convert it into its sticky variant in-place.

---

### 🤖 Hopper Automation & Sided Inventory Support
All casting blocks implement `WorldlyContainer` (Sided Inventory) for full redstone automation:
- **Top Input (`Direction.UP`)**: Feeds melt materials and fuels.
- **Side Input (`NORTH`, `SOUTH`, `EAST`, `WEST`)**: Feeds molds and base items.
- **Bottom Output (`Direction.DOWN`)**: Automatically extracts completed, hardened output items once cooling completes.

---

### 🎨 Rendering & Particle Effects
- **Floating Status Display**: Dynamic text floating above molds displaying melting percentage, pour readiness, and extraction alerts.
- **BER Item & Liquid Quad Rendering**: Renders base items inside the mold basin, liquid pool levels during liquefaction, and pouring streams during casting.
- **Sound & Particle Feedback**:
  - *Melting*: Smoke/flame particles and furnace crackle audio.
  - *Pouring*: Lava drip/falling particles and lava pop audio.
  - *Hardening*: Steam cloud particles (`CAMPFIRE_COSY_SMOKE`, `POOF`) with lava extinguish and anvil land audio.

---

## 📜 Custom Recipe Schema (`weaponsreworked:coating`)

Recipes are defined in JSON using the v2 schema:

```json
{
  "type": "weaponsreworked:coating",
  "required_mold": "weaponsreworked:weapon_mold",
  "base_item": "minecraft:wooden_sword",
  "molten_material": ["minecraft:stone", "minecraft:cobblestone"],
  "min_heat_tier": 1,
  "result": {
    "id": "weaponsreworked:stone_clad_sword"
  }
}
```

### Heat Tiers:
- **Tier 1**: Fueled by Coal, Charcoal, Blaze Powder, or Lava Buckets.
- **Tier 2**: Required for Diamond Infusion (Blaze Powder or Lava Bucket).
- **Tier 3**: Required for Netherite Forging (Lava Bucket).

---

## ⚙️ Technical Information & Setup

- **Target Version**: Minecraft 26.3 / Java 25
- **Mod Loader**: Fabric Loader (>= 0.20.1) & Fabric API
- **License**: MIT
