package com.z_mods.atm.network;

import com.z_mods.atm.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record GhostBlackoutPayload(int ticks) implements CustomPayload {
    public static final Id<GhostBlackoutPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "ghost_blackout"));

    public static final PacketCodec<RegistryByteBuf, GhostBlackoutPayload> CODEC =
            PacketCodec.of(GhostBlackoutPayload::write, GhostBlackoutPayload::new);

    public GhostBlackoutPayload(RegistryByteBuf buf) {
        this(buf.readInt());
    }

    private void write(RegistryByteBuf buf) {
        buf.writeInt(ticks);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
