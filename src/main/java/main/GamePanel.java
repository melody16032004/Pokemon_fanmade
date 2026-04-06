package main;

import Battle.BattleManager;
import Entity.*;
import GUI.*;
import Pokemon.*;
import World.EncounterManager;
import World.EnvironmentManager;
import World.MiniMap;
import World.TileManager;
import utils.GameConfig;
import utils.GameUtils;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;

public class GamePanel extends JPanel implements Runnable {

    // =========================================================
    // 1. CẤU HÌNH KÍCH THƯỚC (SCREEN & WORLD CONFIG)
    // =========================================================
    final int originalTileSize = 16;
    public final int scale = 2;
    public final int tileSize = originalTileSize * scale;

    public final int maxScreenCol = 42;
    public final int maxScreenRow = 30;
    public final int screenWidth = tileSize * maxScreenCol;  // 1344 (Bản đồ)
    public final int screenHeight = tileSize * maxScreenRow; // 960

    public final int uiWidth = 960;  // Chốt cứng UI
    public final int uiHeight = 672;

    public final int maxWorldCol = 64;
    public final int maxWorldRow = 64;
    public final int worldWidth = tileSize * maxWorldCol;
    public final int worldHeight = tileSize * maxWorldRow;

    // =========================================================
    // 2. HỆ THỐNG CỐT LÕI & ĐỒ HỌA (SYSTEM & RENDERING)
    // =========================================================
    int FPS = 60;
    public boolean showSystemInfo = false; // Cờ bật/tắt HUD thông số
    public int currentFPS = 0;             // Biến lưu FPS thực tế
    Thread gameThread;
    public boolean mouseClaimedThisFrame = false;
    java.util.List<Object> renderList = new java.util.ArrayList<>();

    // --- Bộ đệm đồ họa độc lập (Double Buffering) ---
    BufferedImage mapScreen;
    Graphics2D mapG2;
    BufferedImage uiScreen;
    Graphics2D uiG2;
    BufferedImage tempScreen;
    Graphics2D g2;

    // =========================================================
    // 3. CÁC QUẢN LÝ VÀ ĐIỀU PHỐI (MANAGERS & HANDLERS)
    // =========================================================
    // Nhập liệu (Input)
    public KeyHandler keyH;
    public MouseHandler mouseH;

    // Thế giới (World & Physics)
    public TileManager tileM;
    public CollisionChecker cChecker;
    public EnvironmentManager eManager;
    public PathFinder pathFinder = new PathFinder(this);

    // Thực thể & Dữ liệu (Entities & Data)
    public NPCManager npcM;
    public TrainerManager trainerM;
    public EncounterManager encounterManager;
    public PokemonPokedex pokedex;
    public PokemonSpriteManager spriteM;
    public UIAssets uiAssets;

    // =========================================================
    // 4. THỰC THỂ ĐỘNG & CHIẾN ĐẤU (ENTITIES & BATTLE)
    // =========================================================
    public Player player;
    public PokemonFollower follower;
    public BattleManager battleM;

    // =========================================================
    // 5. GIAO DIỆN NGƯỜI DÙNG (UI COMPONENTS)
    // =========================================================
    public DialogManager dialogM;
    public MiniMap miniMap;
    public PartyOverlayUI partyOverlay;
    public EncounterUI encounterUI;
    public DebugOverlay debugOverlay;
    public Pokemon pokemonToShowAfterBattle = null; // Biến ký gửi Pokemon vừa bắt
    public CaughtSummaryGUI caughtGUI = null;

    // --- Quản lý các Bảng Summary GUI ---
    public PokemonSummaryGUI[] summaryGUIs = new PokemonSummaryGUI[6];
    public java.util.ArrayList<PokemonSummaryGUI> activeGUIs = new java.util.ArrayList<>();
    public PokemonSummaryGUI guiToBringToFront = null;

