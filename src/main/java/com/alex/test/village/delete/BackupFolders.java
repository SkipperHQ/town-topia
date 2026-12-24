package com.alex.test.village.delete;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * The files of {@code deleted-villages} ({@link VillageBackup}), without the game: which folders are backups, copying
 * a file the game may write meanwhile, and keeping only the newest backups.
 */
final class BackupFolders {

    /** The end of a backup folder still being copied. Never listed, never restorable. */
    static final String PARTIAL = ".partial";
    /** A partial folder this old is left over from a delete that never finished (the server stopped). */
    static final long STALE_PARTIAL_MS = 60L * 60 * 1000;
    /** How often one file is copied again when it changed while it was copied, before the backup fails. */
    private static final int COPY_TRIES = 10;
    /** A chunk too big for its region file (over 1 MB) is kept beside it in one of these. */
    private static final Pattern EXTERNAL_CHUNK = Pattern.compile("c\\.(-?\\d{1,8})\\.(-?\\d{1,8})\\.mcc");

    /** What {@link #prune} removed, and what it could not. */
    record Pruned(List<String> removed, List<String> problems) {}

    private BackupFolders() {}

    /** Every finished backup folder straight inside {@code root}, newest first (the name starts with the date). */
    static List<Path> backups(Path root) throws IOException {
        if (!Files.isDirectory(root)) return List.of();
        try (Stream<Path> folders = Files.list(root)) {
            return folders.filter(folder -> !folder.getFileName().toString().endsWith(PARTIAL)
                            && Files.isRegularFile(folder.resolve("village.nbt")))
                    .sorted(Comparator.comparing((Path folder) -> folder.getFileName().toString()).reversed())
                    .toList();
        }
    }

    /**
     * Keeps the newest {@code keep} backup folders in {@code root}, in the order the list shows them (by name, which
     * starts with the date), and removes the others. {@code justWritten} always stays and counts as one of them. 0
     * keeps them all. Partial folders an hour old (a delete that never finished) go too, but are not counted.
     * Folders that hold no backup are never touched.
     */
    static Pruned prune(Path root, int keep, String justWritten, long now) {
        List<String> removed = new ArrayList<>();
        List<String> problems = new ArrayList<>();
        if (!Files.isDirectory(root)) return new Pruned(removed, problems);
        try {
            List<Path> stale;
            try (Stream<Path> folders = Files.list(root)) {
                stale = folders.filter(folder -> folder.getFileName().toString().endsWith(PARTIAL)
                        && Files.isDirectory(folder) && olderThan(folder, now - STALE_PARTIAL_MS)).toList();
            }
            for (Path folder : stale) deleteTree(folder, problems);
            if (keep <= 0) return new Pruned(removed, problems);
            List<Path> backups = backups(root);
            int kept = backups.stream().anyMatch(folder -> folder.getFileName().toString().equals(justWritten)) ? 1 : 0;
            for (Path folder : backups) {
                String name = folder.getFileName().toString();
                if (name.equals(justWritten)) continue;
                if (kept < keep) {
                    kept++;
                    continue;
                }
                if (deleteTree(folder, problems)) removed.add(name);
            }
        } catch (IOException e) {
            problems.add("could not list " + root.getFileName() + ": " + e);
        }
        return new Pruned(removed, problems);
    }

    /** Removes a folder and everything in it; false when some of it stayed (said in {@code problems}). */
    static boolean deleteTree(Path folder, List<String> problems) {
        if (!Files.exists(folder)) return true;
        List<Path> all;
        try (Stream<Path> walk = Files.walk(folder)) {
            all = walk.sorted(Comparator.reverseOrder()).toList();
        } catch (IOException e) {
            problems.add("could not remove " + folder.getFileName() + ": " + e);
            return false;
        }
        boolean gone = true;
        for (Path path : all) {
            try {
                Files.deleteIfExists(path);
            } catch (IOException e) {
                gone = false;
                problems.add("could not remove " + path + ": " + e);
            }
        }
        return gone;
    }

    private static boolean olderThan(Path file, long time) {
        try {
            return Files.getLastModifiedTime(file).toMillis() < time;
        } catch (IOException e) {
            return false;
        }
    }

    /** True for {@code c.<x>.<z>.mcc}, a chunk kept outside its region file, when that region is one of {@code regions}. */
    static boolean isExternalChunkIn(String fileName, int[] regions) {
        Matcher match = EXTERNAL_CHUNK.matcher(fileName);
        if (!match.matches()) return false;
        int x = Integer.parseInt(match.group(1)) >> 5;
        int z = Integer.parseInt(match.group(2)) >> 5;
        return x >= regions[0] && x <= regions[2] && z >= regions[1] && z <= regions[3];
    }

    /**
     * Copies a file the game may be writing at the same moment: the world goes on while the backup is copied, and a
     * region file is written in place. The copy counts only when the file reads the same right after it; otherwise
     * it is copied again. Every state of the file in that time is from before the delete, so any steady copy will do.
     */
    static void copyChecked(Path from, Path to) throws IOException {
        for (int attempt = 1; ; attempt++) {
            Files.copy(from, to, StandardCopyOption.REPLACE_EXISTING);
            if (Files.mismatch(from, to) == -1L) return;
            if (attempt >= COPY_TRIES) throw new IOException(from.getFileName() + " kept changing while it was copied");
            try {
                Thread.sleep(100L * attempt);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("stopped while copying " + from.getFileName());
            }
        }
    }
}
