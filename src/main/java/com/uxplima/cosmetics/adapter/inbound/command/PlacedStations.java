package com.uxplima.cosmetics.adapter.inbound.command;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.uxplima.cosmetics.adapter.outbound.PluginSettings;
import com.uxplima.cosmetics.adapter.outbound.StationFiles;
import com.uxplima.cosmetics.adapter.outbound.effect.StationHolograms;

public final class PlacedStations implements AdminCommand.Stations {

    private final StationFiles files;
    private final PluginSettings settings;
    private final StationHolograms holograms;

    public PlacedStations(StationFiles files, PluginSettings settings, StationHolograms holograms) {
        this.files = Objects.requireNonNull(files, "files");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.holograms = Objects.requireNonNull(holograms, "holograms");
    }

    @Override
    public StationFiles.Station place(String box, String world, int x, int y, int z) {
        Objects.requireNonNull(box, "box");
        Objects.requireNonNull(world, "world");
        PluginSettings.Stations defaults = settings.current().stations();

        StationFiles.Station station = new StationFiles.Station(
                files.freeId(box),
                box,
                world,
                x,
                y,
                z,
                defaults.radius(),
                defaults.effect(),
                new StationFiles.Station.Hologram(defaults.hologramLines(), defaults.hologramHeight()));
        files.add(station);
        holograms.ensure();
        return station;
    }

    @Override
    public Optional<StationFiles.Station> byId(String id) {
        Objects.requireNonNull(id, "id");
        return files.byId(id);
    }

    @Override
    public boolean replace(StationFiles.Station station) {
        Objects.requireNonNull(station, "station");
        if (!files.replace(station)) {
            return false;
        }
        holograms.forget(station.id());
        holograms.ensure();
        return true;
    }

    @Override
    public boolean remove(String id) {
        Objects.requireNonNull(id, "id");
        if (!files.remove(id)) {
            return false;
        }
        holograms.forget(id);
        return true;
    }

    @Override
    public List<StationFiles.Station> current() {
        return files.current();
    }
}
