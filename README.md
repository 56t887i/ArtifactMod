# ArtifactMod

Fabric mod for Minecraft **1.21.11**. Java 21.

## Development

- IntelliJ IDEA
- JDK 21
- Fabric Loader 0.20.1+
- Fabric API 0.141.7+1.21.11
- Fabric Loom 1.20-SNAPSHOT

Open this repository as a Gradle project. Run the Minecraft client from the Gradle runClient task. Build the distributable mod with gradle build; the remapped jar is produced in build/libs/.

## Four legendary pedestals

The mod registers four separate GUI-less pedestal blocks, one for each legendary item:

- Poseidon's Crown
- Fallen Chestplate
- Void Leggings
- Zephyrion Boots

Right-clicking a pedestal prints the ingredient checklist to the player. Each line is green when the player has the required quantity and red when they do not. When all requirements are present, right-clicking consumes the ingredients and starts a five-minute ritual. The timer and global claimed/unique state are stored in server-wide SavedData, so the ritual survives a server restart and applies across dimensions. After five minutes, any player can right-click that pedestal to claim the unique item. If the inventory is full, the reward is dropped at the claimant's position rather than lost.

The pedestals have no inventory screen or GUI. Each pedestal is a separate block and only creates its matching legendary item.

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

This is an in-progress development build, not a production release.

Implemented in this revision:
- Blacksmith Gauntlets reduce the anvil experience-level cost by 50%.
- Fertility Amulet grants an additional 50% random-tick growth attempts to plants within 10 blocks and prevents the owner from trampling farmland.
- Loot-table injection adds ordinary artifacts to selected existing vanilla structure chests; no new dungeons are generated.
- Four distinct pedestal blocks and block items.
- Ingredient checklist with per-player red/green status in chat.
- Five-minute crafting ritual, ingredient consumption, world-wide announcement, restart-safe timer, and one claimed copy per legendary item across dimensions.
- Floating item display above each pedestal.

Still required:
- Make legendary items true wearable armor pieces with armor materials and equipment slots.
- Persistent armor ownership/unique identifiers robust against admin commands and external duplication.
- Full passive/active armor effects, including the Fallen Chestplate permanent health progression.
- Lunchbox storage and exact three-food instant consumption.


- Remaining crafting recipe validation, custom textures/models/sounds, and dedicated-server/LAN testing.

Do not deploy this snapshot to a production SMP until the remaining systems and multiplayer tests are complete.
