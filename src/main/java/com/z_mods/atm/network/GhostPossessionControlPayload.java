package com.z_mods.atm.network;

import com.z_mods.atm.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record GhostPossessionControlPayload(float forward, float sideways, boolean jumping, float yaw) implements CustomPayload {
    public static final Id<GhostPossessionControlPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "ghost_possession_control"));

    public static final PacketCodec<RegistryByteBuf, GhostPossessionControlPayload> CODEC =
            PacketCodec.of(GhostPossessionControlPayload::write, GhostPossessionControlPayload::new);

    public GhostPossessionControlPayload(RegistryByteBuf buf) {
        this(buf.readFloat(), buf.readFloat(), buf.readBoolean(), buf.readFloat());
    }

    private void write(RegistryByteBuf buf) {
        buf.writeFloat(forward);
        buf.writeFloat(sideways);
        buf.writeBoolean(jumping);
        buf.writeFloat(yaw);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
