package com.alex.test.compat.maps.client;

import com.alex.test.ClientConfig;
import com.alex.test.compat.maps.MapPayloads;
import dev.diorama.waypoint.Waypoint;
import dev.diorama.waypoint.WaypointStore;
import dev.diorama.waypoint.Waypoints;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Diorama: a "TownTopia Villages" waypoint folder (when the player wants named waypoints) and temporary pins. Village
 * borders and icons are drawn by {@link DioramaOverlay}. Our waypoints are known by their ids, so the player's own are
 * never touched. Not a public Diorama API: checked against Diorama 0.10.1.
 */
final class DioramaMaps {

    static final String FOLDER = "TownTopia Villages";

    private DioramaMaps() {}

    static void sync(List<MapPayloads.Village> villages) {
        WaypointStore store = WaypointStore.get();
        if (store == null) return;
        syncPoints(store, ClientConfig.mapNamedWaypoints() ? MapPoints.villages(villages) : Map.of());
        if (!ClientConfig.mapNamedWaypoints()) dropEmptyFolder(store);
    }

    /** Removes our folder once nothing is left in it (never one holding the player's own waypoints). */
    private static void dropEmptyFolder(WaypointStore store) {
        if (store.folderName(FOLDER) == null) return;
        for (Waypoint w : store.all()) if (FOLDER.equalsIgnoreCase(w.folder) && !w.deleted) return;
        store.deleteFolder(FOLDER);
    }

    /** Makes the store's village waypoints match {@code want} exactly (one the player deleted stays deleted). */
    private static void syncPoints(WaypointStore store, Map<UUID, MapPoints.Point> want) {
        Map<UUID, Waypoint> have = new HashMap<>();
        List<Waypoint> stale = new ArrayList<>();
        for (Waypoint w : store.all()) {
            if (w.id == null || w.id.getMostSignificantBits() != MapPoints.VILLAGE_ID) continue;
            if (want.containsKey(w.id) && !have.containsKey(w.id)) have.put(w.id, w);
            else stale.add(w);
        }
        for (Waypoint w : stale) store.remove(w);
        if (want.isEmpty()) return;

        if (store.folderName(FOLDER) == null) store.addFolder(FOLDER);
        boolean changed = false;
        for (var e : want.entrySet()) {
            MapPoints.Point p = e.getValue();
            Waypoint w = have.get(e.getKey());
            if (w == null) {
                w = new Waypoint(p.name(), p.x(), p.y(), p.z(), p.dimension(), p.color());
                w.id = e.getKey();
                w.folder = FOLDER;
                w.initials = p.initials();
                store.add(w);
                continue;
            }
            if (w.deleted) continue;
            if (!p.name().equals(w.name) || w.x != p.x() || w.y != p.y() || w.z != p.z() || w.color != p.color() || !p.dimension().equals(w.dimension)) {
                w.name = p.name();
                w.x = p.x();
                w.y = p.y();
                w.z = p.z();
                w.color = p.color();
                w.dimension = p.dimension();
                changed = true;
            }
        }
        if (changed) store.changed();
    }

    /** A temporary Diorama pin; returns how to take it down again. */
    static Runnable pin(MapPayloads.Pin p) {
        if (!p.dimension().equals(Waypoints.dimension())) return null;
        Waypoints.addTemporary(p.pos(), p.name());
        return () -> {
            WaypointStore store = WaypointStore.get();
            if (store == null) return;
            for (Waypoint w : new ArrayList<>(store.all())) {
                if (w.kind == Waypoint.Kind.TEMPORARY && p.name().equals(w.name) && w.x == p.pos().getX() && w.z == p.pos().getZ()) store.remove(w);
            }
        };
    }

    /** Leaving the world: Diorama keeps our waypoints saved with the world's map, so there is nothing to undo. */
    static void clear() {}
}
