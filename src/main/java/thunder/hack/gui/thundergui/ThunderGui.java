package thunder.hack.gui.thundergui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import thunder.hack.ThunderHack;
import thunder.hack.core.Managers;
import thunder.hack.core.manager.client.ConfigManager;
import thunder.hack.core.manager.client.ModuleManager;
import thunder.hack.features.modules.client.ColorGui;
import thunder.hack.features.cmd.Command;
import thunder.hack.features.modules.Module;
import thunder.hack.features.modules.client.ThunderHackGui;
import thunder.hack.gui.font.FontRenderers;
import thunder.hack.gui.thundergui.components.*;
import thunder.hack.setting.Setting;
import thunder.hack.setting.impl.BooleanSettingGroup;
import thunder.hack.setting.impl.ColorSetting;
import thunder.hack.setting.impl.SettingGroup;
import thunder.hack.utility.render.Render2DEngine;
import thunder.hack.utility.render.animation.EaseOutBack;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

import static thunder.hack.features.modules.Module.mc;
import static thunder.hack.utility.render.animation.AnimationUtility.fast;

public class ThunderGui extends Screen {

    // ── Layout ──────────────────────────────────────────────────────
    public static final int PANEL_W  = 680;
    public static final int PANEL_H  = 440;
    public static final int HEADER_H = 40;
    public static final int CATS_W   = 130;
    public static final int MODS_W   = 200;
    public static final int CAT_H    = 30;   // height per category row
    public static final int MOD_H    = 42;   // height per module row

    // ── Colors ──────────────────────────────────────────────────────
    public static java.awt.Color C_BG    = new java.awt.Color(12, 10, 18, 255);
    public static java.awt.Color C_SIDE  = new java.awt.Color(16, 13, 23, 255);
    public static java.awt.Color C_HEAD  = new java.awt.Color(16, 13, 23, 255);
    public static java.awt.Color C_SEP   = new java.awt.Color(32, 26, 46, 255);
    public static java.awt.Color C_ITEM  = new java.awt.Color(20, 16, 30, 255);
    public static java.awt.Color C_HOVER = new java.awt.Color(28, 22, 42, 255);
    public static java.awt.Color C_TXT   = new java.awt.Color(240, 236, 250, 255);
    public static java.awt.Color C_TXT2  = new java.awt.Color(90, 84, 110, 255);
    public static java.awt.Color C_TXT3  = new java.awt.Color(150, 144, 170, 255);

    // ── State ────────────────────────────────────────────────────────
    public static CurrentMode currentMode = CurrentMode.Modules;
    public static boolean scroll_lock = false;
    public static ModulePlate selected_plate, prev_selected_plate;
    public static EaseOutBack open_animation = new EaseOutBack(5);
    public static boolean open_direction = false;
    private static ThunderGui INSTANCE;

    static { INSTANCE = new ThunderGui(); }

    public final ArrayList<ModulePlate> components = new ArrayList<>();
    public final CopyOnWriteArrayList<CategoryPlate> categories = new CopyOnWriteArrayList<>();
    public final ArrayList<SettingElement> settings = new ArrayList<>();
    public final CopyOnWriteArrayList<ConfigComponent> configs = new CopyOnWriteArrayList<>();
    public final CopyOnWriteArrayList<FriendComponent> friends = new CopyOnWriteArrayList<>();

    public int main_posX = 100;
    public int main_posY = 100;
    public int main_height = PANEL_H;

    public Module.Category current_category = Module.Category.COMBAT;
    public Module.Category new_category     = Module.Category.COMBAT;

    float settings_animation = 1f;
    float manager_animation  = 1f;

    private boolean dragging = false;
    private int drag_x = 0;
    private int drag_y = 0;
    private float scroll = 0;
    private float settingsTotalH = 0;
    private long cursorBlinkTime = 0;
    private float modulesScrollOffset = 0;
    private boolean searching = false;
    private boolean listening_friend = false;
    private boolean listening_config = false;
    private String search_string = "";
    public static String searchHighlightModule = "";
    public static long searchHighlightTime = 0;
    private String config_string = "New config";
    private String friend_string = "Add friend";
    private CurrentMode prevMode = CurrentMode.Modules;

    public static boolean mouse_state;
    public static int mouse_x;
    public static int mouse_y;

