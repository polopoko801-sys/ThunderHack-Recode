package thunder.hack.features.modules.movement;

import meteordevelopment.orbit.EventHandler;
import thunder.hack.events.impl.EventKeyboardInput;
import thunder.hack.features.modules.Module;
import thunder.hack.setting.Setting;

public class AutoWalk extends Module {
    public AutoWalk() {
        super("AutoWalk", Category.MOVEMENT);
    }

    @EventHandler
    public void onKey(EventKeyboardInput e) {
        mc.player.input.movementForward = 1f;
    }
}
