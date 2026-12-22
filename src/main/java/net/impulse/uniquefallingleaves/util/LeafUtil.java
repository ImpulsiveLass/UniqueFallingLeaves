package net.impulse.uniquefallingleaves.util;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.impulse.uniquefallingleaves.UniqueFallingLeaves;
import net.impulse.uniquefallingleaves.config.LeafSettingsEntry;
import net.impulse.uniquefallingleaves.init.ClientMod;
import net.impulse.uniquefallingleaves.init.FallingLeavesConfig;
import net.impulse.uniquefallingleaves.mixin.NativeImageAccessor;
import net.impulse.uniquefallingleaves.particle.FallingLeafParticle;
import net.impulse.uniquefallingleaves.util.TextureCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.system.MemoryUtil;

@OnlyIn(value=Dist.CLIENT)
public class LeafUtil {
    private static final Logger LOGGER = LogManager.getLogger(UniqueFallingLeaves.class);
    private static final RandomSource renderRandom = RandomSource.create();
    private static final FallingLeafParticle.LeavesParticleFactory factory = new FallingLeafParticle.LeavesParticleFactory();
    private static final Set<ResourceLocation> COLORED_LEAF_TYPES = Set.of(new ResourceLocation("uniquefallingleaves", "oak"), new ResourceLocation("uniquefallingleaves", "jungle"), new ResourceLocation("uniquefallingleaves", "yucca"), new ResourceLocation("uniquefallingleaves", "birch"), new ResourceLocation("uniquefallingleaves", "acacia"), new ResourceLocation("uniquefallingleaves", "mangrove"), new ResourceLocation("uniquefallingleaves", "dark_oak"), new ResourceLocation("uniquefallingleaves", "spruce"), new ResourceLocation("uniquefallingleaves", "maple"), new ResourceLocation("uniquefallingleaves", "willow"), new ResourceLocation("uniquefallingleaves", "mahogany"), new ResourceLocation("uniquefallingleaves", "cypress"));

    public static void trySpawnLeafParticle(BlockState state, Level world, BlockPos pos, RandomSource random, @Nullable LeafSettingsEntry leafSettings) {
        double z;
        double y;
        double x = (double)pos.getX() + random.nextDouble();
        if (LeafUtil.shouldSpawnParticle(world, pos, x, y = (double)pos.getY() - random.nextDouble() / 3.0, z = (double)pos.getZ() + random.nextDouble())) {
            float fb;
            float fg;
            Minecraft client = Minecraft.getInstance();
            BakedModel model = client.getBlockRenderer().getBlockModel(state);
            ModelData modelData = model.getModelData(world, pos, state, ModelData.EMPTY);
            double[] color = LeafUtil.getBlockTextureColor(state, world, pos, modelData, leafSettings);
            double r = color[0];
            double g = color[1];
            double b = color[2];
            boolean shouldRecolor = leafSettings != null && !COLORED_LEAF_TYPES.contains(leafSettings.leafType());
            float fr = shouldRecolor ? 1.0f : (float)r;
            Particle particle = factory.createParticle(null, (ClientLevel)world, x, y, z, fr, fg = shouldRecolor ? 1.0f : (float)g, fb = shouldRecolor ? 1.0f : (float)b, LeafUtil.getSpriteSetForSettings(state, leafSettings));
            if (particle != null) {
                Minecraft.getInstance().particleEngine.add(particle);
            /*    UniqueFallingLeaves.LOGGER.info(
                        "[LeafSpawn] pos={} spawn=({},{},{}) color=({},{},{})",
                        pos, x, y, z, fr, fg, fb
                );
            } else {
                UniqueFallingLeaves.LOGGER.warn("[LeafSpawn] factory returned null for {} at {}", state.getBlock(), pos);
            */
            }
        }
    }

    private static SpriteSet getSpriteSetForSettings(BlockState blockState, @Nullable LeafSettingsEntry entry) {
        SpriteSet set = ClientMod.getSpriteForLeafType(entry == null ? ForgeRegistries.BLOCKS.getKey(blockState.getBlock()) : entry.leafType());
        if (set == null) {
            set = ClientMod.getSpriteForLeafType(entry == null || !entry.considerAsConifer() ? ClientMod.DEFAULT : ClientMod.CONIFER);
        }
        return set;
    }

    private static boolean shouldSpawnParticle(Level world, BlockPos pos, double x, double y, double z) {
        if (LeafUtil.isLeafBlock(world.getBlockState(pos.below()), true)) {
            return false;
        }
        double y2 = y - (double) FallingLeavesConfig.CONFIG.minimumFreeSpaceBelow.get().intValue() * 0.5;
        AABB collisionBox = new AABB(x - 0.1, y, z - 0.1, x + 0.1, y2, z + 0.1);
        return !world.getBlockCollisions(null, collisionBox).iterator().hasNext();
    }

    public static boolean isLeafBlock(BlockState block, boolean useBlockTags) {
        return block.getBlock() instanceof LeavesBlock || useBlockTags && block.is(BlockTags.LEAVES);
    }

