# TownTopia changelog

Newest update first. Each section can be pasted as the CurseForge changelog for that upload.

## Next update (after 0.1.4)

### New

**Villager Diary**
- The villager window has two tabs above it: Profile (the window as before) and Diary.
- The Diary is a book written in the villager's own words, one page per day, from waking up to going to bed.
  Turn the folded page corners to read earlier days.
- Each day is split into Morning, Afternoon, Evening and Night, with one entry per thing that happened.
  Hover an entry to see when it happened.
- It writes what it ate, who it talked with and who it met for the first time, its work and what it brought
  to storage, where it went in the evening and why ("The tavern, my usual."), village news it was there for
  (a death, a newcomer, the raid horn, a won raid, a finished building, a merchant arriving), and a last
  thought at bedtime.
- Every villager writes in its own voice, from its personality: hard workers, easygoing ones, chatty ones,
  quiet ones, quick ones, steady ones and children all word things differently.
- About 1,850 different wordings, shuffled per villager and per day, so the same villager does not repeat
  itself every day and neighbours in a big village rarely write the same line.
- Each villager has little habits of its own that stay with it: a pet phrase, a morning greeting, a bedtime
  sign-off, and how wordy it is.
- Lines mention what really happened that day: "Back to the trees. 14 oak logs so far.", "Third meal today.",
  "Slept in a bit.", "Worked till dark."
- The day's mood colours the words: glum after trouble, brighter after good news. Each page gets a short
  title, like "A rainy day", "Raid day" or "A day of new faces".
- When something is wrong, the villager says so in its own words and asks plainly for help, for example
  "Could someone put a hoe in storage?", with the item's picture. Hover it for the full fix.
- The right page shows Right now (what the villager is doing, or what is wrong and the step to fix it) and
  Tonight (work until when, evening plans, bedtime). Older pages show a short summary of that day and its haul.

**Villagers say why they aren't working**
- Next to the job in the villager window: why it isn't working right now. Grey = fine (for example
  "Others have it covered"), gold = waiting on you, red = something is broken. Hover for the exact fix.
- Every job has its own reasons, for example:
  - Farmer: No farmland, Needs seeds, Needs a hoe, Crops are growing, Can't reach work.
  - Miner: Needs a Mine, Needs a pickaxe, Mine is paused, Mine is dug out.
  - Cook: Needs a Kitchen, No ingredients, Shelves are stocked.
  - Blacksmith: Needs a Forge, Nothing to forge.
  - Lumberjack: Needs an axe, Storage is full. Guards, archers, mages: Off shift.
  - Shared: Needs an axe / pickaxe / hoe / shovel, Work is switched off, No workplace.
- When one item is missing, the reason names it with its icon ("Needed: Carrots").

**Logs tab for server operators**
- Operators get a third tab, Logs: a live "Now" line (job, activity, thought, food, mood, health, place)
  and the villager's last 300 log lines, with Refresh and Copy buttons. Other players never see it.

**Village border on/off switch**
- Mayor window > Settings > Performance > This computer has a new "Village border" row. Off hides the blue
  wall at village edges, for you only, straight away, and it stays off after a restart. On by default.

### Changed

**Tidier Mayor Overview**
- The top is one slim line: the owner and how old the village is, with Customise at its end. Hover it for the
  full founding date. The village name is no longer shown twice.
- The Villagers, Buildings, Land and Raids won cards sit four to a row, with the number big on top and its
  name under it. Villagers has a clearer icon.
- Lately now shows as many recent events as fit, down to the bottom of the window, instead of only three.

**Intelligence only comes from books and school**
- Villagers no longer get smarter just by working or chatting (that used to push everyone toward 50 on its
  own, even with no Library or School). Intelligence they already have is kept.
- The Library now teaches 0.5 to 0.6 Intelligence per evening visit (was at most 0.2).
- Everyone in the Library reads now: browsers look over a shelf or two and then read (in a chair, or standing
  at the shelf when every chair is taken); villagers who sit and watch open a book after 10 to 15 seconds.
- Children still learn at School, from homework and for school days missed while you were away.
- The Library join tip now says books are the only way to make villagers cleverer.

**Diary files**
- Villager diaries are saved inside each world (world/dynamicvillages/diaries/) instead of the game folder,
  stay under about 1 MB each, and are deleted after 14 days unused. The old villager-diaries folder in the
  game folder is cleaned up on start. Diary files are released when the server stops, so a world can be
  moved or deleted while the game runs.

### Fixed

- Farmers no longer start work, find nothing and wander off every 20 seconds when all the waiting work is
  taken by other farmers or out of reach (for example a fenced-off field). They check again once a minute
  and do other things in between.
- Lumberjacks no longer mistake a tree with a lantern, chain or hanging sign under a branch for something
  else: the decorated tree is left standing.
- The Butchery window's Checks line is now translated.
- With shaders (Iris) on, the village border no longer shows a stray copy in the wrong place.
