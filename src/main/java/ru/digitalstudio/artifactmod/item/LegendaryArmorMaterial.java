package ru.digitalstudio.artifactmod.item;

import java.util.Map;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

/**
 * Shared equipment material for the four unique legendary armor pieces.
 * It deliberately reuses the vanilla netherite equipment texture asset until
 * the custom armor art is added.
 */
public final class LegendaryArmorMaterial {
    public static final int BASE_DURABILITY = 45;

    private static final TagKey<Item> REPAIR_TAG = TagKey.create(
            BuiltInRegistries.ITEM.key(),
            Identifier.fromNamespaceAndPath("minecraft", "repairs_netherite_armor")
    );

    private static final ResourceKey<EquipmentAsset> ASSET_KEY = ResourceKey.create(
            EquipmentAssets.ROOT_ID,
            Identifier.fromNamespaceAndPath("minecraft", "netherite")
    );

    public static final ArmorMaterial INSTANCE = new ArmorMaterial(
            BASE_DURABILITY,
            Map.of(
                    ArmorType.HELMET, 4,
                    ArmorType.CHESTPLATE, 9,
                    ArmorType.LEGGINGS, 7,
                    ArmorType.BOOTS, 4
            ),
            25,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            4.0F,
            0.2F,
            REPAIR_TAG,
            ASSET_KEY
    );

    private LegendaryArmorMaterial() {}
}
