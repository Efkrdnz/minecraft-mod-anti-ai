"""Things that the old game knew from the Java class and the new one reads from a data file. Without the file nothing complains:
the axe is there, digs and hits, and no enchantment goes on it. Used by port.py, before the Java is changed."""
import json
import re

TOOLS = {"SwordItem": ["minecraft:swords"], "PickaxeItem": ["minecraft:pickaxes"], "AxeItem": ["minecraft:axes"], "ShovelItem": ["minecraft:shovels"], "HoeItem": ["minecraft:hoes"],
         "BowItem": ["minecraft:enchantable/bow", "minecraft:enchantable/durability"], "CrossbowItem": ["minecraft:enchantable/crossbow", "minecraft:enchantable/durability"],
         "TridentItem": ["minecraft:enchantable/trident", "minecraft:enchantable/durability"], "FishingRodItem": ["minecraft:enchantable/fishing", "minecraft:enchantable/durability"],
         "ShearsItem": ["minecraft:enchantable/mining", "minecraft:enchantable/durability"], "DiggerItem": ["minecraft:enchantable/mining", "minecraft:enchantable/mining_loot", "minecraft:enchantable/durability"],
         "ElytraItem": ["minecraft:enchantable/equippable", "minecraft:enchantable/durability"], "ShieldItem": ["minecraft:enchantable/durability"]}
ARMOR = {"HELMET": "minecraft:head_armor", "CHESTPLATE": "minecraft:chest_armor", "LEGGINGS": "minecraft:leg_armor", "BOOTS": "minecraft:foot_armor"}
MAPS = {"COMPOSTABLES": ("item/compostables", "chance"), "STRIPPABLES": ("block/strippables", "stripped_block")}


def registered(sources):
    """(source, position, constant, name, class, arguments) for each register("name", () -> new Class(arguments)), helpers with another name too"""
    for s in sources:
        for m in re.finditer(r"\b[a-z]\w*\s*\(\s*\"", s.code):
            end = s.closing(s.code.index("(", m.start()))
            name = re.match(r"([^\"]*)\"\s*,", s.text[m.end():])
            if not name:
                continue
            body = s.code[m.end() + name.end():end]
            new = re.match(r"\s*\(\s*\)\s*->\s*(?:\{\s*return\s+)?new\s+([\w.]+)\s*\(", body)
            ref = re.match(r"\s*([\w.]+)\s*::\s*new\s*$", body)
            if not (new or ref):
                continue
            constant = re.search(r"(\w+)\s*=\s*[\w.\s]*$", s.code[:m.start()])
            yield s, m.start(), constant.group(1) if constant else None, name.group(1), (new or ref).group(1), body


def base_of(mod, name, bases):
    seen = set()
    name = name.split(".")[-1]
    while name and name not in seen:
        if name in bases:
            return name
        seen.add(name)
        name = re.sub(r"<.*", "", (mod.supers.get(name) or "")).split(".")[-1]
    return None


def class_text(sources, name):
    for s in sources:
        for c in s.classes():
            if c.name == name.split(".")[-1]:
                stop = s.closing(s.code.index("{", c.start))
                return s.code[c.start:stop]
    return ""


