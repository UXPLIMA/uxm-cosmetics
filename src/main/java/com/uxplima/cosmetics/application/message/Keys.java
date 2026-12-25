package com.uxplima.cosmetics.application.message;

import java.util.List;

import com.uxplima.uxmlib.text.message.MessageKey;

public enum Keys implements MessageKey {
    LANGUAGE_CURRENT("language.current", "<tag:'COSMETICS'> <body>You read this in <value><language><body>."),
    LANGUAGE_CHOICES("language.choices", "<tag:'COSMETICS'> <body>You may read it in <value><languages><body>."),
    LANGUAGE_CHANGED("language.changed", "<tag:'COSMETICS'> <body>You now read this in <value><language><body>."),
    LANGUAGE_ALREADY("language.already", "<tag:'COSMETICS'> <body>You already read this in <value><language><body>."),
    LANGUAGE_RESET("language.reset", "<tag:'COSMETICS'> <body>You no longer have a language of your own."),
    LANGUAGE_SEPARATOR("language.separator", "<dim>, "),
    LANGUAGE_UNKNOWN(
            "language.unknown",
            "<etag:'ERROR'> <body>This server has no <value><input><body>. It has <value><languages><body>."),
    LANGUAGE_FORCED(
            "language.forced",
            "<etag:'ERROR'> <body>This server reads one language, and it is <value><language><body>."),
    LANGUAGE_SET_PLAYER(
            "language.set-player", "<tag:'COSMETICS'> <value><player><body> now reads <value><language><body>."),
    LANGUAGE_SET_PLAYER_AWAY(
            "language.set-player-away",
            "<tag:'COSMETICS'> <value><player><body> is away and reads <value><language><body> from their next join."),
    LANGUAGE_RESET_PLAYER(
            "language.reset-player", "<tag:'COSMETICS'> <value><player><body> no longer has a language of their own."),
    LANGUAGE_RESET_PLAYER_AWAY(
            "language.reset-player-away",
            "<tag:'COSMETICS'> <value><player><body> is away, and their language is cleared at their next join."),
    LANGUAGE_FORCED_ANYWAY(
            "language.forced-anyway",
            "<tag:'COSMETICS'> <body>It is kept, and everyone reads <value><language><body> while that is forced."),
    LANGUAGE_UNKNOWN_PLAYER(
            "language.unknown-player", "<etag:'ERROR'> <body>Nobody called <value><input><body> has played here."),

    USAGE("admin.usage", "<tag:'COSMETICS'> <body>Add <value>help<body> after this command to see everything it does."),
    VERSION(
            "admin.version",
            "<tag:'COSMETICS'> <body>uxmCosmetics <value><version><body>, with <value><count><body> cosmetics"),
    RELOADED("admin.reloaded", "<tag:'COSMETICS'> <body>The configuration is loaded again, in <value><ms><body> ms."),
    RELOAD_FAILED("admin.reload-failed", "<etag:'ERROR'> <body>The reload failed. The console holds the reason."),
    GRANTED("admin.granted", "<tag:'COSMETICS'> <body><value><name><body> is now with <value><player><body>."),
    GRANT_ALREADY(
            "admin.grant-already", "<tag:'COSMETICS'> <body><value><player><body> already owns <value><name><body>."),
    REVOKED("admin.revoked", "<tag:'COSMETICS'> <body><value><name><body> is taken from <value><player><body>."),
    REVOKE_NOT_OWNED(
            "admin.revoke-not-owned",
            "<tag:'COSMETICS'> <body><value><player><body> does not own <value><name><body>."),
    ADMIN_CLEANED("admin.cleaned", "<tag:'COSMETICS'> <body><value><count><body> leftover entities are removed."),
    STATION_ADDED(
            "admin.station.added",
            "<tag:'COSMETICS'> <body>The station <value><id><body> opens <value><box><body> at <value><x> <y> <z><body>."),
    STATION_REMOVED("admin.station.removed", "<tag:'COSMETICS'> <body>The station <value><id><body> is gone."),
    STATION_UNKNOWN("admin.station.unknown", "<etag:'ERROR'> <body>There is no station called <value><id><body>."),
    STATION_NO_BLOCK(
            "admin.station.no-block",
            "<etag:'ERROR'> <body>Look at the block you want the station on, then run the command again."),
    STATION_UPDATED("admin.station.updated", "<tag:'COSMETICS'> <body>The station <value><id><body> is saved."),
    STATION_SHOW_HEADER("admin.station.show.header", "<tag:'COSMETICS'> <body><value><id>"),
    STATION_SHOW_LINE("admin.station.show.line", "<subtext>  <piece> <body><value><setting>"),
    STATION_NO_SUCH_PIECE(
            "admin.station.no-such-piece",
            "<etag:'ERROR'> <body>A station has no piece called <value><piece><body>. The pieces are:"
                    + " <value>box, position, radius, period, particle, hologram, hologram-height<body>."),
    STATION_BLOCK_NEEDED(
            "admin.station.block-needed",
            "<etag:'ERROR'> <body>The console looks at nothing. Give the block: <value><x> <y> <z> <world>"),
    STATION_WORLD_NEEDED(
            "admin.station.world-needed",
            "<etag:'ERROR'> <body>The console stands nowhere. Name the world after the block."),
    STATION_INVALID_BLOCK(
            "admin.station.invalid-block",
            "<etag:'ERROR'> <body><value><written><body> is not three whole numbers, and it is not"
                    + " <value>here<body>."),
    STATION_NOT_A_NUMBER(
            "admin.station.not-a-number", "<etag:'ERROR'> <body><value><written><body> is not a number above zero."),
    STATION_LIST_EMPTY("admin.station.list-empty", "<tag:'COSMETICS'> <body>This server has no box station yet."),
    STATION_LIST_HEADER("admin.station.list-header", "<tag:'COSMETICS'> <body>Box stations:"),
    STATION_LIST_LINE(
            "admin.station.list-line",
            "<muted>•</muted> <value><id><body> opens <value><box><body> in <value><world><body> at <value><x> <y> <z>"),

