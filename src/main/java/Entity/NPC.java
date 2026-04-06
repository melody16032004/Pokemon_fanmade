package Entity;

import main.GamePanel;
import utils.GameUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Random;

public class NPC {
    GamePanel gp;
    public int mapId;
    public int worldX, worldY;

    // [THÊM MỚI] LƯU TỌA ĐỘ GỐC ĐỂ KHÔNG ĐI LẠC QUÁ XA
    public int spawnWorldX, spawnWorldY;
    public int moveRange; // Phạm vi đi lại (tính bằng số ô lưới)
    public int actionLockCounter = 0; // Bộ đếm thời gian đổi hướng đi

    // =========================================================
    // [THÊM MỚI] BIẾN QUẢN LÝ DI CHUYỂN
    // =========================================================
    public int speed = 2; // Tốc độ đi (nên để 1 để NPC đi tà tà thong thả)
    public boolean isMoving = false; // Trạng thái đang bước đi
    public int pixelCounter = 0; // Đếm số pixel đã đi để căn đúng 1 ô (tileSize)

    public int minCol, minRow, maxCol, maxRow;
    public boolean canRoam = false; // Cờ kiểm tra xem NPC có được đi dạo không
    public boolean turnOnly = false; // Cờ kiểm tra NPC có phải kiểu "đứng im quay đầu" không

    public String direction;
    public String defaultDirection;
    public int cutType;

    public String dialogId;

    // Kích thước thật trên màn hình (đã nhân scale)
    public int solidAreaDefaultX, solidAreaDefaultY;
    public int characterWidth, characterHeight;
    public Rectangle solidArea;

    // Sprite tĩnh các hướng
    public BufferedImage upIdle, downIdle, leftIdle, rightIdle;

    // Khung hình dùng cho Animation chuyển động (CutType 0)
    public BufferedImage up1, up2, down1, down2, left1, left2, right1, right2;

    // Khung hình đặc biệt cho Y tá (CutType 1)
    public BufferedImage bowDown;
    public boolean isBowing = false; // Trạng thái đang cúi chào

    // Quản lý hoạt ảnh
    public int spriteCounter = 0;
    public int spriteNum = 1;
    public int bowCounter = 0;

    public String battleSpritePath = ""; // Đường dẫn ảnh Trainer lúc chiến đấu

    public NPC(GamePanel gp, int mapId, int localCol, int localRow, String imagePath, int frameW, int frameH, int cutType, String defaultDirection, int minCol, int minRow, int maxCol, int maxRow, String dialogId) {
        this.gp = gp;
        this.mapId = mapId;
        this.cutType = cutType;
        this.direction = defaultDirection;
        this.defaultDirection = defaultDirection;

        this.dialogId = dialogId;

        // Tính toán tọa độ World dựa trên MapID (giống hệ thống Player/Teleport hiện tại của bạn)
        // Lưu ý: Đoạn này giả sử bạn có hàm lấy GridX/Y từ MapID trong TileManager
        int gridX = gp.tileM.worldLayouts.get(mapId).gridX;
        int gridY = gp.tileM.worldLayouts.get(mapId).gridY;

        this.worldX = (gridX * gp.maxWorldCol + localCol) * gp.tileSize;
        this.worldY = (gridY * gp.maxWorldRow + localRow) * gp.tileSize;

        // Lưu thông số hàng rào ảo
        this.minCol = minCol;
        this.minRow = minRow;
        this.maxCol = maxCol;
        this.maxRow = maxRow;

        // Nếu tọa độ Max lớn hơn Min (tức là có vẽ một hình chữ nhật hợp lệ) -> Cho phép đi dạo
        if (maxCol >= minCol && maxRow >= minRow && (maxCol > 0 || maxRow > 0)) {
            this.canRoam = true;

            // [THÊM MỚI] Kiểm tra: Nếu Min = Max thì đây là loại NPC chỉ quay đầu tại chỗ
            if (minCol == maxCol && minRow == maxRow) {
                this.turnOnly = true;
            }
            // Nếu là loại đi dạo, kiểm tra xem có bị đặt nhầm ra ngoài chuồng không
            else if (localCol < minCol || localCol > maxCol || localRow < minRow || localRow > maxRow) {
                System.out.println("❌ CẢNH BÁO: NPC tại Map " + mapId + " tọa độ [" + localCol + "," + localRow + "] bị sinh ra NẰM NGOÀI khu vực chỉ định!");
            }
        }

        // Tính tỷ lệ phóng to (Scale)
        double scaleX = (double) gp.tileSize / 16;
        this.characterWidth = (int) (frameW * scaleX);
        this.characterHeight = (int) (frameH * scaleX);

        // =========================================================
        // [THÊM MỚI] CẤU HÌNH HITBOX CHO NPC
        // =========================================================
        solidArea = new Rectangle();

        // Ví dụ: Bức ảnh rộng 32px, cao 42px (đã scale).
        // Ta muốn hitbox rộng 24px, cao 24px và nằm ở phần chân.
        solidArea.x = 4; // Cắt lề trái vào 4 pixel
        solidArea.y = characterHeight - gp.tileSize * 1; // Đẩy hitbox xuống phần thân dưới
        solidArea.width = characterWidth - 8; // Chiều ngang thu hẹp lại
        solidArea.height = gp.tileSize * 1; // Chiều cao bằng 1 ô lưới

        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;

        loadImages(imagePath, frameW, frameH);
    }

