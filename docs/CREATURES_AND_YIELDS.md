# Creatures & Yields

Alex's Butchery covers **82 of Alex's Mobs' 90 creatures** (`#alexsbutchery:butcherable`).

## Excluded Creatures (8)

Eight Alex's Mobs creatures have nothing organic to butcher and are intentionally excluded (their normal behavior and drops are unchanged):
- **Comb Jelly**, **Enderiophage**, **Flutter** (plant-like), **Guster**, **Rocky Roller**, **Spectre**, **Sunbird**, **Underminer**

> [!NOTE]
> If the official **Butchery: Alex's Mobs Addon** (`butchery_alexs_mobs`) is installed and `compat.deferToOfficialAddon` is `true`, Alex's Butchery also defers its 6 covered species (`bald_eagle`, `blobfish`, `caiman`, `capuchin_monkey`, `crow`, `emu`) to that addon.

---

## Summary Counts

| Feature | Count | Notes |
|---|---|---|
| Total butcherable creatures | **82** | 74 hookable at death, 8 floor-placed giants |
| Bleeding species | **60** | 21 Small (`250 mB`), 31 Regular (`1,000 mB`), 8 Large (`2,000 mB`) |
| Bloodless species | **22** | Cut directly without draining (`StagedCarcassBlock`) |
| Species with heads & wall mounts | **62** | 21 Small, 31 Regular, 10 Large mounts (`20` headless species) |
| Species with acid skeletons | **61** | 55 bleeding species with bones + all 6 fish (`21` without skeletons) |
| Skinned / Plucked / Skinless | **33** / **11** / **38** | 32 new skins + `alexsmobs:kangaroo_hide`; 11 plucked birds |
| Pelt rugs | **4** | Grizzly Bear, Bison, Tiger (incl. White Tiger coat), Snow Leopard |

---

## Complete Creature Reference (All 82)

Columns show default (`SPECIES_DEFAULT`) behavior and native (`Alex's Butchery`) drops before cooking-addon replacements. When a supported cooking addon (`Alex's Mobs Delight` or `Alex's Delight`) or custom `compat_profiles` datapack is active, replaceable product groups (`meat`, `shell`, `tail`, `tentacles`, and `fish`) yield the provider's equivalent item directly inside the stage loot tables without changing hides, fur, scutes, fat, hooves, bones, heads, or Butchery organs (see [Compatibility](COMPATIBILITY.md)).

### Land Mammals (24)

