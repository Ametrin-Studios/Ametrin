package com.ametrinstudios.ametrin.data.family;

import com.ametrinstudios.ametrin.world.block.HorizontalAxisAlignedSlabBlock;
import com.ametrinstudios.ametrin.world.block.HorizontalRotatedSlabBlock;
import com.ametrinstudios.ametrin.world.block.helper.BlockRegisterHelper;
import net.minecraft.data.BlockFamily;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;

@FunctionalInterface
public interface FamilyPart {
    void register(Context context);

    Simple<StairBlock> STAIRS = new Simple<>(BlockFamily.Variant.STAIRS, "_stairs", (block, properties) -> new StairBlock(block.defaultBlockState(), properties), BlockRegisterHelper::stairProperties, Optional.of(UnaryOperator.identity()));
    Simple<SlabBlock> SLAB = new Simple<>(BlockFamily.Variant.SLAB, "_slab", (block, properties) -> new SlabBlock(properties), BlockRegisterHelper::slabProperties, Optional.of(UnaryOperator.identity()));
    Simple<SlabBlock> HORIZONTAL_AXIS_ALIGNED_SLAB = FamilyPart.SLAB.factory((block, properties) -> new HorizontalAxisAlignedSlabBlock(properties));
    Simple<SlabBlock> HORIZONTAL_ROTATED_SLAB = FamilyPart.SLAB.factory((block, properties) -> new HorizontalRotatedSlabBlock(properties));
    Simple<WallBlock> WALL = new Simple<>(BlockFamily.Variant.WALL, "_wall", (block, properties) -> new WallBlock(properties), BlockRegisterHelper::wallProperties, Optional.of(UnaryOperator.identity()));
    Simple<FenceBlock> FENCE = new Simple<>(BlockFamily.Variant.FENCE, "_fence", (block, properties) -> new FenceBlock(properties), BlockRegisterHelper::fenceProperties, Optional.of(UnaryOperator.identity()));

    static Simple<ButtonBlock> woodenButton(BlockSetType blockSetType) {
        return button(blockSetType, BlockRegisterHelper.WOOD_BUTTON_TICKS_PRESSED);
    }

    static Simple<ButtonBlock> stoneButton(BlockSetType blockSetType) {
        return button(blockSetType, BlockRegisterHelper.STONE_BUTTON_TICKS_PRESSED);
    }

    static Simple<ButtonBlock> button(BlockSetType blockSetType, int ticksToStayPressed) {
        return new Simple<>(BlockFamily.Variant.BUTTON, "_fence_gate", (block_, properties) -> new ButtonBlock(blockSetType, ticksToStayPressed, properties), _ -> BlockRegisterHelper.buttonProperties(), Optional.of(UnaryOperator.identity()));
    }

    static Simple<FenceGateBlock> fenceGate(WoodType woodType) {
        return new Simple<>(BlockFamily.Variant.FENCE_GATE, "_fence_gate", (block, properties) -> new FenceGateBlock(woodType, properties), BlockRegisterHelper::fenceGateProperties, Optional.of(UnaryOperator.identity()));
    }

    static FamilyPart existing(BlockFamily.Variant variant, DeferredBlock<? extends Block> block) {
        return context -> context.put(variant, block);
    }

    final class Context {
        private final String nameStem;
        private final DeferredBlock<? extends Block> base;
        private final Map<BlockFamily.Variant, DeferredBlock<? extends Block>> variants;
        private final DeferredRegister.Blocks blockRegister;
        private final DeferredRegister.Items itemRegister;

        public Context(String nameStem, DeferredBlock<? extends Block> base, Map<BlockFamily.Variant, DeferredBlock<? extends Block>> variants, DeferredRegister.Blocks blockRegister, DeferredRegister.Items itemRegister) {
            this.nameStem = nameStem;
            this.base = base;
            this.variants = variants;
            this.blockRegister = blockRegister;
            this.itemRegister = itemRegister;
        }

        public String nameStem() {
            return nameStem;
        }

        public DeferredBlock<? extends Block> base() {
            return base;
        }

        public DeferredRegister.Blocks blockRegister() {
            return blockRegister;
        }

        public DeferredRegister.Items itemRegister() {
            return itemRegister;
        }

        public void put(BlockFamily.Variant variant, DeferredBlock<? extends Block> block) {
            if (variants.putIfAbsent(variant, block) != null) {
                throw new IllegalStateException("Duplicate variant " + variant + " in family " + nameStem);
            }
        }
    }

    record Simple<B extends Block>(BlockFamily.Variant variant, String suffix,
                                   BiFunction<Block, BlockBehaviour.Properties, B> factory,
                                   Function<Block, BlockBehaviour.Properties> properties,
                                   Optional<UnaryOperator<Item.Properties>> itemProperties) implements FamilyPart {

        public <R extends Block> Simple<R> factory(BiFunction<Block, BlockBehaviour.Properties, R> factory) {
            return new Simple<>(variant, suffix, factory, properties, itemProperties);
        }

        public Simple<B> modifyProperties(UnaryOperator<BlockBehaviour.Properties> properties) {
            return new Simple<>(variant, suffix, factory, (block) -> properties.apply(this.properties.apply(block)), itemProperties);
        }

        public Simple<B> modifyProperties(BiFunction<Block, BlockBehaviour.Properties, BlockBehaviour.Properties> properties) {
            return new Simple<>(variant, suffix, factory, (block) -> properties.apply(block, this.properties.apply(block)), itemProperties);
        }

        public Simple<B> item() {
            return new Simple<>(variant, suffix, factory, properties, Optional.of(UnaryOperator.identity()));
        }

        public Simple<B> item(UnaryOperator<Item.Properties> itemProperties) {
            return new Simple<>(variant, suffix, factory, properties, Optional.of(itemProperties));
        }

        public Simple<B> noItem() {
            return new Simple<>(variant, suffix, factory, properties, Optional.empty());
        }

        @Override
        public void register(Context context) {
            var block = context.blockRegister().registerBlock(context.nameStem() + suffix, properties -> factory().apply(context.base().get(), properties), () -> properties.apply(context.base().get()));
            itemProperties.ifPresent(itemProperties -> context.itemRegister().registerSimpleBlockItem(block, itemProperties));
            context.put(variant, block);
        }
    }


}
