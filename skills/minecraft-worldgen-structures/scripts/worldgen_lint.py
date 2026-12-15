#!/usr/bin/env python3
"""Lint Minecraft worldgen data for AI-look and correctness problems.

Checks structure NBT pieces (.nbt) and data pack JSON: worldgen/structure,
structure_set, template_pool, processor_list, configured_feature, placed_feature,
biome modifiers (Forge/NeoForge) and loot tables. Pure Python 3, no dependencies.

Usage:
    python worldgen_lint.py [--target 1.20.1|1.21.1] [--strict] PATH [PATH ...]

PATH can be a file or a folder (searched recursively for .json and .nbt).
Exit code 1 if any ERROR (or any WARN with --strict).
"""
import argparse
import gzip
import io
import json
import os
import re
import struct
import sys
from collections import Counter

# ---------------------------------------------------------------- NBT reader

def _read_nbt(stream):
    def rd(fmt):
        size = struct.calcsize(fmt)
        data = stream.read(size)
        if len(data) != size:
            raise ValueError("unexpected end of NBT data")
        return struct.unpack(fmt, data)[0]

    def rd_str():
        n = rd(">H")
        return stream.read(n).decode("utf-8", errors="replace")

    def payload(tag):
        if tag == 1: return rd(">b")
        if tag == 2: return rd(">h")
        if tag == 3: return rd(">i")
        if tag == 4: return rd(">q")
        if tag == 5: return rd(">f")
        if tag == 6: return rd(">d")
        if tag == 7: return stream.read(rd(">i"))
        if tag == 8: return rd_str()
        if tag == 9:
            sub = rd(">b"); n = rd(">i")
            return [payload(sub) for _ in range(n)]
        if tag == 10:
            out = {}
            while True:
                t = rd(">b")
                if t == 0:
                    return out
                name = rd_str()
                out[name] = payload(t)
        if tag == 11:
            n = rd(">i"); return [rd(">i") for _ in range(n)]
        if tag == 12:
            n = rd(">i"); return [rd(">q") for _ in range(n)]
        raise ValueError("bad NBT tag %r" % tag)

    root_tag = rd(">b")
    if root_tag != 10:
        raise ValueError("root is not a compound")
    rd_str()
    return payload(10)


def load_nbt(path):
    raw = open(path, "rb").read()
    if raw[:2] == b"\x1f\x8b":
        raw = gzip.decompress(raw)
    return _read_nbt(io.BytesIO(raw))

# ---------------------------------------------------------------- reporting

class Report:
    def __init__(self):
        self.items = []

    def add(self, level, path, msg):
        self.items.append((level, path, msg))

    def err(self, p, m): self.add("ERROR", p, m)
    def warn(self, p, m): self.add("WARN", p, m)
    def note(self, p, m): self.add("NOTE", p, m)


DATA_VERSION = {"1.20.1": 3465, "1.21.1": 3955}
JIGSAW_MAX = {"1.20.1": 7, "1.21.1": 20}

AIRS = {"minecraft:air", "minecraft:cave_air", "minecraft:void_air"}
NON_SOLID_SKIP = AIRS | {"minecraft:structure_void", "minecraft:jigsaw"}
SHAPE_RE = re.compile(r"(stairs|slab|wall|fence|trapdoor|pane|bars|button|chain|lantern)$")
CONTAINER_RE = re.compile(r"(chest|barrel|shulker_box|decorated_pot)$")
LIGHT_RE = re.compile(r"(torch|lantern|glowstone|sea_lantern|shroomlight|froglight|redstone_lamp|campfire|candle|end_rod)$")

ENDGAME_ITEMS = {
    "minecraft:netherite_ingot", "minecraft:netherite_scrap", "minecraft:netherite_sword",
    "minecraft:netherite_pickaxe", "minecraft:netherite_axe", "minecraft:netherite_chestplate",
    "minecraft:netherite_helmet", "minecraft:netherite_leggings", "minecraft:netherite_boots",
    "minecraft:elytra", "minecraft:totem_of_undying", "minecraft:enchanted_golden_apple",
    "minecraft:nether_star", "minecraft:beacon", "minecraft:diamond_block",
    "minecraft:netherite_block", "minecraft:dragon_egg", "minecraft:heart_of_the_sea",
    "minecraft:netherite_upgrade_smithing_template", "minecraft:mace", "minecraft:heavy_core",
}
VALUABLE_ITEMS = {"minecraft:diamond", "minecraft:emerald", "minecraft:gold_block",
                  "minecraft:iron_block", "minecraft:golden_apple", "minecraft:diamond_sword",
                  "minecraft:diamond_pickaxe", "minecraft:diamond_chestplate"}

