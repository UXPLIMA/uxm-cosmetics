package com.uxplima.cosmetics.domain.shape;

public final class Rainbow {

    private static final double SATURATION = 0.85d;

    private Rainbow() {}

    public static int rgbAt(double turns) {
        double hue = turns - Math.floor(turns);
        double sector = hue * 6d;
        int face = (int) Math.floor(sector) % 6;
        double along = sector - Math.floor(sector);

        double high = 1d;
        double low = 1d - SATURATION;
        double rising = low + (high - low) * along;
        double falling = high - (high - low) * along;

        return switch (face) {
            case 0 -> pack(high, rising, low);
            case 1 -> pack(falling, high, low);
            case 2 -> pack(low, high, rising);
            case 3 -> pack(low, falling, high);
            case 4 -> pack(rising, low, high);
            default -> pack(high, low, falling);
        };
    }

    private static int pack(double red, double green, double blue) {
        return (byteOf(red) << 16) | (byteOf(green) << 8) | byteOf(blue);
    }

    private static int byteOf(double channel) {
        return (int) Math.round(Math.max(0d, Math.min(1d, channel)) * 255d);
    }
}
