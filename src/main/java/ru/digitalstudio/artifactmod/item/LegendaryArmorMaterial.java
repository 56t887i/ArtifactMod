package ru.digitalstudio.artifactmod.item;

import java.util.Map;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

/**
 * Shared equipment material for the four unique legendary armor pieces.
 * It deliberately reuses the vanilla netherite equipment texture asset until
 * the custom armor art is added.
 */
public final class LegendaryArmorMaterial {
    public static final int BASE_DURABILITY = 37;

    private static final TagKey<Item> REPAIR_TAG = TagKey.create(
            BuiltInRegistries.ITEM.key(),
            Identifier.fromNamespaceAndPath("minecraft", "repairs_netherite_armor")
    );

    private static final net.minecraft.resources.ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> ASSET_KEY =
            net.minecraft.world.item.equipment.EquipmentAssets.NETHERITE;

    public static final ArmorMaterial INSTANCE = new ArmorMaterial(
            BASE_DURABILITY,
            Map.of(
                    ArmorType.HELMET, 3,
                    ArmorType.CHESTPLATE, 8,
                    ArmorType.LEGGINGS, 6,
                    ArmorType.BOOTS, 3
            ),
            25,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            3.0F,
            0.1F,
            REPAIR_TAG,
            ASSET_KEY
    );

    private LegendaryArmorMaterial() {}
}
