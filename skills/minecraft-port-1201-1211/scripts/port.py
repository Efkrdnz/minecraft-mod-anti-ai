#!/usr/bin/env python3
"""port.py - take a Forge 1.20.1 mod to NeoForge 1.21.1.

    python port.py OLD_MOD NEW_FOLDER

OLD_MOD is only read. NEW_FOLDER must not exist yet (or be empty); it gets the whole project: new Gradle files, new names of
files and folders, changed Java and JSON. What is certain is changed. What needs a decision is left as it was and written down in
NEW_FOLDER/PORT-NOTES.md, with file, line and the part of the guide that says how. After that the compiler finds the rest.

Plain Python 3.8+, no packages. Nothing is downloaded.
"""
import argparse
import difflib
import json
import os
import re
import shutil
import stat
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
sys.dont_write_bytecode = True
from port_data import DataPort, path_of          # noqa: E402
import port_extras                               # noqa: E402
from port_java import JavaPort, Mod              # noqa: E402
from port_source import Source                   # noqa: E402

NEO_VERSION = "21.1.269"
MDG_VERSION = "2.0.152"
GRADLE_VERSION = "9.2.1"
SKIP = {"build", ".gradle", "run", "runs", ".git", ".idea", "out", "bin", "eclipse", ".vscode", "logs", "run-data", ".mcreator"}
TEXT = (".json", ".mcmeta", ".mcfunction", ".toml", ".cfg", ".java", ".properties", ".vsh", ".fsh", ".glsl", ".txt", ".md", ".gradle")


def read(path):
    with open(path, encoding="utf-8", errors="surrogateescape", newline="") as f:
        return f.read().replace("\r\n", "\n")


def write(path, text):
    os.makedirs(os.path.dirname(path) or ".", exist_ok=True)
    with open(path, "w", encoding="utf-8", errors="surrogateescape", newline="\n") as f:
        f.write(text)


class Report:
    def __init__(self):
        self.did, self.items, self.hand = {}, [], []

    def done(self, what, path, count=1):
        self.did.setdefault(what, {}).setdefault(path, 0)
        self.did[what][path] += count

    def look(self, guide, path, text, line=""):
        entry = [guide, path, text, line]
        if entry not in self.items:
            self.items.append(entry)


def properties(path):
    out = {}
    if os.path.isfile(path):
        for line in read(path).split("\n"):
            m = re.match(r"\s*([\w.]+)\s*[=:]\s*(.*?)\s*$", line)
            if m and not line.lstrip().startswith(("#", "!")):
                out[m.group(1)] = m.group(2)
    return out


BUILD = """plugins {
    id 'java-library'
    id 'net.neoforged.moddev' version '%(mdg)s'
}

version = mod_version
group = mod_group_id

base {
    archivesName = %(archive)s
}

// Minecraft 1.21.1 runs on Java 21
java.toolchain.languageVersion = JavaLanguageVersion.of(21)

%(generated)sneoForge {
    version = project.neo_version
%(at)s
    runs {
        client {
            client()
        }

        server {
            server()
            programArgument '--nogui'
        }

        data {
            data()
            programArguments.addAll '--mod', project.mod_id, '--all', '--output', file('src/generated/resources/').getAbsolutePath(), '--existing', file('src/main/resources/').getAbsolutePath()
        }

        configureEach {
            systemProperty 'neoforge.enabledGameTestNamespaces', project.mod_id
        }
    }

    mods {
        "${mod_id}" {
            sourceSet(sourceSets.main)
        }
    }
}
%(depend)s
// Fills the ${...} in %(filled)s with the values from gradle.properties
def tomlValues = [%(values)s]
processResources {
    inputs.properties tomlValues
    filesMatching([%(files)s]) {
        expand tomlValues
    }
}

tasks.withType(JavaCompile).configureEach {
    options.encoding = 'UTF-8'
}
"""

SETTINGS = """pluginManagement {
    repositories {
        gradlePluginPortal()
    }
}

plugins {
    // Downloads the right JDK when it is not there
    id 'org.gradle.toolchains.foojay-resolver-convention' version '1.0.0'
}

rootProject.name = '%s'
"""


