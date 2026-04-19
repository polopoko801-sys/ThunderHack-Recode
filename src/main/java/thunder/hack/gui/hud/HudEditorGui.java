package thunder.hack.gui.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import thunder.hack.ThunderHack;
import thunder.hack.core.Managers;
import thunder.hack.features.hud.HudElement;
import thunder.hack.features.modules.Module;
import thunder.hack.features.modules.client.ColorGui;
import thunder.hack.gui.font.FontRenderers;
import thunder.hack.gui.thundergui.components.*;
import thunder.hack.setting.Setting;
import thunder.hack.setting.impl.BooleanSettingGroup;
import thunder.hack.setting.impl.ColorSetting;
import thunder.hack.setting.impl.SettingGroup;
import thunder.hack.utility.render.Render2DEngine;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static thunder.hack.features.modules.Module.mc;

public class HudEditorGui extends Screen {
    public static HudElement currentlyDragging;
    private static HudEditorGui instance = new HudEditorGui();

    // Settings panel (right-click on element)
    private boolean settingsOpen = false;
    private int settingsX, settingsY;
    private Module settingsModule = null;
    private final List<SettingElement> settingElements = new ArrayList<>();
    private float settingsScroll = 0;

    // HUD list panel (right-click on empty)
    private boolean hudListOpen = false;
    private int hudListX, hudListY;
    private float hudListScroll = 0;
    private List<HudElement> hudModules = new ArrayList<>();

    private static final int PANEL_W    = 160;
    private static final int PANEL_H    = 200;
    private static final int HEADER_H   = 18;
    private static final int ITEM_H     = 15;

    private static final int LIST_W     = 170;
    private static final int LIST_ROW_H = 20;

    public HudEditorGui() {
        super(Text.of("HudEditorGui"));
        this.setInstance();
    }

