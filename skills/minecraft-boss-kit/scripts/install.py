#!/usr/bin/env python3
"""install.py - put the boss kit into a mod, and new bosses into the kit.

    python install.py PATH_TO_MOD                                             the kit only
    python install.py PATH_TO_MOD --boss frost_giant --phases 3               and a new boss: class, registration, egg, loot table, settings, a plain figure
    python install.py PATH_TO_MOD --boss frost_giant --from frost_giant       the same, but starting from the finished example
    python install.py PATH_TO_MOD --helper sporeling --size 0.6 0.8           a small mob that a boss can call (Attack.adds)
    options: --title "Frost Giant"  --size 1.9 4.0  --egg 7188a0 e6f8f6  --geckolib  --dry-run  --modid x --package com.a.b --loader forge|neoforge

Plain Python 3.8+, no packages. Forge 1.20.1 and NeoForge 1.21.1. Run it again after an update of the kit: it replaces its own files, but never
BossSettings.java, Bosses.java, BossesClient.java and the classes of your bosses.
"""
import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
KIT = ROOT / "kit"
OLD_PACKAGE, OLD_ID = "com.example.examplemod", "examplemod"
VERSIONS = {"forge": "forge-1.20.1", "neoforge": "neoforge-1.21.1"}
YOURS = {"BossSettings.java", "Bosses.java", "BossesClient.java"}
MARK = "BOSSES. install.py --boss puts new ones here"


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
    if "BossLoader.init" in text:
        return text if package + ".boss.BossLoader" in text else None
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
        return text[:marker.end()] + f"\t\t{package}.boss.BossLoader.init({bus});\n" + text[marker.end():]
    if re.match(r"\s*(?:super|this)\s*\(", text[at:]):
        at = text.index(";", at) + 1
    if loader == "forge":
        body = text[at:text.find("\n    }", at)]
        local = re.search(r"\bIEventBus\s+(\w+)\s*=[^;]*;", body)
        if local:
            at, bus = at + local.end(), local.group(1)
    text = text[:at] + f"\n        BossLoader.init({bus});" + text[at:]
    new = f"import {package}.boss.BossLoader;\n"
    first = re.search(r"(?m)^import ", text)
    if first:
        return text[:first.start()] + new + text[first.start():]
    return re.sub(r"(?m)^(\s*package\s+[\w.]+\s*;[^\n]*\n)", lambda m: m.group(1) + "\n" + new, text, count=1)


def before_mark(text, new):
    line = re.search(r"(?m)^[ \t]*//.*" + re.escape(MARK) + r".*$", text)
    if not line:
        return None
    return text[:line.start()] + new.rstrip("\n") + "\n" + ("\n" if new.lstrip().startswith("/**") else "") + text[line.start():]


def entity_class(package, cls, constant, name, title, geckolib, loader):
    core = "" if loader == "neoforge" else "core."
    if not geckolib:
        return f"""package {package}.boss;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** {title}. Its fight is BossSettings.{constant}. */
public class {cls} extends BossMob {{
    public {cls}(EntityType<? extends {cls}> type, Level level) {{
        super(type, level, BossSettings.{constant});
    }}
}}
"""
    return f"""package {package}.boss;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.{core}animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.{core}animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** {title}. Its fight is BossSettings.{constant}, its animations are played by BossGeo. */
public class {cls} extends BossMob implements GeoEntity {{
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public {cls}(EntityType<? extends {cls}> type, Level level) {{
        super(type, level, BossSettings.{constant});
    }}

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {{
        BossGeo.controllers(this, controllers);
    }}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {{
        return cache;
    }}
}}
"""


