package com.uxplima.cosmetics.application.port;

import java.util.UUID;
import java.util.function.Supplier;

import com.uxplima.cosmetics.domain.Wardrobe;

public interface WardrobeRepository {

    Wardrobe of(UUID owner);

    Wardrobe load(UUID owner);

    Wardrobe forUpdate(UUID owner);

    void save(Wardrobe wardrobe);

    <T> T exclusively(UUID owner, Supplier<T> change);

    void unload(UUID owner);
}
