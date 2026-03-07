package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SubmitStoryDialogEditorPayload(
        String triggerName,
        String dialogName,
        String serializedLines,
        boolean deleteRequested
) implements CustomPayload {
    public static final Id<SubmitStoryDialogEditorPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "submit_story_dialog_editor"));

    public static final PacketCodec<RegistryByteBuf, SubmitStoryDialogEditorPayload> CODEC =
            PacketCodec.of(SubmitStoryDialogEditorPayload::write, SubmitStoryDialogEditorPayload::new);

    public SubmitStoryDialogEditorPayload(RegistryByteBuf buf) {
        this(buf.readString(), buf.readString(), buf.readString(), buf.readBoolean());
    }

    public void write(RegistryByteBuf buf) {
        buf.writeString(triggerName);
        buf.writeString(dialogName);
        buf.writeString(serializedLines);
        buf.writeBoolean(deleteRequested);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
