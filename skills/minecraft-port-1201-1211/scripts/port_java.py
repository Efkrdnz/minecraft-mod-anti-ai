"""The Java half of port.py: only changes that are certain. A change that would compile and then quietly do something else is
not made here; the old call stays, the compiler stops at it, and the list in PORT-NOTES.md says what to do."""
import re

from port_source import Source

NEO = "net.neoforged.neoforge."
HOLDER_REGISTRIES = {"MobEffect", "Attribute", "Potion", "ArmorMaterial", "GameEvent"}
STACK_CALLS = {"getItemInHand", "getMainHandItem", "getOffhandItem", "getItemBySlot", "getStackInSlot", "getDefaultInstance", "getUseItem", "getSelected", "getCarried",
               "extractItem", "insertItem", "getCraftingRemainingItem", "getResultItem", "getPickResult", "getProjectile", "copyWithCount", "getContainerItem"}
CUSTOM = "DataComponents.CUSTOM_DATA"
CUSTOM_DATA = "net.minecraft.world.item.component.CustomData"
COMPONENTS = "net.minecraft.core.component.DataComponents"
LOOKUP = "net.minecraft.core.HolderLookup"


def snake(name):
    return re.sub(r"[^a-z0-9_./-]+", "_", re.sub(r"(?<=[a-z0-9])(?=[A-Z])", "_", name).lower()).strip("_")


class Mod:
    """What has to be known about the whole mod before one file can be changed."""

    def __init__(self, sources, rules):
        self.sources, self.rules = sources, rules
        self.mod_id, self.mod_id_code, self.main = None, None, None
        self.registers, self.objects, self.methods, self.supers, self.messages, self.channels = {}, {}, set(), {}, {}, {}
        for s in sources:
            self.read(s)
        for s in sources:
            self.read_registers(s)
        for s in sources:
            self.read_messages(s)
        self.directions()

    def read(self, s):
        for c in s.classes():
            self.supers[c.name] = c.extends
        for m in s.methods():
            if "@Override" not in m.annotations:
                self.methods.add(m.name)
        m = re.search(r"@Mod\s*\(([^)]*)\)", s.code)
        if m and not self.main:
            value = re.sub(r"^\s*value\s*=\s*", "", s.text[m.start(1):m.end(1)]).strip()
            owner = next((c.name for c in s.classes() if c.start > m.start()), None)
            if owner:
                self.main = (s.package() + "." + owner, owner)
                if value.startswith('"'):
                    self.mod_id, self.mod_id_code = value.strip('"'), value
                else:
                    self.mod_id_code = value if "." in value else owner + "." + value
        for c in re.finditer(r"static\s+final\s+String\s+(\w+)\s*=\s*", s.code):
            literal = re.match(r'"([^"]*)"', s.text[c.end():])
            owner = s.class_at(c.start())
            if literal and owner:
                self.objects.setdefault("strings", {})[owner.name + "." + c.group(1)] = literal.group(1)

    def finish_id(self):
        if self.mod_id is None and self.mod_id_code:
            self.mod_id = self.objects.get("strings", {}).get(self.mod_id_code)

    def read_registers(self, s):
        self.finish_id()
        for m in re.finditer(r"DeferredRegister\s*<\s*([^=;]+?)\s*>\s+(\w+)\s*=", s.code):
            owner = s.class_at(m.start())
            kind = m.group(1)
            self.registers[m.group(2)] = kind
            if owner:
                self.registers[owner.name + "." + m.group(2)] = kind
        for m in re.finditer(r"RegistryObject\s*<\s*([^=;]+?)\s*>\s+(\w+)\s*=\s*", s.code):
            owner = s.class_at(m.start())
            source = re.match(r"([\w.]+)\s*\.\s*register\s*\(", s.code[m.end():])
            kind = self.registers.get(source.group(1)) if source else None
            kind = kind or guess_registry(m.group(1))
            for key in (m.group(2), owner.name + "." + m.group(2) if owner else m.group(2)):
                self.objects[key] = (kind, m.group(1))

    def read_messages(self, s):
        for m in re.finditer(r"\bSimpleChannel\s+(\w+)\b", s.code):
            owner = s.class_at(m.start())
            if owner:
                self.channels[m.group(1)] = owner.name

        def one(call):
            head = s.receiver(call.start) if s.code[call.start] == "." else call.start
            if len(call.args) >= 5 and call.args[1].endswith(".class"):
                self.messages[call.args[1][:-6].split(".")[-1]] = dict(encoder=call.args[2], decoder=call.args[3], handler=call.args[4],
                                                                        side=direction(" ".join(call.args[5:])), at=head)
        s.calls(r"\.\s*registerMessage", one)

        def built(call):
            if call.args and call.args[0].endswith(".class"):
                stop = s.statement(call.start)
                part = Source(s.text[call.end:stop[1]] if stop else "")
                got = {}
                for name in ("encoder", "decoder", "consumer", "consumerMainThread", "consumerNetworkThread"):
                    part.calls(r"\.\s*" + name, lambda c: got.__setitem__("handler" if name.startswith("consumer") else name, ", ".join(c.args)))
                if len(got) == 3:
                    got["side"] = direction(" ".join(call.args[1:]))
                    self.messages[call.args[0][:-6].split(".")[-1]] = got
        s.calls(r"\.\s*messageBuilder", built)

        def mcreator(call):
            if len(call.args) == 4 and call.args[0].endswith(".class"):
                self.messages[call.args[0][:-6].split(".")[-1]] = dict(encoder=call.args[1], decoder=call.args[2], handler=call.args[3], side="Bidirectional")
        s.calls(r"\baddNetworkMessage", mcreator)

    def directions(self):
        """Which way does a message go, where the old registration did not say it? The one that asks for the sender goes to the server."""
        code = "\n".join(s.code for s in self.sources)
        for name, message in self.messages.items():
            if message["side"] != "Bidirectional":
                continue
            own = next((s.code[c.start:c.end] for s in self.sources for c in s.classes() if c.name == name), "")
            sender = bool(re.search(r"\bgetSender\s*\(", own))
            up = bool(re.search(r"\bsendToServer\s*\(\s*new\s+(?:\w+\.)*%s\b" % name, code))
            down = bool(re.search(r"\b(?:send|sendTo\w*|reply)\s*\([^;{}]*,\s*new\s+(?:\w+\.)*%s\b|\bnew\s+(?:\w+\.)*%s\s*\([^;{}]*\)\s*,\s*[\w.() ]+\.connection" % (name, name), code))
            if (sender or up) and not down:
                message["side"] = "ToServer"
            elif down and not (sender or up):
                message["side"] = "ToClient"

    def is_a(self, name, *bases):
        seen = set()
        while name and name not in seen:
            if name in bases:
                return True
            seen.add(name)
            name = self.supers.get(name)
        return False


def direction(text):
    return "ToServer" if "PLAY_TO_SERVER" in text else "ToClient" if "PLAY_TO_CLIENT" in text else "Bidirectional"


def guess_registry(kind):
    base = kind.split("<")[0].strip()
    known = {"SoundEvent", "MobEffect", "Attribute", "Potion", "Item", "Block", "Enchantment", "CreativeModeTab", "Fluid", "FluidType", "PoiType", "VillagerProfession", "ArmorMaterial"}
    wild = {"EntityType", "BlockEntityType", "MenuType", "ParticleType", "RecipeType", "RecipeSerializer", "Feature"}
    if base in known:
        return base
    if base in wild:
        return base + "<?>"
    if base == "SimpleParticleType":
        return "ParticleType<?>"
    for end in ("Block", "Item"):
        if base.endswith(end):
            return end
    return None


