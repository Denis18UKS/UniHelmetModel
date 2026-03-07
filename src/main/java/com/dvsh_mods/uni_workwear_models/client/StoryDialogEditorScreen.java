package com.dvsh_mods.uni_workwear_models.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class StoryDialogEditorScreen extends Screen {
    private static final int ROWS_PER_PAGE = 8;

    private final String triggerName;
    private final String currentDialogName;
    private final String currentSerializedLines;
    private final String animationOptions;
    private final String triggerOptions;
    private final List<Entry> entries = new ArrayList<>();
    private int page;

    public StoryDialogEditorScreen(String triggerName, String dialogName, String serializedLines, String animationOptions, String dialogEntries, String triggerOptions) {
        super(Text.literal("Dialog List"));
        this.triggerName = triggerName == null ? "" : triggerName;
        this.currentDialogName = dialogName == null ? "" : dialogName;
        this.currentSerializedLines = serializedLines == null ? "" : serializedLines;
        this.animationOptions = animationOptions == null ? "" : animationOptions;
        this.triggerOptions = triggerOptions == null ? "" : triggerOptions;
        parseEntries(dialogEntries);
        if (entries.isEmpty()) {
            entries.add(new Entry(this.currentDialogName.isBlank() ? this.triggerName + "_dialog" : this.currentDialogName, this.currentSerializedLines));
        }
        ensureCurrentExists();
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = Math.min(280, this.width - 20);
        int left = this.width / 2 - panelWidth / 2;
        int top = this.height / 2 - 96;

        int from = page * ROWS_PER_PAGE;
        int to = Math.min(entries.size(), from + ROWS_PER_PAGE);
        int y = top;
        for (int i = from; i < to; i++) {
            final int idx = i;
            Entry entry = entries.get(i);
            String marker = entry.name.equalsIgnoreCase(currentDialogName) ? "* " : "";
            addDrawableChild(ButtonWidget.builder(Text.literal(marker + (i + 1) + ". " + truncate(entry.name, 26)),
                    b -> openDialog(idx)).dimensions(left, y, panelWidth, 18).build());
            y += 20;
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> {
            if (page > 0) {
                page--;
                init();
            }
        }).dimensions(left, top + 188, 22, 18).build()).active = page > 0;

        addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> {
            if (page < maxPage()) {
                page++;
                init();
            }
        }).dimensions(left + 24, top + 188, 22, 18).build()).active = page < maxPage();

        addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> {
            String name = uniqueName(triggerName + "_dialog");
            entries.add(new Entry(name, ""));
            page = maxPage();
            init();
        }).dimensions(left + 52, top + 188, 30, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("-"), b -> {
            if (!entries.isEmpty()) {
                entries.remove(entries.size() - 1);
                if (entries.isEmpty()) {
                    entries.add(new Entry(uniqueName(triggerName + "_dialog"), ""));
                }
                page = Math.min(page, maxPage());
                init();
            }
        }).dimensions(left + 84, top + 188, 30, 18).build()).active = entries.size() > 1;

        addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), b -> close())
                .dimensions(left + panelWidth - 72, top + 188, 72, 18).build());
    }

    private void ensureCurrentExists() {
        if (currentDialogName.isBlank()) {
            return;
        }
        for (Entry entry : entries) {
            if (entry.name.equalsIgnoreCase(currentDialogName)) {
                if (entry.serialized.isBlank()) {
                    entry.serialized = currentSerializedLines;
                }
                return;
            }
        }
        entries.add(new Entry(currentDialogName, currentSerializedLines));
    }

    private String uniqueName(String base) {
        String candidate = base;
        int i = 2;
        while (containsName(candidate)) {
            candidate = base + "_" + i++;
        }
        return candidate;
    }

    private boolean containsName(String name) {
        for (Entry entry : entries) {
            if (entry.name.equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    private int maxPage() {
        return Math.max(0, (entries.size() - 1) / ROWS_PER_PAGE);
    }

    private void openDialog(int index) {
        Entry entry = entries.get(index);
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(new StoryDialogContentScreen(triggerName, entry.name, entry.serialized, animationOptions, triggerOptions));
        }
    }

    private static void parseEntries(List<Entry> target, String raw) {
        if (raw == null || raw.isBlank()) return;
        for (String token : raw.split(";;")) {
            String[] parts = token.split("\\|", 2);
            if (parts.length < 1) continue;
            String name = unescape(parts[0]);
            String serialized = parts.length > 1 ? unescape(parts[1]) : "";
            if (!name.isBlank()) {
                target.add(new Entry(name, serialized));
            }
        }
    }

    private void parseEntries(String raw) {
        parseEntries(this.entries, raw);
    }

    private static String unescape(String value) {
        return value.replace("\\s", ";;").replace("\\p", "|").replace("\\\\", "\\");
    }

    private static String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max - 1) + ".";
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 112;
        context.drawCenteredTextWithShadow(textRenderer, "Dialogs list", cx, top, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "Trigger: " + triggerName, cx, top + 11, 0xB8B8B8);
        context.drawCenteredTextWithShadow(textRenderer, "Click dialog name to edit phrases", cx, top + 22, 0xD6D6A0);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static final class Entry {
        private final String name;
        private String serialized;

        private Entry(String name, String serialized) {
            this.name = name == null ? "" : name;
            this.serialized = serialized == null ? "" : serialized;
        }
    }

    static record PaletteColor(String label, int color) {
    }
}
