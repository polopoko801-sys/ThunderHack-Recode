package thunder.hack.features.modules.render;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix3x2fStack;
import thunder.hack.features.modules.Module;
import thunder.hack.setting.Setting;

public class TotemAnimation extends Module {
    public TotemAnimation() {
        super("TotemAnimation", Category.RENDER);
    }

    private final Setting<Mode> mode = new Setting<>("Mode", Mode.FadeOut);
    private final Setting<Integer> speed = new Setting<>("Speed", 40, 1, 100);

    private ItemStack floatingItem = null;
    private int floatingItemTimeLeft;

    public void showFloatingItem(ItemStack floatingItem) {
        this.floatingItem = floatingItem;
        floatingItemTimeLeft = getTime();
    }

    @Override
    public void onUpdate() {
        if (floatingItemTimeLeft > 0) {
            --floatingItemTimeLeft;
            if (floatingItemTimeLeft == 0) {
                floatingItem = null;
            }
        }
    }

    public void renderFloatingItem(DrawContext context, float tickDelta) {
        if (floatingItem != null && floatingItemTimeLeft > 0 && !mode.is(Mode.Off)) {
            int scaledWidth = mc.getWindow().getScaledWidth();
            int scaledHeight = mc.getWindow().getScaledHeight();

            int elapsedTime = getTime() - floatingItemTimeLeft;
            float animationProgress = ((float) elapsedTime + tickDelta) / (float) getTime();
            float progressSquared = animationProgress * animationProgress;
            float progressCubed = animationProgress * progressSquared;
            float oscillationFactor = 10.25F * progressCubed * progressSquared - 24.95F * progressSquared * progressSquared + 25.5F * progressCubed - 13.8F * progressSquared + 4.0F * animationProgress;
            float oscillationRadians = oscillationFactor * 3.1415927F;
            float adjustedProgress = ((float) elapsedTime + tickDelta);
            float scale = (50.0F + 175.0F * MathHelper.sin(oscillationRadians)) / 16.0F;

            float tx = scaledWidth / 2f;
            float ty = scaledHeight / 2f;
            float angle = 0;

            switch (mode.getValue()) {
                case FadeOut -> {
                    tx += (float) (Math.sin((adjustedProgress * 112) / 180f) * 100);
                    ty += (float) (Math.cos((adjustedProgress * 112) / 180f) * 50);
                }
                case Otkisuli -> {
                    scale = (200 - adjustedProgress * 1.5f) / 16.0f;
                    angle = adjustedProgress * 2;
                }
                case Insert -> {
                    scale = (200 - adjustedProgress * 1.5f) / 16.0f;
                    angle = adjustedProgress * 3;
                }
                case Fall -> {
                    float downFactor = (float) (Math.pow(adjustedProgress, 3) * 0.2f);
                    ty += downFactor;
                    scale = (200 - adjustedProgress * 1.5f) / 16.0f;
                    angle = adjustedProgress * 5;
                }
                case Rocket -> {
                    float downFactor = (float) (Math.pow(adjustedProgress, 3) * 0.2f) - 20;
                    ty -= downFactor;
                    scale = (200 - adjustedProgress * 1.5f) / 16.0f;
                    angle = adjustedProgress * floatingItemTimeLeft * 2;
                }
                case Roll -> {
                    float rightFactor = (float) (Math.pow(adjustedProgress, 2) * 4.5f);
                    tx += rightFactor;
                    scale = (200 - adjustedProgress * 1.5f) / 16.0f;
                    angle = adjustedProgress * 40;
                }
            }

            Matrix3x2fStack matrices = context.getMatrices();
            matrices.pushMatrix();
            matrices.translate(tx, ty);
            matrices.scale(scale, scale);
            if (angle != 0) matrices.rotate((float) Math.toRadians(angle));
            context.drawItem(floatingItem, -8, -8);
            matrices.popMatrix();
        }
    }

    private int getTime() {
        int invertedSpeed = 101 - speed.getValue();
        if (mode.is(Mode.FadeOut)) return invertedSpeed / 4;
        if (mode.is(Mode.Insert)) return invertedSpeed / 2;
        return invertedSpeed;
    }

    private enum Mode {
        FadeOut, Size, Otkisuli, Insert, Fall, Rocket, Roll, Off
    }
}
