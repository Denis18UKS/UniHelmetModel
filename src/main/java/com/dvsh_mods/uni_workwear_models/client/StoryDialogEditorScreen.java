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
    private static final String SET_PHASE_OP = "__set_phase__";
    private static final String ADD_PHASE_OP = "__add_phase__";
    private static final String DEL_PHASE_OP = "__del_phase__";

    private final String triggerName;
    private final String currentDialogName;
    private final String currentSerializedLines;
    private final String animationOptions;
    private final String triggerOptionsRaw;
    private final String triggerCatalogRaw;
    private final String phaseOptionsRaw;

    private final List<String> triggerOptions = new ArrayList<>();
    private final List<TriggerEntry> triggerCatalog = new ArrayList<>();
    private final List<String> phases = new ArrayList<>();
    private final List<Entry> allEntries = new ArrayList<>();

    private String activePhase;
    private int page;

    public StoryDialogEditorScreen(String triggerName,
                                   String dialogName,
                                   String serializedLines,
                                   String animationOptions,
                                   String dialogEntries,
                                   String triggerOptions,
                                   String triggerCatalog,
                                   String phaseOptions,
                                   String activePhase) {
        super(Text.literal("Dialog List"));
        this.triggerName = normalize(triggerName);
        this.currentDialogName = normalize(dialogName);
        this.currentSerializedLines = serializedLines == null ? "" : serializedLines;
        this.animationOptions = animationOptions == null ? "" : animationOptions;
        this.triggerOptionsRaw = triggerOptions == null ? "" : triggerOptions;
        this.triggerCatalogRaw = triggerCatalog == null ? "" : triggerCatalog;
        this.phaseOptionsRaw = phaseOptions == null ? "" : phaseOptions;
        this.activePhase = normalize(activePhase);

        parseTriggerOptions(this.triggerOptionsRaw);
        parseTriggerCatalog(this.triggerCatalogRaw);
        parsePhases(this.phaseOptionsRaw);
        if (this.activePhase.isBlank() || !phases.contains(this.activePhase)) {
            this.activePhase = phases.getFirst();
        }

        parseEntries(dialogEntries);
        ensureCurrentExists();
    }

    @Override
    protected void init() {
        clearChildren();

        int panelWidth = Math.min(340, this.width - 20);
        int left = this.width / 2 - panelWidth / 2;
        int top = this.height / 2 - 112;

        addDrawableChild(ButtonWidget.builder(Text.literal("Phase: " + truncate(activePhase, 14)), b -> {
            if (phases.isEmpty()) {
                return;
            }
            int idx = phases.indexOf(activePhase);
            int next = idx < 0 ? 0 : (idx + 1) % phases.size();
            activePhase = phases.get(next);
            page = 0;
            init();
        }).dimensions(left, top, 134, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("P+"), b -> openAddPhaseScreen())
                .dimensions(left + 136, top, 30, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("P-"), b -> removeActivePhase())
                .dimensions(left + 168, top, 30, 18).build()).active = phases.size() > 1;

        List<Entry> entries = currentEntries();
        int from = page * ROWS_PER_PAGE;
        int to = Math.min(entries.size(), from + ROWS_PER_PAGE);
        int y = top + 24;
        for (int i = from; i < to; i++) {
            Entry entry = entries.get(i);
            int rowIndex = i;
            int deleteWidth = 22;
            int linkWidth = 34;
            int bindWidth = 78;
            int editWidth = panelWidth - bindWidth - linkWidth - deleteWidth - 6;
            String marker = entry.name.equalsIgnoreCase(currentDialogName) ? "* " : "";

            addDrawableChild(ButtonWidget.builder(Text.literal(marker + (i + 1) + ". " + truncate(entry.name, 18)),
                    b -> openDialog(entry)).dimensions(left, y, editWidth, 18).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("To:" + truncate(entry.boundTrigger, 8)),
                    b -> {
                        entry.boundTrigger = nextTrigger(entry.boundTrigger);
                        b.setMessage(Text.literal("To:" + truncate(entry.boundTrigger, 8)));
                    }).dimensions(left + editWidth + 2, y, bindWidth, 18).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("L+"),
                    b -> linkDialog(entry)).dimensions(left + editWidth + bindWidth + 4, y, linkWidth, 18).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("X"),
                    b -> deleteDialog(entry)).dimensions(left + editWidth + bindWidth + linkWidth + 6, y, deleteWidth, 18).build());
            y += 20;
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> {
            if (page > 0) {
                page--;
                init();
            }
        }).dimensions(left, top + 208, 22, 18).build()).active = page > 0;

        addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> {
            if (page < maxPage(entries.size())) {
                page++;
                init();
            }
        }).dimensions(left + 24, top + 208, 22, 18).build()).active = page < maxPage(entries.size());

        addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> {
            String name = uniqueName(triggerName + "_dialog", activePhase);
            allEntries.add(new Entry(activePhase, name, "", triggerName));
            page = maxPage(currentEntries().size());
            init();
        }).dimensions(left + 52, top + 208, 30, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> saveBindings())
                .dimensions(left + panelWidth - 146, top + 208, 70, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), b -> close())
                .dimensions(left + panelWidth - 72, top + 208, 72, 18).build());
    }

    private List<Entry> currentEntries() {
        List<Entry> result = new ArrayList<>();
        for (Entry entry : allEntries) {
            if (activePhase.equals(entry.phase)) {
                result.add(entry);
            }
        }
        return result;
    }

    private int maxPage(int size) {
        return Math.max(0, (size - 1) / ROWS_PER_PAGE);
    }

    private void ensureCurrentExists() {
        if (currentDialogName.isBlank()) {
            return;
        }
        for (Entry entry : allEntries) {
            if (entry.phase.equals(activePhase) && entry.name.equalsIgnoreCase(currentDialogName)) {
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
        allEntries.add(new Entry(activePhase, currentDialogName, currentSerializedLines, triggerName));
    }

    private String uniqueName(String base, String phase) {
        String candidate = normalize(base);
        int i = 2;
        while (containsName(candidate, phase)) {
            candidate = normalize(base) + "_" + i++;
        }
        return candidate;
    }

    private boolean containsName(String name, String phase) {
        for (Entry entry : allEntries) {
            if (entry.phase.equals(phase) && entry.name.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    private void openDialog(Entry entry) {
        String targetTrigger = entry.boundTrigger == null || entry.boundTrigger.isBlank() || "-".equals(entry.boundTrigger)
                ? triggerName
                : entry.boundTrigger;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(new StoryDialogContentScreen(
                    targetTrigger,
                    entry.phase + "::" + entry.name,
                    entry.serialized,
                    animationOptions,
                    triggerOptionsRaw,
                    String.join("|", phases)));
        }
    }

    private void deleteDialog(Entry entry) {
        if (ClientPlayNetworking.canSend(SubmitStoryDialogEditorPayload.ID)) {
            ClientPlayNetworking.send(new SubmitStoryDialogEditorPayload(
                    entry.boundTrigger,
                    entry.phase + "::" + entry.name,
                    "",
                    true));
        }
        allEntries.remove(entry);
        page = Math.min(page, maxPage(currentEntries().size()));
        init();
    }

    private void saveBindings() {
        if (!ClientPlayNetworking.canSend(SubmitStoryDialogEditorPayload.ID)) {
            return;
        }

        ClientPlayNetworking.send(new SubmitStoryDialogEditorPayload(SET_PHASE_OP, activePhase, "", false));

        for (Entry entry : allEntries) {
            if (!activePhase.equals(entry.phase) || entry.name.isBlank() || entry.serialized.isBlank()) {
                continue;
            }
            String dialogRef = entry.phase + "::" + entry.name;
            ClientPlayNetworking.send(new SubmitStoryDialogEditorPayload("-", dialogRef, entry.serialized, false));

            Set<String> links = new LinkedHashSet<>(entry.linkedTriggers);
            if (entry.boundTrigger != null && !entry.boundTrigger.isBlank() && !"-".equals(entry.boundTrigger)) {
                links.add(entry.boundTrigger);
            }
            for (String link : links) {
                ClientPlayNetworking.send(new SubmitStoryDialogEditorPayload(link, dialogRef, entry.serialized, false));
            }
        }
        close();
    }

    private void openAddPhaseScreen() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(new StoryDialogPhaseNameScreen(this));
        }
    }

    void addPhaseNamed(String rawName) {
        String name = normalize(rawName);
        if (name.isBlank()) {
            return;
        }
        if (phases.contains(name)) {
            activePhase = name;
            page = 0;
            init();
            return;
        }
        phases.add(name);
        activePhase = name;
        if (ClientPlayNetworking.canSend(SubmitStoryDialogEditorPayload.ID)) {
            ClientPlayNetworking.send(new SubmitStoryDialogEditorPayload(ADD_PHASE_OP, name, "", false));
        }
        page = 0;
        openPhaseDialogPicker(name);
    }

    private void openPhaseDialogPicker(String phase) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(new StoryDialogPhaseDialogSelectScreen(this, phase));
        }
    }

    private void removeActivePhase() {
        if (phases.size() <= 1) {
            return;
        }
        String removed = activePhase;
        allEntries.removeIf(entry -> removed.equals(entry.phase));
        phases.remove(removed);
        activePhase = phases.getFirst();
        if (ClientPlayNetworking.canSend(SubmitStoryDialogEditorPayload.ID)) {
            ClientPlayNetworking.send(new SubmitStoryDialogEditorPayload(DEL_PHASE_OP, removed, "", false));
            ClientPlayNetworking.send(new SubmitStoryDialogEditorPayload(SET_PHASE_OP, activePhase, "", false));
        }
        page = 0;
        init();
    }

    private void linkDialog(Entry entry) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(new StoryDialogLinkScreen(this, allEntries.indexOf(entry)));
        }
    }

    private String nextTrigger(String current) {
        if (triggerOptions.isEmpty()) {
            return triggerName;
        }
        int idx = triggerOptions.indexOf(normalize(current));
        int next = idx < 0 ? 0 : (idx + 1) % triggerOptions.size();
        return triggerOptions.get(next);
    }

    private void parseTriggerOptions(String raw) {
        triggerOptions.clear();
        if (raw == null || raw.isBlank()) {
            triggerOptions.add("-");
            if (!triggerName.isBlank()) {
                triggerOptions.add(triggerName);
            }
            return;
        }
        for (String token : raw.split("\\|")) {
            String normalized = normalize(token);
            if (!normalized.isBlank() && !triggerOptions.contains(normalized)) {
                triggerOptions.add(normalized);
            }
        }
        if (!triggerOptions.contains("-")) {
            triggerOptions.addFirst("-");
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
            if (parts.length < 1) {
                continue;
            }
            String name = normalize(unescape(parts[0]));
            String mode = parts.length > 1 ? parts[1].trim().toUpperCase() : "AREA";
            if (name.isBlank()) {
                continue;
            }
            triggerCatalog.add(new TriggerEntry(name, mode));
        }
    }

    private void parsePhases(String raw) {
        phases.clear();
        if (raw != null && !raw.isBlank()) {
            for (String token : raw.split("\\|")) {
                String phase = normalize(token);
                if (!phase.isBlank() && !phases.contains(phase)) {
                    phases.add(phase);
                }
            }
        }
        if (phases.isEmpty()) {
            phases.add("default");
        }
    }

    private void parseEntries(String raw) {
        allEntries.clear();
        if (raw == null || raw.isBlank()) {
            return;
        }
        for (String token : raw.split(";;")) {
            String[] parts = token.split("\\|", 4);
            if (parts.length < 1) {
                continue;
            }
            String name = normalize(unescape(parts[0]));
            String serialized = parts.length > 1 ? unescape(parts[1]) : "";
            String linksRaw = parts.length > 2 ? unescape(parts[2]) : "-";
            String phase = parts.length > 3 ? normalize(unescape(parts[3])) : activePhase;
            if (phase.isBlank()) {
                phase = "default";
            }

            String boundTrigger = "-";
            Set<String> links = new LinkedHashSet<>();
            for (String item : linksRaw.split(",")) {
                String normalized = normalize(item);
                if (normalized.isBlank() || "-".equals(normalized)) {
                    continue;
                }
                links.add(normalized);
                if ("-".equals(boundTrigger)) {
                    boundTrigger = normalized;
                }
            }
            if (!name.isBlank()) {
                allEntries.add(new Entry(phase, name, serialized, boundTrigger, links));
            }
        }
    }

    private static String unescape(String value) {
        return value.replace("\\s", ";;").replace("\\p", "|").replace("\\\\", "\\");
    }

    private static String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max - 1) + ".";
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 130;
        context.drawCenteredTextWithShadow(textRenderer, "Phases + Dialogs", cx, top, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "Current phase: " + activePhase, cx, top + 11, 0xD6D6A0);
        context.drawCenteredTextWithShadow(textRenderer, "Trigger: " + triggerName, cx, top + 22, 0xB8B8B8);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static final class Entry {
        private final String phase;
        private final String name;
        private String serialized;
        private String boundTrigger;
        private final Set<String> linkedTriggers = new LinkedHashSet<>();

        private Entry(String phase, String name, String serialized, String boundTrigger) {
            this.phase = normalize(phase);
            this.name = normalize(name);
            this.serialized = serialized == null ? "" : serialized;
            this.boundTrigger = normalize(boundTrigger);
            if (!this.boundTrigger.isBlank() && !"-".equals(this.boundTrigger)) {
                this.linkedTriggers.add(this.boundTrigger);
            }
        }

        private Entry(String phase, String name, String serialized, String boundTrigger, Set<String> links) {
            this(phase, name, serialized, boundTrigger);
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
        return new LinkedHashSet<>(allEntries.get(index).linkedTriggers);
    }

    void applyLinked(int index, Set<String> links) {
        Entry entry = allEntries.get(index);
        entry.linkedTriggers.clear();
        for (String link : links) {
            String normalized = normalize(link);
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

    List<String> allDialogTemplates() {
        Set<String> names = new LinkedHashSet<>();
        for (Entry entry : allEntries) {
            if (!entry.name.isBlank()) {
                names.add(entry.name);
            }
        }
        return new ArrayList<>(names);
    }

    Set<String> phaseDialogNames(String phase) {
        Set<String> names = new LinkedHashSet<>();
        for (Entry entry : allEntries) {
            if (entry.phase.equals(phase) && !entry.name.isBlank()) {
                names.add(entry.name);
            }
        }
        return names;
    }

    void applyPhaseDialogSelection(String phase, Set<String> selectedNames) {
        String normalizedPhase = normalize(phase);
        Set<String> normalizedNames = new LinkedHashSet<>();
        for (String raw : selectedNames) {
            String name = normalize(raw);
            if (!name.isBlank()) {
                normalizedNames.add(name);
            }
        }
        allEntries.removeIf(entry -> entry.phase.equals(normalizedPhase) && !normalizedNames.contains(entry.name));
        for (String name : normalizedNames) {
            if (containsName(name, normalizedPhase)) {
                continue;
            }
            Entry template = null;
            for (Entry entry : allEntries) {
                if (entry.name.equals(name)) {
                    template = entry;
                    break;
                }
            }
            String serialized = template == null ? "" : template.serialized;
            String bound = template == null ? triggerName : template.boundTrigger;
            allEntries.add(new Entry(normalizedPhase, name, serialized, bound));
        }
        activePhase = normalizedPhase;
        page = 0;
        init();
    }
}
