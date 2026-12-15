package com.uxplima.cosmetics.application.message;

import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.Rarity;
import com.uxplima.cosmetics.domain.box.MysteryBox;
import com.uxplima.uxmlib.text.message.MessageKey;

public final class CosmeticText {

    private CosmeticText() {}

    public static MessageKey of(Category category) {
        return switch (category) {
            case TRAIL -> Keys.CATEGORY_TRAIL;
            case HALO -> Keys.CATEGORY_HALO;
            case CLOAK -> Keys.CATEGORY_CLOAK;
            case BALLOON -> Keys.CATEGORY_BALLOON;
            case PET -> Keys.CATEGORY_PET;
            case MOUNT -> Keys.CATEGORY_MOUNT;
            case MORPH -> Keys.CATEGORY_MORPH;
            case HAT -> Keys.CATEGORY_HAT;
            case SUIT -> Keys.CATEGORY_SUIT;
            case BANNER -> Keys.CATEGORY_BANNER;
            case EMOTE -> Keys.CATEGORY_EMOTE;
            case GADGET -> Keys.CATEGORY_GADGET;
        };
    }

    public static MessageKey descriptionOf(Category category) {
        return switch (category) {
            case TRAIL -> Keys.CATEGORY_TRAIL_DESCRIPTION;
            case HALO -> Keys.CATEGORY_HALO_DESCRIPTION;
            case CLOAK -> Keys.CATEGORY_CLOAK_DESCRIPTION;
            case BALLOON -> Keys.CATEGORY_BALLOON_DESCRIPTION;
            case PET -> Keys.CATEGORY_PET_DESCRIPTION;
            case MOUNT -> Keys.CATEGORY_MOUNT_DESCRIPTION;
            case MORPH -> Keys.CATEGORY_MORPH_DESCRIPTION;
            case HAT -> Keys.CATEGORY_HAT_DESCRIPTION;
            case SUIT -> Keys.CATEGORY_SUIT_DESCRIPTION;
            case BANNER -> Keys.CATEGORY_BANNER_DESCRIPTION;
            case EMOTE -> Keys.CATEGORY_EMOTE_DESCRIPTION;
            case GADGET -> Keys.CATEGORY_GADGET_DESCRIPTION;
        };
    }

    public static MessageKey of(Rarity rarity) {
        return switch (rarity) {
            case COMMON -> Keys.RARITY_COMMON;
            case UNCOMMON -> Keys.RARITY_UNCOMMON;
            case RARE -> Keys.RARITY_RARE;
            case EPIC -> Keys.RARITY_EPIC;
            case LEGENDARY -> Keys.RARITY_LEGENDARY;
        };
    }

    public static MessageKey of(Cosmetic cosmetic) {
        return MessageKey.of(cosmetic.messagePath() + ".name", cosmetic.displayName());
    }

    public static MessageKey descriptionOf(Cosmetic cosmetic) {
        return MessageKey.of(cosmetic.messagePath() + ".description", cosmetic.description());
    }

    public static MessageKey of(MysteryBox box) {
        return MessageKey.of(box.messagePath() + ".name", box.id().value());
    }
}
