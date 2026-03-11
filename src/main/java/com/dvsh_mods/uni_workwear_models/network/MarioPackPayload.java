package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record MarioPackPayload(boolean enable) implements CustomPayload {
    public static final Id<MarioPackPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "mario_pack"));

    public static final PacketCodec<PacketByteBuf, MarioPackPayload> CODEC =
            PacketCodec.of(MarioPackPayload::write, MarioPackPayload::new);

    public MarioPackPayload(PacketByteBuf buf) {
        this(buf.readBoolean());
    }

    public void write(PacketByteBuf buf) {
        buf.writeBoolean(enable);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
