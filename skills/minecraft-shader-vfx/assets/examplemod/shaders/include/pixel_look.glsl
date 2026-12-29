// pixel_look.glsl - makes a shader's output sit on the Minecraft pixel grid.
// Put it at assets/<modid>/shaders/include/pixel_look.glsl and write, after #version:
//     #moj_import <examplemod:pixel_look.glsl>
// Works in vertex and fragment shaders. No uniforms, no samplers of its own, no #version line.
// Functions that need dFdx/fwidth live in pixel_look_frag.glsl.
// Order: grid -> cell -> frame -> scroll -> shape -> index -> palette -> alpha cut -> light -> fog.
// A "cell" is a whole-number texel coordinate: (0,0), (1,0), ... Its middle is cell + 0.5, which
// is the "t" that drawn_shape.glsl works in.
#ifndef PX_PIXEL_LOOK
#define PX_PIXEL_LOOK

// ---------- 1. grid ----------

// Texel count of a quad. sizeBlocks = the quad's size in blocks, density = texels per block (16).
vec2 px_grid(vec2 sizeBlocks, float density) {
    return max(floor(sizeBlocks * density + 0.5), vec2(1.0));
}

// Cell of a 0..1 uv. The clamp stops uv == 1.0 from making an extra row.
vec2 px_cell(vec2 uv, vec2 grid) {
    return clamp(floor(uv * grid), vec2(0.0), grid - 1.0);
}

// Cell of a uv that repeats past 1.0 (beams, ribbons).
vec2 px_cell_tiled(vec2 uv, vec2 grid) {
    return floor(uv * grid);
}

// Middle of a cell, back in 0..1 uv. Evaluate every shape here, never at the raw uv.
vec2 px_center(vec2 cell, vec2 grid) {
    return (cell + 0.5) / grid;
}

// Shortcut: raw uv -> uv of the middle of its texel.
vec2 px_snap(vec2 uv, vec2 grid) {
    return px_center(px_cell(uv, grid), grid);
}

// Cell of a position measured in blocks from the effect's own origin (NOT from the camera).
// normal = surface normal. The half-texel push keeps a flat face from flickering between two rows.
vec3 px_cell_world(vec3 localPos, vec3 normal, float density) {
    return floor(localPos * density - normal * 0.5);
}

// For the vertex shader: grow or shrink a centred quad only in whole texels per side.
float px_step_size(float sizeBlocks, float density) {
    return max(floor(sizeBlocks * density * 0.5 + 0.5), 1.0) * 2.0 / density;
}

// ---------- 2. time ----------

// GameTime runs 0..1 over 24000 ticks. The 0.01 absorbs float error at tick edges.
float px_ticks(float gameTime) {
    return gameTime * 24000.0 + 0.01;
}

// Whole frame number. ticksPerFrame 2.0 = 10 fps. offsetTicks: a different whole number per
// effect, so neighbours do not change on the same tick.
float px_frame(float ticks, float ticksPerFrame, float offsetTicks) {
    return floor((ticks + offsetTicks) / ticksPerFrame);
}

// Progress 0..1 of a one-shot effect, held for each frame. Feed it the effect's own age.
float px_progress(float ageTicks, float lifeTicks, float ticksPerFrame) {
    float frames = max(floor(lifeTicks / ticksPerFrame), 1.0);
    float f = clamp(floor((ageTicks + 0.01) / ticksPerFrame), 0.0, frames - 1.0);
    return f / max(frames - 1.0, 1.0);
}

// Scroll by whole texels only. texelsPerFrame may be a fraction; the result never is.
vec2 px_scroll(vec2 cell, vec2 texelsPerFrame, float frame) {
    return cell + floor(texelsPerFrame * frame + 0.5);
}

// ---------- 3. shade index ----------

// 0..1 value -> shade number 0 .. steps-1, evenly spaced.
int px_index(float v, int steps) {
    return int(clamp(floor(v * float(steps)), 0.0, float(steps - 1)));
}

