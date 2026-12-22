package net.impulse.uniquefallingleaves.mixin;

import net.impulse.uniquefallingleaves.util.Wind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Minecraft.class})
public class MinecraftClientMixin {
    @Inject(method={"setLevel(Lnet/minecraft/client/multiplayer/ClientLevel;)V"}, at={@At(value="HEAD")})
    public void joinWorld(ClientLevel world, CallbackInfo ci) {
        Wind.init();
    }
}

