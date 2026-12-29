package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * The recipes of references/zone-*.md as code: timing, ground and both draw paths (shader, or baked sheet with a shader pack on).
 * Call one method on the client when the server's packet arrives. Copy a method, then change its ramp, times and sizes for your ability;
 * after a new ramp, bake the sheet again.
 *
 * key: number from the packet, for ZoneEffects.stop(key). age: ticks the effect has already run. life: ticks until it closes by
 * itself, or -1 to wait for stop. castSeed: from the packet, so everybody sees the same shape. Its low byte is used, because a vertex carries one byte.
 */
public final class ZoneRecipes {
    // Darkest first. 0xRRGGBB.
    private static final int[] WARD = {0x2F4A63, 0x4F8296, 0x8FC7C0, 0xF2F3D6}, DOME = {0x2C4A5C, 0x4A8A94, 0x86C9BA, 0xEEF5D2},
            AURA = {0x5A2038, 0xB03A35, 0xEE8A3C, 0xFFE29A}, RIFT = {0x120C1D, 0x34204A, 0x8D4F9E, 0xF0C4D8},
            POOL = {0x0F0D1A, 0x2A2145, 0x6A4A93, 0xD9B6E6}, SIGIL = {0x5B3222, 0xA4592B, 0xDD9A45, 0xFBE6A6},
            DANGER = {0x5E2430, 0xA63A37, 0xDD6F45, 0xF8CF86}, CHARGE = {0x1F4A6B, 0x3F8FB0, 0x93D8CF, 0xFBF7D4},
            CURTAIN = {0x1A1426, 0x3A2A57, 0x7F58A8, 0xE3C2EA}, SHELL = {0x15121C, 0x2A2233, 0x6B5160, 0xE2C9A8},
            SKY = {0x191522, 0x3B2A40, 0xB0544A, 0xF0C58C}, FLOOR = {0x1A1720, 0x2F2634, 0x7D4B4A, 0xEEC08A};
    private static final float[] WORLD_UP = {0, 1, 0};

    private ZoneRecipes() {
    }

    /** The last hit on a shield or dome. Keep the object next to the key and call land when the server reports a hit. */
    public static final class Blow {
        private Vec3 from = Vec3.ZERO;
        private long tick = Long.MIN_VALUE;

        /** from: where the hit came from, in the world. */
        public void land(Vec3 from) {
            this.from = from;
            this.tick = now();
        }

        /** Ticks since the hit, or -1 when there was none in the last 12 ticks. */
        private int age() {
            long since = tick == Long.MIN_VALUE ? -1 : now() - tick;
            return since >= 0 && since < 12 ? (int) since : -1;
        }

        private static long now() {
            return Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime();
        }
    }

    // ---------------------------------------------------------------- shield, dome, aura

    /** Loose plates round a player or mob. */
    public static void plates(int key, int age0, int life, LivingEntity wearer, int castSeed, Blow blow) {
        int seed = castSeed & 255;
        float[] yaw = {wearer.yBodyRot};
        int[] seen = {age0};
        ZoneEffects.start(key, age0, life, 14, (stack, buffers, camera, partial, age, closing) -> {
            for (; seen[0] < age; seen[0]++) yaw[0] = Mth.rotLerp(0.35f, yaw[0], wearer.yBodyRot);     // turning feels heavy
            Vec3 feet = wearer.getPosition(partial);
            float view = firstPerson(wearer) ? wearer.getYRot() : Float.NaN;
            int hitAge = blow.age(), hit = hitAge < 0 ? -1 : ZoneMeshes.plateToward(yaw[0], yawFromTo(feet, blow.from));
            both("ward_plate", ZoneFx.standing("ward_plate"), stack, buffers, camera, feet, WARD,
                    out -> ZoneMeshes.plates(out, seed, yaw[0], age, closing, hit, hitAge, view),
                    "ward_plate", out -> ZoneMeshes.plates(ZoneSheets.cells(out, "ward_plate", 0), 0, yaw[0], age, closing, hit, hitAge, view));
        });
    }

