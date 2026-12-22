package net.impulse.uniquefallingleaves.config;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;

public record LeafSettingsEntry(ResourceLocation id, double spawnRateFactor, ResourceLocation leafType, boolean considerAsConifer) {
    public LeafSettingsEntry(ResourceLocation id, double spawnRateFactor, boolean isConiferBlock) {
        this(id, spawnRateFactor, id, isConiferBlock);
    }

    public LeafSettingsEntry(ResourceLocation id, double spawnRateFactor) {
        this(id, spawnRateFactor, id, false);
    }

    public JsonObject serializeToJson() {
        JsonObject object = new JsonObject();
        object.addProperty("spawnrate", this.spawnRateFactor);
        object.addProperty("leaf_type", this.leafType.toString());
        object.addProperty("consider_as_conifer", Boolean.valueOf(this.considerAsConifer));
        return object;
    }
}

