package com.ametrinstudios.ametrin.mixin;

import net.minecraft.data.BlockFamily;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Map;

@Mixin(BlockFamily.class)
public interface BlockFamilyAccessor {
    @Invoker("<init>")
    static BlockFamily ametrin$create(Block baseBlock) {
        throw new AssertionError();
    }

    @Accessor("variants")
    Map<BlockFamily.Variant, Block> ametrin$getVariants();

    @Accessor("generateModel")
    void ametrin$setGenerateModel(boolean value);

    @Accessor("generateCraftingRecipe")
    void ametrin$setGenerateCraftingRecipe(boolean value);

    @Accessor("generateSmeltingRecipe")
    void ametrin$setGenerateSmeltingRecipe(boolean value);

    @Accessor("generateStonecutterRecipe")
    void ametrin$setGenerateStonecutterRecipe(boolean value);

    @Accessor("recipeGroupPrefix")
    void ametrin$setRecipeGroupPrefix(@Nullable String value);

    @Accessor("recipeUnlockedBy")
    void ametrin$setRecipeUnlockedBy(@Nullable String value);
}