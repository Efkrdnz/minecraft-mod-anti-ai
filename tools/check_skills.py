#!/usr/bin/env python3
"""check_skills.py - check every skill in this repo against the Agent Skills format,
so the same folders load in Claude Code and in Codex.

Usage (from the repo root):
    python tools/check_skills.py                  # all skills
    python tools/check_skills.py --only minecraft-terms-*
    python tools/check_skills.py --strict         # warnings also fail (exit 1)
    python tools/check_skills.py --list           # name and description lengths

Plain Python 3.8+, no packages. Exit code: 0 clean, 1 problems, 2 wrong usage.

Limits and where they come from:
  name 1-64 chars, a-z 0-9 and single hyphens, equal to the folder   agentskills.io
  description 1-1024 chars; SKILL.md under 500 lines / 5000 tokens   agentskills.io
  skill list budget: 1% of the context window                        Claude Code docs
  skill list budget: 2% of the context window, 8000 chars if unknown Codex docs
  description at most 350 chars                                      this repo's own rule
"""
import argparse
import fnmatch
import os
import re
import sys
from concurrent.futures import ThreadPoolExecutor

SPEC_KEYS = {"name", "description", "license", "compatibility", "metadata", "allowed-tools"}
MAX_NAME, MAX_DESC, REPO_DESC = 64, 1024, 350
MAX_LINES, MAX_TOKENS = 500, 5000
BUDGET = 8000            # chars: Codex fallback, and about 1% of a 200k window
UMBRELLA = "minecraft-anti-ai-style"
TERMS = "minecraft-terms-"

# Text that only means something inside Claude Code.
CLAUDE_ONLY = [
    (r"\$ARGUMENTS\b|\$\{?CLAUDE_[A-Z_]+", "Claude Code variable"),
    (r"(?m)(?:^|\s)!`[^`\n]+`", "Claude Code !`command` injection"),
    (r"\b(?:WebFetch|WebSearch|TodoWrite|AskUserQuestion|NotebookEdit)\b", "Claude Code tool name"),
    (r"\b(?:Task|Agent|Read|Edit|Write|Bash|Glob|Grep|Skill) tool\b", "Claude Code tool name"),
    (r"(?i)\bsub-?agents?\b", "subagents"),
    (r"(?i)\bslash commands?\b", "slash commands"),
    (r"\.claude/|CLAUDE\.md", "Claude Code path (name the Codex one too)"),
]
PATH_IN_CODE = re.compile(
    r"(?<![\w./<>-])((?:\.\./)*(?:[\w.-]+/)*[\w.-]+\.(?:md|py|sh|grid|png|gif|json|yaml|yml|ogg))(?![\w/])")
MD_LINK = re.compile(r"\]\(\s*<?([^)\s>]+)>?(?:\s+\"[^\"]*\")?\s*\)")
SKILL_NAME = re.compile(r"`(minecraft-[a-z0-9-]+)`")


class Report:
    def __init__(self):
        self.items = []

    def add(self, level, skill, text):
        if (level, skill, text) not in self.items:
            self.items.append((level, skill, text))

    def count(self, level):
        return sum(1 for i in self.items if i[0] == level)


def read_text(path):
    with open(path, "rb") as f:
        raw = f.read()
    return raw, raw.decode("utf-8")


def parse_scalar(value):
    """Return (text, problem) for a one-line YAML scalar."""
    v = value.strip()
    if v[:1] == '"':
        if not re.fullmatch(r'"(?:[^"\\]|\\.)*"', v):
            return v, "double quotes are not closed or not escaped"
        return re.sub(r'\\(["\\/])', r"\1", v[1:-1]), None
    if v[:1] == "'":
        if not re.fullmatch(r"'(?:[^']|'')*'", v):
            return v, "single quotes are not closed or not doubled"
        return v[1:-1].replace("''", "'"), None
    if v[:1] in tuple("[]{}&*!|>%@`#,") or v[:2] in ("- ", "? "):
        return v, "starts with a character YAML treats as syntax; put it in double quotes"
    if re.search(r":(\s|$)", v) or " #" in v:
        return v, "holds ': ' or ' #'; put it in double quotes"
    return v, None


