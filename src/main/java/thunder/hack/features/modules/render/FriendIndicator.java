package thunder.hack.features.modules.render;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector4d;
import thunder.hack.core.Managers;
import thunder.hack.gui.font.FontRenderers;
import thunder.hack.features.modules.Module;
import thunder.hack.setting.Setting;
import thunder.hack.setting.impl.ColorSetting;
import thunder.hack.utility.render.Render2DEngine;
import thunder.hack.utility.render.Render3DEngine;

import java.awt.*;

public class FriendIndicator extends Module {
    public FriendIndicator() {
        super("FriendIndicator", Category.RENDER);
    }

    private final Setting<Mode> mode       = new Setting<>("Mode", Mode.Both);
    private final Setting<ColorSetting> color = new Setting<>("Color", new ColorSetting(new Color(0x40FF60)));
    private final Setting<Float> iconHeight = new Setting<>("IconHeight", 0.5f, 0f, 2f, v -> mode.getValue() != Mode.Highlight);

    private enum Mode { Indicator, Highlight, Both }

    @Override
    public void onRender2D(DrawContext context) {
        if (mc.world == null || mc.player == null) return;
        if (mode.getValue() == Mode.Highlight) return;

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player) continue;
            if (!Managers.FRIEND.isFriend(player)) continue;

            double tx = Render2DEngine.interpolate(player.lastX, player.getX(), Render3DEngine.getTickDelta());
            double ty = Render2DEngine.interpolate(player.lastY, player.getY(), Render3DEngine.getTickDelta());
            double tz = Render2DEngine.interpolate(player.lastZ, player.getZ(), Render3DEngine.getTickDelta());

            Vec3d world = new Vec3d(tx, ty + player.getHeight() + iconHeight.getValue(), tz);
            Vec3d screen = Render3DEngine.worldSpaceToScreenSpace(world);

            if (screen.z <= 0 || screen.z >= 1) continue;

            float sx = (float) screen.x;
            float sy = (float) screen.y;

            Color col = color.getValue().getColorObject();
            // Draw diamond icon (◆) above head
            FontRenderers.sf_bold.drawCenteredString(new net.minecraft.client.util.math.MatrixStack(), "◆", sx, sy - 5, col.getRGB());
        }
    }

    @Override
    public void onRender3D(net.minecraft.client.util.math.MatrixStack stack) {
        if (mc.world == null || mc.player == null) return;
        if (mode.getValue() == Mode.Indicator) return;

        Color col = color.getValue().getColorObject();
        Color fillCol = new Color(col.getRed(), col.getGreen(), col.getBlue(), 30);
        Color outlineCol = new Color(col.getRed(), col.getGreen(), col.getBlue(), 180);

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player) continue;
            if (!Managers.FRIEND.isFriend(player)) continue;

            Box box = player.getBoundingBox();
            Render3DEngine.drawFilledBox(stack, box, fillCol);
            Render3DEngine.drawBoxOutline(box, outlineCol, 1.2f);
        }
    }
}
