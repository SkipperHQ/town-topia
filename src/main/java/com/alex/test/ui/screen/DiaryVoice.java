package com.alex.test.ui.screen;

import com.alex.test.village.brain.WorkReason;
import com.alex.test.village.villagers.core.Profession;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One villager's way of writing its diary (docs/features/village-life/2026-12-04-diary-polish.plan.md rounds 3-5,
 * 12-20). Every villager leans one way on work (hard worker / easygoing), on people (chatty / keeps to themselves) and
 * on pace (quick / steady), from its own personality numbers; children have their own voice. The words live in
 * {@link DiaryWords} and {@link DiaryMoreWords}: one key a line, every wording on its own line of the text.
 *
 * <p>Round 17: a wording is picked by a hash of the villager's lasting number, the day and the wording itself, so
 * neighbours rarely match; never the first pick of yesterday, never twice on one page; the villager's lean wordings
 * weigh about two in three. Round 19: now and then a short add-on from the day's real facts (the haul so far, the
 * time, the count of meals). Round 20: each villager's habits for life (a pet phrase, a morning greeting, a bedtime
 * sign-off, how often it adds a word of its own). Words only: it says what really happened.
 */
final class DiaryVoice {

    enum Lean { PLAIN, HARD, EASY, CHATTY, QUIET, QUICK, STEADY, CHILD }

    /** Round 15: how the day is going so far (set by the page as it reads the day). */
    enum Mood { GLUM, PLAIN, BRIGHT }

    /** What a short ending is about (round 15). */
    enum Topic { WORK, REST, FOOD, PEOPLE, NIGHT }

    /** How far from the middle of its range a value must be to colour the words (0..1 of the half-range). */
    private static final float LEANS_AT = 0.2f;

    private final Lean work, people, main;
    /** Its second-strongest lean, mixed in now and then (round 15); PLAIN when it has none. */
    private final Lean second;
    private final Profession job;
    /** Round 17: the same for this villager on every load. */
    private final long number;

    // Round 20: habits for life, from the lasting number.
    /** One in this many lines may get an ending of its own (terse 5, plain 3, wordy 2). */
    private final int endingEvery;
    /** Always adds the day's facts when it has one (it likes to count). */
    private final boolean counter;
    private final boolean greets;

    private final Set<String> used = new HashSet<>();
    private long day;
    private int rhythm;
    private Mood mood = Mood.PLAIN;
    private boolean raining;

    // Round 19: the day's facts at the line being written (set by the page).
    private long ticks;
    private int meals;
    @Nullable private String haulName;
    private int haulCount;
    private boolean afterMeal;

    DiaryVoice(float[] leanings, Profession job, int number) {
        this.job = job;
        this.number = number;
        long habits = mix(number * 0x632BE59BD9B4E019L + 17L);
        int wordiness = (int) Math.floorMod(habits, 3L);
        this.endingEvery = wordiness == 0 ? 5 : wordiness == 1 ? 3 : 2;
        this.counter = Math.floorMod(habits >>> 8, 4L) == 0;
        this.greets = Math.floorMod(habits >>> 16, 2L) == 0;
        if (job == Profession.CHILD) {
            work = people = main = Lean.CHILD;
            second = Lean.PLAIN;
            return;
        }
        float drive = (leanings[0] - 0.90f) / 0.10f;
        float social = (leanings[1] - 0.85f) / 0.15f;
        float pace = (leanings[2] - 1.00f) / 0.20f;
        Lean driveLean = Math.abs(drive) < LEANS_AT ? Lean.PLAIN : drive > 0 ? Lean.HARD : Lean.EASY;
        Lean paceLean = Math.abs(pace) < LEANS_AT ? Lean.PLAIN : pace > 0 ? Lean.QUICK : Lean.STEADY;
        work = driveLean != Lean.PLAIN ? driveLean : paceLean;
        people = Math.abs(social) < LEANS_AT ? Lean.PLAIN : social > 0 ? Lean.CHATTY : Lean.QUIET;
        // Strongest and second-strongest of the three.
        float[] size = {Math.abs(drive), Math.abs(social), Math.abs(pace)};
        Lean[] leans = {driveLean, people, paceLean};
        int first = 0;
        for (int i = 1; i < 3; i++) if (size[i] > size[first]) first = i;
        int next = first == 0 ? 1 : 0;
        for (int i = 0; i < 3; i++) if (i != first && size[i] > size[next]) next = i;
        main = size[first] < LEANS_AT ? Lean.PLAIN : leans[first];
        second = size[next] < LEANS_AT ? Lean.PLAIN : leans[next];
    }

