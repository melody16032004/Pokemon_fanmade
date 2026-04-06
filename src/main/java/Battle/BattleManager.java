package Battle;

import Entity.Trainer;
import Pokemon.Pokemon;
import Pokemon.PokemonBase;
import Pokemon.Move;
import main.GamePanel;
import main.UIDebugger;
import utils.GameUtils;

import java.awt.*;
import java.util.LinkedList;
import java.util.Queue;

public class BattleManager {
    public GamePanel gp;

    // =========================================================
    // 1. CÁC THÀNH PHẦN CỐT LÕI (CORE COMPONENTS & HANDLERS)
    // =========================================================
    public BattleAssets assets;
    public BattleRenderer renderer;
    public UIDebugger uiDebugger;
    public BattleInputHandler inputHandler;
    public BattleUpdateHandler updateHandler;

    // =========================================================
    // 2. TRẠNG THÁI TRẬN ĐẤU & CHUYỂN CẢNH (BATTLE STATE & FLOW)
    // =========================================================
    public BattleState battleState = BattleState.INTRO;
    public BattleState nextState = BattleState.MAIN_MENU;

    public boolean isEncountering = false;
    public boolean inBattle = false;
    public int encounterCounter = 0;
    public float transitionAlpha = 0f;

    public boolean isExitingBattle = false;
    public int exitCounter = 0;

    public int battleAnimCounter = 0;
    public boolean battleAnimFinished = false;
    public boolean isBlackedOut = false;

    // =========================================================
    // 3. THỰC THỂ & CHỈ SỐ CƠ BẢN (COMBATANTS & CORE STATS)
    // =========================================================
    public Pokemon playerPokemon;
    public Trainer enemyTrainer;
    public Pokemon enemyPokemon;
    public boolean isTrainerBattle = false;

    public int targetPlayerHp;
    public int targetEnemyHp;
    public int targetExp;
    public int gainedExp = 45;
    public int gainedMoney = 150;

    // =========================================================
    // 4. ĐIỀU PHỐI LƯỢT ĐÁNH & MÔI TRƯỜNG (TURN LOGIC & WEATHER)
    // =========================================================
    public Move lockedPlayerMove = null;
    public Move lockedEnemyMove = null;
    public boolean isPlayerFirstThisTurn = true;
    public boolean hasProcessedEndTurn = false;
    public int endTurnStep = 0;

    // --- Môi trường chung (Global Weather) ---
    public Weather weather = Weather.NONE;
    public int weatherTurns = 0;

    // --- Bẫy trên sân (Entry Hazards) ---
    public int playerSpikes = 0;
    public int playerToxicSpikes = 0;
    public boolean playerStealthRock = false;

    public int enemySpikes = 0;
    public int enemyToxicSpikes = 0;
    public boolean enemyStealthRock = false;

    // =========================================================
    // 5. HIỆU ỨNG CHIẾN ĐẤU & SÁT THƯƠNG (COMBAT VFX & HIT STATES)
    // =========================================================
    // --- Hit & Faint (Trúng đòn & Ngất xỉu) ---
    public boolean isPlayerHit = false;
    public int playerHitCounter = 0;
    public boolean isEnemyHit = false;
    public int enemyHitCounter = 0;
    public boolean isPlayerFainting = false;
    public int playerFaintCounter = 0;
    public boolean isEnemyFainting = false;
    public int enemyFaintCounter = 0;
    public int pendingDamage = 0;
    public boolean pendingCrit = false;
    public int damageDisplayDelay = 0;
    public int currentMagnitudeLevel = 4;

    // --- Move Animation (Hoạt ảnh tung chiêu) ---
    public boolean isPlayingMoveAnim = false;
    public int activeMoveId = -1;
    public int queuedAnimId = -1;
    public int moveAnimFrame = 0;
    public int moveAnimCounter = 0;
    public boolean isPlayerAttackingAnim = true;
    public Pokemon pendingSwitchMon = null;
    // --- Biến dùng cho hiệu ứng thu hồi Pokemon (Withdraw) ---
    public boolean isWithdrawing = false;
    public int withdrawCounter = 0;
    public boolean isPlayerWithdrawing = false;

    // --- Multi-Hit Moves (Chiêu đánh nhiều hiệp) ---
    public int multiHitCount = 0;
    public int totalMultiHits = 0;
    public java.util.List<Integer> multiHitDamageList = new java.util.ArrayList<>();

    // =========================================================
    // 6. CÁC SỰ KIỆN ĐẶC BIỆT (SPECIAL EVENTS VFX)
    // =========================================================
    // --- Quăng bóng (Throwing) ---
    public int throwFrame = 0;
    public int throwCounter = 0;
    public boolean isPlayerPokemonOut = false;

