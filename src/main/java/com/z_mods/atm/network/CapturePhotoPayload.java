package com.dvsh_mods.uni_workwear_models.network;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public record CapturePhotoPayload(boolean mainHand, int width, int height, byte[] pngBytes) implements CustomPayload {
    public static final Id<CapturePhotoPayload> ID =
            new Id<>(Identifier.of(MOD_ID, "capture_photo"));

    public static final PacketCodec<RegistryByteBuf, CapturePhotoPayload> CODEC =
            PacketCodec.of(CapturePhotoPayload::write, CapturePhotoPayload::new);

    public CapturePhotoPayload(RegistryByteBuf buf) {
        this(buf.readBoolean(), buf.readVarInt(), buf.readVarInt(), buf.readByteArray());
    }

    private void write(PacketByteBuf buf) {
        buf.writeBoolean(mainHand);
        buf.writeVarInt(width);
        buf.writeVarInt(height);
        buf.writeByteArray(pngBytes);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
