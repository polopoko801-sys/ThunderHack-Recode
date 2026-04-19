package thunder.hack.gui.thundergui.components;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import thunder.hack.features.cmd.Command;
import thunder.hack.features.modules.Module;
import thunder.hack.features.modules.client.HudEditor;
import thunder.hack.features.modules.client.ColorGui;
import thunder.hack.features.modules.client.ThunderHackGui;
import thunder.hack.gui.font.FontRenderers;
import thunder.hack.gui.thundergui.ThunderGui;
import thunder.hack.setting.Setting;
import thunder.hack.setting.impl.Bind;
import thunder.hack.utility.render.Render2DEngine;

import java.awt.*;
import java.util.Objects;

import static thunder.hack.features.modules.Module.mc;

public class ModulePlate {

    private final Module module;
    private int posX;
    private int posY;
    private int progress;
    private int fade;
    private final int index;
    private float hoverAnim = 0f;
    private boolean listening_bind = false;
    private boolean holdbind = false;

    // kept but unused in new scroll impl
    float scroll_animation = 0f;
    private float scrollPosY;
    private int prevPosY;

    public ModulePlate(Module module, int posX, int posY, int index) {
        this.module = module;
        this.posX = posX;
        this.posY = posY;
        this.fade = 0;
        this.index = index * 5;
        this.scrollPosY = posY;
    }

    public void render(MatrixStack stack, int mx, int my) {
        if (posY > ThunderGui.getInstance().main_posY + ThunderGui.getInstance().main_height
                || posY + ThunderGui.MOD_H < ThunderGui.getInstance().main_posY) return;

        int w = ThunderGui.MODS_W - 2;
        int h = ThunderGui.MOD_H;
        boolean hovered  = isHovered(mx, my);
        boolean selected = ThunderGui.selected_plate == this;

        hoverAnim = thunder.hack.utility.render.animation.AnimationUtility.fast(hoverAnim, hovered ? 1f : 0f, 15f);

        // Highlight wyszukiwania (miga przez 1 sekundę)
        long timeSinceHighlight = System.currentTimeMillis() - ThunderGui.searchHighlightTime;
        boolean isSearchMatch = module.getName().equals(ThunderGui.searchHighlightModule)
                && timeSinceHighlight < 1000;
        if (isSearchMatch) {
            float pulse = 1f - (timeSinceHighlight / 1000f);
            int alpha = (int)(pulse * 120);
            Render2DEngine.drawRect(stack, posX, posY, w, h, new Color(80, 140, 255, alpha));
            Render2DEngine.drawRect(stack, posX, posY, 3, h, new Color(80, 140, 255));
        }

        // Row background
        if (selected) {
            Render2DEngine.drawRect(stack, posX, posY, w, h, ThunderGui.C_ITEM);
            // Left accent bar for selected module
            Render2DEngine.drawRect(stack, posX, posY, 3, h,
                    ColorGui.accentColor.getValue().getColorObject());
        } else if (hoverAnim > 0.05f && !isSearchMatch) {
            Color hc = new Color(20, 16, 30, (int)(hoverAnim * 130));
            Render2DEngine.drawRect(stack, posX, posY, w, h, hc);
        }

        // Bottom separator line
        Render2DEngine.drawRect(stack, posX, posY + h - 1, w, 1, ThunderGui.C_SEP);

        // Module name
        int nameColor = module.isOn()
                ? ThunderGui.C_TXT.getRGB()
                : ThunderGui.C_TXT3.getRGB();
        String moduleName = module.getName();
        FontRenderers.sf_medium.drawString(stack, moduleName,
                posX + 10, posY + 8, Render2DEngine.applyOpacity(nameColor, getFade()));

        // First visible enum setting value shown next to module name
        String modeText = null;
        for (Setting<?> s : module.getSettings()) {
            if (s.getValue() != null && s.getValue().getClass().isEnum() && s.isVisible()) {
                modeText = s.getValue().toString();
                break;
            }
        }
        if (modeText != null) {
            float nameW = FontRenderers.sf_medium.getStringWidth(moduleName);
            FontRenderers.sf_medium_mini.drawString(stack, modeText,
                    posX + 10 + nameW + 5, posY + 11,
                    Render2DEngine.applyOpacity(ThunderGui.C_TXT2.getRGB(), getFade()));
        }

        // Module description (small gray)
        if (module.getDescription() != null) {
            String desc = net.minecraft.client.resource.language.I18n.translate(module.getDescription());
            // truncate if too long
            while (desc.length() > 1 && FontRenderers.sf_medium_mini.getStringWidth(desc) > w - 50) {
                desc = desc.substring(0, desc.length() - 1);
            }
            FontRenderers.sf_medium_mini.drawString(stack, desc,
                    posX + 10, posY + 22,
                    Render2DEngine.applyOpacity(ThunderGui.C_TXT2.getRGB(), getFade()));
        }

        // On/off indicator (right side) — hidden for ColorGui (always-on module)
        if (!(module instanceof ColorGui)) {
            if (module.isOn()) {
                Color c1 = Render2DEngine.applyOpacity(ColorGui.accentColor.getValue().getColorObject(), getFade());
                Color c2 = Render2DEngine.applyOpacity(ColorGui.accentColor.getValue().getColorObject(), getFade());
                Render2DEngine.drawGradientRound(stack, posX + w - 28, posY + h / 2f - 5, 20, 10, 5f, c1, c2, c1, c2);
            } else {
                Render2DEngine.drawRound(stack, posX + w - 28, posY + h / 2f - 5, 20, 10, 5f,
                        Render2DEngine.applyOpacity(new Color(35, 28, 52, 255), getFade()));
            }
        }

        // Bind pill
        if (listening_bind) {
            float lw = FontRenderers.sf_medium_mini.getStringWidth("bind...") + 8;
            float lx = posX + w - 32 - lw;
            float ly = posY + h / 2f - 7;
            Render2DEngine.drawRound(stack, lx, ly, lw, 13, 3f,
                    Render2DEngine.applyOpacity(new Color(50, 40, 70, 200), getFade()));
            FontRenderers.sf_medium_mini.drawString(stack, "bind...",
                    lx + 4, ly + 3,
                    Render2DEngine.applyOpacity(new Color(0xE0C0FF), getFade()).getRGB());
        } else if (!Objects.equals(module.getBind().getBind(), "None")) {
            String sbind = formatBind(module.getBind().getBind());
            float bw = FontRenderers.sf_medium_mini.getStringWidth(sbind) + 8;
            float bx = posX + w - 32 - bw;
            float by = posY + h / 2f - 7;
            // pill background — brighter when on, darker when off
            Color pillBg = module.isOn()
                    ? Render2DEngine.applyOpacity(new Color(60, 46, 90, 210), getFade())
                    : Render2DEngine.applyOpacity(new Color(28, 22, 42, 180), getFade());
            Color pillTxt = module.isOn()
                    ? Render2DEngine.applyOpacity(new Color(200, 170, 255, 230), getFade())
                    : Render2DEngine.applyOpacity(new Color(90, 80, 110, 200), getFade());
            Render2DEngine.drawRound(stack, bx, by, bw, 13, 3f, pillBg);
            // top border highlight
            Render2DEngine.drawRect(stack, bx + 2, by, bw - 4, 1,
                    module.isOn()
                            ? Render2DEngine.applyOpacity(new Color(130, 100, 180, 120), getFade())
                            : Render2DEngine.applyOpacity(new Color(60, 50, 80, 80), getFade()));
            FontRenderers.sf_medium_mini.drawString(stack, sbind, bx + 4, by + 3, pillTxt.getRGB());
        }
    }

