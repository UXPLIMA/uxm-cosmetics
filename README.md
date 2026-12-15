<p align="center">
  <img src="docs/images/banner.jpg" alt="uxmCosmetics: a wardrobe of cosmetics for Paper and Folia" width="100%">
</p>

<p align="center">
  <a href="https://github.com/UXPLIMA/uxm-cosmetics/releases/latest"><img alt="Release" src="https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fraw.githubusercontent.com%2FUXPLIMA%2Fuxm-cosmetics%2Fmain%2F.release-please-manifest.json&query=%24%5B%27.%27%5D&label=release&prefix=v&color=4c9a2a"></a>
  <a href="https://github.com/UXPLIMA/uxm-cosmetics/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/UXPLIMA/uxm-cosmetics/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Paper | Folia 26.2+" src="https://img.shields.io/badge/Paper%20%7C%20Folia-26.2%2B-62b47a">
  <img alt="GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-blue">
</p>

**uxmCosmetics** gives players a wardrobe of 234 cosmetics in twelve categories: trails, halos, cloaks, balloons,
pets, mounts, morphs, hats, suits, banners, emotes and gadgets. A player wears one per category. Cosmetics are
bought, won from mystery boxes, granted by staff or unlocked by a permission. Every cosmetic, box, window and line
a player reads is a plain file you can change, in seven languages.

One jar, nothing else required. Prices ship in experience points; Vault, PlayerPoints, EcoBits or Treasury take over
when you name them.

**[Download](https://github.com/UXPLIMA/uxm-cosmetics/releases/latest)** ·
**[Manual](https://docs.uxplima.com/minecraft/plugins/uxmcosmetics)** ·
**[Report a bug](https://github.com/UXPLIMA/uxm-cosmetics/issues)**

## What it does

### Wear it

<img src="docs/images/world.jpg" alt="A player wearing a gold crown, wings and a diamond balloon, with a fox pet beside them" width="100%">

Particle trails, halos and wings; balloons on a lead; pets that follow and mounts to ride; morphs that change what
you look like; hats, suits and banners; emotes; and gadgets to hold and use. Players open the wardrobe with
`/cosmetics` or the nether star in the hotbar.

### Buy it, win it

<img src="docs/images/menu.jpg" alt="The balloons window with a balloon hovered, showing its rarity, price and state" width="100%">

- **Buying:** a cosmetic with a price is for sale. If the save fails the money goes back.
- **Mystery boxes:** a weighted table with five rarities. A duplicate pays coins back instead.
- **Stations:** a block in the world that opens a box.
- **Permissions:** `uxmcosmetics.<category>.<id>` unlocks one cosmetic without buying it.

### Yours to change

Each category is one file under `categories/`. A cosmetic has a name, description, rarity, price, icon and the keys
of its kind: the item it puts on, the particle pattern it draws or the entity that follows. A broken entry is dropped
with its name in the console; the rest load.

## Install

Download `uxmCosmetics-<version>.jar` from the [latest release](https://github.com/UXPLIMA/uxm-cosmetics/releases/latest),
check it against `SHA256SUMS`, put it in `plugins/` and start the server. Paper or Folia 26.2 or later, Java 25.
Commands, permissions and files are in [the manual](https://docs.uxplima.com/minecraft/plugins/uxmcosmetics).

## Build

```sh
./gradlew build       # format check, static analysis, the shaded jar and its check
./gradlew runServer   # a local Paper server with the plugin
```

More in [docs/README.md](docs/README.md). Every picture on this page was taken in game on a test server.

By [UXPLIMA](https://github.com/UXPLIMA) · GPL-3.0
