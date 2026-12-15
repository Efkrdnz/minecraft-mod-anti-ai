# minecraft-mod-anti-ai

Claude Code skills that stop AI-made Minecraft mods from looking AI-made.

Ask an AI for a mana bar and you get a black box with an orange border and an
orange fill. Ask for a spell and you get 1,000 dust particles in a perfect ring,
or a bloom shader that looks like a different game. Ask for an item and you get
"✦ Ethereal Blade of the Void ✦". These skills teach the model what hand-made
mods do instead: textured, nine-slice, vanilla-consistent UI; frame-animated
sprite particles; small hue-shifted pixel art; plain vanilla-style wording.

Works for any loader and version (Forge, NeoForge, Fabric, MCreator; 1.20.1,
1.21.x and others). Loader-specific API notes are included where they differ.

> **TR:** Yapay zekânın yaptığı Minecraft modlarını "yapay zekâ yapmış" gibi
> göstermeyen Claude Code skill seti. Hepsi aynı görünen siyah kutu + renkli
> çerçeve overlay'ler, 360 partikülden halkalar, her şeye shader, "✦ Ethereal
> Blade ✦" isimler yerine: dokulu, vanilla tarzı GUI; elle çizilmiş kare kare
> sprite efektler; az renkli piksel art; sade isimler.

## Skills

| Skill | Use it for |
|---|---|
| [`minecraft-anti-ai-style`](skills/minecraft-anti-ai-style/SKILL.md) | Always-on house style and the 10 main tells. Routes to the others. |
| [`minecraft-gui-hud`](skills/minecraft-gui-hud/SKILL.md) | Screens, HUD overlays, resource bars, cooldowns. Vanilla palette, nine-slice, HUD registration per loader. |
| [`minecraft-ability-vfx`](skills/minecraft-ability-vfx/SKILL.md) | Abilities, spells, particles, projectiles, beams, screen effects. Sprite particles instead of math loops and shaders. |
| [`minecraft-pixel-art`](skills/minecraft-pixel-art/SKILL.md) | Every PNG. Hand-placed pixel grids, hue-shifted ramps, lint for generated-looking textures. |
| [`minecraft-content-voice`](skills/minecraft-content-voice/SKILL.md) | Names, lang files, tooltips, lore, chat/action bar, mod pages. |
| [`minecraft-ai-tells-audit`](skills/minecraft-ai-tells-audit/SKILL.md) | Review pass before calling a feature done. Grep script + checklist. |

## Tools

- `skills/minecraft-pixel-art/scripts/pixelgrid.py`: write pixel art as an ASCII grid
  with a palette, get PNG frames, sprite strips, `.png.mcmeta` and enlarged previews.
- `skills/minecraft-pixel-art/scripts/texture_lint.py`: flags textures with too many
  colors, gradients, soft alpha, pure-black outlines, or the flat "AI panel".
- `skills/minecraft-ai-tells-audit/scripts/find_tells.sh`: greps a mod's source and
  lang files for AI-look patterns (fill-only GUIs, sine pulsing, 360-degree
  particle loops, shaders, chat spam, hype words, emoji).

Python scripts need Pillow: `python -m pip install pillow`.

## Install

**As personal skills** (all projects):
```bash
git clone https://github.com/Efkrdnz/minecraft-mod-anti-ai.git
cp -r minecraft-mod-anti-ai/skills/* ~/.claude/skills/
```
On Windows: copy the folders in `skills\` to `%USERPROFILE%\.claude\skills\`.

**For one mod project**: copy `skills/*` into `<mod>/.claude/skills/`.

**As a Claude Code plugin**: this repo has a `.claude-plugin/plugin.json`, so you
can add it through a plugin marketplace that points at this repo.

Then just work as usual. Claude loads the matching skill when you ask for a GUI,
an ability, a texture or item names. You can also ask directly:
"run the minecraft-ai-tells-audit skill on this mod".

## Philosophy

- Minecraft is pixel art. Draw it, don't compute it.
- Copy vanilla's habits, not its assets.
- Fewer, drawn things beat many generated things.
- Defaults, not bans: if you want a shader or a modern UI, ask for it.
- Honest placeholders: the AI says which art still needs a human pass.

## Example

`skills/minecraft-pixel-art/examples/ember.grid` is a 4-frame 8x8 fire ember drawn
by hand in text:

```bash
python skills/minecraft-pixel-art/scripts/pixelgrid.py \
  skills/minecraft-pixel-art/examples/ember.grid -o out/ember --preview 16
```

## License

MIT, see [LICENSE](LICENSE).
