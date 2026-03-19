package com.z_mods.atm.sonic.curve;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Vec3d;

public record LoopCurvePoint(Vec3d position, Vec3d up, float yaw, float pitch, boolean hasRotation) {
    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putDouble("x", position.x);
        nbt.putDouble("y", position.y);
        nbt.putDouble("z", position.z);
        nbt.putDouble("ux", up.x);
        nbt.putDouble("uy", up.y);
        nbt.putDouble("uz", up.z);
        nbt.putFloat("yaw", yaw);
        nbt.putFloat("pitch", pitch);
        nbt.putBoolean("has_rotation", hasRotation);
        return nbt;
    }

    public static LoopCurvePoint fromNbt(NbtCompound nbt) {
        return new LoopCurvePoint(
                new Vec3d(nbt.getDouble("x"), nbt.getDouble("y"), nbt.getDouble("z")),
                new Vec3d(nbt.getDouble("ux"), nbt.getDouble("uy"), nbt.getDouble("uz")),
                nbt.getFloat("yaw"),
                nbt.getFloat("pitch"),
                nbt.getBoolean("has_rotation"));
    }
}
