package ru.digitalstudio.artifactmod;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.digitalstudio.artifactmod.item.ModItems;
import ru.digitalstudio.artifactmod.block.ModBlocks;
import ru.digitalstudio.artifactmod.event.ArtifactEvents;
import ru.digitalstudio.artifactmod.loot.ArtifactLootTables;

public class ArtifactMod implements ModInitializer {
    public static final String MOD_ID = "artifactmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.initialize();
        ModBlocks.initialize();
        ArtifactEvents.initialize();
        ArtifactLootTables.initialize();
        LOGGER.info("ArtifactMod initialized for Minecraft 1.21.11");
    }
}
