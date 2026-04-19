package thunder.hack.features.hud.impl;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import thunder.hack.core.Managers;
import thunder.hack.features.hud.HudElement;
import thunder.hack.gui.font.FontRenderers;
import thunder.hack.setting.Setting;
import thunder.hack.setting.impl.ColorSetting;
import thunder.hack.utility.render.Render2DEngine;
import thunder.hack.utility.render.Render3DEngine;

import java.awt.*;

public class RenderArrows extends HudElement {

    private final Setting<Float>        size      = new Setting<>("Size",      18f, 6f, 40f);
    private final Setting<Float>        dist      = new Setting<>("Distance",  80f, 20f, 300f);
    private final Setting<Boolean>      names     = new Setting<>("Names",     true);
    private final Setting<Boolean>      glow      = new Setting<>("Glow",      true);
    private final Setting<ColorSetting> color     = new Setting<>("Color",     new ColorSetting(new Color(255, 80, 80, 220)));
    private final Setting<ColorSetting> friendCol = new Setting<>("FriendColor", new ColorSetting(new Color(80, 220, 100, 220)));

    public RenderArrows() {
        super("RenderArrows", 0, 0);
    }

    @Override
    public void onRender2D(DrawContext context) {
        super.onRender2D(context);
        if (fullNullCheck() || mc.world == null) return;

        float sw = mc.getWindow().getScaledWidth();
        float sh = mc.getWindow().getScaledHeight();
        float cx = sw / 2f;
        float cy = sh / 2f;
        float radius = dist.getValue();
        float arrowSize = size.getValue();

        for (PlayerEntity player : Managers.ASYNC.getAsyncPlayers()) {
            if (player == mc.player) continue;

            // world pos (center of player)
            Vec3d worldPos = new Vec3d(
                    player.lastX + (player.getX() - player.lastX) * Render3DEngine.getTickDelta(),
                    player.lastY + (player.getY() - player.lastY) * Render3DEngine.getTickDelta() + 0.9,
                    player.lastZ + (player.getZ() - player.lastZ) * Render3DEngine.getTickDelta()
            );

            Vec3d screen = Render3DEngine.worldSpaceToScreenSpace(worldPos);
            boolean onScreen = screen.z >= 0 && screen.z <= 1
                    && screen.x >= 0 && screen.x <= sw
                    && screen.y >= 0 && screen.y <= sh;

            // direction vector from center to player (screen or world-based)
            float dx, dy;
            if (onScreen) {
                dx = (float)(screen.x - cx);
                dy = (float)(screen.y - cy);
            } else {
                // Use yaw/pitch angle as fallback direction
                double camYaw   = Math.toRadians(mc.gameRenderer.getCamera().getYaw());
                double targetYaw = Math.toDegrees(Math.atan2(
                        player.getX() - mc.player.getX(),
                        player.getZ() - mc.player.getZ()));
                double relYaw = Math.toRadians(targetYaw - mc.gameRenderer.getCamera().getYaw() + 180);
                dx = (float) Math.sin(relYaw);
                dy = 0;
                // normalise to a direction on screen using yaw
                float ang = (float)(targetYaw - mc.gameRenderer.getCamera().getYaw() + 180);
                double r  = Math.toRadians(ang);
                dx = (float) Math.sin(r);
                dy = (float)-Math.cos(r) * 0.5f;
            }

            // normalise
            float len = (float) Math.sqrt(dx * dx + dy * dy);
            if (len < 0.001f) continue;
            dx /= len;
            dy /= len;

            // arrow tip position (on circle of radius around center)
            float tipX = cx + dx * radius;
            float tipY = cy + dy * radius;

            // angle for rotation (tip points outward = toward player)
            float angle = (float) Math.toDegrees(Math.atan2(dy, dx)) + 90f;

            Color arrowColor = Managers.FRIEND.isFriend(player)
                    ? friendCol.getValue().getColorObject()
                    : color.getValue().getColorObject();

            // glow shadow
            if (glow.getValue()) {
                Render2DEngine.drawBlurredShadow(new net.minecraft.client.util.math.MatrixStack(),
                        tipX - arrowSize, tipY - arrowSize,
                        arrowSize * 2, arrowSize * 2, 8,
                        Render2DEngine.injectAlpha(arrowColor, 120));
            }

            // draw rotated arrow
            new net.minecraft.client.util.math.MatrixStack().push();
            new net.minecraft.client.util.math.MatrixStack().translate(tipX, tipY, 0);
            new net.minecraft.client.util.math.MatrixStack().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angle));
            new net.minecraft.client.util.math.MatrixStack().translate(-tipX, -tipY, 0);

