# MCreator workspaces

How to know one: a `*.mcreator` file, a folder `elements/`, `mcreator.gradle`, or the comment "This file will be REGENERATED on each build" in the main class.

**Do not run the port on the whole workspace and hand it back as a workspace.** MCreator writes its Java and JSON from `elements/`. Everything that the port changed in generated files is overwritten at the next build. MCreator can make the 1.21.1 code by itself, better than a script.

## The way

1. Copy the workspace folder. The copy is the port, the original stays.
2. Open the copy in a MCreator that has both generators. 2024.4 and 2025.1 have Forge 1.20.1 and NeoForge 1.21.1. Newer ones have NeoForge 1.21.1 without Forge 1.20.1 (there is a separate plugin for that one).
3. Workspace settings, generator: NeoForge 1.21.1. MCreator writes all unlocked elements anew. This click is the user's: MCreator has a window and no command line for it.
4. What MCreator does not do, and what this skill is for:
   - **Locked elements**: their code stays the 1.20.1 code. Their recipes and tags too: they lie in the old folders and are silently not read.
   - **Custom code blocks**, between `// Start of user code block` and `// End of user code block`: kept as text, not translated.
   - **Own classes** outside of the generated packages, and "Custom element" files.
   - Elements that the new generator does not know: MCreator lists them when it switches.

## Porting those parts

Run the script on the ORIGINAL workspace into a scratch folder and take from its result only the files for the parts above:

```
python scripts/port.py "MyWorkspace" "MyWorkspace-scratch"
```

Then put these files into the switched copy, with MCreator closed. Lock an element (in MCreator: right click, lock) before changing its file, or it is overwritten. Keep generated names: where the switched workspace has another class or method name than the scratch port (for example `MyModModItems`, the network class, `queueServerWork`), the switched workspace is right.

Build in MCreator, then go on with the errors as in the skill.

## Without MCreator

If the user wants to leave MCreator, the port of the whole folder is an ordinary mod. Say plainly that it can not be opened in MCreator after that. The script keeps `apply from: 'mcreator.gradle'` if it is there; delete that line and `elements/` then.

## Not tested

Nobody ran this with a real workspace or a MCreator window. What stands here is from MCreator's own source and wiki. The Java code that MCreator writes for 1.20.1 was read in its templates, and the script knows its shapes (`addNetworkMessage`, `RegistryObject` helpers, the tick work queue), but no whole generated mod was ported. Tell the user, and keep the backup.

Sources: MCreator repository, `plugins/generator-1.20.1`, `generator-1.21.1`, tags 2024.4, 2025.1, 2026.3; https://mcreator.net/wiki/locking-code ; https://mcreator.net/wiki/combining-mcreator-generated-code-custom-code ; locked recipes after a switch: https://mcreator.net/node/121075 (26 Dec 2025). Read on 30 Dec 2026.
