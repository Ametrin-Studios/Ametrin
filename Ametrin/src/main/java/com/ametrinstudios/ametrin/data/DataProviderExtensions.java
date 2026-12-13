package com.ametrinstudios.ametrin.data;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.HashSet;

public final class DataProviderExtensions {
    /**
     * blocks containing strings from this list try to use the plank texture in some cases look at the usages to find out where exactly
     */
    private static final HashSet<String> plankIndicators = new HashSet<>();

    // remove in 26.4
    @Deprecated(forRemoval = true)
    public static void addPlankIndicator(String indicator) {
        plankIndicators.add(indicator);
    }

    // remove in 26.4
    @Deprecated(forRemoval = true)
    public static boolean isPlank(String name) {
        for (var indicator : plankIndicators) {
            if (name.contains(indicator)) return true;
        }
        return false;
    }

    // remove in 26.4
    @Deprecated(forRemoval = true)
    public static boolean shouldAppendS(String name) {
        return name.matches(".*brick(?!s).*|.*tile(?!s).*");
    }

    public static boolean isLog(String name) {
        return name.matches(".*(log|stem).*");
    }

    @Deprecated
    public static boolean isWood(String name) {
        return name.matches(".*(wood|hyphae).*");
    }

    // remove in 26.4
    @Deprecated(forRemoval = true)
    public static boolean isWooden(String name) {
        return isLog(name) || isWood(name) || name.contains("plank") || isPlank(name);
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

    // remove in 26.4
    @Deprecated(forRemoval = true)
    public static ResourceKey<Block> getBlockResouceKey(Block block) {
        return BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
    }

    // remove in 26.4
    @Deprecated(forRemoval = true)
    public static BlockItemTagId getColorBlockItemTag(DyeColor color) {
        return Tags.BlockItems.DYED_COLORS.pick(color);
    }

    // remove in 26.4
    @Deprecated(forRemoval = true)
    public static TagKey<Block> getColorBlockTag(DyeColor color) {
        return Tags.BlockItems.DYED_COLORS.pick(color).block();
    }
}
