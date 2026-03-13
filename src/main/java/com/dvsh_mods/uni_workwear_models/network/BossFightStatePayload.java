package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record BossFightStatePayload(boolean visible,
                                    float progress,
                                    int stage,
                                    int stages) implements CustomPayload {
    public static final Id<BossFightStatePayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "boss_fight_state"));

    public static final PacketCodec<PacketByteBuf, BossFightStatePayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.BOOL, BossFightStatePayload::visible,
                    PacketCodecs.FLOAT, BossFightStatePayload::progress,
                    PacketCodecs.VAR_INT, BossFightStatePayload::stage,
                    PacketCodecs.VAR_INT, BossFightStatePayload::stages,
                    BossFightStatePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
