package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record OpenStoryAnimationEditorPayload(
        String groupName,
        String serializedRows,
        String triggerOptions,
        String groupEntries,
        String animationToggleEntries,
        String entityOptions,
        String animationOptions
) implements CustomPayload {
    public static final Id<OpenStoryAnimationEditorPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "open_story_animation_editor"));

    public static final PacketCodec<RegistryByteBuf, OpenStoryAnimationEditorPayload> CODEC =
            PacketCodec.of(OpenStoryAnimationEditorPayload::write, OpenStoryAnimationEditorPayload::new);

    public OpenStoryAnimationEditorPayload(RegistryByteBuf buf) {
        this(buf.readString(), buf.readString(), buf.readString(), buf.readString(), buf.readString(), buf.readString(), buf.readString());
    }

    public void write(RegistryByteBuf buf) {
        buf.writeString(groupName);
        buf.writeString(serializedRows);
        buf.writeString(triggerOptions);
        buf.writeString(groupEntries);
        buf.writeString(animationToggleEntries);
        buf.writeString(entityOptions);
        buf.writeString(animationOptions);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
