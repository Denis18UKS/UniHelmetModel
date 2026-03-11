package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.network.CameraViewModePayload;
import com.dvsh_mods.uni_workwear_models.network.OpenCameraAdjustPayload;
import com.dvsh_mods.uni_workwear_models.story.CameraViewState;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CameraCommand {
    private static final String CAMERA_TAG = "uni_cutscene_camera";
    private static final Map<UUID, UUID> SELECTED = new ConcurrentHashMap<>();

    private CameraCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(
                CommandManager.literal("camera")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("list")
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                    List<ArmorStandEntity> cams = listCameras(player);
                                    if (cams.isEmpty()) {
                                        ctx.getSource().sendMessage(Text.literal("[Camera] none"));
                                        return 0;
                                    }
                                    ctx.getSource().sendMessage(Text.literal("[Camera] total=" + cams.size()));
                                    for (int i = 0; i < cams.size(); i++) {
                                        ArmorStandEntity cam = cams.get(i);
                                        ctx.getSource().sendMessage(Text.literal(
                                                "[" + i + "] uuid=" + cam.getUuidAsString()
                                                        + " pos=" + cam.getBlockPos().toShortString()));
                                    }
                                    return 1;
                                }))
                        .then(CommandManager.literal("select")
                                .then(CommandManager.argument("index", IntegerArgumentType.integer(0))
                                        .executes(ctx -> {
                                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                            List<ArmorStandEntity> cams = listCameras(player);
                                            int index = IntegerArgumentType.getInteger(ctx, "index");
                                            if (index < 0 || index >= cams.size()) {
                                                ctx.getSource().sendMessage(Text.literal("[Camera] bad index"));
                                                return 0;
                                            }
                                            ArmorStandEntity cam = cams.get(index);
                                            SELECTED.put(player.getUuid(), cam.getUuid());
                                            ctx.getSource().sendMessage(Text.literal("[Camera] selected " + cam.getUuidAsString()));
                                            return 1;
                                        })))
                        .then(CommandManager.literal("clear")
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                    SELECTED.remove(player.getUuid());
                                    ctx.getSource().sendMessage(Text.literal("[Camera] selection cleared"));
                                    return 1;
                                }))
                        .then(CommandManager.literal("view")
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                    ArmorStandEntity cam = resolveCamera(player);
                                    if (cam == null) {
                                        ctx.getSource().sendMessage(Text.literal("[Camera] not found"));
                                        return 0;
                                    }
                                    CameraViewState.enter(player);
                                    player.setCameraEntity(cam);
                                    ServerPlayNetworking.send(player, new CameraViewModePayload(true));
                                    ctx.getSource().sendMessage(Text.literal("[Camera] view ON"));
                                    return 1;
                                }))
                        .then(CommandManager.literal("unview")
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                    player.setCameraEntity(player);
                                    CameraViewState.exit(player);
                                    ServerPlayNetworking.send(player, new CameraViewModePayload(false));
                                    ctx.getSource().sendMessage(Text.literal("[Camera] view OFF"));
                                    return 1;
                                }))
                        .then(CommandManager.literal("edit")
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                    ArmorStandEntity cam = resolveCamera(player);
                                    if (cam == null) {
                                        ctx.getSource().sendMessage(Text.literal("[Camera] not found"));
                                        return 0;
                                    }
                                    ServerPlayNetworking.send(player, new OpenCameraAdjustPayload(cam.getId()));
                                    ctx.getSource().sendMessage(Text.literal("[Camera] edit"));
                                    return 1;
                                }))
        );
    }

    private static List<ArmorStandEntity> listCameras(ServerPlayerEntity player) {
        List<ArmorStandEntity> cams = new ArrayList<>();
        for (Entity entity : player.getServerWorld().iterateEntities()) {
            if (entity instanceof ArmorStandEntity stand && stand.getCommandTags().contains(CAMERA_TAG)) {
                cams.add(stand);
            }
        }
        return cams;
    }

    private static ArmorStandEntity resolveCamera(ServerPlayerEntity player) {
        UUID selected = SELECTED.get(player.getUuid());
        if (selected != null) {
            for (Entity entity : player.getServerWorld().iterateEntities()) {
                if (entity instanceof ArmorStandEntity stand
                        && stand.getCommandTags().contains(CAMERA_TAG)
                        && stand.getUuid().equals(selected)) {
                    return stand;
                }
            }
        }
        return getLookedAtCamera(player);
    }

    private static ArmorStandEntity getLookedAtCamera(ServerPlayerEntity player) {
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