def gradle_files(old, new, mod, report):
    """New Gradle files. The old build script stays next to them as text, because only a person knows what is special in it."""
    build = read(os.path.join(old, "build.gradle")) if os.path.isfile(os.path.join(old, "build.gradle")) else ""
    mcreator = "apply from: 'mcreator.gradle'" in build or os.path.isfile(os.path.join(old, "mcreator.gradle"))
    code = Source(build).code
    props = properties(os.path.join(old, "gradle.properties"))

    def value(name, *keys):
        for k in keys:
            if props.get(k):
                return props[k]
        m = re.search(r"(?m)^\s*%s\s*=?\s*(['\"])(.+?)\1" % name, build)
        if m and "$" not in m.group(2):
            return m.group(2)
        return None
    version = value("version", "mod_version") or "1.0.0"
    m = re.match(r"\s*1\.20\.1-(.+)", version)
    version = m.group(1) if m else version
    main = mod.main[0] if mod.main else ""
    group = value("group", "mod_group_id", "maven_group") or ".".join(main.split(".")[:-1]) or "com.example"
    archive = value("(?:archivesBaseName|base\\.archivesName|archivesName)", "archives_base_name")
    jar_name = "'%s'" % re.sub(r"(?i)forge(?=[-_]|$)", "neoforge", archive.replace("1.20.1", "1.21.1")) if archive else "mod_id + '-neoforge-1.21.1'"
    keep = dict(props)
    for k in ("minecraft_version", "minecraft_version_range", "forge_version", "forge_version_range", "loader_version_range", "mapping_channel", "mapping_version", "mapping_mc_version", "net.minecraftforge.gradle",
              "org.gradle.jvmargs", "org.gradle.daemon", "org.gradle.parallel", "org.gradle.caching", "mod_version", "mod_group_id", "mod_id", "systemProp.net.minecraftforge.gradle.repo.attach"):
        keep.pop(k, None)
    lines = ["org.gradle.jvmargs=" + (props.get("org.gradle.jvmargs") or "-Xmx2G"), "org.gradle.daemon=true", "org.gradle.parallel=true", "org.gradle.caching=true", "",
             "# newest NeoForge for 1.21.1: https://projects.neoforged.net/neoforged/neoforge",
             "minecraft_version=1.21.1", "minecraft_version_range=[1.21.1]", "neo_version=" + NEO_VERSION, "neo_version_range=[21.1,)", "loader_version_range=[1,)", "",
             "mod_id=" + (mod.mod_id or "CHANGE_ME"), "mod_version=" + version, "mod_group_id=" + group]
    lines += ["%s=%s" % kv for kv in keep.items()]
    write(os.path.join(new, "gradle.properties"), "\n".join(lines) + "\n")

    # dependencies: every other mod needs its version for NeoForge 1.21.1, nobody can guess that
    blocks = []
    for word in ("repositories", "dependencies"):
        for m in re.finditer(r"(?m)^%s\s*\{" % word, code):
            end = Source(build).closing(m.end() - 1)
            inner = [x.strip() for x in build[m.end():end].split("\n")]
            inner = [x for x in inner if x and not x.startswith(("//", "*", "/*")) and not re.match(r"minecraft\s*[('\"]", x) and "net.minecraftforge:forge" not in x and "org.spongepowered:mixin" not in x]
            if inner:
                blocks.append((word, inner))
    depend = ""
    if blocks:
        depend = "\n"
        for word, inner in blocks:
            depend += "// The old build had these %s. Look for the NeoForge 1.21.1 version of each, then write it without fg.deobf(...)\n//%s {\n" % (word, word)
            depend += "".join("//    %s\n" % x for x in inner) + "//}\n"
        report.look("setup#dependencies", "build.gradle", "dependencies of the old build are only there as comments: each mod needs its version for NeoForge 1.21.1", "; ".join(x for w, i in blocks for x in i if w == "dependencies"))
    at = "\n    // META-INF/accesstransformer.cfg is found by itself\n" if os.path.isfile(os.path.join(new, "src/main/resources/META-INF/accesstransformer.cfg")) else ""
    generated = "// Files that the data generator wrote\nsourceSets.main.resources.srcDir 'src/generated/resources'\n\n" if os.path.isdir(os.path.join(old, "src/generated/resources")) or "src/generated/resources" in build else ""
    toml = os.path.join(new, "src/main/resources/META-INF/neoforge.mods.toml")
    names = set(re.findall(r"\$\{(\w+)\}", read(toml))) if os.path.isfile(toml) else set()
    filled = ["META-INF/neoforge.mods.toml"]
    for name in sorted(set(re.findall(r"['\"]([\w./-]+\.(?:mcmeta|json|properties|txt|cfg))['\"]", build))):        # what the old script filled too
        path = os.path.join(new, "src/main/resources", name)
        if os.path.isfile(path) and re.search(r"\$\{\w+\}", read(path)):
            filled.append(name)
            names |= set(re.findall(r"\$\{(\w+)\}", read(path)))
    names = sorted(names)
    have = properties(os.path.join(new, "gradle.properties"))
    for n in names:
        if n not in have:
            report.look("setup#toml", "META-INF/neoforge.mods.toml", "${%s} has no value in gradle.properties" % n)
    values = ", ".join("%s: %s" % (n, n) for n in names) or ":"
    write(os.path.join(new, "build.gradle"), BUILD % dict(mdg=MDG_VERSION, archive=jar_name, generated=generated, at=at, depend=depend, values=values, files=", ".join("'%s'" % f for f in filled), filled=" and ".join(f.split("/")[-1] for f in filled)) + ("\napply from: 'mcreator.gradle'\n" if mcreator else ""))
    settings = os.path.join(old, "settings.gradle")
    title = re.search(r"rootProject\.name\s*=\s*['\"]([^'\"$]+)['\"]", read(settings)) if os.path.isfile(settings) else None
    title = re.sub(r"(?i)forge(?=[-_]|$)", "neoforge", title.group(1)).replace("1.20.1", "1.21.1") if title else re.sub(r"[^\w.-]+", "-", os.path.basename(os.path.abspath(new)))
    write(os.path.join(new, "settings.gradle"), SETTINGS % title)
    if build:
        write(os.path.join(new, "old-build.gradle.txt"), build)
    wrapper = os.path.join(new, "gradle/wrapper/gradle-wrapper.properties")
    if os.path.isfile(wrapper):
        text = read(wrapper)
        write(wrapper, re.sub(r"(distributionUrl=.*?/gradle-)[\d.]+(-\w+\.zip)", r"\g<1>%s\2" % GRADLE_VERSION, re.sub(r"(?m)^distributionSha256Sum=.*\n", "", text)))
    else:
        report.look("setup#wrapper", "gradle/wrapper", "there is no Gradle wrapper in the old mod: copy gradlew, gradlew.bat and gradle/ from the NeoForge MDK")
    report.done("Gradle files for ModDevGradle and NeoForge " + NEO_VERSION, "build.gradle")
    special = [w for w in ("shadow", "jarJar", "publishing", "maven-publish", "curseforge", "modrinth", "sourceSets.main.java", "sourceSets.main.resources", "annotationProcessor", "afterEvaluate") if w in re.sub(r"(?m)^.*annotationProcessor.*spongepowered.*$", "", build)]
    if re.search(r"\battributes\s*[(\[]", code):
        special.append("attributes in the jar's manifest (MixinConfigs is not needed any more)")
    runs = re.search(r"(?m)^\s*runs\s*\{", code)
    if runs:
        inside = Source(build).code[runs.end():Source(build).closing(runs.end() - 1)]
        depth = 0
        for m in re.finditer(r"(\w+)\s*\{|[{}]", inside):
            if depth == 0 and m.group(1) and m.group(1) not in ("client", "server", "data", "gameTestServer", "configureEach", "all"):
                special.append("the run " + m.group(1))
            depth += -1 if m.group(0) == "}" else 1
    if special:
        report.look("setup#special", "old-build.gradle.txt", "the old build script also had: " + ", ".join(special) + ". Look what of it the mod still needs")
    return mcreator


