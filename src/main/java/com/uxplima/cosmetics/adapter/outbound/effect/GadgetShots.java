package com.uxplima.cosmetics.adapter.outbound.effect;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Bat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.bukkit.entity.WitherSkull;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import net.kyori.adventure.util.TriState;

import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.CosmeticTag;
import com.uxplima.cosmetics.domain.shape.GadgetAction;
import org.slf4j.Logger;

final class GadgetShots {

    private static final List<EntityType> HARMLESS = List.of(
            EntityType.PIG,
            EntityType.COW,
            EntityType.SHEEP,
            EntityType.CHICKEN,
            EntityType.RABBIT,
            EntityType.FROG,
            EntityType.PANDA,
            EntityType.FOX);

    private static final List<DyeColor> DYES = List.of(
            DyeColor.RED,
            DyeColor.ORANGE,
            DyeColor.YELLOW,
            DyeColor.LIME,
            DyeColor.LIGHT_BLUE,
            DyeColor.BLUE,
            DyeColor.MAGENTA,
            DyeColor.PINK);

    private static final List<Material> WOOL = List.of(
            Material.RED_WOOL,
            Material.ORANGE_WOOL,
            Material.YELLOW_WOOL,
            Material.LIME_WOOL,
            Material.LIGHT_BLUE_WOOL,
            Material.BLUE_WOOL,
            Material.MAGENTA_WOOL,
            Material.PINK_WOOL);

    private static final Duration LITTER = Duration.ofSeconds(4L);

    private static final double GRAPPLE_REACH = 24d;

    private static final List<Material> PAINT = List.of(
            Material.ORANGE_WOOL,
            Material.MAGENTA_WOOL,
            Material.LIGHT_BLUE_WOOL,
            Material.YELLOW_WOOL,
            Material.LIME_WOOL,
            Material.PINK_WOOL,
            Material.CYAN_WOOL,
            Material.PURPLE_WOOL);

    private static final Duration FRAME = Duration.ofMillis(100L);

    private final GadgetProps props;
    private final Logger logger;

