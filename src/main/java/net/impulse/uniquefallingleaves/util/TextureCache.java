package net.impulse.uniquefallingleaves.util;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

public class TextureCache {
    public static final Map<ResourceLocation, Data> INST = new HashMap<ResourceLocation, Data>();

    private TextureCache() {
    }

    public record Data(double[] color) {
        public Data {
            if (color.length != 3) {
                throw new IllegalArgumentException("texture color should have 3 components");
            }
        }

        public double[] getColor() {
            return Arrays.copyOf(this.color, this.color.length);
        }
    }
}