    @Override
    protected void init() {}

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        Managers.MODULE.onRender2D(context);
        if (hudListOpen)
            renderHudList(context, mouseX, mouseY);
        if (settingsOpen && settingsModule != null)
            renderSettingsPanel(context, mouseX, mouseY, delta);
    }

    // ── HUD list ──────────────────────────────────────────────────────────────

    private void openHudList(int x, int y) {
        settingsOpen = false;
        hudModules = Managers.MODULE.modules.stream()
                .filter(m -> m instanceof HudElement)
                .map(m -> (HudElement) m)
                .collect(Collectors.toList());
        int listH = getListPanelH();
        hudListX = Math.min(x, mc.getWindow().getScaledWidth()  - LIST_W - 4);
        hudListY = Math.min(y, mc.getWindow().getScaledHeight() - listH  - 4);
        hudListScroll = 0;
        hudListOpen = true;
    }

    private int getListPanelH() {
        int rows = hudModules.isEmpty() ? 1 : hudModules.size();
        return Math.min(HEADER_H + rows * LIST_ROW_H + 6, 240);
    }

    private void renderHudList(DrawContext context, int mx, int my) {
        int listH = getListPanelH();

        // border + background
        Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), hudListX - 1, hudListY - 1, LIST_W + 2, listH + 2, 6f,
                new Color(80, 55, 120, 150));
        Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), hudListX, hudListY, LIST_W, listH, 6f,
                new Color(14, 10, 22, 245));

        // header
        Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), hudListX, hudListY, LIST_W, HEADER_H, 6f,
                new Color(28, 20, 44, 255));
        FontRenderers.sf_medium.drawString(new net.minecraft.client.util.math.MatrixStack(), "HUD Modules",
                hudListX + 8, hudListY + 5, new Color(210, 190, 255).getRGB());
        context.fill(hudListX, hudListY + HEADER_H,
                hudListX + LIST_W, hudListY + HEADER_H + 1,
                new Color(55, 38, 78).getRGB());

        // rows with scissor
        context.enableScissor(hudListX, hudListY + HEADER_H + 1, hudListX + LIST_W, hudListY + listH);
        int ry = (int)(hudListY + HEADER_H + 3 + hudListScroll);
        for (HudElement he : hudModules) {
            boolean rowHov = mx >= hudListX && mx <= hudListX + LIST_W
                    && my >= ry && my <= ry + LIST_ROW_H;

            // row hover bg
            if (rowHov)
                Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), hudListX + 2, ry, LIST_W - 4, LIST_ROW_H - 1,
                        new Color(40, 28, 60, 120));

            // module name
            int nameCol = he.isEnabled()
                    ? new Color(230, 215, 255).getRGB()
                    : new Color(110, 95, 140).getRGB();
            FontRenderers.sf_medium.drawString(new net.minecraft.client.util.math.MatrixStack(), he.getName(),
                    hudListX + 8, ry + 6, nameCol);

            // toggle pill
            float pillW = 26, pillH = 10;
            float pillX = hudListX + LIST_W - pillW - 6;
            float pillY = ry + LIST_ROW_H / 2f - pillH / 2f;
            Color pillBg = he.isEnabled()
                    ? ColorGui.accentColor.getValue().getColorObject()
                    : new Color(35, 26, 52, 200);
            Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), pillX, pillY, pillW, pillH, 5f, pillBg);
            // pill knob
            float knobX = he.isEnabled() ? pillX + pillW - 9 : pillX + 1;
            Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), knobX, pillY + 1, 8, 8, 4f,
                    new Color(240, 235, 255, 220));

            // separator
            context.fill(hudListX + 4, ry + LIST_ROW_H - 1,
                    hudListX + LIST_W - 4, ry + LIST_ROW_H,
                    new Color(38, 28, 55).getRGB());

            ry += LIST_ROW_H;
        }
        context.disableScissor();
    }

    // ── Settings panel ────────────────────────────────────────────────────────

    private void openSettings(Module m, int x, int y) {
        hudListOpen = false;
        settingsModule = m;
        settingsX = Math.min(x, mc.getWindow().getScaledWidth()  - PANEL_W - 4);
        settingsY = Math.min(y, mc.getWindow().getScaledHeight() - PANEL_H - 4);
        settingElements.clear();
        settingsScroll = 0;
        for (Setting<?> s : m.getSettings()) {
            if (s.getValue() instanceof Boolean && !s.getName().equals("Enabled") && !s.getName().equals("Drawn"))
                settingElements.add(new BooleanComponent(s));
            else if (s.getValue() instanceof BooleanSettingGroup)
                settingElements.add(new BooleanParentComponent(s));
            else if (s.getValue().getClass().isEnum())
                settingElements.add(new ModeComponent(s));
            else if (s.getValue() instanceof ColorSetting)
                settingElements.add(new ColorPickerComponent(s));
            else if (s.isNumberSetting() && s.hasRestriction())
                settingElements.add(new SliderComponent(s));
            else if (s.getValue() instanceof SettingGroup)
                settingElements.add(new ParentComponent(s));
        }
        settingsOpen = !settingElements.isEmpty();
    }

    private void renderSettingsPanel(DrawContext context, int mx, int my, float delta) {
        Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), settingsX - 1, settingsY - 1, PANEL_W + 2, PANEL_H + 2, 5f,
                new Color(70, 50, 100, 160));
        Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), settingsX, settingsY, PANEL_W, PANEL_H, 5f,
                new Color(18, 14, 28, 245));
        Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), settingsX, settingsY, PANEL_W, HEADER_H, 5f,
                new Color(30, 22, 46, 255));
        FontRenderers.sf_medium.drawString(new net.minecraft.client.util.math.MatrixStack(), settingsModule.getName(),
                settingsX + 8, settingsY + 5, new Color(220, 210, 255).getRGB());
        context.fill(settingsX, settingsY + HEADER_H, settingsX + PANEL_W, settingsY + HEADER_H + 1,
                new Color(50, 38, 70).getRGB());

        context.enableScissor(settingsX, settingsY + HEADER_H + 1, settingsX + PANEL_W, settingsY + PANEL_H);
        float offsetY = 0;
        for (SettingElement el : settingElements) {
            if (!el.isVisible()) continue;
            el.setOffsetY(offsetY);
            el.setX(settingsX + 4);
            el.setY(settingsY + HEADER_H + 4 + (int) settingsScroll);
            el.setWidth(PANEL_W - 8);
            el.setHeight(ITEM_H);
            if (el instanceof ColorPickerComponent cp && cp.isOpen()) el.setHeight(56);
            if (el instanceof ModeComponent mc2) {
                mc2.setWHeight(ITEM_H);
                el.setHeight(mc2.isOpen() ? ITEM_H + mc2.getSetting().getModes().length * 11 : ITEM_H);
            }
            el.render(new net.minecraft.client.util.math.MatrixStack(), mx, my, delta);
            offsetY += el.getHeight() + 3;
        }
        context.disableScissor();
    }

    // ── Input ─────────────────────────────────────────────────────────────────

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int mx = (int) mouseX, my = (int) mouseY;

        if (button == 1) {
            // Right-click inside list panel → open settings for that module
            if (hudListOpen) {
                int listH = getListPanelH();
                boolean inList = mx >= hudListX && mx <= hudListX + LIST_W
                        && my >= hudListY && my <= hudListY + listH;
                if (inList) {
                    int ry = (int)(hudListY + HEADER_H + 3 + hudListScroll);
                    for (HudElement he : hudModules) {
                        if (my >= ry && my <= ry + LIST_ROW_H) {
                            openSettings(he, mx, my);
                            return true;
                        }
                        ry += LIST_ROW_H;
                    }
                    return true;
                } else {
                    hudListOpen = false;
                }
            }

            // Find HUD element under cursor
            HudElement hovered = null;
            for (Module m : Managers.MODULE.getEnabledModules()) {
                if (m instanceof HudElement he) {
                    float hx = he.getHitX(), hy = he.getHitY();
                    float hw = he.getWidth(), hh = he.getHeight();
                    if (mx >= hx && mx <= hx + hw && my >= hy && my <= hy + hh) {
                        hovered = he;
                        break;
                    }
                }
            }
            if (hovered != null) {
                openSettings(hovered, mx, my);
            } else {
                settingsOpen = false;
                openHudList(mx, my);
            }
            return true;
        }

        if (button == 0) {
            // Left-click in list panel → toggle module
            if (hudListOpen) {
                int listH = getListPanelH();
                boolean inList = mx >= hudListX && mx <= hudListX + LIST_W
                        && my >= hudListY && my <= hudListY + listH;
                if (inList) {
                    int ry = (int)(hudListY + HEADER_H + 3 + hudListScroll);
                    for (HudElement he : hudModules) {
                        if (my >= ry && my <= ry + LIST_ROW_H) {
                            he.toggle();
                            return true;
                        }
                        ry += LIST_ROW_H;
                    }
                    return true;
                } else {
                    hudListOpen = false;
                }
            }
            if (settingsOpen) {
                boolean inPanel = mx >= settingsX && mx <= settingsX + PANEL_W
                        && my >= settingsY && my <= settingsY + PANEL_H;
                if (!inPanel) { settingsOpen = false; return true; }
            }
            settingElements.forEach(e -> e.mouseClicked(mx, my, button));
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (currentlyDragging != null) currentlyDragging = null;
        settingElements.forEach(e -> e.mouseReleased((int)mouseX, (int)mouseY, button));
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double h, double v) {
        if (hudListOpen) {
            int listH = getListPanelH();
            boolean inList = mouseX >= hudListX && mouseX <= hudListX + LIST_W
                    && mouseY >= hudListY && mouseY <= hudListY + listH;
            if (inList) {
                hudListScroll += (float)(v * 8);
                float maxScroll = -(hudModules.size() * LIST_ROW_H - (listH - HEADER_H - 6));
                hudListScroll = Math.max(maxScroll, Math.min(0, hudListScroll));
                return true;
            }
        }
        if (settingsOpen) {
            boolean inPanel = mouseX >= settingsX && mouseX <= settingsX + PANEL_W
                    && mouseY >= settingsY && mouseY <= settingsY + PANEL_H;
            if (inPanel) { settingsScroll += (float)(v * 10); settingsScroll = Math.min(0, settingsScroll); }
        }
        return super.mouseScrolled(mouseX, mouseY, h, v);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (hudListOpen)   { hudListOpen   = false; return true; }
            if (settingsOpen)  { settingsOpen  = false; return true; }
            super.keyPressed(keyCode, scanCode, modifiers);
            return true;
        }
        return false;
    }

    @Override
    public void removed() { ThunderHack.EVENT_BUS.unsubscribe(this); }

    public void hudClicked(Module m) {}

    public static boolean isMouseOverPanel(int mx, int my) {
        HudEditorGui inst = instance;
        if (inst == null) return false;
        if (inst.hudListOpen) {
            int listH = inst.getListPanelH();
            if (mx >= inst.hudListX && mx <= inst.hudListX + LIST_W
                    && my >= inst.hudListY && my <= inst.hudListY + listH)
                return true;
        }
        if (inst.settingsOpen) {
            if (mx >= inst.settingsX && mx <= inst.settingsX + PANEL_W
                    && my >= inst.settingsY && my <= inst.settingsY + PANEL_H)
                return true;
        }
        return false;
    }

    public static HudEditorGui getInstance() {
        if (instance == null) instance = new HudEditorGui();
        return instance;
    }
    public static HudEditorGui getHudGui() { return getInstance(); }
    private void setInstance() { instance = this; }
}
