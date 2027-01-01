#!/usr/bin/env python3
"""check_build.py - builds the port and turns the compiler's errors into a short list that names the guide for each.

    python check_build.py PORT                 runs gradlew build, then prints the list
    python check_build.py PORT --log build.log reads a finished build's output in place of running one

Gradle stops at 100 errors and repeats itself. This asks for all of them, takes each once, sorts them by file and says which
page of references/ is about it. Exit code 0: the build is clean. The full output is in PORT/build/port-build.log.

Plain Python 3.8+, no packages.
"""
import argparse
import os
import re
import subprocess
import sys
import tempfile

INIT = "allprojects { tasks.withType(JavaCompile).configureEach { options.compilerArgs += ['-Xmaxerrs', '5000', '-Xlint:-removal'] } }\n"

# first match wins. Looked for in the line of code, the message and the symbol
GUIDES = [
    ("enchantments", r"Enchantment|MobType\b.*getDamageBonus|EnchantmentCategory|\bRarity\.(COMMON|UNCOMMON|RARE|VERY_RARE).*EquipmentSlot"),
    ("entities#mob-type", r"\bMobType\b"),
    ("capabilities", r"LazyOptional|\bCapability(Manager|Token|Provider)?\b|ICapability|\b(invalidate|revive)Caps\b|AttachCapabilitiesEvent|\bCapabilities\b"),
    ("item-data", r"\b(getTag|getOrCreateTag|setTag|hasTag|addTagElement|getTagElement|getShareTag)\b.*(ItemStack|stack)|DataComponent|isSameItemSameTags"),
    ("networking", r"NetworkEvent|SimpleChannel|NetworkRegistry|PacketDistributor|CustomPacketPayload|StreamCodec.*Packet|NetworkDirection|NetworkHooks"),
    ("networking#items-in-packets", r"(writeItem|readItem|writeComponent|readComponent|writeRegistryId)\w*\("),
    ("recipes#nbt-ingredients", r"NBTIngredient|AbstractIngredient|IIngredientSerializer"),
    ("recipes#brewing", r"BrewingRecipe|PotionBrewing"),
    ("recipes", r"Recipe|Ingredient|SimpleContainer.*level|FinishedRecipe|CraftingContainer|MerchantOffer|ItemCost"),
    ("items#armor", r"ArmorMaterial|getDurabilityForType|getDefenseForType|getToughness|getKnockbackResistance|getEquipSound|ArmorItem"),
    ("items#tiers", r"\bTier\b|TierSortingRegistry|SwordItem|PickaxeItem|AxeItem|ShovelItem|HoeItem|getLevel\(\).*Tier"),
    ("items#modifiers", r"AttributeModifier|getAttributeModifiers|Multimap|Attributes\."),
    ("items#records", r"RecordItem"),
    ("items#food", r"FoodProperties|saturationMod|alwaysEat|isEdible"),
    ("items#tooltips", r"appendHoverText"),
    ("rendering", r"VertexConsumer|BufferBuilder|Tesselator|renderToBuffer|PoseStack|RenderLevelStage|BakedModel|ModelResourceLocation|ShaderInstance|endVertex|MeshData|BufferUploader|Vertex\(|ParticleRenderType|initializeClient|IClientItemExtensions"),
    ("screens", r"GuiGraphics|Screen\b|Gui(Overlay|Layer)|ImageButton|Checkbox|renderBackground|mouseScrolled|ForgeGui|DeltaTracker"),
    ("blocks#codec", r"abstract method codec\(\)"),
    ("blocks#use", r"\buse\(BlockState|InteractionResult use\(|ItemInteractionResult"),
    ("blocks", r"BlockEntity|LiquidBlock|FlowerBlock|SaplingBlock|TreeGrower|IPlantable|BlockBehaviour|isPathfindable|getCloneItemStack|\bload\(CompoundTag|saveAdditional"),
    ("entities", r"defineSynchedData|entityData|getStandingEyeHeight|setMaxUpStep|finalizeSpawn|changeDimension|ITeleporter|RidingOffset|getAddEntityPacket|SpawnPlacement|setSecondsOnFire|AbstractArrow|getDimensions|SavedData|MobEffect|setTame|getArrow"),
    ("events#ticks", r"TickEvent|\.phase\b"),
    ("events#damage", r"LivingHurtEvent|LivingAttackEvent|LivingDamageEvent|ShieldBlockEvent"),
    ("events#results", r"Event\.Result|getResult\(\)|setResult"),
    ("events", r"FMLJavaModLoadingContext|ModLoadingContext|DistExecutor|\bpost\(|Cancelable|EventBusSubscriber|\bevent\b.*Event\b"),
    ("setup#datagen", r"RecipeProvider|LootSubProvider|DataProvider|TagsProvider|FinishedRecipe|RecipeOutput|GatherDataEvent"),
    ("registries", r"ForgeRegistries|RegistryObject|DeferredRegister|IForgeRegistry|Holder<|ResourceKey|BuiltInRegistries|ParticleType|ResourceLocation"),
    ("setup#dependencies", r"package (?!net\.minecraft|net\.neoforged|com\.mojang).* does not exist"),
    ("registries#gone", r"net\.minecraftforge"),
]


