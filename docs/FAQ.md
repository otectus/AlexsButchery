# FAQ & Troubleshooting

## Installation & Platform Compatibility

**Minecraft fails to launch on NeoForge 1.21.1 with a duplicate `alexsmobs` mod ID error (or carcass hitboxes look misaligned).**
Multiple unofficial `1.21.1` ports of Alex's Mobs share the `alexsmobs` mod ID (for example Raguto's port vs. *Alex's Mobs Neo*). Never install two `alexsmobs` JARs at the same time. Alex's Butchery `0.2.3` on NeoForge `1.21.1` is built and geometry-verified (`1,314` posed anatomy entries) against **Raguto's Alex's Mobs Unofficial Port `1.21.1-1.22.17`** and **Citadel Unofficial Port `1.21.1-2.7.5`**.

**My game crashed with Carry On installed (or Carry On shows a flat block instead of the custom carcass grip).**
- **Update to Alex's Butchery `0.2.3`**, which fixes the Carry On `2.1.5` / `2.1.6` render crash on Forge `1.20.1` and supports Carry On `2.1.2.7`, `2.1.5`, and `2.1.6` on Forge `1.20.1` as well as Carry On `2.2.6.13` and `2.2.7`–`2.2.8` on NeoForge `1.21.1`.
- If a newer, unverified Carry On release changes internal render bytecode, `CarryOnGate` automatically disables the custom visual adapter before Mixin transformation, logs one diagnostic warning, and falls back to Carry On's native block renderer rather than crashing. Run `/alexsbutchery compat status` on the client to inspect the detected Carry On version and adapter state.

---

## Hunting & Carcass Drops

**Why didn't a creature drop a carcass when I killed it?**
Check these common causes in order:
1. **It was a baby**: Baby mobs never drop carcasses.
2. **It is one of the 8 excluded creatures**: Comb Jelly, Enderiophage, Flutter, Guster, Rocky Roller, Spectre, Sunbird, and Underminer have no carcass.
3. **Wrong kill weapon**: By default, Butchery's *Only Cleavers Drop Carcasses* requires a cleaver (`#butchery:cleaver`, `#forge:cleaver`, `#c:cleaver`), *Butcher's Touch* (`butchery:butcherstouch`), or—on NeoForge `1.21.1` (Butchery `5.3.1+`)—ranged *Hunter* (`butchery:hunter`). On **Butchery 5.3+**, Farmer's Delight knives (`#farmersdelight:tools/knives`, plus `#c:tools/knife` on NeoForge `1.21.1`) only count if *Farmers Delight Knives Drop Carcasses* is set to `true` in `config/Butchery.toml` (defaults to `false`).
4. **Void Worm**: Always requires a `#butchery:boss_tool` weapon (such as a **Netherite Cleaver**) for the killing blow.
5. **Config or official addon**: Check `mobs.disabledMobs`, `mobs.butcherTamedMobs` (if tamed), and `compat.deferToOfficialAddon` (if `butchery_alexs_mobs` is installed).
6. **Blocked floor placement**: If a floor-placed giant died over the void, inside spawn protection, or inside a claim-protected area, block placement was cancelled and the creature dropped its normal loot instead.

**Why did my kill drop no meat/fur/feathers alongside the carcass?**
With `replaceMobDrops = true` (default), Alex's Butchery removes the normal drops that the carcass yields later (including active cooking-addon meats and cooked drops from fire kills). Specialty drops (crocodile claws/tails, bunfungus ears/hats, mantis shrimp tools, effect-holding seagulls, eggs) and items with custom NBT data (1.20.1) or non-default item components (1.21.1) stay. Set `replaceMobDrops = false` if you want both.

---

## Hanging, Bleeding & Tools

**"This carcass cannot be hung; butcher it where it lies."**
The 8 giant species (`Elephant`, `Laviathan`, `Sea Bear`, `Orca`, `Cachalot Whale`, `Giant Squid`, `Warped Mosco`, `Void Worm`) are too heavy for hooks and must be processed on the floor.

**Clicking a fresh carcass on the ground with a cleaver does nothing.**
Hookable carcasses normally require hanging from a Butchery **Hook** or **Rope** first before they can bleed (Jade and the floor hint remind you to hang it). Server owners can optionally allow specific species to bleed on the ground via `carcasses.groundBleedingMobs`.

**My carcass stopped bleeding after I moved it with Carry On.**
If you pick up a hook-required carcass mid-bleed and set it down on the floor without a hook or rope above it, bleeding pauses safely without resetting or losing progress. Hang it back under a hook or rope to resume from where it stopped.

