## QoL API by Ametrin Studios
- [Visit CurseForge page](https://www.curseforge.com/minecraft/mc-mods/ametrin)
- [Visit modrinth page](https://modrinth.com/mod/ametrin)

Feel free to join our [Discord Server](https://discord.com/invite/hwA9dd5bVh) in case you got any questions. We're always there to help!

## Install
- add the [Ametrin maven](https://github.com/Ametrin-Studios/maven)
```gradle
dependencies {
    implementation "com.ametrinstudios:ametrin:${minecraft_version}-${ametrin_version}"
    interfaceInjectionData "com.ametrinstudios:ametrin:${minecraft_version}-${ametrin_version}"
}
```

## Docs

### Block Families
`DeferredBlockFamily` groups a base block with its variants (stairs, slabs, walls, ...) and drives
models, recipes and tags for the whole group. A `BlockFamilyContainer` collects the families.

```java
public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ModId.MOD_ID);
public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ModId.MOD_ID);
public static final BlockFamilyContainer FAMILIES = new BlockFamilyContainer(BLOCKS, ITEMS);

public static final DeferredBlockFamily SAPPHIRE = FAMILIES.create("sapphire", SapphireBlock::new, SAPPHIRE_PROPS, builder -> builder
        .with(FamilyPart.STAIRS)                                             // variants copy the properties from the base
        .with(FamilyPart.SLAB.modifyProperties(p->p.mapColor(...)))          // but can be modified
        .with(FamilyPart.WALL.item(p -> p.cookingFuel(...)))                 // the block item properties can be overwritten
        .with(FamilyPart.existing(BlockFamily.Variant.FENCE, MyBlocks.FENCE)) // reuse an existing block, datagen will still run for the variant
        .creativeModeTab(CreativeModeTabs.BUILDING_BLOCKS)
        // automatic datagen can be disabled per provider 
);

// family for an already registered block:
public static final DeferredBlockFamily STONE = FAMILIES.createForExisting(Blocks.STONE, builder -> builder
        .with(FamilyPart.WALL)
        .with(FamilyPart.button(...))
        .generateStonecutterRecipe()
        .preferredTagMaterial(TagMaterial.STONE)
        .tagBlocks(BlockTags.MINEABLE_WITH_PICKAXE)
);
```

```java
@EventBusSubscriber
public final class ModDataEvents {
    @SubscribeEvent
    static void creativeTabs(BuildCreativeModeTabContentsEvent event) {
        // if you want them added to the specified creative mode tab
        FAMILIES.addToCreativeModeTabs(event);           
    }
}
```

Variants are looked up with `family.pick(BlockFamily.Variant.STAIRS)` (or `pickOrEmpty`),
the base block with `family.baseBlock()`.

### Data Providers
- containing hundreds of small helper methods and some extra features

#### ExtendedModelProvider
provides various helper methods
```java
createForEnabledFamilies(FAMILIES.values())
```
If you want to use the included block model templates (e.g. when using `head(...)`) you need to add `'--existing-mod', 'ametrin'` to your data run configuration in your build.gradle
```gradle
programArguments.addAll '--mod', project.mod_id, ..., '--existing-mod', 'ametrin'
```

#### ExtendedBlockTagsProvider
```java
tagEnabledBlockFamilies(FAMILIES.values())
```
#### ExtendedItemTagsProvider
```java
tagEnabledBlockFamilies(FAMILIES.values())
```
#### ExtendedBlockItemTagsProvider
```java
tagEnabledBlockFamilies(FAMILIES.values())
```
#### ExtendedRecipeProvider
- automatically chooses a different recipe id when the generated one already exist
```java
generateForEnabledFamilies(FAMILIES.values())
family(MyBlocks.FAMILY)
        .generate() // in case default generation is off
        .generateSmeltingConversionsFrom(MyBlocks.OTHER_FAMILY)
;
```
#### LootTableSubProviders
#### ExtendedLanguageProvider
- `FamilyBuilder`

### Nether-like Portals
to create a nether-like portal you need:
- a custom portal block (use `PortalBlock`)
- Point of Interest matching the portal block
- a default frame block state (whatever you want)
- a tag matching all valid frame blocks
```java
public static final PortalData TEST_PORTAL = 
        PortalData.builder(Level.NETHER, Level.END)
        .poi(TestPoiTypes.TEST_PORTAL) // a deferred handler or a resource key
        .portal(TestBlocks.TEST_PORTAL) // or ()-> TestBlocks.TEST_PORTAL.get().defaultBlockState()
        .defaultFrame(TestBlocks.TEST_BLOCK) // or ()-> TestBlocks.TEST_BLOCK.get().defaultBlockState()
        .validFrames(TestTags.Blocks.TEST_PORTAL_FRAMES)
        //.transition(...) // NONE by default
        //.particles(...) // optional
        //.sounds(...) // optional
        .build();
```
You'll probably also want a Catalyst item to open the portal: `PortalCatalystItem`

Note: I'll still have to get rid of the nether spiral when teleporting

### Custom Boats
each boat type is now a separate entity