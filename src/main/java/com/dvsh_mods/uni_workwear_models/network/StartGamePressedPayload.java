package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record StartGamePressedPayload() implements CustomPayload {
    public static final Id<StartGamePressedPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "start_game_pressed"));

    public static final PacketCodec<RegistryByteBuf, StartGamePressedPayload> CODEC =
            PacketCodec.unit(new StartGamePressedPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
