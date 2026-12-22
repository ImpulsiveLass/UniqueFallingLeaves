package net.impulse.uniquefallingleaves.init;

import net.impulse.uniquefallingleaves.UniqueFallingLeaves;
import net.impulse.uniquefallingleaves.config.LeafSettingsEntry;
import net.impulse.uniquefallingleaves.init.ClientMod;
import net.impulse.uniquefallingleaves.util.LeafUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

public class EventHandler {
    public EventHandler() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    private static long lastTickLogNs = 0L;
    private static int tickLeafHits = 0;
    private static int tickSpawnCalls = 0;

    @SubscribeEvent
    public void onAttackLeavesBlock(PlayerInteractEvent.LeftClickBlock e) {
        BlockState state;
        LeafSettingsEntry leafSettings;
        if (e.getLevel().isClientSide && ((leafSettings = ClientMod.getLeafSetting(ForgeRegistries.BLOCKS.getKey((state = e.getLevel().getBlockState(e.getPos())).getBlock()))) != null || state.getBlock() instanceof LeavesBlock)) {
            for (int i = 0; i < 3; ++i) {
                if (!e.getEntity().getRandom().nextBoolean()) continue;
                LeafUtil.trySpawnLeafParticle(state, e.getLevel(), e.getPos(), e.getEntity().getRandom(), leafSettings);
            }
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        if (level == null || player == null || mc.isPaused()) return;

        RandomSource random = level.random;
        BlockPos origin = player.blockPosition();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        int radius = 64;
        int samples = 640;

        for (int i = 0; i < samples; i++) {
            int dx = random.nextInt(radius * 2 + 1) - radius;
            int dy = random.nextInt(49) - 16;
            int dz = random.nextInt(radius * 2 + 1) - radius;
            pos.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);

            if (!level.isLoaded(pos)) continue;
            BlockState state = level.getBlockState(pos);
            if (!LeafUtil.isLeafBlock(state, true)) continue;

            // Fast pre-check before registry lookup & collision box work
            if (LeafUtil.isLeafBlock(level.getBlockState(pos.below()), true)) continue;

            ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(state.getBlock());
            LeafSettingsEntry leafSettings = ClientMod.getLeafSetting(blockId);
            double spawnChance = leafSettings != null ? leafSettings.spawnRateFactor() : 1.0;

            double configRate = leafSettings != null && leafSettings.considerAsConifer()
                    ? FallingLeavesConfig.CONFIG.coniferLeafSpawnRate.get()
                    : FallingLeavesConfig.CONFIG.leafSpawnRate.get();

            double modifier = LeafUtil.getSeasonModifier(configRate * 0.1, level);
            spawnChance *= modifier;

            int spawns = 0;
            while (spawnChance > 0.0 && spawns < 4) { // cap per-hit bursts
                if (random.nextDouble() < spawnChance) {
                    LeafUtil.trySpawnLeafParticle(state, level, pos, random, leafSettings);
                    spawns++;
                }
                spawnChance -= 1.0;
            }
        }
        /*long now = System.nanoTime();
        if (now - lastTickLogNs >= 1_000_000_000L) {
            UniqueFallingLeaves.LOGGER.info(
                    "[LeafTick] origin={} radius={} samples={} leafHits={} spawnCalls={}",
                    origin, radius, samples, tickLeafHits, tickSpawnCalls
            );
            lastTickLogNs = now;
            tickLeafHits = 0;
            tickSpawnCalls = 0;
        }*/
    }
}