GENERIC_NAME_RE = re.compile(r"(ancient|mystic|mystical|ethereal|forgotten|arcane|void|eternal|legendary|"
                             r"shadow|cursed|divine|celestial|abyssal|sacred)_(temple|ruins?|shrine|sanctum|"
                             r"dungeon|tower|castle|ore|crystal|biome|realm|dimension|fortress)", re.I)

# ---------------------------------------------------------------- helpers

def norm(path):
    return path.replace("\\", "/")


def data_rel(path):
    """Return (namespace, rest) for a path under data/<ns>/..., else (None, path)."""
    p = norm(path)
    m = re.search(r"(?:^|/)data/([^/]+)/(.+)$", p)
    if m:
        return m.group(1), m.group(2)
    return None, p


def int_provider_issue(v, target):
    """Return a message if an int provider uses the wrong shape for the target."""
    if not isinstance(v, dict):
        return None
    t = v.get("type", "")
    if t.endswith(("uniform", "biased_to_bottom", "clamped_normal")) or t.endswith("clamped"):
        nested = "value" in v and isinstance(v["value"], dict)
        flat = "min_inclusive" in v or "max_inclusive" in v
        if target == "1.21.1" and nested:
            return "int provider wraps bounds in 'value' (1.20.1 style); 1.21.1 writes them flat"
        if target == "1.20.1" and flat:
            return "int provider has flat bounds (1.20.2+ style); 1.20.1 wraps them in 'value'"
    return None


def walk(obj):
    if isinstance(obj, dict):
        yield obj
        for v in obj.values():
            yield from walk(v)
    elif isinstance(obj, list):
        for v in obj:
            yield from walk(v)


def check_int_providers(rep, path, obj, target):
    seen = set()
    for d in walk(obj):
        msg = int_provider_issue(d, target)
        if msg and msg not in seen:
            seen.add(msg)
            rep.warn(path, msg + " (check vanilla JSON of your version)")


def height_span(h):
    """Rough span of a height_range provider, or None."""
    def anchor(a):
        if not isinstance(a, dict):
            return None
        if "absolute" in a: return a["absolute"]
        if "above_bottom" in a: return -64 + a["above_bottom"]
        if "below_top" in a: return 320 - a["below_top"]
        return None
    if not isinstance(h, dict):
        return None, None
    lo, hi = anchor(h.get("min_inclusive")), anchor(h.get("max_inclusive"))
    if lo is None or hi is None:
        return None, h.get("type")
    return hi - lo, h.get("type", "minecraft:uniform")


def count_value(c):
    if isinstance(c, (int, float)):
        return c
    if isinstance(c, dict):
        v = c.get("value", c)
        if isinstance(v, dict) and "max_inclusive" in v:
            return v["max_inclusive"]
        if "max_inclusive" in c:
            return c["max_inclusive"]
    return None

# ---------------------------------------------------------------- folder checks

def check_folders(rep, path, target):
    ns, rest = data_rel(path)
    if ns is None:
        return
    first = rest.split("/")[0]
    plural_to_singular = {"structures": "structure", "loot_tables": "loot_table",
                          "recipes": "recipe", "advancements": "advancement",
                          "functions": "function", "predicates": "predicate",
                          "item_modifiers": "item_modifier"}
    if target == "1.21.1":
        if first in plural_to_singular:
            rep.err(path, "folder '%s/' is the 1.20.1 name; 1.21.1 reads '%s/' (files here are ignored)"
                    % (first, plural_to_singular[first]))
        m = re.match(r"tags/(blocks|items|entity_types|fluids|game_events)/", rest)
        if m:
            rep.err(path, "'tags/%s/' is the 1.20.1 name; 1.21.1 uses 'tags/%s/'" % (m.group(1), m.group(1)[:-1]))
    else:
        singular = {v: k for k, v in plural_to_singular.items()}
        if first in singular:
            rep.err(path, "folder '%s/' is the 1.21 name; 1.20.1 reads '%s/'" % (first, singular[first]))
        m = re.match(r"tags/(block|item|entity_type|fluid|game_event)/", rest)
        if m:
            rep.err(path, "'tags/%s/' is the 1.21 name; 1.20.1 uses 'tags/%ss/'" % (m.group(1), m.group(1)))

