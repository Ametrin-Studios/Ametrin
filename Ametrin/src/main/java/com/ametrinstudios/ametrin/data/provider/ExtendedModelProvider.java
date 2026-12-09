package com.ametrinstudios.ametrin.data.provider;

import com.ametrinstudios.ametrin.Ametrin;
import com.ametrinstudios.ametrin.data.family.DeferredBlockFamily;
import com.ametrinstudios.ametrin.world.block.CustomHeadBlock;
import com.ametrinstudios.ametrin.world.block.CustomWallHeadBlock;
import com.mojang.math.Quadrant;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.HashMap;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

public abstract class ExtendedModelProvider extends ModelProvider {
    public static final ModelTemplate WALL_HEAD = new ModelTemplate(Optional.of(Ametrin.locate("block/head/wall")), Optional.empty(), TextureSlot.TEXTURE);
    public static final ModelTemplate HEAD_0 = new ModelTemplate(Optional.of(Ametrin.locate("block/head/0")), Optional.empty(), TextureSlot.TEXTURE);
    public static final ModelTemplate HEAD_1 = new ModelTemplate(Optional.of(Ametrin.locate("block/head/1")), Optional.empty(), TextureSlot.TEXTURE);
    public static final ModelTemplate HEAD_2 = new ModelTemplate(Optional.of(Ametrin.locate("block/head/2")), Optional.empty(), TextureSlot.TEXTURE);
    public static final ModelTemplate HEAD_3 = new ModelTemplate(Optional.of(Ametrin.locate("block/head/3")), Optional.empty(), TextureSlot.TEXTURE);
    public static final ModelTemplate WALL_HEAD_CUTOUT = new ModelTemplate(Optional.of(Ametrin.locate("block/head/cutout/wall")), Optional.empty(), TextureSlot.TEXTURE);
    public static final ModelTemplate HEAD_0_CUTOUT = new ModelTemplate(Optional.of(Ametrin.locate("block/head/cutout/0")), Optional.empty(), TextureSlot.TEXTURE);
    public static final ModelTemplate HEAD_1_CUTOUT = new ModelTemplate(Optional.of(Ametrin.locate("block/head/cutout/1")), Optional.empty(), TextureSlot.TEXTURE);
    public static final ModelTemplate HEAD_2_CUTOUT = new ModelTemplate(Optional.of(Ametrin.locate("block/head/cutout/2")), Optional.empty(), TextureSlot.TEXTURE);
    public static final ModelTemplate HEAD_3_CUTOUT = new ModelTemplate(Optional.of(Ametrin.locate("block/head/cutout/3")), Optional.empty(), TextureSlot.TEXTURE);

    public static final TextureSlot TEXTURE_SLOT_PORTAL = TextureSlot.create("portal", TextureSlot.TEXTURE);
    public static final ModelTemplate PORTAL_NS = new ModelTemplate(Optional.of(Identifier.withDefaultNamespace("block/nether_portal_ns")), Optional.empty(), TEXTURE_SLOT_PORTAL, TextureSlot.PARTICLE);
    public static final ModelTemplate PORTAL_EW = new ModelTemplate(Optional.of(Identifier.withDefaultNamespace("block/nether_portal_ew")), Optional.empty(), TEXTURE_SLOT_PORTAL, TextureSlot.PARTICLE);

    static {
        BlockModelGenerators.SHAPE_CONSUMERS = new HashMap<>(BlockModelGenerators.SHAPE_CONSUMERS);
        BlockModelGenerators.SHAPE_CONSUMERS.put(BlockFamily.Variant.SLAB, ExtendedModelProvider::slabOverwrite);
    }

    public ExtendedModelProvider(PackOutput output, String modId) {
        super(output, modId);
    }

