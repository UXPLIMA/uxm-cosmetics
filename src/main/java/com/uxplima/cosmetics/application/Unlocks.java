package com.uxplima.cosmetics.application;

import java.util.Objects;
import java.util.UUID;

import com.uxplima.cosmetics.application.port.CosmeticPermissions;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.Wardrobe;

public final class Unlocks {

    private final CosmeticPermissions permissions;

    public Unlocks(CosmeticPermissions permissions) {
        this.permissions = Objects.requireNonNull(permissions, "permissions");
    }

    public boolean has(UUID owner, Wardrobe wardrobe, Cosmetic cosmetic) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(wardrobe, "wardrobe");
        Objects.requireNonNull(cosmetic, "cosmetic");
        return wardrobe.owns(cosmetic.id()) || permissions.mayUse(owner, cosmetic);
    }
}
