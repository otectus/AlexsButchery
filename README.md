# Alex's Butchery (NeoForge 1.21.1)

[Download 0.2.3](https://github.com/otectus/AlexsButchery/releases) · [Changelog](CHANGELOG.md) · [Forge 1.20.1 Edition](https://github.com/otectus/AlexsButchery/tree/main)

Standalone **NeoForge 1.21.1** edition (`0.2.3`, Java 21) of the Butchery add-on for Alex's Mobs, covering **82 of its 90 creatures**: every one with something organic to butcher (Spectre, Sunbird, Guster, Rocky Roller, Underminer, Enderiophage, Comb Jelly and the plant-like Flutter are excluded). Cleaver kills drop a carcass, hang it on Butchery's hook, bleed it into a blood grate, take the head, skin or pluck it, cut it up for meat and Butchery's organs, mount the head at the taxidermy table and cure the skin on the skin rack. Carcasses render with Alex's Mobs' models and saved appearance, including terrapin colors and patterns, skinned tissue materials, and fitted skeletal geometry.

## Supported Dependency Stack (NeoForge 1.21.1)

| Dependency | Requirement | Tested Version | Notes |
|---|---|---|---|
| **Minecraft** | Required (`[1.21.1,1.22)`) | `1.21.1` | Java 21 runtime |
| **NeoForge** | Required (`[21.1.176,21.2)`) | `21.1.268` & `21.1.250` | Client, GameTest, and standalone dedicated server verified |
| **Butchery** | Required (`[5.3.1,)`) | `5.3.1` (NeoForge 1.21.1) | Proprietary (*All Rights Reserved*); placed in `libs/` for local builds and never bundled |
| **Alex's Mobs (Unofficial Port)** | Required (`[1.22.17,)`) | `1.21.1-1.22.17` (Raguto) | Modrinth `EmNhnNnt` (`KSgki4uc`). Do **not** install two `alexsmobs` ports at once |
| **Citadel (Unofficial Port)** | Required (`[2.7.5,)`) | `1.21.1-2.7.5` (Raguto) | Modrinth `XjY0RcQj` (`e5w5IEqp`) |
| **Carry On** | Optional | `2.2.6.13` & `2.2.7`–`2.2.8` | Pre-mixin `CarryOnGate` verifies target bytecode (`2.2.6-baked-model` and `2.2.8-render-block`); unknown builds fall back safely to native rendering |
| **JEI** | Optional (`[19,)`) | `19.44.0.403` | Live server-synced Butchering category |
| **Jade** | Optional (`[15,)`) | `15.0.5+neoforge` | Hints for Alex's Butchery blocks and Butchery `5.3.1`'s native carcasses, corpses, and skin rack |
| **Patchouli** | Optional | `1.21.1-93-NEOFORGE` | Adds the "Alex's Mobs" category to Butchery's guide book |
| **Farmer's Delight** | Optional | `1.21.1-1.3.4` | Conditional cutting-board recipes and Butchery `5.3.1` `FD_CARCASS_DROP` knife gating |
| **Immersive Tanning** | Optional | `1.4.2` | Conditional small/medium/large hide-mounting recipes |

## Features & 1.21.1 Behavior

- **Variant-Preserving Trophies, Heads & Rugs:** Harvested heads, taxidermy wall mounts, rugs, and broken carcasses store their owned payload in `minecraft:block_entity_data` (`DataComponents.BLOCK_ENTITY_DATA`). White tigers craft white-pelt rugs; tuskless elephants yield no tusks; shed moose yield no antlers.
- **Solid Skull Wall-Mount Alignment (Geometry Revision 6):** Trophy contact is measured from rendered solid skull/neck anatomy (or explicit `head_attachment` cranium parts such as `"head_attachment": ["headtop"]` on `bone_serpent`) against the wooden plaque backing at `15/16` across all four horizontal facings. Small trophies use a scaled wall plaque rather than Butchery's tilted tabletop stand.
- **Single-Payment Portable Progress:** Picking up, breaking, or Carry On moving a carcass mid-bleed or mid-acid preserves `Bleeding`, `BleedTicks`, `Fills`, and `AcidTicks` without double-paying blood or loot. Acid and bleeding are mutually exclusive.
- **Weapon & Enchantment Eligibility:** Follows Butchery `5.3.1`'s own config (`config/Butchery.toml`): when "Only Cleavers Drop Carcasses" is enabled, kills require a cleaver, `butchery:butcherstouch`, or Butchery `5.3.1`'s ranged `butchery:hunter` enchantment (with `#farmersdelight:tools/knives` and `#c:tools/knife` controlled by "Farmers Delight Knives Drop Carcasses").
- **Carry On Safe Gating:** `CarryOnGate` inspects Carry On's version and raw bytecode before Mixin application on the physical client (`2.2.6-baked-model` for `2.2.6.13` / mod descriptor `2.2.6`, and `2.2.8-render-block` for `2.2.7`–`2.2.8`). Unrecognized future Carry On versions leave the optional visual mixins unapplied, log one warning, and retain Carry On's native block carrying. Set `carryOnPresentation = false` in `config/alexsbutchery-client.toml` to disable custom carried visuals manually. `/alexsbutchery compat status` reports side-aware Carry On gate status.
- **Server Configuration:** On NeoForge `1.21.1`, global server defaults live in `config/alexsbutchery-server.toml`, with per-world overrides in `saves/<world>/serverconfig/alexsbutchery-server.toml`. Changes to `[carcasses]` (`deathSpawnMode`, `deathSpawnOverrides`, `groundBleedingMobs`) and `[compat]` take effect on world/server restart.

## Building & Verification

Download **Butchery `5.3.1` for NeoForge `1.21.1`** from CurseForge into gitignored `libs/butchery-5.3.1-neoforge-1.21.1.jar` before compiling. Use the workspace wrapper `/home/otectus/Projects/.mcmod-tools/gradlew-quiet.sh`:

```bash
# Compile main, GameTest, and SmokeTest sources
/home/otectus/Projects/.mcmod-tools/gradlew-quiet.sh "/home/otectus/Projects/Mods/AlexsButchery/neoforge-1.21.1" compileJava compileGameTestJava compileSmokeTestJava

# Regenerate singular 1.21.1 datapack & asset resources
/home/otectus/Projects/.mcmod-tools/gradlew-quiet.sh "/home/otectus/Projects/Mods/AlexsButchery/neoforge-1.21.1" runData

# Export posed 1.21.1 anatomy bounds (writes run/smoketest/carcass_bounds.json -> copy to src/main/resources/data/alexsbutchery/carcass_bounds.json)
/home/otectus/Projects/.mcmod-tools/gradlew-quiet.sh "/home/otectus/Projects/Mods/AlexsButchery/neoforge-1.21.1" runClient -PsmokeTest -PexportBounds

# Run headless GameTest profiles
/home/otectus/Projects/.mcmod-tools/gradlew-quiet.sh "/home/otectus/Projects/Mods/AlexsButchery/neoforge-1.21.1" runGameTestServer
/home/otectus/Projects/.mcmod-tools/gradlew-quiet.sh "/home/otectus/Projects/Mods/AlexsButchery/neoforge-1.21.1" runGameTestServer -PwithCarryOn
/home/otectus/Projects/.mcmod-tools/gradlew-quiet.sh "/home/otectus/Projects/Mods/AlexsButchery/neoforge-1.21.1" runGameTestServer -PwithCarryOn=2.2.6.13
/home/otectus/Projects/.mcmod-tools/gradlew-quiet.sh "/home/otectus/Projects/Mods/AlexsButchery/neoforge-1.21.1" runGameTestServer -PwithFarmersDelight
/home/otectus/Projects/.mcmod-tools/gradlew-quiet.sh "/home/otectus/Projects/Mods/AlexsButchery/neoforge-1.21.1" runGameTestServer -PwithImmersiveTanning
/home/otectus/Projects/.mcmod-tools/gradlew-quiet.sh "/home/otectus/Projects/Mods/AlexsButchery/neoforge-1.21.1" runGameTestServer -PwithoutJei -PwithoutJade -PwithoutPatchouli

# Run client visual & geometry smoke checks
/home/otectus/Projects/.mcmod-tools/gradlew-quiet.sh "/home/otectus/Projects/Mods/AlexsButchery/neoforge-1.21.1" runClient -PsmokeTest -PwithCarryOn -PcarryReview
/home/otectus/Projects/.mcmod-tools/gradlew-quiet.sh "/home/otectus/Projects/Mods/AlexsButchery/neoforge-1.21.1" runClient -PsmokeTest -PgeometryReview
/home/otectus/Projects/.mcmod-tools/gradlew-quiet.sh "/home/otectus/Projects/Mods/AlexsButchery/neoforge-1.21.1" runClient -PsmokeTest -PgeometryReload
/home/otectus/Projects/.mcmod-tools/gradlew-quiet.sh "/home/otectus/Projects/Mods/AlexsButchery/neoforge-1.21.1" runClient -PsmokeTest -PitemReview
/home/otectus/Projects/.mcmod-tools/gradlew-quiet.sh "/home/otectus/Projects/Mods/AlexsButchery/neoforge-1.21.1" runClient -PsmokeTest -PcompatWorlds

# Package verified 0.2.3 release jar and smoke-test agent jar
/home/otectus/Projects/.mcmod-tools/gradlew-quiet.sh "/home/otectus/Projects/Mods/AlexsButchery/neoforge-1.21.1" build smokeTestJar
```
