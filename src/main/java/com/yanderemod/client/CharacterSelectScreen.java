package com.yanderemod.client;

import com.yanderemod.ModNetwork;
import com.yanderemod.SelectCharacterPacket;
import com.yanderemod.YandereCharacter;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Menu con un boton por personaje (3 columnas). */
public class CharacterSelectScreen extends Screen {

    private static final int COLUMNS = 3;
    private static final int BUTTON_W = 110;
    private static final int BUTTON_H = 20;
    private static final int GAP = 6;

    public CharacterSelectScreen() {
        super(Component.translatable("yandere.screen.title"));
    }

    @Override
    protected void init() {
        YandereCharacter[] all = YandereCharacter.values();
        int rows = (all.length + COLUMNS - 1) / COLUMNS;
        int totalW = COLUMNS * BUTTON_W + (COLUMNS - 1) * GAP;
        int startX = (this.width - totalW) / 2;
        int startY = this.height / 2 - (rows * (BUTTON_H + GAP)) / 2 + 12;

        for (int i = 0; i < all.length; i++) {
            final int index = i;
            int col = i % COLUMNS;
            int row = i / COLUMNS;
            int x = startX + col * (BUTTON_W + GAP);
            int y = startY + row * (BUTTON_H + GAP);

            this.addRenderableWidget(Button.builder(Component.literal(all[i].displayName), button -> {
                ModNetwork.CHANNEL.sendToServer(new SelectCharacterPacket(index));
                this.onClose();
            }).bounds(x, y, BUTTON_W, BUTTON_H).build());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFF5577);
        graphics.drawCenteredString(this.font,
                Component.translatable("yandere.screen.subtitle"), this.width / 2, 34, 0xAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
