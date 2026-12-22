package net.impulse.uniquefallingleaves.init;

import net.impulse.uniquefallingleaves.config.ClientConfig;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.IConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import org.apache.commons.lang3.tuple.Pair;

public class FallingLeavesConfig {
    public static final ClientConfig CONFIG;
    private static final ForgeConfigSpec clientSpec;

    public static void registerConfigs() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, clientSpec);
    }

    static {
        Pair specPair = new ForgeConfigSpec.Builder().configure(ClientConfig::new);
        clientSpec = (ForgeConfigSpec)specPair.getRight();
        CONFIG = (ClientConfig)specPair.getLeft();
    }
}