    // =========================================================
    // 6. TRẠNG THÁI CHUYỂN CẢNH (MAP TRANSITION STATE)
    // =========================================================
    public boolean isTransitioning = false;
    private boolean isFadingOut = false;
    private int transitionAlpha = 0;

    private int previousMapId = -1;
    private int nextMapId;
    private int nextPlayerX;
    private int nextPlayerY;
    public String nextForceDirection = "none";

    // Khởi tạo GamePanel với kích thước của UI
    public GamePanel() {
        // 1. Setup Cửa sổ cơ bản
        this.setPreferredSize(new Dimension(uiWidth, uiHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);

        this.keyH = new KeyHandler(this);
        this.addKeyListener(keyH);
        this.mouseH = new MouseHandler(this);
        this.addMouseListener(mouseH);
        this.addMouseMotionListener(mouseH);
        this.setFocusable(true);
        GameConfig.loadConfig();

        // =========================================================
        // 2. TRÌNH TỰ KHỞI TẠO CHUẨN XÁC (Tránh mọi lỗi NullPointer)
        // =========================================================
        // A. Nạp toàn bộ Dữ liệu Tĩnh (Database) TRƯỚC TIÊN
        MoveRegistry.init();
        AbilityManager.loadAbilities();
        AbilityRegistry.init();
        pokedex = new PokemonPokedex();
        spriteM = new PokemonSpriteManager();

        // B. Khởi tạo Thế giới (World & Map)
        tileM = new TileManager(this);
        eManager = new EnvironmentManager(this);
        miniMap = new MiniMap(this);
        encounterManager = new EncounterManager(pokedex);
        pathFinder = new PathFinder(this);

        // C. Khởi tạo các hệ thống công cụ (Engine Tools)
        cChecker = new CollisionChecker(this);
        dialogM = new DialogManager(this);
        npcM = new NPCManager(this);
        partyOverlay = new PartyOverlayUI(this);
        follower = new Entity.PokemonFollower(this);
        uiAssets = new UIAssets();
        for (int i = 0; i < 6; i++) {
            summaryGUIs[i] = new PokemonSummaryGUI(this, uiAssets, i);
        }
        encounterUI = new EncounterUI(this, uiAssets);

        trainerM = new TrainerManager(this);

        // D. Khởi tạo Thực thể (Player sinh ra sau khi Pokedex & Move đã sẵn sàng)
        player = new Player(this, keyH);
        if (player.party != null && player.party.members[0] != null) {
            follower.setFollower(player.party.members[0]);
        }

        debugOverlay = new DebugOverlay(this);

        loadSpritesForCurrentMap(player.mapId);

        if (encounterUI != null && encounterManager != null && player != null) {
            java.util.List<Integer> wildIds = encounterManager.getAllPossiblePokemonIdsInArea(player.mapId);
            encounterUI.setEncounterList(wildIds);
            encounterUI.isVisible = true; // Luôn bật
        }

        // E. Khởi tạo BattleManager cuối cùng (Vì nó cần gọi Player và các hệ thống khác)
        battleM = new BattleManager(this);

    }

    public void startTransition(int mapId, int x, int y, String forceDirection) {
        isTransitioning = true;
        isFadingOut = true;
        transitionAlpha = 0;
        nextMapId = mapId;
        nextPlayerX = x;
        nextPlayerY = y;
        nextForceDirection = forceDirection;
    }

    public void startGameThread() {
        // Khởi tạo 2 bức tranh
        tempScreen = new BufferedImage(uiWidth, uiHeight, BufferedImage.TYPE_INT_ARGB);
        g2 = (Graphics2D) tempScreen.getGraphics();

        uiScreen = new BufferedImage(uiWidth, uiHeight, BufferedImage.TYPE_INT_ARGB);
        uiG2 = (Graphics2D) uiScreen.getGraphics();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Đang tiến hành Auto-Save trước khi thoát...");
            player.savePlayerState();
            player.party.saveParty();
        }));

        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        double drawInterval = 1000000000.0 / FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;

        // Hai biến dùng để đếm FPS
        long timer = 0;
        int drawCount = 0;

        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            timer += (currentTime - lastTime);
            lastTime = currentTime;

            boolean shouldRender = false;
            while (delta >= 1) {
                update();
                delta--;
                shouldRender = true;
            }

            if (shouldRender) {
                drawToTempScreen();
                drawToScreen();
                drawCount++;
            }

            if (timer >= 1000000000) {
                currentFPS = drawCount;
                drawCount = 0;
                timer = 0;
            }
        }
    }

    public void update() {
        this.mouseClaimedThisFrame = false; // Reset cờ chuột mỗi khung hình

        // =======================================================
        // 1. NHẬN HÀNG KÝ GỬI SAU TRẬN ĐẤU
        // Đợi cho Battle kết thúc 100% (Màn hình đã sáng lên ngoài Map)
        // =======================================================
        if (pokemonToShowAfterBattle != null && !battleM.inBattle && !battleM.isExitingBattle) {
            // Khởi tạo bảng CaughtGUI với con Pokemon vừa bắt
            caughtGUI = new CaughtSummaryGUI(this, pokemonToShowAfterBattle);
            pokemonToShowAfterBattle = null; // Hiện xong thì xóa biến ký gửi đi
        }

        // =======================================================
        // 2. KHÓA GAME NẾU BẢNG CAUGHT ĐANG HIỂN THỊ
        // =======================================================
        if (caughtGUI != null) {
            caughtGUI.update();
            if (caughtGUI.isFinished) {
                caughtGUI = null; // Tắt bảng, giải phóng RAM
            }
            return; // Khóa Map, không cho Player đi chuyển khi đang xem bảng
        }
        // =======================================================

        if (isTransitioning) {
            if (isFadingOut) {
                transitionAlpha += 10;
                if (transitionAlpha >= 255) {
                    transitionAlpha = 255;

                    // LẤY DANH SÁCH ID CỦA PARTY ĐỂ CẤP "THẺ MIỄN TỬ"
                    java.util.List<Integer> partyIds = new java.util.ArrayList<>();
                    if (player != null && player.party != null) {
                        for (Pokemon p : player.party.members) {
                            if (p != null && !partyIds.contains(p.base.id)) {
                                partyIds.add(p.base.id);
                            }
                        }
                    }

                    spriteM.clearAllSpritesExcept(partyIds);
                    loadSpritesForCurrentMap(nextMapId);
                    player.mapId = nextMapId;

                    if (encounterUI != null && encounterManager != null) {
                        java.util.List<Integer> newWildIds = encounterManager.getAllPossiblePokemonIdsInArea(player.mapId);
                        encounterUI.setEncounterList(newWildIds);
                        encounterUI.isVisible = true;
                    }

                    player.worldX = nextPlayerX;
                    player.worldY = nextPlayerY;
                    tileM.updateChunks(player.worldX, player.worldY);
                    if (!nextForceDirection.equals("none")) player.direction = nextForceDirection;
                    player.updateCamera();

                    if (follower != null) {
                        follower.resetPosition();
                    }
                    isFadingOut = false;
                }
            } else {
                transitionAlpha -= 10;
                if (transitionAlpha <= 0) {
                    transitionAlpha = 0;
                    isTransitioning = false;

                    if (caughtGUI != null) {
                        caughtGUI.update();
                        if (caughtGUI.isFinished) {
                            caughtGUI = null; // Tắt bảng, giải phóng RAM
                        }
                        return; // Khóa Map, không cho Player đi chuyển khi đang xem bảng
                    }

                    if (!nextForceDirection.equals("none")) player.autoWalking = true;
                }
            }
            tileM.update();
            return;
        }

        dialogM.update();
        if (dialogM.isActive) return;

        // =======================================================
        // 1. CẬP NHẬT TOÀN BỘ GIAO DIỆN (UI) TRƯỚC TIÊN
        // =======================================================
        partyOverlay.update();

        if (encounterUI != null) {
            encounterUI.update();
        }

        // Quản lý các bảng Summary
        for (int i = activeGUIs.size() - 1; i >= 0; i--) {
            PokemonSummaryGUI gui = activeGUIs.get(i);
            if (gui.isVisible) {
                gui.update();
            } else {
                activeGUIs.remove(i);
            }
        }

        // Sắp xếp Z-Index nếu có bảng đòi nổi lên trên
        if (guiToBringToFront != null) {
            activeGUIs.remove(guiToBringToFront);
            activeGUIs.add(guiToBringToFront);
            guiToBringToFront = null;
        }

        // =======================================================
        // 2. MỚI TỚI LƯỢT PLAYER XỬ LÝ DI CHUYỂN
        // =======================================================
        player.update();

        // =======================================================
        // 3. [CHUẨN XÁC] XÓA ĐƯỜNG ĐI NHƯNG KHÔNG TẮT CHUỘT
        // Để UI vẫn giữ được tín hiệu Kéo/Thả (Drag & Drop)
        // =======================================================
        if (mouseClaimedThisFrame) {
            if (pathFinder != null && pathFinder.pathList != null) {
                pathFinder.pathList.clear(); // Hủy diệt vệt sáng xanh dò đường
            }
            player.autoWalking = false;      // Ép nhân vật dừng bước
            // Đã xóa dòng "mouseH.mousePressed = false;" gây lỗi ở đây!
        }

        // =======================================================
        // 4. CẬP NHẬT THẾ GIỚI VÀ THỰC THỂ KHÁC
        // =======================================================
        if (player.mapId != previousMapId) {
            previousMapId = player.mapId;
            if (encounterUI != null && encounterManager != null) {
                java.util.List<Integer> newWildIds = encounterManager.getAllPossiblePokemonIdsInArea(player.mapId);
                encounterUI.setEncounterList(newWildIds);
                encounterUI.isVisible = true;
            }
        }

        follower.update();
        npcM.update();
        tileM.update();
        eManager.update();
        battleM.update();
    }

    public void drawToTempScreen() {
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, uiWidth, uiHeight);

        // =======================================================
        // GIAI ĐOẠN 1: BẬT CHẾ ĐỘ VẼ PIXEL ART (SẮC NÉT, GÓC CẠNH)
        // Dùng cho Map, Player, NPC, Pokemon
        // =======================================================
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);

        AffineTransform originalTransform = g2.getTransform();

        // Thu nhỏ để lấy tầm nhìn bao quát (Camera Zoom Out)
        double scaleX = (double) uiWidth / screenWidth;
        double scaleY = (double) uiHeight / screenHeight;
        g2.scale(scaleX, scaleY);

        // 1. Vẽ Map lớp dưới
        tileM.draw(g2, false);

        // 2. Gom Thực thể vào Danh sách và Sắp xếp Y-Sort
        renderList.clear(); // [ĐÃ SỬA] Xóa rác cũ đi, tái sử dụng danh sách
        renderList.add(player);
        if (follower != null && follower.currentPokemon != null) renderList.add(follower);

        int cameraX = player.worldX - player.screenX;
        int cameraY = player.worldY - player.screenY;

        int extra = 2;
        int times = 1;
        int startGlobalCol = Math.floorDiv(cameraX, this.tileSize*times) - extra;
        int endGlobalCol = Math.floorDiv(cameraX + screenWidth, this.tileSize*times) + extra;
        int startGlobalRow = Math.floorDiv(cameraY, this.tileSize*times) - extra;
        int endGlobalRow = Math.floorDiv(cameraY + screenHeight, this.tileSize*times) + extra;

        for (Entity.NPC npc : npcM.npcs) {
            if (npc != null) {
                int npcCol = Math.floorDiv(npc.worldX, this.tileSize);
                int npcRow = Math.floorDiv(npc.worldY, this.tileSize);

                // Chỉ lấy NPC nằm lọt thỏm trong hoặc sát rìa màn hình
                if (npcCol >= startGlobalCol && npcCol <= endGlobalCol &&
                        npcRow >= startGlobalRow && npcRow <= endGlobalRow) {
                    renderList.add(npc);
                }
            }
        }

        renderList.sort((o1, o2) -> {
            int y1 = (o1 instanceof Entity.Player) ? ((Entity.Player) o1).worldY :
                    (o1 instanceof Entity.NPC) ? ((Entity.NPC) o1).worldY :
                            (o1 instanceof Entity.PokemonFollower) ? ((Entity.PokemonFollower) o1).worldY : 0;

            int y2 = (o2 instanceof Entity.Player) ? ((Entity.Player) o2).worldY :
                    (o2 instanceof Entity.NPC) ? ((Entity.NPC) o2).worldY :
                            (o2 instanceof Entity.PokemonFollower) ? ((Entity.PokemonFollower) o2).worldY : 0;
            return Integer.compare(y1, y2);
        });

        for (Object entity : renderList) {
            if (entity instanceof Entity.Player) ((Entity.Player) entity).draw(g2);
            else if (entity instanceof Entity.NPC) ((Entity.NPC) entity).draw(g2);
            else if (entity instanceof Entity.PokemonFollower) ((Entity.PokemonFollower) entity).draw(g2);
        }

        // =======================================================
        // [THÊM MỚI DÒNG NÀY] ĐỂ VẼ CÁC HIỆU ỨNG CỦA NPC LÊN TRÊN CÙNG
        // (Bao gồm Tầm nhìn màu Cam/Đỏ và Icon Fight)
        // =======================================================
        npcM.draw(g2);

        // 3. Vẽ Map lớp trên
        tileM.draw(g2, true);
        eManager.draw(g2);

        // Trả lại tỷ lệ gốc (Không zoom out nữa) để vẽ UI cho đúng kích thước
        g2.setTransform(originalTransform);

        // =======================================================
        // GIAI ĐOẠN 2: BẬT CHẾ ĐỘ VẼ HD (MƯỢT MÀ, KHỬ RĂNG CƯA)
        // Dùng riêng cho Chữ viết (Font) và Giao diện UI
        // =======================================================
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON); // Giúp chữ căn lề chuẩn hơn
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        // Lưu ý: Không đổi Interpolation về Bicubic ở đây vì nó sẽ làm mấy cái ảnh viền hộp UI của sếp bị nhòe.
        // Cứ giữ nguyên mảng Interpolation hoặc không đụng tới nó.

        debugOverlay.draw(g2);
        // 4. Vẽ UI
        battleM.draw(g2);
        dialogM.draw(g2);
        miniMap.draw(g2);
        partyOverlay.draw(g2);

        if (encounterUI != null) {
            encounterUI.draw(g2);
        }

        if (battleM.uiDebugger != null) {
            battleM.uiDebugger.draw(g2);
        }

        // 5. Vẽ toàn bộ các bảng Summary đang mở
        for (PokemonSummaryGUI gui : activeGUIs) {
            if (player.party.members[gui.partyIndex] != null) {
                gui.draw(g2, player.party.members[gui.partyIndex]);
            }
        }

        // Hiệu ứng Fade đen lúc chuyển màn
        if (transitionAlpha > 0) {
            int safeAlpha = Math.max(0, Math.min(255, transitionAlpha));
            g2.setColor(GameUtils.getColor(0, 0, 0, safeAlpha));
            g2.fillRect(0, 0, uiWidth, uiHeight);
        }

        if (caughtGUI != null) {
            caughtGUI.draw(g2);
        }

        drawSystemInfo(g2);
    }

    // =========================================================
    // HÀM VẼ THÔNG SỐ HỆ THỐNG (FPS & RAM)
    // =========================================================
    private void drawSystemInfo(Graphics2D g2) {
        if (!showSystemInfo) return; // Nếu đang tắt thì không vẽ

        // 1. Dùng bộ công cụ của Java để soi RAM (Đơn vị byte -> Đổi ra Megabyte)
        long totalMemory = Runtime.getRuntime().totalMemory();
        long freeMemory = Runtime.getRuntime().freeMemory();
        long usedMemory = (totalMemory - freeMemory) / (1024 * 1024); // Ép ra MB
        long maxMemory = Runtime.getRuntime().maxMemory() / (1024 * 1024);

        // 2. Setup Font chữ và vị trí vẽ (Góc trên cùng bên trái)
        g2.setFont(new Font("Consolas", Font.BOLD, 18));
        int x = 10;
        int y = 25;

        // Vẽ FPS (Nếu FPS tuột dưới 55 thì báo động màu Đỏ)
        if (currentFPS >= 55) g2.setColor(Color.GREEN);
        else if (currentFPS >= 30) g2.setColor(Color.YELLOW);
        else g2.setColor(Color.RED);

        GameUtils.drawOutlinedText(g2, "FPS: " + currentFPS, x, y, g2.getColor(), Color.BLACK);

        // Vẽ RAM (Màu Trắng)
        y += 25;
        GameUtils.drawOutlinedText(g2, "RAM: " + usedMemory + " MB / " + maxMemory + " MB", x, y, Color.WHITE, Color.BLACK);
    }

    public void drawToScreen() {
        Graphics g = getGraphics();
        if (g != null) {
            // Không cần ép kích thước nữa, bung thẳng 960x672 ra màn hình
            g.drawImage(tempScreen, 0, 0, null);
            g.dispose();
            Toolkit.getDefaultToolkit().sync();
        }
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (tempScreen != null) {
            g.drawImage(tempScreen, 0, 0, null);
        }
    }

    public void loadSpritesForCurrentMap(int mapId) {
        if (spriteM == null) return;

        System.out.println(">>> ĐANG NẠP DỮ LIỆU HÌNH ẢNH CHO MAP " + mapId + "...");

        // 1. NẠP 6 CON POKEMON TRONG PARTY CỦA NGƯỜI CHƠI
        if (player != null && player.party != null) {
            for (Pokemon p : player.party.members) {
                if (p != null) spriteM.loadSpriteForPokemon(p.base.id);
            }
        }

        // 2. NẠP CÁC CON POKEMON HOANG DÃ CÓ THỂ XUẤT HIỆN Ở MAP NÀY
        if (encounterManager != null) {
            // Cần viết thêm 1 hàm lấy list ID hoang dã từ EncounterManager
            java.util.List<Integer> wildIds = encounterManager.getAllPossiblePokemonIdsInArea(mapId);
            for (Integer id : wildIds) {
                spriteM.loadSpriteForPokemon(id);
            }
        }

        // 3. NẠP POKEMON CỦA TẤT CẢ TRAINER ĐANG ĐỨNG TRONG MAP NÀY
        if (trainerM != null && npcM != null) {
            for (Entity.NPC npc : npcM.npcs) {
                // Giả sử NPC có thuộc tính mapId
                if (npc.mapId == mapId && npc.dialogId != null && !npc.dialogId.isEmpty()) {
                    Trainer t = trainerM.trainers.get(npc.dialogId);
                    if (t != null && !t.isDefeated) {
                        for (Pokemon enemyPkm : t.party) {
                            if (enemyPkm != null) {
                                spriteM.loadSpriteForPokemon(enemyPkm.base.id);
                            }
                        }
                    }
                }
            }
        }
        System.out.println(">>> NẠP XONG!");
    }
}