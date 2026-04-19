package com.z_mods.atm.network;

import com.z_mods.atm.UniWorkwearModels;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ActivateGhostMaterializationPayload() implements CustomPayload {
    public static final Id<ActivateGhostMaterializationPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "activate_ghost_materialization"));

    public static final PacketCodec<PacketByteBuf, ActivateGhostMaterializationPayload> CODEC = PacketCodec.unit(
            new ActivateGhostMaterializationPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
