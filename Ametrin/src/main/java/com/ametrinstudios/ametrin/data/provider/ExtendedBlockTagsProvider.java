package com.ametrinstudios.ametrin.data.provider;

import com.ametrinstudios.ametrin.data.BlockTagProviderRule;
import com.ametrinstudios.ametrin.data.family.DeferredBlockFamily;
import com.ametrinstudios.ametrin.data.family.TagMaterial;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.*;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

import static com.ametrinstudios.ametrin.data.DataProviderExtensions.getBlockResourceKey;

public abstract class ExtendedBlockTagsProvider extends BlockTagsProvider {
    @Deprecated(forRemoval = true, since = "26.4")
    public ArrayList<ResourceKey<Block>> excludedBlocks = new ArrayList<>();
    @Deprecated(forRemoval = true, since = "26.4")
    public ArrayList<BlockTagProviderRule> blockTagProviderRules = new ArrayList<>();

    public ExtendedBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, String modID) {
        super(output, registries, modID);
    }

    @Deprecated
    protected void runRules(DeferredRegister.Blocks blockRegistry) {
        runRules(blockRegistry.getEntries().stream());
    }

    @Deprecated
    protected void runRules(Stream<DeferredHolder<Block, ? extends Block>> blocks) {
        blocks.forEach(holder -> {
            final var key = holder.key();

            if (excludedBlocks.contains(key)) {
                return;
            }

            final var name = key.identifier().getPath();
            final var block = holder.get();

            for (BlockTagProviderRule provider : blockTagProviderRules) {
                provider.generate(holder, name);
            }

            if (block instanceof FlowerPotBlock) {
                tag(BlockTags.FLOWER_POTS).add(key);
            }
            if (block instanceof FireBlock) {
                tag(BlockTags.FIRE).add(key);
            }
            if (block instanceof CampfireBlock) {
                tag(BlockTags.CAMPFIRES).add(key);
            }
            if (block instanceof CauldronBlock) {
                tag(BlockTags.CAULDRONS).add(key);
            }
            if (block.defaultBlockState().canBeReplaced()) {
                tag(BlockTags.REPLACEABLE).add(key);
            }
        });
    }

    public void tagEnabledBlockFamilies(Stream<DeferredBlockFamily> families) {
        families.filter(DeferredBlockFamily::shouldGenerateTags).forEach(this::tagBlockFamily);
    }

    public void tagBlockFamily(DeferredBlockFamily family) {
        if (family.shouldGenerateForBase()) {
            for (var tag : family.getAdditionalBlockTags()) {
                tag(tag).add(family.baseBlock().key());
            }
        }

        family.set().variants().forEach((variant, block) -> {
            for (var tag : family.getAdditionalBlockTags()) {
                tag(tag).add(block.key());
            }
            tagVariant(variant, block.key(), family.getPreferredTagMaterial());
        });
    }

    public void tagBlockFamily(BlockFamily family, TagMaterial preferredTagMaterial) {
        family.getVariants().forEach((variant, block) -> {
            tagVariant(variant, getBlockResourceKey(block), preferredTagMaterial);
        });
    }

    public void tagBlockFamilyIgnoring(BlockFamily family, TagMaterial preferredTagMaterial, Set<BlockFamily.Variant> ignored) {
        family.getVariants().forEach((variant, block) -> {
            if (ignored.contains(variant)) return;
            tagVariant(variant, getBlockResourceKey(block), preferredTagMaterial);
        });
    }

    public void tagVariant(BlockFamily.Variant variant, ResourceKey<Block> id, TagMaterial preferredTagMaterial) {
        var isWooden = preferredTagMaterial == TagMaterial.WOODEN;
        var tag = switch (variant) {
            case FENCE_GATE -> {
                if (isWooden) yield null;
                tag(BlockTags.MAINTAINS_FARMLAND).add(id);
                tag(BlockTags.BLOCKS_MOTION_NO_LEAVES).add(id);
                yield BlockTags.UNSTABLE_BOTTOM_CENTER;
            }
            // the other signs have item tag equivalents
            case WALL_SIGN -> BlockTags.WALL_SIGNS;
            case WALL_HANGING_SIGN -> BlockTags.WALL_HANGING_SIGNS;
            default -> null;
        };

        if (tag != null) {
            tag(tag).add(id);
        }
    }
}