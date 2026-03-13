package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record CameraViewModePayload(boolean active, boolean hideHud) implements CustomPayload {
    public static final Id<CameraViewModePayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "camera_view_mode"));

    public static final PacketCodec<PacketByteBuf, CameraViewModePayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.BOOL, CameraViewModePayload::active,
                    PacketCodecs.BOOL, CameraViewModePayload::hideHud,
                    CameraViewModePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
