package Battle.VFX.Type;

import utils.GameUtils;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;

import static Battle.VFX.VFXHelper.clampProgress;
import static Battle.VFX.VFXHelper.easeOutQuart;

public class ElectricVFX {
    /// =======================================================
    /// CHIÊU THUNDER SHOCK (ID 84) - TIA SÉT NGOẰN NGOÈO & TIA LỬA ĐIỆN
    /// =======================================================
    public static void drawThunderShock(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxDuration = 40;
        if (counter > maxDuration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();

        // Khóa tử Alpha chống Crash (Fade out ở 10 frame cuối)
        float alpha = 1.0f;
        if (counter > 30) {
            alpha = 1.0f - (counter - 30) / 10f;
        }
        alpha = Math.max(0f, Math.min(1.0f, alpha));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // =========================================================
        // 1. VẼ CHÙM TIA SÉT (3 - 5 TIA CÙNG LÚC)
        // =========================================================
        if (counter <= 20) {
            java.util.Random rand = new java.util.Random(84 + (counter / 3));

            // Hiệu ứng chớp tắt liên tục
            if (counter % 3 != 0) {
                // Random số lượng tia sét mỗi nhịp chớp (Từ 3 đến 5 tia)
                int numBolts = 3 + rand.nextInt(3);

                for (int b = 0; b < numBolts; b++) {
                    java.awt.geom.Path2D.Double bolt = new java.awt.geom.Path2D.Double();

                    // Điểm xuất phát: Lan rộng xung quanh người ra đòn
                    int startX = atkCx + (rand.nextInt(60) - 30);
                    int startY = atkCy + (rand.nextInt(60) - 30);
                    bolt.moveTo(startX, startY);

                    // Điểm chạm đích: Giăng lưới bao phủ toàn thân kẻ địch
                    int endX = defCx + (rand.nextInt(100) - 50);
                    int endY = defCy + (rand.nextInt(100) - 50);

                    // Vector pháp tuyến tạo độ zíc-zắc
                    double dx = endX - startX;
                    double dy = endY - startY;
                    double length = Math.sqrt(dx*dx + dy*dy);
                    double normalX = -dy / length;
                    double normalY = dx / length;

                    // Mỗi tia có số khúc gấp khúc ngẫu nhiên
                    int segments = 4 + rand.nextInt(3);
                    for (int i = 1; i <= segments; i++) {
                        double t = (double) i / segments;
                        double px = startX + dx * t;
                        double py = startY + dy * t;

                        if (i < segments) {
                            int jitter = rand.nextInt(80) - 40; // Độ giật ngang
                            px += normalX * jitter;
                            py += normalY * jitter;
                        }
                        bolt.lineTo(px, py);
                    }

                    // Độ dày ngẫu nhiên để tia to tia nhỏ chân thật
                    int auraThickness = 6 + rand.nextInt(4);
                    int coreThickness = 3 + rand.nextInt(3);

                    // Vẽ Lớp 1: Aura (Màu Vàng Cam)
                    g2.setStroke(new BasicStroke(auraThickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(GameUtils.getColor(255, 165, 0, 150));
                    g2.draw(bolt);

                    // Vẽ Lớp 2: Lõi dòng điện (Màu Vàng chanh)
                    g2.setStroke(new BasicStroke(coreThickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(Color.YELLOW);
                    g2.draw(bolt);

                    // Vẽ Lớp 3: Tâm điện cực nóng (Trắng)
                    g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(Color.WHITE);
                    g2.draw(bolt);

                    // ĐIỂM NỔ TẠI MỤC TIÊU (Mỗi tia sét cắm vào 1 điểm nổ nhỏ)
                    g2.setColor(GameUtils.getColor(255, 255, 0, 180));
                    g2.fillOval(endX - 15, endY - 10, 30, 20);
                    g2.setColor(Color.WHITE);
                    g2.fillOval(endX - 8, endY - 5, 16, 10);
                }
            }
        }

        // =========================================================
        // 2. VẼ TIA LỬA ĐIỆN VĂNG XUNG QUANH (Tăng số lượng)
        // =========================================================
        if (counter > 4) {
            int sparkAge = counter - 4;
            float sparkAlpha = 1.0f - (sparkAge / 30f);
            sparkAlpha = Math.max(0f, Math.min(1.0f, sparkAlpha * alpha));

            if (sparkAlpha > 0) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, sparkAlpha));
                g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                java.util.Random sparkRand = new java.util.Random(8484);

                // Tăng lên 15 vệt lửa văng ra cho hoành tráng
                for (int i = 0; i < 15; i++) {
                    int angleDeg = i * 24 + sparkRand.nextInt(20);
                    double angle = Math.toRadians(angleDeg);

                    int speed = 4 + sparkRand.nextInt(5); // Bay nhanh hơn
                    int dist = sparkAge * speed;

                    int sx = defCx + (int)(Math.cos(angle) * dist);
                    int sy = defCy + (int)(Math.sin(angle) * dist);

                    int ex = sx + (int)(Math.cos(angle) * 12);
                    int ey = sy + (int)(Math.sin(angle) * 12);

                    if (sparkRand.nextBoolean()) g2.setColor(Color.YELLOW);
                    else g2.setColor(Color.WHITE);

                    g2.drawLine(sx, sy, ex, ey);
                }
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU THUNDER WAVE (ID 86) - MÀU ĐIỆN QUANG CỰC ĐẬM ĐÀ
    /// =======================================================
    public static void drawThunderWave(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int flyDuration = 25;
        int maxDuration = 60;

        if (counter > maxDuration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();

        float globalAlpha = 1.0f;
        if (counter > maxDuration - 15) {
            globalAlpha = 1.0f - (counter - (maxDuration - 15)) / 15f;
        }
        globalAlpha = Math.max(0f, Math.min(1.0f, globalAlpha));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));

        // =========================================================
        // GIAI ĐOẠN 1: PHÓNG SÓNG ĐIỆN (MÀU ĐẬM)
        // =========================================================
        if (counter <= flyDuration + 10) {
            float progress = Math.min(1.0f, (float) counter / flyDuration);

            int currentX = (int) (atkCx + (defCx - atkCx) * progress);
            int currentY = (int) (atkCy + (defCy - atkCy) * progress);

            for (int i = 0; i < 4; i++) {
                int ringAge = counter - (i * 5);

                // Tăng tuổi thọ của vòng sóng để nó giữ màu đậm lâu hơn
                if (ringAge > 0 && ringAge < 25) {
                    // Ép cho sóng không bị mờ sớm (chỉ mờ ở 10 frame cuối của vòng)
                    float ringAlpha = (ringAge > 15) ? 1.0f - ((ringAge - 15) / 10f) : 1.0f;
                    ringAlpha = Math.max(0f, Math.min(1.0f, ringAlpha * globalAlpha));
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, ringAlpha));

                    int radiusX = 10 + ringAge * 5;
                    int radiusY = 20 + ringAge * 8;

                    // [NÂNG CẤP] Tăng độ dày (Stroke 6) và dùng màu cực gắt
                    g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    if (i % 2 == 0) g2.setColor(GameUtils.getColor(255, 215, 0)); // Vàng óng (Gold)
                    else g2.setColor(GameUtils.getColor(0, 150, 255)); // Xanh điện quang (Electric Blue)

                    g2.drawOval(currentX - radiusX/2, currentY - radiusY/2, radiusX, radiusY);

                    // Lõi sóng dày hơn (Stroke 3)
                    g2.setStroke(new BasicStroke(3));
                    g2.setColor(Color.WHITE);
                    g2.drawOval(currentX - radiusX/2, currentY - radiusY/2, radiusX, radiusY);
                }
            }
        }

        // =========================================================
        // GIAI ĐOẠN 2: LƯỚI TĨNH ĐIỆN VÀ HÀO QUANG CHỚP GIẬT
        // =========================================================
        if (counter > flyDuration) {
            int staticAge = counter - flyDuration;

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));
            java.util.Random rand = new java.util.Random(86 + (staticAge / 3));

            // [NÂNG CẤP] Vầng hào quang tĩnh điện giật giật phía sau lưng kẻ địch
            g2.setColor(GameUtils.getColor(255, 215, 0, 80)); // Màu vàng trong suốt
            int glowSize = 80 + rand.nextInt(20);
            g2.fillOval(defCx - glowSize/2, defCy - glowSize/2, glowSize, glowSize);

            // Vẽ các tia sét bao trùm
            for (int i = 0; i < 6; i++) {
                java.awt.geom.Path2D.Double spark = new java.awt.geom.Path2D.Double();

                int sx = defCx + rand.nextInt(120) - 60;
                int sy = defCy + rand.nextInt(120) - 60;
                spark.moveTo(sx, sy);

                int segments = 2 + rand.nextInt(3);
                double cx = sx;
                double cy = sy;
                for (int j = 0; j < segments; j++) {
                    cx += rand.nextInt(40) - 20;
                    cy += rand.nextInt(40) - 20;
                    spark.lineTo(cx, cy);
                }

                // [NÂNG CẤP] Tăng độ dày lưới sét (Stroke 5)
                g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                if (rand.nextBoolean()) g2.setColor(GameUtils.getColor(255, 215, 0)); // Vàng óng
                else g2.setColor(GameUtils.getColor(0, 150, 255)); // Xanh điện đậm
                g2.draw(spark);

                // Lõi sáng tia sét
                g2.setStroke(new BasicStroke(2));
                g2.setColor(Color.WHITE);
                g2.draw(spark);
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// THUNDERBOLT (85) - 100 NGÀN VOLT
    /// =======================================================
    public static void drawThunderbolt(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        float alpha = (counter < 45) ? 1.0f : Math.max(0f, (60 - counter) / 15f);
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // 1. GIAI ĐOẠN 1 (0 -> 20): TỤ ĐIỆN VÀ TẠO QUẦNG SÁNG XUNG QUANH KẺ ĐÁNH
        if (counter < 20) {
            int radius = 20 + counter * 3;
            g2.setColor(GameUtils.getColor(255, 255, 0, Math.max(0, 150 - counter * 5))); // Vàng chói fade mờ
            g2.fillOval(atkCx - radius, atkCy - radius, radius * 2, radius * 2);

            // Các tia điện nhỏ xẹt xung quanh người tụ lại
            g2.setStroke(new BasicStroke(2));
            g2.setColor(Color.WHITE);
            for (int i = 0; i < 4; i++) {
                int sparkX = atkCx + (int)(Math.sin(counter * 0.5 + i) * 30);
                int sparkY = atkCy + (int)(Math.cos(counter * 0.8 + i) * 30);
                g2.drawLine(atkCx, atkCy, sparkX, sparkY);
            }
        }

        // 2. GIAI ĐOẠN 2 (10 -> 45): PHÓNG TIA SÉT ZÍCH ZẮC XÉ RÁCH MÀN HÌNH
        if (counter >= 10 && counter <= 45) {
            // Dùng Random với seed là (counter / 3) để tia sét đổi hình dạng giật giật mỗi 3 frame
            java.util.Random rand = new java.util.Random(counter / 3);

            // Vẽ 3 lớp đè lên nhau để tia sét có quầng sáng (Glow 3D)
            for (int layer = 0; layer < 3; layer++) {
                if (layer == 0) {
                    g2.setStroke(new BasicStroke(16, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(GameUtils.getColor(255, 200, 0, 80)); // Lớp Glow to ngoài cùng (Cam/Vàng)
                } else if (layer == 1) {
                    g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(GameUtils.getColor(255, 255, 0, 200)); // Lớp sáng giữa (Vàng rực)
                } else {
                    g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(Color.WHITE); // Lõi tia sét (Trắng toát)
                }

                int segments = 8; // Chia quãng đường làm 8 khúc gãy
                int lastX = atkCx;
                int lastY = atkCy;

                for (int i = 1; i <= segments; i++) {
                    int targetX = atkCx + (defCx - atkCx) * i / segments;
                    int targetY = atkCy + (defCy - atkCy) * i / segments;

                    // Thêm độ giật zíc zắc ngẫu nhiên (Trừ điểm chạm đích cuối cùng)
                    if (i < segments) {
                        targetX += rand.nextInt(60) - 30; // Biến độ dao động 60px
                        targetY += rand.nextInt(60) - 30;
                    }

                    g2.drawLine(lastX, lastY, targetX, targetY);

                    // Lớp lõi Trắng thỉnh thoảng sẽ phóng thêm 1 tia sét nhánh chẻ ra ngoài
                    if (layer == 2 && i < segments && rand.nextBoolean()) {
                        int branchX = targetX + rand.nextInt(80) - 40;
                        int branchY = targetY + rand.nextInt(80) - 40;
                        g2.setStroke(new BasicStroke(1));
                        g2.drawLine(targetX, targetY, branchX, branchY);
                        g2.setStroke(new BasicStroke(3)); // Trả lại nét vẽ lõi
                    }

                    lastX = targetX;
                    lastY = targetY;
                }
            }
        }

        // 3. GIAI ĐOẠN 3 (15 -> 60): VỤ NỔ ĐIỆN VÀ TIA LỬA BẮN TUNG TOÉ TRÊN MỤC TIÊU
        if (counter >= 15) {
            int impactTime = counter - 15;

            // Tâm nổ sáng rực (Nhấp nháy kích thước)
            int blastR = 30 + (int)(Math.sin(impactTime * 0.5) * 15);
            g2.setColor(GameUtils.getColor(255, 255, 200, Math.max(0, 255 - impactTime * 5)));
            g2.fillOval(defCx - blastR, defCy - blastR, blastR * 2, blastR * 2);

            // Các tia lửa điện (Sparks) văng vụt ra xung quanh
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 8; i++) {
                // Tia lửa bay ra xoay tròn nhè nhẹ
                double a = (i * Math.PI / 4) + (impactTime * 0.1);
                int rStart = 20 + impactTime * 5;
                int rEnd = rStart + 15 + (int)(Math.sin(impactTime + i) * 10); // Đuôi tia lửa co giãn

                int x1 = defCx + (int)(Math.cos(a) * rStart);
                int y1 = defCy + (int)(Math.sin(a) * rStart);
                int x2 = defCx + (int)(Math.cos(a) * rEnd);
                int y2 = defCy + (int)(Math.sin(a) * rEnd);

                g2.setColor(i % 2 == 0 ? Color.YELLOW : Color.WHITE);
                g2.drawLine(x1, y1, x2, y2);
            }

            // Thêm hiệu ứng tĩnh điện bọc quanh mục tiêu (Static cage)
            if (impactTime < 25) {
                int cageSize = 50 + impactTime * 2;
                g2.setColor(GameUtils.getColor(255, 255, 0, 100));
                g2.setStroke(new BasicStroke(2, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER, 10.0f, new float[]{10.0f, 10.0f}, 0.0f)); // Nét đứt (Dashed line)
                g2.drawOval(defCx - cageSize/2, defCy - cageSize/2, cageSize, cageSize);
            }
        }

        g2.setComposite(oldComp);
    }

    /// =======================================================
    /// THUNDER (87) - SẤM GIÁNG TỪ TRỜI
    /// =======================================================
    public static void drawThunder(Graphics2D g2, int defCx, int defCy, int counter) {
        float globalAlpha = (counter < 45) ? 1.0f : Math.max(0f, (60 - counter) / 15f);
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));

        java.awt.geom.AffineTransform oldTx = g2.getTransform();

        // =================================================================
        // 0. GIAI ĐOẠN DẠO ĐẦU (0 -> 24): TỐI MÀN HÌNH VÀ CHỚP BÁO HIỆU
        // =================================================================
        int darkAlpha = 0;
        if (counter < 10) darkAlpha = (int)((counter / 10f) * 160);
        else if (counter < 40) darkAlpha = 160;
        else darkAlpha = Math.max(0, 160 - (counter - 40) * 8);

        if (darkAlpha > 0) {
            g2.setColor(GameUtils.getColor(0, 0, 25, darkAlpha));
            g2.fillRect(-1000, -1000, 3000, 3000);
        }

        if (counter == 10 || counter == 14 || counter == 18 || counter == 24) {
            g2.setColor(GameUtils.getColor(255, 255, 255, 120));
            g2.fillRect(-1000, -1000, 3000, 3000);
        }

        if (counter == 25 || counter == 26) {
            g2.setColor(GameUtils.getColor(200, 255, 255, 200));
            g2.fillRect(-1000, -1000, 3000, 3000);
        }

        if (counter >= 25 && counter <= 40) {
            int shakeX = (int)(Math.sin(counter * 3.0) * 12);
            int shakeY = (int)(Math.cos(counter * 4.0) * 12);
            g2.translate(shakeX, shakeY);
        }

        // =================================================================
        // 1. TÍCH ĐIỆN ĐỈNH ĐẦU VÀ MÂY MÙ (5 -> 30)
        // =================================================================
        if (counter >= 5 && counter < 30) {
            // [ĐÃ SỬA]: Kéo đám mây lên cao tít mù khơi
            int cloudY = defCy - 600;
            int cloudR = 50 + counter * 5;

            g2.setColor(GameUtils.getColor(0, 255, 255, Math.max(0, 150 - counter * 4)));
            g2.fillOval(defCx - cloudR, cloudY - cloudR/2, cloudR * 2, cloudR);

            g2.setStroke(new BasicStroke(2));
            g2.setColor(Color.WHITE);
            for (int i = 0; i < 3; i++) {
                int px = defCx + (int)(Math.sin(counter * 2 + i) * 40);
                int py = defCy - 20 + (int)(Math.cos(counter * 1.5 + i) * 20);
                g2.drawLine(defCx, defCy, px, py);
            }
        }

        // =================================================================
        // 2. CỘT SẤM CHÉM DỌC TỪ TRỜI XUỐNG (25 -> 45)
        // =================================================================
        if (counter >= 25 && counter <= 45) {
            java.util.Random rand = new java.util.Random(counter / 3);

            // [ĐÃ SỬA]: Kéo điểm bắt đầu của tia sét lên -800 để lấp đầy khoảng hở
            int startY = defCy - 800;
            int endY = defCy + 70; // Gót chân

            for (int layer = 0; layer < 3; layer++) {
                if (layer == 0) {
                    g2.setStroke(new BasicStroke(45, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(GameUtils.getColor(0, 200, 255, 120));
                } else if (layer == 1) {
                    g2.setStroke(new BasicStroke(20, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(GameUtils.getColor(255, 255, 0, 250));
                } else {
                    g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(Color.WHITE);
                }

                int segments = 6;
                int lastX = defCx + (rand.nextInt(80) - 40);
                int lastY = startY;

                for (int i = 1; i <= segments; i++) {
                    int targetY = startY + (endY - startY) * i / segments;
                    int targetX = defCx;
                    if (i < segments) targetX += rand.nextInt(100) - 50;

                    g2.drawLine(lastX, lastY, targetX, targetY);

                    if (layer == 2 && i < segments && rand.nextBoolean()) {
                        int branchX = targetX + rand.nextInt(160) - 80;
                        int branchY = targetY + rand.nextInt(80);
                        g2.setStroke(new BasicStroke(3));
                        g2.drawLine(targetX, targetY, branchX, branchY);
                        g2.setStroke(new BasicStroke(8));
                    }
                    lastX = targetX;
                    lastY = targetY;
                }
            }
        }

        // =================================================================
        // 3. VỤ NỔ CỘT ĐIỆN VÀ CHẤN ĐỘNG DƯỚI ĐẤT (28 -> 60)
        // =================================================================
        if (counter >= 28) {
            int impactTime = counter - 28;
            int impactY = defCy + 70; // Gót chân

            // A. Cột năng lượng dội ngược lên
            int pillarW = 70 - impactTime * 2;
            if (pillarW > 0) {
                g2.setColor(GameUtils.getColor(200, 255, 255, Math.max(0, 200 - impactTime * 6)));
                // [ĐÃ SỬA]: Kéo chiều dài cột lên 1000px, bảo đảm xuyên thủng nóc màn hình!
                g2.fillRect(defCx - pillarW/2, impactY - 1000, pillarW, 1000);
            }

            // B. Quả cầu điện bùng nổ
            int blastR = 50 + (int)(Math.sin(impactTime * 0.8) * 20);
            g2.setColor(GameUtils.getColor(255, 255, 255, Math.max(0, 255 - impactTime * 7)));
            g2.fillOval(defCx - blastR, impactY - blastR, blastR * 2, blastR * 2);

            // C. Sóng xung kích quét mặt đất
            int shockW = impactTime * 18;
            int shockH = impactTime * 6;
            if (shockW < 450) {
                g2.setStroke(new BasicStroke(Math.max(1f, 10f - impactTime/3f)));
                g2.setColor(GameUtils.getColor(0, 200, 255, Math.max(0, 220 - impactTime * 5)));
                g2.drawOval(defCx - shockW/2, impactY - shockH/2, shockW, shockH);
            }

            // D. Bụi điện văng tung tóe
            g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 14; i++) {
                double a = (i * Math.PI * 2 / 14) + (impactTime * 0.15);
                int rStart = 40 + impactTime * 10;
                int rEnd = rStart + 25 + (int)(Math.sin(impactTime + i) * 20);

                int x1 = defCx + (int)(Math.cos(a) * rStart);
                int y1 = impactY + (int)(Math.sin(a) * rStart);
                int x2 = defCx + (int)(Math.cos(a) * rEnd);
                int y2 = impactY + (int)(Math.sin(a) * rEnd);

                g2.setColor(i % 3 == 0 ? Color.YELLOW : Color.CYAN);
                g2.drawLine(x1, y1, x2, y2);
            }
        }

        g2.setTransform(oldTx);
        g2.setComposite(oldComp);
    }

    /// =======================================================
    /// CHIÊU 9: THUNDER PUNCH (CÚ ĐẤM SẤM SÉT)
    /// Nắm đấm bọc trong luồng điện cao thế (Vàng rực/Trắng) lao tới.
    /// Khi va chạm sẽ tạo ra vụ nổ điện từ chớp nhoáng, phóng ra
    /// các tia sét răng cưa (Lightning bolts) văng ra xung quanh
    /// kèm theo các hạt tĩnh điện nổ lách tách.
    /// =======================================================
    public static void drawThunderPunch(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 45;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // BẢNG MÀU HỆ ĐIỆN
        Color elecWhite = GameUtils.getColor(255, 255, 255, 240);
        Color elecYellow = GameUtils.getColor(255, 255, 0, 220);
        Color elecBlue = GameUtils.getColor(0, 200, 255, 150); // Xanh điện hồ quang

        float flyP = clampProgress(counter, 0, 15);
        float hitP = clampProgress(counter, 15, maxFrames);

        // =======================================================
        // PHASE 1: NẮM ĐẤM ĐIỆN TÍCH TỤ LAO TỚI (Frame 0 - 15)
        // =======================================================
        if (flyP > 0 && flyP < 1.0f) {
            int curX = (int) GameUtils.lerp(atkCx, defCx, flyP);
            int curY = (int) GameUtils.lerp(atkCy, defCy, flyP);

            double dx = defCx - atkCx;
            double dy = defCy - atkCy;
            double angle = Math.atan2(dy, dx);

            // 1. Vệt đuôi điện (Chớp nháy liên tục bằng cách set độ mờ Alpha chẵn/lẻ)
            int trailAlpha = (counter % 2 == 0) ? 220 : 100;
            g2.setStroke(GameUtils.getStroke(18f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(255, 255, 0, trailAlpha));
            g2.drawLine(atkCx, atkCy, curX, curY);

            // 2. VẼ NẮM ĐẤM PROCEDURAL
            AffineTransform oldTransform = g2.getTransform();
            g2.translate(curX, curY);
            g2.rotate(angle);

            Path2D.Double fistPath = new Path2D.Double();
            fistPath.moveTo(-25, -15);
            fistPath.lineTo(-25, 15);
            fistPath.curveTo(-15, 20, 5, 20, 15, 15);
            fistPath.curveTo(25, 10, 28, 5, 28, 0);
            fistPath.curveTo(28, -5, 25, -10, 15, -15);
            fistPath.curveTo(5, -20, -15, -20, -25, -15);
            fistPath.closePath();

            // Tô màu Vàng chói cho nắm đấm
            RadialGradientPaint fistElecPaint = new RadialGradientPaint(
                    new Point2D.Double(10, 0), 35,
                    new float[]{0.0f, 0.4f, 1.0f},
                    new Color[]{Color.WHITE, elecYellow, GameUtils.getColor(255, 150, 0, 200)}
            );
            g2.setPaint(fistElecPaint);
            g2.fill(fistPath);

            // 3. TIA ĐIỆN BAO QUANH NẮM ĐẤM (Jitter Effect)
            // Lấy counter làm Seed để mỗi frame tia điện giật ra một hướng khác nhau
            GameUtils.setSeed(counter);
            g2.setStroke(GameUtils.getStroke(3f));
            g2.setColor(elecWhite);
            for (int i = 0; i < 5; i++) {
                int rx1 = -30 + GameUtils.vfxRandomInt(60);
                int ry1 = -30 + GameUtils.vfxRandomInt(60);
                int rx2 = rx1 + (-15 + GameUtils.vfxRandomInt(30));
                int ry2 = ry1 + (-15 + GameUtils.vfxRandomInt(30));

                // Vẽ các vệt ngoằn ngoèo ziczac nhỏ
                g2.drawLine(rx1, ry1, rx1 + (rx2-rx1)/2, ry1 - 10);
                g2.drawLine(rx1 + (rx2-rx1)/2, ry1 - 10, rx2, ry2);
            }

            g2.setTransform(oldTransform);
        }

        // =======================================================
        // PHASE 2: VA CHẠM BÙNG NỔ SẤM SÉT (Frame 15 - 45)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(99); // Khóa Seed để sấm sét bung ra mượt mà

            int alpha = (int) (255 * (1.0f - hitP));
            if (alpha > 0) {
                // 1. Quả cầu tĩnh điện nổ tại tâm (Màu vàng xanh lóa mắt)
                int blastR = (int) (80 * easeOutQuart(hitP));
                RadialGradientPaint elecBlast = new RadialGradientPaint(
                        new Point(defCx, defCy), blastR + 10,
                        new float[]{0.0f, 0.5f, 1.0f},
                        new Color[]{
                                GameUtils.getColor(255, 255, 255, alpha),
                                GameUtils.getColor(255, 255, 0, alpha),
                                GameUtils.getColor(0, 200, 255, 0)
                        }
                );
                g2.setPaint(elecBlast);
                g2.fillOval(defCx - blastR, defCy - blastR, blastR * 2, blastR * 2);

                // 2. Tia Sét đâm tủa ra xung quanh (Lightning Bolts)
                int numBolts = 6;
                g2.setStroke(GameUtils.getStroke(4f * (1.0f - hitP), BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));

                for (int i = 0; i < numBolts; i++) {
                    double angle = (Math.PI * 2 / numBolts) * i + GameUtils.vfxRandomDouble();

                    // Chiều dài tia sét vươn ra theo hitP
                    double boltLength = 120 * easeOutQuart(hitP) * (0.8 + GameUtils.vfxRandomDouble() * 0.4);

                    Path2D.Double boltPath = new Path2D.Double();
                    boltPath.moveTo(defCx, defCy);

                    // Tạo đường zigzag (3 khúc gãy)
                    int segments = 3;
                    double currentX = defCx;
                    double currentY = defCy;

                    for (int j = 1; j <= segments; j++) {
                        double segDist = (boltLength / segments) * j;
                        // Độ giật ngang của tia sét
                        double jitter = (-20 + GameUtils.vfxRandomInt(40)) * (1.0f - hitP);

                        double nextX = defCx + segDist * Math.cos(angle) + jitter * Math.sin(angle);
                        double nextY = defCy + segDist * Math.sin(angle) - jitter * Math.cos(angle);

                        boltPath.lineTo(nextX, nextY);
                        currentX = nextX;
                        currentY = nextY;
                    }

                    g2.setColor(i % 2 == 0 ? elecWhite : elecYellow);
                    g2.draw(boltPath);

                    // Thêm bóng mờ xanh bao quanh tia sét
                    g2.setStroke(GameUtils.getStroke(8f * (1.0f - hitP)));
                    g2.setColor(GameUtils.getColor(0, 200, 255, alpha / 2));
                    g2.draw(boltPath);
                    g2.setStroke(GameUtils.getStroke(4f * (1.0f - hitP))); // Reset stroke cho tia tiếp theo
                }

                // 3. Hạt tĩnh điện (Static Sparks) bay lơ lửng
                int numSparks = 10;
                for (int i = 0; i < numSparks; i++) {
                    int sparkX = defCx - 60 + GameUtils.vfxRandomInt(120);
                    int sparkY = defCy - 60 + GameUtils.vfxRandomInt(120);

                    // Làm hạt lóe chớp nháy
                    if ((counter + i) % 3 == 0) {
                        g2.setColor(elecWhite);
                        g2.fillRect(sparkX, sparkY, 4, 4);
                    }
                }
            }
        }
    }










}
