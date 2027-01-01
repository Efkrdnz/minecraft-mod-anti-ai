# Enchantments

An enchantment is a JSON file now, not a class. `data/ID/enchantment/NAME.json`:

```json
{
  "description": { "translate": "enchantment.mymod.undertow" },
  "supported_items": "#minecraft:enchantable/trident",
  "primary_items": "#minecraft:enchantable/trident",
  "weight": 2, "max_level": 3, "anvil_cost": 4,
  "min_cost": { "base": 10, "per_level_above_first": 8 },
  "max_cost": { "base": 40, "per_level_above_first": 8 },
  "slots": ["mainhand"],
  "effects": {}
}
```

With the old mod's list made (step 1 of the skill), `portcheck.py enchantments OLD_LIST PORT_FOLDER` writes these files and tags from the old mod's real numbers. By hand:

| Old | New |
|---|---|
| Rarity COMMON, UNCOMMON, RARE, VERY_RARE | `weight` 10, 5, 2, 1 and `anvil_cost` 1, 2, 4, 8 |
| `getMinCost(level)`, `getMaxCost(level)` | base is the value at level 1, then the step for each level |
| Category WEAPON, DIGGER, ARMOR, ARMOR_FEET, BOW, TRIDENT, WEARABLE, BREAKABLE, VANISHABLE | `#minecraft:enchantable/` + `sword` (`sharp_weapon` if axes could have it too), `mining`, `armor`, `foot_armor`, `bow`, `trident`, `equippable`, `durability`, `vanishing` |
| own `EnchantmentCategory` | an own item tag |
| `EquipmentSlot[]` | `slots`: `mainhand`, `offhand`, `hand`, `head`, `chest`, `legs`, `feet`, `armor`, `any` |
| `checkCompatibility` | `exclusive_set`: a tag or list of enchantments |
| `isTreasureOnly`, `isCurse`, `isTradeable`, `isDiscoverable` | tags in `data/minecraft/tags/enchantment/`: `treasure`, `curse`, `tradeable`, `on_random_loot` |
| neither | `non_treasure`: puts it into the table, trades and loot. Without any tag nobody ever finds it. |

## Level

```java
public static final ResourceKey<Enchantment> UNDERTOW = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(MyMod.ID, "undertow"));

public static int level(Level level, ItemStack stack) {
    return level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(UNDERTOW).map(stack::getEnchantmentLevel).orElse(0);
}
```

For a worn or held one: `EnchantmentHelper.getEnchantmentLevel(holder, livingEntity)`. The class with `extends Enchantment` and its registration go away, one class with the keys stays. Vanilla: `Enchantments.SHARPNESS` is a key too. `event.getLootingLevel()` of drop events is gone: ask for `Enchantments.LOOTING` the same way.

## What it does

First see if the game can do it with `effects` in the JSON, then no code is needed: `minecraft:damage` (was `getDamageBonus`), `minecraft:damage_protection` (was `getDamageProtection`), `minecraft:post_attack` (was `doPostAttack`, `doPostHurt`: ignite, apply_mob_effect, damage_entity, explode, play_sound, run_function ...), `minecraft:attributes`, `minecraft:tick`, `minecraft:location_changed`, `minecraft:projectile_spawned`, `minecraft:knockback`. The vanilla files (`data/minecraft/enchantment/*.json` in the 1.21.1 jar) are the best examples.

```json
"effects": { "minecraft:damage": [ { "effect": { "type": "minecraft:add", "value": { "type": "minecraft:linear", "base": 1.0, "per_level_above_first": 0.5 } } } ] }
```

Everything else stays in code: an event that asks for the level.

## After a hit

`doPostAttack` and `doPostHurt` have an exact counterpart: an own effect type, called from the JSON at the same moment as before.

```java
public record PullEffect() implements EnchantmentEntityEffect {
    public static final MapCodec<PullEffect> CODEC = MapCodec.unit(new PullEffect());
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity target, Vec3 origin) { ... item.owner() ... }
    public MapCodec<PullEffect> codec() { return CODEC; }
}
// register: DeferredRegister.create(Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE, MyMod.ID), on the mod bus
```

First see whether the game's own effects do it: `{"type": "minecraft:ignite", "duration": {"type": "minecraft:linear", "base": 2.0, "per_level_above_first": 2.0}}` is `setSecondsOnFire(2 * level)`.

```json
"minecraft:post_attack": [ { "enchanted": "attacker", "affected": "victim", "effect": { "type": "mymod:pull" } } ]
```

`doPostHurt` (an armor that answers): `"enchanted": "victim", "affected": "attacker"`.

- Do not take `LivingDamageEvent.Post` for it: that comes before the knockback, which then halves every push or pull. It looks right in the
  code and is weaker in the game (filmed side by side: a target that landed behind the attacker only hopped on the spot).
- Both ran only after a hit that did damage, and so does `post_attack`.

The name comes from `description`, so the language key stays as it was.

Sources: primer 1.21 "Enchantments" (ChampionAsh5357); docs 1.21.1 `resources/server/enchantments`; NeoForge news 21.0 (13 June 2024); the vanilla files in the 1.21.1 jar; the order of the calls: bytecode of `Player.attack` in both jars; weights and anvil costs: `Enchantments.bootstrap` in 1.21.1 against `Enchantment.Rarity` in 1.20.1.
