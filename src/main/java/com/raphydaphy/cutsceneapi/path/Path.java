package com.raphydaphy.cutsceneapi.path;

import net.minecraft.util.Pair;
import org.joml.Vector3f;

public interface Path {
    Vector3f getPoint(float position);

    Pair<Float, Float> getRotation(float position);
}
