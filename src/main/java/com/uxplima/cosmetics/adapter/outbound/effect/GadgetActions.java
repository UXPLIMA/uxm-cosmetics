package com.uxplima.cosmetics.adapter.outbound.effect;

import java.util.Objects;

import org.bukkit.entity.Player;

import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.shape.GadgetAction;
import com.uxplima.uxmlib.text.message.Messages;
import org.slf4j.Logger;

public final class GadgetActions {

    private final GadgetShots shots;
    private final GadgetScenes scenes;

    public GadgetActions(GadgetProps props, Messages messages, Logger logger) {
        Objects.requireNonNull(props, "props");
        this.shots = new GadgetShots(props, logger);
        this.scenes = new GadgetScenes(props, messages);
    }

    public void run(Player player, Category category, GadgetAction action) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(action, "action");
        if (GadgetShots.owns(action)) {
            shots.run(player, category, action);
            return;
        }
        scenes.run(player, category, action);
    }
}
