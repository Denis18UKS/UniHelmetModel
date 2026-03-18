package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record SyncLoopCurvePayload(UUID playerId, String curveName, float progress) implements CustomPayload {
    public static final Id<SyncLoopCurvePayload> ID = new Id<>(
            Identifier.of(UniWorkwearModels.MOD_ID, "sync_loop_curve"));

    public static final PacketCodec<RegistryByteBuf, SyncLoopCurvePayload> CODEC = PacketCodec.tuple(
            Uuids.PACKET_CODEC, SyncLoopCurvePayload::playerId,
            PacketCodecs.STRING, SyncLoopCurvePayload::curveName,
            PacketCodecs.FLOAT, SyncLoopCurvePayload::progress,
            SyncLoopCurvePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
