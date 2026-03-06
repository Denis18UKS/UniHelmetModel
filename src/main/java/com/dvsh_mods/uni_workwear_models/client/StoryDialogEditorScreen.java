package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.SubmitStoryDialogEditorPayload;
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
    private static final int MAX_LINES = 8;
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
    private String dialogName;
    private final List<Row> rows = new ArrayList<>();
    private final List<TextFieldWidget> speakerFields = new ArrayList<>();
    private final List<TextFieldWidget> messageFields = new ArrayList<>();
    private final List<TextFieldWidget> delayFields = new ArrayList<>();
    private TextFieldWidget dialogNameField;

    public StoryDialogEditorScreen(String triggerName, String dialogName, String serializedLines, String animationOptionsRaw) {
        super(Text.literal("Редактор диалога"));
        this.triggerName = triggerName;
        this.dialogName = dialogName == null ? "" : dialogName;
        this.animationOptions.addAll(parseOptions(animationOptionsRaw));
        if (this.animationOptions.isEmpty()) {
            this.animationOptions.add("-");
        }
        deserialize(serializedLines);
        if (rows.isEmpty()) {
            rows.add(new Row("", "", true, 1, defaultPaletteIndex(), 0));
        }
        rows.get(0).auto = true;
    }

    @Override
    protected void init() {
        clearChildren();
        speakerFields.clear();
        messageFields.clear();
        delayFields.clear();

        int left = this.width / 2 - 280;
        int top = 18;
        dialogNameField = new TextFieldWidget(this.textRenderer, left, top, 560, 18, Text.literal("Имя диалога"));
        dialogNameField.setMaxLength(128);
        dialogNameField.setText(dialogName);
        addSelectableChild(dialogNameField);

        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int y = top + 26 + (i * 22);
            row.order = i + 1;
            final int idx = i;

            TextFieldWidget speaker = new TextFieldWidget(this.textRenderer, left + 24, y, 86, 18, Text.literal("Кто"));
            speaker.setMaxLength(48);
            speaker.setText(row.speaker);
            addSelectableChild(speaker);
            speakerFields.add(speaker);

            TextFieldWidget message = new TextFieldWidget(this.textRenderer, left + 114, y, 180, 18, Text.literal("Фраза"));
            message.setMaxLength(256);
            message.setText(row.message);
            addSelectableChild(message);
            messageFields.add(message);

            addDrawableChild(ButtonWidget.builder(Text.literal(PALETTE[row.colorIndex].label()), button -> {
                rows.get(idx).colorIndex = (rows.get(idx).colorIndex + 1) % PALETTE.length;
                button.setMessage(Text.literal(PALETTE[rows.get(idx).colorIndex].label()));
            }).dimensions(left + 298, y, 70, 18).build());

            TextFieldWidget delay = new TextFieldWidget(this.textRenderer, left + 372, y, 40, 18, Text.literal("sec"));
            delay.setMaxLength(4);
            delay.setText(Integer.toString(row.delaySeconds));
            addSelectableChild(delay);
            delayFields.add(delay);

            addDrawableChild(ButtonWidget.builder(Text.literal(animationLabel(row.animationIndex)), button -> {
                rows.get(idx).animationIndex = (rows.get(idx).animationIndex + 1) % animationOptions.size();
                button.setMessage(Text.literal(animationLabel(rows.get(idx).animationIndex)));
            }).dimensions(left + 416, y, 96, 18).build());

            addDrawableChild(ButtonWidget.builder(Text.literal(row.auto ? "AUTO" : "BUTTON"), button -> {
                if (idx == 0) {
                    return;
                }
                rows.get(idx).auto = !rows.get(idx).auto;
                button.setMessage(Text.literal(rows.get(idx).auto ? "AUTO" : "BUTTON"));
            }).dimensions(left + 516, y, 64, 18).build()).active = idx != 0;
        }

        int bottom = top + 26 + (MAX_LINES * 22) + 6;
        addDrawableChild(ButtonWidget.builder(Text.literal("+"), button -> addRow())
                .dimensions(left, bottom, 36, 18).build()).active = rows.size() < MAX_LINES;
        addDrawableChild(ButtonWidget.builder(Text.literal("-"), button -> removeRow())
                .dimensions(left + 40, bottom, 36, 18).build()).active = rows.size() > 1;
        addDrawableChild(ButtonWidget.builder(Text.literal("Сохранить"), button -> submit())
                .dimensions(left + 430, bottom, 70, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Отмена"), button -> close())
                .dimensions(left + 510, bottom, 70, 18).build());
    }

    private void addRow() {
        snapshotRows();
        if (rows.size() < MAX_LINES) {
            rows.add(new Row("", "", false, 0, defaultPaletteIndex(), 0));
            init();
        }
    }

    private void removeRow() {
        snapshotRows();
        if (rows.size() > 1) {
            rows.removeLast();
            init();
        }
    }

    private void snapshotRows() {
        dialogName = dialogNameField.getText().trim();
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            row.speaker = speakerFields.get(i).getText().trim();
            row.message = messageFields.get(i).getText().trim();
            row.delaySeconds = sanitizeDelay(delayFields.get(i).getText().trim(), row.auto);
            row.order = i + 1;
        }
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
            tokens.add(escape(row.speaker) + "|" + escape(row.message) + "|" + (row.auto ? "1" : "0") + "|" + secondsToTicks(row.delaySeconds) + "|" + PALETTE[row.colorIndex].color() + "|" + escape(selectedAnimation(row.animationIndex)));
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
            String[] parts = token.split("\\|", 6);
            if (parts.length < 4) {
                continue;
            }
            int color = parts.length >= 5 ? parseInt(parts[4], 0xFFFFFF) : 0xFFFFFF;
            String animationGroup = parts.length >= 6 ? unescape(parts[5]) : "";
            rows.add(new Row(
                    unescape(parts[0]),
                    unescape(parts[1]),
                    "1".equals(parts[2]),
                    ticksToSeconds(parseInt(parts[3], 20)),
                    closestPaletteIndex(color),
                    findAnimationIndex(animationGroup),
                    order++
            ));
        }
    }

    private String animationLabel(int index) {
        String value = selectedAnimation(index);
        if ("-".equals(value) || value.isBlank()) {
            return "Anim: -";
        }
        return "Anim: " + truncate(value, 8);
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

    private static String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max - 1) + "...";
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
        int left = this.width / 2 - 280;
        context.drawCenteredTextWithShadow(textRenderer, "Диалог для trigger: " + triggerName, cx, 6, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer, "#", left + 6, 48, 0xD6D6A0);
        context.drawTextWithShadow(textRenderer, "sec", left + 380, 48, 0xD6D6A0);
        context.drawCenteredTextWithShadow(textRenderer, "Anim запускает сохранённую animation-group сразу после фразы.", cx, 206, 0xD6D6A0);
        dialogNameField.render(context, mouseX, mouseY, delta);
        for (int i = 0; i < rows.size(); i++) {
            int y = 46 + (i * 22);
            context.drawTextWithShadow(textRenderer, Integer.toString(rows.get(i).order), left + 8, y + 6, 0xFFFFFF);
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
        private int order;

        private Row(String speaker, String message, boolean auto, int delaySeconds, int colorIndex, int animationIndex) {
            this(speaker, message, auto, delaySeconds, colorIndex, animationIndex, 1);
        }

        private Row(String speaker, String message, boolean auto, int delaySeconds, int colorIndex, int animationIndex, int order) {
            this.speaker = speaker;
            this.message = message;
            this.auto = auto;
            this.delaySeconds = delaySeconds;
            this.colorIndex = colorIndex;
            this.animationIndex = animationIndex;
            this.order = order;
        }
    }

    private record PaletteColor(String label, int color) {
    }
}
