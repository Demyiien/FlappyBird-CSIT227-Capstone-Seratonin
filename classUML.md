```mermaid
classDiagram
namespace controller {
    class BirdInterface {
        <<interface>>
        + jump() boolean
        + updatePhysics(int) void
        + releaseJump() void
        + isFlying() boolean
        + isAlive() boolean
        + updateDeathFall(int) boolean
        + getIconAt(Point) ImageIcon
        + getIconAt(int, int) ImageIcon
        + setRotationAngle(double) void
        + getRotationAngle() double
        + setSprite(String) void
        + setDeadSprite(String) void
        + getRow() int
        + setRow(int) void
        + getCol() int
        + setCol(int) void
        + getPos() Point
        + setPos(Point) void
        + getStatus() Pipe.ObjectStatus
        + setStatus(Pipe.ObjectStatus) void
        + getName() String
        + getScore() int
        + setScore(int) void
        + getVelocity() double
        + setVelocity(double) void
        + getGravity() double
        + setGravity(double) void
    }

    class GObject {
        <<interface>>
        + die() void
    }

    class GameBackgroundObject {
        <<interface>>
        + loadScaledIcon(String, int) ImageIcon$
        + loadSplitScaledIcon(String, int, int, int) ImageIcon[][]$
        + getIconAt(int, int) ImageIcon
        + getCol() int
        + getWidth() int
    }
    
    class BirdType {
        <<enumeration>>
        COOL_AND_NORMAL
        LIYAHKEET
        TJPARROT
        SPARRHOW
        DAMIWREN
        ZHINTELLA
        JAY_SERATOWL
        JUSTIN_BIEBIRB
        + getBirdType(int) BirdType$
    }
    
    class BirdSpriteType {
        <<enumeration>>
        DEFAULT_SKIN
        JAY_SERATOWL
        JUSTIN_BIEBIRB
        + getBirdSprite(int) BirdSpriteType$
    }

    class BirdFactory {
        - BirdFactory()
        + create(BirdType, String, Point, int) BirdInterface$
    }

    class GameFacade {
        - playerName: String
        - selectedBirb: int
        - selectedSprite: int
        - game: Game
        - soundsLoaded: boolean
        - gameEnded: boolean

        + startSession() void
        + startSession(String) void
        + endSession(int) void
        + preloadSounds() void
    }

    class GameInstance {
        - SLDInstance: StartFrame$
        - GInstance: Game$
        - GameInstance()
        + getInstanceOfSLD() StartFrame$
        + getInstanceOfGame() Game$
        + getInstanceOfGame(String, int, int, GameFacade) Game$
        + clearGameInstance() void$
    }

    class GameTime {        
        - RANDOM: Random$
        - timer: Timer
        - ticks: long
        - nextPipe: int
        - nextBldg: int
        - nextCloud: int
        + GameTime(Game)
        + resetGameTime() void
        + start() void
        + isRunning() boolean
        + stop() void
        + reset() void
        + getSpeed(int) int
        + getMaximumWidth(int) int
    }

    class SoundManager {
        clips: Map<String, Clip>$
        + load(String, String) void$
        + play(String) void$
    }
}

GObject <|-- BirdInterface
BirdType <.. BirdFactory
BirdSpriteType <.. BirdFactory
StartFrame *-- GameInstance
CreditsDialog *.. StartFrame
Game *-- GameInstance
GameFacade <.. GameInstance
Game <.. GameTime
Scoreboard <.. GameTime
SoundManager <.. Game
SoundManager <.. GameTime
SoundManager <.. GameFacade
SoundManager <.. Bird

namespace controller.decorator {
    class BirdDecorator {
        <<abstract>>
        # bird: BirdInterface
    }

    class BirdGravityDecorator {
        - multiplier: double
        + BirdGravityDecorator(BirdInterface, double)
        + updatePhysics(int) void
    }
    
    class BirdVelocityDecorator {
        - multiplier: double
        + BirdVelocityDecorator(BirdInterface, double)
        + jump() boolean
    }

    class BirdSpriteDecorator {
        + BirdSpriteDecorator(BirdInterface, String, String)
    }
}

BirdInterface <|.. BirdDecorator
BirdInterface <.. BirdDecorator
BirdInterface <.. BirdGravityDecorator
BirdInterface <.. BirdVelocityDecorator
BirdInterface <.. BirdSpriteDecorator
BirdDecorator <|-- BirdGravityDecorator
BirdDecorator <|-- BirdVelocityDecorator
BirdDecorator <|-- BirdSpriteDecorator

namespace model {
    class Ground {
        - RANDOM: Random$
        - cachedCellSize: int$
        - assets: String[]$
        - icons: ArrayList<ImageIcon>$

        + Ground()
        - ensureSpritesLoaded(int) void$
        + getIconAt(int, int, int) ImageIcon$
        + getIconAt(int, int) ImageIcon
        + getCol() int
        + getWidth() int
    }

    class GroundObject {
        - RANDOM: Random$
        - cachedCellSize: int$
        - assets: String[]$
        - dimensions: int[][]$
        - icons: ArrayList<ImageIcon[][]>$
        - x, y, width, height: int
        - buildingIcon: ImageIcon[][]

        + GroundObject(int, int, int)
        - ensureSpritesLoaded(int) void$
        + getIconAt(int, int) ImageIcon
        + getCol() int
        + getWidth() int
    }

    class SkyObject {
        - RANDOM: Random$
        - cachedCellSize: int$
        - assets: String[]$
        - dimensions: int[][]$
        - icons: ArrayList<ImageIcon[][]>$
        - x, y, width, height: int
        - cloudIcon: ImageIcon[][]

        + SkyObject(int, int, int)
        - ensureSpritesLoaded(int) void$
        + getIconAt(int, int) ImageIcon
        + getCol() int
        + getWidth() int
    }

    class Bird {
        - DEFAULT_SPRITE: String  (static final)
        - pos: Point
        - name: String
        - score: int
        - isAlive: boolean
        - status: Pipe.ObjectStatus
        - velocity: double
        - gravity: double
        - JUMP_VELOCITY, DEFAULT_GRAVITY, MAX_FALL_VELOCITY: double$
        - JUMP_UP_ANGLE, MAX_FALL_ANGLE, FALL_ROTATE_THRESHOLD, FALL_ROTATE_BASE_SPEED, FALL_ROTATE_VEL_SCALE: double$
        - cellSize: int
        - canJump: boolean
        - baseBirdImage: BufferedImage
        - deadBirdImage: BufferedImage
        - rotationAngle: double
        - lastRenderedAngle: int
        - upperLeftIcon, upperRightIcon, lowerLeftIcon, lowerRightIcon: ImageIcon

        + Bird(String)
        + Bird(String, Point, int)
        - loadSprite(String) BufferedImage
        + setSprite(String) void
        + setDeadSprite(String) void
        - updateRotatedIcons(double) void
        + jump(): boolean
        + updatePhysics(int) void
        + updateDeathFall(int): boolean
        + setRotationAngle(double) void
        + getRotationAngle(): double
        + die() void
        + isFlying() boolean
        + releaseJump() void
        + getIconAt(Point) ImageIcon
        + getIconAt(int, int) ImageIcon
        + getStatus() Pipe.ObjectStatus
        + setStatus(Pipe.ObjectStatus) void
        + getRow() int
        + setRow(int) void
        + getCol() int
        + setCol(int) void
        + getPos() Point
        + setPos(Point) void
        + getName() String
        + getScore() int
        + setScore(int) void
        + isAlive() boolean
        + getVelocity() double
        + setVelocity(double) void
        + getGravity() double
        + setGravity(double) void
    }

    class Pipe {
        %% class ObjectStatus {
        %%     <<enumeration>>
        %%     OUT
        %%     IN
        %%     BETWEEN
        %% }
        + ObjectStatus: Enumeration$
        - RANDOM: Random$
        - cachedCellSize: int$
        - tipLeftIcon, tipCenterIcon, tipRightIcon, hoseLeftIcon, hoseCenterIcon, hoseRightIcon: ImageIcon$
        - pipeX, pipeY, width, height: int
        - pipeTopIcons, pipeBottomIcons: ImageIcon[]
        + Pipe(int, int, int)
        - ensureSpritesLoaded(int) void$
        - loadScaledIcon(String, int) ImageIcon$
        + getIconAt(int, int) ImageIcon
        + inPipe(double, double, int, int) ObjectStatus
        + getCol() int
        + getWidth() int
        + die() void
    }

    class Point {
        + x: double
        + y: double
        + Point()
        + Point(double, double)
    }

    class Scoreboard {
        - counter: int
        + getCounter(): int
        + increment(): void
        + add(int) void
        + reset() void
        + getScoreText() String
    }
}

Bird -- Pipe
Point <.. Bird
BirdInterface <|.. Bird
GObject <|.. Pipe
GameBackgroundObject <|.. Ground
GameBackgroundObject <|.. GroundObject
GameBackgroundObject <|.. SkyObject

namespace view {
    class Game {
        - gameTable: JTable
        - mainPanel: JPanel
        - mainScrollPane: JScrollPane
        - offset: Point
        - gameRows, tableRows, cols, cellSize: int
        - bird: BirdInterface
        - playerName: String
        - birdType: BirdType
        - birdSpriteType: BirdSpriteType
        - pipes: ArrayList<Pipe>
        - skyObjects: ArrayList<SkyObject>
        - groundObjects: ArrayList<GroundObject>
        - groundObjectOffset, skyObjectOffset: int
        - cameraPos: Point
        - scoreboard: Scoreboard
        - gameTime: GameTime
        - gameOverShown: boolean
        - facade: GameFacade
        - selectedBirb, selectedSprite: int
        - keyDispatcher: KeyEventDispatcher
        - RANDOM: Random$
        + Game()
        + Game(String, int, int, GameFacade)
        - loadScoreFont() void
        + initializeTable() void
        + initializeBackground() void
        + getMainPanel() JPanel
        + getGameTable() JTable
        + getBird() BirdInterface
        + getPipes() ArrayList<Pipe>
        + getRows() int
        + getCols() int
        + getCameraX() int
        + getCameraY() int
        + setCameraX(int) void
        + getCameraPos() Point
        + handleObjects() void
        + getGameTime() GameTime
        + getSelectedBirb() int
        + setPlayerName(String) void
        + stopGameLoop() void
        + cleanupAndDispose() void
        + onGameOver() void
        + resetGame(String) void
        - resetGame() void
        + addPipe() void
        + addGroundObject() void
        + addGroundObject(int) void
        + getGroundObjects() ArrayList<GroundObject>
        + addSkyObject() void
        + addSkyObject(int) void
        + getSkyObjects() ArrayList<SkyObject>
        + main(String[]) void
    }
    class StartFrame {
        - pnlMain, pnlStart, pnlLeaderboard: JPanel
        - tfName: JTextField
        - birb1rb: JRadioButton
        - birb2rb: JRadioButton
        - birb3rb: JRadioButton
        - birb4rb: JRadioButton
        - birb5rb: JRadioButton
        - birb6rb: JRadioButton
        - playButton: JButton
        - creditsButton: JButton
        - nameLabel, birbChoiceLabel, leaderboardLabel: JLabel
        - tblLeaderboard: JTable
        - rbBirbButtons: JRadioButton[]
        - BIRB_INFORMATION, SPECIAL_BIRBS: String[][]$
        - JAY_KEYWORDS, JUSTIN_KEYWORDS: String[]$
        - backgroundImage: Image
        - cachedBannerImg: BufferedImage
        - birbGroup: ButtonGroup
        - started: boolean
        - onPlayCallback: Runnable
        - LEADERBOARD_FILE: String$
        - maxEntries: int$
        - lastSelectedBirbName: String  (static)
        - selectedBirbSprite: int
        - BIRB_TABLE_ICONS: Map<String, ImageIcon>$

        + StartFrame()
        + getBirbName(int, int) String$
        + getSelectedBirbName() String
        - getBirbIconByName(String) ImageIcon$
        + getPlayerName() String
        + setPlayerName(String) void
        + getBestScore() int$
        + getBestScore(String) int$
        + getSelectedBirb() int
        + getSelectedBirbSprite(int) int
        + isStarted() boolean
        + setOnPlayCallback(Runnable) void
        + setVisible(boolean) void
        + showExitConfirmation(Window) void$
        - showThemedAlert(Window, String, String) void$
        - showThemedDialog(Window, String, String, String, Runnable, String, boolean) void$
        + writeScore(String, int) void$
        + writeScore(String, int, int, int) void$
        + writeScore(String, int, String) void$
        - readAllFromFile() List<String[]>$
        + loadTop10() void
        - setupBirbOption(JRadioButton, String, String) void
        - createBirbBadgeIcon(BufferedImage, boolean) Icon
        - fitRowsToViewport(JTable, JViewport) void$
        - loadCustomFont(String, float) Font$
        - loadScaledImage(String, int, int, Object) BufferedImage$
        + styleGoldRoundedButton(JButton, Font, Insets) void$
        - styleCreamCardPanel(JPanel, int) void
        + actionPerformed(ActionEvent) void
        - resolveSpecialBirb(String) int
        - earliestKeywordIndex(String, String[]) int
        - showSpecialBirbDialog(Window, String, String) void
        - createUIComponents() void
    }

    class CreditsDialog {
        - onBackToMenuCallback: Runnable

        + CreditsDialog()
        + setOnBackToMenuCallback(Runnable) void
    }

    class GameOverDialog {
        - onPlayCallback: Runnable
        - onBackToMenuCallback: Runnable

        + GameOverDialog(String, int, int, boolean)
        + setOnPlayCallback(Runnable) void
        + setOnBackToMenuCallback(Runnable) void
        - createPodiumIcon() Icon
    }

    class LeaderboardDialog {
        + LeaderboardDialog(Window)
    }
}

Game "1" *-- "*" Pipe
Game "1" *-- "*" GroundObject
Game "1" *-- "*" SkyObject
Game -- Point
Game -- Scoreboard
Game -- GameTime
Game *-- GameFacade
Game *-- BirdInterface
LeaderboardDialog -- GameOverDialog
GameFacade -- GameOverDialog
Game -- GameOverDialog
```
