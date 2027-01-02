package com.ametrinstudios.ametrin.mixin;

import com.ametrinstudios.ametrin.util.mixin.IExtendedBlockModelGenerators;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;

import java.util.function.Function;

@Mixin(BlockModelGenerators.class)
public abstract class MixinBlockModelGenerators implements IExtendedBlockModelGenerators {
    @Override
    public BlockModelGenerators.BlockFamilyProvider family(Block fullBlock, Function<Block, TexturedModel> model) {
        return ((BlockModelGenerators) (Object) this).family(fullBlock, model.apply(fullBlock));
    }

    @Override
    public BlockModelGenerators.BlockFamilyProvider familyWithExistingFullBlock(Block fullBlock, Function<Block, TextureMapping> mapping) {
        return ((BlockModelGenerators) (Object) this).familyWithExistingFullBlock(fullBlock, mapping.apply(fullBlock));
    }
}