| Creature (`entity`) | Place / Blood | Weight | Skin / Mount / Skel | Stage Drops (`head` / `skin` / `cut_1` / `cut_2` / `cut_3`) | Replaces on Death |
|---|---|---|---|---|---|
| **Grizzly Bear** (`grizzly_bear`) | Hook · `1000 mB` | Light | Skin · Regular · Skel *(Rug)* | `head`: Grizzly Bear Head · `skin`: Grizzly Pelt (1–2) · `cut_1`: Raw Bear Meat (1–2), Animal Fat (1) · `cut_2`: Raw Bear Meat (2–3) · `cut_3`: Raw Bear Meat (1–2), Bone (2–3), Bear Fur (1–2) | `alexsmobs:bear_fur` |
| **Gazelle** (`gazelle`) | Hook · `1000 mB` | Light | Skin · Regular · Skel | `head`: Gazelle Head, Gazelle Horn (2) · `skin`: Gazelle Hide (1) · `cut_1`: Raw Venison (1–2), Animal Fat (1) · `cut_2`: Raw Venison (2–3) · `cut_3`: Raw Venison (1–2), Bone (2–3) | `alexsmobs:gazelle_horn` |
| **Gorilla** (`gorilla`) | Hook · `1000 mB` | Light | Skin · Regular · Skel | `head`: Gorilla Head · `skin`: Gorilla Hide (1–2) · `cut_1`: Raw Primate Meat (1–2), Animal Fat (1) · `cut_2`: Raw Primate Meat (2–3) · `cut_3`: Raw Primate Meat (1–2), Bone (2–3) | — |
| **Kangaroo** (`kangaroo`) | Hook · `1000 mB` | Heavy | Skin · Regular · Skel | `head`: Kangaroo Head · `skin`: Kangaroo Hide (1–2) · `cut_1`: Kangaroo Meat (1–2), Animal Fat (1) · `cut_2`: Kangaroo Meat (2–3) · `cut_3`: Kangaroo Meat (1–2), Bone (2–3) | `alexsmobs:kangaroo_meat`, `kangaroo_hide` |
| **Elephant** (`elephant`) | **Floor** · `2000 mB` | Heavy | Skin · Large · Skel | `head`: Elephant Head, Elephant Tusk (2, 75% if `Tusked`) · `skin`: Elephant Hide (4–6) · `cut_1`: Raw Elephant Meat (3–5), Animal Fat (2–3) · `cut_2`: Raw Elephant Meat (4–6) · `cut_3`: Raw Elephant Meat (3–4), Bone (6–8) | — |
| **Rhinoceros** (`rhinoceros`) | Hook · `1000 mB` | Heavy | Skin · Large · Skel | `head`: Rhinoceros Head, Rhinoceros Horn (1) · `skin`: Rhinoceros Hide (2–3) · `cut_1`: Raw Rhinoceros Meat (1–2), Animal Fat (1–2) · `cut_2`: Raw Rhinoceros Meat (2–3) · `cut_3`: Raw Rhinoceros Meat (1–2), Bone (2–3) | — |
| **Bison** (`bison`) | Hook · `1000 mB` | Heavy | Skin · Large · Skel *(Rug)* | `head`: Bison Head · `skin`: Bison Hide (1–2), Bison Fur (2–3) · `cut_1`: Raw Chuck Steak (1–2), Raw Ribeye Steak (1–2), Animal Fat (1) · `cut_2`: Raw Chuck Steak (2–3), Raw Sirloin Steak (1–2), Raw T-Bone Steak (1) · `cut_3`: Raw Chuck Steak (1–2), Raw Rump Steak (1–2), Bone (2–3), Hoof (2) | `minecraft:beef`, `alexsmobs:bison_fur` |
| **Moose** (`moose`) | Hook · `1000 mB` | Heavy | Skin · Large · Skel | `head`: Moose Head, Moose Antler (2, 80% if `Antlered`) · `skin`: Moose Hide (1–2) · `cut_1`: Moose Ribs (1–2), Animal Fat (1) · `cut_2`: Moose Ribs (2–3), Raw Venison (1–2) · `cut_3`: Moose Ribs (1–2), Bone (2–3) | `alexsmobs:moose_ribs`, `moose_antler` |
| **Tiger** (`tiger`) | Hook · `1000 mB` | Light | Skin · Regular · Skel *(Rug + White Coat)* | `head`: Tiger Head · `skin`: Tiger Pelt (1) · `cut_1`: Raw Big Cat Meat (1–2), Animal Fat (1) · `cut_2`: Raw Big Cat Meat (2–3) · `cut_3`: Raw Big Cat Meat (1–2), Bone (2–3) | — |
| **Snow Leopard** (`snow_leopard`) | Hook · `1000 mB` | Light | Skin · Regular · Skel *(Rug)* | `head`: Snow Leopard Head · `skin`: Snow Leopard Pelt (1) · `cut_1`: Raw Big Cat Meat (1–2), Animal Fat (1) · `cut_2`: Raw Big Cat Meat (2–3) · `cut_3`: Raw Big Cat Meat (1–2), Bone (2–3) | — |
| **Maned Wolf** (`maned_wolf`) | Hook · `1000 mB` | Light | Skin · Regular · Skel | `head`: Maned Wolf Head · `skin`: Maned Wolf Pelt (1) · `cut_1`: Raw Wolf Meat (1–2), Animal Fat (1) · `cut_2`: Raw Wolf Meat (2–3) · `cut_3`: Raw Wolf Meat (1–2), Bone (2–3) | — |
| **Anteater** (`anteater`) | Hook · `1000 mB` | Light | Skin · Regular · Skel | `head`: Anteater Head · `skin`: Anteater Hide (1) · `cut_1`: Raw Bushmeat (1–2), Animal Fat (1) · `cut_2`: Raw Bushmeat (2–3) · `cut_3`: Raw Bushmeat (1–2), Bone (2–3) | — |
| **Gelada Monkey** (`gelada_monkey`) | Hook · `1000 mB` | Light | Skin · Regular · Skel | `head`: Gelada Monkey Head · `skin`: Gelada Pelt (1) · `cut_1`: Raw Primate Meat (1–2), Animal Fat (1) · `cut_2`: Raw Primate Meat (2–3) · `cut_3`: Raw Primate Meat (1–2), Bone (2–3) | — |
| **Dropbear** (`dropbear`) | Hook · `1000 mB` | Light | Skin · Regular · Skel | `head`: Dropbear Head · `skin`: Dropbear Pelt (1) · `cut_1`: Raw Bear Meat (1–2), Animal Fat (1), Dropbear Claw (2–4) · `cut_2`: Raw Bear Meat (2–3) · `cut_3`: Raw Bear Meat (1–2), Bone (2–3) | `alexsmobs:dropbear_claw` |
| **Froststalker** (`froststalker`) | Hook · `1000 mB` | Light | Skin · Regular · Skel | `head`: Froststalker Head, Froststalker Horn (1) · `skin`: Froststalker Hide (1) · `cut_1`: Raw Froststalker Meat (1–2), Animal Fat (1) · `cut_2`: Raw Froststalker Meat (2–3) · `cut_3`: Raw Froststalker Meat (1–2), Bone (2–3) | `alexsmobs:froststalker_horn` |
| **Tusklin** (`tusklin`) | Hook · `1000 mB` | Light | Skin · Regular · Skel | `head`: Tusklin Head, Tusklin Tusk (2) · `skin`: Tusklin Hide (1–2) · `cut_1`: Raw Tusklin Meat (1–2), Animal Fat (1) · `cut_2`: Raw Tusklin Meat (2–3) · `cut_3`: Raw Tusklin Meat (1–2), Bone (2–3) | `minecraft:porkchop` |
| **Bunfungus** (`bunfungus`) | Hook · `1000 mB` | Light | Skinless · Regular · Skel | `head`: Bunfungus Head · `cut_1`: Raw Bunfungus Meat (1–2), Animal Fat (1) · `cut_2`: Raw Bunfungus Meat (2–3), Red Mushroom (1–2), Brown Mushroom (1–2) · `cut_3`: Raw Bunfungus Meat (1–2), Bone (2–3) | `minecraft:red_mushroom` |
| **Warped Toad** (`warped_toad`) | Hook · `1000 mB` | Light | Skinless · Regular · Skel | `head`: Warped Toad Head · `cut_1`: Raw Warped Toad Leg (1–2), Animal Fat (1) · `cut_2`: Raw Warped Toad Leg (2–3) · `cut_3`: Raw Warped Toad Leg (1–2), Bone (2–3) | — |
| **Cosmaw** (`cosmaw`) | Hook · `1000 mB` | Heavy | Skin · Regular · Skel | `head`: Cosmaw Head · `skin`: Cosmaw Hide (1–2) · `cut_1`: Raw Cosmaw Meat (1–2), Animal Fat (1) · `cut_2`: Raw Cosmaw Meat (2–3) · `cut_3`: Raw Cosmaw Meat (1–2), Bone (2–3) | — |
| **Endergrade** (`endergrade`) | Hook · `1000 mB` | Light | Skin · Regular · Skel | `head`: Endergrade Head · `skin`: Endergrade Hide (1) · `cut_1`: Raw Endergrade Meat (1–2), Animal Fat (1) · `cut_2`: Raw Endergrade Meat (2–3), Chorus Fruit (1–2) · `cut_3`: Raw Endergrade Meat (1–2), Bone (2–3) | — |
| **Straddler** (`straddler`) | Hook · `1000 mB` | Heavy | Skinless · Headless · Skel | `cut_1`: Raw Straddler Meat (1–2), Animal Fat (1) · `cut_2`: Raw Straddler Meat (2–3) · `cut_3`: Raw Straddler Meat (1–2), Bone (2–3), Straddlite (1–2) | `alexsmobs:straddlite` |
| **Laviathan** (`laviathan`) | **Floor** · `2000 mB` | Heavy | Skin · Large · Skel | `head`: Laviathan Head · `skin`: Laviathan Hide (3–4) · `cut_1`: Raw Laviathan Meat (3–5), Animal Fat (2–3) · `cut_2`: Raw Laviathan Meat (4–6) · `cut_3`: Raw Laviathan Meat (3–4), Bone (6–8) | — |
| **Seal** (`seal`) | Hook · `1000 mB` | Light | Skin · Regular · Skel | `head`: Seal Head · `skin`: Seal Skin (1–2) · `cut_1`: Raw Seal Meat (1–2), Animal Fat (1–2) · `cut_2`: Raw Seal Meat (2–3) · `cut_3`: Raw Seal Meat (1–2), Bone (2–3) | — |
| **Sea Bear** (`sea_bear`) | **Floor** · `2000 mB` | Heavy | Skin · Large · Skel | `head`: Sea Bear Head · `skin`: Sea Bear Hide (3–4) · `cut_1`: Raw Bear Meat (3–5), Animal Fat (2–3) · `cut_2`: Raw Bear Meat (4–6) · `cut_3`: Raw Bear Meat (3–4), Bone (6–8) | — |