    UNKNOWN_COSMETIC("error.unknown-cosmetic", "<etag:'ERROR'> <body>There is no cosmetic called <value><id><body>."),
    UNKNOWN_BOX("error.unknown-box", "<etag:'ERROR'> <body>There is no box called <value><id><body>."),
    UNKNOWN_PLAYER("error.unknown-player", "<etag:'ERROR'> <body>That player has never joined this server."),
    BUSY("error.busy", "<etag:'ERROR'> <body>The server could not store that. Try again in a moment."),

    EQUIPPED("equip.done", "<tag:'COSMETICS'> <body>You are now wearing <value><name><body>."),
    EQUIP_NOT_OWNED("equip.not-owned", "<etag:'ERROR'> <body>You do not have <value><name><body> yet."),
    EQUIP_ALREADY("equip.already", "<tag:'COSMETICS'> <body>You are already wearing <value><name><body>."),

    UNEQUIPPED("unequip.done", "<tag:'COSMETICS'> <body>You took off <value><name><body>."),
    UNEQUIP_NOTHING(
            "unequip.nothing", "<tag:'COSMETICS'> <body>You are not wearing anything in <value><category><body>."),
    UNEQUIP_ALL("unequip.all", "<tag:'COSMETICS'> <body>You took off <value><count><body> cosmetics."),
    UNEQUIP_ALL_NOTHING("unequip.all-nothing", "<tag:'COSMETICS'> <body>You are not wearing anything."),

    BOUGHT("buy.done", "<tag:'MONEY'> <body>You bought <value><name><body> for <money><caps><price></caps><body>."),
    BUY_ALREADY_OWNED("buy.already-owned", "<tag:'COSMETICS'> <body>You already have <value><name><body>."),
    BUY_NOT_FOR_SALE("buy.not-for-sale", "<etag:'ERROR'> <body><value><name><body> is not for sale."),
    BUY_DISABLED("buy.disabled", "<etag:'ERROR'> <body>Buying is turned off on this server."),
    BUY_NO_ECONOMY("buy.no-economy", "<etag:'ERROR'> <body>This server has no economy, so nothing can be bought."),
    BUY_NOT_ENOUGH(
            "buy.not-enough",
            "<etag:'ERROR'> <body><value><name><body> costs <money><caps><price></caps><body>. You have <money><caps><balance></caps><body>."),

    BOX_WON("box.won", "<tag:'COSMETICS'> <body>The box gave you <value><name><body>."),
    BOX_DUPLICATE(
            "box.duplicate",
            "<tag:'MONEY'> <body>You already had <value><name><body>, so you were paid <money><caps><coins></caps><body>."),
    BOX_NOT_PERMITTED("box.not-permitted", "<etag:'ERROR'> <body>You are not allowed to open <value><name><body>."),
    BOX_NO_ECONOMY("box.no-economy", "<etag:'ERROR'> <body>This server has no economy, so a box cannot be paid for."),
    BOX_NOT_ENOUGH(
            "box.not-enough",
            "<etag:'ERROR'> <body><value><name><body> costs <money><caps><price></caps><body>. You have <money><caps><balance></caps><body>."),
    BOX_BROKEN("box.broken", "<etag:'ERROR'> <body>That box is set up wrong. Nothing was taken from you."),

    BURST_NOTHING("burst.nothing", "<tag:'COSMETICS'> <body>You have nothing equipped in <value><category><body>."),
    BURST_COOLDOWN("burst.cooldown", "<etag:'ERROR'> <body>Wait <value><seconds><body> seconds."),
    BURST_NOT_ALLOWED("burst.not-allowed", "<etag:'ERROR'> <body>You may no longer use <value><name><body>."),

    STATION_ALL_BOXES("station.all-boxes", "Mystery boxes"),
    STATION_SIGN_OPEN("station.sign.open", "<cta>Right click<subtext> to open"),

