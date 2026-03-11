package com.dvsh_mods.uni_workwear_models.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class StoryDialogColorPickerScreen extends Screen {
    private static final int GRID_SIZE = 72;
    private static final int HUE_WIDTH = 10;
    private static final int PANEL_GAP = 14;

    private final StoryDialogLineEditScreen parent;
    private final StoryDialogContentScreen.Row row;

    private float hue;
    private float sat;
    private float val;

    private TextFieldWidget hexField;
    private boolean draggingSv;
    private boolean draggingHue;

    public StoryDialogColorPickerScreen(StoryDialogLineEditScreen parent, StoryDialogContentScreen.Row row) {
        super(Text.literal("Color Picker"));
        this.parent = parent;
        this.row = row;
        float[] hsv = rgbToHsv(row.colorValue);
        this.hue = hsv[0];
        this.sat = hsv[1];
        this.val = hsv[2];
    }

    @Override
    protected void init() {
        clearChildren();
        int leftPanelWidth = 120;
        int totalWidth = leftPanelWidth + PANEL_GAP + GRID_SIZE + HUE_WIDTH + 20;
        int left = this.width / 2 - totalWidth / 2;
        int top = this.height / 2 - 60;

        hexField = new TextFieldWidget(this.textRenderer, left + 10, top + 62, leftPanelWidth - 20, 16, Text.literal("HEX"));
        hexField.setMaxLength(6);
        hexField.setText(hex());
        hexField.setChangedListener(value -> {
            String cleaned = value.replace("#", "").trim();
            if (cleaned.length() == 6) {
                try {
                    int rgb = Integer.parseInt(cleaned, 16);
                    applyRgb(rgb);
                } catch (NumberFormatException ignored) {
                }
            }
        });
        addSelectableChild(hexField);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int leftPanelWidth = 120;
            int totalWidth = leftPanelWidth + PANEL_GAP + GRID_SIZE + HUE_WIDTH + 20;
            int left = this.width / 2 - totalWidth / 2;
            int top = this.height / 2 - 60;
            int gridLeft = left + leftPanelWidth + PANEL_GAP + 8;
            int gridTop = top + 24;
            int hueLeft = gridLeft + GRID_SIZE + 6;
            if (inside(mouseX, mouseY, gridLeft, gridTop, GRID_SIZE, GRID_SIZE)) {
                updateSv(mouseX, mouseY, gridLeft, gridTop);
                draggingSv = true;
                return true;
            }
            if (inside(mouseX, mouseY, hueLeft, gridTop, HUE_WIDTH, GRID_SIZE)) {
                updateHue(mouseY, gridTop);
                draggingHue = true;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        int leftPanelWidth = 120;
        int totalWidth = leftPanelWidth + PANEL_GAP + GRID_SIZE + HUE_WIDTH + 20;
        int left = this.width / 2 - totalWidth / 2;
        int top = this.height / 2 - 60;
        int gridLeft = left + leftPanelWidth + PANEL_GAP + 8;
        int gridTop = top + 24;
        int hueLeft = gridLeft + GRID_SIZE + 6;
        if (draggingSv) {
            updateSv(mouseX, mouseY, gridLeft, gridTop);
            return true;
        }
        if (draggingHue) {
            updateHue(mouseY, gridTop);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingSv = false;
        draggingHue = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void close() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(parent);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int leftPanelWidth = 120;
        int totalWidth = leftPanelWidth + PANEL_GAP + GRID_SIZE + HUE_WIDTH + 20;
        int left = this.width / 2 - totalWidth / 2;
        int top = this.height / 2 - 60;
        int gridLeft = left + leftPanelWidth + PANEL_GAP + 8;
        int gridTop = top + 24;
        int hueLeft = gridLeft + GRID_SIZE + 6;

        drawInfoPanel(context, left, top, leftPanelWidth);
        drawPropertyPanel(context, gridLeft, gridTop, hueLeft);

        super.render(context, mouseX, mouseY, delta);
        hexField.render(context, mouseX, mouseY, delta);
    }

    private void drawInfoPanel(DrawContext context, int left, int top, int width) {
        context.fill(left, top, left + width, top + 96, 0xFF2B2B2B);
        context.fill(left, top, left + width, top + 16, 0xFFD32F2F);
        context.drawCenteredTextWithShadow(textRenderer, "COLOR INFO", left + width / 2, top + 4, 0xFFFFFFFF);
        int swatchLeft = left + 10;
        int swatchTop = top + 24;
        int swatchRight = left + width - 10;
        int swatchBottom = top + 56;
        context.fill(swatchLeft - 1, swatchTop - 1, swatchRight + 1, swatchBottom + 1, 0xFF000000);
        context.fill(swatchLeft, swatchTop, swatchRight, swatchBottom, 0xFF000000 | (row.colorValue & 0xFFFFFF));
        context.drawTextWithShadow(textRenderer, "HEX:", left + 10, top + 60, 0xFFE0E0E0);
    }

    private void drawPropertyPanel(DrawContext context, int gridLeft, int gridTop, int hueLeft) {
        int panelLeft = gridLeft - 8;
        int panelTop = gridTop - 24;
        int panelRight = hueLeft + HUE_WIDTH + 8;
        int panelBottom = gridTop + GRID_SIZE + 10;
        context.fill(panelLeft, panelTop, panelRight, panelBottom, 0xFF2B2B2B);
        context.fill(panelLeft, panelTop, panelRight, panelTop + 16, 0xFF1976D2);
        context.drawCenteredTextWithShadow(textRenderer, "PROPERTY", (panelLeft + panelRight) / 2, panelTop + 4, 0xFFFFFFFF);

        for (int y = 0; y < GRID_SIZE; y++) {
            float v = 1f - (float) y / (GRID_SIZE - 1);
            for (int x = 0; x < GRID_SIZE; x++) {
                float s = (float) x / (GRID_SIZE - 1);
                int rgb = hsvToRgb(hue, s, v);
                context.fill(gridLeft + x, gridTop + y, gridLeft + x + 1, gridTop + y + 1, 0xFF000000 | rgb);
            }
        }

        for (int y = 0; y < GRID_SIZE; y++) {
            float h = (float) y / (GRID_SIZE - 1) * 360f;
            int rgb = hsvToRgb(h, 1f, 1f);
            context.fill(hueLeft, gridTop + y, hueLeft + HUE_WIDTH, gridTop + y + 1, 0xFF000000 | rgb);
        }

        int sx = gridLeft + Math.round(sat * (GRID_SIZE - 1));
        int sy = gridTop + Math.round((1f - val) * (GRID_SIZE - 1));
        context.fill(sx - 2, sy - 2, sx + 3, sy + 3, 0xFFFFFFFF);
        int hy = gridTop + Math.round((hue / 360f) * (GRID_SIZE - 1));
        context.fill(hueLeft - 2, hy - 1, hueLeft + HUE_WIDTH + 2, hy + 2, 0xFFFFFFFF);
    }

    private void updateSv(double mouseX, double mouseY, int gridLeft, int gridTop) {
        float nx = (float) (mouseX - gridLeft) / (GRID_SIZE - 1);
        float ny = (float) (mouseY - gridTop) / (GRID_SIZE - 1);
        sat = MathHelper.clamp(nx, 0f, 1f);
        val = MathHelper.clamp(1f - ny, 0f, 1f);
        applyRgb(hsvToRgb(hue, sat, val));
    }

    private void updateHue(double mouseY, int gridTop) {
        float ny = (float) (mouseY - gridTop) / (GRID_SIZE - 1);
        hue = MathHelper.clamp(ny, 0f, 1f) * 360f;
        applyRgb(hsvToRgb(hue, sat, val));
    }

    private void applyRgb(int rgb) {
        row.colorValue = rgb & 0xFFFFFF;
        row.colorIndex = StoryDialogContentScreen.closestPaletteIndex(row.colorValue);
        if (hexField != null) {
            String next = hex();
            if (!next.equalsIgnoreCase(hexField.getText().trim())) {
                hexField.setText(next);
            }
        }
        parent.updateColorLabel();
    }

    private String hex() {
        return String.format("%06X", row.colorValue & 0xFFFFFF);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static float[] rgbToHsv(int rgb) {
        float r = ((rgb >> 16) & 0xFF) / 255f;
        float g = ((rgb >> 8) & 0xFF) / 255f;
        float b = (rgb & 0xFF) / 255f;
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float delta = max - min;
        float h;
        if (delta == 0) {
            h = 0;
        } else if (max == r) {
            h = 60f * (((g - b) / delta) % 6f);
        } else if (max == g) {
            h = 60f * (((b - r) / delta) + 2f);
        } else {
            h = 60f * (((r - g) / delta) + 4f);
        }
        if (h < 0) h += 360f;
        float s = max == 0 ? 0 : delta / max;
        float v = max;
        return new float[]{h, s, v};
    }

    private static int hsvToRgb(float h, float s, float v) {
        float c = v * s;
        float x = c * (1f - Math.abs((h / 60f) % 2f - 1f));
        float m = v - c;
        float r1;
        float g1;
        float b1;
        if (h < 60f) {
            r1 = c;
            g1 = x;
            b1 = 0f;
        } else if (h < 120f) {
            r1 = x;
            g1 = c;
            b1 = 0f;
        } else if (h < 180f) {
            r1 = 0f;
            g1 = c;
            b1 = x;
        } else if (h < 240f) {
            r1 = 0f;
            g1 = x;
            b1 = c;
        } else if (h < 300f) {
            r1 = x;
            g1 = 0f;
            b1 = c;
        } else {
            r1 = c;
            g1 = 0f;
            b1 = x;
        }
        int r = Math.round((r1 + m) * 255f);
        int g = Math.round((g1 + m) * 255f);
        int b = Math.round((b1 + m) * 255f);
        return (r << 16) | (g << 8) | b;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