### Reptiles (7)

| Creature (`entity`) | Place / Blood | Weight | Skin / Mount / Skel | Stage Drops (`head` / `skin` / `cut_1` / `cut_2` / `cut_3`) | Replaces on Death |
|---|---|---|---|---|---|
| **Anaconda** (`anaconda`) | Hook · `1000 mB` | Light | Skin · Regular · Skel | `head`: Anaconda Head · `skin`: Anaconda Skin (1–2) · `cut_1`: Raw Reptile Meat (1–2) · `cut_2`: Raw Reptile Meat (2–3) · `cut_3`: Raw Reptile Meat (1–2), Bone (2–3) | — |
| **Rattlesnake** (`rattlesnake`) | Hook · `250 mB` | Light | Skin · Small · Skel | `head`: Rattlesnake Head · `skin`: Rattlesnake Skin (1) · `cut_1`: Raw Reptile Meat (1), Poison Sac (1) · `cut_2`: Raw Reptile Meat (1), Rattlesnake Rattle (1) · `cut_3`: Bone (1) | `alexsmobs:rattlesnake_rattle` |
| **Komodo Dragon** (`komodo_dragon`) | Hook · `1000 mB` | Light | Skin · Regular · Skel | `head`: Komodo Dragon Head · `skin`: Komodo Hide (1) · `cut_1`: Raw Reptile Meat (1–2), Animal Fat (1), Poison Sac (1) · `cut_2`: Raw Reptile Meat (2–3) · `cut_3`: Raw Reptile Meat (1–2), Bone (2–3) | — |
| **Crocodile** (`crocodile`) | Hook · `1000 mB` | Light | Skin · Regular · Skel | `head`: Crocodile Head · `skin`: Crocodile Hide (1–2), Crocodile Scute (2–4) · `cut_1`: Raw Reptile Meat (1–2), Animal Fat (1) · `cut_2`: Raw Reptile Meat (2–3) · `cut_3`: Raw Reptile Meat (1–2), Bone (2–3) | `alexsmobs:crocodile_scute` |
| **Caiman** (`caiman`) | Hook · `250 mB` | Light | Skin · Small · Skel | `head`: Caiman Head · `skin`: Caiman Hide (1), Crocodile Scute (1–2) · `cut_1`: Raw Reptile Meat (1) · `cut_2`: Raw Reptile Meat (1) · `cut_3`: Bone (1) | — |
| **Alligator Snapping Turtle** (`alligator_snapping_turtle`) | Hook · `1000 mB` | Light | Skinless · Regular · Skel | `head`: Alligator Snapping Turtle Head · `cut_1`: Raw Turtle Meat (1–2), Animal Fat (1), Snapping Turtle Shell (1), Spiked Scute (1–2) · `cut_2`: Raw Turtle Meat (2–3) · `cut_3`: Raw Turtle Meat (1–2), Bone (2–3) | `alexsmobs:spiked_scute` |
| **Terrapin** (`terrapin`) | Hook · `250 mB` | Light | Skinless · Small · Skel | `head`: Terrapin Head · `cut_1`: Raw Turtle Meat (1), Terrapin Shell (1) · `cut_2`: Raw Turtle Meat (1) · `cut_3`: Bone (1) | — |

