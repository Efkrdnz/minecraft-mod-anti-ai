package com.example.examplemod.vfx;

/**
 * Where a shape sends its corners. Always four calls per quad.
 * Positions are relative to the camera, in blocks. UVs are 0..1 (or beyond, on a tiling axis).
 * One small adapter per Minecraft version implements this, so the shapes never change.
 */
public interface QuadSink {
    void vertex(float x, float y, float z, float u, float v);

    /** Packed light for the quads that follow. Ignored by sinks that are always full bright. */
    default void light(int packedLight) {
    }
}
