package com.uxplima.cosmetics.adapter.inbound.gui;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.bukkit.entity.Player;

import com.uxplima.cosmetics.application.message.Keys;
import com.uxplima.uxmlib.common.Log;
import com.uxplima.uxmlib.menu.Menus;
import com.uxplima.uxmlib.menu.spec.MenuSpec;
import com.uxplima.uxmlib.menu.spec.MenuSpecs;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import org.jspecify.annotations.Nullable;

public final class Windows {

    private final Menus menus;
    private final Messages messages;
    private final Path dataFolder;
    private final Log log;
    private final List<String> registered = new ArrayList<>();

    public Windows(Menus menus, Messages messages, Path dataFolder, Log log) {
        this.menus = Objects.requireNonNull(menus, "menus");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.dataFolder = Objects.requireNonNull(dataFolder, "dataFolder");
        this.log = Objects.requireNonNull(log, "log");
    }

    public void read(String id, int fallbackRows) {
        Objects.requireNonNull(id, "id");
        String resource = "menus/" + id + ".conf";
        if (!Files.isRegularFile(dataFolder.resolve(resource))) {
            menus.unregisterSpec(id);
            registered.remove(id);
            return;
        }
        menus.registerSpec(id, MenuSpecs.loadOrBundled(resource, dataFolder, fallbackRows, log));
        if (!registered.contains(id)) {
            registered.add(id);
        }
    }

    public void readOthers(Collection<String> shipped, int fallbackRows) {
        Objects.requireNonNull(shipped, "shipped");
        List<String> found = others(shipped);
        for (String id : List.copyOf(registered)) {
            if (!shipped.contains(id) && !found.contains(id)) {
                read(id, fallbackRows);
            }
        }
        for (String id : found) {
            read(id, fallbackRows);
        }
    }

    private List<String> others(Collection<String> shipped) {
        Path folder = dataFolder.resolve("menus");
        if (!Files.isDirectory(folder)) {
            return List.of();
        }
        try (var files = Files.list(folder)) {
            return files.filter(Files::isRegularFile)
                    .map(file -> file.getFileName().toString())
                    .filter(name -> name.endsWith(".conf"))
                    .map(name -> name.substring(0, name.length() - ".conf".length()))
                    .filter(id -> !shipped.contains(id))
                    .sorted()
                    .toList();
        } catch (IOException unreadable) {
            throw new UncheckedIOException(unreadable);
        }
    }

    public void open(Player viewer, String id, @Nullable Object subject) {
        Objects.requireNonNull(viewer, "viewer");
        Objects.requireNonNull(id, "id");
        if (menus.registeredSpec(id).isEmpty()) {
            messages.send(viewer, Keys.MENU_MISSING, Text.placeholder("menu", id));
            return;
        }
        menus.open(viewer, id, subject);
    }

    public Optional<MenuSpec> spec(String id) {
        Objects.requireNonNull(id, "id");
        return menus.registeredSpec(id);
    }

    public boolean has(String id) {
        Objects.requireNonNull(id, "id");
        return menus.registeredSpec(id).isPresent();
    }

    public void sayMissing(Player viewer, String id) {
        Objects.requireNonNull(viewer, "viewer");
        Objects.requireNonNull(id, "id");
        messages.send(viewer, Keys.MENU_MISSING, Text.placeholder("menu", id));
    }

    public List<MenuSpec> specs() {
        List<MenuSpec> found = new ArrayList<>();
        for (String id : registered) {
            menus.registeredSpec(id).ifPresent(found::add);
        }
        return List.copyOf(found);
    }
}
