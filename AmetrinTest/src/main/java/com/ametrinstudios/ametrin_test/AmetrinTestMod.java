package com.ametrinstudios.ametrin_test;

import com.ametrinstudios.ametrin_test.data.provider.*;
import com.ametrinstudios.ametrin_test.data.provider.loot.TestBlockLootProvider;
import com.ametrinstudios.ametrin_test.data.provider.loot.TestChestLootProvider;
import com.ametrinstudios.ametrin_test.registry.TestBlocks;
import com.ametrinstudios.ametrin_test.registry.TestItems;
import com.ametrinstudios.ametrin_test.registry.TestPoiTypes;
import com.mojang.logging.LogUtils;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import org.slf4j.Logger;

@Mod(AmetrinTestMod.MOD_ID)
public final class AmetrinTestMod {
    public static final String MOD_ID = "ametrin_test";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AmetrinTestMod(IEventBus modBus) {
        LOGGER.info("---------------------- TEST MOD LOADED ----------------------");

        TestBlocks.REGISTER.register(modBus);
        TestItems.REGISTER.register(modBus);
        TestPoiTypes.REGISTER.register(modBus);

        modBus.addListener(AmetrinTestMod::gatherRegistryEntries);
        modBus.addListener(AmetrinTestMod::gatherServerData);
        modBus.addListener(AmetrinTestMod::gatherClientData);
    }

    public static void gatherRegistryEntries(final GatherDataRegistryEntriesEvent event) {
        event.recipe(TestRecipeProvider::new);
        event.lootTable(
                new LootTableProvider.SubProviderEntry(TestBlockLootProvider::new, LootContextParamSets.BLOCK),
                new LootTableProvider.SubProviderEntry(TestChestLootProvider::new, LootContextParamSets.CHEST)
        );
        event.advancement(TestAdvancementSubProvider::new);
    }

    // Server data uses Client event because I don't need to run them separately
    public static void gatherServerData(GatherDataEvent.Client event) {
        event.addProvider(TestBiomeTagsProvider::new);
        event.addProvider(TestBlockTagsProvider::new);
        event.addProvider(TestItemTagsProvider::new);
    }

    public static void gatherClientData(GatherDataEvent.Client event) {
        event.addProvider(TestModelProvider::new);
        event.addProvider(TestLanguageProvider::new);
    }

    public static Identifier locate(String key) {
        return Identifier.fromNamespaceAndPath(MOD_ID, key);
    }
}