**Why do my cleaver and skinning knife do nothing on a carcass?**
If you poured sulfuric acid on it, acid has an exclusive lock for 11 seconds (220 ticks) while dissolving it into a skeleton (`"The acid is still dissolving this carcass."`). No tool or second acid bottle can act until the skeleton appears.

**The Skin Rack won't take my wet sponge (or my skin).**
- You must apply **Salt** (`butchery:salt`, `#forge:salt`, or `#c:salt`) *before* using a **Wet Sponge** (`butchery:sponge` soaked in a cauldron with `spongeWetness >= 1.0`).
- Only Butchery's **empty** Skin Rack (`blockstate == 0`) accepts a new skin.
- To take back an uncured skin before wetting, **Sneak + right-click with an empty hand**.

---

## Heads, Trophies & Rugs

**My white tiger / antlered moose / tusked elephant head mounted with the default look.**
Check two things:
1. Heads harvested prior to version `0.2.1` on Forge 1.20.1 (or spawned via `/give` without `MobData`) did not save `MobData` and always use the default look.
2. In **Alex's Butchery**, **TaxidermyResultMixin** copies `MobData` from slot 1 of Butchery's Taxidermy Table. Check `logs/latest.log` for any error mentioning the taxidermy bridge if a newer Butchery update altered that procedure.

**Why won't my Head Mount place on the floor or in midair?**
Head mounts are wall trophies and require a sturdy block face (`isFaceSturdy`) directly behind the plaque.

**My elephant gave no tusks / moose gave no antlers.**
Elephants that had already lost or lacked tusks (`Tusked = false`) and moose that had shed their antlers (`Antlered = false`) at death do not yield tusks or antlers when butchered.

---

## Cooking Addons & JEI

**Why do I see nothing in JEI's Butchering tab before joining a world?**
JEI's **Butchering** tab displays yields built from the connected server's active compatibility rules and datapacks (`CompatView`). Open a single-player world or connect to a server so the view arrives.

**I edited `[compat]` or `[carcasses]` in `alexsbutchery-server.toml`, why didn't `/reload` apply it?**
Forge and NeoForge reload config files live, but `[carcasses]` and `[compat]` policy snapshots are frozen at world/server start to keep loot tables, recipes, and JEI synchronized. **Restart the world or dedicated server** for those changes to take effect. (Also note that on NeoForge 1.21.1, a per-world `<world>/serverconfig/alexsbutchery-server.toml` overrides the global `config/alexsbutchery-server.toml`.)

**Why won't my old Bear/Whale/Seal/Tusklin/Froststalker meat or turtle shells stack with cooking-addon items?**
Existing `alexsbutchery:*` items crafted or looted before installing a cooking addon remain valid items. Craft them 1:1 in any crafting grid to convert plain stacks (without custom NBT or custom item components) into the addon's items. Note that shared meats (`raw_reptile_meat`, `raw_game_bird`, Butchery steaks, `raw_mantis_shrimp_tail`) cannot convert because a loose stack does not remember which species it came from.

---

## Visuals, Carrying & Resource Packs

**Dropped giant carcass items (like whales or elephants) are huge on the ground.**
Set `groundItemMaxSpan` in `config/alexsbutchery-client.toml` (for example `1.5` or `2.0` blocks) to visually cap dropped carcass items. `0.0` keeps full placed anatomical size.

**I want Carry On's default block rendering instead of the body-grip carcass renderer.**
Set `carryOnPresentation = false` in `config/alexsbutchery-client.toml`.

**I edited a pose profile in a resource pack and now the hitbox doesn't match the model.**
Hitboxes and selection outlines use `data/alexsbutchery/carcass_bounds.json` on both client and server so multiplayer interactions stay synchronized. Resource pack pose overrides are visual-only.

---

## Reporting a Bug

Before opening an issue, gather:
1. Exact versions of **Minecraft**, **Forge** or **NeoForge**, **Butchery**, **Alex's Mobs** (on 1.21.1, specify which unofficial port and version, e.g. Raguto `1.22.17`), **Citadel**, and **Alex's Butchery** (plus optional mods such as Farmer's Delight, cooking addons, Immersive Tanning, Carry On, JEI, Jade).
2. Output of `/alexsbutchery compat status` and `/alexsbutchery compat validate` (and `/alexsbutchery compat explain <creature>` if the issue involves yields or drops).
3. Your `logs/latest.log` (and `alexsbutchery-server.toml` / datapack details if relevant).
