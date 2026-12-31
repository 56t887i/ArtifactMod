package ru.digitalstudio.artifactmod;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.digitalstudio.artifactmod.item.ModItems;
import ru.digitalstudio.artifactmod.item.ModPotions;
import ru.digitalstudio.artifactmod.block.ModBlocks;
import ru.digitalstudio.artifactmod.event.ArtifactEvents;
import ru.digitalstudio.artifactmod.loot.ArtifactLootTables;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import ru.digitalstudio.artifactmod.network.ActivateLegendaryPayload;
import ru.digitalstudio.artifactmod.item.ArtifactItem;
import ru.digitalstudio.artifactmod.recipe.AlchemyGlossaryRecipe;
import net.minecraft.world.entity.EquipmentSlot;

public class ArtifactMod implements ModInitializer {
    public static final String MOD_ID = "artifactmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.initialize();
        ModPotions.initialize();
        AlchemyGlossaryRecipe.register();
        PayloadTypeRegistry.playC2S().register(ActivateLegendaryPayload.TYPE, ActivateLegendaryPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ActivateLegendaryPayload.TYPE, (payload, context) ->
                context.server().execute(() -> {
                    ServerPlayer player = context.player();
                    boolean equipped = switch (payload.artifactId()) {
                        case "poseidon_crown" -> player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.POSEIDON_CROWN);
                        case "fallen_chestplate" -> player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.FALLEN_CHESTPLATE);
                        case "void_leggings" -> player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.VOID_LEGGINGS);
                        case "zephyrion_boots" -> player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.ZEPHYRION_BOOTS);
                        default -> false;
                    };
                    if (equipped) ArtifactItem.activateEquipped(player.level(), player, payload.artifactId());
                }));
        ModBlocks.initialize();
        ArtifactEvents.initialize();
        ArtifactLootTables.initialize();
        LOGGER.info("ArtifactMod initialized for Minecraft 1.21.11");
    }
}
