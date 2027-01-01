"""What can be found in the mod's files without starting the game. Used by selftest.py."""
import json
import re
import struct
from pathlib import Path

# folder names of 1.20.1 and 1.21.1. The wrong one is not reported by the game: the files are just never read.
FOLDERS = {"recipes": "recipe", "loot_tables": "loot_table", "advancements": "advancement", "structures": "structure", "predicates": "predicate",
           "item_modifiers": "item_modifier", "functions": "function"}
TAGS = {"items": "item", "blocks": "block", "entity_types": "entity_type", "fluids": "fluid", "game_events": "game_event"}


class Mod:
    """The project: where it is, its loader, id, sources and resources."""

    def __init__(self, root):
        self.root = Path(root).resolve()
        self.java = self.root / "src/main/java"
        roots = [self.root / "src/main/resources", self.root / "src/generated/resources", self.root / "src/main/templates"]
        self.resources = [r for r in roots if r.is_dir()]
        if not self.java.is_dir() or not any((self.root / n).is_file() for n in ("build.gradle", "build.gradle.kts")):
            raise SystemExit(f"selftest: {self.root} is no mod project. Give the folder that holds build.gradle and src/main/java")
        gradle = "\n".join(p.read_text(encoding="utf-8", errors="replace") for p in self.root.glob("*.gradle*") if p.is_file())
        props = self.root / "gradle.properties"
        self.props = dict(re.findall(r"(?m)^\s*([\w.]+)\s*=\s*(.*?)\s*$", props.read_text(encoding="utf-8", errors="replace"))) if props.is_file() else {}
        self.toml = next((r / "META-INF" / n for r in self.resources for n in ("neoforge.mods.toml", "mods.toml") if (r / "META-INF" / n).is_file()), None)
        if self.toml is None:
            raise SystemExit("selftest: no mods.toml and no neoforge.mods.toml. Only Forge 1.20.1 and NeoForge 1.21.1 are supported"
                             + (", this is a Fabric mod" if any((r / "fabric.mod.json").is_file() for r in self.resources) else ""))
        self.loader = "neoforge-1.21.1" if self.toml.name == "neoforge.mods.toml" else "forge-1.20.1"
        version = next((v for k, v in self.props.items() if k in ("minecraft_version", "mc_version", "minecraftVersion")), None)
        if version is None:
            m = re.search(r"net\.minecraftforge:forge:(1\.\d+(?:\.\d+)?)|\bversion\s*=\s*[\"'](21\.1|1\.20\.1|1\.21\.1)[.\-\"']", gradle)
            version = (m.group(1) or {"21.1": "1.21.1"}.get(m.group(2), m.group(2))) if m else None
        if version and version != self.loader.split("-")[1]:
            raise SystemExit(f"selftest: this mod is for Minecraft {version}. The driver is written for Forge 1.20.1 and NeoForge 1.21.1")
        text = self.toml.read_text(encoding="utf-8", errors="replace")
        ids = [self.fill(i) for i in re.findall(r"(?m)^\s*modId\s*=\s*[\"']([^\"']+)[\"']", text.split("[[dependencies")[0])]
        if not ids:
            raise SystemExit(f"selftest: no modId in {self.toml}")
        self.id = ids[0]
        self.classes, self.sources = {}, {}
        for p in sorted(self.java.rglob("*.java")):
            code = p.read_text(encoding="utf-8", errors="replace")
            m = re.search(r"(?m)^\s*package\s+([\w.]+)\s*;", code)
            name = (m.group(1) + "." if m else "") + p.stem
            self.classes[name] = p.relative_to(self.root).as_posix()
            self.sources[name] = code
        self.packages = sorted({".".join(n.split(".")[:3]) for n in self.classes if n.count(".") >= 2})

    def fill(self, value):
        return re.sub(r"\$\{(?:project\.)?(\w+)\}", lambda m: self.props.get(m.group(1), m.group(0)), value)

    def files(self, kind):
        """(path inside assets or data, full path) of all files under assets or data."""
        for r in self.resources:
            base = r / kind
            if base.is_dir():
                for p in sorted(base.rglob("*")):
                    if p.is_file():
                        yield p.relative_to(base).as_posix(), p

    def rel(self, p):
        return p.relative_to(self.root).as_posix()


