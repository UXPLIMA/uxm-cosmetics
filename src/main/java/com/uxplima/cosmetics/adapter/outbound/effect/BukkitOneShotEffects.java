package com.uxplima.cosmetics.adapter.outbound.effect;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.IntSupplier;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Server;
import org.bukkit.Sound;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.UseCooldown;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import com.uxplima.cosmetics.application.message.CosmeticText;
import com.uxplima.cosmetics.application.message.Keys;
import com.uxplima.cosmetics.application.port.OneShotEffects;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.CosmeticTag;
import com.uxplima.cosmetics.domain.shape.BurstStep;
import com.uxplima.cosmetics.domain.shape.CosmeticShape;
import com.uxplima.cosmetics.domain.shape.GadgetAction;
import com.uxplima.cosmetics.domain.shape.Geometry;
import com.uxplima.cosmetics.domain.shape.ItemSpec;
import com.uxplima.cosmetics.domain.shape.Offset;
import com.uxplima.cosmetics.domain.shape.Push;
import com.uxplima.uxmlib.common.Sounds;
import com.uxplima.uxmlib.gui.style.Lore;
import com.uxplima.uxmlib.gui.style.Tiles;
import com.uxplima.uxmlib.item.HeldItems;
import com.uxplima.uxmlib.item.ItemBuilder;
import com.uxplima.uxmlib.particle.ParticleOptions;
import com.uxplima.uxmlib.particle.Particles;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class BukkitOneShotEffects implements OneShotEffects {

    private static final long BUBBLE_FRAME_MS = 50L;

    private static final Duration BUBBLE_FRAME = Duration.ofMillis(BUBBLE_FRAME_MS);

    private static final long SERVER_TICK_MS = 50L;

    private static final double BUBBLE_SPIN = 9d;

    private static final double BUBBLE_BOB = 0.12d;

    private static final double BUBBLE_BOB_STEP = 0.2d;

    private final Server server;
    private final Scheduler scheduler;
    private final Messages messages;
    private final Styler styler;
    private final IntSupplier gadgetSlot;
    private final GadgetActions actions;
    private final Logger logger;

    public BukkitOneShotEffects(
            Server server,
            Scheduler scheduler,
            Messages messages,
            Styler styler,
            GadgetProps props,
            IntSupplier gadgetSlot,
            Logger logger) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.styler = Objects.requireNonNull(styler, "styler");
        this.logger = Objects.requireNonNull(logger, "logger");
        this.gadgetSlot = Objects.requireNonNull(gadgetSlot, "gadgetSlot");
        this.actions = new GadgetActions(props, messages, logger);
    }

    @Override
    public void equip(UUID owner, Cosmetic cosmetic, CosmeticShape.Burst shape) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(cosmetic, "cosmetic");
        Objects.requireNonNull(shape, "shape");

        Category category = cosmetic.category();
        ItemSpec spec = shape.item();
        if (spec == null) {
            return;
        }
        Player player = server.getPlayer(owner);
        if (player == null) {
            return;
        }
        scheduler.entity(player, () -> {
            ItemStack item;
            try {
                item = CosmeticItems.marked(
                        held(Words.of(messages, player), cosmetic, spec, shape), category.id(), cosmetic.id());
            } catch (IllegalArgumentException unusable) {
                logger.warn("Cannot build the {} of {}: {}", category.id(), owner, unusable.getMessage());
                return;
            }
            HeldItems.place(
                    player.getInventory(),
                    gadgetSlot.getAsInt(),
                    item,
                    held -> CosmeticItems.markOf(held)
                            .filter(category.id()::equals)
                            .isPresent());
        });
    }

    @Override
    public void unequip(UUID owner, Category category) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(category, "category");
        Player player = server.getPlayer(owner);
        if (player == null) {
            return;
        }
        scheduler.entity(player, () -> clear(player, category));
    }

    @Override
    public void unequipAll(UUID owner) {
        Objects.requireNonNull(owner, "owner");
        Player player = server.getPlayer(owner);
        if (player == null) {
            return;
        }
        scheduler.entity(player, () -> {
            for (Category category : Category.values()) {
                clear(player, category);
            }
        });
    }

    @Override
    public void play(UUID owner, Category category, CosmeticShape.Burst shape) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(shape, "shape");
        Player player = server.getPlayer(owner);
        if (player == null) {
            return;
        }

        CosmeticShape.Bubble bubble = shape.bubble();
        if (bubble != null) {
            scheduler.entity(player, () -> show(player, category, bubble));
        }

        GadgetAction action = shape.action();
        if (action != null) {
            scheduler.entity(player, () -> actions.run(player, category, action));
        }
        scheduler.entity(player, () -> sweep(player, category, shape.cooldown()));

        Duration waited = Duration.ZERO;
        boolean first = true;
        for (BurstStep step : shape.steps()) {
            Duration at = waited;
            boolean withSound = first;
            if (at.isZero()) {
                scheduler.entity(player, () -> playStep(player, shape, step, withSound));
            } else {
                scheduler.entityLater(player, at, () -> playStep(player, shape, step, withSound));
            }
            waited = waited.plus(step.delay());
            first = false;
        }
    }

    private void sweep(Player player, Category category, Duration cooldown) {
        if (cooldown.isZero() || cooldown.isNegative()) {
            return;
        }
        ItemStack held = null;
        for (ItemStack item : player.getInventory().getStorageContents()) {
            if (item != null
                    && CosmeticItems.markOf(item).filter(category.id()::equals).isPresent()) {
                held = item;
                break;
            }
        }
        if (held == null) {
            return;
        }
        player.setCooldown(held, (int) (cooldown.toMillis() / SERVER_TICK_MS));
    }

    private void playStep(Player player, CosmeticShape.Burst shape, BurstStep step, boolean withSound) {
        if (!player.isOnline()) {
            return;
        }
        if (withSound) {
            throwPlayer(player, shape.push());
        }
        ParticleOptions options;
        try {
            options = ParticleSpecs.resolve(step.particle());
        } catch (IllegalArgumentException unusable) {
            logger.warn("Cannot play a burst for {}: {}", player.getUniqueId(), unusable.getMessage());
            return;
        }

        Location feet = Players.feetOf(player);
        List<Offset> offsets = Geometry.figure(
                step.figure(), step.radius(), step.height(), step.particle().count());
        for (Offset offset : offsets) {
            Location where = feet.clone().add(offset.x(), offset.y(), offset.z());
            Particles.spawn(
                    Objects.requireNonNull(where.getWorld(), "world"),
                    where,
                    options,
                    1,
                    step.particle().spread(),
                    step.particle().spread(),
                    step.particle().spread(),
                    step.particle().speed());
        }

        String soundKey = shape.sound();
        if (withSound && soundKey != null) {
            Optional<Sound> sound = Sounds.resolve(soundKey);
            if (sound.isPresent()) {
                player.getWorld().playSound(feet, sound.get(), shape.volume(), shape.pitch());
            } else {
                logger.warn("Unknown sound in a burst: {}", soundKey);
            }
        }
    }

    @SuppressWarnings("FutureReturnValueIgnored")
    private void show(Player player, Category category, CosmeticShape.Bubble bubble) {
        ItemStack shown;
        try {
            shown = ItemSpecs.build(bubble.item());
        } catch (IllegalArgumentException unusable) {
            logger.warn("Cannot show the {} of {}: {}", category.id(), player.getUniqueId(), unusable.getMessage());
            return;
        }
        Location base = Players.feetOf(player).add(0d, bubble.height(), 0d);
        ItemDisplay display = player.getWorld().spawn(base, ItemDisplay.class, made -> {
            made.setItemStack(shown);
            made.setPersistent(false);
            made.setBillboard(Display.Billboard.FIXED);
            made.setTeleportDuration(1);
            CosmeticEntities.tag(made, new CosmeticTag(player.getUniqueId(), category));
        });

        long frames = Math.max(1L, bubble.life().toMillis() / BUBBLE_FRAME_MS);
        AtomicLong drawn = new AtomicLong();
        scheduler.entityTimer(display, BUBBLE_FRAME, BUBBLE_FRAME, handle -> {
            long frame = drawn.incrementAndGet();
            if (!display.isValid() || !player.isOnline() || frame > frames) {
                pop(display);
                handle.cancel();
                return;
            }
            Location where = Players.feetOf(player)
                    .add(0d, bubble.height() + Math.sin(frame * BUBBLE_BOB_STEP) * BUBBLE_BOB, 0d);
            where.setYaw((float) (frame * BUBBLE_SPIN % 360d));
            where.setPitch(0f);
            display.teleportAsync(where);
        });
    }

    private static void pop(ItemDisplay display) {
        if (!display.isValid()) {
            return;
        }
        Location where = display.getLocation();
        display.getWorld().spawnParticle(Particle.POOF, where, 8, 0.15d, 0.15d, 0.15d, 0.02d);
        display.remove();
    }

    private static void throwPlayer(Player player, @Nullable Push push) {
        if (push == null || push.isStill()) {
            return;
        }
        Vector along = Players.feetOf(player).getDirection().setY(0d);
        if (along.lengthSquared() > 1e-6d) {
            along.normalize().multiply(push.forward());
        } else {
            along.zero();
        }
        player.setVelocity(along.setY(push.up()));
    }

    private ItemStack held(Words words, Cosmetic cosmetic, ItemSpec spec, CosmeticShape.Burst shape) {
        Component title =
                words.of(Keys.MENU_COSMETIC_TITLE, Text.component("name", words.of(CosmeticText.of(cosmetic))));

        Component lore = Lore.of(styler.theme())
                .crumb(words.of(
                        Keys.MENU_COSMETIC_CRUMB,
                        Text.component("category", words.of(CosmeticText.of(cosmetic.category())))))
                .description(
                        words.of(Keys.MENU_LORE_DESCRIPTION),
                        words.of(
                                cosmetic.hasDescription()
                                        ? CosmeticText.descriptionOf(cosmetic)
                                        : Keys.MENU_COSMETIC_DESCRIPTION))
                .details(words.of(Keys.MENU_LORE_DETAILS))
                .row(
                        words.of(Keys.GADGET_COOLDOWN_LABEL),
                        words.of(
                                Keys.GADGET_COOLDOWN_VALUE,
                                Text.placeholder("seconds", String.valueOf(seconds(shape.cooldown())))))
                .action(words.of(Keys.GADGET_LORE))
                .build();

        ItemStack item = ItemBuilder.from(ItemSpecs.build(spec))
                .name(Tiles.blankName())
                .lore(Tiles.titled(styler.theme(), title, lore))
                .build();
        item.setData(DataComponentTypes.USE_COOLDOWN, cooldownOf(cosmetic, shape));
        return item;
    }

    public ItemStack worded(ItemStack real, Cosmetic cosmetic, CosmeticShape.Burst shape, Words words) {
        Objects.requireNonNull(real, "real");
        Objects.requireNonNull(cosmetic, "cosmetic");
        Objects.requireNonNull(shape, "shape");
        Objects.requireNonNull(words, "words");
        ItemSpec spec = shape.item();
        if (spec == null) {
            return real;
        }
        ItemMeta drawn = held(words, cosmetic, spec, shape).getItemMeta();
        ItemStack shown = real.clone();
        shown.editMeta(meta -> {
            meta.displayName(drawn.displayName());
            meta.lore(drawn.lore());
        });
        return shown;
    }

    private static UseCooldown cooldownOf(Cosmetic cosmetic, CosmeticShape.Burst shape) {
        return UseCooldown.useCooldown(Math.max(0.05f, shape.cooldown().toMillis() / 1000f))
                .cooldownGroup(Key.key(
                        "uxmcosmetics",
                        cosmetic.category().id() + "/" + cosmetic.id().value()))
                .build();
    }

    private static long seconds(Duration cooldown) {
        return Math.max(1L, (cooldown.toMillis() + 999L) / 1000L);
    }

    private static void clear(Player player, Category category) {
        PlayerInventory inventory = player.getInventory();
        ItemStack[] contents = inventory.getContents();
        for (int slot = 0; slot < contents.length; slot++) {
            ItemStack item = contents[slot];
            if (item == null) {
                continue;
            }
            if (CosmeticItems.markOf(item).filter(category.id()::equals).isPresent()) {
                inventory.setItem(slot, null);
            }
        }
    }
}
