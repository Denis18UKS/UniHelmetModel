package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.SubmitStoryAnimationTogglesPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class StoryAnimationToggleScreen extends Screen {
    private static final int ROWS_PER_PAGE = 8;

    private final StoryAnimationEditorScreen parent;
    private final List<ToggleEntry> entries = new ArrayList<>();
    private int page;

    public StoryAnimationToggleScreen(StoryAnimationEditorScreen parent, String rawEntries) {
        super(Text.literal("Animation Toggles"));
        this.parent = parent;
        parseEntries(rawEntries);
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
            ToggleEntry entry = entries.get(i);
            addDrawableChild(ButtonWidget.builder(Text.literal((i + 1) + ". " + truncate(entry.key, 20)), b -> {})
                    .dimensions(left, y, panelWidth - 80, 18).build()).active = false;
            addDrawableChild(ButtonWidget.builder(Text.literal(entry.enabled ? "YES" : "NO"), b -> {
                entry.enabled = !entry.enabled;
                b.setMessage(Text.literal(entry.enabled ? "YES" : "NO"));
            }).dimensions(left + panelWidth - 76, y, 76, 18).build());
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

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> {
            submit();
            close();
        }).dimensions(left + panelWidth - 146, top + 188, 70, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
                .dimensions(left + panelWidth - 72, top + 188, 70, 18).build());
    }

    private void submit() {
        if (!ClientPlayNetworking.canSend(SubmitStoryAnimationTogglesPayload.ID)) {
            return;
        }
        List<String> tokens = new ArrayList<>();
        for (ToggleEntry entry : entries) {
            tokens.add(escape(entry.key) + "|" + (entry.enabled ? "1" : "0"));
        }
        ClientPlayNetworking.send(new SubmitStoryAnimationTogglesPayload(String.join(";;", tokens)));
    }

    private int maxPage() {
        return Math.max(0, (entries.size() - 1) / ROWS_PER_PAGE);
    }

    private void parseEntries(String raw) {
        entries.clear();
        if (raw == null || raw.isBlank()) {
            return;
        }
        for (String token : raw.split(";;")) {
            String[] parts = token.split("\\|", 2);
            if (parts.length != 2) {
                continue;
            }
            String key = unescape(parts[0]);
            if (key.isBlank()) {
                continue;
            }
            entries.add(new ToggleEntry(key, "1".equals(parts[1])));
        }
    }

    private static String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max - 1) + ".";
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("|", "\\p").replace(";;", "\\s");
    }

    private static String unescape(String value) {
        return value.replace("\\s", ";;").replace("\\p", "|").replace("\\\\", "\\");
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
        int top = this.height / 2 - 112;
        context.drawCenteredTextWithShadow(textRenderer, "Animations from both files", cx, top, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "Toggle YES | NO", cx, top + 11, 0xD6D6A0);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static final class ToggleEntry {
        private final String key;
        private boolean enabled;

        private ToggleEntry(String key, boolean enabled) {
            this.key = key;
            this.enabled = enabled;
        }
    }
}

