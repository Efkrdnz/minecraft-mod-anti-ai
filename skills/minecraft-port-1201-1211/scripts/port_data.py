"""The resource half of port.py: folders, tags, recipes, loot tables, advancements, loader files, function files.
Same rule as for the Java half: what is not certain stays as it is and lands on the list."""
import json
import os
import re

FOLDERS = {"recipes": "recipe", "loot_tables": "loot_table", "advancements": "advancement", "structures": "structure", "predicates": "predicate", "item_modifiers": "item_modifier", "functions": "function"}
TAG_FOLDERS = {"blocks": "block", "items": "item", "entity_types": "entity_type", "fluids": "fluid", "game_events": "game_event", "functions": "function"}
TAG_KINDS = {"block": "Blocks", "item": "Items", "entity_type": "EntityTypes", "fluid": "Fluids", "worldgen/biome": "Biomes"}
CONDITIONS = {"mod_loaded", "item_exists", "tag_empty", "and", "or", "not", "true", "false"}
COOKING = {"smelting", "blasting", "smoking", "campfire_cooking"}


def path_of(path):
    """New place of a file below src/main/resources, with / as separator."""
    p = path.split("/")
    if p[-1] == "mods.toml" and p[0] == "META-INF":
        return "META-INF/neoforge.mods.toml"
    if p[0] != "data" or len(p) < 4:
        return path
    space, kind = p[1], p[2]
    if kind in FOLDERS:
        p[2] = FOLDERS[kind]
    elif kind == "tags" and p[3] in TAG_FOLDERS:
        p[3] = TAG_FOLDERS[p[3]]
    elif kind == "forge":
        p[2] = "neoforge"
    if space == "forge":
        p[1] = "c" if kind == "tags" else "neoforge"
    return "/".join(p)


# --- SNBT ------------------------------------------------------------------------------------------------------------------
def snbt_top(text):
    """{a:1,b:{c:2}} as a list of (key, raw value). None if it can not be read."""
    text = text.strip()
    if not (text.startswith("{") and text.endswith("}")):
        return None
    out, i, n = [], 1, len(text) - 1
    while i < n:
        m = re.compile(r'\s*(?:"((?:[^"\\]|\\.)*)"|\'((?:[^\'\\]|\\.)*)\'|([\w.+-]+))\s*:\s*').match(text, i)
        if not m:
            return out if not text[i:n].strip() else None
        key = next(g for g in m.groups() if g is not None)
        start = i = m.end()
        depth, quote = 0, None
        while i < n:
            c = text[i]
            if quote:
                if c == "\\":
                    i += 1
                elif c == quote:
                    quote = None
            elif c in "\"'":
                quote = c
            elif c in "{[":
                depth += 1
            elif c in "}]":
                depth -= 1
            elif c == "," and depth == 0:
                break
            i += 1
        out.append((key, text[start:i].strip()))
        i += 1
    return out


def number(raw):
    m = re.fullmatch(r"(-?\d+)[bBsSlL]?", raw)
    return int(m.group(1)) if m else None


def unquote(raw):
    if raw[:1] in "\"'" and raw[-1:] == raw[:1]:
        return re.sub(r"\\(.)", r"\1", raw[1:-1])
    return raw


def enchantment_levels(raw):
    levels = {}
    for one in re.findall(r"\{[^{}]*\}", raw):
        d = dict(snbt_top(one) or [])
        if "id" not in d or "lvl" not in d:
            return None
        levels[unquote(d["id"])] = number(d["lvl"])
    return {"levels": levels}


