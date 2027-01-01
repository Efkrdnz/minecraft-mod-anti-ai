#!/usr/bin/env python3
"""install.py - put ready abilities into a mod: Java, shaders, sheets, sounds, and the one line in the mod class.

    python install.py PATH_TO_MOD beam                one of them, or several: beam dash charge domain, or all
    python install.py PATH_TO_MOD beam --dry-run      says what it would do
    python install.py PATH_TO_MOD beam --modid x --package com.a.b --loader forge|neoforge

Plain Python 3.8+, no packages. Forge 1.20.1 and NeoForge 1.21.1. Run it again to add another ability or after an update of the kit:
abilities that are already in the mod stay, and a settings file that is there is never overwritten. Every other file of the kit is written anew.
"""
import argparse
import json
import re
import sys
from pathlib import Path

KIT = Path(__file__).resolve().parent.parent / "kit"
OLD_PACKAGE, OLD_ID, FOLDER = "com.example.examplemod", "examplemod", "ability"
VERSIONS = {"forge": "forge-1.20.1", "neoforge": "neoforge-1.21.1"}
PARTS = json.loads((KIT / "parts.json").read_text(encoding="utf-8"))
ABILITIES = PARTS["abilities"]


def stop(text):
    sys.exit("install.py: " + text)


def read(path):
    return path.read_text(encoding="utf-8")


def find_loader(res):
    found = [name for name, toml in (("neoforge", "neoforge.mods.toml"), ("forge", "mods.toml"))
             if any((base / "META-INF" / toml).is_file() for base in (res, res.parent / "templates"))]
    if len(found) != 1:
        stop("cannot tell the loader. Add --loader forge or --loader neoforge" if found or not (res / "fabric.mod.json").is_file()
             else "this is a Fabric mod. There is no ready wiring for Fabric: see references/how-it-works.md")
    return found[0]


def mod_class(java, modid):
    """The class with @Mod for both sides: (path, text, package, mod id)."""
    hits = []
    for path in sorted(java.rglob("*.java")):
        text = read(path)
        m = re.search(r"@Mod\s*\(([^)]*)\)", text)
        if not m or "Dist.CLIENT" in m.group(1):
            continue
        arg = m.group(1).split("=")[-1].strip()
        if arg.startswith('"'):
            found = arg.strip('"')
        else:
            const = arg.split(".")[-1]
            source = "\n".join(read(p) for p in java.rglob("*.java")) if "." in arg else text
            c = re.search(r"\bString\s+" + re.escape(const) + r'\s*=\s*"([a-z0-9_]+)"', source)
            found = c.group(1) if c else None
        if modid in (None, found):
            hits.append((path, text, re.search(r"(?m)^\s*package\s+([\w.]+)\s*;", text).group(1), found))
    if len(hits) != 1:
        stop(f"found {len(hits)} classes with @Mod. Name the mod with --modid" if hits else "found no class with @Mod under " + str(java))
    return hits[0]


def wire(text, name, loader, package):
    """The mod class with the one line in its constructor, or None when that has to be done by hand."""
    if "AbilityLoader.init" in text:
        return text if package + ".ability.AbilityLoader" in text else None
    ctor = re.search(r"\bpublic\s+" + re.escape(name) + r"\s*\(([^)]*)\)\s*(?:throws[^{]*)?\{", text)
    if not ctor:
        return None
    param = re.search(r"\bIEventBus\s+(\w+)", ctor.group(1))
    if param:
        bus = param.group(1)
    elif loader == "forge":
        bus = "net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus()"
    else:
        return None
    at = ctor.end()
    marker = re.search(r"[ \t]*// Start of user code block mod constructor[^\n]*\n", text)     # MCreator keeps what stands here
    if marker:                                                     # and drops imports it does not know
        return text[:marker.end()] + f"\t\t{package}.ability.AbilityLoader.init({bus});\n" + text[marker.end():]
    if re.match(r"\s*(?:super|this)\s*\(", text[at:]):
        at = text.index(";", at) + 1
    if loader == "forge" and not param:
        local = re.search(r"\bIEventBus\s+(\w+)\s*=[^;]*;", text[at:text.find("\n    }", at)])
        if local:
            at, bus = at + local.end(), local.group(1)
    text = text[:at] + f"\n        AbilityLoader.init({bus});" + text[at:]
    new = f"import {package}.ability.AbilityLoader;\n"
    first = re.search(r"(?m)^import ", text)
    if first:
        return text[:first.start()] + new + text[first.start():]
    return re.sub(r"(?m)^(\s*package\s+[\w.]+\s*;[^\n]*\n)", lambda m: m.group(1) + "\n" + new, text, count=1)


