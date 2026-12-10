package com.ametrinstudios.ametrin.data.provider;

import com.ametrinstudios.ametrin.data.ItemTagProviderRule;
import com.ametrinstudios.ametrin.data.family.DeferredBlockFamily;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

import static com.ametrinstudios.ametrin.data.DataProviderExtensions.getItemResourceKey;

public abstract class ExtendedItemTagsProvider extends ItemTagsProvider {
    @Deprecated
    private final List<ResourceKey<Item>> excludedItems = new ArrayList<>();
    @Deprecated
    private final List<ItemTagProviderRule> itemTagProviderRules = new ArrayList<>();

    public ExtendedItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, String modId) {
        super(output, lookupProvider, modId);
    }

    {
        registerRule((item, name) -> {
            if (item.get() instanceof BoatItem) {
                if (name.contains("chest")) {
                    tag(ItemTags.CHEST_BOATS).add(item.key());
                } else {
                    tag(ItemTags.BOATS).add(item.key());
                }
            }
        });
    }

    @Override
    protected abstract void addTags(HolderLookup.Provider provider);

    protected void runRules(DeferredRegister.Items register) {
        runRules(register.getEntries().stream());
    }

    @Deprecated
    protected void excludeItem(ResourceKey<Item> item) {
        excludedItems.add(item);
    }
    @Deprecated
    protected void registerRule(ItemTagProviderRule rule) {
        itemTagProviderRules.add(rule);
    }

    protected void runRules(Stream<DeferredHolder<Item, ? extends Item>> items) {
        items.forEach(holder -> {
            if (excludedItems.contains(holder.key())) return;
            final var name = holder.key().identifier().getPath();

            for (var rule : itemTagProviderRules) {
                rule.run(holder, name);
            }
        });
    }

    public void tagEnabledBlockFamilies(Stream<DeferredBlockFamily> families) {
        families.filter(DeferredBlockFamily::shouldGenerateTags).forEach(this::tagBlockFamily);
    }

    public void tagBlockFamily(DeferredBlockFamily family) {
        if (family.shouldGenerateForBase()) {
            for (var tag : family.getAdditionalItemTags()) {
                tag(tag).add(getItemResourceKey(family.baseBlock()));
            }
        }

        family.set().variants().forEach((variant, block) -> {
            for (var tag : family.getAdditionalItemTags()) {
                tag(tag).add(getItemResourceKey(block));
            }
//            tagVariant(variant, block.key(), family.getPreferredTagMaterial());
        });
    }
}
