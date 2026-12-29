package com.example.examplemod.vfx;

import net.minecraft.network.FriendlyByteBuf;

/** "This effect ends." With {@code fade} it plays its last frames, without it is gone at once. */
public record VfxStop(int key, boolean fade) {
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(key);
        buf.writeBoolean(fade);
    }

    public static VfxStop read(FriendlyByteBuf buf) {
        return new VfxStop(buf.readVarInt(), buf.readBoolean());
    }
}
