package thunder.hack.gui.clickui;

import org.lwjgl.opengl.GL11;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.util.Identifier;
import thunder.hack.features.modules.Module;
import thunder.hack.features.modules.client.ClickGui;
import thunder.hack.features.modules.client.ColorGui;

import thunder.hack.features.modules.client.HudEditor;
import thunder.hack.gui.clickui.impl.SearchBar;
import thunder.hack.gui.font.FontRenderers;
import thunder.hack.utility.render.Render2DEngine;
import thunder.hack.utility.render.animation.AnimationUtility;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Category extends AbstractCategory {
    private final Identifier ICON;

    private boolean scrollHover;
    private final List<AbstractButton> buttons;

    public float catHeight;

    // Scroll offset for modules
    private float scrollOffset = 0;
    private final float maxVisibleHeight = 260;

    public Category(Module.Category category, ArrayList<Module> features, float x, float y, float width, float height) {
        super(category.getName(), x, y, width, height);
        buttons = new ArrayList<>();
        ICON = Identifier.of("thunderhack", "textures/gui/headers/" + (Module.Category.isCustomCategory(category) ? "stock" : category.getName().toLowerCase()) + ".png");

        if (category.getName().equals("Client"))
            buttons.add(new SearchBar());

        features.forEach(feature -> buttons.add(new ModuleButton(feature)));
    }

    @Override
    public void init() {
        buttons.forEach(AbstractButton::init);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        setWidth(120);
        scrollHover = Render2DEngine.isHovered(mouseX, mouseY, getX(), getY() + height, width, catHeight + 20);
        new net.minecraft.client.util.math.MatrixStack().push();
        float height1 = Math.min((float) getButtonsHeight(), maxVisibleHeight);
        catHeight = AnimationUtility.fast(catHeight, height1, 30f);
        Color windowColor = ColorGui.bgColor.getValue().getColorObject();
        Color borderColor = ColorGui.sepColor.getValue().getColorObject();
        Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), getX(), getY() + height, width, catHeight + 5, windowColor);
        Render2DEngine.drawRectWithOutline(new net.minecraft.client.util.math.MatrixStack(), getX(), getY() + height, width, catHeight + 5, windowColor, borderColor);
        // Scissor for scroll
        context.enableScissor((int)getX(), (int)(getY() + height), (int)(getX() + width), (int)(getY() + height + maxVisibleHeight));
        float buttonY = getY() + height + 8 - scrollOffset;
        float colWidth = (width - 18) / 2f;
        int col = 0;
        int row = 0;
        for (int i = 0; i < buttons.size(); i++) {
            AbstractButton button = buttons.get(i);
            if (button instanceof ModuleButton mb && SearchBar.listening && !mb.module.getName().toLowerCase().contains(SearchBar.moduleName.toLowerCase()))
                continue;
            float bx = getX() + 6 + (col * (colWidth + 6));
            float by = buttonY + (row * 22);
            if (by + 18 > getY() + height && by < getY() + height + maxVisibleHeight) {
                button.setX(bx);
                button.setY(by);
                button.setWidth(colWidth);
                button.setHeight(18);
                button.render(context, mouseX, mouseY, delta);
            } else {
                button.setX(-1000);
                button.setY(-1000);
            }
            col++;
            if (col == 2) {
                col = 0;
                row++;
            }
        }
        context.disableScissor();
        Render2DEngine.drawRectWithOutline(new net.minecraft.client.util.math.MatrixStack(), getX(), getY(), width, height, windowColor, borderColor);
        FontRenderers.sf_medium_modules.drawCenteredString(new net.minecraft.client.util.math.MatrixStack(), getName(), getX() + width / 2, (int)getY() + height / 2 - 3, ColorGui.textColor.getValue().getColor());
        new net.minecraft.client.util.math.MatrixStack().pop();
        updatePosition();
    }

    // Blokada zamykania i przesuwania kategorii
    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) {
        // NIE wywołujemy super.mouseClicked, nie ustawiamy dragging!
        if (isOpen() && scrollHover)
            buttons.forEach(b -> b.mouseClicked(mouseX, mouseY, button));
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {
        // NIE wywołujemy super.mouseReleased, nie ustawiamy dragging!
        if (isOpen())
            buttons.forEach(b -> b.mouseReleased(mouseX, mouseY, button));
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (scrollHover) {
            float maxScroll = (float) Math.max(0, getButtonsHeight() - maxVisibleHeight);
            scrollOffset -= (float) amount * 20f;
            if (scrollOffset < 0) scrollOffset = 0;
            if (scrollOffset > maxScroll) scrollOffset = maxScroll;
            return true;
        }
        return false;
    }

    @Override
    public boolean keyTyped(int keyCode) {
        if (isOpen()) {
            for (AbstractButton button : buttons) {
                button.keyTyped(keyCode);
            }
        }
        return false;
    }

    @Override
    public void charTyped(char key, int keyCode) {
        if (isOpen()) {
            for (AbstractButton button : buttons) {
                button.charTyped(key, keyCode);
            }
        }
    }

    @Override
    public void onClose() {
        super.onClose();
        buttons.forEach(AbstractButton::onGuiClosed);
    }

    @Override
    public void tick() {
        buttons.forEach(AbstractButton::tick);
    }

    private void updatePosition() {
        float offsetY = 0;
        float openY = 0;
        for (AbstractButton button : buttons) {
            if (button instanceof ModuleButton mb && SearchBar.listening && !mb.module.getName().toLowerCase().contains(SearchBar.moduleName.toLowerCase())) {
                continue;
            }
            button.setTargetOffset(offsetY);
            if (button instanceof ModuleButton mbutton) {
                if (mbutton.isOpen()) {
                    for (AbstractElement element : mbutton.getElements()) {
                        if (element.isVisible())
                            offsetY += element.getHeight();
                    }
                    offsetY += 2f;
                }
            }
            offsetY += button.getHeight() + openY;
        }
    }

    public void hudClicked(Module module) {
        for (AbstractButton button : buttons) {
            if (button instanceof ModuleButton mbutton && mbutton.module == module)
                mbutton.setOpen(true);
        }
    }

    public double getButtonsHeight() {
        double height = 8;
        for (AbstractButton button : buttons) {
            if (button instanceof ModuleButton mb && SearchBar.listening && !mb.module.getName().toLowerCase().contains(SearchBar.moduleName.toLowerCase()))
                continue;

            if (button instanceof ModuleButton mbutton) {
                if (mbutton.isOpen())
                    height += 2f;
                height += mbutton.getElementsHeight();
            }

            height += button.getHeight();
        }
        return height;
    }
}