            drawArrowShape(new net.minecraft.client.util.math.MatrixStack(), tipX, tipY, arrowSize, arrowColor);

            new net.minecraft.client.util.math.MatrixStack().pop();

            // player name tag
            if (names.getValue()) {
                String name = player.getName().getString();
                float nameW  = FontRenderers.sf_medium_mini.getStringWidth(name);
                float nameX  = tipX + dx * (arrowSize + 4) - nameW / 2f;
                float nameY  = tipY + dy * (arrowSize + 4) - 4;
                // clamp to screen
                nameX = Math.max(2, Math.min(sw - nameW - 2, nameX));
                nameY = Math.max(2, Math.min(sh - 10,        nameY));

                Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), nameX - 3, nameY - 1, nameW + 6, 11, 3f,
                        new Color(12, 8, 20, 180));
                FontRenderers.sf_medium_mini.drawString(new net.minecraft.client.util.math.MatrixStack(), name, nameX, nameY,
                        arrowColor.getRGB());

                // distance label
                double dst = mc.player.distanceTo(player);
                String dstStr = (int) dst + "m";
                float dstW = FontRenderers.sf_medium_mini.getStringWidth(dstStr);
                float dstX = tipX + dx * (arrowSize + 4) - dstW / 2f;
                float dstY = nameY + 11;
                dstX = Math.max(2, Math.min(sw - dstW - 2, dstX));
                dstY = Math.max(2, Math.min(sh - 10,        dstY));
                FontRenderers.sf_medium_mini.drawString(new net.minecraft.client.util.math.MatrixStack(), dstStr, dstX, dstY,
                        new Color(160, 145, 185).getRGB());
            }
        }
    }

    private void drawArrowShape(MatrixStack ms, float cx, float cy, float s, Color c) {
        // Triangle arrowhead pointing up (before rotation)
        float r = c.getRed() / 255f, g = c.getGreen() / 255f, b = c.getBlue() / 255f, a = c.getAlpha() / 255f;
        float darkA = 0.7f;

        //com.mojang.blaze3d.systems.RenderSystem.setShader(net.minecraft.client.render.GameRenderer::getPositionColorProgram);
        //com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        //com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        Render2DEngine.setupRender();

        net.minecraft.client.render.BufferBuilder bb = net.minecraft.client.render.Tessellator.getInstance()
                .begin(net.minecraft.client.render.VertexFormat.DrawMode.TRIANGLES,
                        net.minecraft.client.render.VertexFormats.POSITION_COLOR);
        org.joml.Matrix4f mat = ms.peek().getPositionMatrix();

        // main triangle
        bb.vertex(mat, cx,          cy - s * 0.6f,  0).color(r,   g,   b,   a);
        bb.vertex(mat, cx - s * 0.5f, cy + s * 0.4f, 0).color(r*darkA, g*darkA, b*darkA, a);
        bb.vertex(mat, cx + s * 0.5f, cy + s * 0.4f, 0).color(r*darkA, g*darkA, b*darkA, a);

        // small notch at base (arrow tail)
        bb.vertex(mat, cx - s * 0.25f, cy + s * 0.4f, 0).color(r*darkA, g*darkA, b*darkA, a);
        bb.vertex(mat, cx,             cy + s * 0.7f,  0).color(r, g, b, a);
        bb.vertex(mat, cx + s * 0.25f, cy + s * 0.4f, 0).color(r*darkA, g*darkA, b*darkA, a);

        Render2DEngine.endBuilding(bb);
        Render2DEngine.endRender();
    }
}
