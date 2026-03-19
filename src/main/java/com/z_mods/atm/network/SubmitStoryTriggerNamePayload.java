package com.z_mods.atm.network;

import com.z_mods.atm.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SubmitStoryTriggerNamePayload(String name) implements CustomPayload {
    public static final Id<SubmitStoryTriggerNamePayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "submit_story_trigger_name"));

    public static final PacketCodec<RegistryByteBuf, SubmitStoryTriggerNamePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, SubmitStoryTriggerNamePayload::name,
            SubmitStoryTriggerNamePayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