class JavaPort:
    def __init__(self, source, mod, rules, report):
        self.s, self.mod, self.rules, self.report = source, mod, rules, report

    def done(self, what, count=1):
        if count:
            self.report.done(what, self.s.path, count)

    def look(self, guide, text, at=None):
        line = ""
        if at is not None:
            a = self.s.text.rfind("\n", 0, at) + 1
            b = self.s.text.find("\n", at)
            line = self.s.text[a:b if b >= 0 else None].strip()
        self.report.look(guide, self.s.path, text, line)

    def id_code(self, path):
        """Code for a ResourceLocation in the mod's own namespace."""
        self.s.add_import("net.minecraft.resources.ResourceLocation")
        code = self.mod.mod_id_code or '"%s"' % self.mod.mod_id
        if "." in code and self.mod.main:
            self.s.add_import(self.mod.main[0])
        return "ResourceLocation.fromNamespaceAndPath(%s, \"%s\")" % (code, path)

    def run(self):
        first = self.s
        self.before = [n for n in re.findall(r"(?m)^\s*import\s+([\w.]+)\s*;", first.code) if first.used(n.split(".")[-1])]
        for step in (self.main_class, self.configs, self.networking, self.capabilities, self.ticks, self.dist_executor, self.subscriber, self.menus_and_screens, self.overlays,
                     self.registries, self.resource_locations, self.block_entities, self.blocks, self.items, self.stack_data, self.attributes, self.effects, self.entities,
                     self.events, self.loot, self.saved_data, self.rendering, self.recipes_and_trades, self.small, self.tags, self.classes, self.holders, self.tidy):
            step()
        return self.s.text

    # --- the class with @Mod -------------------------------------------------------------------------------------------------
    def main_class(self):
        s = self.s
        bus_call = r"(?:FMLJavaModLoadingContext|ModLoadingContext)\s*\.\s*get\s*\(\s*\)\s*\.\s*(?:<[^>]*>\s*)?getModEventBus\s*\(\s*\)"
        main = re.search(r"@Mod\s*\(", s.code)
        if main:
            owner = next((c for c in s.classes() if c.start > main.start()), None)
            ctor = next((m for m in s.methods() if owner and m.name == owner.name and not m.type and m.body is not None), None)
            if ctor:
                body = s.code[ctor.body:ctor.end]
                context = next((n for t, n in ctor.params if t == "FMLJavaModLoadingContext"), None)
                needs_container = re.search(r"registerConfig\s*\(|registerExtensionPoint\s*\(", body)
                if context:
                    bus_call = r"(?:%s|%s)" % (bus_call, re.escape(context) + r"\s*\.\s*getModEventBus\s*\(\s*\)")
                bus = "modEventBus"
                declared = re.search(r"(?:final\s+)?(?:IEventBus|var)\s+(\w+)\s*=\s*" + bus_call + r"\s*;", body)
                if declared:
                    bus = declared.group(1)
                    s.drop_lines(ctor.body + declared.start(), ctor.body + declared.end())
                end = s.closing(ctor.body)
                head, part = ctor.body, Source(s.text[ctor.body:end])
                n = part.sub(bus_call, bus)
                config = part.sub(r"(?:ModLoadingContext\s*\.\s*get\s*\(\s*\)|FMLJavaModLoadingContext\s*\.\s*get\s*\(\s*\)%s)\s*\.\s*(registerConfig|registerExtensionPoint)\b"
                                  % (r"|\b" + re.escape(context) + r"\b" if context else ""), r"modContainer.\1")
                s.replace(head, end, part.text)
                if declared or n or config or context or not ctor.params:
                    params = "IEventBus " + bus
                    s.add_import("net.neoforged.bus.api.IEventBus")
                    ctor = next(m for m in s.methods() if m.name == owner.name and not m.type and m.body is not None)
                    if needs_container:
                        params += ", ModContainer modContainer"
                    s.replace(ctor.open + 1, ctor.close, params)
                    if needs_container:
                        s.add_import("net.neoforged.fml.ModContainer")
                    self.done("mod constructor takes the event bus and the container")
        n = s.sub(bus_call, "ModLoadingContext.get().getActiveContainer().getEventBus()")
        if n:
            s.add_import("net.neoforged.fml.ModLoadingContext")
            self.done("mod event bus outside the main class", n)
        # NeoForge refuses to register an object without a listener in it
        for m in list(re.finditer(r"\bMinecraftForge\s*\.\s*EVENT_BUS\s*\.\s*register\s*\(\s*this\s*\)\s*;", s.code)):
            owner = s.class_at(m.start())
            body = s.code[owner.open:owner.end] if owner else ""
            listeners = [x for x in s.methods() if "@SubscribeEvent" in x.annotations and s.class_at(x.start) and s.class_at(x.start).name == owner.name] if owner else []
            if owner and not listeners and "@SubscribeEvent" not in body:
                s.drop_lines(m.start(), m.end())
                self.done("register(this) without any listener taken out")
                break

    def configs(self):
        s = self.s
        n = s.sub(r"\bForgeConfigSpec\b", "ModConfigSpec")
        s.sub(r"(import\s+)net\.minecraftforge\.common\.ModConfigSpec\b", r"\1" + NEO + "common.ModConfigSpec")
        self.done("config: ModConfigSpec", n)
        for m in re.finditer(r"ModLoadingContext\s*\.\s*get\s*\(\s*\)\s*\.\s*registerConfig\b", s.code):
            self.look("events#main-class", "registerConfig is a method of ModContainer now: hand the container over from the constructor of the main class", m.start())

    # --- packets -------------------------------------------------------------------------------------------------------------
    def networking(self):
        s, mod = self.s, self.mod
        self.channel_class()
        for c in list(s.classes()):
            if c.name in mod.messages:
                self.message_class(c.name, mod.messages[c.name])
        # sending
        channel = "(?:%s)" % "|".join(re.escape(x) for x in mod.channels) if mod.channels else None
        if channel:
            whole = r"(?:\b[A-Za-z_]\w*\s*\.\s*)*\b%s\s*\.\s*" % channel
            targets = {"PLAYER": "sendToPlayer(%s, %s)", "TRACKING_ENTITY": "sendToPlayersTrackingEntity(%s, %s)", "TRACKING_ENTITY_AND_SELF": "sendToPlayersTrackingEntityAndSelf(%s, %s)"}

            def to_server(call):
                return (call.start, call.end, "PacketDistributor.sendToServer(%s)" % call.args[0]) if len(call.args) == 1 else None

            def send(call):
                if len(call.args) != 2:
                    return None
                where = re.match(r"(?:\w+\.)*PacketDistributor\s*\.\s*(\w+)\s*\.\s*(with|noArg)\s*\((.*)\)$", call.args[0], re.S)
                if not where:
                    return None
                kind, inner = where.group(1), where.group(3).strip()
                inner = re.sub(r"^\(\s*\)\s*->\s*", "", inner)
                if kind == "ALL":
                    return call.start, call.end, "PacketDistributor.sendToAllPlayers(%s)" % call.args[1]
                if kind == "PLAYER" and "::" not in inner or kind in targets and kind != "PLAYER":
                    if kind == "PLAYER" and not re.match(r"\(\s*ServerPlayer\s*\)", inner) and not re.fullmatch(r"\w+", inner):
                        inner = "(ServerPlayer) " + inner
                        s_import.append("net.minecraft.server.level.ServerPlayer")
                    return call.start, call.end, "PacketDistributor." + targets[kind] % (inner, call.args[1])
                chunk = re.match(r"(.+?)\s*\.\s*getChunkAt\s*\((.+)\)$", inner, re.S)
                if kind == "TRACKING_CHUNK" and chunk:
                    s_import.extend(["net.minecraft.world.level.ChunkPos", "net.minecraft.server.level.ServerLevel"])
                    return call.start, call.end, "PacketDistributor.sendToPlayersTrackingChunk((ServerLevel) %s, new ChunkPos(%s), %s)" % (chunk.group(1), chunk.group(2), call.args[1])
                return None

            def send_to(call):
                player = re.match(r"(.+?)\s*\.\s*connection\s*\.\s*(?:connection|getConnection\s*\(\s*\))$", call.args[1], re.S) if len(call.args) == 3 else None
                return (call.start, call.end, "PacketDistributor.sendToPlayer(%s, %s)" % (player.group(1), call.args[0])) if player else None
            s_import = []
            n = s.calls(whole + "sendToServer", to_server) + s.calls(whole + "send", send) + s.calls(whole + "sendTo", send_to)
            if n:
                s.add_import(NEO + "network.PacketDistributor")
                for name in s_import:
                    s.add_import(name)
                self.done("packets are sent with PacketDistributor", n)
                self.payload_params()
            for m in re.finditer(whole + r"(send\w*)\s*\(", s.code):
                self.look("networking#sending", "packet still sent through the old channel", m.start())
        # the spawn packet of entities is sent by the game itself
        for m in [x for x in s.methods() if x.name == "getAddEntityPacket" and x.body is not None and not x.params]:
            if re.fullmatch(r"\{\s*return\s+NetworkHooks\s*\.\s*getEntitySpawningPacket\s*\(\s*this\s*\)\s*;\s*\}", s.code[m.body:m.end + 1]):
                s.drop_lines(m.start, m.end + 1)
                self.done("getAddEntityPacket taken out, the game sends it itself")
                break

    def payload_params(self):
        """A helper like send(Object message) has to say that it takes a payload."""
        s = self.s
        for m in s.methods():
            if m.body is None or "PacketDistributor.send" not in s.code[m.body:m.end]:
                continue
            for kind, name in m.params:
                if kind in ("Object", "MSG", "T", "M", "P") and re.search(r"PacketDistributor\.send\w+\((?:[^;]*,\s*)?%s\s*\)" % re.escape(name), s.code[m.body:m.end]):
                    head = s.text[m.start:m.close + 1]
                    new = re.sub(r"\b%s(\s+%s)\b" % (re.escape(kind), re.escape(name)), r"CustomPacketPayload\1", head)
                    if kind != "Object":
                        new = re.sub(r"<\s*%s\s*>\s*" % re.escape(kind), "", new)
                    s.replace(m.start, m.close + 1, new)
                    s.add_import("net.minecraft.network.protocol.common.custom.CustomPacketPayload")
                    return self.payload_params()

    def channel_class(self):
        """newSimpleChannel(...) and its registerMessage calls become one listener for RegisterPayloadHandlersEvent."""
        s, mod = self.s, self.mod
        found = re.search(r"\bnewSimpleChannel\s*\(|\bChannelBuilder\s*\.\s*named\s*\(", s.code)
        if not found or not mod.messages:
            return
        if re.search(r"\baddNetworkMessage\b", s.code):
            self.look("mcreator", "MCreator's network code: let MCreator write it again, or follow the guide", found.start())
            return
        field = s.statement(found.start())
        owner = s.class_at(found.start())
        user = next((m for m in s.methods() if m.body is not None and re.search(r"\.\s*(?:registerMessage|messageBuilder)\s*\(", s.code[m.body:m.end])), None)
        if not field or not owner or not user or "static" not in user.modifiers:
            self.look("networking#registration", "the channel and its messages have to be registered in RegisterPayloadHandlersEvent", found.start())
            return
        here = [n for n in mod.messages if re.search(r"\b%s\s*\.\s*class\b" % n, s.code[user.body:user.end])]
        rest = without_messages(s, user)
        left = rest.code.strip()
        version = re.search(r'"([^"]*)"', s.text[field[0]:field[1]])
        constant = re.search(r"String\s+(\w*(?:VERSION|PROTOCOL)\w*)\s*=\s*\"([^\"]*)\"", s.text)
        version = constant.group(1) if constant else '"1"'
        if not left:
            lines = [x.strip() for x in rest.text.strip().split("\n") if x.strip()]                          # comments
        else:
            lines = []
        lines += ["PayloadRegistrar registrar = event.registrar(%s);" % version]
        lines += ["registrar.play%s(%s.TYPE, %s.STREAM_CODEC, %s);" % (mod.messages[n]["side"], n, n, handler_code(n, mod.messages[n])) for n in here]
        front = s.text[:owner.start]
        front = front[front.rfind("@EventBusSubscriber"):] if "@EventBusSubscriber" in front[front.rfind("}") + 1:] else ""
        nested = bool(front) and "Bus.MOD" not in front
        name = user.name if not left and not user.params else "registerPackets"
        listener = "@SubscribeEvent\n    public static void %s(RegisterPayloadHandlersEvent event) {\n" % name + "".join("        " + x + "\n" for x in lines) + "    }"
        note = "@EventBusSubscriber(modid = %s, bus = EventBusSubscriber.Bus.MOD)\n" % mod.mod_id_code
        if nested:
            listener = "%s    public static class Packets {\n        %s\n    }" % (note, listener.replace("\n", "\n    "))
        if name == user.name:
            s.replace(user.start, user.end + 1, listener)
        else:
            s.replace(user.body + 1, user.end, rest.text)
            user = next(m for m in s.methods() if m.start == user.start)
            s.replace(user.end + 1, user.end + 1, "\n\n    " + listener)
        mod.registration = (owner.name, name) if name == user.name else None
        found = re.search(r"\bnewSimpleChannel\s*\(|\bChannelBuilder\s*\.\s*named\s*\(", s.code)
        if found:
            field = s.statement(found.start())
            if s.method_at(found.start()):
                pass
            else:
                s.drop_lines(*field)
        s.sub(r"(?m)^[ \t]*(?:private|public)?\s*static\s+(?:final\s+)?SimpleChannel\s+\w+\s*;[ \t]*\n", "")
        if constant and constant.group(1) not in re.sub(r"String\s+" + constant.group(1), "", s.code):
            pass
        s.sub(r"(?m)^[ \t]*private\s+static\s+int\s+\w+\s*(?:=\s*0\s*)?;[ \t]*\n", lambda m: "" if len(re.findall(r"\b%s\b" % re.search(r"int\s+(\w+)", m.group(0)).group(1), s.code)) <= 1 else None)
        if not front:
            at = re.search(r"(?m)^[ \t]*(?:@\w+[^\n]*\n[ \t]*)*(?:public\s+|final\s+|abstract\s+)*class\s+" + owner.name + r"\b", s.code)
            code = mod.mod_id_code
            s.replace(at.start(), at.start(), "@EventBusSubscriber(modid = %s, bus = EventBusSubscriber.Bus.MOD)\n" % code)
            if "." in code:
                s.add_import(mod.main[0])
            s.add_import("net.neoforged.fml.common.EventBusSubscriber")
        for name in ("net.neoforged.bus.api.SubscribeEvent", NEO + "network.event.RegisterPayloadHandlersEvent", NEO + "network.registration.PayloadRegistrar"):
            s.add_import(name)
        self.done("packets are registered in RegisterPayloadHandlersEvent", len(here))
        for n in here:
            if mod.messages[n]["side"] == "Bidirectional":
                self.look("networking#registration", n + ": the script could not see which way it goes. Make playBidirectional a playToServer or playToClient", "playBidirectional(%s" % n)

    def message_class(self, name, message):
        s = self.s
        path = snake(re.sub(r"(Packet|Message|Msg)$", "", name)) or snake(name)
        encoder, decoder = codec_side(name, message["encoder"], message["decoder"], s)
        if encoder is None:
            self.look("networking#messages", name + " needs a TYPE, a STREAM_CODEC and type()", s.code.find("class " + name))
            return
        context = r"Supplier\s*<\s*(?:NetworkEvent\s*\.\s*)?Context\s*>"
        for m in s.methods():
            kinds = [i for i, (t, _) in enumerate(m.params) if re.fullmatch(context, t)]
            if not kinds or m.body is None:
                continue
            var = m.params[kinds[0]][1]
            body = Source(s.text[m.body:m.end + 1])
            body.sub(r"\b(?:NetworkEvent\s*\.\s*)?Context\s+(\w+)\s*=\s*%s\s*\.\s*get\s*\(\s*\)\s*;" % var, "IPayloadContext \\1 = %s;" % var)
            alias = re.search(r"IPayloadContext\s+(\w+)\s*=\s*%s;" % var, body.code)
            body.sub(r"\b%s\s*\.\s*get\s*\(\s*\)" % var, var)
            names = "|".join({var, alias.group(1) if alias else var})
            while True:
                span = re.search(r"\b(?:%s)\s*\.\s*setPacketHandled\s*\([^)]*\)\s*;" % names, body.code)
                if not span:
                    break
                body.drop_lines(span.start(), span.end())
            body.sub(r"(ServerPlayer\s+\w+\s*=\s*)(%s)\s*\.\s*getSender\s*\(\s*\)" % names, r"\1(ServerPlayer) \2.player()")
            if body.sub(r"\b(%s)\s*\.\s*getSender\s*\(\s*\)" % names, r"((ServerPlayer) \1.player())"):
                s.add_import("net.minecraft.server.level.ServerPlayer")
            head = re.sub(context, "IPayloadContext", s.text[m.start:m.body])
            if alias and alias.group(1) != var:
                line = re.search(r"IPayloadContext\s+%s\s*=\s*%s;" % (alias.group(1), var), body.code)
                body.drop_lines(line.start(), line.end())
                body.sub(r"\b%s\b" % alias.group(1), var)
            s.replace(m.start, m.end + 1, head + body.text)
            s.add_import(NEO + "network.handling.IPayloadContext")
        c = next(x for x in s.classes() if x.name == name)
        head = s.text[c.start:c.open]
        head = head.rstrip() + (", CustomPacketPayload " if re.search(r"\bimplements\b", head) else " implements CustomPacketPayload ")
        buffer = "RegistryFriendlyByteBuf" if any("RegistryFriendlyByteBuf" in t for x in s.methods() for t, _ in x.params) else "FriendlyByteBuf"
        fields = ("\n    public static final CustomPacketPayload.Type<%s> TYPE = new CustomPacketPayload.Type<>(%s);\n"
                  "    public static final StreamCodec<RegistryFriendlyByteBuf, %s> STREAM_CODEC = StreamCodec.of(%s, %s);\n") % (name, self.id_code(path), name, encoder, decoder)
        c = next(x for x in s.classes() if x.name == name)
        end = c.end
        s.replace(end, end, "\n    @Override\n    public CustomPacketPayload.Type<%s> type() {\n        return TYPE;\n    }\n" % name)
        s.replace(c.start, c.open + 1, head + "{" + fields)
        for x in ("net.minecraft.network.protocol.common.custom.CustomPacketPayload", "net.minecraft.network.codec.StreamCodec", "net.minecraft.network.RegistryFriendlyByteBuf"):
            s.add_import(x)
        self.done("message classes are payloads with a TYPE and a STREAM_CODEC")
        if re.search(r"\.\s*(?:writeItem|readItem|writeComponent|readComponent|writeItemStack)\s*\(", s.code):
            self.look("networking#items-in-packets", "items, texts and registry things in a packet are written with their own STREAM_CODEC, on a RegistryFriendlyByteBuf", s.code.find("Item(") if "Item(" in s.code else None)

    # --- capabilities --------------------------------------------------------------------------------------------------------
    def capabilities(self):
        s = self.s
        while True:
            m = re.search(r"\.\s*(?:reviveCaps|invalidateCaps)\s*\(\s*\)\s*;", s.code)
            span = s.statement(m.start()) if m and s.method_at(m.start()) and not re.search(r"\bsuper\s*$", s.code[:m.start()]) else None
            if not span:
                break
            s.drop_lines(*span)
            self.done("reviveCaps and invalidateCaps of a dead player taken out: attachments are still there")
        for m in re.finditer(r"\bRegisterCapabilitiesEvent\b[^;{]*\{\s*\w+\s*\.\s*register\s*\([\w.]+\.class", s.code):
            self.look("capabilities#player-data", "event.register(X.class) goes away with the old capability", m.start())
        for pattern, guide, text in (
                (r"\bLazyOptional\s*<\s*T\s*>\s+getCapability\s*\(", "capabilities#block-entity", "getCapability of a block entity or provider: register it in RegisterCapabilitiesEvent"),
                (r"\bAttachCapabilitiesEvent\b(?=\s*<)", "capabilities#player-data", "data on players or other entities: a data attachment"),
                (r"\bCapabilityToken\b(?=\s*<)", "capabilities#player-data", "own capability: an AttachmentType if it holds data, EntityCapability/BlockCapability if others ask for it"),
                (r"\.\s*getCapability\s*\(", "capabilities#asking", "getCapability returns the thing itself or null now")):
            for m in list(re.finditer(pattern, s.code)):
                self.look(guide, text, m.start())

    # --- TickEvent -----------------------------------------------------------------------------------------------------------
    def ticks(self):
        s = self.s
        kinds = {"PlayerTickEvent": "event.tick.PlayerTickEvent", "ServerTickEvent": "event.tick.ServerTickEvent", "LevelTickEvent": "event.tick.LevelTickEvent",
                 "ClientTickEvent": "client.event.ClientTickEvent", "RenderTickEvent": "client.event.RenderFrameEvent"}
        rx = re.compile(r"\b(?:TickEvent\s*\.\s*)?(%s)\b" % "|".join(kinds))
        phase = r"(?:%s\s*\.\s*phase\s*(==|!=)\s*(?:TickEvent\s*\.\s*)?(?:Phase\s*\.\s*)?(START|END)\b|(?:TickEvent\s*\.\s*)?(?:Phase\s*\.\s*)?(START|END)\s*(==|!=)\s*%s\s*\.\s*phase\b)"
        pos = 0
        while "TickEvent" in s.code:
            hit = None
            for m in s.methods():
                if m.start >= pos and m.body is not None and len(m.params) == 1 and rx.fullmatch(m.params[0][0]):
                    hit = (m.open + 1, m.close, m.body, m.end + 1, m.params[0][1], rx.fullmatch(m.params[0][0]).group(1), "")
                    break
            lam = re.compile(r"\(\s*(?:final\s+)?((?:TickEvent\s*\.\s*)?(?:%s))\s+(\w+)\s*\)\s*->\s*" % "|".join(kinds)).search(s.code, pos)
            if lam and (hit is None or lam.start() < hit[0]):
                open_at = s.code.find("(", lam.start())
                if s.code[lam.end():lam.end() + 1] == "{":
                    end = s.closing(lam.end()) + 1
                else:
                    end = lam.end()
                    depth = 0
                    while end < len(s.code) and not (depth == 0 and s.code[end] in "),;"):
                        depth += {"(": 1, ")": -1}.get(s.code[end], 0)
                        end += 1
                hit = (open_at + 1, s.closing(open_at), lam.end(), end, lam.group(2), lam.group(1).split(".")[-1].strip(), "lambda")
            if not hit:
                break
            a, b, start, end, var, kind, form = hit
            body = s.text[start:end]
            part = Source(body)
            asked = re.search(phase % (var, var), part.code)
            alive = {}
            for keep in ("START", "END"):
                part = Source(body)
                part.sub(phase % (var, var), lambda x: TRUE if ((x.group(2) or x.group(3)) == keep) == ((x.group(1) or x.group(4)) == "==") else FALSE)
                text = simplify(part.text)
                if not nothing_left(text):
                    alive[keep] = text
            new = kinds[kind]
            if not asked or not alive:
                pos = start
                self.look("events#ticks", kind + ": never asks for the phase, so it ran twice per tick. Decide: .Post for once per tick", a)
                continue
            if len(alive) == 1:
                keep = next(iter(alive))
                s.replace(start, end, self.tick_body(alive[keep], var, kind))
                s.replace(a, b, "%s.%s %s" % (new.split(".")[-1], "Pre" if keep == "START" else "Post", var))
                pos = a
            else:
                # something happens in both phases: two listeners
                call = list(re.finditer(r"\.\s*addListener\s*\(", s.code[:a]))[-1:] if form else None
                whole = s.statement(s.receiver(call[0].start())) if call else None
                if whole and not whole[0] < a < whole[1]:
                    whole = None
                method = None if form else next(m for m in s.methods() if m.open + 1 == a)
                if form and whole and "->" not in s.code[whole[0]:a]:
                    span = whole
                elif method and not any(re.search(r"::\s*%s\b" % method.name, x.code) for x in self.mod.sources):
                    span = (method.start, method.end + 1)
                else:
                    pos = start
                    self.look("events#ticks", kind + ": does something in both phases, write one listener for .Pre and one for .Post", a)
                    continue
                texts = []
                for keep, which in (("START", "Pre"), ("END", "Post")):
                    head = s.text[span[0]:a] + "%s.%s %s" % (new.split(".")[-1], which, var) + s.text[b:start]
                    if method and which == "Post":
                        head = re.sub(r"\b%s(\s*\()" % method.name, method.name + r"After\1", head, count=1)
                    texts.append(head + self.tick_body(alive[keep], var, kind) + s.text[end:span[1]])
                line = s.text.rfind("\n", 0, span[0]) + 1
                gap = ("\n\n" if method else "\n") + re.match(r"\s*", s.text[line:span[0]]).group(0)
                s.replace(span[0], span[1], gap.join(texts))
                pos = span[0] + sum(map(len, texts))
            s.add_import(NEO + new)
            self.done("tick events: Pre and Post in place of the phase")

    @staticmethod
    def tick_body(text, var, kind):
        part = Source(text)
        side = {"PlayerTickEvent": "%s.getEntity().level().isClientSide()" % var, "LevelTickEvent": "%s.getLevel().isClientSide()" % var}.get(kind)
        if side:
            part.sub(r"\b%s\s*\.\s*side\s*==\s*LogicalSide\s*\.\s*SERVER\b|\b%s\s*\.\s*side\s*!=\s*LogicalSide\s*\.\s*CLIENT\b|\b%s\s*\.\s*side\s*\.\s*isServer\s*\(\s*\)" % (var, var, var), "!" + side)
            part.sub(r"\b%s\s*\.\s*side\s*!=\s*LogicalSide\s*\.\s*SERVER\b|\b%s\s*\.\s*side\s*==\s*LogicalSide\s*\.\s*CLIENT\b|\b%s\s*\.\s*side\s*\.\s*isClient\s*\(\s*\)" % (var, var, var), side)
        part.sub(r"\b%s\s*\.\s*player\b" % var, var + ".getEntity()")
        part.sub(r"\b%s\s*\.\s*level\b(?!\s*\()" % var, var + ".getLevel()")
        part.sub(r"\b%s\s*\.\s*haveTime\s*\(" % var, var + ".hasTime(")
        part.sub(r"\b%s\s*\.\s*renderTickTime\b" % var, var + ".getPartialTick().getGameTimeDeltaPartialTick(false)")
        return part.text

    def dist_executor(self):
        s = self.s

        def change(call):
            if len(call.args) != 2:
                return None
            inner = re.match(r"\(\s*\)\s*->\s*(?:\(\s*\)\s*->\s*)(.*)$", call.args[1], re.S) or re.match(r"\(\s*\)\s*->\s*()(\w[\w.]*)::(\w+)$", call.args[1])
            if not inner:
                return None
            run = inner.group(1) if inner.re.groups == 1 else "%s.%s()" % (inner.group(2), inner.group(3))
            test = "FMLEnvironment.dist == " + call.args[0]
            stop = re.match(r"\s*;", s.code[call.end:])
            if stop:
                body = run if run.startswith("{") else run + ";"
                return call.start, call.end + stop.end(), "if (%s) %s" % (test, body)
            if re.search(r"->\s*$", s.code[:call.start]):
                body = run if run.startswith("{") else run + ";"
                begin = len(s.code[:call.start].rstrip())
                return begin, call.end, " {\n            if (%s) %s\n        }" % (test, body)
            return None
        n = s.calls(r"\bDistExecutor\s*\.\s*(?:unsafeRunWhenOn|safeRunWhenOn)", change)
        if n:
            s.add_import("net.neoforged.fml.loading.FMLEnvironment")
            self.done("DistExecutor is a plain question for the side", n)
        for m in re.finditer(r"\bDistExecutor\s*\.", s.code):
            self.look("events#sides", "DistExecutor is gone: ask FMLEnvironment.dist, and keep client classes in their own class", m.start())

    def subscriber(self):
        s = self.s
        n = s.sub(r"@\s*Mod\s*\.\s*EventBusSubscriber\b", "@EventBusSubscriber")
        n += s.sub(r"\b(?:Mod\s*\.\s*)?EventBusSubscriber\s*\.\s*Bus\s*\.\s*FORGE\b", "EventBusSubscriber.Bus.GAME")
        n += s.sub(r"\bMod\s*\.\s*EventBusSubscriber\s*\.\s*Bus\b", "EventBusSubscriber.Bus")
        n += s.sub(r"(\bbus\s*=\s*)(?:Mod\s*\.\s*)?Bus\s*\.\s*(MOD|FORGE)\b", lambda m: m.group(1) + "EventBusSubscriber.Bus." + ("GAME" if m.group(2) == "FORGE" else "MOD"))
        if n:
            s.add_import("net.neoforged.fml.common.EventBusSubscriber")
            s.drop_import("net.minecraftforge.fml.common.Mod.EventBusSubscriber")
            self.done("@EventBusSubscriber", n)
        # packets registered from the setup event: that call is gone, the class listens itself
        target = getattr(self.mod, "registration", None) or find_registration(self.mod)
        if target:
            for m in list(re.finditer(r"\b%s\s*\.\s*%s\s*\(\s*\)\s*;" % target, s.code))[:1]:
                s.drop_lines(m.start(), m.end())
                self.done("call that registered the packets taken out, the class listens by itself")
            if re.search(r"\b%s\s*::\s*%s\b" % target, s.code):
                self.look("networking#registration", "this call is not needed any more", s.code.find(target[0]))

    # --- menus and screens ---------------------------------------------------------------------------------------------------
    def menus_and_screens(self):
        s = self.s

        def open_screen(call):
            if len(call.args) < 2:
                return None
            player = call.args[0]
            cast = re.match(r"\(\s*ServerPlayer\s*\)\s*(\w+)$", player)
            player = cast.group(1) if cast else player if re.fullmatch(r"[\w.]+(\(\))?", player) else "(" + player + ")"
            return call.start, call.end, "%s.openMenu(%s)" % (player, ", ".join(call.args[1:]))
        self.done("NetworkHooks.openScreen is player.openMenu", s.calls(r"\bNetworkHooks\s*\.\s*open(?:Screen|Gui)", open_screen))
        # MenuScreens.register moved from the client setup into an event of its own
        lines = []
        while True:
            m = re.search(r"\bMenuScreens\s*\.\s*register\s*\(", s.code)
            span = s.statement(m.start()) if m else None
            owner = s.class_at(m.start()) if m else None
            if not span or not owner:
                break
            head = s.text[:owner.start]
            note = head[head.rfind("@EventBusSubscriber"):] if "@EventBusSubscriber" in head else ""
            holder = s.method_at(m.start())
            if "Bus.MOD" not in note or not holder or "static" not in holder.modifiers:
                self.look("screens#registering", "MenuScreens.register belongs into RegisterMenuScreensEvent on the mod bus: event.register(TYPE, Screen::new)", m.start())
                break
            whole = s.code[span[0]:span[1]]
            if not whole.startswith("MenuScreens"):
                # event.enqueueWork(() -> MenuScreens.register(...)): the call is the whole lambda
                outer = re.match(r"\w+\s*\.\s*enqueueWork\s*\(\s*\(\s*\)\s*->\s*(?=MenuScreens)", whole)
                if not outer:
                    self.look("screens#registering", "MenuScreens.register belongs into RegisterMenuScreensEvent on the mod bus", m.start())
                    break
            close = s.closing(m.end() - 1)
            lines.append((owner.name, "event.register(" + s.text[m.end():close].strip() + ");"))
            s.drop_lines(*span)
        if lines:
            owner = next(c for c in s.classes() if c.name == lines[0][0])
            first = next((m for m in s.methods() if owner.open < m.start < owner.end), None)
            at = first.start if first else owner.end
            s.replace(at, at, "@SubscribeEvent\n    public static void menuScreens(RegisterMenuScreensEvent event) {\n%s    }\n\n    " % "".join("        %s\n" % x for _, x in lines))
            s.add_import(NEO + "client.event.RegisterMenuScreensEvent")
            s.sub(r"[ \t]*\w+\s*\.\s*enqueueWork\s*\(\s*\(\s*\)\s*->\s*\{\s*\}\s*\)\s*;[ \t]*\n?", "")
            self.done("menu screens are registered in RegisterMenuScreensEvent", len(lines))
        # Screen
        for c in s.classes():
            container = self.mod.is_a(c.name, "AbstractContainerScreen", "EffectRenderingInventoryScreen") or c.extends == "AbstractContainerScreen"
            if not container and not (c.extends and c.extends.endswith("Screen")):
                continue
            for m in [x for x in s.methods() if x.name == "render" and x.body is not None and len(x.params) == 4 and x.start > c.open and x.start < c.end]:
                g, mx, my, pt = (p[1] for p in m.params)
                body = s.code[m.body:m.end]
                one = re.search(r"(?:this\s*\.\s*)?\brenderBackground\s*\(\s*%s\s*\)\s*;" % g, body)
                calls_super = re.search(r"\bsuper\s*\.\s*render\s*\(", body)
                if one and calls_super:
                    s.drop_lines(m.body + one.start(), m.body + one.end())
                    self.done("renderBackground taken out of render(): super.render draws it")
                elif one:
                    s.replace(m.body + one.start(), m.body + one.end(), "renderBackground(%s, %s, %s, %s);" % (g, mx, my, pt))
                    self.done("renderBackground takes the mouse and the partial tick")
                if not container and calls_super:
                    before = re.sub(r"(?:this\s*\.\s*)?renderBackground\s*\([^;]*;", "", body[1:calls_super.start()])
                    if re.search(r"\b(?:blit|fill|draw\w*|render\w*)\s*\(", before):
                        self.look("screens#background", "this screen draws before super.render, and super.render draws the blurred background over it now", m.body + calls_super.start())
                break
        for m in [x for x in s.methods() if x.name == "mouseScrolled" and [p[0] for p in x.params] == ["double"] * 3]:
            last = m.params[2][1]
            part = Source(s.text[m.body:m.end + 1])
            part.calls(r"\bsuper\s*\.\s*mouseScrolled", lambda call: (call.start, call.end, "super.mouseScrolled(%s, %s, scrollX, %s)" % tuple(call.args)) if len(call.args) == 3 else None)
            s.replace(m.open + 1, m.end + 1, "double %s, double %s, double scrollX, double %s) " % (m.params[0][1], m.params[1][1], last) + part.text)
            self.done("mouseScrolled has a horizontal and a vertical value")
        boxes = [v for v, t in s.types().items() if "EditBox" in t]
        for box in boxes:
            for m in list(re.finditer(r"(?:this\s*\.\s*)?\b%s\s*\.\s*tick\s*\(\s*\)\s*;" % box, s.code))[:1]:
                s.drop_lines(m.start(), m.end())
                self.done("EditBox.tick() does not exist any more, taken out")
        for m in re.finditer(r"\bnew\s+(ImageButton|Checkbox)\s*\(", s.code):
            self.look("screens#widgets", m.group(1) + " is made differently now", m.start())
        for m in re.finditer(r"\b(?:WIDGETS_LOCATION|GUI_ICONS_LOCATION|BACKGROUND_LOCATION)\b", s.code):
            self.look("screens#sprites", "this vanilla texture was cut into single sprites: blitSprite", m.start())

    def overlays(self):
        s = self.s
        table = self.rules["overlays"]
        n = s.sub(r"\bVanillaGuiOverlay\s*\.\s*(\w+)\s*(?:\.\s*id\s*\(\s*\)|\.\s*type\s*\(\s*\))", lambda m: "VanillaGuiLayers." + table[m.group(1)] if m.group(1) in table else None)
        types = s.types()

        def register(call):
            at = {"registerAbove": 1, "registerBelow": 1, "registerAboveAll": 0, "registerBelowAll": 0}[call.match.group(1)]
            receiver = s.text[s.receiver(call.start):call.start].strip()
            if "RegisterGuiOverlaysEvent" not in types.get(receiver, set()) or len(call.args) <= at or not call.args[at].startswith('"'):
                return None
            a, b = call.spans[at]
            return a, b, (" " if at else "") + 'ResourceLocation.fromNamespaceAndPath(%s, %s)' % (self.mod.mod_id_code, call.args[at])
        k = s.calls(r"\.\s*(registerAbove|registerBelow|registerAboveAll|registerBelowAll)", register)
        if k:
            s.add_import("net.minecraft.resources.ResourceLocation")
            if "." in (self.mod.mod_id_code or ""):
                s.add_import(self.mod.main[0])
        # IGuiOverlay X = (gui, graphics, partialTick, width, height) -> { ... }
        while True:
            m = re.search(r"\bIGuiOverlay\s+(\w+)\s*=\s*\(\s*(?:\w+\s+)?(\w+)\s*,\s*(?:\w+\s+)?(\w+)\s*,\s*(?:\w+\s+)?(\w+)\s*,\s*(?:\w+\s+)?(\w+)\s*,\s*(?:\w+\s+)?(\w+)\s*\)\s*->\s*\{", s.code)
            if not m:
                break
            name, gui, graphics, tick, width, height = m.groups()
            open_at = m.end() - 1
            body = Source(s.text[open_at + 1:s.closing(open_at)])
            body.sub(r"\b%s\s*\.\s*shouldDrawSurvivalElements\s*\(\s*\)" % gui, "(Minecraft.getInstance().gameMode.canHurtPlayer() && Minecraft.getInstance().getCameraEntity() instanceof Player)")
            body.sub(r"\b%s\s*\.\s*setupOverlayRenderState\s*\([^;]*\)\s*;[ \t]*\n?" % gui, "")
            if "instanceof Player" in body.code:
                s_player = True
            else:
                s_player = False
            front = ""
            if re.search(r"\b%s\b" % gui, body.code):
                front += "\n        Gui %s = Minecraft.getInstance().gui;" % gui
            for value, code in ((width, graphics + ".guiWidth()"), (height, graphics + ".guiHeight()")):
                if re.search(r"\b%s\b" % value, body.code):
                    front += "\n        int %s = %s;" % (value, code)
            if re.search(r"\b%s\b" % tick, body.code):
                front += "\n        float %s = deltaTracker.getGameTimeDeltaPartialTick(false);" % tick
            s.replace(m.start(), s.closing(open_at), "LayeredDraw.Layer %s = (%s, deltaTracker) -> {%s%s" % (name, graphics, front, body.text))
            s.add_import("net.minecraft.client.gui.LayeredDraw")
            if "Gui " in front:
                s.add_import("net.minecraft.client.gui.Gui")
            if "Minecraft." in s.code:
                s.add_import("net.minecraft.client.Minecraft")
            if s_player:
                s.add_import("net.minecraft.world.entity.player.Player")
            n += 1
        self.done("HUD overlays are GUI layers", n + k)
        for m in re.finditer(r"\bimplements\s+IGuiOverlay\b", s.code):
            self.look("screens#hud", "IGuiOverlay is LayeredDraw.Layer: render(GuiGraphics, DeltaTracker)", m.start())

    # --- registries ----------------------------------------------------------------------------------------------------------
    def registries(self):
        s, rules = self.s, self.rules
        regs, keys = rules["registries"], rules["registry_keys"]
        types = s.types()

        def field(name):
            r = regs.get(name)
            if not r or not r["field"]:
                return None
            s_add.add("net.minecraft.core.registries.BuiltInRegistries" if r["field"].startswith("Built") else NEO + "registries.NeoForgeRegistries")
            return r["field"]
        s_add = set()
        n = s.sub(r"\b(?:ForgeRegistries\s*\.\s*)?Keys\s*\.\s*([A-Z_]+)\b" if "ForgeRegistries" in s.code else r"\bForgeRegistries\s*\.\s*Keys\s*\.\s*([A-Z_]+)\b",
                  lambda m: (s_add.add("net.minecraft.core.registries.Registries" if keys[m.group(1)].startswith("Registries") else NEO + "registries.NeoForgeRegistries"), keys[m.group(1)])[1] if m.group(1) in keys else None)
        for old, new in (("getValue", "get"), ("getValues", "stream().toList"), ("getEntries", "entrySet"), ("getKeys", "keySet"), ("getCodec", "byNameCodec"), ("getDelegateOrThrow", "wrapAsHolder")):
            n += s.sub(r"\bForgeRegistries\s*\.\s*([A-Z_]+)(\s*\.\s*get\s*\(\s*\))?(\s*\.\s*)%s\s*\(" % old, lambda m: (field(m.group(1)) + s.text[m.start(3):m.end(3)] + new + "(") if field(m.group(1)) else None)
        # tags().getTag(KEY): the vanilla registry hands out the holders of a tag
        n += s.sub(r"\bForgeRegistries\s*\.\s*([A-Z_]+)\s*\.\s*tags\s*\(\s*\)", lambda m: None)
        for m in re.finditer(r"\bForgeRegistries\s*\.\s*[A-Z_]+\s*\.\s*tags\s*\(\s*\)", s.code):
            self.look("registries#tags", "tags of a registry: BuiltInRegistries.X.getTag(KEY)", m.start())
        n += s.sub(r"\bForgeRegistries\s*\.\s*([A-Z_]+)\b(?!\s*\.\s*(?:tags|get)\s*\()", lambda m: field(m.group(1)))
        n += s.sub(r"\bForgeRegistries\s*\.\s*([A-Z_]+)\s*\.\s*get\s*\(\s*\)", lambda m: field(m.group(1)))
        for x in sorted(s_add):
            s.add_import(x)
        self.done("ForgeRegistries is BuiltInRegistries", n)
        for m in re.finditer(r"\bForgeRegistries\s*\.\s*(ENCHANTMENTS|PAINTING_VARIANTS|BIOMES)\b", s.code):
            self.look("enchantments" if m.group(1) == "ENCHANTMENTS" else "registries#data-registries", m.group(1).lower() + " are data (JSON) now, not registered from code", m.start())
        s.sub(r"(DeferredRegister\s*<\s*)Codec(\s*<)", r"\1MapCodec\2")
        # RegistryObject<T> becomes DeferredHolder<R, T>
        count = 0
        while True:
            m = re.search(r"\bRegistryObject\s*<", s.code)
            if not m:
                break
            depth, i = 0, m.end() - 1
            while i < len(s.code):
                depth += {"<": 1, ">": -1}.get(s.code[i], 0)
                i += 1
                if depth == 0:
                    break
            inner = s.text[m.end():i - 1].strip()
            after = re.match(r"\s+(\w+)\s*=\s*([\w.]+)\s*\.\s*register\s*\(", s.code[i:])
            kind = self.mod.registers.get(after.group(2)) if after else None
            if kind is None and guess_registry(inner) == inner:
                kind = inner
            if kind is None:
                holder = s.method_at(m.start()) or next((x for x in s.methods() if x.start <= m.start() <= (x.end or 0)), None)
                if holder and holder.body is not None:
                    inside = re.search(r"\b([\w.]+)\s*\.\s*register\s*\(", s.code[holder.body:holder.end])
                    kind = self.mod.registers.get(inside.group(1)) if inside else None
            kind = kind or guess_registry(inner)
            if kind is None and inner in ("?", "T"):
                kind = "?"
            if kind is None:
                s.replace(m.start(), i, "\x02" + s.text[m.start() + 1:i])                  # leave it, say so below
                self.look("registries#registryobject", "which registry is this RegistryObject from? DeferredHolder<REGISTRY TYPE, THING>", m.start())
                continue
            if kind.startswith("Codec<"):
                kind = "Map" + kind
            if inner.startswith("Codec<") and kind.startswith("MapCodec"):
                inner = "Map" + inner
            if inner == kind.replace("<?>", "") + "<?>" or inner.startswith("? extends"):
                pass
            s.replace(m.start(), i, "DeferredHolder<%s, %s>" % (kind, inner))
            count += 1
        s.text = s.text.replace("\x02", "R")
        if count:
            s.add_import(NEO + "registries.DeferredHolder")
            self.done("RegistryObject is DeferredHolder", count)
        s.sub(r"\bRegistryObject\s*::\s*get\b", "DeferredHolder::get")
        s.sub(r"\bRegistryObject\s*::\s*isPresent\b", "DeferredHolder::isBound")
        s.sub(r"(\b[A-Z][A-Z0-9_]+)\s*\.\s*isPresent\s*\(\s*\)", lambda m: m.group(1) + ".isBound()" if m.group(1) in self.mod.objects else None)
        s.sub(r"\b((?:\w+\s*\.\s*)?([A-Z][A-Z0-9_]+))\s*\.\s*getHolder\s*\(\s*\)\s*\.\s*(?:get|orElseThrow)\s*\(\s*\)", lambda m: m.group(1) if m.group(2) in self.mod.objects else None)

    def resource_locations(self):
        s = self.s

        def change(call):
            if len(call.args) == 1:
                return call.start, call.end, "ResourceLocation.parse(%s)" % call.args[0]
            if len(call.args) == 2:
                if call.args[0] == '"minecraft"':
                    return call.start, call.end, "ResourceLocation.withDefaultNamespace(%s)" % call.args[1]
                return call.start, call.end, "ResourceLocation.fromNamespaceAndPath(%s, %s)" % tuple(call.args)
            return None
        n = s.calls(r"\bnew\s+ResourceLocation", change)
        n += s.sub(r"\bResourceLocation\s*::\s*new\b", "ResourceLocation::parse")
        self.done("new ResourceLocation(...) is parse or fromNamespaceAndPath", n)

    # --- block entities, SavedData, INBTSerializable: everything that is saved gets the registries -------------------------------
    def with_registries(self, text, var, name):
        """Calls inside a save or load method that want the registries now."""
        part = Source(text)
        types = self.s.types()
        part.calls(r"\.\s*serializeNBT", lambda c: (c.open + 1, c.close, name) if not c.args else None)
        part.calls(r"\.\s*deserializeNBT", lambda c: (c.open + 1, c.close, name + ", " + c.args[0]) if len(c.args) == 1 else None)
        part.calls(r"\bContainerHelper\s*\.\s*(?:saveAllItems|loadAllItems)", lambda c: (c.close, c.close, ", " + name) if len(c.args) in (2, 3) and c.args[-1] != name else None)
        part.calls(r"\bItemStack\s*\.\s*of", lambda c: (c.start, c.end, "ItemStack.parseOptional(%s, %s)" % (name, c.args[0])) if len(c.args) == 1 else None)

        def save(c):
            at = part.receiver(c.start)
            who = part.text[at:c.start].strip()
            if len(c.args) == 1 and self.is_stack(who, types):
                return (c.open + 1, c.close, name) if re.fullmatch(r"new\s+CompoundTag\s*\(\s*\)", c.args[0]) else None
            return None
        changed = part.calls(r"\.\s*save", save)
        if changed:
            part.sub(r"(\.\s*)save(\(%s\))" % name, r"\1saveOptional\2")
        part.sub(r"\b(saveWithoutMetadata|saveWithFullMetadata|saveWithId)\s*\(\s*\)", r"\1(%s)" % name)
        part.calls(r"\bComponent\s*\.\s*Serializer\s*\.\s*(?:toJson|fromJson)", lambda c: (c.close, c.close, ", " + name) if len(c.args) == 1 else None)
        return part.text

    def block_entities(self):
        s = self.s
        count = 0
        for c in s.classes():
            body = s.code[c.open:c.end]
            entity = (c.extends or "").endswith("BlockEntity") or self.mod.is_a(c.name, "BlockEntity") or re.search(r"\bvoid\s+saveAdditional\s*\(\s*(?:@\w+\s+)*(?:final\s+)?CompoundTag\s+\w+\s*\)", body)
            if not entity:
                continue
            for old, new, extra in (("load", "loadAdditional", 1), ("saveAdditional", "saveAdditional", 1), ("getUpdateTag", "getUpdateTag", 0), ("handleUpdateTag", "handleUpdateTag", 1), ("onDataPacket", "onDataPacket", 2)):
                c = next(x for x in s.classes() if x.name == c.name)
                m = next((x for x in s.methods() if x.name == old and x.body is not None and c.open < x.start < c.end and len(x.params) == extra and (old != "load" or x.params[0][0] == "CompoundTag")), None)
                if not m:
                    continue
                name = "registries"
                text = self.with_registries(s.text[m.body:m.end + 1], m.params[0][1] if m.params else "", name)
                part = Source(text)
                part.calls(r"\bsuper\s*\.\s*" + old, lambda k: (k.start, k.end, "super.%s(%s)" % (new, ", ".join(k.args + [name]))) if len(k.args) == extra else None)
                if old == "handleUpdateTag":
                    part.calls(r"(?<!\.)\bload", lambda k: (k.start, k.end, "loadWithComponents(%s, %s)" % (k.args[0], name)) if len(k.args) == 1 else None)
                if old == "getUpdateTag":
                    part.calls(r"(?<!\.)\bsaveAdditional", lambda k: (k.start, k.end, "saveAdditional(%s, %s)" % (k.args[0], name)) if len(k.args) == 1 else None)
                head = s.text[m.start:m.name_at]
                if old == "load":
                    head = re.sub(r"\bpublic\b", "protected", head)
                params = s.text[m.open + 1:m.close].strip()
                s.replace(m.start, m.end + 1, head + new + "(" + (params + ", " if params else "") + "HolderLookup.Provider " + name + ") " + part.text)
                count += 1
        for m in [x for x in s.methods() if x.name in ("serializeNBT", "deserializeNBT") and x.body is not None and len(x.params) == (0 if x.name == "serializeNBT" else 1)]:
            pass
        while True:
            m = next((x for x in s.methods() if x.name in ("serializeNBT", "deserializeNBT") and x.body is not None and not any("HolderLookup" in t for t, _ in x.params)), None)
            if not m:
                break
            params = s.text[m.open + 1:m.close].strip()
            text = self.with_registries(s.text[m.body:m.end + 1], "", "registries")
            s.replace(m.open + 1, m.end + 1, "HolderLookup.Provider registries" + (", " + params if params else "") + ") " + text)
            count += 1
        if count:
            s.add_import(LOOKUP)
            self.done("save and load methods get the registries", count)

    def saved_data(self):
        s = self.s
        count = 0
        for c in s.classes():
            if c.extends != "SavedData":
                continue
            m = next((x for x in s.methods() if x.name == "save" and x.body is not None and c.open < x.start < c.end and [t for t, _ in x.params] == ["CompoundTag"]), None)
            if m:
                text = self.with_registries(s.text[m.body:m.end + 1], m.params[0][1], "registries")
                s.replace(m.close, m.end + 1, ", HolderLookup.Provider registries) " + text)
                s.add_import(LOOKUP)
                count += 1

        def factory(call):
            if len(call.args) != 3:
                return None
            load, make, name = call.args
            ref = re.fullmatch(r"([\w.]+)::(\w+)", load)
            lam = re.match(r"\(?\s*(?:CompoundTag\s+)?(\w+)\s*\)?\s*->\s*(.*)$", load, re.S)
            if ref:
                code = "(tag, registries) -> %s" % ("new %s(tag)" % ref.group(1) if ref.group(2) == "new" else "%s.%s(tag)" % ref.groups())
            elif lam:
                code = "(%s, registries) -> %s" % lam.groups()
            else:
                return None
            return call.open + 1, call.close, "new SavedData.Factory<>(%s, %s), %s" % (make, code, name)
        n = s.calls(r"\.\s*computeIfAbsent", lambda call: factory(call) if "getDataStorage" in s.code[max(0, call.start - 60):call.start] else None)
        if n:
            s.add_import("net.minecraft.world.level.saveddata.SavedData")
        self.done("SavedData with a factory and the registries", n + count)

    # --- blocks --------------------------------------------------------------------------------------------------------------
    def blocks(self):
        s = self.s
        need = set(self.rules["codec_blocks"])
        for c in list(s.classes()):
            base = c.extends
            if base not in need or c.kind != "class":
                continue
            c = next(x for x in s.classes() if x.name == c.name)
            if re.search(r"\babstract\s+(?:static\s+)?$", s.code[max(0, c.start - 30):c.start]) or re.search(r"\bcodec\s*\(\s*\)", s.code[c.open:c.end]):
                continue
            ctors = [m for m in s.methods() if m.name == c.name and not m.type and m.body is not None]
            if any(len(m.params) == 1 and m.params[0][0].endswith("Properties") for m in ctors):
                make = c.name + "::new"
            elif any(not m.params for m in ctors) or not ctors:
                make = "properties -> new %s()" % c.name
            else:
                self.look("blocks#codec", "%s needs codec(); its constructor takes more than the properties, so write the codec by hand" % c.name, c.start)
                continue
            s.replace(c.open + 1, c.open + 1, "\n    public static final MapCodec<%s> CODEC = simpleCodec(%s);\n" % (c.name, make))
            c = next(x for x in s.classes() if x.name == c.name)
            first = next((m for m in s.methods() if c.open < m.start < c.end and m.name != c.name), None)
            at = first.start if first else c.end
            s.replace(at, at, "@Override\n    protected MapCodec<%s> codec() {\n        return CODEC;\n    }\n\n    " % c.name)
            s.add_import("com.mojang.serialization.MapCodec")
            self.done("codec() for block classes that must have one")
        for m in [x for x in s.methods() if x.name == "use" and x.type == "InteractionResult" and x.body is not None and len(x.params) == 6][:1]:
            hand = m.params[4][1]
            body = s.code[m.body:m.end]
            inside = re.sub(r"\bsuper\s*\.\s*use\s*\([^;]*\)", "", body)
            if re.search(r"\b%s\b" % hand, inside):
                self.look("blocks#use", "use() looks at the item in the hand: useItemOn for that part, useWithoutItem for the rest", m.start)
                continue
            part = Source(s.text[m.body:m.end + 1])
            part.calls(r"\bsuper\s*\.\s*use", lambda k: (k.start, k.end, "super.useWithoutItem(%s)" % ", ".join(k.args[:4] + k.args[5:])) if len(k.args) == 6 else None)
            keep = [p.strip() for p in (s.text[a:b] for a, b in s.split(m.open + 1, m.close))]
            s.replace(m.start, m.end + 1, re.sub(r"\bpublic\b", "protected", s.text[m.start:m.name_at]) + "useWithoutItem(" + ", ".join(keep[:4] + keep[5:]) + ") " + part.text)
            self.done("Block.use without the hand is useWithoutItem")
        for m in [x for x in s.methods() if x.name == "isPathfindable" and len(x.params) == 4 and x.body is not None][:1]:
            if not re.search(r"\b(?:%s|%s)\b" % (m.params[1][1], m.params[2][1]), s.code[m.body:m.end]):
                keep = [s.text[a:b].strip() for a, b in s.split(m.open + 1, m.close)]
                s.replace(m.open + 1, m.close, ", ".join([keep[0], keep[3]]))
                self.done("isPathfindable without level and position")
        for m in [x for x in s.methods() if x.name == "getCloneItemStack" and [t for t, _ in x.params] == ["BlockGetter", "BlockPos", "BlockState"]][:1]:
            s.replace(m.open + 1, m.close, "LevelReader %s, BlockPos %s, BlockState %s" % tuple(n for _, n in m.params))
            s.add_import("net.minecraft.world.level.LevelReader")
            self.done("getCloneItemStack gets a LevelReader")
        for m in [x for x in s.methods() if x.name == "playerWillDestroy" and x.type == "void"][:1]:
            sup = re.search(r"\bsuper\s*\.\s*playerWillDestroy\s*\([^;]*\)\s*;", s.code[m.body:m.end])
            if sup and not re.search(r"\breturn\b", s.code[m.body:m.end]) and not s.code[m.body + sup.end():m.end].strip():
                s.replace(m.body + sup.start(), m.body + sup.start(), "return ")
                s.replace(m.type_at, m.type_at + 4, "BlockState")
                self.done("playerWillDestroy returns the state")
            else:
                self.look("blocks#small", "playerWillDestroy returns the BlockState now: return super.playerWillDestroy(...)", m.start)
        swap = {"DropExperienceBlock": (2, lambda a: [a[1], a[0]]), "DoorBlock": (2, lambda a: [a[1], a[0]]), "TrapDoorBlock": (2, lambda a: [a[1], a[0]]), "FenceGateBlock": (2, lambda a: [a[1], a[0]]),
                "StandingSignBlock": (2, lambda a: [a[1], a[0]]), "WallSignBlock": (2, lambda a: [a[1], a[0]]), "CeilingHangingSignBlock": (2, lambda a: [a[1], a[0]]), "WallHangingSignBlock": (2, lambda a: [a[1], a[0]]),
                "ButtonBlock": (4, lambda a: [a[1], a[2], a[0]]), "PressurePlateBlock": (3, lambda a: [a[2], a[1]]), "WeightedPressurePlateBlock": (3, lambda a: [a[0], a[2], a[1]])}
        n = 0
        for name, (size, order) in swap.items():
            def turn(call):
                props = {"ButtonBlock": 0, "PressurePlateBlock": 1, "WeightedPressurePlateBlock": 1}.get(name, 0)
                if len(call.args) == size and ("Properties" in call.args[props] or re.fullmatch(r"\w*[pP]ropert\w*", call.args[props])):
                    return call.open + 1, call.close, ", ".join(order(call.args))
                return None
            n += s.calls(r"\bnew\s+" + name, turn)
            if any(c.extends == name for c in s.classes()):
                n += s.calls(r"\bsuper", turn)
        s.calls(r"\bnew\s+DropExperienceBlock", lambda call: (call.open + 1, call.close, "ConstantInt.of(0), " + call.args[0]) if len(call.args) == 1 else None)
        if re.search(r"ConstantInt\.of\(0\)", s.code):
            s.add_import("net.minecraft.util.valueproviders.ConstantInt")
        n += s.calls(r"\bnew\s+StairBlock", lambda call: (call.spans[0][0], call.spans[0][1], re.sub(r"^\(\s*\)\s*->\s*", "", call.args[0])) if len(call.args) == 2 and re.match(r"\(\s*\)\s*->\s*[^{]", call.args[0]) else None)
        self.done("block constructors with the arguments in the new order", n)
        self.done("Properties.copy is ofLegacyCopy", s.sub(r"(\bProperties\s*\.\s*)copy(\s*\()", r"\1ofLegacyCopy\2"))

    # --- items ---------------------------------------------------------------------------------------------------------------
    def items(self):
        s = self.s
        kinds = "SwordItem|PickaxeItem|AxeItem|ShovelItem|HoeItem|DiggerItem"

        def attributes(name, a):
            tier, damage, speed, props = a
            call = "%s.createAttributes(%s, %s, %s)" % (name, tier, damage, speed)
            return "%s, %s.attributes(%s)" % (tier, props, call)

        def new(call):
            return (call.open + 1, call.close, attributes(call.match.group(1), call.args)) if len(call.args) == 4 else None
        n = s.calls(r"\bnew\s+(%s)" % kinds, new)
        for c in s.classes():
            if c.extends and re.fullmatch(kinds, c.extends):
                def sup(call, base=c.extends, cc=c):
                    if len(call.args) != 4:
                        return None
                    if call.args[0].startswith("new "):
                        self.look("items#tiers", "the tier is written inside super(...), and it is needed twice now: give it a constant of its own, then super(TIER, properties.attributes(%s.createAttributes(TIER, damage, speed)))" % base, call.start)
                        return None
                    return call.open + 1, call.close, attributes(base, call.args)
                n += s.calls(r"\bsuper", sup)
        self.done("tools take their damage and speed through attributes", n)

        levels = {"0": "WOODEN", "1": "STONE", "2": "IRON", "3": "DIAMOND", "4": "NETHERITE"}

        def tier(call):
            if len(call.args) != 7 or call.args[0] not in levels:
                return None
            level = levels[call.args[0]]
            usual = {"0": "wood", "1": "STONE", "2": "IRON", "3": "DIAMOND", "4": "netherite"}[call.args[0]]
            if usual not in call.args[5]:
                self.look("items#tiers", "this tier had a tag of its own (%s): make an incorrect_for_..._tool tag that says what it can not mine" % call.args[5], call.start)
            return call.start, call.end, "new SimpleTier(%s)" % ", ".join(["BlockTags.INCORRECT_FOR_%s_TOOL" % level] + call.args[1:5] + call.args[6:])
        n = s.calls(r"\bnew\s+ForgeTier", tier)
        if n:
            s.add_import(NEO + "common.SimpleTier")
            s.add_import("net.minecraft.tags.BlockTags")
        for m in [x for x in s.methods() if x.name == "getLevel" and x.type == "int" and not x.params and x.body is not None]:
            value = re.fullmatch(r"\{\s*return\s+(\d)\s*;\s*\}", s.code[m.body:m.end + 1])
            if value and value.group(1) in levels and re.search(r"\bTier\b", s.code):
                s.replace(m.type_at, m.end + 1, "TagKey<Block> getIncorrectBlocksForDrops() {\n            return BlockTags.INCORRECT_FOR_%s_TOOL;\n        }" % levels[value.group(1)])
                for x in ("net.minecraft.tags.BlockTags", "net.minecraft.tags.TagKey", "net.minecraft.world.level.block.Block"):
                    s.add_import(x)
                n += 1
                break
        self.done("tool tiers say what they can not mine", n)
        for m in [x for x in s.methods() if x.name == "getUseDuration" and [t for t, _ in x.params] == ["ItemStack"]][:1]:
            s.replace(m.close, m.close, ", LivingEntity entity")
            if m.body is not None:
                m = next(x for x in s.methods() if x.name == "getUseDuration")
                part = Source(s.text[m.body:m.end + 1])
                part.calls(r"\bsuper\s*\.\s*getUseDuration", lambda k: (k.close, k.close, ", entity") if len(k.args) == 1 else None)
                s.replace(m.body, m.end + 1, part.text)
            s.add_import("net.minecraft.world.entity.LivingEntity")
            self.done("getUseDuration knows the user")
        while True:
            m = next((x for x in s.methods() if x.name == "appendHoverText" and len(x.params) == 4 and x.params[1][0] in ("Level", "BlockGetter")), None)
            if not m:
                break
            old = m.params[1][1]
            a, b = s.split(m.open + 1, m.close)[1]
            part = Source(s.text[m.body:m.end + 1]) if m.body is not None else None
            if part:
                part.calls(r"\bsuper\s*\.\s*appendHoverText", lambda k: (k.spans[1][0], k.spans[1][1], " context") if len(k.args) == 4 else None)
                if re.search(r"\b%s\b" % old, part.code):
                    self.look("items#tooltips", "the tooltip has no level any more: context.registries() and context.tickRate() are there, or ask the client", m.start)
                s.replace(m.body, m.end + 1, part.text)
            s.replace(a, b, " Item.TooltipContext context")
            s.add_import("net.minecraft.world.item.Item")
            self.done("tooltips get Item.TooltipContext")
        n = s.sub(r"\.\s*saturationMod\s*\(", ".saturationModifier(") + s.sub(r"\.\s*alwaysEat\s*\(\s*\)", ".alwaysEdible()")
        k = s.sub(r"(?<=[)\w])(\s*)\.\s*meat\s*\(\s*\)", r"\1") if "FoodProperties" in s.code else 0
        if k:
            self.look("items#food", "food for wolves is the item tag minecraft:wolf_food now, .meat() was taken out here", s.code.find("FoodProperties"))
        self.done("food properties", n + k)

        def breaks(call):
            m = re.match(r"\(?\s*(?:\w+\s+)?(\w+)\s*\)?\s*->\s*\{?\s*\1\s*\.\s*broadcastBreakEvent\s*\((.*)\)\s*;?\s*\}?$", call.args[-1], re.S) if len(call.args) == 3 else None
            if not m:
                return None
            slot = m.group(2).strip()
            if "EquipmentSlot" not in slot:
                slot = "LivingEntity.getSlotForHand(%s)" % slot
            return call.open + 1, call.close, ", ".join(call.args[:2] + [slot])
        n = s.calls(r"\.\s*hurtAndBreak", breaks)
        if "LivingEntity.getSlotForHand" in s.code:
            s.add_import("net.minecraft.world.entity.LivingEntity")
        self.done("hurtAndBreak names the slot", n)
        for m in re.finditer(r"\bimplements\s+(?:\w+\s*,\s*)*ArmorMaterial\b", s.code):
            self.look("items#armor", "ArmorMaterial is a record in a registry now, not an interface", m.start())
        for m in re.finditer(r"\binitializeClient\s*\(", s.code):
            self.look("rendering#item-extensions", "initializeClient is gone: RegisterClientExtensionsEvent on the mod bus", m.start())

    def is_stack(self, expression, types):
        e = expression.strip()
        while e.startswith("(") and e.endswith(")") and Source(e).closing(0) == len(e) - 1:
            e = e[1:-1].strip()
        if re.fullmatch(r"(?:this\s*\.\s*)?\w+", e):
            return "ItemStack" in types.get(e.split(".")[-1].strip(), set())
        if re.match(r"new\s+ItemStack\b", e) or "ItemStack.EMPTY" in e:
            return True
        last = re.search(r"\.\s*(\w+)\s*\([^()]*(?:\([^()]*(?:\([^()]*\)[^()]*)*\)[^()]*)*\)$", e)
        if last and last.group(1) in STACK_CALLS:
            return True
        if last and last.group(1) == "copy":
            return self.is_stack(e[:last.start()], types)
        return False

    def stack_data(self):
        """NBT on items. Reading and single writes are certain. A tag that is kept in a variable and written to later is not."""
        s = self.s
        if not re.search(r"\b(?:getOrCreateTag|getTag|hasTag|setTag|removeTagKey)\s*\(", s.code):
            return
        types = s.types()
        writes = r"put\w*|remove|merge"
        count = [0]

        def write(m):
            at = s.receiver(m.start())
            who = s.text[at:m.start()].strip()
            if not self.is_stack(who, types):
                return None
            open_at = m.end() - 1
            close = s.closing(open_at)
            tail = re.match(r"\s*;", s.code[close + 1:])
            span = s.statement(at)
            if not tail or not span or span[0] != at:
                return None
            args = [s.text[a:b].strip() for a, b in s.split(open_at + 1, close)]
            simple = all(re.fullmatch(r'"[^"]*"|-?[\d.]+[dDfFlL]?|true|false|[A-Z][A-Z0-9_]*|(?:[A-Z]\w*\.)+[A-Z][A-Z0-9_]*', a) for a in args)
            if simple:
                code = "CustomData.update(%s, %s, tag -> tag.%s(%s));" % (CUSTOM, who, m.group(1), ", ".join(args))
            else:
                key = re.sub(r"\W", "", args[0].strip('"').split(".")[-1].lower().title().replace("_", ""))
                if re.fullmatch(r'"\w+"', args[0]):
                    key = args[0][1].upper() + args[0][2:-1]
                base = "new" + (key or "Value")
                names = [base if i == len(args) - 1 else "keyOf" + base for i in range(len(args))]
                while any(re.search(r"\b%s\b" % n, s.code) for n in names):
                    names = [n + "2" for n in names]
                lines, use = [], []
                for a, n in zip(args, names):
                    if re.fullmatch(r'"[^"]*"|(?:\w+\.)*[A-Z][A-Z0-9_]*', a):
                        use.append(a)
                    else:
                        lines.append("var %s = %s;" % (n, a))
                        use.append(n)
                last = "CustomData.update(%s, %s, tag -> tag.%s(%s));" % (CUSTOM, who, m.group(1), ", ".join(use))
                begin = s.text.rfind("\n", 0, at) + 1
                if s.text[begin:at].strip():
                    code = "{\n%s\x03    %s\n\x03}" % ("".join("\x03    " + x + "\n" for x in lines), last)
                else:
                    code = "".join(x + "\n\x03" for x in lines) + last
            line = s.text[s.text.rfind("\n", 0, at) + 1:at]
            indent = line if not line.strip() else "        "
            if line.strip():
                indent = re.match(r"\s*", line).group(0)
            count[0] += 1
            return at, close + 1 + tail.end(), code.replace("\x03", indent)
        pos = 0
        rx = re.compile(r"\.\s*(?:getOrCreateTag|getTag)\s*\(\s*\)\s*\.\s*(%s)\s*\(" % writes)
        while True:
            m = rx.search(s.code, pos)
            if not m:
                break
            put = write(m)
            pos = m.end()
            if put:
                s.replace(*put)
                pos = put[0] + len(put[2])

        read = "%s.getOrDefault(" + CUSTOM + ", CustomData.EMPTY).copyTag()"
        pos = 0
        rx = re.compile(r"\.\s*(?:getOrCreateTag|getTag)\s*\(\s*\)(?=\s*\.\s*(?:get\w*|contains|hasUUID|copy|isEmpty|size)\s*\()")
        while True:
            m = rx.search(s.code, pos)
            if not m:
                break
            at = s.receiver(m.start())
            who = s.text[at:m.start()].strip()
            nested = re.match(r"\s*\.\s*get(?:Compound|List)\s*\([^)]*\)\s*\.\s*(?:%s|add|set)\s*\(" % writes, s.code[m.end():])
            pos = m.end()
            if self.is_stack(who, types) and not nested:
                code = read % who
                s.replace(at, m.end(), code)
                pos = at + len(code)
                count[0] += 1

        def has(m):
            at = s.receiver(m.start())
            who = s.text[at:m.start()].strip()
            return who if self.is_stack(who, types) else None
        for pattern, code in ((r"\.\s*hasTag\s*\(\s*\)", ".has(" + CUSTOM + ")"),):
            def one(m):
                if has(m) is None:
                    return None
                count[0] += 1
                return code
            s.sub(pattern, one)

        count[0] += self.kept_tags(types, read)

        def set_tag(call):
            at = s.receiver(call.start)
            if len(call.args) != 1 or not self.is_stack(s.text[at:call.start], types):
                return None
            count[0] += 1
            who = s.text[at:call.start].strip()
            if call.args[0] == "null":
                return at, call.end, "%s.remove(%s)" % (who, CUSTOM)
            return at, call.end, "CustomData.set(%s, %s, %s)" % (CUSTOM, who, call.args[0])
        s.calls(r"\.\s*setTag", set_tag)
        if count[0]:
            s.add_import(CUSTOM_DATA)
            s.add_import(COMPONENTS)
            self.done("NBT on items: read and written through CUSTOM_DATA", count[0])
        for m in re.finditer(r"\.\s*(getOrCreateTag|getTag|hasTag|removeTagKey|getOrCreateTagElement|getTagElement)\s*\(", s.code):
            who = s.text[s.receiver(m.start()):m.start()].strip()
            if m.group(1) == "getOrCreateTag" or self.is_stack(who, types):
                self.look("item-data#kept-tag", "an item's tag is kept and changed later: read a copy, change it, put it back with CustomData.set", m.start())

    def kept_tags(self, types, read):
        """CompoundTag tag = stack.getOrCreateTag(); with writes in the same block: a copy that is put back after the last write."""
        s, n, pos = self.s, 0, 0
        rx = re.compile(r"\b(?:final\s+)?CompoundTag\s+(\w+)\s*=\s*")
        while True:
            m = rx.search(s.code, pos)
            if not m:
                return n
            pos = m.end()
            stop = s.code.find(";", m.end())
            get = re.search(r"\.\s*getOrCreateTag\s*\(\s*\)\s*$", s.code[m.end():stop])
            who = s.text[m.end():m.end() + get.start()].strip() if get else ""
            if not get or not self.is_stack(who, types) or not re.fullmatch(r"\w+", who):
                continue
            tag, depth, i = m.group(1), 0, stop + 1
            while i < len(s.code) and depth >= 0:                       # to the end of the block
                depth += {"{": 1, "}": -1}.get(s.code[i], 0)
                i += 1
            end = i - 1
            rest = s.code[stop + 1:end]
            writes, fine = [], True
            for w in re.finditer(r"\b%s\b" % tag, rest):
                at = stop + 1 + w.start()
                level = s.code[stop + 1:at].count("{") - s.code[stop + 1:at].count("}")
                if re.match(r"%s\s*\.\s*(?:put\w*|remove|merge)\s*\(" % tag, s.code[at:]):
                    span = s.statement(at)
                    if level or not span or span[0] != at or re.search(r"[)\w]\s*$", s.code[stop + 1:at].rstrip(" \t\n") or ";") and s.code[stop:at].rstrip()[-1] not in ";{}":
                        fine = False
                    else:
                        writes.append(span)
                elif not re.match(r"%s\s*\.\s*(?:get(?!Compound|List)\w*|contains|hasUUID|isEmpty)\s*\(" % tag, s.code[at:]):
                    fine = False                                        # handed on to somebody who may write
            if not fine or not writes or re.search(r"\breturn\b|\b%s\s*=[^=]" % who, s.code[stop + 1:writes[-1][0]]):
                continue
            last = writes[-1][1]
            line = s.text.rfind("\n", 0, m.start()) + 1
            indent = re.match(r"\s*", s.text[line:m.start()]).group(0)
            s.replace(last, last, "\n%sCustomData.set(%s, %s, %s);" % (indent, CUSTOM, who, tag))
            s.replace(m.end(), stop, read % who)
            n += 1

    def attributes(self):
        s = self.s
        n = s.sub(r"\b((?:AttributeModifier\s*\.\s*)?Operation\s*\.\s*)(ADDITION|MULTIPLY_BASE|MULTIPLY_TOTAL)\b",
                  lambda m: m.group(1) + {"ADDITION": "ADD_VALUE", "MULTIPLY_BASE": "ADD_MULTIPLIED_BASE", "MULTIPLY_TOTAL": "ADD_MULTIPLIED_TOTAL"}[m.group(2)])
        self.done("names of the attribute operations", n)
        names = {}
        for src in self.mod.sources:
            for x in re.finditer(r"\bnew\s+AttributeModifier\s*\(\s*([^;]*?)\"([^\"]+)\"", src.text):
                names.setdefault(x.group(2), set()).add(re.sub(r"\s", "", x.group(1)))

        def modifier(call):
            if len(call.args) == 4:
                key, name, amount, op = call.args
            elif len(call.args) == 3 and call.args[0].startswith('"'):
                key, (name, amount, op) = "", call.args
            else:
                return None
            for which in ("DAMAGE", "SPEED"):
                if key.endswith("BASE_ATTACK_%s_UUID" % which):
                    return call.open + 1, call.close, "%sBASE_ATTACK_%s_ID, %s, %s" % (key[:-len("BASE_ATTACK_%s_UUID" % which)] or "", which, amount, op)
            if not name.startswith('"') or len(names.get(name.strip('"'), ())) > 1:
                self.look("items#modifiers", "this modifier needs an id of its own, a ResourceLocation, in place of the UUID", call.start)
                return None
            return call.open + 1, call.close, "%s, %s, %s" % (self.plain_id(snake(name.strip('"').replace(" ", "_"))), amount, op)
        n = s.calls(r"\bnew\s+AttributeModifier", modifier)
        if n:
            s.add_import("net.minecraft.resources.ResourceLocation")
            if "." in (self.mod.mod_id_code or "") and re.search(r"\b%s\b" % re.escape(self.mod.mod_id_code), s.code):
                s.add_import(self.mod.main[0])
        self.done("attribute modifiers have an id in place of a UUID", n)
        for m in re.finditer(r"\bMultimap\s*<\s*Attribute\s*,\s*AttributeModifier\s*>\s+get(?:Default)?AttributeModifiers\s*\(", s.code):
            self.look("items#modifiers", "getAttributeModifiers(slot, stack) is getDefaultAttributeModifiers(stack) with an ItemAttributeModifiers, or Item.Properties.attributes(...)", m.start())
        # attributes that the loader had and the game has now
        table = {"ENTITY_REACH": "Attributes.ENTITY_INTERACTION_RANGE", "BLOCK_REACH": "Attributes.BLOCK_INTERACTION_RANGE", "REACH_DISTANCE": "Attributes.BLOCK_INTERACTION_RANGE", "ENTITY_GRAVITY": "Attributes.GRAVITY",
                 "STEP_HEIGHT_ADDITION": "Attributes.STEP_HEIGHT", "STEP_HEIGHT": "Attributes.STEP_HEIGHT", "SWIM_SPEED": "NeoForgeMod.SWIM_SPEED", "NAMETAG_DISTANCE": "NeoForgeMod.NAMETAG_DISTANCE"}
        n = s.sub(r"\bForgeMod\s*\.\s*(%s)\s*\.\s*get\s*\(\s*\)" % "|".join(table), lambda m: table[m.group(1)])
        if n:
            for code, name in (("Attributes.", "net.minecraft.world.entity.ai.attributes.Attributes"), ("NeoForgeMod.", NEO + "common.NeoForgeMod")):
                if code in s.code:
                    s.add_import(name)
            self.done("attributes of the loader", n)

    def plain_id(self, path):
        return "ResourceLocation.fromNamespaceAndPath(%s, \"%s\")" % (self.mod.mod_id_code or '"%s"' % self.mod.mod_id, path)

    def effects(self):
        s = self.s
        for c in s.classes():
            if not self.mod.is_a(c.name, "MobEffect", "InstantenousMobEffect"):
                continue
            path = "effect." + snake(re.sub(r"(MobEffect|Effect)$", "", c.name))

            def modifier(call):
                return (call.spans[1][0], call.spans[1][1], " " + self.plain_id(path)) if len(call.args) == 4 and call.args[1].startswith('"') else None
            n = s.calls(r"\baddAttributeModifier", modifier)
            if n:
                s.add_import("net.minecraft.resources.ResourceLocation")
                if "." in (self.mod.mod_id_code or ""):
                    s.add_import(self.mod.main[0])
            n += s.sub(r"\bisDurationEffectTick\b", "shouldApplyEffectTickThisTick")
            c = next(x for x in s.classes() if x.name == c.name)
            m = next((x for x in s.methods() if x.name == "applyEffectTick" and x.type == "void" and x.body is not None and c.open < x.start < c.end), None)
            if m:
                part = Source(s.text[m.body:m.end + 1])
                part.sub(r"\breturn\s*;", "return true;")
                stop = part.text.rstrip().rfind("}")
                text = part.text[:stop].rstrip()
                if not text.endswith("return true;") or "if" in text.split("\n")[-1]:
                    text += "\n        return true;"
                s.replace(m.body, m.end + 1, text + "\n    }")
                s.replace(m.type_at, m.type_at + 4, "boolean")
                n += 1
            self.done("mob effects", n)
        def by_type(m):
            return "%s%s.getType().is(EntityTypeTags.%s)" % ("!" if m.group(2) == "!=" else "", m.group(1), {"WATER": "AQUATIC", "ARTHROPOD": "ARTHROPOD", "UNDEAD": "UNDEAD", "ILLAGER": "ILLAGER"}[m.group(3)])
        n = s.sub(r"(\b[\w.]+(?:\(\))?)\s*\.\s*getMobType\s*\(\s*\)\s*(==|!=)\s*MobType\s*\.\s*(UNDEAD|ARTHROPOD|ILLAGER|WATER)\b", by_type)
        if n:
            s.add_import("net.minecraft.tags.EntityTypeTags")
            self.done("mob types are entity type tags", n)
        for m in re.finditer(r"\bMobType\s+getMobType\s*\(", s.code):
            self.look("entities#mob-type", "getMobType is gone: put the entity type into the tag minecraft:undead, arthropod, aquatic or illager", m.start())

    # --- entities ------------------------------------------------------------------------------------------------------------
    def entities(self):
        s = self.s
        n = 0
        while True:
            m = next((x for x in s.methods() if x.name == "defineSynchedData" and not x.params), None)
            if not m:
                break
            if m.body is not None:
                part = Source(s.text[m.body:m.end + 1])
                part.sub(r"\bsuper\s*\.\s*defineSynchedData\s*\(\s*\)", "super.defineSynchedData(builder)")
                part.sub(r"\b(?:this\s*\.\s*)?(?:entityData|getEntityData\s*\(\s*\))\s*\.\s*define\s*\(", "builder.define(")
                s.replace(m.body, m.end + 1, part.text)
            s.replace(m.open + 1, m.close, "SynchedEntityData.Builder builder")
            s.add_import("net.minecraft.network.syncher.SynchedEntityData")
            n += 1
        while True:
            m = next((x for x in s.methods() if x.name == "finalizeSpawn" and len(x.params) == 5 and x.params[4][0] == "CompoundTag" and x.body is not None), None)
            if not m:
                break
            tag = m.params[4][1]
            part = Source(s.text[m.body:m.end + 1])
            part.calls(r"\bsuper\s*\.\s*finalizeSpawn", lambda k: (k.spans[3][1], k.close, "") if len(k.args) == 5 else None)
            if re.search(r"\b%s\b" % tag, part.code):
                self.look("entities#spawn", "finalizeSpawn has no tag any more", m.start)
            spans = s.split(m.open + 1, m.close)
            s.replace(m.body, m.end + 1, part.text)
            s.replace(spans[3][1], m.close, "")
            n += 1
        self.done("entity methods with the new parameters", n)
        n = s.sub(r"\bSpawnPlacements\s*\.\s*Type\s*\.\s*(ON_GROUND|IN_WATER|IN_LAVA|NO_RESTRICTIONS)\b", r"SpawnPlacementTypes.\1")
        if n:
            s.add_import("net.minecraft.world.entity.SpawnPlacementTypes")
        self.done("spawn placement types", n)
        if re.search(r"\bextends\s+(?:Throwable\w*|Thrown\w*|AbstractArrow|Arrow)\b", s.code):
            self.done("gravity of a projectile", s.sub(r"\bprotected\s+float\s+getGravity\s*\(\s*\)", "protected double getDefaultGravity()"))
        self.done("setSecondsOnFire is igniteForSeconds", s.sub(r"\.\s*setSecondsOnFire\s*\(", ".igniteForSeconds("))
        for pattern, guide, text in (
                (r"\bfloat\s+getStandingEyeHeight\s*\(", "entities#size", "the eye height is set on EntityType.Builder now: .eyeHeight(...)"),
                (r"\bsetMaxUpStep\s*\(", "entities#size", "the step height is an attribute now: .add(Attributes.STEP_HEIGHT, 1.0) in the attributes of the entity"),
                (r"\bIEntityAdditionalSpawnData\b(?!\s*;)", "entities#spawn", "extra spawn data: IEntityWithComplexSpawn"),
                (r"\bvoid\s+dropCustomDeathLoot\s*\(\s*DamageSource\b", "entities#small", "dropCustomDeathLoot(ServerLevel, DamageSource, boolean)"),
                (r"\bEntity\s+changeDimension\s*\(|\bITeleporter\b(?!\s*;)|\bPortalInfo\b(?!\s*;)", "entities#dimensions", "going to another dimension works with DimensionTransition")):
            for m in re.finditer(pattern, s.code):
                self.look(guide, text, m.start())

    # --- events whose meaning or methods changed ---------------------------------------------------------------------------------
    def events(self):
        s = self.s
        types = s.types()
        for m in re.finditer(r"\b(LivingHurtEvent|LivingAttackEvent)\s+\w+\s*\)", s.code):
            self.look("events#damage", m.group(1) + " became LivingIncomingDamageEvent. It comes before the shield and the invulnerable time; look at what the listener does", m.start())
        for m in re.finditer(r"\.\s*getLootingLevel\s*\(", s.code):
            self.look("enchantments#level", "getLootingLevel is gone from the events: ask the killer's weapon for Enchantments.LOOTING", m.start())
        for c in s.classes():
            if self.mod.is_a(c.extends, "BaseContainerBlockEntity", "RandomizableContainerBlockEntity", "AbstractFurnaceBlockEntity", "ChestBlockEntity", "BarrelBlockEntity") and "getContainerSize" in s.code[c.start:c.end]:
                self.look("capabilities#containers", c.name + ": Forge gave every container block an item handler by itself, NeoForge does not. Without it pipes of other mods see nothing", c.start)
        kind = r"LivingDamageEvent"
        for name, start, end in s.scopes(kind):
            hit = re.search(r"\b%s\s*\.\s*setCanceled\s*\(" % name, s.code[start:end])
            if hit:
                self.look("events#damage", "LivingDamageEvent.Pre can not be cancelled: setNewDamage(0)", start + hit.start())
        s.sub_in(kind, r"$\s*\.\s*getAmount\s*\(", "$.getNewDamage(")
        s.sub_in(kind, r"$\s*\.\s*setAmount\s*\(", "$.setNewDamage(")
        self.done("LivingDamageEvent.Pre", s.sub(r"\bLivingDamageEvent(\s+\w+\s*\)|\s*\.\s*class)", r"LivingDamageEvent.Pre\1"))
        n = s.sub(r"\b(?:LivingEvent\s*\.\s*)?LivingTickEvent(\s+\w+\s*\))", r"EntityTickEvent.Pre\1")
        if n:
            s.add_import(NEO + "event.tick.EntityTickEvent")
            self.done("LivingTickEvent is EntityTickEvent", n)
            self.look("events#ticks", "EntityTickEvent comes for every entity, not only living ones: ask instanceof LivingEntity first", s.code.find("EntityTickEvent.Pre"))
        for old, new in (("MobSpawnEvent.FinalizeSpawn", "FinalizeSpawnEvent"), ("MobSpawnEvent.AllowDespawn", "MobDespawnEvent")):
            if s.sub(r"\b" + old.replace(".", r"\s*\.\s*") + r"\b", new):
                s.add_import(NEO + "event.entity.living." + new)
                self.done(old + " is " + new)
        tick = "getGameTimeDeltaPartialTick(false)"
        self.done("partial tick of RenderLevelStageEvent", s.sub_in("RenderLevelStageEvent", r"$\s*\.\s*getPartialTick\s*\(\s*\)(?!\s*\.)", "$.getPartialTick()." + tick))
        gui = r"RenderGuiEvent(?:\s*\.\s*\w+)?|RenderGuiLayerEvent(?:\s*\.\s*\w+)?|RenderGuiOverlayEvent(?:\s*\.\s*\w+)?"
        k = s.sub_in(gui, r"$\s*\.\s*getWindow\s*\(\s*\)\s*\.\s*getGuiScaledWidth\s*\(\s*\)", "$.getGuiGraphics().guiWidth()")
        k += s.sub_in(gui, r"$\s*\.\s*getWindow\s*\(\s*\)\s*\.\s*getGuiScaledHeight\s*\(\s*\)", "$.getGuiGraphics().guiHeight()")
        k += s.sub_in(gui, r"$\s*\.\s*getPartialTick\s*\(\s*\)(?!\s*\.)", "$.getPartialTick()." + tick)
        self.done("RenderGuiEvent without the window", k)
        self.done("RenderHighlightEvent", s.sub_in(r"RenderHighlightEvent(?:\s*\.\s*\w+)?", r"$\s*\.\s*getPartialTick\s*\(\s*\)", "$.getDeltaTracker()." + tick))
        self.done("scroll events have two directions", s.sub_in(r"(?:InputEvent\s*\.\s*)?MouseScrollingEvent|(?:ScreenEvent\s*\.\s*)?MouseScrolled\s*\.\s*(?:Pre|Post)", r"$\s*\.\s*getScrollDelta\s*\(", "$.getScrollDeltaY("))
        for kind, names in (("LivingChangeTargetEvent", {"getNewTarget": "getNewAboutToBeSetTarget", "setNewTarget": "setNewAboutToBeSetTarget", "getOriginalTarget": "getOriginalAboutToBeSetTarget"}),
                            ("CriticalHitEvent", {"getDamageModifier": "getDamageMultiplier", "setDamageModifier": "setDamageMultiplier", "getOldDamageModifier": "getVanillaMultiplier"}),
                            (r"(?:BlockEvent\s*\.\s*)?BlockToolModificationEvent", {"getToolAction": "getItemAbility"}),
                            ("BonemealEvent", {"getBlock": "getState"})):
            n = sum(s.sub_in(kind, r"$\s*\.\s*%s\s*\(" % old, "$.%s(" % new) for old, new in names.items())
            self.done("methods of %s" % kind.split(")?")[-1], n)
        if "@Cancelable" in s.code:
            for m in list(re.finditer(r"@Cancelable\s*", s.code)):
                c = next((x for x in s.classes() if x.start > m.start()), None)
                if c:
                    head = s.text[c.start:c.open].rstrip()
                    s.replace(c.start, c.open, head + (", ICancellableEvent " if "implements" in head else " implements ICancellableEvent "))
                    s.replace(m.start(), m.end(), "")
                    s.add_import("net.neoforged.bus.api.ICancellableEvent")
                    s.drop_import("net.minecraftforge.eventbus.api.Cancelable")
                    self.done("own events: ICancellableEvent")
                    break
        for m in re.finditer(r"\bif\s*\(\s*!?\s*\w+\s*\.\s*EVENT_BUS\s*\.\s*post\s*\(", s.code):
            self.look("events#posting", "post() returns the event now: ask .isCanceled() on it", m.start())
        for m in re.finditer(r"\b(?:Event\s*\.\s*)?Result\s*\.\s*(?:ALLOW|DENY|DEFAULT)\b", s.code):
            self.look("events#results", "Event.Result is gone, every event has its own result now", m.start())
        for m in re.finditer(r"\bIPlantable\b(?!\s*;)|\bPlantType\b(?!\s*;)", s.code):
            self.look("blocks#plants", "IPlantable and PlantType are gone: canSustainPlant with a TriState, SpecialPlantable for items", m.start())
            break

    def loot(self):
        s = self.s
        for c in s.classes():
            if c.extends != "LootModifier" and not re.search(r"\bimplements\s+[\w\s,]*\b(IGlobalLootModifier|BiomeModifier|StructureModifier)\b", c.head):
                continue
            n = s.sub(r"\bCodec(\s*<)", r"MapCodec\1")
            n += s.sub(r"\bRecordCodecBuilder\s*\.\s*create\s*\(", "RecordCodecBuilder.mapCodec(")
            if n:
                s.add_import("com.mojang.serialization.MapCodec")
                self.done("loot and biome modifiers have a MapCodec")
            break
        if re.search(r"\bDeferredRegister\s*<\s*MapCodec\b", s.code):
            s.sub(r"(?<!Map)\bCodec(\s*<)", r"MapCodec\1")
            s.add_import("com.mojang.serialization.MapCodec")

    # --- drawing -------------------------------------------------------------------------------------------------------------
    def rendering(self):
        s = self.s
        types = s.types()
        table = {"vertex": "addVertex", "color": "setColor", "uv": "setUv", "normal": "setNormal"}
        self.own_consumers(table)
        count = 0
        pos = 0
        while True:
            m = re.compile(r"\.\s*endVertex\s*\(\s*\)").search(s.code, pos)
            if not m:
                break
            start = s.receiver(m.start())
            chain = Source(s.text[start:m.start()])
            if not re.search(r"\.\s*vertex\s*\(", chain.code):
                pos = m.end()
                self.look("rendering#vertices", "a vertex that is written over several statements: addVertex, setColor, setUv, setLight, setNormal, no endVertex", m.start())
                continue

            def rename(call):
                name = call.match.group(1)
                new = table.get(name) or {"overlayCoords": "setOverlay" if len(call.args) == 1 else "setUv1", "uv2": "setLight" if len(call.args) == 1 else "setUv2"}[name]
                args = list(call.args)
                if name == "normal" and len(args) == 4:
                    pose = re.sub(r"\s*\.\s*normal\s*\(\s*\)$", "", args[0])
                    if pose == args[0]:
                        owner = re.search(r"\bMatrix3f\s+%s\s*=\s*([^;]+?)\s*\.\s*normal\s*\(\s*\)\s*;" % re.escape(args[0]), s.code)
                        pose = owner.group(1) if owner else None
                    if pose is None:
                        self.look("rendering#vertices", "setNormal takes the PoseStack.Pose, not its Matrix3f: hand the pose down to here", m.start())
                        pose = args[0]
                    args[0] = pose
                return call.start, call.end, ".%s(%s)" % (new, ", ".join(args))
            chain.calls(r"\.\s*(vertex|color|uv|overlayCoords|uv2|normal)", rename)
            text = chain.text.rstrip()
            code_end = len(chain.code.rstrip())
            semicolon = re.match(r"\s*;", s.code[m.end():])
            if code_end < len(text) and semicolon:                         # a comment stands behind the last call
                text = text[:code_end] + ";" + text[code_end:]
                s.replace(start, m.end() + semicolon.end(), text)
            else:
                s.replace(start, m.end(), text + ("\n" if code_end < len(text) else ""))
            pos = start + len(text)
            count += 1
        self.done("vertices: addVertex, setColor, setUv ..., no endVertex", count)
        # BufferBuilder b = tesselator.getBuilder(); b.begin(mode, format);
        n = 0
        for m in list(re.finditer(r"\bBufferBuilder\s+(\w+)\s*=\s*([^;]*?)\s*\.\s*getBuilder\s*\(\s*\)\s*;", s.code))[::-1]:
            name = m.group(1)
            begin = re.search(r"\b%s\s*\.\s*begin\s*\(" % name, s.code[m.end():])
            if not begin:
                continue
            at = m.end() + begin.start()
            close = s.closing(m.end() + begin.end() - 1)
            args = s.text[m.end() + begin.end():close]
            tail = re.match(r"\s*;", s.code[close + 1:])
            if not tail or "}" in s.code[m.end():at] or re.search(r"\b%s\s*\.\s*begin\s*\(" % name, s.code[close:]) and not re.search(r"\bBufferBuilder\s+%s\b" % name, s.code[close:]):
                self.look("rendering#tesselator", "a BufferBuilder comes from Tesselator.begin(mode, format) now, one for each batch", m.start())
                continue
            maker = s.text[m.start(2):m.end(2)]
            s.replace(at, close + 1 + tail.end(), "BufferBuilder %s = %s.begin(%s);" % (name, maker, args))
            s.drop_lines(m.start(), m.end())
            n += 1
        builders = {v for v, t in s.types().items() if "BufferBuilder" in t}
        n += s.sub(r"\b(\w+)\s*\.\s*end\s*\(\s*\)", lambda m: m.group(1) + ".buildOrThrow()" if m.group(1) in builders else None)
        self.done("BufferBuilder from Tesselator.begin", n)
        # colour of models: four floats became one int
        n = 0
        while True:
            m = next((x for x in s.methods() if x.name == "renderToBuffer" and len(x.params) == 8 and [t for t, _ in x.params][4:] == ["float"] * 4 and x.body is not None), None)
            if not m:
                break
            r, g, b, a = (name for _, name in m.params[4:])
            part = Source(s.text[m.body:m.end + 1])
            part.sub(r",\s*%s\s*,\s*%s\s*,\s*%s\s*,\s*%s\s*\)" % (r, g, b, a), ", color)")
            spans = s.split(m.open + 1, m.close)
            if re.search(r"\b(?:%s|%s|%s|%s)\b" % (r, g, b, a), part.code):
                self.look("rendering#model-color", "the four colour values are one int (ARGB) now", m.start)
            s.replace(m.body, m.end + 1, part.text)
            s.replace(spans[4][0], m.close, " int color")
            n += 1
        one = r"1(?:\.0*)?[fF]?"
        n += s.calls(r"\.\s*(?:renderToBuffer|render)", lambda k: (k.spans[3][1], k.close, "") if len(k.args) == 8 and all(re.fullmatch(one, x) for x in k.args[4:]) else None)

        def color(k):
            if len(k.args) != 8:
                return None
            r, g, b, a = k.args[4:]
            if not all(re.search(r"[\w)]", x) for x in k.args[4:]):
                return None
            return k.spans[4][0], k.close, " FastColor.ARGB32.colorFromFloat(%s, %s, %s, %s)" % (a, r, g, b)
        k = s.calls(r"\.\s*renderToBuffer", color)
        parts = {v for v, t in s.types().items() if "ModelPart" in t}
        k += s.calls(r"\.\s*render", lambda c: color(c) if s.text[s.receiver(c.start):c.start].strip().split(".")[-1] in parts else None)
        if k:
            s.add_import("net.minecraft.util.FastColor")
        self.done("model colour is one int", n + k)
        for name, start, end in s.scopes("RenderLevelStageEvent"):
            hit = re.search(r"\b%s\s*\.\s*getPoseStack\s*\(" % name, s.code[start:end])
            if hit:
                self.look("rendering#level-stage", "the PoseStack of RenderLevelStageEvent does not hold the camera's rotation any more: it is in getModelViewMatrix() and already set in RenderSystem", start + hit.start())
        n = s.sub(r"\.\s*getSkinTextureLocation\s*\(\s*\)", ".getSkin().texture()")
        n += s.sub(r"(\bMinecraft\s*\.\s*getInstance\s*\(\s*\)|\b(?:mc|minecraft|client)\b)\s*\.\s*(?:getFrameTime|getPartialTick)\s*\(\s*\)", r"\1.getTimer().getGameTimeDeltaPartialTick(false)")
        n += s.sub(r"(\bMinecraft\s*\.\s*getInstance\s*\(\s*\)|\b(?:mc|minecraft|client)\b)\s*\.\s*getDeltaFrameTime\s*\(\s*\)", r"\1.getTimer().getGameTimeDeltaTicks()")
        self.done("partial tick and skin of the client", n)
        for pattern, guide, text in (
                (r"\bRenderSystem\s*\.\s*getModelViewStack\s*\(", "rendering#model-view", "the model view stack is a Matrix4fStack: pushMatrix, popMatrix, translate, mul"),
                (r"\bRegisterAdditional\b[^;]*\.\s*register\s*\(", "rendering#extra-models", "extra models are registered and looked up with ModelResourceLocation.standalone(id)"),
                (r"\bAABB\s+getRenderBoundingBox\s*\(\s*\)", "rendering#block-entity", "getRenderBoundingBox moved from the block entity to its renderer"),
                ):
            for m in list(re.finditer(pattern, s.code))[:1]:
                self.look(guide, text, m.start())

    def own_consumers(self, table):
        """Classes that are a VertexConsumer themselves: new names, floats, and three methods that are gone."""
        s = self.s
        names = {"vertex": "addVertex", "color": "setColor", "uv": "setUv", "overlayCoords": "setUv1", "uv2": "setUv2", "normal": "setNormal"}
        for name in [c.name for c in s.classes() if re.search(r"\bimplements\s+[\w\s,]*\bVertexConsumer\b", c.head)]:
            def inside():
                c = next(x for x in s.classes() if x.name == name)
                return [m for m in s.methods() if c.open < m.start < c.end and m.body is not None]
            left = False
            for m in list(inside()):
                if m.name in ("endVertex", "defaultColor", "unsetDefaultColor"):
                    body = s.code[m.body + 1:m.end].strip()
                    if body and not re.fullmatch(r"[\w.]+\s*\.\s*%s\s*\([\w\s,]*\)\s*;" % m.name, body):
                        left = True
            if left:
                self.look("rendering#vertices", "endVertex() is gone. What it did here has to happen somewhere else: in addVertex, when the next vertex begins, and once at the end", s.code.find(name))
            while True:
                m = next((x for x in inside() if x.name in names and x.type == "VertexConsumer" or x.name in ("endVertex", "defaultColor", "unsetDefaultColor") and not left), None)
                if not m:
                    break
                if m.name not in names:
                    s.drop_lines(m.start, m.end + 1)
                    continue
                part = Source(s.text[m.body:m.end + 1])
                part.sub(r"(\.\s*)(vertex|color|uv|overlayCoords|uv2|normal)(\s*\()", lambda x: x.group(1) + names[x.group(2)] + x.group(3))
                head = s.text[m.name_at + len(m.name):m.body]
                s.replace(m.name_at, m.end + 1, names[m.name] + (re.sub(r"\bdouble\b", "float", head) if m.name == "vertex" else head) + part.text)
            self.done("own VertexConsumer with the new methods")

    def recipes_and_trades(self):
        s = self.s

        def brew(call):
            m = re.match(r"new\s+ItemStack\s*\(\s*([\w.]+)\s*\)$", call.args[0]) if len(call.args) == 2 else None
            return (call.start, call.end, "PotionContents.createItemStack(%s, %s)" % (m.group(1), call.args[1])) if m else None
        n = s.calls(r"\bPotionUtils\s*\.\s*setPotion", brew)
        if n:
            s.add_import("net.minecraft.world.item.alchemy.PotionContents")
        self.done("potion items", n)

        def offer(call):
            cost = re.match(r"new\s+ItemStack\s*\(", call.args[0]) if call.args else None
            if not cost:
                return None
            a, b = call.spans[0]
            text = re.sub(r"^\s*new\s+ItemStack\s*\(", "new ItemCost(", s.text[a:b])
            if len(call.args) >= 6 and re.match(r"new\s+ItemStack\s*\(", call.args[1]):
                self.look("recipes#trades", "the second cost of a trade is an Optional<ItemCost>", call.start)
            return a, b, text
        n = s.calls(r"\bnew\s+MerchantOffer", offer)
        if n:
            s.add_import("net.minecraft.world.item.trading.ItemCost")
        self.done("what a trade costs is an ItemCost", n)
        for pattern, guide, text in (
                (r"\bBrewingRecipeRegistry\s*\.\s*addRecipe\s*\(", "recipes#brewing", "brewing recipes are added in RegisterBrewingRecipesEvent"),
                (r"\bimplements\s+(?:\w+\s*,\s*)*Recipe\s*<", "recipes#own-recipe", "an own recipe class: RecipeInput, no id, HolderLookup.Provider"),
                (r"\bimplements\s+(?:\w+\s*,\s*)*RecipeSerializer\s*<", "recipes#own-recipe", "an own serializer: codec() and streamCodec()"),
                (r"\.\s*getRecipeFor\s*\(", "recipes#looking-up", "getRecipeFor wants a RecipeInput and returns a RecipeHolder"),
                (r"\bextends\s+Enchantment\b", "enchantments", "an enchantment is a JSON file now. portcheck.py writes it from the old mod's numbers"),
                (r"\bvoid\s+doPost(?:Attack|Hurt)\s*\(", "enchantments#after-a-hit", "doPostAttack and doPostHurt ran after the knockback: an own effect type under minecraft:post_attack, not a damage event"),
                (r"\bEnchantmentHelper\s*\.\s*(?:getItemEnchantmentLevel|getEnchantmentLevel|getTagEnchantmentLevel)\s*\(|\.\s*getEnchantmentLevel\s*\(", "enchantments#level", "the level of an enchantment is asked with its Holder, out of the registry of the world"),
                (r"\bextends\s+(?:AbstractTreeGrower|AbstractMegaTreeGrower)\b", "blocks#trees", "a tree grower is an object now, not a class"),
                (r"\bextends\s+RecordItem\b|\bnew\s+RecordItem\s*\(", "items#records", "a music disc is an item with jukeboxPlayable and a jukebox_song file"),
                (r"\bextends\s+ParticleType\b|\bParticleOptions\s*\.\s*Deserializer\b", "registries#particles", "a particle type has codec() and streamCodec()"),
                (r"\bimplements\s+(?:\w+\s*,\s*)*(?:FinishedRecipe|Consumer\s*<\s*FinishedRecipe)|\bextends\s+(?:RecipeProvider|BlockLootSubProvider|ForgeAdvancementProvider|TagsProvider|GlobalLootModifierProvider)\b", "setup#datagen", "data generators get the registries, and RecipeOutput in place of the Consumer")):
            for m in list(re.finditer(pattern, s.code))[:4]:
                self.look(guide, text, m.start())

    def small(self):
        s = self.s
        own = self.mod.methods
        n = 0
        for old, new in (("isSameItemSameTags", "isSameItemSameComponents"),):
            n += s.sub(r"\bItemStack\s*\.\s*%s\b" % old, "ItemStack." + new) + s.sub(r"\bItemStack\s*::\s*%s\b" % old, "ItemStack::" + new)
        n += s.calls(r"\bItemHandlerHelper\s*\.\s*canItemStacksStack", lambda c: (c.start, c.open, "ItemStack.isSameItemSameComponents"))
        n += s.calls(r"\bItemHandlerHelper\s*\.\s*copyStackWithSize", lambda c: (c.start, c.end, "%s.copyWithCount(%s)" % tuple(c.args)) if len(c.args) == 2 and re.fullmatch(r"[\w.()]+", c.args[0]) else None)
        if "ItemStack." in s.code and n:
            s.add_import("net.minecraft.world.item.ItemStack")
        types = s.types()

        def on_stack(pattern, code, imports=(COMPONENTS,)):
            def change(m):
                at = s.receiver(m.start())
                return code if self.is_stack(s.text[at:m.start()], types) else None
            k = s.sub(pattern, change)
            if k:
                for x in imports:
                    s.add_import(x)
            return k
        n += on_stack(r"\.\s*isEdible\s*\(\s*\)", ".has(DataComponents.FOOD)")
        n += on_stack(r"\.\s*hasCustomHoverName\s*\(\s*\)", ".has(DataComponents.CUSTOM_NAME)")
        n += on_stack(r"\.\s*resetHoverName\s*\(\s*\)", ".remove(DataComponents.CUSTOM_NAME)")
        n += on_stack(r"\.\s*setHoverName\s*\(", ".set(DataComponents.CUSTOM_NAME, ")
        n += s.sub(r"\bBlocks\s*\.\s*GRASS\b", "Blocks.SHORT_GRASS") + s.sub(r"\bItems\s*\.\s*GRASS\b", "Items.SHORT_GRASS")
        self.done("small renames", n)

        def flower(call):
            effect = re.fullmatch(r"\(\s*\)\s*->\s*([\w.]+?)(?:\.get\(\))?|([\w.]+)", call.args[0]) if len(call.args) == 3 else None
            return (call.start, call.end, "new FlowerBlock(%s)" % ", ".join([effect.group(1) or effect.group(2)] + call.args[1:])) if effect and effect.group(1) else None
        self.done("the effect of a flower is a Holder", s.calls(r"\bnew\s+FlowerBlock", flower))
        for name, start, end in s.scopes("BuildCreativeModeTabContentsEvent"):
            part = Source(s.text[start:end])
            k = part.sub(r"(\bgetEntries\s*\(\s*\)\s*\.\s*forEach\s*\(\s*)%s\s*::\s*accept(\s*\))" % name, r"\1entry -> %s.accept(entry.get())\2" % name)
            k += part.sub(r"(\b%s\s*\.\s*accept\s*\(\s*)((?:\w+\s*\.\s*)?([A-Z][A-Z0-9_]*))(\s*[,)])" % name, lambda m: "%s%s.get()%s" % (m.group(1), m.group(2), m.group(4)) if m.group(3) in self.mod.objects else None)
            if k:
                s.replace(start, end, part.text)
                self.done("creative tab event: accept() takes the item, not the holder", k)
                break

        def advancement(m):
            return m.group(0)[:-len("getAdvancement(")] + "get("
        k = s.sub(r"\bgetAdvancements\s*\(\s*\)\s*\.\s*getAdvancement\(", advancement)
        if k:
            s.sub(r"\bAdvancement(\s+\w+\s*=\s*[^;]*getAdvancements\s*\()", r"AdvancementHolder\1")
            s.add_import("net.minecraft.advancements.AdvancementHolder")
            self.done("advancements are looked up as AdvancementHolder", k)
        for m in re.finditer(r"\bnew\s+ClientboundCustomPayloadPacket\b|\bMissingMappingsEvent\b(?!\s*;)", s.code):
            self.look("registries#aliases", "old ids are kept with DeferredRegister.addAlias", m.start())

    def tags(self):
        """forge:... tags in code: the names of NeoForge's own list, the rest only gets the new namespace c."""
        s, table = self.s, self.rules["tags"]
        kinds = {"ItemTags": "Items", "BlockTags": "Blocks", "FluidTags": "Fluids", "BiomeTags": "Biomes", "EntityTypeTags": "EntityTypes"}
        n = 0
        rx = re.compile(r"\b(?:(ItemTags|BlockTags|FluidTags|BiomeTags|EntityTypeTags)\s*\.\s*create|TagKey\s*\.\s*create)\s*\(")
        pos = 0
        while True:
            m = rx.search(s.code, pos)
            if not m:
                break
            pos = m.end()
            close = s.closing(m.end() - 1)
            inside = s.text[m.end():close]
            kind = kinds.get(m.group(1)) or ("Items" if "Registries.ITEM" in inside else "Blocks" if "Registries.BLOCK" in inside else "Biomes" if "Registries.BIOME" in inside else "Fluids" if "Registries.FLUID" in inside else "")
            new = re.sub(r'"forge:([^"]+)"', lambda x: '"%s"' % table.get(kind, {}).get("forge:" + x.group(1), "c:" + x.group(1)), inside)
            new = re.sub(r'"forge"(\s*,\s*)"([^"]+)"', lambda x: '"%s"%s"%s"' % (*table.get(kind, {}).get("forge:" + x.group(2), "c:" + x.group(2)).split(":", 1)[:1], x.group(1), table.get(kind, {}).get("forge:" + x.group(2), "c:" + x.group(2)).split(":", 1)[1]), new)
            new = re.sub(r'"forge"', '"c"', new)
            if new != inside:
                s.replace(m.end(), close, new)
                n += 1
        for old, new in self.rules["tag_constants"].items():
            n += s.sub(r"\b" + re.escape(old) + r"\b(?!_)", new)
        self.done("tags in code: namespace c and the new names", n)

    # --- names of classes ----------------------------------------------------------------------------------------------------
    def classes(self):
        s, rules = self.s, self.rules
        table = dict(rules["classes"])
        table.update(rules["vanilla"])
        # wildcard imports of the old loader: name what is really used
        for m in list(re.finditer(r"(?m)^[ \t]*import\s+(net\.minecraftforge\.[\w.]+)\.\*\s*;[^\n]*\n", s.code))[::-1]:
            package = m.group(1)
            names = [k for k in list(rules["classes"]) + rules["gone"] if k.rsplit(".", 1)[0] == package and s.used(k.split(".")[-1])]
            s.replace(m.start(), m.end(), "")
            for k in names:
                s.add_import(k)
        n = 0
        nested = rules["nested"]
        for old, new in nested.items():
            outer, inner = old.rsplit(".", 1)
            if outer in s.imports().values() or re.search(r"import\s+" + re.escape(old) + r"\s*;", s.code):
                short, simple = outer.split(".")[-1], new.split(".")[-1]
                k = s.sub(r"\b%s\s*\.\s*%s\b(?!\s*;\s*\n\s*import)" % (short, inner), lambda m: None if s.code[max(0, m.start() - 1):m.start()] == "." else simple)
                if re.search(r"import\s+" + re.escape(old) + r"\s*;", s.code):
                    s.drop_import(old)
                    if inner != simple:
                        s.sub(r"(?<![\w.])%s\b" % inner, simple)
                    k += 1
                if k:
                    s.add_import(new)
                    n += k
        for simple, old in list(s.imports().items()):
            new = table.get(old)
            tail = ""
            if new is None and "." in old:
                outer = old.rsplit(".", 1)
                if outer[0] in table:
                    new, tail = table[outer[0]], "." + outer[1]
            if not new:
                continue
            s.sub(r"(?m)^([ \t]*import\s+)%s(\s*;)" % re.escape(old), r"\1" + new + tail + r"\2")
            fresh = new.split(".")[-1]
            if fresh != simple and not tail:
                s.sub(r"(?<![\w.])%s\b" % re.escape(simple), fresh)
            n += 1
        def static(m):
            whole = m.group(2)
            parts = whole.split(".")
            for i in range(len(parts), 3, -1):
                if ".".join(parts[:i]) in table:
                    return m.group(1) + ".".join([table[".".join(parts[:i])]] + parts[i:])
            return None
        n += s.sub(r"(?m)^([ \t]*import\s+static\s+)(net\.minecraftforge\.[\w.]+)", static)
        # full names in the middle of code
        def full(m):
            parts = m.group(0).split(".")
            for i in range(len(parts), 3, -1):
                name = ".".join(parts[:i])
                if name in table:
                    return ".".join([table[name]] + parts[i:])
                if name in nested:
                    return ".".join([nested[name]] + parts[i:])
            return None
        n += s.sub(r"\bnet\.minecraftforge\.[\w.]*[A-Z]\w*(?:\.[A-Z]\w*)*", full)
        self.done("classes with a new name or package", n)
        s.sub(r"\bNeoForge\s*\.\s*EVENT_BUS\s*\.\s*addGenericListener\b", lambda m: None)

    def holders(self):
        """Effects, attributes and potions are handed over as Holder: the .get() of an own one goes away there."""
        s = self.s
        n = 0
        for m in list(re.finditer(r"\b((?:[A-Z]\w*\s*\.\s*)?([A-Z][A-Z0-9_]*))\s*\.\s*get\s*\(\s*\)", s.code))[::-1]:
            kind = self.mod.objects.get(re.sub(r"\s", "", m.group(1))) or self.mod.objects.get(m.group(2))
            if not isinstance(kind, tuple) or kind[0] not in HOLDER_REGISTRIES:
                continue
            after = s.code[m.end():m.end() + 1]
            if after == ".":
                continue
            s.replace(m.start(), m.end(), s.text[m.start(1):m.end(1)])
            n += 1
        self.done("effects, attributes and potions are passed as holders", n)

    def tidy(self):
        s = self.s
        for name in self.before:
            if not s.used(name.split(".")[-1]):
                s.drop_import(name)
        old = set(re.findall(r"(?m)^\s*import\s+([\w.]+)\s*;", s.code))
        touched = re.compile(r"^net\.(minecraftforge|neoforged)\.|^java\.util\.(UUID|function\.Supplier)$|CompoundTag$|InteractionHand$|\.Item$|ResourceLocation$|\.Level$|\.BlockGetter$|nbt\.|MenuScreens$|MobType$|FriendlyByteBuf$|PotionUtils$|SpawnPlacements$|\.Codec$|ServerPlayer$|\.EquipmentSlot$")
        for name in old:
            if touched.search(name) and not s.used(name.split(".")[-1]):
                s.drop_import(name)
        seen = set()
        for m in list(re.finditer(r"(?m)^[ \t]*import\s+[^;]+;[ \t]*\n", s.code)):
            seen.add(m.group(0).strip()) if m.group(0).strip() not in seen else seen.add("twice")
        if "twice" in seen:
            lines, seen = [], set()
            for line in s.text.split("\n"):
                if re.match(r"\s*import\s", line):
                    if line.strip() in seen:
                        continue
                    seen.add(line.strip())
                lines.append(line)
            s.text = "\n".join(lines)
        for m in re.finditer(r"(?m)^\s*import\s+(?:static\s+)?(net\.minecraftforge\.[\w.]+)", s.code):
            guide = next((g for k, g in GONE if k in m.group(1)), "registries#gone")
            self.look(guide, m.group(1).split(".")[-1] + " does not exist any more", m.start(1))


