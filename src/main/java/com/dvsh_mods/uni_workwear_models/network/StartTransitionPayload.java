package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record StartTransitionPayload(int blackTicks, boolean clearChat, boolean forceHudHidden) implements CustomPayload {
    public static final Id<StartTransitionPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "start_transition"));

    public static final PacketCodec<PacketByteBuf, StartTransitionPayload> CODEC =
            PacketCodec.of(StartTransitionPayload::write, StartTransitionPayload::new);

    public StartTransitionPayload(PacketByteBuf buf) {
        this(buf.readInt(), buf.readBoolean(), buf.readBoolean());
    }

    public void write(PacketByteBuf buf) {
        buf.writeInt(blackTicks);
        buf.writeBoolean(clearChat);
        buf.writeBoolean(forceHudHidden);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