    /** Standing barrier, radius 4: the size and the seed of the baked sheet. */
    public static void dome(int key, int age0, int life, Vec3 feet, Blow blow) {
        float radius = 4;
        ZoneEffects.start(key, age0, life, 10, (stack, buffers, camera, partial, age, closing) -> {
            int open = closing < 0 ? Mth.clamp(age * 255 / 14, 0, 255) : Mth.clamp(255 - closing * 255 / 10, 0, 255);
            Vec3 dir = blow.from.subtract(feet).normalize();
            ZoneMeshes.ShellEvent dent = ZoneMeshes.dent((float) dir.x, (float) dir.y, (float) dir.z, blow.age(), radius);
            if (ZoneFx.usable("ward_dome")) {
                ZoneFx.draw("ward_dome", ZoneFx.standing("ward_dome"), stack, buffers, camera, feet, 0, DOME,
                        out -> ZoneMeshes.shell(out, 23, radius, 6, 0.04f, 0.1f, open, dent, false));
            } else if (open > 127) {
                for (boolean lid : new boolean[]{false, true}) {
                    ZoneFx.drawSheet(ZoneFx.sheet(lid ? "ward_dome_top_r4" : "ward_dome_side_r4"), stack, buffers, camera, feet, 0,
                            out -> ZoneMeshes.shell(ZoneSheets.shell(out, radius, lid, 255), 23, radius, 6, 0.04f, 0.1f, 255, null, false));
                }
            }
        });
    }

    public static void aura(int key, int age0, int life, LivingEntity wearer, int castSeed) {
        int seed = castSeed & 255;
        ZoneEffects.start(key, age0, life, 8, (stack, buffers, camera, partial, age, closing) -> {
            Vec3 feet = wearer.getPosition(partial);
            float strength = closing >= 0 ? Math.max(0, 1 - closing / 8f) : Math.min(1, (age + 1) / 6f);
            // steps of 15 degrees, or the flames slide round the body when somebody walks past
            float toCamera = firstPerson(wearer) ? Float.NaN : Math.round(yawFromTo(feet, camera) / 15) * 15f;
            both("aura_flame", ZoneFx.standing("aura_flame"), stack, buffers, camera, feet, AURA,
                    out -> ZoneMeshes.aura(out, seed, wearer.yBodyRot, strength, toCamera),
                    strength > 0.5f ? "aura_flame" : null,
                    out -> ZoneMeshes.aura(ZoneSheets.cells(out, "aura_flame", ZoneSheets.auraColumn(age)), 0, wearer.yBodyRot, 1, toCamera));
        });
    }

    // ---------------------------------------------------------------- rift, pool, sigil, danger zone

    /** middle: about 1.8 blocks above the ground. across: level direction along the width, for example across the caster's view. */
    public static void rift(int key, int age0, int life, Vec3 middle, Vec3 across, int castSeed) {
        int seed = castSeed & 255;
        Vec3 flat = new Vec3(across.x, 0, across.z).normalize();
        float[] right = {(float) flat.x, 0, (float) flat.z};
        ZoneEffects.start(key, age0, life, 12, (stack, buffers, camera, partial, age, closing) -> {
            int open = step15(age, closing, 12), column = ZoneSheets.voidColumn(open, age);
            if (open == 0) return;
            both("void_rift", ZoneFx.standing("void_rift"), stack, buffers, camera, middle, RIFT,
                    out -> ZoneMeshes.facing(out, 1, 1.75f, right, WORLD_UP, open, seed, 16, 28),
                    "void_rift", out -> ZoneMeshes.facing(ZoneSheets.cells(out, "void_rift", column), 1, 1.75f, right, WORLD_UP, open, seed, 16, 28));
        });
    }

    /** radius up to 2: with a shader pack every pool is drawn 2 blocks wide, the size of the sheet. */
    public static void pool(int key, int age0, int life, Vec3 feet, float radius, int castSeed) {
        int seed = castSeed & 255;
        Vec3 spot = onBlock(feet);
        GroundScan ground = scan(spot, 4);
        ZoneEffects.start(key, age0, life, 10, (stack, buffers, camera, partial, age, closing) ->
                poolNow(stack, buffers, camera, spot, ground, radius, seed, age, step15(age, closing, 10)));
    }