def frontmatter(text):
    """Return (fields, body, problems). Only flat 'key: value' lines are needed here."""
    problems = []
    lines = text.split("\n")
    if lines[0].rstrip("\r") != "---":
        return {}, text, ["SKILL.md does not start with a '---' line"]
    end = next((i for i, l in enumerate(lines[1:], 1) if l.rstrip("\r") == "---"), None)
    if end is None:
        return {}, text, ["frontmatter is not closed with '---'"]
    fields, last = {}, None
    for line in lines[1:end]:
        line = line.rstrip("\r")
        if not line.strip() or line.lstrip().startswith("#"):
            continue
        if line[0] in " \t":
            if last in ("name", "description"):
                problems.append(f"'{last}' runs over several lines; keep it on one")
            continue
        m = re.match(r"([A-Za-z0-9_-]+):(.*)$", line)
        if not m:
            problems.append(f"cannot read frontmatter line: {line[:60]}")
            continue
        last = m.group(1)
        if last in fields:
            problems.append(f"'{last}' appears twice")
        value, bad = parse_scalar(m.group(2))
        if bad and last in ("name", "description"):
            problems.append(f"'{last}' {bad}")
        fields[last] = value
    return fields, "\n".join(lines[end + 1:]), problems


def strip_fences(text):
    return re.sub(r"(?ms)^\s*(```|~~~).*?^\s*\1\s*$", "", text)


def check_links(rep, name, skill_dir, path, text, known):
    rel_file = os.path.relpath(path, skill_dir).replace(os.sep, "/")
    here = os.path.dirname(path)
    prose = strip_fences(text)
    for target in MD_LINK.findall(prose):
        if re.match(r"[a-zA-Z][a-zA-Z0-9+.-]*:|#", target):
            continue
        clean = target.split("#")[0].split("?")[0]
        if "\\" in clean:
            rep.add("ERROR", name, f"{rel_file}: link uses backslashes: {target}")
        elif not os.path.exists(os.path.join(here, clean)):
            rep.add("ERROR", name, f"{rel_file}: broken link: {target}")
    # Paths written in backticks. Only judge ones that clearly mean this set's own files.
    for code in re.findall(r"`([^`\n]+)`", prose):
        for p in PATH_IN_CODE.findall(code):
            first = p.replace("../", "").split("/")[0]
            if "/" not in p or first not in ("references", "scripts", "examples", "assets",
                                             "preview", "styles", "agents") and first not in known:
                continue
            if first == "assets" and not os.path.isdir(os.path.join(skill_dir, "assets")):
                continue                       # a path inside a mod, not in this repo
            spots = [os.path.join(b, p) for b in (here, skill_dir)]
            if not any(os.path.exists(s) for s in spots):
                hint = ""
                if first in known and os.path.exists(os.path.join(skill_dir, "..", p)):
                    hint = " (write ../" + p + ")"
                rep.add("ERROR", name, f"{rel_file}: path not found: {p}{hint}")
    for other in set(SKILL_NAME.findall(prose)):
        if other not in known and not other.endswith("-"):
            rep.add("ERROR", name, f"{rel_file}: names a skill that does not exist: {other}")


def check_openai_yaml(rep, name, path):
    try:
        text = read_text(path)[1]
    except UnicodeDecodeError:
        rep.add("ERROR", name, "agents/openai.yaml is not UTF-8")
        return
    if "\t" in text:
        rep.add("ERROR", name, "agents/openai.yaml has tabs; YAML needs spaces")
    if not re.search(r"(?m)^interface:\s*$", text):
        rep.add("ERROR", name, "agents/openai.yaml has no 'interface:' block")
    for key in ("display_name", "short_description", "default_prompt"):
        m = re.search(r"(?m)^ +" + key + r":(.*)$", text)
        if not m or not m.group(1).strip():
            rep.add("ERROR", name, f"agents/openai.yaml: interface.{key} is missing")
            continue
        value, bad = parse_scalar(m.group(1))
        if bad:
            rep.add("ERROR", name, f"agents/openai.yaml: {key} {bad}")
        if key == "default_prompt" and "$" + name not in value:
            rep.add("WARN", name, f"agents/openai.yaml: default_prompt does not mention ${name}")


