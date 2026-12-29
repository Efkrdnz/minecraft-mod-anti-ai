// pixel_look_frag.glsl - the parts that need screen derivatives. FRAGMENT SHADERS ONLY.
// Does not depend on pixel_look.glsl.
#ifndef PX_PIXEL_LOOK_FRAG
#define PX_PIXEL_LOOK_FRAG

// Texels covered by one screen pixel. Below 1 = texels are bigger than pixels (close up).
// Pass the RAW interpolated uv: a snapped or polar uv has jumps and gives garbage at the seams.
float pxf_texels_per_pixel(vec2 rawUv, vec2 grid) {
    vec2 w = fwidth(rawUv * grid);
    return max(w.x, w.y);
}

// Halve the grid each time texels get smaller than a pixel, like a mip level.
// Stops far-away sparkle. Does nothing close up, so the 16 per block density stays.
vec2 pxf_lod_grid(vec2 rawUv, vec2 grid) {
    float lod = max(ceil(log2(max(pxf_texels_per_pixel(rawUv, grid), 1e-6))), 0.0);
    return max(floor(grid / exp2(lod) + 0.5), vec2(1.0));
}

// 1 close up, 0 once detail is finer than a pixel. Multiply noise strength by it.
float pxf_detail(vec2 rawUv, vec2 grid) {
    return 1.0 - smoothstep(0.5, 1.0, pxf_texels_per_pixel(rawUv, grid));
}

// Move a varying (world position, light, normal) to the middle of the current texel, so
// anything worked out from it changes per texel. grid is the grid the texture uses.
// Valid inside one triangle only; the clamp hides blow-ups at grazing angles.
vec3 pxf_to_texel(vec3 value, vec2 rawUv, vec2 grid) {
    vec2 uv = rawUv * grid;
    vec2 toCenter = floor(uv) + 0.5 - uv;
    vec2 dx = dFdx(uv);
    vec2 dy = dFdy(uv);
    float det = dx.x * dy.y - dx.y * dy.x;
    if (abs(det) < 1e-9) return value;
    vec2 pixels = vec2(dy.y * toCenter.x - dy.x * toCenter.y,
                       dx.x * toCenter.y - dx.y * toCenter.x) / det;
    pixels = clamp(pixels, vec2(-64.0), vec2(64.0));
    return value + dFdx(value) * pixels.x + dFdy(value) * pixels.y;
}

#endif // PX_PIXEL_LOOK_FRAG