    private static void poolNow(PoseStack stack, MultiBufferSource.BufferSource buffers, Vec3 camera, Vec3 spot, GroundScan ground,
                                float radius, int seed, int age, int open) {
        if (open == 0) return;
        int column = ZoneSheets.voidColumn(open, age);
        both("void_pool", ZoneFx.flat("void_pool"), stack, buffers, camera, spot, POOL,
                out -> ZoneMeshes.ground(out, radius, 0.5f, 0.5f, 0.02f, open, seed, Math.round(radius * 8), 0, ground),
                "void_pool", out -> ZoneMeshes.ground(ZoneSheets.cells(out, "void_pool", column), 2, 0.5f, 0.5f, 0.03f, open, 0, 16, 0, ground));
    }

    /** payoffAt: tick on which the spell goes off, or -1. */
    public static void sigil(int key, int age0, int life, Vec3 feet, int payoffAt, int castSeed) {
        int seed = castSeed & 255;
        Vec3 spot = onBlock(feet);
        GroundScan ground = scan(spot, 3);
        ZoneEffects.start(key, age0, life, 11, (stack, buffers, camera, partial, age, closing) -> {
            int drawn = Math.min(255, age < 5 ? age * 24 : age < 7 ? 120 : 120 + (age - 7) * 14);      // a pause after the big stroke
            int erased = closing < 0 ? 0 : Math.min(255, closing * 25), column = ZoneSheets.sigilColumn(drawn, erased);
            int payoff = payoffAt >= 0 && age >= payoffAt && age < payoffAt + 3 ? 1 : 0;
            both("ground_sigil", ZoneFx.sigil(VfxIds.id("textures/vfx/sigil_hook.png")), stack, buffers, camera, spot, SIGIL,
                    out -> ZoneMeshes.ground(out, 2, 0.5f, 0.5f, 0.02f, drawn, seed, erased, payoff, ground),
                    column < 0 ? null : "ground_sigil",
                    out -> ZoneMeshes.ground(ZoneSheets.cells(out, "ground_sigil", column), 2, 0.5f, 0.5f, 0.03f, drawn, 0, 0, 0, ground));
        });
    }

    /** Reach of the danger zone in 1/8 blocks. 34 is 4.25 blocks: the sheet zone_rim_r4. The server's test uses the same number. */
    public static final int DANGER_RADIUS8 = 34;

    /**
     * A lopsided patch of blocks that warns for its last 24 ticks. life must be known here, so -1 gives no warning.
     * The server hurts whoever stands where ZoneMeshes.inZone(dx, dz, DANGER_RADIUS8, seed, ZoneMeshes.PATCH) is true.
     */
    public static void danger(int key, int age0, int life, Vec3 feet, int castSeed) {
        int seed = castSeed & 255;
        Vec3 spot = onBlock(feet);
        GroundScan ground = scan(spot, 6);
        ZoneEffects.start(key, age0, life, 3, (stack, buffers, camera, partial, age, closing) -> {
            int open = closing < 0 ? Math.min(15, age * 15 / 9) : Math.max(0, 15 - closing * 5);
            int warning = life < 0 ? 0 : Mth.clamp((age - (life - 24)) * 15 / 24, 0, 15);
            both("zone_rim", ZoneFx.flat("zone_rim"), stack, buffers, camera, spot, DANGER,
                    out -> ZoneMeshes.ground(out, 4.75f, 0.5f, 0.5f, 0.02f, open | warning << 4, seed, DANGER_RADIUS8, ZoneMeshes.PATCH, ground),
                    "zone_rim_r4", out -> ZoneMeshes.ground(ZoneSheets.rim(out, "zone_rim_r4", ZoneSheets.rimColumn(warning, age), seed), 4.5f,
                            0.5f, 0.5f, 0.03f, open, seed, DANGER_RADIUS8, ZoneMeshes.PATCH, ground));
            both("zone_wall", ZoneFx.standing("zone_wall"), stack, buffers, camera, spot, DANGER,
                    out -> ZoneMeshes.wallOnBlocks(out, seed, DANGER_RADIUS8, ZoneMeshes.PATCH, 0.9f, open, ground),
                    "zone_wall", out -> ZoneMeshes.wallOnBlocks(ZoneSheets.cells(out, "zone_wall", age / 9), seed, DANGER_RADIUS8,
                            ZoneMeshes.PATCH, 0.9f, open, ground));
        });
    }

