## 📋 Sprint Backlog & Tickets

The development roadmap follows our implemented architectural design:
1. **Start & Game Over Frame System (`StartLeaderboardDialog`):** Unified `JFrame` supporting player name input with `0/12` character counter and validation, 6 selectable birbs with live stats preview, Top 10 leaderboard, and a Game Over view with rank-based medals, personal best + `NEW` badge, Play Again, Leaderboard popup, and Back to Menu.
2. **Modular OOP Architecture & Design Patterns:** Organized under `flapibirb.model`, `flapibirb.view`, `flapibirb.controller`, and `flapibirb.controller.decorator`, applying Singleton (`GameInstance`), Facade (`GameFacade`), and Decorator + Factory (`BirdInterface`, `BirdDecorator`, `BirdFactory`).
3. **Responsive Grid, Pipe Slicing & Scrolling Scenery:** Fixed `64x32` playfield centered inside a dynamically scaled `JTable`, with cached pipe slices (`assets/images/pipe/`), tiled ground (`Ground`), and scrolling scenery (`GroundObject`, `SkyObject`).
4. **Data Persistence & Audio:** Flat text leaderboard storage (`leaderboard.txt`) via `BufferedReader`/`BufferedWriter`, plus preloaded WAV audio clips in `SoundManager`.

### Ticket Summary Board

| Ticket ID   | Title | Module / Package | Priority | Status |
|:------------| :--- | :--- | :--- | :--- |
| **TICK-00** | Grid & Bird Renderer Baseline | `view` | High | ✅ Done (Josh) |
| **TICK-01** | Modular OOP Architecture Setup | `model`, `controller`, `view` | High | ✅ Done (TJ) |
| **TICK-02** | Bird Physics & Jump Mechanics | `model`, `controller` | High | ✅ Done (Josh, Dom) |
| **TICK-03** | Pipe Generation, Slicing & Leftward Movement | `model`, `view`, `controller` | High | ✅ Done (Dom, Liyah) |
| **TICK-04** | Collision Detection & Game Over Trigger | `controller`, `model`, `view` | High | ✅ Done (Dom, Liyah) |
| **TICK-05** | Unified Start / Game Over / Leaderboard / Bird Select UI | `view` | High | ✅ Done (Liyah, Dom, Josh) |
| **TICK-06** | Leaderboard File Handling & Persistence | `view` | High | ✅ Done (Liyah, Dom, Josh) |
| **TICK-07** | In-Game Scoreboard & HUD Integration | `model`, `view`, `controller` | Medium | ✅ Done (Trin, Dom, Josh) |
| **TICK-08** | Sound Effects & Audio Manager | `controller`, `assets/sounds` | Low | ✅ Done (Josh) |
| **TICK-09** | Singleton Pattern (`GameInstance`) | `controller` | High | ✅ Done (Liyah, Josh) |
| **TICK-10** | Facade Pattern (`GameFacade`) & Single Entrypoint | `controller`, `Main`, `view` | High | ✅ Done (Josh, Liyah) |
| **TICK-11** | Bird Decorator & Factory Pattern (6 Birbs) | `controller`, `decorator`, `model` | High | ✅ Done (Trin, Josh, Dom) |
| **TICK-12** | Responsive Grid Scaling & Dynamic Viewport | `view` | Medium | ✅ Done (Dom, Josh) |
| **TICK-13** | Scrolling Ground, Background Objects & Asset Organization | `controller`, `model`, `view`, `assets` | Medium | ✅ Done (Dom, Trin, Liyah) |
| **TICK-14** | Menu Keybinds & Mouse Click Jump Controls | `view` | Medium | ✅ Done (Josh) |

---

### Detailed Sprint Tickets

#### TICK-00: Grid & Bird Renderer Baseline
* **Author(s):** Josh
* **Package Target:** `flapibirb.view`
* **Description:** Build the cell-based Swing `JTable` playfield with 2x2 subdivided bird rendering and layered custom table cell painting.
* **Acceptance Criteria:**
  - [x] `JTable`-based `64x32` playfield grid rendered cleanly without cell spacing artifacts.
  - [x] 2x2 subdivided bird sprite rendering mapped to cell coordinates.
  - [x] Layered cell rendering order (`backgroundObjects` -> `Pipe` -> `Bird`).

