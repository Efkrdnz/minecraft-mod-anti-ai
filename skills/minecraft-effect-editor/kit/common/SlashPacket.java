package com.example.examplemod.editor;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

/** Server to clients: a swing begins, or its edge has hurt somebody. The drawing is not in it: it is on the attacker's item. */
public record SlashPacket(boolean line, int attacker, float yaw, float pitch, boolean toLeft, int seed, Vec3 at, Vec3 way) {
    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(line);
        buf.writeVarInt(attacker);
        if (line) {
            for (double d : new double[]{at.x, at.y, at.z}) buf.writeDouble(d);
            for (double d : new double[]{way.x, way.y, way.z}) buf.writeFloat((float) d);
        } else {
            buf.writeFloat(yaw);
            buf.writeFloat(pitch);
            buf.writeBoolean(toLeft);
            buf.writeShort(seed);
        }
    }

    public static SlashPacket read(FriendlyByteBuf buf) {
        boolean line = buf.readBoolean();
        int attacker = buf.readVarInt();
        if (line) return new SlashPacket(true, attacker, 0, 0, true, 0, new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat()));
        return new SlashPacket(false, attacker, buf.readFloat(), buf.readFloat(), buf.readBoolean(), buf.readShort(), Vec3.ZERO, Vec3.ZERO);
    }
}