    Lean main() { return main; }

    /** A new page: every wording may be used once again. {@code villagerId} is no longer used (round 17). */
    void newPage(long day, int villagerId) {
        used.clear();
        this.day = day;
        rhythm = 0;
        mood = Mood.PLAIN;
        raining = false;
        facts(0L, 0, null, 0, false);
    }

    void setMood(Mood mood) {
        this.mood = mood;
    }

    void setRaining(boolean raining) {
        this.raining = raining;
    }

    /**
     * Round 19: what the page knows at the line about to be written: its time (ticks from the page's 6:00), meals so
     * far, the thing it brought to storage most of so far, and whether it ate just before.
     */
    void facts(long ticks, int meals, @Nullable String haulName, int haulCount, boolean afterMeal) {
        this.ticks = ticks;
        this.meals = meals;
        this.haulName = haulName;
        this.haulCount = haulCount;
        this.afterMeal = afterMeal;
    }

    // ---------------------------------------------------------------------
    // Round 17: picking words
    // ---------------------------------------------------------------------

    static String[] lines(@Nullable String block) {
        return block == null || block.isBlank() ? new String[0] : block.split("\n");
    }

    private static long mix(long x) {
        x += 0x9E3779B97F4A7C15L;
        x = (x ^ (x >>> 30)) * 0xBF58476D1CE4E5B9L;
        x = (x ^ (x >>> 27)) * 0x94D049BB133111EBL;
        return x ^ (x >>> 31);
    }

    private long hash(long a, long b) {
        return mix(mix(mix(number) ^ a) ^ b);
    }

    /** A roll from 0 to {@code outOf - 1}, different for every call on a page but the same each time the page is read. */
    private int roll(int outOf) {
        return (int) Math.floorMod(hash(day * 7919L + rhythm++, 0x5DEECE66DL), (long) outOf);
    }

    /**
     * The options of the lists in the order this villager reaches for them on {@code onDay}: a weighted shuffle
     * (each option's key = -ln(u) / weight). The first list weighs two thirds in all, the rest one third.
     */
    private List<String> order(long onDay, String[]... lists) {
        int firstCount = 0, restCount = 0;
        for (int i = 0; i < lists.length; i++) {
            for (String option : lists[i]) {
                if (option.isBlank()) continue;
                if (i == 0) firstCount++;
                else restCount++;
            }
        }
        double firstWeight = restCount == 0 || firstCount == 0 ? 1.0 : 2.0 / firstCount;
        double restWeight = restCount == 0 || firstCount == 0 ? 1.0 : 1.0 / restCount;
        Map<String, Double> keys = new LinkedHashMap<>();
        for (int i = 0; i < lists.length; i++) {
            for (String option : lists[i]) {
                if (option.isBlank() || keys.containsKey(option)) continue;
                long h = hash(onDay, option.hashCode());
                double u = ((h >>> 11) + 1L) * 0x1.0p-53;
                keys.put(option, -Math.log(u) / (i == 0 ? firstWeight : restWeight));
            }
        }
        List<String> out = new ArrayList<>(keys.keySet());
        out.sort((a, b) -> Double.compare(keys.get(a), keys.get(b)));
        return out;
    }