def equipment(mod, sources, report):
    """{tag: [items]} for tools, armor and whatever wears out"""
    tags = {}
    unknown = []
    named = 0
    for s, at, _, name, kind, body in registered(sources):
        item = "%s:%s" % (mod.mod_id, name)
        base = base_of(mod, kind, set(TOOLS) | {"ArmorItem"})
        if base == "ArmorItem":
            part = re.search(r"\bType\s*\.\s*(HELMET|CHESTPLATE|LEGGINGS|BOOTS)\b", body) or re.search(r"\bsuper\s*\([^;]*\bType\s*\.\s*(HELMET|CHESTPLATE|LEGGINGS|BOOTS)\b", class_text(sources, kind)) \
                or re.search(r"(?i)\b(helmet|chestplate|leggings|boots)$", kind) or re.search(r"(?i)_(helmet|chestplate|leggings|boots)$", name)
            if part:
                tags.setdefault(ARMOR[part.group(1).upper()], []).append(item)
                named += 1
            else:
                unknown.append((s, at, name))
        elif base:
            for tag in TOOLS[base]:
                tags.setdefault(tag, []).append(item)
            named += 1
        elif re.search(r"\.\s*(?:durability|defaultDurability)\s*\(", body + class_text(sources, kind)):
            tags.setdefault("minecraft:enchantable/durability", []).append(item)
            named += 1
    for s, at, name in unknown:
        report.look("items#tags", s.path, "%s is armor, but for which part? Put it into minecraft:head_armor, chest_armor, leg_armor or foot_armor, or no enchantment fits" % name, "")
    # tools and armor that are made in another way (a helper with a parameter for the name) are only counted
    for s in sources:
        for m in re.finditer(r"\bnew\s+([\w.]+)\s*\(", s.code):
            if base_of(mod, m.group(1), set(TOOLS) | {"ArmorItem"}) and not re.search(r"\b[a-z]\w*\s*\(\s*\"[^\"]*\"\s*,\s*\(\s*\)\s*->\s*(?:\{\s*return\s+)?$", s.code[:m.start()]):
                report.look("items#tags", s.path, "a tool or armor piece whose name the script could not read: put it into its item tag (minecraft:swords, axes, head_armor ...), or no enchantment fits", m.group(0))
    if named:
        report.done("tools, armor and things with durability: item tags, so that enchantments fit", "data/minecraft/tags/item", named)
    return tags


def data_maps(mod, sources, report):
    """{data map: {thing: value}} for COMPOSTABLES.put(...) and STRIPPABLES.put(...), where the names can be read"""
    names = {}
    for s in sources:
        owner = s.path.split("/")[-1][:-5]
        for m in re.finditer(r"\bRegistryObject\s*<[^=;]*>\s+(\w+)\s*=\s*[\w.\s]+\(\s*\"", s.code):
            name = re.match(r"[a-z0-9_/.-]+", s.text[m.end():])
            if name:
                names[owner + "." + m.group(1)] = names[m.group(1)] = "%s:%s" % (mod.mod_id, name.group(0))
    out = {}
    for s in sources:
        for m in list(re.finditer(r"\b(COMPOSTABLES|STRIPPABLES)\s*\.\s*put\s*\(", s.code))[::-1]:
            end = s.closing(m.end() - 1)
            args = [s.text[a:b].strip() for a, b in s.split(m.end(), end)]
            path, field = MAPS[m.group(1)]
            thing = names.get(re.sub(r"\s*\.\s*get\s*\(\s*\)(\s*\.\s*asItem\s*\(\s*\))?$", "", args[0])) if len(args) == 2 else None
            if m.group(1) == "COMPOSTABLES":
                value = re.fullmatch(r"([\d.]+)[fFdD]?", args[1]) if thing else None
                value = float(value.group(1)) if value else None
            else:
                value = names.get(re.sub(r"\s*\.\s*get\s*\(\s*\)$", "", args[1])) if thing else None
            stop = s.statement(m.start())
            if thing and value is not None and stop and s.code[stop[0]:m.start()].strip() in ("", "ComposterBlock.", "net.minecraft.world.level.block.ComposterBlock."):
                out.setdefault(path, {})[thing] = {field: value}
                s.drop_lines(stop[0], stop[1])
                report.done("compost chances: a data map", s.path)
            elif m.group(1) == "COMPOSTABLES":
                report.look("resources#data-maps", s.path, "COMPOSTABLES.put does nothing any more: write data/neoforge/data_maps/item/compostables.json", s.text[m.start():end + 1])
    return out


def write_all(new_root, tags, maps, read, write, exists):
    for tag, items in tags.items():
        space, path = tag.split(":")
        file = "%s/data/%s/tags/item/%s.json" % (new_root, space, path)
        data = json.loads(read(file)) if exists(file) else {"values": []}
        have = {v["id"] if isinstance(v, dict) else v for v in data["values"]}
        data["values"] += [i for i in dict.fromkeys(items) if i not in have]
        write(file, json.dumps(data, indent=2) + "\n")
    for path, values in maps.items():
        file = "%s/data/neoforge/data_maps/%s.json" % (new_root, path)
        data = json.loads(read(file)) if exists(file) else {"values": {}}
        data["values"].update(values)
        write(file, json.dumps(data, indent=2) + "\n")
