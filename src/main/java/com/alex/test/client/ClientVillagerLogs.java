package com.alex.test.client;

import java.util.List;

/**
 * The last Logs answer from the server (operators' Logs tab on the villager screen), kept
 * until the next one. {@link #version} goes up with every answer so the tab knows to redraw.
 */
public final class ClientVillagerLogs {

    private static int villagerId = -1;
    private static String now = "";
    private static List<String> lines = List.of();
    private static int version;

    private ClientVillagerLogs() {}

    public static void set(int id, String nowLine, List<String> diaryLines) {
        villagerId = id;
        now = nowLine;
        lines = diaryLines;
        version++;
    }

    public static int villagerId() { return villagerId; }
    public static String now() { return now; }
    public static List<String> lines() { return lines; }
    public static int version() { return version; }
}
