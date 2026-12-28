# Compatibility

Alex's Butchery (`0.2.3`) is published for two platforms with full 82-species feature, geometry (revision `6`), and schema-v1 datapack parity:

- **Forge 1.20.1** (`47.4.23+`, Java 17): Built for **Butchery** (`5.2`, `5.3`, `5.3.1`), **Alex's Mobs** (`1.22.9+`), and **Citadel** (`2.6.3+`), with optional integrations for **Farmer's Delight** (`1.20.1-1.3.4`), **Alex's Mobs Delight** (`1.1.0`), **Alex's Delight** (`1.5`), **Immersive Tanning** (`1.1.1+`), **Carry On** (`2.1.2.7`, `2.1.5`, `2.1.6`), **JEI** (`15.0+`), **Jade** (`11.0+`), **Patchouli** (`1.20.1-85+`), and **Butchery: Alex's Mobs Addon** (`1.0.1-BETA`).
- **NeoForge 1.21.1** (`21.1.176+`, Java 21): Built for **Butchery** (`5.3.1+`), **Raguto's Alex's Mobs Unofficial Port** (`1.21.1-1.22.17+`), and **Citadel Unofficial Port** (`1.21.1-2.7.5+`), with optional integrations for **Farmer's Delight** (`1.21.1-1.3.4+`), **Immersive Tanning** (`1.4.2+`), **Carry On** (`2.2.6.13`, `2.2.7`–`2.2.8`), **JEI** (`19.0+`), **Jade** (`15.0+`), **Patchouli** (`1.21.1-93+`), built-in schema-v1 cooking-addon profiles (`alexsmobsdelight`, `alexsdelight`), and **Butchery: Alex's Mobs Addon**.

> [!WARNING]
> **NeoForge 1.21.1 Alex's Mobs Port Compatibility:** Multiple unofficial `1.21.1` ports declare `modId = "alexsmobs"` (for example Raguto's port vs. *Alex's Mobs Neo*). Install only **one** `alexsmobs` JAR at a time. Alex's Butchery `0.2.3` on NeoForge `1.21.1` is compiled and geometry-verified (`1,314` anatomy bounds entries) specifically against **Raguto's `1.21.1-1.22.17` + Citadel `1.21.1-2.7.5`**.

---

## Butchery (`5.2`, `5.3`, `5.3.1+`)

- **Shared tags & procedures**: Alex's Butchery joins Butchery's block and item tags (`#butchery:carcass`, `#butchery:small_carcass`, `#butchery:drained_carcass`, `#butchery:cleaver_only_hint`, `#butchery:carcass_no_states`, `#butchery:heads`, `#butchery:scrappable`, `#butchery:weighted_carcass_l`, `#butchery:weighted_carcass_ll`, `#butchery:skins`, `#butchery:head_mount`, `#butchery:raw_meat`, `#butchery:meat`), uses Butchery's 50 mB blood grate fills, drip particles, puddles, and organs tables, and grants Butchery's advancement chain (`firstcarcass`, `hangingaround`, `step_toward_leather`, `seasonedtoperfection`, `splish_splash`).
- **Weapon & enchantment parity**: Supports `butchery:butcherstouch` on both platforms, plus Butchery `5.3.1`'s data-driven ranged `butchery:hunter` enchantment on NeoForge `1.21.1` when `Only Cleavers Drop Carcasses` is enabled.
- **Instant Bleeding parity**: Calls Butchery's 50 mB `fillGrate` procedure once per owed fill (giving `250`, `1,000`, or `2,000 mB` identically across Butchery 5.2 and 5.3+, rather than Butchery's inconsistent instant-fill procedures).
- **Skin Rack**: Hanging one of Alex's Butchery's 32 skins swaps Butchery's empty rack for `alexsbutchery:skin_rack`, reusing Butchery's rack models and restoring Butchery's empty rack once leather or the raw skin is removed.
- **Taxidermy Table note**: `TaxidermyResultMixin` copies `MobData` (`BlockEntityTag.MobData` on 1.20.1; `DataComponents.BLOCK_ENTITY_DATA` on 1.21.1) from the head in slot 1 onto the output trophy. Note that Butchery's own taxidermy table exposes all slots to hoppers underneath (pulling ingredients out before finishing—an upstream Butchery behavior).
- **Butchery 5.3+ native quirks**: Butchery 5.3 and 5.3.1 no longer call bleeding handlers for their own Piglin Brute corpses and Brown Horse carcasses; Alex's Butchery's Jade integration detects this and offers no misleading step for those two blocks on 5.3+.

