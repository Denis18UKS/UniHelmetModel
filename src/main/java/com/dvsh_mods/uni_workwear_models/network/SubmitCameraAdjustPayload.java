package com.dvsh_mods.uni_workwear_models.network;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public record SubmitCameraAdjustPayload(int entityId,
                                        double dx,
                                        double dy,
                                        double dz,
                                        float dyaw,
                                        float dpitch) implements CustomPayload {
    public static final Id<SubmitCameraAdjustPayload> ID =
            new Id<>(Identifier.of(MOD_ID, "submit_camera_adjust"));

    public static final PacketCodec<RegistryByteBuf, SubmitCameraAdjustPayload> CODEC =
            PacketCodec.of(SubmitCameraAdjustPayload::write, SubmitCameraAdjustPayload::new);

    public SubmitCameraAdjustPayload(RegistryByteBuf buf) {
        this(buf.readInt(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readFloat(),
                buf.readFloat());
    }

    public void write(PacketByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeDouble(dx);
        buf.writeDouble(dy);
        buf.writeDouble(dz);
        buf.writeFloat(dyaw);
        buf.writeFloat(dpitch);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
