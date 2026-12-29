package com.example.examplemod.vfx;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 1.21.1, NeoForge and Fabric. Wraps the plain record so that the record itself stays the same on 1.20.1. */
public record StopPayload(VfxStop msg) implements CustomPacketPayload {
    public static final Type<StopPayload> TYPE = new Type<>(VfxIds.id("vfx_stop"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StopPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> payload.msg().write(buf), buf -> new StopPayload(VfxStop.read(buf)));

    @Override
    public Type<StopPayload> type() {
        return TYPE;
    }
}