---

## Farmer's Delight (`1.20.1-1.3.4` / `1.21.1-1.3.4+`)

### Cutting Board Recipes (`alexsbutchery:farmersdelight/cutting/*`)

Loaded conditionally when `farmersdelight` is present (`forge:mod_loaded` with tool tag `#forge:tools/knives` on Forge 1.20.1; `neoforge:mod_loaded` with tool tag `#c:tools/knife` on NeoForge 1.21.1):

| Raw Input (`alexsbutchery:...`) | Output | Count |
|---|---|---|
| `raw_venison`, `raw_big_cat_meat`, `raw_bear_meat`, `raw_primate_meat`, `raw_bushmeat`, `raw_seal_meat`, `raw_cosmaw_meat`, `raw_endergrade_meat`, `raw_straddler_meat`, `raw_froststalker_meat` | `farmersdelight:minced_beef` | `2` |
| `raw_whale_meat`, `raw_elephant_meat`, `raw_rhino_meat`, `raw_laviathan_meat` | `farmersdelight:minced_beef` | `3` |
| `raw_game_bird`, `raw_emu_meat`, `raw_reptile_meat` | `farmersdelight:chicken_cuts` | `2` |
| `raw_tusklin_meat` | `farmersdelight:bacon` | `2` |
| `raw_shark_meat` | `farmersdelight:cod_slice` | `2` |

### Knives as Kill Weapons

- **Butchery 5.2 (Forge 1.20.1)**: `#farmersdelight:tools/knives` are treated as cleavers and always drop carcasses.
- **Butchery 5.3+ (Forge 1.20.1 & NeoForge 1.21.1)**: Knives (`#farmersdelight:tools/knives`, plus `#c:tools/knife` on NeoForge 1.21.1) drop carcasses only when **Farmers Delight Knives Drop Carcasses** (`FD_CARCASS_DROP`) is `true` in `config/Butchery.toml` (defaults to `false`).

---

## Cooking Addons: Alex's Mobs Delight & Alex's Delight

