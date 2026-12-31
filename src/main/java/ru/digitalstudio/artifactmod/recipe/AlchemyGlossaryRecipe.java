package ru.digitalstudio.artifactmod.recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import ru.digitalstudio.artifactmod.item.ModPotions;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import ru.digitalstudio.artifactmod.ArtifactMod;
import ru.digitalstudio.artifactmod.item.ModItems;

/**
 * Component-aware 3x3 recipe for the alchemy glossary.
 * Vanilla 1.21.2+ recipe ingredients only match item IDs/tags, not potion contents.
 */
public final class AlchemyGlossaryRecipe extends CustomRecipe {
    public static final RecipeSerializer<AlchemyGlossaryRecipe> SERIALIZER =
            new CustomRecipe.Serializer<>(AlchemyGlossaryRecipe::new);

    public AlchemyGlossaryRecipe(CraftingBookCategory category) {
        super(category);
    }

    public static void register() {
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER,
                Identifier.fromNamespaceAndPath(ArtifactMod.MOD_ID, "alchemy_glossary"),
                SERIALIZER);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (input.width() != 3 || input.height() != 3) return false;

        return input.getItem(0).isEmpty()
                && potionMatches(input.getItem(1), "strong_strength")
                && input.getItem(2).isEmpty()
                && potionMatches(input.getItem(3), "strong_regeneration")
                && input.getItem(4).is(Items.BOOK)
                && potionMatches(input.getItem(5), ModPotions.STRONG_FIRE_RESISTANCE.value())
                && input.getItem(6).isEmpty()
                && potionMatches(input.getItem(7), "strong_swiftness")
                && input.getItem(8).isEmpty();
    }

    private static boolean potionMatches(ItemStack stack, String potionId) {
        Potion expected = BuiltInRegistries.POTION.getValue(
                Identifier.fromNamespaceAndPath("minecraft", potionId));
        return expected != null && potionMatches(stack, expected);
    }

    private static boolean potionMatches(ItemStack stack, Potion expected) {
        if (!stack.is(Items.POTION)) return false;
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null) return false;
        return contents.potion().map(holder -> holder.value() == expected).orElse(false)
                && contents.customEffects().isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return new ItemStack(ModItems.ALCHEMY_GLOSSARY);
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return SERIALIZER;
    }
}
