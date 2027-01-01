#!/usr/bin/env python3
"""check_fight.py - reads the block of a boss in BossSettings.java and says what a player would find out the hard way.

    python check_fight.py PATH_TO_MOD drowned_captain

For each attack: the real length of the warning, the way out of its area and whether somebody walking or sprinting makes it. For each phase: at which
distances too few attacks are possible (two up to 7 blocks, one beyond: it walks closer meanwhile). Also: nothing against towers, two attacks that look or sound the same, blows to kill it. It changes nothing.
Plain Python 3.8+. It reads plain numbers: a value that is computed in the code is not seen.
"""
import re
import sys
from pathlib import Path


def fields(text):
    out = {}
    for name, value in re.findall(r"(?m)(?:^|[;{\s])(\w+)\s*=\s*([^;=]+);", text):
        value = value.strip()
        if value.startswith("new "):
            out[name] = [float(v) for v in re.findall(r"-?\d+\.?\d*", value.split("{", 1)[1])]
        elif re.fullmatch(r"-?\d*\.?\d+[fFdD]?", value):
            out[name] = float(value.rstrip("fFdD"))
        elif value.startswith('"'):
            out[name] = value.strip('"')
        else:
            out[name] = {"true": True, "false": False}.get(value, value.split(".")[-1])
    return out


def block(text, at):
    """The text between the brace at or after this place and its partner."""
    start = text.index("{", at)
    depth = 0
    for i in range(start, len(text)):
        depth += {"{": 1, "}": -1}.get(text[i], 0)
        if depth == 0:
            return text[start + 1:i], i
    sys.exit("check_fight.py: a brace is missing in BossSettings.java")


def defaults(text):
    """Start values out of the class itself, so that nothing is written twice."""
    out = {}
    for line in re.findall(r"(?m)^\s*public (?:static )?(?:final )?(?:float|int|String|boolean|Shape|At|Move)(?:\[\])? ([^;/(]+);", text):
        for name, value in re.findall(r"(\w+)\s*=\s*((?:new [^{]*)?\{[^}]*\}|[^,]+)", line):
            value = value.strip()
            out.update(fields(f"{name} = {'new x[]' if value.startswith('{') else ''}{value};"))
    return out


def way_out(a):
    """Blocks from the worst place, or from where a player usually stands, to the nearest border."""
    size, inner = a["size"], a["inner"]
    if a["shape"] == "LINE":
        return a["width"] / 2
    if a["shape"] == "ARC":                                 # stands 2.5 blocks before the body, back is out
        return max(0, size - 3.5)
    if inner > 0:
        return (size - inner) / 2
    if a["at"] == "AHEAD":                                  # stands close to the boss: out to the side or past it
        return min(size, max(1.0, size - max(0, a["ahead"] - 2.5)))
    return size


