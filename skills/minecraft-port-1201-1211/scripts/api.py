#!/usr/bin/env python3
"""api.py - shows what a class of the new game has, out of the jars on this disk. Better than remembering.

    python api.py PORT ItemStack                 all public and protected methods and fields
    python api.py PORT ItemStack hurt            only those with "hurt" in them
    python api.py PORT LivingEntity --source hurt   the readable source around it, 12 lines each
    python api.py PORT --find Attachment         the names of the classes that hold this word

PORT is the ported mod's folder. It has to have been built once, or:  gradlew createMinecraftArtifacts
Needs a JDK for the first two (javap, from JAVA_HOME or the PATH). Plain Python 3.8+, no packages.
"""
import argparse
import glob
import os
import re
import shutil
import subprocess
import sys
import zipfile


def jars(port):
    made = glob.glob(os.path.join(port, "build", "moddev", "artifacts", "*.jar"))
    source = [j for j in made if re.search(r"-(sources|merged)\.jar$", j)]
    code = [j for j in made if j not in source and "resources" not in j and "client-extra" not in j] or [j for j in source if j.endswith("-merged.jar")]
    if not code:
        sys.exit("no game jar in %s/build/moddev/artifacts. Run in the port: gradlew createMinecraftArtifacts" % port)
    home = os.environ.get("GRADLE_USER_HOME") or os.path.join(os.path.expanduser("~"), ".gradle")
    cache = os.path.join(home, "caches", "modules-2", "files-2.1")
    for group in ("net.neoforged", "net.neoforged.fancymodloader", "com.mojang", "org.joml"):
        code += [j for j in glob.glob(os.path.join(cache, group, "*", "*", "*", "*.jar")) if not re.search(r"-(sources|javadoc|userdev|installer)\.jar$", j)]
    return code, source


def names(jar, ending):
    try:
        with zipfile.ZipFile(jar) as z:
            return [n for n in z.namelist() if n.endswith(ending)]
    except (OSError, zipfile.BadZipFile):
        return []


def javap():
    home = os.environ.get("JAVA_HOME")
    if home:
        for name in ("javap", "javap.exe"):
            if os.path.exists(os.path.join(home, "bin", name)):
                return os.path.join(home, "bin", name)
    return shutil.which("javap")


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("port")
    parser.add_argument("name", nargs="?", help="simple name, Outer.Inner or the full name")
    parser.add_argument("word", nargs="?")
    parser.add_argument("--find")
    parser.add_argument("--source", action="store_true")
    args = parser.parse_args()
    code, source = jars(args.port)
    if args.find:
        found = sorted({n[:-6].replace("/", ".") for j in code for n in names(j, ".class") if args.find.lower() in n.split("/")[-1].lower() and not re.search(r"\$\d", n)})
        print("\n".join(found[:80]) or "nothing with that name")
        return
    if not args.name:
        parser.error("which class?")
    parts = args.name.replace("$", ".").split(".")
    first = next((i for i, p in enumerate(parts) if p[:1].isupper()), len(parts) - 1)
    folder, inner = "/".join(parts[:first]), "$".join(parts[first:])
    hits = []
    for jar in code:
        for n in names(jar, ".class"):
            if n[:-6].split("/")[-1] == inner and (not folder or n.startswith(folder + "/")):
                hits.append((jar, n[:-6]))
    known = {}
    for jar, n in hits:
        known.setdefault(n, jar)
    if not known:
        sys.exit("no class %s in this version. Try --find with a part of the name" % args.name)
    pattern = re.compile(re.escape(args.word), re.I) if args.word else None
    for n, jar in sorted(known.items()):
        print("== " + n.replace("/", "."))
        if args.source:
            path = n.split("$")[0] + ".java"
            text = None
            for s in source:
                with zipfile.ZipFile(s) as z:
                    if path in z.namelist():
                        text = z.read(path).decode("utf-8", "replace").splitlines()
                        break
            if text is None:
                print("   no readable source for it on this disk (a build with the variable CI set leaves it out)")
                continue
            last = -1
            for i, line in enumerate(text):
                if i > last and (not pattern or pattern.search(line)):
                    last = min(len(text), i + 12) - 1
                    print("\n".join("%5d  %s" % (k + 1, text[k]) for k in range(max(0, i - 2), last + 1)) + "\n")
                    if not pattern and i > 200:
                        break
            continue
        tool = javap()
        if not tool:
            sys.exit("no javap: set JAVA_HOME to a JDK 21, or use --source")
        out = subprocess.run([tool, "-protected", "-cp", jar, n.replace("/", ".")], stdout=subprocess.PIPE, stderr=subprocess.DEVNULL).stdout.decode("utf-8", "replace")
        for line in out.splitlines()[1:]:
            short = re.sub(r"\b(?:[a-z_][a-z0-9_]*\.)+(?=[A-Z])", "", line)
            if not pattern or pattern.search(short) or not line.startswith("  "):
                print(short)


if __name__ == "__main__":
    main()
