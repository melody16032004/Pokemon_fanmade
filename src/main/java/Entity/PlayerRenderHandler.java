package Entity;

import main.GamePanel;
import utils.GameUtils;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Objects;
import javax.imageio.ImageIO;

public class PlayerRenderHandler {
    Player player;
    GamePanel gp;

    public PlayerRenderHandler(Player player) {
        this.player = player;
        this.gp = player.gp;
    }

    public void getPlayerImage() {
        try {
            BufferedImage sheet_walk = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/sprite/boy/sprite_boy_walk.png")));
            int w = sheet_walk.getWidth() / 3;
            int h = sheet_walk.getHeight() / 4;

            player.down1 = sheet_walk.getSubimage(0, 0, w, h);
            player.downIdle = sheet_walk.getSubimage(w, 0, w, h);
            player.down2 = sheet_walk.getSubimage(w * 2, 0, w, h);

            player.up1 = sheet_walk.getSubimage(0, h, w, h);
            player.upIdle = sheet_walk.getSubimage(w, h, w, h);
            player.up2 = sheet_walk.getSubimage(w * 2, h, w, h);

            player.left1 = sheet_walk.getSubimage(0, h * 2, w, h);
            player.leftIdle = sheet_walk.getSubimage(w, h * 2, w, h);
            player.left2 = sheet_walk.getSubimage(w * 2, h * 2, w, h);

            player.right1 = sheet_walk.getSubimage(0, h * 3, w, h);
            player.rightIdle = sheet_walk.getSubimage(w, h * 3, w, h);
            player.right2 = sheet_walk.getSubimage(w * 2, h * 3, w, h);

            BufferedImage sheet_run = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/sprite/boy/sprite_boy_run.png")));
            player.runDown1 = sheet_run.getSubimage(0, 0, w, h);
            player.runDown2 = sheet_run.getSubimage(w * 2, 0, w, h);
            player.runUp1 = sheet_run.getSubimage(0, h, w, h);
            player.runUp2 = sheet_run.getSubimage(w * 2, h, w, h);
            player.runLeft1 = sheet_run.getSubimage(0, h * 2, w, h);
            player.runLeft2 = sheet_run.getSubimage(w * 2, h * 2, w, h);
            player.runRight1 = sheet_run.getSubimage(0, h * 3, w, h);
            player.runRight2 = sheet_run.getSubimage(w * 2, h * 3, w, h);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void draw(Graphics2D g2) {
        int drawY = player.screenY - (player.characterHeight - gp.tileSize);
        BufferedImage image = null;

        // =======================================================
        // HIỆU ỨNG HÌNH ẢNH NHẢY LÊN (PARABOLA VÀ BÓNG MỜ)
        // =======================================================
        if (player.isJumping) {
            float progress = (float) player.pixelCounter / (gp.tileSize * 3);

            // 1. HIỆU ỨNG LUỒNG GIÓ ĐẨY LÊN (0.0 -> 0.2)
            if (progress <= 0.2f) {
                float windProgress = progress / 0.2f;
                int windAlpha = (int) ((1.0f - windProgress) * 255);
                if (windAlpha > 255) windAlpha = 255;
                if (windAlpha < 0) windAlpha = 0;

                g2.setColor(GameUtils.getColor(255, 255, 255, windAlpha));

                int windY = player.screenY + gp.tileSize - 34;
                int riseSpeed = (int)(windProgress * 30);

                // [THÊM MỚI] Độ tạt ngang của gió. Càng bay lên cao càng dạt ra ngoài (tối đa 14 pixel)
                int windSpreadX = (int)(windProgress * 14);

                // Luồng giữa (bay thẳng đứng lên trên, không thay đổi X)
                g2.fillOval(player.screenX + player.characterWidth / 2 - 4, windY - riseSpeed, 8, 25);

                // Luồng bên TRÁI (bay lên và dạt dần sang TRÁI -> trừ đi windSpreadX)
                g2.fillOval(player.screenX + 6 - windSpreadX, windY - riseSpeed + 12, 6, 15);

                // Luồng bên PHẢI (bay lên và dạt dần sang PHẢI -> cộng thêm windSpreadX)
                g2.fillOval(player.screenX + player.characterWidth - 12 + windSpreadX, windY - riseSpeed + 12, 6, 15);
            }

            // Vẽ cái bóng đen hình bầu dục nằm lại trên mặt đất
            g2.setColor(GameUtils.getColor(0, 0, 0, 80));
            g2.fillOval(player.screenX + 4, player.screenY + gp.tileSize - 12, player.characterWidth - 8, 14);

            // ====================================================
            // Nhân vật đáp đất ở mốc 80% (Dành 20% thời gian cho bụi bay)
            // ====================================================
            float jumpProgress = progress / 0.80f;
            if (jumpProgress > 1.0f) jumpProgress = 1.0f; // Dính chặt xuống đất từ mốc 80%

            int MAX_JUMP_HEIGHT = 96;
            int jumpHeight = (int) (Math.sin(jumpProgress * Math.PI) * MAX_JUMP_HEIGHT);
            drawY -= jumpHeight;

            // 2. HIỆU ỨNG BỤI VĂNG (Bắt đầu từ 80% -> 100%)
            if (progress >= 0.80f) {
                float splashProgress = (progress - 0.80f) / 0.20f;

                int dustAlpha = (int) ((1.0f - splashProgress) * 255);
                if (dustAlpha > 255) dustAlpha = 255;
                if (dustAlpha < 0) dustAlpha = 0;

                g2.setColor(GameUtils.getColor(255, 255, 255, dustAlpha));

                int dustBaseX = player.screenX + player.characterWidth / 2;
                int dustBaseY = player.screenY + gp.tileSize - 5;

                int spread = (int) (splashProgress * 42);
                int lift = (int) (splashProgress * 20);

                g2.fillOval(dustBaseX - spread - 18, dustBaseY - lift, 16, 14);
                g2.fillOval(dustBaseX + spread + 2, dustBaseY - lift, 16, 14);
                g2.fillOval(dustBaseX - (spread / 2) - 12, dustBaseY + 5 - (lift / 2), 14, 10);
                g2.fillOval(dustBaseX + (spread / 2) - 2, dustBaseY + 5 - (lift / 2), 14, 10);
            }
        }

        int feetCol = Math.floorDiv(player.worldX + (gp.tileSize / 2), gp.tileSize);
        int feetRow = Math.floorDiv(player.worldY + gp.tileSize + 10, gp.tileSize);

        if (!player.isJumping && !gp.tileM.isWaterTile(feetCol, feetRow)
                && !gp.tileM.isIndoor(player.worldX, player.worldY)) {
            float shadowIntensity = gp.eManager.shadowLength * 0.4f;
            if (shadowIntensity > 0) {
                g2.setColor(GameUtils.getColor(0, 0, 0, shadowIntensity));

                int stretchX = (int) (gp.eManager.shadowDirection * gp.eManager.shadowLength * 20);
                int extraWidth = (int) (gp.eManager.shadowLength * 12);

                int shadowX = player.screenX + 4 + (stretchX < 0 ? stretchX : 0);
                int shadowY = player.screenY + gp.tileSize - 10;
                int shadowW = player.characterWidth - 8 + Math.abs(stretchX);
                int shadowH = 14;

                g2.fillOval(shadowX, shadowY, shadowW, shadowH);
            }
        }

        switch (player.direction) {
            case "up":
                if (!player.moving) image = player.upIdle;
                else { if (player.isRunning) image = (player.spriteNum == 1) ? player.runUp1 : player.runUp2; else image = (player.spriteNum == 1) ? player.up1 : player.up2; }
                break;
            case "down":
                if (!player.moving) image = player.downIdle;
                else { if (player.isRunning) image = (player.spriteNum == 1) ? player.runDown1 : player.runDown2; else image = (player.spriteNum == 1) ? player.down1 : player.down2; }
                break;
            case "left":
                if (!player.moving) image = player.leftIdle;
                else { if (player.isRunning) image = (player.spriteNum == 1) ? player.runLeft1 : player.runLeft2; else image = (player.spriteNum == 1) ? player.left1 : player.left2; }
                break;
            case "right":
                if (!player.moving) image = player.rightIdle;
                else { if (player.isRunning) image = (player.spriteNum == 1) ? player.runRight1 : player.runRight2; else image = (player.spriteNum == 1) ? player.right1 : player.right2; }
                break;
        }

        if (image != null) {
            if (gp.tileM.isWaterTile(feetCol, feetRow)) {
                java.awt.Composite originalComposite = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));

                g2.drawImage(
                        image,
                        player.screenX,
                        drawY + (player.characterHeight * 2) - 15,
                        player.characterWidth,
                        -player.characterHeight,
                        null
                );
                g2.setComposite(originalComposite);
            }

            g2.drawImage(image, player.screenX, drawY, player.characterWidth, player.characterHeight, null);

            // =========================================================
            // [THÊM MỚI VÀO ĐÂY]: GỌI HÀM VẼ ĐƯỜNG ĐI A*
            // =========================================================
            gp.pathFinder.draw(g2);

            // =========================================================
            // VẼ HITBOX HIỆN TẠI (MÀU XANH)
            // =========================================================
            g2.setColor(Color.BLUE);
            g2.setStroke(new BasicStroke(3));

            int currentBoxX = player.screenX;
            if (player.direction.equals("right")) {
                currentBoxX -= gp.tileSize; // Chỉnh X nếu quay phải
            }
            int currentBoxY = player.screenY - gp.tileSize;

            // Vẽ Hitbox (ô lưới) mà Player thực sự đang chiếm chỗ trên bản đồ.
            // Lưu ý: Dùng player.screenY (tọa độ lưới chuẩn), KHÔNG DÙNG drawY (tọa độ ảnh rướn lên)
            if(gp.eManager.showHitbox)
                g2.drawRect(player.screenX, player.screenY - gp.tileSize, gp.tileSize * 2, gp.tileSize * 2);

            // =========================================================
            // [THÊM MỚI] VẼ HITBOX TƯƠNG LAI (MÀU CAM/ĐEN - NÉT ĐỨT)
            // =========================================================
            int futureBoxX = currentBoxX;
            int futureBoxY = currentBoxY;

            // Dịch chuyển khung tương lai về phía trước 1 ô theo hướng nhìn
            switch (player.direction) {
                case "up": futureBoxY -= gp.tileSize; break;
                case "down": futureBoxY += gp.tileSize; break;
                case "left": futureBoxX -= gp.tileSize; break;
                case "right": futureBoxX += gp.tileSize * 2; break;
            }

            // =========================================================
            // [CẬP NHẬT] VẼ HITBOX TƯƠNG LAI (MÀU ĐEN/CAM - NÉT ĐỨT, CÓ FILL)
            // =========================================================

            // Tọa độ và kích thước ô vuông tương lai
            int futureRectX = futureBoxX + gp.tileSize / 2;
            int futureRectY = futureBoxY + gp.tileSize / 2;
            int futureRectW = gp.tileSize;
            int futureRectH = gp.tileSize;

            if(gp.eManager.showHitbox) {
                // 1. VẼ PHẦN FILL BÊN TRONG (BÁN TRONG SUỐT)
                // Dùng màu đen mờ (GameUtils.getColor(0, 0, 0, 80)) để tạo hiệu ứng "vùng tối/ảo"
                // Hoặc có thể thay bằng màu vàng/cam mờ (GameUtils.getColor(255, 200, 0, 60)) để nổi bật hơn
                g2.setColor(GameUtils.getColor(255, 0, 0, 142)); // Màu đen, Opacity ~30%
                g2.fillRect(futureRectX, futureRectY, futureRectW, futureRectH);

                // 2. THIẾT LẬP NÉT ĐỨT (SẮC NÉT/TƯƠNG LAI)
                // Dùng lại các thông số tinh chỉnh ban nãy: mỏng (1.0f), gạch ngắn ({ 4.0f, 2.0f })
                g2.setColor(Color.BLACK); // Màu nét đứt (thay bằng Cam nếu thích: GameUtils.getColor(255, 120, 0))
                float[] dashPattern = { 4.0f, 2.0f };
                g2.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dashPattern, 0.0f));

                // 3. VẼ NÉT ĐỨT (CHỒNG LÊN TRÊN PHẦN FILL)
                g2.drawRect(futureRectX, futureRectY, futureRectW, futureRectH);
            }

