#!/usr/bin/env python3
"""portcheck.py - put the content check into a mod, or take it out again.

    python portcheck.py add MOD_FOLDER        # the port, or a copy of the old mod
    python portcheck.py remove MOD_FOLDER
    python portcheck.py compare OLD_LIST NEW_LIST
    python portcheck.py enchantments OLD_LIST PORT_FOLDER

"add" copies one test class and one empty test room into the mod and makes sure that a Gradle run for it is there.
Then:  ./gradlew runPortcheckGameTest   (Windows: gradlew.bat runPortcheckGameTest)
The game starts without a window, lists everything the mod adds, uses each thing once and stops. In the run folder it leaves
portcheck-inventory.txt and portcheck-problems.txt. "compare" shows what the old mod has and the port has not, or has differently.
"enchantments" writes the JSON files of the mod's enchantments, and their tags, with the numbers out of the old mod's list.

Plain Python 3.8+, no packages.
"""
import argparse
import json
import os
import re
import shutil
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
KIT = os.path.join(HERE, "..", "kit", "portcheck")


def read(path):
    with open(path, encoding="utf-8", errors="replace") as f:
        return f.read()


def write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(text)


def main_class(mod):
    """(package, mod id) of the class with @Mod."""
    java = os.path.join(mod, "src", "main", "java")
    constants = {}
    found = None
    for folder, _, files in os.walk(java):
        for name in sorted(files):
            if not name.endswith(".java"):
                continue
            text = read(os.path.join(folder, name))
            for m in re.finditer(r"static\s+final\s+String\s+(\w+)\s*=\s*\"([^\"]+)\"", text):
                constants[name[:-5] + "." + m.group(1)] = m.group(2)
            m = re.search(r"^\s*@Mod\s*\(\s*(?:value\s*=\s*)?([\w.]+|\"[^\"]+\")\s*\)", text, re.M)
            package = re.search(r"^\s*package\s+([\w.]+)\s*;", text, re.M)
            if m and package and (found is None or len(package.group(1)) < len(found[0])):
                found = (package.group(1), m.group(1), name[:-5])
    if not found:
        sys.exit("no class with @Mod in " + java)
    package, value, owner = found
    if value.startswith('"'):
        return package, value.strip('"')
    key = value if "." in value else owner + "." + value
    key = ".".join(key.split(".")[-2:])
    if key not in constants:
        sys.exit("cannot read the mod id from @Mod(" + value + ")")
    return package, constants[key]


def loader(mod):
    if os.path.isfile(os.path.join(mod, "src/main/resources/META-INF/neoforge.mods.toml")) or os.path.isfile(
            os.path.join(mod, "src/main/templates/META-INF/neoforge.mods.toml")):
        return "N"
    return "F"


def for_loader(text, which):
    """The kit's class holds both versions: /*F*/ is Forge 1.20.1, /*N*/ is NeoForge 1.21.1, up to the end of the line."""
    out = []
    for line in text.split("\n"):
        start = re.match(r"/\*([FN])\*/", line)
        if start:
            if start.group(1) == which:
                out.append(line[5:])
            continue
        inline = re.search(r"/\*([FN])\*/", line)
        if inline:
            line = line[:inline.start()] + (line[inline.end():] if inline.group(1) == which else "")
        out.append(line)
    return "\n".join(out)


RUN = """
// added by portcheck.py: starts the game without a window, runs the content check, stops
%s {
    runs {
        portcheckGameTest {
            type = "gameTestServer"
            systemProperty '%s.enabledGameTestNamespaces', '%s'
        }
    }
}
"""


# ForgeGradle knows the run by its name. The mods block is left out where configureEach already has one
FORGE_GRADLE = """
// added by portcheck.py: starts the game without a window, runs the content check, stops
minecraft {
    runs {
        gameTestServer {
            workingDirectory project.file('run')
            property 'forge.enabledGameTestNamespaces', '%s'%s
        }
    }
}
tasks.register('runPortcheckGameTest') {
    dependsOn 'runGameTestServer'
}
"""
FORGE_GRADLE_MODS = """
            mods {
                "%s" {
                    source sourceSets.main
                }
            }"""


def paths(mod, package, which):
    folder = "structure" if which == "N" else "structures"
    return (os.path.join(mod, "src/main/java", *package.split("."), "portcheck", "PortCheck.java"),
            lambda mod_id: os.path.join(mod, "src/main/resources/data", mod_id, folder, "portcheck.nbt"))