#### TICK-01: Modular OOP Architecture Setup
* **Author(s):** TJ
* **Package Target:** `flapibirb.model`, `flapibirb.view`, `flapibirb.controller`
* **Description:** Refactor the standalone prototype screen into modular classes across `model`, `view`, and `controller` packages.
* **Acceptance Criteria:**
  - [x] Package structure created under `src/flapibirb/`.
  - [x] `Bird` model created (holds coordinates, velocity, rotation, alive state).
  - [x] `Pipe` model created (holds column position, gap bounds, dimensions).
  - [x] `Point`, `Scoreboard`, and `GameTime` created to separate geometry, score state, and loop timing.
  - [x] `Game` acts as the primary playfield View consuming model and controller state.

#### TICK-02: Bird Physics & Jump Mechanics
* **Author(s):** Josh, Dom
* **Package Target:** `flapibirb.model`, `flapibirb.controller`
* **Description:** Implement parabolic gravity, jump impulse, rotation tilt, and keyboard/mouse jump controls on the bird.
* **Acceptance Criteria:**
  - [x] Gravity updates the bird's vertical velocity and position on timer ticks.
  - [x] Pressing `SPACE`, `UP`, `W`, or **left mouse click** triggers upward jump impulse, with release anti-spam (`canJump`).
  - [x] Mid-air pause until player initiates the first jump (`gameTime.start()`).
  - [x] Smooth nose-up tilt (`JUMP_UP_ANGLE`) and progressive dive rotation via `Math.clamp`.
  - [x] Unrestricted upper flying with floor boundary at `rows - 2` and out-of-bounds death clamp (`pos.y = Math.max(pos.y, -2)`).

#### TICK-03: Pipe Slicing, Spawning & Leftward Scrolling
* **Author(s):** Dom, Liyah
* **Package Target:** `flapibirb.model`, `flapibirb.view`, `flapibirb.controller`
* **Description:** Slice and cache pipe sprites (`assets/images/pipe/pipe-tip-*.png` and `pipe-hose-*.png`) into cell icons and scroll pipes relative to the camera.
* **Acceptance Criteria:**
  - [x] Load, scale, and cache the 6-piece pipe slice sprites once per `cellSize`.
  - [x] Advance camera and bird columns every 7 ticks for continuous horizontal scrolling.
  - [x] Spawn new pipes with randomized widths (`2-4`), gap heights (`8-9`), and randomized spacing (`100-125` ticks).
  - [x] Automatically discard pipes once off-screen (`pipe.getCol() - getCameraX() <= -pipe.getWidth()`).

#### TICK-04: Collision Detection & Game Over Trigger
* **Author(s):** Dom, Liyah
* **Package Target:** `flapibirb.controller`, `flapibirb.model`, `flapibirb.view`
* **Description:** Detect when the 2x2 bird collides with any active pipe segment or floor boundary, animate the death fall, stop the loop, and show Game Over.
* **Acceptance Criteria:**
  - [x] Every-tick AABB overlap check (`Pipe.inPipe` returning `ObjectStatus.IN / BETWEEN / OUT`) against the 2x2 bird hitbox.
  - [x] Floor collision check at `rows - 2`.
  - [x] Triggers death knockback and `updateDeathFall` landing arc, stops `GameTime`, and invokes `Game.onGameOver()`.

#### TICK-05: Unified Start / Game Over / Leaderboard / Bird Select UI
* **Author(s):** Liyah, Dom, Josh
* **Package Target:** `flapibirb.view`
* **Description:** A unified Swing frame (`StartLeaderboardDialog` extending `JFrame`) used for Start menu, Bird Selection, Leaderboard viewing, and Game Over flow.
* **Acceptance Criteria:**
  - [x] **Start Mode:** Player name input with `0/12` character counter and character validation alert, 6 birb radio buttons (`birb1rb`-`birb6rb`) with live Species/Speed/Gravity stats preview, updated logo/window icon, and 4-column Top 10 leaderboard (`Rank`, `Birb` icon, `Name`, `Score`) with gold/silver/bronze rank colors.
  - [x] **Game Over Mode:** Always-on-top `setGameOverMode` displays rank-based medal (`gold`, `silver`, `bronze`, `no-medal`), current score, personal best + `NEW` badge, Play Again, Leaderboard popup, Back to Menu (`setOnNewGameCallback`), and exit confirmation (`showExitConfirmation`).
  - [x] **Keyboard Navigation:** Left/Right arrow keys cycle birbs and Enter triggers Play / Play Again.

