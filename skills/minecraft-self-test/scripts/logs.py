"""Reads what the game left behind: the log, crash reports and Gradle's output. Used by selftest.py."""
import re

HEAD = re.compile(r"^\[[^\]]+\] \[([^\]]+)/(TRACE|DEBUG|INFO|WARN|ERROR|FATAL)\] \[([^\]]*)\]: (.*)$")

# Noise of a development start, of a machine without sound or account, and of vanilla itself.
NOISE = [
    r"Ambiguity between arguments", r"Assets URL .* uses unexpected schema", r"loading the narrator|flite|Narrator", r"Realms|realmsclient",
    r"Yggdrasil|authlib|SignedJWT|Failed to (fetch|retrieve|get|verify) .*(profile|key|user|auth)", r"is missing mods\.toml|LOADING\]?: Mod file .* is missing",
    r"Configuration file .* is not correct|Incorrect key .* was corrected", r"Can't keep up!", r"rendertype_entity_translucent_emissive could not find sampler",
    r"Missing sound for event: minecraft:", r"No key layers in MapLike", r"OFFLINE/INSECURE|make no attempt to authenticate|hackers to connect|online-mode",
    r"preferIPv6Addresses", r"Error starting SoundSystem|OpenAL|Failed to open OpenAL|No such device", r"moved too quickly|moved wrongly", r"Block-attached entity",
    r"Unable to initialize OSHI|oshi", r"GL_KHR_debug|Shaders? .* could not find (uniform|sampler) .*minecraft", r"Reference map .* could not be read",
    r"Retrying|telemetry|Telemetry", r"Mixin apply .* compat", r"Potentially Dangerous alternative prefix", r"Unable to parse the boolean system property",
    r"deprecat", r"Failed to load class sun|Unsafe", r"Skipping (Entity )?with id", r"Mismatch in destroy block pos", r"Keeping entity",
    r"Entity .* tried to|was kicked", r"Could not find .* natives", r"Dev launch|DevLaunch", r"vanilla.*pack.*metadata",
]
NOISE = re.compile("|".join(f"(?:{n})" for n in NOISE))