    MENU_MISSING(
            "menu.missing",
            "<etag:'ERROR'> <body>The <value><menu><body> window is not on this server. Put the file back in <value>menus/<body> to get it."),
    MENU_LORE_DESCRIPTION("menu.lore.description", "<h:'Description'>"),
    MENU_LORE_DETAILS("menu.lore.details", "<h:'Details'>"),
    MENU_BUTTON_PREVIOUS("menu.button.previous", "<accent>← Previous page"),
    MENU_BUTTON_NEXT("menu.button.next", "<accent>→ Next page"),
    MENU_BUTTON_BACK("menu.button.back", "<accent>« Back"),
    MENU_COSMETIC_TITLE("menu.cosmetic.title", "<name>"),
    MENU_COSMETIC_CRUMB("menu.cosmetic.crumb", "<category>"),
    MENU_COSMETIC_DESCRIPTION("menu.cosmetic.description", "A piece you wear.\nEverybody near you sees it."),
    MENU_COSMETIC_RARITY_LABEL("menu.cosmetic.rarity-label", "Rarity"),
    MENU_COSMETIC_PRICE_LABEL("menu.cosmetic.price-label", "Price"),
    MENU_COSMETIC_STATE_LABEL("menu.cosmetic.state-label", "State"),
    MENU_COSMETIC_STATE_WORN("menu.cosmetic.state-worn", "Worn now"),
    MENU_COSMETIC_STATE_OWNED("menu.cosmetic.state-owned", "Yours"),
    MENU_COSMETIC_STATE_FOR_SALE("menu.cosmetic.state-for-sale", "For sale"),
    MENU_COSMETIC_STATE_NOT_FOR_SALE("menu.cosmetic.state-not-for-sale", "Not for sale"),
    MENU_COSMETIC_ACTION_TAKE_OFF("menu.cosmetic.action-take-off", "Click to take it off"),
    MENU_COSMETIC_ACTION_PLAY("menu.cosmetic.action-play", "Click to play it"),
    MENU_COSMETIC_ACTION_WEAR("menu.cosmetic.action-wear", "Click to wear it"),
    MENU_COSMETIC_ACTION_BUY("menu.cosmetic.action-buy", "Click to buy it"),
    MENU_COSMETIC_ACTION_NOT_FOR_SALE("menu.cosmetic.action-not-for-sale", "This one cannot be bought"),
    MENU_WARDROBE_TITLE("menu.wardrobe.title", "<accent>Cosmetics"),
    MENU_WARDROBE_TRAIL_TITLE("menu.wardrobe.trail.title", "Trails"),
    MENU_WARDROBE_TRAIL_CRUMB("menu.wardrobe.trail.crumb", "Cosmetics"),
    MENU_WARDROBE_TRAIL_DESCRIPTION("menu.wardrobe.trail.description", "Particles left behind you as you walk."),
    MENU_WARDROBE_TRAIL_OWNED_LABEL("menu.wardrobe.trail.owned.label", "Owned"),
    MENU_WARDROBE_TRAIL_OWNED_VALUE(
            "menu.wardrobe.trail.owned.value", "<value><owned_trail><subtext> of <value><total_trail>"),
    MENU_WARDROBE_TRAIL_ACTION("menu.wardrobe.trail.action", "<cta>Click<subtext> to open it"),
    MENU_WARDROBE_HALO_TITLE("menu.wardrobe.halo.title", "Halos"),
    MENU_WARDROBE_HALO_CRUMB("menu.wardrobe.halo.crumb", "Cosmetics"),
    MENU_WARDROBE_HALO_DESCRIPTION("menu.wardrobe.halo.description", "Particles ringing your head."),
    MENU_WARDROBE_HALO_OWNED_LABEL("menu.wardrobe.halo.owned.label", "Owned"),
    MENU_WARDROBE_HALO_OWNED_VALUE(
            "menu.wardrobe.halo.owned.value", "<value><owned_halo><subtext> of <value><total_halo>"),
    MENU_WARDROBE_HALO_ACTION("menu.wardrobe.halo.action", "<cta>Click<subtext> to open it"),
    MENU_WARDROBE_CLOAK_TITLE("menu.wardrobe.cloak.title", "Cloaks"),
    MENU_WARDROBE_CLOAK_CRUMB("menu.wardrobe.cloak.crumb", "Cosmetics"),
    MENU_WARDROBE_CLOAK_DESCRIPTION("menu.wardrobe.cloak.description", "Particles falling down your back."),
    MENU_WARDROBE_CLOAK_OWNED_LABEL("menu.wardrobe.cloak.owned.label", "Owned"),
    MENU_WARDROBE_CLOAK_OWNED_VALUE(
            "menu.wardrobe.cloak.owned.value", "<value><owned_cloak><subtext> of <value><total_cloak>"),
    MENU_WARDROBE_CLOAK_ACTION("menu.wardrobe.cloak.action", "<cta>Click<subtext> to open it"),
    MENU_WARDROBE_HAT_TITLE("menu.wardrobe.hat.title", "Hats"),
    MENU_WARDROBE_HAT_CRUMB("menu.wardrobe.hat.crumb", "Cosmetics"),
    MENU_WARDROBE_HAT_DESCRIPTION("menu.wardrobe.hat.description", "Something to wear on your head."),
    MENU_WARDROBE_HAT_OWNED_LABEL("menu.wardrobe.hat.owned.label", "Owned"),
    MENU_WARDROBE_HAT_OWNED_VALUE("menu.wardrobe.hat.owned.value", "<value><owned_hat><subtext> of <value><total_hat>"),
    MENU_WARDROBE_HAT_ACTION("menu.wardrobe.hat.action", "<cta>Click<subtext> to open it"),
    MENU_WARDROBE_SUIT_TITLE("menu.wardrobe.suit.title", "Suits"),
    MENU_WARDROBE_SUIT_CRUMB("menu.wardrobe.suit.crumb", "Cosmetics"),
    MENU_WARDROBE_SUIT_DESCRIPTION("menu.wardrobe.suit.description", "A whole set of armour, coloured or modelled."),
    MENU_WARDROBE_SUIT_OWNED_LABEL("menu.wardrobe.suit.owned.label", "Owned"),
    MENU_WARDROBE_SUIT_OWNED_VALUE(
            "menu.wardrobe.suit.owned.value", "<value><owned_suit><subtext> of <value><total_suit>"),
    MENU_WARDROBE_SUIT_ACTION("menu.wardrobe.suit.action", "<cta>Click<subtext> to open it"),
    MENU_WARDROBE_EMOTE_TITLE("menu.wardrobe.emote.title", "Emotes"),
    MENU_WARDROBE_EMOTE_CRUMB("menu.wardrobe.emote.crumb", "Cosmetics"),
    MENU_WARDROBE_EMOTE_DESCRIPTION("menu.wardrobe.emote.description", "A short show you play where you stand."),
    MENU_WARDROBE_EMOTE_OWNED_LABEL("menu.wardrobe.emote.owned.label", "Owned"),
    MENU_WARDROBE_EMOTE_OWNED_VALUE(
            "menu.wardrobe.emote.owned.value", "<value><owned_emote><subtext> of <value><total_emote>"),
    MENU_WARDROBE_EMOTE_ACTION("menu.wardrobe.emote.action", "<cta>Click<subtext> to open it"),
    MENU_WARDROBE_BALLOON_TITLE("menu.wardrobe.balloon.title", "Balloons"),
    MENU_WARDROBE_BALLOON_CRUMB("menu.wardrobe.balloon.crumb", "Cosmetics"),
    MENU_WARDROBE_BALLOON_DESCRIPTION("menu.wardrobe.balloon.description", "Something floating on a lead beside you."),
    MENU_WARDROBE_BALLOON_OWNED_LABEL("menu.wardrobe.balloon.owned.label", "Owned"),
    MENU_WARDROBE_BALLOON_OWNED_VALUE(
            "menu.wardrobe.balloon.owned.value", "<value><owned_balloon><subtext> of <value><total_balloon>"),
    MENU_WARDROBE_BALLOON_ACTION("menu.wardrobe.balloon.action", "<cta>Click<subtext> to open it"),
    MENU_WARDROBE_GADGET_TITLE("menu.wardrobe.gadget.title", "Gadgets"),
    MENU_WARDROBE_GADGET_CRUMB("menu.wardrobe.gadget.crumb", "Cosmetics"),
    MENU_WARDROBE_GADGET_DESCRIPTION("menu.wardrobe.gadget.description", "An item you hold and use."),
    MENU_WARDROBE_GADGET_OWNED_LABEL("menu.wardrobe.gadget.owned.label", "Owned"),
    MENU_WARDROBE_GADGET_OWNED_VALUE(
            "menu.wardrobe.gadget.owned.value", "<value><owned_gadget><subtext> of <value><total_gadget>"),
    MENU_WARDROBE_GADGET_ACTION("menu.wardrobe.gadget.action", "<cta>Click<subtext> to open it"),
    MENU_WARDROBE_PET_TITLE("menu.wardrobe.pet.title", "Pets"),
    MENU_WARDROBE_PET_CRUMB("menu.wardrobe.pet.crumb", "Cosmetics"),
    MENU_WARDROBE_PET_DESCRIPTION("menu.wardrobe.pet.description", "Something that walks after you."),
    MENU_WARDROBE_PET_OWNED_LABEL("menu.wardrobe.pet.owned.label", "Owned"),
    MENU_WARDROBE_PET_OWNED_VALUE("menu.wardrobe.pet.owned.value", "<value><owned_pet><subtext> of <value><total_pet>"),
    MENU_WARDROBE_PET_ACTION("menu.wardrobe.pet.action", "<cta>Click<subtext> to open it"),
    MENU_WARDROBE_MOUNT_TITLE("menu.wardrobe.mount.title", "Mounts"),
    MENU_WARDROBE_MOUNT_CRUMB("menu.wardrobe.mount.crumb", "Cosmetics"),
    MENU_WARDROBE_MOUNT_DESCRIPTION("menu.wardrobe.mount.description", "Something to ride."),
    MENU_WARDROBE_MOUNT_OWNED_LABEL("menu.wardrobe.mount.owned.label", "Owned"),
    MENU_WARDROBE_MOUNT_OWNED_VALUE(
            "menu.wardrobe.mount.owned.value", "<value><owned_mount><subtext> of <value><total_mount>"),
    MENU_WARDROBE_MOUNT_ACTION("menu.wardrobe.mount.action", "<cta>Click<subtext> to open it"),
    MENU_WARDROBE_MORPH_TITLE("menu.wardrobe.morph.title", "Morphs"),
    MENU_WARDROBE_MORPH_CRUMB("menu.wardrobe.morph.crumb", "Cosmetics"),
    MENU_WARDROBE_MORPH_DESCRIPTION("menu.wardrobe.morph.description", "Something you look like instead of yourself."),
    MENU_WARDROBE_MORPH_OWNED_LABEL("menu.wardrobe.morph.owned.label", "Owned"),
    MENU_WARDROBE_MORPH_OWNED_VALUE(
            "menu.wardrobe.morph.owned.value", "<value><owned_morph><subtext> of <value><total_morph>"),
    MENU_WARDROBE_MORPH_ACTION("menu.wardrobe.morph.action", "<cta>Click<subtext> to open it"),
    MENU_WARDROBE_BANNER_TITLE("menu.wardrobe.banner.title", "Banners"),
    MENU_WARDROBE_BANNER_CRUMB("menu.wardrobe.banner.crumb", "Cosmetics"),
    MENU_WARDROBE_BANNER_DESCRIPTION("menu.wardrobe.banner.description", "A banner or a patterned shield."),
    MENU_WARDROBE_BANNER_OWNED_LABEL("menu.wardrobe.banner.owned.label", "Owned"),
    MENU_WARDROBE_BANNER_OWNED_VALUE(
            "menu.wardrobe.banner.owned.value", "<value><owned_banner><subtext> of <value><total_banner>"),
    MENU_WARDROBE_BANNER_ACTION("menu.wardrobe.banner.action", "<cta>Click<subtext> to open it"),
    MENU_WARDROBE_UNEQUIP_ALL("menu.wardrobe.unequip-all", "<bad>Take everything off"),
    MENU_CATEGORY_TITLE("menu.category.title", "<accent><category>"),
    MENU_CATEGORY_COSMETIC_WORN_TITLE("menu.category.cosmetic.worn.title", "<name>"),
    MENU_CATEGORY_COSMETIC_WORN_CRUMB("menu.category.cosmetic.worn.crumb", "<category>"),
    MENU_CATEGORY_COSMETIC_WORN_DESCRIPTION("menu.category.cosmetic.worn.description", "<description>"),
    MENU_CATEGORY_COSMETIC_WORN_RARITY_LABEL("menu.category.cosmetic.worn.rarity.label", "Rarity"),
    MENU_CATEGORY_COSMETIC_WORN_RARITY_VALUE("menu.category.cosmetic.worn.rarity.value", "<rarity>"),
    MENU_CATEGORY_COSMETIC_WORN_PRICE_LABEL("menu.category.cosmetic.worn.price.label", "Price"),
    MENU_CATEGORY_COSMETIC_WORN_PRICE_VALUE("menu.category.cosmetic.worn.price.value", "<money><caps><price></caps>"),
    MENU_CATEGORY_COSMETIC_WORN_STATE_LABEL("menu.category.cosmetic.worn.state.label", "State"),
    MENU_CATEGORY_COSMETIC_WORN_STATE_VALUE("menu.category.cosmetic.worn.state.value", "<good>Worn now"),
    MENU_CATEGORY_COSMETIC_WORN_ACTION("menu.category.cosmetic.worn.action", "<cta>Click<subtext> to take it off"),
    MENU_CATEGORY_COSMETIC_PLAYED_TITLE("menu.category.cosmetic.played.title", "<name>"),
    MENU_CATEGORY_COSMETIC_PLAYED_CRUMB("menu.category.cosmetic.played.crumb", "<category>"),
    MENU_CATEGORY_COSMETIC_PLAYED_DESCRIPTION("menu.category.cosmetic.played.description", "<description>"),
    MENU_CATEGORY_COSMETIC_PLAYED_RARITY_LABEL("menu.category.cosmetic.played.rarity.label", "Rarity"),
    MENU_CATEGORY_COSMETIC_PLAYED_RARITY_VALUE("menu.category.cosmetic.played.rarity.value", "<rarity>"),
    MENU_CATEGORY_COSMETIC_PLAYED_PRICE_LABEL("menu.category.cosmetic.played.price.label", "Price"),
    MENU_CATEGORY_COSMETIC_PLAYED_PRICE_VALUE(
            "menu.category.cosmetic.played.price.value", "<money><caps><price></caps>"),
    MENU_CATEGORY_COSMETIC_PLAYED_STATE_LABEL("menu.category.cosmetic.played.state.label", "State"),
    MENU_CATEGORY_COSMETIC_PLAYED_STATE_VALUE("menu.category.cosmetic.played.state.value", "<good>Yours"),
    MENU_CATEGORY_COSMETIC_PLAYED_ACTION("menu.category.cosmetic.played.action", "<cta>Click<subtext> to play it"),
    MENU_CATEGORY_COSMETIC_OWNED_TITLE("menu.category.cosmetic.owned.title", "<name>"),
    MENU_CATEGORY_COSMETIC_OWNED_CRUMB("menu.category.cosmetic.owned.crumb", "<category>"),
    MENU_CATEGORY_COSMETIC_OWNED_DESCRIPTION("menu.category.cosmetic.owned.description", "<description>"),
    MENU_CATEGORY_COSMETIC_OWNED_RARITY_LABEL("menu.category.cosmetic.owned.rarity.label", "Rarity"),
    MENU_CATEGORY_COSMETIC_OWNED_RARITY_VALUE("menu.category.cosmetic.owned.rarity.value", "<rarity>"),
    MENU_CATEGORY_COSMETIC_OWNED_PRICE_LABEL("menu.category.cosmetic.owned.price.label", "Price"),
    MENU_CATEGORY_COSMETIC_OWNED_PRICE_VALUE("menu.category.cosmetic.owned.price.value", "<money><caps><price></caps>"),
    MENU_CATEGORY_COSMETIC_OWNED_STATE_LABEL("menu.category.cosmetic.owned.state.label", "State"),
    MENU_CATEGORY_COSMETIC_OWNED_STATE_VALUE("menu.category.cosmetic.owned.state.value", "<good>Yours"),
    MENU_CATEGORY_COSMETIC_OWNED_ACTION("menu.category.cosmetic.owned.action", "<cta>Click<subtext> to wear it"),
    MENU_CATEGORY_COSMETIC_FOR_SALE_TITLE("menu.category.cosmetic.for-sale.title", "<name>"),
    MENU_CATEGORY_COSMETIC_FOR_SALE_CRUMB("menu.category.cosmetic.for-sale.crumb", "<category>"),
    MENU_CATEGORY_COSMETIC_FOR_SALE_DESCRIPTION("menu.category.cosmetic.for-sale.description", "<description>"),
    MENU_CATEGORY_COSMETIC_FOR_SALE_RARITY_LABEL("menu.category.cosmetic.for-sale.rarity.label", "Rarity"),
    MENU_CATEGORY_COSMETIC_FOR_SALE_RARITY_VALUE("menu.category.cosmetic.for-sale.rarity.value", "<rarity>"),
    MENU_CATEGORY_COSMETIC_FOR_SALE_PRICE_LABEL("menu.category.cosmetic.for-sale.price.label", "Price"),
    MENU_CATEGORY_COSMETIC_FOR_SALE_PRICE_VALUE(
            "menu.category.cosmetic.for-sale.price.value", "<money><caps><price></caps>"),
    MENU_CATEGORY_COSMETIC_FOR_SALE_STATE_LABEL("menu.category.cosmetic.for-sale.state.label", "State"),
    MENU_CATEGORY_COSMETIC_FOR_SALE_STATE_VALUE("menu.category.cosmetic.for-sale.state.value", "<value>For sale"),
    MENU_CATEGORY_COSMETIC_FOR_SALE_ACTION("menu.category.cosmetic.for-sale.action", "<cta>Click<subtext> to buy it"),
    MENU_CATEGORY_COSMETIC_NOT_FOR_SALE_TITLE("menu.category.cosmetic.not-for-sale.title", "<name>"),
    MENU_CATEGORY_COSMETIC_NOT_FOR_SALE_CRUMB("menu.category.cosmetic.not-for-sale.crumb", "<category>"),
    MENU_CATEGORY_COSMETIC_NOT_FOR_SALE_DESCRIPTION("menu.category.cosmetic.not-for-sale.description", "<description>"),
    MENU_CATEGORY_COSMETIC_NOT_FOR_SALE_RARITY_LABEL("menu.category.cosmetic.not-for-sale.rarity.label", "Rarity"),
    MENU_CATEGORY_COSMETIC_NOT_FOR_SALE_RARITY_VALUE("menu.category.cosmetic.not-for-sale.rarity.value", "<rarity>"),
    MENU_CATEGORY_COSMETIC_NOT_FOR_SALE_PRICE_LABEL("menu.category.cosmetic.not-for-sale.price.label", "Price"),
    MENU_CATEGORY_COSMETIC_NOT_FOR_SALE_PRICE_VALUE(
            "menu.category.cosmetic.not-for-sale.price.value", "<muted>Not for sale"),
    MENU_CATEGORY_COSMETIC_NOT_FOR_SALE_STATE_LABEL("menu.category.cosmetic.not-for-sale.state.label", "State"),
    MENU_CATEGORY_COSMETIC_NOT_FOR_SALE_STATE_VALUE(
            "menu.category.cosmetic.not-for-sale.state.value", "<muted>Not for sale"),
    MENU_CATEGORY_COSMETIC_NOT_FOR_SALE_ACTION(
            "menu.category.cosmetic.not-for-sale.action", "<subtext>This one cannot be bought"),
    MENU_CATEGORY_NOTHING_TITLE("menu.category.nothing.title", "Nothing here yet"),
    MENU_CATEGORY_NOTHING_CRUMB("menu.category.nothing.crumb", "<category>"),
    MENU_CATEGORY_NOTHING_DESCRIPTION(
            "menu.category.nothing.description", "This family has nothing in it on this server."),
    MENU_BOXES_TITLE("menu.boxes.title", "<accent>Mystery boxes"),
    MENU_BOXES_BOX_TITLE("menu.boxes.box.title", "<name>"),
    MENU_BOXES_BOX_CRUMB("menu.boxes.box.crumb", "Mystery box"),
    MENU_BOXES_BOX_DESCRIPTION(
            "menu.boxes.box.description", "A box of cosmetics. What comes out is drawn when you open it."),
    MENU_BOXES_BOX_PRICE_LABEL("menu.boxes.box.price.label", "Price"),
    MENU_BOXES_BOX_PRICE_VALUE("menu.boxes.box.price.value", "<money><caps><price></caps>"),
    MENU_BOXES_BOX_ACTION("menu.boxes.box.action", "<cta>Click<subtext> to open it"),
    MENU_ROULETTE_TITLE("menu.roulette.title", "<accent>Opening a box"),