#### TICK-06: Leaderboard File Handling & Persistence
* **Author(s):** Liyah, Dom, Josh
* **Package Target:** `flapibirb.view.StartLeaderboardDialog`
* **Description:** Save, load, rank, and query player high scores (including selected birb) using local flat-file storage (`leaderboard.txt`).
* **Acceptance Criteria:**
  - [x] Reads file using `BufferedReader` in `try-with-resources`, supporting `Player Name: ..., Score: ..., Birb: ...` as well as legacy `"Name: Score"` and comma-separated formats (`readAllFromFile`, `loadTop10`).
  - [x] Writes high scores and selected birb upon Game Over via `writeScore` using `BufferedWriter`, retaining each player's highest score sorted descending (capped at 100 entries).
  - [x] Provides `getBestScore` and `getRank` lookups for Game Over medals and `NEW` best badge detection.
  - [x] Auto-creates `leaderboard.txt` (gitignored) if missing.

#### TICK-07: In-Game Scoreboard & HUD Integration
* **Author(s):** Trin, Dom, Josh
* **Package Target:** `flapibirb.model`, `flapibirb.view`, `flapibirb.controller`
* **Description:** Track score per cleared pipe and render a retro-styled score HUD in front of all gameplay layers.
* **Acceptance Criteria:**
  - [x] `Scoreboard` model (`increment`, `add`, `reset`, `getScoreText`).
  - [x] Point scored when the bird passes safely through a pipe (`Pipe.ObjectStatus.BETWEEN` -> `OUT` in `GameTime`), playing `"point"` SFX.
  - [x] Retro `NumberFont.ttf` top-center score overlay rendered via `paintChildren` so it stays in front of all game sprites.

#### TICK-08: Sound Effects & Audio Manager
* **Author(s):** Josh
* **Package Target:** `flapibirb.controller.SoundManager`, `assets/sounds`
* **Description:** Load and play WAV sound effects with safe clip lifecycle management.
* **Acceptance Criteria:**
  - [x] `SoundManager.load` and `SoundManager.play` with clip map, cleanup on reload, and rewind-on-play.
  - [x] Sound effects for jump (`fly`), point scored (`point`), collision/death (`hit`, `die`), and birb selection (`select` / `assets/sounds/bird-select.wav`).

#### TICK-09: Singleton Pattern (`GameInstance`)
* **Author(s):** Liyah, Josh
* **Package Target:** `flapibirb.controller.GameInstance`
* **Description:** Centralize singleton window access for `StartLeaderboardDialog` and `Game`.
* **Acceptance Criteria:**
  - [x] Private `GameInstance()` constructor preventing direct instantiation.
  - [x] Lazy singletons via `getInstanceOfSLD()` and `getInstanceOfGame(...)`.
  - [x] `clearGameInstance()` support for resetting the active `Game` window when returning to the main menu.

#### TICK-10: Facade Pattern (`GameFacade`) & Single Entrypoint
* **Author(s):** Josh, Liyah
* **Package Target:** `flapibirb.controller.GameFacade`, `Main`, `flapibirb.view`
* **Description:** Encapsulate startup, audio preloading, dialog callbacks, session end, score saving, and replay/menu transitions behind `GameFacade`.
* **Acceptance Criteria:**
  - [x] `Main.main()` delegates solely to `GameFacade.startSession()`.
  - [x] `startSession(...)` preloads `SoundManager` clips, validates name and birb selection (`1-6`), and opens `Game` via `GameInstance`.
  - [x] `endSession(int)` stops `GameTime`, ensures death SFX, saves the final score, and wires Game Over callbacks for Play Again (`resetGame`) and Back to Menu (`clearGameInstance` + `startSession`).

