package com.uxplima.cosmetics.adapter.outbound.effect;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntConsumer;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;

import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.CosmeticTag;
import com.uxplima.uxmlib.scheduler.Scheduler;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public final class GadgetProps {

    private static final double PAINT_RANGE = 4096d;

    private static final float PROP_SCALE = 1f;

    private final Scheduler scheduler;

    private final Map<Location, BlockData> standing = new ConcurrentHashMap<>();

    public GadgetProps(Scheduler scheduler) {
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
    }

    private static final double HALF_WIDTH = 0.3d;

    public boolean holdsUp(Location feet) {
        Objects.requireNonNull(feet, "feet");
        for (double below : new double[] {0.01d, 1.01d}) {
            for (double dx : new double[] {-HALF_WIDTH, HALF_WIDTH}) {
                for (double dz : new double[] {-HALF_WIDTH, HALF_WIDTH}) {
                    BlockData painted = standing.get(corner(feet.clone().add(dx, -below, dz)));
                    if (painted != null && painted.getMaterial().isSolid()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public @Nullable BlockData standingAt(Location where) {
        return standing.get(corner(where));
    }

    private static Location corner(Location where) {
        return where.getBlock().getLocation();
    }

    public void frames(Player player, int frames, Duration period, IntConsumer body) {
        AtomicInteger at = new AtomicInteger();
        scheduler.entityTimer(player, period, period, handle -> {
            int frame = at.incrementAndGet();
            if (!player.isOnline() || frame > frames) {
                handle.cancel();
                return;
            }
            body.accept(frame);
        });
    }

    public void framesAt(Location where, int frames, Duration period, IntConsumer body) {
        AtomicInteger at = new AtomicInteger();
        scheduler.regionTimer(where, period, period, handle -> {
            int frame = at.incrementAndGet();
            if (frame > frames) {
                handle.cancel();
                return;
            }
            body.accept(frame);
        });
    }

    public void later(Location where, Duration delay, Runnable body) {
        scheduler.regionLater(where, delay, body);
    }

    public void paint(Block block, BlockData data, Duration life) {
        BlockData before = block.getBlockData();
        Location where = corner(block.getLocation());
        standing.put(where, data);
        show(where, data);
        later(where, life, () -> {
            standing.remove(where);
            show(where, before);
        });
    }

    public void paintAll(Map<Location, BlockData> plan, Duration life) {
        if (plan.isEmpty()) {
            return;
        }
        Map<Location, BlockData> before = remember();
        Location anywhere = plan.keySet().iterator().next();
        for (Map.Entry<Location, BlockData> painted : plan.entrySet()) {
            Location where = corner(painted.getKey());
            before.put(where, where.getBlock().getBlockData());
            standing.put(where, painted.getValue());
            show(where, painted.getValue());
        }
        later(
                anywhere,
                life,
                () -> before.forEach((where, data) -> {
                    standing.remove(where);
                    show(where, data);
                }));
    }

    public void keepPainted(Player viewer, Block block) {
        Location where = corner(block.getLocation());
        BlockData painted = standing.get(where);
        if (painted == null) {
            return;
        }
        later(where, Duration.ofMillis(100L), () -> {
            if (viewer.isOnline() && standing.containsKey(where)) {
                viewer.sendBlockChange(where, painted);
            }
        });
    }

    public static boolean paintable(Block block) {
        Material type = block.getType();
        return type.isSolid() && type != Material.BEDROCK && type != Material.BARRIER;
    }

    public static void show(Location where, BlockData data) {
        World world = where.getWorld();
        if (world == null) {
            return;
        }
        for (Player viewer : world.getPlayers()) {
            if (Players.feetOf(viewer).distanceSquared(where) <= PAINT_RANGE) {
                viewer.sendBlockChange(where, data);
            }
        }
    }

    public ItemDisplay prop(Location where, ItemStack item, double scale, Player owner, Category category) {
        World world = Objects.requireNonNull(where.getWorld(), "world");
        return world.spawn(where, ItemDisplay.class, made -> {
            made.setItemStack(item);
            made.setPersistent(false);
            made.setBillboard(Display.Billboard.FIXED);
            made.setTeleportDuration(2);
            if (scale != PROP_SCALE) {
                Transformation shown = made.getTransformation();
                float size = (float) scale;
                made.setTransformation(new Transformation(
                        shown.getTranslation(),
                        shown.getLeftRotation(),
                        new Vector3f(size, size, size),
                        shown.getRightRotation()));
            }
            CosmeticEntities.tag(made, new CosmeticTag(owner.getUniqueId(), category));
        });
    }

    public Item toss(Location where, ItemStack item, Vector thrown, Duration life, Player owner, Category category) {
        World world = Objects.requireNonNull(where.getWorld(), "world");
        Item dropped = world.dropItem(where, item, made -> {
            made.setPersistent(false);
            made.setInvulnerable(true);
            made.setCanPlayerPickup(false);
            made.setCanMobPickup(false);
            made.setWillAge(false);
            made.setPickupDelay(Integer.MAX_VALUE);
            CosmeticEntities.tag(made, new CosmeticTag(owner.getUniqueId(), category));
        });
        dropped.setVelocity(thrown);
        later(where, life, () -> pop(dropped));
        return dropped;
    }

    public static void pop(Entity prop) {
        if (!prop.isValid()) {
            return;
        }
        Location where = prop.getLocation();
        Objects.requireNonNull(where.getWorld(), "world")
                .spawnParticle(Particle.POOF, where, 8, 0.2d, 0.2d, 0.2d, 0.02d);
        prop.remove();
    }

    public static Location rope(Location from, Location to, double along) {
        return from.clone().add(to.clone().subtract(from).toVector().multiply(along));
    }

    public static Vector along(Player player) {
        Vector flat = Players.feetOf(player).getDirection().setY(0d);
        return flat.lengthSquared() < 1e-4d ? new Vector(0d, 0d, 1d) : flat.normalize();
    }

    public static Vector aim(Player player) {
        return player.getEyeLocation().getDirection().normalize();
    }

    public static Vector beside(Player player) {
        Vector forward = along(player);
        return new Vector(-forward.getZ(), 0d, forward.getX());
    }

    public static void sound(Player player, Sound sound, float volume, float pitch) {
        player.getWorld().playSound(Players.feetOf(player), sound, volume, pitch);
    }

    public static void sound(Location where, Sound sound, float volume, float pitch) {
        Objects.requireNonNull(where.getWorld(), "world").playSound(where, sound, volume, pitch);
    }

    public static void spray(Location where, Particle particle, int count, double spread, double speed) {
        World world = where.getWorld();
        if (world != null) {
            world.spawnParticle(particle, where, count, spread, spread, spread, speed);
        }
    }

    public static void spray(Location where, ItemStack item, int count, double spread, double speed) {
        World world = where.getWorld();
        if (world != null) {
            world.spawnParticle(Particle.ITEM, where, count, spread, spread, spread, speed, item);
        }
    }

    public static void spray(Location where, BlockData data, int count, double spread) {
        World world = where.getWorld();
        if (world != null) {
            world.spawnParticle(Particle.BLOCK, where, count, spread, spread, spread, 0d, data);
        }
    }

    public static void drift(Location where, BlockData data, int count, double spread) {
        World world = where.getWorld();
        if (world != null) {
            world.spawnParticle(Particle.FALLING_DUST, where, count, spread, spread, spread, 0d, data);
        }
    }

    public static boolean roomAt(Location floor, int reach) {
        Block middle = floor.getBlock();
        for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
                if (!middle.getRelative(x, -1, z).getType().isSolid()) {
                    return false;
                }
                if (middle.getRelative(x, 0, z).getType().isSolid()
                        || middle.getRelative(x, 1, z).getType().isSolid()) {
                    return false;
                }
            }
        }
        return true;
    }

    public static Map<Location, BlockData> remember() {
        return new HashMap<>();
    }
}