    // ── Construction ────────────────────────────────────────────────
    public ThunderGui() {
        super(Text.of("ThunderGui"));
        this.setInstance();
        this.load();
    }

    @Override
    protected void init() {
        super.init();
        main_posX = (this.width  - PANEL_W) / 2;
        main_posY = (this.height - PANEL_H) / 2;
        main_height = PANEL_H;
        this.load();
    }

    @Override public boolean shouldPause() { return false; }

    public static ThunderGui getInstance() {
        if (INSTANCE == null) INSTANCE = new ThunderGui();
        return INSTANCE;
    }

    public static ThunderGui getThunderGui() {
        open_animation = new EaseOutBack();
        open_direction = true;
        return getInstance();
    }

    public static String removeLastChar(String str) {
        return (str != null && str.length() > 0) ? str.substring(0, str.length() - 1) : "";
    }

    private void setInstance() { INSTANCE = this; }

    // ── Data loading ────────────────────────────────────────────────
    public void load() {
        categories.clear();
        components.clear();
        configs.clear();
        friends.clear();

        int my = 0;
        for (Module module : Managers.MODULE.getModulesByCategory(current_category)) {
            components.add(new ModulePlate(module,
                    main_posX + CATS_W + 1,
                    main_posY + HEADER_H + my,
                    my / MOD_H));
            my += MOD_H;
        }

        int cy = 0;
        for (Module.Category cat : Managers.MODULE.getCategories()) {
            categories.add(new CategoryPlate(cat,
                    main_posX,
                    main_posY + HEADER_H + cy));
            cy += CAT_H;
        }
    }

    public void loadConfigs() {
        friends.clear(); configs.clear();
        new Thread(() -> {
            int y = 0;
            for (String f : Objects.requireNonNull(Managers.CONFIG.getConfigList())) {
                configs.add(new ConfigComponent(f, ConfigManager.getConfigDate(f),
                        main_posX + CATS_W + MODS_W + 5,
                        main_posY + HEADER_H + y, y / 35));
                y += 35;
            }
        }).start();
    }

    public void loadFriends() {
        configs.clear(); friends.clear();
        int y = 0;
        for (String fr : Managers.FRIEND.getFriends()) {
            friends.add(new FriendComponent(fr,
                    main_posX + CATS_W + MODS_W + 5,
                    main_posY + HEADER_H + y, y / 35));
            y += 35;
        }
    }

