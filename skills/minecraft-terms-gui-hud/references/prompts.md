# Vague prompt to precise prompt

Copy one, change the numbers, delete what does not apply. The versions named are
examples. Each "Why" says what a term is doing, so you can swap it for another one.

## 1. Resource bar

**Vague:** "Add a cool mana bar."

**Rewritten:** "Show mana as 10 pips, 9x9 on an 8px pitch, sprites full/half/empty, 4-color
blue ramp with a 1px dark outline and no box behind. Anchor to the right stack above food
and add 10 to `rightHeight`. Contextual: hide 60 ticks after full. When mana is spent, swap
to a `_blink` set for 3 ticks on, 3 off, 20 ticks total. NeoForge 1.21.1 layer above
`FOOD_LEVEL`. No bar, no number, no glow."

**Why:** *pips* sets the shape, *anchor* the place, *contextual* the quiet, *sprite swap* the
motion, *limited palette* and *figure and ground* the art. The last line blocks the default.

## 2. Ability cooldown

**Vague:** "Show the cooldown of my dash."

**Rewritten:** "One 18x18 slot sprite left of the off-hand slot with a 16x16 dash icon that
reads as a silhouette. Cooldown sweep: overlay shrinking from the top in 16 whole-pixel
steps. Ready: 3-tick bright frame and one soft click. Bound key in small text at the
bottom-right through `getTranslatedKeyMessage()`. No seconds, no text."

**Why:** *cooldown sweep* turns time into a shape, *silhouette* keeps the icon readable at
16px, the *keybind component* stays right after rebinding.

## 3. Boss bar

**Vague:** "Make an epic boss health bar."

**Rewritten:** "182x5 boss bar with a drawn stone frame, notches at 75, 50 and 25% where the
phases change. Damage ghost: the lost part stays in a pale stone color for 20 ticks, then
drops in one step, and a new hit restarts it. Frame sprite changes once per phase (3 frames,
more cracks). Name in plain white text. No shaking, no gradient, no percentage."

**Why:** *notches* tell the player what the value means, the *damage ghost* shows hit size,
phase frames replace "epic" with something that can be drawn.

## 4. Ability picker

**Vague:** "Add a menu to choose between my 6 abilities."

**Rewritten:** "Radial menu on hold R, 6 fixed sprite sectors, release to pick, 12px dead zone
cancels. Highlighted sector is its own sprite with a white outline. Abilities on cooldown show
the sweep on their icon. Name of the current pick in the center only. HUD layer, not a
`Screen`, so walking still works. Opens in one frame, no blur, no rotation."

**Why:** *radial menu* with *fixed* sectors builds muscle memory, the *dead zone* gives a way
out, *widget states* replace scaling the slice.

## 5. Machine screen

**Vague:** "Create a modern GUI for my crusher."

**Rewritten:** "Vanilla-faithful 176x166 screen on the 18px slot grid. Nine-slice raised panel,
inset slots. Hierarchy: 26x26 output frame first, then the 24x16 arrow, the rest panel gray.
Arrow is a cropped progress sprite. Empty-slot silhouettes for ore and fuel. If it cannot run,
crossed arrow sprite with a one-line reason as a tooltip. Energy as a 12x48 segmented gauge,
numbers only in its tooltip. Quick-move sends fuel to fuel and ore to input."

**Why:** "modern" is replaced by *slot grid*, *bevel* and *hierarchy*. The *silhouettes* and the
*blocked state* remove all label text.

## 6. Filter screen

**Vague:** "Let players filter items in my pipe."

**Rewritten:** "3x3 ghost slots in one sunken tray, with a slot frame that differs from real
slots. Click with an item copies it at count 1 and the player keeps the stack, right-click
clears. One allow/deny toggle: two drawn icons that differ in shape as well as color, with a
tooltip. Accept drops from JEI. Player inventory in the vanilla place."

**Why:** *ghost item* states the rule that nothing is stored, *common region* groups the nine
slots, *redundant coding* makes the toggle work without color.

## 7. Item tooltip

**Vague:** "Add a detailed tooltip to my sword."

