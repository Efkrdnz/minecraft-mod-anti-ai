package com.example.examplemod.impact;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

/** Server to client. The loader's files wrap it. */
public record ImpactPacket(int kind, int settings, int attacker, int target, Vec3 at, Vec3 way, int seed) {
    /** WIND_UP: a swing starts. HIT: it lands. ALSO: one more target of the same blow. */
    static final int WIND_UP = 0, HIT = 1, ALSO = 2;

    public void write(FriendlyByteBuf buf) {
        buf.writeByte(kind);
        buf.writeByte(settings);
        buf.writeVarInt(attacker);
        buf.writeVarInt(target);
        buf.writeDouble(at.x).writeDouble(at.y).writeDouble(at.z);
        buf.writeFloat((float) way.x).writeFloat((float) way.y).writeFloat((float) way.z);
        buf.writeShort(seed);
    }

    public static ImpactPacket read(FriendlyByteBuf buf) {
        return new ImpactPacket(buf.readByte(), buf.readByte(), buf.readVarInt(), buf.readVarInt(),
                new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat()),
                buf.readShort() & 0xFFFF);
    }
}