def png_size(p):
    head = p.read_bytes()[:24]
    return struct.unpack(">II", head[16:24]) if head[:8] == b"\x89PNG\r\n\x1a\n" else None


def check(mod):
    """Findings, and for later the ids that the server should load."""
    out = []

    def add(level, name, what, detail="", where=""):
        out.append(dict(level=level, id=name, what=what, detail=detail, where=where, unit="files"))

    new = mod.loader.startswith("neoforge")
    assets = dict(mod.files("assets"))
    data = dict(mod.files("data"))
    lower = {k.lower(): k for k in assets}
    parsed = {}
    for name, p in list(assets.items()) + list(data.items()):
        if name.split("/")[-1].startswith(".") or p.suffix.lower() in (".psd", ".bbmodel", ".aseprite", ".txt", ".md"):
            continue
        if not re.fullmatch(r"[a-z0-9/._-]+", name):
            add("error", f"file-name/{name}", f"file name with a character the game refuses: {name}", "Only a to z, 0 to 9, _ - . Windows hides a wrong capital letter while you develop, the finished jar does not.", mod.rel(p))
        if p.suffix in (".json", ".mcmeta"):
            try:
                parsed[name] = json.loads(p.read_text(encoding="utf-8-sig"))
            except ValueError as ex:
                add("error", f"json/{name}", f"broken JSON: {name}: {ex}", "", mod.rel(p))
        if p.suffix == ".png" and png_size(p) is None:
            add("error", f"png/{name}", f"no real PNG: {name}", "Its ending says png, its content does not.", mod.rel(p))

    # folders with the names of the other version
    for name, p in data.items():
        parts = name.split("/")
        if len(parts) < 3:
            continue
        table, folder = (TAGS, parts[2]) if parts[1] == "tags" else (FOLDERS, parts[1])
        right = table.get(folder) if new else {v: k for k, v in table.items()}.get(folder)
        if right:
            shown = "/".join(parts[:3] if parts[1] == "tags" else parts[:2])
            add("error", f"folder/{shown}", f"data/{shown} is never read by {mod.loader.split('-')[1]}: the folder is called {right} there", "The game says nothing about it, the files just do nothing.", mod.rel(p.parent))

    def there(ref, folder, ending, who, what):
        ref = ref if ":" in ref else "minecraft:" + ref
        space, path = ref.split(":", 1)
        if space != mod.id:
            return
        want = f"{space}/{folder}/{path}{ending}"
        if want in assets:
            return
        close = lower.get(want.lower())
        add("error", f"sound-file/{space}:{folder}/{path}{ending}" if what == "sound file" else f"{what}/{ref}", f"{who} names the {what} {ref}, " + (f"but the file is spelt {close}" if close else f"but assets/{want} is not there"),
            "Upper and lower case count in the finished jar." if close else "")

    for name, j in parsed.items():
        parts = name.split("/")
        if parts[0] != mod.id or len(parts) < 3 or not isinstance(j, dict):
            continue
        if name not in assets:
            continue
        if parts[1] == "models":
            if isinstance(j.get("parent"), str):
                there(j["parent"], "models", ".json", name, "model")
            for t in (j.get("textures") or {}).values() if isinstance(j.get("textures"), dict) else ():
                if isinstance(t, str) and not t.startswith("#"):
                    there(t, "textures", ".png", name, "texture")
            for o in j.get("overrides") or ():
                if isinstance(o, dict) and isinstance(o.get("model"), str):
                    there(o["model"], "models", ".json", name, "model")
        elif parts[1] == "blockstates":
            for m in re.findall(r'"model"\s*:\s*"([^"]+)"', json.dumps(j)):
                there(m, "models", ".json", name, "model")
    sounds = parsed.get(f"{mod.id}/sounds.json")
    if isinstance(sounds, dict):
        for event, body in sounds.items():
            for s in (body.get("sounds") or ()) if isinstance(body, dict) else ():
                ref = s if isinstance(s, str) else s.get("name", "") if s.get("type") != "event" else ""
                if ref:
                    there(ref, "sounds", ".ogg", f"sounds.json, {event}", "sound file")

    lang = parsed.get(f"{mod.id}/lang/en_us.json")
    lang = lang if isinstance(lang, dict) else {}
    for cls, code in mod.sources.items():
        where = mod.classes[cls]
        for key in re.findall(r'\b(?:translatable|KeyMapping|literalTranslatable)\(\s*"([^"]+)"\s*[,)]', code) + re.findall(r'KeyMapping\([^;]*?"(key\.categories\.[^"]+)"\s*\)', code):
            if mod.id in key and key not in lang:
                add("error", f"name/{key}", f"the code shows the text {key}, but en_us.json has no line for it", "", where)
        for path in re.findall(r'"((?:\w+:)?textures/[^"]+\.png)"', code):
            space, path = path.split(":") if ":" in path else (mod.id, path)
            if space == mod.id and f"{space}/{path}" not in assets and (":" in path or not re.search(r'"minecraft"|withDefaultNamespace|new ResourceLocation\("textures|parse\("textures', code)):
                add("error", f"texture/{space}:{path}", f"the code names the texture {space}:{path}, but assets/{space}/{path} is not there", "", where)
    for key in lang:
        m = re.fullmatch(rf"item\.{re.escape(mod.id)}\.([a-z0-9_]+)", key)
        if m and f"{mod.id}/models/item/{m.group(1)}.json" not in assets and any(re.search(rf'"{m.group(1)}"', c) for c in mod.sources.values()):
            add("error", f"model/{mod.id}:{m.group(1)}", f"the item {m.group(1)} has a name, but no model: models/item/{m.group(1)}.json is not there", "It shows as a purple and black cube.")

    # values that a variant cannot have
    for name, j in parsed.items():
        parts = name.split("/")
        if len(parts) > 2 and parts[0] == mod.id and parts[1] == "blockstates" and isinstance(j, dict):
            for variant in j.get("variants") or {}:
                for pair in filter(None, variant.split(",")):
                    k, _, v = pair.partition("=")
                    if k in ("lit", "powered", "open", "waterlogged", "active", "triggered", "extended", "hanging") and v not in ("true", "false"):
                        add("error", f"blockstate/{mod.id}:blockstates/{parts[-1]}", f"{name} has the variant {variant}: {k} is only true or false", "", mod.rel(assets[name]))
        if name in data and len(parts) > 2 and parts[1] in ("recipe", "recipes") and isinstance(j, dict) and isinstance(j.get("result"), dict) and str(j.get("type", "")).startswith("minecraft:crafting"):
            wrong = "item" if new else "id"
            if wrong in j["result"] and ("id" if new else "item") not in j["result"]:
                add("error", f"recipe/{parts[0]}:{'/'.join(parts[2:])[:-5]}", f"{name}: \"result\" has \"{wrong}\", {mod.loader.split('-')[1]} wants \"{'id' if new else 'item'}\"", "", mod.rel(data[name]))

    # client classes in code that a dedicated server loads: only a lead, the server start proves it
    for cls, code in mod.sources.items():
        if re.search(r"(?m)^import net\.minecraft\.client\.", code) and re.search(r"\bclass\s+\w+(?:<[^{]*>)?\s+extends\s+(?:\w*Item|\w*Block|\w*Entity|Mob|Monster|Animal|MobEffect|Projectile\w*)\b", code):
            add("look", f"client-import/{cls}", f"{cls.split('.')[-1]} is loaded by a dedicated server and imports net.minecraft.client", "The server check proves or clears it.", mod.classes[cls])

    wanted = {"recipe": set(), "advancement": set()}
    for name, j in parsed.items():
        parts = name.split("/")
        if name not in data or parts[0] != mod.id or not isinstance(j, dict):
            continue
        if any(k in j for k in ("conditions", "neoforge:conditions", "forge:conditions")) or j.get("type") == "forge:conditional":
            continue
        for kind in wanted:
            if parts[1] in (kind, kind + "s"):
                wanted[kind].add("/".join(parts[2:])[:-5])
    return out, wanted
