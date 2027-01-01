package com.example.examplemod.ability;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

/**
 * Client, render thread. Draws the world quads of one frame: 16 texels per block, hard pixels, five shades of one colour. With a shader pack on, a mod's
 * own programs draw nothing in the world. Then the same quads get a baked picture on a render type of the game.
 */
public final class AbilityDraw {
    /** Two directions and the camera's place. The origin of everything drawn is the camera. */
    final Vec3 camera, right, up, look;
    final float partial;
    private final PoseStack.Pose pose;
    private final MultiBufferSource.BufferSource buffers;
    private final boolean sheets;

    private static final Map<String, ShaderInstance> SHADERS = new HashMap<>();
    private static final Set<String> NAMES = new LinkedHashSet<>();
    private static final MethodHandle PACK_IN_USE = findPacks();
    /** For a look at the baked pictures without a shader pack. */
    public static boolean alwaysSheets;

    private AbilityDraw(PoseStack.Pose pose, Camera camera, MultiBufferSource.BufferSource buffers, float partial) {
        this.pose = pose;
        this.camera = camera.getPosition();
        this.look = new Vec3(camera.getLookVector());
        this.up = new Vec3(camera.getUpVector());
        this.right = look.cross(up);
        this.buffers = buffers;
        this.partial = partial;
        this.sheets = alwaysSheets || packActive();
    }

    // ---------------------------------------------------------------- called by the loader's files

    /** From AbilityKitsClient: the programs in assets/.../shaders/core that this mod ships. */
    static void programs(String... names) {
        NAMES.addAll(java.util.Arrays.asList(names));
    }

    public static Set<String> programs() {
        return NAMES;
    }

    public static void loaded(String name, ShaderInstance shader) {
        SHADERS.put(name, shader);
    }

    /** One bad file must not close the game: that part is drawn from its sheet, or not at all. */
    public static void failed(String name, Exception ex) {
        SHADERS.remove(name);
        LogUtils.getLogger().error("Abilities: shader {} did not load", name, ex);
    }

    static ShaderInstance shader(String name) {
        return SHADERS.get(name);
    }

    /** After the entities and before water, every frame. */
    public static void render(PoseStack stack, Camera camera, float partial) {
        if (AbilityClock.running().isEmpty()) return;
        AbilityDraw d = new AbilityDraw(stack.last(), camera, Minecraft.getInstance().renderBuffers().bufferSource(), partial);
        for (AbilityView<?> v : AbilityClock.running()) v.draw(d);
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
    }

    // ---------------------------------------------------------------- one quad, or one mesh

    interface Sink {
        /** u and v in texels. The rest are four data bytes. */
        void vertex(double x, double y, double z, double u, double v, int r, int g, int b, int a);
    }

    /** The baked pictures are drawn, because a shader pack is on. */
    boolean onSheets() {
        return sheets;
    }

    Part part(String program, int[] ramp, int seed, int age, int life) {
        return new Part(program, ramp, seed & 255, age, life);
    }

    final class Part {
        private final String program;
        private final int[] ramp;
        private final int seed, age, life;
        private float knob;
        private boolean flat;
        private double within = 1.0E9, cos = 1, sin;
        private int light = LightTexture.FULL_BRIGHT, sheetTick = -1;
        private final Map<String, float[]> more = new LinkedHashMap<>();

        private Part(String program, int[] ramp, int seed, int age, int life) {
            this.program = program;
            this.ramp = ramp;
            this.seed = seed;
            this.age = age;
            this.life = life;
        }

        Part knob(double k) {
            knob = (float) k;
            return this;
        }

        /** A number that only this program has. */
        Part with(String name, double... values) {
            float[] f = new float[values.length];
            for (int i = 0; i < f.length; i++) f[i] = (float) values[i];
            more.put(name, f);
            return this;
        }

        /** Shades that do not glow take the light of this place. */
        Part lightAt(Vec3 at) {
            var level = Minecraft.getInstance().level;
            BlockPos pos = BlockPos.containing(at);
            light = LightTexture.pack(level.getBrightness(LightLayer.BLOCK, pos), level.getBrightness(LightLayer.SKY, pos));
            return this;
        }

        /** Which row of the baked sheet, when its rows are not simply ticks. */
        Part sheet(int tick) {
            sheetTick = tick;
            return this;
        }

        /** ground() only: nothing on blocks further away than this. Needed for the sheets, which know no edge that moves. */
        Part inside(double blocks) {
            if (sheets) within = blocks;
            return this;
        }

        /** ground() only: a sheet was baked with this direction, and has to be turned until it points there. */
        Part sheetTurn(double x, double z, double toX, double toZ) {
            if (!sheets) return this;
            double angle = Math.atan2(z, x) - Math.atan2(toZ, toX);
            cos = Math.cos(angle);
            sin = Math.sin(angle);
            return this;
        }

