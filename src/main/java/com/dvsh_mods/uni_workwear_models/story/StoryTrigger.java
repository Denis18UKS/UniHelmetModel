package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public class StoryTrigger {
    private final String name;
    private final StoryTriggerMode mode;
    private boolean visible;
    private final BlockPos min;
    private final BlockPos max;
    private final List<BlockPos> routePoints;

    public StoryTrigger(String name, StoryTriggerMode mode, boolean visible, BlockPos min, BlockPos max, List<BlockPos> routePoints) {
        this.name = normalize(name);
        this.mode = mode;
        this.visible = visible;
        this.min = min.toImmutable();
        this.max = max.toImmutable();
        this.routePoints = new ArrayList<>(routePoints);
    }

    public static StoryTrigger point(String name, BlockPos pos) {
        return new StoryTrigger(name, StoryTriggerMode.POINT, true, pos, pos, List.of(pos));
    }

    public static StoryTrigger area(String name, BlockPos first, BlockPos second) {
        BlockPos min = new BlockPos(
                Math.min(first.getX(), second.getX()),
                Math.min(first.getY(), second.getY()),
                Math.min(first.getZ(), second.getZ()));
        BlockPos max = new BlockPos(
                Math.max(first.getX(), second.getX()),
                Math.max(first.getY(), second.getY()),
                Math.max(first.getZ(), second.getZ()));
        return new StoryTrigger(name, StoryTriggerMode.AREA, true, min, max, List.of(min, max));
    }

    public static StoryTrigger route(String name, List<BlockPos> points) {
        if (points.isEmpty()) {
            throw new IllegalArgumentException("Route points cannot be empty");
        }

        BlockPos min = points.get(0);
        BlockPos max = points.get(0);
        for (BlockPos point : points) {
            min = new BlockPos(
                    Math.min(min.getX(), point.getX()),
                    Math.min(min.getY(), point.getY()),
                    Math.min(min.getZ(), point.getZ()));
            max = new BlockPos(
                    Math.max(max.getX(), point.getX()),
                    Math.max(max.getY(), point.getY()),
                    Math.max(max.getZ(), point.getZ()));
        }
        return new StoryTrigger(name, StoryTriggerMode.ROUTE, true, min, max, points);
    }

    public String name() {
        return name;
    }

    public StoryTriggerMode mode() {
        return mode;
    }

    public boolean visible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public BlockPos min() {
        return min;
    }

    public BlockPos max() {
        return max;
    }

    public List<BlockPos> routePoints() {
        return routePoints;
    }

    public Box box() {
        return new Box(min.getX(), min.getY(), min.getZ(), max.getX() + 1.0, max.getY() + 1.0, max.getZ() + 1.0);
    }

    public boolean contains(Vec3d pos) {
        return mode == StoryTriggerMode.AREA && box().contains(pos);
    }

    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putString("name", name);
        nbt.putString("mode", mode.name());
        nbt.putBoolean("visible", visible);
        nbt.putInt("minX", min.getX());
        nbt.putInt("minY", min.getY());
        nbt.putInt("minZ", min.getZ());
        nbt.putInt("maxX", max.getX());
        nbt.putInt("maxY", max.getY());
        nbt.putInt("maxZ", max.getZ());

        NbtList route = new NbtList();
        for (BlockPos point : routePoints) {
            NbtCompound pointNbt = new NbtCompound();
            pointNbt.putInt("x", point.getX());
            pointNbt.putInt("y", point.getY());
            pointNbt.putInt("z", point.getZ());
            route.add(pointNbt);
        }
        nbt.put("routePoints", route);
        return nbt;
    }

    public static StoryTrigger fromNbt(NbtCompound nbt) {
        String name = nbt.getString("name");
        StoryTriggerMode mode = StoryTriggerMode.valueOf(nbt.getString("mode"));
        boolean visible = !nbt.contains("visible", NbtElement.BYTE_TYPE) || nbt.getBoolean("visible");
        BlockPos min = new BlockPos(nbt.getInt("minX"), nbt.getInt("minY"), nbt.getInt("minZ"));
        BlockPos max = new BlockPos(nbt.getInt("maxX"), nbt.getInt("maxY"), nbt.getInt("maxZ"));

        List<BlockPos> routePoints = new ArrayList<>();
        NbtList list = nbt.getList("routePoints", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            NbtCompound pointNbt = list.getCompound(i);
            routePoints.add(new BlockPos(pointNbt.getInt("x"), pointNbt.getInt("y"), pointNbt.getInt("z")));
        }
        return new StoryTrigger(name, mode, visible, min, max, routePoints);
    }

    public static String normalize(String name) {
        return name == null ? "" : name.trim().toLowerCase();
    }
}
