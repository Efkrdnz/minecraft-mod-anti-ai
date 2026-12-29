#!/usr/bin/env python3
"""shader_check.py - compile Minecraft shader programs and check their JSON.

    python shader_check.py path/to/assets            every program under a folder
    python shader_check.py my_effect.json            one program
    python shader_check.py my_effect.fsh             a fragment shader without a JSON file
    python shader_check.py DIR --mc 1.20.1           use the 1.20.1 include signatures (default: both)
    python shader_check.py DIR --no-gl               only the text checks, no graphics needed

What it proves: the GLSL compiles and links on this machine's driver with stand-ins for the
vanilla include files. It does not prove that the mod registers the shader or that a shader
pack keeps it. Exit code: 0 clean, 1 errors, 2 wrong usage.
"""
import argparse
import os
import re
import sys

import mcglsl as mc

TYPES = {"float": ("float", "vec2", "vec3", "vec4"), "int": ("int", "ivec2", "ivec3", "ivec4"),
         "matrix4x4": ("mat4",), "matrix3x3": ("mat3",), "matrix2x2": ("mat2",)}
OLD_GLSL = [(r"\bgl_FragColor\b", "gl_FragColor is gone in GLSL 150, declare 'out vec4 fragColor'"),
            (r"\btexture2D\s*\(", "use texture(), not texture2D()"),
            (r"\b(?:varying|attribute)\s", "use in/out, not varying/attribute"),
            (r"\blayout\s*\(\s*(?:location|binding)", "layout(location/binding) needs a newer GLSL than 150"),
            (r"\b(?:floatBitsToU?int|u?intBitsToFloat)\s*\(", "needs GLSL 330, #version 150 has no bit casts")]


def check_text(p, err, warn):
    for label, raw in (("fsh", p.fsrc_raw), ("vsh", None if p.vert_is_stand_in else p.vsrc_raw)):
        if raw is None:
            continue
        code = mc.strip_comments(raw)
        first = next((l.strip() for l in code.splitlines() if l.strip()), "")
        if not first.startswith("#version"):
            err("%s: first line must be #version 150" % label)
        elif first.split()[1:2] != ["150"]:
            warn("%s: '%s'. Vanilla uses #version 150; other versions fail on some drivers" % (label, first))
        for pat, text in OLD_GLSL:
            if re.search(pat, code):
                err("%s: %s" % (label, text))
        if re.search(r"[^\x00-\x7f]", code):
            err("%s: non-ASCII characters in the code break some drivers" % label)


def check_json(p, err, warn):
    if p.json is None:
        warn("no program JSON beside it: uniforms, samplers and attributes not checked")
        return
    glsl = dict(mc.declared(p.vsrc, "uniform"))
    glsl.update(mc.declared(p.fsrc, "uniform"))
    if p.vert_is_stand_in:
        glsl = mc.declared(p.fsrc, "uniform")
    names = p.json_uniforms()
    for name, typ in glsl.items():
        if typ.startswith("sampler"):
            if name not in p.json_samplers():
                err("sampler %s is used in GLSL but missing from \"samplers\"" % name)
        elif name not in names:
            err("uniform %s is used in GLSL but missing from \"uniforms\": it stays 0 in game" % name)
    for name, u in names.items():
        typ, count, values = u.get("type"), u.get("count"), u.get("values")
        if typ not in TYPES:
            err("uniform %s: type '%s' is not float, int or matrixNxN" % (name, typ))
            continue
        if not isinstance(values, list) or len(values) not in (1, count):
            err("uniform %s: count is %s but there are %s values" % (name, count, len(values or [])))
        g = glsl.get(name)
        if g is None:
            if not p.vert_is_stand_in:
                warn("uniform %s is in the JSON but not in the GLSL" % name)
        elif g not in TYPES[typ]:
            err("uniform %s: JSON type %s, GLSL type %s" % (name, typ, g))
        elif mc.GLSL_COMPONENTS.get(g) != count:
            err("uniform %s: count %s, but GLSL %s has %s parts" % (name, count, g, mc.GLSL_COMPONENTS.get(g)))
        known = mc.GAME_UNIFORMS.get(name)
        if known and not p.post and (typ, count) != known:
            warn("uniform %s: the game sets it as %s x%d" % ((name,) + known))
    if not p.vert_is_stand_in:
        listed = p.json.get("attributes", [])
        ins = mc.declared(p.vsrc, "in")
        for a in ins:
            if a not in listed:
                warn("vertex input %s is missing from \"attributes\"" % a)
            if a not in mc.ATTRIBUTES:
                err("vertex input %s is not a vanilla vertex element name" % a)
        for a in listed:
            if a not in ins:
                warn("attribute %s is listed but the vertex shader does not read it" % a)
    try:
        if "blend" in p.json:
            mc.blend_factors(p.json["blend"])
    except mc.ShaderError as e:
        err(str(e))


