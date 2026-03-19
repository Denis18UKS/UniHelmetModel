package com.z_mods.atm.command;

import com.z_mods.atm.init.ModBlocks;
import com.z_mods.atm.network.SyncCurveDebugPayload;
import com.z_mods.atm.sonic.curve.LoopCurve;
import com.z_mods.atm.sonic.curve.LoopCurveManager;
import com.z_mods.atm.sonic.curve.LoopCurvePoint;
import com.z_mods.atm.sonic.curve.LoopCurveRiderManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.command.argument.Vec3ArgumentType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SonicCurveCommand {
    private static final Map<UUID, LoopCurve> EDITING_CURVES = new HashMap<>();

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
            net.minecraft.command.CommandRegistryAccess access,
            CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("soniccurve")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("create")
                        .then(CommandManager.argument("name", StringArgumentType.string())
                                .executes(ctx -> createCurve(ctx.getSource(),
                                        StringArgumentType.getString(ctx, "name")))))
                .then(CommandManager.literal("addpoint")
                        .executes(ctx -> addPoint(ctx.getSource(), ctx.getSource().getPosition(), null, 0, 0, false))
                        .then(CommandManager.argument("pos", Vec3ArgumentType.vec3())
                                .executes(ctx -> addPoint(ctx.getSource(), Vec3ArgumentType.getVec3(ctx, "pos"), null,
                                        0, 0, false))
                                .then(CommandManager.argument("up", Vec3ArgumentType.vec3())
                                        .executes(ctx -> addPoint(ctx.getSource(), Vec3ArgumentType.getVec3(ctx, "pos"),
                                                Vec3ArgumentType.getVec3(ctx, "up"), 0, 0, false))
                                        .then(CommandManager.argument("yaw", DoubleArgumentType.doubleArg())
                                                .then(CommandManager.argument("pitch", DoubleArgumentType.doubleArg())
                                                        .executes(ctx -> addPoint(ctx.getSource(),
                                                                Vec3ArgumentType.getVec3(ctx, "pos"),
                                                                Vec3ArgumentType.getVec3(ctx, "up"),
                                                                (float) DoubleArgumentType.getDouble(ctx, "yaw"),
                                                                (float) DoubleArgumentType.getDouble(ctx, "pitch"),
                                                                true)))))))
                .then(CommandManager.literal("autoloop")
                        .then(CommandManager.argument("radius", DoubleArgumentType.doubleArg(2.0, 50.0))
                                .executes(ctx -> createAutoLoop(ctx.getSource(),
                                        DoubleArgumentType.getDouble(ctx, "radius")))))
                .then(CommandManager.literal("save")
                        .executes(ctx -> saveCurve(ctx.getSource())))
                .then(CommandManager.literal("load")
                        .then(CommandManager.argument("source", StringArgumentType.string())
                                .then(CommandManager.argument("name", StringArgumentType.string())
                                        .executes(ctx -> loadCurveAtTrigger(
                                                ctx.getSource(),
                                                StringArgumentType.getString(ctx, "source"),
                                                StringArgumentType.getString(ctx, "name"),
                                                0.0D))
                                        .then(CommandManager.argument("rotation_deg", DoubleArgumentType.doubleArg(-360.0D, 360.0D))
                                                .executes(ctx -> loadCurveAtTrigger(
                                                        ctx.getSource(),
                                                        StringArgumentType.getString(ctx, "source"),
                                                        StringArgumentType.getString(ctx, "name"),
                                                        DoubleArgumentType.getDouble(ctx, "rotation_deg")))))))
                .then(CommandManager.literal("setspeed")
                        .then(CommandManager.argument("speed", DoubleArgumentType.doubleArg(0.01))
                                .executes(
                                        ctx -> setSpeed(ctx.getSource(), DoubleArgumentType.getDouble(ctx, "speed")))))
                .then(CommandManager.literal("settrigger")
                        .executes(ctx -> setTrigger(ctx.getSource())))
                .then(CommandManager.literal("setradius")
                        .then(CommandManager.argument("radius", DoubleArgumentType.doubleArg(0.5))
                                .executes(ctx -> setRadius(ctx.getSource(),
                                        DoubleArgumentType.getDouble(ctx, "radius")))))
                .then(CommandManager.literal("list")
                        .executes(ctx -> listCurves(ctx.getSource())))
                .then(CommandManager.literal("delete")
                        .then(CommandManager.argument("name", StringArgumentType.string())
                                .executes(ctx -> deleteCurve(ctx.getSource(),
                                        StringArgumentType.getString(ctx, "name")))))
                .then(CommandManager.literal("test")
                        .then(CommandManager.argument("name", StringArgumentType.string())
                                .executes(
                                        ctx -> testCurve(ctx.getSource(), StringArgumentType.getString(ctx, "name")))))
                .then(CommandManager.literal("debug")
                        .executes(ctx -> syncDebug(ctx.getSource()))));
    }

    private static int createCurve(ServerCommandSource source, String name) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null)
            return 0;
        EDITING_CURVES.put(player.getUuid(), new LoopCurve(name));
        source.sendFeedback(() -> Text.literal("В§aРќР°С‡Р°С‚Рѕ СЃРѕР·РґР°РЅРёРµ РєСЂРёРІРѕР№: " + name), false);
        return 1;
    }

    private static int addPoint(ServerCommandSource source, Vec3d pos, Vec3d up, float yaw, float pitch,
            boolean hasRotation) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null)
            return 0;
        LoopCurve curve = EDITING_CURVES.get(player.getUuid());
        if (curve == null) {
            source.sendError(Text.literal("В§cРЎРЅР°С‡Р°Р»Р° СЃРѕР·РґР°Р№С‚Рµ РєСЂРёРІСѓСЋ С‡РµСЂРµР· /soniccurve create"));
            return 0;
        }

        if (up == null) {
            up = detectSurfaceNormal(player);
        }
        Vec3d finalUp = up;
        if (hasRotation) {
            curve.addPoint(pos, finalUp, yaw, pitch);
            source.sendFeedback(
                    () -> Text.literal(
                            "В§aРўРѕС‡РєР° РґРѕР±Р°РІР»РµРЅР° СЃ РїРѕРІРѕСЂРѕС‚РѕРј: " + pos + " В§7(yaw: " + yaw + ", pitch: " + pitch + ")"),
                    false);
        } else {
            curve.addPoint(pos, finalUp);
            source.sendFeedback(() -> Text.literal("В§aРўРѕС‡РєР° РґРѕР±Р°РІР»РµРЅР°: " + pos + " В§7(up: " + formatVec(finalUp) + ")"),
                    false);
        }
        return 1;
    }

    private static Vec3d detectSurfaceNormal(ServerPlayerEntity player) {
        if (player.getWorld().getBlockState(player.getBlockPos().down()).isFullCube(player.getWorld(),
                player.getBlockPos().down())) {
            return new Vec3d(0, 1, 0);
        }

        Vec3d look = player.getRotationVector().multiply(1, 0, 1).normalize();
        net.minecraft.util.math.BlockPos wallPos = player.getBlockPos()
                .offset(net.minecraft.util.math.Direction.getFacing(look.x, 0, look.z));
        if (player.getWorld().getBlockState(wallPos).isFullCube(player.getWorld(), wallPos)) {
            return look.multiply(-1);
        }
        return new Vec3d(0, 1, 0);
    }

    private static String formatVec(Vec3d v) {
        return String.format("%.2f, %.2f, %.2f", v.x, v.y, v.z);
    }

    public static boolean addPointFromTool(ServerPlayerEntity player, Vec3d pos, Direction surfaceNormal) {
        if (player == null || !player.hasPermissionLevel(2)) {
            return false;
        }

        LoopCurve curve = EDITING_CURVES.get(player.getUuid());
        if (curve == null) {
            player.sendMessage(Text.literal("\u00A7cNo active curve. Use /soniccurve create <name>"), true);
            return false;
        }

        Vec3d up = new Vec3d(surfaceNormal.getOffsetX(), surfaceNormal.getOffsetY(), surfaceNormal.getOffsetZ());
        if (up.lengthSquared() < 1.0E-6D) {
            up = new Vec3d(0, 1, 0);
        } else {
            up = up.normalize();
        }

        if (!curve.getPoints().isEmpty()) {
            LoopCurvePoint last = curve.getPoints().get(curve.getPoints().size() - 1);
            double dist = last.position().distanceTo(pos);
            if (dist < 0.50D) {
                player.sendMessage(Text.literal("\u00A7ePoint ignored: too close to previous (< 0.5 blocks)"), true);
                return false;
            }
            if (dist > 16.0D) {
                player.sendMessage(Text.literal("\u00A7cPoint ignored: too far from previous (> 16 blocks)"), true);
                return false;
            }
        }

        curve.addPoint(pos, up);
        player.sendMessage(Text.literal("\u00A7aPoint added: " + formatVec(pos) + " \u00A77(up: " + formatVec(up) + ")"),
                true);
        return true;
    }

    public static boolean setTriggerFromTool(ServerPlayerEntity player, net.minecraft.util.math.BlockPos pos) {
        if (player == null || !player.hasPermissionLevel(2)) {
            return false;
        }

        LoopCurve curve = EDITING_CURVES.get(player.getUuid());
        if (curve == null) {
            player.sendMessage(Text.literal("\u00A7cNo active curve. Use /soniccurve create <name>"), true);
            return false;
        }

        curve.setTriggerPos(pos);
        player.sendMessage(Text.literal("\u00A7aTrigger set: " + pos + " \u00A77(radius " + curve.getTriggerRadius() + ")"),
                true);
        return true;
    }

    private static int createAutoLoop(ServerCommandSource source, double radius) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null)
            return 0;

        String name = "loop_" + (int) (Math.random() * 1000);
        LoopCurve curve = new LoopCurve(name);

        Vec3d startPos = player.getPos();
        Vec3d forward = player.getRotationVector().multiply(1, 0, 1).normalize();
        Vec3d up = new Vec3d(0, 1, 0);

        Vec3d center = startPos.add(up.multiply(radius));

        int pointsCount = 12;
        for (int i = 0; i <= pointsCount; i++) {
            double angle = (i / (double) pointsCount) * Math.PI * 2 - Math.PI / 2;
            Vec3d offset = forward.multiply(Math.cos(angle) * radius).add(up.multiply(Math.sin(angle) * radius));
            Vec3d pointPos = center.add(offset);
            Vec3d pointUp = center.subtract(pointPos).normalize();
            curve.addPoint(pointPos, pointUp);
        }

        LoopCurveManager.get(source.getWorld()).addCurve(curve);
        source.sendFeedback(() -> Text.literal("В§dРџРµС‚Р»СЏ В§e" + name + " В§dСЃРѕР·РґР°РЅР° СЂР°РґРёСѓСЃРѕРј " + radius), true);
        syncDebug(source);
        return 1;
    }

    private static int saveCurve(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null)
            return 0;
        LoopCurve curve = EDITING_CURVES.remove(player.getUuid());
        if (curve == null || curve.getPoints().size() < 4) {
            source.sendError(Text.literal("В§cРќРµРґРѕСЃС‚Р°С‚РѕС‡РЅРѕ С‚РѕС‡РµРє (РјРёРЅРёРјСѓРј 4)"));
            return 0;
        }
        LoopCurveManager.get(source.getWorld()).addCurve(curve);
        source.sendFeedback(() -> Text.literal("В§aРљСЂРёРІР°СЏ В§e" + curve.getName() + " В§aСЃРѕС…СЂР°РЅРµРЅР°!"), true);
        syncDebug(source);
        return 1;
    }

    private static int loadCurveAtTrigger(ServerCommandSource source, String sourceCurveName, String newName, double rotationDeg) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            return 0;
        }

        LoopCurveManager manager = LoopCurveManager.get(source.getWorld());
        LoopCurve sourceCurve = manager.getCurve(sourceCurveName);
        if (sourceCurve == null) {
            source.sendError(Text.literal("В§cРљСЂРёРІР°СЏ РЅРµ РЅР°Р№РґРµРЅР°: " + sourceCurveName));
            return 0;
        }
        if (sourceCurve.getPoints().size() < 4) {
            source.sendError(Text.literal("В§cРСЃС…РѕРґРЅР°СЏ РєСЂРёРІР°СЏ СЃР»РёС€РєРѕРј РєРѕСЂРѕС‚РєР°СЏ (РЅСѓР¶РЅРѕ РјРёРЅРёРјСѓРј 4 С‚РѕС‡РєРё)"));
            return 0;
        }

        BlockPos triggerPos = findNearestTriggerBlock(player, 8);
        if (triggerPos == null) {
            source.sendError(Text.literal("В§cРџРѕСЃС‚Р°РІСЊС‚Рµ СЂСЏРґРѕРј Р±Р»РѕРє sonic_loop_trigger Рё РїРѕРІС‚РѕСЂРёС‚Рµ РєРѕРјР°РЅРґСѓ"));
            return 0;
        }

        Vec3d sourceTrigger = Vec3d.ofCenter(sourceCurve.getTriggerPos());
        Vec3d targetTrigger = Vec3d.ofCenter(triggerPos);
        LoopCurve clone = cloneCurveWithTransform(sourceCurve, newName, sourceTrigger, targetTrigger, triggerPos,
                rotationDeg);
        manager.addCurve(clone);

        source.sendFeedback(() -> Text.literal("В§aРљСЂРёРІР°СЏ В§e" + newName + " В§aР·Р°РіСЂСѓР¶РµРЅР° РЅР° С‚СЂРёРіРіРµСЂ В§f" + triggerPos), true);
        syncDebug(source);
        return 1;
    }

    private static int setSpeed(ServerCommandSource source, double speed) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null)
            return 0;
        LoopCurve curve = EDITING_CURVES.get(player.getUuid());
        if (curve != null)
            curve.setSpeed(speed);
        source.sendFeedback(() -> Text.literal("В§aРЎРєРѕСЂРѕСЃС‚СЊ СѓСЃС‚Р°РЅРѕРІР»РµРЅР°: " + speed), false);
        return 1;
    }

    private static int setTrigger(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null)
            return 0;
        LoopCurve curve = EDITING_CURVES.get(player.getUuid());
        if (curve != null)
            curve.setTriggerPos(player.getBlockPos());
        source.sendFeedback(() -> Text.literal("В§aРўСЂРёРіРіРµСЂ СѓСЃС‚Р°РЅРѕРІР»РµРЅ РЅР° РІР°С€Рё РєРѕРѕСЂРґРёРЅР°С‚С‹"), false);
        return 1;
    }

    private static int setRadius(ServerCommandSource source, double radius) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null)
            return 0;
        LoopCurve curve = EDITING_CURVES.get(player.getUuid());
        if (curve != null)
            curve.setTriggerRadius(radius);
        source.sendFeedback(() -> Text.literal("В§aР Р°РґРёСѓСЃ С‚СЂРёРіРіРµСЂР°: " + radius), false);
        return 1;
    }

    private static int listCurves(ServerCommandSource source) {
        Map<String, LoopCurve> curves = LoopCurveManager.get(source.getWorld()).getAllCurves();
        source.sendFeedback(() -> Text.literal("В§eРЎРїРёСЃРѕРє РєСЂРёРІС‹С…: В§f" + String.join(", ", curves.keySet())), false);
        return 1;
    }

    private static int deleteCurve(ServerCommandSource source, String name) {
        LoopCurveManager.get(source.getWorld()).removeCurve(name);
        source.sendFeedback(() -> Text.literal("В§cРљСЂРёРІР°СЏ " + name + " СѓРґР°Р»РµРЅР°"), true);
        syncDebug(source);
        return 1;
    }

    private static int testCurve(ServerCommandSource source, String name) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null)
            return 0;
        LoopCurve curve = LoopCurveManager.get(source.getWorld()).getCurve(name);
        if (curve != null) {
            LoopCurveRiderManager.startRiding(player, curve);
            source.sendFeedback(() -> Text.literal("В§bР—Р°РїСѓСЃРє С‚РµСЃС‚Р°: " + name), false);
        } else {
            source.sendError(Text.literal("В§cРљСЂРёРІР°СЏ РЅРµ РЅР°Р№РґРµРЅР°"));
        }
        return 1;
    }

    private static BlockPos findNearestTriggerBlock(ServerPlayerEntity player, int radius) {
        BlockPos origin = player.getBlockPos();
        BlockPos best = null;
        double bestDistSq = Double.MAX_VALUE;

        for (BlockPos pos : BlockPos.iterate(origin.add(-radius, -radius, -radius), origin.add(radius, radius, radius))) {
            if (!player.getWorld().getBlockState(pos).isOf(ModBlocks.SONIC_LOOP_TRIGGER)) {
                continue;
            }
            double distSq = pos.getSquaredDistance(origin);
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                best = pos.toImmutable();
            }
        }
        return best;
    }

    private static LoopCurve cloneCurveWithTransform(LoopCurve source,
                                                     String newName,
                                                     Vec3d sourceTriggerCenter,
                                                     Vec3d targetTriggerCenter,
                                                     BlockPos triggerPos,
                                                     double rotationDeg) {
        LoopCurve clone = new LoopCurve(newName);
        clone.setSpeed(source.getSpeed());
        clone.setTriggerRadius(source.getTriggerRadius());
        clone.setTriggerPos(triggerPos);

        double radians = Math.toRadians(rotationDeg);
        for (LoopCurvePoint point : source.getPoints()) {
            Vec3d localPos = point.position().subtract(sourceTriggerCenter);
            Vec3d movedPos = rotateAroundY(localPos, radians).add(targetTriggerCenter);
            Vec3d rotatedUp = rotateAroundY(point.up(), radians).normalize();
            if (point.hasRotation()) {
                clone.addPoint(movedPos, rotatedUp, (float) (point.yaw() + rotationDeg), point.pitch());
            } else {
                clone.addPoint(movedPos, rotatedUp);
            }
        }
        return clone;
    }

    private static Vec3d rotateAroundY(Vec3d vec, double radians) {
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        double x = vec.x * cos - vec.z * sin;
        double z = vec.x * sin + vec.z * cos;
        return new Vec3d(x, vec.y, z);
    }

    private static int syncDebug(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null)
            return 0;

        NbtCompound nbt = new NbtCompound();
        NbtList list = new NbtList();
        for (LoopCurve curve : LoopCurveManager.get(source.getWorld()).getAllCurves().values()) {
            list.add(curve.toNbt());
        }
        nbt.put("curves", list);

        ServerPlayNetworking.send(player, new SyncCurveDebugPayload(nbt));
        source.sendFeedback(() -> Text.literal("В§dР”Р°РЅРЅС‹Рµ РґРµР±Р°РіР° РѕС‚РїСЂР°РІР»РµРЅС‹ РЅР° РєР»РёРµРЅС‚"), false);
        return 1;
    }
}
