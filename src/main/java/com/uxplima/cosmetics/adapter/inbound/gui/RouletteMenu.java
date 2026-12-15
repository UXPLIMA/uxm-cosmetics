package com.uxplima.cosmetics.adapter.inbound.gui;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import net.kyori.adventure.text.Component;

import com.uxplima.cosmetics.adapter.inbound.Replies;
import com.uxplima.cosmetics.adapter.outbound.PluginSettings;
import com.uxplima.cosmetics.adapter.outbound.effect.AnimationClock;
import com.uxplima.cosmetics.application.Catalogues;
import com.uxplima.cosmetics.application.OpenMysteryBox;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.box.MysteryBox;
import com.uxplima.cosmetics.domain.box.RewardEntry;
import com.uxplima.uxmlib.common.Sounds;
import com.uxplima.uxmlib.gui.Guis;
import com.uxplima.uxmlib.gui.SimpleGui;
import com.uxplima.uxmlib.gui.item.GuiItem;
import com.uxplima.uxmlib.gui.style.MenuTitles;
import com.uxplima.uxmlib.menu.spec.MenuItemSpec;
import com.uxplima.uxmlib.menu.spec.MenuSpec;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;

public final class RouletteMenu {

    public static final String MENU = "roulette";

    private static final String STRIP = "strip";

    private static final String FILLER = "filler";

    private final Windows windows;
    private final PluginSettings settings;
    private final Catalogues catalogues;
    private final OpenMysteryBox openBox;
    private final CosmeticIcons icons;
    private final Messages messages;
    private final Scheduler scheduler;
    private final AnimationClock clock;
    private final Replies replies;
    private final RandomGenerator random;

    public RouletteMenu(
            Windows windows,
            PluginSettings settings,
            Catalogues catalogues,
            OpenMysteryBox openBox,
            CosmeticIcons icons,
            Messages messages,
            Scheduler scheduler,
            AnimationClock clock,
            Replies replies,
            RandomGenerator random) {
        this.windows = Objects.requireNonNull(windows, "windows");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.catalogues = Objects.requireNonNull(catalogues, "catalogues");
        this.openBox = Objects.requireNonNull(openBox, "openBox");
        this.icons = Objects.requireNonNull(icons, "icons");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.replies = Objects.requireNonNull(replies, "replies");
        this.random = Objects.requireNonNull(random, "random");
    }

    public void open(Player player, MysteryBox box) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(box, "box");
        player.closeInventory();
        if (windows.spec(MENU).isEmpty()) {
            windows.sayMissing(player, MENU);
            return;
        }

