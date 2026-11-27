package com.ametrinstudios.ametrin_test.data.provider;

import com.ametrinstudios.ametrin.data.provider.ExtendedRecipeProvider;
import com.ametrinstudios.ametrin_test.AmetrinTestMod;
import com.ametrinstudios.ametrin_test.registry.TestItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.crafting.Recipe;

import java.util.Map;

public final class TestRecipeProvider extends ExtendedRecipeProvider {
    public TestRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(AmetrinTestMod.MOD_ID, recipeOutput, advancementOutput, Map.of());
    }


    @Override
    protected void buildRecipes() {
        shapeless(RecipeCategory.DECORATIONS, TestItems.TEST_BLOCK, 1, TestItems.TEST_SKULL, 1);
        shapeless(RecipeCategory.DECORATIONS, TestItems.TEST_BLOCK, 1, TestItems.TEST_CATALYST, 1);
    }
}
