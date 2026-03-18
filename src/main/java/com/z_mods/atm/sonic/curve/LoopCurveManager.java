package com.dvsh_mods.uni_workwear_models.sonic.curve;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;

public class LoopCurveManager extends PersistentState {
    private static final String DATA_ID = "uni_sonic_curves";
    private final Map<String, LoopCurve> curves = new HashMap<>();

    public static LoopCurveManager get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(
                new Type<>(
                        LoopCurveManager::new,
                        (nbt, registryLookup) -> fromNbt(nbt),
                        null
                ),
                DATA_ID);
    }

    public void addCurve(LoopCurve curve) {
        curves.put(curve.getName(), curve);
        markDirty();
    }

    public LoopCurve getCurve(String name) {
        return curves.get(name);
    }

    public Map<String, LoopCurve> getAllCurves() {
        return curves;
    }

    public void removeCurve(String name) {
        curves.remove(name);
        markDirty();
    }

    public LoopCurve findCurveAt(Vec3d pos) {
        for (LoopCurve curve : curves.values()) {
            if (pos.distanceTo(Vec3d.ofCenter(curve.getTriggerPos())) <= curve.getTriggerRadius()) {
                if (curve.getPoints().size() >= 4) {
                    return curve;
                }
            }
        }
        return null;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtList list = new NbtList();
        for (LoopCurve curve : curves.values()) {
            list.add(curve.toNbt());
        }
        nbt.put("curves", list);
        return nbt;
    }

    public static LoopCurveManager fromNbt(NbtCompound nbt) {
        LoopCurveManager manager = new LoopCurveManager();
        NbtList list = nbt.getList("curves", 10);
        for (int i = 0; i < list.size(); i++) {
            LoopCurve curve = LoopCurve.fromNbt(list.getCompound(i));
            manager.curves.put(curve.getName(), curve);
        }
        return manager;
    }
}
