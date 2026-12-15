package com.uxplima.cosmetics.adapter.inbound.command;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;

import com.uxplima.cosmetics.adapter.inbound.Replies;
import com.uxplima.cosmetics.adapter.inbound.gui.WardrobeMenus;
import com.uxplima.cosmetics.application.UnequipAllCosmetics;
import com.uxplima.cosmetics.application.UnequipCosmetic;
import com.uxplima.cosmetics.application.message.Keys;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.uxmlib.command.Sender;
import com.uxplima.uxmlib.command.annotation.PlayerNames;
import com.uxplima.uxmlib.command.annotation.SuggestUsing;
import com.uxplima.uxmlib.command.annotation.annotations.Arg;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.command.annotation.annotations.Permission;
import com.uxplima.uxmlib.command.annotation.annotations.PlayerOnly;
import com.uxplima.uxmlib.command.annotation.annotations.Subcommand;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.language.LanguageChoices;
import com.uxplima.uxmlib.text.language.LanguageNames;
import com.uxplima.uxmlib.text.language.LanguageSettings;
import com.uxplima.uxmlib.text.message.Messages;

@FromConfig(value = CosmeticsCommand.KEY, fallbackName = "cosmetics", description = "Open your wardrobe")
public final class CosmeticsCommand {

    public static final String KEY = "cosmetics";

    public static final String USE = "uxmcosmetics.use";

    private final WardrobeMenus menus;
    private final UnequipCosmetic unequip;
    private final UnequipAllCosmetics unequipAll;
    private final Replies replies;
    private final Messages messages;
    private final Scheduler scheduler;
    private final LanguageChoices languageChoices;
    private final Supplier<LanguageSettings> languageSettings;

    public CosmeticsCommand(
            WardrobeMenus menus,
            UnequipCosmetic unequip,
            UnequipAllCosmetics unequipAll,
            Replies replies,
            Messages messages,
            Scheduler scheduler,
            LanguageChoices languageChoices,
            Supplier<LanguageSettings> languageSettings) {
        this.menus = Objects.requireNonNull(menus, "menus");
        this.unequip = Objects.requireNonNull(unequip, "unequip");
        this.unequipAll = Objects.requireNonNull(unequipAll, "unequipAll");
        this.replies = Objects.requireNonNull(replies, "replies");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.languageChoices = Objects.requireNonNull(languageChoices, "languageChoices");
        this.languageSettings = Objects.requireNonNull(languageSettings, "languageSettings");
    }

    @Permission(USE)
    @Subcommand("")
    @PlayerOnly
    public void open(Sender sender) {
        Player player = player(sender);
        menus.openWardrobe(player);
    }

    @Permission(USE)
    @FromConfig(value = "open", fallbackName = "open", description = "Open one category straight away")
    @PlayerOnly
    public void openCategory(Sender sender, @Arg("category") Category category) {
        Player player = player(sender);
        menus.openCategory(player, category);
    }

    @Permission(USE)
    @FromConfig(value = "boxes", fallbackName = "boxes", description = "Open the mystery boxes")
    @PlayerOnly
    public void boxes(Sender sender) {
        Player player = player(sender);
        menus.openBoxes(player);
    }

    @Permission(USE)
    @FromConfig(value = "equip", fallbackName = "equip", description = "Wear one cosmetic")
    @PlayerOnly
    public void equip(Sender sender, @Arg("cosmetic") @SuggestUsing(CosmeticSuggestions.OWNED) String id) {
        Player player = player(sender);
        CosmeticId cosmetic = CosmeticId.parse(id).orElse(null);
        if (cosmetic == null) {
            messages.send(player, Keys.UNKNOWN_COSMETIC, Text.placeholder("id", id));
            return;
        }
        menus.wear(player, cosmetic);
    }

    @Permission(USE)
    @FromConfig(value = "unequip", fallbackName = "unequip", description = "Take off whatever is worn in one category")
    @PlayerOnly
    public void unequip(Sender sender, @Arg("category") Category category) {
        Player player = player(sender);
        scheduler.async(() ->
                replies.guarded(player, () -> replies.report(player, unequip.run(player.getUniqueId(), category))));
    }

    @Permission(USE)
    @FromConfig(value = "unequip-all", fallbackName = "unequip all", description = "Take everything off in one go")
    @PlayerOnly
    public void unequipAll(Sender sender) {
        Player player = player(sender);
        scheduler.async(() -> replies.guarded(player, () -> {
            replies.reportUnequipAll(player, unequipAll.run(player.getUniqueId()));
        }));
    }