    // --- Bắt thú (Catching) ---
    public boolean willCatch = false;
    public boolean isEnemyCaught = false;
    public boolean justCaughtThisBattle = false;
    public boolean isEnemyInBall = false;
    public int catchBallType = 0;
    public int catchTimer = 0;
    public int catchShakeCount = 0;
    public int catchMaxShakes = 3;
    public float catchBallX = 0, catchBallY = 0, catchBallAngle = 0f;
    public int catchBallFrame = 0;
    public float catchFlashAlpha = 0f, catchBallFade = 1f;
    public float catchStarYOffset = 0f, catchStarAlpha = 1f;

    // --- Ability Pop-ups (Thanh Đặc tính) ---
    public boolean isShowingPlayerAbility = false;
    public int pAbilityAnimCounter = 0;
    public String pAbilityName = "";
    public boolean isShowingEnemyAbility = false;
    public int eAbilityAnimCounter = 0;
    public String eAbilityName = "";

    // --- Status & Conditions VFX (Trạng thái) ---
    public boolean isShowingStatusVFX = false;
    public int statusAnimCounter = 0;
    public Pokemon statusTarget = null;

    // --- Tiến hóa & Lên cấp (Evolution & Level Up) ---
    public int levelUpBlinkCounter = 0;
    public boolean showLevelUpBlink = false;
    public int evolveAnimCounter = 0;
    public boolean hasEvolvedThisBattle = false;
    public boolean drawNewEvolveSprite = false;
    public float evolveWhiteScreenAlpha = 0f;
    public PokemonBase oldBaseForAnim = null;
    public PokemonBase newBaseForAnim = null;

    // --- Shiny Sparkles (Lấp lánh) ---
    public boolean showPlayerShinySparkle = false;
    public int playerShinyCounter = 0;
    public boolean showEnemyShinySparkle = false;
    public int enemyShinyCounter = 0;

    // =========================================================
    // 7. GIAO DIỆN & VĂN BẢN (UI, MENUS & DIALOG)
    // =========================================================
    // --- Hội thoại (Dialog) ---
    public boolean waitingForNextDialog = false;
    public String currentDialogText = "";
    public String wrappedDialogText = "";
    public int dialogCharIndex = 0;
    public int dialogCounter = 0;
    public final int DIALOG_SPEED = 1;

    // --- Menu Pointers (Con trỏ) ---
    public int pointerCol = 0, pointerRow = 0;
    public int oldPointerCol = 0, oldPointerRow = 0;
    public int pointerAnimCounter = 0, pointerBounceCounter = 0;
    public int currentDrawX = 0, currentDrawY = 0;
    public final int POINTER_ANIM_SPEED = 10;
    public final Rectangle[] pointerPositions = new Rectangle[] {
            new Rectangle(525, 532, 23, 34), new Rectangle(745, 532, 23, 34),
            new Rectangle(525, 595, 23, 34), new Rectangle(745, 595, 23, 34)
    };

    // --- Học chiêu mới (Learning Moves) ---
    public Queue<Integer> pendingMoves = new LinkedList<>();
    public BattleState stateAfterLearningMove = null;
    public Move currentLearningMove = null;
    public int selectedMoveToForget = -1;
    public Rectangle[] forgetMoveRects = new Rectangle[5];
    public Rectangle btnYesRect = new Rectangle(750, 320, 120, 50);
    public Rectangle btnNoRect = new Rectangle(750, 380, 120, 50);

    public Pokemon pendingTransformAttacker = null;
    public Pokemon pendingTransformTarget = null;
    public int revertAnimCounter = 0;

    public BattleManager(GamePanel gp) {
        this.gp = gp;
        uiDebugger = new UIDebugger(gp);
        uiDebugger.isActive = false;

        assets = new BattleAssets();
        renderer = new BattleRenderer(gp, this, assets);

        // [THÊM] Khởi tạo Handler
        inputHandler = new BattleInputHandler(this);
        updateHandler = new BattleUpdateHandler(this);
    }

    // Danh sách lưu các con số đang bay trên màn hình
    public java.util.ArrayList<DamagePopup> damagePopups = new java.util.ArrayList<>();

