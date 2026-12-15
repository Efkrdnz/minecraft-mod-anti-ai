#!/usr/bin/env bash
# find_tells.sh - grep a Minecraft mod source tree for code patterns that usually
# mean "AI-generated look". Each hit is a lead to review, not automatically wrong.
#
# Usage: bash find_tells.sh [project-root]      (default: current directory)
# Works for Java and Kotlin sources plus lang JSON. Needs grep (ripgrep used if present).

ROOT="${1:-.}"
SRC="$ROOT/src"
[ -d "$SRC" ] || SRC="$ROOT"

if command -v rg >/dev/null 2>&1; then
  search() { rg -n --no-heading -i -g '*.java' -g '*.kt' -e "$1" "$SRC" 2>/dev/null; }
  search_lang() { rg -n --no-heading -i -g '*.json' -e "$1" "$SRC" 2>/dev/null | grep -i '/lang/'; }
else
  search() { grep -rniE --include='*.java' --include='*.kt' "$1" "$SRC" 2>/dev/null; }
  search_lang() { grep -rniE --include='*.json' "$1" "$SRC" 2>/dev/null | grep -i '/lang/'; }
fi

section() {
  local title="$1" pattern="$2" mode="${3:-code}"
  local out
  if [ "$mode" = lang ]; then out=$(search_lang "$pattern"); else out=$(search "$pattern"); fi
  local n=0
  [ -n "$out" ] && n=$(printf '%s\n' "$out" | wc -l | tr -d ' ')
  printf '\n== %s (%s hits)\n' "$title" "$n"
  [ -n "$out" ] && printf '%s\n' "$out" | head -n 15
}

echo "Scanning $SRC"

section "GUI drawn with fill/gradients instead of textures" \
  '\.(fill|fillGradient|renderOutline)\(|DrawableHelper\.fill|drawContext\.fill'
section "Translucent black ARGB panels (0xAA000000 style)" \
  '0x[0-9a-f]{2}000000|0x[0-9a-f]{2}101010'
section "Sine-wave pulsing / smooth animation in rendering" \
  '(Mth|Math|MathHelper)\.(sin|cos)\(.*(time|tick|age|millis|partial)'
section "Fractional GUI scaling" \
  'pose\(\)\.scale\(|getMatrices\(\)\.scale\(|matrixStack\.scale\('
section "Particle geometry loops (rings/helix/sphere)" \
  'for *\(.*(360|Math\.PI|TWO_PI|2 *\* *Math\.PI)'
section "Dust / generic vanilla particles used as effects" \
  'DustParticleOptions|DustParticleEffect|ParticleTypes\.(END_ROD|ENCHANT|WITCH|DRAGON_BREATH|SOUL_FIRE_FLAME|ELECTRIC_SPARK|GLOW)'
section "Custom shaders / raw GL" \
  'ShaderInstance|CoreShader|PostChain|PostEffectProcessor|GL11\.|GL20\.|glUniform|RenderSystem\.setShader\(.*new'
section "Chat spam feedback with mod prefix or color codes" \
  'displayClientMessage|sendSystemMessage|sendMessage\(|u00a7|§[0-9a-fk-or]'
section "Text-only cooldown/stat readouts" \
  'String\.format\("%\.[0-9]f|cooldown.*\+ *"s"|"Cooldown|"Mana: '
section "Hype words in lang files" \
  'unleash|ethereal|arcane|celestial|primordial|forbidden|legendary|mystical|imbued|infused|harness|nexus|ultimate' lang
section "Symbols/emoji in lang files" \
  '✦|⚡|★|❖|➤|▶|⚔|✧|☆|🔥|💀|✨' lang

echo
echo "Next: open each hit and decide. See minecraft-ai-tells-audit/checklist.md."
