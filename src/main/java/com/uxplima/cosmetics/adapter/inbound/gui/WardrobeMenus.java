package com.uxplima.cosmetics.adapter.inbound.gui;

import java.util.Objects;
import java.util.UUID;

import org.bukkit.entity.Player;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import com.uxplima.cosmetics.adapter.inbound.Replies;
import com.uxplima.cosmetics.application.BuyCosmetic;
import com.uxplima.cosmetics.application.Catalogues;
import com.uxplima.cosmetics.application.EquipCosmetic;
import com.uxplima.cosmetics.application.TriggerBurst;
import com.uxplima.cosmetics.application.UnequipAllCosmetics;
import com.uxplima.cosmetics.application.UnequipCosmetic;
import com.uxplima.cosmetics.application.Unlocks;
import com.uxplima.cosmetics.application.message.CosmeticText;
import com.uxplima.cosmetics.application.message.Keys;
import com.uxplima.cosmetics.application.port.Economy;
import com.uxplima.cosmetics.application.port.WardrobeRepository;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.box.MysteryBox;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.runtime.MenuActionContext;
import com.uxplima.uxmlib.menu.runtime.MenuContext;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;

public final class WardrobeMenus {

    public static final String WARDROBE = "wardrobe";

    public static final String CATEGORY = "category";

    public static final String BOXES = "boxes";

    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    private final Windows windows;
    private final Catalogues catalogues;
    private final WardrobeRepository wardrobes;
    private final Unlocks unlocks;
    private final Economy economy;
    private final Messages messages;
    private final Scheduler scheduler;
    private final Replies replies;
    private final EquipCosmetic equip;
    private final UnequipCosmetic unequip;
    private final UnequipAllCosmetics unequipAll;
    private final BuyCosmetic buy;
    private final TriggerBurst burst;
    private final RouletteMenu roulette;

    public WardrobeMenus(
            MenuBindings bindings,
            Windows windows,
            Catalogues catalogues,
            WardrobeRepository wardrobes,
            Unlocks unlocks,
            Economy economy,
            Messages messages,
            Scheduler scheduler,
            Replies replies,
            EquipCosmetic equip,
            UnequipCosmetic unequip,
            UnequipAllCosmetics unequipAll,
            BuyCosmetic buy,
            TriggerBurst burst,
            RouletteMenu roulette) {
        this.windows = Objects.requireNonNull(windows, "windows");
        this.catalogues = Objects.requireNonNull(catalogues, "catalogues");
        this.wardrobes = Objects.requireNonNull(wardrobes, "wardrobes");
        this.unlocks = Objects.requireNonNull(unlocks, "unlocks");
        this.economy = Objects.requireNonNull(economy, "economy");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.replies = Objects.requireNonNull(replies, "replies");
        this.equip = Objects.requireNonNull(equip, "equip");
        this.unequip = Objects.requireNonNull(unequip, "unequip");
        this.unequipAll = Objects.requireNonNull(unequipAll, "unequipAll");
        this.buy = Objects.requireNonNull(buy, "buy");
        this.burst = Objects.requireNonNull(burst, "burst");
        this.roulette = Objects.requireNonNull(roulette, "roulette");

        register(Objects.requireNonNull(bindings, "bindings"));
    }

