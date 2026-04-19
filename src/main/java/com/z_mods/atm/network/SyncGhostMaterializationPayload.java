package com.z_mods.atm.network;

import com.z_mods.atm.UniWorkwearModels;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.UUID;

public record SyncGhostMaterializationPayload(UUID playerUuid, int ticksLeft) implements CustomPayload {
    public static final Id<SyncGhostMaterializationPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "sync_ghost_materialization"));

    public static final PacketCodec<PacketByteBuf, SyncGhostMaterializationPayload> CODEC = PacketCodec.of(
            (value, buf) -> {
                buf.writeUuid(value.playerUuid);
                buf.writeInt(value.ticksLeft);
            },
            buf -> new SyncGhostMaterializationPayload(buf.readUuid(), buf.readInt())
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