def toml_file(text, report, path):
    n = 0
    out, block = [], []

    def flush():
        nonlocal n
        if not block:
            return
        body = "\n".join(block)
        if re.match(r"\s*\[\[\s*dependencies", body):
            who = re.search(r"modId\s*=\s*([\"'])(.*?)\1", body)
            who = who.group(2) if who else ""
            body, k = re.subn(r"(?m)^(\s*)mandatory\s*=\s*(true|false)", lambda m: '%stype="%s"' % (m.group(1), "required" if m.group(2) == "true" else "optional"), body)
            n += k
            if who == "forge":
                body = re.sub(r"(modId\s*=\s*)([\"'])forge\2", r'\1"neoforge"', body)
                body = re.sub(r"(versionRange\s*=\s*)([\"']).*?\2", r'\1"${neo_version_range}"', body)
                n += 1
            elif who == "minecraft":
                body = re.sub(r"(versionRange\s*=\s*)([\"']).*?\2", r'\1"${minecraft_version_range}"', body)
            elif who:
                report.look("setup#dependencies", path, "needs the mod %s: check its version range for 1.21.1" % who)
        else:
            body = re.sub(r"(?m)^(loaderVersion\s*=\s*)([\"']).*?\2", r'\1"${loader_version_range}"', body)
            body = body.replace("${file.jarVersion}", "${mod_version}")
            if re.search(r"(?m)^\s*displayTest\s*=", body):
                body = re.sub(r"(?m)^\s*displayTest\s*=.*\n?", "", body)
                report.look("networking#optional", path, "displayTest does not exist any more. A mod that only one side has works when its packets are registered as .optional()")
        out.append(body)
        block.clear()
    for line in text.split("\n"):
        if re.match(r"\s*\[\[?", line):
            flush()
        block.append(line)
    flush()
    report.done("neoforge.mods.toml", path, n)
    return "\n".join(out)