# ---------------------------------------------------------------- NBT checks

def check_nbt(rep, path, target, opts):
    try:
        nbt = load_nbt(path)
    except Exception as e:  # noqa: BLE001
        rep.err(path, "cannot read NBT: %s" % e)
        return
    size = nbt.get("size")
    palette = nbt.get("palette")
    if palette is None and nbt.get("palettes"):
        palette = nbt["palettes"][0]
    blocks = nbt.get("blocks", [])
    if not size or palette is None:
        rep.err(path, "not a structure template (no size/palette)")
        return
    sx, sy, sz = size
    dv = nbt.get("DataVersion")
    if dv and dv > DATA_VERSION[target]:
        rep.err(path, "saved with DataVersion %d, newer than %s (%d); save pieces in the oldest version you support"
                % (dv, target, DATA_VERSION[target]))

    names = [p.get("Name", "?") for p in palette]
    grid = {}
    counts = Counter()
    for b in blocks:
        name = names[b["state"]] if b.get("state", 0) < len(names) else "?"
        pos = tuple(b["pos"])
        grid[pos] = name
        counts[name] += 1

    solid = {k: v for k, v in counts.items() if k not in NON_SOLID_SKIP}
    n_solid = sum(solid.values())
    if n_solid == 0:
        rep.warn(path, "no solid blocks")
        return

    top, top_n = max(solid.items(), key=lambda kv: kv[1])
    share = top_n / n_solid
    if share > opts.max_share:
        rep.warn(path, "%s is %.0f%% of %d solid blocks (aim for <= %.0f%%): add variants, a frame material, stairs/slabs"
                 % (top, share * 100, n_solid, opts.max_share * 100))
    if len(solid) < 3 and n_solid > 20:
        rep.warn(path, "only %d different solid block(s): %s" % (len(solid), ", ".join(sorted(solid))))
    n_shape = sum(v for k, v in solid.items() if SHAPE_RE.search(k))
    if n_solid > 60 and n_shape == 0:
        rep.warn(path, "no stairs, slabs, walls, fences or trapdoors: walls and roof will look flat")

    # symmetry on both horizontal axes
    solid_pos = {p: n for p, n in grid.items() if n not in NON_SOLID_SKIP}
    def mirror_score(fn):
        same = sum(1 for p, n in solid_pos.items() if solid_pos.get(fn(p)) == n)
        return same / len(solid_pos)
    mx = mirror_score(lambda p: (sx - 1 - p[0], p[1], p[2]))
    mz = mirror_score(lambda p: (p[0], p[1], sz - 1 - p[2]))
    if n_solid > 30 and mx > 0.97 and mz > 0.97:
        rep.warn(path, "perfectly symmetric on both axes (%.0f%%/%.0f%%): break it with an extension, damage or uneven openings"
                 % (mx * 100, mz * 100))

    # walls that fill the whole bounding box side = flat box
    if sx >= 3 and sz >= 3 and sy >= 3:
        shell = [(x, y, z) for y in range(1, sy) for x in range(sx) for z in (0, sz - 1)]
        shell += [(x, y, z) for y in range(1, sy) for z in range(1, sz - 1) for x in (0, sx - 1)]
        filled = sum(1 for p in shell if p in solid_pos)
        if shell and filled / len(shell) > 0.9:
            rep.warn(path, "outer walls fill %.0f%% of the bounding box sides: a closed box with no setbacks, overhangs or wear"
                     % (filled / len(shell) * 100))

    # air on the outside faces carves terrain
    def on_side(p):
        x, y, z = p
        return x in (0, sx - 1) or z in (0, sz - 1)
    side_air = sum(1 for p, n in grid.items() if n in AIRS and on_side(p))
    total_cells = sx * sy * sz
    if side_air > 0.15 * (2 * sy * (sx + sz)):
        rep.warn(path, "%d air blocks on the outer sides: saved air carves a box into the terrain; use structure_void outside the walls"
                 % side_air)
    elif len(grid) == total_cells and counts.get("minecraft:air", 0) > 0:
        rep.note(path, "every cell is saved (no structure_void): check the outside is not air")

    # foundation: lowest layer coverage
    bottom = sum(1 for (x, y, z) in solid_pos if y == 0)
    if sx * sz >= 16 and bottom < 0.3 * sx * sz and sy > 3:
        rep.note(path, "bottom layer is mostly empty: give the build a foundation that runs into the ground")

    # containers
    for b in blocks:
        name = names[b["state"]] if b.get("state", 0) < len(names) else "?"
        if CONTAINER_RE.search(name):
            tag = b.get("nbt") or {}
            if "LootTable" in tag:
                continue
            if tag.get("Items"):
                rep.warn(path, "%s at %s has fixed Items: every copy has the same loot; use a LootTable" % (name, b["pos"]))
            else:
                rep.warn(path, "%s at %s has no LootTable: it will be empty" % (name, b["pos"]))

    n_light = sum(v for k, v in solid.items() if LIGHT_RE.search(k))
    if n_light > max(6, n_solid * 0.08):
        rep.note(path, "%d light blocks: abandoned places are usually dark; light only what is still in use" % n_light)

    jig = [b for b in blocks if names[b["state"]] == "minecraft:jigsaw"]
    for b in jig:
        tag = b.get("nbt") or {}
        if tag.get("final_state") in ("minecraft:air", None) and not opts.quiet_notes:
            rep.note(path, "jigsaw at %s turns into air; usually it should become the block around it" % (b["pos"],))
            break

    if GENERIC_NAME_RE.search(os.path.basename(path)):
        rep.warn(path, "generic AI-style name; use a plain one (see minecraft-content-voice)")

