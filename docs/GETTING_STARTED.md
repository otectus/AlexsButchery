# Getting Started

**Alex's Butchery** is a Forge 1.20.1 compatibility and content add-on that integrates **Alex's Mobs** with **Butchery**. It adds carcasses, draining, skinning/plucking, multi-stage butchering, skeletons, severed heads, wall-mounted trophies, pelt rugs, wild meats, hides, and cooking-addon integration for **82 of Alex's Mobs' 90 creatures**—using Butchery's own tools, stations, and creative tabs.

## Requirements

| Mod / Dependency | Version | Side | Required? | Notes |
|---|---|---|---|---|
| Minecraft | `1.20.1` | Both | Required | Supports `[1.20.1,1.20.2)` |
| Minecraft Forge | `47.4.23+` | Both | Required | Built with Java 17 |
| **Butchery** (`butchery`) | `5.2+` | Both | Required | Tested on `5.2`, `5.3`, and `5.3.1` |
| **Alex's Mobs** (`alexsmobs`) | `1.22.9+` | Both | Required | Provides the creatures and living models |
| **Citadel** (`citadel`) | `2.6.3+` | Both | Required | Required by Alex's Mobs |
| **Alex's Butchery** (`alexsbutchery`) | `0.2.3` | Both | Required | Adds all blocks, items, recipes, and logic |
| **JEI** (`jei`) | `15.0+` | Both / Client UI | Optional | Adds the `Butchering` tab synced from the server |
| **Jade** (`jade`) | `11.0+` | Both | Optional | Shows next tool, steps, progress, active addon, and Butchery's native blocks |
| **Patchouli** (`patchouli`) | `1.20.1` | Client / Both | Optional | Adds the *Alex's Mobs* category to Butchery's *Butcher's Guide* |
| **Farmer's Delight** (`farmersdelight`) | `1.20.1` | Both | Optional | Cutting board recipes for meats; optional knife carcass drops |
| **Alex's Mobs Delight** (`alexsmobsdelight`) | `1.1.0` | Both | Optional | Carcasses yield this addon's meats/shells/tails/fish directly |
| **Alex's Delight** (`alexsdelight`) | `1.5` | Both | Optional | Carcasses yield its bison and bunfungus meats; `1.6` (NeoForge 1.21.1) is unsupported |
| **Immersive Tanning** (`immersive_tanning`) | `1.1.1+` | Both | Optional | Lets you mount all 32 skins, pelts, and hides on its drying racks |
| **Carry On** (`carryon`) | `2.1.2.7`, `2.1.5`, `2.1.6` | Both (client adapter) | Optional | Built-in client grip & stage/variant rendering when carrying carcass blocks (safe native fallback on unverified builds) |
| **Butchery: Alex's Mobs Addon** (`butchery_alexs_mobs`) | `1.0.1-BETA` | Both | Optional | Official addon; Alex's Butchery automatically defers its 6 creatures |

In multiplayer, install Alex's Butchery and all required dependencies on both the client and the dedicated server. Optional mods that register items, recipes, or server data (such as Farmer's Delight, cooking addons, Immersive Tanning, or Jade server providers) must match on both sides.

## Controls and On-Screen Guidance

Alex's Butchery registers **no custom keybinds**. Everything uses standard Minecraft controls alongside Butchery's tools:

