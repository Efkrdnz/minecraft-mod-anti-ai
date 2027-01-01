#!/usr/bin/env python3
"""install.py - put the impact frame into a mod: Java, shaders, sounds, and the one line in the mod class.

    python install.py PATH_TO_MOD                     finds loader, mod id and package by itself
    python install.py PATH_TO_MOD --dry-run           says what it would do
    python install.py PATH_TO_MOD --modid x --package com.a.b --loader forge|neoforge

Plain Python 3.8+, no packages. Forge 1.20.1 and NeoForge 1.21.1. Run it again after an update of the kit: it replaces
its own files, but never an ImpactSettings.java that is already there.
"""
import argparse
import json
import re
import sys
from pathlib import Path

KIT = Path(__file__).resolve().parent.parent / "kit"
OLD_PACKAGE, OLD_ID = "com.example.examplemod", "examplemod"
VERSIONS = {"forge": "forge-1.20.1", "neoforge": "neoforge-1.21.1"}
SUBTITLES = {"gather": "Blade is drawn back", "swing": "Blade cuts the air", "crack": "Heavy hit cracks", "body": "Heavy hit lands",
             "ring": "Blade rings", "debris": "Chips fall"}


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
    if "ImpactLoader.init" in text:
        return text if package + ".impact.ImpactLoader" in text else None
    ctor = re.search(r"\bpublic\s+" + re.escape(name) + r"\s*\(([^)]*)\)\s*(?:throws[^{]*)?\{", text)
    if loader == "forge":
        bus = "net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus()"
    else:
        m = ctor and re.search(r"\bIEventBus\s+(\w+)", ctor.group(1))
        if not m:
            return None
        bus = m.group(1)
    if not ctor:
        return None
    at = ctor.end()
    marker = re.search(r"[ \t]*// Start of user code block mod constructor[^\n]*\n", text)     # MCreator keeps what stands here
    if marker:                                                     # and drops imports it does not know
        return text[:marker.end()] + f"\t\t{package}.impact.ImpactLoader.init({bus});\n" + text[marker.end():]
    if re.match(r"\s*(?:super|this)\s*\(", text[at:]):
        at = text.index(";", at) + 1
    if loader == "forge":
        body = text[at:text.find("\n    }", at)]
        local = re.search(r"\bIEventBus\s+(\w+)\s*=[^;]*;", body)
        if local:
            at, bus = at + local.end(), local.group(1)
    text = text[:at] + f"\n        ImpactLoader.init({bus});" + text[at:]
    new = f"import {package}.impact.ImpactLoader;\n"
    first = re.search(r"(?m)^import ", text)
    if first:
        return text[:first.start()] + new + text[first.start():]
    return re.sub(r"(?m)^(\s*package\s+[\w.]+\s*;[^\n]*\n)", lambda m: m.group(1) + "\n" + new, text, count=1)


def main():
    ap = argparse.ArgumentParser(description="Put the impact frame into a Forge 1.20.1 or NeoForge 1.21.1 mod.")
    ap.add_argument("mod", type=Path)
    ap.add_argument("--modid")
    ap.add_argument("--package", help="where the kit goes: its files land in PACKAGE.impact. Default: beside the mod class")
    ap.add_argument("--loader", choices=VERSIONS)
    ap.add_argument("--dry-run", action="store_true")
    a = ap.parse_args()
    java, res = a.mod / "src/main/java", a.mod / "src/main/resources"
    if not java.is_dir():
        stop(f"{java} is not there. Give the folder that holds build.gradle")
    loader = a.loader or find_loader(res)
    path, text, package, modid = mod_class(java, a.modid)
    modid = a.modid or modid
    there = next((p for p in java.rglob("ImpactSettings.java")), None)
    mcreator = package.startswith("net.mcreator.") or "user code block mod constructor" in text
    if a.package:
        package = a.package
    elif there:                                                    # an update goes where the kit already is
        package = re.search(r"(?m)^\s*package\s+([\w.]+)\.impact\s*;", read(there)).group(1)
    elif mcreator:                                                 # its own package can be emptied when it regenerates
        package = "net." + str(modid)
    if not modid:
        stop("cannot read the mod id. Add --modid")
    goal, assets = java.joinpath(*package.split("."), "impact"), res / "assets" / modid
    said = []

    def put(target, data, note=""):
        said.append(("would write " if a.dry_run else "wrote ") + str(target.relative_to(a.mod)) + note)
        if not a.dry_run:
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(data)

    def own(data):
        return data.replace(OLD_PACKAGE, package).replace(OLD_ID, modid).encode("utf-8")

    for source in sorted((KIT / "common").glob("*.java")) + sorted((KIT / VERSIONS[loader]).glob("*.java")):
        target = goal / source.name
        if source.name == "ImpactSettings.java" and target.exists():
            said.append("kept " + str(target.relative_to(a.mod)) + ", it holds your numbers")
        else:
            put(target, own(read(source)))
    setup = next(iter(java.rglob("editor/EditorSetup.java")), None)     # minecraft-effect-editor came first: let its drawn slash wait in our hit-stop
    if setup:
        code = read(setup)
        linked = re.sub(r"return false;(\s*// impact frame)", rf"return {package}.impact.ImpactClock.holdsEffects();\1", code)
        if linked != code:
            put(setup, linked.encode("utf-8"), ", the drawn slash now waits in the hit-stop")
    for source in sorted((KIT / "assets" / OLD_ID).rglob("*")):
        if source.is_dir() or source.name == "sounds.json" or source.name.endswith(".preview.json"):
            continue
        target = assets / source.relative_to(KIT / "assets" / OLD_ID)
        put(target, source.read_bytes() if source.suffix == ".ogg" else own(read(source)))
    for name, new in (("sounds.json", json.loads(own(read(KIT / "assets" / OLD_ID / "sounds.json")))),
                      ("lang/en_us.json", {f"subtitles.{modid}.impact.{k}": v for k, v in SUBTITLES.items()})):
        target = assets / name
        try:
            old = json.loads(read(target)) if target.exists() else {}
        except ValueError as ex:
            stop(f"{target} is not valid JSON: {ex}. Nothing was changed in it, the files before it are written")
        if any(k not in old for k in new):
            put(target, (json.dumps({**old, **{k: v for k, v in new.items() if k not in old}}, indent=2, ensure_ascii=False) + "\n").encode("utf-8"), f", {len(new)} entries added")

    wired = wire(text, path.stem, loader, package)
    if wired is None:
        said.append(f"DO BY HAND: in the constructor of {path.name} add  {package}.impact.ImpactLoader.init(modBus);  with the mod's IEventBus")
    elif wired != text:
        put(path, wired.encode("utf-8"), ", one line in the constructor")
    print("\n".join(said))
    print(f"\n{loader}, mod id {modid}. Everything to tune: {(goal / 'ImpactSettings.java').relative_to(a.mod)}")
    print("At the end of that file stands what starts it. Now: every vanilla crit, with any weapon.")
    print(f'  One weapon only: CRIT_WEAPONS = Set.of("{modid}:the_item_id"). Not on crits, because an ability starts it: ON_CRIT = null')
    if mcreator:
        print("MCreator: the Java stands outside its package, so it stays. If sounds.json or en_us.json lose the entries when MCreator\n"
              "  writes them anew, run install.py again: it only puts back what is missing.")


if __name__ == "__main__":
    main()
