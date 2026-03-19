package com.z_mods.atm.sonic.curve;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public class LoopCurve {
    private final String name;
    private final List<LoopCurvePoint> points = new ArrayList<>();
    private double speed = 0.2D;
    private BlockPos triggerPos = BlockPos.ORIGIN;
    private double triggerRadius = 2.0D;

    public LoopCurve(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<LoopCurvePoint> getPoints() {
        return points;
    }

    public void addPoint(Vec3d pos, Vec3d up) {
        points.add(new LoopCurvePoint(pos, normalizeUp(up), 0.0F, 0.0F, false));
    }

    public void addPoint(Vec3d pos, Vec3d up, float yaw, float pitch) {
        points.add(new LoopCurvePoint(pos, normalizeUp(up), yaw, pitch, true));
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = Math.max(0.01D, speed);
    }

    public BlockPos getTriggerPos() {
        return triggerPos;
    }

    public void setTriggerPos(BlockPos triggerPos) {
        this.triggerPos = triggerPos == null ? BlockPos.ORIGIN : triggerPos.toImmutable();
    }

    public double getTriggerRadius() {
        return triggerRadius;
    }

    public void setTriggerRadius(double triggerRadius) {
        this.triggerRadius = Math.max(0.5D, triggerRadius);
    }

    public double getLength() {
        if (points.size() < 2) {
            return 0.0D;
        }
        double length = 0.0D;
        for (int i = 1; i < points.size(); i++) {
            length += points.get(i - 1).position().distanceTo(points.get(i).position());
        }
        return length;
    }

    public Vec3d interpolate(double progress) {
        if (points.isEmpty()) {
            return Vec3d.ZERO;
        }
        if (points.size() == 1) {
            return points.getFirst().position();
        }
        double clamped = MathHelper.clamp(progress, 0.0D, 1.0D);
        double scaled = clamped * (points.size() - 1);
        int index = Math.min(points.size() - 2, Math.max(0, (int) Math.floor(scaled)));
        double local = scaled - index;
        return points.get(index).position().lerp(points.get(index + 1).position(), local);
    }

    public Vec3d tangent(double progress) {
        if (points.size() < 2) {
            return new Vec3d(0, 0, 1);
        }
        double clamped = MathHelper.clamp(progress, 0.0D, 1.0D);
        double scaled = clamped * (points.size() - 1);
        int index = Math.min(points.size() - 2, Math.max(0, (int) Math.floor(scaled)));
        Vec3d tangent = points.get(index + 1).position().subtract(points.get(index).position());
        if (tangent.lengthSquared() < 1.0E-6D) {
            return new Vec3d(0, 0, 1);
        }
        return tangent.normalize();
    }

    public Vec3d up(double progress) {
        if (points.isEmpty()) {
            return new Vec3d(0, 1, 0);
        }
        double clamped = MathHelper.clamp(progress, 0.0D, 1.0D);
        double scaled = clamped * Math.max(1, points.size() - 1);
        int index = Math.min(points.size() - 1, Math.max(0, (int) Math.round(scaled)));
        return normalizeUp(points.get(index).up());
    }

    public float yaw(double progress) {
        Vec3d tangent = tangent(progress);
        return (float) Math.toDegrees(Math.atan2(-tangent.x, tangent.z));
    }

    public float pitch(double progress) {
        Vec3d tangent = tangent(progress);
        double horizontal = Math.sqrt(tangent.x * tangent.x + tangent.z * tangent.z);
        return (float) -Math.toDegrees(Math.atan2(tangent.y, horizontal));
    }

    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putString("name", name);
        nbt.putDouble("speed", speed);
        nbt.putLong("trigger_pos", triggerPos.asLong());
        nbt.putDouble("trigger_radius", triggerRadius);
        NbtList list = new NbtList();
        for (LoopCurvePoint point : points) {
            list.add(point.toNbt());
        }
        nbt.put("points", list);
        return nbt;
    }

    public static LoopCurve fromNbt(NbtCompound nbt) {
        LoopCurve curve = new LoopCurve(nbt.getString("name"));
        curve.setSpeed(nbt.contains("speed") ? nbt.getDouble("speed") : 0.2D);
        if (nbt.contains("trigger_pos")) {
            curve.setTriggerPos(BlockPos.fromLong(nbt.getLong("trigger_pos")));
        }
        curve.setTriggerRadius(nbt.contains("trigger_radius") ? nbt.getDouble("trigger_radius") : 2.0D);
        NbtList list = nbt.getList("points", 10);
        for (int i = 0; i < list.size(); i++) {
            curve.points.add(LoopCurvePoint.fromNbt(list.getCompound(i)));
        }
        return curve;
    }

    private static Vec3d normalizeUp(Vec3d up) {
        if (up == null || up.lengthSquared() < 1.0E-6D) {
            return new Vec3d(0, 1, 0);
        }
        return up.normalize();
    }
}
