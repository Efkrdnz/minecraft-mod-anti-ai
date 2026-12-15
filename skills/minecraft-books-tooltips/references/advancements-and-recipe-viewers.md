# Advancement trees and JEI / EMI / REI info pages

## Advancements

### What AI-made trees look like
- One flat list: 25 advancements all hanging off the root, all `task` frames.
- Titles that repeat the item: "Obtain Mana Crystal", "Craft Mana Staff",
  "Use Mana Staff". Or the opposite: "Ascension of the Arcane Sovereign".
- Descriptions that are marketing: "Begin your journey into the mystical arts!"
- Every advancement announces to chat and shows a toast.
- Root icon is a vanilla item (a book, a nether star), background is
  `stone.png` or a recolored vanilla block, or a 512px image.

### What hand-made trees do
- **Shape follows progression.** Root = the first thing the player touches (the
  first ore, the first ritual). Branches = the real paths through the mod. 8-20
  advancements is plenty for most mods. Depth 4-6.
- **Icons are the mod's own items**, each the item you get or use for that step.
- **Frames mean something**:
  - `task` (square): normal steps.
  - `goal` (rounded): a long-term target the player sets out for (reach a
    dimension, build the big machine).
  - `challenge` (spiky, toast says "Challenge Complete!"): hard or rare feats, a
    few per mod at most, usually with an XP reward.
- **Titles: 1-4 words, a bit playful**, often a pun or a phrase, like vanilla
  ("Hot Stuff", "Ice Bucket Challenge", "Hidden in the Depths", "Isn't It Iron
  Pick"). Not the item name, not "Obtain X".
- **Descriptions: one sentence saying what to do**, sometimes with a small wink.
  "Charge an altar with a crystal." Not lore.
- **Background**: a 16x16 tile of a block from your mod (it tiles across the
  tab), drawn in the mod's style. Example: `examples/grids/adv_tile_runic.grid`.
  Path in the JSON is the full texture path, for example
  `mymod:textures/gui/advancements/backgrounds/runic.png`.
- **Hidden** for spoilers (secret dimensions, boss kills) so they appear only when
  done. Not for normal steps.
- `announce_to_chat` true for goals and challenges, false or default for small
  steps if the mod has many of them. `show_toast` true is fine; it's vanilla.
- **Layout**: let the game place them, or place children so branches don't
  cross. Lines are drawn by vanilla; don't add your own.

### Before / after

| Before | After |
|---|---|
| "Obtain Mana Crystal" / "Get a mana crystal" | "Shiny Rock" / "Mine a mana crystal" |
| "Master of the Arcane" / "Unleash the full power of the staff!" | "Overcharged" / "Cast a spell at full mana" (challenge) |
| "Enter the Void Realm" / "Embark on a journey to the realm beyond reality" | "Don't Look Down" / "Enter the Void" (goal) |

### Code
Datagen per loader (check the signature in your workspace; names below are
Mojang mappings):
- Forge 1.20.1: `ForgeAdvancementProvider` with `AdvancementGenerator`s;
  `Advancement.Builder.advancement().parent(..).display(icon, title, desc,
  background, FrameType.TASK, showToast, announce, hidden).addCriterion(..).save(consumer, id)`.
- NeoForge 1.21.1: `AdvancementProvider` with `AdvancementGenerator`s;
  `FrameType` is now `AdvancementType`; `save` returns an `AdvancementHolder` to
  use as the parent.
- Fabric 1.21.1: `FabricAdvancementProvider#generateAdvancement`; same builder.
- Use `Component.translatable("advancements.mymod.shiny_rock.title")` and
  `.description` keys, never literals.

## JEI / EMI / REI info pages

Info pages explain how to get or use something that has no normal recipe (a mob
drop, a ritual, an in-world interaction). They are a sticky note, not a wiki page.

### Rules
- **1-3 short sentences.** How to get it, or what to do with it. Nothing else.
- No title line inside the text (the viewer shows the item), no "Info:" or
  "Tip:" prefix, no symbols, no colors.
- If there is a real in-world "recipe" (drop an item on a block, right-click a
  block with something), consider a **custom recipe category** with drawn
  background and arrow sprites instead of an info page. It reads better and
  players can click through it.
- Category backgrounds and arrows are sprites in the style of the mod (draw them
  like a container screen), not `fill()` boxes.
- Lang keys: `jei.mymod.info.mana_crystal`, `emi.mymod.info.mana_crystal`,
  or one shared `info.mymod.mana_crystal` used by all viewers.

| Before | After |
|---|---|
| "✦ The Mana Crystal is a powerful arcane resource! It can be found deep underground and is used to craft many magical items. Tip: Use a Fortune pickaxe for more crystals! ✦" | "Found below Y 0 near amethyst geodes. Fortune gives more." |

### API pointers (check your viewer version)
- JEI: `IModPlugin#registerRecipes(IRecipeRegistration r)` then
  `r.addIngredientInfo(stack, VanillaTypes.ITEM_STACK, Component...)`
  (newer JEI also has `addItemStackInfo(stack, Component...)`).
- EMI: `EmiPlugin#register(EmiRegistry r)` then
  `r.addRecipe(new EmiInfoRecipe(List.of(EmiStack.of(item)), List.of(Component...), id))`.
- REI: `DefaultInformationDisplay.createFromEntry(EntryStacks.of(item), title).lines(Component...)`
  registered in the client plugin's `registerDisplays`.
- All of these are optional dependencies: put the plugin class behind the
  viewer's own entrypoint so the mod loads without it.