def transformer(text, report, path):
    """SRG names (f_1234_, m_1234_) are gone: NeoForge uses the names of Mojang. The comment behind a line usually says it."""
    out, n = [], 0
    for line in text.split("\n"):
        m = re.match(r"(\s*[\w+-]+\s+[\w.$]+\s+)([fm]_\d+_)(\(\S*)?(\s*#\s*(\w+).*)?$", line)
        if m:
            if m.group(5):
                line = m.group(1) + m.group(5) + (m.group(3) or "") + (m.group(4) or "")
                n += 1
            else:
                report.look("setup#access-transformers", path, "this name is from the old mapping; write the Mojang name", line.strip())
                line = "# TODO " + line
        elif re.match(r"\s*[\w+-]+\s+net\.minecraft\S+\s+[a-z]\w*", line) is None and "forge" in line and not line.lstrip().startswith("#"):
            report.look("setup#access-transformers", path, "a class of the old loader", line.strip())
        out.append(line)
    report.done("access transformer with the names of Mojang", path, n)
    return "\n".join(out)


def mixin_config(text, report, path):
    data = json.loads(text)
    data.pop("refmap", None)
    data["compatibilityLevel"] = "JAVA_21"
    report.done("mixin configuration", path)
    report.look("setup#mixins", path, "check each mixin by hand: a target that moved is only found when the game starts")
    return json.dumps(data, indent=2) + "\n"


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("old")
    parser.add_argument("new")
    args = parser.parse_args()
    old, new = os.path.abspath(args.old), os.path.abspath(args.new)
    java_root = os.path.join(old, "src", "main", "java")
    if not os.path.isdir(java_root):
        sys.exit("no src/main/java in " + old)
    if new == old or new.startswith(old + os.sep):
        sys.exit("the new folder must not be inside the old mod")
    if os.path.isdir(new) and os.listdir(new):
        sys.exit("%s is not empty. Take a new folder, the port never writes over anything" % new)
    with open(os.path.join(HERE, "port_rules.json"), encoding="utf-8") as f:
        rules = json.load(f)
    report = Report()

    sources, others = [], []
    for folder, dirs, files in os.walk(old):
        dirs[:] = sorted(d for d in dirs if not (d in SKIP and os.path.abspath(folder) == old))
        for name in sorted(files):
            full = os.path.join(folder, name)
            rel = os.path.relpath(full, old).replace(os.sep, "/")
            if name.endswith(".java"):
                sources.append(Source(read(full), rel))
            else:
                others.append((full, rel))
    text = "\n".join(s.text for s in sources)
    if "net.neoforged" in text and "net.minecraftforge" not in text:
        sys.exit("this mod is already for NeoForge")
    if "net.fabricmc" in text and "net.minecraftforge" not in text:
        sys.exit("this is a Fabric mod. This tool only knows Forge 1.20.1")
    version = properties(os.path.join(old, "gradle.properties")).get("minecraft_version", "")
    build = read(os.path.join(old, "build.gradle")) if os.path.isfile(os.path.join(old, "build.gradle")) else ""
    found = version or (re.search(r"net\.minecraftforge:forge:([\d.]+)-", build) or [None, ""])[1]
    if found and found != "1.20.1":
        print("WARNING: this mod is for Minecraft %s. The rules are for 1.20.1; expect more errors" % found)

    mod = Mod(sources, rules)
    if not mod.main:
        print("WARNING: no class with @Mod found")
    main_sources = [s for s in sources if s.path.startswith("src/main/")]
    tags = port_extras.equipment(mod, main_sources, report)
    maps = port_extras.data_maps(mod, main_sources, report)
    for s in sources:
        before = s.text
        JavaPort(s, mod, rules, report).run()
        write(os.path.join(new, s.path), s.text)
        s.changed = s.text != before

    data = DataPort(rules, report, mod.mod_id or "mod")
    mixins, conflicts = [], []
    for full, rel in others:
        base = os.path.basename(rel)
        m = re.match(r"(src/(?:main|generated)/resources/|src/main/templates/)(.+)", rel)
        if rel in ("build.gradle", "settings.gradle", "gradle.properties"):
            continue
        if not m:
            target = os.path.join(new, rel)
            os.makedirs(os.path.dirname(target), exist_ok=True)
            shutil.copyfile(full, target)
            if base == "gradlew":
                os.chmod(target, os.stat(target).st_mode | stat.S_IXUSR | stat.S_IXGRP | stat.S_IXOTH)
            continue
        root, inside = m.groups()
        results = None
        if inside == "META-INF/mods.toml":
            results = [(path_of(inside), toml_file(read(full), report, "META-INF/neoforge.mods.toml"))]
        elif base == "accesstransformer.cfg":
            results = [(inside, transformer(read(full), report, inside))]
        elif "/" not in inside and base.endswith(".json") and '"package"' in read(full) and ('"mixins"' in read(full) or '"client"' in read(full)):
            mixins.append(inside)
            results = [(inside, mixin_config(read(full), report, inside))]
        elif base.endswith((".json", ".mcmeta", ".mcfunction")):
            results = data.run(inside, read(full))
        if results is None:
            target = os.path.join(new, root + path_of(inside))
            os.makedirs(os.path.dirname(target), exist_ok=True)
            shutil.copyfile(full, target)
            continue
        for path, content in results:
            target = os.path.join(new, root + path)
            if os.path.isfile(target):
                content = merge(read(target), content)
                if content is None:
                    conflicts.append((path, inside))
                    continue
            write(target, content)
    for path, inside in conflicts:
        report.look("resources#tags", inside, "two old files end up at %s: put them together by hand" % path)
    port_extras.write_all(os.path.join(new, "src/main/resources"), tags, maps, read, write, os.path.isfile)
    toml = os.path.join(new, "src/main/resources/META-INF/neoforge.mods.toml")
    if mixins and os.path.isfile(toml):
        text = read(toml).rstrip("\n") + "\n"
        for name in mixins:
            if name not in text:
                text += '\n[[mixins]]\nconfig="%s"\n' % name
        write(toml, text)
    mcreator = gradle_files(old, new, mod, report)
    if mcreator:
        report.look("mcreator", ".", "this is an MCreator workspace: read the guide first, MCreator can do most of this by itself")
    notes(new, report, sources, mod)