    private void loadImages(String path, int w, int h) {
        try {
            InputStream is = getClass().getResourceAsStream(path);
            if (is == null) {
                System.out.println("❌ Không tìm thấy ảnh NPC tại: " + path);
                return;
            }
            BufferedImage sheet = ImageIO.read(is);

            switch (cutType) {
                case 0:
                    // [CUT TYPE 0] - Cắt chuẩn giống Player (3 cột, 4 dòng)
                    // Cột 1: Bước chân trái, Cột 2: Đứng im, Cột 3: Bước chân phải
                    // Dòng 1: Xuống, Dòng 2: Lên, Dòng 3: Trái, Dòng 4: Phải
                    down1 = sheet.getSubimage(0, 0, w, h);
                    downIdle = sheet.getSubimage(w, 0, w, h);
                    down2 = sheet.getSubimage(w * 2, 0, w, h);

                    up1 = sheet.getSubimage(0, h, w, h);
                    upIdle = sheet.getSubimage(w, h, w, h);
                    up2 = sheet.getSubimage(w * 2, h, w, h);

                    left1 = sheet.getSubimage(0, h * 2, w, h);
                    leftIdle = sheet.getSubimage(w, h * 2, w, h);
                    left2 = sheet.getSubimage(w * 2, h * 2, w, h);

                    right1 = sheet.getSubimage(0, h * 3, w, h);
                    rightIdle = sheet.getSubimage(w, h * 3, w, h);
                    right2 = sheet.getSubimage(w * 2, h * 3, w, h);
                    break;

                case 1:
                    // [CUT TYPE 1] - Chuẩn Nurse Joy (Y Tá tóc hồng)
                    // Dòng 1 (4 ảnh): Xuống, Trái, Phải, Lên
                    // Dòng 2 (1 ảnh đầu tiên): Cúi đầu
                    downIdle = sheet.getSubimage(0, 0, w, h);
                    leftIdle = sheet.getSubimage(w, 0, w, h);
                    rightIdle = sheet.getSubimage(w * 2, 0, w, h);
                    upIdle = sheet.getSubimage(w * 3, 0, w, h);

                    bowDown = sheet.getSubimage(0, h, w, h); // Lấy ảnh cúi đầu ở dòng 2
                    break;

                case 2:
                    // [CUT TYPE 2] - Chuẩn Phụ Tá (Tóc cam)
                    // Chỉ có 1 dòng (4 ảnh): Xuống, Trái, Phải, Lên
                    downIdle = sheet.getSubimage(0, 0, w, h);
                    leftIdle = sheet.getSubimage(w, 0, w, h);
                    rightIdle = sheet.getSubimage(w * 2, 0, w, h);
                    upIdle = sheet.getSubimage(w * 3, 0, w, h);
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void update() {
        if (isBowing) {
            bowCounter++;
            if (bowCounter > 45) { // 45 frame = khoảng 0.75 giây
                isBowing = false;
                bowCounter = 0;
            }
        }

        // =========================================================
        // LOGIC AI: DI CHUYỂN TRONG KHU VỰC CHỈ ĐỊNH
        // =========================================================
        if (!gp.dialogM.isActive) {

            // 1. NẾU NPC ĐANG TRONG TRẠNG THÁI "BƯỚC ĐI" -> Tịnh tiến tọa độ liên tục
            if (isMoving) {
                switch (direction) {
                    case "up": worldY -= speed; break;
                    case "down": worldY += speed; break;
                    case "left": worldX -= speed; break;
                    case "right": worldX += speed; break;
                }

                pixelCounter += speed;

                // Tạo animation bước đi (đảo spriteNum 1 và 2 liên tục)
                spriteCounter++;
                if (spriteCounter > 15) { // Tốc độ đập nhịp chân
                    spriteNum = (spriteNum == 1) ? 2 : 1;
                    spriteCounter = 0;
                }

                // Nếu đã đi đủ 1 ô lưới (ví dụ 48 pixel) -> Dừng lại
                if (pixelCounter >= gp.tileSize) {
                    isMoving = false;
                    pixelCounter = 0;
                    spriteNum = 1; // Trả về dáng đứng im

                    // Căn lại tọa độ cho tròn trịa với ô lưới (chống sai số)
                    worldX = Math.round((float) worldX / gp.tileSize) * gp.tileSize;
                    worldY = Math.round((float) worldY / gp.tileSize) * gp.tileSize;
                }
            }
            // 2. NẾU NPC ĐANG ĐỨNG IM -> Suy nghĩ xem có nên đi tiếp không
            else {
                // TRƯỜNG HỢP A: NPC TĨNH (Không cấu hình khu vực)
                if (!canRoam) {
                    int dx = (worldX + gp.tileSize / 2) - (gp.player.worldX + gp.tileSize / 2);
                    int dy = (worldY + gp.tileSize / 2) - (gp.player.worldY + gp.tileSize / 2);
                    double distance = Math.sqrt(dx * dx + dy * dy);

                    if (distance > gp.tileSize * 16) {
                        direction = defaultDirection;
                    }
                }
                // TRƯỜNG HỢP B: NPC ĐỘNG
                else {
                    actionLockCounter++;

                    if (actionLockCounter >= 90) { // Mỗi 2 giây đổi hướng 1 lần
                        java.util.Random random = new java.util.Random();
                        int i = random.nextInt(100) + 1;

                        int currentGlobalCol = Math.floorDiv(worldX, gp.tileSize);
                        int currentGlobalRow = Math.floorDiv(worldY, gp.tileSize);
                        int currentLocalCol = Math.floorMod(currentGlobalCol, gp.maxWorldCol);
                        int currentLocalRow = Math.floorMod(currentGlobalRow, gp.maxWorldRow);

                        int nextCol = currentLocalCol;
                        int nextRow = currentLocalRow;

                        // 90% tỷ lệ muốn di chuyển, 10% tỷ lệ chỉ đứng im nhìn quanh
                        if (i <= 22) { direction = "up"; nextRow--; }
                        else if (i > 22 && i <= 45) { direction = "down"; nextRow++; }
                        else if (i > 45 && i <= 67) { direction = "left"; nextCol--; }
                        else if (i > 67 && i <= 90) { direction = "right"; nextCol++; }
                        else {
                            actionLockCounter = 0;
                            return; // Nghỉ tay (10% cơ hội)
                        }

                        // =========================================================
                        // [THÊM MỚI] NẾU LÀ NPC "CHỈ QUAY ĐẦU" -> DỪNG LẠI TẠI ĐÂY
                        // =========================================================
                        if (turnOnly) {
                            actionLockCounter = 0;
                            return; // Đã quay mặt xong, thoát ra luôn, không cho bước đi!
                        }

                        boolean canMove = true;

                        // [RÀO CHẮN ẢO] Nếu lọt ra ngoài chuồng -> Cấm đi, bắt quay mặt lại
                        if (nextCol < minCol) { direction = "right"; canMove = false; }
                        else if (nextCol > maxCol) { direction = "left"; canMove = false; }
                        else if (nextRow < minRow) { direction = "down"; canMove = false; }
                        else if (nextRow > maxRow) { direction = "up"; canMove = false; }

                        // [CHỐNG ĐỤNG PLAYER] Không bước lên đầu người chơi
                        int pCol = Math.floorMod(Math.floorDiv(gp.player.worldX, gp.tileSize), gp.maxWorldCol);
                        int pRow = Math.floorMod(Math.floorDiv(gp.player.worldY, gp.tileSize), gp.maxWorldRow);
                        if (nextCol == pCol && nextRow == pRow) {
                            canMove = false;
                        }

                        // Nếu qua hết các bài test an toàn -> Bắt đầu bước chân đi!
                        if (canMove) {
                            isMoving = true;
                        }

                        actionLockCounter = 0;
                    }
                }
            }
        }

        // Hàm này sẽ dùng để xử lý AI đi lại hoặc hoạt ảnh cúi chào (sẽ viết sâu hơn sau)
        // Ví dụ: Đảo qua lại giữa spriteNum 1 và 2 để tạo animation bước đi
    }

    public void draw(Graphics2D g2) {
        // Tính toán tọa độ vẽ trên màn hình dựa vào vị trí của Player (Camera)
        int screenX = worldX - gp.player.worldX + gp.player.screenX;
        int screenY = worldY - gp.player.worldY + gp.player.screenY;

        // Điều chỉnh cho nhân vật đứng vừa vặn với ô lưới 16x16 (vẽ dịch lên trên)
        int drawY = screenY - (characterHeight - gp.tileSize);

        BufferedImage image = null;

        // Nếu là Y tá và đang được gọi lệnh cúi chào
        if (cutType == 1 && isBowing) {
            image = bowDown;
        }
        else {
            // [THAY ĐỔI CHÍNH] Render ảnh bước chân nếu isMoving = true
            switch (direction) {
                case "up":
                    if (!isMoving) image = upIdle;
                    else image = (spriteNum == 1) ? up1 : up2;
                    break;
                case "down":
                    if (!isMoving) image = downIdle;
                    else image = (spriteNum == 1) ? down1 : down2;
                    break;
                case "left":
                    if (!isMoving) image = leftIdle;
                    else image = (spriteNum == 1) ? left1 : left2;
                    break;
                case "right":
                    if (!isMoving) image = rightIdle;
                    else image = (spriteNum == 1) ? right1 : right2;
                    break;
                default:
                    image = downIdle;
                    break;
            }
        }

        // Chỉ vẽ NPC nếu nó nằm trong khung nhìn của Camera
        if (worldX + gp.tileSize > gp.player.worldX - gp.player.screenX &&
                worldX - gp.tileSize < gp.player.worldX + gp.player.screenX &&
                worldY + gp.tileSize > gp.player.worldY - gp.player.screenY &&
                worldY - gp.tileSize < gp.player.worldY + gp.player.screenY) {

            if (image != null) {
                // Vẽ hình ảnh thật của NPC
                g2.drawImage(image, screenX, drawY, characterWidth, characterHeight, null);

                // =======================================================
                // [THÊM MỚI] VẼ ICON BÁO HIỆU TRAINER CHƯA BỊ ĐÁNH BẠI
                // =======================================================
                if (this.dialogId != null && !this.dialogId.isEmpty() && gp.trainerM != null) {
                    Trainer t = gp.trainerM.trainers.get(this.dialogId);

                    // Nếu đúng là Trainer và chưa bị đấm
                    if (t != null && !t.isDefeated) {
                        int floatOffset = (int) (Math.sin(gp.npcM.animCounter * 0.1) * 4); // Độ nảy

                        if (gp.npcM.fightIcon != null) {
                            int iconW = gp.npcM.fightIcon.getWidth() * 2;
                            int iconH = gp.npcM.fightIcon.getHeight() * 2;
                            int iconX = screenX + (characterWidth / 2) - (iconW / 2);
                            int iconY = drawY - iconH - 5 + floatOffset;
                            g2.drawImage(gp.npcM.fightIcon, iconX, iconY, iconW, iconH, null);
                        } else {
                            // FALLBACK: NẾU ẢNH BỊ LỖI, VẼ DẤU CHẤM THAN MÀU ĐỎ ĐỂ TEST LOGIC!
                            g2.setColor(Color.RED);
                            g2.fillOval(screenX + characterWidth / 2 - 4, drawY - 15 + floatOffset, 8, 8);
                            g2.fillRect(screenX + characterWidth / 2 - 3, drawY - 35 + floatOffset, 6, 16);
                        }
                    }
                }

                // Vẽ theo tọa độ offset của hitbox
                if (gp.eManager.showHitbox){
                    // =========================================================
                    // [THÊM MỚI] VẼ VÙNG DI CHUYỂN CỦA NPC (ROAMING AREA)
                    // =========================================================
                    // Chỉ vẽ nếu NPC có khả năng di chuyển và không phải loại "chỉ đứng quay đầu"
                    if (canRoam && !turnOnly) {

                        // 1. Tính tọa độ World của góc trên cùng bên trái của vùng di chuyển
                        int gridX = gp.tileM.worldLayouts.get(mapId).gridX;
                        int gridY = gp.tileM.worldLayouts.get(mapId).gridY;

                        int roamWorldX = (gridX * gp.maxWorldCol + minCol) * gp.tileSize;
                        int roamWorldY = (gridY * gp.maxWorldRow + minRow) * gp.tileSize;

                        // 2. Đổi tọa độ World sang tọa độ Screen (Màn hình)
                        int roamScreenX = roamWorldX - gp.player.worldX + gp.player.screenX;
                        int roamScreenY = roamWorldY - gp.player.worldY + gp.player.screenY;

                        // 3. Tính chiều rộng và chiều cao của vùng di chuyển (Tính bằng pixel)
                        // Phải cộng thêm 1 vì nếu minCol = 1, maxCol = 2 thì chiều rộng thực tế là 2 ô lưới
                        int roamWidth = (maxCol - minCol + 2) * gp.tileSize;
                        int roamHeight = (maxRow - minRow + 1) * gp.tileSize;

                        // --- A. VẼ NỀN FILL BÊN TRONG (MÀU XANH LÁ MỜ) ---
                        g2.setColor(GameUtils.getColor(0, 255, 0, 40)); // Màu RGB Xanh lá, Opacity 40/255 (Rất mờ)
                        g2.fillRect(roamScreenX, roamScreenY, roamWidth, roamHeight);

                        // --- B. VẼ VIỀN NÉT ĐỨT (MÀU VÀNG/CAM) ---
                        g2.setColor(Color.ORANGE);
                        // Tạo style nét đứt: [độ dài nét, độ dài khoảng trống]
                        float[] dashPattern = { 8.0f, 6.0f };
                        g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dashPattern, 0.0f));
                        g2.drawRect(roamScreenX, roamScreenY, roamWidth, roamHeight);
                    }

                    // =========================================================
                    // VẼ HITBOX MÀU ĐỎ ĐÃ ĐƯỢC CĂN CHỈNH
                    // =========================================================
                    g2.setColor(Color.RED);
                    g2.setStroke(new BasicStroke(3));
                    g2.drawRect(screenX + solidArea.x, drawY + solidArea.y, solidArea.width, solidArea.height);
                }
            }
        }
    }
}