def main():
    ap = argparse.ArgumentParser(description="Put the boss kit into a Forge 1.20.1 or NeoForge 1.21.1 mod.")
    ap.add_argument("mod", type=Path)
    ap.add_argument("--boss", help="id of a new boss, like frost_giant")
    ap.add_argument("--helper", help="id of a small mob that a boss calls")
    ap.add_argument("--from", dest="like", help="start from this folder in examples/ instead of a plain figure")
    ap.add_argument("--title", help="its name in the game. Default: from the id")
    ap.add_argument("--phases", type=int, default=2)
    ap.add_argument("--size", type=float, nargs=2, metavar=("WIDTH", "HEIGHT"), default=(1.7, 3.0), help="hit box in blocks, body without arms")
    ap.add_argument("--egg", nargs=2, metavar=("COLOUR", "SPOTS"), default=("6b6f73", "e0b24a"))
    ap.add_argument("--geckolib", action="store_true", help="the boss uses a GeckoLib model")
    ap.add_argument("--modid")
    ap.add_argument("--package", help="where the kit goes: its files land in PACKAGE.boss. Default: beside the mod class")
    ap.add_argument("--loader", choices=VERSIONS)
    ap.add_argument("--dry-run", action="store_true")
    a = ap.parse_args()
    java, res = a.mod / "src/main/java", a.mod / "src/main/resources"
    if not java.is_dir():
        stop(f"{java} is not there. Give the folder that holds build.gradle")
    if a.boss and not re.fullmatch(r"[a-z][a-z0-9_]*", a.boss):
        stop("--boss is an id: small letters, digits and _")
    if a.helper and (a.boss or not re.fullmatch(r"[a-z][a-z0-9_]*", a.helper)):
        stop("--helper is an id: small letters, digits and _. One boss or one helper at a time")
    if a.like and not (ROOT / "examples" / a.like / "settings.txt").is_file():
        stop(f"there is no example {a.like}. There is " + ", ".join(p.name for p in sorted((ROOT / 'examples').iterdir()) if p.name != "starter"))
    if not 1 <= a.phases <= 4:
        stop("--phases: 1 to 4")
    loader = a.loader or find_loader(res)
    path, text, package, modid = mod_class(java, a.modid)
    modid = a.modid or modid
    there = next((p for p in java.rglob("BossSettings.java")), None)
    mcreator = package.startswith("net.mcreator.") or "user code block mod constructor" in text
    if a.package:
        package = a.package
    elif there:                                                    # an update goes where the kit already is
        package = re.search(r"(?m)^\s*package\s+([\w.]+)\.boss\s*;", read(there)).group(1)
    elif mcreator:                                                 # its own package can be emptied when it regenerates
        package = "net." + str(modid)
    if not modid:
        stop("cannot read the mod id. Add --modid")
    goal, assets, data = java.joinpath(*package.split("."), "boss"), res / "assets" / modid, res / "data" / modid
    said, written = [], {}

    def put(target, content, note=""):
        content = content.encode("utf-8") if isinstance(content, str) else content
        said.append(("would write " if a.dry_run else "wrote ") + str(target.relative_to(a.mod)) + note)
        written[target] = content
        if not a.dry_run:
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(content)

    def now(target):
        return written[target].decode("utf-8") if target in written else read(target)

    def own(content):
        return content.replace(OLD_PACKAGE, package).replace(OLD_ID, modid)

    sources = sorted((KIT / "common").glob("*.java")) + sorted((KIT / VERSIONS[loader]).glob("*.java"))
    if a.geckolib or (goal / "BossGeo.java").exists():
        sources += sorted((KIT / "geckolib" / VERSIONS[loader]).glob("*.java"))
    fresh = same = 0
    for source in sources:
        target = goal / source.name
        if source.name in YOURS and target.exists():
            said.append("kept " + str(target.relative_to(a.mod)) + ", it is yours")
        elif target.exists() and read(target) == own(read(source)):
            same += 1
        elif target.exists():
            put(target, own(read(source)), ", REPLACED: it was older or had been changed by hand. The kit's own files are not kept")
        else:
            fresh += 1
            put(target, own(read(source)))
            said.pop()
    if fresh:
        said.append(f"{'would write' if a.dry_run else 'wrote'} the kit, {fresh} classes, into {goal.relative_to(a.mod)}")
    if same:
        said.append(f"the kit is there already and up to date, {same} classes")
    for source in sorted((KIT / "assets" / OLD_ID).rglob("*.png")):
        target = assets / source.relative_to(KIT / "assets" / OLD_ID)
        if not target.exists() or target.read_bytes() != source.read_bytes():
            put(target, source.read_bytes())

    wired = wire(text, path.stem, loader, package)
    if wired is None:
        said.append(f"DO BY HAND: in the constructor of {path.name} add  {package}.boss.BossLoader.init(modBus);  with the mod's IEventBus")
    elif wired != text:
        put(path, wired, ", one line in the constructor")

    def extras(name, title, drop, least, most):
        """Egg, names, loot table."""
        put(assets / "models/item" / f"{name}_spawn_egg.json", json.dumps({"parent": "minecraft:item/template_spawn_egg"}) + "\n")
        lang = assets / "lang/en_us.json"
        try:
            words = json.loads(read(lang)) if lang.exists() else {}
        except ValueError as ex:
            stop(f"{lang} is not valid JSON: {ex}. The files before it are written")
        words.setdefault(f"entity.{modid}.{name}", title)
        words.setdefault(f"item.{modid}.{name}_spawn_egg", f"{title} Spawn Egg")
        put(lang, json.dumps(words, indent=2, ensure_ascii=False) + "\n", ", names added")
        loot = data / ("loot_table" if loader == "neoforge" else "loot_tables") / "entities" / f"{name}.json"
        if not loot.exists():
            put(loot, json.dumps({"type": "minecraft:entity", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": drop,
                "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": least, "max": most}}]}]}] if drop else []}, indent=2) + "\n", ", what it drops: yours to choose")

    if a.boss:
        name, constant = a.boss, a.boss.upper()
        cls = "".join(w.capitalize() for w in name.split("_"))
        title = a.title or " ".join(w.capitalize() for w in name.split("_"))
        if (goal / f"{cls}.java").exists():
            stop(f"{cls}.java is there already")
        if cls.startswith("Boss") or (goal / f"{cls}.java") in written:
            stop("this name clashes with a file of the kit, take another id")
        size, egg = a.size, a.egg
        folder = ROOT / "examples" / (a.like or "starter")
        settings = read(folder / "settings.txt")
        if a.like:
            about = json.loads(read(folder / "about.json"))
            settings = settings.replace(a.like.upper(), constant).replace(f'"{a.like}"', f'"{name}"')
            size = about["size"] if tuple(a.size) == (1.7, 3.0) else a.size
            egg = about["egg"] if tuple(a.egg) == ("6b6f73", "e0b24a") else a.egg
            if a.phases != 2 and a.phases != about["phases"]:
                said.append(f"note: the example has {about['phases']} phases. Change phaseAt and the phases of its attacks for another number")
        else:
            n = a.phases
            lines = {1: "", 2: "0.5f", 3: "0.66f, 0.33f", 4: "0.75f, 0.5f, 0.25f"}[n]
            speed = ", ".join(f"{0.24 + 0.025 * i:.3f}f" for i in range(n))
            pause = ", ".join(str(34 - 5 * i) for i in range(n))
            settings = settings.replace("PHASES", f"        phaseAt = new float[]{{{lines}}};\n        phaseSpeed = new float[]{{{speed}}};\n        phasePause = new int[]{{{pause}}};") \
                .replace("LATE", ", ".join(str(i) for i in range(2, n + 1)) or "1").replace("CONSTANT", constant).replace("NAME.", title + ".").replace("NAME", name)
        put(goal / f"{cls}.java", entity_class(package, cls, constant, name, title, a.geckolib, loader))
        w, h = (f"{v:g}F" for v in size)
        holder = f"DeferredHolder<EntityType<?>, EntityType<{cls}>>" if loader == "neoforge" else f"RegistryObject<EntityType<{cls}>>"
        look = f'        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(Bosses.{constant}.get(), context -> new BossGeo.Renderer<>(context, "{name}", {size[0] * 0.55:.2f}F)));' \
            if a.geckolib else f'        vanilla(modBus, Bosses.{constant}, "{name}", {cls}Cubes::create, {size[0] * 0.55:.2f}F);'
        for file, new in (("BossSettings.java", settings),
                          ("Bosses.java", f'    public static final {holder} {constant} = boss("{name}", {cls}::new, {w}, {h}, 0x{egg[0]}, 0x{egg[1]});'),
                          ("BossesClient.java", look)):
            done = before_mark(now(goal / file), new)
            if done is None:
                said.append(f"DO BY HAND: {file} has lost its line '// {MARK}'. Add:\n{new}")
            else:
                put(goal / file, done, f", {constant} added")
        spec = a.mod / "boss_models" / f"{name}.json"
        source = folder / (f"{a.like}.json" if a.like else "starter.json")
        put(spec, re.sub(r'"name": "(?:NAME|' + re.escape(a.like or "NAME") + r')",', f'"name": "{name}",', read(source), count=1))
        extras(name, title, "minecraft:diamond", 3, 6)

    if a.helper:
        name, constant = a.helper, a.helper.upper()
        cls, title = "".join(w.capitalize() for w in name.split("_")), a.title or " ".join(w.capitalize() for w in name.split("_"))
        if re.search(r"\b" + constant + r"\b", now(goal / "Bosses.java")):
            stop(f"{name} is there already")
        if "helper(" not in now(goal / "Bosses.java"):
            stop("Bosses.java and BossesClient.java are from an older kit. Copy the method helper(...) from kit/" + VERSIONS[loader] + " into both, then run this again")
        w, h = (f"{v:g}F" for v in (a.size if tuple(a.size) != (1.7, 3.0) else (0.6, 0.9)))
        holder = "DeferredHolder<EntityType<?>, EntityType<BossHelper>>" if loader == "neoforge" else "RegistryObject<EntityType<BossHelper>>"
        for file, new in (("BossSettings.java", f"""    /** {title}. Called by a boss: adds = "{modid}:{name}" in one of its attacks. */
    public static final Helper {constant} = new Helper() {{{{
        health = 6;                                 // one blow of an iron sword
        damage = 2;
        speed = 0.29f;
    }}}};"""),
                          ("Bosses.java", f'    public static final {holder} {constant} = helper("{name}", BossSettings.{constant}, {w}, {h}, 0x{a.egg[0]}, 0x{a.egg[1]});'),
                          ("BossesClient.java", f'        helper(modBus, Bosses.{constant}, "{name}", {cls}Cubes::create, {float(w[:-1]) * 0.55:.2f}F);')):
            done = before_mark(now(goal / file), new)
            if done is None:
                said.append(f"DO BY HAND: {file} has lost its line '// {MARK}'. Add:\n{new}")
            else:
                put(goal / file, done, f", {constant} added")
        put(a.mod / "boss_models" / f"{name}.json", read(ROOT / "examples/helper/helper.json").replace('"name": "NAME"', f'"name": "{name}"', 1))
        extras(name, title, None, 0, 0)

    print("\n".join(said))
    print(f"\n{loader}, mod id {modid}. The fight: {(goal / 'BossSettings.java').relative_to(a.mod)}")
    if a.boss or a.helper:
        print(f"Now the body: change boss_models/{a.boss or a.helper}.json, then\n  python {Path(__file__).with_name('boss_model.py')} {a.mod / 'boss_models' / ((a.boss or a.helper) + '.json')} --preview {(a.boss or a.helper) + '_look.png'} --into {a.mod}" + (" --geckolib" if a.geckolib else ""))
        if not a.geckolib:
            print("It does not compile before that: the cubes come from there.")
        print(f"In the game: /summon {modid}:{a.boss or a.helper}, survival mode")
    if a.boss:
        print(f"Size of the hit box, egg colours: its line in {(goal / 'Bosses.java').relative_to(a.mod)}. Shadow: BossesClient.java")
    if mcreator:
        print("MCreator: the Java stands outside its package, so it stays. If en_us.json loses the names when MCreator writes it anew, add them in its Localization editor.")


if __name__ == "__main__":
    main()
