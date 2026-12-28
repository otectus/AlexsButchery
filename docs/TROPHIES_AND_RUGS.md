# Heads, Trophies & Rugs

Alex's Butchery turns 62 of its creatures' heads into collectible severed heads, wall-mounted taxidermy trophies, and four full-floor pelt rugs—preserving the exact appearance of the individual mob you hunted.

---

## 1. Appearance Preservation (`MobData`)

When a creature is killed with a cleaver, its visual snapshot (`MobData`, stored inside `BlockEntityTag` item NBT on Forge 1.20.1 or `minecraft:block_entity_data` / `DataComponents.BLOCK_ENTITY_DATA` on NeoForge 1.21.1) is saved onto the carcass, passed into the harvested **Head** at the `head` stage, and carried automatically into:
- **Wall-Mounted Head Trophies** (`TaxidermyResultMixin` copies `MobData` from the head slot at Butchery's Taxidermy Table).
- **Pelt Rugs** (`alexsbutchery:rug` recipe copies `MobData` from the head used in crafting).
- **Skeletons** (acid preserves `MobData` for variant/size models).

Examples of preserved looks:
- **White Tiger** (`White: true`) → head, trophy, and **White Tiger Rug** (both item icon and placed block!).
- **Tusked vs. Tuskless Elephant** (`Tusked`), **Antlered vs. Antlerless Moose** (`Antlered`).
- **Terrapin** shell colors & patterns, **Catfish** sizes (`CatfishSize`), **Depressurized Blobfish**, **Silverback Gorilla**, **Leader Gelada Monkey**, **Queen Leafcutter Ant**, and size-scaled species (`BlobfishScale`, `TurtleScale`, `TriopsScale`, `PupfishScale`, `MosquitoScale`).

> [!NOTE]
> Heads harvested prior to version `0.2.1` on Forge 1.20.1 (or command-spawned heads without `MobData`) craft and mount cleanly using the species' default appearance. On NeoForge 1.21.1, datapack or command stacks supplying `BlockEntityTag.MobData` inside `minecraft:custom_data` also decode seamlessly.

---

## 2. Severed Heads (62 species)

- Harvested at the `head` stage with a **Cleaver** (the first cut on a drained carcass, or first cut on bloodless mobs with heads).
- Placeable on floors facing toward the player (`FACING`).
- **Selection vs. collision**: Selecting a head uses its **exported rendered anatomy** (`CarcassBounds`, geometry revision `6`), so an elephant's trunk/tusks or a whale's jaw extending past its block can be clicked directly. Collision stays a compact `4,0,4` to `12,8,12` block center.
- Tagged `#butchery:heads` so **Butchery's Hammer** breaks unwanted heads down, and `#butchery:scrappable` for Butchery's meat grinder. Mining drops the head with its `MobData` intact.
- **20 Headless Species** (no head block/item): Banana Slug, Blobfish, Catfish, Cosmic Cod, Devil's Hole Pupfish, Fly, Flying Fish, Giant Squid, Jerboa, Lobster, Mantis Shrimp, Mimic Octopus, Mimicube, Mudskipper, Mungus, Murmur, Rain Frog, Straddler, Stradpole, Triops.

---

## 3. Wall-Mounted Head Trophies (62 species)

![Wall-mounted animal head plaques displayed inside a butcher's lodge](/screenshots/docs/alexs-butchery/mounted-trophy-plaques.webp "Mounted creature trophy plaques earned by dismembering hunted game.")

### Crafting at the Taxidermy Table

Every head is mounted at Butchery's **Taxidermy Table** using:
- `1× minecraft:wheat`
- `1× alexsbutchery:<mob>_head`
- `1× butchery:<size>_empty_head_mount`

The empty mount size matches the creature's trophy size:

| Mount Size | Required Butchery Item | Species Count | Creatures |
|---|---|---|---|
| **Small** | `butchery:small_empty_head_mount` | 21 | Bald Eagle, Blue Jay, Caiman, Capuchin Monkey, Cockroach, Crimson Mosquito, Crow, Frilled Shark, Hummingbird, Leafcutter Ant, Platypus, Potoo, Raccoon, Rattlesnake, Roadrunner, Seagull, Skunk, Sugar Glider, Tasmanian Devil, Terrapin, Toucan |
| **Regular** | `butchery:empty_head_mount` | 31 | Alligator Snapping Turtle, Anaconda, Anteater, Bone Serpent, Bunfungus, Cave Centipede, Cosmaw, Crocodile, Dropbear, Emu, Endergrade, Farseer, Froststalker, Gazelle, Gelada Monkey, Gorilla, Grizzly Bear, Hammerhead Shark, Kangaroo, Komodo Dragon, Maned Wolf, Seal, Shoebill, Skelewag, Skreecher, Snow Leopard, Soul Vulture, Tarantula Hawk, Tiger, Tusklin, Warped Toad |
| **Large** | `butchery:large_empty_head_mount` | 10 | Bison, Cachalot Whale, Elephant, Laviathan, Moose, Orca, Rhinoceros, Sea Bear, Void Worm, Warped Mosco |

### Wall Placement & Geometry

- **Wall-hung**: Head mounts place onto the side of any sturdy block face (`isFaceSturdy`), facing outward. Placement is refused where there is no sturdy wall behind the plaque.
- **Wall support**: If the wall behind a trophy is broken, the trophy drops as an item preserving its `MobData` appearance. (Mounts placed before `0.2.1` on Forge 1.20.1 stay where placed until an adjacent block behind them changes.)
- **Flush contact & plaques**: Small trophies use a half-width, half-height regular wall plaque rather than Butchery's tilted tabletop stand. Skulls sit flush against the wood plaque face (`15/16`) across all four horizontal facings—using declared `head_attachment` cranium parts where a creature's head group root is empty and carries swept-back horns (such as `"head_attachment": ["headtop"]` on the Bone Serpent)—and both selection and collision cover the real plaque size (including the large plaque's lower trim).

---

## 4. Pelt Rugs (4 species)

Four creatures can be crafted into decorative pelt rugs using the `alexsbutchery:rug` shaped crafting recipe (**3 pelts/hides + 1 matching head**):

![Crafted grizzly bear, bison, tiger, and snow leopard pelt rugs spread across wooden planks](/screenshots/docs/alexs-butchery/pelt-rugs-display.webp "Craftable pelt rugs stitched from cured skins harvested with Butchery knives.")

```text
[ Pelt ] [ Head ] [ Pelt ]
[      ] [ Pelt ] [      ]
[      ] [      ] [      ]
```

| Rug | Skin Ingredient (×3) | Head Ingredient (×1) | Notes |
|---|---|---|---|
| **Grizzly Bear Rug** (`grizzly_bear_rug`) | `alexsbutchery:grizzly_pelt` | `alexsbutchery:grizzly_bear_head` | Flat grizzly pelt + head model |
| **Bison Rug** (`bison_rug`) | `alexsbutchery:bison_hide` | `alexsbutchery:bison_head` | Flat bison pelt + head model |
| **Tiger Rug** (`tiger_rug`) | `alexsbutchery:tiger_pelt` | `alexsbutchery:tiger_head` | Uses white tiger pelt (`coat_variant`) when crafted from a white tiger head |
| **Snow Leopard Rug** (`snow_leopard_rug`) | `alexsbutchery:snow_leopard_pelt` | `alexsbutchery:snow_leopard_head` | Flat spotted snow leopard pelt + head model |

**Rug properties:**
- Requires a sturdy supporting block directly underneath (`isFaceSturdy`), while allowing the large pelt overhang to drape seamlessly.
- Walk-through (empty collision shape), 1 pixel tall (`0..1/16`), and **dampens Sculk vibrations** (`#minecraft:dampens_vibrations`), just like wool carpets.
- Breaking a rug returns the item with its saved `MobData` intact.

---

## 5. Advancements

Alex's Butchery adds **7 advancements** under Butchery's own advancement tab (`butchery:butcher`), and also grants Butchery's own progression chain (`firstcarcass`, `hangingaround`, `step_toward_leather`, `seasonedtoperfection`, `splish_splash`) when you perform those steps with Alex's Mobs carcasses and skins:

| Advancement | Parent | Frame | How to Unlock |
|---|---|---|---|
| **Wild Game** | Butchery root (`butchery:butcher`) | Task | Kill an Alex's Mobs creature with a cleaver to get its carcass |
| **Where It Lies** | Wild Game | Task | Bleed a placed-at-death carcass right where it fell |
| **Birds of a Feather** | Wild Game | Task | Pluck a bird's carcass with a skinning knife |
| **Big Game Hunter** | Wild Game | Goal | Craft or obtain any Alex's Butchery head mount |
| **Bare Bones** | Wild Game | Task | Pour a bottle of sulfuric acid on a whole carcass |
| **Really Ties the Room Together** | Big Game Hunter | Task | Place any pelt rug on the floor |
| **Worm Food** | Where It Lies | Challenge | Perform the final cut (`cut_3`) on a Void Worm carcass |
