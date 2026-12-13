package com.ametrinstudios.ametrin.data.family;

public enum TagMaterial {
    GENERIC,
    /// prefers the WOOD based tags, otherwise will fall back to [GENERIC]
    WOODEN,
    /// prefers the STONE based tags, otherwise will fall back to [GENERIC] (currently only [net.minecraft.tags.BlockItemTags#STONE_BUTTONS])
    STONE,
    /// prefers the NETHER_BRICK based tags, otherwise will fall back to [STONE] (currently only [net.neoforged.neoforge.common.Tags.BlockItems#FENCES_NETHER_BRICK])
    NETHER_BRICKS
}
