#!/usr/bin/env python3
"""find_tells.py - search a Minecraft mod source tree for code patterns that usually
mean "AI-generated look". Each hit is a lead to review, not automatically wrong.

Usage: python find_tells.py [project-root]      (default: current directory)
Works for Java and Kotlin sources, GLSL shaders and lang JSON. No packages needed; runs on
Windows, macOS and Linux.
"""
import os
import re
import sys

SHOWN = 15
CHECKS = [
    ("GUI drawn with fill/gradients instead of textures", "code",
     r"\.(fill|fillGradient|renderOutline)\(|DrawableHelper\.fill|drawContext\.fill"),
    ("Translucent black ARGB panels (0xAA000000 style)", "code",
     r"0x[0-9a-f]{2}000000|0x[0-9a-f]{2}101010"),
    ("Sine-wave pulsing / smooth animation in rendering", "code",
     r"(Mth|Math|MathHelper)\.(sin|cos)\(.*(time|tick|age|millis|partial)"),
    ("Fractional GUI scaling", "code",
     r"pose\(\)\.scale\(|getMatrices\(\)\.scale\(|matrixStack\.scale\("),
    ("Particle geometry loops (rings/helix/sphere)", "code",
     r"for *\(.*(360|Math\.PI|TWO_PI|2 *\* *Math\.PI)"),
    ("Dust / generic vanilla particles used as effects", "code",
     r"DustParticleOptions|DustParticleEffect|ParticleTypes\.(END_ROD|ENCHANT|WITCH"
     r"|DRAGON_BREATH|SOUL_FIRE_FLAME|ELECTRIC_SPARK|GLOW)"),
    ("Custom shaders / raw GL (needs a fallback for shader packs)", "code",
     r"ShaderInstance|CoreShader|PostChain|PostEffectProcessor|GL11\.|GL20\.|glUniform"
     r"|RenderSystem\.setShader\(.*new"),
    ("Smooth or glowing shader maths (snap to texels, step, use a ramp)", "glsl",
     r"smoothstep\(|fresnel|bloom|glow|gl_FragCoord|\b(sin|cos)\(.*(time|age)|\bexp\(-"),
    ("Chat spam feedback with mod prefix or color codes", "code",
     r"displayClientMessage|sendSystemMessage|sendMessage\(|u00a7|§[0-9a-fk-or]"),
    ("Text-only cooldown/stat readouts", "code",
     r'String\.format\("%\.[0-9]f|cooldown.*\+ *"s"|"Cooldown|"Mana: '),
    ("Hype words in lang files", "lang",
     r"unleash|ethereal|arcane|celestial|primordial|forbidden|legendary|mystical|imbued"
     r"|infused|harness|nexus|ultimate"),
    ("Symbols/emoji in lang files", "lang", r"✦|⚡|★|❖|➤|▶|⚔|✧|☆|🔥|💀|✨"),
]
SKIP_DIRS = {".git", ".gradle", ".idea", "build", "run", "node_modules"}


def collect(src):
    """Return {'code': [(path, lines)], 'glsl': [...], 'lang': [...]} for the tree."""
    found = {"code": [], "glsl": [], "lang": []}
    for folder, dirs, files in os.walk(src):
        dirs[:] = sorted(d for d in dirs if d not in SKIP_DIRS)
        for name in sorted(files):
            path = os.path.join(folder, name)
            shown = path.replace(os.sep, "/")
            low = name.lower()
            if low.endswith((".java", ".kt")):
                kind = "code"
            elif low.endswith((".fsh", ".vsh", ".glsl")):
                kind = "glsl"
            elif low.endswith(".json") and "/lang/" in shown.lower():
                kind = "lang"
            else:
                continue
            with open(path, encoding="utf-8", errors="replace") as f:
                found[kind].append((shown, f.read().splitlines()))
    return found


def main():
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    root = sys.argv[1] if len(sys.argv) > 1 else "."
    if root in ("-h", "--help"):
        print(__doc__.strip())
        return 0
    if not os.path.isdir(root):
        print(f"not a folder: {root}", file=sys.stderr)
        return 2
    src = os.path.join(root, "src")
    if not os.path.isdir(src):
        src = root
    print("Scanning " + src.replace(os.sep, "/"))
    files = collect(src)
    for title, kind, pattern in CHECKS:
        rx = re.compile(pattern, re.IGNORECASE)
        hits = [f"{path}:{i}:{line}" for path, lines in files[kind]
                for i, line in enumerate(lines, 1) if rx.search(line)]
        print(f"\n== {title} ({len(hits)} hits)")
        for hit in hits[:SHOWN]:
            print(hit)
    print("\nNext: open each hit and decide. See minecraft-ai-tells-audit/checklist.md.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