    public static double[] averageColor(NativeImage image) {
        if (image.format() != NativeImage.Format.RGBA) {
            LOGGER.error("RGBA image required, was {}", image.format());
            return new double[]{1.0, 1.0, 1.0};
        }
        long pixels = ((NativeImageAccessor) (Object) image).getPixels();
        if (pixels == 0L) {
            LOGGER.error("image is not allocated");
            return new double[]{1.0, 1.0, 1.0};
        }
        double r = 0.0;
        double g = 0.0;
        double b = 0.0;
        int n = 0;
        int width = image.getWidth();
        int height = image.getHeight();
        for (int i = 0; i < width * height; ++i) {
            int c = MemoryUtil.memGetInt(pixels + 4L * (long)i);
            int cr = c & 0xFF;
            int cg = c >> 8 & 0xFF;
            int cb = c >> 16 & 0xFF;
            int ca = c >> 24 & 0xFF;
            if (ca == 0) continue;
            r += cr;
            g += cg;
            b += cb;
            ++n;
        }
        return new double[]{r / (double)n / 255.0, g / (double)n / 255.0, b / (double)n / 255.0};
    }

    public static double[] getBlockTextureColor(BlockState state, Level world, BlockPos pos, ModelData modelData, @Nullable LeafSettingsEntry leafSettings) {
        Minecraft client = Minecraft.getInstance();
        BakedModel model = client.getBlockRenderer().getBlockModel(state);
        renderRandom.setSeed(state.getSeed(pos));
        List quads = model.getQuads(state, Direction.DOWN, renderRandom, modelData, RenderType.cutout());
        if (leafSettings != null && COLORED_LEAF_TYPES.contains(leafSettings.leafType())) {
            int tintIndex = !quads.isEmpty() ? ((BakedQuad)quads.get(0)).getTintIndex() : 0;
            int blockColor = client.getBlockColors().getColor(state, world, pos, tintIndex);
            if (blockColor != -1) {
                return new double[]{(double)(blockColor >> 16 & 0xFF) / 255.0, (double)(blockColor >> 8 & 0xFF) / 255.0, (double)(blockColor & 0xFF) / 255.0};
            }
        }
        TextureAtlasSprite sprite = !quads.isEmpty() ? ((BakedQuad)quads.get(0)).getSprite() : model.getParticleIcon(modelData);
        SpriteContents contents = sprite.contents();
        ResourceLocation spriteId = contents.name();
        NativeImage texture = contents.byMipLevel[0];
        int blockColor = client.getBlockColors().getColor(state, world, pos, 0);
        return LeafUtil.calculateLeafColor(spriteId, texture, blockColor);
    }

    private static double[] calculateLeafColor(ResourceLocation spriteId, NativeImage texture, int blockColor) {
        double[] textureColor = TextureCache.INST.computeIfAbsent(spriteId, loc -> {
            double[] doubles = LeafUtil.averageColor(texture);
            LogManager.getLogger().debug("{}: Calculated texture color {} ", spriteId, doubles);
            return new TextureCache.Data(doubles);
        }).getColor();
        if (blockColor != -1) {
            textureColor[0] = textureColor[0] * ((double)(blockColor >> 16 & 0xFF) / 255.0);
            textureColor[1] = textureColor[1] * ((double)(blockColor >> 8 & 0xFF) / 255.0);
            textureColor[2] = textureColor[2] * ((double)(blockColor & 0xFF) / 255.0);
        }
        return textureColor;
    }

    public static double getSeasonModifier(double spawnrate, Level level) {
        return spawnrate;
    }

    /*public static double getSeasonModifier(double spawnrate, Level level) {
        if (level.m_46472_() == Level.f_46428_) {
            ISeasonState state = SeasonHelper.getSeasonState((Level)level);
            if (state.getSubSeason() == Season.SubSeason.EARLY_AUTUMN) {
                return spawnrate * 2.12;
            }
            if (state.getSubSeason() == Season.SubSeason.MID_AUTUMN) {
                return spawnrate * 2.72;
            }
            if (state.getSubSeason() == Season.SubSeason.LATE_AUTUMN) {
                return spawnrate * 2.24;
            }
            if (state.getSubSeason() == Season.SubSeason.EARLY_WINTER) {
                return spawnrate * 0.94;
            }
            if (state.getSubSeason() == Season.SubSeason.MID_WINTER) {
                return spawnrate * 0.58;
            }
            if (state.getSubSeason() == Season.SubSeason.LATE_WINTER) {
                return spawnrate * 0.41;
            }
            if (state.getSubSeason() == Season.SubSeason.EARLY_SPRING) {
                return spawnrate * 0.47;
            }
            if (state.getSubSeason() == Season.SubSeason.MID_SPRING) {
                return spawnrate * 0.35;
            }
            if (state.getSubSeason() == Season.SubSeason.LATE_SPRING) {
                return spawnrate * 0.47;
            }
            if (state.getSubSeason() == Season.SubSeason.EARLY_SUMMER) {
                return spawnrate * 0.53;
            }
            if (state.getSubSeason() == Season.SubSeason.MID_SUMMER) {
                return spawnrate * 0.41;
            }
            if (state.getSubSeason() == Season.SubSeason.LATE_SUMMER) {
                return spawnrate * 0.77;
            }
            return spawnrate * 1.0;
        }
        return spawnrate * 1.0;
    }*/
}

