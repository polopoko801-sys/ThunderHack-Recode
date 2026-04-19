package thunder.hack.features.hud.impl;

import org.lwjgl.opengl.GL11;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.RotationAxis;
import thunder.hack.ThunderHack;
import thunder.hack.core.Managers;
import thunder.hack.core.manager.client.ModuleManager;
import thunder.hack.gui.font.FontRenderers;
import thunder.hack.features.hud.HudElement;
import thunder.hack.features.modules.client.HudEditor;
import thunder.hack.features.modules.client.Media;
import thunder.hack.features.modules.misc.NameProtect;
import thunder.hack.setting.Setting;
import thunder.hack.utility.render.Render2DEngine;
import thunder.hack.utility.render.Render3DEngine;
import thunder.hack.utility.render.TextUtil;
import thunder.hack.utility.render.TextureStorage;

import java.awt.*;

public class WaterMark extends HudElement {
    public WaterMark() {
        super("WaterMark", 100, 35);
    }

    public static final Setting<Mode> mode = new Setting<>("Mode", Mode.Big);
    private final Setting<Boolean> ru = new Setting<>("RU", false);

    private final TextUtil textUtil = new TextUtil(
            "ТандерХак",
            "ГромХак",
            "ГрозаКлиент",
            "ТандерХуй",
            "ТандерХряк",
            "ТандерХрюк",
            "ТиндерХак",
            "ТундраХак",
            "ГромВзлом"
    );

    private enum Mode {
        Big, Small, Classic, BaltikaClient
    }