    OPENER_NAME("opener.name", "Cosmetics"),
    OPENER_CRUMB("opener.crumb", "Wardrobe"),
    OPENER_DESCRIPTION("opener.description", "Everything you own, in one menu."),
    OPENER_LORE("opener.lore", "<cta>Right click<subtext> to open the menu"),

    GADGET_LORE("gadget.lore", "<cta>Right click<subtext> to fire it"),
    GADGET_COOLDOWN_LABEL("gadget.cooldown-label", "Wait"),
    GADGET_COOLDOWN_VALUE("gadget.cooldown-value", "<value><seconds><subtext> seconds"),
    GADGET_NO_ROOM(
            "gadget.no-room",
            "<etag:'ERROR'> <body>There is no room here. Stand somewhere flat and open, and try again."),
    GADGET_SAYS("gadget.says", "<tag:'GADGET'> <body><value><line>"),
    MAGIC_BALL_1("gadget.magic-ball.1", "Yes, definitely."),
    MAGIC_BALL_2("gadget.magic-ball.2", "The outlook is good."),
    MAGIC_BALL_3("gadget.magic-ball.3", "Do not count on it."),
    MAGIC_BALL_4("gadget.magic-ball.4", "My sources say no."),
    MAGIC_BALL_5("gadget.magic-ball.5", "Ask again later."),
    MAGIC_BALL_6("gadget.magic-ball.6", "Without a doubt."),
    MAGIC_BALL_7("gadget.magic-ball.7", "Very doubtful."),
    MAGIC_BALL_8("gadget.magic-ball.8", "The signs point to yes."),
    FORTUNE_1("gadget.fortune.1", "A fresh start will put you on your way."),
    FORTUNE_2("gadget.fortune.2", "Good fortune is coming to you soon."),
    FORTUNE_3("gadget.fortune.3", "What you make today will bring you success."),
    FORTUNE_4("gadget.fortune.4", "Trust yourself in the next fight."),
    FORTUNE_5("gadget.fortune.5", "Good things come to those who finish the parkour."),

