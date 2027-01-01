# Items

## Tiers

`Tier` lost `getLevel()`. It has `getIncorrectBlocksForDrops()`, a block tag of what the tool can NOT mine: `BlockTags.INCORRECT_FOR_IRON_TOOL` for the old level 2. Old levels 0 to 4: `WOODEN`, `STONE`, `IRON`, `DIAMOND`, `NETHERITE`. `new SimpleTier(incorrectBlocks, uses, speed, attackDamageBonus, enchantmentValue, repairIngredient)`. `TierSortingRegistry` is gone; an own level is an own tag `incorrect_for_x_tool`.

Damage and speed left the constructor:

```java
new SwordItem(TIER, new Item.Properties().attributes(SwordItem.createAttributes(TIER, 3, -2.4f)))
```

The numbers are the same as before. `PickaxeItem.createAttributes(TIER, 1, -2.8f)` and so on. A tool without them compiles and hits for 1.

## Tags

The old game asked the Java class, the new one asks tags. `new AxeItem(...)` without a tag digs and hits, and no enchantment fits on it, in the table or in the anvil. Nothing complains. The script writes the tags for what it can read:

| Class | Tag in `data/minecraft/tags/item/` |
|---|---|
| sword, axe, pickaxe, shovel, hoe | `swords`, `axes`, `pickaxes`, `shovels`, `hoes` |
| armor | `head_armor`, `chest_armor`, `leg_armor`, `foot_armor` |
| bow, crossbow, trident, fishing rod | `enchantable/bow`, `/crossbow`, `/trident`, `/fishing`, and `enchantable/durability` |
| anything else with durability | `enchantable/durability` (Unbreaking, Mending) |

The lines `enchants` in the check list show what fits. With `foot_armor` and its sisters an armor piece can also take trims, which is new in 1.21.

## Modifiers

`getAttributeModifiers(slot, stack)` is `Item.Properties.attributes(...)`, or `getDefaultAttributeModifiers(stack)` if it depends on the stack:

```java
ItemAttributeModifiers.builder()
    .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 7, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
    .build()
```

A modifier has a `ResourceLocation` in place of a UUID and a name. Give each its own id: two modifiers with one id on one attribute replace each other. `ADDITION`, `MULTIPLY_BASE`, `MULTIPLY_TOTAL` are `ADD_VALUE`, `ADD_MULTIPLIED_BASE`, `ADD_MULTIPLIED_TOTAL`. `attribute.removeModifier(uuid)` is `removeModifier(id)`; adding one that is there throws, so `addOrUpdateTransientModifier`. Reach: `ForgeMod.BLOCK_REACH`, `ENTITY_REACH` are `Attributes.BLOCK_INTERACTION_RANGE`, `ENTITY_INTERACTION_RANGE`.

## Armor

`ArmorMaterial` is a record in a registry:

```java
public static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, MyMod.ID);
public static final DeferredHolder<ArmorMaterial, ArmorMaterial> BRONZE = MATERIALS.register("bronze", () -> new ArmorMaterial(
        Map.of(ArmorItem.Type.HELMET, 2, ArmorItem.Type.CHESTPLATE, 6, ArmorItem.Type.LEGGINGS, 5, ArmorItem.Type.BOOTS, 2),
        12, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(ModItems.INGOT.get()),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(MyMod.ID, "bronze"))), 0f, 0f));
```

- Durability is not in it. Each item: `new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(15))`, 15 is the old multiplier. Without it the armor never breaks.
- The textures stay at `textures/models/armor/bronze_layer_1.png` and `_2`. `getArmorTexture` gets the layer and returns a `ResourceLocation`.
- The register goes on the mod bus.

## Food

`FoodProperties.Builder`: `saturationMod` is `saturationModifier`, `alwaysEat` is `alwaysEdible`, `meat()` is gone: put the item into the tag `minecraft:wolf_food`. A bowl left over: `.usingConvertsTo(Items.BOWL)`. `getUseDuration(stack, entity)`.

## Tooltips

`appendHoverText(ItemStack, Item.TooltipContext, List<Component>, TooltipFlag)`. No level in it: `context.registries()`, `context.tickRate()`. `context.level()` may be null.

## Records

`RecordItem` is gone. Item: `new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(SONG_KEY))`. Song in `data/ID/jukebox_song/NAME.json`:

```json
{ "sound_event": "mymod:music.tide", "description": { "translate": "item.mymod.tide.desc" }, "length_in_seconds": 95.0, "comparator_output": 7 }
```

`length_in_seconds` is the old number of ticks divided by 20. The tag `minecraft:music_discs` is `c:music_discs`; discs that creepers drop are in `minecraft:creeper_drop_music_discs`.

## Small

- `hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand))` is `hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand))`.
- `Item.Properties().defaultDurability(n)` is `durability(n)`.
- `use`, `useOn` and so on are as before. `isFoil`, `getName` as before.
- `canPerformAction(stack, ToolActions.X)` is `ItemAbilities.X`.
- `stack.isEdible()` is `stack.has(DataComponents.FOOD)`, `item.getFoodProperties()` is `stack.getFoodProperties(entity)`.

Sources: docs 1.21.1 `items/tools`, `items/index`; NeoForge news 20.5 (23 Apr 2024); primers 1.20.5, 1.21; `Tier`, `ArmorMaterial`, `JukeboxSong` in the 1.21.1 jar.
