package ru.digitalstudio.artifactmod.block;

import java.util.List;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import ru.digitalstudio.artifactmod.ArtifactMod;

public final class ModBlocks {
    public static final Block LIVING_FLESH_BLOCK = registerSimple("living_flesh_block", MapColor.COLOR_RED);

    public static final Block POSEIDON_PEDESTAL = register("poseidon_pedestal", "poseidon_crown",
            "Венец Посейдона", List.of(
                    req("netherite_helmet", 1, "Незеритовый шлем"),
                    req("turtle_helmet", 1, "Черепаший панцирь"),
                    req("diamond", 32, "Алмазы"),
                    req("turtle_scute", 16, "Щитки черепахи"),
                    req("nether_star", 1, "Звезда Незера")
            ), MapColor.COLOR_CYAN);

    public static final Block FALLEN_PEDESTAL = register("fallen_pedestal", "fallen_chestplate",
            "Кираса Падшего", List.of(
                    req("netherite_chestplate", 1, "Незеритовый нагрудник"),
                    req("nether_star", 1, "Звезда Незера"),
                    req("diamond", 32, "Алмазы"),
                    req("wither_skeleton_skull", 3, "Черепа визера"),
                    req("artifactmod:lunchbox", 4, "Ланч-боксы")
            ), MapColor.COLOR_BLACK);

    public static final Block VOID_PEDESTAL = register("void_pedestal", "void_leggings",
            "Поножи Пустоты", List.of(
                    req("netherite_leggings", 1, "Незеритовые поножи"),
                    req("nether_star", 1, "Звезда Незера"),
                    req("diamond", 32, "Алмазы"),
                    req("artifactmod:edge_amulet", 1, "Амулет края"),
                    req("silence_armor_trim_smithing_template", 1, "Шаблон «Тишина»")
            ), MapColor.COLOR_PURPLE);

    public static final Block ZEPHYRION_PEDESTAL = register("zephyrion_pedestal", "zephyrion_boots",
            "Ботинки Зефириона", List.of(
                    req("netherite_boots", 1, "Незеритовые ботинки"),
                    req("nether_star", 1, "Звезда Незера"),
                    req("diamond", 32, "Алмазы"),
                    req("wind_charge", 64, "Заряды ветра"),
                    req("artifactmod:alchemy_glossary", 1, "Глоссарий зельеварения")
            ), MapColor.COLOR_CYAN);

    private ModBlocks() {}

    private static PedestalBlock.Requirement req(String id, int count, String label) {
        return new PedestalBlock.Requirement(id, count, label);
    }

    private static Block registerSimple(String blockName, MapColor color) {
        Identifier id = Identifier.fromNamespaceAndPath(ArtifactMod.MOD_ID, blockName);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        Block block = new Block(BlockBehaviour.Properties.of().mapColor(color).strength(1.5F).setId(blockKey));
        Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(block, new Item.Properties().setId(itemKey)));
        return block;
    }

    private static Block register(String blockName, String artifactId, String displayName,
                                  List<PedestalBlock.Requirement> requirements, MapColor color) {
        Identifier id = Identifier.fromNamespaceAndPath(ArtifactMod.MOD_ID, blockName);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        Block block = new PedestalBlock(BlockBehaviour.Properties.of().mapColor(color)
                .strength(4.0F).requiresCorrectToolForDrops().setId(blockKey),
                artifactId, displayName, requirements);
        Registry.register(BuiltInRegistries.BLOCK, blockKey, block);

        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        Item blockItem = new BlockItem(block, new Item.Properties().setId(itemKey));
        Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);
        return block;
    }

    public static void initialize() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (state.getBlock() instanceof PedestalBlock pedestal) pedestal.removeDisplays(world, pos);
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
            entries.accept(LIVING_FLESH_BLOCK);
            entries.accept(POSEIDON_PEDESTAL);
            entries.accept(FALLEN_PEDESTAL);
            entries.accept(VOID_PEDESTAL);
            entries.accept(ZEPHYRION_PEDESTAL);
        });
    }
}
