# Configuration

Alex's Butchery uses two TOML config files—a **server** config and a **client** config—and reads gameplay tool/draining options directly from **Butchery**'s own config so the two mods never disagree.

| File | Location | Applies to | Reload timing |
|---|---|---|---|
| **Server (Forge 1.20.1)** | `<world>/serverconfig/alexsbutchery-server.toml` (defaults for new worlds: `defaultconfigs/alexsbutchery-server.toml`) | Mob eligibility, death placement, ground bleeding, official-addon deferral, cooking-addon compatibility | `[carcasses]` and most `[compat]` options require **world/server restart** (`worldRestart`); `[mobs]` and `compat.debugLogging` apply live |
| **Server (NeoForge 1.21.1)** | `config/alexsbutchery-server.toml` (instance-wide defaults) or `<world>/serverconfig/alexsbutchery-server.toml` (per-world override) | Mob eligibility, death placement, ground bleeding, official-addon deferral, cooking-addon compatibility | `[carcasses]` and most `[compat]` options require **world/server restart** (`worldRestart`); `[mobs]` and `compat.debugLogging` apply live |
| **Client** | `config/alexsbutchery-client.toml` | Render distance, floor tool hints, dropped carcass item visual cap, Carry On grip rendering | Immediate (client only; never read on a server) |
| **Butchery** | `config/Butchery.toml` | Cleaver-only kills, Farmer's Delight knives (5.3+), instant bleeding, organs, looting, carcass weight, blood puddles, skin drying time | Managed by Butchery |

> [!TIP]
> - **Forge 1.20.1:** Place a customized `alexsbutchery-server.toml` inside your instance's `defaultconfigs/` directory to apply those server defaults automatically to every newly created world.
> - **NeoForge 1.21.1:** `config/alexsbutchery-server.toml` provides instance-wide global defaults for every world automatically; place a copy inside `<world>/serverconfig/` only when you want per-world overrides.

In multiplayer, the server's `alexsbutchery-server.toml` is authoritative and synchronized to clients when they join (`CarcassPolicyNetwork` and `CompatNetwork`). Editing `[carcasses]` or `[compat]` files while a world is already running logs a reminder and keeps the running world's frozen policy until the next restart.

---

## Server Config (`alexsbutchery-server.toml`)

### `[mobs]`

| Key | Type | Default | Reload | Effect |
|---|---|---|---|---|
| `disabledMobs` | `List<String>` | `[]` | Live | Alex's Mobs creatures that never drop a carcass, by short mob ID (for example `["kangaroo", "void_worm"]`). |
| `butcherTamedMobs` | `Boolean` | `true` | Live | Whether tamed Alex's Mobs creatures drop carcasses when killed, matching Butchery's tamed wolves and cats. |
| `replaceMobDrops` | `Boolean` | `true` | Live | When `true`, carcass kills remove the ordinary meat, hide, feathers, horns, bones, ink, and active cooking-addon meat equivalents (raw or cooked by fire) that the carcass yields later. Rare/specialty drops and any stack carrying item NBT data (1.20.1) or non-default item components (1.21.1) are kept. `false` keeps all normal death drops in addition to the carcass. |

### `[carcasses]`

| Key | Type | Default | Reload | Effect |
|---|---|---|---|---|
| `deathSpawnMode` | Enum (`SPECIES_DEFAULT`, `PLACED_BLOCK`) | `SPECIES_DEFAULT` | Restart | Controls what qualifying kills create. `SPECIES_DEFAULT` preserves the built-in split (74 item drops, 8 floor-placed giants). `PLACED_BLOCK` requests a placed carcass block at the lowest loaded resting space for every supported species (unless overridden below). Does not alter hookability, blood class, weight, or trophy size. |
| `deathSpawnOverrides` | `List<String>` | `[]` | Restart | Per-species overrides formatted as `"<namespace>:<entity>=ITEM"` or `"<namespace>:<entity>=PLACED_BLOCK"`, using full entity registry IDs. Explicit overrides win over `deathSpawnMode`; when a species is listed twice, the first valid entry wins; invalid/unsupported entries are logged and ignored. Note: Cave Centipede's entity ID is `alexsmobs:centipede_head`. |
| `groundBleedingMobs` | `List<String>` | `[]` | Restart | Additional bleeding species allowed to start or resume bleeding while lying on the ground, by full entity registry ID (e.g. `["alexsmobs:moose", "alexsmobs:bison"]`). Additive to the 8 built-in floor-bleeding giants; bloodless entries have no effect and log a warning. |

#### Optional Large-Game Placement Preset

To make Moose, Bison, and Rhinoceros carcasses spawn placed on the ground at death (instead of as items), add this to `alexsbutchery-server.toml`:

```toml
[carcasses]
	deathSpawnMode = "SPECIES_DEFAULT"
	deathSpawnOverrides = ["alexsmobs:moose=PLACED_BLOCK", "alexsmobs:bison=PLACED_BLOCK", "alexsmobs:rhinoceros=PLACED_BLOCK"]
	groundBleedingMobs = []
```

With `groundBleedingMobs = []`, you still carry or move a placed moose/bison/rhinoceros onto a hook to bleed it. To let them bleed right on the ground too, set:

