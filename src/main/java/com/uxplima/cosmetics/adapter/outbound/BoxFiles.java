package com.uxplima.cosmetics.adapter.outbound;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.bukkit.Material;

import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.Money;
import com.uxplima.cosmetics.domain.Rarity;
import com.uxplima.cosmetics.domain.box.BoxCatalogue;
import com.uxplima.cosmetics.domain.box.BoxId;
import com.uxplima.cosmetics.domain.box.MysteryBox;
import com.uxplima.cosmetics.domain.box.RewardEntry;
import com.uxplima.cosmetics.domain.box.RewardTable;
import com.uxplima.cosmetics.domain.shape.ItemSpec;
import com.uxplima.uxmlib.config.HoconConfig;
import org.slf4j.Logger;
import org.spongepowered.configurate.ConfigurationNode;

public final class BoxFiles {

    public static final String FILE = "boxes.conf";

    private final Path file;
    private final Logger logger;

    public BoxFiles(Path file, Logger logger) {
        this.file = Objects.requireNonNull(file, "file");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    public BoxCatalogue load() {
        if (!Files.isRegularFile(file)) {
            return BoxCatalogue.empty();
        }
        List<MysteryBox> boxes = new ArrayList<>();
        HoconConfig config = HoconConfig.load(file);
        for (ConfigurationNode node : config.nodeAt("boxes").childrenList()) {
            String rawId = node.node("id").getString("");
            try {
                boxes.add(readBox(node));
            } catch (RuntimeException broken) {
                logger.warn(
                        "Dropping the box {} in {}: {}",
                        rawId.isBlank() ? "(no id)" : rawId,
                        FILE,
                        broken.getMessage());
            }
        }
        logger.info("Loaded {} mystery boxes", boxes.size());
        return new BoxCatalogue(boxes);
    }

    private static MysteryBox readBox(ConfigurationNode node) {
        BoxId id = new BoxId(node.node("id").getString(""));
        Rarity tier = Rarity.byId(node.node("tier").getString("common"))
                .orElseThrow(() -> new IllegalArgumentException(
                        "unknown tier: " + node.node("tier").getString("")));

        List<RewardEntry> entries = new ArrayList<>();
        for (ConfigurationNode reward : node.node("rewards").childrenList()) {
            entries.add(new RewardEntry(
                    new CosmeticId(reward.node("cosmetic").getString("")),
                    reward.node("weight").getInt(1),
                    new Money(Math.max(0d, reward.node("duplicate-coins").getDouble(0d)))));
        }

        return new MysteryBox(
                id,
                tier,
                icon(node.node("icon")),
                new Money(Math.max(0d, node.node("price").getDouble(0d))),
                node.node("permission").getString("uxmcosmetics.box." + id.value()),
                new RewardTable(entries));
    }

    private static ItemSpec icon(ConfigurationNode node) {
        String name = node.isMap() ? node.node("material").getString("CHEST") : node.getString("CHEST");
        Material material = Material.matchMaterial(name);
        if (material == null) {
            throw new IllegalArgumentException("unknown material: " + name);
        }
        return ItemSpec.of(material.name());
    }
}
