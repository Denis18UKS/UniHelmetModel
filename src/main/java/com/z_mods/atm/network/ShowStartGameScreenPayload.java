package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ShowStartGameScreenPayload(String buttonText, String subtitle) implements CustomPayload {
    public static final Id<ShowStartGameScreenPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "show_start_game_screen"));

    public static final PacketCodec<RegistryByteBuf, ShowStartGameScreenPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, ShowStartGameScreenPayload::buttonText,
            PacketCodecs.STRING, ShowStartGameScreenPayload::subtitle,
            ShowStartGameScreenPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
