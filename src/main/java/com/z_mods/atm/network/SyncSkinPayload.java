package com.dvsh_mods.uni_workwear_models.network;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.UUID;

public record SyncSkinPayload(UUID playerUuid, String skinName) implements CustomPayload {
    public static final CustomPayload.Id<SyncSkinPayload> ID = new CustomPayload.Id<>(Identifier.of("uni_workwear_models", "sync_skin"));
    
    public static final PacketCodec<PacketByteBuf, SyncSkinPayload> CODEC = PacketCodec.of(
        (value, buf) -> {
            buf.writeUuid(value.playerUuid);
            buf.writeString(value.skinName != null ? value.skinName : "");
        },
        buf -> new SyncSkinPayload(buf.readUuid(), buf.readString())
    );
    
    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}