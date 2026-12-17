package com.exofy.frontiercosmos.client;

import com.exofy.frontiercosmos.ModNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public final class TelescopeScreen extends Screen {
    private static final int STAR_COUNT = 460;
    private static final String[] STAR_IDS = {
            "sirius", "polaris", "betelgeuse", "vega", "rigel",
            "arcturus", "capella", "aldebaran", "procyon", "altair",
            "deneb", "spica", "antares", "pollux", "regulus"
    };
    private static final String[] STAR_NAMES = {
            "Sirius", "Polaris", "Betelgeuse", "Vega", "Rigel",
            "Arcturus", "Capella", "Aldebaran", "Procyon", "Altair",
            "Deneb", "Spica", "Antares", "Pollux", "Regulus"
    };
    // Stable sky coordinates: azimuth and elevation, in degrees.
    private static final double[][] STAR_POSITIONS = {
            {101.3,18.0},{37.9,89.2},{88.8,7.4},{279.2,38.8},{92.0,-8.2},
            {213.9,19.2},{45.9,46.0},{69.0,16.5},{114.8,5.2},{297.7,8.9},
            {310.4,45.3},{201.3,-11.2},{247.4,-26.4},{116.3,28.0},{152.1,12.0}
    };
    private static final String[] PLANET_IDS = {"mars","jupiter","saturn","venus","mercury","moon"};
    private static final String[] PLANET_NAMES = {"Mars","Jupiter","Saturn","Venus","Mercury","The Moon"};
    private static final double[][] PLANET_POSITIONS = {
            {154.0,35.0},{212.0,48.0},{286.0,22.0},{42.0,-18.0},{330.0,8.0},{18.0,35.0}
    };
    private static final int[][] CONSTELLATIONS = {
            {0,2,4,8}, {6,12,5,10}, {1,9,13,7}, {1,11,6},
            {3,10,14,5}, {3,9,2}, {12,7,5,0}, {14,8,6,2},
            {13,4,11}, {7,0,9,12}
    };
    private static final String[] CONSTELLATION_IDS = {
            "orion","ursa_major","cassiopeia","ursa_minor","cygnus",
            "lyra","scorpius","leo","gemini","taurus"
    };
    private static final String[] CONSTELLATION_NAMES = {
            "Orion","Ursa Major","Cassiopeia","Ursa Minor","Cygnus",
            "Lyra","Scorpius","Leo","Gemini","Taurus"
    };

    private final int tier;
    private final BlockPos telescopePos;
    private final double[] backgroundAzimuth = new double[STAR_COUNT];
    private final double[] backgroundElevation = new double[STAR_COUNT];
    private final float[] backgroundBrightness = new float[STAR_COUNT];
    private final Set<String> connectedEdges = new HashSet<>();
    private final Set<String> completedConstellations = new HashSet<>();
    private double zoom = 1.0;
    private double yaw = 180.0;
    private double pitch = 25.0;
    private int hoveredObject = -1;
    private int selectedStar = -1;
    private int activeConstellation = -1;
    private boolean dragging;
    private double lastMouseX;
    private double lastMouseY;
    private long scanStartedAt = -1L;
    private boolean scanSent;
    private int hoveredX;
    private int hoveredY;

    public TelescopeScreen(int tier, BlockPos telescopePos) {
        super(Text.translatable("screen.frontiercosmos.telescope.title"));
        this.tier = Math.max(1, Math.min(3, tier));
        this.telescopePos = telescopePos;
        Random random = new Random(0x46524F4E54494552L);
        for (int i = 0; i < STAR_COUNT; i++) {
            backgroundAzimuth[i] = random.nextDouble() * 360.0;
            backgroundElevation[i] = Math.toDegrees(Math.asin(random.nextDouble() * 2.0 - 1.0));
            backgroundBrightness[i] = 0.22f + random.nextFloat() * 0.55f;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Transparent overlay: render the real Minecraft world and sky underneath.
        int centerX = width / 2;
        int centerY = height / 2;
        double horizontalFov = 100.0 / zoom;
        double verticalFov = horizontalFov * (double) height / Math.max(1, width);
        int[] sx = new int[STAR_IDS.length];
        int[] sy = new int[STAR_IDS.length];
        boolean[] visible = new boolean[STAR_IDS.length];

        for (int i = 0; i < STAR_IDS.length; i++) {
            double[] point = project(STAR_POSITIONS[i][0], STAR_POSITIONS[i][1], horizontalFov, verticalFov);
            if (point == null) continue;
            sx[i] = centerX + (int)(point[0] * centerX);
            sy[i] = centerY - (int)(point[1] * centerY);
            visible[i] = true;
        }

        // Draw only the lines the player has actually traced.
        for (int c = 0; c < CONSTELLATIONS.length; c++) {
            int[] nodes = CONSTELLATIONS[c];
            for (int j = 0; j < nodes.length - 1; j++) {
                int a = nodes[j], b = nodes[j + 1];
                if (visible[a] && visible[b] && connectedEdges.contains(edgeKey(a, b))) {
                    drawLine(context, sx[a], sy[a], sx[b], sy[b], 0xFF8DC9E8);
                }
            }
        }

        hoveredObject = -1;
        double nearest = 13.0;
        for (int i = 0; i < STAR_IDS.length; i++) {
            if (!visible[i]) continue;
            int x = sx[i], y = sy[i];
            int radius = i == selectedStar ? 5 : 2 + (i % 3 == 0 ? 1 : 0);
            context.fill(x - radius - 3, y - 1, x + radius + 4, y + 2, 0x557CA9C8);
            context.fill(x - radius, y - radius, x + radius + 1, y + radius + 1,
                    i == selectedStar ? 0xFFFFE6A3 : 0xFFE7E9E8);
            if (i == selectedStar) {
                context.fill(x - 1, y - 9, x + 2, y + 10, 0xCCFFE6A3);
                context.fill(x - 9, y - 1, x + 10, y + 2, 0xCCFFE6A3);
            }
            double distance = Math.hypot(mouseX - x, mouseY - y);
            if (distance < nearest) {
                nearest = distance;
                hoveredObject = i;
            }
        }

        // Planets and the Moon require better optics.
        for (int i = 0; i < PLANET_IDS.length; i++) {
            if (tier < 2) continue;
            double[] point = project(PLANET_POSITIONS[i][0], PLANET_POSITIONS[i][1], horizontalFov, verticalFov);
            if (point == null) continue;
            int x = centerX + (int)(point[0] * centerX);
            int y = centerY - (int)(point[1] * centerY);
            int radius = i == 1 || i == 2 ? 5 : 4;
            context.fill(x - radius - 3, y - 1, x + radius + 4, y + 2, 0x668A7957);
            context.fill(x - radius, y - radius, x + radius + 1, y + radius + 1,
                    i == 0 ? 0xFFE17D55 : i == 1 ? 0xFFE8C77F : i == 2 ? 0xFFD8C99D : 0xFFD5DCE0);
            double distance = Math.hypot(mouseX - x, mouseY - y);
            if (distance < nearest) {
                nearest = distance;
                hoveredObject = STAR_IDS.length + i;
            }
        }

        drawInterface(context, mouseX, mouseY, centerX, centerY);
        updateScan();
        if (scanStartedAt >= 0L && hoveredObject >= 0) drawScanRing(context, hoveredX, hoveredY, scanProgress());
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawBackgroundStars(DrawContext context) {
        for (int i = 0; i < STAR_COUNT; i++) {
            double[] point = project(backgroundAzimuth[i], backgroundElevation[i], 100.0 / zoom,
                    (100.0 / zoom) * (double)height / Math.max(1, width));
            if (point == null) continue;
            int x = width / 2 + (int)(point[0] * width / 2.0);
            int y = height / 2 - (int)(point[1] * height / 2.0);
            int light = (int)(95 + backgroundBrightness[i] * 110);
            int color = 0xFF000000 | light << 16 | light << 8 | Math.min(255, light + 14);
            context.fill(x, y, x + (backgroundBrightness[i] > 0.66f ? 2 : 1),
                    y + (backgroundBrightness[i] > 0.66f ? 2 : 1), color);
        }
    }

    private void drawInterface(DrawContext context, int mouseX, int mouseY, int centerX, int centerY) {
        // Restrained field-instrument HUD; the sky remains the main interface.
        context.fill(8, 8, 190, 48, 0xA908111D);
        context.fill(8, 8, 10, 48, 0xFFB88A4D);
        context.drawTextWithShadow(textRenderer, Text.translatable("screen.frontiercosmos.sky.heading"),
                18, 14, 0xFFE8D6B0);
        context.drawTextWithShadow(textRenderer,
                Text.translatable("screen.frontiercosmos.sky.instrument", tier, String.format("%.1f", zoom)),
                18, 30, 0xFF9CB7C9);

        int panelX = Math.max(8, width - 154);
        context.fill(panelX, 8, width - 8, 116, 0xA908111D);
        context.fill(panelX, 8, panelX + 2, 116, 0xFF527D99);
        context.drawTextWithShadow(textRenderer, Text.translatable("screen.frontiercosmos.sky.field_notes"),
                panelX + 10, 15, 0xFFE8D6B0);
        if (activeConstellation >= 0) {
            context.drawTextWithShadow(textRenderer, Text.literal(CONSTELLATION_NAMES[activeConstellation]),
                    panelX + 10, 32, 0xFF9DD2E8);
            int count = connectedCount(activeConstellation);
            int total = CONSTELLATIONS[activeConstellation].length - 1;
            context.drawTextWithShadow(textRenderer,
                    Text.translatable("screen.frontiercosmos.sky.lines", count, total),
                    panelX + 10, 46, 0xFFD1DCE3);
        } else {
            context.drawTextWithShadow(textRenderer, Text.translatable("screen.frontiercosmos.sky.find_stars"),
                    panelX + 10, 34, 0xFFB7C7D2);
            context.drawTextWithShadow(textRenderer, Text.translatable("screen.frontiercosmos.sky.connect"),
                    panelX + 10, 49, 0xFFB7C7D2);
        }
        int completed = completedConstellations.size();
        context.drawTextWithShadow(textRenderer,
                Text.translatable("screen.frontiercosmos.sky.completed", completed, CONSTELLATIONS.length),
                panelX + 10, 75, 0xFFE6C98F);
        context.drawTextWithShadow(textRenderer, Text.translatable("screen.frontiercosmos.sky.night_survey"),
                panelX + 10, 92, 0xFF8499A9);

        // Central eyepiece reticle.
        context.fill(centerX - 10, centerY, centerX - 3, centerY + 1, 0x99D7E5E8);
        context.fill(centerX + 4, centerY, centerX + 11, centerY + 1, 0x99D7E5E8);
        context.fill(centerX, centerY - 10, centerX + 1, centerY - 3, 0x99D7E5E8);
        context.fill(centerX, centerY + 4, centerX + 1, centerY + 11, 0x99D7E5E8);

        if (hoveredObject >= 0) {
            String name = hoveredObject < STAR_IDS.length
                    ? STAR_NAMES[hoveredObject] : PLANET_NAMES[hoveredObject - STAR_IDS.length];
            int boxWidth = Math.max(104, textRenderer.getWidth(name) + 22);
            int x = Math.max(4, Math.min(width - boxWidth - 4, mouseX + 12));
            int y = Math.max(4, Math.min(height - 30, mouseY + 10));
            context.fill(x, y, x + boxWidth, y + 22, 0xE90A1420);
            context.fill(x, y, x + 2, y + 22, 0xFFB88A4D);
            context.drawTextWithShadow(textRenderer, Text.literal(name), x + 9, y + 7, 0xFFFFE4AA);
        }

        if (selectedStar >= 0) {
            context.fill(8, height - 52, Math.min(width - 8, 290), height - 28, 0xAA08111D);
            context.drawTextWithShadow(textRenderer,
                    Text.translatable("screen.frontiercosmos.sky.selected", STAR_NAMES[selectedStar]),
                    16, height - 44, 0xFFE8D6B0);
        }
        context.fill(8, height - 22, width - 8, height - 7, 0x9908111D);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.translatable("screen.frontiercosmos.sky.controls"),
                centerX, height - 18, 0xFFC1CED5);
    }


    private double scanProgress() {
        return scanStartedAt < 0L ? 0.0 : Math.min(1.0, (System.currentTimeMillis() - scanStartedAt) / 2600.0);
    }

    private void updateScan() {
        if (scanStartedAt >= 0L && !scanSent && hoveredObject >= 0 && scanProgress() >= 1.0) {
            String id = hoveredObject < STAR_IDS.length ? STAR_IDS[hoveredObject]
                    : PLANET_IDS[hoveredObject - STAR_IDS.length];
            ClientPlayNetworking.send(ModNetworking.RESEARCH_OBJECT,
                    ModNetworking.createResearchPayload(id, telescopePos));
            scanSent = true;
        }
    }

    private void drawScanRing(DrawContext context, int cx, int cy, double progress) {
        for (int i = 0; i < (int)(progress * 64); i++) {
            double a = -Math.PI / 2.0 + Math.PI * 2.0 * i / 64.0;
            int x = cx + (int)(Math.cos(a) * 18);
            int y = cy + (int)(Math.sin(a) * 18);
            context.fill(x - 1, y - 1, x + 2, y + 2, 0xFFFFD36E);
        }
    }

    private int connectedCount(int constellation) {
        int count = 0;
        int[] nodes = CONSTELLATIONS[constellation];
        for (int i = 0; i < nodes.length - 1; i++) {
            if (connectedEdges.contains(edgeKey(nodes[i], nodes[i + 1]))) count++;
        }
        return count;
    }

    private boolean isConstellationEdge(int a, int b) {
        for (int c = 0; c < CONSTELLATIONS.length; c++) {
            int[] nodes = CONSTELLATIONS[c];
            for (int i = 0; i < nodes.length - 1; i++) {
                if ((nodes[i] == a && nodes[i + 1] == b) || (nodes[i] == b && nodes[i + 1] == a)) {
                    activeConstellation = c;
                    return true;
                }
            }
        }
        return false;
    }

    private String edgeKey(int a, int b) {
        return Math.min(a, b) + ":" + Math.max(a, b);
    }

    private void selectStar(int star) {
        if (selectedStar < 0) {
            selectedStar = star;
            return;
        }
        if (selectedStar == star) {
            selectedStar = -1;
            return;
        }
        int first = selectedStar;
        if (isConstellationEdge(first, star)) {
            connectedEdges.add(edgeKey(first, star));
            for (int c = 0; c < CONSTELLATIONS.length; c++) {
                if (connectedCount(c) == CONSTELLATIONS[c].length - 1
                        && completedConstellations.add(CONSTELLATION_IDS[c])) {
                    ClientPlayNetworking.send(ModNetworking.RESEARCH_OBJECT,
                            ModNetworking.createResearchPayload(CONSTELLATION_IDS[c], telescopePos));
                }
            }
        }
        selectedStar = star;
    }

    private void drawLine(DrawContext context, int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0), sx = x0 < x1 ? 1 : -1;
        int dy = -Math.abs(y1 - y0), sy = y0 < y1 ? 1 : -1;
        int err = dx + dy;
        while (true) {
            context.fill(x0, y0, x0 + 1, y0 + 1, color);
            if (x0 == x1 && y0 == y1) break;
            int e2 = 2 * err;
            if (e2 >= dy) { err += dy; x0 += sx; }
            if (e2 <= dx) { err += dx; y0 += sy; }
        }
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

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        zoom = Math.max(1.0, Math.min(tier == 1 ? 4.0 : tier == 2 ? 8.0 : 16.0,
                zoom + amount * 0.5));
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT && hoveredObject >= 0) {
            scanStartedAt = System.currentTimeMillis();
            scanSent = false;
            return true;
        }
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            if (hoveredObject >= 0 && hoveredObject < STAR_IDS.length) {
                selectStar(hoveredObject);
                return true;
            }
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
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            scanStartedAt = -1L;
            scanSent = false;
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
