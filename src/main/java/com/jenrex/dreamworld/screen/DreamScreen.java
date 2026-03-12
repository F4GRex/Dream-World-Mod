package com.jenrex.dreamworld.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class DreamScreen extends Screen {

    public DreamScreen() {
        super(Component.literal("Dreaming..."));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        // "Leave Bed" button
        this.addRenderableWidget(
                Button.builder(Component.literal("Leave Bed"), button -> {
                            this.onClose();
                            if (this.minecraft != null && this.minecraft.player != null) {
                                this.minecraft.player.stopSleepInBed(true, true);
                            }
                        })
                        .pos(centerX - 105, centerY + 20)
                        .size(100, 20)
                        .build()
        );

        // "Enter Dream World" button — now opens loading screen!
        this.addRenderableWidget(
                Button.builder(Component.literal("Enter Dream World"), button -> {
                            if (this.minecraft != null) {
                                this.minecraft.setScreen(new DreamLoadingScreen());
                            }
                        })
                        .pos(centerX + 5, centerY + 20)
                        .size(120, 20)
                        .build()
        );
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);

        guiGraphics.drawCenteredString(
                this.font,
                Component.literal("You are dreaming..."),
                this.width / 2,
                this.height / 2 - 20,
                0xFFFFFF
        );

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}