def add(mod):
    package, mod_id = main_class(mod)
    which = loader(mod)
    java, room = paths(mod, package, which)
    write(java, for_loader(read(os.path.join(KIT, "PortCheck.java")), which).replace("@PACKAGE@", package).replace("@MODID@", mod_id))
    probe = os.path.join(os.path.dirname(java), "PortProbe.java")
    if not os.path.isfile(probe):                                    # it may hold tests of the mod's own
        write(probe, read(os.path.join(KIT, "PortProbe.java")).replace("@PACKAGE@", package))
    os.makedirs(os.path.dirname(room(mod_id)), exist_ok=True)
    shutil.copyfile(os.path.join(KIT, "portcheck.nbt"), room(mod_id))
    gradle = os.path.join(mod, "build.gradle")
    text = read(gradle) if os.path.isfile(gradle) else ""
    if "portcheckGameTest" not in text:
        block = "neoForge" if re.search(r"^\s*neoForge\s*\{", text, re.M) else "legacyForge" if re.search(r"^\s*legacyForge\s*\{", text, re.M) else None
        if block is None and re.search(r"^\s*minecraft\s*\{", text, re.M):
            shared = re.search(r"configureEach\s*\{.*?\bmods\s*\{", text, re.S) or re.search(r"^\s*gameTestServer\s*\{.*?\bmods\s*\{", text, re.S | re.M)
            write(gradle, text.rstrip("\n") + "\n" + FORGE_GRADLE % (mod_id, "" if shared else FORGE_GRADLE_MODS % mod_id))
        elif block is None:
            print("DO BY HAND: build.gradle uses neither ModDevGradle nor ForgeGradle. Add a run of the type gameTestServer yourself.")
        else:
            write(gradle, text.rstrip("\n") + "\n" + RUN % (block, "neoforge" if which == "N" else "forge", mod_id))
    print("added the content check for " + mod_id + ". Now: gradlew runPortcheckGameTest, then look into the folder run/")


def remove(mod):
    package, mod_id = main_class(mod)
    java, room = paths(mod, package, loader(mod))
    for path in (os.path.join(os.path.dirname(java), "PortProbe.java"), java, room(mod_id)):
        if os.path.isfile(path):
            os.remove(path)
        try:
            os.rmdir(os.path.dirname(path))
        except OSError:
            pass
    gradle = os.path.join(mod, "build.gradle")
    text = read(gradle)
    cut = re.sub(r"\n*// added by portcheck\.py:.*\Z", "\n", text, flags=re.S)
    if cut != text:
        write(gradle, cut)
    print("the content check is out of the mod again")


# what is only called differently in the new version
SAME = [
    (r"\bforge:entity_reach\b", "minecraft:player.entity_interaction_range"),
    (r"\bforge:block_reach\b", "minecraft:player.block_interaction_range"),
    (r"\bburn=-1\b", "burn=0"),
    (r"\bforge:entity_gravity\b", "minecraft:generic.gravity"),
    (r"\bforge:swim_speed\b", "neoforge:swim_speed"),
    (r"\bforge:nametag_distance\b", "neoforge:nametag_distance"),
]
# lines that differ between the two games themselves, not because of the mod
GAME = re.compile(r"^(command|game|old_enchantment) \||^item_tag \| .* \| minecraft:tools$|^attribute \| .*forge:step_height")


def load(path):
    lines = {}
    for line in read(path).splitlines():
        if line.count(" | ") < 2 or GAME.match(line):
            continue
        for old, new in SAME:
            line = re.sub(old, new, line)
        kind, thing, text = line.split(" | ", 2)
        if kind == "id" and "portcheck" in text:
            continue
        lines.setdefault((kind, thing), set()).add(text)
    return lines


def renamed_tag(name, kind):
    """the names that a tag of the old game can have now"""
    with open(os.path.join(HERE, "port_rules.json"), encoding="utf-8") as f:
        rules = json.load(f)
    names = set(rules["tags_two"].get(kind, {}).get(name, []))
    known = rules["tags"].get(kind, {}).get(name)
    names |= {known} if known else {"c:" + name[6:]} if name.startswith("forge:") else set()
    return names | {"c:" + name[6:]} if name.startswith("forge:tools") else names


def compare(old_path, new_path):
    old, new = load(old_path), load(new_path)
    old_count = sum(map(len, old.values()))
    lost = changed = 0
    for key in sorted(old):
        kind, thing = key
        missing, extra = sorted(old[key] - new.get(key, set())), sorted(new.get(key, set()) - old[key])
        if kind == "item_tag" or kind == "block_tag":
            missing = [m for m in missing if not renamed_tag(m, "Items" if kind == "item_tag" else "Blocks") & new.get(key, set())]
            extra = []
        if not missing:
            continue
        if len(missing) == len(extra) and kind != "id":
            for m, e in zip(missing, extra):
                changed += 1
                print("DIFFERENT  %-14s %-34s old: %s" % (kind, thing, m))
                print("           %-14s %-34s new: %s" % ("", "", e))
        else:
            for m in missing:
                lost += 1
                print("MISSING    %-14s %-34s %s" % (kind, thing, m))
    gained = [(k, t) for k in new for t in new[k] - old.get(k, set()) if k not in old and k[0] not in ("item_tag", "block_tag")]
    for (kind, thing), text in sorted(gained):
        print("NEW        %-14s %-34s %s" % (kind, thing, text))
    print("%d lines in the old mod, %d missing in the port, %d different, %d new" % (old_count, lost, changed, len(gained)))
    return 1 if lost or changed else 0


