package com.uxplima.cosmetics.adapter.inbound;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import com.uxplima.cosmetics.adapter.outbound.PluginSettings;
import com.uxplima.cosmetics.application.BuyCosmetic;
import com.uxplima.cosmetics.application.EquipCosmetic;
import com.uxplima.cosmetics.application.GrantCosmetic;
import com.uxplima.cosmetics.application.OpenMysteryBox;
import com.uxplima.cosmetics.application.RevokeCosmetic;
import com.uxplima.cosmetics.application.TriggerBurst;
import com.uxplima.cosmetics.application.UnequipCosmetic;
import com.uxplima.cosmetics.application.message.CosmeticText;
import com.uxplima.cosmetics.application.message.Keys;
import com.uxplima.cosmetics.application.port.Economy;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import org.slf4j.Logger;

public final class Replies {

    private final Messages messages;
    private final Economy economy;
    private final Supplier<PluginSettings.Effects> effects;
    private final Moments moments;
    private final Logger logger;

    public Replies(
            Messages messages,
            Economy economy,
            Supplier<PluginSettings.Effects> effects,
            Moments moments,
            Logger logger) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.economy = Objects.requireNonNull(economy, "economy");
        this.effects = Objects.requireNonNull(effects, "effects");
        this.moments = Objects.requireNonNull(moments, "moments");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    public void guarded(Audience viewer, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException failure) {
            logger.error("A cosmetics action failed to store its result", failure);
            messages.send(viewer, Keys.BUSY);
        }
    }

    public void report(Audience viewer, EquipCosmetic.Outcome outcome) {
        switch (outcome) {
            case EquipCosmetic.Outcome.Equipped equipped ->
                fire(viewer, effects.get().equipped(), name(equipped.cosmetic(), viewer));
            case EquipCosmetic.Outcome.Unknown unknown ->
                messages.send(
                        viewer,
                        Keys.UNKNOWN_COSMETIC,
                        Text.placeholder("id", unknown.id().value()));
            case EquipCosmetic.Outcome.NotOwned notOwned ->
                messages.send(viewer, Keys.EQUIP_NOT_OWNED, name(notOwned.cosmetic(), viewer));
            case EquipCosmetic.Outcome.AlreadyEquipped already ->
                messages.send(viewer, Keys.EQUIP_ALREADY, name(already.cosmetic(), viewer));
        }
    }

    public void report(Audience viewer, UnequipCosmetic.Outcome outcome) {
        switch (outcome) {
            case UnequipCosmetic.Outcome.Unequipped unequipped -> {
                Cosmetic cosmetic = unequipped.cosmetic();
                if (cosmetic == null) {
                    fire(
                            viewer,
                            effects.get().unequipped(),
                            Text.placeholder(
                                    "name", unequipped.fact().cosmetic().value()));
                } else {
                    fire(viewer, effects.get().unequipped(), name(cosmetic, viewer));
                }
            }
            case UnequipCosmetic.Outcome.NothingEquipped nothing ->
                messages.send(
                        viewer,
                        Keys.UNEQUIP_NOTHING,
                        Text.component("category", messages.render(viewer, CosmeticText.of(nothing.category()))));
        }
    }

    public void report(Audience viewer, BuyCosmetic.Outcome outcome) {
        switch (outcome) {
            case BuyCosmetic.Outcome.Bought bought ->
                fire(
                        viewer,
                        effects.get().bought(),
                        name(bought.cosmetic(), viewer),
                        Text.placeholder(
                                "price", economy.format(bought.cosmetic().price())));
            case BuyCosmetic.Outcome.Unknown unknown ->
                messages.send(
                        viewer,
                        Keys.UNKNOWN_COSMETIC,
                        Text.placeholder("id", unknown.id().value()));
            case BuyCosmetic.Outcome.AlreadyOwned already ->
                messages.send(viewer, Keys.BUY_ALREADY_OWNED, name(already.cosmetic(), viewer));
            case BuyCosmetic.Outcome.NotForSale notForSale ->
                messages.send(viewer, Keys.BUY_NOT_FOR_SALE, name(notForSale.cosmetic(), viewer));
            case BuyCosmetic.Outcome.PurchaseDisabled _ -> messages.send(viewer, Keys.BUY_DISABLED);
            case BuyCosmetic.Outcome.EconomyUnavailable _ -> messages.send(viewer, Keys.BUY_NO_ECONOMY);
            case BuyCosmetic.Outcome.NotEnoughMoney poor ->
                messages.send(
                        viewer,
                        Keys.BUY_NOT_ENOUGH,
                        name(poor.cosmetic(), viewer),
                        Text.placeholder("price", economy.format(poor.price())),
                        Text.placeholder("balance", economy.format(poor.balance())));
        }
    }

    public void report(Audience viewer, OpenMysteryBox.Outcome outcome) {
        switch (outcome) {
            case OpenMysteryBox.Outcome.Won won -> fire(viewer, effects.get().boxWon(), name(won.cosmetic(), viewer));
            case OpenMysteryBox.Outcome.Refunded refunded ->
                messages.send(
                        viewer,
                        Keys.BOX_DUPLICATE,
                        name(refunded.cosmetic(), viewer),
                        Text.placeholder("coins", economy.format(refunded.coins())));
            case OpenMysteryBox.Outcome.NotPermitted notPermitted ->
                messages.send(
                        viewer,
                        Keys.BOX_NOT_PERMITTED,
                        Text.component("name", messages.render(viewer, CosmeticText.of(notPermitted.box()))));
            case OpenMysteryBox.Outcome.EconomyUnavailable _ -> messages.send(viewer, Keys.BOX_NO_ECONOMY);
            case OpenMysteryBox.Outcome.NotEnoughMoney poor ->
                messages.send(
                        viewer,
                        Keys.BOX_NOT_ENOUGH,
                        Text.component("name", messages.render(viewer, CosmeticText.of(poor.box()))),
                        Text.placeholder("price", economy.format(poor.price())),
                        Text.placeholder("balance", economy.format(poor.balance())));
            case OpenMysteryBox.Outcome.BrokenReward _ -> messages.send(viewer, Keys.BOX_BROKEN);
        }
    }

    public void report(Audience viewer, TriggerBurst.Outcome outcome) {
        switch (outcome) {
            case TriggerBurst.Outcome.Fired _ -> {}
            case TriggerBurst.Outcome.NothingEquipped nothing ->
                messages.send(
                        viewer,
                        Keys.BURST_NOTHING,
                        Text.component("category", messages.render(viewer, CosmeticText.of(nothing.category()))));
            case TriggerBurst.Outcome.OnCooldown cooldown ->
                messages.send(
                        viewer,
                        Keys.BURST_COOLDOWN,
                        Text.placeholder("seconds", String.valueOf(seconds(cooldown.remaining()))));
            case TriggerBurst.Outcome.NotAllowed notAllowed ->
                messages.send(viewer, Keys.BURST_NOT_ALLOWED, name(notAllowed.cosmetic(), viewer));
        }
    }

    public void reportGrant(Audience viewer, String target, GrantCosmetic.Outcome outcome) {
        switch (outcome) {
            case GrantCosmetic.Outcome.Granted granted ->
                messages.send(
                        viewer, Keys.GRANTED, name(granted.cosmetic(), viewer), Text.placeholder("player", target));
            case GrantCosmetic.Outcome.AlreadyOwned already ->
                messages.send(
                        viewer,
                        Keys.GRANT_ALREADY,
                        name(already.cosmetic(), viewer),
                        Text.placeholder("player", target));
            case GrantCosmetic.Outcome.Unknown unknown ->
                messages.send(
                        viewer,
                        Keys.UNKNOWN_COSMETIC,
                        Text.placeholder("id", unknown.id().value()));
        }
    }

    public void reportRevoke(Audience viewer, String target, RevokeCosmetic.Outcome outcome) {
        switch (outcome) {
            case RevokeCosmetic.Outcome.Revoked revoked ->
                messages.send(
                        viewer, Keys.REVOKED, name(revoked.cosmetic(), viewer), Text.placeholder("player", target));
            case RevokeCosmetic.Outcome.NotOwned notOwned ->
                messages.send(
                        viewer,
                        Keys.REVOKE_NOT_OWNED,
                        name(notOwned.cosmetic(), viewer),
                        Text.placeholder("player", target));
            case RevokeCosmetic.Outcome.Unknown unknown ->
                messages.send(
                        viewer,
                        Keys.UNKNOWN_COSMETIC,
                        Text.placeholder("id", unknown.id().value()));
        }
    }

    private TagResolver name(Cosmetic cosmetic, Audience viewer) {
        return Text.component("name", messages.render(viewer, CosmeticText.of(cosmetic)));
    }

    private static long seconds(Duration remaining) {
        return Math.max(1L, (remaining.toMillis() + 999L) / 1000L);
    }

    public void reportUnequipAll(Audience viewer, int cleared) {
        TagResolver count = Text.placeholder("count", String.valueOf(cleared));
        if (cleared == 0) {
            messages.send(viewer, Keys.UNEQUIP_ALL_NOTHING, count);
            return;
        }
        fire(viewer, effects.get().unequippedAll(), count);
    }

    private void fire(Audience viewer, List<String> lines, TagResolver... values) {
        moments.fire(viewer, lines, values);
    }
}