    /** This villager's pick for today: not used on this page, not yesterday's first pick; the first one when all were. */
    private String pick(String[]... lists) {
        List<String> today = order(day, lists);
        if (today.isEmpty()) return "";
        List<String> before = today.size() > 2 ? order(day - 1, lists) : List.of();
        String yesterday = before.isEmpty() ? null : before.get(0);
        for (String option : today) {
            if (!option.equals(yesterday) && !used.contains(option)) {
                used.add(option);
                return option;
            }
        }
        for (String option : today) if (used.add(option)) return option;
        return today.get(0);
    }

    /** Like {@link #pick}, but null when every option was used on this page. */
    @Nullable
    private String fresh(String[] options) {
        for (String option : order(day, options)) if (used.add(option)) return option;
        return null;
    }

    /** One of the block's options that stays this villager's for life (round 20). */
    private String fixed(String block, long salt) {
        String[] options = lines(block);
        if (options.length == 0) return "";
        return options[(int) Math.floorMod(mix(number * 1_000_003L + salt), (long) options.length)];
    }

    /** The lean's wordings (two thirds) and the plain ones. */
    private String v(Lean lean, DiaryWords.W words) {
        String own = words.of(lean);
        return own == null ? pick(lines(words.plain())) : pick(lines(own), lines(words.plain()));
    }

    private String one(String block) {
        return pick(lines(block));
    }

    /**
     * Rounds 15, 19 and 20: at most one add-on: a fact of the day (always for a villager that likes to count, else
     * half the time), now and then its pet phrase, else sometimes an ending in its style or mood.
     */
    private String addOn(String line, Topic topic, @Nullable String factBlock) {
        if (factBlock != null && (counter || roll(2) == 0)) {
            String fact = fresh(lines(factBlock));
            if (fact != null) return line + " " + fact;
        }
        if (mood != Mood.GLUM && roll(9) == 0) {
            String pet = fixed(DiaryMoreWords.pet(), 1L);
            if (!pet.isEmpty() && used.add("pet:" + pet)) return line + " " + pet;
        }
        if (roll(endingEvery) != 0) return line;
        String block = mood == Mood.GLUM ? DiaryMoreWords.glumEnd(topic) : mood == Mood.BRIGHT ? DiaryMoreWords.brightEnd(topic)
                : DiaryMoreWords.leanEnd(second != Lean.PLAIN && roll(4) == 0 ? second : main, topic);
        String end = fresh(lines(block));
        return end == null ? line : line + " " + end;
    }

    // ---------------------------------------------------------------------
    // The day in its own words
    // ---------------------------------------------------------------------

    /** A timeline line ({@code DO kind [detail]}). */
    String life(String kind, String detail) {
        return switch (kind) {
            case "WAKE" -> wake(detail.equals("OUTSIDE"));
            case "SLEEP" -> addOn(mood == Mood.GLUM ? one(DiaryWords.sleepGlum())
                    : mood == Mood.BRIGHT ? one(DiaryWords.sleepBright()) : v(main, DiaryWords.sleep()),
                    Topic.NIGHT, ticks > 16_500L ? DiaryMoreWords.factLateNight() : null);
            case "SLEEP_AGAIN" -> one(DiaryWords.sleepAgain());
            case "HOME" -> addOn(mood == Mood.GLUM ? one(DiaryWords.homeGlum()) : v(work, DiaryWords.home()),
                    Topic.REST, ticks > 13_000L ? DiaryMoreWords.factHomeLate() : null);
            case "WORK" -> addOn(workLine(), Topic.WORK, workFact());
            case "EAT" -> addOn(v(main, DiaryWords.eat()), Topic.FOOD, mealFact());
            case "FREE" -> addOn(v(main, DiaryWords.free()), Topic.REST, null);
            case "TALK" -> addOn(v(people, DiaryWords.talk()), Topic.PEOPLE, null);
            case "EVENING_HOME" -> v(people, DiaryWords.eveningHome());
            case "EVENING_TAVERN" -> v(people, DiaryWords.eveningTavern());
            case "EVENING_VISIT" -> v(people, DiaryWords.eveningVisit());
            case "CAMPFIRE" -> addOn(v(main, DiaryWords.campfire()), Topic.REST, null);
            case "DANCE" -> v(people, DiaryWords.dance());
            case "LIBRARY" -> addOn(v(main, DiaryWords.library()), Topic.REST, null);
            case "SHELTER" -> v(main, DiaryWords.shelter());
            case "FLEE" -> v(main, DiaryWords.flee());
            default -> kind.toLowerCase(java.util.Locale.ROOT);
        };
    }

