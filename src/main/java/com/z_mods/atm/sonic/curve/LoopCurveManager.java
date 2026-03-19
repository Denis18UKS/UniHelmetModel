package com.z_mods.atm.sonic.curve;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class LoopCurveManager {
    private static final Map<String, LoopCurveManager> INSTANCES = new ConcurrentHashMap<>();

    private final Map<String, LoopCurve> curves = new LinkedHashMap<>();

    private LoopCurveManager() {
    }

    public static LoopCurveManager get(World world) {
        String key = world instanceof ServerWorld serverWorld
                ? serverWorld.getRegistryKey().getValue().toString()
                : world.getRegistryKey().getValue().toString();
        return INSTANCES.computeIfAbsent(key, ignored -> new LoopCurveManager());
    }

    public void addCurve(LoopCurve curve) {
        if (curve != null) {
            curves.put(curve.getName(), curve);
        }
    }

    public LoopCurve getCurve(String name) {
        return curves.get(name);
    }

    public Map<String, LoopCurve> getAllCurves() {
        return curves;
    }

    public void removeCurve(String name) {
        curves.remove(name);
    }

    public LoopCurve findCurveAt(Vec3d pos) {
        if (pos == null) {
            return null;
        }
        for (LoopCurve curve : curves.values()) {
            Vec3d center = Vec3d.ofCenter(curve.getTriggerPos());
            if (center.squaredDistanceTo(pos) <= curve.getTriggerRadius() * curve.getTriggerRadius()) {
                return curve;
            }
        }
        return null;
    }
}
