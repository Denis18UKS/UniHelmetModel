package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SubmitStoryAnimationEditorPayload(
        String groupName,
        String serializedRows,
        boolean applyAfterSave
) implements CustomPayload {
    public static final Id<SubmitStoryAnimationEditorPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "submit_story_animation_editor"));

    public static final PacketCodec<RegistryByteBuf, SubmitStoryAnimationEditorPayload> CODEC =
            PacketCodec.of(SubmitStoryAnimationEditorPayload::write, SubmitStoryAnimationEditorPayload::new);

    public SubmitStoryAnimationEditorPayload(RegistryByteBuf buf) {
        this(buf.readString(), buf.readString(), buf.readBoolean());
    }

    public void write(RegistryByteBuf buf) {
        buf.writeString(groupName);
        buf.writeString(serializedRows);
        buf.writeBoolean(applyAfterSave);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
