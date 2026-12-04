package com.alex.test.ui.screen;

import com.alex.test.Tr;
import com.alex.test.village.brain.WorkReason;

import javax.annotation.Nullable;

/**
 * The diary's words for trouble, feelings, bedtime, page titles, short endings (round 15), the day's facts (round 19)
 * and each villager's habits (round 20); docs/features/village-life/2026-12-04-diary-polish.plan.md. Same rules as
 * {@link DiaryWords}: one key a line, one wording a line of the text. The asks ({@link #ask}) are one exact line per
 * reason: they say what to do and where, so never give them several wordings.
 */
final class DiaryMoreWords {

    private DiaryMoreWords() {}

    // ---------------------------------------------------------------------
    // Trouble: the feeling (the ask follows it)
    // ---------------------------------------------------------------------

    static String stillDays(int streak) {
        return Tr.s("screen.dynamicvillages.diary.w.still.days",
                "Day %1$s of this.\n%1$s days now.\nThat's %1$s days in a row.\n%1$s days and counting.\nStill going, %1$s days on.\nThis is day %1$s.", streak);
    }

    static String stillAgain() {
        return Tr.s("screen.dynamicvillages.diary.w.still.again",
                "Still not sorted.\nStill the same trouble.\nThis again.\nSame as yesterday.\nNothing's changed.\nStill stuck on this.");
    }