GONE = [("capabilit", "capabilities"), ("LazyOptional", "capabilities"), ("network", "networking"), ("TickEvent", "events#ticks"), ("DistExecutor", "events#sides"), ("overlay", "screens#hud"),
        ("ForgeRegistries", "registries"), ("event.entity.living", "events"), ("event", "events"), ("eventbus", "events"), ("TierSortingRegistry", "items#tiers"), ("NBTIngredient", "recipes#nbt-ingredients"),
        ("crafting", "recipes"), ("Plant", "blocks#plants"), ("ITeleporter", "entities#dimensions"), ("data", "setup#datagen"), ("FMLJavaModLoadingContext", "events#main-class"), ("ForgeGui", "screens#hud"), ("fluids", "blocks#fluids")]


def handler_code(name, message):
    h = message["handler"]
    ref = re.fullmatch(r"([\w.]+)::(\w+)", h)
    return h if ref else h


def codec_side(name, encoder, decoder, s):
    """Method references for StreamCodec.of(encoder, decoder): the encoder gets (buffer, message) now."""
    e, d = re.fullmatch(r"([\w.]+)::(\w+)", encoder), re.fullmatch(r"([\w.]+)::(\w+)", decoder)
    method = next((m for m in s.methods() if e and m.name == e.group(2) and m.body is not None), None)
    if method:
        kinds = [t for t, _ in method.params]
        if len(kinds) == 2 and "static" in method.modifiers:
            enc = "(buffer, message) -> %s(message, buffer)" % method.name if kinds[0].endswith(name) else "%s::%s" % (name, method.name)
        elif len(kinds) == 1:
            enc = "(buffer, message) -> message.%s(buffer)" % method.name
        else:
            return None, None
    else:
        lam = re.match(r"\(\s*(\w+)\s*,\s*(\w+)\s*\)\s*->\s*(.*)$", encoder, re.S)
        if not lam:
            return None, None
        enc = "(%s, %s) -> %s" % (lam.group(2), lam.group(1), lam.group(3))
    if not d and "->" not in decoder:
        return None, None
    return enc, decoder


