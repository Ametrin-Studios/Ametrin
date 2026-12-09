package com.ametrinstudios.ametrin.data.provider;

import com.ametrinstudios.ametrin.data.DataProviderExtensions;
import com.ametrinstudios.ametrin.data.family.DeferredBlockFamily;
import com.ametrinstudios.ametrin.data.family.TagMaterial;
import com.ametrinstudios.ametrin.registry.AmetrinTags;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.world.level.block.*;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

import static com.ametrinstudios.ametrin.data.DataProviderExtensions.*;

public abstract class ExtendedBlockItemTagsProvider extends BlockItemTagsProvider {
    @Deprecated(forRemoval = true, since = "26.4")
    public ArrayList<ResourceKey<Block>> excludedBlocks = new ArrayList<>();
    @Deprecated(forRemoval = true, since = "26.4")
    public ArrayList<BlockItemTagProviderRule> blockItemTagProviderRules = new ArrayList<>();

    protected ExtendedBlockItemTagsProvider(Function<BlockItemTagId, CombinedAppender> tagSupplier) {
        super(tagSupplier);
    }

    @Override
    protected abstract void run();

    @Deprecated(forRemoval = false, since = "26.4")
    protected void runRules(DeferredRegister.Blocks blockRegistry) {
        runRules(blockRegistry.getEntries().stream());
    }

    @Deprecated(forRemoval = false, since = "26.4")
    protected void runRules(Stream<DeferredHolder<Block, ? extends Block>> blocks) {
        blocks.forEach(holder -> {
            final var key = holder.key();

            if (excludedBlocks.contains(key)) {
                return;
            }

            final var name = key.identifier().getPath();
            final var block = holder.get();
            final var blockItemId = BlockItemId.create(key.identifier(), getItemKey(holder.get().asItem()));

            for (var provider : blockItemTagProviderRules) {
                provider.generate(holder, blockItemId);
            }

            if (name.contains("wool")) {
                tag(BlockItemTags.DAMPENS_VIBRATIONS).add(blockItemId);
            }

            if (block instanceof LeavesBlock) {
                tag(BlockItemTags.LEAVES).add(blockItemId);
            }
            if (block instanceof SaplingBlock) {
                tag(BlockItemTags.SAPLINGS).add(blockItemId);
            }
            if (block instanceof FlowerBlock) {
                tag(BlockItemTags.SMALL_FLOWERS).add(blockItemId);
            }
            if (name.contains("planks")) {
                tag(BlockItemTags.PLANKS).add(blockItemId);
            }
        });
    }

    public void tagColorCollection(ColorCollection<BlockItemId> items) {
        ColorCollection.zipApply(Tags.BlockItems.DYED_COLORS, items, (colorTag, item) -> tag(colorTag).add(item));
    }

    public void tagBlockFamilyColorCollection(ColorCollection<DeferredBlockFamily> families) {
        ColorCollection.zipApply(Tags.BlockItems.DYED_COLORS, families, (dye, family) -> {
            var builder = tag(dye);
            if (family.shouldGenerateForBase()) {
                builder.add(DataProviderExtensions.getBlockItemId(family.baseBlock()));
            }
            builder.addAll(family.set().variants().values().stream().map(DataProviderExtensions::getBlockItemId));

            tagBlockFamily(family);
        });
    }

    public void tagEnabledBlockFamilies(Stream<DeferredBlockFamily> families) {
        families.filter(DeferredBlockFamily::shouldGenerateTags).forEach(this::tagBlockFamily);
    }

    public void tagBlockFamily(DeferredBlockFamily family) {
        if (family.shouldGenerateForBase()) {
            for (var tag : family.getAdditionalTags()) {
                tag(tag).add(getBlockItemId(family.baseBlock()));
            }
        }

        family.set().variants().forEach((variant, block) -> {
            final var key = getBlockItemId(block);
            for (var tag : family.getAdditionalTags()) {
                tag(tag).add(key);
            }
            tagVariant(variant, getBlockItemId(block), family.getPreferredTagMaterial());
        });
    }