# ---------------------------------------------------------------- JSON checks

def check_structure(rep, path, d, target):
    t = d.get("type", "")
    if t != "minecraft:jigsaw":
        rep.note(path, "structure type %s (not jigsaw): pieces cannot be added through template pools" % t)
        return
    ta = d.get("terrain_adaptation", "none")
    step = d.get("step", "")
    if ta == "none" and step == "surface_structures":
        rep.warn(path, "terrain_adaptation 'none' on a surface structure: it will float or cut into slopes (use beard_thin/beard_box/bury)")
    if ta == "encapsulate" and target == "1.20.1":
        rep.err(path, "terrain_adaptation 'encapsulate' does not exist in 1.20.1")
    size = d.get("size", 0)
    if isinstance(size, int) and size > JIGSAW_MAX[target]:
        rep.err(path, "jigsaw size %d is above the %s maximum (%d)" % (size, target, JIGSAW_MAX[target]))
    biomes = d.get("biomes")
    if isinstance(biomes, list) or (isinstance(biomes, str) and not biomes.startswith("#")):
        rep.warn(path, "biomes is not a tag: use #<ns>:has_structure/<id> so packs can change it")
    if target == "1.20.1":
        for k in ("pool_aliases", "dimension_padding", "liquid_settings"):
            if k in d:
                rep.err(path, "'%s' is 1.21.x only" % k)
    mdc = d.get("max_distance_from_center")
    if isinstance(mdc, int) and mdc > 116:
        rep.note(path, "max_distance_from_center %d: keep it close to the real size" % mdc)
    if GENERIC_NAME_RE.search(os.path.basename(path)):
        rep.warn(path, "generic AI-style name; use a plain one (see minecraft-content-voice)")


