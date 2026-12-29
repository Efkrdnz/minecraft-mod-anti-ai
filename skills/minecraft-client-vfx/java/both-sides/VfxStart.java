package com.example.examplemod.vfx;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * "This effect began." About 40 bytes, sent once. Everything that must look the same for all
 * players is in here; everything else each client works out alone.
 *
 * @param key       names this one effect, so it can be stopped and is never started twice
 * @param startTick server game time of the first frame. May lie a few ticks ahead
 * @param seed      the only randomness. Never call a random generator for the shape on the client
 * @param ownerId   network id of the entity it follows, or -1
 * @param pos       world position. With an owner: where the owner was, used if the client does not know it
 */
public record VfxStart(int key, VfxKind kind, long startTick, int seed, int ownerId, Vec3 pos, float yaw, float pitch) {

    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(key);
        buf.writeVarInt(kind.ordinal());
        buf.writeVarLong(startTick);
        buf.writeInt(seed);
        buf.writeVarInt(ownerId + 1);               // VarInt spends 5 bytes on -1, so shift it to 0
        buf.writeDouble(pos.x);
        buf.writeDouble(pos.y);
        buf.writeDouble(pos.z);
        buf.writeByte(packAngle(yaw));
        buf.writeByte(packAngle(pitch));
    }

    public static VfxStart read(FriendlyByteBuf buf) {
        return new VfxStart(buf.readVarInt(), VfxKind.byId(buf.readVarInt()), buf.readVarLong(), buf.readInt(),
                buf.readVarInt() - 1, new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()),
                unpackAngle(buf.readByte()), unpackAngle(buf.readByte()));
    }

    public VfxStart at(Vec3 newPos) {
        return new VfxStart(key, kind, startTick, seed, ownerId, newPos, yaw, pitch);
    }

    private static int packAngle(float degrees) {
        return Mth.floor(degrees * 256 / 360);      // steps of 1.4 degrees
    }

    private static float unpackAngle(byte b) {
        return b * 360 / 256f;
    }
}
