package net.impulse.uniquefallingleaves.mixin;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.texture.TextureAtlas;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={ParticleEngine.class})
public interface ParticleEngineAccessor {
    @Accessor(value="textureAtlas")
    TextureAtlas getTextureAtlas();
}

