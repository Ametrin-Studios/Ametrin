package com.ametrinstudios.ametrin.data.provider;

import com.ametrinstudios.ametrin.data.family.DeferredBlockFamily;
import com.google.common.collect.ImmutableMap;
import com.mojang.logging.LogUtils;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.recipes.*;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@SuppressWarnings("unused")
public abstract class ExtendedRecipeProvider extends RecipeProvider {
    public static final float DEFAULT_SMELTING_XP = 0.1f;
    public static final int DEFAULT_SMELTING_TIME = 200;

    protected static final Logger LOGGER = LogUtils.getLogger();
    protected Set<Identifier> knownRecipes = new HashSet<>();
    protected static final FeatureFlagSet DEFAULT_FEATURE_FLAG_SET = FeatureFlagSet.of(FeatureFlags.VANILLA);

    private static final Map<BlockFamily.Variant, RecipeProvider.FamilyStonecutterRecipeProvider> STONECUTTER_RECIPE_BUILDERS = ImmutableMap.<BlockFamily.Variant, RecipeProvider.FamilyStonecutterRecipeProvider>builder()
            .put(BlockFamily.Variant.SLAB, (context, result, material) -> ((ExtendedRecipeProvider) context).stonecutting(RecipeCategory.BUILDING_BLOCKS, result, material, 2))
            .put(BlockFamily.Variant.STAIRS, (context, result, material) -> ((ExtendedRecipeProvider) context).stonecutting(RecipeCategory.BUILDING_BLOCKS, result, material, 1))
            .put(BlockFamily.Variant.BRICKS, (context, result, material) -> ((ExtendedRecipeProvider) context).stonecutting(RecipeCategory.BUILDING_BLOCKS, result, material, 1))
            .put(BlockFamily.Variant.WALL, (context, result, material) -> ((ExtendedRecipeProvider) context).stonecutting(RecipeCategory.DECORATIONS, result, material, 1))
            .put(BlockFamily.Variant.CHISELED, (context, result, material) -> ((ExtendedRecipeProvider) context).stonecutting(RecipeCategory.BUILDING_BLOCKS, result, material, 1))
            .put(BlockFamily.Variant.POLISHED, (context, result, material) -> ((ExtendedRecipeProvider) context).stonecutting(RecipeCategory.BUILDING_BLOCKS, result, material, 1))
            .put(BlockFamily.Variant.CUT, (context, result, material) -> ((ExtendedRecipeProvider) context).stonecutting(RecipeCategory.BUILDING_BLOCKS, result, material, 1))
            .put(BlockFamily.Variant.TILES, (context, result, material) -> ((ExtendedRecipeProvider) context).stonecutting(RecipeCategory.BUILDING_BLOCKS, result, material, 1))
            .put(BlockFamily.Variant.PILLAR, (context, result, material) -> ((ExtendedRecipeProvider) context).stonecutting(RecipeCategory.BUILDING_BLOCKS, result, material, 1))
            .put(BlockFamily.Variant.COBBLED, (context, result, material) -> ((ExtendedRecipeProvider) context).stonecutting(RecipeCategory.BUILDING_BLOCKS, result, material, 1))
            .put(BlockFamily.Variant.BUTTON, (context, result, material) -> ((ExtendedRecipeProvider) context).stonecutting(RecipeCategory.REDSTONE, result, material, 1))
            .build();

    protected String modId;
    protected final Map<Block, BlockFamily> knownBlockFamilies;

    public ExtendedRecipeProvider(String modId, BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput, Stream<BlockFamily> knownBlockFamilies) {
        this(modId, recipeOutput, advancementOutput, knownBlockFamilies.collect(Collectors.toMap(BlockFamily::getBaseBlock, Function.identity())));
    }

