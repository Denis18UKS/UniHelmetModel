package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SubmitStoryTriggerEditorPayload(
        String originalName,
        String name,
        String dialogName,
        String dialogScript,
        boolean visible,
        boolean enabled,
        boolean oneShot
) implements CustomPayload {
    public static final Id<SubmitStoryTriggerEditorPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "submit_story_trigger_editor"));

    public static final PacketCodec<RegistryByteBuf, SubmitStoryTriggerEditorPayload> CODEC =
            PacketCodec.of(SubmitStoryTriggerEditorPayload::write, SubmitStoryTriggerEditorPayload::new);

    public SubmitStoryTriggerEditorPayload(RegistryByteBuf buf) {
        this(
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
