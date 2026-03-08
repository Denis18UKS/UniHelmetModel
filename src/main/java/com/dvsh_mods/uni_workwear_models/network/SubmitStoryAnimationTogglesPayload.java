package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SubmitStoryAnimationTogglesPayload(
        String serializedToggles
) implements CustomPayload {
    public static final Id<SubmitStoryAnimationTogglesPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "submit_story_animation_toggles"));

    public static final PacketCodec<RegistryByteBuf, SubmitStoryAnimationTogglesPayload> CODEC =
            PacketCodec.of(SubmitStoryAnimationTogglesPayload::write, SubmitStoryAnimationTogglesPayload::new);

    public SubmitStoryAnimationTogglesPayload(RegistryByteBuf buf) {
        this(buf.readString());
    }

    public void write(RegistryByteBuf buf) {
        buf.writeString(serializedToggles);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}

