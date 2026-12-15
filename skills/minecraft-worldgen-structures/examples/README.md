# Examples

All examples use the namespace `mymod` and the **1.21.1** data layout
(singular folders). For 1.20.1 rename `loot_table/` to `loot_tables/`,
`structure/` (NBT) to `structures/`, `tags/block/` to `tags/blocks/`, and
write int providers with a nested `value` (the lint tells you where).

| Folder | What it is |
|---|---|
| `ruined_watchtower/` | A complete jigsaw structure: structure, structure set (36/12, unique salt, kept away from villages), three pools (3 base variants, optional broken top, optional camp pieces), two processor lists (light weathering with 1-3 suspicious gravel, heavy rot for the top), biome tag, rot tag, chest and archaeology loot. |
| `ores/` | Tin ore as a common ore (iron-middle numbers) plus a hills-only band, both with stone and deepslate targets; NeoForge 1.21.1 biome modifiers and the Forge 1.20.1 one. Fabric does the same in code (see `references/biomes-and-dimensions.md`). |
| `ai-bad/` | The same ideas written the way an AI usually writes them. Every file has at least one problem. Use it to see what the lint catches. |
| `lint-fixtures/` | A small irregular tower base in NBT that passes the lint. It is a test piece made by script, **not art**: real pieces are built in game and saved with a structure block. |

The watchtower pools point at pieces (`base_a`, `base_b_collapsed`, `top_broken`, ...)
that you build in game and save into `data/mymod/structure/ruined_watchtower/`.

Try the lint:
```bash
python ../scripts/worldgen_lint.py --target 1.21.1 ruined_watchtower ores/data lint-fixtures   # clean
python ../scripts/worldgen_lint.py --target 1.21.1 ai-bad                                       # 4 errors, ~27 warnings
python ../scripts/worldgen_lint.py --target 1.20.1 ruined_watchtower                            # folder and int-provider problems
```
