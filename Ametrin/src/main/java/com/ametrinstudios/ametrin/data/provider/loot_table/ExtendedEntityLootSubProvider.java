package com.ametrinstudios.ametrin.data.provider.loot_table;

import net.minecraft.core.Holder;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;

import java.util.stream.Stream;

public abstract class ExtendedEntityLootSubProvider extends EntityLootSubProvider {
    protected ExtendedEntityLootSubProvider(LootTableSubProvider.Context output) {
        super(FeatureFlags.REGISTRY.allFlags(), output);
    }

    @Override
    protected abstract Stream<Holder.Reference<EntityType<?>>> getKnownEntityTypes();
}
