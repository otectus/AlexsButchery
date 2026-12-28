# Commands

Alex's Butchery registers diagnostic commands under `/alexsbutchery compat`. All subcommands require **operator permission level 2** (or cheats enabled in single player) and are **strictly read-only**—they never roll loot, spawn items, or modify world data.

![Alex's Butchery compatibility status command output listing registered creature hooks and carcass definitions](/screenshots/docs/alexs-butchery/alexs-compat-status-chat.webp "In-game /alexsbutchery compat status diagnostic output.")

## Subcommands

| Command | Permission | What it reports |
|---|---|---|
| `/alexsbutchery compat status` | Level 2 (OP) | Installed cooking-addon versions and active profile counts, Carry On installation/adapter status (side-aware: integrated clients report active adapter—e.g. `2.1.2.7-baked-model` / `2.1.5-render-block` on Forge 1.20.1 or `2.2.6-baked-model` / `2.2.8-render-block` on NeoForge 1.21.1—and `carryOnPresentation`, while dedicated servers defer visual adapter inspection to clients), active `[compat]` and `replaceMobDrops` settings, loaded datapack profile/selection/disable file counts, dual-addon recipe conflict outcomes, total errors/warnings, and the synced client `CompatView` digest |
| `/alexsbutchery compat validate` | Level 2 (OP) | Lists every `WARNING` and `ERROR` diagnostic from the current profile load (or confirms zero errors/warnings when all active items exist and every rule is unambiguous) |
| `/alexsbutchery compat explain <creature>` | Level 2 (OP) | Detailed breakdown for one creature: installed providers, server settings, whether the mob is disabled or deferred to `butchery_alexs_mobs`, provider resolution chain per product group and stage (with native fallback and rejected profiles/reasons), which death drops are removed vs. kept, and recipe conflicts |

### Arguments & Notes

- **`<creature>`**: An Alex's Mobs entity registry ID (autocomplete suggests all 82 butcherable entity IDs, such as `alexsmobs:bison`, `alexsmobs:crocodile`, or `alexsmobs:centipede_head`). Entering an unprefixed path such as `bison` (which Minecraft parses as `minecraft:bison`) automatically resolves to the matching Alex's Butchery mob ID.
- **Line limit**: Chat output is capped at **40 lines** per command invocation (`... N more lines; the server log lists every diagnostic.`). Check `logs/latest.log` on the server if a diagnostic list is truncated.
- **When rules look stale**: Remember that `[compat]` config options in `alexsbutchery-server.toml` (`<world>/serverconfig/` on Forge 1.20.1; `config/` or `<world>/serverconfig/` on NeoForge 1.21.1) take effect on server/world restart, whereas datapack profile files in `data/*/alexsbutchery/compat_profiles/` update live on `/reload`.
