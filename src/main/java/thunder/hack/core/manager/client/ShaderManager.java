package thunder.hack.core.manager.client;

import net.minecraft.client.gl.PostEffectProcessor;
import thunder.hack.core.manager.IManager;

public class ShaderManager implements IManager {

    public enum Shader {
        Default, Gradient, Smoke
    }

    public boolean fullNullCheck() {
        return mc == null || mc.world == null || mc.player == null;
    }

    public PostEffectProcessor getShaderOutline(Shader shader) {
        // PostEffectProcessor loading API changed completely in MC 1.21.11+
        return null;
    }

    public void setupShader(Shader shaderType, PostEffectProcessor processor) {
        // No-op: post-effect shader rendering API changed in MC 1.21.11+
    }

    public void renderShader(Runnable renderAction, Shader shader) {
        if (fullNullCheck()) return;
        renderAction.run();
    }

    public void reloadShaders() {
        // No-op
    }
}
