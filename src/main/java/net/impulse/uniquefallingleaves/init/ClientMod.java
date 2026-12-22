package net.impulse.uniquefallingleaves.init;

import net.impulse.uniquefallingleaves.config.LeafSettingsEntry;
import net.impulse.uniquefallingleaves.data.LeafSettingGenerator;
import net.impulse.uniquefallingleaves.data.LeafSettingLoader;
import net.impulse.uniquefallingleaves.data.LeafTypeLoader;
import net.impulse.uniquefallingleaves.init.FallingLeavesConfig;
import net.impulse.uniquefallingleaves.util.TextureCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public class ClientMod {
    public static final ResourceLocation DEFAULT = new ResourceLocation("uniquefallingleaves", "default");
    public static final ResourceLocation CONIFER = new ResourceLocation("uniquefallingleaves", "conifer");
    private static LeafTypeLoader leafTypeLoader;
    private static LeafSettingLoader treeValueLoader;

    public static SpriteSet getSpriteForLeafType(ResourceLocation leafType) {
        return leafTypeLoader.getSpriteSet(leafType);
    }

    public static LeafSettingsEntry getLeafSetting(ResourceLocation location) {
        return treeValueLoader.getLeafSetting(location);
    }

    private static void gatherData(GatherDataEvent event) {
        event.getGenerator().addProvider(event.includeClient(), (DataProvider)new LeafSettingGenerator(event.getGenerator().getPackOutput()));
    }

    public static void setupClient() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.addListener(ClientMod::gatherData);
        bus.addListener(ClientMod::registerReloadListeners);
        bus.addListener(ClientMod::onReload);
        FallingLeavesConfig.registerConfigs();
    }

    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        leafTypeLoader = new LeafTypeLoader(Minecraft.getInstance().getTextureManager());
        event.registerReloadListener(leafTypeLoader);
        treeValueLoader = new LeafSettingLoader();
        event.registerReloadListener(treeValueLoader);
    }

    public static void onReload(TextureStitchEvent.Post event) {
        TextureCache.INST.clear();
    }
}

