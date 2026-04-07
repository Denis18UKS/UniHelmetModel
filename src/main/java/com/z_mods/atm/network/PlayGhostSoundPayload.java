package com.z_mods.atm.network;

import com.z_mods.atm.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PlayGhostSoundPayload(String soundId, float volume, float pitch) implements CustomPayload {
    public static final Id<PlayGhostSoundPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "play_ghost_sound"));

    public static final PacketCodec<RegistryByteBuf, PlayGhostSoundPayload> CODEC =
            PacketCodec.of(PlayGhostSoundPayload::write, PlayGhostSoundPayload::new);

    public PlayGhostSoundPayload(RegistryByteBuf buf) {
        this(buf.readString(), buf.readFloat(), buf.readFloat());
    }

    private void write(RegistryByteBuf buf) {
        buf.writeString(soundId);
        buf.writeFloat(volume);
        buf.writeFloat(pitch);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
