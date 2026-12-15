package com.uxplima.cosmetics.bootstrap;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.random.RandomGenerator;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import com.uxplima.cosmetics.adapter.inbound.CosmeticMoments;
import com.uxplima.cosmetics.adapter.inbound.Replies;
import com.uxplima.cosmetics.adapter.inbound.command.AdminCommand;
import com.uxplima.cosmetics.adapter.inbound.command.BoxSuggestions;
import com.uxplima.cosmetics.adapter.inbound.command.CosmeticSuggestions;
import com.uxplima.cosmetics.adapter.inbound.command.CosmeticsCommand;
import com.uxplima.cosmetics.adapter.inbound.command.LanguageSuggestions;
import com.uxplima.cosmetics.adapter.inbound.command.PlacedStations;
import com.uxplima.cosmetics.adapter.inbound.command.StationPieceSuggestions;
import com.uxplima.cosmetics.adapter.inbound.command.StationSuggestions;
import com.uxplima.cosmetics.adapter.inbound.gui.CosmeticIconProvider;
import com.uxplima.cosmetics.adapter.inbound.gui.CosmeticIcons;
import com.uxplima.cosmetics.adapter.inbound.gui.RouletteMenu;
import com.uxplima.cosmetics.adapter.inbound.gui.WardrobeMenus;
import com.uxplima.cosmetics.adapter.inbound.gui.Windows;
import com.uxplima.cosmetics.adapter.inbound.listener.CosmeticBlastListener;
import com.uxplima.cosmetics.adapter.inbound.listener.CosmeticItemListener;
import com.uxplima.cosmetics.adapter.inbound.listener.CosmeticItemView;
import com.uxplima.cosmetics.adapter.inbound.listener.CosmeticMobListener;
import com.uxplima.cosmetics.adapter.inbound.listener.EntitySweeper;
import com.uxplima.cosmetics.adapter.inbound.listener.LanguageListener;
import com.uxplima.cosmetics.adapter.inbound.listener.MountListener;
import com.uxplima.cosmetics.adapter.inbound.listener.OpenerItem;
import com.uxplima.cosmetics.adapter.inbound.listener.PaintedBlockListener;
import com.uxplima.cosmetics.adapter.inbound.listener.SessionListener;
import com.uxplima.cosmetics.adapter.inbound.listener.StationListener;
import com.uxplima.cosmetics.adapter.inbound.listener.StationProtectionListener;
import com.uxplima.cosmetics.adapter.outbound.BoxFiles;
import com.uxplima.cosmetics.adapter.outbound.BukkitCosmeticPermissions;
import com.uxplima.cosmetics.adapter.outbound.CosmeticFiles;
import com.uxplima.cosmetics.adapter.outbound.CosmeticPlaceholders;
import com.uxplima.cosmetics.adapter.outbound.PluginHealth;
import com.uxplima.cosmetics.adapter.outbound.PluginSettings;
import com.uxplima.cosmetics.adapter.outbound.SqlWardrobeRepository;
import com.uxplima.cosmetics.adapter.outbound.StationFiles;
import com.uxplima.cosmetics.adapter.outbound.WalletEconomy;
import com.uxplima.cosmetics.adapter.outbound.economy.CosmeticsWallet;
import com.uxplima.cosmetics.adapter.outbound.economy.ServerCurrencies;
import com.uxplima.cosmetics.adapter.outbound.effect.AnimationClock;
import com.uxplima.cosmetics.adapter.outbound.effect.BukkitOneShotEffects;
import com.uxplima.cosmetics.adapter.outbound.effect.BukkitWornItems;
import com.uxplima.cosmetics.adapter.outbound.effect.CosmeticItems;
import com.uxplima.cosmetics.adapter.outbound.effect.FollowerAnimator;
import com.uxplima.cosmetics.adapter.outbound.effect.GadgetProps;
import com.uxplima.cosmetics.adapter.outbound.effect.ParticleAnimator;
import com.uxplima.cosmetics.adapter.outbound.effect.PlayerFrames;
import com.uxplima.cosmetics.adapter.outbound.effect.StationAnimator;
import com.uxplima.cosmetics.adapter.outbound.effect.StationHolograms;
import com.uxplima.cosmetics.application.BuyCosmetic;
import com.uxplima.cosmetics.application.Catalogues;
import com.uxplima.cosmetics.application.CosmeticEffects;
import com.uxplima.cosmetics.application.EquipCosmetic;
import com.uxplima.cosmetics.application.GrantCosmetic;
import com.uxplima.cosmetics.application.OpenMysteryBox;
import com.uxplima.cosmetics.application.RestoreCosmetics;
import com.uxplima.cosmetics.application.RevokeCosmetic;
import com.uxplima.cosmetics.application.TriggerBurst;
import com.uxplima.cosmetics.application.UnequipAllCosmetics;
import com.uxplima.cosmetics.application.UnequipCosmetic;
import com.uxplima.cosmetics.application.Unlocks;
import com.uxplima.cosmetics.application.message.Keys;
import com.uxplima.cosmetics.application.port.CosmeticPermissions;
import com.uxplima.cosmetics.application.port.Economy;
import com.uxplima.cosmetics.application.port.WardrobeRepository;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.uxmlib.bedrock.BedrockDetector;
import com.uxplima.uxmlib.bedrock.BedrockScreen;
import com.uxplima.uxmlib.command.annotation.AnnotatedCommands;
import com.uxplima.uxmlib.command.annotation.CommandLine;
import com.uxplima.uxmlib.command.annotation.CommandMessages;
import com.uxplima.uxmlib.command.annotation.ConfiguredCommands;
import com.uxplima.uxmlib.command.annotation.ParamResolvers;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.common.KeyedCooldowns;
import com.uxplima.uxmlib.common.Log;
import com.uxplima.uxmlib.config.ClasspathFiles;
import com.uxplima.uxmlib.content.ContentHooks;
import com.uxplima.uxmlib.content.Operands;
import com.uxplima.uxmlib.gui.CatalogueWords;
import com.uxplima.uxmlib.gui.Guis;
import com.uxplima.uxmlib.gui.style.MenuSoundsFile;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderExpansions;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderRegistry;
import com.uxplima.uxmlib.item.HeldItemGuard;
import com.uxplima.uxmlib.menu.MenuBasics;
import com.uxplima.uxmlib.menu.Menus;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.binding.MenuPlaceholders;
import com.uxplima.uxmlib.menu.providers.IconProviderRegistry;
import com.uxplima.uxmlib.menu.providers.IconProviders;
import com.uxplima.uxmlib.menu.render.ItemRenderer;
import com.uxplima.uxmlib.menu.render.MenuRenderer;
import com.uxplima.uxmlib.menu.runtime.MenuListener;
import com.uxplima.uxmlib.packet.display.ServerHologramPackets;
import com.uxplima.uxmlib.packet.item.ItemViews;
import com.uxplima.uxmlib.scheduler.PaperScheduler;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.storage.migration.MigrationResources;
import com.uxplima.uxmlib.storage.sql.Database;
import com.uxplima.uxmlib.storage.sql.StorageCopy;
import com.uxplima.uxmlib.storage.sql.StorageSettings;
import com.uxplima.uxmlib.storage.sync.DataSynchronizer;
import com.uxplima.uxmlib.storage.sync.DataSynchronizers;
import com.uxplima.uxmlib.text.language.FilePlayerLanguages;
import com.uxplima.uxmlib.text.language.LanguageChoices;
import com.uxplima.uxmlib.text.language.LanguageFileUpdates;
import com.uxplima.uxmlib.text.language.LanguageResolver;
import com.uxplima.uxmlib.text.language.LanguageServices;
import com.uxplima.uxmlib.text.language.Languages;
import com.uxplima.uxmlib.text.message.LocaleSource;
import com.uxplima.uxmlib.text.message.MessageCatalog;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import com.uxplima.uxmlib.text.style.Theme;
import com.uxplima.uxmlib.text.style.ThemeFiles;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurateException;