# what an old enchantment fitted on, as the item tag of the new game. The first that fits wins
FITS = [("weapon", "diamond_sword diamond_axe"), ("sword", "diamond_sword"), ("mining", "diamond_axe diamond_pickaxe diamond_hoe shears"),
        ("mining_loot", "diamond_axe diamond_pickaxe diamond_hoe"), ("armor", "diamond_helmet diamond_chestplate diamond_leggings diamond_boots"),
        ("head_armor", "diamond_helmet"), ("chest_armor", "diamond_chestplate"), ("leg_armor", "diamond_leggings"), ("foot_armor", "diamond_boots"),
        ("bow", "bow"), ("crossbow", "crossbow"), ("trident", "trident"), ("fishing", "fishing_rod")]
DURABLE = {"elytra", "shield", "bow", "crossbow", "trident", "fishing_rod", "diamond_sword", "diamond_boots"}
ANVIL = {10: 1, 5: 2, 2: 4, 1: 8}


def fits(names):
    """the item tag for a list of items, or None. The vanilla tags hold a few items more or less than the old category."""
    have = set(names)
    if DURABLE <= have:
        return "#minecraft:enchantable/" + ("vanishing" if "compass" in have else "durability")
    if {"elytra", "carved_pumpkin", "diamond_helmet", "diamond_boots"} <= have <= {"elytra", "carved_pumpkin", "shield", "diamond_helmet", "diamond_chestplate", "diamond_leggings", "diamond_boots"}:
        return "#minecraft:enchantable/equippable"
    for tag, items in FITS:
        if have - {"elytra", "carved_pumpkin"} == set(items.split()):
            return "#minecraft:enchantable/" + ("sharp_weapon" if tag == "weapon" else tag)
    return None


def cost(values):
    step = values[1] - values[0] if len(values) > 1 else 0
    even = all(b - a == step for a, b in zip(values, values[1:]))
    return {"base": values[0], "per_level_above_first": step}, even


def steps(entries, kind, own=None):
    """damage=[all@1=1.0, all@2=1.5] as an effect with a value for each level"""
    found = {}
    for name, level, value in re.findall(r"([\w+]+)@(\d)=([-\d.]+)", entries):
        found.setdefault(name, {})[int(level)] = float(value)
    if "all" in found:
        found = {"all": found["all"]}
    out = []
    for name, levels in sorted(found.items()):
        first = levels.get(1, 0.0)
        effect = {"effect": {"type": "minecraft:add", "value": {"type": "minecraft:linear", "base": first, "per_level_above_first": round(levels.get(2, first) - first, 4)}}}
        if kind == "damage" and name != "all":
            tag = {"undead": "sensitive_to_smite", "arthropod": "sensitive_to_bane_of_arthropods", "aquatic": "sensitive_to_impaling", "illager": "illager"}[name]
            effect["requirements"] = {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"type": "#minecraft:" + tag}}
        if kind == "protection":
            tags = [{"expected": False, "id": "minecraft:bypasses_invulnerability"}]
            if name.startswith("is_"):
                tags.insert(0, {"expected": True, "id": "minecraft:" + name})
            elif name != "all":                                  # no tag of the game holds exactly these: one of the mod's own
                tags.insert(0, {"expected": True, "id": "@OWN@"})
                own.append(name.split("+"))
            effect["requirements"] = {"condition": "minecraft:damage_source_properties", "predicate": {"tags": tags}}
        out.append(effect)
    return out


