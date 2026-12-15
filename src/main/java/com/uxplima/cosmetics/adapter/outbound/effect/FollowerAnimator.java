package com.uxplima.cosmetics.adapter.outbound.effect;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Input;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Horse;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.bukkit.entity.Steerable;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;

import net.kyori.adventure.util.TriState;

import com.uxplima.cosmetics.application.port.EntityFollowers;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.CosmeticTag;
import com.uxplima.cosmetics.domain.shape.Attachment;
import com.uxplima.cosmetics.domain.shape.CosmeticShape;
import com.uxplima.cosmetics.domain.shape.Dress;
import com.uxplima.cosmetics.domain.shape.ItemSpec;
import com.uxplima.cosmetics.domain.shape.ParticleSpec;
import com.uxplima.uxmlib.particle.ParticleOptions;
import com.uxplima.uxmlib.particle.Particles;
import com.uxplima.uxmlib.scheduler.Scheduler;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class FollowerAnimator implements EntityFollowers, PlayerFrame, AutoCloseable {

    private record Follower(
            Entity entity,
            CosmeticShape.Follower shape,
            @Nullable Entity anchor,
            int respawns) {}

    private static final int MAX_RESPAWNS = 3;

    private static final double CLOSE_ENOUGH = 4d;

    private static final double WALK_SPEED = 1.3d;

    private static final float HALF_TURN = 180f;

    private static final double LEAD_DROP = -0.4d;

    private static final double BOB_HEIGHT = 0.22d;

    private static final double BOB_STEP = 0.286d;

    private static final double SWAY_WIDTH = 0.12d;

    private static final double SWAY_STEP = 0.222d;

    private static final float TILT_ANGLE = 9f;

    private static final double TILT_STEP = 0.16d;

    private static final double RIDE_SPEED = 0.42d;

    private static final double RIDE_JUMP = 0.55d;

    private static final double PRESSED = 1.0E-4d;

    private static final long SERVER_TICK_MS = 50L;

    private static final Duration ONE_TICK = Duration.ofMillis(SERVER_TICK_MS);

    private static final long MAX_TELEPORT_TICKS = 59L;

    private static final List<DyeColor> RAINBOW = List.of(
            DyeColor.RED,
            DyeColor.ORANGE,
            DyeColor.YELLOW,
            DyeColor.LIME,
            DyeColor.LIGHT_BLUE,
            DyeColor.BLUE,
            DyeColor.MAGENTA,
            DyeColor.PINK);

    private final Server server;
    private final Scheduler scheduler;
    private final CosmeticCollisions collisions;
    private final Duration tick;
    private final Logger logger;
    private final double speed;
    private final int frameTicks;
    private final Map<UUID, Map<Category, Follower>> active = new ConcurrentHashMap<>();

    public FollowerAnimator(Server server, Scheduler scheduler, Duration tick, double speed, Logger logger) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.logger = Objects.requireNonNull(logger, "logger");
        this.collisions = new CosmeticCollisions(server, scheduler, logger);
        this.tick = Objects.requireNonNull(tick, "tick");
        if (speed <= 0d || speed > 1d) {
            throw new IllegalArgumentException("speed must be between 0 and 1, got: " + speed);
        }
        this.speed = speed;
        this.frameTicks = (int) Math.max(1L, Math.min(MAX_TELEPORT_TICKS, tick.toMillis() / SERVER_TICK_MS));
    }

    @Override
    public void spawn(UUID owner, Category category, CosmeticShape.Follower shape) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(shape, "shape");

        Player player = server.getPlayer(owner);
        if (player == null) {
            return;
        }
        scheduler.entity(player, () -> spawnNow(player, category, shape, 0));
    }

    @Override
    public void despawn(UUID owner, Category category) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(category, "category");
        Map<Category, Follower> followers = active.get(owner);
        if (followers == null) {
            return;
        }
        Follower removed = followers.remove(category);
        if (followers.isEmpty()) {
            active.remove(owner);
        }
        if (removed != null) {
            remove(owner, removed);
        }
    }

    @Override
    public void despawnAll(UUID owner) {
        Objects.requireNonNull(owner, "owner");
        Map<Category, Follower> followers = active.remove(owner);
        if (followers != null) {
            followers.values().forEach(follower -> remove(owner, follower));
        }
        Player player = server.getPlayer(owner);
        if (player != null) {
            scheduler.entity(player, () -> CosmeticEntities.removeRidden(player));
        }
    }

    @Override
    public Set<UUID> activePlayers() {
        return Set.copyOf(active.keySet());
    }

    @Override
    public void render(Player player, long frame) {
        Map<Category, Follower> followers = active.get(player.getUniqueId());
        if (followers == null || followers.isEmpty()) {
            return;
        }
        for (Map.Entry<Category, Follower> entry : List.copyOf(followers.entrySet())) {
            Follower follower = entry.getValue();
            if (!follower.entity().isValid()) {
                followers.remove(entry.getKey());
                despawnCarried(follower);
                if (follower.respawns() >= MAX_RESPAWNS) {
                    logger.warn(
                            "Giving up on the {} of {}: it was removed {} times in a row",
                            entry.getKey().id(),
                            player.getUniqueId(),
                            follower.respawns());
                    continue;
                }
                spawnNow(player, entry.getKey(), follower.shape(), follower.respawns() + 1);
                continue;
            }
            move(player, follower, frame);
            Dress worn = follower.shape().dress();
            if (worn != null && worn.rainbow()) {
                repaint(follower.entity(), frame);
            }
            aura(follower, frame);
        }
    }

    private void aura(Follower follower, long frame) {
        ParticleSpec spec = follower.shape().aura();
        if (spec == null) {
            return;
        }
        Entity entity = follower.entity();
        World world = entity.getWorld();
        Location where = entity.getLocation().add(0d, entity.getHeight() * 0.5d, 0d);
        try {
            ParticleOptions options = spec.isLive()
                    ? ParticleSpecs.live(spec, RainbowTint.at(frame, this.tick, 0d))
                    : ParticleSpecs.resolve(spec);
            Particles.spawn(
                    world, where, options, spec.count(), spec.spread(), spec.spread(), spec.spread(), spec.speed());
        } catch (IllegalArgumentException unusable) {
            return;
        }
    }

    @Override
    public void close() {
        for (Map.Entry<UUID, Map<Category, Follower>> owner : active.entrySet()) {
            Player player = server.getPlayer(owner.getKey());
            for (Follower follower : owner.getValue().values()) {
                try {
                    if (player != null) {
                        detach(player, follower);
                    }
                    despawnCarried(follower);
                    collisions.release(follower.entity());
                    follower.entity().remove();
                } catch (RuntimeException refused) {
                    logger.warn("Could not remove a cosmetic entity on disable; the next startup will", refused);
                }
            }
        }
        active.clear();
    }

    private void spawnNow(Player player, Category category, CosmeticShape.Follower shape, int respawns) {
        World world = player.getWorld();
        Location target = targetOf(player, shape, 0L);
        UUID owner = player.getUniqueId();

        EntityType type;
        try {
            type = EntityType.valueOf(shape.entityType());
        } catch (IllegalArgumentException unknown) {
            logger.warn("Cannot spawn the {} of {}: {}", category.id(), owner, unknown.getMessage());
            return;
        }

        Entity spawned;
        try {
            spawned = world.spawnEntity(
                    target,
                    type,
                    CreatureSpawnEvent.SpawnReason.CUSTOM,
                    entity -> prepare(entity, shape, new CosmeticTag(owner, category), frameTicks));
        } catch (IllegalArgumentException | IllegalStateException refused) {
            logger.warn("The world refused the {} of {}: {}", category.id(), owner, refused.getMessage());
            return;
        }
        if (!spawned.isValid()) {
            logger.warn("The {} of {} was spawned and removed at once; something cancelled it", category.id(), owner);
            return;
        }
        collisions.keepClear(spawned);
        Entity anchor = anchor(player, spawned, shape, new CosmeticTag(owner, category));
        if (anchor != null) {
            collisions.keepClear(anchor);
        }
        attach(player, spawned, shape);
        if (shape.attachment() == Attachment.RIDE && !(spawned instanceof AbstractHorse)) {
            steer(player, spawned);
        }
        active.computeIfAbsent(owner, key -> new ConcurrentHashMap<>())
                .put(category, new Follower(spawned, shape, anchor, respawns));
    }

    private @Nullable Entity anchor(Player player, Entity entity, CosmeticShape.Follower shape, CosmeticTag tag) {
        if (!shape.lead() || entity instanceof LivingEntity) {
            return null;
        }
        Chicken tied = player.getWorld().spawn(entity.getLocation(), Chicken.class, chicken -> {
            CosmeticEntities.tag(chicken, tag);
            chicken.setBaby();
            chicken.setAgeLock(true);
            chicken.setInvisible(true);
            chicken.setSilent(true);
            chicken.setInvulnerable(true);
            chicken.setCollidable(false);
            chicken.setPersistent(false);
            chicken.setGravity(false);
            chicken.setAware(false);
            chicken.setRemoveWhenFarAway(false);
        });
        tied.setLeashHolder(player);
        return tied;
    }

    private static void prepare(Entity entity, CosmeticShape.Follower shape, CosmeticTag tag, int frameTicks) {
        CosmeticEntities.tag(entity, tag);
        dress(entity, shape.dress());
        if (entity instanceof Display display) {
            dress(display, shape, frameTicks);
        }
        entity.setPersistent(false);
        entity.setSilent(true);
        entity.setInvulnerable(true);
        entity.setGlowing(shape.glowing());
        boolean walks = shape.attachment() == Attachment.FOLLOW || shape.attachment() == Attachment.RIDE;
        entity.setGravity(walks);
        if (entity instanceof LivingEntity living) {
            living.setCollidable(false);
            living.setRemoveWhenFarAway(false);
        }
        if (entity instanceof Mob mob) {
            mob.setAware(shape.attachment() == Attachment.FOLLOW || entity instanceof AbstractHorse);
            mob.setDespawnInPeacefulOverride(TriState.FALSE);
        }
        if (entity instanceof Ageable ageable) {
            if (shape.baby()) {
                ageable.setBaby();
            } else {
                ageable.setAdult();
            }
        }
    }

    private static void dress(Entity entity, @Nullable Dress worn) {
        if (worn == null || worn.isPlain()) {
            return;
        }
        if (entity instanceof Horse horse) {
            colourOf(Horse.Color.class, worn.color()).ifPresent(horse::setColor);
            colourOf(Horse.Style.class, worn.style()).ifPresent(horse::setStyle);
            armour(worn.armor()).ifPresent(piece -> horse.getInventory().setArmor(piece));
        }
        if (entity instanceof Sheep sheep) {
            colourOf(DyeColor.class, worn.color()).ifPresent(sheep::setColor);
        }
    }

    private static void repaint(Entity entity, long frame) {
        if (entity instanceof Sheep sheep) {
            sheep.setColor(RAINBOW.get(Math.floorMod((int) (frame / 2L), RAINBOW.size())));
        }
    }

    private static <T extends Enum<T>> Optional<T> colourOf(Class<T> kind, @Nullable String written) {
        if (written == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(Enum.valueOf(kind, written));
        } catch (IllegalArgumentException unknown) {
            return Optional.empty();
        }
    }

    private static Optional<ItemStack> armour(@Nullable String written) {
        if (written == null) {
            return Optional.empty();
        }
        Material material = Material.matchMaterial(written);
        return material == null ? Optional.empty() : Optional.of(new ItemStack(material));
    }

    private static void dress(Display display, CosmeticShape.Follower shape, int frameTicks) {
        display.setTeleportDuration(frameTicks);
        ItemSpec spec = shape.item();
        if (spec != null && display instanceof ItemDisplay item) {
            item.setItemStack(ItemSpecs.build(spec));
        }
        if (spec != null && display instanceof BlockDisplay block) {
            block.setBlock(ItemSpecs.material(spec.material()).createBlockData());
        }
        float size = (float) shape.scale();
        Vector3f middle =
                display instanceof BlockDisplay ? new Vector3f(-size / 2f, -size / 2f, -size / 2f) : new Vector3f();
        Transformation shown = display.getTransformation();
        display.setTransformation(new Transformation(
                middle, shown.getLeftRotation(), new Vector3f(size, size, size), shown.getRightRotation()));
    }

    private void despawnCarried(Follower follower) {
        Entity anchor = follower.anchor();
        if (anchor != null && anchor.isValid()) {
            collisions.release(anchor);
            anchor.remove();
        }
    }

    private static void attach(Player player, Entity entity, CosmeticShape.Follower shape) {
        switch (shape.attachment()) {
            case RIDE -> {
                saddle(player, entity);
                entity.addPassenger(player);
            }
            case DISGUISE -> player.setInvisible(true);
            case FLOAT -> {
                if (shape.lead() && entity instanceof LivingEntity living) {
                    living.setLeashHolder(player);
                }
            }
            case FOLLOW -> {}
        }
    }

    private static void saddle(Player player, Entity entity) {
        if (entity instanceof AbstractHorse horse) {
            horse.setTamed(true);
            horse.setOwner(player);
            horse.getInventory().setSaddle(new ItemStack(Material.SADDLE));
        }
        if (entity instanceof Steerable steerable) {
            steerable.setSaddle(true);
        }
    }

    private void remove(UUID owner, Follower follower) {
        Entity entity = follower.entity();
        Player player = server.getPlayer(owner);
        if (player == null) {
            scheduler.entity(entity, () -> {
                despawnCarried(follower);
                entity.remove();
            });
            return;
        }
        if (Bukkit.isOwnedByCurrentRegion(player)) {
            detach(player, follower);
        } else {
            scheduler.entity(player, () -> detach(player, follower));
        }
        scheduler.entity(entity, () -> {
            despawnCarried(follower);
            collisions.release(entity);
            entity.remove();
        });
    }

    private static void detach(Player player, Follower follower) {
        switch (follower.shape().attachment()) {
            case RIDE -> follower.entity().removePassenger(player);
            case DISGUISE -> player.setInvisible(false);
            case FLOAT -> {
                if (follower.entity() instanceof LivingEntity living) {
                    living.setLeashHolder(null);
                }
            }
            case FOLLOW -> {}
        }
    }

    @SuppressWarnings("FutureReturnValueIgnored")
    private void move(Player player, Follower follower, long frame) {
        CosmeticShape.Follower shape = follower.shape();
        Entity entity = follower.entity();
        if (shape.attachment() == Attachment.RIDE) {
            reseat(player, entity, shape);
            return;
        }
        Location target = targetOf(player, shape, frame);
        if (entity instanceof Display) {
            target.setYaw(target.getYaw() + HALF_TURN);
        }
        Location current = entity.getLocation();

        if (!Objects.equals(current.getWorld(), target.getWorld())
                || current.distanceSquared(target) > 256d
                || shape.attachment() == Attachment.DISGUISE) {
            entity.teleportAsync(target);
            trail(player, follower, target);
            return;
        }
        if (shape.attachment() == Attachment.FOLLOW && entity instanceof Mob mob) {
            walk(mob, target);
            return;
        }
        Location next = current.clone()
                .add(
                        (target.getX() - current.getX()) * speed,
                        (target.getY() - current.getY()) * speed,
                        (target.getZ() - current.getZ()) * speed);
        next.setYaw(target.getYaw());
        next.setPitch(0f);
        entity.teleportAsync(next);
        trail(player, follower, next);
    }

    @SuppressWarnings("FutureReturnValueIgnored")
    private static void trail(Player player, Follower follower, Location where) {
        Entity anchor = follower.anchor();
        if (anchor == null || !anchor.isValid()) {
            return;
        }
        anchor.teleportAsync(where.clone().add(0d, LEAD_DROP, 0d));
        if (anchor instanceof LivingEntity living && !living.isLeashed()) {
            living.setLeashHolder(player);
        }
    }

    private static void walk(Mob mob, Location target) {
        if (mob.getLocation().distanceSquared(target) > CLOSE_ENOUGH) {
            mob.getPathfinder().moveTo(target, WALK_SPEED);
        } else {
            mob.getPathfinder().stopPathfinding();
        }
    }

    private void steer(Player player, Entity mount) {
        scheduler.entityTimer(player, ONE_TICK, ONE_TICK, handle -> {
            if (!mount.isValid() || !player.isOnline()) {
                handle.cancel();
                return;
            }
            if (!mount.getPassengers().contains(player)) {
                return;
            }
            Location seat = Players.feetOf(player);
            Vector forward = seat.getDirection().setY(0d);
            if (forward.lengthSquared() < PRESSED) {
                return;
            }
            forward.normalize();
            Vector right = new Vector(-forward.getZ(), 0d, forward.getX());
            Input held = player.getCurrentInput();
            Vector push = new Vector();
            if (held.isForward()) {
                push.add(forward);
            }
            if (held.isBackward()) {
                push.subtract(forward);
            }
            if (held.isRight()) {
                push.add(right);
            }
            if (held.isLeft()) {
                push.subtract(right);
            }
            mount.setRotation(seat.getYaw(), 0f);
            if (push.lengthSquared() < PRESSED) {
                return;
            }
            Vector step = push.normalize().multiply(RIDE_SPEED);
            step.setY(
                    held.isJump() && mount.isOnGround()
                            ? RIDE_JUMP
                            : mount.getVelocity().getY());
            mount.setVelocity(step);
        });
    }

    @SuppressWarnings("FutureReturnValueIgnored")
    private static void reseat(Player player, Entity entity, CosmeticShape.Follower shape) {
        if (entity.getPassengers().contains(player) || player.getVehicle() != null) {
            return;
        }
        Location target = targetOf(player, shape, 0L);
        if (!Objects.equals(entity.getWorld(), target.getWorld())
                || entity.getLocation().distanceSquared(target) > 4d) {
            entity.teleportAsync(target);
            return;
        }
        entity.addPassenger(player);
    }

    private static Location targetOf(Player player, CosmeticShape.Follower shape, long frame) {
        Location feet = Players.feetOf(player);
        double yaw = Math.toRadians(feet.getYaw());
        double rightX = -Math.cos(yaw);
        double rightZ = -Math.sin(yaw);
        double backX = Math.sin(yaw);
        double backZ = -Math.cos(yaw);

        double side = shape.offsetSide();
        double up = shape.offsetUp();
        float tilt = 0f;
        if (shape.attachment() == Attachment.FLOAT) {
            up += Math.sin(frame * BOB_STEP) * BOB_HEIGHT;
            side += Math.cos(frame * SWAY_STEP) * SWAY_WIDTH;
            tilt = (float) (Math.sin(frame * TILT_STEP) * TILT_ANGLE);
        }

        Location target = feet.clone();
        target.add(rightX * side + backX * shape.offsetBack(), up, rightZ * side + backZ * shape.offsetBack());
        target.setYaw(target.getYaw() + tilt);
        target.setPitch(0f);
        return target;
    }
}