def check_skill(rep, root, name, known):
    skill_dir = os.path.join(root, name)
    main = os.path.join(skill_dir, "SKILL.md")
    if not os.path.isfile(main):
        rep.add("ERROR", name, "no SKILL.md")
        return None
    try:
        raw, text = read_text(main)
    except UnicodeDecodeError:
        rep.add("ERROR", name, "SKILL.md is not UTF-8")
        return None
    if raw.startswith(b"\xef\xbb\xbf"):
        rep.add("ERROR", name, "SKILL.md starts with a BOM; save as UTF-8 without BOM")
        text = text.lstrip("\ufeff")
    fields, body, problems = frontmatter(text)
    for p in problems:
        rep.add("ERROR", name, p)

    nm, desc = fields.get("name", ""), fields.get("description", "")
    if nm != name:
        rep.add("ERROR", name, f"name '{nm}' is not the folder name")
    if not re.fullmatch(r"[a-z0-9]+(-[a-z0-9]+)*", nm) or len(nm) > MAX_NAME:
        rep.add("ERROR", name, "name must be 1-64 of a-z, 0-9 and single hyphens")
    if not desc:
        rep.add("ERROR", name, "description is empty")
    elif len(desc) > MAX_DESC:
        rep.add("ERROR", name, f"description is {len(desc)} chars (limit {MAX_DESC})")
    elif len(desc) > REPO_DESC:
        rep.add("WARN", name, f"description is {len(desc)} chars (aim for {REPO_DESC} or fewer)")
    if re.search(r"[<>]", desc):
        rep.add("WARN", name, "description has < or >, which Claude Code escapes")
    for key in fields:
        if key not in SPEC_KEYS:
            rep.add("ERROR", name, f"frontmatter key '{key}' is not in the shared format")
        elif key not in ("name", "description"):
            rep.add("WARN", name, f"frontmatter key '{key}': this set uses only name and description")

    n_lines, n_tokens = text.count("\n") + 1, len(body) // 4
    if n_lines > MAX_LINES:
        rep.add("WARN", name, f"SKILL.md has {n_lines} lines (keep under {MAX_LINES})")
    if n_tokens > MAX_TOKENS:
        rep.add("WARN", name, f"SKILL.md is about {n_tokens} tokens (keep under {MAX_TOKENS})")

    for folder, dirs, files in os.walk(skill_dir):
        dirs[:] = [d for d in dirs if d != "__pycache__"]
        for fn in files:
            path = os.path.join(folder, fn)
            rel = os.path.relpath(path, skill_dir).replace(os.sep, "/")
            if fn.endswith(".md"):
                try:
                    md = read_text(path)[1]
                except UnicodeDecodeError:
                    rep.add("ERROR", name, f"{rel} is not UTF-8")
                    continue
                check_links(rep, name, skill_dir, path, md, known)
                for pattern, what in CLAUDE_ONLY:
                    m = re.search(pattern, md)
                    if m:
                        line = md.count("\n", 0, m.start() + 1) + 1
                        rep.add("WARN", name, f"{rel}:{line}: {what}: {m.group(0).strip()}")
                if rel.startswith("references/") and rel.count("/") > 1:
                    rep.add("WARN", name, f"{rel}: references should be one level deep")
            elif fn.endswith(".py"):
                try:
                    compile(read_text(path)[1], rel, "exec")
                except (SyntaxError, UnicodeDecodeError, ValueError) as e:
                    rep.add("ERROR", name, f"{rel} does not compile: {e}")
            elif fn.endswith(".sh") and rel.startswith("scripts/"):
                if not os.path.exists(path[:-3] + ".py"):
                    rep.add("WARN", name, f"{rel} needs bash; add a Python version for Windows")

    yaml = os.path.join(skill_dir, "agents", "openai.yaml")
    if os.path.isfile(yaml):
        check_openai_yaml(rep, name, yaml)
    if name.startswith(TERMS):
        for need in ("references/prompts.md", "references/sources.md", "agents/openai.yaml"):
            if not os.path.isfile(os.path.join(skill_dir, *need.split("/"))):
                rep.add("ERROR", name, f"{need} is missing")
        for fn in sorted(os.listdir(os.path.join(skill_dir, "references"))
                         if os.path.isdir(os.path.join(skill_dir, "references")) else []):
            if fn.endswith(".md") and fn not in text:
                rep.add("WARN", name, f"references/{fn} is not mentioned in SKILL.md")
    return {"name": name, "desc": len(desc), "lines": n_lines, "tokens": n_tokens}


