package com.ametrinstudios.ametrin.data.provider;

import com.ametrinstudios.ametrin.Ametrin;
import com.ametrinstudios.ametrin.registry.AmetrinTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.tags.BlockItemTags;

import java.util.concurrent.CompletableFuture;

public final class AmBlockTagsProvider extends ExtendedBlockTagsProvider {
    public AmBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Ametrin.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        new AmBlockItemTagsProvider(tags -> BlockItemTagsProvider.wrapForBlocks(tag(tags.block()))).run();
        tag(BlockItemTags.WALLS.block())
                .addOptionalTag(AmetrinTags.BlockItems.WOODEN_WALLS.block())
        ;
    }
}
