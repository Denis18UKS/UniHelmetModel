package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.UUID;

public record SyncPlayerVisibilityPayload(UUID playerId, boolean visible) implements CustomPayload {
    public static final Id<SyncPlayerVisibilityPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "sync_player_visibility"));

    public static final PacketCodec<PacketByteBuf, SyncPlayerVisibilityPayload> CODEC = PacketCodec.of(
            (value, buf) -> {
                buf.writeUuid(value.playerId);
                buf.writeBoolean(value.visible);
            },
            buf -> new SyncPlayerVisibilityPayload(buf.readUuid(), buf.readBoolean())
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