def check_structure_set(rep, path, d, salts):
    pl = d.get("placement", {})
    t = pl.get("type", "")
    if t.endswith("random_spread"):
        sp, se = pl.get("spacing"), pl.get("separation")
        if isinstance(sp, int) and isinstance(se, int):
            if se >= sp:
                rep.err(path, "separation (%d) must be smaller than spacing (%d)" % (se, sp))
            if sp < 12:
                rep.warn(path, "spacing %d chunks: far too common (vanilla structures use 20-80)" % sp)
            elif sp < 20:
                rep.note(path, "spacing %d chunks: fine for small decorations, too common for a building or dungeon" % sp)
        salt = pl.get("salt")
        if not salt:
            rep.warn(path, "salt missing or 0: sets with equal salt and spacing land on the same chunks")
        elif salt in salts:
            rep.warn(path, "salt %s is reused by %s" % (salt, salts[salt]))
        else:
            salts[salt] = path
    structs = d.get("structures", [])
    if not structs:
        rep.err(path, "no structures in set")


def check_template_pool(rep, path, d):
    els = d.get("elements", [])
    if not els:
        rep.note(path, "empty pool")
        return
    real = [e for e in els if e.get("element", {}).get("element_type", "") != "minecraft:empty_pool_element"]
    if len(real) == 1 and re.search(r"(start|base|center|main)", os.path.basename(path)):
        rep.warn(path, "start pool has one piece: the structure looks the same every time")
    no_proc = 0
    for e in els:
        el = e.get("element", {})
        et = el.get("element_type", "")
        if et == "minecraft:legacy_single_pool_element":
            rep.note(path, "legacy_single_pool_element ignores structure_void the modern way; prefer single_pool_element")
        if et in ("minecraft:single_pool_element", "minecraft:legacy_single_pool_element"):
            proc = el.get("processors")
            if proc in (None, "minecraft:empty") or proc == {"processors": []}:
                no_proc += 1
            if el.get("projection") == "terrain_matching" and re.search(r"(house|tower|wall|building|hut|base|keep|temple)", str(el.get("location", "")).split("/")[-1]):
                rep.warn(path, "%s uses terrain_matching: walls will follow the ground and bend; use rigid" % el.get("location"))
    if real and no_proc == len(real):
        rep.warn(path, "no element has a processor list: every copy is identical and unweathered")


def check_processor_list(rep, path, d):
    procs = d.get("processors", [])
    types = [p.get("processor_type", "") for p in procs]
    for p in procs:
        if p.get("processor_type", "").endswith("block_rot"):
            integ = p.get("integrity", 1)
            if integ < 0.5:
                rep.warn(path, "block_rot integrity %.2f removes over half the blocks" % integ)
            if "rottable_blocks" not in p:
                rep.note(path, "block_rot without rottable_blocks can also remove floors, chests and jigsaw targets")
    if any(t.endswith("block_rot") for t in types) and not any(t.endswith("protected_blocks") for t in types):
        rep.note(path, "consider a protected_blocks processor (#minecraft:features_cannot_replace)")


def check_configured_feature(rep, path, d):
    t = d.get("type", "")
    if not t.endswith(("ore", "scattered_ore")):
        return
    c = d.get("config", {})
    size = c.get("size", 0)
    if size > 20:
        rep.warn(path, "ore size %d is above anything vanilla uses (max ~20)" % size)
    targets = c.get("targets", [])
    tags = " ".join(json.dumps(x.get("target", {})) for x in targets)
    if "stone_ore_replaceables" in tags and "deepslate" not in tags:
        rep.warn(path, "no deepslate target: the ore stops in a flat line at y=0")
    for x in targets:
        st = x.get("state", {}).get("Name", "")
        if re.search(r"(glow|shining|radiant)", st):
            rep.note(path, "%s: glowing ore name; vanilla ores do not glow" % st)


def check_placed_feature(rep, path, d, target):
    feat = str(d.get("feature", ""))
    pl = d.get("placement", [])
    types = [p.get("type", "") for p in pl]
    is_ore = "ore" in feat or "ore" in os.path.basename(path)
    if is_ore and any(t.endswith("count") for t in types) and not any(t.endswith("in_square") for t in types):
        rep.err(path, "no in_square: every vein spawns at the chunk corner (ore columns every 16 blocks)")
    if is_ore and not any(t.endswith(":biome") or t == "biome" for t in types):
        rep.warn(path, "no 'biome' filter: vanilla ores keep one so features follow biome borders")
    cnt = None
    for p in pl:
        if p.get("type", "").endswith("count"):
            cnt = count_value(p.get("count"))
        if p.get("type", "").endswith("height_range"):
            span, htype = height_span(p.get("height", {}))
            if span is not None and is_ore and span >= 300 and str(htype).endswith("uniform"):
                rep.warn(path, "uniform height over %d blocks: the ore is everywhere; use a trapezoid band with a peak" % span)
    if is_ore and isinstance(cnt, (int, float)) and cnt >= 30 and "rarity_filter" not in " ".join(types):
        rep.note(path, "count %s per chunk: that is coal/iron level; fine only for a common ore" % cnt)