        /** From a to b, turned about that line until it faces the camera. */
        void ribbon(Vec3 a, Vec3 b, int width) {
            Vec3 along = b.subtract(a), middle = a.add(b).scale(0.5).subtract(camera), side = along.cross(middle.scale(-1));
            if (side.lengthSqr() < 1.0E-8) return;                       // seen end on
            Vec3 s = side.normalize().scale(width / 32.0);
            int length = Math.max(1, (int) Math.round(along.length() * 16));
            mesh(length, width, out -> {
                if (out instanceof SheetSink sheet) {
                    sheet.ribbon(a.subtract(camera), along.scale(1.0 / length), s, length, width);
                    return;
                }
                corner(out, a.subtract(s), 0, 0);
                corner(out, b.subtract(s), length, 0);
                corner(out, b.add(s), length, width);
                corner(out, a.add(s), 0, width);
            });
        }

        /** Faces the camera, and its x axis follows the aim as the camera sees it. */
        void billboard(Vec3 at, Vec3 aim, int w, int h) {
            Vec3 view = at.subtract(camera).normalize(), x = aim.subtract(view.scale(aim.dot(view)));
            x = x.length() < 0.15 * aim.length() + 1.0E-3 ? right : x.normalize();
            Vec3 y = x.cross(view);
            plane(at, x, y.dot(up) < 0 ? y.scale(-1) : y, w, h);
        }

        void plane(Vec3 at, Vec3 x, Vec3 y, int w, int h) {
            Vec3 a = x.normalize().scale(w / 32.0), b = y.normalize().scale(h / 32.0);
            mesh(w, h, out -> {
                corner(out, at.subtract(a).subtract(b), 0, 0);
                corner(out, at.add(a).subtract(b), w, 0);
                corner(out, at.add(a).add(b), w, h);
                corner(out, at.subtract(a).add(b), 0, h);
            });
        }

        /** Lies on the blocks round a place: one quad per block column, each on its own height. */
        void ground(Vec3 at, AbilityGround ground, int size, double lift) {
            flat = true;
            double half = size / 32.0;
            mesh(size, size, out -> {
                for (int bx = (int) Math.floor(at.x - half); bx <= (int) Math.floor(at.x + half); bx++) {
                    for (int bz = (int) Math.floor(at.z - half); bz <= (int) Math.floor(at.z + half); bz++) {
                        double y = ground.top(bx, bz);
                        if (Double.isNaN(y) || Math.hypot(bx + 0.5 - at.x, bz + 0.5 - at.z) > within) continue;
                        double x0 = Math.max(bx, at.x - half), x1 = Math.min(bx + 1, at.x + half), z0 = Math.max(bz, at.z - half), z1 = Math.min(bz + 1, at.z + half);
                        if (x1 <= x0 || z1 <= z0) continue;
                        lying(out, x0, y + lift, z0, at, half);
                        lying(out, x0, y + lift, z1, at, half);
                        lying(out, x1, y + lift, z1, at, half);
                        lying(out, x1, y + lift, z0, at, half);
                    }
                }
            });
        }

        /** A body as it stood a moment ago: corners from AbilityVersion.shape, relative to a place in the world. */
        void body(Vec3 at, float[] corners, ResourceLocation skin) {
            Vec3 o = at.subtract(camera);
            if (sheets || SHADERS.get(program) == null) {                // no picture to bake: the skin in one tint, in three steps
                RenderType type = RenderType.entityTranslucent(skin);
                VertexConsumer buffer = buffers.getBuffer(type);
                int alpha = new int[]{170, 100, 50}[Math.min(2, age * 3 / Math.max(1, life))];
                for (int i = 0; i + 4 < corners.length; i += 5) {
                    AbilityVersion.entityVertex(buffer, pose, (float) o.x + corners[i], (float) o.y + corners[i + 1], (float) o.z + corners[i + 2], corners[i + 3], corners[i + 4], light, ramp[3], alpha);
                }
                buffers.endBatch(type);
                return;
            }
            RenderSystem.setShaderTexture(0, skin);
            mesh(64, 64, out -> {
                for (int i = 0; i + 4 < corners.length; i += 5) out.vertex(o.x + corners[i], o.y + corners[i + 1], o.z + corners[i + 2], corners[i + 3], corners[i + 4], 0, 0, 0, 0);
            });
        }

        private void lying(Sink out, double x, double y, double z, Vec3 at, double half) {
            double u = x - at.x, v = z - at.z;
            corner(out, new Vec3(x, y, z), (u * cos - v * sin + half) * 16, (u * sin + v * cos + half) * 16);
        }

        private void corner(Sink out, Vec3 p, double u, double v) {
            out.vertex(p.x - camera.x, p.y - camera.y, p.z - camera.z, u, v, 0, 0, 0, 0);
        }

