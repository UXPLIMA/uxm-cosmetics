package com.uxplima.cosmetics.adapter.outbound.effect;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import com.uxplima.cosmetics.application.message.Keys;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.CosmeticTag;
import com.uxplima.cosmetics.domain.shape.GadgetAction;
import com.uxplima.uxmlib.item.ItemBuilder;
import com.uxplima.uxmlib.item.SkullData;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;

final class GadgetScenes {

    private static final Duration FRAME = Duration.ofMillis(100L);

    private static final Duration SLOW = Duration.ofMillis(200L);

    private static final Duration STANDS = Duration.ofSeconds(10L);

    private static final Duration LITTER = Duration.ofSeconds(4L);

    private static final double DANCE_FLOOR = 25d;

    private static final String GHOST_SKIN =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTA0ODQzNDIxYzIxOGQwNjM0NDU1ZmRiMWE2YzVmN2FlNWI4NTA5OGE1MGIxMmI5ZWQ5ZDkzMTBjODRkYzYxYiJ9fX0=";

    private final GadgetProps props;
    private final Messages messages;

    GadgetScenes(GadgetProps props, Messages messages) {
        this.props = Objects.requireNonNull(props, "props");
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    static boolean owns(GadgetAction action) {
        return !GadgetShots.owns(action);
    }

    void run(Player player, Category category, GadgetAction action) {
        switch (action) {
            case MAGIC_BALL -> magicBall(player, category);
            case FORTUNE_COOKIE -> fortuneCookie(player, category);
            case TETHERBALL -> tetherball(player, category);
            case DIVING_BOARD -> divingBoard(player);
            case TRAMPOLINE -> trampoline(player);
            case FLOWER_GIVER -> flowerGiver(player, category);
            case SAND_CASTLE -> sandCastle(player);
            case BBQ_GRILL -> bbqGrill(player, category);
            case POCKET_BEACH -> pocketBeach(player);
            case LET_IT_SNOW -> letItSnow(player);
            case RADIO -> radio(player, category);
            case DISCO_BALL -> discoBall(player, category);
            case DJ_BOOTH -> djBooth(player);
            case COOKIE_FOUNTAIN ->
                fountain(player, category, new ItemStack(Material.COOKIE), Sound.ENTITY_GENERIC_EAT);
            case GOLD_FOUNTAIN ->
                fountain(player, category, new ItemStack(Material.GOLD_INGOT), Sound.BLOCK_AMETHYST_BLOCK_CHIME);
            case TNT_FOUNTAIN -> tntFountain(player, category);
            case PYROMANIAC -> pyromaniac(player);
            case DIAMOND_SHOWER ->
                rain(player, category, new ItemStack(Material.DIAMOND), Sound.BLOCK_AMETHYST_BLOCK_CHIME);
            case GHOSTS -> ghosts(player, category);
            case PARTY_POPPER -> partyPopper(player);
            case POOP_BOMB -> poopBomb(player);
            case COIN_PARTY_BOMB -> coinPartyBomb(player, category);
            case HOT_TUB -> hotTub(player);
            case MERRY_GO_ROUND -> merryGoRound(player, category);
            case SHOWER -> shower(player);
            case SLIDE -> slide(player);
            default -> throw new IllegalStateException("not a scene: " + action);
        }
    }

    private void magicBall(Player player, Category category) {
        Location above = Players.feetOf(player).add(0d, 2.4d, 0d);
        Entity ball = props.prop(above, new ItemStack(Material.BLACK_CONCRETE), 0.6d, player, category);
        GadgetProps.sound(player, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1f, 0.8f);
        props.frames(player, 20, FRAME, frame -> {
            if (!ball.isValid()) {
                return;
            }
            Location turning = Players.feetOf(player).add(0d, 2.4d + Math.sin(frame * 0.3d) * 0.1d, 0d);
            turning.setYaw(frame * 18f);
            Moves.to(ball, turning);
            GadgetProps.spray(turning, Particle.ENCHANT, 3, 0.3d, 0.2d);
            if (frame == 20) {
                GadgetProps.pop(ball);
                GadgetProps.sound(player, Sound.BLOCK_BEACON_ACTIVATE, 0.8f, 1.6f);
                say(player, pick(Keys.magicBallAnswers()));
            }
        });
    }

    private void fortuneCookie(Player player, Category category) {
        Location front = player.getEyeLocation().add(GadgetProps.aim(player).multiply(0.9d));
        Entity cookie = props.prop(front, new ItemStack(Material.COOKIE), 0.7d, player, category);
        GadgetProps.sound(player, Sound.ENTITY_GENERIC_EAT, 1f, 1.4f);
        props.frames(player, 8, FRAME, frame -> {
            if (frame < 8) {
                GadgetProps.spray(front, new ItemStack(Material.COOKIE), 2, 0.1d, 0.02d);
                return;
            }
            GadgetProps.pop(cookie);
            GadgetProps.spray(front, new ItemStack(Material.PAPER), 15, 0.3d, 0.08d);
            GadgetProps.sound(player, Sound.ITEM_BOOK_PAGE_TURN, 1f, 1.2f);
            say(player, pick(Keys.fortunes()));
        });
    }

    private void tetherball(Player player, Category category) {
        Location top = Players.feetOf(player).add(0d, 2.6d, 0d);
        Entity ball = props.prop(top, new ItemStack(Material.SLIME_BLOCK), 0.5d, player, category);
        GadgetProps.sound(player, Sound.ENTITY_SLIME_SQUISH, 1f, 1f);
        props.frames(player, 60, FRAME, frame -> {
            if (!ball.isValid()) {
                return;
            }
            if (frame == 60) {
                GadgetProps.pop(ball);
                return;
            }
            double angle = Math.toRadians(frame * 12d);
            Location anchor = Players.feetOf(player).add(0d, 2.6d, 0d);
            Location swung = anchor.clone().add(Math.cos(angle) * 1.6d, -1.1d, Math.sin(angle) * 1.6d);
            Moves.to(ball, swung);
            for (double along = 0.1d; along < 1d; along += 0.15d) {
                GadgetProps.spray(GadgetProps.rope(anchor, swung, along), Particle.CRIT, 1, 0d, 0d);
            }
            if (frame % 12 == 0) {
                GadgetProps.sound(swung, Sound.ENTITY_SLIME_SQUISH, 0.6f, 1.4f);
            }
        });
    }

    private void divingBoard(Player player) {
        Location floor = footBlock(player);
        Vector out = GadgetProps.along(player);
        Map<Location, BlockData> plan = GadgetProps.remember();
        BlockData plank = Material.OAK_SLAB.createBlockData();
        for (int step = 1; step <= 5; step++) {
            plan.put(floor.clone().add(out.clone().multiply(step)), plank);
        }
        props.paintAll(plan, Duration.ofSeconds(6L));
        GadgetProps.sound(player, Sound.BLOCK_WOOD_PLACE, 1f, 0.8f);
        props.frames(player, 20, FRAME, frame -> {
            if (frame < 18) {
                return;
            }
            if (frame == 18) {
                GadgetProps.sound(player, Sound.BLOCK_WOODEN_PRESSURE_PLATE_CLICK_ON, 1f, 0.7f);
                player.setVelocity(out.clone().multiply(0.9d).setY(1.1d));
                return;
            }
            GadgetProps.spray(Players.feetOf(player), Particle.SPLASH, 20, 0.4d, 0.1d);
            GadgetProps.sound(player, Sound.ENTITY_PLAYER_SPLASH_HIGH_SPEED, 1f, 1.1f);
        });
    }

    private void trampoline(Player player) {
        if (crowded(player, 1)) {
            return;
        }
        Location floor = footBlock(player).add(0d, -1d, 0d);
        Map<Location, BlockData> plan = GadgetProps.remember();
        BlockData slime = Material.SLIME_BLOCK.createBlockData();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                plan.put(floor.clone().add(x, 0d, z), slime);
            }
        }
        props.paintAll(plan, Duration.ofSeconds(7L));
        props.frames(player, 12, SLOW, frame -> {
            if (!landed(player)) {
                return;
            }
            player.setVelocity(new Vector(0d, 0.85d, 0d));
            GadgetProps.sound(player, Sound.BLOCK_SLIME_BLOCK_PLACE, 1f, 1.2f);
            GadgetProps.spray(Players.feetOf(player), Particle.ITEM_SLIME, 15, 0.4d, 0.05d);
        });
    }

    private void flowerGiver(Player player, Category category) {
        List<Material> flowers =
                List.of(Material.POPPY, Material.DANDELION, Material.CORNFLOWER, Material.ALLIUM, Material.BLUE_ORCHID);
        GadgetProps.sound(player, Sound.BLOCK_GRASS_PLACE, 1f, 1.4f);
        for (int made = 0; made < flowers.size(); made++) {
            double angle = Math.toRadians(made * 72d);
            Location start = Players.feetOf(player).add(0d, 1.2d, 0d);
            Entity flower = props.prop(start, new ItemStack(flowers.get(made)), 0.8d, player, category);
            int index = made;
            props.frames(player, 20, FRAME, frame -> {
                if (!flower.isValid()) {
                    return;
                }
                if (frame == 20) {
                    GadgetProps.pop(flower);
                    return;
                }
                double reach = frame * 0.12d;
                Location out = Players.feetOf(player)
                        .add(
                                Math.cos(angle) * reach,
                                1.2d + Math.sin(frame * 0.3d + index) * 0.2d,
                                Math.sin(angle) * reach);
                Moves.to(flower, out);
                GadgetProps.spray(out, Particle.HAPPY_VILLAGER, 1, 0.1d, 0d);
            });
        }
    }

    private void sandCastle(Player player) {
        if (crowded(player, 2)) {
            return;
        }
        Location floor = footBlock(player);
        Map<Location, BlockData> plan = GadgetProps.remember();
        BlockData sand = Material.SANDSTONE.createBlockData();
        BlockData stair = Material.SANDSTONE_WALL.createBlockData();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (Math.abs(x) != 2 && Math.abs(z) != 2) {
                    continue;
                }
                plan.put(floor.clone().add(x, 0d, z), sand);
                boolean corner = Math.abs(x) == 2 && Math.abs(z) == 2;
                plan.put(floor.clone().add(x, 1d, z), corner ? sand : stair);
                if (corner) {
                    plan.put(floor.clone().add(x, 2d, z), stair);
                }
            }
        }
        props.paintAll(plan, STANDS);
        GadgetProps.sound(player, Sound.BLOCK_SAND_PLACE, 1f, 0.8f);
        GadgetProps.spray(floor.clone().add(0.5d, 1d, 0.5d), Material.SAND.createBlockData(), 40, 1.5d);
    }

    private void bbqGrill(Player player, Category category) {
        if (crowded(player, 1)) {
            return;
        }
        Location floor = footBlock(player).add(GadgetProps.along(player));
        Map<Location, BlockData> plan = GadgetProps.remember();
        plan.put(floor.clone(), Material.CAMPFIRE.createBlockData());
        plan.put(floor.clone().add(0d, -1d, 0d), Material.IRON_BLOCK.createBlockData());
        props.paintAll(plan, STANDS);
        Location over = floor.clone().add(0.5d, 0.9d, 0.5d);
        Entity food = props.prop(over, new ItemStack(Material.COOKED_BEEF), 0.6d, player, category);
        GadgetProps.sound(player, Sound.BLOCK_CAMPFIRE_CRACKLE, 1f, 1f);
        props.framesAt(over, 90, FRAME, frame -> {
            GadgetProps.spray(over, Particle.CAMPFIRE_COSY_SMOKE, 1, 0.2d, 0.01d);
            if (frame % 10 == 0) {
                GadgetProps.sound(over, Sound.BLOCK_CAMPFIRE_CRACKLE, 0.5f, 1.2f);
            }
            if (frame == 90) {
                GadgetProps.pop(food);
            }
        });
    }

    private void pocketBeach(Player player) {
        if (crowded(player, 2)) {
            return;
        }
        Location floor = footBlock(player).add(0d, -1d, 0d);
        Map<Location, BlockData> plan = GadgetProps.remember();
        BlockData sand = Material.SAND.createBlockData();
        BlockData water = Material.WATER.createBlockData();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                plan.put(floor.clone().add(x, 0d, z), x * x + z * z > 4 ? water : sand);
            }
        }

        Vector out = GadgetProps.along(player);
        BlockData seat = Material.OAK_STAIRS.createBlockData();
        ((Directional) seat).setFacing(towards(out));
        plan.put(floor.clone().add(out.clone().multiply(2d)).add(0d, 1d, 0d), seat);

        props.paintAll(plan, STANDS);
        GadgetProps.sound(player, Sound.BLOCK_SAND_PLACE, 1f, 1f);
        GadgetProps.sound(player, Sound.BLOCK_WOOD_PLACE, 0.8f, 1.1f);
    }

    private void letItSnow(Player player) {
        GadgetProps.sound(player, Sound.BLOCK_SNOW_PLACE, 1f, 1.2f);
        props.frames(player, 100, FRAME, frame -> {
            Location over = Players.feetOf(player).add(0d, 3.5d, 0d);
            GadgetProps.spray(over, Particle.SNOWFLAKE, 12, 2.2d, 0.02d);
            if (frame % 20 == 0) {
                GadgetProps.sound(player, Sound.BLOCK_SNOW_STEP, 0.5f, 1.4f);
            }
        });
    }

    private void radio(Player player, Category category) {
        Location front = Players.feetOf(player)
                .add(GadgetProps.along(player).multiply(1.2d))
                .add(0d, 0.5d, 0d);
        Entity box = props.prop(front, new ItemStack(Material.JUKEBOX), 0.8d, player, category);
        props.framesAt(front, 80, FRAME, frame -> {
            GadgetProps.spray(front.clone().add(0d, 0.8d, 0d), Particle.NOTE, 1, 0.4d, 1d);
            if (frame % 4 == 0) {
                GadgetProps.sound(front, Sound.BLOCK_NOTE_BLOCK_HARP, 0.8f, tune(frame));
            }
            if (frame == 80) {
                GadgetProps.pop(box);
            }
        });
    }

    private void discoBall(Player player, Category category) {
        Location high = Players.feetOf(player).add(0d, 3.2d, 0d);
        Entity ball = props.prop(high, new ItemStack(Material.SEA_LANTERN), 0.7d, player, category);
        GadgetProps.sound(player, Sound.BLOCK_BEACON_ACTIVATE, 0.8f, 1.4f);
        props.frames(player, 100, FRAME, frame -> {
            if (!ball.isValid()) {
                return;
            }
            Location middle = Players.feetOf(player).add(0d, 3.2d, 0d);
            middle.setYaw(frame * 12f);
            Moves.to(ball, middle);
            if (frame == 100) {
                GadgetProps.pop(ball);
                return;
            }
            for (int beam = 0; beam < 4; beam++) {
                double angle = Math.toRadians(frame * 12d + beam * 90d);
                for (double reach = 0.4d; reach < 3d; reach += 0.4d) {
                    Location ray = middle.clone().add(Math.cos(angle) * reach, -reach * 0.8d, Math.sin(angle) * reach);
                    dust(ray, colour(frame + beam), 1);
                }
            }
            GadgetProps.spray(middle.clone().add(0d, -0.4d, 0d), Particle.NOTE, 2, 0.6d, 1d);
            if (frame % 8 != 0) {
                return;
            }
            GadgetProps.sound(middle, Sound.BLOCK_NOTE_BLOCK_BELL, 0.7f, tune(frame));
            for (Player dancer : dancers(player)) {
                GadgetProps.spray(Players.feetOf(dancer).add(0d, 1d, 0d), Particle.NOTE, 4, 0.4d, 1d);
                if (dancer.getVelocity().getY() > 0.1d) {
                    continue;
                }
                dancer.setVelocity(dancer.getVelocity().setY(0.52d));
            }
        });
    }

    private static List<Player> dancers(Player player) {
        List<Player> found = new ArrayList<>();
        Location middle = Players.feetOf(player);
        for (Player near : player.getWorld().getPlayers()) {
            if (Players.feetOf(near).distanceSquared(middle) <= DANCE_FLOOR) {
                found.add(near);
            }
        }
        return found;
    }

    private void djBooth(Player player) {
        if (crowded(player, 1)) {
            return;
        }
        Location floor = footBlock(player).add(GadgetProps.along(player));
        Vector side = GadgetProps.beside(player);
        Map<Location, BlockData> plan = GadgetProps.remember();
        BlockData note = Material.NOTE_BLOCK.createBlockData();
        for (int step = -1; step <= 1; step++) {
            plan.put(floor.clone().add(side.clone().multiply(step)), note);
        }
        props.paintAll(plan, STANDS);
        props.framesAt(floor, 80, FRAME, frame -> {
            Location key =
                    floor.clone().add(side.clone().multiply(frame % 3 - 1)).add(0.5d, 1.2d, 0.5d);
            GadgetProps.spray(key, Particle.NOTE, 2, 0.2d, 1d);
            GadgetProps.sound(key, Sound.BLOCK_NOTE_BLOCK_BASS, 0.9f, tune(frame));
        });
    }

    private void fountain(Player player, Category category, ItemStack thrown, Sound sound) {
        GadgetProps.sound(player, sound, 1f, 1.2f);
        props.frames(player, 40, FRAME, frame -> {
            ThreadLocalRandom random = ThreadLocalRandom.current();
            Location spout = Players.feetOf(player).add(0d, 0.6d, 0d);
            props.toss(
                    spout,
                    thrown.clone(),
                    new Vector(
                            random.nextGaussian() * 0.12d,
                            0.55d + random.nextDouble() * 0.2d,
                            random.nextGaussian() * 0.12d),
                    LITTER,
                    player,
                    category);
            if (frame % 8 == 0) {
                GadgetProps.sound(player, sound, 0.6f, 1f + frame * 0.01f);
            }
        });
    }

    private void rain(Player player, Category category, ItemStack falling, Sound sound) {
        GadgetProps.sound(player, sound, 1f, 1.6f);
        props.frames(player, 40, FRAME, frame -> {
            ThreadLocalRandom random = ThreadLocalRandom.current();
            Location over = Players.feetOf(player).add(random.nextDouble(-2d, 2d), 5d, random.nextDouble(-2d, 2d));
            props.toss(over, falling.clone(), new Vector(0d, -0.1d, 0d), LITTER, player, category);
            if (frame % 10 == 0) {
                GadgetProps.sound(player, sound, 0.6f, 1.8f);
            }
        });
    }

    private void tntFountain(Player player, Category category) {
        GadgetProps.sound(player, Sound.ENTITY_TNT_PRIMED, 1f, 1f);
        World world = Players.feetOf(player).getWorld();
        if (world == null) {
            return;
        }
        CosmeticTag tag = new CosmeticTag(player.getUniqueId(), category);
        props.frames(player, 24, FRAME, frame -> {
            if (frame % 4 != 1) {
                return;
            }
            ThreadLocalRandom random = ThreadLocalRandom.current();
            Location start = Players.feetOf(player).add(0d, 0.6d, 0d);
            TNTPrimed stick = world.spawn(start, TNTPrimed.class, made -> {
                made.setFuseTicks(22);
                made.setPersistent(false);
                made.setInvulnerable(true);
                made.setYield(0f);
                made.setIsIncendiary(false);
                CosmeticEntities.tag(made, tag);
            });
            stick.setVelocity(new Vector(random.nextGaussian() * 0.14d, 0.7d, random.nextGaussian() * 0.14d));
        });
    }

    private void pyromaniac(Player player) {
        GadgetProps.sound(player, Sound.ITEM_FLINTANDSTEEL_USE, 1f, 1f);
        props.frames(player, 40, FRAME, frame -> {
            double height = frame * 0.06d;
            for (double turn = 0d; turn < Math.PI * 2d; turn += Math.PI / 8d) {
                Location ring = Players.feetOf(player).add(Math.cos(turn) * 1.1d, height, Math.sin(turn) * 1.1d);
                GadgetProps.spray(ring, Particle.FLAME, 2, 0.05d, 0.01d);
                GadgetProps.spray(ring, Particle.SMOKE, 1, 0.05d, 0.01d);
            }
            if (frame % 8 == 0) {
                GadgetProps.sound(player, Sound.BLOCK_FIRE_AMBIENT, 0.6f, 1.2f);
            }
        });
    }

    private void ghosts(Player player, Category category) {
        GadgetProps.sound(player, Sound.AMBIENT_CAVE, 1f, 0.6f);
        for (int made = 0; made < 3; made++) {
            double offset = Math.toRadians(made * 120d);
            Location start = Players.feetOf(player).add(0d, 1.5d, 0d);
            Entity ghost = props.prop(start, ghostHead(), 0.9d, player, category);
            props.frames(player, 80, FRAME, frame -> {
                if (!ghost.isValid()) {
                    return;
                }
                if (frame == 80) {
                    GadgetProps.pop(ghost);
                    return;
                }
                double angle = offset + frame * 0.12d;
                Location drifting = Players.feetOf(player)
                        .add(Math.cos(angle) * 1.8d, 1.5d + Math.sin(frame * 0.15d) * 0.4d, Math.sin(angle) * 1.8d);
                Moves.to(ghost, drifting);
                GadgetProps.spray(drifting, Particle.SOUL, 1, 0.15d, 0.01d);
            });
        }
    }

    private static ItemStack ghostHead() {
        return ItemBuilder.of(Material.PLAYER_HEAD)
                .skull(SkullData.ofTexture(GHOST_SKIN))
                .vanillaTooltip(false)
                .build();
    }

    private void partyPopper(Player player) {
        Location front = player.getEyeLocation().add(GadgetProps.aim(player).multiply(0.8d));
        GadgetProps.sound(player, Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1f, 1.6f);
        GadgetProps.spray(front, Particle.FIREWORK, 60, 0.3d, 0.4d);
        List<Material> paper =
                List.of(Material.RED_CARPET, Material.YELLOW_CARPET, Material.LIME_CARPET, Material.LIGHT_BLUE_CARPET);
        for (Material colour : paper) {
            GadgetProps.spray(front, new ItemStack(colour), 25, 0.25d, 0.5d);
        }
        props.frames(player, 20, FRAME, frame -> {
            Material colour = paper.get((int) Math.floorMod(frame, (long) paper.size()));
            GadgetProps.drift(front.clone().add(0d, -frame * 0.1d, 0d), colour.createBlockData(), 3, 0.6d);
        });
    }

    private void poopBomb(Player player) {
        Location under = Players.feetOf(player).add(0d, 0.3d, 0d);
        GadgetProps.sound(player, Sound.ENTITY_SLIME_SQUISH, 1f, 0.6f);
        GadgetProps.spray(under, Material.BROWN_CONCRETE.createBlockData(), 40, 0.5d);
        props.frames(player, 40, FRAME, frame -> {
            GadgetProps.spray(under, Particle.COMPOSTER, 4, 0.6d, 0.02d);
            GadgetProps.spray(under, Particle.SMOKE, 2, 0.5d, 0.01d);
            if (frame % 10 == 0) {
                GadgetProps.sound(player, Sound.ENTITY_PLAYER_BURP, 0.7f, 0.8f);
            }
        });
    }

    private void coinPartyBomb(Player player, Category category) {
        GadgetProps.sound(player, Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 1.6f);
        props.frames(player, 30, FRAME, frame -> {
            ThreadLocalRandom random = ThreadLocalRandom.current();
            Location middle = Players.feetOf(player).add(0d, 1.2d, 0d);
            for (int made = 0; made < 3; made++) {
                props.toss(
                        middle,
                        new ItemStack(random.nextBoolean() ? Material.GOLD_NUGGET : Material.GOLD_INGOT),
                        new Vector(
                                random.nextGaussian() * 0.35d,
                                0.5d + random.nextDouble() * 0.35d,
                                random.nextGaussian() * 0.35d),
                        LITTER,
                        player,
                        category);
            }
            if (frame % 5 == 0) {
                GadgetProps.sound(player, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.8f, 1.4f + frame * 0.01f);
            }
        });
    }

    private void hotTub(Player player) {
        if (crowded(player, 1)) {
            return;
        }
        Location floor = footBlock(player);
        Map<Location, BlockData> plan = GadgetProps.remember();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                boolean edge = x != 0 || z != 0;
                plan.put(
                        floor.clone().add(x, 0d, z),
                        (edge ? Material.POLISHED_ANDESITE : Material.WATER).createBlockData());
            }
        }
        props.paintAll(plan, STANDS);
        GadgetProps.sound(player, Sound.ITEM_BUCKET_EMPTY, 1f, 1f);
        props.frames(player, 100, FRAME, frame -> {
            Location water = Players.feetOf(player).add(0d, 0.2d, 0d);
            GadgetProps.spray(water, Particle.BUBBLE_POP, 6, 0.4d, 0.05d);
            GadgetProps.spray(water.clone().add(0d, 0.6d, 0d), Particle.WHITE_SMOKE, 3, 0.4d, 0.02d);
            if (frame % 15 == 0) {
                GadgetProps.sound(player, Sound.BLOCK_WATER_AMBIENT, 0.5f, 1.2f);
            }
        });
    }

    private void merryGoRound(Player player, Category category) {
        Location middle = Players.feetOf(player);
        GadgetProps.sound(player, Sound.BLOCK_NOTE_BLOCK_CHIME, 1f, 1.2f);
        List<Entity> horses = new ArrayList<>(4);
        for (int made = 0; made < 4; made++) {
            horses.add(props.prop(middle, new ItemStack(Material.HAY_BLOCK), 0.7d, player, category));
        }
        props.framesAt(middle, 100, FRAME, frame -> {
            for (int seat = 0; seat < horses.size(); seat++) {
                Entity horse = horses.get(seat);
                if (!horse.isValid()) {
                    continue;
                }
                if (frame == 100) {
                    GadgetProps.pop(horse);
                    continue;
                }
                double angle = Math.toRadians(frame * 6d + seat * 90d);
                Moves.to(
                        horse,
                        middle.clone()
                                .add(
                                        Math.cos(angle) * 2.2d,
                                        0.6d + Math.sin(frame * 0.3d + seat) * 0.3d,
                                        Math.sin(angle) * 2.2d));
            }
            player.setRotation(frame * 6f, player.getEyeLocation().getPitch());
            if (frame % 20 == 0) {
                GadgetProps.sound(middle, Sound.BLOCK_NOTE_BLOCK_CHIME, 0.7f, tune(frame));
            }
        });
    }

    private void shower(Player player) {
        GadgetProps.sound(player, Sound.ITEM_BUCKET_EMPTY, 1f, 1.4f);
        props.frames(player, 80, FRAME, frame -> {
            Location above = Players.feetOf(player).add(0d, 2.4d, 0d);
            GadgetProps.spray(above, Particle.FALLING_WATER, 8, 0.4d, 0d);
            GadgetProps.spray(above.clone().add(0d, 0.3d, 0d), Particle.DRIPPING_WATER, 3, 0.35d, 0d);
            GadgetProps.spray(Players.feetOf(player), Particle.SPLASH, 4, 0.4d, 0.05d);
            if (frame % 20 == 0) {
                GadgetProps.sound(player, Sound.BLOCK_WATER_AMBIENT, 0.6f, 1.4f);
            }
        });
    }

    private void slide(Player player) {
        Location floor = footBlock(player).add(0d, -1d, 0d);
        Vector out = GadgetProps.along(player);
        Map<Location, BlockData> plan = GadgetProps.remember();
        BlockData ice = Material.BLUE_ICE.createBlockData();
        for (int step = 0; step < 10; step++) {
            plan.put(floor.clone().add(out.clone().multiply(step)), ice);
        }
        props.paintAll(plan, Duration.ofSeconds(8L));
        GadgetProps.sound(player, Sound.BLOCK_GLASS_PLACE, 1f, 1.4f);
        props.frames(player, 25, FRAME, frame -> {
            player.setVelocity(
                    out.clone().multiply(0.5d).setY(player.getVelocity().getY()));
            GadgetProps.spray(Players.feetOf(player), Particle.SNOWFLAKE, 3, 0.2d, 0.02d);
            if (frame % 8 == 0) {
                GadgetProps.sound(player, Sound.BLOCK_SNOW_STEP, 0.6f, 1.6f);
            }
        });
    }

    private void say(Player player, MessageKey line) {
        messages.send(player, Keys.GADGET_SAYS, Text.component("line", messages.render(player, line)));
    }

    private boolean crowded(Player player, int reach) {
        if (GadgetProps.roomAt(Players.feetOf(player), reach)) {
            return false;
        }
        messages.send(player, Keys.GADGET_NO_ROOM);
        return true;
    }

    private static BlockFace towards(Vector flat) {
        if (Math.abs(flat.getX()) > Math.abs(flat.getZ())) {
            return flat.getX() > 0d ? BlockFace.EAST : BlockFace.WEST;
        }
        return flat.getZ() > 0d ? BlockFace.SOUTH : BlockFace.NORTH;
    }

    private static Location footBlock(Player player) {
        return Players.feetOf(player).getBlock().getLocation();
    }

    private static boolean landed(Player player) {
        return Players.feetOf(player).add(0d, -0.15d, 0d).getBlock().getType().isSolid();
    }

    private static void dust(Location where, Color colour, int count) {
        if (where.getWorld() == null) {
            return;
        }
        where.getWorld()
                .spawnParticle(
                        Particle.DUST, where, count, 0.05d, 0.05d, 0.05d, 0d, new Particle.DustOptions(colour, 1f));
    }

    private static Color colour(int frame) {
        return switch (Math.floorMod(frame, 6)) {
            case 0 -> Color.RED;
            case 1 -> Color.ORANGE;
            case 2 -> Color.YELLOW;
            case 3 -> Color.LIME;
            case 4 -> Color.AQUA;
            default -> Color.FUCHSIA;
        };
    }

    private static float tune(int frame) {
        float[] scale = {0.7f, 0.8f, 0.9f, 1.05f, 1.2f, 1.35f, 1.5f};
        return scale[Math.floorMod(frame / 4, scale.length)];
    }

    private static <T> T pick(List<T> from) {
        return from.get(ThreadLocalRandom.current().nextInt(from.size()));
    }
}