    /** Waking: in bed or outside; slept in or up very early (round 19); its morning greeting (round 20). */
    private String wake(boolean outside) {
        String line = outside ? v(main, DiaryWords.wakeOutside()) : v(main, DiaryWords.wake());
        String fact = ticks < -1_000L ? DiaryMoreWords.factUpEarly() : ticks > 1_000L ? DiaryMoreWords.factSleptIn() : null;
        if (fact != null) {
            String said = fresh(lines(fact));
            if (said != null) line = line + " " + said;
        }
        if (greets && !outside && mood != Mood.GLUM && roll(3) != 0) {
            String hello = fixed(DiaryMoreWords.hello(), 2L);
            if (!hello.isEmpty()) line = hello + " " + line;
        }
        return line;
    }

    /** Round 19: what the day so far says about work: the haul, just after a meal, late in the day. */
    @Nullable
    private String workFact() {
        if (haulName != null && haulCount >= 8) return DiaryMoreWords.factHaul(haulCount, haulName);
        if (afterMeal) return DiaryMoreWords.factAfterMeal();
        if (ticks > 10_000L && ticks < 14_000L) return DiaryMoreWords.factLateWork();
        return null;
    }

    /** Round 19: a meal's count, or a first meal late in the day. */
    @Nullable
    private String mealFact() {
        // The page counts this meal after the line is written: this one is meals + 1.
        int meal = meals + 1;
        if (meal >= 3) return DiaryMoreWords.factMealCount(meal);
        if (meal == 1 && ticks > 7_000L && ticks < 12_000L) return DiaryMoreWords.factLateLunch();
        return null;
    }

    /** Work: the job's own words first, then going back to it (rain, mood, lean). */
    private String workLine() {
        String[] first = lines(DiaryWords.jobFirst(job));
        boolean started = false;
        for (String option : first) if (used.contains(option)) started = true;
        if (!started && first.length > 0) return pick(first);
        String[] back = lines(DiaryWords.jobBack(job));
        if (raining) return pick(lines(DiaryWords.workRain()), back);
        if (mood == Mood.GLUM) return one(DiaryWords.workGlum());
        if (mood == Mood.BRIGHT) return pick(lines(DiaryWords.workBright()), back);
        Lean lean = work != Lean.PLAIN ? work : people;
        String own = DiaryWords.work().of(lean);
        String[] mine = concat(back, lines(own));
        return pick(mine, lines(DiaryWords.work().plain()));
    }

    private static String[] concat(String[] a, String[] b) {
        String[] out = new String[a.length + b.length];
        System.arraycopy(a, 0, out, 0, a.length);
        System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }

    /** A meal whose food is known. */
    String ate(String food) {
        return addOn(v(main, DiaryWords.ate(food)), Topic.FOOD, mealFact());
    }

    /** Round 11: one meal of several foods eaten close together; {@code firstCount} = helpings when only one food. */
    String meal(List<String> foods, int firstCount) {
        if (foods.size() == 1) {
            if (firstCount >= 3) return one(DiaryWords.mealMany(foods.get(0), firstCount));
            return v(main, DiaryWords.mealTwice(foods.get(0)));
        }
        if (foods.size() == 2) return v(main, DiaryWords.mealTwo(foods.get(0), foods.get(1)));
        return one(DiaryWords.mealMore(foods.get(0), foods.get(1)));
    }

    /** Round 12: the same trouble came back a third time on one page. */
    String keptTrying() {
        return v(main, DiaryWords.keptTrying());
    }

