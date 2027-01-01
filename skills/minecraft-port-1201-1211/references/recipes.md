# Recipes, brewing, trades

The script moves `recipes` to `recipe` and changes `"result": {"item": ...}` to `"id"`. What is left:

## Own recipe

`Recipe<Container>` is `Recipe<T extends RecipeInput>`. `SingleRecipeInput` for one stack, else a record:

```java
public record VatInput(ItemStack base, ItemStack salt) implements RecipeInput {
    public ItemStack getItem(int slot) { return slot == 0 ? base : salt; }
    public int size() { return 2; }
}
```

The recipe has no id any more: take it out of the constructor. Who needs it gets a `RecipeHolder<T>` with `id()` and `value()`. The serializer has codecs in place of `fromJson`, `fromNetwork`, `toNetwork`:

```java
public static class Serializer implements RecipeSerializer<VatRecipe> {
    private static final MapCodec<VatRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(VatRecipe::ingredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(VatRecipe::result),
            Codec.INT.optionalFieldOf("time", 100).forGetter(VatRecipe::time)
    ).apply(i, VatRecipe::new));
    private static final StreamCodec<RegistryFriendlyByteBuf, VatRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, VatRecipe::ingredient,
            ItemStack.STREAM_CODEC, VatRecipe::result,
            ByteBufCodecs.VAR_INT, VatRecipe::time, VatRecipe::new);
    public MapCodec<VatRecipe> codec() { return CODEC; }
    public StreamCodec<RegistryFriendlyByteBuf, VatRecipe> streamCodec() { return STREAM_CODEC; }
}
```

- Keep the field names and the defaults of the old `fromJson`. `ItemStack.STRICT_CODEC` reads `{"id": ..., "count": ...}`: check that the mod's own recipe files use `id` (the script changes them where `result` is an object).
- A plain string as result: `BuiltInRegistries.ITEM.byNameCodec()`.
- `assemble(input, HolderLookup.Provider)`, `getResultItem(HolderLookup.Provider)`.

## Looking up

`level.getRecipeManager().getRecipeFor(TYPE.get(), new SingleRecipeInput(stack), level)` gives `Optional<RecipeHolder<T>>`: `.map(RecipeHolder::value)`. `getAllRecipesFor` a list of holders, `byKey(id)` an `Optional`. Crafting grids: `CraftingInput.of(3, 3, list)`; it cuts empty rows and columns off, so a slot number is not the slot of the grid (`ofPositioned` tells the shift).

## NBT ingredients

```json
{ "type": "neoforge:components", "items": "mymod:flask", "components": { "minecraft:custom_data": { "Sips": 3 } }, "strict": false }
```

`custom_data` compares the whole tag here, not a part, also with `strict` false. If the item always has exactly this tag, that is enough. If the recipe asked for a part (`forge:partial_nbt`), an ingredient of the mod's own does what the old one did, also for items from old worlds:

```java
public record PartialDataIngredient(Item item, CustomData data) implements ICustomIngredient {
    public static final MapCodec<PartialDataIngredient> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(PartialDataIngredient::item),
            CustomData.CODEC.fieldOf("data").forGetter(PartialDataIngredient::data)).apply(i, PartialDataIngredient::new));
    public boolean test(ItemStack stack) { return stack.is(item) && stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).matchedBy(data.copyTag()); }
    public Stream<ItemStack> getItems() { ItemStack s = new ItemStack(item); s.set(DataComponents.CUSTOM_DATA, data); return Stream.of(s); }
    public boolean isSimple() { return false; }
    public IngredientType<?> getType() { return ModData.PARTIAL_DATA.get(); }
}
// DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, MyMod.ID).register("partial_data", () -> new IngredientType<>(PartialDataIngredient.CODEC))
```

In code: `DataComponentIngredient.of(false, components, item)`.

## Conditional

`"type": "forge:conditional"` with several recipes is gone: one file for each, with `"neoforge:conditions": [...]` at the top of the file. Conditions keep their names under `neoforge:`.

## Own conditions

`ICondition` with a `MapCodec`: `DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, ID)`. `CraftingHelper.register` is gone.

## Brewing

`BrewingRecipeRegistry.addRecipe` is an event on the game bus:

```java
@SubscribeEvent
public static void brewing(RegisterBrewingRecipesEvent event) {
    event.getBuilder().addMix(Potions.AWKWARD, ModItems.CLAW.get(), ModPotions.BRACING);
    event.getBuilder().addRecipe(new MyBrewingRecipe());        // an IBrewingRecipe
}
```

A potion on a stack: `PotionContents.createItemStack(Items.POTION, ModPotions.BRACING)`.

## Trades

`new MerchantOffer(new ItemCost(Items.EMERALD, 5), Optional.empty(), result, maxUses, xp, priceMultiplier)`. A cost is an `ItemCost`, the result an `ItemStack`. `VillagerTradesEvent` and `WandererTradesEvent` as before.

Sources: docs 1.21.1 `resources/server/recipes`, `.../recipes/ingredients`, `resources/server/conditions`; NeoForge news 20.2 to 21.0; primers 1.20.5, 1.21; `DataComponentIngredient.java`, `RegisterBrewingRecipesEvent.java` in branch 1.21.1.
