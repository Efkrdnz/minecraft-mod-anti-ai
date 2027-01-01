package com.example.examplemod.editor;

import net.minecraft.network.FriendlyByteBuf;

/** Client to server: I swing, or: put this drawing on the item in my hand. An empty one takes it off. Only asked for, the server decides. */
public record SlashAsk(boolean save, byte[] drawing) {
    public static final SlashAsk SWING = new SlashAsk(false, new byte[0]);

    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(save);
        if (save) buf.writeByteArray(drawing);
    }

    public static SlashAsk read(FriendlyByteBuf buf) {
        return buf.readBoolean() ? new SlashAsk(true, buf.readByteArray(SlashDrawing.MOST_BYTES)) : SWING;
    }
}