    CATEGORY_TRAIL("category.trail", "Trails"),
    CATEGORY_HALO("category.halo", "Halos"),
    CATEGORY_CLOAK("category.cloak", "Cloaks"),
    CATEGORY_BALLOON("category.balloon", "Balloons"),
    CATEGORY_PET("category.pet", "Pets"),
    CATEGORY_MOUNT("category.mount", "Mounts"),
    CATEGORY_MORPH("category.morph", "Morphs"),
    CATEGORY_HAT("category.hat", "Hats"),
    CATEGORY_SUIT("category.suit", "Suits"),
    CATEGORY_BANNER("category.banner", "Banners"),
    CATEGORY_EMOTE("category.emote", "Emotes"),
    CATEGORY_GADGET("category.gadget", "Gadgets"),

    CATEGORY_TRAIL_DESCRIPTION(
            "category-description.trail",
            "A line of light that follows your feet.\nEverybody sees where you have been."),
    CATEGORY_HALO_DESCRIPTION(
            "category-description.halo", "A ring that turns above your head.\nIt stays with you wherever you stand."),
    CATEGORY_CLOAK_DESCRIPTION(
            "category-description.cloak", "Wings and capes drawn behind your back.\nThey open while you walk."),
    CATEGORY_BALLOON_DESCRIPTION(
            "category-description.balloon",
            "A block on a string over your shoulder.\nIt rises and falls while you move."),
    CATEGORY_PET_DESCRIPTION(
            "category-description.pet", "A small animal that walks after you.\nIt keeps up, and it never gets lost."),
    CATEGORY_MOUNT_DESCRIPTION(
            "category-description.mount", "An animal you sit on and steer.\nYou cross the world on its back."),
    CATEGORY_MORPH_DESCRIPTION(
            "category-description.morph", "The shape others see instead of you.\nYour own name stays above it."),
    CATEGORY_HAT_DESCRIPTION(
            "category-description.hat", "Something to wear on your head.\nOne piece at a time, and always seen first."),
    CATEGORY_SUIT_DESCRIPTION(
            "category-description.suit", "A full set of armour in one click.\nFour pieces that were made together."),
    CATEGORY_BANNER_DESCRIPTION(
            "category-description.banner", "A flag you carry in your hand.\nIt says which side you are on."),
    CATEGORY_EMOTE_DESCRIPTION(
            "category-description.emote",
            "A face over your head, and a sound with it.\nPlay it from here whenever you like."),
    CATEGORY_GADGET_DESCRIPTION(
            "category-description.gadget", "A toy you hold and use.\nEach one does something different."),

