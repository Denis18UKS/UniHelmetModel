package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.SubmitStoryDialogPreviewPayload;
import com.dvsh_mods.uni_workwear_models.network.SubmitStoryDialogEditorPayload;
import com.dvsh_mods.uni_workwear_models.story.StoryDialogLine;
import com.dvsh_mods.uni_workwear_models.story.StoryTeleportCatalog;
import com.dvsh_mods.uni_workwear_models.story.StoryTrigger;
import com.dvsh_mods.uni_workwear_models.story.StoryUtils;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class StoryDialogContentScreen extends Screen {
    static final StoryDialogEditorScreen.PaletteColor[] PALETTE = new StoryDialogEditorScreen.PaletteColor[]{
            new StoryDialogEditorScreen.PaletteColor("White", 0xFFFFFF),
            new StoryDialogEditorScreen.PaletteColor("Black", 0x000000),
            new StoryDialogEditorScreen.PaletteColor("LightGray", 0xD3D3D3),
            new StoryDialogEditorScreen.PaletteColor("Gray", 0x9E9E9E),
            new StoryDialogEditorScreen.PaletteColor("DarkGray", 0x5A5A5A),
            new StoryDialogEditorScreen.PaletteColor("Silver", 0xC0C0C0),
            new StoryDialogEditorScreen.PaletteColor("Charcoal", 0x2E2E2E),
            new StoryDialogEditorScreen.PaletteColor("Fred", StoryUtils.COLOR_FRED),
            new StoryDialogEditorScreen.PaletteColor("Gold", StoryUtils.COLOR_ADMAN),
            new StoryDialogEditorScreen.PaletteColor("Resident", StoryUtils.COLOR_RESIDENT),
            new StoryDialogEditorScreen.PaletteColor("Red", 0xFF4B4B),
            new StoryDialogEditorScreen.PaletteColor("DarkRed", 0xB71C1C),
            new StoryDialogEditorScreen.PaletteColor("Maroon", 0x7B1E1E),
            new StoryDialogEditorScreen.PaletteColor("Orange", 0xFF9800),
            new StoryDialogEditorScreen.PaletteColor("DeepOrange", 0xFF5722),
            new StoryDialogEditorScreen.PaletteColor("Amber", 0xFFC107),
            new StoryDialogEditorScreen.PaletteColor("Yellow", 0xFFEB3B),
            new StoryDialogEditorScreen.PaletteColor("Lemon", 0xFFF176),
            new StoryDialogEditorScreen.PaletteColor("Lime", 0xCDDC39),
            new StoryDialogEditorScreen.PaletteColor("Green", 0x7CFF7C),
            new StoryDialogEditorScreen.PaletteColor("DarkGreen", 0x1B5E20),
            new StoryDialogEditorScreen.PaletteColor("Emerald", 0x2ECC71),
            new StoryDialogEditorScreen.PaletteColor("Olive", 0x808000),
            new StoryDialogEditorScreen.PaletteColor("Teal", 0x009688),
            new StoryDialogEditorScreen.PaletteColor("Cyan", 0x00BCD4),
            new StoryDialogEditorScreen.PaletteColor("Ice", 0xD8F0FF),
            new StoryDialogEditorScreen.PaletteColor("LightBlue", 0x7EC8FF),
            new StoryDialogEditorScreen.PaletteColor("Sky", 0x87CEEB),
            new StoryDialogEditorScreen.PaletteColor("Blue", 0x2196F3),
            new StoryDialogEditorScreen.PaletteColor("DeepBlue", 0x1565C0),
            new StoryDialogEditorScreen.PaletteColor("Steel", 0x4682B4),
            new StoryDialogEditorScreen.PaletteColor("Navy", 0x0D2B45),
            new StoryDialogEditorScreen.PaletteColor("Indigo", 0x3F51B5),
            new StoryDialogEditorScreen.PaletteColor("Purple", 0x9C27B0),
            new StoryDialogEditorScreen.PaletteColor("Violet", 0x8F7BFF),
            new StoryDialogEditorScreen.PaletteColor("Lavender", 0xE6E6FA),
            new StoryDialogEditorScreen.PaletteColor("Magenta", 0xFF00FF),
            new StoryDialogEditorScreen.PaletteColor("Pink", 0xFF8CC8),
            new StoryDialogEditorScreen.PaletteColor("HotPink", 0xFF5FA2),
            new StoryDialogEditorScreen.PaletteColor("Rose", 0xFFB6C1),
            new StoryDialogEditorScreen.PaletteColor("Peach", 0xFFBFA0),
            new StoryDialogEditorScreen.PaletteColor("Coral", 0xFF7F50),
            new StoryDialogEditorScreen.PaletteColor("Beige", 0xF5F5DC),
            new StoryDialogEditorScreen.PaletteColor("Sand", 0xC2B280),
            new StoryDialogEditorScreen.PaletteColor("Tan", 0xD2B48C),
            new StoryDialogEditorScreen.PaletteColor("Brown", 0x8D6E63),
            new StoryDialogEditorScreen.PaletteColor("Chocolate", 0x6F4E37),
            new StoryDialogEditorScreen.PaletteColor("Copper", 0xB87333),
            new StoryDialogEditorScreen.PaletteColor("Mint", 0x98FF98),
            new StoryDialogEditorScreen.PaletteColor("Slate", 0x708090)
    };
    private static final int LINES_PER_PAGE = 8;

    private final String triggerName;
    private final String dialogName;
    private final String dialogTitle;
    private final List<String> animationNames = new ArrayList<>();
    private final List<String> previewEntities = new ArrayList<>();
    private final List<String> triggerOptions = new ArrayList<>();
    private final List<String> phaseOptions = new ArrayList<>();
    private final List<String> teleportKeys = new ArrayList<>();
    private final List<String> teleportLabels = new ArrayList<>();
    private final List<Row> rows = new ArrayList<>();
    private int page;
    private int previewEntityIndex;
    private String previewTiming = StoryDialogLine.PHASE_DURING;

    public StoryDialogContentScreen(String triggerName, String dialogName, String serializedLines, String animationOptionsRaw, String triggerOptionsRaw, String phaseOptionsRaw) {
        super(Text.literal("Dialog Content"));
        this.triggerName = triggerName == null ? "" : triggerName;
        this.dialogName = dialogName == null ? "" : dialogName;
        this.dialogTitle = this.dialogName.contains("::") ? this.dialogName.split("::", 2)[1] : this.dialogName;
        parseAnimationOptions(animationOptionsRaw);
        if (this.animationNames.isEmpty()) this.animationNames.add("-");
        this.triggerOptions.addAll(parseOptions(triggerOptionsRaw));
        if (this.triggerOptions.isEmpty()) this.triggerOptions.add("-");
        this.phaseOptions.addAll(parseOptions(phaseOptionsRaw));
        if (this.phaseOptions.isEmpty()) this.phaseOptions.add("default");
        this.teleportKeys.addAll(StoryTeleportCatalog.keys());
        this.teleportLabels.addAll(StoryTeleportCatalog.labels());
        if (this.teleportKeys.isEmpty()) {
            this.teleportKeys.add("-");
            this.teleportLabels.add("TP: OFF");
        }
        deserialize(serializedLines);
        if (rows.isEmpty()) {
            rows.add(new Row("", "", true, 1, 0, 0xFFFFFF, 0, 0, 0, 0, "-", 0, "", "during", "after", StoryDialogLine.PHASE_NONE, 0, StoryDialogLine.PHASE_AFTER, 1));
        }
        normalizeOrders();
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = Math.min(280, this.width - 20);
        int left = this.width / 2 - panelWidth / 2;
        int top = this.height / 2 - 96;

        int from = page * LINES_PER_PAGE;
        int to = Math.min(rows.size(), from + LINES_PER_PAGE);
        int y = top;
        for (int i = from; i < to; i++) {
            final int idx = i;
            Row row = rows.get(i);
            String label = row.order + ". " + truncate(row.speaker.isBlank() ? "(no speaker)" : row.speaker, 9)
                    + " | " + truncate(row.message.isBlank() ? "(empty)" : row.message, 14);
            addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> openRowEditor(idx))
                    .dimensions(left, y, panelWidth, 18).build());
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
            rows.add(new Row("", "", false, 0, 0, 0xFFFFFF, 0, 0, 0, 0, "-", 0, "", "during", "after", StoryDialogLine.PHASE_NONE, 0, StoryDialogLine.PHASE_AFTER, rows.size() + 1));
            normalizeOrders();
            page = maxPage();
            init();
        }).dimensions(left + 52, top + 188, 30, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("-"), b -> {
            if (rows.size() > 1) {
                rows.removeLast();
                normalizeOrders();
                page = Math.min(page, maxPage());
                init();
            }
        }).dimensions(left + 84, top + 188, 30, 18).build()).active = rows.size() > 1;

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> submit())
                .dimensions(left + panelWidth - 146, top + 188, 70, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
                .dimensions(left + panelWidth - 72, top + 188, 70, 18).build());
    }

    private int maxPage() {
        return Math.max(0, (rows.size() - 1) / LINES_PER_PAGE);
    }

    private void openRowEditor(int index) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(new StoryDialogLineEditScreen(this, index));
        }
    }

    Row rowAt(int index) {
        return rows.get(index);
    }

    String animationTimingLabel(Row row, String timing) {
        String value = animationValue(row, timing);
        String shortTiming = switch (timing) {
            case StoryDialogLine.PHASE_BEFORE -> "До";
            case StoryDialogLine.PHASE_AFTER -> "После";
            default -> "Во время";
        };
        if (value.isBlank() || "-".equals(value)) {
            return shortTiming + ": NONE";
        }
        return shortTiming + ": " + truncate(value, 12);
    }

    void cycleAnimationValue(Row row, String timing) {
        int count = animationNames.size();
        if (count <= 0) return;
        int next = (animationIndex(row, timing) + 1) % count;
        setAnimationIndex(row, timing, next);
        previewAnimation(row, timing);
    }

    int previewEntityCount() {
        return previewEntities.size();
    }

    String previewEntityLabel() {
        if (previewEntityIndex < 0 || previewEntityIndex >= previewEntities.size()) {
            return "Entity:-";
        }
        return "Entity:" + truncate(previewEntities.get(previewEntityIndex), 14);
    }

    void cyclePreviewEntity(Row row) {
        if (previewEntities.isEmpty()) {
            return;
        }
        previewEntityIndex = (previewEntityIndex + 1) % previewEntities.size();
        previewAnimation(row, previewTiming);
    }

    void previewAnimation(Row row, String timing) {
        previewTiming = timing;
        if (previewEntities.isEmpty()) {
            return;
        }
        String entity = previewEntities.get(previewEntityIndex);
        String animation = animationValue(row, timing);
        if (ClientPlayNetworking.canSend(SubmitStoryDialogPreviewPayload.ID)) {
            ClientPlayNetworking.send(new SubmitStoryDialogPreviewPayload(entity, animation));
        }
    }

    String selectedTeleport(int index) {
        if (index < 0 || index >= teleportKeys.size()) return "-";
        return teleportKeys.get(index);
    }

    String teleportLabel(int index) {
        if (index < 0 || index >= teleportLabels.size()) return "TP:-";
        return "TP:" + truncate(teleportLabels.get(index), 8);
    }

    int teleportCount() {
        return teleportKeys.size();
    }

    String triggerLinkLabel(int index) {
        if (index < 0 || index >= triggerOptions.size()) return "TrLink:-";
        return "TrLink:" + truncate(triggerOptions.get(index), 6);
    }

    int triggerLinkCount() {
        return triggerOptions.size();
    }

    String selectedTriggerLink(int index) {
        if (index < 0 || index >= triggerOptions.size()) return "-";
        return triggerOptions.get(index);
    }

    void normalizeOrders() {
        for (int i = 0; i < rows.size(); i++) rows.get(i).order = i + 1;
        if (!rows.isEmpty()) {
            rows.getFirst().auto = true;
            rows.getFirst().chatGate = "-";
            rows.getFirst().phaseAction = StoryDialogLine.PHASE_NONE;
        }
    }

    private void submit() {
        if (ClientPlayNetworking.canSend(SubmitStoryDialogEditorPayload.ID)) {
            ClientPlayNetworking.send(new SubmitStoryDialogEditorPayload(triggerName, dialogName, serialize(), false));
        }
        close();
    }

    private String serialize() {
        List<String> tokens = new ArrayList<>();
        for (Row row : rows) {
            if (isRowEmpty(row)) continue;
            tokens.add(escape(row.speaker) + "|" + escape(row.message) + "|" + (row.auto ? "1" : "0") + "|" +
                    secondsToTicks(row.delaySeconds) + "|" + (row.colorValue & 0xFFFFFF) + "|" +
                    escape(encodeAnimationSpec(row)) + "|" + escape(selectedTeleport(row.teleportIndex)) + "|" +
                    escape(row.chatGate) + "|" + escape(selectedTriggerLink(row.triggerLinkIndex)) + "|" +
                    escape(row.commands) + "|" + escape(row.commandTiming) + "|" + escape(row.delayTiming) + "|" +
                    escape(row.phaseAction) + "|" + escape(selectedPhase(row.phaseIndex)) + "|" + escape(row.phaseTiming));
        }
        return String.join(";;", tokens);
    }

    private void deserialize(String serialized) {
        rows.clear();
        if (serialized == null || serialized.isBlank()) return;
        int order = 1;
        for (String token : serialized.split(";;")) {
            String[] parts = token.split("\\|", 15);
            if (parts.length < 4) continue;
            int color = parts.length >= 5 ? parseInt(parts[4], 0xFFFFFF) : 0xFFFFFF;
            String animationGroup = parts.length >= 6 ? unescape(parts[5]) : "";
            String teleportKey = parts.length >= 7 ? unescape(parts[6]) : "-";
            String chatGate = parts.length >= 8 ? unescape(parts[7]) : "-";
            String triggerLink = parts.length >= 9 ? unescape(parts[8]) : "-";
            String commands = parts.length >= 10 ? unescape(parts[9]) : "";
            String commandTiming = parts.length >= 11 ? normalizeCommandTiming(unescape(parts[10])) : "during";
            String delayTiming = parts.length >= 12 ? normalizeDelayTiming(unescape(parts[11])) : "after";
            String phaseAction = parts.length >= 13 ? normalizePhaseAction(unescape(parts[12])) : StoryDialogLine.PHASE_NONE;
            String phaseName = parts.length >= 14 ? unescape(parts[13]) : "";
            String phaseTiming = parts.length >= 15 ? normalizePhaseTiming(unescape(parts[14])) : StoryDialogLine.PHASE_AFTER;
            String beforeAnim = parsePhaseAnimation(animationGroup, StoryDialogLine.PHASE_BEFORE);
            String duringAnim = parsePhaseAnimation(animationGroup, StoryDialogLine.PHASE_DURING);
            String afterAnim = parsePhaseAnimation(animationGroup, StoryDialogLine.PHASE_AFTER);
            rows.add(new Row(
                    unescape(parts[0]),
                    unescape(parts[1]),
                    "1".equals(parts[2]),
                    ticksToSeconds(parseInt(parts[3], 20)),
                    closestPaletteIndex(color),
                    color,
                    findAnimationIndex(beforeAnim),
                    findAnimationIndex(duringAnim),
                    findAnimationIndex(afterAnim),
                    findTeleportIndex(teleportKey),
                    chatGate,
                    findTriggerLinkIndex(triggerLink),
                    commands,
                    commandTiming,
                    delayTiming,
                    phaseAction,
                    findPhaseIndex(phaseName),
                    phaseTiming,
                    order++
            ));
        }
    }

    private int findAnimationIndex(String value) {
        String normalized = StoryTrigger.normalize(value);
        for (int i = 0; i < animationNames.size(); i++) {
            if (animationNames.get(i).equals(normalized) || ("-".equals(animationNames.get(i)) && normalized.isBlank())) return i;
        }
        return 0;
    }

    private int findTeleportIndex(String key) {
        String normalized = key == null ? "-" : key.trim().toLowerCase();
        for (int i = 0; i < teleportKeys.size(); i++) {
            if (teleportKeys.get(i).equals(normalized)) return i;
        }
        return 0;
    }

    private int findTriggerLinkIndex(String key) {
        String normalized = key == null ? "-" : key.trim().toLowerCase();
        for (int i = 0; i < triggerOptions.size(); i++) {
            if (triggerOptions.get(i).equals(normalized)) return i;
        }
        return 0;
    }

    private int findPhaseIndex(String phase) {
        String normalized = phase == null ? "" : phase.trim().toLowerCase();
        for (int i = 0; i < phaseOptions.size(); i++) {
            if (phaseOptions.get(i).equals(normalized)) return i;
        }
        return 0;
    }

    static String modeLabel(Row row) {
        if (row.auto) return "AUTO";
        if ("fred_yesno".equals(row.chatGate)) return "CHAT";
        return "BUTTON";
    }

    static void cycleMode(Row row) {
        if (row.auto) {
            row.auto = false;
            row.chatGate = "-";
            return;
        }
        if ("-".equals(row.chatGate)) {
            row.chatGate = "fred_yesno";
            return;
        }
        row.auto = true;
        row.chatGate = "-";
    }

    static int sanitizeDelay(String raw, boolean auto) {
        try {
            return Math.max(0, Integer.parseInt(raw == null || raw.isBlank() ? (auto ? "1" : "0") : raw.trim()));
        } catch (NumberFormatException ex) {
            return auto ? 1 : 0;
        }
    }

    static String commandTimingLabel(String value) {
        return switch (normalizeCommandTiming(value)) {
            case "before" -> "CMD:BEFORE";
            case "after" -> "CMD:AFTER";
            default -> "CMD:DURING";
        };
    }

    static String cycleCommandTiming(String value) {
        return switch (normalizeCommandTiming(value)) {
            case "before" -> "during";
            case "during" -> "after";
            default -> "before";
        };
    }

    static String normalizeCommandTiming(String value) {
        if (value == null || value.isBlank()) return "during";
        String normalized = value.trim().toLowerCase();
        if ("before".equals(normalized) || "after".equals(normalized)) return normalized;
        return "during";
    }

    static String normalizeDelayTiming(String value) {
        if (value == null || value.isBlank()) return "after";
        return "before".equals(value.trim().toLowerCase()) ? "before" : "after";
    }

    static String cycleDelayTiming(String value) {
        return "before".equals(normalizeDelayTiming(value)) ? "after" : "before";
    }

    static String delayTimingLabel(String value) {
        return "before".equals(normalizeDelayTiming(value)) ? "D:BEFORE" : "D:AFTER";
    }

    String selectedPhase(int index) {
        if (index < 0 || index >= phaseOptions.size()) return "default";
        return phaseOptions.get(index);
    }

    String phaseLabel(int index) {
        return "PH:" + truncate(selectedPhase(index), 8);
    }

    int phaseCount() {
        return phaseOptions.size();
    }

    int animationIndex(Row row, String timing) {
        return switch (timing) {
            case StoryDialogLine.PHASE_BEFORE -> row.animBeforeIndex;
            case StoryDialogLine.PHASE_AFTER -> row.animAfterIndex;
            default -> row.animDuringIndex;
        };
    }

    void setAnimationIndex(Row row, String timing, int index) {
        switch (timing) {
            case StoryDialogLine.PHASE_BEFORE -> row.animBeforeIndex = index;
            case StoryDialogLine.PHASE_AFTER -> row.animAfterIndex = index;
            default -> row.animDuringIndex = index;
        }
    }

    String animationValue(Row row, String timing) {
        int idx = animationIndex(row, timing);
        if (idx < 0 || idx >= animationNames.size()) return "";
        String value = animationNames.get(idx);
        return "-".equals(value) ? "" : value;
    }

    void setAnimationByName(Row row, String timing, String value) {
        setAnimationIndex(row, timing, findAnimationIndex(value));
    }

    List<String> animationOptions() {
        return new ArrayList<>(animationNames);
    }

    static String normalizePhaseAction(String value) {
        return StoryDialogLine.normalizePhaseAction(value);
    }

    static String cyclePhaseAction(String value) {
        String normalized = normalizePhaseAction(value);
        if (StoryDialogLine.PHASE_NONE.equals(normalized)) return StoryDialogLine.PHASE_ON;
        if (StoryDialogLine.PHASE_ON.equals(normalized)) return StoryDialogLine.PHASE_OFF;
        return StoryDialogLine.PHASE_NONE;
    }

    static String phaseActionLabel(String value) {
        String normalized = normalizePhaseAction(value);
        if (StoryDialogLine.PHASE_ON.equals(normalized)) return "PHASE:ON";
        if (StoryDialogLine.PHASE_OFF.equals(normalized)) return "PHASE:OFF";
        return "PHASE:NONE";
    }

    static String normalizePhaseTiming(String value) {
        return StoryDialogLine.normalizePhaseTiming(value);
    }

    static String cyclePhaseTiming(String value) {
        String normalized = normalizePhaseTiming(value);
        if (StoryDialogLine.PHASE_BEFORE.equals(normalized)) return StoryDialogLine.PHASE_DURING;
        if (StoryDialogLine.PHASE_DURING.equals(normalized)) return StoryDialogLine.PHASE_AFTER;
        return StoryDialogLine.PHASE_BEFORE;
    }

    static String phaseTimingLabel(String value) {
        String normalized = normalizePhaseTiming(value);
        if (StoryDialogLine.PHASE_BEFORE.equals(normalized)) return "PH:BEFORE";
        if (StoryDialogLine.PHASE_DURING.equals(normalized)) return "PH:DURING";
        return "PH:AFTER";
    }

    private static int parseInt(String raw, int fallback) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private static int secondsToTicks(int seconds) {
        return Math.max(0, seconds) * 20;
    }

    private static int ticksToSeconds(int ticks) {
        return Math.max(0, ticks) / 20;
    }

    static int closestPaletteIndex(int color) {
        int normalized = color & 0xFFFFFF;
        for (int i = 0; i < PALETTE.length; i++) {
            if (PALETTE[i].color() == normalized) return i;
        }
        return 0;
    }

    private static List<String> parseOptions(String raw) {
        List<String> result = new ArrayList<>();
        if (raw == null || raw.isBlank()) return result;
        for (String token : raw.split("\\|")) {
            if (!token.isBlank()) result.add(token.trim().toLowerCase());
        }
        return result;
    }

    private void parseAnimationOptions(String raw) {
        animationNames.clear();
        animationNames.add("-");
        previewEntities.clear();
        previewEntities.add("-");
        if (raw == null || raw.isBlank()) {
            return;
        }
        if (raw.contains("anim=") || raw.contains("set=")) {
            for (String token : raw.split(";;")) {
                if (token.startsWith("anim=")) {
                    for (String value : parseOptions(token.substring("anim=".length()))) {
                        if (!animationNames.contains(value)) animationNames.add(value);
                    }
                } else if (token.startsWith("entity=")) {
                    for (String value : parseOptions(token.substring("entity=".length()))) {
                        if (!previewEntities.contains(value)) previewEntities.add(value);
                    }
                }
            }
            return;
        }
        for (String value : parseOptions(raw)) {
            if (!animationNames.contains(value)) animationNames.add(value);
        }
    }

    private String encodeAnimationSpec(Row row) {
        return "before=" + encodePhaseEntry(animationValue(row, StoryDialogLine.PHASE_BEFORE))
                + ";during=" + encodePhaseEntry(animationValue(row, StoryDialogLine.PHASE_DURING))
                + ";after=" + encodePhaseEntry(animationValue(row, StoryDialogLine.PHASE_AFTER));
    }

    private String encodePhaseEntry(String value) {
        if (value == null || value.isBlank()) {
            return "-";
        }
        return StoryTrigger.normalize(value);
    }

    private boolean isRowEmpty(Row row) {
        if (!row.speaker.isBlank() || !row.message.isBlank()) {
            return false;
        }
        if (row.commands != null && !row.commands.isBlank()) {
            return false;
        }
        if (!animationValue(row, StoryDialogLine.PHASE_BEFORE).isBlank()
                || !animationValue(row, StoryDialogLine.PHASE_DURING).isBlank()
                || !animationValue(row, StoryDialogLine.PHASE_AFTER).isBlank()) {
            return false;
        }
        if (!"-".equals(selectedTeleport(row.teleportIndex))) {
            return false;
        }
        if (!"-".equals(selectedTriggerLink(row.triggerLinkIndex))) {
            return false;
        }
        if (!StoryDialogLine.PHASE_NONE.equals(row.phaseAction) && !selectedPhase(row.phaseIndex).isBlank()) {
            return false;
        }
        return true;
    }

    private String parsePhaseAnimation(String rawSpec, String timing) {
        String raw = rawSpec == null ? "" : rawSpec.trim().toLowerCase();
        if (raw.isBlank() || "-".equals(raw)) {
            return "";
        }

        if (!(raw.contains("before=") || raw.contains("during=") || raw.contains("after="))) {
            return StoryDialogLine.PHASE_DURING.equals(timing)
                    ? parseSingleEntry(raw)
                    : "";
        }

        String key = timing + "=";
        for (String part : raw.split(";")) {
            String trimmed = part.trim();
            if (trimmed.startsWith(key)) {
                return parseSingleEntry(trimmed.substring(key.length()));
            }
        }
        return "";
    }

    private String parseSingleEntry(String rawEntry) {
        String entry = rawEntry == null ? "" : rawEntry.trim().toLowerCase();
        if (entry.isBlank() || "-".equals(entry) || "none".equals(entry)) {
            return "";
        }
        if (entry.startsWith("anim:")) {
            return StoryTrigger.normalize(entry.substring("anim:".length()));
        }
        if (entry.startsWith("set:")) {
            return StoryTrigger.normalize(entry.substring("set:".length()));
        }
        if (entry.startsWith("common:")) {
            return StoryTrigger.normalize(entry.substring("common:".length()));
        }
        if (entry.startsWith("linked:")) {
            return StoryTrigger.normalize(entry.substring("linked:".length()));
        }
        return StoryTrigger.normalize(entry);
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("|", "\\p").replace(";;", "\\s");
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
        context.drawCenteredTextWithShadow(textRenderer, "Dialog: " + dialogTitle, cx, top, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "Click phrase to edit", cx, top + 11, 0xD6D6A0);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    static final class Row {
        String speaker;
        String message;
        boolean auto;
        int delaySeconds;
        int colorIndex;
        int colorValue;
        int animBeforeIndex;
        int animDuringIndex;
        int animAfterIndex;
        int teleportIndex;
        String chatGate;
        int triggerLinkIndex;
        String commands;
        String commandTiming;
        String delayTiming;
        String phaseAction;
        int phaseIndex;
        String phaseTiming;
        int order;

        Row(String speaker, String message, boolean auto, int delaySeconds, int colorIndex, int colorValue, int animBeforeIndex, int animDuringIndex, int animAfterIndex, int teleportIndex, String chatGate, int triggerLinkIndex, String commands, String commandTiming, String delayTiming, String phaseAction, int phaseIndex, String phaseTiming, int order) {
            this.speaker = speaker;
            this.message = message;
            this.auto = auto;
            this.delaySeconds = delaySeconds;
            this.colorIndex = colorIndex;
            this.colorValue = colorValue & 0xFFFFFF;
            this.animBeforeIndex = Math.max(0, animBeforeIndex);
            this.animDuringIndex = Math.max(0, animDuringIndex);
            this.animAfterIndex = Math.max(0, animAfterIndex);
            this.teleportIndex = teleportIndex;
            this.chatGate = chatGate == null || chatGate.isBlank() ? "-" : chatGate;
            this.triggerLinkIndex = triggerLinkIndex;
            this.commands = commands == null ? "" : commands;
            this.commandTiming = normalizeCommandTiming(commandTiming);
            this.delayTiming = normalizeDelayTiming(delayTiming);
            this.phaseAction = normalizePhaseAction(phaseAction);
            this.phaseIndex = phaseIndex;
            this.phaseTiming = normalizePhaseTiming(phaseTiming);
            this.order = order;
        }
    }
}
