package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record CameraMenuActionPayload(String action, String name, String cameraId) implements CustomPayload {
    public static final Id<CameraMenuActionPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "camera_menu_action"));

    public static final PacketCodec<PacketByteBuf, CameraMenuActionPayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.STRING, CameraMenuActionPayload::action,
                    PacketCodecs.STRING, CameraMenuActionPayload::name,
                    PacketCodecs.STRING, CameraMenuActionPayload::cameraId,
                    CameraMenuActionPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
