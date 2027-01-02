## 1.4.0
- `DeferredBlockFamily` no longer generates a model by default call `generateDefaultModel()` for the old behavior 
- remove some block model helpers that NeoForge now has (https://github.com/neoforged/NeoForge/pull/3869)
- `dropSelf` setting on `DeferredBlockFamily`

## 1.3.2
- fix missing tag `c:walls/wooden` when no mod adds wooden walls (#12)

## 1.3.1
- (26.3+) fix `AdvancementBuilder`
- (26.4+) removed `getFlammability`/`getFireSpreadSpeed` overrides from `SimpleDoublePlantBlock` and `AgeableBushBlock` (Block flammability is data-driven. add your blocks to `NeoForgeDataMaps.FLAMMABLE` using `FireBlock.IGNITE_INSTANT` and `FireBlock.BURN_INSTANT`)

## 1.3.0
- new APIs for handling block families (`BlockVariantSet`, `DeferredBlockFamily`, `BlockFamilyContainer`, `FamilyPart`)
- (26.3+) new APIs for tagging (`TagMaterial`)
  - a preferred tag material can be set on `DeferredBlockFamily`
- (26.3+) `/ametrin audit-tabs` command (checks which items of a namespace are not in at least one creative tab)
- (26.3+) define `c:walls/wooden` tag
- (26.4+) removed `DataProviderExtensions.isWooden` and the related plank indicator system
- (26.4+) removed `VanillaCompat.Flammable` (use `NeoForgeDataMaps.Flammable`)
- (26.4+) removed `ExternalEffect`

## 1.2.3
- (26.3+) deprecate `VanillaCompat.Flammable` in favor of `NeoForgeDataMaps.FLAMMABLE`
- (26.3+) deprecate `DataProviderExtensions.getColorBlockItemTag` and `getColorBlockTag`
- (26.3+) removed `VanillaHack`
- (1.21.1) deprecate `VanillaHack`

## 1.2.2
- dyeing recipe helper
- `BannerBuilder`
- `ExtendedAdvancementSubProvider`
- remove `/ametrin list` command (neoforge can already do this)
- deprecating features moved to [Ametrin Structures](https://github.com/Ametrin-Studios/AmetrinStructures) 

## 1.2.1
- add `WoodTypeCollection` (similar to vanilla `ColorCollection`)
- add `BlockModelGenerators.family` overloads with `TexturedModel`
- add `ExtendedModelProvider.logTextureMapping`
- (1.21.1, 26.1.2) add `ColorCollection` from 26.3 Vanilla

## 1.2.0
- (26.3) add `ExtendedLootSubProvider` (provides common `HolderGetter`s)
- add `ExtendedRecipeProvider.family` and helper for stonecutting/smelting conversion recipes between families
- add `ExtendedLanguageProvider.addHumanized` APIs
- `ExtendedRecipeProvider` takes a `Map<Block, BlockFamily>` and patches vanilla methods to work with custom families 
- add `BlockModelGenerators.familyWithExistingFullBlock` overloads with `TextureMapping`
- `ExtendedBlockItemTagsProvider`: various helpers for BlockFamilies
- (26.3) remove `CustomLootTableProvider` (use vanilla `LootTableProvider` directly)
- remove `VanillaCompat.addFlowerPot` (NeoForge can handle this now)
- (26.3) disabled tree API (Vanilla tree generation should now be able to do the same)

## 1.1.0
- data gen changes for vanilla compatibility
- 26.2 port

## 1.0.1
- mark compatible with 26.1.x

## 1.0.0
- adjust wall head model locations
- marked as stable
- 26.1 port

## 0.4.2
- remove `VanillaCompat.addStrippable` in favor of `NeoForgeDataMaps.STRIPPABLES`
- 1.21.9-11 port

## 0.4.1
- 1.21.7 port

## 0.4.0
- 1.21.6 port
- added `ExtendedBlockItemTagsProvider`
- moved all BlockItemTag rules to `ExtendedBlockItemTagsProvider`

## 0.3.0
* 1.21.5 port
* disabled some tag rules
  * they are now longer as simple as they were

## 0.2.9
* removed some `BlockRegisterHelper` methods
  * added replacements to be compatible with new registry behavior
* various improvements & fixes

## 0.2.8 - beta
* 1.21.4 port
* added `ExtendedModelProvider`
* no longer auto gen block / item models
* still missing some features from `ExtendedItemModelProvider` and `ExtendedBlockStateProvider`

## 0.2.4
* rewrote Portal API
* enabled update checker
* disabled Fluid API
* fixed `ExtendedRecipeProvider.dying` saving to the wrong namespace
* fixed `ExtendedBlockStateProvider.head` failing to find head model

## 0.2.3 - beta
* added `BoatTypeHelper`
* qol improvements & refactoring

## 0.2.2 - alpha
* added `ArmorMaterialBuilder`
* added `VanillaCompat.addFlowerPot` overload 
* re-added `BlockRegisterHelper.sapling`
* renamed `Extensions` to `ChunkPosHelper` (breaking)
* added `TimeHelper.hoursToTicks`
* added provider rule for armor tags
* removed custom boat stuff in favor of [EnumExtensions](https://docs.neoforged.net/docs/advanced/extensibleenums/) (breaking)
* `BlockRegisterHelper` rethinking (breaking)

## 0.2.1 - alpha
* reworked `VanillaCompat` class

## 0.2.0 - alpha
* split `Extensions` into `ColorHelper` and `TimeHelper` (breaking)
* disabled Armor API (will be reworked #3)
* 1.21 port

## 0.1.9 - beta
* added `ExtendedLanguageProvider`

## 0.1.8
* added DataProviderHelper
* fixes

## 0.1.7 - alpha
* ported to NeoForge

## 0.1.6 - beta
* ported to 1.20.4
* disabled tree api (incompatible)

## 0.1.5 - beta
* fixed Boat API

## 0.1.4 - beta
* removed ColorSpawnEggItem class (use `ItemRegisterHelper.spawnEgg`)
* fixed Strippable API
* updated Flammable API
* clean up

## 0.1.3
* 1.20.2 port

## 0.1.2 - alpha
* fixes

## 0.1.1 - alpha
* added `ExtendedItemTagsProvider`
* fixes

## 0.1.0 - alpha
* ported to 1.20
* removed deprecated stuff

## 0.0.39 - alpha
* fixed `CustomTreeFeature` constructor
* added docs to build

## 0.0.38 - alpha
* overhauled custom Tree API
* ExperimentalTerrainAnalyzer is now properly implemented
* old TerrainAnalyzer methods are now deprecated

## 0.0.37 - alpha
* Boat API clean up
* added `ItemRegisterHelper`

## 0.0.36 - alpha
* added Boat API

## 0.0.35
* added LootTableProviderHelper#tag()

## 0.0.34
* more `BlockBehaviourPropertiesHelper` methods
* fenceGate helper for non-wooden fence gates

## 0.0.33 - alpha
* new `LootTableProvider` System
* refactoring

## 0.0.32 - alpha
* ported to 1.19.4

## 0.0.31 - alpha
* added pressurePlate helper methods
* removed flammable stuff

## 0.0.30 - alpha
* added fenceGate, door and trapDoor to `BlockRegistry`
* added `ExtendedEntityLootSubProvider`
* extended `ExtendedBlockLootSubProvider`
* extended `BlockRegistry` button helper methods
* fixed `ExtendedBlockTagsProvider`
* optimisations & refactoring

## 0.0.29 - alpha
* more DataProvider fixes

## 0.0.28 - alpha
* fixed DataProviders
* bunch of VanillaCompat helper methods
* `StructurePieces` now use Weighted List
* deprecated FlammableBlocks

## 0.0.27 - alpha
* added `flammableStair()` to BlockRegistry
* added `hasEnchantment()`
* added helper methods for buttons to `BlockRegistry`
* removed deprecated methods
* ported to 1.19.3

## 0.0.26 - alpha
* added `getApplicableSlots()` to `Enchantment`
* added more flammable blocks
* renamed `FlammableRotatedPillarBlock` to `FlammableLogBlock`
* `LiquidBlock`s now generate an empty model with particle texture
* fixes mixins

## 0.0.25 - alpha
* added `FlammableBlock` and default implementations for Leaves, Planks and Logs/Woods
* fixed flammability for some blocks
* fixed `addFlowerPot()`
* fixed mixins
* deprecated a lot of unnecessary `BlockRegistry` helper methods

## 0.0.24 - alpha
* added `LockedSlot`
* added helper methods for smoking recipes
* added helper method for Flower Pots

## 0.0.23 - alpha
* added `ColorToIntWithAlpha`
* added `SimpleFluidType` and `CustomFluidType`
* added `stoneButton()` to `BlockRegistry`

## 0.0.22 - alpha
* added proper build method to `StructurePieces.Builder`
* added method for copying `BlockBehaviour.Properties` (experimental)

## 0.0.21 - alpha
* added `addCompostable`
* `xpDroppingBlock` now takes an `IntProvider`
* added base for `ExtendedLootTableProvider`
* added `StructurePieces` (updated from DungeonsEnhanced `DEStructurePiece`)
* `PortalCatalystItem` now has a description

## 0.0.20 - alpha
* added helper methods for `AxeItem#STRIPPABLES` and `PotionBrewing#addMix`
* `DataGenerator`s now use `Iterator`s (potentially breaking)

## 0.0.19 - alpha
* added block registry helper methods
* added CustomTree API
* added `TerrainAnalyzer`

## 0.0.18 - alpha
* fixed `PortalBlock` model generator

## 0.0.17 - alpha
* added methods for converting `ChunkPos` to `BlockPos`
* added Amterin Portal API (thanks to KaupenJoe and The Undergarden mod)
* added `blockItem()` model provider with custom model
* fix `ExternalEffect` constructor was private (however that happened)
