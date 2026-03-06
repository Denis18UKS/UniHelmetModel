package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record OpenStoryTriggerEditorPayload(
        String originalName,
        String name,
        String modeName,
        String positionSummary,
        String dialogName,
        String dialogScript,
        boolean visible,
        boolean enabled,
        boolean oneShot
) implements CustomPayload {
    public static final Id<OpenStoryTriggerEditorPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "open_story_trigger_editor"));

    public static final PacketCodec<RegistryByteBuf, OpenStoryTriggerEditorPayload> CODEC =
            PacketCodec.of(OpenStoryTriggerEditorPayload::write, OpenStoryTriggerEditorPayload::new);

    public OpenStoryTriggerEditorPayload(RegistryByteBuf buf) {
        this(
                buf.readString(),
                buf.readString(),
                buf.readString(),
                buf.readString(),
                buf.readString(),
                buf.readString(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean()
        );
    }

    public void write(RegistryByteBuf buf) {
        buf.writeString(originalName);
        buf.writeString(name);
        buf.writeString(modeName);
        buf.writeString(positionSummary);
        buf.writeString(dialogName);
        buf.writeString(dialogScript);
        buf.writeBoolean(visible);
        buf.writeBoolean(enabled);
        buf.writeBoolean(oneShot);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