    private String formatBind(String bind) {
        return switch (bind) {
            case "LEFT_CONTROL" -> "LCtrl";
            case "RIGHT_CONTROL" -> "RCtrl";
            case "LEFT_SHIFT" -> "LShift";
            case "RIGHT_SHIFT" -> "RShift";
            case "LEFT_ALT" -> "LAlt";
            case "RIGHT_ALT" -> "RAlt";
            default -> bind;
        };
    }

    private float getFade() { return Math.min(1f, fade / (float)(5 + index)); }

    public void onTick() {
        if (progress > 4) progress = 0;
        progress++;
        if (fade < 10 + index) fade++;
    }

    private boolean isHovered(int mx, int my) {
        return mx >= posX && mx < posX + ThunderGui.MODS_W - 2
                && my >= posY && my < posY + ThunderGui.MOD_H;
    }

    public void movePosition(float dx, float dy) {
        posX += (int) dx;
        posY += (int) dy;
        scrollPosY = posY;
    }

    public void scrollElement(float deltaY) {
        posY += (int) deltaY;
        scrollPosY = posY;
        prevPosY = posY;
    }

    public void mouseClicked(int mx, int my, int button) {
        if (posY > ThunderGui.getInstance().main_posY + ThunderGui.getInstance().main_height
                || posY + ThunderGui.MOD_H < ThunderGui.getInstance().main_posY) return;

        if (listening_bind) {
            if (isHovered(mx, my)) {
                module.setBind(button, true, holdbind);
                Command.sendMessage(module.getName() + " bind -> " + module.getBind().getBind());
                listening_bind = false;
            }
            return;
        }

        if (isHovered(mx, my)) {
            switch (button) {
                case 0 -> {
                    if (module instanceof ColorGui) {
                        ThunderGui.selected_plate = (ThunderGui.selected_plate == this) ? null : this;
                    } else {
                        if (module instanceof HudEditor) HudEditor.skipGuiOnEnable = true;
                        module.toggle();
                    }
                }
                case 1 -> ThunderGui.selected_plate = (ThunderGui.selected_plate == this) ? null : this;
                case 2 -> listening_bind = !listening_bind;
            }
        }
    }

    public void keyTyped(String typedChar, int keyCode) {
        if (listening_bind) {
            Bind bind = new Bind(keyCode, false, holdbind);
            if (bind.getBind().equalsIgnoreCase("Escape")) return;
            if (bind.getBind().equalsIgnoreCase("Delete")) bind = new Bind(-1, false, holdbind);
            module.setBind(bind);
            listening_bind = false;
        }
    }

    public double getPosX() { return posX; }
    public double getPosY() { return posY; }
    public Module getModule() { return module; }
}
