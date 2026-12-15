# Before / after: a machine screen

The request: "make a GUI for my crusher: input slot, output slot, 3 upgrade slots,
energy bar, progress." Code is NeoForge 1.21.1 / Mojang names; see
`../references/loader-notes.md` for Forge 1.20.1 and Fabric 1.21.1.

---

## Before (what an AI writes by default)

```java
public CrusherScreen(CrusherMenu m, Inventory inv, Component t) {
    super(m, inv, t);
    imageWidth = 220; imageHeight = 200;
}

@Override
protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
    int x = leftPos, y = topPos;
    g.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xF0101820, 0xF0182838);
    g.renderOutline(x, y, imageWidth, imageHeight, 0xFF00E5FF);
    for (Slot s : menu.slots)
        g.fill(x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, 0xFF223344);   // flat, no frame
    float e = menu.energy() / (float) menu.maxEnergy();
    int c = e > 0.5f ? 0xFF00FF66 : e > 0.2f ? 0xFFFFCC00 : 0xFFFF3333;
    g.fill(x + 10, y + 20, x + 20, y + 20 + (int) (80 * e), c);            // fills top-down, recolors
    float glow = 0.6f + 0.4f * Mth.sin((minecraft.level.getGameTime() + pt) * 0.2f);
    g.fill(x + 90, y + 50, x + 90 + (int) (40 * menu.progress01()), y + 56,
           FastColor.ARGB32.color((int) (255 * glow), 0, 229, 255));
}

@Override
protected void renderLabels(GuiGraphics g, int mx, int my) {
    g.drawCenteredString(font, "§b§lCRUSHER", imageWidth / 2, 6, 0xFFFFFF);
    g.drawString(font, menu.energy() + " / " + menu.maxEnergy() + " FE", 25, 20, 0x00E5FF);
    g.drawString(font, (int) (menu.progress01() * 100) + "%", 135, 50, 0xFFFFFF);
}
```
Problems a player sees in one second: dark gradient panel with a cyan outline; flat
slots with no frame or bevel; 220x200 so the player inventory is not where
the hand expects it; an energy bar that changes color and fills the wrong way; a
pulsing cyan progress bar; a bold colored centered title; numbers on the panel.

## After (hand-made)

1. Layout on the grid (`layouts/tech_crusher.json`): 176x166, input (56,35), big
   output (116,35), upgrades in the right column (152, 17/35/53), energy gauge at
   (10,17), arrow at (79,34), player inventory (8,84).
2. Parts from `grids/`: `tech_panel` (nine-slice), `slots` frame 2, `big_slot`
   frame 1, `energy_gauge` frames 0/1, `progress_arrow` frames 0/1.
3. `python ../scripts/compose_screen.py layouts/tech_crusher.json -o rendered/textures/gui/container`
   gives `crusher.png` (1.20.1 sheet), `crusher_background.png`, `sprites/energy.png`,
   `sprites/progress.png`, a preview and `crusher_layout.txt`.

```java
private static final ResourceLocation BG = ResourceLocation.fromNamespaceAndPath(MODID, "textures/gui/container/crusher.png");
private static final ResourceLocation ENERGY = ResourceLocation.fromNamespaceAndPath(MODID, "container/crusher/energy");
private static final ResourceLocation ARROW = ResourceLocation.fromNamespaceAndPath(MODID, "container/crusher/progress");

public CrusherScreen(CrusherMenu m, Inventory inv, Component t) {
    super(m, inv, t);
    imageWidth = 176; imageHeight = 166;
    inventoryLabelY = imageHeight - 94;
}

@Override
protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
    g.blit(BG, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    // energy: whole 4px cells, bottom-up
    int cells = (int) ((long) menu.energy() * 11 / Math.max(1, menu.maxEnergy()));
    int h = cells * 4;
    if (h > 0) g.blitSprite(ENERGY, 12, 48, 0, 46 - h, leftPos + 10, topPos + 17 + 46 - h, 12, h);
    // progress: whole pixels, left to right
    int w = menu.progress() * 24 / Math.max(1, menu.maxProgress());
    if (w > 0) g.blitSprite(ARROW, 24, 16, 0, 0, leftPos + 79, topPos + 34, w, 16);
}

@Override
protected void renderTooltip(GuiGraphics g, int mx, int my) {
    super.renderTooltip(g, mx, my);
    if (isHovering(10, 17, 12, 48, mx, my)) {
        g.renderComponentTooltip(font, List.of(
            Component.translatable("tooltip.mymod.energy"),
            Component.literal(String.format("%,d / %,d FE", menu.energy(), menu.maxEnergy()))
                     .withStyle(ChatFormatting.GRAY)), mx, my);
    }
}
```
Labels: none of our own. The default `renderLabels` draws "Crusher" at (8, 6) and
"Inventory" at (8, 72) in `0x404040`, which reads on the mid-gray steel face.

What changed: drawn steel panel with seam and bolts, sunken steel slots on the 18px
grid, deeper output slot, vanilla inventory position, an amber segmented gauge that
fills bottom-up in cells, a plain arrow cropped in whole pixels, numbers only in a
vanilla tooltip. Nothing pulses. It looks like a machine from a mod people have
used for years, not a dashboard.

See `preview/before_after.png` for both versions side by side (a mockup at game scale),
and `rendered/textures/gui/container/crusher_full_preview.png` for the texture alone, and
`kiln_full_preview.png` / `cider_press_full_preview.png` for the vanilla-faithful
and rustic versions of the same rules.
