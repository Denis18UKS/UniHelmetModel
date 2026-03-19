package com.z_mods.atm.network;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.UUID;

public record SyncRolePayload(UUID playerUuid, String role) implements CustomPayload {
    public static final CustomPayload.Id<SyncRolePayload> ID = new CustomPayload.Id<>(Identifier.of("atm", "sync_role"));
    
    public static final PacketCodec<PacketByteBuf, SyncRolePayload> CODEC = PacketCodec.of(
        (value, buf) -> {
            buf.writeUuid(value.playerUuid);
            buf.writeString(value.role != null ? value.role : "");
        },
        buf -> new SyncRolePayload(buf.readUuid(), buf.readString())
    );
    
    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}