        scheduler.async(() -> replies.guarded(player, () -> {
            OpenMysteryBox.Outcome outcome = openBox.run(player.getUniqueId(), box);
            Optional<Cosmetic> prize = prizeOf(outcome);
            if (prize.isEmpty()) {
                replies.report(player, outcome);
                return;
            }
            scheduler.entity(player, () -> play(player, box, prize.get(), outcome));
        }));
    }

    private static Optional<Cosmetic> prizeOf(OpenMysteryBox.Outcome outcome) {
        return switch (outcome) {
            case OpenMysteryBox.Outcome.Won won -> Optional.of(won.cosmetic());
            case OpenMysteryBox.Outcome.Refunded refunded -> Optional.of(refunded.cosmetic());
            case OpenMysteryBox.Outcome.NotPermitted _,
                    OpenMysteryBox.Outcome.EconomyUnavailable _,
                    OpenMysteryBox.Outcome.NotEnoughMoney _,
                    OpenMysteryBox.Outcome.BrokenReward _ -> Optional.empty();
        };
    }

    private void play(Player player, MysteryBox box, Cosmetic prize, OpenMysteryBox.Outcome outcome) {
        Optional<MenuSpec> found = windows.spec(MENU);
        if (found.isEmpty()) {
            windows.sayMissing(player, MENU);
            return;
        }
        MenuSpec spec = found.get();
        PluginSettings.Roulette layout = settings.current().menus().roulette();
        List<Integer> cells = slotsOf(spec, STRIP);
        if (cells.isEmpty()) {
            windows.sayMissing(player, MENU);
            return;
        }

        SimpleGui gui = Guis.gui()
                .title(MenuTitles.lay(
                        titleOf(spec.title(), player, messages, icons.styler()),
                        icons.theme().titleAlignment()))
                .rows(spec.rows())
                .build();
        pad(gui, spec);

        List<ItemStack> strip = strip(player, box, prize, layout.spins(), cells.size());
        Object key = new Object();
        Runnable stop = () -> clock.remove(key);
        RouletteEnding ending = new RouletteEnding(stop, () -> tellWon(player, layout, outcome));
        gui.onClose(event -> ending.end());

        clock.add(key, new Strip(player, gui, strip, cells, layout, clock.tick(), stop, ending));
        gui.open(player);
    }

    private void tellWon(Player player, PluginSettings.Roulette layout, OpenMysteryBox.Outcome outcome) {
        if (!player.isOnline()) {
            return;
        }
        Sounds.resolve(layout.winSound()).ifPresent(value -> player.playSound(player, value, 1.0f, 1.0f));
        replies.report(player, outcome);
    }

    private void pad(SimpleGui gui, MenuSpec spec) {
        MenuItemSpec filler = spec.items().get(FILLER);
        if (filler == null) {
            return;
        }
        GuiItem pane = GuiItem.display(icons.filler(filler.material()));
        for (int slot : filler.slots().slots()) {
            if (slot < gui.size()) {
                gui.set(slot, pane);
            }
        }
    }

    private static List<Integer> slotsOf(MenuSpec spec, String id) {
        MenuItemSpec item = spec.items().get(id);
        return item == null ? List.of() : item.slots().slots();
    }

    private List<ItemStack> strip(Player player, MysteryBox box, Cosmetic prize, int spins, int width) {
        List<Cosmetic> candidates = candidates(box);
        List<ItemStack> strip = new ArrayList<>(spins + width);
        for (int index = 0; index < spins + width; index++) {
            Cosmetic shown = candidates.isEmpty() ? prize : candidates.get(random.nextInt(candidates.size()));
            strip.add(icons.cosmetic(player, shown, false, false, colourOf(shown)));
        }
        strip.set(spins + width / 2, icons.cosmetic(player, prize, true, false, colourOf(prize)));
        return strip;
    }

    private static String colourOf(Cosmetic cosmetic) {
        return String.valueOf(List.of(Category.values()).indexOf(cosmetic.category()));
    }

    private List<Cosmetic> candidates(MysteryBox box) {
        List<Cosmetic> found = new ArrayList<>();
        for (RewardEntry entry : box.rewards().entries()) {
            if (entry.isDrawable()) {
                catalogues.cosmetics().find(entry.cosmetic()).ifPresent(found::add);
            }
        }
        return found;
    }

    private final class Strip implements AnimationClock.Participant {

        private final Player player;
        private final SimpleGui gui;
        private final List<ItemStack> strip;
        private final List<Integer> cells;
        private final PluginSettings.Roulette layout;
        private final Duration tick;
        private final Runnable stop;
        private final RouletteEnding ending;

        private int step;
        private long waiting;

        private Strip(
                Player player,
                SimpleGui gui,
                List<ItemStack> strip,
                List<Integer> cells,
                PluginSettings.Roulette layout,
                Duration tick,
                Runnable stop,
                RouletteEnding ending) {
            this.player = player;
            this.gui = gui;
            this.strip = strip;
            this.cells = cells;
            this.layout = layout;
            this.tick = tick;
            this.stop = stop;
            this.ending = ending;
        }

        @Override
        public void tick(long frame) {
            if (waiting > 0) {
                waiting--;
                return;
            }
            int current = step++;
            waiting = ticksFor(current);
            scheduler.entity(player, () -> draw(current));
        }

        private void draw(int current) {
            if (!player.isOnline()) {
                stop.run();
                return;
            }
            if (ending.ended()) {
                return;
            }
            for (int column = 0; column < cells.size(); column++) {
                gui.set(cells.get(column), GuiItem.display(strip.get(current + column)));
            }
            gui.refresh();

            if (current >= layout.spins()) {
                ending.end();
                return;
            }
            Sounds.resolve(layout.tickSound()).ifPresent(value -> player.playSound(player, value, 0.4f, 1.6f));
        }

        private long ticksFor(int current) {
            int spins = Math.max(1, layout.spins());
            double share = Math.min(1.0, (double) current / spins);
            long millis = Math.round(layout.startInterval().toMillis()
                    + share
                            * (layout.endInterval().toMillis()
                                    - layout.startInterval().toMillis()));
            return Math.max(1L, Math.round((double) millis / tick.toMillis()));
        }
    }

    static Component titleOf(String written, Player viewer, Messages messages, Styler styler) {
        return Text.mini(styler.apply(messages.expandLine(viewer, written), messages.localeOf(viewer)));
    }
}