def lists(names, package):
    """The two generated classes that say which abilities are in this mod."""
    kits = [ABILITIES[n]["class"] for n in names]
    head = f"package {package}.ability;\n\n/** Written by install.py: which abilities are in this mod. Run it again to add one. */\n"
    both = head + "final class AbilityKits {\n    /** /ability beam: casts it at once, without a cooldown. Operators only. False before a release. */\n    static final boolean TEST_COMMAND = true;\n\n" \
        "    private AbilityKits() {\n    }\n\n    static void load() {\n" + "".join(
            f"        Ability.triggers({k}Settings.ON_RIGHT_CLICK, {k}Settings.ON_SNEAK_RIGHT_CLICK, {k}Settings.ON_KEY, {k}Settings.KEY_ITEMS);\n" for k in kits) + "        AbilitySettings.order();\n    }\n}\n"
    programs = []
    for n in names:
        programs += [p for p in ABILITIES[n]["programs"] if p not in programs]
    lines = []
    for p in programs:
        s = PARTS["programs"][p]
        if s.get("sheet") is False:                                # drawn another way with a shader pack
            continue
        ticks = s.get("ticks") or [row[0] for row in s["rows"]]
        lines.append(f'        AbilitySheets.add("{p}", new AbilitySheets.Sheet({s["cell"][0]}, {s["cell"][1]}, {s["seeds"]}, {s["life"]}, {s.get("head", 0)}, {s.get("tail", 0)}, {", ".join(map(str, ticks))}));\n')
    names_ = ", ".join(f'"{p}"' for p in programs)
    client = f"package {package}.ability;\n\n/** Written by install.py. Client only: how the abilities of this mod are drawn. */\n" + \
        "final class AbilityKitsClient {\n    private AbilityKitsClient() {\n    }\n\n    static void load() {\n" + \
        "".join(f"        AbilityClock.view({k}Settings.class, {k}View::new);\n" for k in kits) + \
        f"        AbilityDraw.programs(AbilityScreen.PAGES, AbilityScreen.BLOW, {names_});\n" + "".join(lines) + "    }\n}\n"
    return both, client, programs


