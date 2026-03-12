package com.jenrex.dreamworld.screen;

import com.jenrex.dreamworld.network.ModMessages;
import com.jenrex.dreamworld.network.TeleportToDreamWorldPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class DreamLoadingScreen extends Screen {

    // How long the loading screen shows before teleporting (in ticks, 20 ticks = 1 second)
    private static final int LOADING_DURATION = 60;
    private int ticksElapsed = 0;
    private boolean packetSent = false;

    // Dots animation for "Entering Dream World..."
    private int dotCount = 0;
    private int dotTimer = 0;

    public DreamLoadingScreen() {
        super(Component.literal("Entering Dream World..."));
    }

    @Override
    public void tick() {
        ticksElapsed++;
        dotTimer++;

        // Animate the dots every 10 ticks
        if (dotTimer >= 10) {
            dotTimer = 0;
            dotCount = (dotCount + 1) % 4;
        }

        // Send the teleport packet halfway through the loading screen
        if (ticksElapsed >= LOADING_DURATION / 2 && !packetSent) {
            packetSent = true;
            ModMessages.INSTANCE.sendToServer(new TeleportToDreamWorldPacket());
        }

        // Close the screen after the full duration
        if (ticksElapsed >= LOADING_DURATION) {
            this.onClose();
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Draw a completely black background
        guiGraphics.fill(0, 0, this.width, this.height, 0xFF000000);

        // Build the animated dots string
        String dots = ".".repeat(dotCount);

        // Draw the main loading text in the center
        guiGraphics.drawCenteredString(
                this.font,
                Component.literal("Entering Dream World" + dots),
                this.width / 2,
                this.height / 2 - 10,
                0xFFFFFF
        );

        // Draw a smaller subtitle text below
        guiGraphics.drawCenteredString(
                this.font,
                Component.literal("Prepare yourself..."),
                this.width / 2,
                this.height / 2 + 10,
                0xAAAAAA
        );

        // Draw a simple progress bar at the bottom
        int barWidth = 200;
        int barHeight = 4;
        int barX = (this.width - barWidth) / 2;
        int barY = this.height / 2 + 30;

        // Background of progress bar (dark gray)
        guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, 0xFF333333);

        // Filled part of progress bar (white)
        int filledWidth = (int) ((ticksElapsed / (float) LOADING_DURATION) * barWidth);
        guiGraphics.fill(barX, barY, barX + filledWidth, barY + barHeight, 0xFFFFFFFF);

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // Prevent the player from closing this screen by pressing Escape
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return true;
    }
}