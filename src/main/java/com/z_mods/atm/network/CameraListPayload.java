package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public record CameraListPayload(List<CameraInfo> cameras) implements CustomPayload {
    public static final Id<CameraListPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "camera_list"));

    public static final PacketCodec<PacketByteBuf, CameraListPayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.collection(ArrayList::new, CameraInfo.CODEC),
                    CameraListPayload::cameras,
                    CameraListPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    public record CameraInfo(String id, String name) {
        public static final PacketCodec<PacketByteBuf, CameraInfo> CODEC =
                PacketCodec.tuple(
                        PacketCodecs.STRING, CameraInfo::id,
                        PacketCodecs.STRING, CameraInfo::name,
                        CameraInfo::new);
    }
}