### Birds (11)

All 11 birds are hookable, light, have a head and skeleton, and use **Pluck** instead of Skin (`cut_3` always yields `butchery:bird_foot` ×2 + `minecraft:bone` ×1).

| Creature (`entity`) | Blood | Mount | `pluck` Drops | `cut_1` / `cut_2` Drops | Replaces on Death |
|---|---|---|---|---|---|
| **Emu** (`emu`) | `1000 mB` | Regular | Feather (3–5), Emu Feather (1–2) | `cut_1`: Raw Emu Meat (1–2) · `cut_2`: Raw Emu Meat (1) | `alexsmobs:emu_feather`, `minecraft:feather` |
| **Roadrunner** (`roadrunner`) | `250 mB` | Small | Feather (1–3), Roadrunner Feather (1, 50%) | `cut_1`: Raw Game Bird (1) · `cut_2`: Raw Game Bird (1) | `alexsmobs:roadrunner_feather`, `minecraft:feather` |
| **Shoebill** (`shoebill`) | `1000 mB` | Regular | Feather (3–5) | `cut_1`: Raw Game Bird (1–2) · `cut_2`: Raw Game Bird (1) | `minecraft:feather` |
| **Seagull** (`seagull`) | `250 mB` | Small | Feather (1–3) | `cut_1`: Raw Game Bird (1) · `cut_2`: Raw Game Bird (1) | `minecraft:feather` |
| **Crow** (`crow`) | `250 mB` | Small | Feather (1–3) | `cut_1`: Raw Game Bird (1) · `cut_2`: Raw Game Bird (1) | `minecraft:feather` |
| **Blue Jay** (`blue_jay`) | `250 mB` | Small | Feather (1–3) | `cut_1`: Raw Game Bird (1) · `cut_2`: Raw Game Bird (1) | `minecraft:feather` |
| **Toucan** (`toucan`) | `250 mB` | Small | Feather (1–3) | `cut_1`: Raw Game Bird (1) · `cut_2`: Raw Game Bird (1) | `minecraft:feather` |
| **Potoo** (`potoo`) | `250 mB` | Small | Feather (1–3) | `cut_1`: Raw Game Bird (1) · `cut_2`: Raw Game Bird (1) | `minecraft:feather` |
| **Bald Eagle** (`bald_eagle`) | `250 mB` | Small | Feather (1–3) | `cut_1`: Raw Game Bird (1) · `cut_2`: Raw Game Bird (1) | `minecraft:feather` |
| **Hummingbird** (`hummingbird`) | `250 mB` | Small | Feather (1–3) | `cut_1`: Raw Game Bird (1) · `cut_2`: Raw Game Bird (1) | — |
| **Soul Vulture** (`soul_vulture`) | `1000 mB` | Regular | Feather (3–5) | `cut_1`: Soul Heart (1) · `cut_2`: Bone (1–2) | `alexsmobs:soul_heart`, `minecraft:bone` |

### Small Mammals (8)

All 8 are hookable, `Small (250 mB)`, Light, and have skeletons (`cut_3` always yields `minecraft:bone` ×1).

