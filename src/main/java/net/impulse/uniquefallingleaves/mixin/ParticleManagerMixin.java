package net.impulse.uniquefallingleaves.mixin;

import net.impulse.uniquefallingleaves.util.Wind;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(value=Dist.CLIENT)
@Mixin(value={ParticleEngine.class})
public class ParticleManagerMixin {
    @Shadow
    protected ClientLevel f_107287_;

    @Inject(at={@At(value="HEAD")}, method={"tick()V"})
    public void tick(CallbackInfo ci) {
        Wind.tick(this.f_107287_);
    }
}

