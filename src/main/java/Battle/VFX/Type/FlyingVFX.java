package Battle.VFX.Type;

import Pokemon.Pokemon;
import utils.GameUtils;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

import static Battle.VFX.VFXHelper.*;

public class FlyingVFX {
    /// =======================================================
    /// CHIÊU GUST (ID 16) - LỐC XOÁY CUỒNG PHONG TỐC VÁY
    /// =======================================================
    public static void drawGust(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        // [ĐÃ SỬA] Tăng thời gian bay và tổng thời gian tồn tại để lốc lướt đi chậm rãi hơn
        int travelDuration = 25;
        int maxDuration = 70;

        if (counter > maxDuration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();

        // [ĐÃ SỬA] Fade out mượt mà trong 15 frame cuối (Thay vì 10)
        float globalAlpha = 1.0f;
        if (counter > maxDuration - 15) {
            globalAlpha = 1.0f - (counter - (maxDuration - 15)) / 15f;
        }
        globalAlpha = Math.max(0f, Math.min(1.0f, globalAlpha));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));

        // =========================================================
        // XÁC ĐỊNH TỌA ĐỘ VÀ KÍCH THƯỚC CỦA LỐC XOÁY
        // =========================================================
        int currX, currY;
        float scale;

        if (counter <= travelDuration) {
            float progress = (float) counter / travelDuration;
            // Áp dụng Ease-out (Chậm dần khi gần tới đích)
            float easeProgress = 1.0f - (float)Math.pow(1.0f - progress, 3);

            currX = (int) (atkCx + (defCx - atkCx) * easeProgress);
            currY = (int) (atkCy + (defCy - atkCy) * easeProgress);
            scale = 0.5f + 0.5f * progress; // Nở từ 50% lên 100%
        } else {
            int impactAge = counter - travelDuration;
            currX = defCx;
            currY = defCy;
            scale = 1.0f + (impactAge * 0.005f); // Nở to thêm cực chậm khi nuốt chửng kẻ địch
        }

        // =========================================================
        // VẼ CẤU TRÚC LỐC XOÁY (TORNADO RINGS)
        // =========================================================
        int numRings = 6;
        for (int i = 0; i < numRings; i++) {
            int ringY = currY + 30 - (int)(i * 18 * scale);
            int ringW = (int)((20 + i * 22) * scale);
            int ringH = (int)((8 + i * 2) * scale);

            // [ĐÃ SỬA] Giảm tốc độ xoay của các vòng gió (Từ 35 xuống 20)
            int spinSpeed = 20 - i * 2;
            int startAngle = (counter * spinSpeed + i * 60) % 360;

            // Lớp 1: Gió mờ
            g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(200, 210, 220, 100));
            g2.drawArc(currX - ringW/2, ringY - ringH/2, ringW, ringH, startAngle, 280);

