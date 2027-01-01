#!/usr/bin/env python3
"""install.py - put the effect editor and the slash drawing screen into a mod: Java, textures, texts, and the one line in the mod class.

    python install.py PATH_TO_MOD                     finds loader, mod id and package by itself
    python install.py PATH_TO_MOD --dry-run           says what it would do
    python install.py PATH_TO_MOD --only editor       only the sliders, the other screen is switched off. --only slash: only the drawing screen, for a mod that goes to players
    python install.py PATH_TO_MOD --modid x --package com.a.b --loader forge|neoforge

Plain Python 3.8+, no packages. Forge 1.20.1 and NeoForge 1.21.1. Run it again after an update of the kit or after another kit was added: it
replaces its own Java files, but never EditorSetup.java, SlashSettings.java, the texture or a drawn slash that is already there.
"""
import argparse
import json
import re
import sys
from pathlib import Path

KIT = Path(__file__).resolve().parent.parent / "kit"
OLD_PACKAGE, OLD_ID = "com.example.examplemod", "examplemod"
VERSIONS = {"forge": "forge-1.20.1", "neoforge": "neoforge-1.21.1"}
YOURS = {"EditorSetup.java", "SlashSettings.java"}
GRADLE_MARK = "'effect_editor'"
GRADLE = """
// Effect editor: the settings classes go into the jar as text as well, for their comments and for saving. Added by install.py
processResources {
    from('src/main/java') {
        include '**/*Settings.java'
        into 'effect_editor'
        rename { it + '.txt' }
    }
}
"""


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


def newer(kept, kit):
    """A file of the user's stays, but the kit's other classes may read a field that came later: those lines go in at the end."""
    names = lambda text: re.findall(r"(?m)^    public static [\w<>, ]+? (\w+)(?:, \w+)* = [^\n]*$", text)
    there = set(re.findall(r"\b(\w+)\s*=", kept))
    lines = [l for l in kit.splitlines() if (m := names(l)) and m[0] not in there]
    end = kept.rstrip().rfind("}")
    return kept[:end] + "\n    // ================================================================ new in this version of the kit\n" + "\n".join(lines) + "\n" + kept[end:] if lines else kept


def wire(text, name, loader, package):
    """The mod class with the one line in its constructor, or None when that has to be done by hand."""
    if "EditorLoader.init" in text:
        return text if package + ".editor.EditorLoader" in text else None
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
        return text[:marker.end()] + f"\t\t{package}.editor.EditorLoader.init({bus});\n" + text[marker.end():]
    if re.match(r"\s*(?:super|this)\s*\(", text[at:]):
        at = text.index(";", at) + 1
    if loader == "forge":
        body = text[at:text.find("\n    }", at)]
        local = re.search(r"\bIEventBus\s+(\w+)\s*=[^;]*;", body)
        if local:
            at, bus = at + local.end(), local.group(1)
    text = text[:at] + f"\n        EditorLoader.init({bus});" + text[at:]
    new = f"import {package}.editor.EditorLoader;\n"
    first = re.search(r"(?m)^import ", text)
    if first:
        return text[:first.start()] + new + text[first.start():]
    return re.sub(r"(?m)^(\s*package\s+[\w.]+\s*;[^\n]*\n)", lambda m: m.group(1) + "\n" + new, text, count=1)


