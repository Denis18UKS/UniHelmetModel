package com.dvsh_mods.uni_workwear_models.item;

import com.dvsh_mods.uni_workwear_models.network.OpenCameraAdjustPayload;
import com.dvsh_mods.uni_workwear_models.story.StoryCutsceneRuntime;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class CutsceneCameraToolItem extends Item {
    private static final String CAMERA_TAG = "uni_cutscene_camera";

    public CutsceneCameraToolItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (context.getWorld().isClient()) return ActionResult.SUCCESS;
        if (!(context.getPlayer() instanceof ServerPlayerEntity player)) return ActionResult.PASS;
        if (!player.hasPermissionLevel(2)) return ActionResult.FAIL;

        Vec3d pos = context.getHitPos();
        StoryCutsceneRuntime.spawnCameraStand(
                (ServerWorld) context.getWorld(),
                pos.x, pos.y, pos.z,
                player.getYaw(), player.getPitch());
        player.sendMessage(Text.literal("[Cutscene] camera spawned"), true);
        return ActionResult.SUCCESS;
    }

    @Override
    public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, net.minecraft.entity.LivingEntity entity, net.minecraft.util.Hand hand) {
        if (user.getWorld().isClient()) return ActionResult.SUCCESS;
        if (!(user instanceof ServerPlayerEntity player)) return ActionResult.PASS;
        if (!player.hasPermissionLevel(2)) return ActionResult.FAIL;

        if (entity instanceof ArmorStandEntity stand && stand.getCommandTags().contains(CAMERA_TAG)) {
            ServerPlayNetworking.send(player, new OpenCameraAdjustPayload(stand.getId()));
            player.sendMessage(Text.literal("[Cutscene] camera edit"), true);
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    @Override
    public TypedActionResult<ItemStack> use(net.minecraft.world.World world, PlayerEntity user, net.minecraft.util.Hand hand) {
        if (world.isClient()) return TypedActionResult.success(user.getStackInHand(hand), true);
        if (!(user instanceof ServerPlayerEntity player)) return TypedActionResult.pass(user.getStackInHand(hand));
        if (!player.hasPermissionLevel(2)) return TypedActionResult.fail(user.getStackInHand(hand));

        ArmorStandEntity cam = getLookedAtCamera(player);
        if (cam != null) {
            ServerPlayNetworking.send(player, new OpenCameraAdjustPayload(cam.getId()));
            player.sendMessage(Text.literal("[Cutscene] camera edit"), true);
            return TypedActionResult.success(user.getStackInHand(hand));
        }
        return TypedActionResult.pass(user.getStackInHand(hand));
    }

    private ArmorStandEntity getLookedAtCamera(ServerPlayerEntity player) {
        Vec3d eyePos = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0F);
        double maxDistance = 32.0D;
        Vec3d end = eyePos.add(look.multiply(maxDistance));
        Box searchBox = player.getBoundingBox().stretch(look.multiply(maxDistance)).expand(1.0D);

        EntityHitResult hit = ProjectileUtil.raycast(
                player,
                eyePos,
                end,
                searchBox,
                candidate -> candidate instanceof ArmorStandEntity && candidate.getCommandTags().contains(CAMERA_TAG),
                maxDistance * maxDistance
        );

        if (hit != null && hit.getEntity() instanceof ArmorStandEntity cam) {
            return cam;
        }
        return null;
    }
}
