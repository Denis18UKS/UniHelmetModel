package com.dvsh_mods.uni_workwear_models.network;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SyncSonicRingsPayload(
        int personalRings,
        int totalRings,
        int personalGoal,
        int totalGoal,
        int marioCoins,
        int reactiveBalance,
        int gorgonaDust
) implements CustomPayload {
    public static final CustomPayload.Id<SyncSonicRingsPayload> ID =
            new CustomPayload.Id<>(Identifier.of("uni_workwear_models", "sync_sonic_rings"));

    public static final PacketCodec<PacketByteBuf, SyncSonicRingsPayload> CODEC = PacketCodec.of(
            (value, buf) -> {
                buf.writeVarInt(value.personalRings);
                buf.writeVarInt(value.totalRings);
                buf.writeVarInt(value.personalGoal);
                buf.writeVarInt(value.totalGoal);
                buf.writeVarInt(value.marioCoins);
                buf.writeVarInt(value.reactiveBalance);
                buf.writeVarInt(value.gorgonaDust);
            },
            buf -> new SyncSonicRingsPayload(
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt()
            )
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
