package com.dvsh_mods.uni_workwear_models.network;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public record GlitchPayload(boolean active) implements CustomPayload {
    public static final CustomPayload.Id<GlitchPayload> ID = new CustomPayload.Id<>(Identifier.of(MOD_ID, "glitch"));
    public static final PacketCodec<PacketByteBuf, GlitchPayload> CODEC = 
        PacketCodec.of(GlitchPayload::write, GlitchPayload::new);

    public GlitchPayload(PacketByteBuf buf) {
        this(buf.readBoolean());
    }

    public void write(PacketByteBuf buf) {
        buf.writeBoolean(active);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}