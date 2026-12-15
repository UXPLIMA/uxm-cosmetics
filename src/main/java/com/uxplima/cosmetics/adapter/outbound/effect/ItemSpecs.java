package com.uxplima.cosmetics.adapter.outbound.effect;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;

import com.google.common.collect.ImmutableMultimap;
import com.uxplima.cosmetics.domain.shape.BannerPatternSpec;
import com.uxplima.cosmetics.domain.shape.ItemSpec;
import com.uxplima.uxmlib.item.ItemBuilder;
import com.uxplima.uxmlib.item.SkullData;

public final class ItemSpecs {

    private ItemSpecs() {}

    public static ItemStack build(ItemSpec spec) {
        Objects.requireNonNull(spec, "spec");
        ItemBuilder builder = ItemBuilder.of(material(spec.material()));

        Integer colour = spec.color();
        if (colour != null && spec.isDyeable()) {
            builder.leatherColor(Color.fromRGB(colour & 0xFFFFFF));
        }
        if (spec.rainbow() && spec.isDyeable()) {
            builder.leatherColor(Color.WHITE);
        }
        Integer model = spec.customModelData();
        if (model != null) {
            builder.customModelData(model);
        }
        String texture = spec.skullTexture();
        if (texture != null) {
            builder.skull(SkullData.ofTexture(texture));
        }
        if (!spec.patterns().isEmpty()) {
            builder.bannerPatterns(patterns(spec.patterns()));
        }
        ItemStack item = builder.vanillaTooltip(false).build();
        return stripped(item);
    }

    private static ItemStack stripped(ItemStack item) {
        item.editMeta(meta -> meta.setAttributeModifiers(ImmutableMultimap.of()));
        return item;
    }

    public static ItemStack tinted(ItemStack item, int rgb) {
        Objects.requireNonNull(item, "item");
        if (!item.getType().name().startsWith("LEATHER_")) {
            return item;
        }
        ItemStack painted = item.clone();
        painted.editMeta(LeatherArmorMeta.class, meta -> meta.setColor(Color.fromRGB(rgb & 0xFFFFFF)));
        return painted;
    }

    public static Material material(String name) {
        Material material = Material.matchMaterial(name);
        if (material == null) {
            throw new IllegalArgumentException("unknown material: " + name);
        }
        return material;
    }

    private static List<Pattern> patterns(List<BannerPatternSpec> specs) {
        List<Pattern> patterns = new ArrayList<>(specs.size());
        for (BannerPatternSpec spec : specs) {
            patterns.add(new Pattern(dye(spec.color()), patternType(spec.pattern())));
        }
        return patterns;
    }

    private static DyeColor dye(String name) {
        try {
            return DyeColor.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException unknown) {
            throw new IllegalArgumentException("unknown dye colour: " + name, unknown);
        }
    }

    private static PatternType patternType(String name) {
        String raw = name.trim().toLowerCase(Locale.ROOT);
        NamespacedKey key = NamespacedKey.fromString(raw.contains(":") ? raw : "minecraft:" + raw);
        PatternType type = key == null
                ? null
                : RegistryAccess.registryAccess()
                        .getRegistry(RegistryKey.BANNER_PATTERN)
                        .get(key);
        if (type == null) {
            throw new IllegalArgumentException("unknown banner pattern: " + name);
        }
        return type;
    }
}
