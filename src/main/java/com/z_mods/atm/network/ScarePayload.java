package com.dvsh_mods.uni_workwear_models.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ScarePayload(ScareType type) implements CustomPayload {

    public static final CustomPayload.Id<ScarePayload> ID =
            new CustomPayload.Id<>(Identifier.of("uni_workwear_models", "scare_packet"));

    public static final PacketCodec<RegistryByteBuf, ScarePayload> CODEC =
            PacketCodec.of(
                    (payload, buf) -> buf.writeEnumConstant(payload.type()),
                    buf -> new ScarePayload(buf.readEnumConstant(ScareType.class))
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
