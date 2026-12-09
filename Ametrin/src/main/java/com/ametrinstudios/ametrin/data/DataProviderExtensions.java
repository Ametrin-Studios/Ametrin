package com.ametrinstudios.ametrin.data;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

public final class DataProviderExtensions {
    @Deprecated
    public static boolean isLog(String name) {
        return name.matches(".*(log|stem).*");
    }

    @Deprecated
    public static boolean isWood(String name) {
        return name.matches(".*(wood|hyphae).*");
    }

    public static String getItemName(Item item) {
        return getItemKey(item).getPath();
    }

    public static String getBlockName(Block block) {
        return getBlockKey(block).getPath();
    }

    public static Identifier getItemKey(Item item) {
        return getItemResourceKey(item).identifier();
    }

    public static Identifier getBlockKey(Block block) {
        return getBlockResourceKey(block).identifier();
    }

    public static BlockItemId getBlockItemId(DeferredBlock<? extends Block> blockItem) {
        return new BlockItemId(blockItem.key(), getItemResourceKey(blockItem.asItem()));
    }

    public static BlockItemId getBlockItemId(Block blockItem) {
        return new BlockItemId(getBlockResourceKey(blockItem), getItemResourceKey(blockItem));
    }

    public static ResourceKey<Item> getItemResourceKey(Item item) {
        return BuiltInRegistries.ITEM.getResourceKey(item).orElseThrow();
    }

    public static ResourceKey<Item> getItemResourceKey(ItemLike item) {
        return getItemResourceKey(item.asItem());
    }

    public static ResourceKey<Block> getBlockResourceKey(Block block) {
        return BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
    }
}
