package com.uxplima.cosmetics.domain.shape;

import java.util.ArrayList;
import java.util.List;

public final class Geometry {

    private static final double TWO_PI = Math.PI * 2d;

    private static final int CLOAK_COLUMNS = 3;

    private static final int WING_FEATHERS = 2;

    private static final double FLAP_SWEEP = 0.22d;

    private static final double SWING_WIDTH = 0.14d;

    private Geometry() {}

    public static List<Offset> pattern(
            ParticlePattern pattern, double radius, int points, double height, double phase, double yaw) {
        return switch (pattern) {
            case TRAIL -> List.of(new Offset(0d, height, 0d));
            case HALO -> ring(radius, points, height, phase);
            case CLOAK -> cloak(radius, points, height, phase, yaw);
            case WINGS -> wings(radius, points, height, phase, yaw);
            case ORBIT -> List.of(pointOnRing(radius, height, phase * TWO_PI));
            case HELIX -> helix(radius, points, height, phase);
        };
    }

    public static List<Offset> figure(BurstFigure shape, double radius, double height, int points) {
        int count = Math.max(1, points);
        return switch (shape) {
            case POINT -> List.of(new Offset(0d, height, 0d));
            case RING -> ring(radius, count, height, 0d);
            case SPHERE -> sphere(radius, count, height);
            case CONE -> cone(radius, count, height);
        };
    }

    private static List<Offset> ring(double radius, int points, double height, double phase) {
        List<Offset> offsets = new ArrayList<>(points);
        double step = TWO_PI / points;
        double start = phase * TWO_PI;
        for (int index = 0; index < points; index++) {
            offsets.add(pointOnRing(radius, height, start + index * step));
        }
        return List.copyOf(offsets);
    }

    private static List<Offset> cloak(double radius, int points, double height, double phase, double yaw) {
        int rows = Math.max(1, points);
        List<Offset> offsets = new ArrayList<>(rows * CLOAK_COLUMNS);
        double sin = Math.sin(yaw);
        double cos = Math.cos(yaw);
        double swing = Math.sin(phase * TWO_PI);
        for (int row = 0; row < rows; row++) {
            double down = rows == 1 ? 0d : (double) row / (rows - 1);
            double up = height * (1d - down);
            double half = radius * (0.6d + 0.4d * down);
            double localZ = -radius * (0.5d + 0.5d * down);
            for (int column = 0; column < CLOAK_COLUMNS; column++) {
                double across = ((double) column / (CLOAK_COLUMNS - 1)) * 2d - 1d;
                double localX = across * half + swing * SWING_WIDTH * down;
                offsets.add(new Offset(localX * cos - localZ * sin, up, localX * sin + localZ * cos));
            }
        }
        return List.copyOf(offsets);
    }

    private static List<Offset> wings(double radius, double points, double height, double phase, double yaw) {
        int segments = Math.max(2, (int) points);
        List<Offset> offsets = new ArrayList<>(segments * 4);
        double sin = Math.sin(yaw);
        double cos = Math.cos(yaw);
        double flap = Math.sin(phase * TWO_PI);
        for (int segment = 0; segment < segments; segment++) {
            double along = (double) segment / (segments - 1);
            double out = radius * (0.25d + 1.75d * along);
            double back = -0.2d - 0.35d * along;
            for (int feather = 0; feather < WING_FEATHERS; feather++) {
                double drop = feather * (0.3d + 0.35d * along);
                double up = height + Math.sin(along * Math.PI * 0.85d) * 0.7d - drop + flap * FLAP_SWEEP * along;
                for (int side = -1; side <= 1; side += 2) {
                    double localX = side * out;
                    offsets.add(new Offset(localX * cos - back * sin, up, localX * sin + back * cos));
                }
            }
        }
        return List.copyOf(offsets);
    }

    private static List<Offset> helix(double radius, int points, double height, double phase) {
        double climb = (phase - Math.floor(phase));
        double angle = phase * TWO_PI * 2d;
        double up = height + climb * Math.max(0.1d, points * 0.12d);
        return List.of(pointOnRing(radius, up, angle), pointOnRing(radius, up, angle + Math.PI));
    }

    private static List<Offset> sphere(double radius, int points, double height) {
        List<Offset> offsets = new ArrayList<>(points);
        double golden = Math.PI * (3d - Math.sqrt(5d));
        for (int index = 0; index < points; index++) {
            double y = 1d - (index / (double) Math.max(1, points - 1)) * 2d;
            double ring = Math.sqrt(Math.max(0d, 1d - y * y));
            double angle = golden * index;
            offsets.add(
                    new Offset(Math.cos(angle) * ring * radius, height + y * radius, Math.sin(angle) * ring * radius));
        }
        return List.copyOf(offsets);
    }

    private static List<Offset> cone(double radius, int points, double height) {
        List<Offset> offsets = new ArrayList<>(points);
        for (int index = 0; index < points; index++) {
            double progress = (double) index / points;
            double angle = progress * TWO_PI * 3d;
            offsets.add(pointOnRing(radius * progress, height * progress, angle));
        }
        return List.copyOf(offsets);
    }

    private static Offset pointOnRing(double radius, double height, double angle) {
        return new Offset(Math.cos(angle) * radius, height, Math.sin(angle) * radius);
    }
}