    public void tagBlockFamily(BlockFamily family, TagMaterial preferredTagMaterial) {
        family.getVariants().forEach((variant, block) -> {
            tagVariant(variant, getBlockItemId(block), preferredTagMaterial);
        });
    }

    public void tagBlockFamilyIgnoring(BlockFamily family, TagMaterial preferredTagMaterial, Set<BlockFamily.Variant> ignored) {
        family.getVariants().forEach((variant, block) -> {
            if (ignored.contains(variant)) return;
            tagVariant(variant, getBlockItemId(block), preferredTagMaterial);
        });
    }

    /// pass an explicit [TagMaterial]
    @Deprecated(forRemoval = true, since = "26.4")
    public void tagVariant(BlockFamily.Variant variant, BlockItemId id) {
        final var name = id.block().identifier().getPath();
        var isWooden = isWood(name) || isLog(name) || name.contains("plank");
        tagVariant(variant, id, isWooden ? TagMaterial.WOODEN : TagMaterial.GENERIC);
    }

    public void tagVariant(BlockFamily.Variant variant, BlockItemId id, TagMaterial preferredTagMaterial) {
        var isWooden = preferredTagMaterial == TagMaterial.WOODEN;
        var tag = switch (variant) {
            case STAIRS -> isWooden ? BlockItemTags.WOODEN_STAIRS : BlockItemTags.STAIRS;
            case SLAB -> isWooden ? BlockItemTags.WOODEN_SLABS : BlockItemTags.SLABS;
            case WALL -> isWooden ? AmetrinTags.BlockItems.WOODEN_WALLS : BlockItemTags.WALLS;
            case FENCE, CUSTOM_FENCE -> {
                if (isWooden) {
                    yield BlockItemTags.WOODEN_FENCES;
                } else {
                    // c:fences does not include minecraft:fences
                    if (preferredTagMaterial == TagMaterial.NETHER_BRICKS) {
                        tag(Tags.BlockItems.FENCES_NETHER_BRICK).add(id);
                    } else {
                        tag(Tags.BlockItems.FENCES).add(id);
                    }
                    yield BlockItemTags.FENCES;
                }
            }
            case FENCE_GATE, CUSTOM_FENCE_GATE -> {
                if (isWooden) {
                    tag(Tags.BlockItems.FENCE_GATES_WOODEN).add(id);
                    yield BlockItemTags.FENCE_GATES;
                } else {
                    yield Tags.BlockItems.FENCE_GATES;
                }
            }
            case BUTTON -> switch (preferredTagMaterial) {
                case STONE, NETHER_BRICKS -> BlockItemTags.STONE_BUTTONS;
                case WOODEN -> BlockItemTags.WOODEN_BUTTONS;
                default -> BlockItemTags.BUTTONS;
            };
            case PRESSURE_PLATE -> isWooden ? BlockItemTags.WOODEN_PRESSURE_PLATES : null;
            case CARPET -> BlockItemTags.WOOL_CARPETS;
            case DOOR -> isWooden ? BlockItemTags.WOODEN_DOORS : BlockItemTags.DOORS;
            case TRAPDOOR -> isWooden ? BlockItemTags.WOODEN_TRAPDOORS : BlockItemTags.TRAPDOORS;
            case HANGING_SIGN, CUSTOM_HANGING_SIGN -> BlockItemTags.HANGING_SIGNS;
            case LOG, STRIPPED_LOG -> BlockItemTags.LOGS;
            case SIGN -> BlockItemTags.SIGNS;
//            case WALL_HANGING_SIGN, CUSTOM_WALL_HANGING_SIGN -> null;
            default -> null;
        };

        if (tag != null) {
            tag(tag).add(id);
        }
    }
}
