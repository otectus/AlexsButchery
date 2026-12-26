# Pack Author Guide

Alex's Butchery uses `pack_format` **`48`** (Minecraft 1.21.1, NeoForge) and `1.21.1` **singular** datapack directory names (`loot_table`, `recipe`, `advancement`, `tags/block`, `tags/item`, `tags/entity_type`). All built-in compatibility profiles, loot tables, tags, recipes, and pose profiles ship inside the mod JAR and can be overridden or extended with standard data packs and resource packs.

## What Applies When

| Content | Path | Merge Behavior | Takes Effect |
|---|---|---|---|
| **Compat profiles / selections / disables** | `data/<namespace>/alexsbutchery/compat_profiles/<path>.json` | Same resource ID replaces; new IDs add | `/reload` (atomic: malformed reload keeps previous valid set) |
| **Stage loot tables** | `data/alexsbutchery/loot_table/carcass/<mob>/<stage>.json` | Replace | `/reload` |
| **Native fallback tables** | `data/alexsbutchery/loot_table/carcass_native/<mob>/<stage>/<group>.json` | Replace | `/reload` |
| **Recipes & conversions** | `data/<namespace>/recipe/*.json` | Replace / add | `/reload` (restart for `compat.*` config changes) |
| **Tags** | `data/<namespace>/tags/{block,item,entity_type}/*.json` | Tag merge (`"replace": true` clears) | `/reload` |
| **Advancements** | `data/<namespace>/advancement/*.json` | Replace / add | `/reload` |
| **Pose & item presentation profiles** | `assets/alexsbutchery/pose_profiles/<mob>.json` *(resource pack)* | Replace | `F3+T` (visual only; server selection bounds stay bundled) |

---

## 1. Compatibility Profiles (`schema_version: 1`)

### How a Stage Chooses Its Items

Every generated stage table (`alexsbutchery:carcass/<mob>/<stage>`) is an ordinary loot table. Side products (fat, hides, fur, scutes, hooves, bones, heads) are standard loot pools. Replaceable product groups (`meat`, `shell`, `tail`, `tentacles`, `fish`) use an `alexsbutchery:compat_yield` entry:

```json
{
  "type": "alexsbutchery:compat_yield",
  "entity": "alexsmobs:bison",
  "group": "meat",
  "stage": "cut_1",
  "fallback": "alexsbutchery:carcass_native/bison/cut_1/meat"
}
```

When a stage is cut:
1. The entry queries the server's resolved provider chain (`CompatState`) for `(entity, group, stage)`.
2. The first active provider whose profile applies (including matching saved NBT `variants` if used) yields its item and count.
3. Otherwise, the `fallback` table (`alexsbutchery:carcass_native/<mob>/<stage>/<group>`) rolls in the exact same loot context.
4. Global loot modifiers run once on the stage table. If a datapack replaces a stage table completely without `compat_yield`, Alex's Butchery never rewrites its outputs afterwards.

### Provider Resolution Order & Ambiguity

For each `(entity, group, stage)`:
1. Any **Selection file** matching that creature (and optional `groups` list); `"native"` stops the chain immediately.
2. `compat.providerPriority` from `alexsbutchery-server.toml` (default `["alexsmobsdelight", "alexsdelight"]`).
3. A single **unlisted** provider that supplies a profile here. If **two or more unlisted providers** compete at the same priority, or **two profile files** supply the same provider here, or **two selection files** target the same creature/group, the conflict is **ambiguous**: neither is used and `/alexsbutchery compat validate` reports an error.

A profile is **inactive** (ignored without error) if any mod in `required_mods` is not loaded or its `provider` is listed in `compat.disabledProviders`. If all `required_mods` are loaded but a referenced item is missing/air, that profile logs an error and is skipped so the next link in the chain answers.

### Profile Schema (`data/<namespace>/alexsbutchery/compat_profiles/<path>.json`)

