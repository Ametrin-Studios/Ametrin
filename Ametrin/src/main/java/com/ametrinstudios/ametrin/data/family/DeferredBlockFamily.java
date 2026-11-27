package com.ametrinstudios.ametrin.data.family;

import com.ametrinstudios.ametrin.mixin.BlockFamilyAccessor;
import com.google.common.collect.Maps;
import net.minecraft.data.BlockFamily;
import net.minecraft.util.StringUtil;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;

public final class DeferredBlockFamily {


    private final BlockVariantSet<DeferredBlock<? extends Block>> set;
    private final boolean generateModel;
    private final boolean generateCraftingRecipe;
    private final boolean generateSmeltingRecipe;
    private final boolean generateStonecutterRecipe;
    private final @Nullable String recipeGroupPrefix;
    private final @Nullable String recipeUnlockedBy;
    private @Nullable BlockFamily vanilla;


    private DeferredBlockFamily(BlockVariantSet<DeferredBlock<? extends Block>> set, boolean generateModel, boolean generateCraftingRecipe, boolean generateSmeltingRecipe, boolean generateStonecutterRecipe, @Nullable String recipeGroupPrefix, @Nullable String recipeUnlockedBy) {
        this.set = set;
        this.generateModel = generateModel;
        this.generateCraftingRecipe = generateCraftingRecipe;
        this.generateSmeltingRecipe = generateSmeltingRecipe;
        this.generateStonecutterRecipe = generateStonecutterRecipe;
        this.recipeGroupPrefix = recipeGroupPrefix;
        this.recipeUnlockedBy = recipeUnlockedBy;
    }

    public BlockVariantSet<DeferredBlock<? extends Block>> set() {
        return set;
    }

    public DeferredBlock<? extends Block> baseBlock() {
        return set.baseBlock();
    }

    public Map<BlockFamily.Variant, DeferredBlock<? extends Block>> variants() {
        return set.variants();
    }

    public DeferredBlock<? extends Block> pick(BlockFamily.Variant variant) {
        return set.pick(variant);
    }
    public Optional<DeferredBlock<? extends Block>> pickOrEmpty(BlockFamily.Variant variant) {
        return set.pickOrEmpty(variant);
    }

    public boolean shouldGenerateModel() {
        return generateModel;
    }

    public boolean shouldGenerateCraftingRecipe() {
        return generateCraftingRecipe;
    }

    public boolean shouldGenerateSmeltingRecipe() {
        return generateSmeltingRecipe;
    }

    public boolean shouldGenerateStonecutterRecipe() {
        return generateStonecutterRecipe;
    }

    public Optional<String> getRecipeGroupPrefix() {
        return StringUtil.isBlank(recipeGroupPrefix) ? Optional.empty() : Optional.of(recipeGroupPrefix);
    }

    public Optional<String> getRecipeUnlockedBy() {
        return StringUtil.isBlank(recipeUnlockedBy) ? Optional.empty() : Optional.of(recipeUnlockedBy);
    }

    public BlockFamily toVanilla() {
        if (vanilla == null) {
            var family = BlockFamilyAccessor.ametrin$create(baseBlock().get());
            var accessor = (BlockFamilyAccessor) family;

            set.variants().forEach((variant, block) -> accessor.ametrin$getVariants().put(variant, block.get()));
            accessor.ametrin$setGenerateModel(generateModel);
            accessor.ametrin$setGenerateCraftingRecipe(generateCraftingRecipe);
            accessor.ametrin$setGenerateSmeltingRecipe(generateSmeltingRecipe);
            accessor.ametrin$setGenerateStonecutterRecipe(generateStonecutterRecipe);
            accessor.ametrin$setRecipeGroupPrefix(recipeGroupPrefix);
            accessor.ametrin$setRecipeUnlockedBy(recipeUnlockedBy);

            vanilla = family;
        }

        return vanilla;
    }

    public static void zipCommonApply(DeferredBlockFamily first, DeferredBlockFamily second, BiConsumer<DeferredBlock<? extends Block>, DeferredBlock<? extends Block>> consumer) {
        BlockVariantSet.zipCommonApply(first.set, second.set, consumer);
    }

    public static DeferredBlockFamily.Builder existing(DeferredBlock<? extends Block> baseBlock) {
        return new Builder(baseBlock);
    }

    public static class Builder {
        private String nameStem;
        private final DeferredBlock<? extends Block> base;
        private final List<FamilyPart> parts = new ArrayList<>();
        private boolean generateModel = true;
        private boolean generateCraftingRecipe = true;
        private boolean generateSmeltingRecipe = true;
        private boolean generateStonecutterRecipe = false;
        private @Nullable String recipeGroupPrefix;
        private @Nullable String recipeUnlockedBy;

        private Builder(DeferredBlock<? extends Block> base) {
            this.nameStem = base.getId().getPath();
            this.base = base;
        }

        public DeferredBlockFamily.Builder nameStem(String nameStem) {
            this.nameStem = nameStem;
            return this;
        }

        public DeferredBlockFamily.Builder with(FamilyPart part) {
            parts.add(part);
            return this;
        }

        public DeferredBlockFamily.Builder dontGenerateModel() {
            this.generateModel = false;
            return this;
        }

        public DeferredBlockFamily.Builder dontGenerateCraftingRecipe() {
            this.generateCraftingRecipe = false;
            return this;
        }

        public DeferredBlockFamily.Builder dontGenerateSmeltingRecipe() {
            this.generateSmeltingRecipe = false;
            return this;
        }

        public DeferredBlockFamily.Builder generateStonecutterRecipe() {
            this.generateStonecutterRecipe = true;
            return this;
        }

        public DeferredBlockFamily.Builder recipeGroupPrefix(String recipeGroupPrefix) {
            this.recipeGroupPrefix = recipeGroupPrefix;
            return this;
        }

        public DeferredBlockFamily.Builder recipeUnlockedBy(String recipeUnlockedBy) {
            this.recipeUnlockedBy = recipeUnlockedBy;
            return this;
        }

        public DeferredBlockFamily build(DeferredRegister.Blocks blockRegister, DeferredRegister.Items itemRegister) {
            var context = new FamilyPart.Context(nameStem, base, Maps.newEnumMap(BlockFamily.Variant.class), blockRegister, itemRegister);
            parts.forEach(part -> part.register(context));
            var set = new BlockVariantSet<>(base, Maps.immutableEnumMap(context.variants()));
            return new DeferredBlockFamily(set, generateModel, generateCraftingRecipe, generateSmeltingRecipe, generateStonecutterRecipe, recipeGroupPrefix, recipeUnlockedBy);
        }
    }
}
