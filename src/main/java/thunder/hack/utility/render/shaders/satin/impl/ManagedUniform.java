/*
 * Satin
 * Copyright (C) 2019-2024 Ladysnake
 *
 * Stubbed for MC 1.21.11+ compatibility — GlUniform API changed completely.
 */
package thunder.hack.utility.render.shaders.satin.impl;

import thunder.hack.utility.render.shaders.satin.api.managed.uniform.*;
import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.client.gl.ShaderProgram;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.List;

public final class ManagedUniform extends ManagedUniformBase implements
        Uniform1i, Uniform2i, Uniform3i, Uniform4i,
        Uniform1f, Uniform2f, Uniform3f, Uniform4f,
        UniformMat4 {

    private final int count;

    public ManagedUniform(String name, int count) {
        super(name);
        this.count = count;
    }

    @Override
    public boolean findUniformTargets(List<PostEffectPass> shaders) {
        return false;
    }

    @Override
    public boolean findUniformTarget(ShaderProgram shader) {
        return false;
    }

    @Override public void set(int v) {}
    @Override public void set(int v0, int v1) {}
    @Override public void set(int v0, int v1, int v2) {}
    @Override public void set(int v0, int v1, int v2, int v3) {}
    @Override public void set(float v) {}
    @Override public void set(float v0, float v1) {}
    @Override public void set(Vector2f v) {}
    @Override public void set(float v0, float v1, float v2) {}
    @Override public void set(Vector3f v) {}
    @Override public void set(float v0, float v1, float v2, float v3) {}
    @Override public void set(Vector4f v) {}
    @Override public void set(Matrix4f v) {}
    @Override public void setFromArray(float[] values) {}
}
