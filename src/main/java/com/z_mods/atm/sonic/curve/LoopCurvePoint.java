package com.dvsh_mods.uni_workwear_models.sonic.curve;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Vec3d;

public record LoopCurvePoint(Vec3d position, Vec3d up, float yaw, float pitch, boolean hasRotation) {
    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putDouble("px", position.x);
        nbt.putDouble("py", position.y);
        nbt.putDouble("pz", position.z);
        nbt.putDouble("ux", up.x);
        nbt.putDouble("uy", up.y);
        nbt.putDouble("uz", up.z);
        nbt.putBoolean("hr", hasRotation);
        if (hasRotation) {
            nbt.putFloat("yaw", yaw);
            nbt.putFloat("pitch", pitch);
        }
        return nbt;
    }

    public static LoopCurvePoint fromNbt(NbtCompound nbt) {
        boolean hasRotation = nbt.getBoolean("hr");
        return new LoopCurvePoint(
                new Vec3d(nbt.getDouble("px"), nbt.getDouble("py"), nbt.getDouble("pz")),
                new Vec3d(nbt.getDouble("ux"), nbt.getDouble("uy"), nbt.getDouble("uz")),
                hasRotation ? nbt.getFloat("yaw") : 0f,
                hasRotation ? nbt.getFloat("pitch") : 0f,
                hasRotation);
    }
    public LoopCurvePoint(Vec3d position, Vec3d up) {
        this(position, up, 0f, 0f, false);
    }
}