final class PluginModule {

    private static final String THEME_FOLDER = "uxmTheme";

    private boolean placeholdersPublished;

    private static final String MESSAGES = "messages";

    private static final String MIGRATIONS = "db/migration";

    private static final String MENUS = "menus";

    private record Window(String id, int rows) {}

    private static final List<Window> WINDOWS = List.of(
            new Window(WardrobeMenus.WARDROBE, 5),
            new Window(WardrobeMenus.CATEGORY, 6),
            new Window(WardrobeMenus.BOXES, 3),
            new Window(RouletteMenu.MENU, 3));

    private static final int ADDED_WINDOW_ROWS = 6;

    private static final String[] SHIPPED_CATEGORIES = {
        "trail", "halo", "cloak", "balloon", "pet", "mount", "morph", "hat", "suit", "banner", "emote", "gadget"
    };

    private final JavaPlugin plugin;
    private final PluginSettings settings;
    private final CosmeticFiles cosmeticFiles;
    private final BoxFiles boxFiles;
    private final StationFiles stationFiles;
    private final Catalogues catalogues;

    private @Nullable Database database;
    private com.uxplima.uxmlib.storage.sql.@org.jspecify.annotations.Nullable StorageSettings storageOpened;

    private @Nullable DataSynchronizer sync;