    public void onRender2D(DrawContext context) {
        super.onRender2D(context);
        String username = ((ModuleManager.media.isEnabled() && Media.nickProtect.getValue()) || ModuleManager.nameProtect.isEnabled()) ? (ModuleManager.nameProtect.isEnabled() ? NameProtect.getCustomName() : "Protected") : mc.getSession().getUsername();

        if (mode.getValue() == Mode.Big) {
            Render2DEngine.drawHudBase(new net.minecraft.client.util.math.MatrixStack(), getPosX(), getPosY(), 106, 30, HudEditor.hudRound.getValue());
            FontRenderers.thglitch.drawString(new net.minecraft.client.util.math.MatrixStack(), "GOMBAL", getPosX() + 5.5, getPosY() + 5, -1);
            setBounds(getPosX(), getPosY(), 106, 30);
        } else if (mode.getValue() == Mode.Small) {
            if (HudEditor.hudStyle.is(HudEditor.HudStyle.Blurry)) {
                float offset1 = FontRenderers.sf_bold.getStringWidth(username) + 72;
                float offset2 = FontRenderers.sf_bold.getStringWidth((mc.isInSingleplayer() ? "SinglePlayer" : mc.getNetworkHandler().getServerInfo().address));
                float offset3 = (Managers.PROXY.isActive() ? FontRenderers.sf_bold.getStringWidth(Managers.PROXY.getActiveProxy().getName()) + 11 : 0);

                Render2DEngine.drawRoundedBlur(new net.minecraft.client.util.math.MatrixStack(), getPosX(), getPosY(), 50f, 15f, 3, HudEditor.blurColor.getValue().getColorObject());
                Render2DEngine.drawRoundedBlur(new net.minecraft.client.util.math.MatrixStack(), getPosX() + 55, getPosY(), offset1 + offset2 - 36 + offset3, 15f, 3, HudEditor.blurColor.getValue().getColorObject());

                Render2DEngine.setupRender();

                Render2DEngine.drawRect(new net.minecraft.client.util.math.MatrixStack(), getPosX() + 13, getPosY() + 1.5f, 0.5f, 11, new Color(0x44FFFFFF, true));

                FontRenderers.sf_bold.drawGradientString(new net.minecraft.client.util.math.MatrixStack(), "Gombal", getPosX() + 18, getPosY() + 5, 20);

                //RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
                //RenderSystem.setShaderTexture(0, TextureStorage.star);
                Render2DEngine.renderGradientTexture(new net.minecraft.client.util.math.MatrixStack(), getPosX() + 1, getPosY() + 2, 11, 11, 0, 0, 128, 128, 128, 128,
                        HudEditor.getColor(270), HudEditor.getColor(0), HudEditor.getColor(180), HudEditor.getColor(90));

                //RenderSystem.setShaderTexture(0, TextureStorage.playerIcon);
                Render2DEngine.renderGradientTexture(new net.minecraft.client.util.math.MatrixStack(), getPosX() + 58, getPosY() + 3, 8, 8, 0, 0, 128, 128, 128, 128,
                        HudEditor.getColor(270), HudEditor.getColor(0), HudEditor.getColor(180), HudEditor.getColor(90));

                //RenderSystem.setShaderTexture(0, TextureStorage.serverIcon);
                Render2DEngine.renderGradientTexture(new net.minecraft.client.util.math.MatrixStack(), getPosX() + offset1, getPosY() + 2, 10, 10, 0, 0, 128, 128, 128, 128,
                        HudEditor.getColor(270), HudEditor.getColor(0), HudEditor.getColor(180), HudEditor.getColor(90));

                if (Managers.PROXY.isActive()) {
                    //RenderSystem.setShaderTexture(0, TextureStorage.proxyIcon);
                    Render2DEngine.renderGradientTexture(new net.minecraft.client.util.math.MatrixStack(), getPosX() + offset1 + offset2 + 16, getPosY() + 2, 10, 10, 0, 0, 128, 128, 128, 128,
                            HudEditor.getColor(270), HudEditor.getColor(0), HudEditor.getColor(180), HudEditor.getColor(90));

                    FontRenderers.sf_bold.drawString(new net.minecraft.client.util.math.MatrixStack(), Managers.PROXY.getActiveProxy().getName(), getPosX() + offset1 + offset2 + 28, getPosY() + 5, -1);
                }

                Render2DEngine.endRender();

                Render2DEngine.setupRender();
                //RenderSystem.defaultBlendFunc();
                FontRenderers.sf_bold.drawString(new net.minecraft.client.util.math.MatrixStack(), username, getPosX() + 68, getPosY() + 4.5f, HudEditor.textColor.getValue().getColor());
                FontRenderers.sf_bold.drawString(new net.minecraft.client.util.math.MatrixStack(), (mc.isInSingleplayer() ? "SinglePlayer" : mc.getNetworkHandler().getServerInfo().address), getPosX() + offset1 + 13, getPosY() + 4.5f, HudEditor.textColor.getValue().getColor());
                Render2DEngine.endRender();
                setBounds(getPosX(), getPosY(), 100, 15f);
            } else {
                String info = Formatting.DARK_GRAY + "| " + Formatting.RESET + username + Formatting.DARK_GRAY + " | " + Formatting.RESET + Managers.SERVER.getPing() + " ms" + Formatting.DARK_GRAY + " | " + Formatting.RESET + (mc.isInSingleplayer() ? "SinglePlayer" : mc.getNetworkHandler().getServerInfo().address);
                float width = FontRenderers.sf_bold.getStringWidth("Gombal " + info) + 5;
                Render2DEngine.drawHudBase(new net.minecraft.client.util.math.MatrixStack(), getPosX(), getPosY(), width, 10, 3);
                FontRenderers.sf_bold.drawGradientString(new net.minecraft.client.util.math.MatrixStack(), ru.getValue() ? textUtil + " " : "Gombal ", getPosX() + 2, getPosY() + 2.5f, 10);
                FontRenderers.sf_bold.drawString(new net.minecraft.client.util.math.MatrixStack(), info, getPosX() + 2 + FontRenderers.sf_bold.getStringWidth("Gombal "), getPosY() + 2.5f, HudEditor.textColor.getValue().getColor());
                setBounds(getPosX(), getPosY(), width, 10);
            }

        } else if (mode.getValue() == Mode.BaltikaClient) {
            Render2DEngine.drawHudBase(new net.minecraft.client.util.math.MatrixStack(), getPosX(), getPosY(), 100, 64, HudEditor.hudRound.getValue());

            Render2DEngine.addWindow(new net.minecraft.client.util.math.MatrixStack(), getPosX(), getPosY(), getPosX() + 100, getPosY() + 64, 1f);
            new net.minecraft.client.util.math.MatrixStack().push();
            new net.minecraft.client.util.math.MatrixStack().translate(getPosX() + 10, getPosY() + 32, 0);
            new net.minecraft.client.util.math.MatrixStack().multiply(RotationAxis.POSITIVE_Z.rotation((float) Math.toRadians(mc.player.age * 3 + Render3DEngine.getTickDelta())));
            new net.minecraft.client.util.math.MatrixStack().translate(-(getPosX() + 10), -(getPosY() + 32), 0);
            context.drawTexture(net.minecraft.client.render.RenderPipelines.GUI_TEXTURED, TextureStorage.baltika, (int) getPosX() - 10, (int) getPosY() + 2, 0, 0, 40, 64, 40, 64);
            new net.minecraft.client.util.math.MatrixStack().pop();
            Render2DEngine.popWindow();

            FontRenderers.thglitch.drawString(new net.minecraft.client.util.math.MatrixStack(), "BALTIKA", getPosX() + 43, getPosY() + 41.5, -1);
            setBounds(getPosX(), getPosY(), 100, 64);
        } else {
            FontRenderers.monsterrat.drawGradientString(new net.minecraft.client.util.math.MatrixStack(), "Gombal v" + ThunderHack.VERSION, getPosX() + 5.5f, getPosY() + 5, 10);
            setBounds(getPosX(), getPosY(), 100, 3);
        }
    }

    @Override
    public void onUpdate() {
        textUtil.tick();
    }
}