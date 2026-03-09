package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SubmitStoryDialogPreviewPayload(
        String entityName,
        String animationName
) implements CustomPayload {
    public static final Id<SubmitStoryDialogPreviewPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "submit_story_dialog_preview"));

    public static final PacketCodec<RegistryByteBuf, SubmitStoryDialogPreviewPayload> CODEC =
            PacketCodec.of(SubmitStoryDialogPreviewPayload::write, SubmitStoryDialogPreviewPayload::new);

    public SubmitStoryDialogPreviewPayload(RegistryByteBuf buf) {
        this(buf.readString(), buf.readString());
    }

    public void write(RegistryByteBuf buf) {
        buf.writeString(entityName);
        buf.writeString(animationName);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
