package com.dvsh_mods.uni_workwear_models.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record StoryNextPayload() implements CustomPayload {
    public static final CustomPayload.Id<StoryNextPayload> ID =
            new CustomPayload.Id<>(Identifier.of("uni_workwear_models", "story_next"));
    public static final PacketCodec<RegistryByteBuf, StoryNextPayload> CODEC =
            PacketCodec.unit(new StoryNextPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
