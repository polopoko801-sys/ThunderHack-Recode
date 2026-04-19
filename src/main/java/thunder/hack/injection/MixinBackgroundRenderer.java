package thunder.hack.injection;

// BackgroundRenderer and fog shader uniforms were removed in MC 1.21.11+
// Fog control via RenderSystem.setShaderFogStart/End/Color no longer exists
// This mixin is disabled until fog API is rewritten for MC 1.21.11
public class MixinBackgroundRenderer {
}