```toml
	groundBleedingMobs = ["alexsmobs:moose", "alexsmobs:bison", "alexsmobs:rhinoceros"]
```

### `[compat]`

| Key | Type | Default | Reload | Effect |
|---|---|---|---|---|
| `deferToOfficialAddon` | `Boolean` | `true` | Live | When the official *Butchery: Alex's Mobs Addon* (`butchery_alexs_mobs`) is installed, leaves the creatures listed in `officialAddonMobs` to it so kills never produce two carcasses. |
| `officialAddonMobs` | `List<String>` | `["bald_eagle", "blobfish", "caiman", "capuchin_monkey", "crow", "emu"]` | Live | Short mob IDs covered by the official addon (matches its 1.0.1 beta roster). |
| `preferExternalProducts` | `Boolean` | `true` | Restart | `true`: carcasses yield items from active compatibility profiles (such as Alex's Mobs Delight or Alex's Delight) where available. `false`: all carcasses yield Alex's Butchery's own native items and hide one-way conversion recipes. |
| `providerPriority` | `List<String>` | `["alexsmobsdelight", "alexsdelight"]` | Restart | Ordered list of provider IDs controlling which addon supplies a product when multiple providers cover the same creature/group (first match wins; native items are always the final fallback). Per-creature datapack selection files can override this order. |
| `disabledProviders` | `List<String>` | `[]` | Restart | Provider IDs (for example `["alexsdelight"]`) whose yield profiles, death-drop removals, and 1:1 conversion recipes are completely ignored. |
| `resolveKnownRecipeConflicts` | `Boolean` | `true` | Restart | When both Alex's Mobs Delight and Alex's Delight are installed, lets the higher-priority provider keep the shared cutting-board (`kangaroo_meat`, `moose_ribs`, `raw_catfish`) and furnace/smoker/campfire (`centipede_leg`) recipes while making the other's product reachable via safe alternate recipes (`alexsbutchery:compat_conflict/...`). `false` leaves both recipes untouched and reports the conflicts. |
| `debugLogging` | `Boolean` | `false` | Live | Logs every resolved yield rule on build (up to 400 lines) and rate-limited death-drop removals (up to 20 per minute). |

---

## Client Config (`config/alexsbutchery-client.toml`)

| Key | Type / Range | Default | Effect |
|---|---|---|---|
| `carcassRenderDistance` | Integer (`16`–`256`) | `96` | Distance in blocks beyond which carcass, skeleton, head, head mount, and rug block entities stop rendering. |
| `floorHints` | Boolean | `true` | Shows the one-line tool hint overlay (`FloorHintOverlay`) under the crosshair when looking at floor carcasses or unsupported hanging carcasses. Also respects Butchery's `Show Hints` option. |
| `groundItemMaxSpan` | Double (`0.0`–`128.0`) | `0.0` | Optional visual size cap (in blocks) for dropped carcass items on the ground. `0.0` preserves placed anatomical size; has no effect on gameplay, weight, blood, loot, or block selection geometry. |
| `carryOnPresentation` | Boolean | `true` | Enables the built-in Carry On grip and appearance/stage renderer for carried carcasses when an ASM-verified `CarryOnGate` adapter is active and no explicit Carry On model override or render replacement script applies. Set `false` to fall back to Carry On's default block rendering. |

---

## Upstream Butchery Options (`config/Butchery.toml`)

Alex's Butchery does not duplicate Butchery's gameplay toggles—it reads them directly from `config/Butchery.toml`:

- **`[General]` → `Only Cleavers Drop Carcasses`**: When `true`, kills require a cleaver, *Butcher's Touch*, *Hunter* (ranged enchantment on NeoForge 1.21.1 / Butchery `5.3.1+`), or (if allowed) a Farmer's Delight knife.
- **`[General]` → `Instant Bleeding`**: Completes all remaining owed 50 mB grate fills immediately on cleaver click.
- **`[General]` → `Organs`**: Toggles Butchery organ drops (`butchery:blocks/organs_drop_1..3`) at cuts 1–3.
- **`[General]` → `Looting Enchantment`**: Re-rolls stage and organ tables `1 + LootingLevel` times.
- **`[General]` → `Weighted Carcasses`**: Enables Slowness I / II when carrying `#butchery:weighted_carcass_l` / `_ll` carcasses.
- **`[General]` → `Blood Puddle`**: Controls whether missed blood spawns puddles below carcasses.
- **`[General]` → `Show Hints`**: Master toggle respected by Alex's Butchery's `floorHints`.
- **`["Farmers Delight Compatibility"]` → `Farmers Delight Knives Drop Carcasses`** *(Butchery 5.3+ only, default `false`)*: Enables Farmer's Delight knives (`#farmersdelight:tools/knives`, plus `#c:tools/knife` on NeoForge 1.21.1) to drop carcasses when `Only Cleavers Drop Carcasses` is `true`. (Butchery 5.2 on Forge 1.20.1 has no such setting and always treats FD knives as cleavers.)
- **`[Timings]` → `Skin Drying Time`** *(Butchery 5.3+ only)*: Read by Jade when displaying curing percentages on Butchery's own skin rack.
