package thunder.hack.gui.thundergui.components;

import net.minecraft.client.util.math.MatrixStack;
import thunder.hack.core.manager.client.ModuleManager;
import thunder.hack.features.modules.Module;
import thunder.hack.features.modules.client.ColorGui;
import thunder.hack.features.modules.client.ThunderHackGui;
import thunder.hack.gui.font.FontRenderers;
import thunder.hack.gui.thundergui.ThunderGui;
import thunder.hack.utility.render.Render2DEngine;

import java.awt.*;

import static thunder.hack.utility.render.animation.AnimationUtility.fast;

public class CategoryPlate {

    private final Module.Category cat;
    private int posX;
    private int posY;
    private float hoverAnim = 0f;

    public CategoryPlate(Module.Category cat, int posX, int posY) {
        this.cat = cat;
        this.posX = posX;
        this.posY = posY;
    }

    public void render(MatrixStack stack, int mx, int my) {
        boolean hovered  = isHovered(mx, my);
        boolean selected = ThunderGui.getInstance().current_category == cat
                || ThunderGui.getInstance().new_category == cat;

        hoverAnim = fast(hoverAnim, hovered ? 1f : 0f, 15f);

        int w = ThunderGui.CATS_W;
        int h = ThunderGui.CAT_H;

        // Row background
        if (selected) {
            Render2DEngine.drawRect(stack, posX, posY, w, h, ThunderGui.C_HOVER);
            // Left accent bar
            Render2DEngine.drawRect(stack, posX, posY, 3, h,
                    ColorGui.accentColor.getValue().getColorObject());
        } else if (hoverAnim > 0.05f) {
            Color hc = new Color(28, 22, 42, (int)(hoverAnim * 160));
            Render2DEngine.drawRect(stack, posX, posY, w, h, hc);
        }

        // Dot indicator
        Color dotColor = selected
                ? ColorGui.accentColor.getValue().getColorObject()
                : new Color(60, 54, 80, 255);
        Render2DEngine.drawRound(stack, posX + 12, posY + h / 2f - 3, 6, 6, 3f, dotColor);

        // Category name
        FontRenderers.sf_medium.drawString(stack, cat.getName(),
                posX + 26, posY + h / 2f - 4,
                selected ? ThunderGui.C_TXT.getRGB() : ThunderGui.C_TXT3.getRGB());
    }

    public void movePosition(float dx, float dy) { posX += dx; posY += dy; }

    public void mouseClicked(int mx, int my, int button) {
        if (isHovered(mx, my)) {
            ThunderGui gui = ThunderGui.getInstance();
            gui.new_category = cat;
            if (gui.current_category == null) {
                gui.current_category = Module.Category.HUD;
                gui.new_category = cat;
            }
            ThunderGui.currentMode = ThunderGui.CurrentMode.Modules;
        }
    }

    private boolean isHovered(int mx, int my) {
        return mx >= posX && mx < posX + ThunderGui.CATS_W
                && my >= posY && my < posY + ThunderGui.CAT_H;
    }

    public Module.Category getCategory() { return cat; }
    public int getPosY() { return posY; }
}
