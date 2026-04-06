package Battle.VFX.Type;

import utils.GameUtils;

import java.awt.*;

public class DragonVFX {
    /// =======================================================
    /// ID 82: DRAGON RAGE (CƠN THỊNH NỘ CỦA RỒNG) - VERSION 2.0
    /// THIẾT KẾ MỚI: Tàn phá mặt đất nơi kẻ địch đứng.
    /// Hiệu ứng: Nứt đất, nổ cột lửa rồng dây chuyền dây chuyền dưới chân.
    /// =======================================================
    public static void drawDragonRage(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int totalFrames = 85; // Kéo dài thêm chút để 5 cột lửa nổ cho hết
        if (counter >= totalFrames) return;

        java.awt.geom.AffineTransform oldXForm = g2.getTransform();

        // -------------------------------------------------------
        // HIỆU ỨNG RUNG LẮC MÀN HÌNH CỤC BỘ (LOCAL SCREEN SHAKE)
        // -------------------------------------------------------
        if (counter >= 15 && counter < 60) {
            int shakeIntense = 12; // Rung bạo lực hơn
            shakeIntense = (int)(shakeIntense * (1.0f - (counter - 15) / 45.0f));
            int shakeX = (int)(Math.random() * (shakeIntense * 2) - shakeIntense);
            int shakeY = (int)(Math.random() * (shakeIntense * 2) - shakeIntense);
            g2.translate(shakeX, shakeY);
        }

        // ==========================================
        // 1. GIAI ĐOẠN 1: MẶT ĐẤT RẠN NỨT LAN RỘNG (0 - 25 frame)
        // ==========================================
        if (counter < 35) {
            float crackProg = Math.min(1.0f, counter / 15.0f); // 0.0 -> 1.0
            int crackAlpha = (int)(255 * (1.0f - Math.max(0f, (counter-15)/20.0f)));
            crackAlpha = Math.max(0, Math.min(255, crackAlpha));

            if (crackAlpha > 0) {
                g2.setStroke(new BasicStroke(4.0f * (1.0f - crackProg/2.0f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                // Hào quang trào lên từ vực sâu (Phóng to ra 150px)
                g2.setColor(GameUtils.getColor(138, 43, 226, crackAlpha)); // Blue Violet
                int glowR = (int)(50 + 100 * crackProg);
                g2.fillOval(defCx - glowR/2, defCy - glowR/2, glowR, glowR);

                // Vết nứt lan cực rộng (Lên tới 180px)
                g2.setColor(GameUtils.getColor(75, 0, 130, crackAlpha)); // Indigo
                int numCracks = 10; // Tăng số lượng vết nứt
                int maxCrackLen = (int)(80 + 100 * crackProg);
                for (int i = 0; i < numCracks; i++) {
                    double angle = (i * Math.PI * 2 / numCracks) + (counter * 0.02);
                    int startDist = (int)(20 * crackProg);

                    int startX = defCx + (int)(startDist * Math.cos(angle));
                    int startY = defCy + (int)(startDist * Math.sin(angle));
                    int endX = defCx + (int)(maxCrackLen * Math.cos(angle));
                    int endY = defCy + (int)(maxCrackLen * Math.sin(angle));

                    Polygon crackPoly = new Polygon();
                    crackPoly.addPoint(startX, startY);
                    int midX1 = (startX + endX) / 2 + (int)(Math.sin(counter * 0.5 + i) * 20);
                    int midY1 = (startY + endY) / 2 + (int)(Math.cos(counter * 0.5 + i) * 20);
                    crackPoly.addPoint(midX1, midY1);
                    crackPoly.addPoint(endX, endY);

                    g2.drawPolyline(crackPoly.xpoints, crackPoly.ypoints, crackPoly.npoints);
                }
            }
        }

        // ==========================================
        // 2. GIAI ĐOẠN 2: 5 CỘT LỬA RỒNG NỔ DIỆN RỘNG (15 - 65 frame)
        // Đẩy tọa độ các cột phụ ra xa tâm hơn rất nhiều
        // ==========================================
        int[][] eruptions = {
                {15, defCx, defCy, 200},                // Cột 1: Tâm điểm (Cao 200px)
                {20, defCx + 90, defCy - 40, 160},      // Cột 2: Góc trên phải (Đẩy ra xa 90px)
                {26, defCx - 100, defCy + 30, 170},     // Cột 3: Góc dưới trái (Đẩy ra xa 100px)
                {32, defCx + 80, defCy + 70, 150},      // Cột 4: Góc dưới phải
                {38, defCx - 80, defCy - 60, 140}       // Cột 5: Góc trên trái (THÊM MỚI BAO TRÙM ĐỊCH)
        };

        for (int i = 0; i < eruptions.length; i++) {
            int startF = eruptions[i][0];
            int cx = eruptions[i][1];
            int cy = eruptions[i][2];
            int maxH = eruptions[i][3];
            int duration = 25;

            if (counter >= startF && counter < startF + duration) {
                float erupProg = (counter - startF) / (float)duration;
                int erupAlpha = (int)(255 * (1.0f - erupProg));
                erupAlpha = Math.max(0, Math.min(255, erupAlpha));

                int currentH = (int)(maxH * Math.sin(erupProg * Math.PI));
                int currentW = (int)((maxH / 2.0f) * (1.0f - Math.pow(erupProg, 2)));

                // 1. Hào quang cột năng lượng Rồng
                g2.setColor(GameUtils.getColor(138, 43, 226, erupAlpha / 2));
                g2.fillOval(cx - currentW/2 - 20, cy - currentH, currentW + 40, currentH);

                // 2. Lõi plasma rực cháy
                Color innerC = (i % 2 == 0) ? GameUtils.getColor(220, 20, 60, erupAlpha) : GameUtils.getColor(255, 69, 0, erupAlpha);
                g2.setColor(innerC);
                g2.fillOval(cx - currentW/2, cy - currentH, currentW, currentH);

                g2.setColor(GameUtils.getColor(255, 255, 255, erupAlpha));
                g2.fillOval(cx - currentW/4, cy - currentH + 10, currentW/2, currentH - 20);

                // 3. Mảnh vỡ mặt đất văng xa hơn
                if (erupProg < 0.5) {
                    for (int p = 0; p < 8; p++) { // Tăng số lượng mảnh đá
                        double angle = (p * Math.PI * 2 / 8.0) + (counter * 0.1) + i;
                        int dist = (int)(20 + 100 * erupProg); // Văng tít ra xa 100px

                        int px = cx + (int)(dist * Math.cos(angle));
                        int py = cy - (currentH/2) + (int)(dist * Math.sin(angle));

                        g2.translate(px, py);
                        g2.rotate(angle);

                        g2.setColor(GameUtils.getColor(60, 40, 20, erupAlpha));
                        int[] debrisX = {-6, 0, 6, 0};
                        int[] debrisY = {0, -6, 0, 6};
                        g2.fillPolygon(debrisX, debrisY, 4);

                        g2.setTransform(oldXForm);
                    }
                }
            }
        }

        // ==========================================
        // 3. GIAI ĐOẠN 3: SÓNG DƯ CHẤN LAN TRÀN MÀN HÌNH (25 - 85 frame)
        // ==========================================
        if (counter >= 25) {
            float blastProg = (counter - 25) / 60.0f; // 0.0 -> 1.0
            int blastAlpha = (int)(255 * (1.0f - blastProg));
            blastAlpha = Math.max(0, Math.min(255, blastAlpha));

            // 1. Sóng xung kích đất lan tỏa (Sóng Tím đậm)
            g2.setColor(GameUtils.getColor(75, 0, 130, blastAlpha)); // Indigo
            g2.setStroke(new BasicStroke(8.0f * (1.0f - blastProg)));
            // Vòng sóng lan cực rộng lên tới 450px (Tràn ra mép bãi cỏ)
            int ringR = (int)(100 + 350 * blastProg);
            g2.drawOval(defCx - ringR/2, defCy - (ringR/4), ringR, ringR/2);

            // 2. Khói bụi lan tản mạn ra xung quanh
            g2.setColor(GameUtils.getColor(100, 80, 110, blastAlpha / 2));
            for (int i = 0; i < 8; i++) {
                double angle = (i * Math.PI * 2 / 8.0) + (counter * 0.05);
                int dist = (int)(50 + 150 * blastProg); // Khói lan rộng ra 150px
                int px = defCx + (int)(dist * Math.cos(angle));
                int py = defCy + (int)(dist * Math.sin(angle));
                int smokeSize = (int)(60 + 80 * blastProg);
                g2.fillOval(px - smokeSize/2, py - smokeSize/2, smokeSize, smokeSize);
            }
        }

        g2.setTransform(oldXForm);
    }








}