    static DiaryWords.W trouble(DiaryVoice.Trouble kind) {
        return switch (kind) {
            case TOOL -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.t.tool",
                    "I'm missing a tool.\nCan't work without the right tool.\nNo tool, no work.\nI need a tool for this.\nMy hands alone won't do it.\nWithout a tool I'm stuck.\nLooked everywhere for a tool. Nothing.\nThe right tool would fix everything.\nCan't do my job with bare hands."),
                    Tr.s("screen.dynamicvillages.diary.w.t.tool.hard",
                            "I could be working right now, but I'm missing a tool!\nItching to work, but no tool!\nAll this work waiting and no tool to do it.\nIt drives me mad: work to do and no tool.\nEvery hour without a tool is an hour wasted."),
                    Tr.s("screen.dynamicvillages.diary.w.t.tool.easy",
                            "No tool, so I took it easy.\nNo tool today. Not the worst thing.\nCan't work without a tool. Time for a nap?\nNo tool. I'll wait in the shade.\nNo tool. Well, the clouds are nice."),
                    Tr.s("screen.dynamicvillages.diary.w.t.tool.chatty",
                            "Asked everyone for the tool I need. No luck!\nTold the whole village I need a tool.\nNobody has a spare tool. I asked!\nI've asked half the village for a tool!"),
                    Tr.s("screen.dynamicvillages.diary.w.t.tool.quiet",
                            "I didn't want to bother anyone, but I'm missing a tool.\nI hate to ask, but I need a tool.\nKept quiet about it, but I have no tool.\nI won't make a fuss, but I need a tool."),
                    Tr.s("screen.dynamicvillages.diary.w.t.tool.quick",
                            "I'd be done by now with the right tool.\nSo much to do, and no tool to do it fast.\nNo tool. Wasting time."),
                    Tr.s("screen.dynamicvillages.diary.w.t.tool.steady",
                            "Waiting for the right tool. I can wait.\nNo tool yet. I'll be patient.\nNo tool. It'll come."),
                    null);
            case SUPPLY -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.t.supply",
                    "Ran out of what I need.\nNothing left to work with.\nMy supplies ran dry.\nOut of supplies.\nThe shelves are bare.\nNot a scrap left to work with.\nNothing to work with today.\nSupplies ran out."),
                    Tr.s("screen.dynamicvillages.diary.w.t.supply.hard",
                            "Ready to work, but nothing to work with!\nOut of supplies, and I hate sitting still.\nI could do so much with a few supplies.\nNo supplies. Hands idle. I hate it."),
                    Tr.s("screen.dynamicvillages.diary.w.t.supply.easy",
                            "Ran out of supplies. Oh well.\nOut of supplies. A little break, then.\nNothing to work with. I'll put my feet up."),
                    Tr.s("screen.dynamicvillages.diary.w.t.supply.chatty",
                            "Told everyone we're out of supplies!\nAsked around for supplies. Nobody has any!\nEveryone knows: I'm out of supplies!"),
                    Tr.s("screen.dynamicvillages.diary.w.t.supply.quiet",
                            "Out of supplies. I kept quiet about it, but...\nI didn't want to make a fuss, but I'm out of supplies.\nOut of supplies. I'll just wait."),
                    Tr.s("screen.dynamicvillages.diary.w.t.supply.quick",
                            "Ran through my supplies already.\nUsed up everything already!\nOut already. Too fast."),
                    Tr.s("screen.dynamicvillages.diary.w.t.supply.steady",
                            "Out of supplies. I'll wait.\nNothing to work with. I'll wait it out.\nOut of supplies. No rush."),
                    null);
            case FOOD -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.t.food",
                    "There's nothing to eat.\nThe storage has no food.\nLooked for food. Found none.\nNo food anywhere.\nEmpty chests, empty stomach.\nNot a crumb in storage.\nThe chests are empty of food.\nSearched every chest. No food."),
                    Tr.s("screen.dynamicvillages.diary.w.t.food.hard",
                            "Kept working on an empty stomach.\nHungry, but I kept at it.\nWorking hungry is hard work.\nHungry hands make slow work."),
                    Tr.s("screen.dynamicvillages.diary.w.t.food.easy",
                            "My stomach won't stop growling.\nCan't relax on an empty stomach.\nNo food. Not even a snack."),
                    Tr.s("screen.dynamicvillages.diary.w.t.food.chatty",
                            "Everyone's talking about it: no food!\nNobody can talk about anything but food.\nAll anyone says: where's the food?\nAsked everyone for food. No luck!"),
                    Tr.s("screen.dynamicvillages.diary.w.t.food.quiet",
                            "I didn't say anything, but I'm so hungry.\nHungry. I didn't want to complain.\nI kept my hunger to myself."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.t.food.child",
                            "I'm hungry and there's no food.\nWhere's all the food?\nMy tummy keeps rumbling."));
            case STARVE -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.t.starve",
                    "I'm starving. I feel weak.\nSo hungry it hurts.\nI can barely stand, I'm so hungry.\nStarving. Everything's a blur.\nI need food. Badly."),
                    Tr.s("screen.dynamicvillages.diary.w.t.starve.hard",
                            "Too weak to work. I'm starving.\nTried to work, but I'm too hungry.\nMy arms won't lift the tools, I'm so hungry."),
                    null,
                    Tr.s("screen.dynamicvillages.diary.w.t.starve.chatty",
                            "I can't even talk, I'm so hungry.\nToo hungry to chat.\nNo words left. Just hunger."),
                    Tr.s("screen.dynamicvillages.diary.w.t.starve.quiet",
                            "I'm starving. I can't keep quiet about it any more.\nStarving. I have to say something.\nI never complain, but I'm starving."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.t.starve.child",
                            "My tummy hurts. I'm so hungry.\nI'm so hungry I could cry.\nI really need food."));
            case BED -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.t.bed",
                    "Still no bed of my own.\nNo bed to go home to.\nNowhere to sleep again.\nNo bed. The ground again tonight.\nEvery house is full. No bed for me.\nNo bed waiting for me tonight.\nStill sleeping rough."),
                    Tr.s("screen.dynamicvillages.diary.w.t.bed.hard",
                            "No bed again. I'll be stiff at work tomorrow.\nNo bed. Hard to work well like this.\nA worker needs a bed."),
                    Tr.s("screen.dynamicvillages.diary.w.t.bed.easy",
                            "No bed, but the stars are nice.\nNo bed. The ground's not so bad.\nNo bed. I'll find a soft patch of grass.\nNo bed. Found a soft spot anyway."),
                    Tr.s("screen.dynamicvillages.diary.w.t.bed.chatty",
                            "Everyone has a bed but me!\nAsked around. No spare beds anywhere!\nI told everyone I've got no bed."),
                    Tr.s("screen.dynamicvillages.diary.w.t.bed.quiet",
                            "No bed again. I didn't want to complain.\nNo bed. I didn't make a fuss.\nNo bed. I'll manage."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.t.bed.child",
                            "I don't have a bed.\nI want my own bed.\nWhere do I sleep?"));
            case PLACE -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.t.place",
                    "I have nowhere to do my job.\nNo place to work.\nNowhere to work today.\nThere's no spot for my work.\nI need a place to work.\nNo workplace for me yet.\nNowhere to set up."),
                    Tr.s("screen.dynamicvillages.diary.w.t.place.hard",
                            "Ready to work, but there's nowhere to do it!\nI want to work! But where?\nAll ready and nowhere to work."),
                    Tr.s("screen.dynamicvillages.diary.w.t.place.easy",
                            "Nowhere to work, so I wandered about.\nNo workplace. More free time, I suppose.\nNowhere to work. Oh well."),
                    Tr.s("screen.dynamicvillages.diary.w.t.place.chatty",
                            "Asked around. Nobody knows where I should work.\nEveryone asks what I do. I have nowhere to do it!\nTold everyone I need a workplace."),
                    Tr.s("screen.dynamicvillages.diary.w.t.place.quiet",
                            "Nowhere to work. I'll wait quietly.\nNo place to work. I didn't want to bother anyone.\nNo workplace. I'll keep waiting."),
                    null, null, null);
            case REACH -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.t.reach",
                    "I can't get to where I need to go.\nSomething's in my way.\nCan't find a way through.\nThe way to my work is blocked.\nWalked in circles. Couldn't get there.\nCan't get through, try as I might.\nSomething blocks the way."),
                    Tr.s("screen.dynamicvillages.diary.w.t.reach.hard",
                            "Tried every way. I just can't get there!\nSomething's blocking me, and I've got work to do!\nI'd climb a wall if I could.\nI keep walking into the same wall!"),
                    Tr.s("screen.dynamicvillages.diary.w.t.reach.easy",
                            "Couldn't get there. Maybe later.\nCan't get there. Oh well, I'll rest.\nBlocked. I'll sit a while."),
                    Tr.s("screen.dynamicvillages.diary.w.t.reach.chatty",
                            "Asked for directions. Still can't get there!\nTold everyone I'm stuck. Nobody knows the way!\nEveryone's heard: I can't get through."),
                    Tr.s("screen.dynamicvillages.diary.w.t.reach.quiet",
                            "I can't get there. I'll keep trying.\nSomething's in the way. I'll keep trying, quietly.\nStill blocked. I'll try again.\nBlocked again. I'll keep at it."),
                    Tr.s("screen.dynamicvillages.diary.w.t.reach.quick",
                            "Can't get through! So slow!\nBlocked. Again.\nNo way through. Annoying."),
                    Tr.s("screen.dynamicvillages.diary.w.t.reach.steady",
                            "Can't get there yet. I'll find a way.\nBlocked for now. Patience."),
                    null);
            case PAUSED -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.t.paused",
                    "My work is on hold.\nWork's been paused.\nNothing to do till work starts again.\nMy job's stopped for now."),
                    Tr.s("screen.dynamicvillages.diary.w.t.paused.hard",
                            "My work is on hold, and I hate standing still.\nPaused again! I want to get going.\nOn hold. I'm itching to start."),
                    Tr.s("screen.dynamicvillages.diary.w.t.paused.easy",
                            "Work's on hold. A little rest, then.\nPaused. Fine by me.\nOn hold. More time for naps."),
                    Tr.s("screen.dynamicvillages.diary.w.t.paused.chatty",
                            "Work's on hold. Plenty of time to chat!\nPaused! Time to catch up with friends."),
                    Tr.s("screen.dynamicvillages.diary.w.t.paused.quiet",
                            "Work's on hold. A quiet day.\nPaused. I don't mind the quiet."),
                    null, null, null);
            case FULL -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.t.full",
                    "No room to put my things.\nStorage is full.\nNowhere to put my work.\nEvery chest is full.\nMy arms are full and the chests are too.\nStorage is stuffed full.\nNowhere left to put things."),
                    Tr.s("screen.dynamicvillages.diary.w.t.full.hard",
                            "My arms are full and there's nowhere to put it all!\nSo much work done, and nowhere to put it!\nAll that work, and no room for it."),
                    Tr.s("screen.dynamicvillages.diary.w.t.full.easy",
                            "No room in storage. I'll hang on to it.\nFull storage. I'll hold on to it a while."),
                    Tr.s("screen.dynamicvillages.diary.w.t.full.chatty",
                            "Told everyone: the storage is full!\nAsked around for space. Everything's full!"),
                    Tr.s("screen.dynamicvillages.diary.w.t.full.quiet",
                            "No room anywhere. I'll carry it for now.\nStorage is full. I didn't want to complain."),
                    null, null, null);
            case LOW -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.t.low",
                    "I feel low today.\nNot a good day for me.\nEverything feels heavy today.\nI'm not myself today.\nA grey sort of day inside."),
                    Tr.s("screen.dynamicvillages.diary.w.t.low.hard",
                            "Feeling low. Hard to keep going.\nFeeling down, but I kept working."),
                    Tr.s("screen.dynamicvillages.diary.w.t.low.easy",
                            "Feeling low. Even resting doesn't help.\nFeeling down. A nap didn't help."),
                    Tr.s("screen.dynamicvillages.diary.w.t.low.chatty",
                            "Feeling low. Nobody to cheer me up.\nFeeling down. I could use a good talk."),
                    Tr.s("screen.dynamicvillages.diary.w.t.low.quiet",
                            "Feeling low. I kept it to myself.\nA gloomy day. I kept to myself."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.t.low.child",
                            "I'm sad today.\nI don't feel happy today.\nI want a hug."));
        };
    }

    /** What it asks for, plainly: what, and where. Matches the reason's fix on the villager screen. One wording each. */
    static String ask(WorkReason reason) {
        return switch (reason) {
            case NEEDS_AXE -> Tr.s("screen.dynamicvillages.diary.ask.axe", "Could someone put an axe in storage?");
            case NEEDS_PICKAXE -> Tr.s("screen.dynamicvillages.diary.ask.pickaxe", "Could someone put a pickaxe in storage?");
            case NEEDS_HOE -> Tr.s("screen.dynamicvillages.diary.ask.hoe", "Could someone put a hoe in storage?");
            case NEEDS_SHOVEL -> Tr.s("screen.dynamicvillages.diary.ask.shovel", "Could someone put a shovel in storage?");
            case NEEDS_SHEARS -> Tr.s("screen.dynamicvillages.diary.ask.shears", "Could someone put shears in storage?");
            case NEEDS_BUCKET -> Tr.s("screen.dynamicvillages.diary.ask.bucket", "Could someone put an empty bucket in storage?");
            case NEEDS_SWORD -> Tr.s("screen.dynamicvillages.diary.ask.sword", "Could someone put a sword in storage?");
            case NEEDS_LEAD -> Tr.s("screen.dynamicvillages.diary.ask.lead", "Could someone put a lead in storage?");
            case WEAK_AXE -> Tr.s("screen.dynamicvillages.diary.ask.weak_axe", "The big trees need an iron axe or better. One in storage, please.");
            case WEAK_AXE_SWITCHED_OFF -> Tr.s("screen.dynamicvillages.diary.ask.weak_axe_off", "Could someone let me use a better axe on my Settings page?");
            case NEEDS_SEEDS -> Tr.s("screen.dynamicvillages.diary.ask.seeds", "Some seeds in storage, please.");
            case NEEDS_BONE_MEAL -> Tr.s("screen.dynamicvillages.diary.ask.bone_meal", "Some bone meal or bones in storage, please.");
            case NO_INGREDIENTS -> Tr.s("screen.dynamicvillages.diary.ask.ingredients", "Some wheat, meat, potatoes or carrots in storage, please.");
            case NEEDS_ANIMAL_FEED -> Tr.s("screen.dynamicvillages.diary.ask.feed", "Some wheat, seeds or carrots in storage for the animals, please.");
            case NEEDS_BOOKS -> Tr.s("screen.dynamicvillages.diary.ask.books", "Some books in storage, please, or paper and leather.");
            case NEEDS_LAPIS -> Tr.s("screen.dynamicvillages.diary.ask.lapis", "Some lapis in storage, please.");
            case NO_FOOD -> Tr.s("screen.dynamicvillages.diary.ask.food", "Please, we need food in storage!");
            case STARVING -> Tr.s("screen.dynamicvillages.diary.ask.starving", "Please put food in storage, right away!");
            case FOOD_UNREACHABLE -> Tr.s("screen.dynamicvillages.diary.ask.food_reach", "There's food, but I can't reach the chests. Please clear the way!");
            case NO_BED -> Tr.s("screen.dynamicvillages.diary.ask.bed", "A free bed in a house would mean a lot.");
            case NO_WORKPLACE -> Tr.s("screen.dynamicvillages.diary.ask.workplace", "Please build my workplace, with its token by the door.");
            case NO_RANCH -> Tr.s("screen.dynamicvillages.diary.ask.ranch", "Please build a pen with a Ranch token on it.");
            case NO_BUTCHERY -> Tr.s("screen.dynamicvillages.diary.ask.butchery", "Please build me a room with a Butchery token by its door.");
            case NO_CHOPPING_BLOCK -> Tr.s("screen.dynamicvillages.diary.ask.chopping_block", "The Butchery needs a chopping block. Please place one.");
            case NO_ENCHANTING_TABLE -> Tr.s("screen.dynamicvillages.diary.ask.enchanting_table", "Please put an enchanting table in the library.");
            case NO_FREE_LECTERN -> Tr.s("screen.dynamicvillages.diary.ask.lectern", "Please put one more lectern in a school room.");
            case NEEDS_BOOKSHELVES -> Tr.s("screen.dynamicvillages.diary.ask.bookshelves", "More bookshelves around my table would help.");
            case NO_FARMLAND -> Tr.s("screen.dynamicvillages.diary.ask.farmland", "Please till some dirt next to water in the village.");
            case WORK_UNREACHABLE -> Tr.s("screen.dynamicvillages.diary.ask.work_reach", "Please check the way to my work: a wall, water, a fence or a missing door?");
            case BUTCHERY_TOO_FAR -> Tr.s("screen.dynamicvillages.diary.ask.butchery_far", "Please build the Butchery closer to the pens.");
            case BUTCHERY_PAUSED -> Tr.s("screen.dynamicvillages.diary.ask.butchery_paused", "Please fix the Butchery room, then press Try again now on its token.");
            case MINE_PAUSED -> Tr.s("screen.dynamicvillages.diary.ask.mine_paused", "Please press Resume this mine on its token.");
            case MINE_DUG_OUT -> Tr.s("screen.dynamicvillages.diary.ask.mine_dug_out", "Please make my mine bigger, or set up a new one.");
            case STORAGE_FULL -> Tr.s("screen.dynamicvillages.diary.ask.storage_full", "Please add chests to a storage room, or empty one.");
            case PACK_FULL -> Tr.s("screen.dynamicvillages.diary.ask.pack_full", "My pack is too full for what I make. Could you take a look?");
            case UNHAPPY -> Tr.s("screen.dynamicvillages.diary.ask.unhappy", "Good food, my own bed, some free time or friends would cheer me up.");
            default -> "";
        };
    }

    // ---------------------------------------------------------------------
    // Feelings (FELT topics)
    // ---------------------------------------------------------------------

    static String feltSchoolTeacher() {
        return Tr.s("screen.dynamicvillages.diary.w.f.school.teacher",
                "Taught my class today.\nThe children learned well today.\nA good lesson today.\nThe little ones listened well.\nTaught them something new today.");
    }

    /** A new memory's words, or null for a topic the diary leaves out. */
    @Nullable
    static DiaryWords.W felt(String topic) {
        return switch (topic) {
            case "RAIN" -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.f.rain",
                    "It started to rain.\nRain came in.\nThe rain started.\nGrey skies and rain.\nThe first drops of rain fell.\nRain, pattering down.\nClouds rolled in. Rain.\nThe sky opened up.\nA soft rain began.\nRain again."),
                    Tr.s("screen.dynamicvillages.diary.w.f.rain.hard", "Rain started. Kept working.\nRain. Doesn't stop me."),
                    Tr.s("screen.dynamicvillages.diary.w.f.rain.easy", "Rain on the roof. Lovely sound.\nRain! A good excuse to slow down."),
                    Tr.s("screen.dynamicvillages.diary.w.f.rain.chatty", "Rain! Everyone ran for cover.\nRain! We all huddled under a roof."),
                    Tr.s("screen.dynamicvillages.diary.w.f.rain.quiet", "Rain. Good weather for staying in.\nThe rain made everything quiet."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.rain.child", "Rain! Puddles!\nSplashed in the puddles!\nI caught raindrops on my tongue!"));
            case "STORM" -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.f.storm",
                    "A storm rolled in.\nThunder! A storm's here.\nA big storm started.\nLightning lit up the sky.\nThe wind howled. A storm.\nDark clouds and thunder.\nThe storm shook the windows."),
                    Tr.s("screen.dynamicvillages.diary.w.f.storm.hard", "Storm or not, there's work to do.\nA storm. Worked through it."),
                    Tr.s("screen.dynamicvillages.diary.w.f.storm.easy", "Waited out the storm indoors.\nA storm. Perfect for staying in."),
                    Tr.s("screen.dynamicvillages.diary.w.f.storm.chatty", "That thunder! Everyone jumped.\nWhat a storm! We all talked about it."),
                    Tr.s("screen.dynamicvillages.diary.w.f.storm.quiet", "Stayed in through the storm.\nA storm. I kept my head down."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.storm.child", "The thunder was so loud!\nI hid from the thunder.\nI counted the seconds after the lightning!"));
            case "WORK_DONE" -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.f.work_done",
                    "Got a lot done today.\nA good day's work.\nWork's done for today.\nEverything I meant to do, done.\nA full day's work behind me.\nThat's the work done.\nFinished everything for today.\nGood work, if I say so myself.\nAll the day's work is done."),
                    Tr.s("screen.dynamicvillages.diary.w.f.work_done.hard", "A good day's work. That's how I like it.\nDid everything and more.\nWorked hard. Proud of it."),
                    Tr.s("screen.dynamicvillages.diary.w.f.work_done.easy", "Got my work done. Time to relax.\nWork's done. Now, rest.\nDone! Feet up."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.work_done.quick", "Done already!\nAll done. Fast.\nFinished early."),
                    Tr.s("screen.dynamicvillages.diary.w.f.work_done.steady", "Slow and steady, and it's all done.\nAll done, bit by bit."),
                    null);
            case "SKILL_UP" -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.f.skill",
                    "Getting better at my job.\nI'm getting the hang of this.\nGot a little better today.\nLearned a new trick today.\nMy hands know the work better now.\nI'm improving. I can feel it.\nGetting good at this.\nEach day a little better."),
                    Tr.s("screen.dynamicvillages.diary.w.f.skill.hard", "All that work is paying off. I'm getting better!\nPractice, practice. It's working."),
                    Tr.s("screen.dynamicvillages.diary.w.f.skill.easy", "Getting better without even trying. Nice."),
                    Tr.s("screen.dynamicvillages.diary.w.f.skill.chatty", "Told everyone I'm getting better at my job!\nI'm improving! I told everyone."),
                    null,
                    Tr.s("screen.dynamicvillages.diary.w.f.skill.quick", "Getting quicker at this.\nFaster every day."),
                    Tr.s("screen.dynamicvillages.diary.w.f.skill.steady", "Practice pays. I'm getting better.\nBit by bit, I'm getting good."),
                    Tr.s("screen.dynamicvillages.diary.w.f.skill.child", "I learned something new!\nI'm getting so smart!"));
            case "GOOD_MEAL" -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.f.good_meal",
                    "That hit the spot.\nA good meal.\nThat was tasty.\nVery nice.\nDelicious.\nJust what I needed.\nThat was a fine meal.\nLovely and filling."),
                    null,
                    Tr.s("screen.dynamicvillages.diary.w.f.good_meal.easy", "A proper meal. Bliss.\nSo good. I could nap now."),
                    null, null, null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.good_meal.child", "Yummy!\nSo good!"));
            case "FAVOURITE_MEAL" -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.f.favourite",
                    "My favourite! What a treat.\nMy favourite food!\nThe best food there is.\nMy favourite. Made my day.\nOh, my favourite!\nMy favourite! Lucky me."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.favourite.chatty", "My favourite food! I told everyone.\nMy favourite! Everyone heard about it."),
                    Tr.s("screen.dynamicvillages.diary.w.f.favourite.quiet", "My favourite. Savoured every bite.\nMy favourite, enjoyed in peace."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.favourite.child", "My favourite!!\nMy most favourite food ever!"));
            case "BORING_FOOD" -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.f.boring",
                    "The same food again. I'm getting tired of it.\nThis again...\nSame as yesterday.\nI could do with something different.\nAgain? Really?\nSame food. Again. And again."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.boring.chatty", "The same food again! Everyone's tired of it.\nSame food again! I said so, loudly."),
                    Tr.s("screen.dynamicvillages.diary.w.f.boring.quiet", "Same food again. I won't complain... much.\nThe same again. Fine."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.boring.child", "Not this again...\nI want something else!"));
            case "SPOILED_FOOD" -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.f.spoiled",
                    "It was spoiled. Yuck.\nThat tasted off.\nUgh, that was bad.\nShouldn't have eaten that.\nMy stomach didn't like that."),
                    null, null, null, null, null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.spoiled.child", "Yuck! It was bad.\nEw! Gross!"));
            case "CARED_FOR" -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.f.cared",
                    "Someone looked after me today. That was kind.\nGot looked after. I feel better.\nSomeone helped me feel better.\nKindness today. It helped.\nSomeone was kind to me today."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.cared.chatty", "Someone looked after me today. I said thank you twice!\nGot looked after! I told everyone how kind it was."),
                    Tr.s("screen.dynamicvillages.diary.w.f.cared.quiet", "Someone looked after me. I didn't ask, but I'm glad.\nA bit of care today. It meant a lot."),
                    null, null, null);
            case "LONELY" -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.f.lonely",
                    "Lonely today. Nobody to talk to.\nA lonely day.\nI missed having someone to talk to.\nNobody came by.\nToo quiet today. Lonely.\nNobody to share the day with."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.lonely.chatty", "Nobody to talk to all day. That's the worst.\nNot a single chat today. Awful."),
                    Tr.s("screen.dynamicvillages.diary.w.f.lonely.quiet", "Alone all day. Even I missed some company.\nToo alone, even for me."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.lonely.child", "Nobody wanted to play.\nI played alone today."));
            case "CROWDED" -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.f.crowded",
                    "Too many people in here.\nSo crowded!\nNo room to move.\nElbows everywhere.\nPacked in tight today."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.crowded.chatty", "So many people! Fun, but cramped.\nPacked in like fish! Lots to talk about, though."),
                    Tr.s("screen.dynamicvillages.diary.w.f.crowded.quiet", "Too crowded. I need some space.\nToo many people. I wanted to hide."),
                    null, null, null);
            case "MAYOR_VISIT" -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.f.mayor",
                    "The Mayor came by.\nSaw the Mayor today.\nThe Mayor stopped by.\nThe Mayor checked on us.\nThe Mayor came round today."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.mayor.chatty", "The Mayor came by! We had a good talk.\nThe Mayor! I told them everything."),
                    Tr.s("screen.dynamicvillages.diary.w.f.mayor.quiet", "The Mayor came by. I nodded politely.\nThe Mayor visited. I kept it short."),
                    null, null, null);
            case "TRADED" -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.f.traded",
                    "Did some trading today.\nTraded a few things.\nMade a trade today.\nSwapped a few things."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.traded.chatty", "Did some trading. Good haggling!\nA trade, and a good chat with it."),
                    null, null, null, null);
            case "SCHOOL_DAY" -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.f.school",
                    "A day at school.\nSchool today."),
                    null, null, null, null, null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.school.child",
                            "School today. I learned a lot!\nSchool! The teacher was nice.\nWe learned about numbers today!\nSchool was fun today."));
            case "DANGER" -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.f.danger",
                    "That was close. I'm still shaking.\nDanger came too close today.\nA scary moment today.\nMy heart's still racing."),
                    Tr.s("screen.dynamicvillages.diary.w.f.danger.hard", "Danger came close. I stood my ground."),
                    Tr.s("screen.dynamicvillages.diary.w.f.danger.easy", "Too much excitement for one day."),
                    Tr.s("screen.dynamicvillages.diary.w.f.danger.chatty", "Did you see that?! So scary.\nWhat a fright! Everyone's talking about it."),
                    Tr.s("screen.dynamicvillages.diary.w.f.danger.quiet", "That scared me. I hid."),
                    null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.danger.child", "I was so scared!\nThere was a monster!"));
            case "INJURY" -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.f.injury",
                    "Got hurt today. It still aches.\nI got hurt. Ow.\nHurt myself today.\nOuch. That'll bruise."),
                    Tr.s("screen.dynamicvillages.diary.w.f.injury.hard", "Got hurt, but I'll be fine.\nA scratch. Back to work."),
                    null, null, null, null, null,
                    Tr.s("screen.dynamicvillages.diary.w.f.injury.child", "I got hurt. Ouch.\nI scraped my knee."));
            case "MISERY" -> new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.f.misery",
                    "A miserable day.\nEverything went wrong today.\nA rotten day, all round.\nNothing went right."),
                    null, null, null, null, null, null, null);
            default -> null;
        };
    }

    /** The day's haul passed a good amount of one thing. */
    static DiaryWords.W haul(int count, String item) {
        return new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.haul",
                "A good haul today: %1$s %2$s.\nPut away %1$s %2$s. Not bad.\n%1$s %2$s in storage today.\nBrought in %1$s %2$s.\nA fine haul: %1$s %2$s.\n%1$s %2$s stacked in storage.\nBrought home %1$s %2$s.\nA pile of %1$s %2$s in storage.\n%1$s %2$s. A good day's take.", count, item),
                Tr.s("screen.dynamicvillages.diary.w.haul.hard", "Put away %1$s %2$s today. Good work.\n%1$s %2$s in storage. Proud of that.\n%1$s %2$s. I'll beat that tomorrow.", count, item),
                Tr.s("screen.dynamicvillages.diary.w.haul.easy", "%1$s %2$s put away. Not bad at all.\n%1$s %2$s, and I didn't even rush.", count, item),
                Tr.s("screen.dynamicvillages.diary.w.haul.chatty", "%1$s %2$s! I'll tell everyone.\nBrought in %1$s %2$s! Wait till they hear.", count, item),
                Tr.s("screen.dynamicvillages.diary.w.haul.quiet", "%1$s %2$s put away, quietly.\n%1$s %2$s. Nobody saw, but I know.", count, item),
                Tr.s("screen.dynamicvillages.diary.w.haul.quick", "%1$s %2$s already. Fast!\n%1$s %2$s. Quick work.", count, item),
                Tr.s("screen.dynamicvillages.diary.w.haul.steady", "%1$s %2$s, bit by bit.\n%1$s %2$s, one at a time.", count, item),
                null);
    }

    // ---------------------------------------------------------------------
    // Bedtime thoughts
    // ---------------------------------------------------------------------

    static String nightRaidWon() {
        return Tr.s("screen.dynamicvillages.diary.w.night.raid_won",
                "The raiders are gone. I can breathe.\nWe beat the raiders. Proud of us.\nSafe again. We won.\nThe raid is over, and we're still here.\nWe stood together and won.");
    }

    static String nightRaidLost() {
        return Tr.s("screen.dynamicvillages.diary.w.night.raid_lost",
                "We lost to the raiders. I can't sleep.\nThe raiders won. I keep thinking about it.\nA dark day. The raiders beat us.\nI can still hear the horns.\nWe lost today. It hurts.");
    }

    static String nightLoss(String name) {
        return Tr.s("screen.dynamicvillages.diary.w.night.loss",
                "I keep thinking about %1$s.\nI'll miss %1$s.\nThe village feels empty without %1$s.\nGoodnight, %1$s, wherever you are.\nI wish %1$s were still here.", name);
    }

    static String nightBirth() {
        return Tr.s("screen.dynamicvillages.diary.w.night.birth",
                "A new baby in the village. A good day.\nA baby! The village is growing.\nA little one joined us today.\nThe village got a bit bigger today.\nA baby! Everyone's smiling.");
    }

    static DiaryWords.W nightHungry() {
        return new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.night.hungry",
                "Hungry again. Someone should fill the storage.\nWent to bed hungry. Again.\nHard to sleep on an empty stomach.\nMy stomach's keeping me awake.\nAnother hungry night."),
                null, null, null, null, null, null,
                Tr.s("screen.dynamicvillages.diary.w.night.hungry.child", "I'm still hungry.\nMy tummy's grumbling.\nI dreamed about cake."));
    }

    static String nightNoBed() {
        return Tr.s("screen.dynamicvillages.diary.w.night.no_bed",
                "Another night without a bed.\nNo bed again. Maybe tomorrow.\nThe ground again tonight.\nI'd love a bed of my own.\nStars for a roof again.");
    }

    static DiaryWords.W nightHaul() {
        return new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.night.haul",
                "Long day, but a good one.\nTired, but it was worth it.\nA busy day. A good one.\nMy arms ache. Good.\nI did a lot today."),
                Tr.s("screen.dynamicvillages.diary.w.night.haul.hard", "Worked hard today. Proud of it.\nA big day's work. More tomorrow."),
                Tr.s("screen.dynamicvillages.diary.w.night.haul.easy", "Did more than I meant to. Time to rest.\nSo much work! I need a long sleep."),
                null, null, null, null, null);
    }

    static DiaryWords.W nightFriend(String friend) {
        return new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.night.friend",
                "Good talk with %1$s today.\nGlad I saw %1$s today.\n%1$s made my day.\nThinking about what %1$s said.\nTime with %1$s. That was nice.\nI'm glad %1$s is around.", friend),
                null, null,
                Tr.s("screen.dynamicvillages.diary.w.night.friend.chatty", "Talking with %1$s was the best part of today!\nCan't wait to see %1$s again!", friend),
                Tr.s("screen.dynamicvillages.diary.w.night.friend.quiet", "A good chat with %1$s. That was enough.\n%1$s is good company.", friend),
                null, null,
                Tr.s("screen.dynamicvillages.diary.w.night.friend.child", "Playing with %1$s was the best!\n%1$s is my best friend!", friend));
    }

    static String feelHungry() {
        return Tr.s("screen.dynamicvillages.diary.w.feel.hungry",
                "Went to bed hungry.\nMy stomach's growling as I fall asleep.\nHungry. Tomorrow I eat first.\nToo hungry to sleep well.\nI'll dream of bread tonight.");
    }

    static DiaryWords.W feelLow() {
        return new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.feel.low",
                "A rough day. Tomorrow will be better.\nNot my best day.\nA hard day. Glad it's done.\nOne of those days.\nTomorrow's a fresh start.\nNot a day I'll miss."),
                Tr.s("screen.dynamicvillages.diary.w.feel.low.hard", "A rough day. I'll do better tomorrow."),
                Tr.s("screen.dynamicvillages.diary.w.feel.low.easy", "A rough day. Best to sleep it off."),
                Tr.s("screen.dynamicvillages.diary.w.feel.low.chatty", "A rough day. I need a good talk tomorrow."),
                Tr.s("screen.dynamicvillages.diary.w.feel.low.quiet", "A rough day. Glad it's over."),
                null, null,
                Tr.s("screen.dynamicvillages.diary.w.feel.low.child", "I didn't like today."));
    }

    static DiaryWords.W feelGood() {
        return new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.feel.good",
                "A good day.\nA fine day, all in all.\nA nice day. I'm happy.\nToday was kind to me.\nA good one. More like this, please.\nToday was a good one."),
                Tr.s("screen.dynamicvillages.diary.w.feel.good.hard", "Good, honest work today.\nA day well spent."),
                Tr.s("screen.dynamicvillages.diary.w.feel.good.easy", "A nice, easy day.\nA lovely, lazy day."),
                Tr.s("screen.dynamicvillages.diary.w.feel.good.chatty", "A good day with good people.\nGood day, good friends."),
                Tr.s("screen.dynamicvillages.diary.w.feel.good.quiet", "A good, quiet day.\nPeaceful and good."),
                Tr.s("screen.dynamicvillages.diary.w.feel.good.quick", "Good day. Fast day."),
                Tr.s("screen.dynamicvillages.diary.w.feel.good.steady", "Slow day. Good day."),
                Tr.s("screen.dynamicvillages.diary.w.feel.good.child", "Best day ever!\nToday was so fun!"));
    }

    static DiaryWords.W feelOk() {
        return new DiaryWords.W(Tr.s("screen.dynamicvillages.diary.w.feel.ok",
                "An ordinary day.\nNothing special today.\nA plain sort of day.\nJust another day.\nNot bad, not great.\nA day like any other."),
                Tr.s("screen.dynamicvillages.diary.w.feel.ok.hard", "Could have done more.\nDecent. Tomorrow, more."),
                Tr.s("screen.dynamicvillages.diary.w.feel.ok.easy", "Nothing special. That's fine.\nA calm day. Fine by me."),
                Tr.s("screen.dynamicvillages.diary.w.feel.ok.chatty", "Not much going on today.\nQuiet day. Not enough news."),
                null, null,
                Tr.s("screen.dynamicvillages.diary.w.feel.ok.steady", "Another day. That's fine.\nSteady as ever."),
                null);
    }

    // ---------------------------------------------------------------------
    // Page titles
    // ---------------------------------------------------------------------

    static String titleRaid() { return Tr.s("screen.dynamicvillages.diary.w.title.raid", "Raid day\nThe day of the raid\nA day of fighting"); }
    static String titleLoss() { return Tr.s("screen.dynamicvillages.diary.w.title.loss", "A sad day\nA day of loss\nA heavy day"); }
    static String titleBirth() { return Tr.s("screen.dynamicvillages.diary.w.title.birth", "A happy day\nA day of new life\nA joyful day"); }
    static String titleHungry() { return Tr.s("screen.dynamicvillages.diary.w.title.hungry", "A hungry day\nAn empty day\nA day without food"); }
    static String titleNoBed() { return Tr.s("screen.dynamicvillages.diary.w.title.no_bed", "Another night outside\nNo bed again\nA night under the stars"); }
    static String titleStorm() { return Tr.s("screen.dynamicvillages.diary.w.title.storm", "A stormy day\nThunder and rain\nA wild day"); }
    static String titleTrouble() { return Tr.s("screen.dynamicvillages.diary.w.title.trouble", "A hard day\nA frustrating day\nA day of trouble\nA tough day"); }
    static String titleHaul() { return Tr.s("screen.dynamicvillages.diary.w.title.haul", "A long day of work\nA busy day\nA productive day\nA big day's work"); }
    static String titleLonely() { return Tr.s("screen.dynamicvillages.diary.w.title.lonely", "A lonely day\nA quiet, lonely day\nA day on my own"); }
    static String titleRain() { return Tr.s("screen.dynamicvillages.diary.w.title.rain", "A rainy day\nA wet day\nA grey day\nA drizzly day"); }
    static String titleMet() { return Tr.s("screen.dynamicvillages.diary.w.title.met", "A day of new faces\nA day of hellos\nNew friends"); }
    static String titleGood() { return Tr.s("screen.dynamicvillages.diary.w.title.good", "A good day\nA bright day\nA lucky day\nA happy little day"); }
    static String titleWork() { return Tr.s("screen.dynamicvillages.diary.w.title.work", "A day of hard work\nA working day\nA full day\nBusy hands"); }

    // ---------------------------------------------------------------------
    // Round 15: short endings in a lean or a mood
    // ---------------------------------------------------------------------

    @Nullable
    static String leanEnd(DiaryVoice.Lean lean, DiaryVoice.Topic topic) {
        return switch (lean) {
            case HARD -> switch (topic) {
                case WORK -> Tr.s("screen.dynamicvillages.diary.w.end.hard.work", "Tomorrow, more.\nNo slacking.\nWork's good for you.\nThere's always more to do.\nGood, solid work.");
                case REST -> Tr.s("screen.dynamicvillages.diary.w.end.hard.rest", "Not too long, though.\nThen straight back to it.\nShort and sweet.");
                case FOOD -> Tr.s("screen.dynamicvillages.diary.w.end.hard.food", "Fuel for work.\nNow, back to it.\nEnough to keep going.");
                case PEOPLE -> Tr.s("screen.dynamicvillages.diary.w.end.hard.people", "Then back to work.\nNice, but work's waiting.");
                case NIGHT -> Tr.s("screen.dynamicvillages.diary.w.end.hard.night", "Early start tomorrow.\nRested for tomorrow's work.");
            };
            case EASY -> switch (topic) {
                case WORK -> Tr.s("screen.dynamicvillages.diary.w.end.easy.work", "Then a nap, maybe.\nNo rush.\nThe sun was nice, at least.\nI'll get there.\nGently does it.");
                case REST -> Tr.s("screen.dynamicvillages.diary.w.end.easy.rest", "Bliss.\nI could do this all day.\nThe best part of the day.");
                case FOOD -> Tr.s("screen.dynamicvillages.diary.w.end.easy.food", "Delicious.\nI could eat that again.\nNap time next.");
                case PEOPLE -> Tr.s("screen.dynamicvillages.diary.w.end.easy.people", "Nice and easy.\nGood company, no rush.");
                case NIGHT -> Tr.s("screen.dynamicvillages.diary.w.end.easy.night", "Sleep, lovely sleep.\nThe pillow calls.");
            };
            case CHATTY -> switch (topic) {
                case WORK -> Tr.s("screen.dynamicvillages.diary.w.end.chatty.work", "Told everyone about it!\nSaid hello to everyone on the way!\nI'll tell them all later!");
                case REST -> Tr.s("screen.dynamicvillages.diary.w.end.chatty.rest", "Hoped someone would come by!\nAnyone around for a chat?");
                case FOOD -> Tr.s("screen.dynamicvillages.diary.w.end.chatty.food", "Told everyone how good it was!\nBetter with company!");
                case PEOPLE -> Tr.s("screen.dynamicvillages.diary.w.end.chatty.people", "I love a good chat!\nSo much to talk about!\nWe could have talked all day!");
                case NIGHT -> Tr.s("screen.dynamicvillages.diary.w.end.chatty.night", "So much to tell tomorrow!\nGoodnight, everyone!");
            };
            case QUIET -> switch (topic) {
                case WORK -> Tr.s("screen.dynamicvillages.diary.w.end.quiet.work", "Nice and quiet...\nNobody bothered me...\nJust me and the work...");
                case REST -> Tr.s("screen.dynamicvillages.diary.w.end.quiet.rest", "Peace, at last...\nSo still...");
                case FOOD -> Tr.s("screen.dynamicvillages.diary.w.end.quiet.food", "In peace...\nAlone, and fine...");
                case PEOPLE -> Tr.s("screen.dynamicvillages.diary.w.end.quiet.people", "That was enough talking...\nNow, some quiet...");
                case NIGHT -> Tr.s("screen.dynamicvillages.diary.w.end.quiet.night", "Quiet, finally...\nThe village sleeps...");
            };
            case QUICK -> switch (topic) {
                case WORK -> Tr.s("screen.dynamicvillages.diary.w.end.quick.work", "Done. Next.\nNo time to waste.\nOn to the next thing.");
                case REST -> Tr.s("screen.dynamicvillages.diary.w.end.quick.rest", "Short one.\nEnough rest.");
                case FOOD -> Tr.s("screen.dynamicvillages.diary.w.end.quick.food", "Gone in a flash.\nDone eating.");
                case PEOPLE -> Tr.s("screen.dynamicvillages.diary.w.end.quick.people", "Quick chat. Moving on.\nShort and sweet.");
                case NIGHT -> Tr.s("screen.dynamicvillages.diary.w.end.quick.night", "Out like a light.\nSleep. Fast.");
            };
            case STEADY -> switch (topic) {
                case WORK -> Tr.s("screen.dynamicvillages.diary.w.end.steady.work", "One thing at a time.\nSlow and sure.\nNo need to hurry.");
                case REST -> Tr.s("screen.dynamicvillages.diary.w.end.steady.rest", "Took my time.\nA calm moment.");
                case FOOD -> Tr.s("screen.dynamicvillages.diary.w.end.steady.food", "No need to hurry.\nEvery bite counted.");
                case PEOPLE -> Tr.s("screen.dynamicvillages.diary.w.end.steady.people", "Good to take time for people.\nA calm talk.");
                case NIGHT -> Tr.s("screen.dynamicvillages.diary.w.end.steady.night", "Slow day. Good day.\nAll in good order.");
            };
            case CHILD -> switch (topic) {
                case WORK -> Tr.s("screen.dynamicvillages.diary.w.end.child.work", "I learned stuff!\nThe teacher smiled at me!");
                case REST -> Tr.s("screen.dynamicvillages.diary.w.end.child.rest", "So fun!\nAgain tomorrow!");
                case FOOD -> Tr.s("screen.dynamicvillages.diary.w.end.child.food", "Yum!\nMore please!");
                case PEOPLE -> Tr.s("screen.dynamicvillages.diary.w.end.child.people", "We're friends now!\nBest day!");
                case NIGHT -> Tr.s("screen.dynamicvillages.diary.w.end.child.night", "Night night!\nSweet dreams, me!");
            };
            case PLAIN -> null;
        };
    }

    static String glumEnd(DiaryVoice.Topic topic) {
        return switch (topic) {
            case WORK -> Tr.s("screen.dynamicvillages.diary.w.end.glum.work", "Sigh.\nHard to care today.\nNot my day.");
            case REST -> Tr.s("screen.dynamicvillages.diary.w.end.glum.rest", "Didn't help much.\nStill feel heavy.");
            case FOOD -> Tr.s("screen.dynamicvillages.diary.w.end.glum.food", "Hard to enjoy it.\nTasted of nothing today.");
            case PEOPLE -> Tr.s("screen.dynamicvillages.diary.w.end.glum.people", "Didn't cheer me up much.\nI wasn't much company.");
            case NIGHT -> Tr.s("screen.dynamicvillages.diary.w.end.glum.night", "Long day.\nEnough of today.");
        };
    }

    static String brightEnd(DiaryVoice.Topic topic) {
        return switch (topic) {
            case WORK -> Tr.s("screen.dynamicvillages.diary.w.end.bright.work", "Feeling good!\nWhat a day!\nEverything's going right.");
            case REST -> Tr.s("screen.dynamicvillages.diary.w.end.bright.rest", "Feeling great.\nLife's good.");
            case FOOD -> Tr.s("screen.dynamicvillages.diary.w.end.bright.food", "Lovely!\nEven tastier today.");
            case PEOPLE -> Tr.s("screen.dynamicvillages.diary.w.end.bright.people", "That made my day!\nSuch good company.");
            case NIGHT -> Tr.s("screen.dynamicvillages.diary.w.end.bright.night", "A good one.\nSmiling as I fall asleep.");
        };
    }

    // ---------------------------------------------------------------------
    // Round 19: the day's facts, added after a line
    // ---------------------------------------------------------------------

    static String factHaul(int count, String item) {
        return Tr.s("screen.dynamicvillages.diary.w.fact.haul",
                "%1$s %2$s so far.\nThat's %1$s %2$s today.\n%1$s %2$s put away already.\nUp to %1$s %2$s now.", count, item);
    }

    static String factAfterMeal() {
        return Tr.s("screen.dynamicvillages.diary.w.fact.after_meal",
                "Full belly, back to it.\nFed and ready.\nThat meal helped.\nGood to have eaten first.");
    }

    static String factLateWork() {
        return Tr.s("screen.dynamicvillages.diary.w.fact.late_work",
                "Getting late, though.\nThe day's nearly done.\nNot long till evening.\nThe sun's getting low.");
    }

    static String factHomeLate() {
        return Tr.s("screen.dynamicvillages.diary.w.fact.home_late",
                "Worked till dark.\nHome after dark.\nLate home tonight.\nThe stars were out already.");
    }

    static String factLateNight() {
        return Tr.s("screen.dynamicvillages.diary.w.fact.late_night",
                "Late night.\nWay past bedtime.\nIt's very late.\nUp far too late.");
    }

    static String factUpEarly() {
        return Tr.s("screen.dynamicvillages.diary.w.fact.up_early",
                "Up before the sun.\nStill dark out.\nThe stars were still out.\nUp before the birds.");
    }

    static String factSleptIn() {
        return Tr.s("screen.dynamicvillages.diary.w.fact.slept_in",
                "Slept in a bit.\nLater than usual.\nOverslept a little.\nThe sun was well up.");
    }

    static String factMealCount(int meals) {
        return Tr.s("screen.dynamicvillages.diary.w.fact.meal_count",
                "That's meal number %1$s today.\n%1$s meals today. Hungry work.\nMeal number %1$s. Who's counting?\n%1$s meals so far today.", meals);
    }

    static String factLateLunch() {
        return Tr.s("screen.dynamicvillages.diary.w.fact.late_lunch",
                "A late lunch.\nFirst food all day!\nFinally, some food.\nAte late today.");
    }

    // ---------------------------------------------------------------------
    // Round 20: each villager's habits for life (one option kept per villager)
    // ---------------------------------------------------------------------

    /** A pet phrase it now and then adds. */
    static String pet() {
        return Tr.s("screen.dynamicvillages.diary.w.habit.pet",
                "Onwards.\nLovely stuff.\nSuch is life.\nRight then.\nNot bad, not bad.\nGood, good.\nOh well.\nFancy that.\nThere we are.\nAnd so it goes.\nMustn't grumble.\nSplendid.\nThat's that.\nWell, well.\nCan't complain.\nBless it.\nFair enough.\nOn we go.\nHow about that.\nAll good.");
    }

    /** A morning greeting some villagers write before waking. */
    static String hello() {
        return Tr.s("screen.dynamicvillages.diary.w.habit.hello",
                "Morning, diary.\nRight, a new day.\nHello again, diary.\nWell, here we go.\nGood morning, me.\nAnother page, then.\nUp we get.\nAh, morning.\nHello, sunshine.");
    }

    /** A bedtime sign-off after the last thought. */
    static String bye() {
        return Tr.s("screen.dynamicvillages.diary.w.habit.bye",
                "Night, diary.\nUntil tomorrow.\nSleep well, me.\nThat's all for today.\nMore tomorrow.\nGoodnight.\nTill the morning.\nRest now.\nEnough writing.\nSee you tomorrow, diary.\nThe end, for today.\nBedtime, diary.");
    }
}
