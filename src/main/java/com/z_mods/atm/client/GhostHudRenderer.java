package com.z_mods.atm.client;

import com.z_mods.atm.armor.keybind.KeyBindings;
import com.z_mods.atm.ghost.GhostSoundLibrary;
import com.z_mods.atm.ghost.GhostType;
import com.z_mods.atm.util.RoleStorage;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class GhostHudRenderer {
    private static final long[] COOLDOWN_TOTAL_MS = {7000L, 14000L, 6000L, 18000L, 22000L};

    private GhostHudRenderer() {
    }

    public static void register() {
        HudRenderCallback.EVENT.register(GhostHudRenderer::render);
    }

    private static void render(DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }

        String role = RoleStorage.getPlayerRole(client.player.getUuid());
        if (role == null || !"ghost".equalsIgnoreCase(role.trim())) {
            return;
        }

        GhostType type = GhostTypeClientState.getCurrentType();
        if (type == null) {
            return;
        }

        int x = 12;
        int y = 12;
        int width = 220;
        int height = 162;
        context.fill(x - 6, y - 6, x + width, y + height, 0x88000000);

        context.drawTextWithShadow(client.textRenderer,
                Text.translatable("screen.atm.ghost.type", Text.translatable(type.translationKey())),
                x, y, 0xFFFFFF);
        y += 14;
        context.drawText(client.textRenderer,
                Text.translatable("screen.atm.ghost.name", GhostTypeClientState.getFormerName()), x, y, 0xFFB9D6, false);
        y += 12;
        context.drawText(client.textRenderer, Text.translatable(type.descriptionKey()), x, y, 0xC8C8C8, false);
        y += 12;
        context.drawText(client.textRenderer,
                Text.translatable("screen.atm.ghost.sound_selected",
                        Text.translatable(GhostSoundLibrary.translationKey(GhostTypeClientState.getSelectedSoundId()))),
                x, y, 0x9AD6FF, false);
        y += 12;
        context.drawText(client.textRenderer, Text.translatable("screen.atm.ghost.story"), x, y, 0xD8D8D8, false);
        y += 10;
        context.drawText(client.textRenderer, Text.literal(GhostTypeClientState.getDeathStory()), x, y, 0xAFAFAF, false);
        y += 18;

        drawAbility(context, client, x, y, 0, KeyBindings.ghostAbilityOneKey.getBoundKeyLocalizedText(), type);
        y += 16;
        drawAbility(context, client, x, y, 1, KeyBindings.ghostAbilityTwoKey.getBoundKeyLocalizedText(), type);
        y += 16;
        drawAbility(context, client, x, y, 2, KeyBindings.ghostAbilityThreeKey.getBoundKeyLocalizedText(), type);
        y += 16;
        drawAbility(context, client, x, y, 3, KeyBindings.ghostAbilityFourKey.getBoundKeyLocalizedText(), type);
        y += 16;
        drawAbility(context, client, x, y, 4, KeyBindings.ghostAbilityFiveKey.getBoundKeyLocalizedText(), type);
        y += 16;
        if (GhostPossessionClientState.isActive()) {
            context.drawText(client.textRenderer,
                    Text.translatable("screen.atm.ghost.possession",
                            GhostPossessionClientState.getCounterpartName(),
                            GhostPossessionClientState.getRemainingTicks() / 20),
                    x, y, 0xFF9090, false);
            y += 12;
        }
        context.drawText(client.textRenderer,
                Text.translatable("screen.atm.ghost.overlay_hint", KeyBindings.openGhostMenuKey.getBoundKeyLocalizedText()),
                x, y, 0x9A9A9A, false);
    }

    private static void drawAbility(DrawContext context,
                                    MinecraftClient client,
                                    int x,
                                    int y,
                                    int slot,
                                    Text key,
                                    GhostType type) {
        context.drawTextWithShadow(client.textRenderer,
                Text.literal("[").append(key).append("] ").append(Text.translatable(type.abilityNameKey(slot))),
                x, y, 0xFFE69A);
        int readyBars = GhostTypeClientState.getCooldownBarSteps(slot, 14, COOLDOWN_TOTAL_MS[slot]);
        String bar = repeat('|', readyBars) + repeat('.', 14 - readyBars);
        context.drawText(client.textRenderer, Text.literal(bar), x + 8, y + 9,
                GhostTypeClientState.getRemainingCooldownMs(slot) > 0 ? 0xFF8A8A : 0x98FF98, false);
    }

    private static String repeat(char ch, int count) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < count; i++) {
            builder.append(ch);
        }
        return builder.toString();
    }
}