    private @Nullable Runnable unpublish;

    private @Nullable Styler styler;

    private @Nullable Messages messages;

    private @Nullable FilePlayerLanguages store;

    private @Nullable LanguageResolver resolver;

    private @Nullable Languages languages;

    private static final java.time.Duration LANGUAGE_WATCH = java.time.Duration.ofSeconds(1);

    private com.uxplima.uxmlib.scheduler.@Nullable TaskHandle saveTask;

    private @Nullable ItemViews itemViews;

    private static final java.time.Duration SAVE_PERIOD = java.time.Duration.ofMinutes(5L);

    private @Nullable Menus menus;
    private @Nullable MenuListener menuClicks;
    private @Nullable Windows windows;
    private @Nullable AnimationClock clock;
    private @Nullable FollowerAnimator followers;
    private @Nullable StationHolograms holograms;

    PluginModule(JavaPlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        Path dataFolder = plugin.getDataFolder().toPath();
        extractDefaults(dataFolder);
        this.settings = new PluginSettings(dataFolder.resolve("config.conf"));
        this.cosmeticFiles = new CosmeticFiles(
                dataFolder.resolve("categories"),
                name -> styler().apply(name, settings.current().language().defaultLocale()),
                plugin.getSLF4JLogger());
        this.boxFiles = new BoxFiles(dataFolder.resolve("boxes.conf"), plugin.getSLF4JLogger());
        this.stationFiles = new StationFiles(dataFolder.resolve(StationFiles.FILE), plugin.getSLF4JLogger());
        this.stationFiles.reload();
        this.catalogues = new Catalogues(cosmeticFiles.load(), boxFiles.load());
    }