    RARITY_COMMON("rarity.common", "<muted>Common"),
    RARITY_UNCOMMON("rarity.uncommon", "<good>Uncommon"),
    RARITY_RARE("rarity.rare", "<info>Rare"),
    RARITY_EPIC("rarity.epic", "<rank>Epic"),
    RARITY_LEGENDARY("rarity.legendary", "<warn>Legendary"),

    DOCTOR_HEADER("admin.doctor.header", "<h:'How this plugin is'>"),
    DOCTOR_OK("admin.doctor.ok", "<good>ok<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WARN("admin.doctor.warn", "<warn>warn<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_FAIL("admin.doctor.fail", "<bad>fail<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WELL("admin.doctor.well", "<tag:'COSMETICS'> <body>Everything answered."),
    DOCTOR_UNWELL(
            "admin.doctor.unwell",
            "<etag:'ERROR'> <body>Something is wrong above. The console carries the whole of it."),
    DOCTOR_CHECK_STORAGE("admin.doctor.check.storage", "storage"),
    DOCTOR_CHECK_WINDOWS("admin.doctor.check.windows", "menus"),
    DOCTOR_CHECK_CONTENT("admin.doctor.check.content", "content"),
    DOCTOR_CHECK_PLACEHOLDERS("admin.doctor.check.placeholders", "placeholders"),
    DOCTOR_STORAGE_ANSWERED("admin.doctor.storage.answered", "the database answered: <where>"),
    DOCTOR_STORAGE_SILENT(
            "admin.doctor.storage.silent", "the storage did not answer, so owned and worn cosmetics are not saved"),
    DOCTOR_WINDOWS_NONE("admin.doctor.windows.none", "no menu file was read, so no menu can open"),
    DOCTOR_WINDOWS_READ("admin.doctor.windows.read", "<count> read"),
    DOCTOR_CONTENT_NONE("admin.doctor.content.none", "no cosmetic was read, so the menu is empty"),
    DOCTOR_CONTENT_READ("admin.doctor.content.read", "<count> read"),
    DOCTOR_PLACEHOLDERS_PUBLISHED("admin.doctor.placeholders.published", "published"),
    DOCTOR_PLACEHOLDERS_ABSENT(
            "admin.doctor.placeholders.absent",
            "PlaceholderAPI is not on this server, so our placeholders show nothing; the rest works");

    public static List<Keys> magicBallAnswers() {
        return List.of(
                MAGIC_BALL_1,
                MAGIC_BALL_2,
                MAGIC_BALL_3,
                MAGIC_BALL_4,
                MAGIC_BALL_5,
                MAGIC_BALL_6,
                MAGIC_BALL_7,
                MAGIC_BALL_8);
    }

    public static List<Keys> fortunes() {
        return List.of(FORTUNE_1, FORTUNE_2, FORTUNE_3, FORTUNE_4, FORTUNE_5);
    }

    public static final String DOCTOR_CHECKS = "admin.doctor.check";

    private final String path;
    private final String defaultTemplate;

    Keys(String path, String defaultTemplate) {
        this.path = path;
        this.defaultTemplate = defaultTemplate;
    }

    @Override
    public String path() {
        return path;
    }

    @Override
    public String defaultTemplate() {
        return defaultTemplate;
    }
}
