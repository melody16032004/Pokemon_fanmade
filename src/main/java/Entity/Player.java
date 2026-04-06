package Entity;

import Pokemon.Pokemon;
import Pokemon.Party;
import World.MapChunk;
import World.TileManager;
import main.GamePanel;
import main.KeyHandler;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Player {
    // =========================================================
    // 1. THÀNH PHẦN HỆ THỐNG (CORE SYSTEM & HANDLERS)
    // =========================================================
    GamePanel gp;
    KeyHandler keyH;
    public PlayerMovementHandler movementHandler;
    public PlayerRenderHandler renderHandler;

    // =========================================================
    // 2. DỮ LIỆU NHÂN VẬT & POKEMON (PLAYER DATA)
    // =========================================================
    public Party party; // Túi chứa 6 con Pokemon của người chơi

    // =========================================================
    // 3. TỌA ĐỘ & BẢN ĐỒ (POSITION & MAP TRACKING)
    // =========================================================
    public int mapId = 0;        // ID Map hiện tại (Mặc định 0 hoặc 1)
    public int worldX, worldY;   // Tọa độ thật trên toàn bộ bản đồ thế giới
    public int screenX, screenY; // Tọa độ Camera để vẽ nhân vật luôn ở giữa màn hình
    public String direction = "down"; // Hướng đang nhìn

    // =========================================================
    // 4. TRẠNG THÁI DI CHUYỂN (MOVEMENT & STATES)
    // =========================================================
    public int speed = 4;
    public boolean moving = false;
    public boolean isRunning = false;
    public boolean isJumping = false;
    public boolean autoWalking = false;     // Cưỡng chế đi bộ trong Cutscene
    public boolean onPath = false;          // Đang tự động đi theo A* (Chuột)
    public boolean pendingEncounter = false;// Đã đạp trúng cỏ, chuẩn bị nhảy vào Battle

    // =========================================================
    // 5. TOÁN HỌC & VA CHẠM (MATH & COLLISION)
    // =========================================================
    public int pixelCounter = 0;       // Đếm số pixel đã lướt đi để lọt thỏm vào 1 ô gạch
    public boolean collisionOn = false;
    public Rectangle solidArea;        // Hộp va chạm (Hitbox chân nhân vật)
    int characterWidth;
    int characterHeight;

    // =========================================================
    // 6. QUẢN LÝ LƯU TRỮ (SAVE & CHECKPOINTS)
    // =========================================================
    public int lastCheckpointId = 0;   // ID trạm hồi máu/Pokemon Center gần nhất
    public long lastMapLoadTime = 0;

    // =========================================================
    // 7. HOẠT ẢNH NHÂN VẬT (SPRITES & ANIMATION)
    // =========================================================
    public int spriteNum = 1;          // Biến lật khung hình bước chân (1 -> 2 -> 1)

    // --- Ảnh đi bộ (Walking) ---
    public BufferedImage downIdle, down1, down2;
    public BufferedImage upIdle, up1, up2;
    public BufferedImage leftIdle, left1, left2;
    public BufferedImage rightIdle, right1, right2;

    // --- Ảnh chạy bộ (Running) ---
    public BufferedImage runDown1, runDown2;
    public BufferedImage runUp1, runUp2;
    public BufferedImage runLeft1, runLeft2;
    public BufferedImage runRight1, runRight2;

    public Player(GamePanel gp, KeyHandler keyH) {
        this.gp = gp;
        this.keyH = keyH;

        screenX = gp.screenWidth / 2 - (gp.tileSize / 2);
        screenY = gp.screenHeight / 2 - (gp.tileSize / 2);

        characterWidth = gp.tileSize * 2;
        characterHeight = 21 * gp.scale * 2;

        int hx = 8;
        int hw = characterWidth - 16;
        int hh = 48;
        int hy = gp.tileSize - hh;

        solidArea = new Rectangle(hx, hy, hw, hh);

        // Khởi tạo Handlers
        movementHandler = new PlayerMovementHandler(this);
        renderHandler = new PlayerRenderHandler(this);

        loadPlayerState();
        this.party = new Party(gp);
        renderHandler.getPlayerImage();
    }

    public void setDefaultValues() {
        // Tọa độ bắt đầu tại Pallet Town (Grid 0,0)
        worldX = gp.tileSize * 30;
        worldY = gp.tileSize * 28;
        direction = "down";

        mapId = 0;
    }

    // Giao phó logic cho Handler
    public void update() {
        movementHandler.update();
        checkMapBoundaryCross();
    }

    public void draw(Graphics2D g2) {
        renderHandler.draw(g2);
    }

    public void updateCamera() {
        renderHandler.updateCamera();
    }

    public void loadPlayerState() {
        try {
            File file = new File("saves/player_save.csv");
            if (file.exists()) {
                BufferedReader br = new BufferedReader(new FileReader(file));

                // [THÊM MỚI] Bỏ qua dòng Header đầu tiên
                br.readLine();

                String line = br.readLine();
                if (line != null) {
                    String[] data = line.split(",");
                    worldX = Integer.parseInt(data[0]);
                    worldY = Integer.parseInt(data[1]);
                    direction = data[2];

                    if (data.length >= 5) {
                        if (gp.eManager != null) {
                            gp.eManager.dayNightEnabled = Boolean.parseBoolean(data[3]);
                            gp.eManager.weatherEnabled = Boolean.parseBoolean(data[4]);
                        } else {
                            System.out.println("Cảnh báo: eManager chưa khởi tạo, bỏ qua load thời tiết!");
                        }
                    }
                    if (data.length >= 6) {
                        lastCheckpointId = Integer.parseInt(data[5]);
                    }
                    // [THÊM MỚI] Đọc mapId ở cột số 7 (index 6)
                    if (data.length >= 7) {
                        mapId = Integer.parseInt(data[6]);
                    }
                }
                br.close();
            } else {
                System.out.println("Không có file Save. Tạo nhân vật ở vị trí mặc định.");
                setDefaultValues();
            }
        } catch (Exception e) {
            System.out.println("Lỗi khi load Save, quay về mặc định!");
            e.printStackTrace();
            setDefaultValues();
        }
    }

    public void savePlayerState() {
        try {
            File saveFolder = new File("saves");
            if (!saveFolder.exists()) {
                saveFolder.mkdirs();
            }

            BufferedWriter bw = new BufferedWriter(new FileWriter("saves/player_save.csv"));

            // [THÊM MỚI] Ghi dòng Header trước tiên
            bw.write("WorldX,WorldY,Direction,DayNightEnabled,WeatherEnabled,LastCheckpointId,MapId\n");

            int saveX = Math.round((float) worldX / gp.tileSize) * gp.tileSize;
            int saveY = Math.round((float) worldY / gp.tileSize) * gp.tileSize;

            boolean dayNight = (gp.eManager != null) ? gp.eManager.dayNightEnabled : true;
            boolean weather = (gp.eManager != null) ? gp.eManager.weatherEnabled : true;

            // [THÊM MỚI] Gắn thêm biến mapId vào cuối chuỗi ghi
            bw.write(saveX + "," + saveY + "," + direction + "," + dayNight + "," + weather + "," + lastCheckpointId + "," + mapId);

            bw.close();
            System.out.println("ĐÃ AUTO-SAVE THÀNH CÔNG TẠI FOLDER SAVES!");
        } catch (Exception e) {
            System.out.println("Lỗi lưu game!");
            e.printStackTrace();
        }
    }

    private void teleToCheckpoint() {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(
                    Objects.requireNonNull(getClass().getResourceAsStream("/guide/checkpoints.csv"))));

            String line;
            br.readLine();

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 6) continue;

                int cpId = Integer.parseInt(parts[0].trim());

                if (cpId == lastCheckpointId) {
                    int gridX = Integer.parseInt(parts[1].trim());
                    int gridY = Integer.parseInt(parts[2].trim());
                    int localCol = Integer.parseInt(parts[3].trim());
                    int localRow = Integer.parseInt(parts[4].trim());

                    direction = parts[5].trim();

                    worldX = (gridX * gp.maxWorldCol + localCol) * gp.tileSize;
                    worldY = (gridY * gp.maxWorldRow + localRow) * gp.tileSize;

                    System.out.println("Đã hồi sinh tại Checkpoint " + cpId + " | Map Grid [" + gridX + "," + gridY + "] ô [" + localCol + "," + localRow + "]");
                    br.close();
                    return;
                }
            }
            br.close();
        } catch (Exception e) {
            System.out.println("Lỗi đọc checkpoints.csv, đưa về tọa độ mặc định!");
            e.printStackTrace();
        }
        setDefaultValues();
    }

    public void blackOutAndHeal() {
        System.out.println("Cả đội đã bị hạ! Dịch chuyển về Pokemon Center...");

        party.healAll();

        teleToCheckpoint();
        savePlayerState();
    }

    // =======================================================
    // [THÊM MỚI] CẬP NHẬT CHECKPOINT SAU KHI HỒI MÁU
    // =======================================================
    public void updateCheckpoint() {
        // 1. Tính toán tọa độ Map (Chunk) hiện tại người chơi đang đứng
        int currentGlobalCol = Math.floorDiv(worldX, gp.tileSize);
        int currentGlobalRow = Math.floorDiv(worldY, gp.tileSize);
        int currentGridX = Math.floorDiv(currentGlobalCol, gp.maxWorldCol);
        int currentGridY = Math.floorDiv(currentGlobalRow, gp.maxWorldRow);

        int newCheckpointId = -1;

        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(
                    Objects.requireNonNull(getClass().getResourceAsStream("/guide/checkpoints.csv"))));

            String line;
            br.readLine(); // Bỏ qua Header

            // 2. Quét file checkpoints.csv để tìm Checkpoint ID tương ứng với Map này
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 6) continue;

                int cpId = Integer.parseInt(parts[0].trim());
                int cpGridX = Integer.parseInt(parts[1].trim());
                int cpGridY = Integer.parseInt(parts[2].trim());

                // Nếu Map hiện tại (nơi Y tá đang đứng) trùng với Map được lưu trong Checkpoint
                if (currentGridX == cpGridX && currentGridY == cpGridY) {
                    newCheckpointId = cpId;
                    break; // Tìm thấy thì dừng quét
                }
            }
            br.close();

            // 3. Kiểm tra điều kiện: Nếu tìm thấy CP hợp lệ VÀ nó khác với CP cũ thì mới Update & Save
            if (newCheckpointId != -1) {
                if (newCheckpointId != lastCheckpointId) {
                    lastCheckpointId = newCheckpointId;
                    System.out.println(">>> Đã cập nhật Checkpoint mới: ID " + lastCheckpointId);

                    // Lưu lại file player_save.csv ngay lập tức!
                    savePlayerState();
                } else {
                    System.out.println(">>> Checkpoint không thay đổi (Vẫn là ID " + lastCheckpointId + "). Bỏ qua Save Player.");
                }
            } else {
                System.out.println(">>> Lỗi: Không tìm thấy Checkpoint ID nào cho Map [" + currentGridX + ", " + currentGridY + "] trong file CSV!");
            }

        } catch (Exception e) {
            System.out.println("Lỗi khi đọc file checkpoints.csv để cập nhật!");
            e.printStackTrace();
        }
    }

    // =======================================================
    // [ĐÃ SỬA] CƠ CHẾ NHẬN DIỆN CHUYỂN MAP LIỀN MẠCH VỚI ĐA LUỒNG
    // =======================================================
    private void checkMapBoundaryCross() {
        int currentGlobalCol = Math.floorDiv(worldX, gp.tileSize);
        int currentGlobalRow = Math.floorDiv(worldY, gp.tileSize);
        int currentGridX = Math.floorDiv(currentGlobalCol, gp.maxWorldCol);
        int currentGridY = Math.floorDiv(currentGlobalRow, gp.maxWorldRow);

        if (gp.tileM != null) {
            MapChunk currentChunk = gp.tileM.getChunkAt(currentGridX, currentGridY);

            if (currentChunk != null && currentChunk.mapId != this.mapId) {

                // Nếu vừa mới load map cách đây chưa được 1.5 giây -> Bỏ qua, cấm Load spam!
                if (System.currentTimeMillis() - lastMapLoadTime < 1500) {
                    return;
                }

                System.out.println(">>> [SEAMLESS] Đã đi bộ sang khu vực mới: Map ID " + currentChunk.mapId);
                int newMapId = currentChunk.mapId;
                this.mapId = newMapId;
                lastMapLoadTime = System.currentTimeMillis(); // Chốt thời gian vừa load

                new Thread(() -> {
                    gp.loadSpritesForCurrentMap(newMapId);
                }).start();
            }
        }
    }
}