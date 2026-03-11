package com.dvsh_mods.uni_workwear_models.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public record OpenCameraAdjustPayload(int entityId) implements CustomPayload {
    public static final Id<OpenCameraAdjustPayload> ID =
            new Id<>(Identifier.of(MOD_ID, "open_camera_adjust"));

    public static final PacketCodec<RegistryByteBuf, OpenCameraAdjustPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.INTEGER, OpenCameraAdjustPayload::entityId, OpenCameraAdjustPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
