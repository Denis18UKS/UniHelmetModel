package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.story.StoryDialogLine;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class StoryDialogAnimationSearchScreen extends Screen {
    private static final int ROWS_PER_PAGE = 7;

    private final StoryDialogLineEditScreen parent;
    private final StoryDialogContentScreen content;
    private final StoryDialogContentScreen.Row row;
    private final List<String> allOptions = new ArrayList<>();
    private final List<String> filtered = new ArrayList<>();

    private TextFieldWidget searchField;
    private String timing;
    private String selectedValue = "";
    private String searchText = "";
    private int page;

    public StoryDialogAnimationSearchScreen(StoryDialogLineEditScreen parent, StoryDialogContentScreen content,
                                            StoryDialogContentScreen.Row row, String timing) {
        super(Text.literal("Search Animation"));
        this.parent = parent;
        this.content = content;
        this.row = row;
        this.timing = normalizeTiming(timing);
        this.allOptions.addAll(content.animationOptions());
        if (this.allOptions.isEmpty() || !this.allOptions.contains("-")) {
            this.allOptions.add(0, "-");
        }
        this.selectedValue = content.animationValue(row, this.timing);
        rebuildFilter("");
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = Math.min(320, this.width - 20);
        int left = this.width / 2 - panelWidth / 2;
        int top = this.height / 2 - 110;

        searchField = new TextFieldWidget(this.textRenderer, left, top, panelWidth, 18, Text.literal("Search"));
        searchField.setMaxLength(64);
        searchField.setText(searchText);
        searchField.setChangedListener(value -> {
            searchText = value;
            rebuildFilter(value);
            page = 0;
            init();
        });
        addSelectableChild(searchField);

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Timing: " + timing.toUpperCase()),
                b -> {
                    timing = cycleTiming(timing);
                    b.setMessage(Text.literal("Timing: " + timing.toUpperCase()));
                }).dimensions(left, top + 22, panelWidth, 18).build());

        int from = page * ROWS_PER_PAGE;
        int to = Math.min(filtered.size(), from + ROWS_PER_PAGE);
        int y = top + 46;
        for (int i = from; i < to; i++) {
            String value = filtered.get(i);
            String label = "-".equals(value) ? "NONE" : value;
            addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                selectedValue = "-".equals(value) ? "" : value;
                applySelection();
            }).dimensions(left, y, panelWidth, 18).build());
            y += 20;
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> {
            if (page > 0) {
                page--;
                init();
            }
        }).dimensions(left, top + 196, 22, 18).build()).active = page > 0;
        addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> {
            if (page < maxPage()) {
                page++;
                init();
            }
        }).dimensions(left + 24, top + 196, 22, 18).build()).active = page < maxPage();

        addDrawableChild(ButtonWidget.builder(Text.literal("Clear"), b -> {
            selectedValue = "";
            applySelection();
        }).dimensions(left + 52, top + 196, 54, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Apply"), b -> applySelection())
                .dimensions(left + panelWidth - 150, top + 196, 70, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
                .dimensions(left + panelWidth - 72, top + 196, 70, 18).build());
    }

    private int maxPage() {
        return Math.max(0, (filtered.size() - 1) / ROWS_PER_PAGE);
    }

    private void rebuildFilter(String query) {
        filtered.clear();
        String needle = query == null ? "" : query.trim().toLowerCase();
        for (String option : allOptions) {
            String value = option == null ? "" : option;
            if ("-".equals(value)) {
                filtered.add(value);
                continue;
            }
            if (needle.isBlank() || value.toLowerCase().contains(needle)) {
                filtered.add(value);
            }
        }
    }

    private void applySelection() {
        content.setAnimationByName(row, timing, selectedValue);
        content.previewAnimation(row, timing);
        parent.updateAnimationLabels();
    }

    private static String normalizeTiming(String raw) {
        if (StoryDialogLine.PHASE_BEFORE.equals(raw)) return StoryDialogLine.PHASE_BEFORE;
        if (StoryDialogLine.PHASE_AFTER.equals(raw)) return StoryDialogLine.PHASE_AFTER;
        return StoryDialogLine.PHASE_DURING;
    }

    private static String cycleTiming(String current) {
        if (StoryDialogLine.PHASE_BEFORE.equals(current)) return StoryDialogLine.PHASE_DURING;
        if (StoryDialogLine.PHASE_DURING.equals(current)) return StoryDialogLine.PHASE_AFTER;
        return StoryDialogLine.PHASE_BEFORE;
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
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 126;
        String current = selectedValue == null || selectedValue.isBlank() ? "NONE" : selectedValue;
        context.drawCenteredTextWithShadow(this.textRenderer, "Search animation", cx, top, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "Selected: " + current, cx, top + 11, 0xD6D6A0);
        searchField.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
