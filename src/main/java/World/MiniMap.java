package World;

import main.GamePanel;
import utils.GameUtils;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;

public class MiniMap {
    GamePanel gp;
    public boolean visible = true;

    // --- CẤU HÌNH MINI-MAP ---
    int compassRadius = 80;
    int compassX = 20 + compassRadius;
    int compassY = 20 + compassRadius;
    // --- CACHE ĐỂ KHÔNG PHẢI TẠO MỚI 60FPS ---
    private Ellipse2D cachedCompassArea;
    private Paint cachedMetalGradient;
    private Ellipse2D cachedMapInnerArea;
    private RadialGradientPaint cachedFogPaint;
    private Font compassFont;

    // Bán kính vùng nhìn thấy trên Minimap
    int viewRadius = 10;

    public MiniMap(GamePanel gp) {
        this.gp = gp;

        // Khởi tạo các đồ nghề vẽ cố định ĐÚNG 1 LẦN DUY NHẤT lúc bật game
        compassFont = new Font("Arial", Font.BOLD, 14);
        cachedCompassArea = new Ellipse2D.Float(compassX - compassRadius, compassY - compassRadius, compassRadius * 2, compassRadius * 2);
        cachedMetalGradient = new GradientPaint(
                compassX - compassRadius, compassY - compassRadius, GameUtils.getColor(200, 180, 120),
                compassX + compassRadius, compassY + compassRadius, GameUtils.getColor(100, 80, 40)
        );
        cachedMapInnerArea = new Ellipse2D.Float(
                compassX - compassRadius + 5,
                compassY - compassRadius + 5,
                compassRadius * 2 - 10,
                compassRadius * 2 - 10
        );

        float[] fogDist = {0.85f, 1.0f};
        Color[] fogColors = {
                GameUtils.getColor(0, 0, 0, 0),
                GameUtils.getColor(220, 220, 220, 180)
        };
        cachedFogPaint = new RadialGradientPaint(compassX, compassY, compassRadius - 5, fogDist, fogColors);
    }

