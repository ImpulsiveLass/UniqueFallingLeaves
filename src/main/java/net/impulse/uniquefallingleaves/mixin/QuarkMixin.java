package net.impulse.uniquefallingleaves.mixin;

import net.impulse.uniquefallingleaves.config.LeafSettingsEntry;
import net.impulse.uniquefallingleaves.init.ClientMod;
import net.impulse.uniquefallingleaves.init.FallingLeavesConfig;
import net.impulse.uniquefallingleaves.util.LeafUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.violetmoon.quark.content.world.block.BlossomLeavesBlock;

@Mixin(value={BlossomLeavesBlock.class})
public abstract class QuarkMixin {
    @Inject(
            method = "animateTick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )    private void animateTick(BlockState stateIn, Level worldIn, BlockPos pos, @NotNull RandomSource rand, CallbackInfo ci) {
        ci.cancel();
        /*LeafSettingsEntry leafSettings = ClientMod.getLeafSetting(ForgeRegistries.BLOCKS.getKey(stateIn.getBlock()));
        double spawnChance = 1.0;
        double modifier = FallingLeavesConfig.CONFIG.leafSpawnRate.get();
        if (leafSettings != null) {
            spawnChance = leafSettings.spawnRateFactor();
            if (leafSettings.considerAsConifer()) {
                modifier = FallingLeavesConfig.CONFIG.coniferLeafSpawnRate.get();
            }
        }
        modifier = modifier / 10.0 / 75.0;
        modifier = LeafUtil.getSeasonModifier(modifier, worldIn);
        spawnChance *= modifier;
        while (spawnChance > 0.0) {
            if (rand.nextDouble() < spawnChance) {
                LeafUtil.trySpawnLeafParticle(stateIn, worldIn, pos, rand, leafSettings);
            }
            spawnChance -= 1.0;
        }*/
    }
}

