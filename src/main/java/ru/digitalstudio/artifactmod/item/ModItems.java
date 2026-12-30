package ru.digitalstudio.artifactmod.item;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;

import ru.digitalstudio.artifactmod.ArtifactMod;

public final class ModItems {
    private static final Map<String, Item> ALL = new LinkedHashMap<>();

    public static final Item IRON_PLATE = register("iron_plate", Item::new);
    public static final Item TEMPERED_LEATHER = register("tempered_leather", Item::new);
    public static final Item AMULET_BASE = register("amulet_base", Item::new);
    public static final Item FARMING_GLOSSARY = register("farming_glossary", Item::new);
    public static final Item ETERNAL_EYE = register("eternal_eye", Item::new);
    public static final Item ALCHEMY_GLOSSARY = register("alchemy_glossary", Item::new);
    public static final Item MONSTER_CORE = register("monster_core", Item::new);

    public static final Item BLACKSMITH_GAUNTLETS = artifact("blacksmith_gauntlets");
    public static final Item FERTILITY_AMULET = artifact("fertility_amulet");
    public static final Item LUNCHBOX = artifact("lunchbox");
    public static final Item EDGE_AMULET = artifact("edge_amulet");

    public static final Item RUBICON = artifact("rubicon");
    public static final Item MONSTER_AMULET = artifact("monster_amulet");

    public static final Item POSEIDON_CROWN = legendaryArmor("poseidon_crown", ArmorType.HELMET);
    public static final Item FALLEN_CHESTPLATE = legendaryArmor("fallen_chestplate", ArmorType.CHESTPLATE);
    public static final Item VOID_LEGGINGS = legendaryArmor("void_leggings", ArmorType.LEGGINGS);
    public static final Item ZEPHYRION_BOOTS = legendaryArmor("zephyrion_boots", ArmorType.BOOTS);

    private ModItems() {}

    private static Item artifact(String id) {
        return register(id, properties -> new ArtifactItem(properties.stacksTo(1), id));
    }

    private static Item legendaryArmor(String id, ArmorType type) {
        return register(id, properties -> new ArtifactItem(
                properties.humanoidArmor(LegendaryArmorMaterial.INSTANCE, type).stacksTo(1), id));
    }

    private static Item register(String name, Function<Item.Properties, Item> factory) {
        Identifier identifier = Identifier.fromNamespaceAndPath(ArtifactMod.MOD_ID, name);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, identifier);
        Item item = factory.apply(new Item.Properties().setId(key));
        Registry.register(BuiltInRegistries.ITEM, key, item);
        ALL.put(name, item);
        return item;
    }

    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
            ALL.values().forEach(entries::accept);
        });
    }

    public static Item byId(String id) {
        return ALL.get(id);
    }

    public static Map<String, Item> all() {
        return Map.copyOf(ALL);
    }
}
