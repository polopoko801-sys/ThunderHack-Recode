package thunder.hack.gui.clickui;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import thunder.hack.core.Managers;
import thunder.hack.core.manager.client.ModuleManager;
import thunder.hack.features.hud.HudElement;
import thunder.hack.features.modules.Module;
import thunder.hack.features.modules.client.ClickGui;
import thunder.hack.features.modules.client.HudEditor;
import thunder.hack.gui.font.FontRenderers;
import thunder.hack.utility.render.Render2DEngine;
import thunder.hack.utility.render.animation.AnimationUtility;
import thunder.hack.utility.render.animation.EaseOutBack;

import java.awt.*;
import java.util.List;
import java.util.Objects;

import static thunder.hack.features.modules.Module.mc;
import static thunder.hack.features.modules.client.ClientSettings.isRu;

public class ClickGUI extends Screen {
    public static List<AbstractCategory> windows;
    public static boolean anyHovered;

    private boolean firstOpen;
    private float scrollY, closeAnimation, prevYaw, prevPitch, closeDirectionX, closeDirectionY;
    public static boolean close = false, imageDirection;

    public static String currentDescription = "";
    public EaseOutBack imageAnimation = new EaseOutBack(6);

    public ClickGUI() {
        super(Text.of("NewClickGUI"));
        windows = Lists.newArrayList();
        firstOpen = true;
        this.setInstance();
    }

    private static ClickGUI INSTANCE = new ClickGUI();

