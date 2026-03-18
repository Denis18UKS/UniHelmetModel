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
    private boolean enabled;
    private boolean oneShot;
    private boolean consumed;
    private String dialogName;
    private String commands;
    private final BlockPos min;
    private final BlockPos max;
    private final List<BlockPos> routePoints;

    public StoryTrigger(String name, StoryTriggerMode mode, boolean visible, boolean enabled, boolean oneShot, boolean consumed,
                        String dialogName, String commands, BlockPos min, BlockPos max, List<BlockPos> routePoints) {
        this.name = normalize(name);
        this.mode = mode;
        this.visible = visible;
        this.enabled = enabled;
        this.oneShot = oneShot;
        this.consumed = consumed;
        this.dialogName = normalize(dialogName);
        this.commands = normalizeCommands(commands);
        this.min = min.toImmutable();
        this.max = max.toImmutable();
        this.routePoints = new ArrayList<>(routePoints);
    }

    public static StoryTrigger point(String name, BlockPos pos) {
        return new StoryTrigger(name, StoryTriggerMode.POINT, true, true, false, false, "", "", pos, pos, List.of(pos));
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
        return new StoryTrigger(name, StoryTriggerMode.AREA, true, true, false, false, "", "", min, max, List.of(min, max));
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
        return new StoryTrigger(name, StoryTriggerMode.ROUTE, true, true, false, false, "", "", min, max, points);
    }

    public StoryTrigger withEditorFields(String newName, String newDialogName, boolean newVisible, boolean newEnabled, boolean newOneShot, String newCommands) {
        return new StoryTrigger(newName, mode, newVisible, newEnabled, newOneShot, false, newDialogName, newCommands, min, max, routePoints);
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

    public boolean enabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean oneShot() {
        return oneShot;
    }

    public void setOneShot(boolean oneShot) {
        this.oneShot = oneShot;
    }

    public boolean consumed() {
        return consumed;
    }

    public void setConsumed(boolean consumed) {
        this.consumed = consumed;
    }

    public String dialogName() {
        return dialogName;
    }

    public void setDialogName(String dialogName) {
        this.dialogName = normalize(dialogName);
    }

    public String commands() {
        return commands;
    }

    public void setCommands(String commands) {
        this.commands = normalizeCommands(commands);
    }

    public boolean hasCommands() {
        return !commands.isBlank();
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

    public Vec3d center() {
        return box().getCenter();
    }

    public boolean contains(Vec3d pos) {
        return mode == StoryTriggerMode.AREA && box().contains(pos);
    }

    public String positionSummary() {
        return switch (mode) {
            case POINT -> min.toShortString();
            case AREA -> min.toShortString() + " -> " + max.toShortString();
            case ROUTE -> "points=" + routePoints.size();
        };
    }

    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putString("name", name);
        nbt.putString("mode", mode.name());
        nbt.putBoolean("visible", visible);
        nbt.putBoolean("enabled", enabled);
        nbt.putBoolean("oneShot", oneShot);
        nbt.putBoolean("consumed", consumed);
        nbt.putString("dialogName", dialogName);
        nbt.putString("commands", commands);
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
        boolean enabled = !nbt.contains("enabled", NbtElement.BYTE_TYPE) || nbt.getBoolean("enabled");
        boolean oneShot = nbt.contains("oneShot", NbtElement.BYTE_TYPE) && nbt.getBoolean("oneShot");
        boolean consumed = nbt.contains("consumed", NbtElement.BYTE_TYPE) && nbt.getBoolean("consumed");
        String dialogName = nbt.contains("dialogName", NbtElement.STRING_TYPE) ? nbt.getString("dialogName") : "";
        String commands = nbt.contains("commands", NbtElement.STRING_TYPE) ? nbt.getString("commands") : "";
        BlockPos min = new BlockPos(nbt.getInt("minX"), nbt.getInt("minY"), nbt.getInt("minZ"));
        BlockPos max = new BlockPos(nbt.getInt("maxX"), nbt.getInt("maxY"), nbt.getInt("maxZ"));

        List<BlockPos> routePoints = new ArrayList<>();
        NbtList list = nbt.getList("routePoints", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            NbtCompound pointNbt = list.getCompound(i);
            routePoints.add(new BlockPos(pointNbt.getInt("x"), pointNbt.getInt("y"), pointNbt.getInt("z")));
        }
        return new StoryTrigger(name, mode, visible, enabled, oneShot, consumed, dialogName, commands, min, max, routePoints);
    }

    public static String normalize(String name) {
        return name == null ? "" : name.trim().toLowerCase();
    }

    private static String normalizeCommands(String raw) {
        return raw == null ? "" : raw.trim();
    }
}
