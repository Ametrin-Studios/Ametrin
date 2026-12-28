package com.ametrinstudios.ametrin_test.data.provider.loot;

import com.ametrinstudios.ametrin.data.provider.loot_table.ExtendedLootSubProvider;
import com.ametrinstudios.ametrin_test.AmetrinTestMod;
import com.ametrinstudios.ametrin_test.registry.TestBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.storage.loot.LootTable;

import static com.ametrinstudios.ametrin.data.LootTableProviderHelper.*;
import static net.minecraft.world.level.storage.loot.LootPool.lootPool;
import static net.minecraft.world.level.storage.loot.entries.LootItem.lootTableItem;
import static net.minecraft.world.level.storage.loot.entries.TagEntry.expandTag;
import static net.minecraft.world.level.storage.loot.functions.SetItemCountFunction.setCount;
import static net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.between;
import static net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.exactly;

public final class TestChestLootProvider extends ExtendedLootSubProvider {
    public TestChestLootProvider(Context output) {
        super(output);
    }

    @Override
    public void run() {
        output.accept(ResourceKey.create(Registries.LOOT_TABLE, AmetrinTestMod.locate("chests/test")), LootTable.lootTable()
                .withPool(lootPool().setRolls(between(1, 3))
                        .add(lootTableItem(TestBlocks.TEST_BLOCK.get()).apply(setCount(between(1, 3))))
                        .add(expandTag(items.getOrThrow(ItemTags.SWORDS)).apply(setCount(exactly(2))))
                        .add(potion(Potions.FIRE_RESISTANCE, one()))
                        .add(suspiciousStew(one()))
                )
        );
    }
}
