package com.uxplima.cosmetics.application.port;

import java.util.UUID;

import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.shape.CosmeticShape;

public interface EntityFollowers {

    void spawn(UUID player, Category category, CosmeticShape.Follower shape);

    void despawn(UUID player, Category category);

    void despawnAll(UUID player);
}
