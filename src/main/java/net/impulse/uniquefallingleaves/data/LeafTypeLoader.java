package net.impulse.uniquefallingleaves.data;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public class LeafTypeLoader implements PreparableReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final ResourceLocation LEAVES_ATLAS = new ResourceLocation("uniquefallingleaves", "leaves");
    private static final FileToIdConverter PARTICLE_LISTER = FileToIdConverter.json("uniquefallingleaves/leaftypes");

    private final TextureAtlas textureAtlas;
    private final Map<ResourceLocation, MutableSpriteSet> spriteSets = Maps.newHashMap();

    public LeafTypeLoader(TextureManager manager) {
        this.textureAtlas = new TextureAtlas(LEAVES_ATLAS);
        manager.register(this.textureAtlas.location(), this.textureAtlas);
    }

    @Nullable
    public SpriteSet getSpriteSet(ResourceLocation leafType) {
        return this.spriteSets.get(leafType);
    }

    @Override
    @NotNull
    public CompletableFuture<Void> reload(
            @NotNull PreparationBarrier stage,
            @NotNull ResourceManager resourceManager,
            @NotNull ProfilerFiller prepareProfiler,
            @NotNull ProfilerFiller applyProfiler,
            @NotNull Executor backgroundExecutor,
            @NotNull Executor gameExecutor
    ) {
        CompletableFuture<List<LeafType>> leafTypesFuture = CompletableFuture.supplyAsync(
                () -> PARTICLE_LISTER.listMatchingResources(resourceManager).entrySet(),
                backgroundExecutor
        ).thenApplyAsync(entries -> {
            List<LeafType> loaded = new ArrayList<>();
            for (Map.Entry<ResourceLocation, Resource> entry : entries) {
                ResourceLocation key = PARTICLE_LISTER.fileToId(entry.getKey());
                try (BufferedReader reader = entry.getValue().openAsReader()) {
                    JsonObject object = GsonHelper.parse(reader);
                    List<ResourceLocation> textures = StreamSupport
                            .stream(object.getAsJsonArray("textures").spliterator(), false)
                            .map(JsonElement::getAsString)
                            .map(ResourceLocation::new)
                            .toList();
                    loaded.add(new LeafType(key, textures));
                } catch (IOException | RuntimeException e) {
                    LOGGER.warn("Failed to parse leaf type {}", key, e);
                    loaded.add(new LeafType(key, List.of()));
                }
            }
            return loaded;
        }, backgroundExecutor);

        CompletableFuture<SpriteLoader.Preparations> preparationsFuture = SpriteLoader
                .create(this.textureAtlas)
                .loadAndStitch(resourceManager, LEAVES_ATLAS, 0, backgroundExecutor)
                .thenCompose(SpriteLoader.Preparations::waitForUpload);

        return CompletableFuture.allOf(leafTypesFuture, preparationsFuture)
                .thenCompose(stage::wait)
                .thenAcceptAsync(ignored -> apply(leafTypesFuture.join(), preparationsFuture.join()), gameExecutor);
    }

    private void apply(List<LeafType> leafTypes, SpriteLoader.Preparations preparations) {
        this.textureAtlas.upload(preparations);

        Set<ResourceLocation> missingSprites = new HashSet<>();
        Set<ResourceLocation> staleKeys = new HashSet<>(this.spriteSets.keySet());
        TextureAtlasSprite missingSprite = preparations.missing();

        for (LeafType leafType : leafTypes) {
            if (leafType.textures().isEmpty()) {
                continue;
            }
            List<TextureAtlasSprite> sprites = new ArrayList<>(leafType.textures().size());
            for (ResourceLocation textureId : leafType.textures()) {
                TextureAtlasSprite sprite = preparations.regions().get(textureId);
                if (sprite == null) {
                    missingSprites.add(textureId);
                    sprites.add(missingSprite);
                } else {
                    sprites.add(sprite);
                }
            }
            staleKeys.remove(leafType.type());
            this.spriteSets
                    .computeIfAbsent(leafType.type(), k -> new MutableSpriteSet())
                    .rebind(sprites);
        }

        staleKeys.forEach(this.spriteSets::remove);

        if (!missingSprites.isEmpty()) {
            LOGGER.warn(
                    "Missing particle sprites: {}",
                    missingSprites.stream().sorted().map(ResourceLocation::toString).collect(Collectors.joining(","))
            );
        }
    }

    public void close() {
        this.textureAtlas.clearTextureData();
    }

    @Override
    @NotNull
    public String getName() {
        return "Leaf Type";
    }

    private record LeafType(ResourceLocation type, List<ResourceLocation> textures) {}

    private static final class MutableSpriteSet implements SpriteSet {
        private List<TextureAtlasSprite> sprites = List.of();

        void rebind(List<TextureAtlasSprite> newSprites) {
            this.sprites = List.copyOf(newSprites);
        }

        @Override
        public TextureAtlasSprite get(int age, int maxAge) {
            if (this.sprites.isEmpty()) {
                throw new IllegalStateException("SpriteSet is empty");
            }
            int index = Math.min(this.sprites.size() - 1, age * this.sprites.size() / Math.max(1, maxAge));
            return this.sprites.get(index);
        }

        @Override
        public TextureAtlasSprite get(RandomSource random) {
            if (this.sprites.isEmpty()) {
                throw new IllegalStateException("SpriteSet is empty");
            }
            return this.sprites.get(random.nextInt(this.sprites.size()));
        }
    }
}