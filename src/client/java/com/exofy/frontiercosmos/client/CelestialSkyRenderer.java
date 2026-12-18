package com.exofy.frontiercosmos.client;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Random;

/**
 * Draws catalog objects on a distant celestial sphere in world space.
 * Coordinates are camera-relative, while catalog directions are shared with
 * the telescope HUD so visible targets and selectable targets stay aligned.
 */
public final class CelestialSkyRenderer {
    private static final double SKY_RADIUS = 180.0;
    private static final double[][] STAR_POSITIONS = {
            {-70.0,24.0},{5.0,82.0},{45.0,28.0},{145.0,62.0},{50.0,5.0},
            {25.0,45.0},{-25.0,55.0},{60.0,25.0},{-55.0,15.0},{160.0,28.0},
            {135.0,50.0},{30.0,8.0},{95.0,12.0},{-35.0,28.0},{15.0,35.0},
            {53.0,30.0},{47.0,4.0},{50.0,16.0},{51.0,19.0},{52.0,22.0},
            {-135.0,65.0},{-130.0,55.0},{-123.0,50.0},{-128.0,62.0},{-143.0,64.0},{-153.0,62.0},{-165.0,66.0},
            {110.0,45.0},{120.0,50.0},{125.0,55.0},{130.0,48.0},{135.0,54.0}
    };
    private static final double[][] PLANET_POSITIONS = {
            {-150.0, 35.0}, {-75.0, 20.0}, {0.0, 55.0}, {85.0, 30.0}, {160.0, 15.0}
    };
    private static final double[][] DEEP_SKY_POSITIONS = {
            {-170.0, 15.0}, {-110.0, 35.0}, {-45.0, 25.0},
            {30.0, 55.0}, {100.0, 20.0}, {160.0, 45.0}
    };
    private static final int[] STAR_COLORS = {
            0xFFF4E8D0, 0xFFE4EDFF, 0xFFFFDDB0, 0xFFFFFFFF, 0xFFFFE6C7
    };
    private static final int[] PLANET_COLORS = {
            0xFFE06B50, 0xFFE7C18A, 0xFFD8C59A, 0xFFF1D8A0, 0xFFAAB9C4, 0xFFD8E0EA
    };
    private static final int[] DEEP_COLORS = {
            0xFFFFB77A, 0xFFB88CDA, 0xFF9FC6E8, 0xFFB8CBE8, 0xFF78B7D8, 0xFFFFD98A
    };
    private static final double[] BACKGROUND_AZIMUTH = new double[280];
    private static final double[] BACKGROUND_ELEVATION = new double[280];
    private static final float[] BACKGROUND_BRIGHTNESS = new float[280];
    private static boolean initialized;

    private CelestialSkyRenderer() {}

