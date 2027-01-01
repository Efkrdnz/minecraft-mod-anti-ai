package com.example.examplemod.boss;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;

/** Server to client. The loader's files wrap it. */
public record BossPacket(int kind, int settings, int entity, int state, int attack, int phase, int age, int warn, int travel, int seed, BossZone zone, UUID bar) {
    /** ACT: the boss does something. MARK: an area is announced. CLEAR: all its marks crumble. BAR: this health bar belongs to this boss. */
    static final int ACT = 0, MARK = 1, CLEAR = 2, BAR = 3;
    /** Instead of an attack. */
    static final int NONE = -3, RIM = -2, EDGE = -1;

    static BossPacket act(BossSettings s, int entity, int state, int attack, int phase, int age) {
        return new BossPacket(ACT, s.id, entity, state, attack, phase, age, 0, 0, 0, null, null);
    }

    static BossPacket mark(BossSettings s, int entity, int attack, int age, int warn, int travel, int seed, BossZone zone) {
        return new BossPacket(MARK, s.id, entity, 0, attack, 0, age, warn, travel, seed, zone, null);
    }

    /** all: also the line round the arena and the burning edge. */
    static BossPacket clear(BossSettings s, int entity, boolean all) {
        return new BossPacket(CLEAR, s.id, entity, all ? 1 : 0, NONE, 0, 0, 0, 0, 0, null, null);
    }

    static BossPacket bar(BossSettings s, int entity, UUID bar) {
        return new BossPacket(BAR, s.id, entity, 0, NONE, 0, 0, 0, 0, 0, null, bar);
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeByte(kind);
        buf.writeByte(settings);
        buf.writeVarInt(entity);
        buf.writeByte(state);
        buf.writeByte(attack);
        buf.writeByte(phase);
        buf.writeVarInt(age);
        buf.writeVarInt(warn);
        buf.writeVarInt(travel);
        buf.writeInt(seed);
        buf.writeBoolean(zone != null);
        if (zone != null) {
            buf.writeByte(zone.shape);
            for (double d : new double[]{zone.x, zone.y, zone.z, zone.size, zone.inner, zone.degrees, zone.width, zone.dirX, zone.dirZ, zone.up, zone.down}) buf.writeDouble(d);
        }
        buf.writeBoolean(bar != null);
        if (bar != null) buf.writeUUID(bar);
    }

    public static BossPacket read(FriendlyByteBuf buf) {
        int kind = buf.readByte(), settings = buf.readByte(), entity = buf.readVarInt(), state = buf.readByte(), attack = buf.readByte(), phase = buf.readByte();
        int age = buf.readVarInt(), warn = buf.readVarInt(), travel = buf.readVarInt(), seed = buf.readInt();
        BossZone zone = null;
        if (buf.readBoolean()) {
            int shape = buf.readByte();
            double[] d = new double[11];
            for (int i = 0; i < d.length; i++) d[i] = buf.readDouble();
            zone = new BossZone(shape, d[0], d[1], d[2], d[3], d[4], d[5], d[6], d[7], d[8], d[9], d[10]);
        }
        return new BossPacket(kind, settings, entity, state, attack, phase, age, warn, travel, seed, zone, buf.readBoolean() ? buf.readUUID() : null);
    }
}
