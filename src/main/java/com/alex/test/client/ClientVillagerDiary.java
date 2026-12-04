package com.alex.test.client;

import com.alex.test.network.VillagerDiaryPayloads;

import javax.annotation.Nullable;

/**
 * The last diary book page the server sent (villager screen, Diary tab), kept until the next one.
 * {@link #version} goes up with every answer so the tab knows to redraw.
 */
public final class ClientVillagerDiary {

    @Nullable private static VillagerDiaryPayloads.Page page;
    private static int version;

    private ClientVillagerDiary() {}

    public static void set(VillagerDiaryPayloads.Page answer) {
        page = answer;
        version++;
    }

    @Nullable public static VillagerDiaryPayloads.Page page() { return page; }
    public static int version() { return version; }
}