    void wire() {
        Operands.readingSkills(ContentHooks.skillLevels(plugin.getServer()));
        Path dataFolder = plugin.getDataFolder().toPath();
        PluginSettings.Snapshot snapshot = settings.current();
        Scheduler scheduler = new PaperScheduler(plugin);
        this.languages = readLanguages();
        reportLanguageProblems();

        FilePlayerLanguages chosen =
                FilePlayerLanguages.loadedFrom(plugin.getDataFolder().toPath().resolve("languages.conf"));
        this.store = chosen;

        LanguageResolver languageResolver =
                new LanguageResolver(() -> settings.current().language(), chosen, LanguageServices::registered);
        this.resolver = languageResolver;
        LanguageChoices languageChoices = new LanguageChoices(
                this::foundLocales, languageResolver, settings.current().language());

        Messages messages = buildMessages(languageResolver);
        this.messages = messages;
        settings.afterReload(this::reloadMessages);
        Guis.install(plugin, scheduler);

        Database openDatabase = openDatabase();
        this.database = openDatabase;
        DataSynchronizer sync = DataSynchronizers.forStore(
                settings.current().storage(),
                openDatabase,
                scheduler,
                settings.current().syncEvery());
        this.sync = sync;
        SqlWardrobeRepository repository = new SqlWardrobeRepository(
                openDatabase,
                settings.current().storage().table("equipped"),
                settings.current().storage().table("owned"),
                plugin.getSLF4JLogger(),
                sync);
        WardrobeRepository wardrobes = repository;

        CosmeticsWallet wallet = new CosmeticsWallet(ServerCurrencies.of(
                plugin.getName(), settings.current().economy().treasuryWait(), System.getLogger(plugin.getName())));
        wallet.problemWith(settings.current().economy().currency())
                .ifPresent(problem -> plugin.getSLF4JLogger()
                        .warn(
                                "economy.currency {} Nothing in the wardrobe can be bought until it is"
                                        + " changed or that plugin is installed.",
                                problem));
        Economy economy = economy(scheduler, wallet);
        CosmeticPermissions permissions =
                new BukkitCosmeticPermissions(plugin.getServer(), snapshot.wildcardPermission());

        AnimationClock animationClock =
                new AnimationClock(scheduler, snapshot.animation().tick(), plugin.getSLF4JLogger());
        this.clock = animationClock;

        ParticleAnimator particles = new ParticleAnimator(
                snapshot.animation().tick(), snapshot.animation().maxParticlesPerFrame(), plugin.getSLF4JLogger());
        FollowerAnimator entities = new FollowerAnimator(
                plugin.getServer(),
                scheduler,
                snapshot.animation().tick(),
                snapshot.animation().followerSpeed(),
                plugin.getSLF4JLogger());
        this.followers = entities;
        BukkitWornItems worn = new BukkitWornItems(
                plugin.getServer(), scheduler, snapshot.animation().tick(), plugin.getSLF4JLogger());
        GadgetProps gadgetProps = new GadgetProps(scheduler);
        BukkitOneShotEffects oneShots = new BukkitOneShotEffects(
                plugin.getServer(),
                scheduler,
                messages,
                styler(),
                gadgetProps,
                () -> settings.current().gadgetSlot(),
                plugin.getSLF4JLogger());

        animationClock.add(
                PlayerFrames.class,
                new PlayerFrames(plugin.getServer(), scheduler, List.of(particles, entities, worn)));
        animationClock.add(
                StationAnimator.class,
                new StationAnimator(
                        stationFiles,
                        plugin.getServer(),
                        scheduler,
                        snapshot.animation().tick(),
                        plugin.getSLF4JLogger()));
        StationHolograms stationHolograms = new StationHolograms(
                plugin.getServer(),
                scheduler,
                ServerHologramPackets.orNone(plugin),
                stationFiles::current,
                this::styler,
                this::messages,
                catalogues,
                this::stationSign,
                plugin.getSLF4JLogger());
        this.holograms = stationHolograms;
        animationClock.add(StationHolograms.class, stationHolograms);

        CosmeticEffects effects = new CosmeticEffects(particles, entities, worn, oneShots);
        KeyedCooldowns<Category> cooldowns = KeyedCooldowns.create();
        RandomGenerator random = new SecureRandom();

        Unlocks unlocks = new Unlocks(permissions);
        EquipCosmetic equip = new EquipCosmetic(catalogues, wardrobes, unlocks, effects);
        UnequipCosmetic unequip = new UnequipCosmetic(catalogues, wardrobes, effects);
        UnequipAllCosmetics unequipAll = new UnequipAllCosmetics(wardrobes, effects);
        RestoreCosmetics restore = new RestoreCosmetics(catalogues, wardrobes, unlocks, effects);
        repository.whenChangedElsewhere(changed -> {
            org.bukkit.entity.Player player = plugin.getServer().getPlayer(changed);
            if (player != null) {
                scheduler.entity(player, () -> {
                    effects.clearAll(changed);
                    restore.run(changed);
                });
            }
        });
        GrantCosmetic grant = new GrantCosmetic(catalogues, wardrobes);
        RevokeCosmetic revoke = new RevokeCosmetic(catalogues, wardrobes, effects);
        BuyCosmetic buy = new BuyCosmetic(
                catalogues,
                wardrobes,
                unlocks,
                economy,
                () -> settings.current().economy().purchaseEnabled());
        OpenMysteryBox openBox = new OpenMysteryBox(
                catalogues,
                wardrobes,
                permissions,
                economy,
                random,
                () -> settings.current().economy().duplicateRefundFraction());
        TriggerBurst burst = new TriggerBurst(catalogues, wardrobes, unlocks, effects, cooldowns);

        CosmeticMoments moments = new CosmeticMoments(plugin.getServer(), scheduler, messages, wallet, styler());
        Replies replies =
                new Replies(messages, economy, () -> settings.current().effects(), moments, plugin.getSLF4JLogger());
        CosmeticIcons icons = new CosmeticIcons(messages, styler(), economy);
        MenuBindings bindings = new MenuBindings();
        Windows openWindows = buildWindows(scheduler, bindings, messages);
        RouletteMenu roulette = new RouletteMenu(
                openWindows,
                settings,
                catalogues,
                openBox,
                icons,
                messages,
                scheduler,
                animationClock,
                replies,
                random);
        WardrobeMenus menus = new WardrobeMenus(
                bindings,
                openWindows,
                catalogues,
                wardrobes,
                unlocks,
                economy,
                messages,
                scheduler,
                replies,
                equip,
                unequip,
                unequipAll,
                buy,
                burst,
                roulette);
        readWindows();
        for (String unanswered : bindings.validate(openWindows.specs())) {
            plugin.getSLF4JLogger().warn("A window file names '{}', and nothing answers it.", unanswered);
        }

        EntitySweeper sweeper = new EntitySweeper(plugin.getServer(), scheduler, plugin.getSLF4JLogger());
        registerListeners(
                repository,
                scheduler,
                restore,
                effects,
                cooldowns,
                icons,
                messages,
                menus,
                burst,
                replies,
                roulette,
                sweeper,
                gadgetProps,
                unequip);
        ItemViews views = new ItemViews(
                plugin,
                scheduler,
                new CosmeticItemView(
                        new OpenerItem(settings, icons),
                        oneShots,
                        id -> catalogues.cosmetics().find(id),
                        messages,
                        this::languageOf,
                        viewer -> {
                            Player online = plugin.getServer().getPlayer(viewer);
                            return online == null ? null : online.getName();
                        }));
        views.followLanguage(viewer -> messages().localeOf(viewer).toLanguageTag(), LANGUAGE_WATCH);
        views.install();
        this.itemViews = views;
        registerCommands(
                dataFolder,
                scheduler,
                wardrobes,
                messages,
                menus,
                unequip,
                unequipAll,
                grant,
                revoke,
                sweeper,
                replies,
                languageChoices);
        plugin.getServer().getPluginManager().registerEvents(new LanguageListener(languageResolver), plugin);
        this.saveTask = scheduler.asyncTimer(SAVE_PERIOD, SAVE_PERIOD, handle -> saveChoices());
        registerPlaceholders(wardrobes, messages);

        stationHolograms.ensure();

        if (snapshot.sweepOnStart()) {
            sweeper.sweep(removed -> {
                if (removed > 0) {
                    plugin.getSLF4JLogger().info("Removed {} cosmetic entities left by the last run", removed);
                }
            });
        }
    }

