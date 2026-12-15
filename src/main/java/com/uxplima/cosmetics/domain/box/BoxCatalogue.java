package com.uxplima.cosmetics.domain.box;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class BoxCatalogue {

    private final Map<BoxId, MysteryBox> byId;

    public BoxCatalogue(List<MysteryBox> boxes) {
        Objects.requireNonNull(boxes, "boxes");
        Map<BoxId, MysteryBox> index = new LinkedHashMap<>();
        for (MysteryBox box : boxes) {
            Objects.requireNonNull(box, "box");
            if (index.putIfAbsent(box.id(), box) != null) {
                throw new IllegalArgumentException("two boxes share the id " + box.id());
            }
        }
        this.byId = java.util.Collections.unmodifiableMap(index);
    }

    public static BoxCatalogue empty() {
        return new BoxCatalogue(List.of());
    }

    public Optional<MysteryBox> find(BoxId id) {
        Objects.requireNonNull(id, "id");
        return Optional.ofNullable(byId.get(id));
    }

    public List<MysteryBox> all() {
        return List.copyOf(byId.values());
    }
}
