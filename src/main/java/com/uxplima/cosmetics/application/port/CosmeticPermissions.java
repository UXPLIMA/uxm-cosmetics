package com.uxplima.cosmetics.application.port;

import java.util.UUID;

import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.box.MysteryBox;

public interface CosmeticPermissions {

    boolean mayUse(UUID player, Cosmetic cosmetic);

    boolean mayOpen(UUID player, MysteryBox box);
}
