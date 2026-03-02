package com.dvsh_mods.uni_workwear_models.sonic.curve;

import net.minecraft.util.math.Vec3d;

public class CatmullRom {
    /**
     * Интерполяция Catmull-Rom сплайна.
     * p1 и p2 - точки, между которыми интерполируем.
     * p0 и p3 - контрольные точки.
     */
    public static Vec3d interpolate(Vec3d p0, Vec3d p1, Vec3d p2, Vec3d p3, double t) {
        double t2 = t * t;
        double t3 = t2 * t;

        double f1 = -0.5 * t3 + t2 - 0.5 * t;
        double f2 = 1.5 * t3 - 2.5 * t2 + 1.0;
        double f3 = -1.5 * t3 + 2.0 * t2 + 0.5 * t;
        double f4 = 0.5 * t3 - 0.5 * t2;

        return new Vec3d(
                p0.x * f1 + p1.x * f2 + p2.x * f3 + p3.x * f4,
                p0.y * f1 + p1.y * f2 + p2.y * f3 + p3.y * f4,
                p0.z * f1 + p1.z * f2 + p2.z * f3 + p3.z * f4);
    }

    /**
     * Производная (касательная) Catmull-Rom сплайна.
     */
    public static Vec3d tangent(Vec3d p0, Vec3d p1, Vec3d p2, Vec3d p3, double t) {
        double t2 = t * t;

        double f1 = -1.5 * t2 + 2.0 * t - 0.5;
        double f2 = 4.5 * t2 - 5.0 * t;
        double f3 = -4.5 * t2 + 4.0 * t + 0.5;
        double f4 = 1.5 * t2 - 1.0 * t;

        return new Vec3d(
                p0.x * f1 + p1.x * f2 + p2.x * f3 + p3.x * f4,
                p0.y * f1 + p1.y * f2 + p2.y * f3 + p3.y * f4,
                p0.z * f1 + p1.z * f2 + p2.z * f3 + p3.z * f4).normalize();
    }
}