| Creature (`entity`) | Skin / Mount | Stage Drops (`head` / `skin` / `cut_1` / `cut_2`) | Replaces on Death |
|---|---|---|---|
| **Raccoon** (`raccoon`) | Skin · Small | `head`: Raccoon Head · `skin`: Raccoon Pelt (1) · `cut_1`: Raw Bushmeat (1) · `cut_2`: Raw Bushmeat (1), Raccoon Tail (1) | `alexsmobs:raccoon_tail` |
| **Skunk** (`skunk`) | Skin · Small | `head`: Skunk Head · `skin`: Skunk Pelt (1) · `cut_1`: Raw Bushmeat (1) · `cut_2`: Raw Bushmeat (1) | — |
| **Tasmanian Devil** (`tasmanian_devil`) | Skin · Small | `head`: Tasmanian Devil Head · `skin`: Tasmanian Devil Pelt (1) · `cut_1`: Raw Bushmeat (1) · `cut_2`: Raw Bushmeat (1) | — |
| **Platypus** (`platypus`) | Skin · Small | `head`: Platypus Head · `skin`: Platypus Pelt (1) · `cut_1`: Raw Bushmeat (1), Poison Sac (1) · `cut_2`: Raw Bushmeat (1) | — |
| **Jerboa** (`jerboa`) | Skinless · Headless | `cut_1`: Raw Bushmeat (1) · `cut_2`: Raw Bushmeat (1) | — |
| **Sugar Glider** (`sugar_glider`) | Skinless · Small | `head`: Sugar Glider Head · `cut_1`: Raw Bushmeat (1) · `cut_2`: Raw Bushmeat (1) | — |
| **Capuchin Monkey** (`capuchin_monkey`) | Skinless · Small | `head`: Capuchin Monkey Head · `cut_1`: Raw Primate Meat (1) · `cut_2`: Raw Primate Meat (1) | — |
| **Rain Frog** (`rain_frog`) | Skinless · Headless | `cut_1`: Raw Gray Frog Leg (1) · `cut_2`: Raw Gray Frog Leg (1) | — |

### Aquatic (16)

| Creature (`entity`) | Place / Blood | Weight | Skin / Mount / Skel | Stage Drops (`head` / `skin` / `cut_1` / `cut_2` / `cut_3`) | Replaces on Death |
|---|---|---|---|---|---|
| **Orca** (`orca`) | **Floor** · `2000 mB` | Heavy | Skin · Large · Skel | `head`: Orca Head · `skin`: Orca Hide (3–4) · `cut_1`: Raw Whale Meat (3–5), Animal Fat (2–3) · `cut_2`: Raw Whale Meat (4–6), Animal Fat (2–3) · `cut_3`: Raw Whale Meat (3–4), Bone (6–8) | — |
| **Cachalot Whale** (`cachalot_whale`) | **Floor** · `2000 mB` | Heavy | Skin · Large · Skel | `head`: Cachalot Whale Head, Cachalot Whale Tooth (2–4), Ambergris (1, 15%) · `skin`: Whale Hide (4–6) · `cut_1`: Raw Whale Meat (3–5), Animal Fat (2–3) · `cut_2`: Raw Whale Meat (4–6), Animal Fat (3–4) · `cut_3`: Raw Whale Meat (3–4), Bone (6–8) | `alexsmobs:cachalot_whale_tooth`, `ambergris` |
| **Hammerhead Shark** (`hammerhead_shark`) | Hook · `1000 mB` | Light | Skin · Regular · Skel | `head`: Hammerhead Shark Head, Shark Tooth (2–4) · `skin`: Shark Skin (1) · `cut_1`: Raw Shark Meat (1–2) · `cut_2`: Raw Shark Meat (2–3) · `cut_3`: Raw Shark Meat (1–2), Bone (2–3) | `alexsmobs:shark_tooth` |
| **Frilled Shark** (`frilled_shark`) | Hook · `250 mB` | Light | Skinless · Small · Skel | `head`: Frilled Shark Head, Serrated Shark Tooth (1) · `cut_1`: Raw Shark Meat (1) · `cut_2`: Raw Shark Meat (1) · `cut_3`: Bone (1) | `alexsmobs:serrated_shark_tooth` |
| **Giant Squid** (`giant_squid`) | **Floor** · `2000 mB` | Heavy | Skinless · Headless · No Skel | `cut_1`: Tentacles (3–4), Lost Tentacle (1) · `cut_2`: Tentacles (3–4), Ink Sac (1–2) · `cut_3`: Ink Sac (1), Meat Scraps (2–3) | `alexsmobs:lost_tentacle`, `minecraft:ink_sac` |
| **Mimic Octopus** (`mimic_octopus`) | Hook · Bloodless | Light | Skinless · Headless · No Skel *(No organs)* | `cut_1`: Tentacles (1–2) · `cut_2`: Tentacles (1–2) · `cut_3`: Ink Sac (1) | `minecraft:ink_sac` |
| **Catfish** (`catfish`) | Hook · Bloodless | Light | Skinless · Headless · **Skel** *(No organs)* | `cut_1`: Raw Catfish (1–2) · `cut_2`: Fish Bones (1) · `cut_3`: Fish Oil (1, 15%), Meat Scraps (1) | `alexsmobs:raw_catfish` |
| **Blobfish** (`blobfish`) | Hook · Bloodless | Light | Skinless · Headless · **Skel** *(No organs)* | `cut_1`: Blobfish (1) · `cut_2`: Fish Bones (1) · `cut_3`: Fish Oil (1, 15%), Meat Scraps (1) | `alexsmobs:blobfish` |
| **Cosmic Cod** (`cosmic_cod`) | Hook · Bloodless | Light | Skinless · Headless · **Skel** *(No organs)* | `cut_1`: Cosmic Cod (1) · `cut_2`: Fish Bones (1) · `cut_3`: Fish Oil (1, 15%), Meat Scraps (1) | `alexsmobs:cosmic_cod` |
| **Flying Fish** (`flying_fish`) | Hook · Bloodless | Light | Skinless · Headless · **Skel** *(No organs)* | `cut_1`: Flying Fish (1) · `cut_2`: Fish Bones (1) · `cut_3`: Fish Oil (1, 15%), Meat Scraps (1) | `alexsmobs:flying_fish` |
| **Devil's Hole Pupfish** (`devils_hole_pupfish`) | Hook · Bloodless | Light | Skinless · Headless · **Skel** *(No organs)* | `cut_1`: Tropical Fish (1) · `cut_2`: Fish Bones (1) · `cut_3`: Fish Oil (1, 15%), Meat Scraps (1) | — |
| **Mudskipper** (`mudskipper`) | Hook · Bloodless | Light | Skinless · Headless · **Skel** *(No organs)* | `cut_1`: Tropical Fish (1) · `cut_2`: Fish Bones (1) · `cut_3`: Fish Oil (1, 15%), Meat Scraps (1) | `minecraft:tropical_fish` |
| **Lobster** (`lobster`) | Hook · Bloodless | Light | Skinless · Headless · No Skel *(No organs)* | `cut_1`: Lobster Tail (1) · `cut_2`: Meat Scraps (1) · `cut_3`: Meat Scraps (1) | `alexsmobs:lobster_tail` |
| **Mantis Shrimp** (`mantis_shrimp`) | Hook · Bloodless | Light | Skinless · Headless · No Skel *(No organs)* | `cut_1`: Raw Mantis Shrimp Tail (1–2) · `cut_2`: Meat Scraps (1) · `cut_3`: Meat Scraps (1) | — |
| **Triops** (`triops`) | Hook · Bloodless | Light | Skinless · Headless · No Skel *(No organs)* | `cut_1`: Meat Scraps (1) · `cut_2`: Fish Bones (1) · `cut_3`: Meat Scraps (1) | — |
| **Stradpole** (`stradpole`) | Hook · Bloodless | Light | Skinless · Headless · No Skel *(No organs)* | `cut_1`: Meat Scraps (1) · `cut_2`: Straddlite (1, 50%) · `cut_3`: Meat Scraps (1) | — |