**Rewritten:** "Name plus one gray line: what the right-click does and its cost. Damage and speed
as real attribute modifiers. Two more lines behind Shift, with the hint shown in gray. Keybind
component for the ability key. Rarity rare. No symbols, no lore, no bold."

**Why:** *progressive disclosure* sets the length, *attribute lines* keep stats vanilla,
gray instead of dark gray passes the *contrast ratio*.

## 8. Stored contents

**Vague:** "Show what is inside the backpack."

**Rewritten:** "Image tooltip component on line 2: up to 5 item icons on an 18px pitch, then '+N'
in gray. Fill level as the item bar (0 to 13px, one fixed color), hidden when empty."

**Why:** *tooltip component* replaces a list of words, *item bar* shows fullness without
opening anything.

## 9. Machine status without a screen

**Vague:** "Show the player how full the tank is."

**Rewritten:** "Diegetic: 5 fill stages on the block model behind a glass front, plus a
comparator output. Exact amount only in the tooltip of the item or in the block's own screen."

**Why:** *diegetic* removes a whole screen. The exact number still has a home for players who
need it.

## 10. Target marker

**Vague:** "Highlight the enemy I marked."

**Rewritten:** "Spatial marker: 7x7 sprite billboarded 0.5 blocks above the mob, 2 frames of 10
ticks, crimson with a dark outline. Hidden past 24 blocks, without line of sight and on F1. One
target at a time. No outline glow, no HUD text."

**Why:** *spatial* puts it on the target, the limits stop *clutter*.

## 11. Config screen

**Vague:** "Make a nice settings menu."

**Rewritten:** "Config screen from vanilla widgets with `HeaderAndFooterLayout`: title, options in
two 150px columns, Done in the footer. Group by what the player sees: HUD, Combat, Sound. Each
option name starts with its key noun and has a one-line tooltip. The HUD position option has a
live preview. Tab order top-left to bottom-right, first focus on the first option."

**Why:** *layout containers* give vanilla spacing, *information scent* fixes the names, *focus*
makes it usable without a mouse.

## 12. Screen with its own theme

**Vague:** "Make the spellbook screen look magical."

**Rewritten:** "Skeuomorphic: an open book, 2 pages, paper as the only main material and ink as
the only accent. Spells as 16x16 icons in a loose 4-column grid with 8px negative space, no
boxes. Hover shows the name, locked spells are ink silhouettes. Page arrows are drawn sprites
with a highlighted state."

**Why:** *skeuomorphism* turns "magical" into an object, *negative space* replaces frames,
*silhouette* covers the locked state.

## 13. Phone or tablet item

**Vague:** "Make a phone GUI like a real smartphone."

**Rewritten:** "Phone body drawn as a pixel object, screen area 100x160 GUI pixels, no mixels. Apps
as 16x16 icons in a 4-column grid with names under them in the vanilla font. Each app: one title
line, one list clipped with scissor, one action. Empty state line per app. Back is the same
button in the same place everywhere, and Escape goes back one page."

**Why:** a phone is the one place a flat UI fits, so *mixels* and one shared *palette* keep it in
the game. *Scissor*, *empty state* and *external consistency* make it behave like an app.

## 14. First-time hint

**Vague:** "Add a tutorial."

**Rewritten:** "When the ability unlocks: one toast with its icon and a line under 30 characters.
Then a key hint above the hotbar with the bound key, shown until it was used 3 times. Nothing
in chat. The details go to the guide book."

**Why:** *toast* for rare news, *keybind component* for the right key, *progressive disclosure*
for the rest.

## 15. Repair a screen that already looks generated

**Vague:** "This GUI looks bad, fix it."

**Rewritten:** "Audit this screen in this order and fix each point: 1) replace every `fill()` panel
with a nine-slice sprite, 2) light from the top-left on every bevel, 3) all positions on whole
pixels and slots on the 18px grid, 4) one loud element only, 5) delete clutter and list what you
removed, 6) three sprites per control, 7) numbers moved into tooltips, 8) text at 4.5:1 or better.
Do not change what the screen does."

**Why:** a term per step gives the agent something to check, and the last line keeps it from
rebuilding the logic.
