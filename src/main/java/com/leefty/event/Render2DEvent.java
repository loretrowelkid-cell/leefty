package com.leefty.event;

import net.minecraft.client.gui.GuiGraphics;

public record Render2DEvent(GuiGraphics graphics, float partialTick, int width, int height) implements Event {
}
