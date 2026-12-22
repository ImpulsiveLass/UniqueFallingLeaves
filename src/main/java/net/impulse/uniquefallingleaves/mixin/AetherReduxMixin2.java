package net.impulse.uniquefallingleaves.mixin;

import net.impulse.uniquefallingleaves.config.LeafSettingsEntry;
import net.impulse.uniquefallingleaves.init.ClientMod;
import net.impulse.uniquefallingleaves.init.FallingLeavesConfig;
import net.impulse.uniquefallingleaves.util.LeafUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;
import net.zepalesque.redux.block.natural.FallingLeafParticleLeavesBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(value=Dist.CLIENT)
@Mixin(value={FallingLeafParticleLeavesBlock.class})
public abstract class AetherReduxMixin2 {
    @Inject(method={"animateTick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        ci.cancel();
        /*LeafSettingsEntry leafSettings = ClientMod.getLeafSetting(ForgeRegistries.BLOCKS.getKey(state.getBlock()));
        double spawnChance = 1.0;
        double modifier = FallingLeavesConfig.CONFIG.leafSpawnRate.get();
        if (leafSettings != null) {
            spawnChance = leafSettings.spawnRateFactor();
            if (leafSettings.considerAsConifer()) {
                modifier = FallingLeavesConfig.CONFIG.coniferLeafSpawnRate.get();
            }
        }
        modifier = modifier / 10.0 / 75.0;
        modifier = LeafUtil.getSeasonModifier(modifier, level);
        spawnChance *= modifier;
        while (spawnChance > 0.0) {
            if (random.nextDouble() < spawnChance) {
                LeafUtil.trySpawnLeafParticle(state, level, pos, random, leafSettings);
            }
            spawnChance -= 1.0;
        }*/
    }
}