// Same with hand-set cut points, which look less computed than even ones.
int px_index4(float v, vec3 cuts) {
    return int(step(cuts.x, v) + step(cuts.y, v) + step(cuts.z, v));
}
int px_index5(float v, vec4 cuts) {
    return px_index4(v, cuts.xyz) + int(step(cuts.w, v));
}

// Ordered dither thresholds, average 0.5. The cell must be a texel cell, not gl_FragCoord.
float px_bayer2(vec2 cell) {
    vec2 p = mod(cell, 2.0);
    return (mod(p.x * 2.0 + p.y * 3.0, 4.0) + 0.5) / 4.0;
}
float px_bayer4(vec2 cell) {
    return px_bayer2(floor(cell * 0.5)) * 0.25 + px_bayer2(cell) - 0.125;
}

// Shade number with a dithered seam. width is the part of each band that is dithered:
// 0.0 = hard edge, 0.3 = narrow seam, 1.0 = dither everywhere (looks wrong in Minecraft).
int px_index_dither(float v, int steps, float bayer, float width) {
    return px_index(v + (bayer - 0.5) * width / float(steps), steps);
}

// ---------- 4. palette ----------

// One colour from a ramp texture: x = shade (0 is darkest), row = variant or element.
// texelFetch ignores filtering and wrapping, so the colour is exact.
vec4 px_ramp(sampler2D ramp, int index, int row) {
    ivec2 size = textureSize(ramp, 0);
    return texelFetch(ramp, clamp(ivec2(index, row), ivec2(0), size - 1), 0);
}

// Ramp written in the shader, for when no texture slot is free.
vec3 px_ramp4(int i, vec3 c0, vec3 c1, vec3 c2, vec3 c3) {
    return i <= 0 ? c0 : (i == 1 ? c1 : (i == 2 ? c2 : c3));
}

// Nearest ramp colour to any colour. For recolouring something you did not draw.
vec3 px_nearest(sampler2D ramp, int row, vec3 color) {
    int n = textureSize(ramp, 0).x;
    vec3 best = vec3(0.0);
    float bestDist = 1e9;
    for (int i = 0; i < n; i++) {
        vec3 c = texelFetch(ramp, ivec2(i, row), 0).rgb;
        vec3 d = (c - color) * vec3(0.55, 0.77, 0.33); // rough eye weighting
        float dist = dot(d, d);
        if (dist < bestDist) { bestDist = dist; best = c; }
    }
    return best;
}

// ---------- 5. alpha ----------

// Hard edge: 0 or 1. Discard when it returns 0.
float px_cut(float a, float threshold) {
    return step(threshold, a);
}

// Few levels: with levels = 3 the result is 0, 1/3, 2/3 or 1.
float px_alpha_steps(float a, float levels) {
    return floor(clamp(a, 0.0, 1.0) * levels + 0.5) / levels;
}

// ---------- 6. world light and fog ----------

// 1.0 for the brightest shades (index >= firstGlowing), else 0.0. No half-glowing texels.
float px_emissive(int index, int firstGlowing) {
    return index >= firstGlowing ? 1.0 : 0.0;
}

// lightColor = lightmap colour at this spot. Glowing texels ignore it.
vec3 px_light(vec3 color, vec3 lightColor, float emissive) {
    return color * mix(lightColor, vec3(1.0), emissive);
}

// 0 near, 1 in full fog.
float px_fog_amount(float dist, float fogStart, float fogEnd) {
    if (dist <= fogStart) return 0.0;       // hand and GUI: the game switches fog off with a huge fogStart
    return dist < fogEnd ? smoothstep(fogStart, fogEnd, dist) : 1.0;
}

// Normal and cutout blending: go to the fog colour.
vec3 px_fog(vec3 color, float amount, vec4 fogColor) {
    return mix(color, fogColor.rgb, amount * fogColor.a);
}

// Additive blending: go to black. Going to the fog colour would add fog twice.
vec3 px_fog_additive(vec3 color, float amount, float fogAlpha) {
    return color * (1.0 - amount * fogAlpha);
}

#endif // PX_PIXEL_LOOK
