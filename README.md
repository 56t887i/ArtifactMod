# ArtifactMod

Fabric mod for Minecraft **1.21.11**. Java 21.

## Development

- IntelliJ IDEA
- JDK 21
- Fabric Loader 0.18.1+
- Fabric API 0.141.1+1.21.11
- Fabric Loom 1.14

Open this repository as a Gradle project. Run the Minecraft client from the Gradle runClient task. Build the distributable mod with gradle build; the remapped jar is produced in build/libs/.

## Initial integrated implementation

This is the first integrated implementation pass, not a production release. It registers the artifact/material catalogue, Russian and English item names, and initial ability handlers.

Implemented:
- Artifact/material item registrations and creative inventory entries.
- Edge Amulet forward teleport, safe landing check, 60s cooldown.
- Rubicon random level-II buff for 15s, 45s cooldown.
- Poseidon Crown area damage pulse within 5 blocks, 100s cooldown.
- Fallen Chestplate area harvest pulse within 5 blocks, 290s cooldown.
- Void Leggings targeted back-teleport and Darkness for 3s, 270s cooldown.
- Zephyrion Boots levitation pulse within 5 blocks for 10s, 120s cooldown.
- Passive carried-item effects for Poseidon Crown and Zephyrion Boots.
- Monster Amulet mob-target clearing and retaliation effects.
- Bilingual item names.

Still required before production deployment:
- Persistent global uniqueness/ownership registry for legendary items, death drops and anti-duplication.
- Five-minute pedestal ritual, ingredient reservation, restart-safe timers, creator-only pickup, global announcements and rendering.
- True wearable armor materials/slots for the four legendary pieces.
- Lunchbox storage UI and exact 3-food instant consumption.
- Blacksmith anvil XP discount and farming growth/protection.
- Full custom dungeon generation and loot tables.
- Crafting recipe completion, custom textures/models/sounds, dedicated-server and LAN testing.

Do not deploy this snapshot to a production SMP until the remaining systems and multiplayer tests are complete.
