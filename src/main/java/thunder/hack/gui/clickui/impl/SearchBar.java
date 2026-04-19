package thunder.hack.gui.clickui.impl;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.StringHelper;
import org.lwjgl.glfw.GLFW;
import thunder.hack.ThunderHack;
import thunder.hack.gui.clickui.AbstractButton;
import thunder.hack.gui.clickui.ClickGUI;
import thunder.hack.gui.font.FontRenderers;
import thunder.hack.utility.render.Render2DEngine;

import java.awt.*;

import static thunder.hack.features.modules.Module.mc;

public class SearchBar extends AbstractButton {
    public static String moduleName = "";
    public static boolean listening;

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        boolean hovered = Render2DEngine.isHovered(mouseX, mouseY, x, y, width, height);

        // Tło - niebieskie gdy aktywny
        if (listening) {
            Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), x + 4, y + 1f, width - 8, height - 2, new Color(20, 40, 80, 200));
            Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), x + 4, y + height - 2, width - 8, 1, new Color(80, 140, 255));
        } else if (hovered) {
            Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), x + 4, y + 1f, width - 8, height - 2, new Color(35, 35, 50, 180));
            Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), x + 4, y + height - 2, width - 8, 1, new Color(80, 140, 255, 120));
        } else {
            Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), x + 4, y + 1f, width - 8, height - 2, new Color(30, 30, 40, 130));
            Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), x + 4, y + height - 2, width - 8, 1, new Color(60, 60, 80));
        }

        // Placeholder lub tekst z kursorem
        if (!listening) {
            FontRenderers.sf_medium.drawString(new net.minecraft.client.util.math.MatrixStack(), "Szukaj...", x + 7f, y + height / 2f - 3, new Color(120, 120, 140).getRGB());
        } else {
            float textY = y + height / 2f - 3;
            FontRenderers.sf_medium.drawString(new net.minecraft.client.util.math.MatrixStack(), moduleName, x + 7f, textY, new Color(200, 220, 255).getRGB());
            // Migający kursor |
            boolean cursorVisible = mc.player == null || ((System.currentTimeMillis() / 500) % 2 == 0);
            if (cursorVisible) {
                float cursorX = x + 7f + FontRenderers.sf_medium.getStringWidth(moduleName);
                FontRenderers.sf_medium.drawString(new net.minecraft.client.util.math.MatrixStack(), "|", cursorX, textY, new Color(80, 140, 255).getRGB());
            }
        }

        if (hovered) {
            if (GLFW.glfwGetPlatform() != GLFW.GLFW_PLATFORM_WAYLAND) {
                GLFW.glfwSetCursor(mc.getWindow().getHandle(),
                        GLFW.glfwCreateStandardCursor(GLFW.GLFW_IBEAM_CURSOR));
            }
            ClickGUI.anyHovered = true;
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        boolean isHovered = Render2DEngine.isHovered(mouseX, mouseY, x, y, width, height);

        if (isHovered) listening = true;
        else {
            moduleName = "";
            listening = false;
        }

        if (listening) ThunderHack.currentKeyListener = ThunderHack.KeyListening.Search;
    }

    @Override
    public void charTyped(char key, int keyCode) {
        if (StringHelper.isValidChar(key) && listening) {
            moduleName = moduleName + key;
        }
    }

    @Override
    public void keyTyped(int keyCode) {
        super.keyTyped(keyCode);

        if (keyCode == GLFW.GLFW_KEY_F && (InputUtil.isKeyPressed(mc.getWindow(), GLFW.GLFW_KEY_LEFT_CONTROL) || InputUtil.isKeyPressed(mc.getWindow(), GLFW.GLFW_KEY_RIGHT_CONTROL))) {
            listening = !listening;
            ThunderHack.currentKeyListener = ThunderHack.KeyListening.Search;
            return;
        }

        if (ThunderHack.currentKeyListener != ThunderHack.KeyListening.Search)
            return;

        if (listening) {
            switch (keyCode) {
                case GLFW.GLFW_KEY_ESCAPE, GLFW.GLFW_KEY_ENTER -> {
                    listening = false;
                    moduleName = "";
                }
                case GLFW.GLFW_KEY_BACKSPACE -> moduleName = SliderElement.removeLastChar(moduleName);
                case GLFW.GLFW_KEY_SPACE -> moduleName = moduleName + " ";
            }
        }
    }
}