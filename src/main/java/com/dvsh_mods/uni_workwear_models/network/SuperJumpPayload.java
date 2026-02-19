package com.dvsh_mods.uni_workwear_models.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SuperJumpPayload() implements CustomPayload {
    public static final CustomPayload.Id<SuperJumpPayload> ID = new CustomPayload.Id<>(Identifier.of("uni_workwear_models", "super_jump"));
    public static final PacketCodec<RegistryByteBuf, SuperJumpPayload> CODEC = PacketCodec.unit(new SuperJumpPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}