    public static ClickGUI getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new ClickGUI();
        }

        imageDirection = true;

        return INSTANCE;
    }

    public static ClickGUI getClickGui() {
        windows.forEach(AbstractCategory::init);
        return ClickGUI.getInstance();
    }

    private void setInstance() {
        INSTANCE = this;
    }

    @Override
    protected void init() {
        if (firstOpen) {
            int windowWidth = 120;
            int windowHeight = 300;
            int spacing = 16;
            int categories = (int) Managers.MODULE.getCategories().stream()
                    .filter(c -> c != Module.Category.HUD && c != Module.Category.COLORS).count();
            float totalWidth = categories * windowWidth + (categories - 1) * spacing;
            float startX = mc.getWindow().getScaledWidth() / 2f - totalWidth / 2f;
            float startY = mc.getWindow().getScaledHeight() / 2f - windowHeight / 2f;
            float offset = 0;
            for (final Module.Category category : Managers.MODULE.getCategories()) {
                if (category == Module.Category.HUD || category == Module.Category.COLORS) continue;
                Category window = new Category(category, Managers.MODULE.getModulesByCategory(category), startX + offset, startY, windowWidth, 24);
                window.setOpen(true);
                windows.add(window);
                offset += windowWidth + spacing;
            }
            // Panel Colors osobno po lewej stronie
            Category colorsWindow = new Category(Module.Category.COLORS, Managers.MODULE.getModulesByCategory(Module.Category.COLORS), 8, startY, windowWidth, 24);
            colorsWindow.setOpen(true);
            windows.add(colorsWindow);
            firstOpen = false;
        } else {
            int windowWidth = 120;
            int windowHeight = 300;
            int spacing = 16;
            int mainCount = (int) windows.stream().filter(w -> w instanceof Category cw && !cw.getName().equals("Colors")).count();
            float totalWidth = mainCount * windowWidth + (mainCount - 1) * spacing;
            float startX = mc.getWindow().getScaledWidth() / 2f - totalWidth / 2f;
            float startY = mc.getWindow().getScaledHeight() / 2f - windowHeight / 2f;
            float offset = 0;
            for (AbstractCategory w : windows) {
                if (w instanceof Category cw && cw.getName().equals("Colors")) {
                    w.setX(8);
                    w.setY(startY);
                } else {
                    w.setX(startX + offset);
                    w.setY(startY);
                    offset += windowWidth + spacing;
                }
            }
        }
        windows.forEach(AbstractCategory::init);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void tick() {
        windows.forEach(AbstractCategory::tick);
        imageAnimation.update(imageDirection);

        if (close) {
            if (mc.player != null) {
                if (mc.player.getPitch() > prevPitch)
                    closeDirectionY = (prevPitch - mc.player.getPitch()) * 300;

                if (mc.player.getPitch() < prevPitch)
                    closeDirectionY = (prevPitch - mc.player.getPitch()) * 300;

                if (mc.player.getYaw() > prevYaw)
                    closeDirectionX = (prevYaw - mc.player.getYaw()) * 300;

                if (mc.player.getYaw() < prevYaw)
                    closeDirectionX = (prevYaw - mc.player.getYaw()) * 300;
            }

            if (closeDirectionX < 1 && closeDirectionY < 1 && closeAnimation > 2)
                closeDirectionY = -3000;

            closeAnimation++;
            if (closeAnimation > 6) {
                close = false;
                windows.forEach(AbstractCategory::restorePos);
                close();
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        anyHovered = false;
        // Półprzezroczyste tło w morskim kolorze
        Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), 0, 0, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight(), new Color(0, 128, 128, 120));
        if (closeAnimation <= 6) {
            windows.forEach(w -> {
                w.setX((float) (w.getX() + closeDirectionX * AnimationUtility.deltaTime()));
                w.setY((float) (w.getY() + closeDirectionY * AnimationUtility.deltaTime()));
            });
        }
        if (Module.fullNullCheck())
            renderBackground(context, mouseX, mouseY, delta);
        if (ModuleManager.clickGui.scrollMode.getValue() == ClickGui.scrollModeEn.Old) {
            // Scroll disabled - all fixed in center
        } else for (AbstractCategory window : windows)
            if (scrollY != 0)
                window.setModuleOffset(scrollY, mouseX, mouseY);
        scrollY = 0;
        windows.forEach(w -> w.render(context, mouseX, mouseY, delta));
        // Opisy i tipsy - uproszczone
        if (!Objects.equals(currentDescription, "") && ModuleManager.clickGui.descriptions.getValue()) {
            float descWidth = FontRenderers.sf_medium.getStringWidth(currentDescription) + 12;
            float descHeight = 14;
            // Morski kolor tła tooltipa
            Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), mouseX + 7, mouseY + 5, descWidth, descHeight, new Color(0, 180, 170, 200));
            // Jasny morski kolor tekstu
            FontRenderers.sf_medium.drawString(new net.minecraft.client.util.math.MatrixStack(), currentDescription, mouseX + 13, mouseY + 11, new Color(200, 255, 255).getRGB());
            currentDescription = "";
        }
        if (ModuleManager.clickGui.tips.getValue() && !close) {
            String tipsText = isRu() ? "..." : "Left Mouse Click to enable module\nRight Mouse Click to open module settings\nMiddle Mouse Click to bind module";
            // Morski kolor tła tipsów
            Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), 3, mc.getWindow().getScaledHeight() - 82, 220, 60, new Color(0, 128, 128, 200));
            // Jasny morski kolor tekstu
            FontRenderers.sf_medium.drawString(new net.minecraft.client.util.math.MatrixStack(), tipsText, 5, mc.getWindow().getScaledHeight() - 80, new Color(200, 255, 255).getRGB());
        }
        if (!HudElement.anyHovered && !ClickGUI.anyHovered)
            if (GLFW.glfwGetPlatform() != GLFW.GLFW_PLATFORM_WAYLAND) {
                GLFW.glfwSetCursor(mc.getWindow().getHandle(), GLFW.glfwCreateStandardCursor(GLFW.GLFW_ARROW_CURSOR));
            }

    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollY += (int) (verticalAmount * 5D);
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        windows.forEach(w -> {
            w.mouseClicked((int) mouseX, (int) mouseY, button);
            windows.forEach(w1 -> {
                if (w.dragging && w != w1) w1.dragging = false;
            });
        });
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        //   if (!setup && ConfigManager.firstLaunch) return false;
        windows.forEach(w -> w.mouseReleased((int) mouseX, (int) mouseY, button));
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean charTyped(char key, int modifier) {
        windows.forEach(w -> w.charTyped(key, modifier));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        windows.forEach(w -> w.keyTyped(keyCode));

        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (mc.player == null || !ModuleManager.clickGui.closeAnimation.getValue()) {
                imageDirection = false;
                imageAnimation.reset();
                super.keyPressed(keyCode, scanCode, modifiers);
                return true;
            }

            if (close)
                return true;

            imageDirection = false;

            windows.forEach(AbstractCategory::savePos);

            closeDirectionX = 0;
            closeDirectionY = 0;

            close = true;
            mc.mouse.lockCursor();

            closeAnimation = 0;
            if (mc.player != null) {
                prevYaw = mc.player.getYaw();
                prevPitch = mc.player.getPitch();
            }
            return true;
        }

        return false;
    }
}