    /** A chat with one villager: {@code flag} NEW (first time ever), FRIEND (one it talks with most), or "-". */
    String talked(String name, String flag) {
        if (flag.equals("NEW")) return met(List.of(name));
        if (flag.equals("FRIEND")) return addOn(v(people, DiaryWords.friend(name)), Topic.PEOPLE, null);
        return addOn(v(people, DiaryWords.talked(name)), Topic.PEOPLE, null);
    }

    /** Round 13: villagers met for the first time in one part of the day, as one entry. */
    String met(List<String> names) {
        if (names.size() == 1) return addOn(v(people, DiaryWords.met(names.get(0))), Topic.PEOPLE, null);
        if (names.size() == 2) return v(people, DiaryWords.met2(names.get(0), names.get(1)));
        return v(people, DiaryWords.met3(names.get(0), names.get(1)));
    }

    /** Round 13: chats with several villagers in one part of the day, as one entry. */
    String chatted(List<String> names) {
        if (names.size() == 1) return talked(names.get(0), "-");
        if (names.size() == 2) return addOn(v(people, DiaryWords.chat2(names.get(0), names.get(1))), Topic.PEOPLE, null);
        return addOn(v(people, DiaryWords.chat3(names.get(0), names.get(1))), Topic.PEOPLE, null);
    }

    /** Tonight's choice ({@code CHOSE plan reason wanted}), with the reason the brain really used. */
    String chose(String plan, String reason, String wanted) {
        return switch (reason) {
            case "PLAYING" -> one(DiaryWords.chosePlaying());
            case "CHILD" -> one(DiaryWords.choseChild());
            case "EARLY" -> v(work, DiaryWords.choseEarly());
            case "COULD_NOT_REACH" -> one(DiaryWords.choseUnreachable(planWords(plan)));
            case "FULL" -> plan.equals("HOME") ? one(DiaryWords.choseFullHome(placeWords(wanted)))
                    : one(DiaryWords.choseFull(placeWords(wanted), planWords(plan)));
            case "HOMEBODY" -> v(people, DiaryWords.choseHomebody());
            case "FAVOURITE" -> switch (plan) {
                case "TAVERN" -> v(people, DiaryWords.choseFavTavern());
                case "LIBRARY" -> one(DiaryWords.choseFavLibrary());
                case "VISIT" -> one(DiaryWords.choseFavVisit());
                default -> one(DiaryWords.choseFavHome());
            };
            case "TAVERN_NIGHT" -> one(DiaryWords.choseTavernNight());
            case "QUIET_NIGHT" -> one(DiaryWords.choseQuietNight());
            default -> switch (plan) {
                case "TAVERN" -> v(people, DiaryWords.choseTavern());
                case "LIBRARY" -> v(people, DiaryWords.choseLibrary());
                case "VISIT" -> v(people, DiaryWords.choseVisit());
                case "BARD" -> one(DiaryWords.chosePlaying());
                default -> v(people, DiaryWords.choseHome());
            };
        };
    }

    private static String planWords(String plan) {
        return switch (plan) {
            case "TAVERN" -> com.alex.test.Tr.s("screen.dynamicvillages.diary.place.the_tavern", "the tavern");
            case "LIBRARY" -> com.alex.test.Tr.s("screen.dynamicvillages.diary.place.the_library", "the library");
            case "VISIT" -> com.alex.test.Tr.s("screen.dynamicvillages.diary.place.a_neighbour", "a neighbour's");
            default -> com.alex.test.Tr.s("screen.dynamicvillages.diary.place.home", "a night at home");
        };
    }

    private static String placeWords(String plan) {
        return switch (plan) {
            case "LIBRARY" -> com.alex.test.Tr.s("screen.dynamicvillages.diary.place.library_cap", "The library");
            case "VISIT" -> com.alex.test.Tr.s("screen.dynamicvillages.diary.place.neighbour_cap", "My neighbour's");
            default -> com.alex.test.Tr.s("screen.dynamicvillages.diary.place.tavern_cap", "The tavern");
        };
    }