def merge(one, two):
    """Two tag files that got the same name."""
    try:
        a, b = json.loads(one), json.loads(two)
        if a == b:
            return one
        if set(a) | set(b) <= {"replace", "values", "remove"}:
            a["values"] = a.get("values", []) + [v for v in b.get("values", []) if v not in a.get("values", [])]
            return json.dumps(a, indent=2) + "\n"
    except ValueError:
        pass
    return None


# what compiles and starts, and may still feel different: a person has to look
EYES = [
    (r"\bLivingIncomingDamageEvent\b|\bLivingDamageEvent\b", "Damage: hit with and without armour, with a shield, twice in a row. The damage events come at other moments now."),
    (r"\bLayeredDraw\b|\bRegisterGuiLayersEvent\b", "HUD: with full and empty hunger, in creative, with F1, at several GUI scales, while the pause menu is open."),
    (r"\bAbstractContainerScreen\b|\bextends\s+Screen\b", "Screens: the background is blurred now and drawn by super.render. Look that nothing lies under it, and shift-click every slot."),
    (r"\bRenderLevelStageEvent\b", "What you draw into the world: look up and down and turn. The camera's rotation is not in the PoseStack any more."),
    (r"\bModelLayerLocation\b|\bEntityRenderer\b", "Entities: colour when hurt, transparency, name tag, shadow."),
    (r"\bBlockEntityRenderer\b", "Blocks with their own renderer: from far away and at the edge of the screen (getRenderBoundingBox)."),
    (r"\bCUSTOM_DATA\b", "Items with own data: stack them, split them, drop them, put them into a chest, restart the game. Old worlds: Minecraft moves the old NBT into custom_data."),
    (r"\bSavedData\b|\bloadAdditional\b", "Saving: fill a block, leave the world, come back. Items inside must still be there."),
    (r"\bAttributeModifier\b", "Tooltips of tools and armour: the same numbers as in the old version."),
    (r"\bCustomPacketPayload\b", "Packets: once with two players on a real server, not only in single player."),
    (r"\bShaderInstance\b|\bRegisterShadersEvent\b", "Own shaders: each one in the game, also with a shader pack if you support that."),
    (r"\bparticle", "Particles: each one once."),
]