    private void register(MenuBindings bindings) {
        bindings.list("cosmetics:of-category", context -> catalogues.cosmetics().of(context.subject(Category.class)));
        bindings.list("cosmetics:all-boxes", context -> catalogues.boxes().all());
        bindings.condition(
                "cosmetics:empty",
                (context, args) -> catalogues
                        .cosmetics()
                        .of(context.subject(Category.class))
                        .isEmpty());

        for (Category category : Category.values()) {
            bindings.placeholder(
                    "owned_" + category.id(),
                    context -> Integer.toString(
                            wardrobes.of(context.viewer().getUniqueId()).ownedCount(catalogues.cosmetics(), category)));
            bindings.placeholder(
                    "total_" + category.id(),
                    context ->
                            Integer.toString(catalogues.cosmetics().of(category).size()));
        }

        bindings.placeholder("category", context -> plain(context, CosmeticText.of(categoryOf(context))));
        bindings.placeholder("name", this::name);
        bindings.placeholder("description", this::description);
        bindings.placeholder(
                "rarity",
                context -> plain(context, CosmeticText.of(cosmetic(context).rarity())));
        bindings.placeholder("price", this::price);
        bindings.placeholder("state", this::state);
        bindings.placeholder("action", this::action);
        bindings.placeholder("cosmetic_state", this::cosmeticState);
        bindings.placeholder(
                "box_state",
                context -> context.entry().orElse(null) instanceof MysteryBox box
                                && !context.viewer().hasPermission(box.permission())
                        ? "locked"
                        : "box");
        bindings.placeholder("worn", context -> Boolean.toString(worn(context)));

        bindings.action(
                "cosmetics:open",
                context ->
                        Category.byId(context.arg()).ifPresent(category -> openCategory(context.player(), category)));
        bindings.action("cosmetics:wardrobe", context -> openWardrobe(context.player()));
        bindings.action("cosmetics:boxes", context -> openBoxes(context.player()));
        bindings.action("cosmetics:unequip-all", this::takeEverythingOff);
        bindings.action("cosmetics:use", this::use);
        bindings.action(
                "cosmetics:open-box", context -> roulette.open(context.player(), context.entry(MysteryBox.class)));
    }

    public void openWardrobe(Player player) {
        Objects.requireNonNull(player, "player");
        windows.open(player, WARDROBE, null);
    }

