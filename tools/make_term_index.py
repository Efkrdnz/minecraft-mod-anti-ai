#!/usr/bin/env python3
"""make_term_index.py - build docs/TERMS.md, one table of every term in the
minecraft-terms-* skills, from the entries themselves.

Usage (from the repo root):
    python tools/make_term_index.py            # write docs/TERMS.md
    python tools/make_term_index.py --check    # exit 1 if docs/TERMS.md is out of date

An entry is a heading in skills/minecraft-terms-*/references/*.md with a "Meaning"
line under it. Plain Python 3.8+, no packages.
"""
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "docs", "TERMS.md")
AREAS = [
    ("minecraft-terms-vfx", "Visual effects"),
    ("minecraft-terms-textures", "Textures and pixel art"),
    ("minecraft-terms-animation", "Animation"),
    ("minecraft-terms-models-rendering", "Models, light and rendering"),
    ("minecraft-terms-gui-hud", "GUI and HUD"),
    ("minecraft-terms-combat-feel", "Combat and game feel"),
    ("minecraft-terms-sound", "Sound"),
    ("minecraft-terms-worldgen-building", "World generation and building"),
    ("minecraft-terms-mobs-bosses", "Mobs and bosses"),
    ("minecraft-terms-systems-code", "Game systems and code"),
]


def split_heading(head, body):
    """Return (English term, Turkish wording)."""
    head = re.sub(r"\s*`(?:general|minecraft)`\s*$", "", head).strip()
    m = re.search(r"\s*\(TR: (.*)\)$", head)                       # Term (TR: ...)
    if m:
        return head[:m.start()], m.group(1)
    if " \u2014 " in head:                                         # Term - turkish
        en, tr = head.split(" \u2014 ", 1)
        return en, tr
    first = "\n".join(body.strip().split("\n")[:2])
    m = re.search(r"(?:\*\*)?(?:TR|Turkish):(?:\*\*)?\s*([^\n]+)", first)
    if m:
        tr = re.sub(r"\s*\u00b7\s*`(?:general|minecraft)`.*$", "", m.group(1))
        return head, tr.strip()
    m = re.search(r"\s*\(([^()]*(?:\([^()]*\))?[^()]*)\)$", head)  # Term (turkish)
    if m:
        return head[:m.start()], m.group(1)
    return head, ""


def first_sentence(body):
    m = re.search(r"\*\*Meaning:?\*\*:?\s*(.*?)(?=\n\s*- \*\*|\n\n|\Z)", body, re.S)
    text = re.sub(r"\s+", " ", m.group(1)).strip()
    cut = re.match(r"(.{25,}?[.!?])(?=\s+[A-Z`\"]|$)", text)
    return cut.group(1) if cut else text


def entries(skill):
    folder = os.path.join(ROOT, "skills", skill, "references")
    for name in sorted(os.listdir(folder)):
        if not name.endswith(".md") or name in ("prompts.md", "sources.md"):
            continue
        with open(os.path.join(folder, name), encoding="utf-8") as f:
            parts = re.split(r"(?m)^#{2,4} (.*)$", f.read())
        for head, body in zip(parts[1::2], parts[2::2]):
            if re.search(r"\*\*Meaning", body):
                en, tr = split_heading(head, body)
                yield name, en.strip(), tr.strip(), first_sentence(body)


def cell(text):
    return text.replace("|", "\\|")


def build():
    rows = {skill: list(entries(skill)) for skill, _ in AREAS}
    total = sum(len(r) for r in rows.values())
    out = ["# All terms", "",
           f"{total} terms in 10 areas, with the Turkish wording and a short meaning. The link opens the",
           "file with the full entry: what the term changes, a ready prompt line with numbers, the",
           "Minecraft side per loader, and when the term makes things worse.", "",
           "Made by `tools/make_term_index.py` from the skills. Edit the entries, not this file.", ""]
    out += [f"- [{title}](#{re.sub(r'[^a-z0-9 -]', '', title.lower()).replace(' ', '-')}) ({len(rows[s])})"
            for s, title in AREAS]
    for skill, title in AREAS:
        out += ["", f"## {title}", "", f"Skill: [`{skill}`](../skills/{skill}/SKILL.md)", "",
                "| Term | T\u00fcrk\u00e7e | Meaning |", "|---|---|---|"]
        for name, en, tr, mean in rows[skill]:
            out.append(f"| [{cell(en)}](../skills/{skill}/references/{name}) | {cell(tr)} | {cell(mean)} |")
    return "\n".join(out) + "\n", total


def main():
    text, total = build()
    if "--check" in sys.argv[1:]:
        old = open(OUT, encoding="utf-8").read() if os.path.exists(OUT) else ""
        if old.replace("\r\n", "\n") != text:
            print("docs/TERMS.md is out of date; run python tools/make_term_index.py")
            return 1
        print(f"docs/TERMS.md is up to date ({total} terms)")
        return 0
    with open(OUT, "w", encoding="utf-8", newline="\n") as f:
        f.write(text)
    print(f"wrote docs/TERMS.md ({total} terms)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