def notes(new, report, sources, mod):
    lines_of = {}

    def line_number(path, line):
        if not line:
            return ""
        full = os.path.join(new, path)
        if path not in lines_of:
            lines_of[path] = read(full).split("\n") if os.path.isfile(full) else []
        hits = [i + 1 for i, x in enumerate(lines_of[path]) if x.strip() == line]
        if not hits:
            near = difflib.get_close_matches(line, [x.strip() for x in lines_of[path]], 1, 0.6)
            hits = [i + 1 for i, x in enumerate(lines_of[path]) if near and x.strip() == near[0]]
        return ":%d" % hits[0] if hits else ""
    out = ["# Port notes: %s, Forge 1.20.1 to NeoForge 1.21.1" % (mod.mod_id or "mod"), "",
           "Written by port.py. The old folder was not changed. The list has three parts: what still needs work, what was done, what a person should look at in the game.",
           "Tick a box when it is done, and write below it when something was decided.", "", "## 1. Needs work", ""]
    groups = {}
    for guide, path, text, line in report.items:
        groups.setdefault(guide.split("#")[0], []).append((guide, path, text, line))
    if not groups:
        out.append("Nothing. Build it.")
    for topic in sorted(groups):
        out += ["### %s (references/%s.md)" % (topic, topic), ""]
        same = {}
        for entry in groups[topic]:
            same.setdefault((entry[0], entry[2]), []).append(entry)
        shown = set()
        for guide, path, text, line in groups[topic]:
            many = same[(guide, text)]
            if len(many) > 4 and not any(e[3] for e in many):
                if (guide, text) not in shown:
                    shown.add((guide, text))
                    out.append("- [ ] %d files: %s (see \"%s\")" % (len(many), text, guide.split("#")[-1].replace("-", " ")))
                    out.append("      " + ", ".join("`%s`" % os.path.basename(e[1]) for e in many))
                continue
            short = path.replace("src/main/java/", "").replace("src/main/resources/", "")
            where = "`%s%s`" % (short, line_number(path, line))
            anchor = " (see \"%s\")" % guide.split("#")[1].replace("-", " ") if "#" in guide else ""
            out.append("- [ ] %s: %s%s" % (where, text, anchor))
            if line and not line_number(path, line):
                out.append("      `%s`" % line.replace("`", "'")[:160])
        out.append("")
    out += ["## 2. Done by the script", ""]
    for what in sorted(report.did):
        files = report.did[what]
        out.append("- %s: %d in %d file%s" % (what, sum(files.values()), len(files), "" if len(files) == 1 else "s"))
    whole = "\n".join(s.code for s in sources)
    out += ["", "## 3. A person should look at this in the game", "", "These parts compile and start, and can still look or feel different.", ""]
    out += ["- [ ] " + text for pattern, text in EYES if re.search(pattern, whole)]
    out.append("")
    write(os.path.join(new, "PORT-NOTES.md"), "\n".join(out))
    changed = sum(1 for s in sources if s.changed)
    print("%d Java files, %d changed" % (len(sources), changed))
    print("%d places need work: PORT-NOTES.md" % len(report.items))


if __name__ == "__main__":
    main()
