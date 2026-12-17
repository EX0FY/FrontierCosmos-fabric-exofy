package com.exofy.frontiercosmos.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

public final class TelescopeScreen extends Screen {
    private static final int STAR_COUNT = 420;
    private static final double[][] SKY_OBJECTS = {
            {101.3, 18.0, 1.00, 0xFFFFE6B0}, // Sirius
            {37.9, 89.2, 0.75, 0xFFE5F0FF},  // Polaris
            {88.8, 7.4, 0.90, 0xFFFFA080},   // Betelgeuse
            {154.0, 35.0, 0.65, 0xFFFF8060}, // Mars
            {212.0, 48.0, 0.85, 0xFFFFDFA0}, // Jupiter
            {286.0, 22.0, 0.80, 0xFFE6D6A0}  // Saturn
    };
    private static final String[] OBJECT_NAMES = {
            "Sirius", "Polaris", "Betelgeuse", "Mars", "Jupiter", "Saturn"
    };

    private final int tier;
    private final double[] starAzimuth = new double[STAR_COUNT];
    private final double[] starElevation = new double[STAR_COUNT];
    private final float[] starBrightness = new float[STAR_COUNT];
    private double zoom = 1.0;
    private double yaw = 180.0;
    private double pitch = 25.0;
    private int hoveredObject = -1;
    private boolean dragging;
    private double lastMouseX;
    private double lastMouseY;

    public TelescopeScreen(int tier) {
        super(Text.translatable("screen.frontiercosmos.telescope.title"));
        this.tier = Math.max(1, Math.min(3, tier));
        Random random = new Random(0x46524F4E54494552L);
        for (int i = 0; i < STAR_COUNT; i++) {
            starAzimuth[i] = random.nextDouble() * 360.0;
            starElevation[i] = Math.toDegrees(Math.asin(random.nextDouble() * 2.0 - 1.0));
            starBrightness[i] = 0.35f + random.nextFloat() * 0.65f;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xFF020611);
        double horizontalFov = 100.0 / zoom;
        double verticalFov = horizontalFov * (double) height / Math.max(1, width);
        int centerX = width / 2;
        int centerY = height / 2;
        int[] sx = new int[STAR_COUNT];
        int[] sy = new int[STAR_COUNT];
        boolean[] visible = new boolean[STAR_COUNT];

        for (int i = 0; i < STAR_COUNT; i++) {
            double[] point = project(starAzimuth[i], starElevation[i], horizontalFov, verticalFov);
            if (point == null) continue;
            sx[i] = (int) (centerX + point[0] * centerX);
            sy[i] = (int) (centerY - point[1] * centerY);
            visible[i] = true;
            int brightness = (int) (115 + starBrightness[i] * 140);
            int color = 0xFF000000 | brightness << 16 | brightness << 8 | Math.min(255, brightness + 8);
            int size = starBrightness[i] > 0.88f ? 3 : 2;
            context.fill(sx[i], sy[i], sx[i] + size, sy[i] + size, color);
        }

        // Orion's belt and shoulders are drawn only when the relevant stars are in view.
        drawConstellationLine(context, 4, 5, sx, sy, visible);
        drawConstellationLine(context, 5, 6, sx, sy, visible);
        drawConstellationLine(context, 6, 7, sx, sy, visible);

        hoveredObject = -1;
        double nearest = 14.0;
        for (int i = 0; i < SKY_OBJECTS.length; i++) {
            if (i >= 3 && tier < 2) continue;
            if (i >= 5 && tier < 3) continue;
            double[] obj = SKY_OBJECTS[i];
            double[] point = project(obj[0], obj[1], horizontalFov, verticalFov);
            if (point == null) continue;
            int x = (int) (centerX + point[0] * centerX);
            int y = (int) (centerY - point[1] * centerY);
            int radius = i < 3 ? 4 : 6;
            context.fill(x - radius - 3, y - 1, x + radius + 4, y + 2, 0x668A7957);
            context.fill(x - radius, y - radius, x + radius + 1, y + radius + 1, (int) obj[3]);
            context.fill(x - 1, y - radius - 3, x + 2, y + radius + 4, 0x88E7D2A5);
            double distance = Math.hypot(mouseX - x, mouseY - y);
            if (distance < nearest) {
                nearest = distance;
                hoveredObject = i;
            }
        }

        context.fill(8, 8, 182, 48, 0xAA100F0C);
        context.drawTextWithShadow(textRenderer, Text.translatable("screen.frontiercosmos.telescope.tier", tier),
                16, 15, 0xFFE7D2A5);
        context.drawTextWithShadow(textRenderer,
                Text.translatable("screen.frontiercosmos.telescope.zoom", String.format("%.1f", zoom)),
                16, 30, 0xFFC9B58D);

        if (hoveredObject >= 0) {
            context.fill(centerX - 70, height - 58, centerX + 70, height - 34, 0xCC100F0C);
            context.drawCenteredTextWithShadow(textRenderer, Text.literal(OBJECT_NAMES[hoveredObject]),
                    centerX, height - 50, 0xFFFFD98A);
        }

        context.drawCenteredTextWithShadow(textRenderer,
                Text.translatable("screen.frontiercosmos.telescope.controls"),
                centerX, height - 18, 0xFFB7A98C);
        super.render(context, mouseX, mouseY, delta);
    }

    private double[] project(double azimuth, double elevation, double horizontalFov, double verticalFov) {
        double relativeYaw = normalizeAngle(azimuth - yaw);
        double relativePitch = elevation - pitch;
        if (Math.abs(relativeYaw) > horizontalFov * 0.5
                || Math.abs(relativePitch) > verticalFov * 0.5) return null;
        return new double[] { relativeYaw / (horizontalFov * 0.5),
                relativePitch / (verticalFov * 0.5) };
    }

    private double normalizeAngle(double angle) {
        while (angle > 180.0) angle -= 360.0;
        while (angle < -180.0) angle += 360.0;
        return angle;
    }

    private void drawConstellationLine(DrawContext context, int a, int b,
                                       int[] x, int[] y, boolean[] visible) {
        if (a >= STAR_COUNT || b >= STAR_COUNT || !visible[a] || !visible[b]) return;
        int dx = Math.abs(x[b] - x[a]);
        int dy = Math.abs(y[b] - y[a]);
        int steps = Math.max(dx, dy);
        if (steps == 0) return;
        for (int i = 0; i <= steps; i++) {
            int px = x[a] + (x[b] - x[a]) * i / steps;
            int py = y[a] + (y[b] - y[a]) * i / steps;
            context.fill(px, py, px + 1, py + 1, 0x667F9AB8);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        zoom = Math.max(1.0, Math.min(tier == 1 ? 4.0 : tier == 2 ? 8.0 : 16.0,
                zoom + verticalAmount * 0.5));
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            dragging = true;
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            dragging = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && dragging) {
            yaw = (yaw - deltaX * 0.22) % 360.0;
            pitch = Math.max(-89.0, Math.min(89.0, pitch + deltaY * 0.22));
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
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