def components(snbt):
    """(components, what is left over) for the NBT of an item. Own keys go to minecraft:custom_data."""
    top = snbt_top(snbt)
    if top is None:
        return {}, [snbt]
    out, own, left = {}, [], []
    vanilla = {"HideFlags", "AttributeModifiers", "SkullOwner", "BlockEntityTag", "BlockStateTag", "EntityTag", "pages", "title", "author", "Fireworks", "Explosion", "CustomPotionEffects",
               "CustomPotionColor", "CanDestroy", "CanPlaceOn", "Trim", "LodestonePos", "ChargedProjectiles", "Charged", "map", "StoredEnchantments", "Items", "instrument", "Effects", "Recipes"}
    for key, raw in top:
        if key == "Damage" and number(raw) is not None:
            out["minecraft:damage"] = number(raw)
        elif key == "RepairCost" and number(raw) is not None:
            out["minecraft:repair_cost"] = number(raw)
        elif key == "CustomModelData" and number(raw) is not None:
            out["minecraft:custom_model_data"] = number(raw)
        elif key == "Unbreakable":
            if number(raw):
                out["minecraft:unbreakable"] = {}
        elif key == "Potion":
            out["minecraft:potion_contents"] = {"potion": unquote(raw)}
        elif key in ("Enchantments", "StoredEnchantments") and enchantment_levels(raw):
            out["minecraft:enchantments" if key == "Enchantments" else "minecraft:stored_enchantments"] = enchantment_levels(raw)
        elif key == "display":
            for k, v in snbt_top(raw) or []:
                if k == "Name":
                    out["minecraft:custom_name"] = unquote(v)
                elif k == "color" and number(v) is not None:
                    out["minecraft:dyed_color"] = number(v)
                else:
                    left.append("display." + k)
        elif key in vanilla:
            left.append(key)
        else:
            own.append((key, raw))
    if own:
        out["minecraft:custom_data"] = "{" + ",".join("%s:%s" % (k if re.fullmatch(r"[\w.+-]+", k) else json.dumps(k), v) for k, v in own) + "}"
    return out, left


def component_text(parts, sign="="):
    """The same for a command: [minecraft:custom_data={Sips:4}]"""
    def one(value):
        if isinstance(value, dict):
            return "{" + ",".join("%s:%s" % (json.dumps(k) if ":" in k else k, one(v)) for k, v in value.items()) + "}"
        return json.dumps(value) if isinstance(value, str) else str(value)
    out = []
    for k, v in parts.items():
        text = v if k.endswith("custom_data") else "'%s'" % v.replace("'", "\\'") if k.endswith("custom_name") else one(v)
        out.append(k + ("~" if sign == "~" and k.endswith("custom_data") else "=") + text)
    return "[" + ",".join(out) + "]"


