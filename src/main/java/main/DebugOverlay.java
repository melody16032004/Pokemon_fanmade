package main;

import Entity.NPC;
import utils.GameUtils;

import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;

public class DebugOverlay {
    GamePanel gp;

    public DebugOverlay(GamePanel gp) {
        this.gp = gp;
    }

    public void draw(Graphics2D g2) {
        if (!gp.eManager.showHitbox) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setFont(new Font("Arial", Font.PLAIN, 16));
        FontMetrics fm = g2.getFontMetrics();

        // TÍNH TỶ LỆ ZOOM ĐỂ ĐỒNG BỘ TỌA ĐỘ VỚI MAP
        double scaleX = (double) gp.uiWidth / gp.screenWidth;
        double scaleY = (double) gp.uiHeight / gp.screenHeight;
        int scaledTileSize = (int) (gp.tileSize * scaleX);

        // =========================================================
        // 1. VẼ BONG BÓNG CHO PLAYER (NHÂN VẬT CHÍNH)
        // =========================================================
        drawBubble(g2, gp.player.worldX, gp.player.worldY, gp.player.screenX, gp.player.screenY, fm, scaleX, scaleY, scaledTileSize);

        // =========================================================
        // 2. VẼ BONG BÓNG CHO TẤT CẢ NPC (TRONG TẦM NHÌN)
        // =========================================================
        for (NPC npc : gp.npcM.npcs) {
            if (npc != null) {
                if (npc.worldX + gp.tileSize > gp.player.worldX - gp.player.screenX &&
                        npc.worldX - gp.tileSize < gp.player.worldX + gp.player.screenX &&
                        npc.worldY + gp.tileSize > gp.player.worldY - gp.player.screenY &&
                        npc.worldY - gp.tileSize < gp.player.worldY + gp.player.screenY) {

                    int rawScreenX = npc.worldX - gp.player.worldX + gp.player.screenX;
                    int rawScreenY = npc.worldY - gp.player.worldY + gp.player.screenY;

                    drawBubble(g2, npc.worldX, npc.worldY, rawScreenX, rawScreenY, fm, scaleX, scaleY, scaledTileSize);
                }
            }
        }
    }

    // =========================================================
    // HÀM DÙNG CHUNG: VẼ BONG BÓNG TỌA ĐỘ ĐỂ TRÁNH TRÙNG LẶP CODE
    // =========================================================
    private void drawBubble(Graphics2D g2, int worldX, int worldY, int rawScreenX, int rawScreenY, FontMetrics fm, double scaleX, double scaleY, int scaledTileSize) {
        // 1. Ép tọa độ khớp với UI (Đã zoom)
        int screenX = (int) (rawScreenX * scaleX);
        int screenY = (int) (rawScreenY * scaleY);

        int globalCol = Math.floorDiv(worldX, gp.tileSize);
        int globalRow = Math.floorDiv(worldY, gp.tileSize);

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

        int maxTextWidth = Math.max(fm.stringWidth(mapIdStr), Math.max(fm.stringWidth(textLocal), fm.stringWidth(textGlobal)));
        int lineHeight = fm.getHeight();

        int paddingX = 10;
        int paddingY = 8;
        int boxWidth = maxTextWidth + paddingX * 2;
        int boxHeight = (lineHeight * 3) + paddingY * 2;

        int boxX = screenX - (scaledTileSize * 2) + 5;
        int boxY = screenY - boxHeight - 50;

        // TẠO HÌNH BONG BÓNG CÓ ĐUÔI CHỈ VÀO ĐỐI TƯỢNG (SPEECH BUBBLE)
        int tipX = screenX + (scaledTileSize / 2) + 12; // Căn giữa thực thể
        int tipY = screenY - 40;                   // Mũi nhọn cách đầu 15px
        int baseY = boxY + boxHeight;
        int baseCenter = Math.max(boxX + 15, Math.min(tipX, boxX + boxWidth - 15));

        Polygon pointer = new Polygon();
        pointer.addPoint(baseCenter - 8, baseY); // Chân trái
        pointer.addPoint(baseCenter + 8, baseY); // Chân phải
        pointer.addPoint(tipX, tipY);            // Đỉnh chỉ xuống

        RoundRectangle2D.Float rect = new RoundRectangle2D.Float(boxX, boxY, boxWidth, boxHeight, 10, 10);
        Area bubble = new Area(rect);
        bubble.add(new Area(pointer));

        // VẼ KHUNG NỀN VÀ VIỀN TỪ HÌNH KHỐI
        g2.setColor(GameUtils.getColor(0, 0, 0, 160));
        g2.fill(bubble);

        g2.setColor(GameUtils.getColor(255, 255, 255, 80));
        g2.setStroke(new BasicStroke(1));
        g2.draw(bubble);

        // VẼ CHỮ BÊN TRONG BONG BÓNG
        int textStartX = boxX + paddingX;
        int textStartY = boxY + paddingY + fm.getAscent();

        g2.setColor(Color.BLACK);
        g2.drawString(mapIdStr, textStartX + 1, textStartY + 1);
        g2.drawString(textLocal, textStartX + 1, textStartY + lineHeight + 1);
        g2.drawString(textGlobal, textStartX + 1, textStartY + lineHeight * 2 + 1);

        g2.setColor(Color.YELLOW);
        g2.drawString(mapIdStr, textStartX, textStartY);
        g2.setColor(Color.WHITE);
        g2.drawString(textLocal, textStartX, textStartY + lineHeight);
        g2.drawString(textGlobal, textStartX, textStartY + lineHeight * 2);
    }
}