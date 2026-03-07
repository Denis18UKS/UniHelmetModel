package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.SubmitStoryDialogEditorPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class StoryDialogEditorScreen extends Screen {
    private static final int ROWS_PER_PAGE = 8;

    private final String triggerName;
    private final String currentDialogName;
    private final String currentSerializedLines;
    private final String animationOptions;
    private final String triggerOptionsRaw;
    private final String triggerCatalogRaw;
    private final List<String> triggerOptions = new ArrayList<>();
    private final List<TriggerEntry> triggerCatalog = new ArrayList<>();
    private final List<Entry> entries = new ArrayList<>();
    private int page;

    public StoryDialogEditorScreen(String triggerName, String dialogName, String serializedLines, String animationOptions, String dialogEntries, String triggerOptions, String triggerCatalog) {
        super(Text.literal("Dialog List"));
        this.triggerName = triggerName == null ? "" : triggerName;
        this.currentDialogName = dialogName == null ? "" : dialogName;
        this.currentSerializedLines = serializedLines == null ? "" : serializedLines;
        this.animationOptions = animationOptions == null ? "" : animationOptions;
        this.triggerOptionsRaw = triggerOptions == null ? "" : triggerOptions;
        this.triggerCatalogRaw = triggerCatalog == null ? "" : triggerCatalog;
        parseTriggerOptions(this.triggerOptionsRaw);
        parseTriggerCatalog(this.triggerCatalogRaw);
        parseEntries(dialogEntries);
        if (entries.isEmpty()) {
            entries.add(new Entry(this.currentDialogName.isBlank() ? this.triggerName + "_dialog" : this.currentDialogName, this.currentSerializedLines, this.triggerName));
        }
        ensureCurrentExists();
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = Math.min(320, this.width - 20);
        int left = this.width / 2 - panelWidth / 2;
        int top = this.height / 2 - 96;

        int from = page * ROWS_PER_PAGE;
        int to = Math.min(entries.size(), from + ROWS_PER_PAGE);
        int y = top;
        for (int i = from; i < to; i++) {
            final int idx = i;
            Entry entry = entries.get(i);
            int deleteWidth = 22;
            int linkWidth = 34;
            int bindWidth = 78;
            int editWidth = panelWidth - bindWidth - linkWidth - deleteWidth - 6;
            String marker = entry.name.equalsIgnoreCase(currentDialogName) ? "* " : "";
            addDrawableChild(ButtonWidget.builder(Text.literal(marker + (i + 1) + ". " + truncate(entry.name, 18)),
                    b -> openDialog(idx)).dimensions(left, y, editWidth, 18).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("To:" + truncate(entry.boundTrigger, 8)),
                    b -> {
                        entry.boundTrigger = nextTrigger(entry.boundTrigger);
                        b.setMessage(Text.literal("To:" + truncate(entry.boundTrigger, 8)));
                    }).dimensions(left + editWidth + 2, y, bindWidth, 18).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("L+"),
                    b -> linkDialog(idx)).dimensions(left + editWidth + bindWidth + 4, y, linkWidth, 18).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("X"),
                    b -> deleteDialog(idx)).dimensions(left + editWidth + bindWidth + linkWidth + 6, y, deleteWidth, 18).build());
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
            entries.add(new Entry(name, "", triggerName));
            page = maxPage();
            init();
        }).dimensions(left + 52, top + 188, 30, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> saveBindings())
                .dimensions(left + panelWidth - 146, top + 188, 70, 18).build());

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
                if (entry.boundTrigger.isBlank() || "-".equals(entry.boundTrigger)) {
                    entry.boundTrigger = triggerName;
                }
                if (entry.linkedTriggers.isEmpty() && !entry.boundTrigger.isBlank() && !"-".equals(entry.boundTrigger)) {
                    entry.linkedTriggers.add(entry.boundTrigger);
                }
                return;
            }
        }
        entries.add(new Entry(currentDialogName, currentSerializedLines, triggerName));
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
        String targetTrigger = entry.boundTrigger == null || entry.boundTrigger.isBlank() || "-".equals(entry.boundTrigger)
                ? triggerName
                : entry.boundTrigger;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(new StoryDialogContentScreen(targetTrigger, entry.name, entry.serialized, animationOptions, triggerOptionsRaw));
        }
    }

    private void deleteDialog(int index) {
        Entry entry = entries.get(index);
        if (ClientPlayNetworking.canSend(SubmitStoryDialogEditorPayload.ID)) {
            ClientPlayNetworking.send(new SubmitStoryDialogEditorPayload(entry.boundTrigger, entry.name, "", true));
        }
        entries.remove(index);
        if (entries.isEmpty()) {
            entries.add(new Entry(uniqueName(triggerName + "_dialog"), "", triggerName));
        }
        page = Math.min(page, maxPage());
        init();
    }

    private void saveBindings() {
        if (!ClientPlayNetworking.canSend(SubmitStoryDialogEditorPayload.ID)) {
            return;
        }
        for (Entry entry : entries) {
            if (entry.name.isBlank() || entry.serialized.isBlank()) {
                continue;
            }
            ClientPlayNetworking.send(new SubmitStoryDialogEditorPayload("-", entry.name, entry.serialized, false));
            Set<String> links = new LinkedHashSet<>(entry.linkedTriggers);
            if (entry.boundTrigger != null && !entry.boundTrigger.isBlank() && !"-".equals(entry.boundTrigger)) {
                links.add(entry.boundTrigger);
            }
            for (String link : links) {
                ClientPlayNetworking.send(new SubmitStoryDialogEditorPayload(link, entry.name, entry.serialized, false));
            }
        }
        close();
    }

    private void linkDialog(int index) {
        Entry entry = entries.get(index);
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(new StoryDialogLinkScreen(this, index));
        }
    }

    private String nextTrigger(String current) {
        if (triggerOptions.isEmpty()) {
            return triggerName;
        }
        int idx = triggerOptions.indexOf(StoryDialogEditorManagerCompat.normalize(current));
        int next = idx < 0 ? 0 : (idx + 1) % triggerOptions.size();
        return triggerOptions.get(next);
    }

    private void parseTriggerOptions(String raw) {
        triggerOptions.clear();
        if (raw == null || raw.isBlank()) {
            triggerOptions.add("-");
            if (!triggerName.isBlank()) triggerOptions.add(triggerName);
            return;
        }
        for (String token : raw.split("\\|")) {
            String normalized = StoryDialogEditorManagerCompat.normalize(token);
            if (!normalized.isBlank() && !triggerOptions.contains(normalized)) {
                triggerOptions.add(normalized);
            }
        }
        if (!triggerOptions.contains("-")) {
            triggerOptions.add(0, "-");
        }
        if (!triggerName.isBlank() && !triggerOptions.contains(triggerName)) {
            triggerOptions.add(triggerName);
        }
    }

    private void parseTriggerCatalog(String raw) {
        triggerCatalog.clear();
        if (raw == null || raw.isBlank()) {
            return;
        }
        for (String token : raw.split(";;")) {
            String[] parts = token.split("\\|", 2);
            if (parts.length < 1) continue;
            String name = StoryDialogEditorManagerCompat.normalize(unescape(parts[0]));
            String mode = parts.length > 1 ? parts[1].trim().toUpperCase() : "AREA";
            if (name.isBlank()) continue;
            triggerCatalog.add(new TriggerEntry(name, mode));
        }
    }

    private static void parseEntries(List<Entry> target, String raw) {
        if (raw == null || raw.isBlank()) return;
        for (String token : raw.split(";;")) {
            String[] parts = token.split("\\|", 3);
            if (parts.length < 1) continue;
            String name = unescape(parts[0]);
            String serialized = parts.length > 1 ? unescape(parts[1]) : "";
            String linksRaw = parts.length > 2 ? unescape(parts[2]) : "-";
            String boundTrigger = "-";
            Set<String> links = new LinkedHashSet<>();
            for (String t : linksRaw.split(",")) {
                String n = StoryDialogEditorManagerCompat.normalize(t);
                if (n.isBlank() || "-".equals(n)) continue;
                links.add(n);
                if ("-".equals(boundTrigger)) boundTrigger = n;
            }
            if (!name.isBlank()) {
                target.add(new Entry(name, serialized, boundTrigger, links));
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
        context.drawCenteredTextWithShadow(textRenderer, "Edit / Bind / Delete", cx, top + 11, 0xB8B8B8);
        context.drawCenteredTextWithShadow(textRenderer, "Trigger: " + triggerName, cx, top + 22, 0xD6D6A0);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static final class Entry {
        private final String name;
        private String serialized;
        private String boundTrigger;
        private final Set<String> linkedTriggers = new LinkedHashSet<>();

        private Entry(String name, String serialized, String boundTrigger) {
            this.name = name == null ? "" : name;
            this.serialized = serialized == null ? "" : serialized;
            this.boundTrigger = StoryDialogEditorManagerCompat.normalize(boundTrigger);
            if (!this.boundTrigger.isBlank() && !"-".equals(this.boundTrigger)) {
                this.linkedTriggers.add(this.boundTrigger);
            }
        }

        private Entry(String name, String serialized, String boundTrigger, Set<String> links) {
            this(name, serialized, boundTrigger);
            this.linkedTriggers.clear();
            this.linkedTriggers.addAll(links);
            if (this.linkedTriggers.isEmpty() && !this.boundTrigger.isBlank() && !"-".equals(this.boundTrigger)) {
                this.linkedTriggers.add(this.boundTrigger);
            }
        }
    }

    static final class TriggerEntry {
        final String name;
        final String mode;

        TriggerEntry(String name, String mode) {
            this.name = name;
            this.mode = mode;
        }
    }

    List<TriggerEntry> triggerCatalog() {
        return triggerCatalog;
    }

    Set<String> linkedFor(int index) {
        return new LinkedHashSet<>(entries.get(index).linkedTriggers);
    }

    void applyLinked(int index, Set<String> links) {
        Entry entry = entries.get(index);
        entry.linkedTriggers.clear();
        for (String link : links) {
            String normalized = StoryDialogEditorManagerCompat.normalize(link);
            if (!normalized.isBlank() && !"-".equals(normalized)) {
                entry.linkedTriggers.add(normalized);
            }
        }
        if (!entry.linkedTriggers.isEmpty()) {
            entry.boundTrigger = entry.linkedTriggers.iterator().next();
        }
    }

    static record PaletteColor(String label, int color) {
    }

    // Tiny local helper to keep this screen decoupled from server-side classes.
    private static final class StoryDialogEditorManagerCompat {
        private static String normalize(String value) {
            return value == null ? "" : value.trim().toLowerCase();
        }
    }
}
