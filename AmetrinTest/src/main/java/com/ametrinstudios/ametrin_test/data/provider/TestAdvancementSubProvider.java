package com.ametrinstudios.ametrin_test.data.provider;

import com.ametrinstudios.ametrin.data.provider.ExtendedAdvancementSubProvider;
import com.ametrinstudios.ametrin_test.AmetrinTestMod;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;

public final class TestAdvancementSubProvider extends ExtendedAdvancementSubProvider {

    public TestAdvancementSubProvider(BootstrapContext<Advancement> output) {
        super(output, AmetrinTestMod.MOD_ID);
    }

    @Override
    public void generate() {
        var structures = output.lookup(Registries.STRUCTURE);

        var root = builder("test")
                .background(Identifier.withDefaultNamespace("block/mossy_cobblestone"))
                .hideToast().hideInChat()
                .displayItem(Items.MAP)
                .orCriteria()
                .onEnterStructure(structures.getOrThrow(BuiltinStructures.ABANDONED_CAMP_BAMBOO_JUNGLE))
                .save(output);
    }
}
