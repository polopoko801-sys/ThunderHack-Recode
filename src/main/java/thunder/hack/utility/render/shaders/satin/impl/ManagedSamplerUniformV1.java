/*
 * Satin
 * Copyright (C) 2019-2024 Ladysnake
 *
 * Stubbed for MC 1.21.11+ compatibility.
 */
package thunder.hack.utility.render.shaders.satin.impl;

import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.texture.AbstractTexture;

public final class ManagedSamplerUniformV1 extends ManagedSamplerUniformBase {
    public ManagedSamplerUniformV1(String name) {
        super(name);
    }

    @Override
    public void set(AbstractTexture texture) {
        this.set((Object) texture);
    }

    @Override
    public void set(Framebuffer textureFbo) {
        this.set((Object) textureFbo);
    }

    @Override
    public void set(int textureName) {
        this.set((Object) textureName);
    }

    @Override
    protected void set(Object value) {
        this.cachedValue = value;
    }
}