    private java.util.List<com.uxplima.uxmlib.health.HealthCheck> healthChecks() {
        Database opened = this.database;
        com.uxplima.uxmlib.storage.sql.StorageSettings openedWith = this.storageOpened;
        Windows open = this.windows;
        return java.util.List.of(
                PluginHealth.storage(
                        () -> opened != null && opened.ping(),
                        () -> opened == null || openedWith == null ? "not open" : openedWith.describe(opened)),
                PluginHealth.windows(() -> open == null ? 0 : open.specs().size()),
                PluginHealth.content(() -> catalogues.cosmetics().size()),
                PluginHealth.placeholders(() -> placeholdersPublished));
    }

    private void takeThePlaceholdersDown() {
        if (unpublish != null) {
            unpublish.run();
            unpublish = null;
        }
    }

    void shutdown() {
        Operands.forgetEverything();
        takeThePlaceholdersDown();
        if (saveTask != null) {
            saveTask.cancel();
            saveTask = null;
        }
        if (itemViews != null) {
            itemViews.uninstall();
            itemViews = null;
        }
        saveChoices();
        if (menuClicks != null) {
            menuClicks.uninstall();
            menuClicks = null;
        }
        if (menus != null) {
            menus.shutdown();
            menus = null;
        }
        if (clock != null) {
            clock.close();
        }
        if (followers != null) {
            followers.close();
        }
        if (holograms != null) {
            holograms.close();
        }
        Guis.uninstall();
        if (sync != null) {
            sync.close();
            sync = null;
        }
        if (database != null) {
            database.close();
        }
    }

