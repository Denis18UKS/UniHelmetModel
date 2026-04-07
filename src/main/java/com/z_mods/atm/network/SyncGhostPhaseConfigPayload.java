package com.z_mods.atm.network;

import com.z_mods.atm.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SyncGhostPhaseConfigPayload(String data) implements CustomPayload {
    public static final Id<SyncGhostPhaseConfigPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "sync_ghost_phase_config"));

    public static final PacketCodec<RegistryByteBuf, SyncGhostPhaseConfigPayload> CODEC =
            PacketCodec.of(SyncGhostPhaseConfigPayload::write, SyncGhostPhaseConfigPayload::new);

    public SyncGhostPhaseConfigPayload(RegistryByteBuf buf) {
        this(buf.readString());
    }

    private void write(RegistryByteBuf buf) {
        buf.writeString(data == null ? "" : data);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