    // Hàm gọi số bay (Sếp có thể xài hàm này ở bất cứ đâu bị trừ/cộng máu)
    public void spawnDamageText(int damage, boolean isPlayerTarget, boolean isCrit, boolean isHeal) {
        // Tọa độ chuẩn của 2 phe (Sếp có thể tự tinh chỉnh X Y cho khớp)
        int cx = isPlayerTarget ? 230 : 700;
        int cy = isPlayerTarget ? 400 : 200;

        // Random lệch sang trái/phải một tí để đánh Multi-hit số không bị đè nát lên nhau
        cx += new java.util.Random().nextInt(60) - 30;
        cy += new java.util.Random().nextInt(20) - 10;

        damagePopups.add(new DamagePopup(cx, cy, damage, isCrit, isHeal));
    }

    public void setupWildBattle(Pokemon wildPokemon) {
        this.enemyTrainer = new Trainer(wildPokemon);
        this.enemyPokemon = this.enemyTrainer.party[0];

        // Bọc lót cho an toàn
        if (this.enemyPokemon == null) {
            gp.player.pendingEncounter = false;
            return;
        }

        this.isTrainerBattle = false;

        this.playerPokemon = gp.player.party.getFirstAlivePokemon();
        if (this.playerPokemon == null) {
            gp.player.pendingEncounter = false;
            return;
        }
        startEncounter();
    }

    public void setupTrainerBattle(Trainer npcTrainer) {
        this.enemyTrainer = npcTrainer;
        this.enemyPokemon = this.enemyTrainer.getFirstAlivePokemon();

        // =======================================================
        // [ĐÃ SỬA] NGĂN LỖI CRASH KHI TRAINER KHÔNG CÓ POKÉMON
        // Kịch bản: Bị kéo -> Đứng nghe gáy thoại -> Hủy vô trận
        // =======================================================
        if (this.enemyPokemon == null) {
            System.out.println("⚠️ LỖI DỮ LIỆU: Trainer [" + npcTrainer.name + "] không có Pokemon!");
            System.out.println(">>> Đã hủy bỏ vào Battle. Tự động đánh dấu Trainer là đã thua.");

            // Ép nó vào trạng thái "Đã đánh bại" để nó mất Icon Kiếm và Tầm nhìn đỏ,
            // lần sau sếp đi ngang qua nó sẽ không phiền sếp nữa!
            npcTrainer.isDefeated = true;

            if (gp.trainerM != null) {
                gp.trainerM.saveTrainersState(); // Lưu trạng thái "thua" vào ổ cứng luôn
            }

            return; // Thoát ngang, game sẽ tiếp tục ở chế độ đi bộ trên Map
        }
        // =======================================================

        this.isTrainerBattle = true;

        // =======================================================
        // [THÊM MỚI] TÌM ẢNH TRAINER TỪ NPC VÀ NẠP VÀO BỘ NHỚ
        // =======================================================
        String spritePath = "";
        if (gp.npcM != null) {
            for (Entity.NPC npc : gp.npcM.npcs) {
                if (npc.dialogId != null && npc.dialogId.equals(npcTrainer.trainerId)) {
                    spritePath = npc.battleSpritePath;
                    break;
                }
            }
        }
        assets.loadTrainerImage(spritePath); // Gửi đường dẫn qua kho tải ảnh
        // =======================================================

        this.playerPokemon = gp.player.party.getFirstAlivePokemon();
        if (this.playerPokemon == null) {
            gp.player.pendingEncounter = false;
            return;
        }
        startEncounter();
    }

    public void setDialog(String contextKey, Object... args) {
        if (assets.battleDialogs.containsKey(contextKey)) {
            currentDialogText = String.format(assets.battleDialogs.get(contextKey), args);
        } else {
            if (args.length == 0) currentDialogText = contextKey;
            else currentDialogText = String.format(contextKey, args);
        }
        wrappedDialogText = "";
        dialogCharIndex = 0;
        dialogCounter = 0;
    }