def check_biome_modifier(rep, path, d, target):
    p = norm(path)
    t = d.get("type", "")
    if "/forge/biome_modifier/" in p and not t.startswith("forge:"):
        rep.err(path, "type %s in a forge/biome_modifier folder" % t)
    if "/neoforge/biome_modifier/" in p and not t.startswith("neoforge:"):
        rep.err(path, "type %s in a neoforge/biome_modifier folder (NeoForge needs neoforge:*)" % t)
    if target == "1.21.1" and "/forge/biome_modifier/" in p:
        rep.note(path, "forge/ folder on 1.21.1: right for Forge, wrong for NeoForge (neoforge/biome_modifier)")
    if t.endswith("add_spawns"):
        sp = d.get("spawners", [])
        sp = sp if isinstance(sp, list) else [sp]
        for s in sp:
            w = s.get("weight", 0)
            if w >= 50 and not str(s.get("type", "")).startswith("minecraft:"):
                rep.warn(path, "%s spawn weight %d: new mobs sit around 5-30" % (s.get("type"), w))
        if d.get("biomes") in ("#minecraft:is_overworld", "#c:is_overworld"):
            rep.warn(path, "mob added to every overworld biome: pick 2-5 fitting biomes")


def check_loot(rep, path, d, target):
    pools = d.get("pools", [])
    total_rolls = 0
    for pool in pools:
        r = pool.get("rolls", 1)
        rmax = count_value(r) if not isinstance(r, (int, float)) else r
        if isinstance(r, dict) and "max" in r:
            rmax = r["max"]
        total_rolls += rmax or 0
        entries = pool.get("entries", [])
        tw = sum(e.get("weight", 1) for e in entries) or 1
        for e in entries:
            name = e.get("name", "")
            share = e.get("weight", 1) / tw
            if name in ENDGAME_ITEMS:
                rep.warn(path, "%s in a chest table (%.0f%% of its pool): endgame loot belongs in rare, guarded places or nowhere" % (name, share * 100))
            elif name in VALUABLE_ITEMS and share > 0.25:
                rep.warn(path, "%s is %.0f%% of its pool: valuable items should be rare entries" % (name, share * 100))
            for f in e.get("functions", []):
                fn = f.get("function", "")
                if fn.endswith("set_count"):
                    c = f.get("count")
                    mx = c if isinstance(c, (int, float)) else (c or {}).get("max")
                    if isinstance(mx, (int, float)) and mx > 32:
                        rep.warn(path, "%s set_count up to %s: big stacks read as generated" % (name, mx))
                if fn.endswith("enchant_with_levels"):
                    lv = f.get("levels")
                    mx = lv if isinstance(lv, (int, float)) else (lv or {}).get("max")
                    if isinstance(mx, (int, float)) and mx > 30:
                        rep.warn(path, "enchant_with_levels up to %s (table max is 30)" % mx)
                if target == "1.21.1" and fn.endswith("set_nbt"):
                    rep.err(path, "set_nbt was removed in 1.20.5; use set_components")
                if target == "1.20.1" and fn.endswith("set_components"):
                    rep.err(path, "set_components does not exist in 1.20.1; use set_nbt")
                if target == "1.21.1" and fn.endswith(("enchant_randomly",)) and "enchantments" in f:
                    rep.err(path, "enchant_randomly 'enchantments' is 1.20.1; 1.21.1 uses 'options'")
                if target == "1.20.1" and fn.endswith(("enchant_randomly", "enchant_with_levels")) and "options" in f:
                    rep.err(path, "'options' is 1.21 syntax; 1.20.1 uses 'enchantments' / 'treasure'")
                if target == "1.21.1" and fn.endswith("enchant_with_levels") and "treasure" in f:
                    rep.err(path, "'treasure' was replaced by 'options' (a tag) in 1.21")
    if d.get("type", "").endswith("chest") and total_rolls > 12:
        rep.warn(path, "up to %d rolls: a 27-slot chest that is almost full looks generated; 3-8 is typical" % total_rolls)


