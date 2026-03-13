package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.CameraMenuActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class CutsceneListScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget searchField;
    private final List<ButtonWidget> rows = new ArrayList<>();
    private List<String> visible = List.of();
    private int scroll = 0;
    private static final int MAX_ROWS = 8;

    public CutsceneListScreen(Screen parent) {
        super(Text.literal("Cutscenes"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int margin = 12;
        int panelWidth = Math.min(360, this.width - 2 * margin);
        int left = (this.width - panelWidth) / 2;
        int top = margin + 20;

        searchField = new TextFieldWidget(this.textRenderer, left, margin, panelWidth, 20, Text.literal(""));
        searchField.setMaxLength(64);
        addSelectableChild(searchField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Refresh"), btn -> requestList())
                .dimensions(left, top, panelWidth / 2 - 2, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), btn -> close())
                .dimensions(left + panelWidth / 2 + 2, top, panelWidth / 2 - 2, 20).build());

        int listTop = top + 26;
        for (int i = 0; i < MAX_ROWS; i++) {
            int y = listTop + i * 22;
            ButtonWidget btn = ButtonWidget.builder(Text.literal(""), b -> {
                int idx = rows.indexOf(b);
                if (idx >= 0 && idx < visible.size()) {
                    String name = visible.get(idx);
                    CameraCutsceneSelection.setCutscene(name);
                    MinecraftClient.getInstance().setScreen(parent);
                }
            }).dimensions(left, y, panelWidth, 20).build();
            btn.visible = false;
            rows.add(btn);
            addDrawableChild(btn);
        }

        requestList();
        refreshButtons();
    }

    private void requestList() {
        if (ClientPlayNetworking.canSend(CameraMenuActionPayload.ID)) {
            ClientPlayNetworking.send(new CameraMenuActionPayload("list_cutscenes", "", ""));
        }
    }

    public void refreshFromState() {
        refreshButtons();
    }

    private void refreshButtons() {
        List<String> all = CutsceneListClientState.get();
        String filter = searchField == null ? "" : searchField.getText().trim().toLowerCase();
        List<String> filtered = new ArrayList<>();
        for (String name : all) {
            if (filter.isBlank() || name.toLowerCase().contains(filter)) {
                filtered.add(name);
            }
        }
        if (scroll > Math.max(0, filtered.size() - MAX_ROWS)) {
            scroll = Math.max(0, filtered.size() - MAX_ROWS);
        }
        int end = Math.min(filtered.size(), scroll + MAX_ROWS);
        visible = filtered.subList(scroll, end);
        for (int i = 0; i < rows.size(); i++) {
            ButtonWidget btn = rows.get(i);
            if (i < visible.size()) {
                btn.setMessage(Text.literal(visible.get(i)));
                btn.visible = true;
                btn.active = true;
            } else {
                btn.setMessage(Text.literal(""));
                btn.visible = false;
                btn.active = false;
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawTextWithShadow(this.textRenderer, "Search", searchField.getX(), searchField.getY() - 10, 0xFFFFFF);
        searchField.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        boolean handled = super.charTyped(chr, modifiers);
        refreshButtons();
        return handled;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean handled = super.keyPressed(keyCode, scanCode, modifiers);
        refreshButtons();
        return handled;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount > 0) {
            scroll = Math.max(0, scroll - 1);
        } else if (verticalAmount < 0) {
            scroll = scroll + 1;
        }
        refreshButtons();
        return true;
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