def main():
    ap = argparse.ArgumentParser(description="Put ready abilities into a Forge 1.20.1 or NeoForge 1.21.1 mod.")
    ap.add_argument("mod", type=Path)
    ap.add_argument("ability", nargs="+", choices=[*ABILITIES, "all"])
    ap.add_argument("--modid")
    ap.add_argument("--package", help="where the kit goes: its files land in PACKAGE.ability. Default: beside the mod class")
    ap.add_argument("--loader", choices=VERSIONS)
    ap.add_argument("--dry-run", action="store_true")
    a = ap.parse_args()
    java, res = a.mod / "src/main/java", a.mod / "src/main/resources"
    if not java.is_dir():
        stop(f"{java} is not there. Give the folder that holds build.gradle")
    loader = a.loader or find_loader(res)
    path, text, package, modid = mod_class(java, a.modid)
    modid = a.modid or modid
    there = next(iter(java.rglob("AbilitySettings.java")), None)
    mcreator = package.startswith("net.mcreator.") or "user code block mod constructor" in text
    if a.package:
        package = a.package
    elif there:                                                    # an update goes where the kit already is
        package = re.search(r"(?m)^\s*package\s+([\w.]+)\.ability\s*;", read(there)).group(1)
    elif mcreator:                                                 # its own package can be emptied when it regenerates
        package = "net." + str(modid)
    if not modid:
        stop("cannot read the mod id. Add --modid")
    goal, assets = java.joinpath(*package.split("."), FOLDER), res / "assets" / modid
    wanted = [n for n in ABILITIES if n in a.ability or "all" in a.ability]
    names = [n for n in ABILITIES if n in wanted or (goal / f'{ABILITIES[n]["class"]}Settings.java').exists()]
    said, counts = [], {}

    def put(target, data, note="", group=None):
        if group:
            counts[group] = counts.get(group, 0) + 1
        else:
            said.append(("would write " if a.dry_run else "wrote ") + target.relative_to(a.mod).as_posix() + note)
        if not a.dry_run:
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(data)

    def own(data):
        return data.replace(OLD_PACKAGE, package).replace(OLD_ID, modid).encode("utf-8")

    sources = sorted((KIT / "common").glob("*.java")) + sorted((KIT / VERSIONS[loader]).glob("*.java"))
    for n in names:
        sources += sorted((KIT / n).glob("*.java"))
    strengths = []
    for source in sources:
        target = goal / source.name
        if re.fullmatch(r"(?!Ability)\w+Settings\.java", source.name):
            if target.exists():
                said.append("kept " + target.relative_to(a.mod).as_posix() + ", it holds your numbers")
                mine_ = read(target)
                new = [line.strip() for line in read(source).split("// ====", 2)[-1].splitlines()
                       if (m := re.match(r"\s{4}public (?:static final )?[\w\[\]<>, ]+? (\w+)(?:, \w+)* = (?!add)", line)) and not re.search(r"\b" + m.group(1) + r"\b", mine_)]
                if new:
                    said.append("DO BY HAND: this kit is newer. Add these fields to it, or it does not compile:\n  " + "\n  ".join(own("\n".join(new)).decode().splitlines()))
            else:
                put(target, own(read(source)))
            strengths += re.findall(r'=\s*add\("([^"]+)"', read(target if target.exists() else source))
        else:
            put(target, own(read(source)), group="Java files")
    both, client, programs = lists(names, package)
    if (goal / "AbilityKits.java").exists() and "TEST_COMMAND = false" in read(goal / "AbilityKits.java"):
        both = both.replace("TEST_COMMAND = true", "TEST_COMMAND = false")
    put(goal / "AbilityKits.java", both.encode("utf-8"), group="Java files")
    put(goal / "AbilityKitsClient.java", client.encode("utf-8"), group="Java files")

    kit_assets = KIT / "assets" / OLD_ID
    for name in ["core/ability_quad.vsh", "core/ability_screen.vsh", "core/ability_pages.fsh", "core/ability_pages.json", "core/ability_blow.fsh", "core/ability_blow.json",
                 "include/ability_fx.glsl"] + [f"core/{p}{end}" for p in programs for end in (".fsh", ".json")]:
        put(assets / "shaders" / name, own(read(kit_assets / "shaders" / name)), group="shader files")
    for p in (p for p in programs if PARTS["programs"][p].get("sheet") is not False):
        put(assets / "textures/ability" / (p + ".png"), (kit_assets / "textures/ability" / (p + ".png")).read_bytes(), group="pictures for shader packs")

    def mine(event):
        part = event.split(".")
        return len(part) == 2 or part[1] in names
    sounds = {k: v for k, v in json.loads(read(kit_assets / "sounds.json")).items() if mine(k)}
    for v in sounds.values():
        for s in v["sounds"]:
            file = "sounds/" + s.split(":")[1] + ".ogg"
            put(assets / file, (kit_assets / file).read_bytes(), group="sounds")
    lang = {f"subtitles.{modid}.{k}": v for k, v in PARTS["subtitles"].items() if mine(k)}
    lang[f"key.categories.{modid}.ability"] = "Abilities"
    lang.update({f"key.{modid}.ability.{s}": s.replace("_", " ").capitalize() for s in strengths})
    for name, new in (("sounds.json", json.loads(own(json.dumps(sounds)))), ("lang/en_us.json", lang)):
        target = assets / name
        try:
            old = json.loads(read(target)) if target.exists() else {}
        except ValueError as ex:
            stop(f"{target} is not valid JSON: {ex}. Nothing was changed in it, the files before it are written")
        missing = {k: v for k, v in new.items() if k not in old}
        if missing:
            put(target, (json.dumps({**old, **missing}, indent=2, ensure_ascii=False) + "\n").encode("utf-8"), f", {len(missing)} entries added")

    wired = wire(text, path.stem, loader, package)
    if wired is None:
        said.append(f"DO BY HAND: in the constructor of {path.name} add  {package}.ability.AbilityLoader.init(modBus);  with the mod's IEventBus")
    elif wired != text:
        put(path, wired.encode("utf-8"), ", one line in the constructor")
    print("\n".join(said))
    print(("would write " if a.dry_run else "wrote ") + ", ".join(f"{n} {g}" for g, n in counts.items()))
    print(f"\n{loader}, mod id {modid}. In this mod now: {', '.join(names)}")
    print("Everything to tune, one file each, and at its end what starts the ability:")
    for n in names:
        k = ABILITIES[n]["class"]
        print(f"  {(goal / (k + 'Settings.java')).relative_to(a.mod).as_posix()}")
        have = goal / (k + "Settings.java")
        bound = re.findall(r"\b(ON_\w+) = (Map\.of\([^;]*[^;(]\));", read(have)) if have.exists() else []
        for name, what in bound:
            print(f"    {name} = {what}")
        charge = goal / "ChargeSettings.java"
        if charge.exists() and re.search(r"\bthen = " + k + r"Settings\.", read(charge)):
            print("    loaded by a charge")
        elif n in wanted and not bound:
            print("    nothing starts it yet. For example")
            print(f'    right click with an item: ON_RIGHT_CLICK = Map.of("{modid}:the_item_id", {n.upper()});   a key: ON_KEY = Map.of("r", {n.upper()});')
    print("  Try it in the game: /ability " + (wanted or names)[0])
    if mcreator:
        print("MCreator: the Java stands outside its package, so it stays. If sounds.json or en_us.json lose the entries when MCreator\n"
              "  writes them anew, run install.py again: it only puts back what is missing.")


if __name__ == "__main__":
    main()