    private Windows buildWindows(Scheduler scheduler, MenuBindings bindings, Messages messages) {
        IconProviderRegistry ours = new IconProviderRegistry();
        ours.register(new CosmeticIconProvider());
        MenuRenderer renderer = new MenuRenderer(
                new ItemRenderer(
                        new CatalogueWords(messages, styler()),
                        () -> styler().theme(),
                        bindings.placeholders(),
                        IconProviders.defaults().withRuntime(ours)),
                bindings.conditions());
        Menus engine = Menus.builder(renderer, scheduler, bindings.lists())
                .openRegistries(bindings.actions(), bindings.conditions())
                .bedrock(BedrockDetector.forServer(plugin.getServer()), BedrockScreen.forServer(plugin.getServer()))
                .build();
        this.menus = engine;
        MenuBasics.register(bindings, engine);
        MenuPlaceholders.registerPaging(bindings.placeholders());
        MenuSoundsFile menuSounds =
                MenuSoundsFile.read(plugin.getDataFolder().toPath().resolve("config.conf"), "menu.sounds");
        settings.afterReload(menuSounds::reload);
        MenuListener clicks = MenuListener.builder(
                        renderer, bindings.actions(), bindings.conditions(), scheduler, plugin)
                .feedback(menuSounds)
                .build();
        clicks.install();
        this.menuClicks = clicks;

        Windows openWindows =
                new Windows(engine, messages, plugin.getDataFolder().toPath(), Log.of(plugin.getLogger()));
        this.windows = openWindows;
        return openWindows;
    }

    private void readWindows() {
        Windows open = windows;
        if (open == null) {
            return;
        }
        for (Window window : WINDOWS) {
            open.read(window.id(), window.rows());
        }
        open.readOthers(WINDOWS.stream().map(Window::id).toList(), ADDED_WINDOW_ROWS);
    }

    private void reload() {
        settings.reload();
        stationFiles.reload();
        readWindows();
        catalogues.replace(cosmeticFiles.load(), boxFiles.load());
        if (holograms != null) {
            holograms.close();
            holograms.ensure();
        }
    }

    private Optional<Locale> languageOf(UUID viewer) {
        ItemViews views = itemViews;
        return views == null ? Optional.empty() : views.languageOf(viewer).map(Locale::forLanguageTag);
    }

    private void registerListeners(
            SqlWardrobeRepository repository,
            Scheduler scheduler,
            RestoreCosmetics restore,
            CosmeticEffects effects,
            KeyedCooldowns<Category> cooldowns,
            CosmeticIcons icons,
            Messages messages,
            WardrobeMenus menus,
            TriggerBurst burst,
            Replies replies,
            RouletteMenu roulette,
            EntitySweeper sweeper,
            GadgetProps gadgetProps,
            UnequipCosmetic unequip) {
        var manager = plugin.getServer().getPluginManager();
        manager.registerEvents(repository, plugin);
        SessionListener sessions = new SessionListener(
                settings, repository, restore, effects, cooldowns, new OpenerItem(settings, icons), messages);
        manager.registerEvents(sessions, plugin);
        manager.registerEvents(new CosmeticItemListener(menus, burst, replies), plugin);
        manager.registerEvents(new HeldItemGuard(CosmeticItems::isOurs), plugin);
        manager.registerEvents(
                new StationListener(
                        stationFiles,
                        catalogues,
                        roulette,
                        menus,
                        messages,
                        () -> settings.current().stations().clicks()),
                plugin);
        manager.registerEvents(new StationProtectionListener(stationFiles), plugin);
        manager.registerEvents(sweeper, plugin);
        manager.registerEvents(new PaintedBlockListener(gadgetProps), plugin);
        manager.registerEvents(new CosmeticBlastListener(), plugin);
        manager.registerEvents(new CosmeticMobListener(), plugin);
        manager.registerEvents(new MountListener(unequip, scheduler, replies), plugin);
    }

