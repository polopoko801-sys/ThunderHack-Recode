package thunder.hack.features.modules.misc;

import meteordevelopment.orbit.EventHandler;
import meteordevelopment.orbit.EventPriority;
import thunder.hack.core.Managers;
import thunder.hack.events.impl.EventKeyboardInput;
import thunder.hack.events.impl.PlayerUpdateEvent;
import thunder.hack.features.modules.Module;
import thunder.hack.setting.Setting;
import thunder.hack.utility.Timer;
import thunder.hack.utility.player.MovementUtility;

import java.util.concurrent.ThreadLocalRandom;

public class AntiAFK extends Module {
    public AntiAFK() {
        super("AntiAFK", Category.MISC);
    }

    private final Setting<Boolean> onlyWhenAfk = new Setting<>("OnlyWhenAFK", false);
    private final Setting<Boolean> command = new Setting<>("Command", false);
    private final Setting<Boolean> move = new Setting<>("Move", false);
    private final Setting<Boolean> spin = new Setting<>("Spin", false);
    private final Setting<Float> rotateSpeed = new Setting<>("RotateSpeed", 5f, 1f, 7f);
    private final Setting<Boolean> jump = new Setting<>("Jump", false);
    private final Setting<Boolean> swing = new Setting<>("Swing", false);
    private final Setting<Boolean> alwayssneak = new Setting<>("AlwaysSneak", false);

    private Timer inactiveTime = new Timer();

    @Override
    public void onEnable() {
        if (alwayssneak.getValue())
            mc.options.sneakKey.setPressed(true);
    }

    @EventHandler
    @SuppressWarnings("unused")
    public void onKeyboardInput(EventKeyboardInput e) {
        if (mc.player != null && !MovementUtility.isMoving() && move.getValue() && isAfk()) {
            float angleToRad = (float) Math.toRadians(9 * (mc.player.age % 40));

            float sin = (float) Math.clamp(Math.sin(angleToRad), -1, 1);
            float cos = (float) Math.clamp(Math.cos(angleToRad), -1, 1);

            mc.player.input.movementForward = Math.round(sin);
            mc.player.input.movementSideways = Math.round(cos);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onUpdate(PlayerUpdateEvent e) {
        if (isActive()) inactiveTime.reset();

        if (!isAfk()) return;

        if (move.getValue())
            mc.player.setSprinting(false);

        if (spin.getValue()) {
            double gcdFix = (Math.pow(mc.options.getMouseSensitivity().getValue() * 0.6 + 0.2, 3.0)) * 1.2;
            float newYaw = mc.player.getYaw() + rotateSpeed.getValue();
            mc.player.setYaw((float) (newYaw - (newYaw - mc.player.getYaw()) % gcdFix));
        }

        if (jump.getValue() && mc.player.isOnGround())
            mc.player.jump();

        if (swing.getValue() && ThreadLocalRandom.current().nextInt(99) == 0)
            mc.player.swingHand(mc.player.getActiveHand());

        if (command.getValue() && ThreadLocalRandom.current().nextInt(99) == 0)
            mc.player.networkHandler.sendChatCommand("qwerty");
    }

    @Override
    public void onDisable() {
        if (alwayssneak.getValue())
            mc.options.sneakKey.setPressed(false);
    }

    private boolean isAfk() {
        return !onlyWhenAfk.getValue() || inactiveTime.passedS(10);
    }

    private boolean isActive() {
        return mc.options.forwardKey.isPressed() || mc.options.leftKey.isPressed() || mc.options.rightKey.isPressed() || mc.options.backKey.isPressed();
    }
}