    public void openCategory(Player player, Category category) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(category, "category");
        windows.open(player, CATEGORY, category);
    }

    public void openBoxes(Player player) {
        Objects.requireNonNull(player, "player");
        windows.open(player, BOXES, null);
    }

    private void takeEverythingOff(MenuActionContext context) {
        Player player = context.player();
        player.closeInventory();
        scheduler.async(() -> replies.guarded(player, () -> {
            replies.reportUnequipAll(player, unequipAll.run(player.getUniqueId()));
        }));
    }

    private void use(MenuActionContext context) {
        Player player = context.player();
        Cosmetic cosmetic = context.entry(Cosmetic.class);
        UUID owner = player.getUniqueId();
        boolean unlocked = unlocks.has(owner, wardrobes.of(owner), cosmetic);
        boolean equipped = isWorn(owner, cosmetic);
        player.closeInventory();
        scheduler.async(() -> replies.guarded(player, () -> {
            if (unlocked && cosmetic.isPlayed()) {
                play(player, cosmetic);
            } else if (equipped) {
                replies.report(player, unequip.run(owner, cosmetic.category()));
            } else if (unlocked) {
                replies.report(player, equip.run(owner, cosmetic.id()));
            } else {
                buyAndWear(player, cosmetic);
            }
        }));
    }

    private void buyAndWear(Player player, Cosmetic cosmetic) {
        UUID owner = player.getUniqueId();
        BuyCosmetic.Outcome bought = buy.run(owner, cosmetic.id());
        replies.report(player, bought);
        if (!(bought instanceof BuyCosmetic.Outcome.Bought)) {
            return;
        }
        if (cosmetic.isPlayed()) {
            play(player, cosmetic);
            return;
        }
        EquipCosmetic.Outcome worn = equip.run(owner, cosmetic.id());
        if (!(worn instanceof EquipCosmetic.Outcome.Equipped)) {
            replies.report(player, worn);
        }
    }

    public void wear(Player player, CosmeticId id) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(id, "id");
        Cosmetic cosmetic = catalogues.cosmetics().find(id).orElse(null);
        if (cosmetic != null && cosmetic.isPlayed()) {
            scheduler.async(() -> replies.guarded(player, () -> play(player, cosmetic)));
            return;
        }
        scheduler.async(() ->
                replies.guarded(player, () -> replies.report(player, equip.run(player.getUniqueId(), id))));
    }

    private void play(Player player, Cosmetic cosmetic) {
        UUID owner = player.getUniqueId();
        EquipCosmetic.Outcome chosen = equip.run(owner, cosmetic.id());
        if (!(chosen instanceof EquipCosmetic.Outcome.Equipped)
                && !(chosen instanceof EquipCosmetic.Outcome.AlreadyEquipped)) {
            replies.report(player, chosen);
            return;
        }
        scheduler.entity(player, () -> replies.report(player, burst.run(owner, cosmetic.category())));
    }

    private String name(MenuContext context) {
        Object entry = context.entry().orElse(null);
        if (entry instanceof MysteryBox box) {
            return plain(context, CosmeticText.of(box));
        }
        return plain(context, CosmeticText.of(cosmetic(context)));
    }

    private String description(MenuContext context) {
        Cosmetic cosmetic = cosmetic(context);
        return plain(
                context,
                cosmetic.hasDescription() ? CosmeticText.descriptionOf(cosmetic) : Keys.MENU_COSMETIC_DESCRIPTION);
    }

    private String price(MenuContext context) {
        Object entry = context.entry().orElse(null);
        if (entry instanceof MysteryBox box) {
            return economy.format(box.price());
        }
        Cosmetic cosmetic = cosmetic(context);
        return cosmetic.isForSale()
                ? economy.format(cosmetic.price())
                : plain(context, Keys.MENU_COSMETIC_STATE_NOT_FOR_SALE);
    }

    private String cosmeticState(MenuContext context) {
        Cosmetic cosmetic = cosmetic(context);
        UUID owner = context.viewer().getUniqueId();
        boolean unlocked = unlocks.has(owner, wardrobes.of(owner), cosmetic);
        if (unlocked && cosmetic.isPlayed()) {
            return "played";
        }
        if (isWorn(owner, cosmetic)) {
            return "worn";
        }
        if (unlocked) {
            return "owned";
        }
        return cosmetic.isForSale() ? "for-sale" : "not-for-sale";
    }

    private String state(MenuContext context) {
        Cosmetic cosmetic = cosmetic(context);
        UUID owner = context.viewer().getUniqueId();
        if (isWorn(owner, cosmetic)) {
            return plain(context, Keys.MENU_COSMETIC_STATE_WORN);
        }
        if (unlocks.has(owner, wardrobes.of(owner), cosmetic)) {
            return plain(context, Keys.MENU_COSMETIC_STATE_OWNED);
        }
        return plain(
                context,
                cosmetic.isForSale() ? Keys.MENU_COSMETIC_STATE_FOR_SALE : Keys.MENU_COSMETIC_STATE_NOT_FOR_SALE);
    }

    private String action(MenuContext context) {
        Cosmetic cosmetic = cosmetic(context);
        UUID owner = context.viewer().getUniqueId();
        boolean unlocked = unlocks.has(owner, wardrobes.of(owner), cosmetic);
        if (unlocked && cosmetic.isPlayed()) {
            return plain(context, Keys.MENU_COSMETIC_ACTION_PLAY);
        }
        if (isWorn(owner, cosmetic)) {
            return plain(context, Keys.MENU_COSMETIC_ACTION_TAKE_OFF);
        }
        if (unlocked) {
            return plain(context, Keys.MENU_COSMETIC_ACTION_WEAR);
        }
        return plain(
                context, cosmetic.isForSale() ? Keys.MENU_COSMETIC_ACTION_BUY : Keys.MENU_COSMETIC_ACTION_NOT_FOR_SALE);
    }

    private boolean worn(MenuContext context) {
        return isWorn(context.viewer().getUniqueId(), cosmetic(context));
    }

    private boolean isWorn(UUID owner, Cosmetic cosmetic) {
        return wardrobes
                .of(owner)
                .equippedIn(cosmetic.category())
                .filter(cosmetic.id()::equals)
                .isPresent();
    }

    private static Cosmetic cosmetic(MenuContext context) {
        return context.entry(Cosmetic.class);
    }

    private static Category categoryOf(MenuContext context) {
        Object entry = context.entry().orElse(null);
        if (entry instanceof Cosmetic cosmetic) {
            return cosmetic.category();
        }
        return context.subject(Category.class);
    }

    private String plain(MenuContext context, MessageKey key) {
        return PLAIN.serialize(messages.render(context.viewer(), key));
    }
}