> [!NOTE]
> - **Forge 1.20.1:** Tested and verified against **Alex's Mobs Delight `1.1.0`** and **Alex's Delight `1.5`**. (*Alex's Delight `1.6` targets NeoForge 1.21.1 and cannot run on Forge 1.20.1.*)
> - **NeoForge 1.21.1:** All schema-v1 `compat_profiles` ship inside the NeoForge `1.21.1` JAR and activate automatically whenever a matching `1.21.1` `alexsmobsdelight` or `alexsdelight` build is installed and registers the referenced items. Missing items or uninstalled providers stay safely inactive; other food mods can be added via datapack profiles.

When either addon is installed (`compat.preferExternalProducts = true`), carcasses yield that addon's own items directly inside the stage loot tables (`alexsbutchery:compat_yield`). Hides, pelts, scutes, fat, hooves, bones, heads, and Butchery organs are unchanged.

### Supported Creature Yields

| Creature(s) | Group | Alex's Mobs Delight (`alexsmobsdelight`) | Alex's Delight (`alexsdelight`) | Quantity / Notes |
|---|---|---|---|---|
| **Grizzly Bear, Dropbear, Sea Bear** | `meat` | `raw_bear_meat` | *Native* | Native counts |
| **Crocodile, Caiman** | `meat` | `raw_crocodile_meat` | *Native* | Native counts |
| **Anaconda** | `meat` | `raw_anaconda` | *Native* | Native counts |
| **Bison** | `meat` | `raw_bison_meat` | `raw_bison` | **4–7** whole pieces (`1–2`, `2–3`, `1–2`) instead of 8–14 Butchery steaks |
| **Emu, Seagull, Hummingbird** | `meat` | `raw_emu`, `raw_seagull`, `raw_hummingbird` | *Native* | **1** whole bird at `cut_1` (`0` at `cut_2`) |
| **Froststalker** | `meat` | `raw_froststalker_meat` | *Native* | Native counts |
| **Tusklin** | `meat` | `raw_tusklin_meat` | *Native* | Native counts |
| **Seal** | `meat` | `seal_meat` | *Native* | Native counts |
| **Orca, Cachalot Whale** | `meat` | `whale_meat` | *Native* | Native counts |
| **Bunfungus** | `meat` | `raw_bunfungus_leg` | `raw_bunfungus` | AMD: `1`, `1`, `0–1` legs (`2–3` total); AD: native counts |
| **Terrapin, Alligator Snapping Turtle** | `meat` / `shell` | `raw_turtle_meat` / `terrapin_shell`, `alligator_snapping_turtle_shell` | *Native* | Native counts |
| **Mantis Shrimp** | `tail` | `mantis_shrimp_tail_green` / `_red` / `_lime` / `_white` | *Native* | **1** tail matching saved `Variant` (`0`–`3`); missing/unknown falls back to native |
| **Mimic Octopus** | `tentacles` | `mimic_octopus_tentacle` | *Native* | Native counts |
| **Devil's Hole Pupfish, Mudskipper** | `fish` | `raw_devils_hole_pupfish`, `raw_mudskipper` | *Native* | Native counts |

- **Default priority**: With both addons installed, `compat.providerPriority` defaults to `["alexsmobsdelight", "alexsdelight"]`, so Alex's Mobs Delight wins Bison and Bunfungus unless reordered in `alexsbutchery-server.toml` or overridden per creature via a datapack selection file.
- **Unchanged shared meats**: Kangaroo meat, moose ribs, catfish, lobster tails, centipede legs, maggots, and lost tentacles already use Alex's Mobs' own items and stay compatible with both addons. Rattlesnakes and Komodo Dragons keep `raw_reptile_meat`; other birds keep `raw_game_bird`.

### Double-Drop Suppression (`replaceMobDrops`)

When `replaceMobDrops = true`, carcass kills remove both native replaced drops (still in `#alexsbutchery:replaced_by_carcass`) and the `death_equivalents` of every active profile for that species—including cooked versions from burning deaths and extra rolls such as Alex's Mobs Delight's Dimensional Slicer. Specialty drops (crocodile claws/tails, bunfungus ears/hats, mantis shrimp tools, effect-holding seagulls, eggs) and **any stack with item NBT data (1.20.1) or non-default item components (1.21.1)** are preserved.

### One-Way 1:1 Crafting Conversions

For stacks harvested before installing a cooking addon, **14 shapeless 1:1 conversion recipes** (`alexsbutchery:compat/<provider>/<item>`) convert species-unambiguous items into the addon's item (raw → raw, cooked → cooked):
- **Into Alex's Mobs Delight**: `raw_bear_meat` / `cooked_bear_meat`, `raw_froststalker_meat` / `cooked_froststalker_meat`, `raw_tusklin_meat` / `cooked_tusklin_meat`, `raw_seal_meat` → `seal_meat`, `cooked_seal_meat`, `raw_whale_meat` → `whale_meat`, `cooked_whale_meat`, `terrapin_shell`, `snapping_turtle_shell` → `alligator_snapping_turtle_shell`.
- **Into Alex's Delight**: `raw_bunfungus_meat` → `raw_bunfungus`, `cooked_bunfungus_meat` → `cooked_bunfungus`.

Shared meats (`raw_reptile_meat`, `raw_game_bird`, Butchery steaks, `raw_mantis_shrimp_tail`) cannot convert because a loose stack no longer identifies its creature. Conversion ingredients use `forge:nbt` on Forge 1.20.1 and `neoforge:components` (`strict: true`, empty components) on NeoForge 1.21.1 so stacks carrying custom names, lore, NBT, or `minecraft:custom_data` are never accidentally stripped.

### Equal-Cut Tag Joins & Dual-Addon Conflict Resolution

Alex's Butchery appends compatible cuts to each addon's item tags (`replace: false`, `required: false`):
- `alexsdelight:kangaroo_shank` → `#alexsmobsdelight:raw_kangaroo_meat`
- `alexsdelight:cooked_kangaroo_shank` → `#alexsmobsdelight:cooked_kangaroo_meat`
- `alexsmobsdelight:cooked_kangaroo_meat_slice` → `#alexsdelight:cooked_kangaroo`
- `alexsdelight:loose_moose_rib` → `#alexsmobsdelight:raw_moose_meat`
- `alexsdelight:cooked_loose_moose_rib` → `#alexsmobsdelight:cooked_moose_meat`
- `alexsmobsdelight:cooked_bunfungus_leg` → `#alexsdelight:cooked_bunfungus`

When both addons are installed and `compat.resolveKnownRecipeConflicts = true`, the higher-priority provider owns four shared inputs while the losing addon's product remains reachable via safe alternate recipes under `alexsbutchery:compat_conflict/...`:

| Shared Input | Conflict | Alternate Route Created for the Non-Preferred Addon |
|---|---|---|
| `alexsmobs:kangaroo_meat` | Cutting board (`kangaroo_meat_cutting`) | Cutting board: 1× owner's cut (`raw_kangaroo_meat_slice` or `kangaroo_shank`) → 1× other cut |
| `alexsmobs:moose_ribs` | Cutting board (`moose_ribs_cutting`) | Cutting board: 1× owner's cut (`raw_moose_rib_piece` or `loose_moose_rib`) → 1× other cut |
| `alexsmobs:raw_catfish` | Cutting board (`catfish_cutting`) | Cutting board: 1× owner's `raw_catfish_slice` → 1× other `raw_catfish_slice` |
| `alexsmobs:centipede_leg` | Furnace / Smoker / Campfire (`centipede_leg_cooking`) | Farmer's Delight Cooking Pot: `1× alexsmobs:centipede_leg` → other addon's `cooked_centipede_leg` |

> [!NOTE]
> A shipped addon recipe is only removed if it matches the addon's original serialized recipe byte-for-byte. If a modpack or KubeJS script modified a conflicting recipe—or if an alternate would create a crafting loop or collide with a pack recipe—both recipes are kept and reported in `/alexsbutchery compat status`.

---

## Immersive Tanning (`1.1.1+` on 1.20.1 / `1.4.2+` on 1.21.1)

- **Hide Mounting (`alexsbutchery:immersive_tanning/hide_mounting_<size>`)**: Conditional `immersive_tanning:hide_mounting` recipes (`forge:mod_loaded` / `neoforge:mod_loaded`) automatically group all 32 Alex's Butchery skins, pelts, and hides into `small` (6), `medium` (17), and `large` (9) raw hides for Immersive Tanning's racks.
- **Skin Rack Drop Safety**: Alex's Butchery's `SkinRackBlock` drops its held skin or leather directly from container contents (`getDrops`) rather than its block loot table, preventing global loot modifiers (such as Immersive Tanning's *Binding Leather*) from altering skins when the rack is broken or emptied by hand.

---

## Carry On

- **Forge 1.20.1 (`2.1.2.7`, `2.1.5`, `2.1.6`)**: `CarryOnGate` selects `2.1.2.7-baked-model` (`2.1.2.7`) or `2.1.5-render-block` (`2.1.5`, `2.1.6`).
- **NeoForge 1.21.1 (`2.2.6.13`, `2.2.7`–`2.2.8`)**: `CarryOnGate` selects `2.2.6-baked-model` (`2.2.6.13`, which declares mod metadata `2.2.6`) or `2.2.8-render-block` (`2.2.7`–`2.2.8`, tested on `2.2.8`).
- **Verified bytecode gate & safe fallback**: On the physical client, `CarryOnGate` inspects Carry On's installed version and verifies target bytecode descriptors via ASM before any mixin is applied. If an unrecognized or incompatible future Carry On release changes those internal render signatures, the custom visual adapter disables itself cleanly before transformation, logs one warning, and falls back to Carry On's native block rendering so the game still boots and carries blocks normally.
- **Optional client presentation**: When an adapter is active and `carryOnPresentation = true`, carrying a carcass block uses a measured body grip (`carry_first_person` / `carry_third_person`), preserving saved appearance (`MobData`), cut stages, and skeletons without ticking world models. Explicit Carry On model overrides or replacement render scripts take precedence, and `/alexsbutchery compat status` reports the installed Carry On version, adapter gate state, and active client setting.
- **Server-side preservation**: Carrying preserves `MobData` and paused bleeding/acid progress across all supported Carry On versions. If a hook-required carcass is carried mid-bleed and placed on the floor without a hook or rope above it, bleeding pauses cleanly until re-hung without losing or resetting progress.

---

## JEI, Jade & Patchouli

![Survival inventory and JEI sidebar showcasing Alex's Mobs carcasses, pelts, and butchery tooltip](/screenshots/docs/alexs-butchery/carcass-items-and-jei-catalog.webp "Server-synchronized JEI Butchering recipes and carcass items.")

- **JEI (`15.0+` on 1.20.1 / `19.0+` on 1.21.1)**: Registers the **Butchering** category (`alexsbutchery:butchering`) using Butchery's hook, cleaver, and skinning knife as catalysts. Recipes are built from the server-synced `CompatView` (channel/payload `alexsbutchery:compat`, protocol `"2"`) on login and `/reload`, cleared on disconnect, and show exact count ranges, chances, active providers, variant branches (`Variant`), `"Carcasses no variant above matches"` fallback, and `"Server-defined"` warnings when datapacks replace stage tables completely. Creative tabs (`Butchery Carcasses`, `Butchery Blocks`, `Butchery Food`, `Butchery Items`) also hide native meats/shells that no creature yields on the connected server.
- **Jade (`11.0+` on 1.20.1 / `15.0+` on 1.21.1)**: Four toggleable Jade providers:
  - `alexsbutchery:carcass`: Next step & tool, progress (`X of Y steps`), hang-to-bleed prompt, bleeding `%`, acid dissolving `%`, acid bottle hint, and active cooking addon per drop group.
  - `alexsbutchery:skin_rack`: Hung skin name, next step (`salt` / `wet sponge`), curing `%`, or `Cured: take the leather`.
  - `alexsbutchery:butchery_carcass`: Recorded step-by-step guidance for **167 native Butchery carcasses and corpses** across Butchery `5.2` and `5.3`/`5.3.1` (leaving player corpses to Butchery's own tooltip).
  - `alexsbutchery:butchery_skin_rack`: Hung skin name, next step, and curing status (percentage on Butchery `5.3+`, `"Curing..."` on `5.2`) for Butchery's own skin rack.
- **Patchouli (`1.20.1-85+` / `1.21.1-93+`)**: Adds the **Alex's Mobs** category (`butchery:alexsbutchery`, 11 entries including rug crafting grids and *Cooking Addons*) to Butchery's *Butcher's Guide*.

---

## Official Addon (`butchery_alexs_mobs`)

If **Butchery: Alex's Mobs Addon** is installed and `compat.deferToOfficialAddon = true`, Alex's Butchery defers `bald_eagle`, `blobfish`, `caiman`, `capuchin_monkey`, `crow`, and `emu` (configurable via `compat.officialAddonMobs`) so kills never drop duplicate carcasses.