def check_set(rep, repo, names):
    """Every skill must be reachable from the README and from the umbrella skill."""
    places = [("README.md", os.path.join(repo, "README.md")),
              (UMBRELLA, os.path.join(repo, "skills", UMBRELLA, "SKILL.md"))]
    for label, path in places:
        if not os.path.isfile(path):
            continue
        text = read_text(path)[1]
        for n in names:
            if n != UMBRELLA and not re.search(re.escape(n) + r"(?![a-z0-9-])", text):
                rep.add("WARN", n, f"not mentioned in {label}")


def main():
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    ap = argparse.ArgumentParser(description="Check skills against the Agent Skills format.")
    ap.add_argument("repo", nargs="?",
                    default=os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
    ap.add_argument("--only", metavar="PATTERN", help="check only matching skill names")
    ap.add_argument("--strict", action="store_true", help="fail on warnings too")
    ap.add_argument("--list", action="store_true", help="print the size of every skill")
    a = ap.parse_args()

    root = os.path.join(a.repo, "skills")
    if not os.path.isdir(root):
        print(f"no skills folder in {a.repo}", file=sys.stderr)
        return 2
    known = sorted(d for d in os.listdir(root) if os.path.isdir(os.path.join(root, d)))
    chosen = [n for n in known if not a.only or fnmatch.fnmatch(n, a.only)]
    if not chosen:
        print("no skill matches", file=sys.stderr)
        return 2

    rep, rows = Report(), []
    with ThreadPoolExecutor(8) as pool:        # mostly waiting on the disk
        for row in pool.map(lambda n: check_skill(rep, root, n, set(known)), chosen):
            if row:
                rows.append(row)
    if not a.only:
        check_set(rep, a.repo, known)

    if a.list:
        print(f"{'skill':34} {'desc':>5} {'lines':>6} {'~tokens':>8}")
        for r in rows:
            print(f"{r['name']:34} {r['desc']:5} {r['lines']:6} {r['tokens']:8}")
        print()
    for level, skill, text in sorted(rep.items):
        print(f"{level:5} {skill}: {text}")

    total = sum(len(r["name"]) + r["desc"] for r in rows)
    # Codex also lists where each skill lives, roughly this much per skill.
    codex = total + sum(len("~/.agents/skills//SKILL.md") + len(r["name"]) for r in rows)
    print(f"\n{len(rows)} skills: {rep.count('ERROR')} errors, {rep.count('WARN')} warnings")
    for label, size in (("names + descriptions", total), ("with Codex locations, estimate", codex)):
        note = "fits" if size <= BUDGET else "over"
        print(f"  {label}: {size} chars ({note} {BUDGET}, the smallest skill list budget)")
    return 1 if rep.count("ERROR") or (a.strict and rep.count("WARN")) else 0


if __name__ == "__main__":
    sys.exit(main())
