#!/usr/bin/env python3
"""install.py - copy the GUI art classes into a mod, with its package and id. So nobody types them again.

    python install.py MOD [--modid x] [--package com.a.b] [--loader forge|neoforge] [--dry-run]
    python install.py MOD --only meter          of: meter, overlay, nodes, container. Without it: all

They land in PACKAGE.client.art. Files that are already there stay as they are. Plain Python 3.8+.
"""
import argparse
import re
import sys
from pathlib import Path

KIT = Path(__file__).resolve().parent.parent / "java"
PARTS = {"meter": "ArtMeter", "overlay": "ArtOverlay", "nodes": "ArtNodeScreen", "container": "ArtContainerScreen"}
VERSIONS = {"forge": "forge-1.20.1", "neoforge": "neoforge-1.21.1"}


def main():
    ap = argparse.ArgumentParser(description="Copy the GUI art classes into a Forge 1.20.1 or NeoForge 1.21.1 mod.")
    ap.add_argument("mod", type=Path)
    ap.add_argument("--modid")
    ap.add_argument("--package")
    ap.add_argument("--loader", choices=VERSIONS)
    ap.add_argument("--only", help="comma list of " + ", ".join(PARTS))
    ap.add_argument("--dry-run", action="store_true")
    a = ap.parse_args()
    parts = [x.strip() for x in (a.only or ",".join(PARTS)).split(",")]
    if set(parts) - set(PARTS):
        sys.exit("install.py: --only takes " + ", ".join(PARTS))
    java, main_ = a.mod / "src/main/java", a.mod / "src/main"
    tomls = {n: [p for d in ("resources", "templates") for p in [main_ / d / "META-INF" / f] if p.is_file()]
             for n, f in (("neoforge", "neoforge.mods.toml"), ("forge", "mods.toml"))}
    loader = a.loader or next((n for n, p in tomls.items() if p), None)
    package = modid = None
    for path in sorted(java.rglob("*.java")) if java.is_dir() else []:
        text = path.read_text(encoding="utf-8")
        m = re.search(r"@Mod\s*\(([^)]*)\)", text)
        if not m:
            continue
        package = package or re.search(r"(?m)^\s*package\s+([\w.]+)\s*;", text).group(1)
        quoted = re.search(r'"([a-z0-9_]+)"', m.group(1)) or re.search(r'\bString\s+MOD_?ID\s*=\s*"([a-z0-9_]+)"', text)
        modid = modid or (quoted and quoted.group(1))
    package, modid = a.package or package, a.modid or modid
    if not modid and tomls.get(loader):
        found = re.search(r'(?m)^\s*modId\s*=\s*"([a-z0-9_]+)"', tomls[loader][0].read_text(encoding="utf-8"))
        modid = found and found.group(1)
    missing = [n for n, v in (("--loader", loader), ("--package", package), ("--modid", modid)) if not v]
    if missing:
        sys.exit("install.py: cannot tell by itself, add " + ", ".join(missing))
    out = java.joinpath(*package.split("."), "client", "art")
    for src in sorted((KIT / "common").glob("*.java")) + sorted((KIT / VERSIONS[loader]).glob("*.java")):
        if src.stem in PARTS.values() and not any(PARTS[p] == src.stem for p in parts):
            continue
        if src.stem == "ArtClient" and not {"meter", "overlay"} & set(parts):
            continue
        text = re.sub(r"(?ms)^//#(\w+)\n(.*?)^//#end\n", lambda m: m.group(2) if m.group(1) in parts else "", src.read_text(encoding="utf-8"))
        text = text.replace("package com.example.examplemod.client.art;", f"package {package}.client.art;")
        text = text.replace("import com.example.examplemod.ExampleMod;\n", "").replace("ExampleMod.MODID", f'"{modid}"')
        to = out / src.name
        state = "stays" if to.exists() else "new"
        print(f"{state:5} {to.relative_to(a.mod)}")
        if state == "new" and not a.dry_run:
            out.mkdir(parents=True, exist_ok=True)
            to.write_text(text, encoding="utf-8")
    if {"meter", "overlay"} & set(parts):
        print(f"Next: edit ArtClient.java (names, sizes, place) and call {package}.client.art.ArtClient.init(modBus) from client-only code.")


if __name__ == "__main__":
    main()