    // ---------------------------------------------------------------------
    // Trouble in its own words, always with a clear ask
    // ---------------------------------------------------------------------

    /** Kinds of trouble that share the villager's feeling words; null = not trouble (its own reason words). */
    enum Trouble { TOOL, SUPPLY, FOOD, STARVE, BED, PLACE, REACH, PAUSED, FULL, LOW }

    @Nullable
    private static Trouble troubleOf(WorkReason reason) {
        return switch (reason) {
            case NEEDS_AXE, NEEDS_PICKAXE, NEEDS_HOE, NEEDS_SHOVEL, NEEDS_SHEARS, NEEDS_BUCKET, NEEDS_SWORD, NEEDS_LEAD,
                 WEAK_AXE, WEAK_AXE_SWITCHED_OFF -> Trouble.TOOL;
            case NEEDS_SEEDS, NEEDS_BONE_MEAL, NO_INGREDIENTS, NEEDS_ANIMAL_FEED, NEEDS_BOOKS, NEEDS_LAPIS -> Trouble.SUPPLY;
            case NO_FOOD, FOOD_UNREACHABLE -> Trouble.FOOD;
            case STARVING -> Trouble.STARVE;
            case NO_BED -> Trouble.BED;
            case NO_WORKPLACE, NO_RANCH, NO_BUTCHERY, NO_CHOPPING_BLOCK, NO_ENCHANTING_TABLE, NO_FREE_LECTERN,
                 NEEDS_BOOKSHELVES, NO_FARMLAND -> Trouble.PLACE;
            case WORK_UNREACHABLE, BUTCHERY_TOO_FAR -> Trouble.REACH;
            case BUTCHERY_PAUSED, MINE_PAUSED, MINE_DUG_OUT -> Trouble.PAUSED;
            case STORAGE_FULL, PACK_FULL -> Trouble.FULL;
            case UNHAPPY -> Trouble.LOW;
            default -> null;
        };
    }

    /** Whether this reason is trouble the villager asks the player for help with. */
    static boolean isTrouble(WorkReason reason) {
        return troubleOf(reason) != null;
    }

    /**
     * The villager's own words about it, then the ask (what, and where); {@code streak} = pages in a row it has
     * had this trouble. Null when the reason is not trouble.
     */
    @Nullable
    String trouble(WorkReason reason, int streak) {
        Trouble kind = troubleOf(reason);
        if (kind == null) return null;
        Lean lean = switch (kind) {
            case TOOL, SUPPLY, PLACE, REACH, PAUSED, FULL -> work != Lean.PLAIN ? work : people;
            default -> main;
        };
        String feel = v(lean, DiaryMoreWords.trouble(kind));
        String still = streak >= 3 ? one(DiaryMoreWords.stillDays(streak)) + " "
                : streak == 2 ? one(DiaryMoreWords.stillAgain()) + " " : "";
        return still + feel + " " + DiaryMoreWords.ask(reason);
    }

    /** Just the ask, for the right page's step line. */
    static String askFor(WorkReason reason) {
        return DiaryMoreWords.ask(reason);
    }

    /** A food's or item's name as written in a sentence: lower case in English ("some bread"). */
    static String foodName(net.minecraft.world.item.Item item) {
        String name = item.getDescription().getString();
        String language = net.minecraft.client.Minecraft.getInstance().getLanguageManager().getSelected();
        return language.startsWith("en") ? name.toLowerCase(java.util.Locale.ROOT) : name;
    }

    // ---------------------------------------------------------------------
    // Feelings, the day's work, the bedtime thought
    // ---------------------------------------------------------------------

