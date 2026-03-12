package com.raphydaphy.cutsceneapi.path;

import com.raphydaphy.cutsceneapi.utils.CutsceneUtils;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.util.Pair;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
// Use fully-qualified java.nio.file.Path to avoid clashing with cutscene Path interface.
import java.util.ArrayList;
import java.util.List;

public class RecordedPath implements Path {
    private final int length;
    private final Vector3f[] positions;
    private final float[] pitch;
    private final float[] yaw;

    public RecordedPath(Vector3f[] positions, float[] pitch, float[] yaw) {
        int total = positions.length;
        this.length = total;
        this.positions = positions;
        this.pitch = pitch;
        this.yaw = yaw;
    }

    public int length() {
        return length;
    }

    public Vector3f getPointAtIndex(int index) {
        if (length == 0) {
            return new Vector3f();
        }
        int clamped = Math.max(0, Math.min(length - 1, index));
        return positions[clamped];
    }

    public float getYawAtIndex(int index) {
        if (length == 0) {
            return 0.0f;
        }
        int clamped = Math.max(0, Math.min(length - 1, index));
        return yaw[clamped];
    }

    public float getPitchAtIndex(int index) {
        if (length == 0) {
            return 0.0f;
        }
        int clamped = Math.max(0, Math.min(length - 1, index));
        return pitch[clamped];
    }

    @Override
    public Vector3f getPoint(float position) {
        if (length == 0) {
            return new Vector3f();
        }
        float index = position * (length - 1);
        int cur = (int) index;
        float time = index - cur;

        Vector3f curPos = positions[cur];
        Vector3f prevPos = positions[cur <= 0 ? cur : cur - 1];

        return new Vector3f(
                CutsceneUtils.lerp(prevPos.x, curPos.x, time),
                CutsceneUtils.lerp(prevPos.y, curPos.y, time),
                CutsceneUtils.lerp(prevPos.z, curPos.z, time)
        );
    }

    @Override
    public Pair<Float, Float> getRotation(float position) {
        if (length == 0) {
            return new Pair<>(0.0f, 0.0f);
        }
        float index = position * (length - 1);
        int cur = (int) index;
        int prev = cur <= 0 ? cur : cur - 1;
        float time = index - cur;

        return new Pair<>(
                CutsceneUtils.lerp(pitch[prev], pitch[cur], time),
                CutsceneUtils.lerp(yaw[prev], yaw[cur], time)
        );
    }

    public static RecordedPath fromTag(NbtCompound tag) {
        int length = tag.getInt("Length");
        Builder builder = builder();
        for (int i = 0; i < length; i++) {
            NbtCompound entry = tag.getCompound("Entry" + i);
            if (entry == null) continue;
            builder.with(new Vector3f(entry.getFloat("PosX"), entry.getFloat("PosY"), entry.getFloat("PosZ")),
                    entry.getFloat("Pitch"),
                    entry.getFloat("Yaw"));
        }
        return builder.build();
    }

    public static RecordedPath fromInputStream(InputStream stream) throws IOException {
        NbtCompound tag = NbtIo.readCompressed(stream, NbtSizeTracker.ofUnlimitedBytes());
        return fromTag(tag);
    }

    public static RecordedPath fromFile(java.nio.file.Path file) throws IOException {
        try (InputStream stream = Files.newInputStream(file)) {
            return fromInputStream(stream);
        }
    }

    public void writeToFile(java.nio.file.Path file) throws IOException {
        try (OutputStream out = Files.newOutputStream(file)) {
            NbtIo.writeCompressed(toTag(), out);
        }
    }

    public NbtCompound toTag() {
        return builder()
                .withAll(positions, pitch, yaw)
                .toTag();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final List<Vector3f> positions = new ArrayList<>();
        private final List<Float> pitch = new ArrayList<>();
        private final List<Float> yaw = new ArrayList<>();

        public Builder with(Vector3f point, float pitch, float yaw) {
            this.positions.add(point);
            this.pitch.add(pitch);
            this.yaw.add(yaw);
            return this;
        }

        public Builder with(Vec3d pos, float pitch, float yaw) {
            return with(new Vector3f((float) pos.x, (float) pos.y, (float) pos.z), pitch, yaw);
        }

        public Builder withAll(Vector3f[] positions, float[] pitch, float[] yaw) {
            for (int i = 0; i < positions.length; i++) {
                with(positions[i], pitch[i], yaw[i]);
            }
            return this;
        }

        public NbtCompound toTag() {
            NbtCompound tag = new NbtCompound();
            tag.putInt("Length", positions.size());
            for (int i = 0; i < positions.size(); i++) {
                NbtCompound entry = new NbtCompound();
                Vector3f pos = positions.get(i);
                entry.putFloat("PosX", pos.x);
                entry.putFloat("PosY", pos.y);
                entry.putFloat("PosZ", pos.z);
                entry.putFloat("Pitch", pitch.get(i));
                entry.putFloat("Yaw", yaw.get(i));
                tag.put("Entry" + i, entry);
            }
            return tag;
        }

        public RecordedPath build() {
            Vector3f[] positionsArr = positions.toArray(new Vector3f[0]);
            float[] pitchArr = new float[pitch.size()];
            float[] yawArr = new float[yaw.size()];
            for (int i = 0; i < pitchArr.length; i++) {
                pitchArr[i] = pitch.get(i);
                yawArr[i] = yaw.get(i);
            }
            return new RecordedPath(positionsArr, pitchArr, yawArr);
        }
    }
}
