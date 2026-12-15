package com.uxplima.cosmetics.application.port;

import java.util.UUID;

import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.shape.CosmeticShape;

public interface WornItems {

    void wear(UUID player, Category category, CosmeticShape.Worn shape);

    void takeOff(UUID player, Category category);

    void takeOffAll(UUID player);
}
