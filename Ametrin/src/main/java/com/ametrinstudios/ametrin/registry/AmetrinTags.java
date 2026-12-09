package com.ametrinstudios.ametrin.registry;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockItemTagId;

public final class AmetrinTags {
    public static final class BlockItems {
        public static final BlockItemTagId WOODEN_WALLS = common("walls/wooden");

        private static BlockItemTagId common(String name) {
            return BlockItemTagId.create(Identifier.fromNamespaceAndPath("c", name), Identifier.fromNamespaceAndPath("c", name));
        }
    }
}