    @Override
    protected abstract void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels);

    public void createForEnabledFamilies(BlockModelGenerators blockModels, Stream<DeferredBlockFamily> families) {
        families.filter(DeferredBlockFamily::shouldGenerateModel).forEach(family -> {
            try {
                createForFamily(blockModels, family);

            } catch (Exception e) {
                throw new RuntimeException("Failed generating block models for: " + family.baseBlock().key().identifier(), e);
            }
        });
    }

    public void createForFamily(BlockModelGenerators blockModels, DeferredBlockFamily family) {
        final var texturedModel = BlockModelGenerators.TEXTURED_MODELS.getOrDefault(family.baseBlock().get(), TexturedModel.CUBE.get(family.baseBlock().get()));
        createForFamily(blockModels, family, texturedModel);
    }

    public void createForFamily(BlockModelGenerators blockModels, DeferredBlockFamily family, TexturedModel texturedModel) {
        if (family.shouldGenerateForBase()) {
            blockModels.family(family.baseBlock().get(), texturedModel).generateFor(family.toVanilla());
        } else {
            blockModels.familyWithExistingFullBlock(family.baseBlock().get(), texturedModel.getMapping()).generateFor(family.toVanilla());
        }
    }

    public void createForFamily(BlockModelGenerators blockModels, DeferredBlockFamily family, Function<Block, TextureMapping> textureMapping) {
        createForFamily(blockModels, family, textureMapping.apply(family.baseBlock().get()));
    }

    public void createForFamily(BlockModelGenerators blockModels, DeferredBlockFamily family, TextureMapping textureMapping) {
        if (family.shouldGenerateForBase()) {
            blockModels.family(family.baseBlock().get(), new TexturedModel(textureMapping, ModelTemplates.CUBE)).generateFor(family.toVanilla());
        } else {
            blockModels.familyWithExistingFullBlock(family.baseBlock().get(), textureMapping).generateFor(family.toVanilla());
        }
    }

    /**
     * create a custom head model<br>
     * assumes all textures are opaque, there are no texture on the inside of the head
     */
    public final void createCustomHead(BlockModelGenerators blockModels, Block head, Block wallHead) {
        createCustomHeadImpl(blockModels, head, wallHead, WALL_HEAD, HEAD_0, HEAD_1, HEAD_2, HEAD_3);
    }

    /**
     * create a custom head model<br>
     * mirrors outside textures to the inside so the player can look inside
     */
    public final void createCustomHeadCutout(BlockModelGenerators blockModels, Block head, Block wallHead) {
        createCustomHeadImpl(blockModels, head, wallHead, WALL_HEAD_CUTOUT, HEAD_0_CUTOUT, HEAD_1_CUTOUT, HEAD_2_CUTOUT, HEAD_3_CUTOUT);
    }

    private static void createCustomHeadImpl(BlockModelGenerators blockModels, Block head, Block wallHead, ModelTemplate wall, ModelTemplate m0, ModelTemplate m1, ModelTemplate m2, ModelTemplate m3) {
        var mapping = TextureMapping.defaultTexture(head);

        var wallModel = wall.create(wallHead, mapping, blockModels.modelOutput);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(wallHead)
                .with(PropertyDispatch.initial(CustomWallHeadBlock.FACING)
                        .select(Direction.NORTH, BlockModelGenerators.plainVariant(wallModel))
                        .select(Direction.EAST, BlockModelGenerators.plainVariant(wallModel).with(VariantMutator.Y_ROT.withValue(Quadrant.R90)))
                        .select(Direction.SOUTH, BlockModelGenerators.plainVariant(wallModel).with(VariantMutator.Y_ROT.withValue(Quadrant.R180)))
                        .select(Direction.WEST, BlockModelGenerators.plainVariant(wallModel).with(VariantMutator.Y_ROT.withValue(Quadrant.R270)))
                ));

        var groundState = PropertyDispatch.initial(CustomHeadBlock.ROTATION);

        var model0 = m0.createWithSuffix(head, "/0", mapping, blockModels.modelOutput);
        var model1 = m1.createWithSuffix(head, "/1", mapping, blockModels.modelOutput);
        var model2 = m2.createWithSuffix(head, "/2", mapping, blockModels.modelOutput);
        var model3 = m3.createWithSuffix(head, "/3", mapping, blockModels.modelOutput);

        for (var i = 0; i < 4; i++) {
            var rotation = switch (i) {
                case 1 -> Quadrant.R90;
                case 2 -> Quadrant.R180;
                case 3 -> Quadrant.R270;
                default -> Quadrant.R0;
            };

            groundState
                    .select(i * 4, BlockModelGenerators.plainVariant(model0).with(VariantMutator.Y_ROT.withValue(rotation)))
                    .select(i * 4 + 1, BlockModelGenerators.plainVariant(model1).with(VariantMutator.Y_ROT.withValue(rotation)))
                    .select(i * 4 + 2, BlockModelGenerators.plainVariant(model2).with(VariantMutator.Y_ROT.withValue(rotation)))
                    .select(i * 4 + 3, BlockModelGenerators.plainVariant(model3).with(VariantMutator.Y_ROT.withValue(rotation)));
        }

        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(head).with(groundState));

        blockModels.registerSimpleItemModel(head.asItem(), model0);
    }

    public final void createPlanePortalBlock(BlockModelGenerators blockModels, Block portal) {
        var texture = new Material(ModelLocationUtils.getModelLocation(portal));
        var mapping = new TextureMapping().put(TextureSlot.PARTICLE, texture).put(TEXTURE_SLOT_PORTAL, texture);
        var ns = PORTAL_NS.create(texture.sprite().withSuffix("_ns"), mapping, blockModels.modelOutput);
        var ew = PORTAL_EW.create(texture.sprite().withSuffix("_ew"), mapping, blockModels.modelOutput);
        blockModels.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(portal)
                        .with(PropertyDispatch.initial(BlockStateProperties.HORIZONTAL_AXIS)
                                .select(Direction.Axis.X, BlockModelGenerators.plainVariant(ns))
                                .select(Direction.Axis.Z, BlockModelGenerators.plainVariant(ew))
                        )
        );
    }

    public void createAgeableBushBlockWithEarlySweetBerryStages(BlockModelGenerators blockModels, Block block) {
        final var model = ModelTemplates.CROSS;

        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
                .with(PropertyDispatch.initial(BlockStateProperties.AGE_3)
                        .generate(value -> BlockModelGenerators.plainVariant(value > 2
                                        ? blockModels.createSuffixedVariant(block, "/stage" + value, model, TextureMapping::cross)
                                        : model.createWithSuffix(block, "/stage" + value, TextureMapping.cross(TextureMapping.getBlockTexture(Blocks.SWEET_BERRY_BUSH, "_stage" + value)), blockModels.modelOutput)
                                )
                        )
                )
        );
    }

    public static void slabOverwrite(BlockModelGenerators.BlockFamilyProvider provider, Block slab) {
        if (slab.defaultBlockState().hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
            horizontalAxisAlignedSlab(provider.blockModels(), provider, slab);
        } else if (slab.defaultBlockState().hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            horizontalRotatedSlab(provider.blockModels(), provider, slab);
        } else {
            provider.slab(slab);
        }
    }

    public static void horizontalAxisAlignedSlab(BlockModelGenerators blockModels, BlockModelGenerators.BlockFamilyProvider provider, Block slab) {
        if (provider.fullBlock == null) {
            throw new IllegalStateException("Full block not generated yet");
        }

        var bottom = provider.getOrCreateModel(ModelTemplates.SLAB_BOTTOM, slab);
        var top = BlockModelGenerators.plainVariant(provider.getOrCreateModel(ModelTemplates.SLAB_TOP, slab));
        blockModels.blockStateOutput
                .accept(createHorizontalAxisAlignedSlab(slab, BlockModelGenerators.plainVariant(bottom), top, BlockModelGenerators.variant(provider.fullBlock)));
        blockModels.registerSimpleItemModel(slab, bottom);
    }

    public static void horizontalRotatedSlab(BlockModelGenerators blockModels, BlockModelGenerators.BlockFamilyProvider provider, Block slab) {
        if (provider.fullBlock == null) {
            throw new IllegalStateException("Full block not generated yet");
        }

        var bottom = provider.getOrCreateModel(ModelTemplates.SLAB_BOTTOM, slab);
        var top = BlockModelGenerators.plainVariant(provider.getOrCreateModel(ModelTemplates.SLAB_TOP, slab));
        blockModels.blockStateOutput
                .accept(createHorizontalRotatedSlab(slab, BlockModelGenerators.plainVariant(bottom), top, BlockModelGenerators.variant(provider.fullBlock)));
        blockModels.registerSimpleItemModel(slab, bottom);
    }

    public static BlockModelDefinitionGenerator createHorizontalAxisAlignedSlab(Block block, MultiVariant bottom, MultiVariant top, MultiVariant full) {
        return ((MultiVariantGenerator) BlockModelGenerators.createSlab(block, bottom, top, full)).with(
                PropertyDispatch.modify(BlockStateProperties.HORIZONTAL_AXIS)
                        .select(Direction.Axis.X, BlockModelGenerators.NOP)
                        .select(Direction.Axis.Z, BlockModelGenerators.Y_ROT_90)
        );
    }

    public static BlockModelDefinitionGenerator createHorizontalRotatedSlab(Block block, MultiVariant bottom, MultiVariant top, MultiVariant full) {
        return ((MultiVariantGenerator) BlockModelGenerators.createSlab(block, bottom, top, full)).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING);
    }

    public static TextureMapping logTextureMapping(Block log) {
        var texture = TextureMapping.getBlockTexture(log);
        var texture_top = TextureMapping.getBlockTexture(log, "_top");
        return new TextureMapping()
                .put(TextureSlot.SIDE, texture)
                .put(TextureSlot.END, texture_top)
                .put(TextureSlot.PARTICLE, texture)
                .put(TextureSlot.WALL, texture)
                .put(TextureSlot.TEXTURE, texture);
    }
}