    private void registerCommands(
            Path dataFolder,
            Scheduler scheduler,
            WardrobeRepository wardrobes,
            Messages messages,
            WardrobeMenus menus,
            UnequipCosmetic unequip,
            UnequipAllCosmetics unequipAll,
            GrantCosmetic grant,
            RevokeCosmetic revoke,
            EntitySweeper sweeper,
            Replies replies,
            LanguageChoices languageChoices) {
        ConfiguredCommands commands = ConfiguredCommands.load(dataFolder.resolve("commands.conf"));
        ParamResolvers resolvers = ParamResolvers.withDefaults()
                .messages(CommandMessages.fromCatalogue(messages))
                .replacer(FromConfig.class, commands.replacer())
                .suggestions(LanguageSuggestions.KEY, new LanguageSuggestions(languageChoices))
                .suggestions(CosmeticSuggestions.OWNED, new CosmeticSuggestions(catalogues, wardrobes, true))
                .suggestions(CosmeticSuggestions.ALL, new CosmeticSuggestions(catalogues, wardrobes, false))
                .suggestions(StationSuggestions.KEY, new StationSuggestions(stationFiles))
                .suggestions(BoxSuggestions.KEY, new BoxSuggestions(catalogues))
                .suggestions(StationPieceSuggestions.KEY, new StationPieceSuggestions());

        if (commands.isEnabled(CosmeticsCommand.KEY, "cosmetics")) {
            AnnotatedCommands.register(
                    plugin,
                    new CosmeticsCommand(
                            menus,
                            unequip,
                            unequipAll,
                            replies,
                            messages,
                            scheduler,
                            languageChoices,
                            () -> settings.current().language()),
                    resolvers,
                    scheduler);
        }
        if (commands.isEnabled(AdminCommand.KEY, "uxmcosmetics")) {
            AnnotatedCommands.register(
                    plugin,
                    new AdminCommand(
                            this::reload,
                            new PlacedStations(stationFiles, settings, requireHolograms()),
                            catalogues,
                            grant,
                            revoke,
                            sweeper,
                            replies,
                            messages,
                            scheduler,
                            plugin.getPluginMeta().getVersion(),
                            this::healthChecks),
                    resolvers,
                    scheduler);
        }
    }

    private StationHolograms requireHolograms() {
        StationHolograms built = holograms;
        if (built == null) {
            throw new IllegalStateException("the station holograms are built before the commands");
        }
        return built;
    }

    private void registerPlaceholders(WardrobeRepository wardrobes, Messages messages) {
        this.unpublish = PlaceholderExpansions.registered(
                        CosmeticPlaceholders.IDENTIFIER,
                        new PlaceholderRegistry().fallback(new CosmeticPlaceholders(catalogues, wardrobes, messages)),
                        "UXPLIMA",
                        plugin.getPluginMeta().getVersion())
                .orElse(null);
        this.placeholdersPublished = unpublish != null;
    }

    private Economy economy(Scheduler scheduler, CosmeticsWallet wallet) {
        return new WalletEconomy(
                plugin.getServer(),
                scheduler,
                wallet,
                () -> settings.current().economy().currency(),
                () -> settings.current().economy().formatter(),
                plugin.getSLF4JLogger());
    }

    private Database openDatabase() {
        StorageSettings storage = settings.current().storage();
        Database opened = storage.open(plugin.getDataFolder().toPath(), plugin.getName());
        this.storageOpened = storage;
        Consumer<Database> migrate = into -> storage.migrate(
                into, MigrationResources.loadRequired(getClass().getClassLoader(), MIGRATIONS), "owned");
        StorageCopy.atStart(storage, plugin.getDataFolder().toPath(), migrate, opened);
        return opened;
    }

    private Messages messages() {
        return Objects.requireNonNull(messages, "messages are built before anything asks for them");
    }

    private Styler styler() {
        if (styler == null) {
            styler = new Styler(loadTheme());
        }
        return styler;
    }

    private Theme loadTheme() {
        Path dataFolder = plugin.getDataFolder().toPath();
        try {
            return ThemeFiles.load(ThemeFiles.shared(dataFolder, THEME_FOLDER), ThemeFiles.own(dataFolder));
        } catch (ConfigurateException | IllegalArgumentException unreadableTheme) {
            plugin.getSLF4JLogger().warn("Cannot read theme.conf. The shipped palette is used.", unreadableTheme);
            return Theme.defaults();
        }
    }

    private Messages buildMessages(LocaleSource locales) {
        return new Messages(loadCatalog(), locales);
    }

    private Locale defaultLocale() {
        return settings.current().language().defaultLocale();
    }

    private PluginSettings.HologramLook stationSign() {
        return settings.current().stations().sign();
    }