def enchantments(inventory, port):
    """writes data/ID/enchantment/*.json and the tags of the port from the list that the check made in the OLD mod"""
    resources = os.path.join(port, "src", "main", "resources")
    if not os.path.isdir(resources):
        sys.exit("no src/main/resources in " + port)
    lines = [l.split(" | ", 2) for l in read(inventory).splitlines() if l.count(" | ") >= 2]
    effects = {i: t for k, i, t in lines if k == "old_enchantment"}
    tags, count = {}, 0
    for kind, full, text in lines:
        if kind != "enchantment":
            continue
        if full not in effects:
            sys.exit("this list is from the port. The numbers must come from the old mod: run the check there")
        value = dict(re.findall(r"(\w+)=(\[[^\]]*\]|\S+)", text))
        items = lambda key: [x for x in value[key].strip("[]").split(", ") if x]
        mod, name = full.split(":")
        path = os.path.join(resources, "data", mod, "enchantment", name + ".json")
        notes = []
        low, even_low = cost([int(re.match(r"-?\d+", c).group()) for c in items("costs")])
        high, even_high = cost([int(re.sub(r"^-?\d+-", "", c)) for c in items("costs")])
        if not (even_low and even_high):
            notes.append("the costs do not grow by the same step, only the first step was taken: " + value["costs"])
        on = fits(items("on"))
        if not on:
            on = "#%s:enchantable/%s" % (mod, name)
            tags.setdefault("tags/item/enchantable/%s|%s" % (name, mod), set()).update("minecraft:" + x for x in items("on"))
            notes.append("fits on an unusual set of items: check data/%s/tags/item/enchantable/%s.json, it holds only what was tried" % (mod, name))
        table = fits(items("table_items")) if items("table_items") != items("on") else on
        slots = items("slots")
        if set(slots) >= {"head", "chest", "legs", "feet"}:
            slots = ["armor"] + [s for s in slots if s not in ("head", "chest", "legs", "feet")]
        if set(slots) == {"mainhand", "offhand"}:
            slots = ["hand"]
        data = {"description": {"translate": "enchantment.%s.%s" % (mod, name)}, "supported_items": on}
        if table and table != on:
            data["primary_items"] = table
        elif not table and value["in_table"] == "true":
            notes.append("the enchanting table offered it for other items than the anvil: " + value["table_items"])
        weight = int(value["weight"])
        data.update({"weight": weight, "max_level": len(items("costs")), "min_cost": low, "max_cost": high, "anvil_cost": ANVIL.get(weight, 4), "slots": slots or ["mainhand"]})
        if items("against"):
            data["exclusive_set"] = items("against") if len(items("against")) > 1 else items("against")[0]
        old = dict(re.findall(r"(damage|protection)=(\[[^\]]*\])", effects[full]))
        made = {}
        for word, component in (("damage", "minecraft:damage"), ("protection", "minecraft:damage_protection")):
            own = []
            if steps(old.get(word, ""), word, own):
                made[component] = steps(old[word], word, own)
            if own:
                made[component] = json.loads(json.dumps(made[component]).replace("@OWN@", "%s:%s_protects" % (mod, name)))
                tags.setdefault("tags/damage_type/%s_protects|%s" % (name, mod), set()).update("minecraft:" + x for x in own[0])
                notes.append("it protects from " + ", ".join(own[0]) + ". Damage types of other mods are not in data/%s/tags/damage_type/%s_protects.json" % (mod, name))
        if made:
            data["effects"] = made
        if os.path.exists(path):
            print("kept     %s: the file is there already" % full)
        else:
            os.makedirs(os.path.dirname(path), exist_ok=True)
            write(path, json.dumps(data, indent=2) + "\n")
            count += 1
            print("written  %s: fits %s, slots %s%s" % (full, on, data["slots"], ", effects " + ", ".join(made) if made else ", no effects: what it does stays in the code"))
        for n in notes:
            print("  LOOK   " + n)
        # one tag puts a normal enchantment into table, trades and loot. The rest is said one by one
        places = {"in_enchanting_table": value["in_table"], "tradeable": value["in_trades"], "on_random_loot": value["in_loot"], "curse": value["curse"]}
        if value["in_table"] == value["in_trades"] == value["in_loot"] == "true" and value["curse"] == "false":
            places = {"non_treasure": "true"}
        elif value["in_table"] == "false":
            places["treasure"] = "true"
        for tag, yes in places.items():
            if yes == "true":
                tags.setdefault("tags/enchantment/%s|minecraft" % tag, set()).add(full)
    for key, values in sorted(tags.items()):
        file, mod = key.split("|")
        path = os.path.join(resources, "data", mod, *file.split("/")) + ".json"
        there = json.loads(read(path)) if os.path.exists(path) else {"values": []}
        there["values"] += [v for v in sorted(values) if v not in there["values"]]
        os.makedirs(os.path.dirname(path), exist_ok=True)
        write(path, json.dumps(there, indent=2) + "\n")
        print("tag      data/%s/%s.json" % (mod, file))
    print("%d enchantments written" % count)


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("what", choices=["add", "remove", "compare", "enchantments"])
    parser.add_argument("path")
    parser.add_argument("second", nargs="?")
    args = parser.parse_args()
    if args.what == "compare":
        if not args.second:
            parser.error("compare needs two files")
        sys.exit(compare(args.path, args.second))
    if args.what == "enchantments":
        if not args.second:
            parser.error("enchantments needs the list of the old mod and the folder of the port")
        sys.exit(enchantments(args.path, args.second))
    (add if args.what == "add" else remove)(args.path)


if __name__ == "__main__":
    main()