    public ExtendedRecipeProvider(String modId, BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput, Map<Block, BlockFamily> knownBlockFamilies) {
        super(recipeOutput, advancementOutput);
        this.modId = modId;
        this.knownBlockFamilies = knownBlockFamilies;
        this.output = new RecipeOutput() {
            @Override
            public void accept(ResourceKey<Recipe<?>> id, Recipe<?> recipe, @Nullable AdvancementHolder advancementHolder, net.neoforged.neoforge.common.conditions.ICondition... conditions) {
                recipeOutput.register(id, recipe, conditions);
                knownRecipes.add(id.identifier());
                if (advancementHolder != null) {
                    this.acceptAdvancement(advancementHolder, conditions);
                }
            }

            private void acceptAdvancement(AdvancementHolder advancementHolder) {
                this.acceptAdvancement(advancementHolder, new net.neoforged.neoforge.common.conditions.ICondition[0]);
            }

            private void acceptAdvancement(AdvancementHolder advancementHolder, net.neoforged.neoforge.common.conditions.ICondition... conditions) {
                advancementHolder.register(advancementOutput, conditions);
            }

            @Override
            public Advancement.Builder advancement() {
                return Advancement.Builder.recipeAdvancement().parent(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT);
            }

            @Override
            public <S> HolderGetter<S> lookup(ResourceKey<? extends Registry<? extends S>> key) {
                return recipeOutput.lookup(key);
            }

            @Deprecated
            @Override
            public <S> Stream<Holder.Reference<S>> listContextElements(ResourceKey<? extends Registry<? extends S>> key) {
                return recipeOutput.listContextElements(key);
            }
        };
    }

    @Override
    protected abstract void buildRecipes();

    protected void stairs(ItemLike stair, ItemLike material, boolean hasStonecutting) {
        stairBuilder(stair, Ingredient.of(material)).unlockedBy(getHasName(material), has(material)).save(output, recipeID(stair, material));
        if (hasStonecutting) {
            stonecutting(RecipeCategory.BUILDING_BLOCKS, stair, material, 1);
        }
    }

    protected void stairs(ItemLike stair, ItemLike material, ItemLike... additionalStonecuttingMaterials) {
        stairs(stair, material, true);
        for (var mat : additionalStonecuttingMaterials) {
            stonecutting(RecipeCategory.BUILDING_BLOCKS, stair, mat, 1);
        }
    }

    protected void slab(ItemLike slab, ItemLike material, boolean hasStonecutting) {
        slabBuilder(RecipeCategory.BUILDING_BLOCKS, slab, Ingredient.of(material)).unlockedBy(getHasName(material), has(material)).save(output, recipeID(slab, material));
        if (hasStonecutting) {
            stonecutting(RecipeCategory.BUILDING_BLOCKS, slab, material, 2);
        }
    }

    protected void slab(ItemLike slab, ItemLike material, ItemLike... additionalStonecuttingMaterials) {
        slab(slab, material, true);
        for (ItemLike mat : additionalStonecuttingMaterials) {
            stonecutting(RecipeCategory.BUILDING_BLOCKS, slab, mat, getItemName(mat).contains("slab") ? 1 : 2);
        }
    }

    protected void wall(ItemLike wall, ItemLike material, boolean hasStonecutting) {
        wallBuilder(RecipeCategory.DECORATIONS, wall, Ingredient.of(material)).unlockedBy(getHasName(material), has(material)).save(output, recipeID(wall, material));
        if (hasStonecutting) {
            stonecutting(RecipeCategory.DECORATIONS, wall, material, 1);
        }
    }

    protected void wall(ItemLike wall, ItemLike material, ItemLike... additionalStonecuttingMaterials) {
        wall(wall, material, true);
        for (var mat : additionalStonecuttingMaterials) {
            stonecutting(RecipeCategory.DECORATIONS, wall, mat, 1);
        }
    }

    protected void button(ItemLike button, ItemLike material, boolean hasStonecutting) {
        buttonBuilder(button, Ingredient.of(material)).unlockedBy(getHasName(material), has(material)).save(output, recipeID(button, material));
        if (hasStonecutting) {
            stonecutting(RecipeCategory.REDSTONE, button, material, 1);
        }
    }

    protected void button(ItemLike button, ItemLike material, ItemLike... additionalStonecuttingMaterials) {
        button(button, material, true);
        for (var item : additionalStonecuttingMaterials) {
            stonecutting(RecipeCategory.REDSTONE, button, item, 1);
        }
    }

    protected void chiseled(ItemLike chiseled, ItemLike material, boolean hasStonecutting) {
        chiseledBuilder(RecipeCategory.BUILDING_BLOCKS, chiseled, Ingredient.of(material)).unlockedBy(getHasName(material), has(material)).save(output, recipeID(chiseled, material));
        if (hasStonecutting) {
            stonecutting(RecipeCategory.BUILDING_BLOCKS, chiseled, material, 1);
        }
    }

    protected void fence(ItemLike fence, ItemLike material) {
        fence(fence, 3, material, Items.STICK);
    }

    protected void netherFence(ItemLike fence, ItemLike material) {
        fence(fence, 6, material, Items.NETHER_BRICK);
    }