# text in the log, name of the finding, what to do. {0} is the first group.
KNOWN = [
    (r"Unable to load model: '([^']+)'", "model/{0}", "a model could not be loaded: {0}", "The rest of the message names the file. Usual causes: file missing, wrong folder, wrong upper or lower case, broken JSON."),
    (r"Missing textures in model ([^:]+:[^:\s]+[^:]*):", "textures-of/{0}", "a model names a texture that is not there: {0}", "The lines below name it. The path in \"textures\" has no \"textures/\" in front and no \".png\" behind."),
    (r"Exception loading blockstate definition:? '?([^\s']+)", "blockstate/{0}", "a blockstate file is broken or has a property the block does not have: {0}", ""),
    (r"Using missing texture, unable to load ([^\s,]+)", "texture/{0}", "a texture could not be loaded: {0}", ""),
    (r"Failed to load texture: ([^\s]+)", "texture/{0}", "a texture could not be loaded: {0}", "The path in the code is the full one: textures/entity/x.png."),
    (r"File ([^\s]+\.ogg) does not exist, cannot add it to event ([^\s]+)", "sound-file/{0}", "sounds.json names a file that is not there: {0} for {1}", ""),
    (r"Missing sound for event: ([^\s]+)", "sound/{0}", "a sound is registered but not in sounds.json: {0}", ""),
    (r"Unable to play (?:empty|unknown) soundEvent: ([^\s]+)", "sound/{0}", "the mod plays a sound that is not in sounds.json: {0}", ""),
    (r"Parsing error loading recipe ([^\s]+)", "recipe/{0}", "a recipe is broken: {0}", "1.20.1 wants \"result\": {{\"item\": ...}}, 1.21.1 wants \"result\": {{\"id\": ...}}."),
    (r"Couldn't parse (?:element|data file) .*?([a-z0-9_]+:[a-z0-9_/.]+)", "data/{0}", "a data file is broken: {0}", ""),
    (r"Parsing error loading (?:custom )?advancement ([^\s:]+:[^\s]+)", "advancement/{0}", "an advancement is broken: {0}", ""),
    (r"Couldn't load tag ([^\s]+) as it is missing following references: (.*)", "tag/{0}", "a tag names something that does not exist: {0} misses {1}", ""),
    (r"Couldn't read tag list ([^\s]+)", "tag/{0}", "a tag file is broken: {0}", ""),
    (r"Failed to create screen for menu type: ([^\s]+)", "screen/{0}", "the menu {0} has no screen: right click opens nothing", "RegisterMenuScreensEvent on NeoForge 1.21.1, MenuScreens.register in FMLClientSetupEvent on Forge 1.20.1."),
    (r"Couldn't compile (?:vertex |fragment )?(?:shader|program)[^:]*:?\s*(.*)", "shader", "a shader does not compile", "The lines below name the file and line."),
    (r"Shader ([^\s]+) could not find (uniform|sampler) named ([^\s]+)", "shader-uniform/{0}/{2}", "shader {0} lists the {1} {2}, but its code never uses it", "Harmless, or the sign of a forgotten line."),
    (r"Failed to (?:load|parse) (?:shader|program)[^\n]*?([a-z0-9_]+:[a-z0-9_/.]+|[a-z0-9_/]+\.json)", "shader/{0}", "a shader could not be loaded: {0}", ""),
    (r"########## GL ERROR ##########", "gl-error", "OpenGL reports an error while the mod draws", "A buffer, texture or state is used wrongly. Look at what was drawn at that moment."),
    (r"Caught error loading resourcepacks", "resources", "loading the resources failed as a whole", "One broken shader or listener is enough. The stack names it."),
    (r"Error executing task on (?:Client|Server)", "task", "code that the mod sent to the game's thread failed", "Usually a packet handler."),
    (r"Failed to (?:handle|process|decode) (?:packet|payload)[^\n]*", "packet", "a packet failed", ""),
    (r"Attempted to load class (net/minecraft/client/[^\s]+|net\.minecraft\.client\.[^\s]+) for invalid dist DEDICATED_SERVER", "client-class/{0}", "a dedicated server crashes here: code for both sides uses the client class {0}", "Move it into a class that only the client loads."),
    (r"(?:Skipping|Unknown) .*?(?:unknown|missing) registry (?:key|entry)[^\n]*", "registry", "something names an entry that does not exist", ""),
    (r"Entity ([^\s]+) has no attributes", "attributes/{0}", "entity {0} has no attributes: it cannot be summoned", "EntityAttributeCreationEvent."),
    (r"Trying to access unbound value|Registry Object not present: ([^\s]+)", "registry-order", "a registered thing is used before it is registered", "Take .get() out of the static field."),
]


def entries(text):
    """(level, logger, first line, all lines, unit that was running) of each log entry."""
    unit, now, out = "start", None, []
    for line in text.splitlines():
        m = HEAD.match(line)
        if not m:
            if now is not None and len(now[3]) < 60:
                now[3].append(line)
            continue
        b = re.match(r"\[selftest\] begin (\S+)", m.group(4))
        if b:
            unit = b.group(1)
        now = [m.group(2), m.group(3), m.group(4), [m.group(4)], unit]
        out.append(now)
    return out


def clip(lines, most=16):
    """The telling lines: the message, causes, all frames of mods, and the four of the game above each group of them."""
    keep, game = [], 0
    for line in lines:
        s = line.strip()
        if s.startswith("at "):
            s = re.sub(r"\s*~?\[[^\]]*\](?: \{[^}]*\})?$", "", s)
            s = re.sub(r"^at (?:[\w.@%#!:+\- ]+/)+", "at ", s)
            if re.search(r"at (?:java|jdk|sun|cpw\.mods|org\.lwjgl|com\.google|net\.neoforged\.(?:fml|devlaunch|bus)|net\.minecraftforge\.(?:fml|eventbus|bootstrap)|selftest)\.", s):
                continue
            foreign = not re.search(r"at (?:net\.minecraft|com\.mojang|net\.neoforged|net\.minecraftforge)\.", s)
            game = 0 if foreign else game + 1
            if game > 4:
                continue
            keep.append("  " + s[:200])
        elif s:
            game = 0
            keep.append(line.rstrip()[:240])
    return "\n".join(keep[:most])