def without_messages(s, user):
    """What a method still does when the registration of the packets is out of it."""
    rest = Source(s.text[user.body + 1:user.end])
    for pattern in (r"\.\s*registerMessage\s*\(", r"\.\s*messageBuilder\s*\("):
        while True:
            m = re.search(pattern, rest.code)
            span = rest.statement(m.start()) if m else None
            if not span:
                break
            rest.drop_lines(*span)
    # what only served the channel goes too
    rest.sub(r"\b(?:final\s+)?(?:int|SimpleChannel)\s+\w+\s*=\s*[^;]*;", "")
    rest.sub(r"(?m)^\s*\w+\s*=\s*\w+\s*;", "")
    return rest


def find_registration(mod):
    for s in mod.sources:
        if re.search(r"\bRegisterPayloadHandlersEvent\s+\w+\s*\)", s.code):
            for m in s.methods():
                if any(t == "RegisterPayloadHandlersEvent" for t, _ in m.params):
                    c = s.class_at(m.start)
                    return (c.name, m.name) if c else None
        elif re.search(r"\bnewSimpleChannel\s*\(", s.code):
            user = next((m for m in s.methods() if m.body is not None and "static" in m.modifiers and re.search(r"\.\s*(?:registerMessage|messageBuilder)\s*\(", s.code[m.body:m.end])), None)
            c = s.class_at(user.start) if user else None
            if c and "addNetworkMessage" not in s.code and not user.params and not without_messages(s, user).code.strip():
                return c.name, user.name
    return None


