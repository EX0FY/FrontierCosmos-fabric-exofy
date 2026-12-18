package com.exofy.frontiercosmos.client;

import com.exofy.frontiercosmos.ModItems;
import com.exofy.frontiercosmos.ModNetworking;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public final class TelescopeHud {
    private static final String CATEGORY = "category.frontiercosmos.telescope";
    private static final int BACKGROUND_STAR_COUNT = 460;
    private static final String[] STAR_IDS = {
            "sirius", "polaris", "betelgeuse", "vega", "rigel",
            "arcturus", "capella", "aldebaran", "procyon", "altair",
            "deneb", "spica", "antares", "pollux", "regulus",
            "bellatrix", "saiph", "alnitak", "alnilam", "mintaka",
            "dubhe", "merak", "phecda", "megrez", "alioth", "mizar", "alkaid",
            "schedar", "caph", "gamma_cassiopeiae", "ruchbah", "segin"
    };
    private static final String[] STAR_NAMES = {
            "Сириус", "Полярная звезда", "Бетельгейзе", "Вега", "Ригель",
            "Арктур", "Капелла", "Альдебаран", "Процион", "Альтаир",
            "Денеб", "Спика", "Антарес", "Поллукс", "Регул",
            "Беллатрикс", "Саиф", "Альнитак", "Альнилам", "Минтака",
            "Дубхе", "Мерак", "Фекда", "Мегрец", "Алиот", "Мицар", "Алькаид",
            "Шедар", "Каф", "Гамма Кассиопеи", "Рухба", "Сегин"
    };
    // Fixed celestial coordinates shared with CelestialSkyRenderer (azimuth, elevation).
    // Targets are distributed around the full celestial sphere, not one small patch.
    private static final double[][] STAR_POSITIONS = {
            {-70.0,24.0},{5.0,82.0},{45.0,28.0},{145.0,62.0},{50.0,5.0},
            {25.0,45.0},{-25.0,55.0},{60.0,25.0},{-55.0,15.0},{160.0,28.0},
            {135.0,50.0},{30.0,8.0},{95.0,12.0},{-35.0,28.0},{15.0,35.0},
            {53.0,30.0},{47.0,4.0},{50.0,16.0},{51.0,19.0},{52.0,22.0},
            {-135.0,65.0},{-130.0,55.0},{-123.0,50.0},{-128.0,62.0},{-143.0,64.0},{-153.0,62.0},{-165.0,66.0},
            {110.0,45.0},{120.0,50.0},{125.0,55.0},{130.0,48.0},{135.0,54.0}
    };
    private static final String[] PLANET_IDS = {"mars","jupiter","saturn","venus","mercury","moon"};
    private static final String[] PLANET_NAMES = {"Марс","Юпитер","Сатурн","Венера","Меркурий","Луна"};
    private static final double[][] PLANET_POSITIONS = {
            {-150.0, 35.0}, {-75.0, 20.0}, {0.0, 55.0}, {85.0, 30.0}, {160.0, 15.0},
            {0.0, -90.0} // Vanilla moon: the opposite pole of the sky dome, rotated by Minecraft's sky angle.
    };
    private static final String[] DEEP_SKY_IDS = {
            "halley", "orion_nebula", "crab_nebula", "andromeda", "whirlpool", "wandering_star"
    };
    private static final String[] DEEP_SKY_NAMES = {
            "Комета Галлея", "Туманность Ориона", "Крабовидная туманность",
            "Галактика Андромеды", "Галактика Водоворот", "Блуждающая звезда"
    };
    private static final int[] DEEP_SKY_TIERS = {2, 3, 3, 3, 3, 3};
    private static final double[][] DEEP_SKY_POSITIONS = {
            {-170.0, 15.0}, {-110.0, 35.0}, {-45.0, 25.0},
            {30.0, 55.0}, {100.0, 20.0}, {160.0, 45.0}
    };
    private static final int[][][] CONSTELLATION_EDGES = {
            // Orion: shoulders, belt and feet.
            {{2,15},{2,17},{15,19},{17,18},{18,19},{17,16},{19,4}},
            // Big Dipper asterism, part of Ursa Major.
            {{20,21},{21,22},{22,23},{23,24},{24,25},{25,26}},
            // Cassiopeia's recognizable W.
            {{28,27},{27,29},{29,30},{30,31}}
    };
    private static final String[] CONSTELLATION_IDS = {"orion","ursa_major","cassiopeia"};
    private static final String[] CONSTELLATION_NAMES = {"Орион","Большая Медведица","Кассиопея"};

    private static final double[] BACKGROUND_AZIMUTH = new double[BACKGROUND_STAR_COUNT];
    private static final double[] BACKGROUND_ELEVATION = new double[BACKGROUND_STAR_COUNT];
    private static final float[] BACKGROUND_BRIGHTNESS = new float[BACKGROUND_STAR_COUNT];
    private static final Map<String, Integer> RESEARCH_PROGRESS = new HashMap<>();
    private static final Set<String> CONNECTED_EDGES = new HashSet<>();
    private static final Set<String> COMPLETED_CONSTELLATIONS = new HashSet<>();
    private static int researchExperience;
    private static int researchLevel = 1;

    private static KeyBinding scanKey;
    private static KeyBinding connectKey;
    private static KeyBinding exitKey;
    private static KeyBinding zoomInKey;
    private static KeyBinding zoomOutKey;

    private static boolean initialized;
    private static boolean active;
    private static int telescopeTier = 1;
    private static BlockPos telescopePos = BlockPos.ORIGIN;
    private static double zoom = 1.0;
    private static double baseYaw;
    private static long lastZoomChangeTick = Long.MIN_VALUE;
    private static int focusedObject = -1;
    private static int focusedX;
    private static int focusedY;
    private static int selectedStar = -1;
    private static int activeConstellation = -1;
    private static int scanTarget = -1;
    private static long scanStartedAt = -1L;
    private static boolean scanSent;

    private TelescopeHud() {}

    public static void initialize() {
        if (initialized) return;
        initialized = true;

        scanKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.frontiercosmos.scan", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY));
        connectKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.frontiercosmos.connect", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY));
        exitKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.frontiercosmos.exit", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_SHIFT, CATEGORY));
        zoomInKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.frontiercosmos.zoom_in", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_EQUAL, CATEGORY));
        zoomOutKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.frontiercosmos.zoom_out", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_MINUS, CATEGORY));

        Random random = new Random(0x46524F4E54494552L);
        for (int i = 0; i < BACKGROUND_STAR_COUNT; i++) {
            BACKGROUND_AZIMUTH[i] = random.nextDouble() * 100.0 - 50.0;
            BACKGROUND_ELEVATION[i] = random.nextDouble() * 44.0 - 22.0;
            BACKGROUND_BRIGHTNESS[i] = 0.22f + random.nextFloat() * 0.72f;
        }

        ClientTickEvents.END_CLIENT_TICK.register(TelescopeHud::tick);
        HudRenderCallback.EVENT.register(TelescopeHud::render);
    }

    public static void open(MinecraftClient client, int tier, BlockPos pos) {
        if (client.player == null) return;
        active = true;
        telescopeTier = Math.max(1, Math.min(3, tier));
        telescopePos = pos.toImmutable();
        zoom = 1.0;
        baseYaw = client.world == null ? 0.0 : client.world.getSkyAngle(1.0F) * 360.0;
        // Targets are anchored to the world's celestial clock. Keep the camera under player control.
        lastZoomChangeTick = Long.MIN_VALUE;
        focusedObject = -1;
        selectedStar = -1;
        activeConstellation = -1;
        scanTarget = -1;
        scanStartedAt = -1L;
        scanSent = false;
        CONNECTED_EDGES.clear();
        COMPLETED_CONSTELLATIONS.clear();
    }

    public static void replaceResearchProgress(Map<String, Integer> progress, int experience, int level) {
        RESEARCH_PROGRESS.clear();
        progress.forEach((id, value) -> RESEARCH_PROGRESS.put(id, Math.max(0, Math.min(100, value))));
        researchExperience = Math.max(0, experience);
        researchLevel = Math.max(1, level);
    }

    private static void tick(MinecraftClient client) {
        if (!active) return;
        if (client.player == null || client.world == null) {
            active = false;
            return;
        }
        if (client.player.squaredDistanceTo(telescopePos.getX() + 0.5,
                telescopePos.getY() + 0.5, telescopePos.getZ() + 0.5) > 64.0) {
            active = false;
            scanTarget = -1;
            scanStartedAt = -1L;
            return;
        }
        if (client.currentScreen != null) return;

        // Read the physical key state directly: Shift is also Minecraft's sneak key
        // and a registered KeyBinding can lose the press to vanilla input handling.
        long window = client.getWindow().getHandle();
        if (InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_LEFT_SHIFT)
                || InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_RIGHT_SHIFT)
                || exitKey.wasPressed()) {
            active = false;
            scanTarget = -1;
            scanStartedAt = -1L;
            scanSent = false;
            return;
        }
        boolean zoomIn = zoomInKey.wasPressed()
                || InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_EQUAL)
                || InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_KP_ADD)
                || InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_PAGE_UP);
        boolean zoomOut = zoomOutKey.wasPressed()
                || InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_MINUS)
                || InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_KP_SUBTRACT)
                || InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_PAGE_DOWN);
        long now = client.world.getTime();
        if ((zoomIn || zoomOut) && now - lastZoomChangeTick >= 3L) {
            zoom = Math.max(1.0, Math.min(maxZoom(), zoom + (zoomIn ? 0.5 : -0.5)));
            lastZoomChangeTick = now;
        }

        if (connectKey.wasPressed() && focusedObject >= 0 && focusedObject < STAR_IDS.length) {
            connectStar(focusedObject);
        }

        if (scanKey.isPressed() && focusedObject >= 0) {
            if (scanTarget != focusedObject) {
                scanTarget = focusedObject;
                scanStartedAt = client.world.getTime();
                scanSent = false;
            }
            if (!scanSent && scanProgress(client) >= 1.0) {
                String objectId = objectId(scanTarget);
                ClientPlayNetworking.send(ModNetworking.RESEARCH_OBJECT,
                        ModNetworking.createResearchPayload(objectId, telescopePos));
                scanSent = true;
            }
        } else {
            scanTarget = -1;
            scanStartedAt = -1L;
            scanSent = false;
        }
    }

    private static void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!active || client.player == null || client.world == null || client.currentScreen != null) return;

        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();
        int centerX = width / 2;
        int centerY = height / 2;

        double viewYaw = client.player.getYaw();
        double viewElevation = -client.player.getPitch();
        double verticalFov = Math.max(25.0, client.options.getFov().getValue()) / zoom;
        double horizontalFov = Math.toDegrees(2.0 * Math.atan(
                Math.tan(Math.toRadians(verticalFov * 0.5)) * (double) width / Math.max(1, height)));

        // Follow the world's celestial clock. The vanilla sky remains visible behind
        // this HUD, and all catalog targets rotate with the same day/night cycle.
        baseYaw = client.world.getSkyAngle(tickDelta) * 360.0;
        int[] starX = new int[STAR_IDS.length];
        int[] starY = new int[STAR_IDS.length];
        boolean[] starVisible = new boolean[STAR_IDS.length];

        for (int i = 0; i < STAR_IDS.length; i++) {
            double azimuthOffset = STAR_POSITIONS[i][0];
            double elevationOffset = STAR_POSITIONS[i][1];
            double[] point = project(baseYaw + azimuthOffset, elevationOffset,
                    viewYaw, viewElevation, horizontalFov, verticalFov);
            if (point == null) continue;
            starX[i] = centerX + (int)(point[0] * width * 0.5);
            starY[i] = centerY - (int)(point[1] * height * 0.5);
            starVisible[i] = true;
        }

        drawConstellationLines(context, starX, starY, starVisible);
        drawConstellationHints(context, starX, starY, starVisible);
        focusedObject = -1;
        double nearest = Math.max(34.0, 42.0 / Math.sqrt(zoom));
        for (int i = 0; i < STAR_IDS.length; i++) {
            if (!starVisible[i]) continue;
            int x = starX[i], y = starY[i];
            // Catalog stars are rendered in world space by CelestialSkyRenderer.
            double distance = Math.hypot(centerX - x, centerY - y);
            if (distance < nearest) {
                nearest = distance;
                focusedObject = i;
                focusedX = x;
                focusedY = y;
            }
        }

        if (telescopeTier >= 2) {
            for (int i = 0; i < PLANET_IDS.length; i++) {
                double azimuthOffset = PLANET_POSITIONS[i][0];
                double elevationOffset = PLANET_POSITIONS[i][1];
                double[] point = project(baseYaw + azimuthOffset, elevationOffset,
                        viewYaw, viewElevation, horizontalFov, verticalFov);
                if (point == null) continue;
                int x = centerX + (int)(point[0] * width * 0.5);
                int y = centerY - (int)(point[1] * height * 0.5);
                // Planets are rendered in world space by CelestialSkyRenderer.
                double distance = Math.hypot(centerX - x, centerY - y);
                if (distance < nearest) {
                    nearest = distance;
                    focusedObject = STAR_IDS.length + i;
                    focusedX = x;
                    focusedY = y;
                }
            }
        }

        for (int i = 0; i < DEEP_SKY_IDS.length; i++) {
            if (telescopeTier < DEEP_SKY_TIERS[i]) continue;
            double[] point = project(baseYaw + DEEP_SKY_POSITIONS[i][0],
                    DEEP_SKY_POSITIONS[i][1], viewYaw, viewElevation,
                    horizontalFov, verticalFov);
            if (point == null) continue;
            int x = centerX + (int)(point[0] * width * 0.5);
            int y = centerY - (int)(point[1] * height * 0.5);
            // Deep-sky objects are rendered in world space by CelestialSkyRenderer.
            double distance = Math.hypot(centerX - x, centerY - y);
            if (distance < nearest) {
                nearest = distance;
                focusedObject = STAR_IDS.length + PLANET_IDS.length + i;
                focusedX = x;
                focusedY = y;
            }
        }

        if (scanTarget >= 0 && scanStartedAt >= 0L) {
            drawScanRing(context, focusedX, focusedY, scanProgress(client));
        }
        drawReticle(context, centerX, centerY);
        drawPanels(context, client, width, height, centerX, centerY);
    }

    private static void drawBackgroundStars(DrawContext context, int width, int height,
                                            double viewYaw, double viewElevation,
                                            double horizontalFov, double verticalFov) {
        for (int i = 0; i < BACKGROUND_STAR_COUNT; i++) {
            double[] point = project(baseYaw + BACKGROUND_AZIMUTH[i],
                    BACKGROUND_ELEVATION[i], viewYaw, viewElevation,
                    horizontalFov, verticalFov);
            if (point == null) continue;
            int x = width / 2 + (int)(point[0] * width * 0.5);
            int y = height / 2 - (int)(point[1] * height * 0.5);
            int light = (int)(100 + BACKGROUND_BRIGHTNESS[i] * 145);
            int color = 0xFF000000 | light << 16 | light << 8 | Math.min(255, light + 18);
            int size = BACKGROUND_BRIGHTNESS[i] > 0.8f ? 2 : 1;
            context.fill(x, y, x + size, y + size, color);
            if (BACKGROUND_BRIGHTNESS[i] > 0.94f) {
                context.fill(x - 2, y, x + 3, y + 1, 0x99E7F4FF);
                context.fill(x, y - 2, x + 1, y + 3, 0x99E7F4FF);
            }
        }
    }

    private static void drawStar(DrawContext context, int x, int y, boolean selected, float brightness) {
        int radius = selected ? 5 : brightness > 0.75f ? 3 : 2;
        context.fill(x - radius - 4, y - 1, x + radius + 5, y + 2, 0x557CA9C8);
        context.fill(x - radius, y - radius, x + radius + 1, y + radius + 1,
                selected ? 0xFFFFE6A3 : brightness > 0.65f ? 0xFFFFF3D0 : 0xFFE7E9E8);
        if (brightness > 0.82f || selected) {
            context.fill(x - 1, y - 8, x + 2, y + 9, 0x99DCEBFF);
            context.fill(x - 8, y - 1, x + 9, y + 2, 0x99DCEBFF);
        }
        if (selected) {
            context.fill(x - 1, y - 12, x + 2, y + 13, 0xFFFFD36E);
            context.fill(x - 12, y - 1, x + 13, y + 2, 0xFFFFD36E);
        }
    }

    private static void drawPlanet(DrawContext c, int x, int y, int i) {
        // 32-pixel procedural pixel-art sphere: deterministic surface detail,
        // per-pixel lighting and recognizable features for each world.
        int radius = 15;
        int[][] palettes = {
                {0xFF9D493C, 0xFFE17D55, 0xFFFFB27C}, // Mars
                {0xFFB98758, 0xFFE8C77F, 0xFFF5E1B2}, // Jupiter
                {0xFFBCA77B, 0xFFE7D6A5, 0xFFF3E6C2}, // Saturn
                {0xFFD5B77C, 0xFFF1D9A2, 0xFFFFEBC5}, // Venus
                {0xFF687982, 0xFF9EADB4, 0xFFD0D8D8}, // Mercury
                {0xFF78838D, 0xFFB9C1CB, 0xFFE0E4E6}  // Moon
        };
        int[] palette = palettes[Math.max(0, Math.min(palettes.length - 1, i))];

        if (i == 2) {
            for (int px = -31; px <= 31; px++) {
                double ellipse = (double) px * px / (31.0 * 31.0);
                if (ellipse > 1.0) continue;
                int half = (int) (5.0 * Math.sqrt(1.0 - ellipse));
                c.fill(x + px, y - half, x + px + 1, y - half + 2, 0xFFD8C69A);
                c.fill(x + px, y + half - 1, x + px + 1, y + half + 2, 0xFF8F8067);
            }
        }

        for (int py = -radius; py <= radius; py++) {
            for (int px = -radius; px <= radius; px++) {
                int distance = px * px + py * py;
                if (distance > radius * radius) continue;
                double light = Math.max(0.35, Math.min(1.0,
                        0.56 + (-px * 0.42 - py * 0.50) / radius
                                + Math.sqrt(1.0 - (double) distance / (radius * radius)) * 0.28));
                int hash = pixelHash(px, py, i);
                int colorIndex = 1;
                if (i == 1 || i == 3) {
                    double band = Math.sin((py + 16) * (i == 1 ? 0.72 : 0.48)
                            + Math.sin(px * 0.35) * 1.7);
                    colorIndex = band > 0.32 ? 2 : band < -0.38 ? 0 : 1;
                } else if (i == 0) {
                    colorIndex = (hash & 7) == 0 ? 2 : (hash & 3) == 0 ? 0 : 1;
                } else if (i == 4 || i == 5) {
                    colorIndex = (hash & 15) < 3 ? 0 : (hash & 15) > 12 ? 2 : 1;
                } else {
                    colorIndex = (hash & 7) == 0 ? 0 : (hash & 7) == 1 ? 2 : 1;
                }
                int color = shadeColor(palette[colorIndex], light);
                c.fill(x + px, y + py, x + px + 1, y + py + 1, color);
            }
        }

        // Surface landmarks make the planets distinguishable at telescope zoom.
        if (i == 0) {
            c.fill(x - 4, y - 14, x + 3, y - 12, 0xFFE9D2B0);
            c.fill(x + 2, y + 3, x + 7, y + 6, 0xFF8F4038);
        } else if (i == 1) {
            c.fill(x + 4, y + 3, x + 10, y + 6, 0xFFB85F4D);
            c.fill(x + 5, y + 4, x + 8, y + 5, 0xFFE5A078);
        } else if (i == 3) {
            c.fill(x - 8, y - 4, x + 7, y - 2, 0xFFFFEBC5);
            c.fill(x - 3, y + 5, x + 8, y + 7, 0xFFD5B77C);
        } else if (i == 4 || i == 5) {
            c.fill(x - 8, y - 5, x - 5, y - 2, 0xFF65747D);
            c.fill(x + 4, y + 3, x + 8, y + 6, 0xFF65747D);
        }
        if (i == 2) {
            c.fill(x - 14, y - 1, x + 15, y + 2, 0xFFB8A47F);
            c.fill(x - 10, y - 2, x + 11, y + 1, 0xFFE7D6A5);
        }
        c.fill(x - 8, y - 11, x - 4, y - 8, 0x66FFFFFF);
    }

    private static int pixelHash(int x, int y, int seed) {
        int value = x * 374761393 + y * 668265263 + seed * 1442695041;
        value = (value ^ (value >>> 13)) * 1274126177;
        return value ^ (value >>> 16);
    }

    private static int shadeColor(int color, double factor) {
        int a = color >>> 24;
        int r = (int) (((color >>> 16) & 255) * factor);
        int g = (int) (((color >>> 8) & 255) * factor);
        int b = (int) ((color & 255) * factor);
        return a << 24 | Math.min(255, r) << 16 | Math.min(255, g) << 8 | Math.min(255, b);
    }

    private static void drawDeepSkyObject(DrawContext c, int x, int y, int i) {
        // Procedural deep-sky sprites use a stable pixel grid so every object
        // keeps its own silhouette instead of looking like a colored rectangle.
        int seed = 0x51F15E + i * 7919;
        if (i == 0) {
            // Halley: bright icy nucleus and a layered, curved dust/gas tail.
            for (int py = -13; py <= 13; py++) {
                for (int px = -28; px <= 15; px++) {
                    double curve = -7.0 + px * 0.22;
                    double spread = Math.max(1.0, (px + 30) * 0.24);
                    double d = Math.abs(py - curve);
                    if (px < 3 && d < spread && (pixelHash(px, py, seed) & 3) != 0) {
                        int color = d < spread * 0.35 ? 0xAAE9F7FF : 0x6688C9E8;
                        c.fill(x + px, y + py, x + px + 1, y + py + 1, color);
                    }
                }
            }
            c.fill(x - 2, y - 3, x + 4, y + 3, 0xFFFFF1C4);
            c.fill(x - 1, y - 2, x + 3, y + 2, 0xFFFFFFFF);
            return;
        }

        for (int py = -17; py <= 17; py++) {
            for (int px = -23; px <= 23; px++) {
                double nx = px / 23.0;
                double ny = py / 17.0;
                double radius = Math.sqrt(nx * nx + ny * ny);
                double angle = Math.atan2(ny, nx);
                int noise = pixelHash(px, py, seed);
                double grain = ((noise >>> 8) & 255) / 255.0;
                int color = 0;
                boolean visible = false;

                if (i == 1) {
                    // Orion: asymmetric emission cloud with a dark central bay.
                    double lobeA = Math.pow((nx + 0.22) / 0.78, 2) + Math.pow((ny + 0.02) / 0.82, 2);
                    double lobeB = Math.pow((nx - 0.48) / 0.48, 2) + Math.pow((ny - 0.18) / 0.52, 2);
                    double cloud = Math.min(lobeA, lobeB);
                    visible = cloud < 1.0 && grain > 0.16 + cloud * 0.38;
                    if (visible && !(nx > -0.05 && nx < 0.32 && ny > -0.38 && ny < 0.28))
                        color = grain > 0.72 ? 0xFFD8A8D9 : grain > 0.42 ? 0xFF9B83CE : 0xFF597FB8;
                } else if (i == 2) {
                    // Crab: oval remnant with broken filament strands.
                    double oval = Math.pow(nx / 0.94, 2) + Math.pow(ny / 0.58, 2);
                    double filament = Math.sin(angle * 9.0 + radius * 31.0) + Math.cos(angle * 5.0 - radius * 23.0);
                    visible = oval < 1.0 && Math.abs(filament) > 0.38 && grain > 0.13;
                    if (visible) color = filament > 0 ? 0xFFDAA58C : 0xFF79B9D2;
                } else if (i == 3 || i == 4) {
                    // Spiral galaxies: flattened disk, central bulge and winding arms.
                    double disk = Math.pow(nx / 1.0, 2) + Math.pow(ny / 0.48, 2);
                    double spiral = Math.sin(angle * 2.0 - Math.log(Math.max(0.12, radius)) * 5.0
                            + (i == 4 ? 1.7 : 0.0));
                    boolean arm = Math.abs(spiral) < (i == 4 ? 0.28 : 0.34);
                    double core = Math.exp(-radius * radius * 18.0);
                    visible = disk < 1.0 && (arm || core > 0.25) && grain > 0.08;
                    if (visible) {
                        if (core > 0.56) color = 0xFFFFE6C0;
                        else if (arm) color = i == 3 ? 0xFFB7CDE4 : 0xFF91C9E4;
                        else color = i == 3 ? 0xFF7186B7 : 0xFF657EAD;
                    }
                } else {
                    // Wandering star / anomaly: a crisp star with a faint diffraction halo.
                    double cross = Math.min(Math.abs(nx), Math.abs(ny) * 1.8);
                    visible = radius < 0.78 && (cross < 0.055 || grain > 0.72);
                    if (visible) color = radius < 0.18 ? 0xFFFFFFFF : 0xFF79DDE8;
                }

                if (visible && color != 0) {
                    int alpha = radius > 0.78 ? 0x55 : radius > 0.58 ? 0x99 : 0xDD;
                    c.fill(x + px, y + py, x + px + 1, y + py + 1, (color & 0x00FFFFFF) | (alpha << 24));
                }
            }
        }

        if (i == 1) {
            // Orion's Trapezium: compact hot stars inside the nebula.
            c.fill(x - 3, y - 2, x - 1, y, 0xFFFFFFFF);
            c.fill(x + 2, y + 1, x + 4, y + 3, 0xFFFFE6C8);
        } else if (i == 2) {
            c.fill(x - 1, y - 1, x + 2, y + 2, 0xFFFFD6B2);
        } else if (i == 3 || i == 4) {
            c.fill(x - 2, y - 2, x + 3, y + 3, 0xFFFFE9C9);
        }
    }

    private static void drawConstellationLines(DrawContext context, int[] x, int[] y, boolean[] visible) {
        for (int c = 0; c < CONSTELLATION_EDGES.length; c++) {
            for (int[] edge : CONSTELLATION_EDGES[c]) {
                int a = edge[0], b = edge[1];
                if (visible[a] && visible[b] && CONNECTED_EDGES.contains(edgeKey(a, b))) {
                    drawLine(context, x[a], y[a], x[b], y[b], 0xFF8DD9E8);
                }
            }
        }
    }

    private static void drawConstellationHints(DrawContext context, int[] x, int[] y, boolean[] visible) {
        for (int i = 0; i < STAR_IDS.length; i++) {
            if (!visible[i]) continue;
            boolean candidate = selectedStar < 0;
            if (selectedStar >= 0) candidate = isConnectable(selectedStar, i);
            int color = i == selectedStar ? 0xFFFFD36E
                    : candidate ? 0xFF73DDEB : 0x665B7188;
            int radius = (i == selectedStar || candidate) ? 5 : 2;
            context.fill(x[i] - radius, y[i] - radius, x[i] + radius + 1, y[i] - radius + 1, color);
            context.fill(x[i] - radius, y[i] + radius, x[i] + radius + 1, y[i] + radius + 1, color);
            context.fill(x[i] - radius, y[i] - radius, x[i] - radius + 1, y[i] + radius + 1, color);
            context.fill(x[i] + radius, y[i] - radius, x[i] + radius + 1, y[i] + radius + 1, color);
            if (selectedStar >= 0 && candidate) {
                drawLine(context, x[selectedStar], y[selectedStar], x[i], y[i], 0x6673DDEB);
            }
            if (i == selectedStar || (selectedStar >= 0 && candidate)) {
                context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer,
                        Text.literal(STAR_NAMES[i]), x[i] + 8, y[i] - 5, i == selectedStar ? 0xFFFFD36E : 0xFF9CEBF2);
            }
        }
    }

    private static boolean isConnectable(int first, int second) {
        if (first == second) return false;
        for (int[][] constellation : CONSTELLATION_EDGES) {
            for (int[] edge : constellation) {
                if ((edge[0] == first && edge[1] == second)
                        || (edge[0] == second && edge[1] == first)) return true;
            }
        }
        return false;
    }

    private static void drawPanels(DrawContext context, MinecraftClient client, int width, int height,
                                   int centerX, int centerY) {
        int margin = Math.max(8, width / 120);
        int panelWidth = Math.min(224, Math.max(174, width / 6));
        int top = margin;
        int panelHeight = Math.min(236, Math.max(202, height - margin * 2));
        int left = margin;
        drawPanel(context, left, top, left + panelWidth, top + panelHeight);
        context.fill(left + 1, top + 1, left + panelWidth - 1, top + 3, 0xFFFFC96B);
        context.drawTextWithShadow(client.textRenderer, Text.literal("FRONTIER COSMOS"),
                left + 11, top + 10, 0xFFFFD98A);
        context.drawTextWithShadow(client.textRenderer, Text.literal("ТЕЛЕСКОП " + telescopeTier + "/3  •  АСТРОНОМ " + researchLevel),
                left + 11, top + 27, 0xFF9BC9E8);
        context.fill(left + 11, top + 44, left + panelWidth - 11, top + 45, 0xFF34445C);

        context.drawTextWithShadow(client.textRenderer, Text.literal("УВЕЛИЧЕНИЕ"),
                left + 11, top + 55, 0xFF91A9C6);
        String zoomText = String.format(java.util.Locale.ROOT, "×%.1f", zoom);
        context.drawTextWithShadow(client.textRenderer, Text.literal(zoomText),
                left + 11, top + 69, 0xFFFFFFFF);
        int barX = left + 11, barY = top + 87, barW = panelWidth - 22;
        context.fill(barX, barY, barX + barW, barY + 4, 0xFF26334A);
        context.fill(barX, barY, barX + (int)(barW * zoom / maxZoom()), barY + 4, 0xFF6EB9D8);

        long time = client.world.getTimeOfDay() % 24000L;
        String phase = time < 13000L || time > 23000L ? "Слишком светло"
                : client.world.isThundering() ? "Гроза"
                : client.world.isRaining() ? "Облачность / дождь" : "Ясное небо";
        int phaseColor = client.world.isThundering() ? 0xFFFF7777
                : client.world.isRaining() ? 0xFFFFD27A : 0xFF83D6B0;
        context.drawTextWithShadow(client.textRenderer,
                Text.literal("ОПЫТ АСТРОНОМА  " + researchExperience + " XP"),
                left + 11, top + 132, 0xFFB8D7F2);
        context.drawTextWithShadow(client.textRenderer, Text.literal("УСЛОВИЯ"),
                left + 11, top + 102, 0xFF91A9C6);
        context.drawTextWithShadow(client.textRenderer, Text.literal(phase),
                left + 11, top + 117, phaseColor);

        context.fill(left + 11, top + 139, left + panelWidth - 11, top + 140, 0xFF34445C);
        String[] instructions = {"R  — удерживать: сканировать", "G  — выбрать / соединить",
                "+ / - или PgUp/PgDn — зум", "SHIFT  — выйти"};
        int lineY = top + 164;
        for (String line : instructions) {
            context.drawTextWithShadow(client.textRenderer, Text.literal(line),
                    left + 11, lineY, 0xFFB7C5DB);
            lineY += 13;
        }
        int dust = 0;
        for (net.minecraft.item.ItemStack stack : client.player.getInventory().main) {
            if (stack.isOf(ModItems.STARDUST)) dust += stack.getCount();
        }
        context.fill(left + 11, top + panelHeight - 27, left + panelWidth - 11,
                top + panelHeight - 26, 0xFF34445C);
        context.drawTextWithShadow(client.textRenderer, Text.literal("✦ " + dust + " звёздной пыли"),
                left + 11, top + panelHeight - 17, 0xFFFFD98A);

        int right = width - margin;
        int rightWidth = panelWidth;
        int rightHeight = 166;
        drawPanel(context, right - rightWidth, top, right, top + rightHeight);
        context.fill(right - rightWidth + 1, top + 1, right - 1, top + 3, 0xFF70C6D9);
        context.drawTextWithShadow(client.textRenderer, Text.literal("ЦЕЛЬ НАБЛЮДЕНИЯ"),
                right - rightWidth + 11, top + 10, 0xFF83D6E8);
        String targetName = focusedObject < 0 ? "Наведите на объект" : objectName(focusedObject);
        context.drawTextWithShadow(client.textRenderer, Text.literal(targetName),
                right - rightWidth + 11, top + 31, 0xFFFFFFFF);
        int research = focusedObject < 0 ? 0 : getResearchProgress(focusedObject);
        context.drawTextWithShadow(client.textRenderer, Text.literal("ИССЛЕДОВАНО  " + research + "%"),
                right - rightWidth + 11, top + 53, 0xFFB9C9D8);
        int progressX = right - rightWidth + 11;
        int progressW = rightWidth - 22;
        context.fill(progressX, top + 69, progressX + progressW, top + 73, 0xFF26334A);
        context.fill(progressX, top + 69, progressX + progressW * research / 100,
                top + 73, 0xFF70C6D9);
        if (scanTarget >= 0 && scanStartedAt >= 0L) {
            context.drawTextWithShadow(client.textRenderer,
                    Text.literal("СКАНИРОВАНИЕ  " + (int)(scanProgress(client) * 100) + "%"),
                    progressX, top + 88, 0xFFFFD98A);
        } else {
            context.drawTextWithShadow(client.textRenderer,
                    Text.literal(focusedObject < 0 ? "Ожидание цели" : "Удерживайте R для анализа"),
                    progressX, top + 88, 0xFF9BC9E8);
        }
        context.fill(progressX, top + 110, progressX + progressW, top + 111, 0xFF34445C);
        context.drawTextWithShadow(client.textRenderer, Text.literal("ОПТИКА  " + telescopeTier + " / 3"),
                progressX, top + 122, 0xFFB7C5DB);
        context.drawTextWithShadow(client.textRenderer,
                Text.literal(client.world.isThundering() ? "Помехи: критические"
                        : client.world.isRaining() ? "Помехи: умеренные" : "Помехи: минимальные"),
                progressX, top + 140, phaseColor);

        if (focusedObject >= 0) {
            String label = objectName(focusedObject);
            int labelWidth = Math.max(90, Math.min(170, client.textRenderer.getWidth(label) + 18));
            int x = Math.max(4, Math.min(width - labelWidth - 4, centerX + 24));
            int y = Math.max(4, Math.min(height - 24, centerY + 24));
            drawPanel(context, x, y, x + labelWidth, y + 22);
            context.drawTextWithShadow(client.textRenderer, Text.literal("◈ " + label),
                    x + 7, y + 7, 0xFFFFE4AA);
        }
    }

    private static void drawPanel(DrawContext context, int x1, int y1, int x2, int y2) {
        context.fill(x1, y1, x2, y2, 0xE9091020);
        context.fill(x1, y1, x2, y1 + 1, 0xFF397E91);
        context.fill(x1, y2 - 1, x2, y2, 0xFF244C62);
        context.fill(x1, y1, x1 + 1, y2, 0xFF397E91);
        context.fill(x2 - 1, y1, x2, y2, 0xFF244C62);
    }

    private static void drawReticle(DrawContext context, int x, int y) {
        context.fill(x - 18, y, x - 7, y + 1, 0xAA8DD9E8);
        context.fill(x + 8, y, x + 19, y + 1, 0xAA8DD9E8);
        context.fill(x, y - 18, x + 1, y - 7, 0xAA8DD9E8);
        context.fill(x, y + 8, x + 1, y + 19, 0xAA8DD9E8);
    }

    private static void drawScanRing(DrawContext context, int cx, int cy, double progress) {
        int segments = (int)(progress * 64.0);
        for (int i = 0; i < segments; i++) {
            double angle = -Math.PI / 2.0 + Math.PI * 2.0 * i / 64.0;
            int x = cx + (int)(Math.cos(angle) * 20.0);
            int y = cy + (int)(Math.sin(angle) * 20.0);
            context.fill(x - 1, y - 1, x + 2, y + 2, 0xFFFFD36E);
        }
        context.fill(cx - 2, cy - 2, cx + 3, cy + 3, 0xFF83E6E8);
    }

    /**
     * Projects a point on the celestial dome into the player's actual view.
     * Minecraft rotates its sky dome around the X axis with the celestial clock;
     * applying that same rotation here keeps catalog targets attached to the sky
     * instead of making them drift independently in screen-space yaw.
     */
    private static double[] project(double targetYaw, double targetElevation,
                                    double viewYaw, double viewElevation,
                                    double horizontalFov, double verticalFov) {
        // Negative elevation is valid for the vanilla moon: the sky-dome rotation
        // moves it above the horizon at night, exactly as Minecraft renders it.
        double azimuth = Math.toRadians(normalizeAngle(targetYaw - baseYaw));
        double elevation = Math.toRadians(targetElevation);
        double skyAngle = Math.toRadians(baseYaw);

        // Celestial direction before the vanilla sky-dome rotation.
        double x = Math.sin(azimuth) * Math.cos(elevation);
        double y = Math.sin(elevation);
        double z = Math.cos(azimuth) * Math.cos(elevation);

        // Match the X-axis rotation used by the vanilla celestial sky.
        double cosSky = Math.cos(skyAngle);
        double sinSky = Math.sin(skyAngle);
        double skyY = y * cosSky - z * sinSky;
        double skyZ = y * sinSky + z * cosSky;
        y = skyY;
        z = skyZ;

        double yaw = Math.toRadians(viewYaw);
        double pitch = Math.toRadians(viewElevation);
        double sinYaw = Math.sin(yaw), cosYaw = Math.cos(yaw);
        double sinPitch = Math.sin(pitch), cosPitch = Math.cos(pitch);

        // Camera basis: forward follows Minecraft yaw/pitch, right is horizontal.
        double forwardX = -sinYaw * cosPitch;
        double forwardY = sinPitch;
        double forwardZ = cosYaw * cosPitch;
        double rightX = cosYaw, rightY = 0.0, rightZ = sinYaw;
        double upX = sinYaw * sinPitch;
        double upY = cosPitch;
        double upZ = -cosYaw * sinPitch;

        double depth = x * forwardX + y * forwardY + z * forwardZ;
        if (depth <= 0.0001) return null;

        double cameraX = (x * rightX + y * rightY + z * rightZ) / depth;
        double cameraY = (x * upX + y * upY + z * upZ) / depth;
        double halfHorizontal = Math.tan(Math.toRadians(horizontalFov * 0.5));
        double halfVertical = Math.tan(Math.toRadians(verticalFov * 0.5));
        double screenX = cameraX / Math.max(0.0001, halfHorizontal);
        double screenY = cameraY / Math.max(0.0001, halfVertical);
        if (Math.abs(screenX) > 1.0 || Math.abs(screenY) > 1.0) return null;
        return new double[]{screenX, screenY};
    }

    private static double normalizeAngle(double angle) {
        while (angle > 180.0) angle -= 360.0;
        while (angle < -180.0) angle += 360.0;
        return angle;
    }

    private static double maxZoom() {
        return telescopeTier == 1 ? 4.0 : telescopeTier == 2 ? 8.0 : 16.0;
    }

    private static double scanProgress(MinecraftClient client) {
        if (scanStartedAt < 0L || client.world == null) return 0.0;
        return Math.max(0.0, Math.min(1.0, (client.world.getTime() - scanStartedAt) / 52.0));
    }

    private static String objectId(int index) {
        if (index < STAR_IDS.length) return STAR_IDS[index];
        index -= STAR_IDS.length;
        if (index < PLANET_IDS.length) return PLANET_IDS[index];
        return DEEP_SKY_IDS[index - PLANET_IDS.length];
    }

    private static String objectName(int index) {
        if (index < STAR_IDS.length) return STAR_NAMES[index];
        index -= STAR_IDS.length;
        if (index < PLANET_NAMES.length) return PLANET_NAMES[index];
        return DEEP_SKY_NAMES[index - PLANET_NAMES.length];
    }

    private static int getResearchProgress(int index) {
        if (index < 0) return 0;
        return RESEARCH_PROGRESS.getOrDefault(objectId(index), 0);
    }

    private static void connectStar(int star) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (selectedStar < 0) {
            selectedStar = star;
            if (client.player != null) client.player.sendMessage(Text.literal(
                    "§bВыбрана звезда: §f" + STAR_NAMES[star] + " §7— наведитесь на подсвеченную соседнюю звезду и нажмите G."), true);
            return;
        }
        if (selectedStar == star) {
            selectedStar = -1;
            return;
        }
        int first = selectedStar;
        if (!isConnectable(first, star)) {
            if (client.player != null) client.player.sendMessage(Text.literal(
                    "§cЭти звёзды не соединяются в текущей схеме созвездия."), true);
            return;
        }
        CONNECTED_EDGES.add(edgeKey(first, star));
        for (int c = 0; c < CONSTELLATION_EDGES.length; c++) {
            if (connectedCount(c) == CONSTELLATION_EDGES[c].length
                    && COMPLETED_CONSTELLATIONS.add(CONSTELLATION_IDS[c])) {
                ClientPlayNetworking.send(ModNetworking.RESEARCH_OBJECT,
                        ModNetworking.createResearchPayload(CONSTELLATION_IDS[c], telescopePos));
                if (client.player != null) client.player.sendMessage(Text.literal(
                        "§6Созвездие открыто: §f" + CONSTELLATION_NAMES[c]), false);
            }
        }
        selectedStar = star;
    }

    private static int connectedCount(int constellation) {
        int count = 0;
        for (int[] edge : CONSTELLATION_EDGES[constellation]) {
            if (CONNECTED_EDGES.contains(edgeKey(edge[0], edge[1]))) count++;
        }
        return count;
    }

    private static String edgeKey(int a, int b) {
        return Math.min(a, b) + ":" + Math.max(a, b);
    }

    private static void drawLine(DrawContext context, int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0), sx = x0 < x1 ? 1 : -1;
        int dy = -Math.abs(y1 - y0), sy = y0 < y1 ? 1 : -1;
        int err = dx + dy;
        while (true) {
            context.fill(x0, y0, x0 + 1, y0 + 1, color);
            if (x0 == x1 && y0 == y1) break;
            int twice = 2 * err;
            if (twice >= dy) { err += dy; x0 += sx; }
            if (twice <= dx) { err += dx; y0 += sy; }
        }
    }
}
