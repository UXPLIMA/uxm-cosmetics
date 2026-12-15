package com.uxplima.cosmetics.domain.shape;

import java.util.List;

import org.jspecify.annotations.Nullable;

public record ItemSpec(
        String material,
        @Nullable Integer color,
        @Nullable Integer customModelData,
        @Nullable String skullTexture,
        List<BannerPatternSpec> patterns,
        boolean rainbow) {

    public ItemSpec {
        if (material == null || material.isBlank()) {
            throw new IllegalArgumentException("material must not be blank");
        }
        if (patterns == null) {
            throw new IllegalArgumentException("patterns must not be null");
        }
        patterns = List.copyOf(patterns);
    }

    public static ItemSpec of(String material) {
        return new ItemSpec(material, null, null, null, List.of(), false);
    }

    public boolean isDyeable() {
        return material.startsWith("LEATHER_");
    }
}