TRUE, FALSE = "\x01", "\x04"


def simplify(text):
    """Takes conditions apart that are known to be true or false now."""
    while True:
        s = Source(text)
        hit = None
        for m in re.finditer(r"\bif\s*\(", s.code):
            close = s.closing(m.end() - 1)
            if close and re.search("[%s%s]" % (TRUE, FALSE), s.code[m.end():close]):
                hit = (m, close)
                break
        if not hit:
            break
        m, close = hit
        value = boolean(text[m.end():close])
        if value not in (TRUE, FALSE):
            text = text[:m.end()] + value.replace(TRUE, "true").replace(FALSE, "false") + text[close + 1 - 1:]
            continue
        after = close + 1 + len(s.code[close + 1:]) - len(s.code[close + 1:].lstrip())
        block = s.code[after] == "{"
        end = s.closing(after) + 1 if block else s.code.find(";", after) + 1
        other = re.match(r"\s*else\b\s*", s.code[end:])
        if other:
            at = end + other.end()
            simple = not re.match(r"(?:if|for|while|do|switch|try)\b", s.code[at:])
            stop = s.closing(at) + 1 if s.code[at] == "{" else s.code.find(";", at) + 1 if simple else None
            if stop is None:
                text = text[:m.end()] + ("true" if value == TRUE else "false") + text[close:]
                continue
            chosen = (after, end) if value == TRUE else (at, stop)
            block = s.code[chosen[0]] == "{"
        else:
            stop, chosen = end, (after, end) if value == TRUE else None
        line = text.rfind("\n", 0, m.start()) + 1
        alone = not text[line:m.start()].strip()
        if chosen is None:
            tail = re.match(r"[ \t]*\n", text[stop:])
            text = text[:line] + text[stop + (tail.end() if tail else 0):] if alone else text[:m.start()] + text[stop:]
        elif block and alone:
            inner = re.sub(r"(?m)^(?:    |\t)", "", text[chosen[0] + 1:chosen[1] - 1]).strip("\n").rstrip()
            text = text[:line] + inner + text[stop:]
        else:
            text = text[:m.start()] + text[chosen[0]:chosen[1]] + text[stop:]
    return text.replace(TRUE, "true").replace(FALSE, "false")


