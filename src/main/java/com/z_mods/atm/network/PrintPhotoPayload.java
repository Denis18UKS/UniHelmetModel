package com.z_mods.atm.network;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import static com.z_mods.atm.UniWorkwearModels.MOD_ID;

public record PrintPhotoPayload(boolean mainHand, int photoIndex) implements CustomPayload {
    public static final Id<PrintPhotoPayload> ID =
            new Id<>(Identifier.of(MOD_ID, "print_photo"));

    public static final PacketCodec<RegistryByteBuf, PrintPhotoPayload> CODEC =
            PacketCodec.of(PrintPhotoPayload::write, PrintPhotoPayload::new);

    public PrintPhotoPayload(RegistryByteBuf buf) {
        this(buf.readBoolean(), buf.readVarInt());
    }

    private void write(PacketByteBuf buf) {
        buf.writeBoolean(mainHand);
        buf.writeVarInt(photoIndex);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