def run(port, log):
    windows = os.name == "nt"
    wrapper = os.path.join(port, "gradlew.bat" if windows else "gradlew")
    if not os.path.exists(wrapper):
        sys.exit("no gradlew in %s: see references/setup.md, Wrapper" % port)
    if not windows:
        os.chmod(wrapper, 0o755)
    with tempfile.NamedTemporaryFile("w", suffix=".gradle", delete=False) as f:
        f.write(INIT)
    try:
        command = [os.path.abspath(wrapper), "--console=plain", "-I", f.name, "build"]
        with open(log, "w", encoding="utf-8", errors="replace") as out:
            subprocess.run(command, cwd=port, stdout=out, stderr=subprocess.STDOUT)
    finally:
        os.unlink(f.name)


def guide(text):
    for page, pattern in GUIDES:
        if re.search(pattern, text):
            return page
    return ""


def notes(port):
    """file -> the pages that PORT-NOTES.md names for it"""
    found, path = {}, os.path.join(port, "PORT-NOTES.md")
    if os.path.exists(path):
        page = ""
        with open(path, encoding="utf-8") as f:
            for line in f:
                if line.startswith("## ") and found:
                    break
                m = re.match(r"### .*?\(references/([\w-]+)\.md\)", line)
                page = m.group(1) if m else page
                for name in re.findall(r"([\w$]+\.java)", line):
                    if page and page not in found.setdefault(name, []):
                        found[name].append(page)
    return found


def errors(log, port):
    with open(log, encoding="utf-8", errors="replace") as f:
        lines = f.read().splitlines()
    seen, out = set(), []
    for i, line in enumerate(lines):
        m = re.match(r"\s*(?:e: )?(.*\.java):(\d+): error: (.*)", line)
        if not m or m.groups() in seen:                  # Gradle prints them twice
            continue
        seen.add(m.groups())
        path, number, message = m.group(1).replace("\\", "/").split("src/main/java/")[-1], int(m.group(2)), m.group(3)
        code = lines[i + 1].strip() if i + 1 < len(lines) else ""
        symbol = ""
        for extra in lines[i + 2:i + 8]:
            if ": error: " in extra or re.match(r"\s*\d+ errors?$", extra):
                break
            if extra.strip().startswith("symbol:"):
                symbol = re.sub(r"symbol:\s+", "", extra.strip())
        if code.startswith("@Override"):                 # the method under it says more
            try:
                with open(os.path.join(port, "src", "main", "java", path), encoding="utf-8") as src:
                    code = src.read().splitlines()[number].strip()
            except (OSError, IndexError):
                pass
        out.append((path, number, message, code, symbol))
    return out, lines


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("port")
    parser.add_argument("--log")
    parser.add_argument("--all", action="store_true", help="every error, not only the first eight of a file")
    args = parser.parse_args()
    log = args.log or os.path.join(args.port, "build", "port-build.log")
    if not args.log:
        os.makedirs(os.path.dirname(log), exist_ok=True)
        run(args.port, log)
    found, lines = errors(log, args.port)
    if not found:
        if any("BUILD SUCCESSFUL" in l for l in lines):
            print("the build is clean")
            return 0
        print("no compile errors, but the build did not finish. What Gradle says:")
        start = next((i for i, l in enumerate(lines) if "What went wrong" in l), max(0, len(lines) - 30))
        print("\n".join(lines[start:start + 30]))
        return 1
    known, files, pages = notes(args.port), {}, {}
    for e in found:
        files.setdefault(e[0], []).append(e)
    print("%d errors in %d files. Full output: %s\n" % (len(found), len(files), log))
    for path, items in sorted(files.items(), key=lambda x: -len(x[1])):
        name = path.split("/")[-1]
        print("%s  %d%s" % (path, len(items), "   (noted: %s)" % ", ".join(known[name]) if name in known else ""))
        items.sort(key=lambda e: e[1])
        shown = items if args.all else items[:8]
        for _, number, message, code, symbol in items:
            page = guide(" ".join((message, code, symbol))) or (known.get(name) or [""])[0]
            pages[page or "sources"] = pages.get(page or "sources", 0) + 1
            if (_, number, message, code, symbol) in shown:
                what = symbol if message == "cannot find symbol" and symbol else message
                print("  %4d  [%s] %s\n        %s" % (number, page or "?", what[:150], code[:140]))
        if len(items) > len(shown):
            print("        and %d more (--all)" % (len(items) - len(shown)))
    print("\nBy guide: " + ", ".join("%s %d" % (p, n) for p, n in sorted(pages.items(), key=lambda x: -x[1])))
    print("One wrong class makes many errors. Mend the file at the top first, then build again.")
    return 1


if __name__ == "__main__":
    sys.exit(main())
