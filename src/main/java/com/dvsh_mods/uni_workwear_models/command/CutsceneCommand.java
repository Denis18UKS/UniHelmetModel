package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.network.CameraViewModePayload;
import com.dvsh_mods.uni_workwear_models.network.OpenCameraAdjustPayload;
import com.dvsh_mods.uni_workwear_models.story.CameraRecordingManager;
import com.dvsh_mods.uni_workwear_models.story.CameraViewState;
import com.dvsh_mods.uni_workwear_models.story.CutsceneRecordPrompt;
import com.dvsh_mods.uni_workwear_models.story.RecordedCutsceneState;
import com.dvsh_mods.uni_workwear_models.story.RecordedCutsceneRuntime;
import com.dvsh_mods.uni_workwear_models.story.StoryCutsceneState;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public final class CutsceneCommand {
    private static final String CAMERA_TAG = "uni_cutscene_camera";
    private static final int DEFAULT_DURATION = 40;

    private CutsceneCommand() {}

    private static final SuggestionProvider<ServerCommandSource> CUTSCENE_SUGGESTIONS =
            (context, builder) -> CommandSource.suggestMatching(
                    RecordedCutsceneState.get(context.getSource().getWorld()).names(), builder);

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(
                CommandManager.literal("cutscene")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("create")
                                .then(CommandManager.argument("name", StringArgumentType.word())
                                        .executes(ctx -> {
                                            String name = StringArgumentType.getString(ctx, "name");
                                            boolean created = StoryCutsceneState.get(ctx.getSource().getWorld()).create(name);
                                            ctx.getSource().sendMessage(Text.literal(created
                                                    ? "[Cutscene] created: " + name
                                                    : "[Cutscene] already exists: " + name));
                                            return created ? 1 : 0;
                                        })))
                        .then(CommandManager.literal("delete")
                                .then(CommandManager.argument("name", StringArgumentType.word())
                                        .suggests(CUTSCENE_SUGGESTIONS)
                                        .executes(ctx -> {
                                            String name = StringArgumentType.getString(ctx, "name");
                                            boolean removed = StoryCutsceneState.get(ctx.getSource().getWorld()).delete(name);
                                            ctx.getSource().sendMessage(Text.literal(removed
                                                    ? "[Cutscene] deleted: " + name
                                                    : "[Cutscene] not found: " + name));
                                            return removed ? 1 : 0;
                                        })))
                        .then(CommandManager.literal("list")
                                .executes(ctx -> {
                                    List<String> names = RecordedCutsceneState.get(ctx.getSource().getWorld()).names();
                                    if (names.isEmpty()) {
                                        ctx.getSource().sendMessage(Text.literal("[Cutscene] none"));
                                        return 1;
                                    }
                                    ctx.getSource().sendMessage(Text.literal("[Cutscene] total=" + names.size()));
                                    for (int i = 0; i < names.size(); i++) {
                                        ctx.getSource().sendMessage(Text.literal("[" + i + "] " + names.get(i)));
                                    }
                                    return 1;
                                }))
                        .then(CommandManager.literal("play")
                                .then(CommandManager.argument("name", StringArgumentType.greedyString())
                                        .suggests(CUTSCENE_SUGGESTIONS)
                                        .executes(ctx -> {
                                            String raw = StringArgumentType.getString(ctx, "name");
                                            String name = resolveRecordedName(ctx.getSource().getWorld(), raw);
                                            RecordedCutsceneState.RecordedCutscene cutscene =
                                                    RecordedCutsceneState.get(ctx.getSource().getWorld()).get(name);
                                            boolean started = RecordedCutsceneRuntime.play(ctx.getSource().getWorld(), cutscene);
                                            ctx.getSource().sendMessage(Text.literal(started
                                                    ? "[Cutscene] playing: " + name
                                                    : "[Cutscene] cannot play: " + raw));
                                            return started ? 1 : 0;
                                        })))
                        .then(CommandManager.literal("stop")
                                .executes(ctx -> {
                                    RecordedCutsceneRuntime.stop(ctx.getSource().getServer());
                                    ctx.getSource().sendMessage(Text.literal("[Cutscene] stopped"));
                                    return 1;
                                }))
                        .then(CommandManager.literal("start")
                                .then(CommandManager.literal("set")
                                        .then(CommandManager.argument("name", StringArgumentType.greedyString())
                                                .suggests(CUTSCENE_SUGGESTIONS)
                                                .executes(ctx -> {
                                                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                                    String raw = StringArgumentType.getString(ctx, "name");
                                                    String name = resolveRecordedName(ctx.getSource().getWorld(), raw);
                                                    var anchor = new RecordedCutsceneState.CutsceneAnchor(
                                                            player.getX(), player.getY(), player.getZ(),
                                                            player.getYaw(), player.getPitch());
                                                    boolean ok = RecordedCutsceneState.get(ctx.getSource().getWorld())
                                                            .setStart(name, anchor);
                                                    ctx.getSource().sendMessage(Text.literal(ok
                                                            ? "[Cutscene] start set: " + name
                                                            : "[Cutscene] not found: " + raw));
                                                    return ok ? 1 : 0;
                                                }))))
                        .then(CommandManager.literal("end")
                                .then(CommandManager.literal("set")
                                        .then(CommandManager.argument("name", StringArgumentType.greedyString())
                                                .suggests(CUTSCENE_SUGGESTIONS)
                                                .executes(ctx -> {
                                                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                                    String raw = StringArgumentType.getString(ctx, "name");
                                                    String name = resolveRecordedName(ctx.getSource().getWorld(), raw);
                                                    var anchor = new RecordedCutsceneState.CutsceneAnchor(
                                                            player.getX(), player.getY(), player.getZ(),
                                                            player.getYaw(), player.getPitch());
                                                    boolean ok = RecordedCutsceneState.get(ctx.getSource().getWorld())
                                                            .setEnd(name, anchor);
                                                    ctx.getSource().sendMessage(Text.literal(ok
                                                            ? "[Cutscene] end set: " + name
                                                            : "[Cutscene] not found: " + raw));
                                                    return ok ? 1 : 0;
                                                }))))
                        .then(CommandManager.literal("record")
                                .then(CommandManager.literal("camera")
                                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                                .executes(ctx -> {
                                                    for (ServerPlayerEntity target : EntityArgumentType.getPlayers(ctx, "targets")) {
                                                        ArmorStandEntity cam = getLookedAtCamera(target);
                                                        if (cam == null) {
                                                            ctx.getSource().sendMessage(Text.literal("[Cutscene] no camera for " + target.getName().getString()));
                                                            continue;
                                                        }
                                                        if (CameraRecordingManager.isRecording(target)) {
                                                            ctx.getSource().sendMessage(Text.literal("[Cutscene] already recording: " + target.getName().getString()));
                                                            continue;
                                                        }
                                                        CutsceneRecordPrompt.requestName(target, cam);
                                                        ctx.getSource().sendMessage(Text.literal("[Cutscene] name prompt for " + target.getName().getString()));
                                                    }
                                                    return 1;
                                                })))
                                .then(CommandManager.literal("stop")
                                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                                .executes(ctx -> {
                                                    for (ServerPlayerEntity target : EntityArgumentType.getPlayers(ctx, "targets")) {
                                                        var session = CameraRecordingManager.stop(target);
                                                        if (session == null) {
                                                            ctx.getSource().sendMessage(Text.literal("[Cutscene] not recording: " + target.getName().getString()));
                                                            continue;
                                                        }
                                                        boolean saved = CameraRecordingManager.save(target.getServerWorld(), session);
                                                        if (!saved) {
                                                            ctx.getSource().sendMessage(Text.literal("[Cutscene] record empty: " + session.name()));
                                                        } else {
                                                            ctx.getSource().sendMessage(Text.literal("[Cutscene] recording saved: " + session.name()));
                                                        }
                                                    }
                                                    return 1;
                                                }))))
                        .then(CommandManager.literal("point")
                                .then(CommandManager.literal("add")
                                        .then(CommandManager.argument("name", StringArgumentType.word())
                                                .suggests(CUTSCENE_SUGGESTIONS)
                                                .executes(ctx -> addPointFromCamera(ctx, DEFAULT_DURATION))
                                                .then(CommandManager.argument("duration", IntegerArgumentType.integer(1, 2000))
                                                        .executes(ctx -> addPointFromCamera(
                                                                ctx, IntegerArgumentType.getInteger(ctx, "duration"))))))
                                .then(CommandManager.literal("add_here")
                                        .then(CommandManager.argument("name", StringArgumentType.word())
                                                .suggests(CUTSCENE_SUGGESTIONS)
                                                .executes(ctx -> addPointFromPlayer(ctx, DEFAULT_DURATION))
                                                .then(CommandManager.argument("duration", IntegerArgumentType.integer(1, 2000))
                                                        .executes(ctx -> addPointFromPlayer(
                                                                ctx, IntegerArgumentType.getInteger(ctx, "duration"))))))
                                .then(CommandManager.literal("clear")
                                        .then(CommandManager.argument("name", StringArgumentType.word())
                                                .suggests(CUTSCENE_SUGGESTIONS)
                                                .executes(ctx -> {
                                                    String name = StringArgumentType.getString(ctx, "name");
                                                    boolean ok = StoryCutsceneState.get(ctx.getSource().getWorld()).clearPoints(name);
                                                    ctx.getSource().sendMessage(Text.literal(ok
                                                            ? "[Cutscene] points cleared: " + name
                                                            : "[Cutscene] not found: " + name));
                                                    return ok ? 1 : 0;
                                                })))
                                .then(CommandManager.literal("list")
                                        .then(CommandManager.argument("name", StringArgumentType.word())
                                                .suggests(CUTSCENE_SUGGESTIONS)
                                                .executes(ctx -> {
                                                    String name = StringArgumentType.getString(ctx, "name");
                                                    StoryCutsceneState.Cutscene cutscene =
                                                            StoryCutsceneState.get(ctx.getSource().getWorld()).get(name);
                                                    if (cutscene == null) {
                                                        ctx.getSource().sendMessage(Text.literal("[Cutscene] not found: " + name));
                                                        return 0;
                                                    }
                                                    ctx.getSource().sendMessage(Text.literal("[Cutscene] points=" + cutscene.points().size()));
                                                    return 1;
                                                }))))
                        .then(CommandManager.literal("cam")
                                .then(CommandManager.literal("spawn")
                                        .executes(ctx -> {
                                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                            RecordedCutsceneRuntime.spawnCameraStand(
                                                    ctx.getSource().getWorld(),
                                                    player.getX(), player.getY(), player.getZ(),
                                                    player.getYaw(), player.getPitch());
                                            ctx.getSource().sendMessage(Text.literal("[Cutscene] camera spawned"));
                                            return 1;
                                        }))
                                .then(CommandManager.literal("view")
                                        .executes(ctx -> {
                                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                            ArmorStandEntity cam = getLookedAtCamera(player);
                                            if (cam == null) {
                                                ctx.getSource().sendMessage(Text.literal("[Cutscene] camera not found"));
                                                return 0;
                                            }
                                            CameraViewState.enter(player);
                                            player.setCameraEntity(cam);
                                            ServerPlayNetworking.send(player, new CameraViewModePayload(true, true));
                                            ctx.getSource().sendMessage(Text.literal("[Cutscene] camera view ON"));
                                            return 1;
                                        }))
                                .then(CommandManager.literal("unview")
                                        .executes(ctx -> {
                                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                            player.setCameraEntity(player);
                                            CameraViewState.exit(player);
                                            ServerPlayNetworking.send(player, new CameraViewModePayload(false, true));
                                            ctx.getSource().sendMessage(Text.literal("[Cutscene] camera view OFF"));
                                            return 1;
                                        }))
                                .then(CommandManager.literal("edit")
                                        .executes(ctx -> {
                                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                            ArmorStandEntity cam = getLookedAtCamera(player);
                                            if (cam == null) {
                                                ctx.getSource().sendMessage(Text.literal("[Cutscene] camera not found"));
                                                return 0;
                                            }
                                            ServerPlayNetworking.send(player, new OpenCameraAdjustPayload(cam.getId()));
                                            ctx.getSource().sendMessage(Text.literal("[Cutscene] camera edit"));
                                            return 1;
                                        })))
                        .then(CommandManager.literal("clear_all")
                                .executes(ctx -> clearAll(ctx.getSource())))
        );
    }

    private static int clearAll(ServerCommandSource source) {
        int cameras = 0;
        for (var entity : source.getWorld().iterateEntities()) {
            if (entity instanceof ArmorStandEntity stand && stand.getCommandTags().contains(CAMERA_TAG)) {
                stand.remove(net.minecraft.entity.Entity.RemovalReason.DISCARDED);
                cameras++;
            }
        }
        int recorded = RecordedCutsceneState.get(source.getWorld()).clearAll();
        int story = StoryCutsceneState.get(source.getWorld()).clearAll();
        CameraRecordingManager.deleteRecordedPaths(source.getWorld());
        source.sendMessage(Text.literal("[Cutscene] cleared: cameras=" + cameras
                + " recorded=" + recorded + " story=" + story));
        return 1;
    }

    private static String resolveRecordedName(net.minecraft.server.world.ServerWorld world, String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        try {
            int index = Integer.parseInt(trimmed);
            List<String> names = RecordedCutsceneState.get(world).names();
            if (index >= 0 && index < names.size()) {
                return names.get(index);
            }
        } catch (NumberFormatException ignored) {
        }
        return trimmed;
    }

    private static int addPointFromCamera(com.mojang.brigadier.context.CommandContext<ServerCommandSource> ctx, int duration)
            throws CommandSyntaxException {
        String name = StringArgumentType.getString(ctx, "name");
        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
        ArmorStandEntity cam = getLookedAtCamera(player);
        if (cam == null) {
            ctx.getSource().sendMessage(Text.literal("[Cutscene] camera not found"));
            return 0;
        }
        return addPoint(ctx, name, cam.getX(), cam.getY(), cam.getZ(), cam.getYaw(), cam.getPitch(), duration);
    }

    private static int addPointFromPlayer(com.mojang.brigadier.context.CommandContext<ServerCommandSource> ctx, int duration)
            throws CommandSyntaxException {
        String name = StringArgumentType.getString(ctx, "name");
        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
        return addPoint(ctx, name, player.getX(), player.getY(), player.getZ(), player.getYaw(), player.getPitch(), duration);
    }

    private static int addPoint(com.mojang.brigadier.context.CommandContext<ServerCommandSource> ctx,
                                String name,
                                double x, double y, double z,
                                float yaw, float pitch,
                                int duration) {
        StoryCutsceneState.CutscenePoint point =
                new StoryCutsceneState.CutscenePoint(x, y, z, yaw, pitch, duration);
        boolean ok = StoryCutsceneState.get(ctx.getSource().getWorld()).addPoint(name, point);
        ctx.getSource().sendMessage(Text.literal(ok
                ? "[Cutscene] point added to " + name + " (dur=" + duration + ")"
                : "[Cutscene] not found: " + name));
        return ok ? 1 : 0;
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

        if (hit == null || !(hit.getEntity() instanceof ArmorStandEntity cam)) {
            return null;
        }
        return cam;
    }
}