    public void startEncounter() {
        isEncountering = true;
        inBattle = false;
        encounterCounter = 0;
        transitionAlpha = 0f;
        battleAnimCounter = 0;
        battleAnimFinished = false;
        pointerCol = 0;
        pointerRow = 0;
        hasEvolvedThisBattle = false;
        isBlackedOut = false;
        weather = utils.GameConfig.getEnum("weather", Weather.class, Weather.NONE);
        weatherTurns = utils.GameConfig.getInt("weather_turns", 0);
        playerSpikes = 0;
        playerToxicSpikes = 0;
        playerStealthRock = false;
        enemySpikes = 0;
        enemyToxicSpikes = 0;
        enemyStealthRock = false;
        for (int i = 0; i < gp.player.party.members.length; i++) {
            Pokemon p = gp.player.party.members[i];
            if (p != null) {
                p.isHidden = false;
            }
        }

        // =======================================================
        // TỰ ĐỘNG CHỌN SÀN ĐẤU THEO NGỮ CẢNH
        // =======================================================
        String fieldType = "grass"; // Mặc định là bãi cỏ

        if (isTrainerBattle) {
            // Đánh với NPC Trainer thì xài sàn đất
            fieldType = "land";
        } else {
            // Lấy ID ô gạch dưới chân người chơi để check xem đang đứng ở đâu
            int playerCol = Math.floorDiv(gp.player.worldX, gp.tileSize);
            int playerRow = Math.floorDiv(gp.player.worldY, gp.tileSize);
            int tileId = gp.cChecker.getCollisionIdAt(playerCol, playerRow);

            if (tileId == 16079) {
                fieldType = "cave"; // ID 16079 là hang động
            } else if (tileId == 16078) {
                fieldType = "grass"; // Bãi cỏ
            }
        }

        // Gọi anh thợ trải thảm ra làm việc
        assets.loadBattleField(fieldType);

        // =========================================================
        // DỌN SẠCH CHỈ SỐ TẠM THỜI TRƯỚC KHI VÀO TRẬN
        // =========================================================
        if (playerPokemon != null) playerPokemon.resetVolatileStatuses();
        if (enemyPokemon != null) enemyPokemon.resetVolatileStatuses();

        assert playerPokemon != null;
        targetPlayerHp = playerPokemon.currentHp;
        assert enemyPokemon != null;
        targetEnemyHp = enemyPokemon.currentHp;
        targetExp = playerPokemon.currentExp;

        double a = isTrainerBattle ? 1.5 : 1.0;
        int b = enemyPokemon.base.baseExp;
        int L = enemyPokemon.level;

        gainedExp = (int) ((a * b * L) / 7.0);
        if (gainedExp <= 0) gainedExp = 1;
        gainedMoney = enemyTrainer.calculateReward();

        if (isTrainerBattle) {
            battleState = BattleState.TRAINER_INTRO;
            nextState = BattleState.INTRO;
            setDialog("%s %s wants to battle!", enemyTrainer.trainerClass, enemyTrainer.name);
            battleAnimFinished = true;
        } else {
            battleState = BattleState.INTRO;
            nextState = BattleState.MAIN_MENU;
            setDialog("WILD_ENCOUNTER", enemyPokemon.base.name);
        }

        isEnemyFainting = false; enemyFaintCounter = 0;
        isPlayerFainting = false; playerFaintCounter = 0;
        isEnemyHit = false; enemyHitCounter = 0;
        isPlayerHit = false; playerHitCounter = 0;
        isPlayerPokemonOut = false;
        isEnemyInBall = false;

        isEnemyCaught = gp.player.party.pokedexCaught[enemyPokemon.base.id];
        justCaughtThisBattle = false;

        showEnemyShinySparkle = false;
        enemyShinyCounter = 0;
        showPlayerShinySparkle = false;
        playerShinyCounter = 0;

        isShowingPlayerAbility = false;
        pAbilityAnimCounter = 0;
        isShowingEnemyAbility = false;
        eAbilityAnimCounter = 0;

        // ĐÁNH DẤU LÀ ĐÃ "NHÌN THẤY" POKEMON NÀY
        if (enemyPokemon != null) {
            int eId = enemyPokemon.base.id;
            if (!gp.player.party.pokedexSeen[eId]) {
                gp.player.party.pokedexSeen[eId] = true;
                gp.player.party.saveParty(); // Ghi liền vào file save cho chắc ăn
            }
        }

        // LAZY LOADING DỰ PHÒNG CHO TIẾN HÓA BẰNG LUỒNG PHỤ
        if (gp.player.party != null) {
            new Thread(() -> {
                for (Pokemon p : gp.player.party.members) {
                    if (p != null && p.base.evolveToId != -1) {
                        gp.spriteM.loadSpriteForPokemon(p.base.evolveToId);
                    }
                }
            }).start();
        }
    }

    public void exitBattle() {
        if (isExitingBattle) return;
        isExitingBattle = true;
        exitCounter = 0;
        transitionAlpha = 0f; // Bắt đầu đếm Fade-out

        for (int i = 0; i < gp.player.party.members.length; i++) {
            Pokemon p = gp.player.party.members[i];
            if (p != null) {
                p.resetVolatileStatuses();
            }
        }

        if (hasEvolvedThisBattle) {
            java.util.List<Integer> currentPartyIds = new java.util.ArrayList<>();
            for (Pokemon p : gp.player.party.members) {
                if (p != null && !currentPartyIds.contains(p.base.id)) {
                    currentPartyIds.add(p.base.id);
                }
            }
            gp.spriteM.clearAllSpritesExcept(currentPartyIds);
            gp.loadSpritesForCurrentMap(gp.player.mapId);
        }
    }

