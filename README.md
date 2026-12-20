# Ehxy's DonutSMP Mod 1.2.0 (source)

Original features (payments, popups, profit/streak/tax HUDs, HUD editor, sounds, secret menu) are the
decompiled originals, untouched except for wiring in the new keybinds/HUD/tick hooks.

## New in 1.1.0
* **Pick a Game** menu (key J) - laid out from your screenshot: 3 columns (11/10/10), 170x24 buttons,
  cyan glow frame, selected button = bright cyan fill with ">" arrow, hover animation, scales to any window.
  Game list is configurable (`giveawayExtraGames`, `giveawayHiddenGames` in the config JSON).
* **Giveaway panel** (key K, or click a game): paste a Twitch link -> Connect -> live chat shows in the
  panel and (optionally) on the HUD. Viewers type `!join <minecraft name>`. Set prize, join time (+30s),
  number of winners, Draw random / Reroll / click an entry to pick it / Set winner, Copy, Order?, Pay.
* **HUD** (key H toggles): join instructions + countdown + entry count, winner banner with spin, Twitch chat,
  optional Min/Max pay-limits box.
* **Settings** (button in the giveaway panel): theme (cyan/blue/purple/custom hex), menu scale, animations,
  particles, hover glow, sounds, chat lines, join rules.

## New in 1.2.0: the games run client-side
Every game in the menu now plays inside the mod, using the names of the people who joined. Nothing is sent to
the server and nobody else's game is touched. It is a show on your screen/stream, not real minigames.
* **Raffle, Spin the Wheel, NeeIsNee's Casino**: instant random draw with the name-roll animation (as in 1.1.0).
* **Knockout games** (Hide and Seek, Sumo, Glass Bridge, Spleef, Pass the Bomb, Zombie Apocalypse, ...): players
  are knocked out in waves with play-by-play lines until the last N remain.
* **Races** (UFO Space Race, Speedrun, Parkour, Boat Race, Horse Race, Elytra, Cart Race, Water Slide): every player
  advances at a random pace, with lead changes and finish order; the first N over the line win.
* **Brackets** (PvP Tournament, Chess Tournament): 1v1 rounds with byes.
* Custom games you add become a knockout game.
* **Equal odds**: every entrant has exactly the same chance in every game (tested, see below).
* The winner is decided the moment the game starts, so the play-by-play always matches who gets paid.
* Panel buttons: **Play game** (or Draw winner), **Reroll**, **Skip** (jump to the end), **Stop** (cancel, pays nobody).
* "Auto-play when joins close" (settings) starts the selected game automatically.
* The HUD shows the live play-by-play top right while a game runs, then the WINNER banner.
* Code: `com.donutpay.games` (pure Java: GameCatalog, GameSimulator, GameRunner) + `Giveaway.play()`.

## Honest limits
* The games are simulations. Who wins is random (equal odds), not skill, and other players on DonutSMP
  do not see or take part in them. Nothing is automated on the server.
* Twitch only, read-only, anonymous (cannot post). YouTube chat is not supported.
* `Order?` sends `/orders <name>` by default - that command is a GUESS; change `giveawayOrderCommand`.
* Pay uses `/pay <name> <amount>` through the normal command path (your confirm screen still applies).
* NOT built, NOT run in Minecraft (no access to Fabric/Mojang downloads here). What was tested, against stubs:
  - `tests/engine/EngineTest.java`: 1093 checks (31 games, lobby sizes 1-600, fairness over 60,000 runs per
    game type, runner skip/cancel, speed).
  - `tests/GiveawayGamesTest.java`: 576 checks (every menu game through Giveaway end to end, reroll, skip, stop,
    host override, auto-play, single entrant, 500 players).
  - `tests/GiveawayLogicTest.java`: the 1.1.0 Twitch/join checks still pass.
  The screens, HUD, keybinds, live Twitch connection and the Gradle build are untested. Expect some compile
  errors on first build; paste them back and they get fixed.
* Not done: HUD-editor drag support for the new HUD, keyboard navigation in the game menu, per-game custom screens.
* Gradle files hold placeholder versions: generate a Minecraft 26.3 project at fabricmc.net/develop/template (Java 25),
  copy `src/` over its `src/`, run `./gradlew build`.

Run the tests (Java 17+):
  engine:  javac -d out src/main/java/com/donutpay/games/*.java tests/engine/EngineTest.java && java -cp out EngineTest
  giveaway: see tests/README-tests.txt
