package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.SubmitStoryDialogEditorPayload;
import com.dvsh_mods.uni_workwear_models.story.StoryTeleportCatalog;
import com.dvsh_mods.uni_workwear_models.story.StoryUtils;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class StoryDialogEditorScreen extends Screen {
    private static final int LINES_PER_PAGE = 6;
    private static final PaletteColor[] PALETTE = new PaletteColor[]{
            new PaletteColor("White", 0xFFFFFF),
            new PaletteColor("Fred", StoryUtils.COLOR_FRED),
            new PaletteColor("Gold", StoryUtils.COLOR_ADMAN),
            new PaletteColor("Gray", StoryUtils.COLOR_RESIDENT),
            new PaletteColor("Pink", 0xFF8CC8),
            new PaletteColor("Green", 0x7CFF7C),
            new PaletteColor("Red", 0xFF6B6B),
            new PaletteColor("Purple", 0xC792FF)
    };

    private final String triggerName;
    private final List<String> animationOptions = new ArrayList<>();
    private final List<String> teleportKeys = new ArrayList<>();
    private final List<String> teleportLabels = new ArrayList<>();
    private final List<Row> rows = new ArrayList<>();
    private final List<TextFieldWidget> speakerFields = new ArrayList<>();
    private final List<TextFieldWidget> messageFields = new ArrayList<>();
    private final List<TextFieldWidget> delayFields = new ArrayList<>();

    private String dialogName;
    private TextFieldWidget dialogNameField;
    private int currentPage = 0;
    private int panelLeft = 0;
    private int panelTop = 12;
    private int panelWidth = 500;

    public StoryDialogEditorScreen(String triggerName, String dialogName, String serializedLines, String animationOptionsRaw) {
        super(Text.literal("Dialog Editor"));
        this.triggerName = triggerName == null ? "" : triggerName;
        this.dialogName = dialogName == null ? "" : dialogName;
        this.animationOptions.addAll(parseOptions(animationOptionsRaw));
        if (this.animationOptions.isEmpty()) {
            this.animationOptions.add("-");
        }
        this.teleportKeys.addAll(StoryTeleportCatalog.keys());
        this.teleportLabels.addAll(StoryTeleportCatalog.labels());
        if (this.teleportKeys.isEmpty()) {
            this.teleportKeys.add("-");
            this.teleportLabels.add("TP: OFF");
        }
        deserialize(serializedLines);
        if (rows.isEmpty()) {
            rows.add(new Row("", "", true, 1, 0, 0, 0, "-", 1));
        }
        rows.getFirst().auto = true;
        rows.getFirst().chatGate = "-";
        normalizeOrders();
    }

    @Override
    protected void init() {
        clearChildren();
        speakerFields.clear();
        messageFields.clear();
        delayFields.clear();

        panelWidth = Math.min(500, this.width - 10);
        panelLeft = this.width / 2 - panelWidth / 2;
        panelTop = 12;

        int pageCount = pageCount();
        currentPage = Math.max(0, Math.min(currentPage, pageCount - 1));

        int speakerWidth = 48;
        int messageWidth = Math.max(80, panelWidth - 340);
        int colorWidth = 42;
        int delayWidth = 28;
        int animWidth = 64;
        int tpWidth = 72;
        int modeWidth = 50;

        int xSpeaker = panelLeft + 14;
        int xMessage = xSpeaker + speakerWidth + 4;
        int xColor = xMessage + messageWidth + 4;
        int xDelay = xColor + colorWidth + 4;
        int xAnim = xDelay + delayWidth + 4;
        int xTp = xAnim + animWidth + 4;
        int xMode = xTp + tpWidth + 4;

        dialogNameField = new TextFieldWidget(this.textRenderer, panelLeft, panelTop, panelWidth, 18, Text.literal("Dialog"));
        dialogNameField.setMaxLength(128);
        dialogNameField.setText(dialogName);
        addSelectableChild(dialogNameField);

        int startIndex = currentPage * LINES_PER_PAGE;
        int endIndex = Math.min(rows.size(), startIndex + LINES_PER_PAGE);
        for (int absoluteIndex = startIndex; absoluteIndex < endIndex; absoluteIndex++) {
            Row row = rows.get(absoluteIndex);
            int localIndex = absoluteIndex - startIndex;
            int y = panelTop + 26 + (localIndex * 22);
            final int idx = absoluteIndex;

            TextFieldWidget speaker = new TextFieldWidget(this.textRenderer, xSpeaker, y, speakerWidth, 18, Text.literal("Who"));
            speaker.setMaxLength(48);
            speaker.setText(row.speaker);
            addSelectableChild(speaker);
            speakerFields.add(speaker);

            TextFieldWidget message = new TextFieldWidget(this.textRenderer, xMessage, y, messageWidth, 18, Text.literal("Text"));
            message.setMaxLength(256);
            message.setText(row.message);
            addSelectableChild(message);
            messageFields.add(message);

            addDrawableChild(ButtonWidget.builder(Text.literal(PALETTE[row.colorIndex].label()), button -> {
                rows.get(idx).colorIndex = (rows.get(idx).colorIndex + 1) % PALETTE.length;
                button.setMessage(Text.literal(PALETTE[rows.get(idx).colorIndex].label()));
            }).dimensions(xColor, y, colorWidth, 18).build());

            TextFieldWidget delay = new TextFieldWidget(this.textRenderer, xDelay, y, delayWidth, 18, Text.literal("s"));
            delay.setMaxLength(4);
            delay.setText(Integer.toString(row.delaySeconds));
            addSelectableChild(delay);
            delayFields.add(delay);

            addDrawableChild(ButtonWidget.builder(Text.literal(animationLabel(row.animationIndex)), button -> {
                rows.get(idx).animationIndex = (rows.get(idx).animationIndex + 1) % animationOptions.size();
                button.setMessage(Text.literal(animationLabel(rows.get(idx).animationIndex)));
            }).dimensions(xAnim, y, animWidth, 18).build());

            addDrawableChild(ButtonWidget.builder(Text.literal(teleportLabel(row.teleportIndex)), button -> {
                rows.get(idx).teleportIndex = (rows.get(idx).teleportIndex + 1) % teleportKeys.size();
                button.setMessage(Text.literal(teleportLabel(rows.get(idx).teleportIndex)));
            }).dimensions(xTp, y, tpWidth, 18).build());

            addDrawableChild(ButtonWidget.builder(Text.literal(modeLabel(row)), button -> {
                if (idx == 0) {
                    return;
                }
                cycleMode(rows.get(idx));
                button.setMessage(Text.literal(modeLabel(rows.get(idx))));
            }).dimensions(xMode, y, modeWidth, 18).build()).active = idx != 0;
        }

        int bottom = panelTop + 26 + (LINES_PER_PAGE * 22) + 6;
        addDrawableChild(ButtonWidget.builder(Text.literal("<"), button -> previousPage())
                .dimensions(panelLeft, bottom, 24, 18).build()).active = currentPage > 0;
        addDrawableChild(ButtonWidget.builder(Text.literal(">"), button -> nextPage())
                .dimensions(panelLeft + 28, bottom, 24, 18).build()).active = currentPage < pageCount - 1;
        addDrawableChild(ButtonWidget.builder(Text.literal("+"), button -> addRow())
                .dimensions(panelLeft + 60, bottom, 36, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("-"), button -> removeRow())
                .dimensions(panelLeft + 100, bottom, 36, 18).build()).active = rows.size() > 1;
        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), button -> submit())
                .dimensions(panelLeft + panelWidth - 146, bottom, 70, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), button -> close())
                .dimensions(panelLeft + panelWidth - 72, bottom, 70, 18).build());
    }

    private void previousPage() {
        snapshotRows();
        if (currentPage > 0) {
            currentPage--;
            init();
        }
    }

    private void nextPage() {
        snapshotRows();
        if (currentPage < pageCount() - 1) {
            currentPage++;
            init();
        }
    }

    private void addRow() {
        snapshotRows();
        rows.add(new Row("", "", false, 0, defaultPaletteIndex(), 0, 0, "-", rows.size() + 1));
        currentPage = (rows.size() - 1) / LINES_PER_PAGE;
        normalizeOrders();
        init();
    }

    private void removeRow() {
        snapshotRows();
        if (rows.size() > 1) {
            rows.removeLast();
            if (currentPage >= pageCount()) {
                currentPage = Math.max(0, pageCount() - 1);
            }
            normalizeOrders();
            init();
        }
    }

    private void snapshotRows() {
        if (dialogNameField == null) {
            return;
        }
        dialogName = dialogNameField.getText().trim();
        int startIndex = currentPage * LINES_PER_PAGE;
        int endIndex = Math.min(rows.size(), startIndex + LINES_PER_PAGE);
        for (int absoluteIndex = startIndex; absoluteIndex < endIndex; absoluteIndex++) {
            int localIndex = absoluteIndex - startIndex;
            Row row = rows.get(absoluteIndex);
            row.speaker = speakerFields.get(localIndex).getText().trim();
            row.message = messageFields.get(localIndex).getText().trim();
            row.delaySeconds = sanitizeDelay(delayFields.get(localIndex).getText().trim(), row.auto);
        }
        normalizeOrders();
    }

    private void normalizeOrders() {
        for (int i = 0; i < rows.size(); i++) {
            rows.get(i).order = i + 1;
        }
        if (!rows.isEmpty()) {
            rows.getFirst().auto = true;
            rows.getFirst().chatGate = "-";
        }
    }

    private int pageCount() {
        return Math.max(1, (rows.size() + LINES_PER_PAGE - 1) / LINES_PER_PAGE);
    }

    private void submit() {
        snapshotRows();
        if (ClientPlayNetworking.canSend(SubmitStoryDialogEditorPayload.ID)) {
            ClientPlayNetworking.send(new SubmitStoryDialogEditorPayload(triggerName, dialogName, serialize()));
        }
        close();
    }

    private String serialize() {
        List<String> tokens = new ArrayList<>();
        for (Row row : rows) {
            if (row.speaker.isBlank() && row.message.isBlank()) {
                continue;
            }
            tokens.add(escape(row.speaker) + "|" + escape(row.message) + "|" + (row.auto ? "1" : "0") + "|" + secondsToTicks(row.delaySeconds) + "|" + PALETTE[row.colorIndex].color() + "|" + escape(selectedAnimation(row.animationIndex)) + "|" + escape(selectedTeleport(row.teleportIndex)) + "|" + escape(row.chatGate));
        }
        return String.join(";;", tokens);
    }

    private void deserialize(String serialized) {
        rows.clear();
        if (serialized == null || serialized.isBlank()) {
            return;
        }
        int order = 1;
        for (String token : serialized.split(";;")) {
            String[] parts = token.split("\\|", 8);
            if (parts.length < 4) {
                continue;
            }
            int color = parts.length >= 5 ? parseInt(parts[4], 0xFFFFFF) : 0xFFFFFF;
            String animationGroup = parts.length >= 6 ? unescape(parts[5]) : "";
            String teleportKey = parts.length >= 7 ? unescape(parts[6]) : "-";
            String chatGate = parts.length >= 8 ? unescape(parts[7]) : "-";
            rows.add(new Row(
                    unescape(parts[0]),
                    unescape(parts[1]),
                    "1".equals(parts[2]),
                    ticksToSeconds(parseInt(parts[3], 20)),
                    closestPaletteIndex(color),
                    findAnimationIndex(animationGroup),
                    findTeleportIndex(teleportKey),
                    chatGate,
                    order++
            ));
        }
    }

    private String animationLabel(int index) {
        String value = selectedAnimation(index);
        if ("-".equals(value) || value.isBlank()) {
            return "A:-";
        }
        return "A:" + truncate(value, 5);
    }

    private String selectedAnimation(int index) {
        String value = animationOptions.get(index);
        return "-".equals(value) ? "" : value;
    }

    private int findAnimationIndex(String value) {
        String normalized = value == null ? "" : value.trim().toLowerCase();
        for (int i = 0; i < animationOptions.size(); i++) {
            if (animationOptions.get(i).equals(normalized) || ("-".equals(animationOptions.get(i)) && normalized.isBlank())) {
                return i;
            }
        }
        return 0;
    }

    private String selectedTeleport(int index) {
        if (index < 0 || index >= teleportKeys.size()) {
            return "-";
        }
        return teleportKeys.get(index);
    }

    private String teleportLabel(int index) {
        if (index < 0 || index >= teleportLabels.size()) {
            return "TP:-";
        }
        return "TP:" + truncate(teleportLabels.get(index), 6);
    }

    private int findTeleportIndex(String key) {
        String normalized = key == null ? "-" : key.trim().toLowerCase();
        for (int i = 0; i < teleportKeys.size(); i++) {
            if (teleportKeys.get(i).equals(normalized)) {
                return i;
            }
        }
        return 0;
    }

    private static String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max - 1) + ".";
    }

    private static List<String> parseOptions(String raw) {
        List<String> result = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        for (String token : raw.split("\\|")) {
            if (!token.isBlank()) {
                result.add(token.trim().toLowerCase());
            }
        }
        return result;
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("|", "\\p").replace(";;", "\\s");
    }

    private static String unescape(String value) {
        return value.replace("\\s", ";;").replace("\\p", "|").replace("\\\\", "\\");
    }

    private static String modeLabel(Row row) {
        if (row.auto) {
            return "AUTO";
        }
        if ("fred_yesno".equals(row.chatGate)) {
            return "CHAT";
        }
        return "BUTTON";
    }

    private static void cycleMode(Row row) {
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

    private static int sanitizeDelay(String raw, boolean auto) {
        try {
            return Math.max(0, Integer.parseInt(raw == null || raw.isBlank() ? (auto ? "1" : "0") : raw.trim()));
        } catch (NumberFormatException ex) {
            return auto ? 1 : 0;
        }
    }

    private static int secondsToTicks(int seconds) {
        return Math.max(0, seconds) * 20;
    }

    private static int ticksToSeconds(int ticks) {
        return Math.max(0, ticks) / 20;
    }

    private static int parseInt(String raw, int fallback) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private static int defaultPaletteIndex() {
        return 0;
    }

    private static int closestPaletteIndex(int color) {
        int normalized = color & 0xFFFFFF;
        for (int i = 0; i < PALETTE.length; i++) {
            if (PALETTE[i].color() == normalized) {
                return i;
            }
        }
        return 0;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);

        int cx = this.width / 2;
        context.drawCenteredTextWithShadow(textRenderer, "Dialog for trigger: " + triggerName, cx, 5, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer, "#", panelLeft + 4, panelTop + 30, 0xD6D6A0);
        context.drawTextWithShadow(textRenderer, "s", panelLeft + panelWidth - 192, panelTop + 30, 0xD6D6A0);
        context.drawCenteredTextWithShadow(textRenderer, "Page " + (currentPage + 1) + "/" + pageCount() + " | A=animation | TP=teleport", cx, Math.min(this.height - 22, panelTop + 166), 0xD6D6A0);

        dialogNameField.render(context, mouseX, mouseY, delta);

        int startIndex = currentPage * LINES_PER_PAGE;
        int endIndex = Math.min(rows.size(), startIndex + LINES_PER_PAGE);
        for (int absoluteIndex = startIndex; absoluteIndex < endIndex; absoluteIndex++) {
            int localIndex = absoluteIndex - startIndex;
            int y = panelTop + 26 + (localIndex * 22);
            context.drawTextWithShadow(textRenderer, Integer.toString(rows.get(absoluteIndex).order), panelLeft + 5, y + 6, 0xFFFFFF);
        }

        for (TextFieldWidget field : speakerFields) {
            field.render(context, mouseX, mouseY, delta);
        }
        for (TextFieldWidget field : messageFields) {
            field.render(context, mouseX, mouseY, delta);
        }
        for (TextFieldWidget field : delayFields) {
            field.render(context, mouseX, mouseY, delta);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static final class Row {
        private String speaker;
        private String message;
        private boolean auto;
        private int delaySeconds;
        private int colorIndex;
        private int animationIndex;
        private int teleportIndex;
        private String chatGate;
        private int order;

        private Row(String speaker, String message, boolean auto, int delaySeconds, int colorIndex, int animationIndex, int teleportIndex, String chatGate, int order) {
            this.speaker = speaker;
            this.message = message;
            this.auto = auto;
            this.delaySeconds = delaySeconds;
            this.colorIndex = colorIndex;
            this.animationIndex = animationIndex;
            this.teleportIndex = teleportIndex;
            this.chatGate = chatGate == null || chatGate.isBlank() ? "-" : chatGate;
            this.order = order;
        }
    }

    private record PaletteColor(String label, int color) {
    }
}
