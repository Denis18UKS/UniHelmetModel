package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SyncCurveDebugPayload(NbtCompound data) implements CustomPayload {
    public static final Id<SyncCurveDebugPayload> ID = new Id<>(
            Identifier.of(UniWorkwearModels.MOD_ID, "sync_curve_debug"));

    public static final PacketCodec<RegistryByteBuf, SyncCurveDebugPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.NBT_COMPOUND, SyncCurveDebugPayload::data,
            SyncCurveDebugPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
