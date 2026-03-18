package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record OpenStoryDialogEditorPayload(
        String triggerName,
        String dialogName,
        String serializedLines,
        String animationOptions,
        String dialogEntries,
        String triggerOptions,
        String triggerCatalog,
        String phaseOptions,
        String activePhase
) implements CustomPayload {
    public static final Id<OpenStoryDialogEditorPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "open_story_dialog_editor"));

    public static final PacketCodec<RegistryByteBuf, OpenStoryDialogEditorPayload> CODEC =
            PacketCodec.of(OpenStoryDialogEditorPayload::write, OpenStoryDialogEditorPayload::new);

    public OpenStoryDialogEditorPayload(RegistryByteBuf buf) {
        this(buf.readString(), buf.readString(), buf.readString(), buf.readString(), buf.readString(), buf.readString(), buf.readString(), buf.readString(), buf.readString());
    }

    public void write(RegistryByteBuf buf) {
        buf.writeString(triggerName);
        buf.writeString(dialogName);
        buf.writeString(serializedLines);
        buf.writeString(animationOptions);
        buf.writeString(dialogEntries);
        buf.writeString(triggerOptions);
        buf.writeString(triggerCatalog);
        buf.writeString(phaseOptions);
        buf.writeString(activePhase);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
