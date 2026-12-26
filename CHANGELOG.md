# Changelog

## 0.2.3 — 2026-12-25

Initial standalone release for **Minecraft 1.21.1** and **NeoForge** (`21.1.176+`, Java 21), version-aligned with the Forge `1.20.1` `0.2.3` release with full feature, geometry, and compatibility parity.

### Highlights & Platform Support
- Ported all **82 butcherable Alex's Mobs creatures** (`331` block/item forms, hanging, bleeding, skinning/plucking, stage cutting, acid-dissolved skeletons, severed heads, wall-mounted trophies, and four large pelt rugs) to **NeoForge `1.21.1`** against **Butchery `5.3.1`** and **Raguto's Alex's Mobs Unofficial Port `1.22.17` + Citadel Unofficial Port `2.7.5`**.
  - *Note on unofficial Alex's Mobs ports:* Multiple `1.21.1` ports share the `alexsmobs` mod ID (for example Raguto's port vs. Alex's Mobs Neo). Install only one `alexsmobs` jar at a time; `0.2.3` is built and geometry-verified against Raguto's `1.22.17` + Citadel `2.7.5`.
- Exported a fresh NeoForge `1.21.1` `carcass_bounds.json` (`1,314` anatomy entries at geometry revision `6` from `alexsmobs 1.22.17` and `citadel 2.7.5`), including the `0.2.3` Bone Serpent wall-mount cranium alignment (`"head_attachment": ["headtop"]` flush against the `15/16` wooden plaque across all four horizontal facings) and deterministic Mungus resting-eye poses.

### 1.21.1 Data Components, Networking & Datapack Migration
- Migrated saved creature appearance (`MobData`) and portable carcass processing progress (`Bleeding`, `BleedTicks`, `Fills`, `AcidTicks`) on items, heads, trophies, and rugs to `1.21.1` `DataComponents.BLOCK_ENTITY_DATA` (`minecraft:block_entity_data`), with fallback decoding for datapack `minecraft:custom_data` `BlockEntityTag` payloads and component-aware non-stacking between distinct variants.
- Migrated client yield-view and per-world carcass-policy synchronization to NeoForge `1.21.1` `CustomPacketPayload` + `StreamCodec` (`RegisterPayloadHandlersEvent`).
- Updated kill tool eligibility for `1.21.1` data-driven enchantments, supporting both `butchery:butcherstouch` and Butchery `5.3.1`'s ranged `butchery:hunter` enchantment when "Only Cleavers Drop Carcasses" is enabled, alongside Butchery `5.3.1`'s "Farmers Delight Knives Drop Carcasses" (`FD_CARCASS_DROP`) rule for `farmersdelight:tools/knives`.
- Regenerated all recipes, loot tables, advancements, and tags under `1.21.1` singular datapack folders (`recipe/`, `loot_table/`, `advancement/`, `tags/block/`, `tags/item/`, `tags/entity_type/`) using `neoforge:conditions` and `c:` common tags alongside legacy compatibility tags.

### Optional Companion Integrations
- **Carry On (`2.2.6.13` and `2.2.8`):** Added pre-mixin physical-client capability and ASM bytecode-shape gating (`CarryOnGate`) supporting both NeoForge `1.21.1` Carry On render contracts (`2.2.6-baked-model` for `2.2.6.13` / descriptor `2.2.6`, and `2.2.8-render-block` for `2.2.7`–`2.2.8`'s `drawThirdPerson(float, Matrix4f)` pipeline). Unrecognized future Carry On versions disable the custom visual adapter before Mixin transformation, log one diagnostic warning, and preserve Carry On's native block pickup, placement, and rendering without crashing.
- **Jade (`15.0.5+neoforge`):** Full stage, tool, bleeding/acid progress, skin-rack, and provider tooltips for Alex's Butchery blocks plus verified guidance for Butchery `5.3.1`'s native carcasses, corpses, and skin rack.
- **JEI (`19.44.0.403`) & Patchouli (`1.21.1-93-NEOFORGE`):** Live server-synced Butchering recipe category and "Alex's Mobs" chapters inside Butchery's guide book.
- **Farmer's Delight (`1.21.1-1.3.4`) & Immersive Tanning (`1.4.2`):** Conditional cutting-board meat recipes, knife kill-option parity, and small/medium/large hide-mounting integration.
- **Data-Driven Food Addon Profiles (`compat_profiles`):** Preserves the full schema-v1 datapack profile, per-species death-drop deduplication, recipe-conflict resolver, and `/alexsbutchery compat status|validate|explain` diagnostics.