    public static void initialize() {
        if (initialized) return;
        initialized = true;
        Random random = new Random(0x46524F4E54494552L);
        for (int i = 0; i < BACKGROUND_AZIMUTH.length; i++) {
            BACKGROUND_AZIMUTH[i] = random.nextDouble() * 360.0 - 180.0;
            BACKGROUND_ELEVATION[i] = random.nextDouble() * 178.0 - 89.0;
            BACKGROUND_BRIGHTNESS[i] = 0.28f + random.nextFloat() * 0.72f;
        }
        WorldRenderEvents.AFTER_ENTITIES.register(CelestialSkyRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        if (context.world() == null || context.camera() == null || !context.camera().isReady()) return;
        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();
        if (matrices == null || consumers == null) return;

        long dayTime = context.world().getTimeOfDay() % 24000L;
        float night = smoothstep(12000.0f, 13200.0f, dayTime)
                * (1.0f - smoothstep(22800.0f, 24000.0f, dayTime));
        if (night <= 0.005f) return;
        // Weather is a real observation constraint: storms wash out faint objects,
        // while ordinary rain reduces contrast without hiding the entire sky.
        float weatherVisibility = context.world().isThundering() ? 0.18f
                : context.world().isRaining() ? 0.48f : 1.0f;
        night *= weatherVisibility;

        Quaternionf cameraRotation = new Quaternionf(context.camera().getRotation());
        Vector3f right = new Vector3f(1.0f, 0.0f, 0.0f).rotate(cameraRotation);
        Vector3f up = new Vector3f(0.0f, 1.0f, 0.0f).rotate(cameraRotation);
        Matrix4f positionMatrix = new Matrix4f(matrices.peek().getPositionMatrix());
        VertexConsumer quads = consumers.getBuffer(RenderLayer.getDebugQuads());

        for (int i = 0; i < BACKGROUND_AZIMUTH.length; i++) {
            float twinkle = 0.82f + 0.18f * (float) Math.sin(context.world().getTime() * 0.045 + i * 1.71);
            int alpha = (int) (night * BACKGROUND_BRIGHTNESS[i] * twinkle * 220.0f);
            if (alpha < 12) continue;
            Vector3f direction = direction(BACKGROUND_AZIMUTH[i], BACKGROUND_ELEVATION[i]);
            float size = BACKGROUND_BRIGHTNESS[i] > 0.88f ? 0.34f : 0.19f;
            int color = withAlpha(0xFFEAF2FF, alpha);
            drawBillboard(quads, positionMatrix, direction.mul((float) SKY_RADIUS), right, up, size, color);
            if (BACKGROUND_BRIGHTNESS[i] > 0.94f) {
                drawBillboard(quads, positionMatrix, direction.mul((float) SKY_RADIUS), right, up,
                        size * 2.2f, withAlpha(0xFFBFDFFF, alpha / 3));
            }
        }

        for (int i = 0; i < STAR_POSITIONS.length; i++) {
            Vector3f direction = direction(STAR_POSITIONS[i][0], STAR_POSITIONS[i][1]);
            float size = i == 0 || i == 2 || i == 3 ? 0.95f : 0.55f;
            drawBillboard(quads, positionMatrix, direction.mul((float) SKY_RADIUS), right, up,
                    size * 2.1f, withAlpha(STAR_COLORS[i % STAR_COLORS.length], (int) (night * 70)));
            drawBillboard(quads, positionMatrix, direction.mul((float) SKY_RADIUS), right, up,
                    size, withAlpha(STAR_COLORS[i % STAR_COLORS.length], (int) (night * 255)));
        }

        for (int i = 0; i < PLANET_POSITIONS.length; i++) {
            Vector3f direction = direction(PLANET_POSITIONS[i][0], PLANET_POSITIONS[i][1]);
            Vector3f center = direction.mul((float) SKY_RADIUS);
            float size = i == 1 || i == 2 ? 1.8f : 1.25f;
            drawBillboard(quads, positionMatrix, center, right, up, size * 2.6f,
                    withAlpha(PLANET_COLORS[i], (int) (night * 45)));
            drawBillboard(quads, positionMatrix, center, right, up, size,
                    withAlpha(PLANET_COLORS[i], (int) (night * 255)));
            if (i == 2) {
                drawBillboard(quads, positionMatrix, center, right, up, size * 2.5f,
                        withAlpha(0xFFE8D6A5, (int) (night * 190)));
            }
        }

        for (int i = 0; i < DEEP_SKY_POSITIONS.length; i++) {
            Vector3f direction = direction(DEEP_SKY_POSITIONS[i][0], DEEP_SKY_POSITIONS[i][1]);
            Vector3f center = direction.mul((float) SKY_RADIUS);
            float size = i == 0 ? 2.0f : i == 5 ? 1.2f : 3.2f;
            drawBillboard(quads, positionMatrix, center, right, up, size * 2.2f,
                    withAlpha(DEEP_COLORS[i], (int) (night * 22)));
            drawBillboard(quads, positionMatrix, center, right, up, size,
                    withAlpha(DEEP_COLORS[i], (int) (night * 70)));
            drawBillboard(quads, positionMatrix, center, right, up, size * 0.28f,
                    withAlpha(DEEP_COLORS[i], (int) (night * 125)));
        }
    }

    static Vector3f direction(double azimuthDegrees, double elevationDegrees) {
        double azimuth = Math.toRadians(azimuthDegrees);
        double elevation = Math.toRadians(elevationDegrees);
        float x = (float) (Math.sin(azimuth) * Math.cos(elevation));
        float y = (float) Math.sin(elevation);
        float z = (float) (Math.cos(azimuth) * Math.cos(elevation));
        // Catalog coordinates are fixed world-space sky directions. Rotating them
        // through the celestial clock pushed them below the horizon at night.
        return new Vector3f(x, y, z).normalize();
    }

    private static void drawBillboard(VertexConsumer consumer, Matrix4f matrix,
                                      Vector3f center, Vector3f right, Vector3f up,
                                      float halfSize, int color) {
        Vector3f r = new Vector3f(right).mul(halfSize);
        Vector3f u = new Vector3f(up).mul(halfSize);
        Vector3f a = new Vector3f(center).sub(r).sub(u);
        Vector3f b = new Vector3f(center).add(r).sub(u);
        Vector3f c = new Vector3f(center).add(r).add(u);
        Vector3f d = new Vector3f(center).sub(r).add(u);
        int red = (color >> 16) & 255;
        int green = (color >> 8) & 255;
        int blue = color & 255;
        int alpha = (color >>> 24) & 255;
        vertex(consumer, matrix, a, red, green, blue, alpha);
        vertex(consumer, matrix, b, red, green, blue, alpha);
        vertex(consumer, matrix, c, red, green, blue, alpha);
        vertex(consumer, matrix, d, red, green, blue, alpha);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, Vector3f point,
                               int red, int green, int blue, int alpha) {
        consumer.vertex(matrix, point.x, point.y, point.z)
                .color(red, green, blue, alpha).next();
    }

    private static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
    }

    private static float smoothstep(float edge0, float edge1, float value) {
        float t = Math.max(0.0f, Math.min(1.0f, (value - edge0) / (edge1 - edge0)));
        return t * t * (3.0f - 2.0f * t);
    }
}