        /** Corners relative to the camera. */
        void mesh(int w, int h, Consumer<Sink> corners) {
            ShaderInstance s = sheets ? null : SHADERS.get(program);
            if (s == null) {
                AbilitySheets.Sheet sheet = AbilitySheets.of(program);
                if (sheet == null) return;
                RenderType type = RenderType.entityCutoutNoCull(AbilitySheets.texture(program, ramp));
                VertexConsumer buffer = buffers.getBuffer(type);
                corners.accept(new SheetSink(buffer, sheet, w, h, sheet.row(sheetTick >= 0 ? sheetTick : age * sheet.life() / Math.max(1, life)), seed % sheet.seeds(), light));
                buffers.endBatch(type);                                   // now, while the right framebuffer is bound
                return;
            }
            for (int i = 0; i < 5; i++) {
                int c = ramp[i];
                s.safeGetUniform("Ramp" + i).set((c >> 16 & 255) / 255F, (c >> 8 & 255) / 255F, (c & 255) / 255F);
            }
            s.safeGetUniform("Age").set((float) age);
            s.safeGetUniform("Life").set((float) life);
            s.safeGetUniform("Seed").set((float) seed);
            s.safeGetUniform("Size").set((float) w, (float) h);
            s.safeGetUniform("Knob").set(knob);
            s.safeGetUniform("LightAt").set((float) LightTexture.block(light), (float) LightTexture.sky(light));
            more.forEach((name, f) -> {
                var u = s.safeGetUniform(name);
                if (f.length == 1) u.set(f[0]);
                else if (f.length == 2) u.set(f[0], f[1]);
                else u.set(f[0], f[1], f[2]);
            });
            Minecraft.getInstance().gameRenderer.lightTexture().turnOnLightLayer();
            RenderSystem.enableDepthTest();
            RenderSystem.disableCull();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(!flat);
            if (flat) {
                RenderSystem.polygonOffset(-1, -10);
                RenderSystem.enablePolygonOffset();
            }
            RenderSystem.setShader(() -> s);
            AbilityVersion.draw(pose, corners);
            if (flat) {
                RenderSystem.polygonOffset(0, 0);
                RenderSystem.disablePolygonOffset();
            }
            Minecraft.getInstance().gameRenderer.lightTexture().turnOffLightLayer();
        }
    }

    /** Puts the same corners on a cell of the baked sheet. A ribbon is cut into pieces, so that its pixels keep their size. */
    private final class SheetSink implements Sink {
        private final VertexConsumer buffer;
        private final AbilitySheets.Sheet sheet;
        private final double w, h;
        private final int row, column, light;

        SheetSink(VertexConsumer buffer, AbilitySheets.Sheet sheet, double w, double h, int row, int column, int light) {
            this.buffer = buffer;
            this.sheet = sheet;
            this.w = w;
            this.h = h;
            this.row = row;
            this.column = column;
            this.light = light;
        }

        @Override
        public void vertex(double x, double y, double z, double u, double v, int r, int g, int b, int a) {
            put(x, y, z, Math.max(0, Math.min(1, u / w)), Math.max(0, Math.min(1, v / h)));
        }

        private void put(double x, double y, double z, double u, double v) {
            AbilityVersion.entityVertex(buffer, pose, (float) x, (float) y, (float) z, (float) ((column + u) / sheet.seeds()), (float) ((row + v) / sheet.ticks().length), light, 0xFFFFFF, 255);
        }

        void ribbon(Vec3 a, Vec3 texel, Vec3 side, int length, int width) {
            int head = sheet.head(), tail = sheet.tail(), tile = sheet.w();
            if (length <= head + tail || head == 0) {
                for (int x = 0; x < length; x += tile) piece(a, texel, side, x, Math.min(x + tile, length), 0, tile);
                return;
            }
            piece(a, texel, side, 0, head, 0, tile);
            int loop = tile - head - tail;
            for (int x = head; x < length - tail; x += loop) piece(a, texel, side, x, Math.min(x + loop, length - tail), head, tile);
            piece(a, texel, side, length - tail, length, tile - tail, tile);
        }

        private void piece(Vec3 a, Vec3 texel, Vec3 side, int x0, int x1, int u0, double tile) {
            Vec3 p = a.add(texel.scale(x0)), q = a.add(texel.scale(x1));
            double l = u0 / tile, r = (u0 + x1 - x0) / tile;
            put(p.x - side.x, p.y - side.y, p.z - side.z, l, 0);
            put(q.x - side.x, q.y - side.y, q.z - side.z, r, 0);
            put(q.x + side.x, q.y + side.y, q.z + side.z, r, 1);
            put(p.x + side.x, p.y + side.y, p.z + side.z, l, 1);
        }
    }

    // ---------------------------------------------------------------- shader packs

    /** Asked every frame: players switch packs while they play. */
    static boolean packActive() {
        if (PACK_IN_USE == null) return false;
        try {
            return (boolean) PACK_IN_USE.invoke();
        } catch (Throwable t) {
            return false;
        }
    }

    /** Iris and Oculus, by name, so the mod needs neither. */
    private static MethodHandle findPacks() {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            Object instance = lookup.findStatic(api, "getInstance", MethodType.methodType(api)).invoke();
            return lookup.findVirtual(api, "isShaderPackInUse", MethodType.methodType(boolean.class)).bindTo(instance);
        } catch (Throwable notInstalled) {
            return null;
        }
    }
}
