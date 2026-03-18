package com.dvsh_mods.uni_workwear_models.network;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record RingCourseStatePayload(boolean active, int current, int total) implements CustomPayload {
    public static final Id<RingCourseStatePayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "ring_course_state"));

    public static final PacketCodec<PacketByteBuf, RingCourseStatePayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.BOOL, RingCourseStatePayload::active,
                    PacketCodecs.VAR_INT, RingCourseStatePayload::current,
                    PacketCodecs.VAR_INT, RingCourseStatePayload::total,
                    RingCourseStatePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
