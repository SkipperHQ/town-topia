# TownTopia changelog

Newest update first. Each section can be pasted as the CurseForge changelog for that upload.

## 0.1.5

### New

**See what villagers are making**
- While a villager crafts, the item floats in a bubble above its crafting table, anvil, furnace, smoker or other
  station, and stays a few seconds after it is made.
- Blacksmith, Cook, Builder, Enchanter, the miner's torches, the archer's arrows and bows, tool crafting, bread
  and the farmer's composter.
- Only you see it. Turn it off with showCraftingBubbles in the client config.

**Works with other mods (all optional, TownTopia runs fine without them)**
- Map mods: villages show on Diorama, Xaero's Minimap and World Map, and JourneyMap: the village's land as an
  outline, a bell icon with the owner and how the village is doing on hover, icons for your buildings (who lives and
  works there), and villager job icons. Pins for raids, for a villager found with "Locate villager", and on starving
  villagers. You see your own villages and the ones you have walked into. Each part can be switched in the configs.
- Waystones: once a village's Town Hall is built, a waystone named after the village ("Village of Everton (Alex)")
  is placed next to its bell and unlocked for its owner, officers and friends. Waystones on a village's land are
  open to everyone but Hostile players; switch that off and the new "Use waystones" row on the Mayor's
  Land > Rights page decides instead.
- Jade, WTHIT and The One Probe: looking at a villager or nomad shows its job and level, health, what it is doing,
  trained jobs for nomads, and warnings (no bed, stuck). Looking at a building token in an item frame shows the
  building and whether it works, and why not. Every line can be switched on or off in the client config.

**Bad Omen raids need the village's permission**
- In a village someone owns, only players its new "Bring Bad Omen raids" row allows (Mayor > Land > Rights:
  Owner, Officers and Friends to start with) can start a Bad Omen raid there. Minecraft's own raid, started just
  outside the border, is stopped the same way.
- Anyone else keeps their Bad Omen and is told why. Villages nobody owns are unchanged.
- Server setting badOmenNeedsRight turns it off.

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
- The top is its own box: the village name, with the owner and how old the village is under it, and Customise
  beside them. Hover it for the full founding date.
- The Villagers, Buildings, Land and Raids won cards are one line each, two to a row: icon, name, and the number
  at the end. Villagers has a clearer icon.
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
- New buildings in a big village no longer fail as "too large" because the scan counted other buildings' floors.
- Generated villages get the full 19x19 chunk border, like villages founded by hand (was 13x13). Older generated
  villages grow on world load, only where that touches no other village.
- Miners use the village's stored torches before crafting new ones, and gravel or sand above a dug block no
  longer falls on them.
- Farmers replant the same crop that grew on each tile.
- Lumberjacks take a branch that rests on a bee nest, and put the apples they collect in storage instead of
  carrying them all as lunch.
- Ranch: an animal leaning on the fence counts on the side it stands, and ranch and range tokens find a gate up
  to two blocks from their post.
- A lead held by a villager never drops a lead item.
- Storage rooms no longer count containers on the floor above.
- Village names: an operator-set founding date shows the same day for every player, whatever their time zone;
  Customise always answers (it says when you are too far from the Mayor); a generated name never matches a
  custom "Village of X"; turning welcome lines off and on no longer greets everyone already inside a village.
- Big servers: the village names list and the villages sent to map mods go in parts, so they can't go over the
  packet size limit and kick players.