def main():
    if len(sys.argv) != 3:
        sys.exit(__doc__)
    found = list((Path(sys.argv[1]) / "src/main/java").rglob("BossSettings.java"))
    if not found:
        sys.exit("check_fight.py: there is no BossSettings.java in this mod")
    text = re.sub(r"(?m)//.*$", "", found[0].read_text(encoding="utf-8"))
    m = re.search(r'=\s*add\("' + re.escape(sys.argv[2]) + r'"', text)
    if not m:
        sys.exit(f"check_fight.py: there is no boss {sys.argv[2]}. There is " + ", ".join(re.findall(r'=\s*add\("(\w+)"', text)))
    attack_class = block(text, text.index("class Attack"))[0]
    base, plain = defaults(text[:text.index("public enum At")]), defaults(attack_class)
    body, attacks = block(text, m.end())[0], {}
    rest = body
    while True:
        a = re.search(r'attack\("(\w+)",\s*new Attack\(\)\s*\{', rest)
        if not a:
            break
        inside, end = block(rest, a.end() - 1)
        attacks[a.group(1)] = {**plain, **fields(inside)}
        rest = rest[:a.start()] + rest[end + 1:]
    s = {**base, **fields(rest)}
    phases = len(s["phaseAt"]) + 1
    quick = s["warning"] / s["difficulty"]
    bad = []
    print(f"{sys.argv[2]}: {phases} phase{'s' * (phases > 1)}, {len(attacks)} attacks, difficulty {s['difficulty']:g}")
    print(f"  {s['health'] / 7:.0f} blows with a diamond sword, {s['health'] / 6:.0f} with an iron one, without counting its armor and the stun\n")
    print(f"  {'attack':<12}{'phases':<9}{'range':<9}{'warning':<10}{'way out':<11}a player who")
    for name, a in attacks.items():
        ticks = max(10, round(a["warn"] * quick))
        way, time = way_out(a), max(0, ticks - 8)
        if a.get("jump"):
            says = "jumps"
        elif a["damage"] <= 0 and a["stayDamage"] <= 0 or a["damage"] <= 0 and not a["stay"]:
            says = "has time, it does no damage itself"
        elif way <= time * 0.216:
            says = "walks makes it"
        elif way <= time * 0.28:
            says = "sprints makes it"
        else:
            need = int(way / 0.28 + 8.99)
            says = f"sprints at once is still {way - time * 0.28:.1f} blocks inside"
            bad.append(f"{name}: too short to get out. warn = {round(need / quick + 0.49)}, or a smaller area" + (". Unless it is meant for the shield" if a["shieldStuns"] else ""))
        when = ", ".join(f"{p:.0f}" for p in a["phases"]) if a["phases"] else "all"
        print(f"  {name:<12}{when:<9}{a['minRange']:g}-{a['maxRange']:<7g}{ticks / 20:<4.1f}s     {way:<4.1f}blocks {says}")
    print()
    for p in range(1, phases + 1):
        here = {n: a for n, a in attacks.items() if (not a["phases"] or p in a["phases"]) and a["weight"] > 0}
        thin = [d for d in range(0, int(s["arenaRadius"]) + 1) if sum(a["minRange"] <= d <= a["maxRange"] for a in here.values()) < (2 if d < 8 else 1)]
        if thin:
            spans, start = [], thin[0]
            for d, n in zip(thin, thin[1:] + [None]):
                if n != d + 1:
                    spans.append(f"{start}" if start == d else f"{start} to {d}")
                    start = n
            bad.append(f"phase {p}: too few attacks at {' and '.join(spans)} blocks. Change minRange, maxRange or phases")
        if not any(a["height"] >= 16 for a in here.values()):
            bad.append(f"phase {p}: nobody on a tower is ever hit. One attack with height = 16")
        if p > 1 and not any(a["phases"] and min(a["phases"]) == p for a in attacks.values()) and not (len(s["phaseEdge"]) >= p and s["phaseEdge"][p - 1] > s["phaseEdge"][p - 2]):
            bad.append(f"phase {p}: nothing new in it")
    names = list(attacks)
    for i, n in enumerate(names):
        for k in names[i + 1:]:
            a, b = attacks[n], attacks[k]
            if a["phases"] and b["phases"] and not set(a["phases"]) & set(b["phases"]):
                continue
            if a["pose"] == b["pose"] and abs(a["aim"] - b["aim"]) < 6:
                bad.append(f"{n} and {k} begin alike: the same pose and nearly the same aim")
            if a["soundWarn"] == b["soundWarn"] and a["pitchWarn"] == b["pitchWarn"]:
                bad.append(f"{n} and {k} have the same soundWarn")
    for n, a in attacks.items():
        if a["adds"].split(":")[-1] in ("zombie", "skeleton", "stray", "drowned", "phantom", "zombie_villager", "bogged"):
            bad.append(f"{n}: {a['adds']} burns in the sun")
        if a["then"] and a["then"] not in attacks:
            bad.append(f"{n}: then names no attack, {a['then']}")
        if a.get("chain") and (a["shape"] != "LINE" or not a["travel"]):
            bad.append(f"{n}: a chain needs shape = Shape.LINE and travel")
    print("\n".join("- " + b for b in bad) if bad else "Nothing found.")


if __name__ == "__main__":
    main()
