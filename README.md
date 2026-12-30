# ArtifactMod

Fabric mod for Minecraft **1.21.11**. Java 21.

## Development

- IntelliJ IDEA
- JDK 21
- Fabric Loader 0.20.1+
- Fabric API 0.141.7+1.21.11
- Fabric Loom 1.20-SNAPSHOT

Open this repository as a Gradle project. Run the Minecraft client from the Gradle runClient task. Build the distributable mod with gradle build; the remapped jar is produced in build/libs/.

## Legendary crafting: four separate pedestals

There are **four independent pedestal blocks**, one dedicated to each legendary item:

- Poseidon's Crown
- Fallen Chestplate
- Void Leggings
- Zephyrion Boots

A pedestal has no GUI or inventory screen. Its presentation is entirely in-world:
- The corresponding legendary item floats above the pedestal.
- A readable ingredient list is displayed above/around the floating item.
- Each ingredient line is green when the interacting player has the required quantity in their inventory, and red when they do not.
- When every requirement is met, the whole list is green. Right-clicking the pedestal reserves and consumes the ingredients and starts a five-minute ritual.
- The ritual continues through server/world restarts. During crafting, the pedestal shows its progress. After five minutes, the player right-clicks the pedestal again to receive the finished item.
- No second ritual of the same legendary type can run while one is active, and only one copy of each legendary type may exist globally.
- Ingredient availability is checked for the player interacting with the pedestal. No GUI is opened.

### Legendary ingredient requirements

| Legendary item | Required ingredients |
| --- | --- |
| Poseidon's Crown | 1 Netherite Helmet, 1 Turtle Shell, 32 Diamonds, 16 Turtle Scutes, 1 Nether Star |
| Fallen Chestplate | 1 Netherite Chestplate, 1 Nether Star, 32 Diamonds, 3 Wither Skeleton Skulls, 4 Lunchboxes |
| Void Leggings | 1 Netherite Leggings, 1 Nether Star, 32 Diamonds, 1 Edge Amulet, 1 Silence Armor Trim Smithing Template |
| Zephyrion Boots | 1 Netherite Boots, 1 Nether Star, 32 Diamonds, 64 Wind Charges, 1 Alchemy Glossary |

## Dungeon loot

The mod does **not** add or generate new dungeons. Ordinary artifacts are intended to appear as loot in chests of existing vanilla dungeon/structure types, using loot-table injection. Dungeon/structure generation itself is out of scope.

## Current implementation status

This repository is an in-progress development build, not a production release.

Already present:
- Artifact/material item registrations and creative inventory entries.
- Initial item recipes and bilingual item names.
- Initial ability handlers for several artifacts and legendary items.

Still required:
- Four pedestal blocks, floating item/text presentation, ingredient status colors, five-minute restart-safe ritual, global uniqueness/anti-duplication, and pickup.
- True wearable armor materials/slots for the four legendary pieces.
- Persistent ownership and passive progression for legendary armor.
- Lunchbox storage and exact three-food instant consumption.
- Blacksmith anvil XP discount and fertility growth/farmland protection.
- Loot-table injection for ordinary artifacts into existing vanilla dungeon/structure chests.
- Remaining crafting recipe validation, custom textures/models/sounds, and dedicated-server/LAN testing.

Do not deploy this snapshot to a production SMP until the remaining systems and multiplayer tests are complete.