            // 4. QUAN TRỌNG: Trả lại nét liền mặc định ngay sau khi vẽ xong
            // để không làm lây nhiễm nét đứt sang các hệ thống vẽ khác!
            g2.setStroke(new BasicStroke(1));
        }

        /*
        g2.setFont(g2.getFont().deriveFont(20F));

        int globalCol = Math.floorDiv(player.worldX, gp.tileSize);
        int globalRow = Math.floorDiv(player.worldY, gp.tileSize);
        int localCol = Math.floorMod(globalCol, gp.maxWorldCol);
        int localRow = Math.floorMod(globalRow, gp.maxWorldRow);

        String textGlobal = "Global: " + globalCol + ", " + globalRow;
        String textLocal  = "Local:  " + localCol + ", " + localRow;

        int textX = player.screenX - 10;

        g2.setColor(Color.BLACK);
        g2.drawString(textLocal, textX + 1, drawY - 30 + 1);
        g2.drawString(textGlobal, textX + 1, drawY - 12 + 1);

        g2.setColor(Color.RED);
        g2.drawString(textLocal, textX, drawY - 30);
        g2.drawString(textGlobal, textX, drawY - 12);
        */
    }

    public void updateCamera() {
        player.screenX = gp.screenWidth / 2 - (gp.tileSize / 2);
        player.screenY = gp.screenHeight / 2 - (gp.tileSize / 2);

        int currentGridX = Math.floorDiv(player.worldX, gp.tileSize * gp.maxWorldCol);
        int currentGridY = Math.floorDiv(player.worldY, gp.tileSize * gp.maxWorldRow);

        int currentChunkWorldLeft = currentGridX * (gp.maxWorldCol * gp.tileSize);
        int currentChunkWorldRight = currentChunkWorldLeft + (gp.maxWorldCol * gp.tileSize);
        int currentChunkWorldTop = currentGridY * (gp.maxWorldRow * gp.tileSize);
        int currentChunkWorldBottom = currentChunkWorldTop + (gp.maxWorldRow * gp.tileSize);

        boolean hasLeftMap = gp.tileM.hasMapAtGrid(currentGridX - 1, currentGridY);
        boolean hasRightMap = gp.tileM.hasMapAtGrid(currentGridX + 1, currentGridY);
        boolean hasTopMap = gp.tileM.hasMapAtGrid(currentGridX, currentGridY - 1);
        boolean hasBottomMap = gp.tileM.hasMapAtGrid(currentGridX, currentGridY + 1);

        if (!hasLeftMap && player.worldX < currentChunkWorldLeft + player.screenX) {
            player.screenX = player.worldX - currentChunkWorldLeft;
        }

        int rightOffset = gp.screenWidth - player.screenX;
        if (!hasRightMap && player.worldX > currentChunkWorldRight - rightOffset) {
            player.screenX = gp.screenWidth - (currentChunkWorldRight - player.worldX);
        }

        if (!hasTopMap && player.worldY < currentChunkWorldTop + player.screenY) {
            player.screenY = player.worldY - currentChunkWorldTop;
        }

        int bottomOffset = gp.screenHeight - player.screenY;
        if (!hasBottomMap && player.worldY > currentChunkWorldBottom - bottomOffset) {
            player.screenY = gp.screenHeight - (currentChunkWorldBottom - player.worldY);
        }
    }
}