package com.ametrinstudios.ametrin.data.provider;

import com.ametrinstudios.ametrin.Ametrin;
import com.ametrinstudios.ametrin.registry.AmetrinTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.tags.BlockItemTags;

import java.util.concurrent.CompletableFuture;

public final class AmItemTagsProvider extends ExtendedItemTagsProvider{
    public AmItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Ametrin.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        new AmBlockItemTagsProvider(tags -> BlockItemTagsProvider.wrapForItems(tag(tags.item()))).run();
        tag(BlockItemTags.WALLS.item())
                .addOptionalTag(AmetrinTags.BlockItems.WOODEN_WALLS.item())
        ;
    }
}
