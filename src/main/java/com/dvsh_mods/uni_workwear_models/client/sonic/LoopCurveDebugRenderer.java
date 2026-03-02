package com.dvsh_mods.uni_workwear_models.client.sonic;

import com.dvsh_mods.uni_workwear_models.sonic.curve.LoopCurve;
import com.dvsh_mods.uni_workwear_models.sonic.curve.LoopCurvePoint;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

public class LoopCurveDebugRenderer {
    private static final Map<String, LoopCurve> CURVES = new HashMap<>();
    private static boolean enabled = false;

    public static void register() {
        WorldRenderEvents.LAST.register(LoopCurveDebugRenderer::render);
    }

    public static void updateData(NbtCompound nbt) {
        CURVES.clear();
        NbtList list = nbt.getList("curves", 10);
        for (int i = 0; i < list.size(); i++) {
            LoopCurve curve = LoopCurve.fromNbt(list.getCompound(i));
            CURVES.put(curve.getName(), curve);
        }
        enabled = true;
    }

    public static LoopCurve getCurve(String name) {
        return CURVES.get(name);
    }

    private static void render(WorldRenderContext context) {
        if (!enabled || CURVES.isEmpty())
            return;

        Vec3d cameraPos = context.camera().getPos();
        MatrixStack matrices = context.matrixStack();

        matrices.push();
        matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();

        Tessellator tessellator = Tessellator.getInstance();
        for (LoopCurve curve : CURVES.values()) {
            renderCurve(curve, matrices, tessellator);
        }

        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
        matrices.pop();
    }

    private static void renderCurve(LoopCurve curve, MatrixStack matrices, Tessellator tessellator) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        for (LoopCurvePoint p : curve.getPoints()) {
            box(buffer, matrix, p.position(), 0.2f, 1, 1, 0, 1);
        }
        BuiltBuffer builtBuffer = buffer.endNullable();
        if (builtBuffer != null)
            BufferRenderer.drawWithGlobalProgram(builtBuffer);

        if (curve.getPoints().size() >= 4) {
            buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
            Vec3d prev = curve.interpolate(0);
            int steps = 100;
            for (int i = 1; i <= steps; i++) {
                Vec3d current = curve.interpolate((double) i / steps);
                buffer.vertex(matrix, (float) prev.x, (float) prev.y, (float) prev.z).color(0, 1, 1, 1);
                buffer.vertex(matrix, (float) current.x, (float) current.y, (float) current.z).color(0, 1, 1, 1);
                prev = current;
            }
            builtBuffer = buffer.endNullable();
            if (builtBuffer != null)
                BufferRenderer.drawWithGlobalProgram(builtBuffer);
        }

        buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        box(buffer, matrix, Vec3d.ofCenter(curve.getTriggerPos()), (float) curve.getTriggerRadius(), 1, 0, 0, 0.5f);
        builtBuffer = buffer.endNullable();
        if (builtBuffer != null)
            BufferRenderer.drawWithGlobalProgram(builtBuffer);
    }

    private static void box(BufferBuilder buffer, Matrix4f matrix, Vec3d pos, float r, float red, float g, float b,
            float a) {
        float x = (float) pos.x, y = (float) pos.y, z = (float) pos.z;
        buffer.vertex(matrix, x - r, y - r, z - r).color(red, g, b, a);
        buffer.vertex(matrix, x + r, y - r, z - r).color(red, g, b, a);
        buffer.vertex(matrix, x - r, y + r, z - r).color(red, g, b, a);
        buffer.vertex(matrix, x + r, y + r, z - r).color(red, g, b, a);
        buffer.vertex(matrix, x - r, y, z).color(red, g, b, a);
        buffer.vertex(matrix, x + r, y, z).color(red, g, b, a);
        buffer.vertex(matrix, x, y - r, z).color(red, g, b, a);
        buffer.vertex(matrix, x, y + r, z).color(red, g, b, a);
        buffer.vertex(matrix, x, y, z - r).color(red, g, b, a);
        buffer.vertex(matrix, x, y, z + r).color(red, g, b, a);
    }
}
