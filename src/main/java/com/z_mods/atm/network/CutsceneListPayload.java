package com.z_mods.atm.network;

import com.z_mods.atm.UniWorkwearModels;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public record CutsceneListPayload(List<String> names) implements CustomPayload {
    public static final Id<CutsceneListPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "cutscene_list"));

    public static final PacketCodec<PacketByteBuf, CutsceneListPayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.collection(ArrayList::new, PacketCodecs.STRING),
                    CutsceneListPayload::names,
                    CutsceneListPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
