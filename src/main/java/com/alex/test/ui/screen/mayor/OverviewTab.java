package com.alex.test.ui.screen.mayor;

import com.alex.test.Tr;
import com.alex.test.client.ClientVillageLog;
import com.alex.test.client.ClientVillageNames;
import com.alex.test.client.VillageOverviewParts;
import com.alex.test.network.VillageLogPayloads;
import com.alex.test.town.BuildingInstanceEntry;
import com.alex.test.town.MayorStatsSnapshot;
import com.alex.test.village.claims.ClaimLock;
import com.alex.test.village.claims.LandView;
import com.alex.test.village.log.VillageLog;
import com.alex.test.village.names.FoundedDate;
import com.mojang.logging.LogUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.alex.test.ui.screen.mayor.MayorLook.*;

/**
 * The Overview tab, first in the row and the one the Mayor opens on: the village at a glance, for everyone who can
 * open the Mayor. Top: the name, any lines other mods add (a motto), the owner and the founding date, with
 * Customise for the owner and operators. Then cards that open their place (Villagers, Buildings, Land, Raids, and
 * any another mod adds), "Needs attention" (only when something does) and "Lately", the last few Village Log lines
 * that matter ("All" opens the Log tab). The page scrolls on a short screen, as Village rules does.
 * Other mods add to it through {@link VillageOverviewParts}.
 */
final class OverviewTab extends MayorPart {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final int HEAD_Y = INFO_SELECTOR_Y;
    private static final int LINE_H = 11;
    private static final int CARD_GAP = 6;
    private static final int CARD_COLUMNS = 3;
    private static final int SECTION_GAP = 8;
    private static final int ROW_H = 15;
    private static final int MAX_ATTENTION = 3;
    private static final int MAX_LATELY = 3;
    private static final int CUSTOMISE_W = 74;
    private static final int CUSTOMISE_H = 18;
    /** The Log is asked again this often while the tab shows (as the Log tab does). */
    private static final int ASK_TICKS = 100;

    /** Add-on parts that threw, so each is logged once. */
    private final Set<Object> broken = new HashSet<>();
    private int askTicks;
    private int contentBottom = INFO_BOTTOM;

    OverviewTab(MayorStatsScreen screen) {
        super(screen);
    }

    /** The tab was opened: ask for the Village Log at once. */
    void opened() {
        askTicks = 0;
        ask();
    }

    void tick() {
        if (++askTicks >= ASK_TICKS) {
            askTicks = 0;
            ask();
        }
    }

    private void ask() {
        int mayor = screen.mayorId();
        PacketDistributor.sendToServer(new VillageLogPayloads.RequestLog(mayor, ClientVillageLog.version(mayor)));
    }

    /** The bottom of the page as last drawn, for the screen's page scroll. */
    int pageBottom() {
        return contentBottom;
    }

    void render(GuiGraphics graphics, int mouseX, int mouseY) {
        contentBottom = walk(graphics, mouseX, mouseY, false) - top();
    }

    boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return false;
        walk(null, (int) mouseX, (int) mouseY, true);
        return clicked;
    }

    private boolean clicked;

    /**
     * Lays the page out once: draws it ({@code graphics} given) or handles a click ({@code click}), so drawing and
     * clicking never disagree about where something is. Returns the page's bottom.
     */
    private int walk(@Nullable GuiGraphics graphics, int mouseX, int mouseY, boolean click) {
        clicked = false;
        UUID villageId = menu.villageId();
        int x = left() + CONTENT_X + 6;
        int width = innerW();
        int y = top() + HEAD_Y;

        y = head(graphics, villageId, x, y, width, mouseX, mouseY, click);
        if (clicked) return y;
        y = cards(graphics, villageId, x, y + SECTION_GAP, width, mouseX, mouseY, click);
        if (clicked) return y;
        y = attention(graphics, villageId, x, y + SECTION_GAP, width, mouseX, mouseY, click);
        if (clicked) return y;
        return lately(graphics, x, y + SECTION_GAP, width, mouseX, mouseY, click) + 6;
    }

    // ---------------------------------------------------------------------
    // The top card
    // ---------------------------------------------------------------------

    private int head(@Nullable GuiGraphics graphics, UUID villageId, int x, int y, int width,
                     int mouseX, int mouseY, boolean click) {
        List<Component> extra = new ArrayList<>();
        for (VillageOverviewParts.HeaderLine part : VillageOverviewParts.headerLines()) {
            try {
                Component line = part.line(villageId);
                if (line != null && !line.getString().isEmpty()) extra.add(line);
            } catch (RuntimeException | LinkageError failed) {
                fail(part, failed);
            }
        }
        int height = 8 + LINE_H * (3 + extra.size()) + 4;
        boolean customise = VillageRenamePanel.mayRename(menu) && menu.pausedTownHall() == null && !menu.unclaimed();
        int buttonX = x + width - CUSTOMISE_W - 6;
        int buttonY = y + 6;
        if (click) {
            if (customise && inside(mouseX, mouseY, buttonX, buttonY, CUSTOMISE_W, CUSTOMISE_H)) {
                screen.openCustomise();
                clicked = true;
            }
            return y + height;
        }
        graphics.fill(x, y, x + width, y + height, PANEL_BORDER);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, ROW);
        int textW = width - 12 - (customise ? CUSTOMISE_W + 6 : 0);
        int lineY = y + 8;
        Component name = ClientVillageNames.title(villageId);
        graphics.drawString(font, trim(name == null ? "" : name.getString(), textW), x + 6, lineY, TEXT, false);
        lineY += LINE_H;
        for (Component line : extra) {
            graphics.drawString(font, trim(line.getString(), width - 12), x + 6, lineY, GOLD, false);
            lineY += LINE_H;
        }
        LandView land = menu.land();
        String owner = land == null || land.ownerName().isEmpty()
                ? Tr.s("screen.dynamicvillages.mayor.overview.no_owner", "No owner yet")
                : Tr.s("screen.dynamicvillages.mayor.overview.owner", "Owner: %s", land.ownerName());
        graphics.drawString(font, trim(owner, width - 12), x + 6, lineY, MUTED, false);
        lineY += LINE_H;
        String founded = FoundedDate.line(ClientVillageNames.foundedAt(villageId),
                ClientVillageNames.foundedDateOnly(villageId)).getString();
        graphics.drawString(font, trim(founded, width - 12), x + 6, lineY, DIM, false);
        if (inside(mouseX, mouseY, x, lineY - 2, width, LINE_H)) {
            screen.setDeferredTooltip(tooltipLines(linesOf(Tr.s("screen.dynamicvillages.mayor.overview.tip.founded",
                    "The real-life day a player first claimed this village\nor founded it with a Town Hall token."))));
        }
        if (customise) {
            boolean hovered = inside(mouseX, mouseY, buttonX, buttonY, CUSTOMISE_W, CUSTOMISE_H);
            drawToggleButton(graphics, buttonX, buttonY, CUSTOMISE_W, CUSTOMISE_H,
                    Tr.s("screen.dynamicvillages.mayor.overview.customise", "Customise"), true, true, hovered);
            if (hovered) {
                screen.setDeferredTooltip(tooltipLines(linesOf(Tr.s("screen.dynamicvillages.mayor.overview.tip.customise",
                        "Change the village's name,\nand anything your other mods add."))));
            }
        }
        return y + height;
    }

    // ---------------------------------------------------------------------
    // Cards
    // ---------------------------------------------------------------------

    /** One card: TownTopia's own (an action) or another mod's. */
    private record Card(ItemStack icon, String label, String value, List<Component> tip, Runnable action,
                        boolean enabled) {}

    private List<Card> allCards(UUID villageId) {
        MayorStatsSnapshot snapshot = menu.snapshot();
        MayorStatsSnapshot.OverviewFacts facts = snapshot.overview();
        boolean manage = MayorStatsScreen.may(menu, ClaimLock.Act.MANAGE);
        List<Card> out = new ArrayList<>();
        out.add(new Card(new ItemStack(Items.VILLAGER_SPAWN_EGG),
                Tr.s("screen.dynamicvillages.mayor.overview.villagers", "Villagers"),
                String.valueOf(snapshot.villagerCount()), List.of(),
                () -> screen.showInfo(InfoTab.Section.VILLAGERS), true));
        out.add(new Card(new ItemStack(Items.BRICKS),
                Tr.s("screen.dynamicvillages.mayor.overview.buildings", "Buildings"),
                String.valueOf(snapshot.buildingCount()), List.of(),
                () -> screen.showInfo(InfoTab.Section.BUILDINGS), true));
        LandView land = menu.land();
        if (land != null && land.square() != null) {
            int chunks = land.square().widthChunks() * land.square().depthChunks();
            out.add(new Card(new ItemStack(Items.FILLED_MAP),
                    Tr.s("screen.dynamicvillages.mayor.overview.land", "Land"),
                    String.valueOf(chunks),
                    List.of(Component.literal(Tr.s("screen.dynamicvillages.mayor.overview.tip.land",
                            "%1$s chunks (%2$s x %3$s)", chunks, land.square().widthChunks(), land.square().depthChunks()))),
                    () -> screen.switchTab(MayorStatsScreen.Tab.LAND), true));
        }
        out.add(new Card(new ItemStack(Items.CROSSBOW),
                Tr.s("screen.dynamicvillages.mayor.overview.raids", "Raids won"),
                String.valueOf(facts.raidsWon()),
                List.of(Component.literal(Tr.s("screen.dynamicvillages.mayor.overview.tip.raids",
                        "%1$s won, %2$s lost", facts.raidsWon(), facts.raidsLost()))),
                manage ? screen::showRaids : () -> {}, manage));
        for (VillageOverviewParts.Card part : VillageOverviewParts.cards()) {
            try {
                if (!part.shown(villageId)) continue;
                out.add(new Card(part.icon(), part.label().getString(), part.value(villageId).getString(),
                        part.tooltip(villageId), () -> part.click(screen, villageId), true));
            } catch (RuntimeException | LinkageError failed) {
                fail(part, failed);
            }
        }
        return out;
    }

    private int cards(@Nullable GuiGraphics graphics, UUID villageId, int x, int y, int width,
                      int mouseX, int mouseY, boolean click) {
        List<Card> cards = allCards(villageId);
        int cardW = (width - CARD_GAP * (CARD_COLUMNS - 1)) / CARD_COLUMNS;
        for (int i = 0; i < cards.size(); i++) {
            Card card = cards.get(i);
            int cx = x + (i % CARD_COLUMNS) * (cardW + CARD_GAP);
            int cy = y + (i / CARD_COLUMNS) * (INFO_SELECTOR_H + CARD_GAP);
            boolean hovered = inside(mouseX, mouseY, cx, cy, cardW, INFO_SELECTOR_H);
            if (click) {
                if (hovered && card.enabled()) {
                    card.action().run();
                    clicked = true;
                    return y;
                }
                continue;
            }
            drawCard(graphics, card, cx, cy, cardW, hovered && card.enabled());
            if (hovered) {
                List<Component> tip = new ArrayList<>(card.tip());
                if (tip.isEmpty()) tip.add(Component.literal(card.label() + ": " + card.value()));
                screen.setDeferredTooltip(tooltipLines(tip.toArray(Component[]::new)));
            }
        }
        int rows = (cards.size() + CARD_COLUMNS - 1) / CARD_COLUMNS;
        return y + rows * INFO_SELECTOR_H + Math.max(0, rows - 1) * CARD_GAP;
    }

    private void drawCard(GuiGraphics graphics, Card card, int x, int y, int width, boolean hovered) {
        graphics.fill(x, y, x + width, y + INFO_SELECTOR_H, PANEL_BORDER);
        graphics.fill(x + 1, y + 1, x + width - 1, y + INFO_SELECTOR_H - 1, hovered ? ROW_HOVER : ROW);
        graphics.renderFakeItem(card.icon(), x + 4, y + 4);
        String value = card.value();
        int valueW = font.width(value);
        graphics.drawString(font, value, x + width - 6 - valueW, y + 8, TEXT, false);
        graphics.drawString(font, trim(card.label(), width - 24 - valueW - 10), x + 23, y + 8, MUTED, false);
    }

    // ---------------------------------------------------------------------
    // Needs attention
    // ---------------------------------------------------------------------

    /** One problem: its line, and where clicking takes you (null for nowhere). */
    private record Problem(String line, @Nullable String link, @Nullable Runnable action) {}

    private List<Problem> problems(UUID villageId) {
        MayorStatsSnapshot snapshot = menu.snapshot();
        MayorStatsSnapshot.OverviewFacts facts = snapshot.overview();
        String villagersLink = Tr.s("screen.dynamicvillages.mayor.overview.link.villagers", "Villagers");
        String buildingsLink = Tr.s("screen.dynamicvillages.mayor.overview.link.buildings", "Buildings");
        List<Problem> out = new ArrayList<>();
        if (facts.homeless() > 0) {
            out.add(new Problem(facts.homeless() == 1
                    ? Tr.s("screen.dynamicvillages.mayor.overview.homeless_one", "1 villager has no bed")
                    : Tr.s("screen.dynamicvillages.mayor.overview.homeless", "%s villagers have no bed", facts.homeless()),
                    villagersLink, () -> screen.showInfo(InfoTab.Section.VILLAGERS)));
        }
        if (facts.hungry() > 0) {
            out.add(new Problem(facts.hungry() == 1
                    ? Tr.s("screen.dynamicvillages.mayor.overview.hungry_one", "1 villager is hungry")
                    : Tr.s("screen.dynamicvillages.mayor.overview.hungry", "%s villagers are hungry", facts.hungry()),
                    villagersLink, () -> screen.showInfo(InfoTab.Section.VILLAGERS)));
        }
        List<BuildingInstanceEntry> stopped = new ArrayList<>();
        for (BuildingInstanceEntry building : snapshot.buildingInstances()) {
            if (building.status() != BuildingInstanceEntry.Status.OPERATIONAL) stopped.add(building);
        }
        if (!stopped.isEmpty()) {
            BuildingInstanceEntry first = stopped.get(0);
            String why = first.status() == BuildingInstanceEntry.Status.NO_ROOM
                    ? Tr.s("screen.dynamicvillages.mayor.overview.no_room", "no room found")
                    : Tr.s("screen.dynamicvillages.mayor.overview.unreachable", "villagers can't reach it");
            out.add(new Problem(stopped.size() == 1
                    ? Tr.s("screen.dynamicvillages.mayor.overview.stopped_one", "%1$s stopped counting: %2$s", first.type(), why)
                    : Tr.s("screen.dynamicvillages.mayor.overview.stopped", "%1$s and %2$s more stopped counting",
                            first.type(), stopped.size() - 1),
                    buildingsLink, () -> screen.showInfo(InfoTab.Section.BUILDINGS)));
        }
        for (VillageOverviewParts.Attention part : VillageOverviewParts.attention()) {
            try {
                for (Component line : part.lines(villageId)) out.add(new Problem(line.getString(), null, null));
            } catch (RuntimeException | LinkageError failed) {
                fail(part, failed);
            }
        }
        return out.size() > MAX_ATTENTION ? out.subList(0, MAX_ATTENTION) : out;
    }

    /** Hidden when nothing needs sorting out. */
    private int attention(@Nullable GuiGraphics graphics, UUID villageId, int x, int y, int width,
                          int mouseX, int mouseY, boolean click) {
        List<Problem> problems = problems(villageId);
        if (problems.isEmpty()) return y - SECTION_GAP;
        if (graphics != null) {
            graphics.drawString(font, Tr.s("screen.dynamicvillages.mayor.overview.attention", "Needs attention"),
                    x, y, GOLD, false);
        }
        int rowY = y + 11;
        for (Problem problem : problems) {
            boolean hovered = problem.action() != null && inside(mouseX, mouseY, x, rowY, width, ROW_H);
            if (click) {
                if (hovered) {
                    problem.action().run();
                    clicked = true;
                    return rowY;
                }
            } else {
                graphics.fill(x, rowY, x + width, rowY + ROW_H, hovered ? ROW_HOVER : ROW);
                int linkW = problem.link() == null ? 0 : font.width(problem.link() + " >") + 8;
                graphics.drawString(font, trim(problem.line(), width - 12 - linkW), x + 6, rowY + 4, DENIED, false);
                if (problem.link() != null) {
                    graphics.drawString(font, problem.link() + " >", x + width - linkW, rowY + 4, DIM, false);
                }
            }
            rowY += ROW_H + 2;
        }
        return rowY - 2;
    }

    // ---------------------------------------------------------------------
    // Lately
    // ---------------------------------------------------------------------

    /**
     * The last few Village Log lines that matter, newest first. A raid shows once, when it ends (won, lost or
     * left), not when it starts.
     */
    private List<VillageLog.Entry> lately() {
        List<VillageLog.Entry> all = ClientVillageLog.entries(screen.mayorId());
        List<VillageLog.Entry> out = new ArrayList<>();
        for (int i = all.size() - 1; i >= 0 && out.size() < MAX_LATELY; i--) {
            VillageLog.Entry entry = all.get(i);
            if (entry.kind() == VillageLog.Kind.RAID) continue;
            out.add(entry);
        }
        return out;
    }

    private int lately(@Nullable GuiGraphics graphics, int x, int y, int width, int mouseX, int mouseY, boolean click) {
        String all = Tr.s("screen.dynamicvillages.mayor.overview.all", "All >");
        int allW = font.width(all);
        boolean allHovered = inside(mouseX, mouseY, x + width - allW - 2, y - 2, allW + 4, 12);
        if (click) {
            if (allHovered) {
                screen.switchTab(MayorStatsScreen.Tab.LOG);
                clicked = true;
            }
        } else {
            graphics.drawString(font, Tr.s("screen.dynamicvillages.mayor.overview.lately", "Lately"), x, y, GOLD, false);
            graphics.drawString(font, all, x + width - allW, y, allHovered ? TEXT : DIM, false);
        }
        int rowY = y + 11;
        List<VillageLog.Entry> entries = lately();
        if (entries.isEmpty()) {
            if (graphics != null) {
                graphics.drawString(font, Tr.s("screen.dynamicvillages.mayor.overview.nothing_yet", "Nothing has happened yet."),
                        x + 6, rowY + 4, DIM, false);
            }
            return rowY + ROW_H;
        }
        for (VillageLog.Entry entry : entries) {
            if (graphics != null) {
                graphics.fill(x, rowY, x + width, rowY + ROW_H, ROW);
                String day = Tr.s("screen.dynamicvillages.mayor.overview.day", "Day %s", Math.floorDiv(entry.dayTime(), 24000L) + 1);
                int dayW = Math.max(46, font.width(day) + 8);
                graphics.drawString(font, day, x + 6, rowY + 4, DIM, false);
                boolean raidEnd = entry.kind() == VillageLog.Kind.RAID_WON || entry.kind() == VillageLog.Kind.RAID_LOST
                        || entry.kind() == VillageLog.Kind.RAID_LEFT;
                graphics.drawString(font, trim(entry.line().getString(), width - 12 - dayW), x + 6 + dayW, rowY + 4,
                        raidEnd ? ACCENT : TEXT, false);
                if (inside(mouseX, mouseY, x, rowY, width, ROW_H)) {
                    List<Component> tip = new ArrayList<>();
                    tip.add(entry.line());
                    if (entry.detail() != null) tip.add(entry.detail());
                    screen.setDeferredTooltip(tooltipLines(tip.toArray(Component[]::new)));
                }
            }
            rowY += ROW_H + 2;
        }
        return rowY - 2;
    }

    private void fail(Object part, Throwable failed) {
        if (broken.add(part)) {
            LOGGER.warn("[Overview] A part added by another mod failed and is skipped: {}", failed.toString());
        }
    }
}
