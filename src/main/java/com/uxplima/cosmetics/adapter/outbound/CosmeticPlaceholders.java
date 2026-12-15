package com.uxplima.cosmetics.adapter.outbound;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.uxplima.cosmetics.application.Catalogues;
import com.uxplima.cosmetics.application.message.CosmeticText;
import com.uxplima.cosmetics.application.port.WardrobeRepository;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.Wardrobe;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderProvider;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import org.jspecify.annotations.Nullable;

public final class CosmeticPlaceholders implements PlaceholderProvider {

    public static final String IDENTIFIER = "uxmcosmetics";

    private static final String NOTHING = "";
    private static final String EQUIPPED_ID = "equipped_id_";
    private static final String EQUIPPED = "equipped_";
    private static final String OWNED = "owned";
    private static final String TOTAL = "total";

    private final Catalogues catalogues;
    private final WardrobeRepository wardrobes;
    private final Messages messages;

    public CosmeticPlaceholders(Catalogues catalogues, WardrobeRepository wardrobes, Messages messages) {
        this.catalogues = Objects.requireNonNull(catalogues, "catalogues");
        this.wardrobes = Objects.requireNonNull(wardrobes, "wardrobes");
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    @Override
    public @Nullable String onRequest(@Nullable OfflinePlayer player, String parameter) {
        if (player == null) {
            return null;
        }
        String request = parameter.toLowerCase(Locale.ROOT);
        Wardrobe wardrobe = wardrobes.of(player.getUniqueId());

        if (TOTAL.equals(request)) {
            return String.valueOf(catalogues.cosmetics().size());
        }
        if (OWNED.equals(request)) {
            return String.valueOf(wardrobe.ownedCount());
        }
        if (request.startsWith(EQUIPPED_ID)) {
            return equippedIn(wardrobe, request.substring(EQUIPPED_ID.length()))
                    .map(CosmeticId::value)
                    .orElse(NOTHING);
        }
        if (request.startsWith(EQUIPPED)) {
            return equippedIn(wardrobe, request.substring(EQUIPPED.length()))
                    .flatMap(id -> catalogues.cosmetics().find(id))
                    .map(cosmetic -> name(player, cosmetic))
                    .orElse(NOTHING);
        }
        if (request.startsWith(OWNED + "_")) {
            return Category.byId(request.substring(OWNED.length() + 1))
                    .map(category -> String.valueOf(wardrobe.ownedCount(catalogues.cosmetics(), category)))
                    .orElse(NOTHING);
        }
        if (request.startsWith(TOTAL + "_")) {
            return Category.byId(request.substring(TOTAL.length() + 1))
                    .map(category ->
                            String.valueOf(catalogues.cosmetics().of(category).size()))
                    .orElse(NOTHING);
        }
        return null;
    }

    private static Optional<CosmeticId> equippedIn(Wardrobe wardrobe, String categoryId) {
        return Category.byId(categoryId).flatMap(wardrobe::equippedIn);
    }

    private String name(OfflinePlayer holder, Cosmetic cosmetic) {
        Player online = holder.getPlayer();
        if (online == null) {
            return Text.stripTags(cosmetic.displayName());
        }
        return Text.plain(messages.render(online, CosmeticText.of(cosmetic)));
    }
}
