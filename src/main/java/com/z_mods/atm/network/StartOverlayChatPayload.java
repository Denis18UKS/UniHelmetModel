package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record StartOverlayChatPayload(String message, int color, int ttlTicks) implements CustomPayload {
    public static final Id<StartOverlayChatPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "start_overlay_chat"));

    public static final PacketCodec<PacketByteBuf, StartOverlayChatPayload> CODEC =
            PacketCodec.of(StartOverlayChatPayload::write, StartOverlayChatPayload::new);

    public StartOverlayChatPayload(PacketByteBuf buf) {
        this(buf.readString(), buf.readInt(), buf.readInt());
    }

    public void write(PacketByteBuf buf) {
        buf.writeString(message);
        buf.writeInt(color);
        buf.writeInt(ttlTicks);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
