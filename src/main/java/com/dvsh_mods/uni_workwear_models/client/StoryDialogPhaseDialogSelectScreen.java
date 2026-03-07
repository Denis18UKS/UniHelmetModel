package com.dvsh_mods.uni_workwear_models.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class StoryDialogPhaseDialogSelectScreen extends Screen {
    private static final int ROWS_PER_PAGE = 10;

    private final StoryDialogEditorScreen parent;
    private final String phase;
    private final List<String> dialogNames = new ArrayList<>();
    private final Set<String> selected = new LinkedHashSet<>();
    private int page;

    public StoryDialogPhaseDialogSelectScreen(StoryDialogEditorScreen parent, String phase) {
        super(Text.literal("Phase Dialogs"));
        this.parent = parent;
        this.phase = phase == null ? "" : phase.trim().toLowerCase();
        this.dialogNames.addAll(parent.allDialogTemplates());
        this.dialogNames.sort(String::compareToIgnoreCase);
        this.selected.addAll(parent.phaseDialogNames(this.phase));
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = Math.min(340, this.width - 20);
        int left = this.width / 2 - panelWidth / 2;
        int top = this.height / 2 - 118;

        int from = page * ROWS_PER_PAGE;
        int to = Math.min(dialogNames.size(), from + ROWS_PER_PAGE);
        int y = top;
        for (int i = from; i < to; i++) {
            String name = dialogNames.get(i);
            boolean on = selected.contains(name);
            addDrawableChild(ButtonWidget.builder(Text.literal("S: " + (on ? "YES" : "NO") + " | " + name), b -> {
                if (selected.contains(name)) {
                    selected.remove(name);
                } else {
                    selected.add(name);
                }
                init();
            }).dimensions(left, y, panelWidth, 18).build());
            y += 20;
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> {
            if (page > 0) {
                page--;
                init();
            }
        }).dimensions(left, top + 208, 22, 18).build()).active = page > 0;

        addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> {
            if (page < maxPage()) {
                page++;
                init();
            }
        }).dimensions(left + 24, top + 208, 22, 18).build()).active = page < maxPage();

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> {
            parent.applyPhaseDialogSelection(phase, selected);
            close();
        }).dimensions(left + panelWidth - 146, top + 208, 70, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
                .dimensions(left + panelWidth - 72, top + 208, 70, 18).build());
    }

    private int maxPage() {
        return Math.max(0, (dialogNames.size() - 1) / ROWS_PER_PAGE);
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 134;
        context.drawCenteredTextWithShadow(textRenderer, "Phase: " + phase, cx, top, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "Select dialogs for this phase", cx, top + 11, 0xD6D6A0);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