    GadgetShots(GadgetProps props, Logger logger) {
        this.props = Objects.requireNonNull(props, "props");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    static boolean owns(GadgetAction action) {
        return switch (action) {
            case CATAPULT,
                    WHEN_PIGS_FLY,
                    CREEPER_ASTRONAUT,
                    EXPLODING_SHEEP,
                    BAT_LAUNCHER,
                    FIRE_TRAIL,
                    GRAPPLING_HOOK,
                    PAINT_TRAIL,
                    ROCKET,
                    MOB_GUN,
                    RAILGUN,
                    EXPLOSIVE_BOW,
                    PAINTBALL_GUN,
                    ETHEREAL_PEARL,
                    FLAME_THROWER,
                    WATER_GUN,
                    WITHER_MISSILE,
                    CANNON -> true;
            default -> false;
        };
    }

    void run(Player player, Category category, GadgetAction action) {
        switch (action) {
            case CATAPULT -> catapult(player);
            case WHEN_PIGS_FLY -> whenPigsFly(player, category);
            case CREEPER_ASTRONAUT -> creeperAstronaut(player, category);
            case EXPLODING_SHEEP -> explodingSheep(player, category);
            case BAT_LAUNCHER -> batLauncher(player, category);
            case FIRE_TRAIL -> fireTrail(player);
            case GRAPPLING_HOOK -> grapplingHook(player);
            case PAINT_TRAIL -> paintTrail(player);
            case ROCKET -> rocket(player);
            case MOB_GUN -> mobGun(player, category);
            case RAILGUN -> railgun(player);
            case EXPLOSIVE_BOW -> explosiveBow(player);
            case PAINTBALL_GUN -> paintballGun(player);
            case ETHEREAL_PEARL -> etherealPearl(player);
            case FLAME_THROWER -> flameThrower(player);
            case WATER_GUN -> waterGun(player);
            case WITHER_MISSILE -> witherMissile(player, category);
            case CANNON -> cannon(player);
            default -> throw new IllegalStateException("not a shot: " + action);
        }
    }

    private static void catapult(Player player) {
        GadgetProps.sound(player, Sound.ENTITY_ARROW_SHOOT, 1f, 0.6f);
        GadgetProps.sound(player, Sound.BLOCK_PISTON_EXTEND, 1f, 0.7f);
        player.setVelocity(GadgetProps.along(player).multiply(2.2d).setY(0.9d));
        GadgetProps.spray(Players.feetOf(player), Particle.CLOUD, 20, 0.4d, 0.08d);
    }

    private void whenPigsFly(Player player, Category category) {
        GadgetProps.sound(player, Sound.ENTITY_PIG_AMBIENT, 1f, 1.4f);
        for (int made = 0; made < 4; made++) {
            double angle = Math.toRadians(made * 90d);
            Location where = Players.feetOf(player).add(Math.cos(angle) * 1.4d, 0.2d, Math.sin(angle) * 1.4d);
            Mob pig = spawn(player, category, where, EntityType.PIG, true);
            if (pig == null) {
                continue;
            }
            pig.setVelocity(new Vector(Math.cos(angle) * 0.25d, 0.9d, Math.sin(angle) * 0.25d));
            props.framesAt(where, 30, FRAME, frame -> {
                if (!pig.isValid()) {
                    return;
                }
                pig.setVelocity(pig.getVelocity().setY(0.28d));
                GadgetProps.spray(pig.getLocation(), Particle.CLOUD, 2, 0.15d, 0.01d);
                if (frame == 30) {
                    GadgetProps.pop(pig);
                }
            });
        }
    }

    private void creeperAstronaut(Player player, Category category) {
        Location where = Players.feetOf(player).add(GadgetProps.along(player).multiply(1.5d));
        Mob creeper = spawn(player, category, where, EntityType.CREEPER, false);
        GadgetProps.sound(player, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 0.9f, 1.2f);
        if (creeper == null) {
            return;
        }
        creeper.setGravity(false);
        props.framesAt(where, 40, FRAME, frame -> {
            if (!creeper.isValid()) {
                return;
            }
            Location risen = creeper.getLocation().add(0d, 0.12d, 0d);
            risen.setYaw(risen.getYaw() + 8f);
            Moves.to(creeper, risen);
            GadgetProps.spray(risen, Particle.CLOUD, 2, 0.15d, 0.02d);
            GadgetProps.spray(risen.clone().add(0d, -0.4d, 0d), Particle.FLAME, 3, 0.1d, 0.02d);
            if (frame == 40) {
                GadgetProps.pop(creeper);
            }
        });
    }

    private void explodingSheep(Player player, Category category) {
        Vector away = GadgetProps.along(player);
        Location where = Players.feetOf(player).add(away.clone().multiply(1.5d));
        Mob sheep = spawn(player, category, where, EntityType.SHEEP, false);
        GadgetProps.sound(player, Sound.ENTITY_SHEEP_AMBIENT, 1f, 1.3f);
        if (sheep == null) {
            return;
        }
        sheep.setVelocity(away.clone().multiply(0.6d));
        props.framesAt(where, 25, FRAME, frame -> {
            if (!sheep.isValid()) {
                return;
            }
            if (sheep instanceof Sheep coloured) {
                coloured.setColor(DYES.get(Math.floorMod(frame, DYES.size())));
            }
            if (frame < 22) {
                sheep.setVelocity(
                        away.clone().multiply(0.35d).setY(sheep.getVelocity().getY()));
                if (frame % 3 == 0) {
                    GadgetProps.sound(sheep.getLocation(), Sound.ENTITY_TNT_PRIMED, 0.6f, 1.6f);
                    GadgetProps.spray(sheep.getLocation().add(0d, 1d, 0d), Particle.SMOKE, 3, 0.15d, 0.01d);
                }
                return;
            }
            Location bang = sheep.getLocation().add(0d, 0.6d, 0d);
            sheep.remove();
            GadgetProps.spray(bang, Particle.EXPLOSION_EMITTER, 1, 0d, 0d);
            GadgetProps.sound(bang, Sound.ENTITY_GENERIC_EXPLODE, 1f, 1.2f);
            ThreadLocalRandom random = ThreadLocalRandom.current();
            for (Material wool : WOOL) {
                Vector thrown = new Vector(
                        random.nextGaussian() * 0.25d,
                        0.45d + random.nextDouble() * 0.3d,
                        random.nextGaussian() * 0.25d);
                props.toss(bang, new ItemStack(wool), thrown, LITTER, player, category);
            }
        });
    }

    private void batLauncher(Player player, Category category) {
        GadgetProps.sound(player, Sound.ENTITY_BAT_TAKEOFF, 1f, 1f);
        Location eye = player.getEyeLocation();
        Vector aim = GadgetProps.aim(player);
        List<Mob> flock = new ArrayList<>(8);
        for (int made = 0; made < 8; made++) {
            Mob bat = spawn(player, category, eye, EntityType.BAT, false);
            if (bat == null) {
                break;
            }
            if (bat instanceof Bat hanging) {
                hanging.setAwake(true);
            }
            bat.setGravity(false);
            flock.add(bat);
        }
        if (flock.isEmpty()) {
            return;
        }
        props.framesAt(eye, 30, FRAME, frame -> {
            ThreadLocalRandom random = ThreadLocalRandom.current();
            for (Mob bat : flock) {
                if (!bat.isValid()) {
                    continue;
                }
                if (frame == 30) {
                    GadgetProps.pop(bat);
                    continue;
                }
                bat.setVelocity(aim.clone()
                        .multiply(0.42d)
                        .add(new Vector(
                                random.nextGaussian() * 0.14d,
                                random.nextGaussian() * 0.1d + 0.04d,
                                random.nextGaussian() * 0.14d)));
                GadgetProps.spray(bat.getLocation(), Particle.SMOKE, 2, 0.12d, 0.01d);
                GadgetProps.spray(bat.getLocation(), Particle.SOUL_FIRE_FLAME, 1, 0.08d, 0.01d);
            }
            if (frame % 6 == 0) {
                GadgetProps.sound(player, Sound.ENTITY_BAT_LOOP, 0.6f, 1.2f);
            }
        });
    }

    private void fireTrail(Player player) {
        GadgetProps.sound(player, Sound.ITEM_FIRECHARGE_USE, 1f, 1.1f);
        props.frames(player, 40, Duration.ofMillis(120L), frame -> {
            Location under = Players.feetOf(player).add(0d, 0.1d, 0d);
            GadgetProps.spray(under, Particle.FLAME, 8, 0.25d, 0.02d);
            GadgetProps.spray(under, Particle.LAVA, 1, 0.1d, 0d);
            if (frame % 4 == 0) {
                GadgetProps.sound(under, Sound.BLOCK_FIRE_AMBIENT, 0.5f, 1.4f);
            }
        });
    }

    private void grapplingHook(Player player) {
        GadgetProps.sound(player, Sound.ENTITY_FISHING_BOBBER_THROW, 1f, 1.2f);
        Location eye = player.getEyeLocation();
        RayTraceResult hit = player.rayTraceBlocks(GRAPPLE_REACH);
        Location anchor = hit == null
                ? eye.clone().add(GadgetProps.aim(player).multiply(GRAPPLE_REACH))
                : hit.getHitPosition().toLocation(eye.getWorld());

        for (double along = 0.05d; along < 1d; along += 0.04d) {
            GadgetProps.spray(GadgetProps.rope(eye, anchor, along), Particle.CRIT, 1, 0d, 0d);
        }
        GadgetProps.spray(anchor, Particle.END_ROD, 12, 0.15d, 0.02d);
        GadgetProps.sound(anchor, Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 1f, 1.2f);

        Vector rope = anchor.toVector().subtract(Players.feetOf(player).toVector());
        double reach = rope.length();
        if (reach < 0.5d) {
            return;
        }
        player.setVelocity(
                rope.normalize().multiply(Math.min(2.8d, 1.1d + reach * 0.14d)).add(new Vector(0d, 0.45d, 0d)));
    }

    private void paintTrail(Player player) {
        GadgetProps.sound(player, Sound.ENTITY_SLIME_SQUISH, 1f, 1.2f);
        props.frames(player, 30, Duration.ofMillis(150L), frame -> {
            Block under = Players.feetOf(player).add(0d, -0.2d, 0d).getBlock();
            if (GadgetProps.paintable(under)) {
                props.paint(under, pick(PAINT).createBlockData(), Duration.ofSeconds(3L));
            }
        });
    }

    private void rocket(Player player) {
        GadgetProps.sound(player, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1f, 1f);
        player.setVelocity(new Vector(0d, 1.7d, 0d));
        GadgetProps.spray(Players.feetOf(player), Particle.EXPLOSION, 3, 0.2d, 0d);
        props.frames(player, 16, Duration.ofMillis(80L), frame -> {
            GadgetProps.spray(Players.feetOf(player), Particle.FLAME, 10, 0.2d, 0.05d);
            GadgetProps.spray(Players.feetOf(player), Particle.SMOKE, 5, 0.2d, 0.02d);
            if (frame == 16) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 100, 0, false, false));
                GadgetProps.spray(Players.feetOf(player), Particle.FIREWORK, 25, 0.5d, 0.1d);
                GadgetProps.sound(player, Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1f, 1f);
            }
        });
    }

    private void mobGun(Player player, Category category) {
        GadgetProps.sound(player, Sound.ENTITY_CHICKEN_EGG, 1f, 1f);
        Location eye = player.getEyeLocation();
        Mob fired = spawn(player, category, eye, pick(HARMLESS), true);
        if (fired == null) {
            return;
        }
        fired.setVelocity(GadgetProps.aim(player).multiply(1.5d));
        props.framesAt(eye, 30, FRAME, frame -> {
            if (frame == 30) {
                GadgetProps.pop(fired);
            }
        });
    }

    private static void railgun(Player player) {
        GadgetProps.sound(player, Sound.ENTITY_WARDEN_SONIC_BOOM, 1f, 1.8f);
        Location beam = player.getEyeLocation();
        Vector aim = GadgetProps.aim(player);
        for (int step = 0; step < 28; step++) {
            beam.add(aim.getX() * 0.9d, aim.getY() * 0.9d, aim.getZ() * 0.9d);
            if (beam.getBlock().getType().isSolid()) {
                GadgetProps.spray(beam, Particle.EXPLOSION_EMITTER, 1, 0d, 0d);
                GadgetProps.sound(beam, Sound.ENTITY_GENERIC_EXPLODE, 0.9f, 1.4f);
                return;
            }
            GadgetProps.spray(beam, Particle.ELECTRIC_SPARK, 3, 0.05d, 0.02d);
            GadgetProps.spray(beam, Particle.SONIC_BOOM, 1, 0d, 0d);
        }
    }

    private void explosiveBow(Player player) {
        GadgetProps.sound(player, Sound.ENTITY_ARROW_SHOOT, 1f, 1f);
        Arrow arrow =
                player.launchProjectile(Arrow.class, GadgetProps.aim(player).multiply(2d));
        arrow.setPersistent(false);
        props.framesAt(player.getEyeLocation(), 18, Duration.ofMillis(80L), frame -> {
            if (!arrow.isValid()) {
                return;
            }
            Location where = arrow.getLocation();
            GadgetProps.spray(where, Particle.FLAME, 3, 0.05d, 0.01d);
            if (frame == 18 || arrow.isOnGround()) {
                GadgetProps.spray(where, Particle.EXPLOSION_EMITTER, 1, 0d, 0d);
                GadgetProps.spray(where, Particle.FIREWORK, 25, 0.4d, 0.08d);
                GadgetProps.sound(where, Sound.ENTITY_GENERIC_EXPLODE, 1f, 1.1f);
                arrow.remove();
            }
        });
    }

    private void paintballGun(Player player) {
        GadgetProps.sound(player, Sound.ENTITY_SNOWBALL_THROW, 1f, 1.2f);
        Location eye = player.getEyeLocation();
        Vector aim = GadgetProps.aim(player);
        Location shot = eye.clone();
        for (int step = 0; step < 30; step++) {
            shot.add(aim.getX() * 0.8d, aim.getY() * 0.8d, aim.getZ() * 0.8d);
            GadgetProps.spray(shot, new ItemStack(Material.SLIME_BALL), 2, 0.02d, 0.01d);
            if (!shot.getBlock().getType().isSolid()) {
                continue;
            }
            splash(shot);
            return;
        }
    }

    private void splash(Location hit) {
        GadgetProps.spray(hit, Particle.FIREWORK, 20, 0.4d, 0.05d);
        GadgetProps.sound(hit, Sound.ENTITY_SLIME_SQUISH, 1f, 1.3f);
        for (int x = -2; x <= 2; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -2; z <= 2; z++) {
                    if (x * x + y * y + z * z > 4) {
                        continue;
                    }
                    Block block = hit.clone().add(x, y, z).getBlock();
                    if (GadgetProps.paintable(block)) {
                        props.paint(block, pick(PAINT).createBlockData(), Duration.ofSeconds(4L));
                    }
                }
            }
        }
    }

    private void etherealPearl(Player player) {
        GadgetProps.sound(player, Sound.BLOCK_BEACON_ACTIVATE, 0.8f, 1.6f);
        props.frames(player, 15, Duration.ofMillis(200L), frame -> {
            Location middle = Players.feetOf(player).add(0d, 1d, 0d);
            double closing = 1.6d - frame * 0.09d;
            for (double turn = 0d; turn < Math.PI * 2d; turn += Math.PI / 6d) {
                GadgetProps.spray(
                        middle.clone().add(Math.cos(turn) * closing, 0d, Math.sin(turn) * closing),
                        Particle.PORTAL,
                        1,
                        0d,
                        0d);
            }
            if (frame % 5 == 0) {
                GadgetProps.sound(player, Sound.BLOCK_NOTE_BLOCK_BIT, 0.7f, 0.8f + frame * 0.08f);
            }
            if (frame == 15) {
                Location landing =
                        Players.feetOf(player).add(GadgetProps.aim(player).multiply(12d));
                if (landing.getBlock().getType().isSolid()) {
                    landing.add(0d, 1d, 0d);
                }
                GadgetProps.spray(Players.feetOf(player).add(0d, 1d, 0d), Particle.PORTAL, 30, 0.3d, 0.1d);
                Moves.to(player, landing);
                GadgetProps.sound(landing, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
                GadgetProps.spray(landing.clone().add(0d, 1d, 0d), Particle.PORTAL, 30, 0.3d, 0.1d);
            }
        });
    }

    private void flameThrower(Player player) {
        GadgetProps.sound(player, Sound.ITEM_FIRECHARGE_USE, 1f, 1f);
        props.frames(player, 20, Duration.ofMillis(60L), frame -> {
            Location eye = player.getEyeLocation();
            Vector aim = GadgetProps.aim(player);
            for (double reach = 1d; reach <= 6d; reach += 0.8d) {
                Location tongue = eye.clone().add(aim.clone().multiply(reach));
                GadgetProps.spray(tongue, Particle.FLAME, 4, 0.15d, 0.05d);
                GadgetProps.spray(tongue, Particle.CAMPFIRE_COSY_SMOKE, 1, 0.1d, 0.02d);
            }
        });
    }

    private static void waterGun(Player player) {
        GadgetProps.sound(player, Sound.ITEM_BUCKET_EMPTY, 1f, 1.4f);
        Location eye = player.getEyeLocation();
        Vector aim = GadgetProps.aim(player);
        for (double reach = 1d; reach <= 8d; reach += 0.5d) {
            Location jet = eye.clone().add(aim.clone().multiply(reach)).add(0d, -reach * reach * 0.012d, 0d);
            GadgetProps.spray(jet, Particle.SPLASH, 6, 0.12d, 0.05d);
            GadgetProps.spray(jet, Particle.FALLING_WATER, 2, 0.1d, 0d);
        }
    }

    private void witherMissile(Player player, Category category) {
        GadgetProps.sound(player, Sound.ENTITY_WITHER_SHOOT, 1f, 1.4f);
        WitherSkull skull = player.launchProjectile(
                WitherSkull.class, GadgetProps.aim(player).multiply(1.2d));
        skull.setCharged(false);
        skull.setIsIncendiary(false);
        skull.setYield(0f);
        skull.setPersistent(false);
        CosmeticEntities.tag(skull, new CosmeticTag(player.getUniqueId(), category));
        props.framesAt(player.getEyeLocation(), 60, FRAME, frame -> {
            if (!skull.isValid()) {
                return;
            }
            if (frame == 60) {
                GadgetProps.pop(skull);
                return;
            }
            GadgetProps.spray(skull.getLocation(), Particle.SMOKE, 4, 0.1d, 0.01d);
            GadgetProps.spray(skull.getLocation(), Particle.SOUL_FIRE_FLAME, 2, 0.06d, 0.01d);
        });
    }

    private static void cannon(Player player) {
        GadgetProps.sound(player, Sound.ENTITY_GENERIC_EXPLODE, 1f, 0.8f);
        GadgetProps.spray(Players.feetOf(player), Particle.EXPLOSION_EMITTER, 1, 0d, 0d);
        GadgetProps.spray(Players.feetOf(player), Particle.SMOKE, 40, 0.5d, 0.1d);
        player.setVelocity(GadgetProps.aim(player).multiply(2.6d));
    }

    private @org.jspecify.annotations.Nullable Mob spawn(
            Player player, Category category, Location where, EntityType type, boolean baby) {
        World world = Objects.requireNonNull(where.getWorld(), "world");
        try {
            Entity made = world.spawnEntity(where, type, CreatureSpawnEvent.SpawnReason.CUSTOM, entity -> {
                CosmeticEntities.tag(entity, new CosmeticTag(player.getUniqueId(), category));
                entity.setPersistent(false);
                entity.setSilent(true);
                entity.setInvulnerable(true);
                if (entity instanceof LivingEntity living) {
                    living.setCollidable(false);
                    living.setRemoveWhenFarAway(false);
                }
                if (baby && entity instanceof Ageable ageable) {
                    ageable.setBaby();
                }
                if (entity instanceof Mob mob) {
                    mob.setAware(false);
                    mob.setDespawnInPeacefulOverride(TriState.FALSE);
                }
            });
            if (!(made instanceof Mob mob) || !mob.isValid()) {
                return null;
            }
            return mob;
        } catch (IllegalArgumentException | IllegalStateException refused) {
            logger.warn("The world refused a gadget mob for {}: {}", player.getUniqueId(), refused.getMessage());
            return null;
        }
    }

    private static <T> T pick(List<T> from) {
        return from.get(ThreadLocalRandom.current().nextInt(from.size()));
    }
}