    protected void fence(ItemLike fence, int count, ItemLike material, ItemLike stick) {
        shaped(RecipeCategory.DECORATIONS, fence, count).define('W', material).define('#', stick).pattern("W#W").pattern("W#W").unlockedBy(getHasName(material), has(material)).save(output, recipeID(fence, material));
    }

    protected void fenceGate(ItemLike fenceGate, ItemLike material) {
        fenceGate(fenceGate, material, Items.STICK);
    }

    protected void netherFenceGate(ItemLike fenceGate, ItemLike material) {
        fenceGate(fenceGate, material, Items.NETHER_BRICK);
    }

    protected void fenceGate(ItemLike fenceGate, ItemLike material, ItemLike stick) {
        shaped(RecipeCategory.REDSTONE, fenceGate).define('#', stick).define('W', material).pattern("#W#").pattern("#W#").unlockedBy(getHasName(material), has(material)).save(output, recipeID(fenceGate, material));
    }

    protected void door(ItemLike door, ItemLike material) {
        doorBuilder(door, Ingredient.of(material)).unlockedBy(getHasName(material), has(material)).save(output, recipeID(door, material));
    }

    protected void trapdoor(ItemLike trapdoor, ItemLike material) {
        trapdoorBuilder(trapdoor, Ingredient.of(material)).unlockedBy(getHasName(material), has(material)).save(output, recipeID(trapdoor, material));
    }

    protected void torch(ItemLike torch, ItemLike flammable) {
        shaped(RecipeCategory.DECORATIONS, torch)
                .define('#', flammable)
                .define('|', Items.STICK)
                .pattern("#")
                .pattern("|")
                .unlockedBy(getHasName(flammable), has(flammable))
                .save(output, recipeID(torch, flammable));
    }

    protected void torch(ItemLike torch, TagKey<Item> flammable) {
        shaped(RecipeCategory.DECORATIONS, torch)
                .define('#', flammable)
                .define('|', Items.STICK)
                .pattern("#")
                .pattern("|")
                .unlockedBy(getHasName(flammable), has(flammable))
                .save(output, recipeID(torch, flammable));
    }

    protected void campfire(ItemLike campfire, ItemLike flammable) {
        shaped(RecipeCategory.DECORATIONS, campfire)
                .define('|', Items.STICK)
                .define('#', flammable)
                .define('O', ItemTags.LOGS_THAT_BURN)
                .pattern(" | ")
                .pattern("|#|")
                .pattern("OOO")
                .unlockedBy(getHasName(flammable), has(flammable))
                .save(output, recipeID(campfire, flammable));
    }

    protected void campfire(ItemLike campfire, TagKey<Item> flammable) {
        shaped(RecipeCategory.DECORATIONS, campfire)
                .define('|', Items.STICK)
                .define('#', flammable)
                .define('O', ItemTags.LOGS_THAT_BURN)
                .pattern(" | ")
                .pattern("|#|")
                .pattern("OOO")
                .unlockedBy(getHasName(flammable), has(flammable))
                .save(output, recipeID(campfire, flammable));
    }

    protected void lantern(ItemLike lantern, ItemLike nugget, ItemLike torch) {
        shaped(RecipeCategory.DECORATIONS, lantern)
                .define('|', nugget)
                .define('#', torch)
                .pattern("|||")
                .pattern("|#|")
                .pattern("|||")
                .unlockedBy(getHasName(torch), has(torch))
                .save(output, recipeID(lantern, nugget));
    }

    protected void lantern(ItemLike lantern, TagKey<Item> nugget, ItemLike torch) {
        shaped(RecipeCategory.DECORATIONS, lantern)
                .define('|', nugget)
                .define('#', torch)
                .pattern("|||")
                .pattern("|#|")
                .pattern("|||")
                .unlockedBy(getHasName(torch), has(torch))
                .save(output, recipeID(lantern, nugget));
    }

    protected void tools(ItemLike sword, ItemLike axe, ItemLike pickaxe, ItemLike shovel, ItemLike hoe, ItemLike material) {
        sword(sword, material);
        axe(axe, material);
        pickaxe(pickaxe, material);
        shovel(shovel, material);
        hoe(hoe, material);
    }

    protected void tools(ItemLike sword, ItemLike axe, ItemLike pickaxe, ItemLike shovel, ItemLike hoe, TagKey<Item> material) {
        sword(sword, material);
        axe(axe, material);
        pickaxe(pickaxe, material);
        shovel(shovel, material);
        hoe(hoe, material);
    }

