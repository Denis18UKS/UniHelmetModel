package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record OpenStoryTriggerNamePayload(String modeName, String suggestedName) implements CustomPayload {
    public static final Id<OpenStoryTriggerNamePayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "open_story_trigger_name"));

    public static final PacketCodec<RegistryByteBuf, OpenStoryTriggerNamePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, OpenStoryTriggerNamePayload::modeName,
            PacketCodecs.STRING, OpenStoryTriggerNamePayload::suggestedName,
            OpenStoryTriggerNamePayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