- **Right-click a hook or rope** with a hookable carcass or skeleton in your main hand to hang it below the support.
- **Right-click a carcass** with a **cleaver** to start bleeding (when supported) or perform head removal and meat cuts, with a **skinning knife** to skin or pluck, or with a **Bottle of Sulfuric Acid** to dissolve a whole carcass into a skeleton.
- **Right-click Butchery's empty skin rack** with an Alex's Butchery skin/pelt/hide to hang it; **right-click** with **salt**, then a **wet sponge**; **Sneak + right-click with an empty hand** before curing starts to retrieve the raw skin; **right-click** once cured to collect leather.
- **Carry On** (when installed): Uses Carry On's own pickup/place keybind to carry placed carcasses (preserving cut stage, appearance, and paused bleeding/acid timers).
- **On-screen hints**:
  - **Floor Hint Overlay**: Shows the next tool/action under your crosshair for floor carcasses and unsupported hanging carcasses (controlled by `floorHints` in `alexsbutchery-client.toml` and Butchery's `Show Hints`).
  - **Jade**: Displays the next required tool, step counter, bleeding percentage, acid percentage, active cooking addon per drop group, and skin rack curing progress.
  - **JEI**: Press `U` on a carcass or tool, or browse the **Butchering** category once connected to a world/server to inspect every stage's drops.
  - **Patchouli**: Open Butchery's *Butcher's Guide* and select the **Alex's Mobs** category.

## Your First 10 Minutes

![Alex's Butchery timber workshop stocked with hanging hooks, carcasses, and processing tables](/screenshots/docs/alexs-butchery/butchers-workshop-overview.webp "An indoor butcher workshop equipped for skinning and dismembering Alex's Mobs creatures.")

1. **Craft Butchery's tools and stations.**
   - You will need a **Cleaver** (such as an Iron Cleaver), a **Skinning Knife**, a **Hook** or **Rope**, a **Blood Grate**, and a **Skin Rack**.
   - Place the **Hook** (or **Rope**) with at least one empty air block directly underneath it, and place a **Blood Grate** beneath where the carcass will hang to catch blood (or leave the floor clear if you don't mind blood puddles).

2. **Hunt an eligible adult creature with a cleaver.**
   - Approach an adult Alex's Mobs creature (such as a **Gazelle**, **Grizzly Bear**, or **Roadrunner**). Babies never drop carcasses.
   - Deliver the killing blow with a **Cleaver** (or a weapon enchanted with *Butcher's Touch*).
   - Most creatures drop a **carcass item** that preserves the creature's appearance (such as a white tiger coat, antlers, tusks, or variant). Eight giant species—including the **Elephant**, **Orca**, and **Void Worm**—spawn directly as a placed block on the ground.

3. **Carry and hang the carcass.**
   - Carrying a carcass item applies Butchery's carcass weight (Slowness I for light carcasses, Slowness II for heavy ones, if *Weighted Carcasses* is enabled in Butchery).
   - Right-click the **Hook** or **Rope** with the carcass in your main hand to hang it. (Huge floor-only species cannot hang and are processed on the ground.)

4. **Bleed the carcass.**
   - Right-click the hanging carcass with a **Cleaver** to begin bleeding.
   - Blood drips into the **Blood Grate** below (250 mB for small creatures, 1,000 mB for regular, 2,000 mB for large) until it turns into a **Drained Carcass** (or completes instantly if Butchery's *Instant Bleeding* is enabled).

5. **Dismember the carcass stage by stage.**
   - Right-click with a **Cleaver** to take the **Head** (plus horns, tusks, or teeth on certain species).
   - Right-click with a **Skinning Knife** to **Skin** mammals/reptiles or **Pluck** birds.
   - Right-click three more times with a **Cleaver** (`cut_1`, `cut_2`, `cut_3`) to harvest meat, animal fat, bones, special mob drops, and Butchery's organs.

6. **Cook, cure, or display your haul.**
   - **Cook meat** in a furnace, smoker, or campfire—or slice raw meats on a **Farmer's Delight** cutting board (or use your installed cooking addon's recipes).
   - **Cure skins** by right-clicking a **Skin Rack** with a pelt or hide, applying **Salt**, then a **Wet Sponge**, and waiting 90 seconds for **Leather**.
   - **Make trophies or skeletons**: Combine `Wheat` + `Head` + Butchery's matching `Empty Head Mount` at a **Taxidermy Table** to craft a wall-mounted trophy, craft three pelts around a head into a **Pelt Rug**, or pour a **Bottle of Sulfuric Acid** on any whole skeletal carcass to dissolve it into a decorative **Skeleton**.
