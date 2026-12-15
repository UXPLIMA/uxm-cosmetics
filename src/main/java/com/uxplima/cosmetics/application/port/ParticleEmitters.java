package com.uxplima.cosmetics.application.port;

import java.util.UUID;

import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.shape.CosmeticShape;

public interface ParticleEmitters {

    void start(UUID player, Category category, CosmeticShape.Particles shape);

    void stop(UUID player, Category category);

    void stopAll(UUID player);
}
