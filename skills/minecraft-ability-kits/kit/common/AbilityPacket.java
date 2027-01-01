package com.example.examplemod.ability;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

/** Server to client. The loader's files wrap it. n, a and b mean what the ability says. */
public record AbilityPacket(int kind, int cast, int settings, int caster, int seed, int age, int n, Vec3 a, Vec3 b) {
    /** START: a cast begins, or is already so many ticks old for who comes late. EVENT: something happened in it. HIT: n = the entity that was hurt,
     *  a = which way it is thrown, b.x = ticks it is held. END: it is over, or breaks off. */
    static final int START = 0, EVENT = 1, HIT = 2, END = 3;

    public void write(FriendlyByteBuf buf) {
        buf.writeByte(kind);
        buf.writeVarInt(cast);
        buf.writeByte(settings);
        buf.writeVarInt(caster);
        buf.writeByte(seed);
        buf.writeVarInt(age);
        buf.writeVarInt(n);
        buf.writeDouble(a.x).writeDouble(a.y).writeDouble(a.z);
        buf.writeDouble(b.x).writeDouble(b.y).writeDouble(b.z);
    }

    public static AbilityPacket read(FriendlyByteBuf buf) {
        return new AbilityPacket(buf.readByte(), buf.readVarInt(), buf.readByte(), buf.readVarInt(), buf.readByte() & 255, buf.readVarInt(), buf.readVarInt(),
                new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()));
    }
}
