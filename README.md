# ArtifactMod

Fabric mod for Minecraft **1.21.11**. Java 21.

## Build

- JDK 21
- Fabric Loader 0.20.1+
- Fabric API 0.141.7+1.21.11
- Fabric Loom 1.14.8

Run `./gradlew build`. The distributable remapped mod jar is written to `build/libs/`. GitHub Actions also publishes a downloadable `ArtifactMod` build artifact after each successful build.

## Legendary pedestals

There are four different GUI-less blocks, one for each legendary item:

- `artifactmod:poseidon_pedestal` — Poseidon's Crown
- `artifactmod:fallen_pedestal` — Fallen Chestplate
- `artifactmod:void_pedestal` — Void Leggings
- `artifactmod:zephyrion_pedestal` — Zephyrion Boots

They are available in the Ingredients creative tab. No crafting recipe for the pedestal blocks has been specified; administrators can place them with `/give`.

Each pedestal displays its matching legendary item floating above it and a holographic ingredient list. Right-clicking it with either an empty or occupied hand checks the player's inventory. Available requirements turn green; missing requirements turn red. The status lines are also sent to the interacting player.

When every requirement is present, the same right-click consumes all ingredients and starts a five-minute ritual. The global ritual and claim state is saved in Overworld SavedData, so it survives restarts and is shared across dimensions. Particles and the hologram show ritual stages. After five minutes, right-click the pedestal again to receive the item. The first successful claimant is recorded as owner and locks that legendary type globally, preventing another copy from being crafted through the pedestal. Each reward receives a unique serial; duplicate or invalid serials found in player inventories and dropped item entities in loaded worlds are removed. If the inventory is full, the reward drops at the claimant's position.

### Legendary ingredient requirements

| Legendary item | Required ingredients |
| --- | --- |
| Poseidon's Crown | 1 Netherite Helmet, 1 Turtle Shell, 32 Diamonds, 16 Turtle Scutes, 1 Nether Star |
| Fallen Chestplate | 1 Netherite Chestplate, 1 Nether Star, 32 Diamonds, 3 Wither Skeleton Skulls, 4 Lunchboxes |
| Void Leggings | 1 Netherite Leggings, 1 Nether Star, 32 Diamonds, 1 Edge Amulet, 1 Silence Armor Trim Smithing Template |
| Zephyrion Boots | 1 Netherite Boots, 1 Nether Star, 32 Diamonds, 64 Wind Charges, 1 Alchemy Glossary |

## Controls

- Right-click a legendary armor item in hand to equip it.
- While wearing a legendary armor piece, press its separately configurable ability key: G (Poseidon), H (Fallen), J (Void), K (Zephyrion). Change these keys in Controls.
- To feed the Fallen Chestplate, right-click with a Golden Apple while wearing it or while it is in the offhand. Every 8 apples permanently grant the player +0.5 heart of maximum health.
- To load the Lunchbox, hold it in the main hand and sneak + right-click with food in the offhand. It stores up to 64 pieces of one food type. Right-click the Lunchbox to eat up to 3 stored pieces using vanilla food effects; cooldown 20 seconds. Sneak + right-click with the other hand empty to retrieve leftovers.

## Implemented systems

- Four distinct legendary pedestal blocks, floating artifact display, holographic ingredient list, red/green ingredient checks, five-minute restart-safe ritual, global announcement, recorded claimant, and one pedestal-claimed copy per legendary type.
- Legendary armor equipment slots and armor stats based on netherite. Poseidon's Crown removes lava fog client-side and grants underwater breathing/vision; Zephyrion grants Speed II; Monster Amulet suppresses Overworld mob targeting and retaliates with a random debuff; Void Leggings teleport attackers away and support the targeted back-teleport; active abilities and cooldowns are implemented.
- Fallen Chestplate golden-apple progression is saved per player and restored on join/respawn. Worn legendary armor drops on death even if keepInventory is enabled.
- Unique serials are attached to pedestal-created legendary items; duplicate/invalid serials in player inventories and dropped item entities in loaded worlds are removed. Containers in unloaded chunks are not scanned.
- Blacksmith Gauntlets reduce anvil level cost by 50%.
- Fertility Amulet adds extra plant random ticks within 10 blocks and prevents the owner from trampling farmland.
- Lunchbox storage and instant triple consumption.
- Living Flesh is a real placeable block.
- Ordinary artifacts are injected into selected existing vanilla structure loot tables. No new dungeons or structures are generated.
- Alchemy Glossary recipe checks the specified stronger potion contents. Fire Resistance II is brewed by adding Glowstone Dust to a regular Fire Resistance potion.

## Remaining work / test status

The Gradle CI build has passed on the current implementation line. Dedicated-server and LAN gameplay testing has not yet been completed, so this is a build-verified development snapshot, not a fully play-tested release.

Remaining polish includes custom item/armor textures and original sounds. Duplicate serial detection scans online player inventories and dropped item entities in loaded worlds. It does not inspect unopened container inventories, offline player data, administrator-created copies, or items created by external mods.
