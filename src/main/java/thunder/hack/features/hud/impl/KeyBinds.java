package thunder.hack.features.hud.impl;

import net.minecraft.client.gui.DrawContext;
import org.jetbrains.annotations.NotNull;
import thunder.hack.core.Managers;
import thunder.hack.core.manager.client.ModuleManager;
import thunder.hack.gui.font.FontRenderers;
import thunder.hack.features.hud.HudElement;
import thunder.hack.features.modules.Module;
import thunder.hack.setting.Setting;
import thunder.hack.utility.render.Render2DEngine;
import thunder.hack.utility.render.animation.AnimationUtility;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class KeyBinds extends HudElement {
    public final Setting<Boolean> onlyEnabled = new Setting<>("OnlyEnabled", false);
    public final Setting<Boolean> showDots    = new Setting<>("ShowDots", true);

    public KeyBinds() {
        super("KeyBinds", 100, 100);
    }

    private float vAnimation, hAnimation;

    private static final Color C_BG     = new Color(14,  11,  22,  215);
    private static final Color C_BORDER = new Color(80,  200, 210,  35);
    private static final Color C_HEAD   = new Color(220, 218, 232);
    private static final Color C_SEP    = new Color(80,  200, 210,  55);
    private static final Color C_ICON   = new Color(70,  190, 205, 200);
    private static final Color C_NAME   = new Color(210, 208, 222);
    private static final Color C_BADGE  = new Color(28,  22,  40,  210);
    private static final Color C_KEY    = new Color(120, 205, 218);

    private static final float ROW_H   = 14f;
    private static final float HEADER_H = 19f;
    private static final float PAD_X   = 8f;
    private static final float PAD_Y   = 5f;

    public void onRender2D(DrawContext context) {
        super.onRender2D(context);

        List<Module> bound = new ArrayList<>();
        for (Module m : Managers.MODULE.modules) {
            if (m == ModuleManager.clickGui || m == ModuleManager.thunderHackGui) continue;
            if (Objects.equals(m.getBind().getBind(), "None")) continue;
            if (onlyEnabled.getValue() && m.isDisabled()) continue;
            bound.add(m);
        }

        float maxNameW = 30f;
        float maxKeyW  = 14f;
        for (Module m : bound) {
            float nw = FontRenderers.sf_bold_mini.getStringWidth(m.getName());
            float kw = FontRenderers.sf_bold_mini.getStringWidth(getShortKeyName(m));
            if (nw > maxNameW) maxNameW = nw;
            if (kw > maxKeyW)  maxKeyW  = kw;
        }

        float badgeW  = maxKeyW + 8f;
        float dotSpace = showDots.getValue() ? 8f : 0f;
        float totalW  = PAD_X + dotSpace + maxNameW + 10 + badgeW + PAD_X;
        float totalH = HEADER_H + bound.size() * ROW_H + PAD_Y;
        if (bound.isEmpty()) totalH = HEADER_H + PAD_Y;

        vAnimation = AnimationUtility.fast(vAnimation, totalH, 15);
        hAnimation = AnimationUtility.fast(hAnimation, totalW, 15);

        float x = getPosX();
        float y = getPosY();
        float w = hAnimation;
        float h = vAnimation;

        // Border (slightly larger) then background on top
        Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), x - 0.6f, y - 0.6f, w + 1.2f, h + 1.2f, 6.5f, C_BORDER);
        Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), x, y, w, h, 6f, C_BG);

        // Header
        FontRenderers.sf_bold.drawCenteredString(new net.minecraft.client.util.math.MatrixStack(), "KeyBinds",
                x + w / 2f, y + 5f, C_HEAD.getRGB());

        // Separator
        Render2DEngine.drawRectDumbWay(new net.minecraft.client.util.math.MatrixStack(), x + 6, y + HEADER_H - 2,
                x + w - 6, y + HEADER_H - 1.5f, C_SEP);

        // Rows
        Render2DEngine.addWindow(new net.minecraft.client.util.math.MatrixStack(), x, y, x + w, y + h, 1f);
        float ry = y + HEADER_H + 1f;
        for (Module m : bound) {
            String key  = getShortKeyName(m);
            float nameW = FontRenderers.sf_bold_mini.getStringWidth(m.getName());
            float kw    = FontRenderers.sf_bold_mini.getStringWidth(key);
            float bw    = kw + 8f;

            float textY  = ry + ROW_H / 2f - 2.5f; // top of text line
            float dotOffX = showDots.getValue() ? 8f : 0f;

            // Icon bullet — top aligned to textY so visual centers match
            if (showDots.getValue())
                Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), x + PAD_X, textY, 5f, 5f, 2.5f, C_ICON);

            // Module name
            int nameCol = m.isOn() ? C_NAME.getRGB() : new Color(120, 118, 130).getRGB();
            FontRenderers.sf_bold_mini.drawString(new net.minecraft.client.util.math.MatrixStack(), m.getName(),
                    x + PAD_X + dotOffX, textY, nameCol);

            // Key badge
            float bx = x + w - PAD_X - bw;
            Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), bx, textY - 1.5f, bw, 9f, 3f, C_BADGE);
            int keyCol = m.isOn() ? C_KEY.getRGB() : new Color(80, 80, 90).getRGB();
            FontRenderers.sf_bold_mini.drawCenteredString(new net.minecraft.client.util.math.MatrixStack(), key,
                    bx + bw / 2f, textY, keyCol);

            ry += ROW_H;
        }
        Render2DEngine.popWindow();

        setBounds(x, y, w, h);
    }

    @NotNull
    public static String getShortKeyName(Module feature) {
        String sbind = feature.getBind().getBind();
        return switch (sbind) {
            case "LEFT_CONTROL"  -> "LCtrl";
            case "RIGHT_CONTROL" -> "RCtrl";
            case "LEFT_SHIFT"    -> "LShift";
            case "RIGHT_SHIFT"   -> "RShift";
            case "LEFT_ALT"      -> "LAlt";
            case "RIGHT_ALT"     -> "RAlt";
            default -> sbind.toUpperCase();
        };
    }
}
