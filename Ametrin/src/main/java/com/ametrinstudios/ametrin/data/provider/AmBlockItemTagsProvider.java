package com.ametrinstudios.ametrin.data.provider;

import net.minecraft.tags.BlockItemTagId;

import java.util.function.Function;

public final class AmBlockItemTagsProvider extends ExtendedBlockItemTagsProvider {
    AmBlockItemTagsProvider(Function<BlockItemTagId, CombinedAppender> tagSupplier) {
        super(tagSupplier);
    }

    @Override
    protected void run() {

    }
}
