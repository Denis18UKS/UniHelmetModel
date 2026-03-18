package com.dvsh_mods.uni_workwear_models.sonic.curve;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public class LoopCurve {
    private String name;
    private final List<LoopCurvePoint> points = new ArrayList<>();
    private double speed = 0.6D;
    private BlockPos triggerPos = BlockPos.ORIGIN;
    private double triggerRadius = 2.0D;

    private double[] segmentLengths;
    private double totalLength;

    public LoopCurve(String name) {
        this.name = name;
    }

    public double getLength() {
        if (segmentLengths == null)
            calculateLengths();
        return totalLength;
    }

    public void addPoint(Vec3d pos, Vec3d up) {
        points.add(new LoopCurvePoint(pos, up));
        invalidate();
    }

    public void addPoint(Vec3d pos, Vec3d up, float yaw, float pitch) {
        points.add(new LoopCurvePoint(pos, up, yaw, pitch, true));
        invalidate();
    }

    private int findSegmentIndex(double targetLen) {
        double currentDist = 0;
        for (int i = 0; i < segmentLengths.length; i++) {
            if (currentDist + segmentLengths[i] >= targetLen || i == segmentLengths.length - 1) {
                return i;
            }
            currentDist += segmentLengths[i];
        }
        return segmentLengths.length - 1;
    }

    public Vec3d up(double progress) {
        if (points.isEmpty())
            return new Vec3d(0, 1, 0);
        if (points.size() < 2)
            return points.get(0).up();

        if (segmentLengths == null)
            calculateLengths();
        if (totalLength == 0)
            return points.get(0).up();

        progress = Math.clamp(progress, 0.0, 1.0);
        double targetLen = progress * totalLength;
        int i = findSegmentIndex(targetLen);

        LoopCurvePoint p0 = points.get(i);
        LoopCurvePoint p1 = points.get(i + 1);

        double currentDist = 0;
        for (int j = 0; j < i; j++) {
            currentDist += segmentLengths[j];
        }

        double segmentStart = currentDist;
        double segmentEnd = currentDist + segmentLengths[i];

        double t = (segmentLengths[i] > 0) ? (targetLen - segmentStart) / (segmentEnd - segmentStart) : 0.0;

        return p0.up().lerp(p1.up(), t).normalize();
    }

    public void invalidate() {
        segmentLengths = null;
        totalLength = 0;
    }

    private void calculateLengths() {
        if (points.size() < 4)
            return;
        segmentLengths = new double[points.size() - 3];
        totalLength = 0;
        for (int i = 0; i < points.size() - 3; i++) {
            segmentLengths[i] = calculateSegmentLength(i);
            totalLength += segmentLengths[i];
        }
    }

    private double calculateSegmentLength(int segmentIndex) {
        Vec3d p0 = points.get(segmentIndex).position();
        Vec3d p1 = points.get(segmentIndex + 1).position();
        Vec3d p2 = points.get(segmentIndex + 2).position();
        Vec3d p3 = points.get(segmentIndex + 3).position();

        double length = 0;
        Vec3d last = p1;
        int steps = 10;
        for (int i = 1; i <= steps; i++) {
            Vec3d current = CatmullRom.interpolate(p0, p1, p2, p3, (double) i / steps);
            length += current.distanceTo(last);
            last = current;
        }
        return length;
    }

    public Vec3d interpolate(double t) {
        if (segmentLengths == null)
            calculateLengths();
        if (points.size() < 4)
            return points.isEmpty() ? Vec3d.ZERO : points.get(0).position();

        t = Math.clamp(t, 0.0, 1.0);
        double targetDist = t * totalLength;
        double currentDist = 0;

        for (int i = 0; i < segmentLengths.length; i++) {
            if (currentDist + segmentLengths[i] >= targetDist || i == segmentLengths.length - 1) {
                double localT = (targetDist - currentDist) / segmentLengths[i];
                return CatmullRom.interpolate(
                        points.get(i).position(),
                        points.get(i + 1).position(),
                        points.get(i + 2).position(),
                        points.get(i + 3).position(),
                        localT);
            }
            currentDist += segmentLengths[i];
        }
        return points.get(points.size() - 2).position();

    }

    public float yaw(double progress) {
        if (points.isEmpty())
            return 0;
        if (points.size() < 4) {
            Vec3d t = tangent(progress);
            return (float) Math.toDegrees(Math.atan2(-t.x, t.z));
        }

        if (segmentLengths == null)
            calculateLengths();
        progress = Math.clamp(progress, 0.0, 1.0);
        double targetDist = progress * totalLength;
        double currentDist = 0;

        for (int i = 0; i < segmentLengths.length; i++) {
            if (currentDist + segmentLengths[i] >= targetDist || i == segmentLengths.length - 1) {
                double localT = (targetDist - currentDist) / segmentLengths[i];
                LoopCurvePoint p0 = points.get(i + 1);
                LoopCurvePoint p1 = points.get(i + 2);

                float yaw0 = p0.hasRotation() ? p0.yaw()
                        : (float) Math.toDegrees(Math.atan2(
                                -CatmullRom.tangent(points.get(i).position(), points.get(i + 1).position(),
                                        points.get(i + 2).position(), points.get(i + 3).position(), 0).x,
                                CatmullRom.tangent(points.get(i).position(), points.get(i + 1).position(),
                                        points.get(i + 2).position(), points.get(i + 3).position(), 0).z));
                float yaw1 = p1.hasRotation() ? p1.yaw()
                        : (float) Math.toDegrees(Math.atan2(
                                -CatmullRom.tangent(points.get(i).position(), points.get(i + 1).position(),
                                        points.get(i + 2).position(), points.get(i + 3).position(), 1).x,
                                CatmullRom.tangent(points.get(i).position(), points.get(i + 1).position(),
                                        points.get(i + 2).position(), points.get(i + 3).position(), 1).z));

                return net.minecraft.util.math.MathHelper.lerpAngleDegrees((float) localT, yaw0, yaw1);
            }
            currentDist += segmentLengths[i];
        }
        return 0;
    }

    public float pitch(double progress) {
        if (points.isEmpty())
            return 0;
        if (points.size() < 4) {
            Vec3d t = tangent(progress);
            return (float) Math.toDegrees(Math.asin(net.minecraft.util.math.MathHelper.clamp(-t.y, -1.0, 1.0)));
        }

        if (segmentLengths == null)
            calculateLengths();
        progress = Math.clamp(progress, 0.0, 1.0);
        double targetDist = progress * totalLength;
        double currentDist = 0;

        for (int i = 0; i < segmentLengths.length; i++) {
            if (currentDist + segmentLengths[i] >= targetDist || i == segmentLengths.length - 1) {
                double localT = (targetDist - currentDist) / segmentLengths[i];
                LoopCurvePoint p0 = points.get(i + 1);
                LoopCurvePoint p1 = points.get(i + 2);

                float pitch0 = p0
                        .hasRotation()
                                ? p0.pitch()
                                : (float) Math.toDegrees(Math.asin(net.minecraft.util.math.MathHelper.clamp(
                                        -CatmullRom.tangent(points.get(i).position(), points.get(i + 1).position(),
                                                points.get(i + 2).position(), points.get(i + 3).position(), 0).y,
                                        -1.0, 1.0)));
                float pitch1 = p1
                        .hasRotation()
                                ? p1.pitch()
                                : (float) Math.toDegrees(Math.asin(net.minecraft.util.math.MathHelper.clamp(
                                        -CatmullRom.tangent(points.get(i).position(), points.get(i + 1).position(),
                                                points.get(i + 2).position(), points.get(i + 3).position(), 1).y,
                                        -1.0, 1.0)));

                return net.minecraft.util.math.MathHelper.lerp((float) localT, pitch0, pitch1);
            }
            currentDist += segmentLengths[i];
        }
        return 0;
    }

    public Vec3d tangent(double t) {
        if (segmentLengths == null)
            calculateLengths();
        if (points.size() < 4)
            return new Vec3d(0, 1, 0);

        t = Math.clamp(t, 0.0, 1.0);
        double targetDist = t * totalLength;
        double currentDist = 0;

        for (int i = 0; i < segmentLengths.length; i++) {
            if (currentDist + segmentLengths[i] >= targetDist || i == segmentLengths.length - 1) {
                double localT = (targetDist - currentDist) / segmentLengths[i];
                return CatmullRom.tangent(
                        points.get(i).position(),
                        points.get(i + 1).position(),
                        points.get(i + 2).position(),
                        points.get(i + 3).position(),
                        localT);
            }
            currentDist += segmentLengths[i];
        }
        return new Vec3d(0, 1, 0);
    }

    public Vec3d upAt(double t) {
        if (segmentLengths == null)
            calculateLengths();
        if (points.size() < 4)
            return new Vec3d(0, 1, 0);

        t = Math.clamp(t, 0.0, 1.0);
        double targetDist = t * totalLength;
        double currentDist = 0;

        for (int i = 0; i < segmentLengths.length; i++) {
            if (currentDist + segmentLengths[i] >= targetDist || i == segmentLengths.length - 1) {
                double localT = (targetDist - currentDist) / segmentLengths[i];
                Vec3d u1 = points.get(i + 1).up();
                Vec3d u2 = points.get(i + 2).up();
                return u1.lerp(u2, localT).normalize();
            }
            currentDist += segmentLengths[i];
        }
        return new Vec3d(0, 1, 0);
    }

    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putString("name", name);
        nbt.putDouble("speed", speed);
        nbt.putInt("tx", triggerPos.getX());
        nbt.putInt("ty", triggerPos.getY());
        nbt.putInt("tz", triggerPos.getZ());
        nbt.putDouble("tr", triggerRadius);

        NbtList list = new NbtList();
        for (LoopCurvePoint p : points) {
            list.add(p.toNbt());
        }
        nbt.put("points", list);
        return nbt;
    }

    public static LoopCurve fromNbt(NbtCompound nbt) {
        LoopCurve curve = new LoopCurve(nbt.getString("name"));
        curve.speed = nbt.getDouble("speed");
        curve.triggerPos = new BlockPos(nbt.getInt("tx"), nbt.getInt("ty"), nbt.getInt("tz"));
        curve.triggerRadius = nbt.getDouble("tr");

        NbtList list = nbt.getList("points", 10);
        for (int i = 0; i < list.size(); i++) {
            curve.points.add(LoopCurvePoint.fromNbt(list.getCompound(i)));
        }
        return curve;
    }

    public String getName() {
        return name;
    }

    public List<LoopCurvePoint> getPoints() {
        return points;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public BlockPos getTriggerPos() {
        return triggerPos;
    }

    public void setTriggerPos(BlockPos triggerPos) {
        this.triggerPos = triggerPos;
    }

    public double getTriggerRadius() {
        return triggerRadius;
    }

    public void setTriggerRadius(double triggerRadius) {
        this.triggerRadius = triggerRadius;
    }

    public double getTotalLength() {
        if (segmentLengths == null)
            calculateLengths();
        return totalLength;
    }
}
