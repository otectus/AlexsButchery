# Carcass Handling

Every butcherable creature in Alex's Butchery follows Butchery's workflow: qualifying kill → placement/hanging → bleeding (if the creature has blood) → head removal → skinning or plucking → three cleaver cuts. Whole carcasses can also be dissolved with sulfuric acid into skeletons.

---

## 1. Qualifying Kills & Weapons

A kill produces a carcass when all of the following are true:

- **Adult mob**: Baby mobs never produce carcasses.
- **Eligible species**: The mob is one of the [82 covered species](CREATURES_AND_YIELDS.md), is not listed in `mobs.disabledMobs`, and is not deferred to `butchery_alexs_mobs` when `compat.deferToOfficialAddon` is enabled.
- **Tamed check**: Either the mob is untamed or `mobs.butcherTamedMobs` is `true` (default).
- **Living killer**: Killed by a living entity or player (`event.getSource().getEntity() != null`).
- **Valid weapon** (reads Butchery's `config/Butchery.toml`):
  - If Butchery's **Only Cleavers Drop Carcasses** (`SPECIFIC_TOOLS`) is `false`, any weapon works.
  - If **Only Cleavers Drop Carcasses** is `true` (default), the main-hand weapon must be:
    - A Butchery cleaver (`#butchery:cleaver`),
    - Another mod's cleaver (`#forge:cleaver` / `#c:cleaver`),
    - Enchanted with **Butcher's Touch** (`butchery:butcherstouch`)—or, on **NeoForge 1.21.1** (Butchery `5.3.1+`), Butchery's ranged **Hunter** enchantment (`butchery:hunter`), or
    - A **Farmer's Delight / common knife** (`#farmersdelight:tools/knives`, plus `#c:tools/knife` on **NeoForge 1.21.1**), **only** when allowed by Butchery's version rules:
      - **Butchery 5.2 (Forge 1.20.1)**: Farmer's Delight knives (`#farmersdelight:tools/knives`) are tagged as cleavers by Butchery and always count.
      - **Butchery 5.3+ (Forge 1.20.1 & NeoForge 1.21.1)**: Knives count only when **Farmers Delight Knives Drop Carcasses** (`FD_CARCASS_DROP`) is `true` in `config/Butchery.toml` under `["Farmers Delight Compatibility"]` (defaults to `false`). A Butchery cleaver that also carries a knife tag still counts as a cleaver.
  - **Void Worm (`alexsmobs:void_worm`)**: Always requires a weapon in `#butchery:boss_tool` (such as a **Netherite Cleaver**) for the killing blow in addition to the rules above.

### Death Drop Replacement (`replaceMobDrops`)

When `mobs.replaceMobDrops` is `true` (default) and a carcass is created:
- Alex's Butchery removes the ordinary death drops that the carcass will yield later—**per species** (meat, fur, hides, horns, feathers for birds that drop them, ink, bones for bone creatures, maggots, bunfungus red mushrooms, tusklin porkchops, and active cooking-addon meat equivalents, including cooked drops from burning deaths and extra rolls such as Alex's Mobs Delight's Dimensional Slicer).
- Specialty drops (such as crocodile claws/tails, bunfungus ears/hats, mantis shrimp tools, eggs, effect-holding seagulls) and **any stack carrying item NBT data (1.20.1) or non-default item components (1.21.1)** are kept.
- If a kill is refused (wrong weapon, baby, void, protected block placement), ordinary death drops are left untouched.

---

## 2. Carrying, Weight & Death Placement

![Large Alex's Mobs elephant, rhinoceros, and crocodile carcasses placed on the ground](/screenshots/docs/alexs-butchery/large-animal-carcasses.webp "Large creatures butcher cleanly in-world when too heavy for a ceiling meat hook.")

### Item Drops vs. Placed Blocks at Death

- **74 species** drop as a **Carcass item** by default (`DeathSpawnMode.ITEM`, max stack size `8` for carcasses, `16` for skeletons).
- **8 giant species** spawn directly as a **placed block** where they die (`DeathSpawnMode.PLACED_BLOCK`, max stack size `1` when mined/carried):
  - **Elephant**, **Laviathan**, **Sea Bear**, **Orca**, **Cachalot Whale**, **Giant Squid**, **Warped Mosco**, and **Void Worm**.
- Server owners can override which mobs spawn as blocks vs. items via `carcasses.deathSpawnMode` and `carcasses.deathSpawnOverrides` in [Configuration](CONFIGURATION.md).

### How Placed-at-Death Positioning Works

When a mob dies as a placed block:
- Alex's Butchery searches straight downward in the same loaded column for the lowest replaceable space (passing through air, plants, single snow layers, fire, water, and lava without force-loading chunks or deleting slabs, paths, soul sand, carpets, or deep snow).
- Lying carcasses rest cleanly on partial blocks such as slabs, paths, soul sand, and carpets—both visually and for targeting hitboxes.
- If the mob dies over the void, in protected land (spawn protection, Adventure mode, claim mods), or with no loaded resting space, block placement is cancelled and the creature keeps its ordinary death drops.

### Inventory Weight

While carrying carcasses in your inventory (when Butchery's **Weighted Carcasses** option is enabled):
- **Light carcasses** (`#butchery:weighted_carcass_l`): Apply **Slowness I**.
- **Heavy carcasses** (`#butchery:weighted_carcass_ll`): Apply **Slowness II** (Kangaroo, Rhinoceros, Bison, Moose, Cosmaw, Straddler, plus all 8 floor-default giants).

### Portable Progress & Carry On

- Mining a **whole** carcass (`stage 0` on ground or `stage 1` hanging) returns the carcass item preserving its `MobData` appearance snapshot and active **Bleeding** (`Bleeding`, `BleedTicks`, `Fills`) or **Acid** (`AcidTicks`) progress (stored in `BlockEntityTag` item NBT on Forge 1.20.1, or `minecraft:block_entity_data` / `DataComponents.BLOCK_ENTITY_DATA` on NeoForge 1.21.1).
- Mining a **partially butchered** carcass drops **Meat Scraps** (`butchery:meat_scraps`), matching Butchery.
- Picking up and placing carcasses with **Carry On** preserves appearance, cut stage, and bleeding/acid timers. If a hook-required carcass is picked up mid-bleed and placed on the floor without a hook/rope above it, bleeding **pauses safely** until it is hung again—never resetting or double-paying blood.

---

## 3. Hanging on Hooks & Ropes

- **74 hookable species** can hang from Butchery's **Hook** (`butchery:hook`) or **Rope** (`butchery:rope`).
- Right-click the hook or rope with a fresh carcass, drained carcass, or skeleton in your main hand while the block directly below the support is air.
- Hanging on a **Rope** advances the rope's blockstate (`0 → 1 → 2 → 3` or `4 → 5 → 6 → 7`; states `3` and `7` are full).
- Hanging obeys standard block-placement checks (Adventure mode `CanPlaceOn`, spawn protection, world border, and Forge/NeoForge block-place protection events). Refused attempts keep the carcass item, rope, and block untouched.
- Attempting to hang one of the 8 non-hookable giant species displays `"This carcass cannot be hung; butcher it where it lies"`.

---

## 4. Draining & Bleeding

Creatures fall into four blood classes (`BloodClass`):

| Blood Class | Fills (50 mB each) | Total Blood | Total Time (at 45 ticks/fill) | Who has it |
|---|---|---|---|---|
| `SMALL` | 5 | `250 mB` | `225 ticks` (11.25 s) | 21 small mammals, reptiles, birds, and Crimson Mosquito |
| `REGULAR` | 20 | `1,000 mB` | `900 ticks` (45 s) | 31 medium/large mammals, reptiles, birds, Hammerhead Shark, Farseer, Murmur |
| `LARGE` | 40 | `2,000 mB` | `1,800 ticks` (90 s) | The 8 default floor giants |
| `NONE` | 0 | `0 mB` | Instant (skips draining) | 22 bloodless species (fish, insects, crustaceans, slugs, bone/sculk/slime/fungus mobs) |

- **Starting bleeding**: Right-click a fresh bleeding carcass (`CarcassBlock`) with a **Cleaver**.
  - Hookable carcasses normally require hanging from a hook/rope to bleed, unless the creature's entity ID is added to `carcasses.groundBleedingMobs` in `alexsbutchery-server.toml`.
  - Floor-default carcasses bleed directly on the ground.
- **Blood collection**: Each 50 mB fill drips into the first open **Blood Grate** (`butchery:blood_grate`) up to **16 blocks** below (or **5 blocks** below for `SMALL` carcasses). If no grate can accept the blood, puddles may form on the ground according to Butchery's **Blood Puddle** option.
- **Instant Bleeding**: When Butchery's **Instant Bleeding** (`INSTANT_BLEED`) option is enabled, right-clicking with a cleaver immediately emits all remaining owed 50 mB fills (exact parity with timed bleeding) and converts the carcass into a **Drained Carcass**.
- **Bloodless carcasses** (`BloodClass.NONE`, `StagedCarcassBlock`) skip draining altogether and can be cut immediately on the ground or while hanging.

---

## 5. Skinning, Plucking & Dismemberment

Once a bleeding carcass is drained (or immediately on a bloodless carcass), right-click with the required tool for the next stage. All stages follow Butchery's state numbering so Butchery's hints and advancements match seamlessly:

![Row of Alex's Mobs carcasses showing drained, skinned, and butchered hook stages](/screenshots/docs/alexs-butchery/carcass-processing-stages.webp "Progressive carcass stages from fresh drop to drained, skinned, and portioned cuts.")

| Stage | Action Key | Tool Required | What It Drops |
|---|---|---|---|
| **Head** *(if creature has head)* | `head` | Cleaver | `<mob>_head` (carrying `MobData` appearance) + species head extras (horns, tusks, teeth, eyes, mandibles, ambergris) |
| **Skin / Pluck** *(if bleeds & has skin/feathers)* | `skin` / `pluck` | Skinning Knife | Species pelt/hide/skin or feathers (`pluck` for all 11 birds; `skin` for 33 skinned species) |
| **First Cut** | `cut_1` | Cleaver | First cut of meat/parts + animal fat/poison/specials + Butchery organs (if enabled) |
| **Second Cut** | `cut_2` | Cleaver | Second cut of meat/parts + species extras + Butchery organs (if enabled) |
| **Last Cut** | `cut_3` | Cleaver | Final meat/bones/feet/scraps + Butchery organs (if enabled); removes the carcass block |

Notes:
- **Skip logic**: Headless creatures skip `head`; skinless and bloodless creatures skip `skin`/`pluck`.
- **Anatomical conditions**: Elephants drop `alexsbutchery:elephant_tusk` (75% chance) only if the killed elephant had `Tusked = true` (or lacks that key); Moose drop `alexsmobs:moose_antler` (80% chance) only if `Antlered = true` (or absent).
- **Looting & durability**: If Butchery's **Looting Enchantment** option is enabled, each cut rolls `1 + LootingLevel` times. The tool's enchantments are read *before* taking 1 durability damage, so the final hit that breaks a cleaver or knife still applies Looting properly.
- **Organs**: Rolled from `butchery:blocks/organs_drop_1..3` on `cut_1`–`cut_3` when Butchery's **Organs** option is enabled, except for bloodless mobs and **Warped Mosco**.
- **Visual progression**: Cut stages swap to separate muscle/tissue geometry, expose ribs, shed turtle shells at `cut_1`, and shorten multipart chains (Anacondas, Cave Centipedes, Bone Serpents, Void Worms) segment by segment.

---

## 6. Acid & Skeletons

![Alex's Butchery exhibition room displaying fitted skeletons of desert, forest, and aquatic creatures](/screenshots/docs/alexs-butchery/fitted-animal-skeletons-exhibit.webp "Fitted skeletal geometry dissolved from whole carcasses using Butchery's Bottle of Sulfuric Acid.")

- **Pouring sulfuric acid**: Right-click any **whole** carcass (`stage 0` ground or `stage 1` hanging, fresh or drained, **not** currently bleeding) of a creature with bones with a **Bottle of Sulfuric Acid** (`#forge:acid_bottle` / `#c:acid_bottle`).
  - Consumes the acid bottle and returns an empty `minecraft:glass_bottle`.
  - Fizzes with bubble particles for **220 ticks (11 seconds)** (`Acid.DISSOLVE_TICKS`), surviving chunk unloads and world reloads.
  - **Exclusive lock**: While acid is dissolving a carcass, no cleaver, skinning knife, or second bottle of acid works on it (displaying `"The acid is still dissolving this carcass."`).
- **Result**: Converts the carcass in place (preserving facing, hanging vs. lying pose, and `MobData` appearance/variant) into a decorative **`<mob>_skeleton` (`SkeletonBlock`)**.
- **Skeleton coverage**: **61 of the 82 species** have skeletons (55 bleeding creatures with bones plus all 6 fish). The **21 creatures without skeletons** are the 16 boneless invertebrates/slimes/bone-mobs (`banana_slug`, `bone_serpent`, `centipede`, `cockroach`, `fly`, `leafcutter_ant`, `lobster`, `mantis_shrimp`, `mimic_octopus`, `mimicube`, `mungus`, `skelewag`, `skreecher`, `stradpole`, `tarantula_hawk`, `triops`) plus 5 bleeding creatures without standard bone skeletons (`crimson_mosquito`, `giant_squid`, `murmur`, `void_worm`, `warped_mosco`).

---

## 7. Curing Skins on the Skin Rack

Alex's Butchery adds **32 distinct skins, pelts, and hides** (plus Kangaroo drops Alex's Mobs' `kangaroo_hide`). Because Butchery's native skin rack blockstate only knows its own built-in skins, right-clicking an empty Butchery **Skin Rack** (`butchery:skin_rack`, `blockstate == 0`) with any of Alex's Butchery's 32 skins temporarily swaps the block for `alexsbutchery:skin_rack`:

![Row of drying racks curing pelts and hides from Alex's Mobs animals](/screenshots/docs/alexs-butchery/skin-drying-and-curing.webp "Pelts curing on drying racks alongside storage crates.")

1. **Hang the skin**: Right-click an empty Butchery Skin Rack with an Alex's Butchery skin/pelt/hide.
2. **Apply salt**: Right-click the rack with **Salt** (`butchery:salt`, `#forge:salt`, or `#c:salt`).
3. **Wet with a sponge**: Right-click the salted rack with a wet Butchery **Sponge** (`butchery:sponge` soaked in a cauldron with `spongeWetness >= 1.0` in its item NBT / `minecraft:custom_data`). This consumes 1 point of wetness and starts a **1,800-tick (90-second)** curing timer.
4. **Collect leather**: Once cured, right-click the rack to pop off `minecraft:leather` and automatically restore Butchery's empty rack.

- **Retrieving an uncured skin**: While hung or salted (before wetting), **Sneak + right-click with an empty hand** to take the skin back and restore Butchery's empty rack.
- **Breaking the rack**: Destroying the rack (by player, explosion, or command) drops Butchery's empty skin rack from the block loot table plus the held skin (or cured leather if done) as container contents.
