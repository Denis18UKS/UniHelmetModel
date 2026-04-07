package com.z_mods.atm.network;

import com.z_mods.atm.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SyncGhostTypePayload(
        String ghostTypeId,
        String formerName,
        String deathStory,
        long cooldownOneMs,
        long cooldownTwoMs,
        long cooldownThreeMs,
        long cooldownFourMs,
        long cooldownFiveMs
) implements CustomPayload {
    public static final Id<SyncGhostTypePayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "sync_ghost_type"));

    public static final PacketCodec<RegistryByteBuf, SyncGhostTypePayload> CODEC =
            PacketCodec.of(SyncGhostTypePayload::write, SyncGhostTypePayload::new);

    public SyncGhostTypePayload(RegistryByteBuf buf) {
        this(
                buf.readString(),
                buf.readString(),
                buf.readString(),
                buf.readVarLong(),
                buf.readVarLong(),
                buf.readVarLong(),
                buf.readVarLong(),
                buf.readVarLong()
        );
    }

    private void write(RegistryByteBuf buf) {
        buf.writeString(ghostTypeId);
        buf.writeString(formerName);
        buf.writeString(deathStory);
        buf.writeVarLong(cooldownOneMs);
        buf.writeVarLong(cooldownTwoMs);
        buf.writeVarLong(cooldownThreeMs);
        buf.writeVarLong(cooldownFourMs);
        buf.writeVarLong(cooldownFiveMs);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
