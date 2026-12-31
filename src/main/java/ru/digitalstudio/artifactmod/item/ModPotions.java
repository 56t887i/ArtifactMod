package ru.digitalstudio.artifactmod.item;

import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import ru.digitalstudio.artifactmod.ArtifactMod;

/** Custom Fire Resistance II potion used by the Alchemy Glossary recipe. */
public final class ModPotions {
    public static final Holder<Potion> STRONG_FIRE_RESISTANCE = Registry.registerForHolder(
            BuiltInRegistries.POTION,
            Identifier.fromNamespaceAndPath(ArtifactMod.MOD_ID, "strong_fire_resistance"),
            new Potion("strong_fire_resistance",
                    new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 3 * 60 * 20, 1))
    );

    private ModPotions() {}

    public static void initialize() {
        FabricBrewingRecipeRegistryBuilder.BUILD.register(builder ->
                builder.registerPotionRecipe(Potions.FIRE_RESISTANCE, Ingredient.of(Items.GLOWSTONE_DUST),
                        STRONG_FIRE_RESISTANCE));
    }
}