### Insects and Other Invertebrates (9)

None of these have skeletons or skins, and none drop Butchery organs except Crimson Mosquito (which has blood and rolls organs on cuts 1–3).

| Creature (`entity`) | Place / Blood | Weight | Head / Mount | Stage Drops (`head` / `cut_1` / `cut_2` / `cut_3`) | Replaces on Death |
|---|---|---|---|---|---|
| **Banana Slug** (`banana_slug`) | Hook · Bloodless | Light | Headless | `cut_1`: Banana Slug Slime (1–2) · `cut_2`: Slime Chunks (1) · `cut_3`: Meat Scraps (1) | `alexsmobs:banana_slug_slime` |
| **Leafcutter Ant** (`leafcutter_ant`) | Hook · Bloodless | Light | Small | `head`: Leafcutter Ant Head · `cut_1`: Meat Scraps (1) · `cut_2`: Meat Scraps (1) · `cut_3`: Meat Scraps (1) | — |
| **Cockroach** (`cockroach`) | Hook · Bloodless | Light | Small | `head`: Cockroach Head · `cut_1`: Cockroach Wing (1–2) · `cut_2`: Meat Scraps (1) · `cut_3`: Meat Scraps (1) | `alexsmobs:cockroach_wing` |
| **Fly** (`fly`) | Hook · Bloodless | Light | Headless | `cut_1`: Maggot (1–2) · `cut_2`: Meat Scraps (1) · `cut_3`: Meat Scraps (1) | `alexsmobs:maggot` |
| **Crimson Mosquito** (`crimson_mosquito`) | Hook · `250 mB` | Light | Small | `head`: Crimson Mosquito Head · `cut_1`: Mosquito Proboscis (1) · `cut_2`: Blood Sac (1, 50%) · `cut_3`: Meat Scraps (1–2) | `alexsmobs:mosquito_proboscis`, `blood_sac` |
| **Tarantula Hawk** (`tarantula_hawk`) | Hook · Bloodless | Light | Regular | `head`: Tarantula Hawk Head · `cut_1`: Tarantula Hawk Wing (1) · `cut_2`: Meat Scraps (1–2) · `cut_3`: Meat Scraps (1–2) | `alexsmobs:tarantula_hawk_wing` |
| **Cave Centipede** (`centipede_head`)* | Hook · Bloodless | Light | Regular | `head`: Cave Centipede Head · `cut_1`: Centipede Leg (2–4) · `cut_2`: Centipede Leg (2–4) · `cut_3`: Meat Scraps (2–3) | `alexsmobs:centipede_leg` |
| **Warped Mosco** (`warped_mosco`) | **Floor** · `2000 mB` | Heavy | Large | `head`: Warped Mosco Head · `cut_1`: Warped Muscle (1–2) · `cut_2`: Warped Muscle (1–2), Hemolymph Sac (1) · `cut_3`: Hemolymph Sac (1), Meat Scraps (2–4) | `alexsmobs:warped_muscle`, `hemolymph_sac` |
| **Mungus** (`mungus`) | Hook · Bloodless | Light | Headless | `cut_1`: Red Mushroom (1–2), Brown Mushroom (1–2) · `cut_2`: Mungal Spores (1) · `cut_3`: Mushroom Stem (1–2) | `alexsmobs:mungal_spores` |