def frame(text, mod):
    """The first line of the mod's own code in a stack: 'src/main/java/a/b/C.java:41 (method)'."""
    for m in re.finditer(r"at (?:[\w.@%#!:/\-+ ]*/)?([\w.$]+)\.([\w$<>]+)\((\w+)\.java:(\d+)\)", text):
        cls = m.group(1).split("$")[0]
        if cls in mod.classes:
            return f"{mod.classes[cls]}:{m.group(4)} ({m.group(2)})"
    return ""


# The log's own words about a crash. The crash report says the same, better.
TWICE = re.compile(r"Unreported exception thrown|Preparing crash report|Reported exception thrown|Encountered an unexpected exception|This crash report has been saved|---- Minecraft Crash Report|#@!@#")


def scan(text, mod, side="client"):
    """Findings of one log."""
    found = []
    for level, logger, first, lines, unit in entries(text):
        if level not in ("WARN", "ERROR", "FATAL"):
            continue
        whole = "\n".join(lines)
        ours = mod.id in whole or any(p in whole for p in mod.packages)
        if NOISE.search(first) and not ours or TWICE.search(first) or "selftest.driver." in logger:
            continue
        hit = None
        for pattern, name, what, tip in KNOWN:
            m = re.search(pattern, whole)
            if m:
                groups = [g or "" for g in m.groups()] + ["", "", ""]
                groups = [g.rstrip(":,.'\"") for g in groups]
                names = "minecraft:" in groups[0] and not ours
                hit = None if names else (name.format(*groups), what.format(*groups), tip.format(*groups))
                break
        if hit and hit[0].startswith("shader-uniform"):
            found.append(dict(level="note", id=hit[0], what=hit[1], detail=hit[2], unit=unit))
        elif hit:
            found.append(dict(level="error", id=hit[0], what=hit[1], detail=(hit[2] + "\n" if hit[2] else "") + clip(lines), where=frame(whole, mod), unit=unit))
        elif ours or level != "WARN":
            strong = ours and (level != "WARN" or "Exception" in whole)
            short = re.sub(r"0x[0-9a-f]+|\d{3,}|@[0-9a-f]{4,}", "N", first)[:90]
            found.append(dict(level="error" if strong else "look", id=f"log/{logger.split('/')[0].split('.')[-1]}/{short}", what=f"{side} log, {level}: {first[:200]}", detail=clip(lines), where=frame(whole, mod), unit=unit))
    return found


def crash(text, mod, unit):
    """One finding from a crash report."""
    d = re.search(r"^Description: (.*)$", text, re.M)
    stack = text[d.end():].split("A detailed walkthrough")[0].strip() if d else text[:4000]
    causes = re.findall(r"^Caused by: (.*)$", stack, re.M)
    first = (causes[-1] if causes else stack.splitlines()[0] if stack else "unknown")[:220]
    return dict(level="error", id=f"crash/{unit}", what=f"the game crashed during {unit}: {first}", detail=f"{d.group(1) if d else ''}\n{clip(stack.splitlines(), 24)}", where=frame(stack, mod), unit=unit)


def compiler(text, mod):
    """javac's errors from Gradle's output."""
    found = []
    lines = text.splitlines()
    for i, line in enumerate(lines):
        m = re.match(r"(.+\.java):(\d+): error: (.*)", line)
        if m:
            path = m.group(1).replace("\\", "/")
            path = path[path.index("src/"):] if "src/" in path else path
            found.append(dict(level="error", id=f"compile/{path}:{m.group(2)}", what=f"does not compile: {m.group(3)}", detail="\n".join(lines[i + 1:i + 5]), where=f"{path}:{m.group(2)}", unit="build"))
    return found
