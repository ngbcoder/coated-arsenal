# Needed Models & Textures

## Items (currently using placeholder iron_sword.png texture)
- stone_clad_sword, iron_coated_sword, gold_gilded_sword, diamond_infused_sword, netherite_forged_sword
- stone_clad_trident, iron_coated_trident, gold_gilded_trident, diamond_infused_trident, netherite_forged_trident
- weapon_mold, mechanical_mold

## Blocks (currently using placeholder textures)
- Melter (iron_block placeholder) — needs custom model
- Mold (iron_block placeholder) — needs custom model
- Pipe (iron_block placeholder) — needs custom model
- Coated pistons (non-sticky) — use vanilla piston texture; could use tier-colored textures
- Coated sticky pistons — use slime texture (done, but could be improved)

## Station models (Blockbench, in bbmodels/Station/)
- casting_station_lower.json ✅
- casting_station_upper.json ✅
- casting_station_lower_weapon.json ✅
- casting_station_lower_mechanical.json ❌ (truncated export — re-export needed)

## Textures
- casting_station (texture.png) ✅ used
- Per-tier sword/trident textures (currently all iron_sword.png)
- Sticky piston texture (currently slime_block) — could be custom

## Missing / TODO
- Dedicated Melter, Mold, Pipe Blockbench models
- Fixed mechanical mold model (re-export from Blockbench)
- Custom textures for coated weapons (per tier)
- BER rendering for fluid/pour/item (Phase 7)