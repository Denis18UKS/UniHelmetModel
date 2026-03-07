package com.dvsh_mods.uni_workwear_models.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class StoryDialogLinkScreen extends Screen {
    private static final int ROWS_PER_PAGE = 10;

    private final StoryDialogEditorScreen parent;
    private final int entryIndex;
    private final Set<String> selected = new LinkedHashSet<>();
    private final List<Row> rows = new ArrayList<>();
    private int page;

    public StoryDialogLinkScreen(StoryDialogEditorScreen parent, int entryIndex) {
        super(Text.literal("Dialog Links"));
        this.parent = parent;
        this.entryIndex = entryIndex;
        this.selected.addAll(parent.linkedFor(entryIndex));
        buildRows();
    }

    private void buildRows() {
        rows.clear();
        addGroup("POINT");
        addGroup("AREA");
        addGroup("ROUTE");
    }

    private void addGroup(String mode) {
        List<StoryDialogEditorScreen.TriggerEntry> group = parent.triggerCatalog().stream()
                .filter(t -> mode.equalsIgnoreCase(t.mode))
                .sorted((a, b) -> a.name.compareToIgnoreCase(b.name))
                .toList();
        if (group.isEmpty()) {
            return;
        }
        rows.add(Row.heading(mode));
        for (StoryDialogEditorScreen.TriggerEntry trigger : group) {
            rows.add(Row.trigger(trigger.name));
        }
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = Math.min(340, this.width - 20);
        int left = this.width / 2 - panelWidth / 2;
        int top = this.height / 2 - 120;

        int from = page * ROWS_PER_PAGE;
        int to = Math.min(rows.size(), from + ROWS_PER_PAGE);
        int y = top;
        for (int i = from; i < to; i++) {
            Row row = rows.get(i);
            if (row.heading) {
                addDrawableChild(ButtonWidget.builder(Text.literal("[" + row.label + "]"), b -> {})
                        .dimensions(left, y, panelWidth, 18).build()).active = false;
            } else {
                String name = row.label;
                boolean on = selected.contains(name);
                addDrawableChild(ButtonWidget.builder(Text.literal((on ? "[x] " : "[ ] ") + name), b -> {
                    if (selected.contains(name)) {
                        selected.remove(name);
                    } else {
                        selected.add(name);
                    }
                    init();
                }).dimensions(left, y, panelWidth, 18).build());
            }
            y += 20;
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> {
            if (page > 0) {
                page--;
                init();
            }
        }).dimensions(left, top + 206, 22, 18).build()).active = page > 0;

        addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> {
            if (page < maxPage()) {
                page++;
                init();
            }
        }).dimensions(left + 24, top + 206, 22, 18).build()).active = page < maxPage();

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> {
            parent.applyLinked(entryIndex, selected);
            close();
        }).dimensions(left + panelWidth - 146, top + 206, 70, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
                .dimensions(left + panelWidth - 72, top + 206, 70, 18).build());
    }

    private int maxPage() {
        return Math.max(0, (rows.size() - 1) / ROWS_PER_PAGE);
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
        int top = this.height / 2 - 136;
        context.drawCenteredTextWithShadow(textRenderer, "Select linked triggers", cx, top, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "Grouped by type (POINT/AREA/ROUTE)", cx, top + 11, 0xD6D6A0);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static final class Row {
        final boolean heading;
        final String label;

        private Row(boolean heading, String label) {
            this.heading = heading;
            this.label = label;
        }

        static Row heading(String text) {
            return new Row(true, text);
        }

        static Row trigger(String name) {
            return new Row(false, name);
        }
    }
}
