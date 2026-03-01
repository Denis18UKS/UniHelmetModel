package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.armor.item.SonicHairItem;
import com.dvsh_mods.uni_workwear_models.init.ModSounds;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mixin(PlayerEntity.class)
public class PlayerSonicMovementMixin {
    @Unique
    private static final Map<UUID, Integer> NEXT_RUN_SOUND_TICK = new HashMap<>();
    @Unique
    private static final Map<UUID, Integer> NEXT_VOICE_SOUND_TICK = new HashMap<>();
    @Unique
    private static final Map<UUID, Boolean> PREV_ON_GROUND = new HashMap<>();

    @Inject(method = "tick", at = @At("TAIL"))
    private void uni_workwear_models$sonicMovement(CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        World world = player.getWorld();
        if (world.isClient) {
            return;
        }

        if (!isWearingSonicHair(player)) {
            clearState(player);
            return;
        }

        boolean sprinting = player.isSprinting();
        UUID id = player.getUuid();

        boolean wasOnGround = PREV_ON_GROUND.getOrDefault(id, player.isOnGround());
        boolean isOnGround = player.isOnGround();
        PREV_ON_GROUND.put(id, isOnGround);

        if (!sprinting) {
            return;
        }

        // Keep full player control: use vanilla speed effect instead of forced velocity steering.
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 10, 4, false, false, false));

        ServerWorld serverWorld = (ServerWorld) world;
        int now = player.age;

        if (wasOnGround && !isOnGround && player.getVelocity().y > 0.22D) {
            serverWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.SONIC_JUMP, SoundCategory.PLAYERS, 0.8F, 1.0F);
        }

        int nextRunTick = NEXT_RUN_SOUND_TICK.getOrDefault(id, 0);
        if (now >= nextRunTick) {
            serverWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.SONIC_RUN_LOOP, SoundCategory.PLAYERS, 0.55F, 1.0F);
            NEXT_RUN_SOUND_TICK.put(id, now + 8);
        }

        int nextVoiceTick = NEXT_VOICE_SOUND_TICK.getOrDefault(id, 0);
        if (now >= nextVoiceTick) {
            switch (serverWorld.random.nextInt(3)) {
                case 0 -> serverWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.SONIC_WO, SoundCategory.PLAYERS, 0.9F, 1.0F);
                case 1 -> serverWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.SONIC_WOHOO, SoundCategory.PLAYERS, 0.9F, 1.0F);
                default -> serverWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.SONIC_TOO_SLOW, SoundCategory.PLAYERS, 0.95F, 1.0F);
            }
            NEXT_VOICE_SOUND_TICK.put(id, now + 80 + serverWorld.random.nextInt(80));
        }
    }

    @Unique
    private static boolean isWearingSonicHair(PlayerEntity player) {
        ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);
        return helmet.getItem() instanceof SonicHairItem;
    }

    @Unique
    private static void clearState(PlayerEntity player) {
        UUID id = player.getUuid();
        NEXT_RUN_SOUND_TICK.remove(id);
        NEXT_VOICE_SOUND_TICK.remove(id);
        PREV_ON_GROUND.remove(id);
    }
}