def top_level(text, sign):
    s, parts, depth, at, i = Source(text), [], 0, 0, 0
    while i < len(s.code):
        c = s.code[i]
        depth += {"(": 1, "[": 1, "{": 1, ")": -1, "]": -1, "}": -1}.get(c, 0)
        if depth == 0 and s.code[i:i + len(sign)] == sign:
            parts.append(text[at:i])
            at = i = i + len(sign)
            continue
        i += 1
    return parts + [text[at:]]


def boolean(text):
    text = text.strip()
    if len(top_level(text, "?")) > 1:
        return text
    for sign, win, drop in (("||", TRUE, FALSE), ("&&", FALSE, TRUE)):
        parts = top_level(text, sign)
        if len(parts) > 1:
            parts = [boolean(p) for p in parts]
            if win in parts and not any(re.search(r"\+\+|--|[^=!<>]=[^=]", p) for p in parts):
                return win
            parts = [p for p in parts if p != drop]
            return (" %s " % sign).join(parts) if parts else drop
    if text.startswith("!"):
        inner = boolean(text[1:])
        return {TRUE: FALSE, FALSE: TRUE}.get(inner, "!" + inner)
    if text.startswith("(") and Source(text).closing(0) == len(text) - 1:
        inner = boolean(text[1:-1])
        return inner if inner in (TRUE, FALSE) or re.fullmatch(r"[\w.()]+", inner) else "(" + inner + ")"
    return text


def nothing_left(text):
    """A listener that leaves at once or is empty."""
    code = re.sub(r"\s+", " ", Source(text).code).strip()
    code = code[1:-1].strip() if code.startswith("{") else code
    return not code or bool(re.match(r"(?:return\s*;|\{\s*return\s*;\s*\})", code))