def classify(path, d):
    p = norm(path)
    for key, kind in (("/worldgen/structure_set/", "structure_set"),
                      ("/worldgen/template_pool/", "template_pool"),
                      ("/worldgen/processor_list/", "processor_list"),
                      ("/worldgen/configured_feature/", "configured_feature"),
                      ("/worldgen/placed_feature/", "placed_feature"),
                      ("/worldgen/structure/", "structure"),
                      ("/biome_modifier/", "biome_modifier"),
                      ("/loot_table/", "loot"), ("/loot_tables/", "loot")):
        if key in p:
            return kind
    if not isinstance(d, dict):
        return None
    if "placement" in d and "structures" in d: return "structure_set"
    if "elements" in d and "fallback" in d: return "template_pool"
    if "processors" in d: return "processor_list"
    if "feature" in d and "placement" in d: return "placed_feature"
    if d.get("type", "").endswith("jigsaw"): return "structure"
    if "pools" in d: return "loot"
    if str(d.get("type", "")).split(":")[0] in ("forge", "neoforge") and "biomes" in d: return "biome_modifier"
    if "config" in d and "type" in d: return "configured_feature"
    return None


def lint_file(rep, path, target, opts, salts):
    check_folders(rep, path, target)
    if path.endswith(".nbt"):
        check_nbt(rep, path, target, opts)
        return
    try:
        d = json.load(open(path, encoding="utf-8"))
    except Exception as e:  # noqa: BLE001
        rep.err(path, "invalid JSON: %s" % e)
        return
    kind = classify(path, d)
    if kind is None:
        return
    if kind in ("structure", "structure_set", "placed_feature", "configured_feature", "processor_list", "loot"):
        check_int_providers(rep, path, d, target)
    {"structure": lambda: check_structure(rep, path, d, target),
     "structure_set": lambda: check_structure_set(rep, path, d, salts),
     "template_pool": lambda: check_template_pool(rep, path, d),
     "processor_list": lambda: check_processor_list(rep, path, d),
     "configured_feature": lambda: check_configured_feature(rep, path, d),
     "placed_feature": lambda: check_placed_feature(rep, path, d, target),
     "biome_modifier": lambda: check_biome_modifier(rep, path, d, target),
     "loot": lambda: check_loot(rep, path, d, target)}[kind]()


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("paths", nargs="+")
    ap.add_argument("--target", choices=sorted(DATA_VERSION), default="1.21.1")
    ap.add_argument("--max-share", type=float, default=0.6, help="max share of one solid block in an NBT (default 0.6)")
    ap.add_argument("--strict", action="store_true", help="exit 1 on warnings too")
    ap.add_argument("--no-notes", dest="quiet_notes", action="store_true", help="hide NOTE lines")
    opts = ap.parse_args()

    files = []
    for p in opts.paths:
        if os.path.isdir(p):
            for root, _, names in os.walk(p):
                for n in sorted(names):
                    if n.endswith((".json", ".nbt")):
                        files.append(os.path.join(root, n))
        elif os.path.isfile(p):
            files.append(p)
        else:
            print("not found: %s" % p, file=sys.stderr)

    rep = Report()
    salts = {}
    for f in sorted(files):
        lint_file(rep, f, opts.target, opts, salts)

    order = {"ERROR": 0, "WARN": 1, "NOTE": 2}
    shown = [i for i in rep.items if not (opts.quiet_notes and i[0] == "NOTE")]
    for level, path, msg in sorted(shown, key=lambda i: (i[1], order[i[0]])):
        print("%-5s %s: %s" % (level, path, msg))
    n = Counter(i[0] for i in rep.items)
    print("\n%d file(s), target %s: %d error(s), %d warning(s), %d note(s)"
          % (len(files), opts.target, n["ERROR"], n["WARN"], n["NOTE"]))
    if n["ERROR"] or (opts.strict and n["WARN"]):
        sys.exit(1)


if __name__ == "__main__":
    main()
