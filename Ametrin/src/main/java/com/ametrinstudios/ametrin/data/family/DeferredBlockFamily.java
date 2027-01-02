package com.ametrinstudios.ametrin.data.family;

import com.ametrinstudios.ametrin.mixin.BlockFamilyAccessor;
import com.google.common.collect.Maps;
import net.minecraft.data.BlockFamily;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class DeferredBlockFamily {
    private final boolean generateForBase;
    private final BlockVariantSet<DeferredBlock<? extends Block>> set;
    private final @Nullable ResourceKey<CreativeModeTab> creativeModeTab;
    private final boolean generateModel; // TODO: 27.1 rename to generateDefaultModel
    private final boolean generateCraftingRecipe;
    private final boolean generateSmeltingRecipe;
    private final boolean generateStonecutterRecipe;
    private final @Nullable String recipeGroupPrefix;
    private final @Nullable String recipeUnlockedBy;
    private final boolean dropSelf;
    private final boolean generateTags;
    private final TagMaterial preferredTagMaterial;
    private final List<BlockItemTagId> additionalTags;
    private final List<TagKey<Block>> additionalBlockTags;
    private final List<TagKey<Item>> additionalItemTags;
    private volatile @Nullable BlockFamily vanilla;


    private DeferredBlockFamily(boolean generateForBase, BlockVariantSet<DeferredBlock<? extends Block>> set, @Nullable ResourceKey<CreativeModeTab> creativeModeTab, boolean generateModel, boolean generateCraftingRecipe, boolean generateSmeltingRecipe, boolean generateStonecutterRecipe, @Nullable String recipeGroupPrefix, @Nullable String recipeUnlockedBy, boolean dropSelf, boolean generateTags, TagMaterial preferredTagMaterial, List<BlockItemTagId> additionalTags, List<TagKey<Block>> additionalBlockTags, List<TagKey<Item>> additionalItemTags) {
        this.generateForBase = generateForBase;
        this.set = set;
        this.creativeModeTab = creativeModeTab;
        this.generateModel = generateModel;
        this.generateCraftingRecipe = generateCraftingRecipe;
        this.generateSmeltingRecipe = generateSmeltingRecipe;
        this.generateStonecutterRecipe = generateStonecutterRecipe;
        this.recipeGroupPrefix = recipeGroupPrefix;
        this.recipeUnlockedBy = recipeUnlockedBy;
        this.dropSelf = dropSelf;
        this.generateTags = generateTags;
        this.preferredTagMaterial = preferredTagMaterial;
        this.additionalTags = additionalTags;
        this.additionalBlockTags = additionalBlockTags;
        this.additionalItemTags = additionalItemTags;
    }

    public boolean shouldGenerateForBase() {
        return generateForBase;
    }

    public BlockVariantSet<DeferredBlock<? extends Block>> set() {
        return set;
    }

    public DeferredBlock<? extends Block> baseBlock() {
        return set.baseBlock();
    }

    public DeferredBlock<? extends Block> pick(BlockFamily.Variant variant) {
        return set.pick(variant);
    }

    public DeferredBlock<? extends Block> stairs() {
        return pick(BlockFamily.Variant.STAIRS);
    }

    public DeferredBlock<? extends Block> slab() {
        return pick(BlockFamily.Variant.SLAB);
    }

    public DeferredBlock<? extends Block> wall() {
        return pick(BlockFamily.Variant.WALL);
    }

    public DeferredBlock<? extends Block> button() {
        return pick(BlockFamily.Variant.BUTTON);
    }

    public Optional<DeferredBlock<? extends Block>> pickOrEmpty(BlockFamily.Variant variant) {
        return set.pickOrEmpty(variant);
    }

    public @Nullable ResourceKey<CreativeModeTab> getCreativeModeTabHint() {
        return creativeModeTab;
    }

    /// ignores [getCreativeModeTabHint()]
    /// use [BlockFamilyContainer#addToCreativeModeTabs(net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent)]
    public void addToCreativeModeTab(CreativeModeTab.Output builder) {
        var base = baseBlock().toStack();
        var variants = BlockVariantSet.CREATIVE_TAB_ORDER.stream()
                .map(this::pickOrEmpty)
                .flatMap(Optional::stream)
                .map(DeferredBlock::toStack)
                .toList();

        if (shouldGenerateForBase()) {
            builder.accept(base);
            builder.acceptAll(variants);
        } else if (builder instanceof BuildCreativeModeTabContentsEvent event && event.getParentEntries().contains(base) && event.getSearchEntries().contains(base)) {
            var anchor = base;
            for (var stack : variants) {
                event.insertAfter(anchor, stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                anchor = stack;
            }
        } else {
            builder.acceptAll(variants);
        }
    }

    /// use [#shouldGenerateDefaultModel()]
    @Deprecated(forRemoval = true, since = "26.4")
    public boolean shouldGenerateModel() {
        return generateModel;
    }

    public boolean shouldGenerateDefaultModel() {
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

    public boolean shouldDropSelf() {
        return dropSelf;
    }

    public boolean shouldGenerateTags() {
        return generateTags;
    }

    public TagMaterial getPreferredTagMaterial() {
        return preferredTagMaterial;
    }

    public List<BlockItemTagId> getAdditionalTags() {
        return additionalTags;
    }

    public List<TagKey<Block>> getAdditionalBlockTags() {
        return additionalBlockTags;
    }

    public List<TagKey<Item>> getAdditionalItemTags() {
        return additionalItemTags;
    }

    public BlockFamily toVanilla() {
        var result = vanilla;            // one volatile read on the fast path
        if (result == null) {
            synchronized (this) {
                result = vanilla;        // re-check: another thread may have built it
                if (result == null) {
                    var family = BlockFamilyAccessor.ametrin$create(baseBlock().get());
                    var accessor = (BlockFamilyAccessor) family;

                    set.variants().forEach((variant, block) -> accessor.ametrin$getVariants().put(variant, block.get()));
                    accessor.ametrin$setGenerateModel(generateModel);
                    accessor.ametrin$setGenerateCraftingRecipe(generateCraftingRecipe);
                    accessor.ametrin$setGenerateSmeltingRecipe(generateSmeltingRecipe);
                    accessor.ametrin$setGenerateStonecutterRecipe(generateStonecutterRecipe);
                    accessor.ametrin$setRecipeGroupPrefix(recipeGroupPrefix);
                    accessor.ametrin$setRecipeUnlockedBy(recipeUnlockedBy);

                    vanilla = result = family;   // publish only after it's fully set up
                }
            }
        }
        return result;
    }

    public static DeferredBlockFamily.Builder builder(DeferredBlock<? extends Block> baseBlock) {
        return new Builder(baseBlock, true);
    }

    public static DeferredBlockFamily.Builder existing(DeferredBlock<? extends Block> baseBlock) {
        return new Builder(baseBlock, false);
    }

    public static class Builder {
        private String nameStem;
        private final DeferredBlock<? extends Block> base;
        private final boolean generateForBase;
        private final List<FamilyPart> parts = new ArrayList<>();
        private @Nullable ResourceKey<CreativeModeTab> creativeModeTab;
        private boolean generateModel = false;
        private boolean generateCraftingRecipe = true;
        private boolean generateSmeltingRecipe = true;
        private boolean generateStonecutterRecipe = false;
        private @Nullable String recipeGroupPrefix;
        private @Nullable String recipeUnlockedBy;
        private boolean dropSelf = false;
        private boolean generateTags = true;
        private TagMaterial preferredTagMaterial = TagMaterial.GENERIC;
        private final List<BlockItemTagId> additionalTags = new ArrayList<>();
        private final List<TagKey<Block>> additionalBlockTags = new ArrayList<>();
        private final List<TagKey<Item>> additionalItemTags = new ArrayList<>();

        private Builder(DeferredBlock<? extends Block> base, boolean generateForBase) {
            this.nameStem = base.getId().getPath();
            this.base = base;
            this.generateForBase = generateForBase;
        }

        public DeferredBlockFamily.Builder nameStem(String nameStem) {
            this.nameStem = nameStem;
            return this;
        }

        public DeferredBlockFamily.Builder with(FamilyPart part) {
            parts.add(part);
            return this;
        }

        public DeferredBlockFamily.Builder creativeModeTab(ResourceKey<CreativeModeTab> creativeModeTab) {
            this.creativeModeTab = creativeModeTab;
            return this;
        }

        @Deprecated(forRemoval = true, since = "26.4")
        public DeferredBlockFamily.Builder dontGenerateModel() {
            this.generateModel = false;
            return this;
        }

        /// [net.minecraft.client.data.models.model.TexturedModel#CUBE] unless overwritten in [net.minecraft.client.data.models.BlockModelGenerators#TEXTURED_MODELS]
        public DeferredBlockFamily.Builder generateDefaultModel() {
            this.generateModel = true;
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

        public DeferredBlockFamily.Builder dropSelf() {
            this.dropSelf = true;
            return this;
        }

        public DeferredBlockFamily.Builder dontGenerateTags() {
            this.generateTags = false;
            return this;
        }

        public DeferredBlockFamily.Builder preferredTagMaterial(TagMaterial preferredTagMaterial) {
            this.preferredTagMaterial = preferredTagMaterial;
            return this;
        }

        public DeferredBlockFamily.Builder tag(BlockItemTagId tag) {
            additionalTags.add(tag);
            return this;
        }

        public DeferredBlockFamily.Builder tagBlocks(TagKey<Block> tag) {
            additionalBlockTags.add(tag);
            return this;
        }

        public DeferredBlockFamily.Builder tagItems(TagKey<Item> tag) {
            additionalItemTags.add(tag);
            return this;
        }

        public DeferredBlockFamily build(DeferredRegister.Blocks blockRegister, DeferredRegister.Items itemRegister) {
            var variants = Maps.<BlockFamily.Variant, DeferredBlock<? extends Block>>newEnumMap(BlockFamily.Variant.class);
            var context = new FamilyPart.Context(nameStem, base, variants, blockRegister, itemRegister);
            parts.forEach(part -> part.register(context));
            var set = new BlockVariantSet<>(base, variants);
            return new DeferredBlockFamily(generateForBase, set, creativeModeTab, generateModel, generateCraftingRecipe, generateSmeltingRecipe, generateStonecutterRecipe, recipeGroupPrefix, recipeUnlockedBy, dropSelf, generateTags, preferredTagMaterial, List.copyOf(additionalTags), List.copyOf(additionalBlockTags), List.copyOf(additionalItemTags));
        }
    }
}