    // ── Render ──────────────────────────────────────────────────────
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        new net.minecraft.client.util.math.MatrixStack().push();
        mouse_x = mouseX; mouse_y = mouseY;
        if (open_animation.getAnimationd() > 0) renderGui(context, mouseX, mouseY, delta);
        if (open_animation.getAnimationd() <= 0.01 && !open_direction) {
            open_animation = new EaseOutBack();
            searching = false;
            search_string = "";
            searchHighlightModule = "";
            mc.currentScreen = null;
            mc.setScreen(null);
        }
        new net.minecraft.client.util.math.MatrixStack().pop();
    }

    public void renderGui(DrawContext context, int mouseX, int mouseY, float partialTicks) {
        // Aktualizuj kolory z ColorGui
        C_BG    = ColorGui.bgColor.getValue().getColorObject();
        C_SIDE  = ColorGui.sideColor.getValue().getColorObject();
        C_HEAD  = ColorGui.headColor.getValue().getColorObject();
        C_HOVER = ColorGui.hoverColor.getValue().getColorObject();
        C_SEP   = ColorGui.sepColor.getValue().getColorObject();
        C_TXT   = ColorGui.textColor.getValue().getColorObject();
        C_TXT2  = ColorGui.dimTextColor.getValue().getColorObject();
        C_TXT3  = ColorGui.dimTextColor.getValue().getColorObject();

        // Dragging disabled — GUI is always centered

        // Category switch
        if (current_category != null && current_category != new_category) {
            current_category = new_category;
            modulesScrollOffset = 0;
            this.load();
        }

        manager_animation = fast(manager_animation, 0, 15f);

        // ── Main background ──────────────────────────────────────────
        Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), main_posX, main_posY, PANEL_W, PANEL_H, 8f,
                ThunderHackGui.guiBgColor.getValue().getColorObject());

        // ── Header ───────────────────────────────────────────────────
        Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), main_posX, main_posY, PANEL_W, HEADER_H, 8f, C_HEAD);
        Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), main_posX + 6, main_posY + HEADER_H - 6, PANEL_W - 12, 6, C_HEAD);

        // Search bar — left side of header, only in Modules mode
        float sbX = main_posX + 130;
        float sbW = 130;
        if (currentMode == CurrentMode.Modules) {
            if (searching) {
                Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), sbX - 1, main_posY + 9, sbW + 2, 22, 4f,
                        new java.awt.Color(80, 140, 255, 180));
            }
            Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), sbX, main_posY + 10, sbW, 20, 4f,
                    new java.awt.Color(22, 18, 34, 255));
            if (searching && !search_string.isEmpty()) {
                FontRenderers.modules.drawString(new net.minecraft.client.util.math.MatrixStack(),
                        search_string, sbX + 8, main_posY + 16, C_TXT.getRGB());
                boolean cursorVisible = (System.currentTimeMillis() / 500) % 2 == 0;
                if (cursorVisible) {
                    float cursorX = sbX + 8 + FontRenderers.modules.getStringWidth(search_string);
                    FontRenderers.modules.drawString(new net.minecraft.client.util.math.MatrixStack(), "|", cursorX, main_posY + 16, new java.awt.Color(80, 140, 255).getRGB());
                }
            } else if (searching) {
                boolean cursorVisible = (System.currentTimeMillis() / 500) % 2 == 0;
                if (cursorVisible) FontRenderers.modules.drawString(new net.minecraft.client.util.math.MatrixStack(), "|",
                        sbX + 8, main_posY + 16, new java.awt.Color(80, 140, 255).getRGB());
            } else {
                FontRenderers.modules.drawString(new net.minecraft.client.util.math.MatrixStack(),
                        "Search...", sbX + 8, main_posY + 16, C_TXT2.getRGB());
            }
        }

        // Add input for Config/Friend mode (right side)
        float inputX = main_posX + CATS_W + MODS_W + 10;
        float inputW = PANEL_W - CATS_W - MODS_W - 48;
        boolean cursorVisible = ((System.currentTimeMillis() - cursorBlinkTime) % 1000) < 500;
        if (currentMode == CurrentMode.CfgManager) {
            java.awt.Color inputBorder = listening_config
                    ? new java.awt.Color(60, 130, 255, 200)
                    : new java.awt.Color(22, 18, 34, 255);
            Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), inputX - 1, main_posY + 9, inputW + 2, 22, 4f, inputBorder);
            Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), inputX, main_posY + 10, inputW, 20, 4f,
                    new java.awt.Color(22, 18, 34, 255));
            boolean isTyping = listening_config && !config_string.equals("New config");
            String displayText = isTyping ? config_string : "New config name...";
            int textColor = isTyping ? C_TXT.getRGB() : C_TXT2.getRGB();
            FontRenderers.modules.drawString(new net.minecraft.client.util.math.MatrixStack(), displayText, inputX + 8, main_posY + 16, textColor);
            if (listening_config && cursorVisible) {
                float cursorX = inputX + 8 + FontRenderers.modules.getStringWidth(isTyping ? config_string : "");
                Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), cursorX, main_posY + 13, 1, 8, C_TXT);
            }
            boolean addHov = isHov(main_posX + PANEL_W - 28, main_posY + 11, 18, 18, mouseX, mouseY);
            Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), main_posX + PANEL_W - 28, main_posY + 11, 18, 18, 3f,
                    addHov ? new java.awt.Color(60, 48, 80, 220) : new java.awt.Color(36, 29, 52, 200));
            FontRenderers.modules.drawCenteredString(new net.minecraft.client.util.math.MatrixStack(), "+",
                    main_posX + PANEL_W - 19, main_posY + 13, ThunderHackGui.getColorByTheme(2).getRGB());
        }
        if (currentMode == CurrentMode.FriendManager) {
            java.awt.Color inputBorder = listening_friend
                    ? new java.awt.Color(60, 130, 255, 200)
                    : new java.awt.Color(22, 18, 34, 255);
            Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), inputX - 1, main_posY + 9, inputW + 2, 22, 4f, inputBorder);
            Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), inputX, main_posY + 10, inputW, 20, 4f,
                    new java.awt.Color(22, 18, 34, 255));
            boolean isTyping = listening_friend && !friend_string.equals("Add friend");
            String displayText = isTyping ? friend_string : "Add friend...";
            int textColor = isTyping ? C_TXT.getRGB() : C_TXT2.getRGB();
            FontRenderers.modules.drawString(new net.minecraft.client.util.math.MatrixStack(), displayText, inputX + 8, main_posY + 16, textColor);
            if (listening_friend && cursorVisible) {
                float cursorX = inputX + 8 + FontRenderers.modules.getStringWidth(isTyping ? friend_string : "");
                Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), cursorX, main_posY + 13, 1, 8, C_TXT);
            }
            boolean addHov = isHov(main_posX + PANEL_W - 28, main_posY + 11, 18, 18, mouseX, mouseY);
            Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), main_posX + PANEL_W - 28, main_posY + 11, 18, 18, 3f,
                    addHov ? new java.awt.Color(60, 48, 80, 220) : new java.awt.Color(36, 29, 52, 200));
            FontRenderers.modules.drawCenteredString(new net.minecraft.client.util.math.MatrixStack(), "+",
                    main_posX + PANEL_W - 19, main_posY + 13, ThunderHackGui.getColorByTheme(2).getRGB());
        }

        // Header separator
        Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), main_posX, main_posY + HEADER_H, PANEL_W, 1, C_SEP);

        // ── Left sidebar ─────────────────────────────────────────────
        Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), main_posX, main_posY, CATS_W, PANEL_H, 8f, C_SIDE);
        Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), main_posX + CATS_W - 6, main_posY + 8, 6, PANEL_H - 16, C_SIDE);
        Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), main_posX + CATS_W, main_posY, 1, PANEL_H, C_SEP);

        // Logo text (rendered after sidebar so it's on top)
        FontRenderers.sf_bold.drawString(new net.minecraft.client.util.math.MatrixStack(), "GOMBAL",
                main_posX + 10, main_posY + 14,
                new java.awt.Color(60, 130, 255).getRGB());

        // Bottom mode buttons in sidebar
        float btnBaseY = main_posY + PANEL_H - 38;
        Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), main_posX + 5, btnBaseY - 1, CATS_W - 10, 1, C_SEP);

        boolean cfgHov = isHov(main_posX + 5, btnBaseY + 4, 56, 22, mouseX, mouseY);
        boolean frdHov = isHov(main_posX + 68, btnBaseY + 4, 56, 22, mouseX, mouseY);
        Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), main_posX + 5, btnBaseY + 4, 56, 22, 4f,
                currentMode == CurrentMode.CfgManager ? C_HOVER
                        : cfgHov ? new java.awt.Color(22, 18, 34, 180) : new java.awt.Color(0, 0, 0, 0));
        Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), main_posX + 68, btnBaseY + 4, 56, 22, 4f,
                currentMode == CurrentMode.FriendManager ? C_HOVER
                        : frdHov ? new java.awt.Color(22, 18, 34, 180) : new java.awt.Color(0, 0, 0, 0));
        FontRenderers.modules.drawCenteredString(new net.minecraft.client.util.math.MatrixStack(), "Configs",
                main_posX + 33, btnBaseY + 10,
                currentMode == CurrentMode.CfgManager ? C_TXT.getRGB() : C_TXT2.getRGB());
        FontRenderers.modules.drawCenteredString(new net.minecraft.client.util.math.MatrixStack(), "Friends",
                main_posX + 96, btnBaseY + 10,
                currentMode == CurrentMode.FriendManager ? C_TXT.getRGB() : C_TXT2.getRGB());

        // Categories clip & render
        Render2DEngine.addWindow(new net.minecraft.client.util.math.MatrixStack(),
                main_posX + 1, main_posY + HEADER_H + 1,
                main_posX + CATS_W - 1, main_posY + PANEL_H - 40, 1d);
        categories.forEach(c -> c.render(new net.minecraft.client.util.math.MatrixStack(), mouseX, mouseY));
        Render2DEngine.popWindow();

        // ── Module list ──────────────────────────────────────────────
        Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), main_posX + CATS_W + MODS_W, main_posY, 1, PANEL_H, C_SEP);

        if (currentMode == CurrentMode.Modules) {
            Render2DEngine.addWindow(new net.minecraft.client.util.math.MatrixStack(),
                    main_posX + CATS_W + 1, main_posY + HEADER_H + 1,
                    main_posX + CATS_W + MODS_W - 1, main_posY + PANEL_H - 1, 1d);
            components.forEach(c -> c.render(new net.minecraft.client.util.math.MatrixStack(), mouseX, mouseY));
            Render2DEngine.popWindow();
        }

        // ── Right panel — configs / friends ──────────────────────────
        int rX = main_posX + CATS_W + MODS_W + 1;
        int rW = PANEL_W - CATS_W - MODS_W - 2;

        if (currentMode != CurrentMode.Modules) {
            Render2DEngine.addWindow(new net.minecraft.client.util.math.MatrixStack(),
                    rX, main_posY + HEADER_H + 1, rX + rW, main_posY + PANEL_H - 1, 1d);
            configs.forEach(c -> c.render(context, mouseX, mouseY));
            friends.forEach(c -> c.render(context, mouseX, mouseY));
            Render2DEngine.popWindow();
        }

        // ── Right panel — settings ───────────────────────────────────
        settings_animation = fast(settings_animation, 0, 15f);

        if (selected_plate != prev_selected_plate) {
            prev_selected_plate = selected_plate;
            settings_animation = 1;
            settings.clear();
            scroll = 0;

            if (selected_plate != null) {
                boolean isColorGui = selected_plate.getModule() instanceof thunder.hack.features.modules.client.ColorGui;
                for (Setting<?> s : selected_plate.getModule().getSettings()) {
                    if (s.getValue() instanceof SettingGroup)       settings.add(new ParentComponent(s));
                    if (s.getValue() instanceof Boolean
                            && !s.getName().equals("Enabled")
                            && !s.getName().equals("Drawn"))        settings.add(new BooleanComponent(s));
                    if (s.getValue() instanceof BooleanSettingGroup) settings.add(new BooleanParentComponent(s));
                    if (s.getValue().getClass().isEnum())            settings.add(new ModeComponent(s));
                    if (s.getValue() instanceof ColorSetting) {
                        ColorPickerComponent cp = new ColorPickerComponent(s);
                        if (isColorGui) cp.setOpen(true);
                        settings.add(cp);
                    }
                    if (s.isNumberSetting() && s.hasRestriction())   settings.add(new SliderComponent(s));
                }
            }
        }

        if (selected_plate != null && currentMode == CurrentMode.Modules && !settings.isEmpty()) {
            // Module name and separator rendered outside scissor so scrolled items never overlap them
            FontRenderers.sf_medium.drawString(new net.minecraft.client.util.math.MatrixStack(),
                    selected_plate.getModule().getName(),
                    rX + 10, main_posY + HEADER_H + 10, C_TXT.getRGB());
            Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(),
                    rX, main_posY + HEADER_H + 28, rW, 1, C_SEP);

            // Scissor starts just below the separator so items can't bleed into the header
            Render2DEngine.addWindow(new net.minecraft.client.util.math.MatrixStack(), rX, main_posY + HEADER_H + 29,
                    rX + rW, main_posY + PANEL_H - 1, 1d);

            float offsetY = 0;
            for (SettingElement el : settings) {
                if (!el.isVisible()) continue;
                el.setOffsetY(offsetY);
                el.setX(rX + 8);
                el.setY(main_posY + HEADER_H + 34 + scroll);
                el.setWidth(rW - 16);
                el.setHeight(15);

                if (el instanceof ColorPickerComponent && ((ColorPickerComponent) el).isOpen())
                    el.setHeight(72);
                if (el instanceof ModeComponent mc2) {
                    mc2.setWHeight(15);
                    if (mc2.isOpen()) {
                        offsetY += mc2.getSetting().getModes().length * 6;
                        el.setHeight(el.getHeight() + mc2.getSetting().getModes().length * 6 + 3);
                    } else {
                        el.setHeight(15);
                    }
                }
                el.render(new net.minecraft.client.util.math.MatrixStack(), mouseX, mouseY, partialTicks);
                offsetY += el.getHeight() + 3f;
            }
            settingsTotalH = offsetY;
            Render2DEngine.popWindow();
        }

        // Dropdown sugestii — renderowany na końcu żeby był ponad wszystkim
        if (searching && !search_string.isEmpty() && currentMode == CurrentMode.Modules) {
            java.util.List<Module> matches = Managers.MODULE.getModulesSearch(search_string);
            int maxShow = Math.min(matches.size(), 5);
            if (maxShow > 0) {
                float dX = main_posX + 130;
                float dY = main_posY + 31;
                float dW = 130;
                float rowH = 14;
                int hovRow = (mouseY >= dY + 2 && mouseY <= dY + maxShow * rowH + 2)
                        ? (int)((mouseY - dY - 2) / rowH) : -1;
                if (hovRow >= maxShow) hovRow = -1;
                Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), dX, dY, dW, maxShow * rowH + 4, 3f,
                        new java.awt.Color(18, 14, 28, 245));
                for (int i = 0; i < maxShow; i++) {
                    Module m = matches.get(i);
                    float ry = dY + 2 + i * rowH;
                    boolean hovered = i == hovRow;
                    if (hovered) {
                        Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), dX + 2, ry, dW - 4, rowH, 2f,
                                new java.awt.Color(70, 50, 120, 220));
                    } else if (i == 0) {
                        Render2DEngine.drawRound(new net.minecraft.client.util.math.MatrixStack(), dX + 2, ry, dW - 4, rowH, 2f,
                                new java.awt.Color(50, 35, 80, 220));
                    }
                    FontRenderers.modules.drawString(new net.minecraft.client.util.math.MatrixStack(), m.getName(),
                            dX + 8, ry + 3, (i == 0 || hovered) ? C_TXT.getRGB() : C_TXT3.getRGB());
                    float catW = FontRenderers.modules.getStringWidth(m.getCategory().getName());
                    FontRenderers.modules.drawString(new net.minecraft.client.util.math.MatrixStack(), m.getCategory().getName(),
                            dX + dW - catW - 6, ry + 3, hovered ? C_TXT.getRGB() : C_TXT2.getRGB());
                }
            }
        }
    }

    // ── Helpers ─────────────────────────────────────────────────────
    public boolean isHov(float x, float y, float w, float h, float mx, float my) {
        return mx >= x && my >= y && mx <= x + w && my <= y + h;
    }

    /** kept for compatibility */
    public boolean isHoveringItem(float x, float y, float x1, float y1, float mx, float my) {
        return mx >= x && my >= y && mx <= x1 + x && my <= y1 + y;
    }

    public void onTick() {
        open_animation.update(open_direction);
        components.forEach(ModulePlate::onTick);
        settings.forEach(SettingElement::onTick);
        configs.forEach(ConfigComponent::onTick);
        friends.forEach(FriendComponent::onTick);
    }

    // ── Mouse ────────────────────────────────────────────────────────
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        mouse_state = true;

        // Snapshot dropdown state BEFORE any changes
        boolean dropdownWasOpen = searching && !search_string.isEmpty() && currentMode == CurrentMode.Modules;
        float dX = main_posX + 130, dY = main_posY + 31, dW = 130, rowH = 14;

        if (dropdownWasOpen) {
            java.util.List<Module> matches = Managers.MODULE.getModulesSearch(search_string);
            int maxShow = Math.min(matches.size(), 5);
            float dH = maxShow * rowH + 4;
            boolean overDropdown = maxShow > 0 && isHov(dX, dY, dW, dH, (float) mouseX, (float) mouseY);
            boolean overSearchBar = isHov(main_posX + 130, main_posY + 10, 130, 20, (float) mouseX, (float) mouseY);

            if (overDropdown) {
                // Clicked a suggestion — navigate and block everything else
                int row = (int)((mouseY - dY - 2) / rowH);
                if (row >= 0 && row < maxShow) {
                    Module picked = matches.get(row);
                    current_category = picked.getCategory();
                    currentMode = CurrentMode.Modules;
                    scroll = 0;
                    load();
                    searchHighlightModule = picked.getName();
                    searchHighlightTime = System.currentTimeMillis();
                }
                searching = false;
                search_string = "";
                return true;
            }

            // Clicked elsewhere — close dropdown and swallow the click so nothing underneath fires
            searching = false;
            search_string = "";
            searchHighlightModule = "";
            if (!overSearchBar) return true;
        }

        // Add button (cfg / friend)
        if (isHov(main_posX + PANEL_W - 28, main_posY + 11, 18, 18, (float) mouseX, (float) mouseY)) {
            if (listening_config && currentMode == CurrentMode.CfgManager) {
                Managers.CONFIG.save(config_string);
                config_string = "New config"; listening_config = false; loadConfigs();
                return super.mouseClicked(mouseX, mouseY, button);
            }
            if (listening_friend && currentMode == CurrentMode.FriendManager) {
                Managers.FRIEND.addFriend(friend_string);
                friend_string = "Add friend"; listening_friend = false; loadFriends();
                return super.mouseClicked(mouseX, mouseY, button);
            }
        }

        // Mode buttons
        float btnBaseY = main_posY + PANEL_H - 38;
        if (isHov(main_posX + 5, btnBaseY + 4, 56, 22, (float) mouseX, (float) mouseY)) {
            current_category = null; currentMode = CurrentMode.CfgManager;
            settings.clear(); components.clear(); loadConfigs();
        }
        if (isHov(main_posX + 68, btnBaseY + 4, 56, 22, (float) mouseX, (float) mouseY)) {
            current_category = null; currentMode = CurrentMode.FriendManager;
            settings.clear(); components.clear(); loadFriends();
        }

        // Search bar click (Modules mode, left side)
        float sbX2 = main_posX + 130;
        float sbW2 = 130;
        if (currentMode == CurrentMode.Modules
                && isHov(sbX2, main_posY + 10, sbW2, 20, (float) mouseX, (float) mouseY)) {
            searching = true;
            ThunderHack.currentKeyListener = ThunderHack.KeyListening.ThunderGui;
        }
        // Input click (Config / Friend mode, right side)
        float inputX2 = main_posX + CATS_W + MODS_W + 10;
        float inputW2 = PANEL_W - CATS_W - MODS_W - 48;
        if (currentMode == CurrentMode.CfgManager
                && isHov(inputX2, main_posY + 10, inputW2, 20, (float) mouseX, (float) mouseY)) {
            listening_config = true;
            cursorBlinkTime = System.currentTimeMillis();
            ThunderHack.currentKeyListener = ThunderHack.KeyListening.ThunderGui;
        }
        if (currentMode == CurrentMode.FriendManager
                && isHov(inputX2, main_posY + 10, inputW2, 20, (float) mouseX, (float) mouseY)) {
            listening_friend = true;
            cursorBlinkTime = System.currentTimeMillis();
            ThunderHack.currentKeyListener = ThunderHack.KeyListening.ThunderGui;
        }

        settings.forEach(c -> c.mouseClicked((int) mouseX, (int) mouseY, button));
        components.forEach(c -> c.mouseClicked((int) mouseX, (int) mouseY, button));
        categories.forEach(c -> c.mouseClicked((int) mouseX, (int) mouseY, 0));
        configs.forEach(c -> c.mouseClicked((int) mouseX, (int) mouseY, button));
        friends.forEach(c -> c.mouseClicked((int) mouseX, (int) mouseY, button));
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        mouse_state = false; dragging = false;
        settings.forEach(e -> e.mouseReleased((int) mouseX, (int) mouseY, button));
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double hAmt, double vAmt) {
        final float dWheel = (int)(vAmt * 10D);
        settings.forEach(c -> c.checkMouseWheel(dWheel));
        if (scroll_lock) { scroll_lock = false; return super.mouseScrolled(mouseX, mouseY, hAmt, vAmt); }

        if (!isHov(main_posX, main_posY, PANEL_W, PANEL_H, (float) mouseX, (float) mouseY))
            return super.mouseScrolled(mouseX, mouseY, hAmt, vAmt);

        float speed = ThunderHackGui.scrollSpeed.getValue();

        if (currentMode == CurrentMode.Modules) {
            int rX = main_posX + CATS_W + MODS_W + 1;
            int rW = PANEL_W - CATS_W - MODS_W - 2;
            boolean overSettings = selected_plate != null
                    && isHov(rX, main_posY + HEADER_H, rW, PANEL_H - HEADER_H, (float) mouseX, (float) mouseY);
            if (overSettings) {
                scroll += dWheel * speed;
                scroll = Math.min(0, scroll);
                float visibleH = PANEL_H - HEADER_H - 34;
                float maxScroll = Math.min(0, visibleH - settingsTotalH);
                scroll = Math.max(scroll, maxScroll);
            } else {
                float prevOffset = modulesScrollOffset;
                modulesScrollOffset -= dWheel * speed;
                modulesScrollOffset = Math.max(0, modulesScrollOffset);
                float max = Math.max(0, components.size() * MOD_H - (PANEL_H - HEADER_H));
                modulesScrollOffset = Math.min(modulesScrollOffset, max);
                float actualDelta = -(modulesScrollOffset - prevOffset);
                components.forEach(c -> c.scrollElement(actualDelta));
            }
        } else {
            configs.forEach(c -> c.scrollElement(dWheel * speed));
            friends.forEach(c -> c.scrollElement(dWheel * speed));
        }
        return super.mouseScrolled(mouseX, mouseY, hAmt, vAmt);
    }

    // ── Keyboard ─────────────────────────────────────────────────────
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        try { keyTyped(GLFW.glfwGetKeyName(keyCode, scanCode), keyCode); } catch (IOException ignored) {}
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) { super.keyPressed(keyCode, scanCode, modifiers); return true; }
        return false;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (listening_friend) {
            if (friend_string.equalsIgnoreCase("Add friend")) friend_string = "";
            friend_string += chr;
            return true;
        }
        if (listening_config) {
            if (config_string.equalsIgnoreCase("New config")) config_string = "";
            config_string += chr;
            return true;
        }
        if (searching) {
            search_string += chr;
            if (!search_string.isEmpty()) {
                java.util.List<Module> matches = Managers.MODULE.getModulesSearch(search_string);
                if (!matches.isEmpty()) {
                    Module first = matches.get(0);
                    if (!first.getCategory().equals(new_category)) new_category = first.getCategory();
                    searchHighlightModule = first.getName();
                    searchHighlightTime = System.currentTimeMillis();
                }
            }
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    public void keyTyped(String typedChar, int keyCode) throws IOException {
        if (ThunderHack.currentKeyListener != ThunderHack.KeyListening.Sliders
                && ThunderHack.currentKeyListener != ThunderHack.KeyListening.ThunderGui) return;

        if (keyCode == 1) {
            if (searching) { searching = false; search_string = ""; searchHighlightModule = ""; return; }
            open_direction = false;
        }

        settings.forEach(e -> e.keyTyped(typedChar, keyCode));
        components.forEach(c -> c.keyTyped(typedChar, keyCode));

        if (searching) {
            if (keyCode == GLFW.GLFW_KEY_LEFT_SHIFT || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) return;
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                search_string = ""; searching = false; return;
            }
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                search_string = removeLastChar(search_string);
                if (search_string.isEmpty()) searchHighlightModule = "";
            }
        }

        if (listening_config) {
            switch (keyCode) {
                case GLFW.GLFW_KEY_ESCAPE -> { config_string = "New config"; listening_config = false; return; }
                case GLFW.GLFW_KEY_BACKSPACE -> { config_string = removeLastChar(config_string); return; }
                case GLFW.GLFW_KEY_ENTER -> {
                    if (!config_string.isEmpty() && !config_string.equalsIgnoreCase("New config")) {
                        Managers.CONFIG.save(config_string);
                        config_string = "New config"; listening_config = false; loadConfigs();
                    }
                    return;
                }
            }
        }

        if (listening_friend) {
            switch (keyCode) {
                case GLFW.GLFW_KEY_ESCAPE -> { friend_string = "Add friend"; listening_friend = false; return; }
                case GLFW.GLFW_KEY_BACKSPACE -> { friend_string = removeLastChar(friend_string); return; }
                case GLFW.GLFW_KEY_ENTER -> {
                    if (!friend_string.isEmpty() && !friend_string.equalsIgnoreCase("Add friend")) {
                        Managers.FRIEND.addFriend(friend_string);
                        friend_string = "Add friend"; listening_friend = false; loadFriends();
                    }
                    return;
                }
            }
        }
    }

    public enum CurrentMode { Modules, CfgManager, FriendManager, WayPointManager, MacroManager }
}