    private Player player(Sender sender) {
        if (!(sender.bukkit() instanceof Player player)) {
            throw new IllegalStateException(
                    "a player-only command reached a " + sender.bukkit().getClass());
        }
        return player;
    }

    @FromConfig(
            value = "lang",
            fallbackName = "lang",
            description = "Say what language this player reads, and what else this server has")
    @Permission("uxmcosmetics.language")
    @PlayerOnly
    public void language(Sender sender) {
        Player player = languagePlayer(sender);
        messages.send(
                player,
                Keys.LANGUAGE_CURRENT,
                Text.placeholder("language", LanguageNames.of(messages.localeOf(player))));
        messages.send(player, Keys.LANGUAGE_CHOICES, Text.component("languages", availableLanguages(player)));
    }

    @FromConfig(
            value = "lang-set",
            fallbackName = "lang set",
            description = "Read this plugin in one language, whatever the client is set to")
    @Permission("uxmcosmetics.language")
    @PlayerOnly
    public void setLanguage(Sender sender, @Arg("language") @SuggestUsing(LanguageSuggestions.KEY) String language) {
        Player player = languagePlayer(sender);
        if (refusedBecauseForced(player)) {
            return;
        }
        Optional<Locale> wanted = languageChoices.parse(language);
        if (wanted.isEmpty()) {
            messages.send(
                    player,
                    Keys.LANGUAGE_UNKNOWN,
                    Text.placeholder("input", language),
                    Text.component("languages", availableLanguages(player)));
            return;
        }
        Locale locale = wanted.get();
        if (locale.equals(messages.localeOf(player))) {
            messages.send(player, Keys.LANGUAGE_ALREADY, Text.placeholder("language", LanguageNames.of(locale)));
            return;
        }
        languageChoices.choose(player.getUniqueId(), locale);
        messages.send(player, Keys.LANGUAGE_CHANGED, Text.placeholder("language", LanguageNames.of(locale)));
    }

    @FromConfig(
            value = "lang-reset",
            fallbackName = "lang reset",
            description = "Follow the client again, as a player who never chose anything does")
    @Permission("uxmcosmetics.language")
    @PlayerOnly
    public void resetLanguage(Sender sender) {
        Player player = languagePlayer(sender);
        if (refusedBecauseForced(player)) {
            return;
        }
        languageChoices.reset(player.getUniqueId());
        messages.send(player, Keys.LANGUAGE_RESET);
    }

    @FromConfig(
            value = "lang-set-player",
            fallbackName = "lang set-player",
            description = "Set the language another player reads")
    @Permission("uxmcosmetics.admin.language")
    public void setLanguageOf(
            Sender sender,
            @Arg("player") @SuggestUsing(PlayerNames.KEY) String name,
            @Arg("language") @SuggestUsing(LanguageSuggestions.KEY) String language) {
        anotherPlayer().set(sender.bukkit(), name, language);
    }

    @FromConfig(
            value = "lang-reset-player",
            fallbackName = "lang reset-player",
            description = "Clear the language another player chose")
    @Permission("uxmcosmetics.admin.language")
    public void resetLanguageOf(Sender sender, @Arg("player") @SuggestUsing(PlayerNames.KEY) String name) {
        anotherPlayer().reset(sender.bukkit(), name);
    }

    private LanguageOfAnotherPlayer anotherPlayer() {
        return new LanguageOfAnotherPlayer(
                messages, languageChoices, () -> languageSettings.get().forcedLocale());
    }

    private Component availableLanguages(Player player) {
        Component separator = messages.render(player, Keys.LANGUAGE_SEPARATOR);
        return Component.join(
                JoinConfiguration.separator(separator),
                languageChoices.available().stream()
                        .map(locale -> Component.text(LanguageNames.of(locale)))
                        .toList());
    }

    private boolean refusedBecauseForced(Player player) {
        Optional<Locale> forced = languageSettings.get().forcedLocale();
        if (forced.isEmpty()) {
            return false;
        }
        messages.send(player, Keys.LANGUAGE_FORCED, Text.placeholder("language", LanguageNames.of(forced.get())));
        return true;
    }

    private Player languagePlayer(Sender sender) {
        if (sender.bukkit() instanceof Player player) {
            return player;
        }
        throw new IllegalStateException(
                "a player-only command reached a " + sender.bukkit().getClass());
    }
}
