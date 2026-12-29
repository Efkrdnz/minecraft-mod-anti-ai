// zone_fx.glsl - what shields, auras, rifts and domains share. FRAGMENT SHADERS ONLY.
// Import pixel_look.glsl, pixel_look_frag.glsl and drawn_shape.glsl first.
//
// Contract for every shader in this folder (see ZoneMeshes.java):
//   UV0   = position on the surface in BLOCKS, so 1.0 is always 16 texels, at any size.
//   Color = four data bytes, not a tint. The mesh writes the same value to all four corners of
//           a quad and the vertex shader passes them on with `flat`.
#define Z_DENSITY 16.0

// Texels per block after a mip-like step down with distance: 16, 8, 4 ... never a fraction.
float z_density(vec2 blockUv) {
    vec2 w = fwidth(blockUv * Z_DENSITY);
    float lod = clamp(ceil(log2(max(max(w.x, w.y), 1e-6))), 0.0, 3.0);
    return Z_DENSITY / exp2(lod);
}

// Texel centre in 16-per-block units, whatever step z_density() is on.
vec2 z_texel(vec2 blockUv) {
    float d = z_density(blockUv);
    return (floor(blockUv * d) + 0.5) * (Z_DENSITY / d);
}

// A varying moved to the middle of its texel, for uv given in blocks.
vec3 z_snap(vec3 value, vec2 blockUv) {
    return pxf_to_texel(value, blockUv, vec2(z_density(blockUv)));
}

// Spreads one seed byte into a full seed. Neighbouring bytes give unrelated casts.
uint z_seed(int b) {
    return asy_mix(uint(b) * 2654435761u + 12345u);
}

// Where the view ray meets a plane `depth` blocks behind this surface, in the surface's own
// uv (blocks). Works for any orientation: the surface axes come from screen derivatives.
// Asked once per surface texel, so the depth moves in whole texels and stays on the pixel grid.
// Pass the raw varyings.
vec2 z_behind(vec2 blockUv, vec3 viewPos, float depth) {
    vec3 px = dFdx(viewPos), py = dFdy(viewPos);
    vec2 ux = dFdx(blockUv), uy = dFdy(blockUv);
    float det = ux.x * uy.y - ux.y * uy.x;
    if (abs(det) < 1e-12) return blockUv;
    vec3 axisU = (px * uy.y - py * ux.y) / det;      // view-space step for one block of u
    vec3 axisV = (py * ux.x - px * uy.x) / det;
    vec3 n = normalize(cross(axisU, axisV));
    vec3 ray = normalize(z_snap(viewPos, blockUv));
    float facing = max(abs(dot(ray, n)), 0.18);      // limit the slide at grazing angles
    vec2 slide = vec2(dot(ray, axisU) / dot(axisU, axisU), dot(ray, axisV) / dot(axisV, axisV));
    return z_texel(blockUv) / Z_DENSITY + slide * depth / facing;
}

// Inside of a rift, pool or hole: three flat layers at real depths. Returns a palette step 0..3.
// Layer drift is one texel at a time, at unrelated speeds, so the sky has no visible loop.
int z_void(vec2 blockUv, vec3 viewPos, float ticks, uint seed) {
    int shade = 0;
    for (int i = 2; i >= 0; i--) {
        float depth = i == 0 ? 0.5 : (i == 1 ? 1.6 : 4.0);
        float density = i == 0 ? 12.0 : (i == 1 ? 8.0 : 5.0);    // never finer than a surface texel
        uint s = seed + uint(i) * 311u;
        vec2 drift = i == 0 ? vec2(-1.0, 3.0) / 31.0 : (i == 1 ? vec2(2.0, 1.0) / 47.0 : vec2(-1.0, 0.0) / 83.0);
        vec2 c = floor(z_behind(blockUv, viewPos, depth) * density + floor(drift * ticks)) + 0.5;
        if (i == 2 && asy_even(asy_noise(c + floor(c.yx * 0.4), 5.0, s)) > 0.72) shade = 1;
        // stars gather in some places and leave others empty
        float crowd = asy_even(asy_noise(c, 13.0, s + 5u));
        float chance = crowd > 0.55 ? 0.030 : 0.003;
        ivec2 id = ivec2(floor(c));
        if (asy_rand(id, s + 9u) < chance) {
            float lit = asy_flicker(ticks, id.x * 7 + id.y * 131, 17.0, s);
            shade = max(shade, lit < 0.2 ? 1 : (i == 0 && lit > 0.5 ? 3 : 2));
        }
    }
    return shade;
}