    // ---------------------------------------------------------------- domain

    /** Radius 12 and seed 23, as the sheets were baked. castYaw: the caster's yaw at cast time. Props and sound are yours to add. */
    public static void domain(int key, int age0, int life, Vec3 feet, float castYaw) {
        Vec3 centre = new Vec3(Math.round(feet.x), feet.y, Math.round(feet.z));       // a block corner, as the floor sheet needs
        GroundScan ground = scan(centre, 13);
        float radius = 12;
        ZoneEffects.start(key, age0, life, 26, (stack, buffers, camera, partial, age, closing) -> {
            int spread = Math.min(255, age * 255 / 20), closed = Mth.clamp((age - 8) * 255 / 24, 0, 255);
            boolean inside = camera.distanceTo(centre) < radius * 0.97;
            String sky = inside ? "domain_sky" : "domain_shell";
            ZoneMeshes.ShellEvent gone = ZoneMeshes.collapse(23, closing);              // closing is -1 while nothing breaks
            if (ZoneFx.usable(sky)) {
                if (inside) VfxShaders.get(sky).safeGetUniform("Radius").set(radius);
                if (closed > 0) {
                    ZoneFx.draw(sky, ZoneFx.standing(sky), stack, buffers, camera, centre, castYaw, inside ? SKY : SHELL,
                            out -> ZoneMeshes.shell(out, 23, radius, 10, 0.03f, 0.5f, closed, gone, true));
                }
            } else if (age >= 8) {
                boolean coming = age < 32 && closing < 0;
                ZoneMeshes.ShellEvent patches = coming ? ZoneMeshes.collapse(23, (32 - age) * 2 / 3) : gone;
                int limit = coming ? 0 : 9;                             // coming: patches with a step above 0 are not there yet
                for (boolean lid : new boolean[]{false, true}) {
                    ZoneFx.drawSheet(ZoneFx.sheet(sky + (lid ? "_top_r12" : "_side_r12")), stack, buffers, camera, centre, castYaw,
                            out -> ZoneMeshes.shell(ZoneSheets.shell(out, radius, lid, limit), 23, radius, 10, 0.03f, 0.5f, 255, patches, true));
                }
            }
            int crumble = Mth.clamp(closing - 6, 0, 15);
            both("domain_floor", ZoneFx.standing("domain_floor"), stack, buffers, camera, centre, FLOOR,
                    out -> ZoneMeshes.ground(out, radius, 0, 0, 0.03f, spread, 23, 96, crumble, ground),
                    crumble > 7 ? null : "domain_floor_r12",
                    out -> ZoneMeshes.ground(ZoneSheets.cells(out, "domain_floor_r12", 0), radius, 0, 0, 0.03f, 255, 23, 96, 0,
                            ZoneSheets.spreading(ground, radius, spread, 23)));
        });
    }

    // ---------------------------------------------------------------- charge-up, summon

    /** In the hand of a player or in front of a mob. Usually life -1, and ZoneEffects.stop(key) on release. */
    public static void charge(int key, int age0, int life, LivingEntity holder, int castSeed) {
        int seed = castSeed & 255;
        ZoneEffects.start(key, age0, life, 11, (stack, buffers, camera, partial, age, closing) -> {
            Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
            Vec3 look = new Vec3(cam.getLookVector().x(), cam.getLookVector().y(), cam.getLookVector().z());
            Vec3 up = new Vec3(cam.getUpVector().x(), cam.getUpVector().y(), cam.getUpVector().z());
            Vec3 right = look.cross(up);
            boolean mine = firstPerson(holder);
            Vec3 at = mine ? camera.add(look.scale(0.9)).add(right.scale(0.35)).subtract(up.scale(0.35))
                    : inFront(holder, partial);
            int stage = Math.max(0, (age < 12 ? 0 : age < 26 ? 1 : age < 44 ? 2 : 3) - (mine ? 1 : 0));
            int release = closing < 0 ? 0 : Math.min(10, closing + 1);
            float[] r = {(float) right.x, (float) right.y, (float) right.z}, u = {(float) up.x, (float) up.y, (float) up.z};
            both("charge_core", ZoneFx.standing("charge_core"), stack, buffers, camera, at, CHARGE,
                    out -> ZoneMeshes.facing(out, 1.5f, 1.5f, r, u, stage, seed, 0, release),
                    release > 0 ? null : "charge_core",
                    out -> ZoneMeshes.facing(ZoneSheets.cells(out, "charge_core", age / 4), 1.5f, 1.5f, r, u, stage, seed, 0, 0));
        });
    }