Every file must have `"schema_version": 1`. Unknown keys are **errors** (`"comment"` is permitted anywhere). Valid stages are: `"head"`, `"skin"`, `"pluck"`, `"cut_1"`, `"cut_2"`, `"cut_3"` (only stages where the group has native drops are valid for a creature).

#### Kind A: Yield Profile

| Key | Type / Rules |
|---|---|
| `schema_version` | Must be `1`. |
| `entity` | Target creature entity ID (must be one of Alex's Butchery's 82 creatures). |
| `provider` | Identifier matching `[a-z0-9_.-]+` (typically the supplying mod's ID; `"native"` is reserved). |
| `required_mods` | Optional array of mod IDs that must all be loaded for the profile to be active. |
| `groups.<group>` | Non-empty object keyed by product group (`meat`, `shell`, `tail`, `tentacles`, `fish`). |
| `groups.<group>.item` | Item resource ID. Provide **either** `item` **or** `variants`. |
| `groups.<group>.variants` | `{"nbt": "<IntegerTagKey>", "items": {"0": "<item_id>", "1": "<item_id>"}}`. Reads an integer NBT tag from `MobData`; carcasses missing that tag or holding an unlisted value fall through to the next provider/native. |
| `groups.<group>.count_mode` | `"native_group"` (rolls the native fallback and gives its total count as this item; optional `stages` array restricts stages) **or** `"per_stage"` (requires `counts`). |
| `groups.<group>.counts` | For `per_stage`: object mapping stage names to a whole number `0`–`64`, or `{"min": 0, "max": 64, "chance": 1.0}` (`min <= max`, `0 < chance <= 1`). Setting `0` suppresses that stage's native group drop. |
| `groups.<group>.death_equivalents` | Optional array of item IDs dropped on normal kills for this product. Removed on carcass kills when `replaceMobDrops = true`; smelted/cooked equivalents are added automatically for edible items. |

#### Kind B: Selection File

| Key | Type / Rules |
|---|---|
| `schema_version` | Must be `1`. |
| `entity` | Target creature entity ID. |
| `groups` | Optional array of group names; omit to apply to all groups of that creature. |
| `provider_priority` | Non-empty ordered list of providers (`"native"` stops the chain). |

#### Kind C: Disable File

Place at the exact resource path of a built-in profile (such as `data/alexsbutchery/alexsbutchery/compat_profiles/alexsmobsdelight/grizzly_bear.json`) to remove it:

```json
{
  "schema_version": 1,
  "disabled": true
}
```

### Atomic Reload Behavior

All profile files are re-parsed on `/reload`. If **any** file has invalid JSON, an unknown key, an invalid stage, or an invalid count range, the **entire reload's profile set is rejected** and the server retains the last valid profile rules until fixed.

---

## 2. Complete Copy-Pasteable Datapack Examples

All five examples below correspond to the tested reference packs in `docs/compat-examples/` (verified by `CompatRuleTests`). Every datapack needs a root `pack.mcmeta`:

```json
{
  "pack": {
    "pack_format": 48,
    "description": "Alex's Butchery custom compatibility pack"
  }
}
```

### Example 1: Prefer Alex's Delight for Bison Only

File: `data/examplepack/alexsbutchery/compat_profiles/select_alexsdelight_bison.json`

```json
{
  "schema_version": 1,
  "comment": "Bison meat from Alex's Delight when it is installed, ahead of the server's compat.providerPriority; other creatures keep the server order.",
  "entity": "alexsmobs:bison",
  "groups": ["meat"],
  "provider_priority": ["alexsdelight"]
}
```

### Example 2: Force Native Drops for Crocodiles

File: `data/examplepack/alexsbutchery/compat_profiles/keep_native_crocodile.json`

```json
{
  "schema_version": 1,
  "comment": "Crocodile carcasses keep Alex's Butchery's reptile meat even with Alex's Mobs Delight installed: \"native\" ends the list.",
  "entity": "alexsmobs:crocodile",
  "provider_priority": ["native"]
}
```

### Example 3: Disable One Built-In Profile

File: `data/alexsbutchery/alexsbutchery/compat_profiles/alexsmobsdelight/grizzly_bear.json`

```json
{
  "schema_version": 1,
  "comment": "Replaces the built-in profile alexsbutchery:alexsmobsdelight/grizzly_bear (same file path): grizzly bears yield Alex's Butchery's bear meat again.",
  "disabled": true
}
```

### Example 4: Add a Third-Party Food Mod Provider

File: `data/examplepack/alexsbutchery/compat_profiles/examplefood/komodo_dragon.json`

```json
{
  "schema_version": 1,
  "comment": "A third-party food mod (here the placeholder id examplefood) supplying komodo meat. Inactive unless that mod is installed; replace the ids with a real mod's.",
  "entity": "alexsmobs:komodo_dragon",
  "provider": "examplefood",
  "required_mods": ["examplefood"],
  "groups": {
    "meat": {
      "item": "examplefood:raw_komodo_meat",
      "count_mode": "native_group",
      "death_equivalents": ["examplefood:raw_komodo_meat", "examplefood:cooked_komodo_meat"]
    }
  }
}
```

### Example 5: Plain Stage Loot Table Override (No `compat_yield`)

File: `data/alexsbutchery/loot_table/carcass/crocodile/cut_1.json`

```json
{
  "type": "minecraft:block",
  "pools": [
    {
      "rolls": 1,
      "entries": [
        {
          "type": "minecraft:item",
          "name": "alexsbutchery:raw_reptile_meat",
          "functions": [{"function": "minecraft:set_count", "count": {"min": 2, "max": 3}}]
        }
      ]
    },
    {
      "rolls": 1,
      "entries": [{"type": "minecraft:item", "name": "minecraft:leather"}]
    }
  ]
}
```

---

## 3. Loot Conditions, Recipes & Tags

### `alexsbutchery:mob_data` Loot Condition

Checks a boolean tag inside the carcass's `MobData` snapshot (passes if the key is absent, e.g. legacy saves):

```json
{
  "condition": "alexsbutchery:mob_data",
  "key": "Tusked",
  "unless": false
}
```

### `alexsbutchery:rug` Recipe Type

Shaped recipe serializer that copies `MobData` from the head ingredient onto the crafted rug (so white tiger heads produce white tiger rugs):

```json
{
  "type": "alexsbutchery:rug",
  "category": "misc",
  "pattern": [
    "aba",
    " a "
  ],
  "key": {
    "a": {"item": "alexsbutchery:tiger_pelt"},
    "b": {"item": "alexsbutchery:tiger_head"}
  },
  "result": {"id": "alexsbutchery:tiger_rug", "count": 1},
  "show_notification": true
}
```

### Key Tags

| Tag | Kind | Purpose |
|---|---|---|
| `#alexsbutchery:butcherable` | Entity Type | All 82 Alex's Mobs entity IDs covered by Alex's Butchery |
| `#alexsbutchery:replaced_by_carcass` | Item | Built-in replaced drops are removed only per declaring species (removing one with `replace: true` restores that death drop); **any extra item added by a pack is removed from all carcass kills** |
| `#alexsbutchery:carcasses` | Item | All 82 fresh carcasses + 60 drained carcasses |
| `#alexsbutchery:heads` / `#alexsbutchery:head_mounts` | Item | All 62 severed heads / all 62 wall-mounted trophies |
| `#alexsbutchery:skeletons` | Item / Block | All 61 skeletons |
| `#alexsbutchery:rugs` | Item / Block | All 4 pelt rugs (also in `#minecraft:dampens_vibrations`) |
| `#alexsbutchery:floor_carcass` | Block | The 8 default floor-only giant carcasses |
| `#butchery:boss_tool` | Item | Weapons allowed to deliver the carcass killing blow on a Void Worm |

---

## 4. Custom Advancement Trigger (`alexsbutchery:butchering`)

All condition fields (`action`, `mob`, `floor`) are optional. Valid `action` values: `kill`, `hang`, `bleed`, `head`, `skin`, `pluck`, `cut_1`, `cut_2`, `cut_3`, `acid`. (`floor` matches the species' built-in `MobDef.deathSpawnMode`.)

```json
{
  "parent": "butchery:butcher",
  "display": {
    "icon": {"id": "alexsbutchery:void_worm_carcass"},
    "title": "Deep Void Butcher",
    "description": "Finish cutting a Void Worm carcass",
    "frame": "challenge"
  },
  "criteria": {
    "cut_worm": {
      "trigger": "alexsbutchery:butchering",
      "conditions": {
        "action": "cut_3",
        "mob": "void_worm",
        "floor": true
      }
    }
  }
}
```

---

## 5. Resource Packs: Pose & Presentation Profiles

Resource packs can override `assets/alexsbutchery/pose_profiles/<mob>.json` (keyed by **mob ID**, e.g. `centipede.json`, not `centipede_head`). Press `F3+T` to reload profiles and clear model/presentation caches.

> [!WARNING]
> Resource-pack pose edits change **visual rendering only**. Hitboxes and selection outlines use the server-authoritative anatomy bundled in `data/alexsbutchery/carcass_bounds.json`, so extreme visual offsets may draw outside the clickable outline. The client logs overridden profiles on reload.

### Tuning Item & Carry Presentation Without Touching World Poses

Add a `presentation` block inside a pose profile to tune item display or Carry On framing:

```json
{
  "presentation": {
    "third_person": {
      "scale": 1.0,
      "max_span": 4.0,
      "offset": [0, 0, 0],
      "rotation": [0, 0, 0]
    },
    "carry_first_person": {
      "scale": 0.9,
      "offset": [0, -0.05, 0]
    }
  }
}
```

- **Valid context keys**: `gui`, `ground`, `fixed`, `head`, `none`, `first_person`, `third_person`, `carry_first_person`, `carry_third_person`.
- **Bounds**: `scale` `(0, 16]`, `max_span` `[0, 128]` (`0` uses the context default), `offset` within `[-32, 32]` blocks in the rotated display frame, `rotation` within `[-360, 360]` degrees.
- **Default hand/carry caps**: Hands/carry start at `0.65` anatomical scale, capped at `2.4`/`4.0` blocks (`first_person`/`third_person`) and `2.8`/`5.0` blocks (`carry_first_person`/`carry_third_person`).
- **Bounded contexts (`gui`, `fixed`, `head`)**: Always stay contained inside their slot/frame—offsets are ignored and `scale` cannot enlarge past `1.0`. Invalid `presentation` entries fall back to defaults with one warning per reload.

---

## 6. World Upgrades & Removal

- **NeoForge `1.21.1` Release Baseline (`0.2.3`)**:
  - `0.2.3` is the initial standalone NeoForge `1.21.1` release, aligned in version, content, and geometry revision (`6`, exported from Raguto's `alexsmobs 1.22.17` + `citadel 2.7.5`) with the Forge `1.20.1` `0.2.3` release.
  - Item appearance and portable progress are stored in `minecraft:block_entity_data` (`DataComponents.BLOCK_ENTITY_DATA`), with fallback decoding for `minecraft:custom_data` `BlockEntityTag` payloads created by commands or datapacks.
  - Plain stacks of bear, froststalker, tusklin, seal, whale, bunfungus meat, and turtle shells can be crafted 1:1 into active cooking-addon items.
- **Removing Alex's Butchery**: Removing the mod from an existing world removes all `alexsbutchery:*` blocks, items, and block entities from saves (standard NeoForge behavior). Back up worlds first and remove any `alexsbutchery` datapack profiles or custom recipes referencing `alexsbutchery:*` items before loading without the mod.