    // =========================================================
    // HÀM DỌN RÁC CHUYÊN DỤNG (CHỈ GỌI KHI MÀN HÌNH ĐÃ ĐEN THUI 100%)
    // =========================================================
    public void cleanUpBattleData() {
        this.damagePopups.clear();
        this.multiHitDamageList.clear();
        this.pendingMoves.clear();
        utils.GameUtils.clearBattleLog();

        // 1. Phục hồi trạng thái gốc cho Pokemon TRƯỚC KHI xóa tham chiếu
        if (playerPokemon != null) {
            playerPokemon.resetVolatileStatuses();
        }
        if (enemyPokemon != null) {
            enemyPokemon.resetVolatileStatuses();
        }

        // 2. Cắt đứt liên kết để hệ thống dọn RAM
        this.playerPokemon = null;
        this.enemyPokemon = null;
        this.enemyTrainer = null;
        this.lockedPlayerMove = null;
        this.lockedEnemyMove = null;
        this.pendingSwitchMon = null;
        this.statusTarget = null;
        this.oldBaseForAnim = null;
        this.newBaseForAnim = null;
        this.currentLearningMove = null;

        // 3. Reset môi trường
        this.weather = Weather.NONE;
        this.weatherTurns = 0;
        this.playerSpikes = 0;
        this.playerToxicSpikes = 0;
        this.playerStealthRock = false;
        this.enemySpikes = 0;
        this.enemyToxicSpikes = 0;
        this.enemyStealthRock = false;
    }

    // Hàm này sẽ tự động móc chiêu từ Learnset ra cho vào hàng đợi
    public void checkNewMoves(int oldLevel, int newLevel) {
        // [CẬP NHẬT]: Phải dùng gen gốc để check learnset
        PokemonBase actualBase = (playerPokemon.isTransformed && playerPokemon.transformBackup != null) ? playerPokemon.transformBackup.base : playerPokemon.base;

        if (actualBase.learnset == null) return;

        for (int lvl = oldLevel + 1; lvl <= newLevel; lvl++) {
            if (actualBase.learnset.containsKey(lvl)) {
                pendingMoves.addAll(actualBase.learnset.get(lvl));
            }
        }
    }

    public void executePendingTransform() {
        if (pendingTransformAttacker == null || pendingTransformTarget == null) return;

        Pokemon attacker = pendingTransformAttacker;
        Pokemon defender = pendingTransformTarget;

        attacker.transformBackup = attacker.clonePokemon();
        attacker.isTransformed = true;
        attacker.originalBaseId = attacker.base.id;

        attacker.base = defender.base;
        attacker.ability = defender.ability;
        attacker.statAtk = defender.statAtk; attacker.statDef = defender.statDef;
        attacker.statSpAtk = defender.statSpAtk; attacker.statSpDef = defender.statSpDef;
        attacker.statSpd = defender.statSpd;

        attacker.atkStage = defender.atkStage; attacker.defStage = defender.defStage;
        attacker.spAStage = defender.spAStage; attacker.spDStage = defender.spDStage;
        attacker.spdStage = defender.spdStage; attacker.accStage = defender.accStage;
        attacker.evaStage = defender.evaStage;

        for (int i = 0; i < 4; i++) {
            attacker.moves[i] = defender.moves[i];
            if (attacker.moves[i] != null) attacker.currentPP[i] = 5;
            else attacker.currentPP[i] = 0;
        }

//        if (attacker == this.playerPokemon) {
//            this.pointerCol = 0;
//            this.pointerRow = 0;
//            this.oldPointerCol = 0;
//            this.oldPointerRow = 0;
//        }

//        GameUtils.appendLog("\n%s transformed into %s!", attacker.transformBackup.base.name, defender.base.name);
//        setDialog(GameUtils.getLog()); // Ép UI hiển thị câu chữ lên hộp thoại

//        this.battleState = BattleState.WAIT_FOR_INPUT;

        // Xóa hàng đợi
        pendingTransformAttacker = null;
        pendingTransformTarget = null;
    }

    public void update() {
        updateHandler.update();
    }

    public void movePointer(String direction) {
        inputHandler.movePointer(direction);
    }

    public void selectAction() {
        inputHandler.selectAction();
    }

    public void cancelAction() {
        inputHandler.cancelAction();
    }

    public void draw(Graphics2D g2) { renderer.draw(g2); }
}