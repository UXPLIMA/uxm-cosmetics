package com.uxplima.cosmetics.adapter.outbound.effect;

import java.util.Locale;
import java.util.Objects;

import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@FunctionalInterface
public interface Words {

    Component of(MessageKey key, TagResolver... resolvers);

    static Words of(Messages messages, Player player) {
        Objects.requireNonNull(messages, "messages");
        Objects.requireNonNull(player, "player");
        return (key, resolvers) -> messages.render(player, key, resolvers);
    }

    static Words of(Messages messages, Locale locale, @Nullable String viewerName) {
        Objects.requireNonNull(messages, "messages");
        Objects.requireNonNull(locale, "locale");
        return (key, resolvers) -> messages.render(locale, viewerName, key, resolvers);
    }
}
