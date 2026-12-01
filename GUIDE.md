# 📘 Coated Arsenal — Player & Modder Guide

Welcome to **Coated Arsenal**! This guide walks you through setting up your metallurgical foundry, melting materials, casting tiered equipment, and automating your factory.

---

## 🛠️ Step 1: Crafting Molds & Setup
Traditional direct crafting recipes for stone, iron, gold, diamond, and netherite tools and weapons are disabled. Instead, all equipment starts from a wooden base and is coated.

1. Craft your required **Mold**:
   - ⚔️ **Weapon Mold**: Used for Swords and Tridents.
   - ⛏️ **Tool Mold**: Used for Pickaxes, Shovels, Axes, and Hoes.
   - ⚙️ **Mechanical Mold**: Used for Pistons.

---

## 🔥 Step 2: Building the Foundry (Melter, Pipes, and Molds)
To melt materials and cast equipment, build a pipe network:

1. Place a **Melter** block.
2. Connect **Pipe** blocks leading away from the Melter.
3. Place a **Mold** block at the end of the pipes.

---

## 🧪 Step 3: Melting Materials
1. Right-click the **Melter** with raw materials and fuel:
   - **Fuel**: Coal / Charcoal (Heat Tier 1), Blaze Powder (Heat Tier 2), or Lava Bucket (Heat Tier 3).
   - **Raw Material**: Cobblestone/Stone, Iron Ingot, Gold Ingot, Diamond, or Netherite Ingot.
2. The Melter will show smoke and flame particles and play crackling fire sounds as it liquefies the material.

---

## ⚓ Step 4: Casting & Coating
1. Right-click the **Mold** block with your chosen mold (`weapon_mold`, `tool_mold`, or `mechanical_mold`).
2. Right-click the Mold with your base item (e.g., Wooden Sword, Wooden Pickaxe, Trident, or Piston).
3. Once molten fluid is piped into the mold and becomes ready:
   - **Right-click empty-handed** to trigger the **Pour**.
   - Watch the glowing liquid pour down into the mold.
   - After hardening (steam cloud and anvil sound), **right-click empty-handed** again to **extract** your finished coated item.
   - *Note*: Upgrading preserves all existing enchantments, custom names, and durability!

---

## 🤖 Step 5: Factory Automation with Hoppers
You can fully automate your casting line using vanilla hoppers:
- **Top Face (`Direction.UP`)**: Feeds fuel and raw materials into Melters/Molds.
- **Side Faces**: Inserts molds and base items.
- **Bottom Face (`Direction.DOWN`)**: Automatically extracts completed coated equipment once cooling finishes.

---

## ⚡ Step 6: Advanced Pistons & Special Features
- **Coated Pistons**: Ranging from Stone-Clad (8-block push limit) up to Netherite-Forged (32-block push limit).
- **Netherite Piston Power**: Netherite Pistons can push **Obsidian**, Crying Obsidian, and Respawn Anchors.
- **Sticky Conversion**: Right-click any coated piston with a **Slime Ball** or **Honey Bottle** to instantly convert it into a sticky piston.