    public void draw(Graphics2D g2) {
        // NẾU ĐANG TRONG TRẬN BATTLE THÌ KHÔNG VẼ MINIMAP
        if (gp.battleM.inBattle) {
            return;
        }

        if (!visible || gp.tileM.isIndoor(gp.player.worldX, gp.player.worldY)) {
            return;
        }

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        // --- 1. VẼ VIỀN LA BÀN (KHUNG KIM LOẠI) ---
        // [TỐI ƯU HÓA]: Dùng đồ đã Cache, không xả rác nữa!
        g2.setPaint(cachedMetalGradient);
        g2.fill(cachedCompassArea);

        g2.setColor(GameUtils.getColor(255, 255, 255, 100));
        g2.setFont(compassFont);
        g2.drawString("N", compassX - 5, compassY - compassRadius + 15);
        g2.drawString("S", compassX - 5, compassY + compassRadius - 5);
        g2.drawString("W", compassX - compassRadius + 5, compassY + 5);
        g2.drawString("E", compassX + compassRadius - 15, compassY + 5);

        // --- 2. VẼ NỘI DUNG BẢN ĐỒ ---
        Shape oldClip = g2.getClip();
        g2.setClip(cachedMapInnerArea); // [TỐI ƯU HÓA]

        g2.setColor(Color.BLACK);
        g2.fill(cachedMapInnerArea); // [TỐI ƯU HÓA]

        double ratio = (double) compassRadius / (viewRadius * gp.tileSize);
        int drawSize = (int) Math.ceil(gp.tileSize * ratio);

        int cameraX = gp.player.worldX - gp.player.screenX;
        int cameraY = gp.player.worldY - gp.player.screenY;

        double centerWorldX = cameraX + gp.screenWidth / 2.0;
        double centerWorldY = cameraY + gp.screenHeight / 2.0;

        int centerCol = Math.floorDiv((int)centerWorldX, gp.tileSize);
        int centerRow = Math.floorDiv((int)centerWorldY, gp.tileSize);

        // 2.1 QUÉT VÀ VẼ Ô GẠCH
        for (int row = centerRow - viewRadius - 1; row <= centerRow + viewRadius + 1; row++) {
            for (int col = centerCol - viewRadius - 1; col <= centerCol + viewRadius + 1; col++) {
                int gridX = Math.floorDiv(col, gp.maxWorldCol);
                int gridY = Math.floorDiv(row, gp.maxWorldRow);
                MapChunk chunk = gp.tileM.getChunkAt(gridX, gridY);
                if (chunk != null) {
                    int localCol = Math.floorMod(col, gp.maxWorldCol);
                    int localRow = Math.floorMod(row, gp.maxWorldRow);
                    double tileWorldX = col * gp.tileSize;
                    double tileWorldY = row * gp.tileSize;
                    int drawX = (int) Math.round(compassX + (tileWorldX - centerWorldX) * ratio);
                    int drawY = (int) Math.round(compassY + (tileWorldY - centerWorldY) * ratio);
                    for (int i = 0; i < chunk.layers.length; i++) {
                        if (i == chunk.collisionLayerIndex) continue;
                        int tsId = chunk.layers[i].tilesetId;
                        int tileId = chunk.mapTileNum[i][localCol][localRow];
                        if (tileId != -1) {
                            int actualId = tileId - gp.tileM.idOffset;
                            if (actualId >= 0 && actualId < gp.tileM.tile[tsId].length
                                    && gp.tileM.tile[tsId][actualId] != null
                                    && gp.tileM.tile[tsId][actualId].image != null) {
                                BufferedImage img = gp.tileM.tile[tsId][actualId].image;
                                g2.drawImage(img, drawX, drawY, drawSize, drawSize, null);
                            }
                        }
                    }
                }
            }
        }

        // =================================================================
        // --- 2.2 TÍNH TỌA ĐỘ NGƯỜI CHƠI (Cần để làm tâm vòng sáng) ---
        // =================================================================
        double playerExactX = gp.player.worldX + (gp.tileSize / 2.0);
        double playerExactY = gp.player.worldY + (gp.tileSize / 2.0);

        int markerX = (int) Math.round(compassX + (playerExactX - centerWorldX) * ratio);
        int markerY = (int) Math.round(compassY + (playerExactY - centerWorldY) * ratio);

        int innerRadius = compassRadius - 5 - 8;
        double distance = Math.hypot(markerX - compassX, markerY - compassY);
        if (distance > innerRadius) {
            double angle = Math.atan2(markerY - compassY, markerX - compassX);
            markerX = compassX + (int) (innerRadius * Math.cos(angle));
            markerY = compassY + (int) (innerRadius * Math.sin(angle));
        }

        // =================================================================
        // --- 2.3 VẼ LỚP PHỦ NGÀY ĐÊM + VÒNG SÁNG ĐÈN (LANTERN GLOW) ---
        // =================================================================
        if (gp.eManager.filterColor.getAlpha() > 0) {
            Color nightColor = gp.eManager.filterColor;

            // Kiểm tra xem có đệ ruột hệ Lửa đi theo không
            boolean hasFireFollower = (gp.follower != null && gp.follower.currentPokemon != null && gp.follower.isFireType);

            if (hasFireFollower) {
                // Có hệ Lửa -> Vẽ quầng sáng Gradient tỏa ra từ tâm người chơi
                float[] lightDist = {0.0f, 0.4f, 1.0f};
                Color[] lightColors = {
                        GameUtils.getColor(0, 0, 0, 0), // Lõi sáng trong suốt
                        GameUtils.getColor(nightColor.getRed(), nightColor.getGreen(), nightColor.getBlue(), nightColor.getAlpha() / 2),
                        nightColor // Ngoài cùng hoàn toàn tối
                };

                float glowRadius = 30f;

                RadialGradientPaint nightPaint = new RadialGradientPaint(
                        markerX, markerY, glowRadius, lightDist, lightColors
                );

                g2.setPaint(nightPaint);
            } else {
                // Không có hệ Lửa -> Lấy luôn màu tối thui phủ lên toàn bộ Minimap
                g2.setColor(nightColor);
            }

            // Tiến hành tô màu phủ lên Minimap
            g2.fillRect(compassX - compassRadius, compassY - compassRadius, compassRadius * 2, compassRadius * 2);
        }

        // =================================================================
        // --- 2.4 VẼ HIỆU ỨNG SƯƠNG MÙ Ở VIỀN TRONG (FOG EFFECT) ---
        // =================================================================
        // [TỐI ƯU HÓA]: Lôi sương mù đã tạo sẵn ra vẽ
        g2.setPaint(cachedFogPaint);
        g2.fill(cachedMapInnerArea);

        // Hủy vùng cắt
        g2.setClip(oldClip);

        // =================================================================
        // --- 3. VẼ CON TRỎ NGƯỜI CHƠI SIÊU MƯỢT ---
        // =================================================================
        double pAngle = 0;
        switch (gp.player.direction) {
            case "up": pAngle = 0; break;
            case "down": pAngle = Math.PI; break;
            case "left": pAngle = -Math.PI / 2; break;
            case "right": pAngle = Math.PI / 2; break;
        }

        g2.rotate(pAngle, markerX, markerY);

        Path2D viewCone = new Path2D.Double();
        viewCone.moveTo(markerX, markerY - 16);
        viewCone.lineTo(markerX - 6, markerY);
        viewCone.lineTo(markerX + 6, markerY);
        viewCone.closePath();

        Paint coneGradient = new GradientPaint(
                markerX, markerY - 16, GameUtils.getColor(255, 255, 255, 200),
                markerX, markerY, GameUtils.getColor(255, 50, 50, 0)
        );
        g2.setPaint(coneGradient);
        g2.fill(viewCone);

        int dotRadius = 5;
        Ellipse2D dot = new Ellipse2D.Float(markerX - dotRadius, markerY - dotRadius, dotRadius * 2, dotRadius * 2);
        RadialGradientPaint dotPaint = new RadialGradientPaint(
                markerX - 1, markerY - 1, dotRadius + 2,
                new float[]{0.0f, 1.0f},
                new Color[]{GameUtils.getColor(255, 100, 100), GameUtils.getColor(150, 0, 0)}
        );
        g2.setPaint(dotPaint);
        g2.fill(dot);

        g2.setColor(Color.WHITE);
        // [TỐI ƯU HÓA]: Móc hàm Stroke hôm bữa anh em mình code ra xài để đỡ tốn rác RAM!
        g2.setStroke(GameUtils.getStroke(1.5f));
        g2.draw(dot);

        g2.setColor(GameUtils.getColor(255, 255, 255, 150));
        g2.fillOval(markerX - 2, markerY - 3, 4, 2);

        g2.rotate(-pAngle, markerX, markerY);

        // --- 4. VIỀN NGOÀI CÙNG ---
        g2.setColor(Color.WHITE);
        g2.setStroke(GameUtils.getStroke(3f)); // [TỐI ƯU HÓA]
        g2.draw(cachedCompassArea);
    }
}