    /** A new memory ({@code FELT topic}), or null for one the diary leaves out (other lines already say it). */
    @Nullable
    String felt(String topic) {
        if (topic.equals("SCHOOL_DAY") && job == Profession.TEACHER) return one(DiaryMoreWords.feltSchoolTeacher());
        DiaryWords.W words = DiaryMoreWords.felt(topic);
        if (words == null) return null;
        Lean lean = switch (topic) {
            case "WORK_DONE" -> work;
            case "CARED_FOR", "LONELY", "CROWDED", "MAYOR_VISIT", "TRADED" -> people;
            default -> main;
        };
        return v(lean, words);
    }

    /** The day's haul passed a good amount of one thing. */
    String haul(String item, int count) {
        return v(work, DiaryMoreWords.haul(count, item));
    }

    /** What the day held, for the bedtime thought: the strongest moment wins. */
    enum Moment { NONE, RAID_WON, RAID_LOST, LOSS, BIRTH, STARVING, NO_BED, BIG_HAUL, GOOD_THING }

    /**
     * Its last thought at bedtime, from the day's strongest moment, else a friend it talked with ({@code friend},
     * round 15), else how it felt ({@code FEEL}); round 20: most nights its own sign-off after it.
     */
    String bedtime(Moment moment, String feel, String lostName, @Nullable String friend) {
        String thought = switch (moment) {
            case RAID_WON -> one(DiaryMoreWords.nightRaidWon());
            case RAID_LOST -> one(DiaryMoreWords.nightRaidLost());
            case LOSS -> one(DiaryMoreWords.nightLoss(lostName));
            case BIRTH -> one(DiaryMoreWords.nightBirth());
            case STARVING -> v(main, DiaryMoreWords.nightHungry());
            case NO_BED -> one(DiaryMoreWords.nightNoBed());
            case BIG_HAUL -> v(work, DiaryMoreWords.nightHaul());
            case GOOD_THING, NONE -> friend != null && !feel.equals("LOW") && !feel.equals("HUNGRY")
                    ? v(people, DiaryMoreWords.nightFriend(friend)) : feelWords(feel);
        };
        boolean sad = moment == Moment.RAID_LOST || moment == Moment.LOSS;
        if (!sad && roll(3) != 0) {
            String bye = fixed(DiaryMoreWords.bye(), 3L);
            if (!bye.isEmpty()) thought = thought + " " + bye;
        }
        return thought;
    }

    private String feelWords(String feel) {
        return switch (feel) {
            case "HUNGRY" -> one(DiaryMoreWords.feelHungry());
            case "LOW" -> v(main, DiaryMoreWords.feelLow());
            case "GOOD" -> v(main, DiaryMoreWords.feelGood());
            default -> v(main, DiaryMoreWords.feelOk());
        };
    }

    /** A short title for the page from the day's strongest moment and what else it held; null for an ordinary day. */
    @Nullable
    String title(Moment moment, boolean storm, boolean rain, boolean lonely, boolean metSomeone, boolean trouble,
                 long workedHours) {
        String block = switch (moment) {
            case RAID_WON, RAID_LOST -> DiaryMoreWords.titleRaid();
            case LOSS -> DiaryMoreWords.titleLoss();
            case BIRTH -> DiaryMoreWords.titleBirth();
            case STARVING -> DiaryMoreWords.titleHungry();
            case NO_BED -> DiaryMoreWords.titleNoBed();
            default -> null;
        };
        if (block == null && storm) block = DiaryMoreWords.titleStorm();
        if (block == null && trouble) block = DiaryMoreWords.titleTrouble();
        if (block == null && moment == Moment.BIG_HAUL) block = DiaryMoreWords.titleHaul();
        if (block == null && lonely) block = DiaryMoreWords.titleLonely();
        if (block == null && rain) block = DiaryMoreWords.titleRain();
        if (block == null && metSomeone) block = DiaryMoreWords.titleMet();
        if (block == null && moment == Moment.GOOD_THING) block = DiaryMoreWords.titleGood();
        if (block == null && workedHours >= 8) block = DiaryMoreWords.titleWork();
        if (block == null) return null;
        List<String> options = order(day, lines(block));
        return options.isEmpty() ? null : options.get(0);
    }
}
