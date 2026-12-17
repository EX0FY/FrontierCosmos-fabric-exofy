package com.exofy.frontiercosmos.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class TelescopeScreen extends Screen {
    private final int tier;
    private double zoom = 1.0;
    private float yaw;
    private float pitch;

    public TelescopeScreen(int tier) {
        super(Text.translatable("screen.frontiercosmos.telescope.title"));
        this.tier = tier;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xFF030712);
        for (int i = 0; i < 180; i++) {
            int x = Math.floorMod(i * 7919 + 137, Math.max(1, width));
            int y = Math.floorMod(i * 1543 + 71, Math.max(1, height));
            int size = i % 19 == 0 ? 2 : 1;
            int shade = 150 + (i * 13 % 106);
            int color = (shade << 24) | 0x00FFFFFF;
            context.fill(x, y, x + size, y + size, color);
        }
        context.fill(0, height - 2, width, height, 0xFF9A713B);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.translatable("screen.frontiercosmos.telescope.title"), width / 2, 18, 0xFFE7D2A5);
        context.drawTextWithShadow(textRenderer,
                Text.translatable("screen.frontiercosmos.telescope.tier", tier), 12, 12, 0xFFC9B58D);
        context.drawTextWithShadow(textRenderer,
                Text.translatable("screen.frontiercosmos.telescope.zoom", String.format("%.1f", zoom)),
                12, 26, 0xFFC9B58D);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.translatable("screen.frontiercosmos.telescope.controls"),
                width / 2, height - 22, 0xFFB7A98C);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        zoom = Math.max(1.0, Math.min(12.0, zoom + verticalAmount * 0.5));
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        yaw += (float) deltaX * 0.25f;
        pitch = Math.max(-89.0f, Math.min(89.0f, pitch + (float) deltaY * 0.25f));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_LEFT_SHIFT || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT
                || keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
