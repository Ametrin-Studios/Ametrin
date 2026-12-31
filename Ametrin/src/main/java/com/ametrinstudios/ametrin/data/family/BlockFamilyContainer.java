package com.ametrinstudios.ametrin.data.family;

import com.ametrinstudios.ametrin.data.DataProviderExtensions;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

public final class BlockFamilyContainer {
    public final DeferredRegister.Blocks blockRegister;
    public final DeferredRegister.Items itemRegister;
    private final List<DeferredBlockFamily> families = new ArrayList<>();

    public BlockFamilyContainer(DeferredRegister.Blocks blockRegister, DeferredRegister.Items itemRegister) {
        this.blockRegister = blockRegister;
        this.itemRegister = itemRegister;
    }

    public DeferredBlockFamily create(String name, Function<BlockBehaviour.Properties, ? extends Block> factory, Supplier<BlockBehaviour.Properties> properties, UnaryOperator<DeferredBlockFamily.Builder> familyFactory) {
        var block = blockRegister.registerBlock(name, factory, properties);
        itemRegister.registerSimpleBlockItem(block);
        return buildFamily(familyFactory.apply(DeferredBlockFamily.builder(block)));
    }

    public DeferredBlockFamily createForExisting(Block existing, UnaryOperator<DeferredBlockFamily.Builder> familyFactory) {
        return createForExisting(DataProviderExtensions.getBlockResourceKey(existing), familyFactory);
    }

    public DeferredBlockFamily createForExisting(ResourceKey<Block> existing, UnaryOperator<DeferredBlockFamily.Builder> familyFactory) {
        return createForExisting(DeferredBlock.createBlock(existing), familyFactory);
    }

    public DeferredBlockFamily createForExisting(DeferredBlock<? extends Block> existing, UnaryOperator<DeferredBlockFamily.Builder> familyFactory) {
        return buildFamily(familyFactory.apply(DeferredBlockFamily.existing(existing)));
    }

    private DeferredBlockFamily buildFamily(DeferredBlockFamily.Builder builder) {
        var family = builder.build(blockRegister, itemRegister);
        add(family);
        return family;
    }

    public void add(DeferredBlockFamily family) {
        families.add(family);
    }

    public void addToCreativeModeTabs(BuildCreativeModeTabContentsEvent event) {
        values().filter(family -> event.getTabKey() == family.getCreativeModeTabHint()).forEach(family -> family.addToCreativeModeTab(event));
    }

    public Stream<DeferredBlockFamily> values() {
        return families.stream();
    }
}