class DataPort:
    def __init__(self, rules, report, mod_id):
        self.rules, self.report, self.mod_id = rules, report, mod_id
        self.path = ""

    def done(self, what, count=1):
        if count:
            self.report.done(what, self.path, count)

    def look(self, guide, text, line=""):
        self.report.look(guide, self.path, text, line)

    def tag(self, kind, name):
        """New name(s) of a tag in the namespace forge."""
        two = self.rules["tags_two"].get(kind, {}).get(name)
        if two:
            return two
        known = self.rules["tags"].get(kind, {}).get(name)
        if not name.startswith("forge:"):
            return [known or name]
        return [known or "c:" + name.split(":", 1)[1]]

    def moved(self, kind, name):
        """a tag that has another name now"""
        return isinstance(name, str) and (name.startswith("forge:") or name in self.rules["tags"].get(kind, {}))

    def run(self, path, text):
        """[(new path, new text)] for one text file."""
        self.path = path
        new = path_of(path)
        if new != path and not path.startswith("META-INF"):
            self.done("files in the folders of 1.21")
        parts = path.split("/")
        if path.endswith(".mcfunction"):
            return [(new, self.function(text))]
        if not path.endswith((".json", ".mcmeta")):
            return [(new, text)]
        try:
            data = json.loads(text)
        except ValueError:
            if parts[0] == "data" or parts[0] == "assets":
                self.look("resources#json", "not plain JSON, not touched")
            return [(new, text)]
        before = json.dumps(data)
        extra = []
        if path == "pack.mcmeta":
            data.setdefault("pack", {})["pack_format"] = 34
            self.done("pack_format")
        elif parts[0] == "assets":
            self.assets(parts, data)
        elif parts[0] == "data" and len(parts) > 3:
            kind = parts[2]
            if kind == "recipes":
                data, extra = self.recipe_file(new, data)
            elif kind == "advancements":
                if "advancements" in data and "criteria" not in data:
                    data = self.conditional(data, "advancements", "advancement")
                self.conditions(data)
                self.advancement(data)
            elif kind in ("loot_tables", "item_modifiers", "predicates"):
                self.loot(data)
            elif kind == "loot_modifiers":
                self.loot(data)
            elif kind == "tags":
                new, data = self.tag_file(new, data)
            elif kind == "forge":
                self.modifier(data)
            elif kind == "worldgen" or kind == "dimension_type" or kind == "dimension":
                self.world(data, kind)
            elif parts[1] == "forge":
                self.look("resources#loader-files", "this file of the old loader has no place in NeoForge")
        if json.dumps(data) != before:
            text = json.dumps(data, indent=2, ensure_ascii=False) + "\n"
        return [(new, text)] + extra

    # --- models, blockstates -----------------------------------------------------------------------------------------------
    def assets(self, parts, data):
        n = [0]

        def walk(x):
            if isinstance(x, dict):
                if isinstance(x.get("loader"), str) and x["loader"].startswith("forge:"):
                    x["loader"] = "neoforge:" + x["loader"][6:]
                    n[0] += 1
                if "forge_data" in x:
                    x["neoforge_data"] = x.pop("forge_data")
                    n[0] += 1
                if isinstance(x.get("render_type"), str) and x["render_type"].startswith("forge:"):
                    x["render_type"] = "neoforge:" + x["render_type"][6:]
                    n[0] += 1
                for k in ("parent", "render_type_fast", "render_types_fast"):
                    if isinstance(x.get(k), str) and x[k].startswith("forge:"):
                        x[k] = "neoforge:" + x[k][6:]
                        n[0] += 1
                for k in ("render_type_fast", "render_types_fast"):
                    if k in x:
                        self.look("resources#models", k + " does not exist in NeoForge 1.21.1")
                for v in x.values():
                    walk(v)
            elif isinstance(x, list):
                for v in x:
                    walk(v)
        walk(data)
        self.done("model loaders of the loader", n[0])
        if len(parts) > 3 and parts[2] == "shaders":
            if parts[3] == "core" and "blend" in data and data["blend"] not in ({}, None):
                self.look("rendering#shader-blend", "only for shaders of an own RenderType or drawn by hand: the blend block of a core shader does nothing now. Look that the RenderType or RenderSystem sets the blending")

    # --- recipes -----------------------------------------------------------------------------------------------------------
    def conditions(self, data):
        for key in ("conditions", "forge:conditions"):
            value = data.get(key)
            if isinstance(value, list) and value and all(isinstance(v, dict) and "type" in v for v in value):
                del data[key]
                fresh = {"neoforge:conditions": [self.condition(v) for v in value]}
                fresh.update(data)
                data.clear()
                data.update(fresh)
                self.done("conditions of recipes and other files")

    def condition(self, c):
        c = dict(c)
        kind = c["type"]
        if kind.startswith("forge:") and kind[6:] in CONDITIONS:
            c["type"] = "neoforge:" + kind[6:]
            if kind == "forge:tag_empty" and str(c.get("tag", "")).startswith("forge:"):
                c["tag"] = self.tag("Items", c["tag"])[0]
        else:
            self.look("recipes#own-conditions", "own condition %s: a MapCodec in NeoForgeRegistries.CONDITION_SERIALIZERS" % kind)
        if "value" in c and isinstance(c["value"], dict):
            c["value"] = self.condition(c["value"])
        if "values" in c:
            c["values"] = [self.condition(v) for v in c["values"]]
        return c

    def conditional(self, data, many, one):
        """The wrapper with conditions around several recipes or advancements."""
        entries = data[many]
        if len(entries) == 1:
            out = dict(entries[0][one])
            out["conditions"] = entries[0].get("conditions", [])
            return out
        self.look("recipes#conditional", "several choices in one file: one file for each choice, each with its conditions and with the ones before it negated")
        return data

    def recipe_file(self, new, data):
        extra = []
        if data.get("type") == "forge:conditional" and "recipes" in data:
            entries = data["recipes"]
            if len(entries) > 1:
                # the first choice whose conditions hold won: the others get "and none of the ones before"
                before, base = [], new[:-5]
                for i, e in enumerate(entries):
                    mine = e.get("conditions", [])
                    one = dict(e["recipe"])
                    one["conditions"] = mine + [{"type": "forge:not", "value": b} for b in before]
                    self.recipe(one)
                    if i:
                        extra.append(("%s_%d.json" % (base, i + 1), json.dumps(one, indent=2) + "\n"))
                    else:
                        data = one
                    before.append(mine[0] if len(mine) == 1 else {"type": "forge:and", "values": mine})
                self.done("conditional recipes as single files", len(entries))
                if "advancement" in entries[0]:
                    self.look("recipes#conditional", "the advancement inside the conditional recipe has to be a file of its own")
                return data, extra
            data = self.conditional(data, "recipes", "recipe")
        self.recipe(data)
        return data, extra

    def recipe(self, data):
        self.conditions(data)
        kind = str(data.get("type", ""))
        short = kind.split(":")[-1]
        own = ":" in kind and not kind.startswith("minecraft:")
        if own and kind.startswith("forge:"):
            self.look("recipes#own-recipe", "recipe type of the old loader: " + kind)
        n = 0
        for key in ("result", "output"):
            r = data.get(key)
            if isinstance(r, str) and not own:
                if short == "stonecutting":
                    data[key] = {"id": r, "count": data.pop("count", 1)}
                    n += 1
                elif short in COOKING:
                    data[key] = {"id": r}
                    n += 1
            elif isinstance(r, dict) and "item" in r:
                n += self.stack(r)
                if own:
                    self.look("recipes#own-recipe", "%s: the result says \"id\" now, as ItemStack.CODEC reads it. Fits if the serializer uses ItemStack.CODEC" % kind)
        self.done("recipe results: id in place of item", n)
        for key in ("ingredient", "ingredients", "key", "base", "addition", "template", "input", "inputs"):
            if key in data:
                data[key] = self.ingredient(data[key])

    def stack(self, x):
        """{"item": .., "nbt": ..} is {"id": .., "components": ..}, in place, with the same order of the keys."""
        old = dict(x)
        x.clear()
        for k, v in old.items():
            if k == "item":
                x["id"] = v
            elif k == "nbt":
                snbt = v if isinstance(v, str) else to_snbt(v)
                parts, left = components(snbt)
                if parts:
                    x["components"] = parts
                if left:
                    self.look("item-data#vanilla-keys", "NBT of an item that has a component of its own now: " + ", ".join(left), snbt)
            else:
                x[k] = v
        return 1

    def ingredient(self, x):
        if isinstance(x, list):
            return [self.ingredient(v) for v in x]
        if not isinstance(x, dict):
            return x
        if "type" in x and str(x["type"]).startswith("forge:"):
            kind = x["type"][6:]
            if kind in ("nbt", "partial_nbt"):
                snbt = x.get("nbt", "{}")
                snbt = snbt if isinstance(snbt, str) else to_snbt(snbt)
                parts, left = components(snbt)
                items = x.get("items", x.get("item"))
                if left or not parts:
                    self.look("recipes#nbt-ingredients", "ingredient with NBT", snbt)
                    return x
                if kind == "partial_nbt" and "minecraft:custom_data" in parts:
                    self.look("recipes#nbt-ingredients", "this ingredient matched when the NBT was part of the item's. neoforge:components compares the whole custom_data", snbt)
                self.done("ingredients with item data")
                return {"type": "neoforge:components", "items": items, "components": parts, "strict": kind == "nbt"}
            if kind in ("difference", "intersection", "compound"):
                y = {"type": "neoforge:" + kind}
                y.update({k: self.ingredient(v) for k, v in x.items() if k != "type"})
                self.done("ingredient types of the loader")
                return y
            self.look("recipes#nbt-ingredients", "ingredient type " + x["type"])
            return x
        if self.moved("Items", x.get("tag")):
            names = self.tag("Items", x["tag"])
            self.done("forge tags: namespace c and the new names")
            if len(names) == 1:
                return {**x, "tag": names[0]}
            return {"type": "neoforge:intersection", "children": [{"tag": n} for n in names]}
        if "item" in x or "tag" in x:
            return x
        return {k: self.ingredient(v) for k, v in x.items()}

    # --- item predicates, loot, advancements -------------------------------------------------------------------------------
    def item_predicate(self, x):
        """Works in place. True if something changed."""
        n = 0
        if "tag" in x:
            tag = x.pop("tag")
            if self.moved("Items", tag):
                tag = self.tag("Items", tag)[0]
            x["items"] = "#" + tag
            n += 1
        parts = x.setdefault("predicates", {})
        if "nbt" in x:
            snbt = x.pop("nbt")
            snbt = snbt if isinstance(snbt, str) else to_snbt(snbt)
            got, left = components(snbt)
            if "minecraft:custom_data" in got:
                parts["minecraft:custom_data"] = got.pop("minecraft:custom_data")
            if got:
                x["components"] = got
            if left:
                self.look("item-data#vanilla-keys", "NBT of an item that has a component of its own now: " + ", ".join(left), snbt)
            n += 1
        for old, new in (("enchantments", "minecraft:enchantments"), ("stored_enchantments", "minecraft:stored_enchantments")):
            if isinstance(x.get(old), list):
                value = [{("enchantments" if k == "enchantment" else k): v for k, v in e.items()} for e in x.pop(old)]
                if value:
                    parts[new] = value
                n += 1
        if "durability" in x:
            parts["minecraft:damage"] = {"durability": x.pop("durability")}
            n += 1
        if "potion" in x:
            parts["minecraft:potion_contents"] = x.pop("potion")
            n += 1
        if not parts:
            del x["predicates"]
        return n

    def place_predicate(self, x):
        n = 0
        for old, new in (("biome", "biomes"), ("structure", "structures")):
            if old in x:
                x[new] = x.pop(old)
                n += 1
        for key in ("block", "fluid"):
            y = x.get(key)
            if isinstance(y, dict) and "tag" in y:
                tag = y.pop("tag")
                if tag.startswith("forge:"):
                    tag = self.tag("Blocks" if key == "block" else "Fluids", tag)[0]
                y["blocks" if key == "block" else "fluids"] = "#" + tag
                n += 1
            if key == "fluid" and isinstance(y, dict) and "fluid" in y:
                y["fluids"] = y.pop("fluid")
                n += 1
        return n

    ITEMS = {"item", "items", "tool", "rod", "bucket", "ingredients", "mainhand", "offhand", "head", "chest", "legs", "feet"}

    def predicates(self, x, key=""):
        """Every item and place predicate in a tree, known by the key it stands under."""
        n = 0
        if isinstance(x, list):
            for v in x:
                n += self.predicates(v, key)
        elif isinstance(x, dict):
            if key in self.ITEMS and ("items" in x or "tag" in x or "nbt" in x or "enchantments" in x or "stored_enchantments" in x or "durability" in x or "potion" in x):
                n += self.item_predicate(x)
            if key in ("location", "stepping_on", "start_position", "source", "destination") or "biome" in x or ("structure" in x and "function" not in x and "type" not in x):
                n += self.place_predicate(x)
            for k, v in list(x.items()):
                n += self.predicates(v, k)
        return n

    def loot(self, data):
        n = self.loot_walk(data)
        self.done("loot functions and conditions", n)

    ENTITY = {"killer": "attacker", "direct_killer": "direct_attacker", "killer_player": "attacking_player"}

    def loot_walk(self, x):
        n = 0
        if isinstance(x, list):
            return sum(self.loot_walk(v) for v in x)
        if not isinstance(x, dict):
            return 0
        f = str(x.get("function", "")).split(":")[-1]
        c = str(x.get("condition", "")).split(":")[-1]
        if str(x.get("condition", "")).startswith("forge:"):
            if c == "can_tool_perform_action":
                x["condition"], x["ability"] = "neoforge:can_item_perform_ability", x.pop("action")
            else:
                x["condition"] = "neoforge:" + c
            n += 1
        if x.get("entity") in self.ENTITY and (f or c):
            x["entity"] = self.ENTITY[x["entity"]]
            n += 1
        if f == "looting_enchant":
            old = dict(x)
            x.clear()
            for k, v in old.items():
                x[k] = v
                if k == "function":
                    x["function"], x["enchantment"] = "minecraft:enchanted_count_increase", "minecraft:looting"
            n += 1
        elif f == "set_nbt":
            parts, left = components(x["tag"])
            own = parts.pop("minecraft:custom_data", None)
            if left:
                self.look("item-data#vanilla-keys", "NBT of an item that has a component of its own now: " + ", ".join(left), x["tag"])
            if own and not parts:
                x["function"], x["tag"] = "minecraft:set_custom_data", own
            else:
                if own:
                    parts["minecraft:custom_data"] = own
                del x["tag"]
                x["function"], x["components"] = "minecraft:set_components", parts
            n += 1
        elif f == "copy_nbt":
            keys = [str(o.get("target", "")) for o in x.get("ops", [])]
            x["function"] = "minecraft:copy_custom_data"
            if any(k.split(".")[0] in ("BlockEntityTag", "display", "Enchantments", "SkullOwner") for k in keys):
                self.look("resources#copy-nbt", "this kept a block's content in BlockEntityTag. Now a block entity keeps it as components: copy_components, with collectImplicitComponents in the block entity", ", ".join(keys))
            n += 1
        elif f == "set_attributes":
            for m in x.get("modifiers", []):
                m["operation"] = {"addition": "add_value", "multiply_base": "add_multiplied_base", "multiply_total": "add_multiplied_total"}.get(m.get("operation"), m.get("operation"))
                if "name" in m and "id" not in m:
                    m.pop("id", None)
                    m["id"] = "%s:%s" % (self.mod_id, re.sub(r"[^a-z0-9_./-]+", "_", m.pop("name").lower()))
                a = str(m.get("attribute", ""))
                if a in ATTRIBUTES:
                    m["attribute"] = ATTRIBUTES[a]
            n += 1
        elif f == "set_lore" and "replace" in x:
            x["mode"] = "replace_all" if x.pop("replace") else "append"
            n += 1
        elif f == "enchant_with_levels" and "treasure" in x:
            x["options"] = "#minecraft:on_random_loot" if x.pop("treasure") else "#minecraft:in_enchanting_table"
            n += 1
        elif f == "enchant_randomly" and "enchantments" in x:
            x["options"] = x.pop("enchantments")
            n += 1
        elif f == "set_contents" and "type" in x:
            kind = str(x.pop("type")).split(":")[-1]
            x["component"] = "minecraft:" + {"bundle": "bundle_contents", "crossbow": "charged_projectiles"}.get(kind, "container")
            n += 1
        if c == "random_chance_with_looting":
            chance, more = x.pop("chance"), x.pop("looting_multiplier")
            x.update({"condition": "minecraft:random_chance_with_enchanted_bonus", "enchantment": "minecraft:looting", "unenchanted_chance": chance,
                      "enchanted_chance": {"type": "minecraft:linear", "base": round(chance + more, 6), "per_level_above_first": more}})
            n += 1
        elif c == "match_tool" and isinstance(x.get("predicate"), dict):
            n += 1 if self.item_predicate(x["predicate"]) else 0
        elif c == "alternative":
            x["condition"] = "minecraft:any_of"
            n += 1
        elif c == "location_check" and isinstance(x.get("predicate"), dict):
            n += self.place_predicate(x["predicate"])
        elif c == "entity_properties" and isinstance(x.get("predicate"), dict):
            n += self.predicates(x["predicate"])
        if x.get("type") in ("minecraft:tag", "tag") and self.moved("Items", x.get("name")):
            x["name"] = self.tag("Items", x["name"])[0]
            n += 1
        if x.get("type") in ("minecraft:loot_table", "loot_table") and "name" in x:
            x["value"] = x.pop("name")
            n += 1
        for v in list(x.values()):
            n += self.loot_walk(v)
        return n

    def advancement(self, data):
        n = 0
        icon = data.get("display", {}).get("icon") if isinstance(data.get("display"), dict) else None
        if isinstance(icon, dict) and "item" in icon:
            n += self.stack(icon)
        for c in data.get("criteria", {}).values():
            n += self.predicates(c.get("conditions", {}))
            n += self.loot_walk(c.get("conditions", {}))
            trigger = str(c.get("trigger", ""))
            if trigger.startswith("forge:"):
                self.look("resources#advancements", "trigger of the old loader: " + trigger)
            if trigger.endswith("effects_changed"):
                pass
        self.done("advancements: icons and item conditions", n)

    # --- tags --------------------------------------------------------------------------------------------------------------
    def tag_file(self, new, data):
        parts = new.split("/")
        folder = next((k for k in sorted(TAG_KINDS, key=len, reverse=True) if "/".join(parts[3:]).startswith(k + "/")), None)
        kind = TAG_KINDS.get(folder, "")
        n = 0
        name = "/".join(parts[3:])[len(folder) + 1:-5] if folder else ""
        if self.path.startswith("data/forge/") or self.moved(kind, "%s:%s" % (self.path.split("/")[1], name)):
            if folder:
                names = self.tag(kind, "%s:%s" % (self.path.split("/")[1], name))
                if len(names) > 1:
                    self.look("resources#tags", "forge:%s is two tags now: %s. Put your entries into both" % (name, ", ".join(names)))
                space, path = names[0].split(":", 1)
                new = "data/%s/tags/%s/%s.json" % (space, folder, path)
            n += 1
        values = data.get("values", [])
        for i, v in enumerate(values):
            name = v["id"] if isinstance(v, dict) else v
            if name[:1] == "#" and self.moved(kind, name[1:]):
                fresh = "#" + self.tag(kind, name[1:])[0]
                if isinstance(v, dict):
                    v["id"] = fresh
                else:
                    values[i] = fresh
                n += 1
            if name in ("minecraft:grass",):
                values[i] = "minecraft:short_grass"
                n += 1
        self.done("forge tags: namespace c and the new names", n)
        if self.path.endswith(("tags/items/tools.json", "tags/items/swords.json")) or "/tags/items/tools/" in self.path:
            pass
        return new, data

    def modifier(self, data):
        """Biome and structure modifiers."""
        n = 0
        if str(data.get("type", "")).startswith("forge:"):
            data["type"] = "neoforge:" + data["type"][6:]
            n += 1
        for key in ("biomes", "structures"):
            n += self.holder_set(data, key, "Biomes")
        self.done("biome and structure modifiers", n)

    def holder_set(self, data, key, kind):
        v = data.get(key)
        if isinstance(v, str) and v.startswith("#forge:"):
            data[key] = "#" + self.tag(kind, v[1:])[0]
            return 1
        if isinstance(v, dict):
            n = 0
            if str(v.get("type", "")).startswith("forge:"):
                v["type"] = "neoforge:" + v["type"][6:]
                n += 1
            for k in ("values", "value"):
                if isinstance(v.get(k), list):
                    for i, one in enumerate(v[k]):
                        box = {"x": one}
                        n += self.holder_set(box, "x", kind)
                        v[k][i] = box["x"]
                else:
                    n += self.holder_set(v, k, kind)
            return n
        return 0

    PROVIDERS = {"constant", "uniform", "biased_to_bottom", "clamped", "clamped_normal", "weighted_list", "trapezoid"}

    def world(self, x, kind):
        """Number providers lost the box around their values; names of blocks."""
        n = self.world_walk(x)
        self.done("worldgen files", n)

    def world_walk(self, x):
        n = 0
        if isinstance(x, list):
            return sum(self.world_walk(v) for v in x)
        if not isinstance(x, dict):
            return 0
        t = str(x.get("type", "")).split(":")[-1]
        if t in self.PROVIDERS and isinstance(x.get("value"), dict) and set(x) == {"type", "value"}:
            x.update(x.pop("value"))
            n += 1
        if x.get("Name") == "minecraft:grass":
            x["Name"] = "minecraft:short_grass"
            n += 1
        for k, v in x.items():
            if isinstance(v, str) and v.startswith("#forge:") and k == "biomes":
                n += self.holder_set({k: v}, k, "Biomes")
                x[k] = "#" + self.tag("Biomes", v[1:])[0]
            else:
                n += self.world_walk(v)
        return n

    # --- commands ----------------------------------------------------------------------------------------------------------
    def function(self, text):
        out, n = [], 0
        for line in text.split("\n"):
            if line.lstrip().startswith("#") or not line.strip():
                out.append(line)
                continue
            fresh, k = self.command(line)
            n += k
            out.append(fresh)
        self.done("commands with item data", n)
        return "\n".join(out)

    def command(self, line):
        n = 0
        rx = re.compile(r"(?<![\w:=\"'{\[,])((?:give\s+\S+|item\s+replace\s+.*?\swith|clear\s+\S+|(?:execute\s+(?:if|unless)\s+)?items\s+.*?)\s+#?(?:[a-z0-9_.-]+:)?[a-z0-9_./-]+)(\{)")
        m = rx.search(line)
        if m:
            i, depth, quote = m.start(2), 0, None
            while i < len(line):
                c = line[i]
                if quote:
                    if c == "\\":
                        i += 1
                    elif c == quote:
                        quote = None
                elif c in "\"'":
                    quote = c
                elif c in "{[":
                    depth += 1
                elif c in "}]":
                    depth -= 1
                    if depth == 0:
                        break
                i += 1
            parts, left = components(line[m.start(2):i + 1])
            if left:
                self.look("item-data#commands", "item data in a command: " + ", ".join(left), line.strip())
            else:
                line = line[:m.start(2)] + component_text(parts, "~" if re.match(r"\s*clear\b", line) else "=") + line[i + 1:]
                n += 1
        for pattern, why in ((r"\bCount:\s*\d+b|\btag:\s*\{", "items inside NBT are written {id:..,count:1,components:{..}} now"),
                             (r"\bparticle\s+(?:minecraft:)?(?:dust|dust_color_transition|block|block_marker|falling_dust|item|sculk_charge|shriek|vibration)\s", "this particle takes its options in braces now: dust{color:[1,0,0],scale:1}"),
                             (r"\battribute\b.*\bmodifier\s+(?:add|remove|value)\b", "attribute modifiers have an id (namespace:name) in place of UUID and name"),
                             (r"\bforge:", "a name of the old loader")):
            if re.search(pattern, line):
                self.look("item-data#commands", why, line.strip())
        return line, n


ATTRIBUTES = {"forge:entity_reach": "minecraft:player.entity_interaction_range", "forge:block_reach": "minecraft:player.block_interaction_range", "forge:step_height_addition": "minecraft:generic.step_height",
              "forge:entity_gravity": "minecraft:generic.gravity", "forge:swim_speed": "neoforge:swim_speed", "forge:nametag_distance": "neoforge:nametag_distance"}


def to_snbt(x):
    if isinstance(x, dict):
        return "{" + ",".join("%s:%s" % (k if re.fullmatch(r"[\w.+-]+", k) else json.dumps(k), to_snbt(v)) for k, v in x.items()) + "}"
    if isinstance(x, list):
        return "[" + ",".join(map(to_snbt, x)) + "]"
    if isinstance(x, bool):
        return "1b" if x else "0b"
    return json.dumps(x)