def main():
    ap = argparse.ArgumentParser(description="Put the effect editor into a Forge 1.20.1 or NeoForge 1.21.1 mod.")
    ap.add_argument("mod", type=Path)
    ap.add_argument("--modid")
    ap.add_argument("--package", help="where the kit goes: its files land in PACKAGE.editor. Default: beside the mod class")
    ap.add_argument("--loader", choices=VERSIONS)
    ap.add_argument("--only", choices=("editor", "slash"))
    ap.add_argument("--dry-run", action="store_true")
    a = ap.parse_args()
    java, res = a.mod / "src/main/java", a.mod / "src/main/resources"
    if not java.is_dir():
        stop(f"{java} is not there. Give the folder that holds build.gradle")
    loader = a.loader or find_loader(res)
    path, text, package, modid = mod_class(java, a.modid)
    modid = a.modid or modid
    if not modid:
        stop("cannot read the mod id. Add --modid")
    there = next((p for p in java.rglob("EditorSetup.java")), None)
    mcreator = package.startswith("net.mcreator.") or "user code block mod constructor" in text
    if a.package:
        package = a.package
    elif there:                                                    # an update goes where the kit already is
        package = re.search(r"(?m)^\s*package\s+([\w.]+)\.editor\s*;", read(there)).group(1)
    elif mcreator:                                                 # its own package can be emptied when it regenerates
        package = "net." + modid
    goal, assets = java.joinpath(*package.split("."), "editor"), res / "assets" / modid
    said = []

    def put(target, data, note=""):
        said.append(("would write " if a.dry_run else "wrote ") + str(target.relative_to(a.mod)) + note)
        if not a.dry_run:
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(data)

    def own(data):
        return data.replace(OLD_PACKAGE, package).replace(OLD_ID, modid)

    for source in sorted((KIT / "common").glob("*.java")) + sorted((KIT / VERSIONS[loader]).glob("*.java")):
        target, code = goal / source.name, own(read(source))
        if source.name in YOURS and target.exists():
            code = newer(read(target), code)
        if source.name == "EditorSetup.java":
            if a.only:
                for name in ("EDITOR", "SLASH"):
                    code = re.sub(rf"\bboolean {name} = (?:true|false);", f"boolean {name} = {str(name == a.only.upper()).lower()};", code)
            clock = next(iter(java.rglob("ImpactClock.java")), None)
            if clock:                                              # the drawn slash waits in the hit-stop of the impact frame
                where = re.search(r"(?m)^\s*package\s+([\w.]+)\s*;", read(clock)).group(1)
                code = re.sub(r"return false;(\s*// impact frame)", f"return {where}.ImpactClock.holdsEffects();\\1", code)
        if target.exists() and read(target) == code:
            said.append(f"kept {target.relative_to(a.mod)}" + (", it holds your settings" if source.name in YOURS else ""))
        else:
            put(target, code.encode("utf-8"))
    for source in sorted((KIT / "assets" / OLD_ID).rglob("*")):
        if source.is_dir() or source.name == "en_us.json":
            continue
        target = assets / source.relative_to(KIT / "assets" / OLD_ID)
        if target.exists():
            same = target.read_bytes() == source.read_bytes()
            said.append(f"kept {target.relative_to(a.mod)}" + ("" if same else ", it differs from the kit's. Delete it to get the new one"))
        else:
            put(target, source.read_bytes())
    target = assets / "lang/en_us.json"
    new = json.loads(own(read(KIT / "assets" / OLD_ID / "lang/en_us.json")))
    new[f"key.categories.{modid}"] = modid.replace("_", " ").title()
    try:
        old = json.loads(read(target)) if target.exists() else {}
    except ValueError as ex:
        stop(f"{target} is not valid JSON: {ex}. Nothing was changed in it, the files before it are written")
    if any(k not in old for k in new):
        put(target, (json.dumps({**old, **{k: v for k, v in new.items() if k not in old}}, indent=2, ensure_ascii=False) + "\n").encode("utf-8"), ", new entries added")

    gradle = next((p for p in (a.mod / "mcreator.gradle", a.mod / "build.gradle") if p.is_file()), None)     # MCreator writes build.gradle anew
    if gradle is None:
        said.append("DO BY HAND: no build.gradle. Have the build copy src/main/java/**/*Settings.java to effect_editor/**/*Settings.java.txt in the jar. Without it a "
                    "jar outside the project shows no comments and no sections")
    elif not any(GRADLE_MARK in read(p) for p in (a.mod / "mcreator.gradle", a.mod / "build.gradle") if p.is_file()):
        put(gradle, (read(gradle).rstrip() + "\n" + GRADLE).encode("utf-8"), ", one block at the end")

    wired = wire(text, path.stem, loader, package)
    if wired is None:
        said.append(f"DO BY HAND: in the constructor of {path.name} add  {package}.editor.EditorLoader.init(modBus);  with the mod's IEventBus")
    elif wired != text:
        put(path, wired.encode("utf-8"), ", one line in the constructor")
    print("\n".join(said))
    setup = goal / "EditorSetup.java"
    text = read(setup) if setup.exists() else read(KIT / "common/EditorSetup.java")
    on = {k: f"boolean {k} = true;" in text and (setup.exists() and not a.dry_run or a.only in (None, k.lower())) for k in ("EDITOR", "SLASH")}
    print(f"\n{loader}, mod id {modid}. In the game:")
    if on["EDITOR"]:
        shown = [p.stem for p in sorted(java.rglob("*Settings.java")) if p.name != "SlashSettings.java"]
        print("K opens the sliders. Settings classes in this mod: " + (", ".join(shown) or 'none yet. Make one for the effect: "A settings class" in SKILL.md'))
        print(f"Before a release: EDITOR = false in {setup.relative_to(a.mod)}")
    if on["SLASH"]:
        print("J opens the drawing screen, with a sword in the hand. Which weapons, damage, reach: SlashSettings.java")
        props = a.mod / "gradle.properties"
        low = re.search(r"\[\s*21\.1\.(\d+)\b", read(props) if props.is_file() else "")
        if loader == "neoforge" and low and int(low.group(1)) < 100:
            print(f"The mod says it runs from NeoForge 21.1.{low.group(1)} on. The kit needs SweepAttackEvent, which came in late September 2024: "
                  "raise the lower end of the range, best to the version it is built with")
    if mcreator:
        print("MCreator: the Java stands outside its package, so it stays. If en_us.json loses the entries when MCreator writes it anew, run install.py again.")


if __name__ == "__main__":
    main()