#### TICK-11: Bird Decorator & Factory Pattern (6 Birbs)
* **Author(s):** Trin, Josh, Dom
* **Package Target:** `flapibirb.controller`, `flapibirb.controller.decorator`, `flapibirb.model`
* **Description:** Refactor `Bird` into a concrete `BirdInterface` implementation wrapped dynamically with speed, gravity, and sprite decorators via `BirdFactory` for all 6 selectable birbs.
* **Acceptance Criteria:**
  - [x] `BirdInterface` extending `GObject` and concrete `Bird` supporting `setSprite(String)` and `boolean jump()`.
  - [x] `BirdDecorator` base class with `BirdGravityDecorator`, `BirdVelocityDecorator`, and `BirdSpriteDecorator`.
  - [x] `BirdType` enum (`JAY_SERATOWL`, `LIYAHKEET`, `TJPARROT`, `SPARRHOW`, `DAMIWREN`, `ZHINTELLA`) and `BirdFactory.create(...)` mapping choices `1-6` to tuned playable attributes and all 6 custom sprites (`seratowl.png`, `liyahkeet.png`, `tjParrot.png`, `sparrhow.png`, `damiwren.png`, `zhitella.png`).
  - [x] Centralized `BIRB_INFORMATION` definitions and removed redundant font/bird definitions.
  - [x] Integrated into `Game` and `GameTime` while preserving `dev` death physics, unclamped rows, and sound effects.

#### TICK-12: Responsive Grid Scaling & Dynamic Viewport
* **Author(s):** Dom, Josh
* **Package Target:** `flapibirb.view.Game`
* **Description:** Scale cell sizes and `JTable` dimensions to fit usable screen bounds while preserving a centered `64x32` playable area.
* **Acceptance Criteria:**
  - [x] Compute `cellSize` (clamped `8-24`), `cols`, `tableRows`, and `cameraPos` offsets from `GraphicsEnvironment.getMaximumWindowBounds()`.
  - [x] Keep gameplay logic (`getRows() == gameRows == 32`, pipes, collision, and spawners) locked to the exact `64x32` playfield.
  - [x] Hidden gridlines (`setShowGrid(false)`), removed obsolete `Game.form`, and centered `cameraPos` reset on replay.

#### TICK-13: Scrolling Ground, Background Objects & Asset Organization
* **Author(s):** Dom, Trin, Liyah
* **Package Target:** `flapibirb.controller`, `flapibirb.model`, `flapibirb.view`, `assets`
* **Description:** Add layered ground tiles and scrolling scenery (`GroundObject`, `SkyObject`), custom sprite/logo/icon assets, and organized `assets/` subdirectories with classpath/file fallbacks.
* **Acceptance Criteria:**
  - [x] `GameBackgroundObject` interface providing scaled single-cell and multi-cell sprite slicing helpers.
  - [x] `Ground` renders top/bottom tiles below `worldRow >= gameRows`; `GroundObject` and `SkyObject` spawn and despawn continuously in `GameTime`.
  - [x] Reorganized `assets/` into `fonts/`, `images/{birds,ground,ground_objects,medals,pipe,sky_objects}/`, and `sounds/` with resource stream fallbacks, updated logo sizing, and window icon.

#### TICK-14: Menu Keybinds & Mouse Click Jump Controls
* **Author(s):** Josh
* **Package Target:** `flapibirb.view`
* **Description:** Add keyboard navigation for birb selection/starting and left-click mouse jumping during gameplay without allowing accidental table cell editing.
* **Acceptance Criteria:**
  - [x] Left and Right arrow keys cycle through the 6 birbs (wrapping `1-6`) in `StartLeaderboardDialog`, updating stats and playing the select sound.
  - [x] Pressing `ENTER` starts the game (both from the name input field and birb selector) and triggers Play Again in Game Over mode.
  - [x] Left mouse click on `gameTable` or `mainPanel` in `Game` starts `gameTime` and triggers `bird.jump()` on press and `bird.releaseJump()` on release.
  - [x] Disabled `JTable` cell editing (`isCellEditable` returning `false`) so rapid clicking never opens a cell editor.