def check_habits(p, err, warn):
    """Two mistakes that look fine in every preview and were seen in the game."""
    if re.search(r"smoothstep\s*\(\s*\w*[fF]og_?[sS]tart", p.fsrc) and not re.search(r"<=\s*\w*[fF]og_?[sS]tart", p.fsrc):
        err("fog: smoothstep(fogStart, ...) without 'if (dist <= fogStart)' first. The game switches fog off for the hand and "
            "the GUI with FogStart = 3.4e38, and there the result is undefined")
    blend = (p.json or {}).get("blend")
    if isinstance(blend, dict) and "core" in os.path.normpath(p.path).split(os.sep) \
            and (blend.get("srcrgb"), blend.get("dstrgb")) == ("one", "zero"):
        warn("blend one/zero in a core program: 1.20.1 lets it spill into what is drawn next (a black vignette). "
             "Use srcalpha / 1-srcalpha and write alpha 1")


def check_no_fog(p, err):
    """Draw it as in the hand or the GUI (FogStart = largest float) and with fog far away: both must look the same."""
    if "FogStart" not in mc.declared(p.fsrc, "uniform"):
        return
    try:
        e = mc.Effect(p)
        t = e.s.get("still_tick", e.ticks // 2)
        pictures = []
        for start, end in ((3.4028235e38, 64.0), (1.0e5, 2.0e5)):
            e.s = dict(e.s, uniforms=dict(e.s.get("uniforms", {}), FogStart=start, FogEnd=end, FogColor=[0.7, 0.8, 1.0, 1.0]))
            pictures.append(e.flat(t, 2).astype("i4"))
    except mc.ShaderError:
        return                                  # no preview settings or pictures: nothing to compare
    if abs(pictures[0] - pictures[1]).max() > 2:
        err("fog: with FogStart = 3.4e38 (hand, GUI) it is drawn in the fog colour. Return 0 when dist <= fogStart")


def check_link(p, err):
    outs, ins = mc.declared(p.vsrc, "out"), mc.declared(p.fsrc, "in")
    for name, typ in ins.items():
        if name not in outs:
            err("fragment input '%s' is not written by the vertex shader" % name)
        elif outs[name] != typ:
            err("'%s' is %s in the vertex shader and %s in the fragment shader" % (name, outs[name], typ))


def check_chain(path, err, warn):
    j = mc.json_or_empty(path)
    targets = {t if isinstance(t, str) else t.get("name") for t in j.get("targets", [])} | {"minecraft:main"}
    for i, q in enumerate(j.get("passes", [])):
        for key in ("intarget", "outtarget"):
            if q.get(key) not in targets:
                err("pass %d: %s '%s' is not in \"targets\"" % (i, key, q.get(key)))
        if q.get("intarget") == q.get("outtarget"):
            err("pass %d reads and writes the same target" % i)
        name = str(q.get("name", ""))
        if not mc.find_file(name, ".json", path, ("program",)):
            if name.split(":")[-1] in ("blit", "blur", "sobel", "color_convolve", "bits", "invert", "phosphor"):
                continue
            err("pass %d: program '%s' not found" % (i, name))
    if j.get("passes") and j["passes"][-1].get("outtarget") != "minecraft:main":
        warn("the last pass does not write minecraft:main, so nothing reaches the screen")


def main():
    ap = argparse.ArgumentParser(description="Compile and check Minecraft shader programs.")
    ap.add_argument("paths", nargs="+")
    ap.add_argument("--mc", choices=mc.MC_VERSIONS, help="default: check with both")
    ap.add_argument("--no-gl", action="store_true", help="skip the real compile")
    ap.add_argument("--include", action="append", default=[], metavar="DIR", help="also look for #moj_import files here")
    ap.add_argument("--strict", action="store_true", help="warnings also fail")
    a = ap.parse_args()
    mc.INCLUDE_DIRS += a.include
    try:
        programs, chains = mc.collect(a.paths)
        if not a.no_gl:
            print("driver: %s" % mc.context().info["GL_RENDERER"])
    except mc.ShaderError as e:
        print("error: %s" % e)
        return 2
    if not programs and not chains:
        print("no shader programs found")
        return 2
    bad = warned = 0
    for path in programs + chains:
        errors, warns = [], []
        err = lambda s: s not in errors and errors.append(s)
        warn = lambda s: s not in warns and warns.append(s)
        if path in chains:
            check_chain(path, err, warn)
        else:
            for v in ([a.mc] if a.mc else mc.MC_VERSIONS):
                try:
                    p = mc.Program(path, v)
                    if v == (a.mc or mc.MC_VERSIONS[0]):
                        check_text(p, err, warn)
                        check_json(p, err, warn)
                        check_link(p, err)
                        check_habits(p, err, warn)
                    if not a.no_gl:
                        mc.compile_program(p).release()
                        check_no_fog(p, err)
                except mc.ShaderError as e:
                    err("[%s] %s" % (v, "\n        ".join(str(e).splitlines())))
        state = "FAIL" if errors else ("warn" if warns else "ok")
        bad += bool(errors)
        warned += bool(warns)
        print("%-4s %s" % (state, os.path.relpath(path)))
        for s in errors:
            print("     error: " + s)
        for s in warns:
            print("     warning: " + s)
    print("%d checked, %d with errors, %d with warnings%s" % (
        len(programs) + len(chains), bad, warned, " (text checks only, not compiled)" if a.no_gl else ""))
    return 1 if bad or (a.strict and warned) else 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except mc.ShaderError as e:
        print("error: %s" % e)
        sys.exit(2)
