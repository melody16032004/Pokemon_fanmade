package Entity;

import main.GamePanel;
import utils.GameUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class NPCManager {
    GamePanel gp;
    public List<NPC> npcs = new ArrayList<>();

    public BufferedImage fightIcon;
    public int animCounter = 0;

    private Map<NPC, String> sightStatusMap = new HashMap<>();

    // =======================================================
    // [THÊM MỚI] CÁC BIẾN QUẢN LÝ TRẠNG THÁI CUTSCENE BỊ BẮT
    // =======================================================
    public boolean isApproachingTrainer = false;
    public NPC targetTrainer = null;
    public String targetTrainerDirection = "";

    public NPCManager(GamePanel gp) {
        this.gp = gp;
        loadIcons();
        loadNPCs("/guide/npcs.csv");
    }

    private void loadIcons() {
        try {
            InputStream is = getClass().getResourceAsStream("/battle/menu/fight.png");
            if (is != null) {
                fightIcon = ImageIO.read(is);
            } else {
                System.out.println("❌ Cảnh báo: Không tìm thấy ảnh icon tại /battle/menu/fight.png");
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void loadNPCs(String filePath) {
        try {
            InputStream is = getClass().getResourceAsStream(filePath);
            if (is == null) {
                System.out.println("Cảnh báo: Không tìm thấy file cấu hình NPC tại " + filePath);
                return;
            }
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line;
            br.readLine();

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] data = line.split(",");

                if (data.length >= 8) {
                    int mapId = Integer.parseInt(data[0].trim());
                    int localCol = Integer.parseInt(data[1].trim());
                    int localRow = Integer.parseInt(data[2].trim());
                    String imagePath = data[3].trim();
                    int frameW = Integer.parseInt(data[4].trim());
                    int frameH = Integer.parseInt(data[5].trim());
                    int cutType = Integer.parseInt(data[6].trim());
                    String defaultDirection = data[7].trim().toLowerCase();

                    int minCol = 0, minRow = 0, maxCol = 0, maxRow = 0;
                    if (data.length >= 12) {
                        minCol = Integer.parseInt(data[8].trim());
                        minRow = Integer.parseInt(data[9].trim());
                        maxCol = Integer.parseInt(data[10].trim());
                        maxRow = Integer.parseInt(data[11].trim());
                    }
                    String dialogId = "";
                    if (data.length >= 13) dialogId = data[12].trim();

                    NPC newNpc = new NPC(gp, mapId, localCol, localRow, imagePath, frameW, frameH, cutType, defaultDirection, minCol, minRow, maxCol, maxRow, dialogId);

                    // =======================================================
                    // [THÊM MỚI] Đọc cột 14 lấy đường dẫn ảnh Battle Trainer
                    // =======================================================
                    if (data.length >= 14) {
                        newNpc.battleSpritePath = data[13].trim();
                    }

                    npcs.add(newNpc);
                }
            }
            br.close();
            System.out.println("Đã load thành công " + npcs.size() + " NPC!");
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void update() {
        animCounter++;

        // =======================================================
        // [ĐÃ SỬA LỖI LẶP THOẠI] ĐÓNG BĂNG THẾ GIỚI KHI CÓ SỰ KIỆN!
        // Tuyệt đối không cho NPC update AI, ngó ngoáy hay check Tầm nhìn
        // khi Player đang đọc thoại hoặc đang trong trận đấu!
        // =======================================================
        if (gp.dialogM.isActive || gp.battleM.inBattle || gp.battleM.isEncountering || gp.battleM.isExitingBattle) {
            return;
        }

        // KHÓA CỔ TRAINER ĐANG CHUẨN BỊ ĐÁNH NHAU
        if (isApproachingTrainer && targetTrainer != null) {
            targetTrainer.direction = targetTrainerDirection;
        }

        int playerCol = Math.floorDiv(gp.player.worldX, gp.tileSize);
        int playerRow = Math.floorDiv(gp.player.worldY, gp.tileSize);
        Rectangle playerRect = new Rectangle(gp.player.worldX, gp.player.worldY, gp.tileSize * 2, gp.tileSize * 2);

        for (NPC npc : npcs) {
            if (npc != null) {
                int npcCol = Math.floorDiv(npc.worldX, gp.tileSize);
                int npcRow = Math.floorDiv(npc.worldY, gp.tileSize);

                int colDistance = Math.abs(playerCol - npcCol);
                int rowDistance = Math.abs(playerRow - npcRow);

                if (colDistance <= 17 && rowDistance <= 17) {

                    // Nếu NPC này ĐANG LÀ MỤC TIÊU thì KHÔNG CHO UPDATE AI tự do nữa
                    if (isApproachingTrainer && npc == targetTrainer) {
                        // Đứng im chờ bị đấm!
                    } else {
                        npc.update();
                    }

                    // Quét Tầm nhìn bằng Laze
                    if (!isApproachingTrainer && npc.dialogId != null && !npc.dialogId.isEmpty() && gp.trainerM != null) {
                        Trainer t = gp.trainerM.trainers.get(npc.dialogId);

                        if (t != null && !t.isDefeated) {
                            Rectangle upRect = new Rectangle(npc.worldX, npc.worldY - (t.sightUp * gp.tileSize), gp.tileSize * 2, t.sightUp * gp.tileSize);
                            Rectangle downRect = new Rectangle(npc.worldX, npc.worldY + gp.tileSize, gp.tileSize * 2, t.sightDown * gp.tileSize);
                            Rectangle leftRect = new Rectangle(npc.worldX - (t.sightLeft * gp.tileSize), npc.worldY - gp.tileSize, t.sightLeft * gp.tileSize, gp.tileSize * 2);
                            Rectangle rightRect = new Rectangle(npc.worldX + gp.tileSize * 2, npc.worldY - gp.tileSize, t.sightRight * gp.tileSize, gp.tileSize * 2);

                            boolean inOrange = false;
                            boolean inRed = false;

                            if (t.sightUp > 0 && upRect.intersects(playerRect)) {
                                inOrange = true;
                                if (npc.direction.equals("up")) inRed = true;
                            }
                            if (t.sightDown > 0 && downRect.intersects(playerRect)) {
                                inOrange = true;
                                if (npc.direction.equals("down")) inRed = true;
                            }
                            if (t.sightLeft > 0 && leftRect.intersects(playerRect)) {
                                inOrange = true;
                                if (npc.direction.equals("left")) inRed = true;
                            }
                            if (t.sightRight > 0 && rightRect.intersects(playerRect)) {
                                inOrange = true;
                                if (npc.direction.equals("right")) inRed = true;
                            }

                            String currentStatus = "NONE";
                            if (inRed) currentStatus = "FIGHT";
                            else if (inOrange) currentStatus = "WARNING";

                            String lastStatus = sightStatusMap.getOrDefault(npc, "NONE");

                            if (!currentStatus.equals(lastStatus)) {
                                if (currentStatus.equals("FIGHT")) {
                                    System.out.println("❗ FIGHT: Đã bị bắt! Bắt đầu trích xuất đi bộ cưỡng chế...");

                                    isApproachingTrainer = true;
                                    targetTrainer = npc;
                                    targetTrainerDirection = npc.direction;

                                    if (gp.pathFinder != null && gp.pathFinder.pathList != null) gp.pathFinder.pathList.clear();
                                    gp.player.onPath = false;
                                    gp.player.autoWalking = false;
                                    gp.player.keyH.upPressed = false;
                                    gp.player.keyH.downPressed = false;
                                    gp.player.keyH.leftPressed = false;
                                    gp.player.keyH.rightPressed = false;
                                    gp.mouseH.mousePressed = false;

                                    break;
                                }
                                else if (currentStatus.equals("WARNING")) {
                                    System.out.println("⚠️ WARNING: Player đang ở trong tầm nhìn CAM của Trainer [" + t.name + "]");
                                }
                                sightStatusMap.put(npc, currentStatus);
                            }
                        }
                    }
                }
            }
        }
    }

    public void draw(Graphics2D g2) {
        for (NPC npc : npcs) {
            // Biến tọa độ màn hình chung cho toàn bộ khối code
            int screenX = npc.worldX - gp.player.worldX + gp.player.screenX;
            int screenY = npc.worldY - gp.player.worldY + gp.player.screenY;

            // =========================================================
            // 1. VẼ HITBOX VÀ TẦM NHÌN CỦA TRAINER
            // =========================================================
            if (gp.eManager.showHitbox && npc.dialogId != null && !npc.dialogId.isEmpty() && gp.trainerM != null) {
                Trainer t = gp.trainerM.trainers.get(npc.dialogId);

                if (t != null && !t.isDefeated) {

                    g2.setColor(GameUtils.getColor(255, 165, 0, 80));
                    if (t.sightUp > 0) g2.fillRect(screenX, screenY - (t.sightUp * gp.tileSize), gp.tileSize * 2, t.sightUp * gp.tileSize);
                    if (t.sightDown > 0) g2.fillRect(screenX, screenY + gp.tileSize, gp.tileSize * 2, t.sightDown * gp.tileSize);
                    if (t.sightLeft > 0) g2.fillRect(screenX - (t.sightLeft * gp.tileSize), screenY - gp.tileSize, t.sightLeft * gp.tileSize, gp.tileSize * 2);
                    if (t.sightRight > 0) g2.fillRect(screenX + gp.tileSize * 2, screenY - gp.tileSize, t.sightRight * gp.tileSize, gp.tileSize * 2);

                    g2.setColor(GameUtils.getColor(255, 0, 0, 150));
                    switch (npc.direction) {
                        case "up":
                            if (t.sightUp > 0) g2.fillRect(screenX, screenY - (t.sightUp * gp.tileSize), gp.tileSize*2, t.sightUp * gp.tileSize);
                            break;
                        case "down":
                            if (t.sightDown > 0) g2.fillRect(screenX, screenY + gp.tileSize, gp.tileSize*2, t.sightDown * gp.tileSize);
                            break;
                        case "left":
                            if (t.sightLeft > 0) g2.fillRect(screenX - (t.sightLeft * gp.tileSize), screenY - gp.tileSize, t.sightLeft * gp.tileSize, gp.tileSize*2);
                            break;
                        case "right":
                            if (t.sightRight > 0) g2.fillRect(screenX + gp.tileSize * 2, screenY - gp.tileSize, t.sightRight * gp.tileSize, gp.tileSize*2);
                            break;
                    }

                    g2.setColor(Color.BLACK);
                    g2.setStroke(new BasicStroke(1));
                    switch (npc.direction) {
                        case "up":
                            if (t.sightUp > 0) g2.drawRect(screenX, screenY - (t.sightUp * gp.tileSize), gp.tileSize*2, t.sightUp * gp.tileSize);
                            break;
                        case "down":
                            if (t.sightDown > 0) g2.drawRect(screenX, screenY + gp.tileSize, gp.tileSize*2, t.sightDown * gp.tileSize);
                            break;
                        case "left":
                            if (t.sightLeft > 0) g2.drawRect(screenX - (t.sightLeft * gp.tileSize), screenY - gp.tileSize, t.sightLeft * gp.tileSize, gp.tileSize*2);
                            break;
                        case "right":
                            if (t.sightRight > 0) g2.drawRect(screenX + gp.tileSize * 2, screenY - gp.tileSize, t.sightRight * gp.tileSize, gp.tileSize*2);
                            break;
                    }
                }
            }

            // =========================================================
            // 2. VẼ BIỂU TƯỢNG FIGHT ICON
            // =========================================================
            if (fightIcon != null && npc.dialogId != null && !npc.dialogId.isEmpty() && gp.trainerM != null) {
                Trainer t = gp.trainerM.trainers.get(npc.dialogId);

                if (t != null && !t.isDefeated) {
                    if (npc.worldX + gp.tileSize > gp.player.worldX - gp.player.screenX &&
                            npc.worldX - gp.tileSize < gp.player.worldX + gp.player.screenX &&
                            npc.worldY + gp.tileSize > gp.player.worldY - gp.player.screenY &&
                            npc.worldY - gp.tileSize < gp.player.worldY + gp.player.screenY) {

                        int drawY = screenY - (npc.characterHeight - gp.tileSize);
                        int floatOffset = (int) (Math.sin(animCounter * 0.1) * 4);
                        int iconW = fightIcon.getWidth() * 2;
                        int iconH = fightIcon.getHeight() * 2;
                        int iconX = screenX + (npc.characterWidth / 2) - (iconW / 2);
                        int iconY = drawY - iconH - 5 + floatOffset;

                        g2.drawImage(fightIcon, iconX, iconY, iconW, iconH, null);
                    }
                }
            }

            // =========================================================
            // 3. VẼ DEBUG TỌA ĐỘ LÊN ĐẦU NPC (CÓ KHUNG NỀN MỜ)
            // =========================================================
            /*
            if (gp.eManager.showHitbox) {
                // ---------------------------------------------------------
                // BƯỚC 0: [THÊM MỚI] BẬT KHỬ RĂNG CƯA VÀ NÉT CHỮ XỊN
                // ---------------------------------------------------------
                // Bật khử răng cưa cho nét vẽ hình (khung bo góc)
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Bật khử răng cưa chuyên biệt cho chữ (giúp nét Arial Plain 20 cực kỳ sắc nét)
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                // Ưu tiên chất lượng vẽ nét chữ cao nhất
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                // Tính tọa độ Global và Local (Giữ nguyên logic cực chuẩn của sếp)
                int globalCol = Math.floorDiv(npc.worldX, gp.tileSize);
                int globalRow = Math.floorDiv(npc.worldY, gp.tileSize);

                int gridX = Math.floorDiv(globalCol, gp.maxWorldCol);
                int gridY = Math.floorDiv(globalRow, gp.maxWorldRow);

                int localCol = Math.floorMod(globalCol, gp.maxWorldCol);
                int localRow = Math.floorMod(globalRow, gp.maxWorldRow);

                String mapIdStr = "Map ID: N/A";
                var chunk = gp.tileM.getChunkAt(gridX, gridY);
                if (chunk != null) {
                    mapIdStr = "Map ID: " + chunk.mapId;
                }

                String textLocal = "Local: " + localCol + ", " + localRow;
                String textGlobal = "Global: " + globalCol + ", " + globalRow;

                // Cài đặt Font chữ (Giữ nguyên Arial PLAIN 20 theo user snippet, nhưng giờ đã có khử răng cưa nên nét đẹp)
                g2.setFont(new Font("Arial", Font.PLAIN, 20));
                FontMetrics fm = g2.getFontMetrics();

                // ---------------------------------------------------------
                // BƯỚC A: TÍNH TOÁN KÍCH THƯỚC KHUNG NỀN (TỰ ĐỘNG CO GIÃN)
                // ---------------------------------------------------------
                // 1. Tìm dòng chữ dài nhất để làm chiều rộng khung
                int maxTextWidth = Math.max(fm.stringWidth(mapIdStr), Math.max(fm.stringWidth(textLocal), fm.stringWidth(textGlobal)));
                int lineHeight = fm.getHeight(); // Chiều cao của 1 dòng chữ

                // 2. Đệm thêm khoảng trống (Padding) cho đẹp
                int paddingX = 10;
                int paddingY = 8;
                int boxWidth = maxTextWidth + paddingX * 2;
                int boxHeight = (lineHeight * 3) + paddingY * 2;

                // ---------------------------------------------------------
                // 3. [ĐÃ SỬA] TÍNH TOẠ ĐỘ LỆCH UP-RIGHT (TRÊN BÊN PHẢI)
                // ---------------------------------------------------------
                // Cũ: Centers horizontally.
                // Mới: Đẩy lùi về bên phải. Bắt đầu lề trái khung từ tâm NPC lệch phải 10px
                int boxX = screenX - (gp.tileSize*2) + 15;

                // Cũ: - 15 offset.
                // Mới: Đẩy lên cao hơn. - 30px offset thay vì 15px
                int boxY = screenY - boxHeight - 40;

                // ---------------------------------------------------------
                // BƯỚC B: VẼ KHUNG NỀN BO GÓC TRONG SUỐT (NÉT ĐÃ MƯỢT NHỜ AA)
                // ---------------------------------------------------------
                g2.setColor(GameUtils.getColor(0, 0, 0, 160)); // Màu đen, độ mờ 160 (Nhìn xuyên thấu nhẹ)
                g2.fillRoundRect(boxX, boxY, boxWidth, boxHeight, 10, 10); // Bo góc 10px

                // Vẽ thêm một cái viền trắng mờ để tạo cảm giác Box nổi lên (Tùy chọn, nhìn rất sang)
                g2.setColor(GameUtils.getColor(255, 255, 255, 80));
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(boxX, boxY, boxWidth, boxHeight, 10, 10);

                // ---------------------------------------------------------
                // BƯỚC C: VẼ 3 DÒNG CHỮ VÀO TRONG KHUNG (NÉT ĐÃ SẮC NHỜ AA)
                // ---------------------------------------------------------
                int textStartX = boxX + paddingX;
                // fm.getAscent() giúp chữ in từ trên xuống không bị lẹm ra ngoài khung
                int textStartY = boxY + paddingY + fm.getAscent();

                // Vẽ Đổ bóng đen (Drop Shadow) cho chữ nổi bần bật
                g2.setColor(Color.BLACK);
                g2.drawString(mapIdStr, textStartX + 1, textStartY + 1);
                g2.drawString(textLocal, textStartX + 1, textStartY + lineHeight + 1);
                g2.drawString(textGlobal, textStartX + 1, textStartY + lineHeight * 2 + 1);

                // Vẽ Chữ chính (Trắng / Vàng)
                g2.setColor(Color.YELLOW);
                g2.drawString(mapIdStr, textStartX, textStartY);
                g2.setColor(Color.WHITE);
                g2.drawString(textLocal, textStartX, textStartY + lineHeight);
                g2.drawString(textGlobal, textStartX, textStartY + lineHeight * 2);
            }
            */
        }
    }
}