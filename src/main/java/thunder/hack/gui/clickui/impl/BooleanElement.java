package thunder.hack.gui.clickui.impl;

import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import thunder.hack.core.Managers;
import thunder.hack.features.modules.client.HudEditor;
import thunder.hack.gui.clickui.AbstractElement;
import thunder.hack.gui.clickui.ClickGUI;
import thunder.hack.gui.font.FontRenderers;
import thunder.hack.setting.Setting;
import thunder.hack.utility.render.Render2DEngine;

import java.awt.*;

import static thunder.hack.core.manager.IManager.mc;
import static thunder.hack.utility.render.animation.AnimationUtility.fast;

public class BooleanElement extends AbstractElement {
    public BooleanElement(Setting setting) {
        super(setting);
    }

    float animation = 0f;
    float animation2 = 0f;

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        boolean isEnabled = (boolean) setting.getValue();

        // Toggle background with gradient
        Color bgColor = isEnabled ? new Color(100, 60, 200) : new Color(45, 45, 60);
        Color activeBg = new Color(84, 0, 252);
        Color inactiveBg = new Color(35, 35, 50);

        Render2DEngine.draw2DGradientRect(new net.minecraft.client.util.math.MatrixStack(), x + width - 21, y + height / 2 - 4, x + width - 6, y + height / 2 + 4,
            Render2DEngine.applyOpacity(isEnabled ? activeBg : inactiveBg, 0.7f),
            Render2DEngine.applyOpacity(isEnabled ? new Color(62, 115, 161) : new Color(40, 40, 55), 0.7f),
            Render2DEngine.applyOpacity(isEnabled ? activeBg : inactiveBg, 0.7f),
            Render2DEngine.applyOpacity(isEnabled ? new Color(101, 137, 170) : new Color(40, 40, 55), 0.7f));

        animation = fast(animation, isEnabled ? 1 : 0, 20f);
        animation2 = fast(animation2, isEnabled ? 1 : 0, 8f);

        // Animated thumb with glow
        float thumbX = x + width - 20 + 7f * animation;
        if (Render2DEngine.isHovered(mouseX, mouseY, x + width - 21, y + height / 2 - 4, 15, 8)) {
            Render2DEngine.drawBlurredShadow(new net.minecraft.client.util.math.MatrixStack(), (int)(thumbX - 3), (int)(y + height / 2 - 6), 9, 10, 8,
                Render2DEngine.applyOpacity(activeBg, 0.5f));
        }

        Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), thumbX, y + height / 2 - 3, 6, 6, 1, new Color(-1));
        Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), x + width - 20 + 7f * animation2, y + height / 2 - 3, 6, 6, 1, new Color(-1));

        if (7f * animation > 4) {
            FontRenderers.sf_bold_mini.drawString(new net.minecraft.client.util.math.MatrixStack(), "v", x + width - 19f, y + height / 2 - 2f, new Color(-1).getRGB());
        } else {
            FontRenderers.sf_bold_mini.drawString(new net.minecraft.client.util.math.MatrixStack(), "x", x + width - 12f, y + height / 2 - 2f, new Color(-1).getRGB());
        }

        if (Render2DEngine.isHovered(mouseX, mouseY, x + width - 21, y + height / 2 - 4, 15, 8)) {
            if (GLFW.glfwGetPlatform() != GLFW.GLFW_PLATFORM_WAYLAND) {
                GLFW.glfwSetCursor(mc.getWindow().getHandle(),
                        GLFW.glfwCreateStandardCursor(GLFW.GLFW_HAND_CURSOR));
            }
            ClickGUI.anyHovered = true;
        }

        FontRenderers.sf_medium_mini.drawString(new net.minecraft.client.util.math.MatrixStack(), setting.getName(), (setting.group != null ? 2f : 0f) + (x + 6), (y + height / 2 - 3) + 2, new Color(-1).getRGB());
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) {
        if (hovered && button == 0) {
            setting.setValue(!((Boolean) setting.getValue()));
            Managers.SOUND.playBoolean();
        }

        super.mouseClicked(mouseX, mouseY, button);
    }
}