*\*Note: Cave Centipede's entity ID is `alexsmobs:centipede_head`, while its block/item IDs use `centipede_*` (`alexsbutchery:centipede_carcass`).*

### Bone, Sculk, Void & Other Exotics (7)

| Creature (`entity`) | Place / Blood | Weight | Mount / Skel / Organs | Stage Drops (`head` / `cut_1` / `cut_2` / `cut_3`) | Replaces on Death |
|---|---|---|---|---|---|
| **Bone Serpent** (`bone_serpent`) | Hook · Bloodless | Light | Regular · No Skel · No organs | `head`: Bone Serpent Head · `cut_1`: Bone Serpent Tooth (1–2) · `cut_2`: Bone (2–4) · `cut_3`: Bone (2–4) | `alexsmobs:bone_serpent_tooth`, `minecraft:bone` |
| **Skelewag** (`skelewag`) | Hook · Bloodless | Light | Regular · No Skel · No organs | `head`: Skelewag Head · `cut_1`: Bone (1–2) · `cut_2`: Bone (1–2) · `cut_3`: Bone (1–2) | `minecraft:bone` |
| **Skreecher** (`skreecher`) | Hook · Bloodless | Light | Regular · No Skel · No organs | `head`: Skreecher Head · `cut_1`: Skreecher Soul (1) · `cut_2`: Sculk Bone (1–2) · `cut_3`: Sculk Bone (1) | `alexsmobs:skreecher_soul` |
| **Farseer** (`farseer`) | Hook · `1000 mB` | Light | Regular · **Skel** · Organs | `head`: Farseer Head · `cut_1`: Flesh (1–2), Animal Fat (1), Farseer Arm (1) · `cut_2`: Flesh (2–3) · `cut_3`: Flesh (1–2), Bone (2–3) | `alexsmobs:farseer_arm` |
| **Murmur** (`murmur`) | Hook · `1000 mB` | Light | Headless · No Skel · Organs | `cut_1`: Flesh (1–2), Animal Fat (1) · `cut_2`: Flesh (2–3) · `cut_3`: Flesh (1–2), Bone (2–3) | — |
| **Mimicube** (`mimicube`) | Hook · Bloodless | Light | Headless · No Skel · No organs | `cut_1`: Slime Chunks (1–2) · `cut_2`: Slime Chunks (1–2) · `cut_3`: Mimicream (1) | `alexsmobs:mimicream` |
| **Void Worm** (`void_worm`) | **Floor** · `2000 mB` | Heavy | Large · No Skel · Organs *(Needs Netherite Cleaver)* | `head`: Void Worm Head, Void Worm Mandible (2), Void Worm Eye (1) · `cut_1`: Void Worm Flesh (3–4) · `cut_2`: Void Worm Flesh (3–4) · `cut_3`: Void Worm Flesh (2–4), Bone (4–6) | `alexsmobs:void_worm_eye`, `void_worm_mandible` |

---

## Items Added by Alex's Butchery

### Meat Families (23 families → 46 items)

Every raw meat cooks into its cooked counterpart via **Smelting** (200 ticks), **Smoking** (100 ticks), or **Campfire Cooking** (600 ticks), granting `0.35` XP. Raw meats join `#butchery:raw_meat`, `#butchery:meat`, and `#forge:raw_meat` (plus `#minecraft:meat`, `#c:raw_meat`, and `#c:foods/raw_meat` on NeoForge 1.21.1); cooked meats join `#butchery:meat` and `#forge:cooked_meat` (plus `#minecraft:meat`, `#c:cooked_meat`, and `#c:foods/cooked_meat` on NeoForge 1.21.1).