    private void reloadMessages() {
        if (messages == null) {
            return;
        }
        styler().reload(loadTheme());
        this.languages = readLanguages();
        reportLanguageProblems();
        LanguageResolver current = resolver;
        messages.reload(
                loadCatalog(),
                current == null ? LocaleSource.ofDefault(defaultLocale()) : current,
                Map.of(),
                TagResolver.empty());
    }

    private Languages readLanguages() {
        return Languages.load(
                plugin.getDataFolder().toPath().resolve(MESSAGES),
                defaultLocale(),
                getClass().getClassLoader(),
                MESSAGES);
    }

    private void reportLanguageProblems() {
        Languages read = languages;
        if (read == null) {
            return;
        }
        for (String problem : read.problems()) {
            plugin.getSLF4JLogger().warn(problem);
        }
    }

    private MessageCatalog loadCatalog() {
        Languages read = languages;
        if (read == null) {
            read = readLanguages();
            this.languages = read;
        }
        return styler().style(read.catalog(), everyKey(), read.entries(), defaultLocale());
    }

    private java.util.Set<Locale> foundLocales() {
        Languages read = languages;
        return read == null ? java.util.Set.of(defaultLocale()) : read.locales();
    }

    private void saveChoices() {
        FilePlayerLanguages open = store;
        if (open == null || !open.dirty()) {
            return;
        }
        try {
            open.save();
        } catch (RuntimeException unwritable) {
            plugin.getSLF4JLogger().warn("Cannot write the language store.", unwritable);
        }
    }

    private static List<MessageKey> everyKey() {
        List<MessageKey> keys = new ArrayList<>(List.of(Keys.values()));
        keys.addAll(List.of(CommandLine.values()));
        return keys;
    }

    private void mergeShippedConfig(Path dataFolder) {
        Path file = dataFolder.resolve("config.conf");
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            if (PluginSettings.bringUpToDate(file, getClass().getClassLoader())) {
                plugin.getSLF4JLogger()
                        .info("config.conf has the keys this release adds. Nothing you wrote changed, and the"
                                + " file as it was is in backups/.");
            }
        } catch (RuntimeException unreadable) {
            plugin.getSLF4JLogger().warn("config.conf could not be brought up to date: {}", unreadable.getMessage());
        }
    }

    private void extractDefaults(Path dataFolder) {
        saveIfAbsent(dataFolder, "config.conf");
        mergeShippedConfig(dataFolder);
        saveIfAbsent(dataFolder, "commands.conf");
        saveSharedTheme(dataFolder);
        saveIfAbsent(dataFolder, "boxes.conf");
        for (String window : ClasspathFiles.list(getClass().getClassLoader(), MENUS)) {
            saveIfAbsent(dataFolder, MENUS + "/" + window);
        }
        saveIfAbsent(dataFolder, StationFiles.FILE);
        reportCorrectedLines(
                LanguageFileUpdates.bringUpToDate(getClass().getClassLoader(), MESSAGES, dataFolder.resolve(MESSAGES)));
        for (String category : SHIPPED_CATEGORIES) {
            saveIfAbsent(dataFolder, "categories/" + category + ".conf");
        }
    }

    private void saveSharedTheme(Path dataFolder) {
        Path shared = ThemeFiles.shared(dataFolder, THEME_FOLDER);
        if (Files.isRegularFile(shared)) {
            return;
        }
        try (InputStream shipped = plugin.getResource("theme.conf")) {
            if (shipped == null) {
                return;
            }
            Path folder = shared.getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            Files.copy(shipped, shared);
        } catch (IOException unwritable) {
            plugin.getSLF4JLogger()
                    .warn("Cannot write the theme to {}. The shipped palette is used.", shared, unwritable);
        }
    }

    private void saveIfAbsent(Path dataFolder, String resource) {
        if (Files.isRegularFile(dataFolder.resolve(resource))) {
            return;
        }
        plugin.saveResource(resource, false);
    }

    private void reportCorrectedLines(LanguageFileUpdates.Report report) {
        if (!report.updated().isEmpty()) {
            plugin.getSLF4JLogger()
                    .info(
                            "Corrected {} language lines nobody had changed: {}",
                            report.updated().size(),
                            report.updated());
        }
    }
}
