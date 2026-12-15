package com.uxplima.cosmetics.application;

import java.util.Objects;

import com.uxplima.cosmetics.domain.Catalogue;
import com.uxplima.cosmetics.domain.box.BoxCatalogue;

public final class Catalogues {

    private volatile Catalogue cosmetics;
    private volatile BoxCatalogue boxes;

    public Catalogues(Catalogue cosmetics, BoxCatalogue boxes) {
        this.cosmetics = Objects.requireNonNull(cosmetics, "cosmetics");
        this.boxes = Objects.requireNonNull(boxes, "boxes");
    }

    public Catalogue cosmetics() {
        return cosmetics;
    }

    public BoxCatalogue boxes() {
        return boxes;
    }

    public void replace(Catalogue cosmetics, BoxCatalogue boxes) {
        Objects.requireNonNull(cosmetics, "cosmetics");
        Objects.requireNonNull(boxes, "boxes");
        this.cosmetics = cosmetics;
        this.boxes = boxes;
    }
}
