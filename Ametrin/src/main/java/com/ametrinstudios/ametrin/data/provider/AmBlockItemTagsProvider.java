package com.ametrinstudios.ametrin.data.provider;

import com.ametrinstudios.ametrin.registry.AmetrinTags;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.BlockItemTags;

import java.util.function.Function;

public final class AmBlockItemTagsProvider extends ExtendedBlockItemTagsProvider {
    AmBlockItemTagsProvider(Function<BlockItemTagId, CombinedAppender> tagSupplier) {
        super(tagSupplier);
    }

    @Override
    protected void run() {
        tag(BlockItemTags.WALLS)
                .addOptionalTag(AmetrinTags.BlockItems.WOODEN_WALLS)
        ;
    }
}