    protected void sword(ItemLike sword, ItemLike material) {
        shaped(RecipeCategory.COMBAT, sword)
                .define('#', material)
                .define('|', Items.STICK)
                .pattern("#")
                .pattern("#")
                .pattern("|")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(sword, material));
    }

    protected void sword(ItemLike sword, TagKey<Item> material) {
        shaped(RecipeCategory.COMBAT, sword)
                .define('#', material)
                .define('|', Items.STICK)
                .pattern("#")
                .pattern("#")
                .pattern("|")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(sword, material));
    }

    protected void axe(ItemLike axe, ItemLike material) {
        shaped(RecipeCategory.TOOLS, axe)
                .define('#', material)
                .define('|', Items.STICK)
                .pattern("##")
                .pattern("#|")
                .pattern(" |")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(axe, material));
    }

    protected void axe(ItemLike axe, TagKey<Item> material) {
        shaped(RecipeCategory.TOOLS, axe)
                .define('#', material)
                .define('|', Items.STICK)
                .pattern("##")
                .pattern("#|")
                .pattern(" |")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(axe, material));
    }

    protected void pickaxe(ItemLike pickaxe, ItemLike material) {
        shaped(RecipeCategory.TOOLS, pickaxe)
                .define('#', material)
                .define('|', Items.STICK)
                .pattern("###")
                .pattern(" | ")
                .pattern(" | ")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(pickaxe, material));
    }

    protected void pickaxe(ItemLike pickaxe, TagKey<Item> material) {
        shaped(RecipeCategory.TOOLS, pickaxe)
                .define('#', material)
                .define('|', Items.STICK)
                .pattern("###")
                .pattern(" | ")
                .pattern(" | ")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(pickaxe, material));
    }

    protected void shovel(ItemLike shovel, ItemLike material) {
        shaped(RecipeCategory.TOOLS, shovel)
                .define('#', material)
                .define('|', Items.STICK)
                .pattern("#")
                .pattern("|")
                .pattern("|")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(shovel, material));
    }

    protected void shovel(ItemLike shovel, TagKey<Item> material) {
        shaped(RecipeCategory.TOOLS, shovel)
                .define('#', material)
                .define('|', Items.STICK)
                .pattern("#")
                .pattern("|")
                .pattern("|")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(shovel, material));
    }

    protected void hoe(ItemLike hoe, ItemLike material) {
        shaped(RecipeCategory.TOOLS, hoe)
                .define('#', material)
                .define('|', Items.STICK)
                .pattern("##")
                .pattern("| ")
                .pattern("| ")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(hoe, material));
    }

    protected void hoe(ItemLike hoe, TagKey<Item> material) {
        shaped(RecipeCategory.TOOLS, hoe)
                .define('#', material)
                .define('|', Items.STICK)
                .pattern("##")
                .pattern("| ")
                .pattern("| ")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(hoe, material));
    }

    protected void armor(ItemLike helmet, ItemLike chestplate, ItemLike leggings, ItemLike boots, ItemLike material) {
        helmet(helmet, material);
        chestplate(chestplate, material);
        leggings(leggings, material);
        boots(boots, material);
    }

    protected void armor(ItemLike helmet, ItemLike chestplate, ItemLike leggings, ItemLike boots, TagKey<Item> material) {
        helmet(helmet, material);
        chestplate(chestplate, material);
        leggings(leggings, material);
        boots(boots, material);
    }

    protected void helmet(ItemLike helmet, ItemLike material) {
        shaped(RecipeCategory.COMBAT, helmet).define('#', material)
                .pattern("###")
                .pattern("# #")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(helmet, material));
    }

    protected void helmet(ItemLike helmet, TagKey<Item> material) {
        shaped(RecipeCategory.COMBAT, helmet).define('#', material)
                .pattern("###")
                .pattern("# #")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(helmet, material));
    }

    protected void chestplate(ItemLike chestplate, ItemLike material) {
        shaped(RecipeCategory.COMBAT, chestplate).define('#', material)
                .pattern("# #")
                .pattern("###")
                .pattern("###")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(chestplate, material));
    }

    protected void chestplate(ItemLike chestplate, TagKey<Item> material) {
        shaped(RecipeCategory.COMBAT, chestplate).define('#', material)
                .pattern("# #")
                .pattern("###")
                .pattern("###")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(chestplate, material));
    }

    protected void leggings(ItemLike leggings, ItemLike material) {
        shaped(RecipeCategory.COMBAT, leggings).define('#', material)
                .pattern("###")
                .pattern("# #")
                .pattern("# #")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(leggings, material));
    }

    protected void leggings(ItemLike leggings, TagKey<Item> material) {
        shaped(RecipeCategory.COMBAT, leggings).define('#', material)
                .pattern("###")
                .pattern("# #")
                .pattern("# #")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(leggings, material));
    }

    protected void boots(ItemLike boots, ItemLike material) {
        shaped(RecipeCategory.COMBAT, boots).define('#', material)
                .pattern("# #")
                .pattern("# #")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(boots, material));
    }

    protected void boots(ItemLike boots, TagKey<Item> material) {
        shaped(RecipeCategory.COMBAT, boots).define('#', material)
                .pattern("# #")
                .pattern("# #")
                .unlockedBy(getHasName(material), has(material))
                .save(output, recipeID(boots, material));
    }

    protected void fourConversion(RecipeCategory category, ItemLike to, int count, ItemLike from) {
        shaped(category, to, count).define('#', from)
                .pattern("##")
                .pattern("##")
                .unlockedBy(getHasName(from), has(from))
                .save(output, recipeID(to, from));
    }

    protected void nineBlockStorage(RecipeCategory category, ItemLike unpacked, ItemLike packed) {
        shapeless(category, unpacked, 9).requires(packed).unlockedBy(getHasName(packed), has(packed)).save(output, recipeID(unpacked, packed));
        shaped(category, packed).define('#', unpacked).pattern("###").pattern("###").pattern("###").unlockedBy(getHasName(unpacked), has(unpacked)).save(output, recipeID(packed, unpacked));
    }

    protected void combine(RecipeCategory category, ItemLike result, ItemLike block, ItemLike moss) {
        shapeless(category, result).requires(block).requires(moss).unlockedBy(getHasName(block), has(block)).save(output, recipeID(result, block));
    }

    protected void combine(RecipeCategory category, ItemLike result, TagKey<Item> block, TagKey<Item> moss) {
        shapeless(category, result).requires(block).requires(moss).unlockedBy(getHasName(block), has(block)).save(output, recipeID(result, block));
    }

    public void dyeing8(RecipeCategory category, ItemLike result, TagKey<Item> source, ItemLike dye, String group) {
        shaped(category, result, 8)
                .define('#', source)
                .define('X', dye)
                .pattern("###")
                .pattern("#X#")
                .pattern("###")
                .group(group)
                .unlockedBy(getHasName(source), has(source))
                .save(output, dyeingRecipeID(result, dye));
    }

    public void dyeing8(RecipeCategory category, ItemLike result, ItemLike source, ItemLike dye, String group) {
        shaped(category, result, 8)
                .define('#', source)
                .define('X', dye)
                .pattern("###")
                .pattern("#X#")
                .pattern("###")
                .group(group)
                .unlockedBy(getHasName(source), has(source))
                .save(output, dyeingRecipeID(result, dye));
    }

    protected void dyeing1(RecipeCategory category, ItemLike result, ItemLike source, ItemLike dye, String group) {
        shapeless(category, result)
                .requires(source).requires(dye).group(group)
                .unlockedBy(getHasName(source), has(source))
                .save(output, dyeingRecipeID(result, dye));

    }

    protected void dyeing1(RecipeCategory category, ItemLike result, TagKey<Item> source, ItemLike dye, String group) {
        shapeless(category, result)
                .requires(source).requires(dye).group(group)
                .unlockedBy(getHasName(source), has(source))
                .save(output, dyeingRecipeID(result, dye));

    }

    protected void generateRecipes(BlockFamily family, FeatureFlagSet flagSet, Set<BlockFamily.Variant> ignored) {
        family.getVariants().forEach((variant, result) -> {
            if (result.requiredFeatures().isSubsetOf(flagSet) && !ignored.contains(variant)) {
                this.generateCraftingRecipe(family, variant, result, this.getBaseBlockForCrafting(family, variant));

                if (family.shouldGenerateSmeltingRecipe()) {
                    this.generateSmeltingRecipe(variant, result, this.getBaseBlockForCrafting(family, variant));
                }

                if (family.shouldGenerateStonecutterRecipe()) {
                    this.generateStonecutterRecipe(family, variant, this.getBaseBlockForCrafting(family, variant));
                }
            }
        });
    }

    protected void generateSmeltingConversionRecipes(BlockFamily resultFamily, BlockFamily baseFamily, FeatureFlagSet flagSet, float xp, int time) {
        resultFamily.getVariants().forEach((variant, result) -> {
            if (result.requiredFeatures().isSubsetOf(flagSet)) {
                var base = baseFamily.get(variant);
                if (base != null && base.requiredFeatures().isSubsetOf(flagSet)) {
                    smelting(variant == BlockFamily.Variant.WALL ? RecipeCategory.DECORATIONS : RecipeCategory.BUILDING_BLOCKS, result, base, xp, time);
                }
            }
        });
    }

    protected void generateStonecuttingConversionRecipes(BlockFamily resultFamily, BlockFamily baseFamily, FeatureFlagSet flagSet) {
        resultFamily.getVariants().forEach((variant, result) -> {
            if (result.requiredFeatures().isSubsetOf(flagSet)) {
                var base = baseFamily.get(variant);
                if (base != null && base.requiredFeatures().isSubsetOf(flagSet)) {
                    stonecutting(variant == BlockFamily.Variant.WALL ? RecipeCategory.DECORATIONS : RecipeCategory.BUILDING_BLOCKS, result, base, 1);
                }
            }
        });
    }

    private void generateCraftingRecipe(BlockFamily family, BlockFamily.Variant variant, Block result, ItemLike base) {
        var recipeFunction = SHAPE_BUILDERS.get(variant);
        if (recipeFunction != null) {
            RecipeBuilder builder = recipeFunction.create(this, result, base);
            family.getRecipeGroupPrefix().ifPresent(prefix -> builder.group(variant.getPrefixedRecipeGroup(prefix)));
            builder.unlockedBy(getCraftingCriterionName(family, variant, base), has(base));
            builder.save(output, recipeID(result, base));
        }
    }

    private void generateSmeltingRecipe(BlockFamily.Variant variant, Block result, ItemLike base) {
        if (variant == BlockFamily.Variant.CRACKED) {
            smelting(RecipeCategory.BUILDING_BLOCKS, result, base, 0.1F, 200);
        }

        if (variant == BlockFamily.Variant.COBBLED) {
            smelting(RecipeCategory.BUILDING_BLOCKS, base, result, 0.1F, 200);
        }
    }

    private void generateStonecutterRecipe(BlockFamily family, BlockFamily.Variant variant, Block base) {
        var recipeFunction = STONECUTTER_RECIPE_BUILDERS.get(variant);
        if (recipeFunction != null) {
            recipeFunction.create(this, family.get(variant), base);
        }

        if (variant == BlockFamily.Variant.POLISHED
                || variant == BlockFamily.Variant.CUT
                || variant == BlockFamily.Variant.BRICKS
                || variant == BlockFamily.Variant.TILES
                || variant == BlockFamily.Variant.PILLAR
                || variant == BlockFamily.Variant.COBBLED) {
            var childVariantFamily = knownBlockFamilies.get(family.get(variant));
            if (childVariantFamily != null) {
                childVariantFamily.getVariants().forEach((childVariant, r) -> generateStonecutterRecipe(childVariantFamily, childVariant, base));
            }
        }
    }

    protected void oreSmelting(ItemLike ingot, ItemLike raw) {
        smelting(RecipeCategory.MISC, ingot, raw, 0.7f, 200);
        blasting(RecipeCategory.MISC, ingot, raw, 0.7f, 100);
    }

    protected void oreSmelting(ItemLike ingot, TagKey<Item> raw) {
        smelting(RecipeCategory.MISC, ingot, raw, 0.7f, 200);
        blasting(RecipeCategory.MISC, ingot, raw, 0.7f, 100);
    }

    protected void stoneSmelting(ItemLike ingot, TagKey<Item> raw) {
        smelting(RecipeCategory.BUILDING_BLOCKS, ingot, raw, 0.1f, 200);
    }

    protected void stoneSmelting(ItemLike ingot, ItemLike raw) {
        smelting(RecipeCategory.BUILDING_BLOCKS, ingot, raw, 0.1f, 200);
    }

    protected void shapeless(RecipeCategory category, ItemLike result, int countR, ItemLike material, int countM) {
        shapeless(category, result, countR).requires(material, countM).unlockedBy(getHasName(material), has(material)).save(output, recipeID(result, material));
    }

    protected void shapeless(RecipeCategory category, ItemLike result, int countR, TagKey<Item> material, int countM) {
        shapeless(category, result, countR).requires(tag(material), countM).unlockedBy(getHasName(material), has(material)).save(output, recipeID(result, material));
    }

    protected void stonecutting(RecipeCategory category, ItemLike result, ItemLike material, int count) {
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(material), category, result, count).unlockedBy(getHasName(material), has(material)).save(output, stonecuttingRecipeID(result, material));
    }

    protected void smelting(RecipeCategory category, ItemLike result, ItemLike ingredient, float xp, int time) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ingredient), category, CookingBookCategory.BLOCKS, result, xp, time).unlockedBy(getHasName(ingredient), has(ingredient)).save(output, smeltingRecipeID(result, ingredient));
    }

    protected void smelting(RecipeCategory category, ItemLike result, TagKey<Item> ingredient, float xp, int time) {
        SimpleCookingRecipeBuilder.smelting(tag(ingredient), category, CookingBookCategory.BLOCKS, result, xp, time).unlockedBy(getHasName(ingredient), has(ingredient)).save(output, smeltingRecipeID(result, ingredient));
    }

    protected void blasting(RecipeCategory category, ItemLike result, ItemLike ingredient, float xp, int time) {
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(ingredient), category, CookingBookCategory.BLOCKS, result, xp, time).unlockedBy(getHasName(ingredient), has(ingredient)).save(output, blastingRecipeID(result, ingredient));
    }

    protected void blasting(RecipeCategory category, ItemLike result, TagKey<Item> ingredient, float xp, int time) {
        SimpleCookingRecipeBuilder.blasting(tag(ingredient), category, CookingBookCategory.BLOCKS, result, xp, time).unlockedBy(getHasName(ingredient), has(ingredient)).save(output, blastingRecipeID(result, ingredient));
    }

    protected void smoking(ItemLike result, ItemLike ingredient, float xp, int time) {
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ingredient), RecipeCategory.FOOD, result, xp, time).unlockedBy(getHasName(ingredient), has(ingredient)).save(output, smokingRecipeID(result, ingredient));
    }

    protected void smoking(ItemLike result, TagKey<Item> ingredient, float xp, int time) {
        SimpleCookingRecipeBuilder.smoking(tag(ingredient), RecipeCategory.FOOD, result, xp, time).unlockedBy(getHasName(ingredient), has(ingredient)).save(output, smokingRecipeID(result, ingredient));
    }

    public void generateForEnabledFamilies(Stream<DeferredBlockFamily> families) {
        families.filter(DeferredBlockFamily::shouldGenerateCraftingRecipe).forEach(family -> family(family).generate());
    }

    protected ResourceKey<Recipe<?>> recipeID(ItemLike result, ItemLike ingredient) {
        return prefixedRecipeID(result, ingredient, "");
    }

    protected ResourceKey<Recipe<?>> recipeID(ItemLike result, TagKey<Item> ingredient) {
        return prefixedRecipeID(result, ingredient, "");
    }

    protected ResourceKey<Recipe<?>> stonecuttingRecipeID(ItemLike result, ItemLike ingredient) {
        return prefixedRecipeID(result, ingredient, "stonecutting/");
    }

    protected ResourceKey<Recipe<?>> stonecuttingRecipeID(ItemLike result, TagKey<Item> ingredient) {
        return prefixedRecipeID(result, ingredient, "stonecutting/");
    }

    protected ResourceKey<Recipe<?>> smeltingRecipeID(ItemLike result, ItemLike ingredient) {
        return prefixedRecipeID(result, ingredient, "smelting/");
    }

    protected ResourceKey<Recipe<?>> smeltingRecipeID(ItemLike result, TagKey<Item> ingredient) {
        return prefixedRecipeID(result, ingredient, "smelting/");
    }

    protected ResourceKey<Recipe<?>> blastingRecipeID(ItemLike result, ItemLike ingredient) {
        return prefixedRecipeID(result, ingredient, "blasting/");
    }

    protected ResourceKey<Recipe<?>> blastingRecipeID(ItemLike result, TagKey<Item> ingredient) {
        return prefixedRecipeID(result, ingredient, "blasting/");
    }

    protected ResourceKey<Recipe<?>> smokingRecipeID(ItemLike result, ItemLike ingredient) {
        return prefixedRecipeID(result, ingredient, "smoking/");
    }

    protected ResourceKey<Recipe<?>> smokingRecipeID(ItemLike result, TagKey<Item> ingredient) {
        return prefixedRecipeID(result, ingredient, "smoking/");
    }

    protected ResourceKey<Recipe<?>> dyeingRecipeID(ItemLike result, ItemLike ingredient) {
        return prefixedRecipeID(result, ingredient, "dyeing/");
    }

    protected ResourceKey<Recipe<?>> dyeingRecipeID(ItemLike result, TagKey<Item> ingredient) {
        return prefixedRecipeID(result, ingredient, "dyeing/");
    }


    protected ResourceKey<Recipe<?>> prefixedRecipeID(ItemLike result, String prefix) {
        final var itemID = getItemName(result);
        var recipeID = locate(prefix + itemID);
        if (knownRecipes.contains(recipeID)) {
            throw new IllegalStateException("duplicate recipe key:" + recipeID);
        }
        return ResourceKey.create(Registries.RECIPE, recipeID);
    }

    protected ResourceKey<Recipe<?>> prefixedRecipeID(ItemLike result, ItemLike ingredient, String prefix) {
        final var itemID = getItemName(result);
        var recipeID = locate(prefix + itemID);
        if (knownRecipes.contains(recipeID)) {
            recipeID = locate(prefix + getConversionRecipeName(itemID, ingredient));
            if (knownRecipes.contains(recipeID)) throw new IllegalStateException("duplicate recipe key:" + recipeID);
        }
        return ResourceKey.create(Registries.RECIPE, recipeID);
    }

    protected ResourceKey<Recipe<?>> prefixedRecipeID(ItemLike result, TagKey<Item> ingredient, String prefix) {
        final var itemID = getItemName(result);
        var recipeID = locate(prefix + itemID);
        if (knownRecipes.contains(recipeID)) {
            recipeID = locate(prefix + getConversionRecipeName(itemID, ingredient));
            if (knownRecipes.contains(recipeID)) throw new IllegalStateException("duplicate recipe key:" + recipeID);
        }
        return ResourceKey.create(Registries.RECIPE, recipeID);
    }

    protected String getConversionRecipeName(String result, ItemLike ingredient) {
        return result + "_from_" + getItemName(ingredient);
    }

    protected String getConversionRecipeName(String result, TagKey<Item> ingredient) {
        return result + "_from_" + getItemTagName(ingredient);
    }

    protected String getHasName(TagKey<Item> tag) {
        return "has_" + getItemTagName(tag);
    }

    protected String getItemTagName(TagKey<Item> tag) {
        return tag.location().getPath().replace('/', '_');
    }

    protected Identifier locate(String key) {
        if (key.contains(":")) {
            return Identifier.bySeparator(key, ':');
        }
        // explicitly create from consumer provided mod id
        return Identifier.fromNamespaceAndPath(modId, key);
    }

    protected FamilyBuilder family(DeferredBlockFamily family) {
        return new FamilyBuilder(family.toVanilla(), DEFAULT_FEATURE_FLAG_SET);
    }

    protected FamilyBuilder family(BlockFamily family) {
        return new FamilyBuilder(family, DEFAULT_FEATURE_FLAG_SET);
    }

    protected FamilyBuilder family(BlockFamily family, FeatureFlagSet featureFlags) {
        return new FamilyBuilder(family, featureFlags);
    }

    protected final class FamilyBuilder {
        private final BlockFamily family;
        private final FeatureFlagSet featureFlags;

        public FamilyBuilder(BlockFamily family, FeatureFlagSet featureFlags) {
            this.family = family;
            this.featureFlags = featureFlags;
        }

        public FamilyBuilder generate() {
            generateRecipes(family, featureFlags, Set.of());
            return this;
        }

        public FamilyBuilder generateIgnoring(Set<BlockFamily.Variant> ignored) {
            generateRecipes(family, featureFlags, ignored);
            return this;
        }

        public FamilyBuilder generateStonecuttingConversionsFrom(BlockFamily baseFamily) {
            generateStonecuttingConversionRecipes(family, baseFamily, featureFlags);

            family.getVariants().forEach((variant, block) -> {
                generateStonecutterRecipe(family, variant, getBaseBlockForCrafting(baseFamily, variant));
            });
            return this;
        }

        public FamilyBuilder generateSmeltingConversionsFrom(BlockFamily baseFamily) {
            generateSmeltingConversionRecipes(family, baseFamily, featureFlags, DEFAULT_SMELTING_XP, DEFAULT_SMELTING_TIME);
            return this;
        }

        public FamilyBuilder generateSmeltingConversionsFrom(BlockFamily baseFamily, float xp, int time) {
            generateSmeltingConversionRecipes(family, baseFamily, featureFlags, xp, time);
            return this;
        }
    }
}