    /** At the right hand, in front of the body: in the middle of it the model would hide the core. */
    private static Vec3 inFront(LivingEntity holder, float partial) {
        double yaw = Math.toRadians(holder.yBodyRot), sin = Math.sin(yaw), cos = Math.cos(yaw), side = holder.getBbWidth() * 0.5;
        double ahead = holder.getBbWidth() * 0.5 + 0.35;
        return holder.getPosition(partial).add(-sin * ahead - cos * side, holder.getBbHeight() * 0.6, cos * ahead - sin * side);
    }

    /** Pool and torn curtain, 52 ticks. Make the creature visible on tick 18. */
    public static void summon(int key, int age0, Vec3 feet, float yaw, int castSeed) {
        int seed = castSeed & 255;
        Vec3 spot = onBlock(feet);
        GroundScan ground = scan(spot, 4);
        ZoneEffects.start(key, age0, 52, 1, (stack, buffers, camera, partial, age, closing) -> {
            poolNow(stack, buffers, camera, spot, ground, 1.6f, seed, age, step15(age, age < 40 ? -1 : age - 40, 10));
            int risen = age - 10, torn = Math.max(0, age - 22), column = ZoneSheets.curtainColumn(risen, torn);
            if (risen <= 0) return;
            both("summon_curtain", ZoneFx.standing("summon_curtain"), stack, buffers, camera, spot, CURTAIN,
                    out -> ZoneMeshes.curtain(out, seed, yaw, 1, risen, torn),
                    column < 0 ? null : "summon_curtain",
                    out -> ZoneMeshes.curtain(ZoneSheets.cells(out, "summon_curtain", column), 0, yaw, 1, risen, torn));
        });
    }

    // ---------------------------------------------------------------- shared

    /** Shader path, or the sheet. sheet null: nothing to draw on that path now. */
    private static void both(String name, RenderType type, PoseStack stack, MultiBufferSource.BufferSource buffers, Vec3 camera, Vec3 at,
                             int[] ramp, Consumer<ZoneMeshes.Sink> mesh, String sheet, Consumer<ZoneSheets.Out> sheetMesh) {
        if (ZoneFx.usable(name)) ZoneFx.draw(name, type, stack, buffers, camera, at, 0, ramp, mesh);
        else if (sheet != null) ZoneFx.drawSheet(ZoneFx.sheet(sheet), stack, buffers, camera, at, 0, sheetMesh);
    }

    /** 0 to 15 over the given ticks, and back while closing. */
    private static int step15(int age, int closing, int ticks) {
        return closing < 0 ? Mth.clamp(age * 15 / ticks, 0, 15) : Mth.clamp(15 - closing * 15 / ticks, 0, 15);
    }

    /** Minecraft's yaw, in degrees. */
    private static float yawFromTo(Vec3 a, Vec3 b) {
        return (float) Math.toDegrees(Math.atan2(-(b.x - a.x), b.z - a.z));
    }

    /** Middle of the block: ground meshes and inZone count blocks from there. */
    private static Vec3 onBlock(Vec3 feet) {
        return new Vec3(Math.floor(feet.x) + 0.5, feet.y, Math.floor(feet.z) + 0.5);
    }

    private static GroundScan scan(Vec3 spot, int radius) {
        return GroundScan.around(Minecraft.getInstance().level, spot, radius);
    }

    private static boolean firstPerson(LivingEntity entity) {
        return entity == Minecraft.getInstance().getCameraEntity() && Minecraft.getInstance().options.getCameraType().isFirstPerson();
    }
}