| Meat Family | Raw ID (`alexsbutchery:...`) | Raw Food / Sat | Cooked ID (`alexsbutchery:...`) | Cooked Food / Sat |
|---|---|---|---|---|
| **Venison** | `raw_venison` | 3 / 0.3 | `cooked_venison` | 8 / 0.8 |
| **Game Bird** | `raw_game_bird` | 2 / 0.3 | `cooked_game_bird` | 6 / 0.6 |
| **Big Cat Meat** | `raw_big_cat_meat` | 3 / 0.3 | `cooked_big_cat_meat` | 7 / 0.7 |
| **Bear Meat** | `raw_bear_meat` | 3 / 0.3 | `cooked_bear_meat` | 8 / 0.8 |
| **Primate Meat** | `raw_primate_meat` | 3 / 0.3 | `cooked_primate_meat` | 7 / 0.7 |
| **Reptile Meat** | `raw_reptile_meat` | 2 / 0.3 | `cooked_reptile_meat` | 6 / 0.6 |
| **Bushmeat** | `raw_bushmeat` | 2 / 0.3 | `cooked_bushmeat` | 5 / 0.6 |
| **Whale Meat** | `raw_whale_meat` | 4 / 0.4 | `cooked_whale_meat` | 10 / 0.9 |
| **Seal Meat** | `raw_seal_meat` | 3 / 0.3 | `cooked_seal_meat` | 8 / 0.8 |
| **Shark Meat** | `raw_shark_meat` | 3 / 0.3 | `cooked_shark_meat` | 7 / 0.7 |
| **Elephant Meat** | `raw_elephant_meat` | 4 / 0.4 | `cooked_elephant_meat` | 10 / 0.9 |
| **Rhinoceros Meat** | `raw_rhino_meat` | 4 / 0.4 | `cooked_rhino_meat` | 9 / 0.8 |
| **Cosmaw Meat** | `raw_cosmaw_meat` | 3 / 0.3 | `cooked_cosmaw_meat` | 7 / 0.7 |
| **Endergrade Meat** | `raw_endergrade_meat` | 3 / 0.3 | `cooked_endergrade_meat` | 7 / 0.7 |
| **Laviathan Meat** | `raw_laviathan_meat` | 4 / 0.4 | `cooked_laviathan_meat` | 9 / 0.9 |
| **Straddler Meat** | `raw_straddler_meat` | 3 / 0.3 | `cooked_straddler_meat` | 7 / 0.7 |
| **Froststalker Meat** | `raw_froststalker_meat` | 3 / 0.3 | `cooked_froststalker_meat` | 7 / 0.7 |
| **Tusklin Meat** | `raw_tusklin_meat` | 3 / 0.3 | `cooked_tusklin_meat` | 8 / 0.8 |
| **Emu Meat** | `raw_emu_meat` | 3 / 0.3 | `cooked_emu_meat` | 7 / 0.7 |
| **Warped Toad Leg** | `raw_warped_toad_leg` | 2 / 0.3 | `cooked_warped_toad_leg` | 5 / 0.6 |
| **Bunfungus Meat** | `raw_bunfungus_meat` | 3 / 0.3 | `cooked_bunfungus_meat` | 7 / 0.7 |
| **Mantis Shrimp Tail** | `raw_mantis_shrimp_tail` | 2 / 0.3 | `cooked_mantis_shrimp_tail` | 6 / 0.6 |
| **Void Worm Flesh** | `void_worm_flesh` | 3 / 0.3 | `cooked_void_worm_flesh` | 10 / 1.0 |

### Skins, Pelts & Hides (32 items)

All 32 items join `#butchery:skins`, cure on the Skin Rack into `minecraft:leather`, and work as raw hides in Immersive Tanning (`small`, `medium`, or `large` as grouped below):

- **Small (6)**: `rattlesnake_skin`, `caiman_hide`, `raccoon_pelt`, `skunk_pelt`, `tasmanian_devil_pelt`, `platypus_pelt`
- **Medium (17)**: `grizzly_pelt`, `gazelle_hide`, `gorilla_hide`, `tiger_pelt`, `snow_leopard_pelt`, `maned_wolf_pelt`, `anteater_hide`, `gelada_pelt`, `dropbear_pelt`, `froststalker_hide`, `tusklin_hide`, `endergrade_hide`, `anaconda_skin`, `komodo_hide`, `crocodile_hide`, `seal_skin`, `shark_skin`
- **Large (9)**: `elephant_hide`, `rhino_hide`, `bison_hide`, `moose_hide`, `cosmaw_hide`, `laviathan_hide`, `orca_hide`, `whale_hide`, `sea_bear_hide`

### Special Drops (5 items)

- `alexsbutchery:elephant_tusk` — **Elephant Tusk** (drops from `Tusked` elephants at `head`)
- `alexsbutchery:rhino_horn` — **Rhinoceros Horn** (drops from Rhinoceros at `head`)
- `alexsbutchery:tusklin_tusk` — **Tusklin Tusk** (drops from Tusklin at `head`)
- `alexsbutchery:snapping_turtle_shell` — **Snapping Turtle Shell** (drops from Alligator Snapping Turtle at `cut_1`)
- `alexsbutchery:terrapin_shell` — **Terrapin Shell** (drops from Terrapin at `cut_1`)
