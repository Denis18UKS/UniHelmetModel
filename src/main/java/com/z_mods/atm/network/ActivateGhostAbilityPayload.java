package com.z_mods.atm.network;

import com.z_mods.atm.UniWorkwearModels;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ActivateGhostAbilityPayload(int slot, String soundId) implements CustomPayload {
    public static final Id<ActivateGhostAbilityPayload> ID =
            new Id<>(Identifier.of(UniWorkwearModels.MOD_ID, "activate_ghost_ability"));

    public static final PacketCodec<RegistryByteBuf, ActivateGhostAbilityPayload> CODEC =
            PacketCodec.of(ActivateGhostAbilityPayload::write, ActivateGhostAbilityPayload::new);

    public ActivateGhostAbilityPayload(RegistryByteBuf buf) {
        this(buf.readInt(), buf.readString());
    }

    private void write(RegistryByteBuf buf) {
        buf.writeInt(slot);
        buf.writeString(soundId == null ? "" : soundId);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
