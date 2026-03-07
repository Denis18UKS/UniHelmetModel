package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.SubmitStoryTriggerEditorPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class StoryTriggerEditorScreen extends Screen {
    private static final int ROWS_PER_PAGE = 7;

    private final String modeName;
    private final String positionSummary;
    private final List<Entry> pointEntries = new ArrayList<>();
    private final List<Entry> areaEntries = new ArrayList<>();
    private final List<Entry> routeEntries = new ArrayList<>();
    private String currentModeKey;
    private int page;

    private ButtonWidget modeButton;
    private ButtonWidget prevPageButton;
    private ButtonWidget nextPageButton;
    private ButtonWidget plusButton;
    private ButtonWidget minusButton;

    public StoryTriggerEditorScreen(String originalName, String name, String modeKey, String modeName, String positionSummary,
                                    boolean visible, boolean enabled, boolean oneShot,
                                    String pointGroup, String areaGroup, String routeGroup) {
        super(Text.literal("Trigger List"));
        this.currentModeKey = normalizeModeKey(modeKey);
        this.modeName = modeName == null ? "" : modeName;
        this.positionSummary = positionSummary == null ? "" : positionSummary;
        parseGroup(pointEntries, pointGroup);
        parseGroup(areaEntries, areaGroup);
        parseGroup(routeEntries, routeGroup);

        if (entriesFor(this.currentModeKey).isEmpty()) {
            entriesFor(this.currentModeKey).add(new Entry(
                    safe(originalName),
                    safe(name).isBlank() ? "new_" + this.currentModeKey.toLowerCase() : safe(name),
                    visible,
                    enabled,
                    oneShot,
                    this.positionSummary,
                    safe(originalName),
                    ""
            ));
        }
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = Math.min(250, this.width - 20);
        int left = this.width / 2 - panelWidth / 2;
        int top = this.height / 2 - 88;

        modeButton = addDrawableChild(ButtonWidget.builder(
                Text.literal("Tab: " + currentModeKey), b -> switchMode()
        ).dimensions(left, top, 92, 18).build());

        plusButton = addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> addEntry())
                .dimensions(left + panelWidth - 38, top, 18, 18).build());
        minusButton = addDrawableChild(ButtonWidget.builder(Text.literal("-"), b -> removeLastEntry())
                .dimensions(left + panelWidth - 18, top, 18, 18).build());

        int listTop = top + 24;
        List<Entry> entries = entriesFor(currentModeKey);
        int from = page * ROWS_PER_PAGE;
        int to = Math.min(entries.size(), from + ROWS_PER_PAGE);
        int y = listTop;
        for (int i = from; i < to; i++) {
            Entry entry = entries.get(i);
            String label = (i + 1) + ". " + truncate(entry.name.isBlank() ? "(unnamed)" : entry.name, 22);
            addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> openEdit(entry))
                    .dimensions(left, y, panelWidth, 18).build());
            y += 20;
        }

        prevPageButton = addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> {
            if (page > 0) {
                page--;
                init();
            }
        }).dimensions(left, top + 170, 20, 18).build());

        nextPageButton = addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> {
            int maxPage = maxPage(entries.size());
            if (page < maxPage) {
                page++;
                init();
            }
        }).dimensions(left + 22, top + 170, 20, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), b -> close())
                .dimensions(left + panelWidth - 72, top + 170, 72, 18).build());

        refreshButtons();
    }

    private void refreshButtons() {
        List<Entry> entries = entriesFor(currentModeKey);
        int maxPage = maxPage(entries.size());
        if (page > maxPage) page = maxPage;
        if (modeButton != null) {
            modeButton.setMessage(Text.literal("Tab: " + currentModeKey));
        }
        if (prevPageButton != null) {
            prevPageButton.active = page > 0;
        }
        if (nextPageButton != null) {
            nextPageButton.active = page < maxPage;
        }
        if (minusButton != null) {
            minusButton.active = !entries.isEmpty();
        }
        if (plusButton != null) {
            plusButton.active = true;
        }
    }

    private void switchMode() {
        if ("POINT".equals(currentModeKey)) currentModeKey = "AREA";
        else if ("AREA".equals(currentModeKey)) currentModeKey = "ROUTE";
        else currentModeKey = "POINT";
        if (entriesFor(currentModeKey).isEmpty()) {
            entriesFor(currentModeKey).add(new Entry("", "new_" + currentModeKey.toLowerCase(), true, true, false, positionSummary, defaultAnchorForMode(currentModeKey), ""));
            entriesFor(currentModeKey).getFirst().commands = "";
        }
        page = 0;
        init();
    }

    private void addEntry() {
        List<Entry> entries = entriesFor(currentModeKey);
        String name = uniqueName(entries, "new_" + currentModeKey.toLowerCase());
        String anchor = defaultAnchorForMode(currentModeKey);
        entries.add(new Entry("", name, true, true, false, positionSummary, anchor, ""));
        entries.getLast().commands = "";
        page = maxPage(entries.size());
        init();
    }

    private void removeLastEntry() {
        List<Entry> entries = entriesFor(currentModeKey);
        if (entries.isEmpty()) return;
        Entry last = entries.get(entries.size() - 1);
        if (last.originalName.isBlank()) {
            entries.remove(entries.size() - 1);
            page = Math.min(page, maxPage(entries.size()));
            init();
            return;
        }
        if (!ClientPlayNetworking.canSend(SubmitStoryTriggerEditorPayload.ID)) {
            return;
        }
        ClientPlayNetworking.send(new SubmitStoryTriggerEditorPayload(
                last.originalName,
                last.name,
                last.visible,
                last.enabled,
                last.oneShot,
                last.commands,
                last.anchorName,
                true
        ));
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.sendMessage(Text.literal("§a[TriggerTool] Удаление отправлено: §f" + last.name), true);
        }
        close();
    }

    private void openEdit(Entry entry) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(new StoryTriggerEditScreen(this, currentModeKey, modeName, positionSummary, entry));
        }
    }

    void reopenFromChild() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(this);
        }
    }

    private List<Entry> entriesFor(String modeKey) {
        return switch (normalizeModeKey(modeKey)) {
            case "POINT" -> pointEntries;
            case "AREA" -> areaEntries;
            case "ROUTE" -> routeEntries;
            default -> areaEntries;
        };
    }

    private String defaultAnchorForMode(String modeKey) {
        List<Entry> sameMode = entriesFor(modeKey);
        if (!sameMode.isEmpty()) {
            Entry first = sameMode.get(0);
            return !first.originalName.isBlank() ? first.originalName : first.anchorName;
        }
        for (Entry entry : pointEntries) {
            if (!entry.originalName.isBlank()) return entry.originalName;
        }
        for (Entry entry : areaEntries) {
            if (!entry.originalName.isBlank()) return entry.originalName;
        }
        for (Entry entry : routeEntries) {
            if (!entry.originalName.isBlank()) return entry.originalName;
        }
        return "";
    }

    private static int maxPage(int size) {
        return Math.max(0, (size - 1) / ROWS_PER_PAGE);
    }

    private static String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max - 1) + ".";
    }

    private static String uniqueName(List<Entry> entries, String base) {
        String candidate = safe(base);
        int index = 2;
        while (containsName(entries, candidate)) {
            candidate = safe(base) + "_" + index++;
        }
        return candidate;
    }

    private static boolean containsName(List<Entry> entries, String name) {
        for (Entry entry : entries) {
            if (entry.name.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    private static void parseGroup(List<Entry> target, String raw) {
        if (raw == null || raw.isBlank()) {
            return;
        }
        for (String token : raw.split(";;")) {
            String[] parts = token.split("\\|", 7);
            if (parts.length < 6) continue;
            target.add(new Entry(
                    unescape(parts[0]),
                    unescape(parts[1]),
                    "1".equals(parts[2]),
                    "1".equals(parts[3]),
                    "1".equals(parts[4]),
                    unescape(parts[5]),
                    unescape(parts[0]),
                    parts.length >= 7 ? unescape(parts[6]) : ""
            ));
        }
    }

    private static String normalizeModeKey(String value) {
        if (value == null || value.isBlank()) return "AREA";
        String mode = value.trim().toUpperCase();
        if ("POINT".equals(mode) || "AREA".equals(mode) || "ROUTE".equals(mode)) return mode;
        return "AREA";
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private static String unescape(String value) {
        return value.replace("\\s", ";;").replace("\\p", "|").replace("\\\\", "\\");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 102;
        context.drawCenteredTextWithShadow(this.textRenderer, "Trigger List | " + modeName + " | " + currentModeKey, cx, top, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "Position: " + positionSummary, cx, top + 11, 0xB8B8B8);
        context.drawCenteredTextWithShadow(this.textRenderer, "Click trigger name to open editor", cx, top + 22, 0xD6D6A0);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    static final class Entry {
        final String originalName;
        final String positionSummary;
        final String anchorName;
        String name;
        boolean visible;
        boolean enabled;
        boolean oneShot;
        String commands;

        Entry(String originalName, String name, boolean visible, boolean enabled, boolean oneShot, String positionSummary, String anchorName, String commands) {
            this.originalName = safe(originalName);
            this.name = safe(name);
            this.visible = visible;
            this.enabled = enabled;
            this.oneShot = oneShot;
            this.positionSummary = safe(positionSummary);
            this.anchorName = safe(anchorName);
            this.commands = safe(commands);
        }
    }
}
