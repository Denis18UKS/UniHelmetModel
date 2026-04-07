package com.z_mods.atm.network;

import com.z_mods.atm.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.UUID;

public record SyncGhostPossessionPayload(boolean active, boolean controller, UUID counterpartUuid, String counterpartName, int ticksLeft)
        implements CustomPayload {
    public static final Id<SyncGhostPossessionPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "sync_ghost_possession"));

    public static final PacketCodec<RegistryByteBuf, SyncGhostPossessionPayload> CODEC =
            PacketCodec.of(SyncGhostPossessionPayload::write, SyncGhostPossessionPayload::new);

    public SyncGhostPossessionPayload(RegistryByteBuf buf) {
        this(buf.readBoolean(), buf.readBoolean(), buf.readUuid(), buf.readString(), buf.readInt());
    }

    private void write(RegistryByteBuf buf) {
        buf.writeBoolean(active);
        buf.writeBoolean(controller);
        buf.writeUuid(counterpartUuid);
        buf.writeString(counterpartName == null ? "" : counterpartName);
        buf.writeInt(ticksLeft);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
