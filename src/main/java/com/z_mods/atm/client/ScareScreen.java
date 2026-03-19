package com.z_mods.atm.client;

import com.z_mods.atm.network.ScareType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ScareScreen extends Screen {

    private final Screen parent;
    private final ScareType type;

    // ========== РќРђРЎРўР РћР™РљР Р’Р Р•РњР•РќР ==========
    // Р’СЂРµРјСЏ РїРѕРєР°Р·Р° СЃРєСЂРёРјРµСЂР° РІ С‚РёРєР°С… (20 С‚РёРєРѕРІ = 1 СЃРµРєСѓРЅРґР°)
    private static final int SCARE_DURATION_TICKS = 200;
    // ========================================

    private int ticks = 0;

    public ScareScreen(Screen parent, ScareType type) {
        super(Text.empty());
        this.parent = parent;
        this.type = type;
    }

    @Override
    protected void init() {
        ticks = 0;
    }

    private Identifier getTexture() {
        return switch (type) {
            case FACE1 -> Identifier.of("atm", "textures/gui/scare1.png");
            case FACE2 -> Identifier.of("atm", "textures/gui/scare2.png");
            case FACE3 -> Identifier.of("atm", "textures/gui/scare3.png");
            case FACE4 -> Identifier.of("atm", "textures/gui/scare4.png");
            case FACE5 -> Identifier.of("atm", "textures/gui/scare5.png");
            case FACE6 -> Identifier.of("atm", "textures/gui/scare6.png");
            case FACE7 -> Identifier.of("atm", "textures/gui/scare7.png");
            case FACE8 -> Identifier.of("atm", "textures/gui/scare8.png");
        };
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Р§С‘СЂРЅС‹Р№ С„РѕРЅ
        context.fill(0, 0, width, height, 0xFF000000);

        // Р РёСЃСѓРµРј PNG РЅР° РІРµСЃСЊ СЌРєСЂР°РЅ
        context.drawTexture(
                getTexture(),
                0,
                0,
                0,
                0,
                width,
                height,
                width,
                height
        );

        ticks++;

        // Р—Р°РєСЂС‹РІР°РµРј С‡РµСЂРµР· SCARE_DURATION_TICKS (3 СЃРµРєСѓРЅРґС‹ РІРјРµСЃС‚Рѕ 2)
        if (ticks > SCARE_DURATION_TICKS) {
            MinecraftClient.getInstance().setScreen(parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}