            // Lớp 2: Gió sắc (Khứa rách không khí)
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(240, 248, 255, 200));
            g2.drawArc(currX - ringW/2, ringY - ringH/2, ringW, ringH, startAngle + 45, 180);

            // Lớp 3: Các vệt gió phụ
            g2.setStroke(new BasicStroke(2));
            g2.setColor(Color.WHITE);
            g2.drawArc(currX - ringW/2 - 5, ringY - ringH/2 - 2, ringW + 10, ringH + 4, 360 - startAngle, 90);
        }

        // =========================================================
        // VẼ RÁC, LÁ CÂY VÀ BỤI CUỐN THEO
        // =========================================================
        java.util.Random rand = new java.util.Random(16);
        for (int j = 0; j < 8; j++) {
            // [ĐÃ SỬA] Giảm tốc độ xoay của rác bay theo lốc (Từ 20 xuống 12)
            double angle = Math.toRadians((counter * 12 + j * 45) % 360);

            // [ĐÃ SỬA] Giảm tốc độ bốc lên cao của rác (Từ 3 xuống 2)
            int heightOffset = (counter * 2 + j * 15) % 100;
            int debrisY = currY + 30 - heightOffset;

            int orbitRadius = (int)((15 + heightOffset * 0.5) * scale);

            int debrisX = currX + (int)(Math.cos(angle) * orbitRadius);
            debrisY += (int)(Math.sin(angle) * (orbitRadius * 0.3));

            if (j % 2 == 0) {
                g2.setColor(GameUtils.getColor(34, 139, 34)); // Lá cây
                g2.fillOval(debrisX, debrisY, 6, 4);
            } else {
                g2.setColor(GameUtils.getColor(169, 169, 169)); // Bụi đá
                g2.fillRect(debrisX, debrisY, 4, 4);
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// ID 17: WING ATTACK (TẤN CÔNG BẰNG CÁNH)
    /// Hiệu ứng: Đôi cánh năng lượng vỗ mạnh, phóng ra 2 lưỡi dao gió
    /// chém chéo mục tiêu và làm rơi rụng lông vũ.
    /// =======================================================
    public static void drawWingAttack(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int totalFrames = 55; // Tổng thời gian chiêu
        if (counter >= totalFrames) return;

        java.awt.geom.AffineTransform oldXForm = g2.getTransform();

        // ==========================================
        // 1. GIAI ĐOẠN 1: DƯƠNG CÁNH VÀ VỖ (0 - 25 frame)
        // ==========================================
        if (counter < 25) {
            float flapProg = counter / 25.0f; // 0.0 -> 1.0

            int alpha = (int)(255 * Math.sin(flapProg * Math.PI)); // Hiện rõ rồi mờ dần
            alpha = Math.max(0, Math.min(255, alpha));

            // Chuyển động vỗ cánh (Rotation giật từ cao xuống thấp)
            double flapAngle = Math.toRadians(45 - (Math.sin(flapProg * Math.PI) * 60));

            // Vẽ Hình Đôi Cánh (Dạng mảng Polygon sắc nhọn)
            Polygon wing = new Polygon();
            wing.addPoint(0, 0);          // Gốc cánh (Gắn vào lưng)
            wing.addPoint(60, -70);       // Đỉnh cánh trên cùng
            wing.addPoint(45, -30);       // Khớp trong 1
            wing.addPoint(70, -20);       // Đỉnh lông giữa
            wing.addPoint(40, 0);         // Khớp trong 2
            wing.addPoint(60, 30);        // Đỉnh lông dưới
            wing.addPoint(20, 20);        // Gọn về gốc

            // MÀU SẮC: Trắng xanh phát sáng (Hệ Flying)
            Color wingColor = GameUtils.getColor(240, 255, 255, alpha); // Azure Trắng
            Color wingOutline = GameUtils.getColor(135, 206, 235, alpha); // Sky Blue

            // VẼ CÁNH PHẢI
            g2.translate(atkCx + 10, atkCy);
            g2.rotate(flapAngle);
            g2.setColor(wingColor);
            g2.fillPolygon(wing);
            g2.setColor(wingOutline);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawPolygon(wing);
            g2.setTransform(oldXForm);

            // VẼ CÁNH TRÁI (Lật ngược ma trận X)
            g2.translate(atkCx - 10, atkCy);
            g2.scale(-1.0, 1.0); // Lật ngang
            g2.rotate(flapAngle);
            g2.setColor(wingColor);
            g2.fillPolygon(wing);
            g2.setColor(wingOutline);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawPolygon(wing);
            g2.setTransform(oldXForm);
        }

        // ==========================================
        // 2. GIAI ĐOẠN 2: LƯỠI DAO GIÓ PHÓNG TỚI (15 - 35 frame)
        // ==========================================
        if (counter >= 15 && counter < 35) {
            float flyProg = (counter - 15) / 20.0f; // 0.0 -> 1.0

            // Lưỡi gió uốn cong 2 bên (Bézier bẻ cong quỹ đạo)
            int spread = 60; // Tẽ ra 60px
            double angleToDef = Math.atan2(defCy - atkCy, defCx - atkCx);

            // Lưỡi 1 (Vòng bên Trái) và Lưỡi 2 (Vòng bên Phải)
            for (int i = -1; i <= 1; i += 2) {
                // Tính tọa độ bay cong vòng cung
                int ctrlX = (int) ((atkCx + defCx)/2 + i * spread * Math.cos(angleToDef + Math.PI/2));
                int ctrlY = (int) ((atkCy + defCy)/2 + i * spread * Math.sin(angleToDef + Math.PI/2));

                float u = 1.0f - flyProg;
                int bladeX = (int) (u * u * atkCx + 2 * u * flyProg * ctrlX + flyProg * flyProg * defCx);
                int bladeY = (int) (u * u * atkCy + 2 * u * flyProg * ctrlY + flyProg * flyProg * defCy);

                // Góc xoay của lưỡi dao hướng vào mục tiêu
                double bladeRot = angleToDef + (i * Math.PI/4 * (1.0f - flyProg));

                g2.translate(bladeX, bladeY);
                g2.rotate(bladeRot);

                // Vẽ Lưỡi dao gió (Dạng hình trăng khuyết hẹp)
                g2.setColor(GameUtils.getColor(200, 240, 255, 200)); // Xanh lơ nhạt
                g2.setStroke(new BasicStroke(6.0f));
                g2.drawArc(-20, -30, 40, 60, -60, 120);

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.0f));
                g2.drawArc(-20, -30, 40, 60, -45, 90);

                g2.setTransform(oldXForm);
            }
        }

        // ==========================================
        // 3. GIAI ĐOẠN 3: VA CHẠM (CHÉM CHỮ X) VÀ LÔNG VŨ RƠI (30 - 55 frame)
        // ==========================================
        if (counter >= 30) {
            float hitProg = (counter - 30) / 25.0f; // 0.0 -> 1.0

            int hitAlpha = (int)(255 * (1.0f - hitProg));
            hitAlpha = Math.max(0, Math.min(255, hitAlpha));

            // A. VẾT CHÉM CHỮ X (Nhanh, dứt khoát ở 10 frame đầu)
            if (counter < 40) {
                float slashProg = (counter - 30) / 10.0f;
                int slashLen = (int)(80 * slashProg);

                g2.setColor(GameUtils.getColor(255, 255, 255, hitAlpha));
                g2.setStroke(new BasicStroke(6.0f * (1.0f - slashProg)));

                // Chém chéo 1 (\)
                g2.drawLine(defCx - slashLen/2, defCy - slashLen/2, defCx + slashLen/2, defCy + slashLen/2);
                // Chém chéo 2 (/)
                g2.drawLine(defCx - slashLen/2, defCy + slashLen/2, defCx + slashLen/2, defCy - slashLen/2);
            }

            // B. LÔNG VŨ TRẮNG BAY LẢ TẢ TẠI MỤC TIÊU (Kéo dài đến hết)
            int numFeathers = 8;
            for (int i = 0; i < numFeathers; i++) {
                // Phân bố lông vũ bay túa ra
                double angle = (i * Math.PI * 2) / numFeathers;
                int dist = (int)(30 + 60 * hitProg) + (i % 3) * 10;

                int fx = defCx + (int)(dist * Math.cos(angle));
                // Rơi dập dềnh xuống dưới (Y cộng thêm dập dềnh ngang)
                int fy = defCy + (int)(dist * Math.sin(angle)) + (int)(hitProg * 50);
                fx += (int)(Math.sin(counter * 0.2 + i) * 15); // Lắc qua lắc lại

                // Lông vũ xoay xoay khi rơi
                double featherRot = counter * 0.15 + i;

                g2.translate(fx, fy);
                g2.rotate(featherRot);

                // Vẽ 1 chiếc lông vũ (Elip dẹt)
                g2.setColor(GameUtils.getColor(255, 255, 255, hitAlpha));
                g2.fillOval(-3, -8, 6, 16);
                // Sống lông
                g2.setColor(GameUtils.getColor(200, 200, 200, hitAlpha));
                g2.drawLine(0, -8, 0, 8);

                g2.setTransform(oldXForm);
            }
        }
    }

    /// =======================================================
    /// CHIÊU PECK (ID 64) - MỔ DỨT KHOÁT
    /// =======================================================
    public static void drawPeck(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        // Chiêu này đánh cực nhanh, chỉ 25 frame là xong
        int duration = 25;
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float alpha = 1.0f - (counter / (float) duration);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Tính góc từ mỏ chim bay thẳng tới mặt nạn nhân
        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);

        // =========================================================
        // 1. NHÁT MỔ XÉ GIÓ (THE BEAK STRIKE) - Frame 0 đến 12
        // =========================================================
        if (counter < 12) {
            float progress = counter / 12f;
            // Mũi mỏ lao từ khoảng cách 100px đâm thẳng vào tâm (0px)
            int dist = 100 - (int)(100 * progress);

            int px = defCx - (int)(Math.cos(angle) * dist);
            int py = defCy - (int)(Math.sin(angle) * dist);

            AffineTransform oldTx = g2.getTransform();
            g2.translate(px, py);
            g2.rotate(angle);

            // Vẽ hình khối mỏ chim (Mũi nhọn đâm tới)
            Path2D.Double beak = new Path2D.Double();
            beak.moveTo(40, 0);     // Đỉnh nhọn (Tip)
            beak.lineTo(-20, 15);   // Ngàm dưới
            beak.lineTo(-10, 0);    // Khớp giữa
            beak.lineTo(-20, -15);  // Ngàm trên
            beak.closePath();

            // Tô lõi trắng, viền xám đen cho sắc lẹm
            g2.setColor(Color.WHITE);
            g2.fill(beak);
            g2.setStroke(new BasicStroke(2));
            g2.setColor(Color.DARK_GRAY);
            g2.draw(beak);

            // Vệt gió (Speed lines) vuốt theo mỏ
            g2.setColor(GameUtils.getColor(255, 255, 255, 150));
            g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(-40, 20, 0, 20);
            g2.drawLine(-40, -20, 0, -20);

            g2.setTransform(oldTx);
        }

        // =========================================================
        // 2. CHỚP SÁNG VA CHẠM (IMPACT FLASH) - Frame 10 đến 20
        // =========================================================
        if (counter >= 10 && counter < 20) {
            int flashAge = counter - 10;
            float flashAlpha = 1.0f - (flashAge / 10f);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0, flashAlpha)));

            // Bùng nổ sáng trắng ở tâm
            g2.setColor(Color.WHITE);
            int fSize = 40 - flashAge * 2;
            if (fSize > 0) g2.fillOval(defCx - fSize/2, defCy - fSize/2, fSize, fSize);

            // Tia chớp hình chữ X xẹt ra
            g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Color.YELLOW);
            int starSize = 20 + flashAge * 4;
            g2.drawLine(defCx - starSize, defCy - starSize, defCx + starSize, defCy + starSize);
            g2.drawLine(defCx - starSize, defCy + starSize, defCx + starSize, defCy - starSize);
        }

        // =========================================================
        // 3. LÔNG VŨ RỤNG XUỐNG TẢ TƠI (FALLING FEATHERS) - Frame 5 đến 25
        // =========================================================
        if (counter > 5) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            java.util.Random rand = new java.util.Random(64); // Seed theo ID chiêu

            for(int i = 0; i < 4; i++) {
                int fAge = counter - 5;
                // Lông vũ rớt xuống và bay lượn lờ nhẹ nhàng theo hàm sin
                int fx = defCx + rand.nextInt(60) - 30 + (int)(Math.sin(fAge * 0.2 + i) * 15);
                int fy = defCy + rand.nextInt(40) - 20 + (fAge * 2);

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2));
                // Vẽ một đường cong hình cánh cung giả làm lông vũ
                g2.drawArc(fx, fy, 15, 10, 45, 135);
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// SKY ATTACK CHARGE (-143) - LƯỢT 1: GỒNG NĂNG LƯỢNG
    /// =======================================================
    public static void drawSkyAttackCharge(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int duration = 60; // Gồng trong 60 frame
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color goldColor = GameUtils.getColor(255, 215, 0);
        float p = counter / 60f; // 0.0 -> 1.0

        // 1. Vòng tròn thu hút năng lượng liên tục (Hút vào tâm người đánh)
        for (int i = 0; i < 4; i++) {
            int ringAge = counter - (i * 15);
            if (ringAge > 0) {
                float ringP = (ringAge % 30) / 30f; // Lặp lại vòng lặp 30 frame/lần
                int r = (int)(150 * (1.0f - ringP)); // Vòng to thu nhỏ dần vào trong
                g2.setStroke(new BasicStroke(4f * ringP));
                g2.setColor(GameUtils.getColor(255, 255, 255, (int)(255 * Math.max(0, ringP))));
                g2.drawOval(atkCx - r, atkCy - r, r * 2, r * 2);
            }
        }

        // 2. Hào quang tỏa sáng chói lóa quanh cơ thể (Sáng dần lên và đập nhịp nhàng)
        int auraRadius = 60 + (int)(20 * Math.sin(counter * 0.2));
        RadialGradientPaint glow = new RadialGradientPaint(
                new Point(atkCx, atkCy), auraRadius,
                new float[]{0.0f, 0.6f, 1.0f},
                new Color[]{Color.WHITE, goldColor, GameUtils.getColor(255, 200, 0, 0)}
        );
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, p));
        g2.setPaint(glow);
        g2.fillOval(atkCx - auraRadius, atkCy - auraRadius, auraRadius * 2, auraRadius * 2);

        // 3. Hạt năng lượng ánh sáng bay ngược lên trời
        java.util.Random rand = new java.util.Random(143);
        for(int i = 0; i < 15; i++) {
            int startX = atkCx + rand.nextInt(100) - 50;
            int startY = atkCy + 50 + rand.nextInt(50);
            int speed = 3 + rand.nextInt(5);
            int flyY = startY - (int)(counter * speed);

            if(flyY < atkCy - 150) continue; // Bay quá cao thì cho ẩn đi

            g2.setColor(GameUtils.getColor(255, 255, 255, (int)(255 * (1 - p)))); // Mờ dần lúc cuối
            g2.fillOval(startX, flyY, 4, 15); // Tia sáng kéo dài vút lên
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }
    /// =======================================================
    /// SKY ATTACK HIT (143) - LƯỢT 2: THẦN ĐIỂU GIÁNG THẾ
    /// =======================================================
    public static void drawSkyAttackHit(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int duration = 75; // 75 frame cho cú nổ dứt khoát
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color goldColor = GameUtils.getColor(255, 215, 0);
        Color glowColor = GameUtils.getColor(255, 240, 150, 180);

        // =========================================================
        // GIAI ĐOẠN 1: THẦN ĐIỂU LAO XUỐNG (Frame 1 -> 25)
        // =========================================================
        if (counter <= 30) {
            float p = counter / 25f; // Tiến độ lao xuống (0.0 -> 1.0)
            if (p > 1.0f) p = 1.0f;

            // Tọa độ bắt đầu: Tít trên trời, bay xéo xuống
            int skyX = defCx - 500;
            int skyY = defCy - 800;

            int curX = skyX + (int)((defCx - skyX) * p);
            int curY = skyY + (int)((defCy - skyY) * p);

            double angle = Math.atan2(defCy - skyY, defCx - skyX);

            g2.setTransform(oldTx);
            g2.translate(curX, curY);
            g2.rotate(angle);

            // 1. Vệt sáng xé gió khổng lồ
            g2.setColor(glowColor);
            g2.fillOval(-150, -40, 200, 80);

            // 2. Hình dạng Thần Điểu bằng Năng lượng (V-shape)
            g2.setColor(Color.WHITE);
            int[] birdX = {60, -40, -80, -40}; // Mũi chóp -> Cánh trên -> Đuôi -> Cánh dưới
            int[] birdY = {0, -60, 0, 60};
            g2.fillPolygon(birdX, birdY, 4);

            g2.setColor(goldColor);
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawPolygon(birdX, birdY, 4);

            g2.setTransform(oldTx);
        }

        // =========================================================
        // GIAI ĐOẠN 2: BÙNG NỔ & LÔNG VŨ BAY LẢ TẢ (Frame 25 -> 75)
        // =========================================================
        if (counter >= 25) {
            int impactAge = counter - 25;
            float p = impactAge / 50f;
            float fadeOut = Math.max(0, 1.0f - p);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            // 1. Vụ nổ ánh sáng tại mục tiêu
            if (impactAge < 20) {
                float boomP = impactAge / 20f;
                int r = Math.max(1, (int)(300 * Math.sin(boomP * Math.PI / 2)));
                RadialGradientPaint boom = new RadialGradientPaint(
                        new Point(defCx, defCy), r,
                        new float[]{0.0f, 0.7f, 1.0f},
                        new Color[]{Color.WHITE, goldColor, GameUtils.getColor(255, 200, 0, 0)}
                );
                g2.setPaint(boom);
                g2.fillOval(defCx - r, defCy - r, r * 2, r * 2);

                // Cột sáng bốc thẳng lên trời
                g2.setColor(GameUtils.getColor(255, 255, 255, 150));
                g2.fillRect(defCx - 40, defCy - 800, 80, 800 + r/2);
            }

            // 2. Lông vũ phát sáng (Glowing Feathers) rơi lả tả
            java.util.Random rand = new java.util.Random(143143);
            for (int i = 0; i < 25; i++) {
                int angleDir = rand.nextInt(360);
                int speed = 3 + rand.nextInt(6);

                // Bay tản ra và rớt xuống theo trọng lực
                int fx = defCx + (int)(Math.cos(Math.toRadians(angleDir)) * speed * impactAge * 1.5);
                int fy = defCy + (int)(Math.sin(Math.toRadians(angleDir)) * speed * impactAge) + (int)(impactAge * impactAge * 0.15);

                g2.setTransform(oldTx);
                g2.translate(fx, fy);
                g2.rotate(Math.sin(impactAge * 0.1 + i) * 0.5); // Lắc lư cọ xát gió

                g2.setColor(i % 2 == 0 ? Color.WHITE : goldColor);
                g2.fillOval(-12, -5, 24, 10);

                // Gân lông chim
                g2.setColor(GameUtils.getColor(200, 150, 0));
                g2.drawLine(-10, 0, 10, 0);

                g2.setTransform(oldTx);
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
        g2.setTransform(oldTx);
    }

    /// =======================================================
    /// FEATHER DANCE (297) - VŨ ĐIỆU LÔNG VŨ (-2 ATK)
    /// =======================================================
    public static void drawFeatherDance(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int duration = 75; // Kéo dài 75 frame cho đủ độ "múa"
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Màu sắc chủ đạo: Trắng Tinh Khiết & Xanh Da Trời Nhạt (Màu Hệ Bay)
        Color featherColor = GameUtils.getColor(255, 255, 255);
        Color glowColor = GameUtils.getColor(180, 220, 255, 180);

        // =========================================================
        // GIAI ĐOẠN 1: LÔNG VŨ LAO TỚI (Frame 1 -> 35)
        // =========================================================
        if (counter <= 35) {
            float p = counter / 35f;

            // Vẽ 12 chiếc lông vũ bay theo đường cong từ Ta sang Địch
            java.util.Random rand = new java.util.Random(297);
            for (int i = 0; i < 12; i++) {
                // Thêm độ trễ và độ lệch cho từng chiếc lông
                int delay = rand.nextInt(10);
                float featherP = (float)(counter - delay) / 30f;
                if (featherP < 0) continue;
                if (featherP > 1.0f) featherP = 1.0f;

                // Tọa độ bắt đầu (Hơi lệch về phe ta)
                int startX = atkCx + rand.nextInt(100) - 50;
                int startY = atkCy + rand.nextInt(100) - 50;

                // Tọa độ kết thúc (Nằm xung quanh kẻ địch)
                int endX = defCx + rand.nextInt(160) - 80;
                int endY = defCy + rand.nextInt(120) - 60;

                // Nội suy tọa độ đường bay (Tạo đường cong nhẹ)
                int curX = startX + (int)((endX - startX) * featherP);
                int curY = startY + (int)((endY - startY) * featherP) - (int)(100 * Math.sin(featherP * Math.PI));

                g2.setTransform(oldTx);
                g2.translate(curX, curY);
                // Xoay lông vũ lúc bay
                g2.rotate(featherP * Math.PI * 2);

                // Độ mờ khi bay
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, featherP < 0.8f ? featherP : (1.0f - featherP) * 5f));

                // Vẽ lông vũ
                drawSingleFeather(g2, 0, 0, featherColor, glowColor);
            }
        }

        // =========================================================
        // GIAI ĐOẠN 2: VŨ ĐIỆU BỦA VÂY & MÙA LÔNG RƠI (Frame 30 -> 75)
        // =========================================================
        if (counter >= 30) {
            int danceAge = counter - 30;
            float p = danceAge / 45f;
            float fadeOut = 1.0f - p;

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            // 1. Vòng xoáy lông vũ mềm mại quấn chặt lấy kẻ địch
            for (int i = 0; i < 20; i++) {
                java.util.Random rand = new java.util.Random(297 + i);
                float rRand = rand.nextFloat();
                int angle = (int)(danceAge * (3 + rand.nextInt(5))) + (i * 18);

                // Vòng xoáy co hẹp dần vào tâm
                int radius = (int)(200 * fadeOut * (0.5 + 0.5 * rRand));
                int cx = defCx + (int)(Math.cos(Math.toRadians(angle)) * radius);
                int cy = defCy + (int)(Math.sin(Math.toRadians(angle)) * radius);

                g2.setTransform(oldTx);
                g2.translate(cx, cy);
                // Lông vũ xoay theo chiều vòng xoáy
                g2.rotate(Math.toRadians(angle) + danceAge * 0.1);

                drawSingleFeather(g2, 0, 0, featherColor, glowColor);
            }

            // 2. Các hạt bụi ánh sáng và lông vụn rơi lả tả (Mùa lông rơi)
            java.util.Random rand = new java.util.Random(297297);
            for (int i = 0; i < 25; i++) {
                int startX = defCx + rand.nextInt(200) - 100;
                int startY = defCy - 150 + rand.nextInt(100);
                int speed = 2 + rand.nextInt(4);

                // Bay rơi chầm chậm theo trọng lực
                int fx = startX;
                int fy = startY + (int)(danceAge * speed);

                // Hạt bụi ánh sáng
                if (i % 2 == 0) {
                    g2.setColor(glowColor);
                    g2.fillOval(fx, fy, 4, 4);
                }
                // Lông vụn bay lơ lửng
                else {
                    g2.setTransform(oldTx);
                    g2.translate(fx, fy);
                    g2.rotate(danceAge * 0.05 + i);
                    g2.setColor(featherColor);
                    g2.fillOval(-8, -3, 16, 6);
                    g2.setTransform(oldTx);
                }
            }
        }

        g2.setTransform(oldTx);
        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// MIRROR MOVE (119) - TẤM GƯƠNG SAO CHÉP KÝ ỨC
    /// =======================================================
    public static void drawMirrorMove(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int duration = 60; // Kéo dài 60 frame (1 giây)
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Vị trí tấm gương: Nằm ngay trước mặt phe ta, hướng về phía địch
        int mirrorX = atkCx + (defCx - atkCx) / 4;
        int mirrorY = atkCy + (defCy - atkCy) / 4;

        // =========================================================
        // GIAI ĐOẠN 1: HÌNH THÀNH GƯƠNG & QUÉT SAO CHÉP (Frame 1 -> 30)
        // =========================================================
        if (counter <= 30) {
            float p = counter / 30f; // 0.0 -> 1.0
            float alpha = Math.min(1.0f, p * 2.5f); // Hiện rõ cực nhanh trong 12 frame đầu

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // 1. Viền gương (Màu Bạc / Xanh ngọc lấp lánh)
            g2.setColor(GameUtils.getColor(200, 240, 255));
            g2.setStroke(new BasicStroke(6f + (float)Math.sin(p * Math.PI) * 4f)); // Viền đập nhịp đập
            g2.drawOval(mirrorX - 45, mirrorY - 70, 90, 140);

            // 2. Lõi gương (Kính bán trong suốt)
            g2.setColor(GameUtils.getColor(150, 200, 255, 100));
            g2.fillOval(mirrorX - 45, mirrorY - 70, 90, 140);

            // 3. Vệt lóa sáng (Shine Sweep) chạy chéo qua mặt gương
            // Mẹo: Dùng Clip để vệt sáng không bị lem ra ngoài hình Oval của gương
            g2.setClip(new java.awt.geom.Ellipse2D.Float(mirrorX - 45, mirrorY - 70, 90, 140));

            // Xoay vệt sáng 45 độ và quét từ trái sang phải
            int shineX = mirrorX - 100 + (int)(p * 200);
            g2.setColor(GameUtils.getColor(255, 255, 255, 220));
            g2.setTransform(oldTx);
            g2.translate(shineX, mirrorY);
            g2.rotate(Math.toRadians(45));
            g2.fillRect(-15, -120, 30, 240); // Vệt sáng dày 30px

            g2.setTransform(oldTx);
            g2.setClip(null); // Giải phóng Clip trả lại nguyên trạng cho chổi vẽ đồ họa
        }
        // =========================================================
        // GIAI ĐOẠN 2: GƯƠNG VỠ & THỦY TINH BAY VỀ PHÍA ĐỊCH (Frame 31 -> 60)
        // =========================================================
        else {
            int shatterAge = counter - 30;
            float p = shatterAge / 30f;
            float fadeOut = Math.max(0, 1.0f - p);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            // Vụ nổ ánh sáng nhỏ ngay khoảnh khắc gương vỡ (chỉ chớp lóe trong 10 frame đầu của phase 2)
            if (shatterAge <= 10) {
                int boomR = (int)(120 * (shatterAge / 10f));
                g2.setColor(GameUtils.getColor(255, 255, 255, (int)(200 * fadeOut)));
                g2.fillOval(mirrorX - boomR/2, mirrorY - boomR/2, boomR, boomR);
            }

            // Hướng gió (Véc-tơ đẩy mảnh vỡ bay về phía kẻ địch)
            float windX = (defCx - atkCx) / 25f;
            float windY = (defCy - atkCy) / 25f;

            // Hàng chục mảnh thủy tinh tam giác văng ra
            java.util.Random rand = new java.util.Random(119); // Seed để mảnh vỡ đồng nhất mỗi frame
            for (int i = 0; i < 25; i++) {
                int angle = rand.nextInt(360);
                int speed = 4 + rand.nextInt(8); // Tốc độ bung ra ban đầu
                int dist = (int)(speed * shatterAge);

                // Tọa độ văng ra = Điểm gốc + Phân tán theo vòng tròn + Bị gió thổi về phía địch
                int px = mirrorX + (int)(Math.cos(Math.toRadians(angle)) * dist) + (int)(windX * shatterAge * 1.5);
                int py = mirrorY + (int)(Math.sin(Math.toRadians(angle)) * dist) + (int)(windY * shatterAge * 1.5);

                int size = 6 + rand.nextInt(12);

                g2.setTransform(oldTx);
                g2.translate(px, py);
                // Xoay mảnh kính lộn nhào trong không trung
                g2.rotate(shatterAge * 0.2 * (i % 2 == 0 ? 1 : -1));

                // Phối màu: Xen kẽ mảnh Trắng lóa và mảnh Xanh ngọc
                g2.setColor(i % 3 == 0 ? Color.WHITE : GameUtils.getColor(150, 220, 255));

                // Vẽ mảnh kính hình tam giác nhọn (Shard)
                int[] tx = {0, size, size/2};
                int[] ty = {-size/2, size/2, size};
                g2.fillPolygon(tx, ty, 3);

                g2.setTransform(oldTx);
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU -19: FLY CHARGE (HIỆP 1: BAY VÚT LÊN TRỜI)
    /// Tạo hiệu ứng luồng gió xoáy cuốn quanh chân lấy đà, sau đó
    /// phóng ra các vệt gió (Speed lines) lao thẳng đứng lên trời,
    /// thể hiện việc Pokémon đã cất cánh và rời khỏi sân đấu.
    /// =======================================================
    public static void drawFlyCharge(Graphics2D g2, int atkCx, int atkCy, int counter, Pokemon attacker) {
        int maxFrames = 35;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float swirlP = clampProgress(counter, 0, 15);   // Lốc xoáy lấy đà
        float liftOffP = clampProgress(counter, 15, 30); // Bay vút lên

        // [XỬ LÝ TÀNG HÌNH]: Khi vệt gió bốc lên được phân nửa, lập tức giấu luôn ảnh Pokémon!
        if (liftOffP > 0.5f) {
            attacker.isHidden = true;
        }

        // 1. VÒNG LỐC XOÁY DƯỚI ĐẤT
        if (swirlP > 0 && liftOffP < 1.0f) {
            int alpha = (int) (255 * (1.0f - liftOffP)); // Mờ dần khi đã bay lên

            // Vòng gió mở rộng
            int swirlR = (int) (60 * easeOutQuart(swirlP));
            g2.setStroke(GameUtils.getStroke(4f * (1.0f - swirlP)));
            g2.setColor(GameUtils.getColor(200, 240, 255, alpha));

            // Vẽ 2 vòng elip đan nhau (giả 3D)
            g2.drawOval(atkCx - swirlR, atkCy + 20 - swirlR/3, swirlR * 2, swirlR * 2 / 3);
            g2.drawOval(atkCx - swirlR/2, atkCy + 20 - swirlR/4, swirlR, swirlR / 2);

            // Bụi bay mù mịt quanh chân
            GameUtils.setSeed(-19);
            g2.setColor(GameUtils.getColor(220, 220, 220, alpha));
            for(int i = 0; i < 6; i++) {
                int dustX = atkCx - swirlR + GameUtils.vfxRandomInt(swirlR * 2);
                int dustY = atkCy + 10 + GameUtils.vfxRandomInt(20);
                int size = 5 + GameUtils.vfxRandomInt(8);
                g2.fillOval(dustX, dustY - (int)(30 * swirlP), size, size); // Bụi bốc lên theo swirlP
            }
        }

        // 2. SPEED LINES BAY VÚT LÊN TRỜI
        if (liftOffP > 0) {
            float fade = 1.0f - liftOffP;
            int alpha = (int) (255 * fade);

            if (alpha > 0) {
                GameUtils.setSeed(1919); // Cố định seed cho các vệt gió
                g2.setStroke(GameUtils.getStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                int numLines = 8;
                for (int i = 0; i < numLines; i++) {
                    int offsetX = -40 + GameUtils.vfxRandomInt(80);
                    int startY = atkCy + 30 - GameUtils.vfxRandomInt(40);

                    // Vệt gió lao ngược lên trên màn hình (Trục Y âm)
                    int dist = (int) (400 * liftOffP * (0.8 + GameUtils.vfxRandomDouble() * 0.5));
                    int endY = startY - dist;

                    // Vẽ lõi vệt gió
                    g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                    g2.drawLine(atkCx + offsetX, startY, atkCx + offsetX, endY);

                    // Viền xanh lợt
                    g2.setStroke(GameUtils.getStroke(12f));
                    g2.setColor(GameUtils.getColor(150, 220, 255, alpha / 2));
                    g2.drawLine(atkCx + offsetX, startY, atkCx + offsetX, endY);
                    g2.setStroke(GameUtils.getStroke(6f));
                }
            }
        }
    }
    /// =======================================================
    /// CHIÊU 19: FLY ATTACK (HIỆP 2: LAO XUỐNG TẤN CÔNG)
    /// Kẻ tấn công biến thành một mũi khoan gió sắc lẹm lao thẳng
    /// từ tít trên không trung (ngoài màn hình) giáng xuống mục tiêu.
    /// Va chạm tạo ra sóng xung kích gió bung ra và các vệt chém khí.
    /// =======================================================
    public static void drawFlyAttack(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter, Pokemon attacker) {
        int maxFrames = 40;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float dropP = clampProgress(counter, 0, 15);   // Lao xuống
        float hitP = clampProgress(counter, 15, maxFrames); // Vụ nổ va chạm

        if (dropP >= 1.0f) {
            attacker.isHidden = false;
        }

        // =======================================================
        // PHASE 1: LAO TỪ TRÊN TRỜI XUỐNG (Frame 0 - 15)
        // =======================================================
        if (dropP > 0 && dropP < 1.0f) {
            int startX = defCx;
            int startY = defCy - 800; // Khởi điểm từ tít trên cao ngoài màn hình

            // Ép gia tốc trọng trường (Mũ 3) để lao càng lúc càng nhanh
            float easeDrop = dropP * dropP * dropP;
            int curY = (int) GameUtils.lerp(startY, defCy, easeDrop);

            // 1. Vệt gió khoan (Dive Trail)
            g2.setStroke(GameUtils.getStroke(40f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(200, 240, 255, 150));
            g2.drawLine(startX, curY - 150, startX, curY);

            // 2. Mũi khoan khí động học chẻ gió (Cone shape)
            AffineTransform oldTx = g2.getTransform();
            g2.translate(startX, curY);

            Path2D.Double cone = new Path2D.Double();
            cone.moveTo(0, 30); // Mũi khoan hướng cắm xuống
            cone.curveTo(20, -10, 40, -50, 0, -50);
            cone.curveTo(-40, -50, -20, -10, 0, 30);
            cone.closePath();

            g2.setColor(GameUtils.getColor(255, 255, 255, 220));
            g2.fill(cone);
            g2.setStroke(GameUtils.getStroke(3f));
            g2.setColor(GameUtils.getColor(100, 200, 255, 255));
            g2.draw(cone);

            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 2: VA CHẠM SÓNG XUNG KÍCH CHẤN ĐỘNG (Frame 15 - 40)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(19);
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Sóng không khí dạt sang 2 bên
                int shockW = (int) (150 * easeOutQuart(hitP));
                int shockH = (int) (60 * easeOutQuart(hitP)); // Bóp dẹt sóng để tạo cảm giác chấn động mặt đất

                g2.setStroke(GameUtils.getStroke(8f * (1.0f - hitP)));
                g2.setColor(GameUtils.getColor(220, 240, 255, alpha));
                g2.drawOval(defCx - shockW/2, defCy + 20 - shockH/2, shockW, shockH);

                // Lõi vụ nổ gió
                int coreR = (int)(60 * easeOutBack(hitP));
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                g2.fillOval(defCx - coreR, defCy - coreR, coreR * 2, coreR * 2);

                // 2. Vệt chém khí xé toạc màn hình do lực ma sát
                int numSlashes = 5;
                for (int i = 0; i < numSlashes; i++) {
                    double angle = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    int slashDist = (int)(80 * easeOutQuart(hitP));

                    int dx = defCx + (int)(slashDist * Math.cos(angle));
                    int dy = defCy + (int)(slashDist * Math.sin(angle));

                    int slashLen = 20 + GameUtils.vfxRandomInt(30);
                    int ex = dx + (int)(slashLen * Math.cos(angle));
                    int ey = dy + (int)(slashLen * Math.sin(angle));

                    // Nét chém nhọn bay vút ra xa
                    g2.setStroke(GameUtils.getStroke(4f * (1.0f - hitP), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                    g2.drawLine(dx, dy, ex, ey);
                }

                // 3. Khói bụi bắn tung tóe quanh vị trí rớt
                for(int i = 0; i < 8; i++) {
                    double dustAngle = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    int dustDist = (int)(60 * easeOutQuart(hitP));

                    int dustX = defCx + (int)(dustDist * Math.cos(dustAngle));
                    int dustY = defCy + 20 + (int)((dustDist * 0.5) * Math.sin(dustAngle)); // Bụi tản ngang mặt đất

                    int size = (int)((10 + GameUtils.vfxRandomInt(15)) * (1.0f - hitP));
                    if (size > 0) {
                        g2.setColor(GameUtils.getColor(200, 200, 200, alpha));
                        g2.fillOval(dustX - size/2, dustY - size/2, size, size);
                    }
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 65: DRILL PECK (MỎ CHIM KHOAN) - [REWORKED]
    /// Hoàn toàn khác biệt với Horn Attack. Mũi khoan được hình thành
    /// từ một cơn lốc xoáy gió (Tornado Drill) quấn quanh cơ thể.
    /// Va chạm tạo ra một lưỡi cưa gió cắt xé (Shredding Vortex)
    /// xoay tròn tại chỗ, cuốn theo vô số lông chim bay tán loạn.
    /// =======================================================
    public static void drawDrillPeck(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 45;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float dashP = clampProgress(counter, 0, 15);
        float hitP = clampProgress(counter, 15, maxFrames);

        Color windLight = GameUtils.getColor(200, 245, 255, 220); // Gió trắng lóa
        Color windCore = GameUtils.getColor(120, 220, 255, 200);  // Xanh lơ (Lõi lốc)
        Color windEdge = GameUtils.getColor(50, 150, 200, 150);   // Gió xé rách mờ

        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);

        // =======================================================
        // PHASE 1: MŨI KHOAN LỐC XOÁY (TORNADO DRILL) (Frame 0 - 15)
        // =======================================================
        if (dashP > 0 && hitP == 0) {
            float easeDash = dashP * dashP;
            int curX = (int) GameUtils.lerp(atkCx, defCx, easeDash);
            int curY = (int) GameUtils.lerp(atkCy, defCy, easeDash);

            AffineTransform oldTx = g2.getTransform();
            g2.translate(curX, curY);
            g2.rotate(angle);

            // 1. Mũi mỏ chim ẩn bên trong lốc (Chỉ là 1 vệt nhọn sắc lẹm)
            g2.setStroke(GameUtils.getStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER));
            g2.setColor(GameUtils.getColor(255, 255, 255, 255));
            g2.drawLine(-20, 0, 40, 0);

            // 2. VẼ LỐC XOÁY BAO BỌC (TORNADO CONE)
            // Thay vì vẽ 1 cục cứng đơ, ta vẽ vô số các vòng elip xoay tít xô vào nhau
            int numRings = 8;
            for (int i = 0; i < numRings; i++) {
                // Các vòng xoáy tụ dần về phía trước mũi (x = 40)
                int rx = -30 + (i * 10);
                // Càng về mũi, vòng xoáy càng nhỏ lại tạo hình nón (Cone)
                int rh = 60 - (i * 7);
                int rw = 20;

                // Xoay các vòng gió điên cuồng bằng counter
                AffineTransform ringTx = g2.getTransform();
                g2.translate(rx, 0);
                // Giật lác tọa độ Y một chút để tạo độ rung của mũi khoan
                g2.translate(0, Math.sin(counter + i) * 3);
                g2.rotate(counter * 0.8 + i); // Xoay cực gắt

                g2.setStroke(GameUtils.getStroke(3f + (i%2)));
                g2.setColor(i % 2 == 0 ? windLight : windCore);
                // Vẽ các vệt cắt gió bao quanh mỏ chim
                g2.drawOval(-rw/2, -rh/2, rw, rh);

                // Điểm xuyết tia chớp gió
                g2.setColor(windEdge);
                g2.drawArc(-rw/2 - 5, -rh/2 - 5, rw + 10, rh + 10, 0, 180);

                g2.setTransform(ringTx);
            }

            // 3. Vệt gió dài xé rách không gian kéo lùi về sau
            g2.setStroke(GameUtils.getStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(windCore);
            g2.drawLine(-80, -20, -10, -5);
            g2.drawLine(-80, 20, -10, 5);

            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 2: LƯỠI CƯA CẮT XÉ & XOÁY LÔNG CHIM (Frame 15 - 45)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(6565);
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                AffineTransform oldTx = g2.getTransform();
                g2.translate(defCx, defCy);

                // 1. LƯỠI CƯA GIÓ CẮT XÉ (Shredding Buzzsaw)
                // Thay vì sao 4 cánh, tạo ra một vòng tròn cưa máy xoay tít cắt vào đối thủ
                g2.rotate(counter * 1.2); // Xoay lưỡi cưa siêu tốc

                int sawR = (int)(90 * easeOutQuart(hitP)); // Bán kính lưỡi cưa
                int numTeeth = 12; // 12 răng cưa gió

                Path2D.Double buzzsaw = new Path2D.Double();
                for (int i = 0; i < numTeeth * 2; i++) {
                    double a = i * Math.PI / numTeeth;
                    // Răng cưa lởm chởm (Nhọn - Hõm - Nhọn)
                    double r = (i % 2 == 0) ? sawR : sawR * 0.5;
                    // Ép lưỡi cưa sắc nhọn dồn về một hướng xoay (cong như lưỡi hái)
                    double offsetA = (i % 2 == 0) ? 0 : -0.2;

                    double px = r * Math.cos(a + offsetA);
                    double py = r * Math.sin(a + offsetA);

                    if (i == 0) buzzsaw.moveTo(px, py);
                    else buzzsaw.lineTo(px, py);
                }
                buzzsaw.closePath();

                g2.setColor(GameUtils.getColor(200, 245, 255, alpha / 2));
                g2.fill(buzzsaw);
                g2.setStroke(GameUtils.getStroke(4f));
                g2.setColor(windCore);
                g2.draw(buzzsaw);

                g2.setTransform(oldTx); // Trả lại gốc để vẽ phần còn lại

                // 2. TÂM BÃO LỤP BỤP (Core Burst)
                int coreR = (int)(60 * easeOutQuart(hitP));
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                g2.fillOval(-coreR/2, -coreR/2, coreR, coreR);

                // 3. LÔNG CHIM CUỐN TRONG LỐC (Swirling Feathers)
                // Lông chim không văng thẳng ra ngoài nữa, mà bay theo hình xoắn ốc (Spiral)
                int numFeathers = 10;
                for(int i = 0; i < numFeathers; i++) {
                    double baseAngle = (i * Math.PI * 2 / numFeathers);
                    // Góc mở rộng dần theo thời gian tạo thành xoắn ốc (Tornado Vortex)
                    double swirlAngle = baseAngle + (hitP * Math.PI * 2);
                    int dist = (int)(100 * easeOutQuart(hitP)) + GameUtils.vfxRandomInt(30);

                    int fx = (int)(dist * Math.cos(swirlAngle));
                    int fy = (int)(dist * Math.sin(swirlAngle));

                    AffineTransform fTx = g2.getTransform();
                    g2.translate(fx, fy);
                    // Lông chim cũng xoay vòng vòng
                    g2.rotate(swirlAngle + Math.PI/2 + counter * 0.3);

                    // Vẽ lông chim (Feather Shape)
                    Path2D.Double feather = new Path2D.Double();
                    feather.moveTo(0, 0);
                    feather.curveTo(6, -4, 12, -4, 18, -8);
                    feather.curveTo(12, 4, 6, 4, 0, 0);
                    feather.closePath();

                    g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                    g2.fill(feather);
                    g2.setStroke(GameUtils.getStroke(1.5f));
                    g2.setColor(windEdge);
                    g2.draw(feather);
                    g2.drawLine(0, 0, 12, -3); // Sống lông

                    g2.setTransform(fTx);
                }
                g2.setTransform(oldTx);
            }
        }
    }



}
