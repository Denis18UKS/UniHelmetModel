package com.dvsh_mods.uni_workwear_models.armor.item;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class GertyAttackHandler {

    public static void register() {
        AttackEntityCallback.EVENT.register((
                PlayerEntity player,
                World world,
                Hand hand,
                Entity entity,
                @Nullable EntityHitResult hitResult
        ) -> {
            if (!world.isClient && player instanceof ServerPlayerEntity serverPlayer) {
                GertyHairItem.onPlayerAttack(serverPlayer);
            }
            return ActionResult.PASS;
        });
    }
}