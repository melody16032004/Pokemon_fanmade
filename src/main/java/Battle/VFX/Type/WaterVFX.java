package Battle.VFX.Type;

import utils.GameUtils;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

import static Battle.VFX.VFXHelper.*;

public class WaterVFX {
    /// =======================================================
    /// CHIÊU BUBBLE (ID 145) - BONG BÓNG NỔ LẤP LÁNH
    /// =======================================================
    public static void drawBubble(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        java.util.Random rand = new java.util.Random(145);
        int numBubbles = 25; // Tăng thêm số lượng bong bóng cho ngợp

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();

        for (int i = 0; i < numBubbles; i++) {
            // [TĂNG TỐC ĐỘ PHUN]: Sinh ra mỗi 2 frame (thay vì 3) để phun ra liên tục hơn
            int birthTime = i * 2;
            int age = counter - birthTime;

            // [TĂNG TỐC ĐỘ BAY]: Thời gian bay chỉ còn 25 frame (cực nhanh), thời gian nổ là 8 frame
            int flyDuration = 25;
            int popDuration = 8;

            // Nếu bong bóng đã ra đời và chưa hết tuổi thọ
            if (age > 0 && age < (flyDuration + popDuration)) {
                int baseSize = 15 + rand.nextInt(15);

                // Điểm bắt đầu (Quanh miệng/tay kẻ ra đòn)
                int startX = atkCx + (rand.nextInt(60) - 30);
                int startY = atkCy + (rand.nextInt(60) - 30);

                // Điểm đích (Tỏa ra quanh bụng kẻ địch)
                int targetX = defCx + (rand.nextInt(80) - 40);
                int targetY = defCy + (rand.nextInt(80) - 40);

                // GIAI ĐOẠN 1: ĐANG BAY TRÊN KHÔNG
                if (age < flyDuration) {
                    float progress = (float)age / flyDuration; // Tiến trình bay: từ 0.0 đến 1.0

                    // THUẬT TOÁN LERP: Tính toán tọa độ hiện tại dựa trên tiến trình bay
                    int currentX = (int)(startX + (targetX - startX) * progress);
                    int currentY = (int)(startY + (targetY - startY) * progress);

                    // TẠO ĐỘ LẮC LƯ: Bong bóng bay lượn sóng (Sine wave) chứ không bay thẳng băng
                    int wobbleY = (int)(Math.sin(progress * Math.PI * 4 + i) * 20);
                    currentY += wobbleY; // Dao động lên xuống

                    // Fade in cực nhanh lúc mới xịt ra
                    float alpha = Math.min(1.0f, progress < 0.2f ? progress * 5f : 1.0f);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                    // Vẽ nền và viền bong bóng
                    g2.setColor(GameUtils.getColor(135, 206, 250, 150));
                    g2.fillOval(currentX - baseSize/2, currentY - baseSize/2, baseSize, baseSize);

                    g2.setStroke(new BasicStroke(2));
                    g2.setColor(GameUtils.getColor(70, 130, 180, 200));
                    g2.drawOval(currentX - baseSize/2, currentY - baseSize/2, baseSize, baseSize);

                    // Highlight pha lê
                    g2.setColor(GameUtils.getColor(255, 255, 255, 220));
                    g2.fillOval(currentX - baseSize/3, currentY - baseSize/3, baseSize/3, baseSize/3);
                }
                // GIAI ĐOẠN 2: CHẠM MỤC TIÊU VÀ NỔ TUNg (POPPING)
                else {
                    int popAge = age - flyDuration;
                    float popAlpha = Math.max(0, 1.0f - (popAge / (float)popDuration)); // Tắt lịm rất nhanh

                    int popSize = baseSize + popAge * 6; // Nở to bục ra siêu nhanh

                    // Lấy tọa độ cuối cùng lúc chạm đích (có cộng dồn độ lắc lư cuối)
                    int endX = targetX;
                    int endY = targetY + (int)(Math.sin(1.0 * Math.PI * 4 + i) * 20);

                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, popAlpha));

                    // Vòng nổ đứt đoạn
                    g2.setColor(GameUtils.getColor(173, 216, 230));
                    g2.setStroke(new BasicStroke(3));
                    g2.drawOval(endX - popSize/2, endY - popSize/2, popSize, popSize);

                    // Nước văng tứ tung
                    g2.setColor(GameUtils.getColor(255, 255, 255, 200));
                    int splashDist = popSize / 2 + popAge * 3;
                    g2.fillOval(endX - splashDist, endY, 5, 5);
                    g2.fillOval(endX + splashDist, endY, 5, 5);
                    g2.fillOval(endX, endY - splashDist, 5, 5);
                    g2.fillOval(endX, endY + splashDist, 5, 5);
                }
            }
        }
        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// ID 55: WATER GUN (SÚNG NƯỚC)
    /// Hiệu ứng: Bắn một luồng đạn nước kéo theo các giọt nhỏ uốn lượn.
    /// Khi chạm mục tiêu sẽ vỡ tung thành sóng âm và nước bắn tóe.
    /// =======================================================
    public static void drawWaterGun(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // --- GIAI ĐOẠN 1: BẮN NHANH VỚI ĐƯỜNG CONG (TỪ FRAME 0 ĐẾN 15) ---
        if (counter < 15) {
            float progress = counter / 15.0f; // Bay vèo trong 15 frame

            // QUAN TRỌNG: Độ cao của đường vồng (Parabola Height)
            // Sếp tăng số này lên (ví dụ 80, 100) nếu muốn nước bắn vút lên cao tận trời rồi mới rớt xuống
            int arcHeight = 60;

            // Vẽ chuỗi các giọt nước nối đuôi nhau
            for (int i = 0; i <= 6; i++) {
                float trailProg = progress - (i * 0.07f);

                if (trailProg > 0 && trailProg < 1.0f) {
                    // 1. Tọa độ bay đường thẳng ban đầu (Linear)
                    int tx = (int) (atkCx + (defCx - atkCx) * trailProg);
                    int ty = (int) (atkCy + (defCy - atkCy) * trailProg);

                    // 2. ÉP ĐƯỜNG BAY CONG LÊN TRÊN VÀ RỚT XUỐNG
                    // Dùng đồ thị Sin nửa chu kỳ (từ 0 đến 180 độ / PI)
                    // Ở giữa đường (0.5), Sin đạt max = 1 -> Tia nước nảy lên cao nhất (arcHeight)
                    int arcOffset = (int) (Math.sin(trailProg * Math.PI) * arcHeight);
                    ty -= arcOffset; // Trừ Y đi để tia nước cong vồng lên trên màn hình

                    // 3. Thêm một chút dao động nhẹ róc rách của chất lỏng
                    int wobble = (int) (Math.sin(counter * 1.5 + i) * 3);
                    ty += wobble;

                    int size = 30 - (i * 4);
                    int alpha = Math.max(0, Math.min(255, 220 - (i * 30)));

                    // Vẽ viền nước (Xanh dương đậm)
                    g2.setColor(GameUtils.getColor(30, 144, 255, alpha));
                    g2.fillOval(tx - size/2, ty - size/2, size, size);

                    // Vẽ lõi nước sáng màu cho các giọt đi đầu
                    if (i <= 2) {
                        g2.setColor(GameUtils.getColor(0, 255, 255, alpha));
                        g2.fillOval(tx - size/3, ty - size/3, size * 2/3, size * 2/3);

                        // Chấm trắng chói lóa
                        g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                        g2.fillOval(tx - size/6, ty - size/6, size/3, size/3);
                    }
                }
            }
        }
        // --- GIAI ĐOẠN 2: CHẠM MỤC TIÊU VÀ NỔ TUNG (TỪ FRAME 15 ĐẾN 30) ---
        else if (counter < 30) {
            float splashProg = (counter - 15) / 15.0f;

            int alpha = (int) (255 * (1.0f - splashProg));
            alpha = Math.max(0, Math.min(255, alpha));

            // Sóng nước văng ra
            g2.setColor(GameUtils.getColor(30, 144, 255, alpha));
            int r1 = (int) (20 + 80 * splashProg);
            g2.setStroke(new BasicStroke(4.0f));
            g2.drawOval(defCx - r1/2, defCy - r1/2, r1, r1);

            g2.setColor(GameUtils.getColor(0, 255, 255, alpha));
            int r2 = (int) (10 + 50 * splashProg);
            g2.setStroke(new BasicStroke(2.0f));
            g2.drawOval(defCx - r2/2, defCy - r2/2, r2, r2);

            // Bọt nước vỡ tan bắn tóe
            g2.setColor(GameUtils.getColor(200, 240, 255, alpha));
            for (int i = 0; i < 6; i++) {
                double rotAngle = i * (Math.PI * 2 / 6.0) + (splashProg * 2.0);
                int px = (int) (defCx + (r1 * 0.6) * Math.cos(rotAngle));
                int py = (int) (defCy + (r1 * 0.6) * Math.sin(rotAngle));

                int pSize = (int) (12 * (1.0f - splashProg));
                if (pSize > 0) {
                    g2.fillOval(px - pSize/2, py - pSize/2, pSize, pSize);
                }
            }
        }
    }

    /// =======================================================
    /// HYDRO PUMP (56) - ĐẠI BÁC NƯỚC SIÊU ÁP SUẤT
    /// =======================================================
    public static void drawHydroPump(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        float alpha = (counter < 50) ? 1.0f : Math.max(0f, (60 - counter) / 10f);
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Tính góc và khoảng cách từ Kẻ ra đòn tới Kẻ bị đánh
        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);
        int distance = (int) Math.hypot(defCx - atkCx, defCy - atkCy);

        // 1. GIAI ĐOẠN 1 (0 -> 15): TỤ ÁP SUẤT NƯỚC XUNG QUANH NÒNG PHÁO
        if (counter < 20) {
            int gatherRadius = 80 - counter * 4; // Vòng tròn rút nhanh vào tâm
            if (gatherRadius > 0) {
                g2.setColor(GameUtils.getColor(0, 150, 255, 180));
                g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawOval(atkCx - gatherRadius, atkCy - gatherRadius, gatherRadius * 2, gatherRadius * 2);

                // Các giọt nước bay ngược vào trong
                for (int i = 0; i < 6; i++) {
                    double a = (i * Math.PI * 2 / 6) - (counter * 0.2);
                    int r = gatherRadius + 15;
                    int px = atkCx + (int)(Math.cos(a) * r);
                    int py = atkCy + (int)(Math.sin(a) * r);
                    g2.fillOval(px - 4, py - 4, 8, 8);
                }
            }
        }

        // 2. GIAI ĐOẠN 2 (10 -> 50): BẮN RA CỘT NƯỚC KHỔNG LỒ (BEAM)
        if (counter >= 10 && counter <= 50) {
            java.awt.geom.AffineTransform oldTx = g2.getTransform();

            // Dời gốc tọa độ về người tấn công và xoay nòng nhắm thẳng vào địch
            g2.translate(atkCx, atkCy);
            g2.rotate(angle);

            // Cột nước lao đi cực nhanh (Speed = 50px/frame)
            int currentDist = Math.min(distance, (counter - 10) * 50);

            // Tính độ dày (Đường kính) của cột nước
            int thickness = 60; // Dày chà bá lửa!
            if (counter < 15) thickness = (counter - 10) * 12; // Phình to lúc mới bắn
            else if (counter > 40) thickness = (50 - counter) * 6; // Teo nhỏ lúc ngắt chiêu

            // --- VẼ 3 LỚP TẠO ĐỘ KHỐI 3D CHO CỘT NƯỚC ---
            // Lớp 1: Viền ngoài cùng (Xanh biển sẫm)
            g2.setColor(GameUtils.getColor(0, 50, 200, 200));
            g2.fillRoundRect(0, -thickness / 2, currentDist, thickness, 20, 20);

            // Lớp 2: Lớp giữa (Xanh Cyan lấp lánh)
            g2.setColor(GameUtils.getColor(50, 200, 255, 230));
            g2.fillRoundRect(0, -thickness / 3, currentDist, thickness * 2/3, 15, 15);

            // Lớp 3: Lõi năng lượng nước (Trắng chói lóa)
            g2.setColor(GameUtils.getColor(255, 255, 255, 255));
            g2.fillRoundRect(0, -thickness / 6, currentDist, thickness / 3, 5, 5);

            // --- DÒNG ÁP SUẤT CHẠY DỌC CỘT NƯỚC (High-Speed Flow Lines) ---
            g2.setColor(GameUtils.getColor(255, 255, 255, 180));
            g2.setStroke(new BasicStroke(3));
            for (int i = 0; i < 6; i++) {
                // Các vệt nước trôi siêu tốc (Speed = 40) về phía trước
                int lineX = ((counter * 40) + (i * 90)) % Math.max(1, currentDist);

                // [ĐÃ VÁ LỖI CRASH]: Dùng Math.max(1, ...) để chốt chặn không bao giờ bị chia lấy dư cho 0
                int denominator = Math.max(1, thickness * 2/3);
                int lineY = -thickness/3 + (i * 27) % denominator;

                g2.drawLine(lineX, lineY, lineX + 60, lineY);
            }

            g2.setTransform(oldTx);
        }

        // 3. GIAI ĐOẠN 3 (15 -> 60): VỤ NỔ NƯỚC KHI VA CHẠM ĐÍCH
        if (counter >= 15) {
            int impactTime = counter - 15;

            // Sóng xung kích khổng lồ dội ra
            int splashRadius = impactTime * 8; // Lan cực nhanh
            if (splashRadius < 200) {
                g2.setColor(GameUtils.getColor(0, 180, 255, Math.max(0, 200 - impactTime * 4)));
                g2.setStroke(new BasicStroke(10 - impactTime/5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawOval(defCx - splashRadius, defCy - splashRadius, splashRadius * 2, splashRadius * 2);
            }

            // Bọt nước tản mác, văng tung tóe và rớt xuống do trọng lực
            g2.setColor(GameUtils.getColor(150, 240, 255, Math.max(0, 255 - impactTime * 5)));
            for (int i = 0; i < 16; i++) { // 16 cục bọt văng ra
                double a = (i * Math.PI * 2 / 16) + (impactTime * 0.1);
                int rStart = 30 + impactTime * 8;

                int pX = defCx + (int)(Math.cos(a) * rStart);
                // Cộng thêm (impactTime * 3) để tạo cảm giác bọt nước rớt phịch xuống đất
                int pY = defCy + (int)(Math.sin(a) * rStart) + (impactTime * 3);

                int size = Math.max(3, 15 - (impactTime / 3)); // Bọt bự chà bá rồi nhỏ dần
                g2.fillOval(pX, pY, size, size);
            }
        }

        g2.setComposite(oldComp);
    }

    /// =======================================================
    /// CHIÊU WITHDRAW (ID 110) - KHIÊN LỤC GIÁC (MAI RÙA) CO RÚT
    /// =======================================================
    public static void drawWithdraw(Graphics2D g2, int cx, int cy, int counter) {
        int duration = 45; // Chiêu kéo dài 45 frame
        if (counter > duration) return;

        // Tính toán độ mờ (Mờ dần ở 15 frame cuối)
        float alpha;
        if (counter < 10) alpha = counter / 10f; // Fade in nhanh
        else if (counter > duration - 15) alpha = (duration - counter) / 15f; // Fade out từ từ
        else alpha = 1.0f;

        if (alpha <= 0.01f) return;

        Composite oldComposite = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // 1. HIỆU ỨNG CO RÚT (WITHDRAWING)
        // Khiên xuất hiện rất to (bán kính 90), sau đó thu nhỏ cực nhanh về 50 để ép sát vào người
        int radius;
        if (counter < 12) {
            radius = 90 - (counter * 3);
        } else {
            // Ép xong thì tỏa sáng và đập nhịp (pulse) nhẹ nhàng thể hiện sự vững chãi
            radius = 50 + (int)(Math.sin(counter * 0.2) * 3);
        }

        // 2. VẼ HÌNH LỤC GIÁC (MÔ PHỎNG MAI RÙA CƠ BẢN)
        java.awt.geom.Path2D.Double hex = new java.awt.geom.Path2D.Double();
        for(int i = 0; i < 6; i++) {
            // Xoay góc 30 độ (Math.PI/6) để lục giác có đáy phẳng nằm ngang
            double angle = i * Math.PI / 3 + Math.PI / 6;
            double hx = cx + Math.cos(angle) * radius;
            // Bóp dẹt nhẹ trục Y (nhân 0.85) để tạo góc nhìn phối cảnh 3D hơi nghiêng
            double hy = cy + Math.sin(angle) * radius * 0.85;

            if (i == 0) hex.moveTo(hx, hy);
            else hex.lineTo(hx, hy);
        }
        hex.closePath();

        // Tô nền khiên màu Xanh dương trong suốt
        g2.setColor(GameUtils.getColor(60, 150, 220, 120));
        g2.fill(hex);

        // Vẽ viền khiên màu Xanh Cyan sáng rực
        g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(GameUtils.getColor(150, 240, 255));
        g2.draw(hex);

        // 3. VẼ CÁC ĐƯỜNG VÂN BÊN TRONG MAI RÙA
        g2.setStroke(new BasicStroke(2));
        // Tâm mai rùa
        int innerRadius = radius / 2;
        g2.drawOval(cx - innerRadius, cy - (int)(innerRadius*0.85), innerRadius*2, (int)(innerRadius*2*0.85));

        // Nối tâm ra các đỉnh (Giống thiết kế mai của Squirtle)
        for(int i = 0; i < 6; i++) {
            double angle = i * Math.PI / 3 + Math.PI / 6;
            double hx = cx + Math.cos(angle) * radius;
            double hy = cy + Math.sin(angle) * radius * 0.85;

            double ix = cx + Math.cos(angle) * innerRadius;
            double iy = cy + Math.sin(angle) * innerRadius * 0.85;
            g2.drawLine((int)ix, (int)iy, (int)hx, (int)hy);
        }

        // 4. HIỆU ỨNG LÓE SÁNG "CỨNG CÁP" (HARDENING FLASH)
        // Ngay khoảnh khắc khiên co rút xong (frame 12-20), chớp trắng màn hình 1 phát!
        if (counter > 12 && counter < 20) {
            float flashAlpha = 1.0f - (counter - 12) / 8f;
            if (flashAlpha > 0) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashAlpha * alpha));
                g2.setColor(Color.WHITE);
                g2.fill(hex);
            }
        }

        g2.setComposite(oldComposite);
    }

    /// =======================================================
    /// CHIÊU 57: SURF (LƯỚT SÓNG) - [ĐÃ FIX HƯỚNG SÓNG]
    /// Triệu hồi một ngọn sóng thần khổng lồ cuồn cuộn dâng lên
    /// và càn quét TRỰC DIỆN từ bên người tung chiêu sang bên địch.
    /// Ngọn sóng luôn dựng thẳng đứng, không bị xoay lệch trục.
    /// =======================================================
    public static void drawSurf(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float riseP = clampProgress(counter, 0, 25);
        float tidalP = clampProgress(counter, 25, maxFrames);

        // Bảng màu Đại dương
        Color waterDeep = GameUtils.getColor(10, 80, 180, 240);
        Color waterMid = GameUtils.getColor(30, 120, 220, 200);
        Color waterFoam = GameUtils.getColor(220, 245, 255, 255);

        // [QUAN TRỌNG] Xác định hướng đánh: 1 (Sang phải) hoặc -1 (Sang trái)
        int dir = (defCx >= atkCx) ? 1 : -1;

        // =======================================================
        // PHASE 1: SÓNG THẦN KHỔNG LỒ DÂNG LÊN TRỰC DIỆN
        // =======================================================
        if (riseP > 0 && tidalP == 0) {
            int waveHeight = (int) (280 * easeOutBack(riseP));
            int waveWidth = 600; // Chiều rộng bao phủ nửa màn hình

            AffineTransform oldTx = g2.getTransform();

            // Dời tâm xuống mặt đất một chút, lùi về sau lưng kẻ đánh
            g2.translate(atkCx - (50 * dir), atkCy + 50);

            // Vẽ khối sóng thần dựng thẳng đứng
            Path2D.Double waveWall = new Path2D.Double();
            waveWall.moveTo(-waveWidth, 20); // Đáy trái
            waveWall.lineTo(waveWidth, 20);  // Đáy phải
            waveWall.lineTo(waveWidth, -waveHeight * 0.7f); // Leo lên
            // Bo tròn trên đỉnh sóng
            waveWall.curveTo(waveWidth/2, -waveHeight, -waveWidth/2, -waveHeight, -waveWidth, -waveHeight * 0.7f);
            waveWall.closePath();

            // Đổ màu từ dưới lên trên
            LinearGradientPaint bodyGrad = new LinearGradientPaint(
                    0, 20, 0, -waveHeight,
                    new float[]{0.0f, 0.7f, 1.0f},
                    new Color[]{waterDeep, waterMid, waterFoam}
            );
            g2.setPaint(bodyGrad);
            g2.fill(waveWall);

            // Bọt tuyết sôi sục trên đỉnh
            g2.setColor(waterFoam);
            for(int i = 0; i < 20; i++) {
                int fx = -waveWidth/2 + (waveWidth / 20) * i + GameUtils.randomIntWithTarget(40);
                int fy = -waveHeight + GameUtils.randomIntWithTarget(50);
                int size = 20 + GameUtils.randomIntWithTarget(40);
                g2.fillOval(fx - size/2, fy - size/2, size, size);
            }

            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 2: CÀN QUÉT THẲNG TẮP VÀ NỔ VA CHẠM
        // =======================================================
        if (tidalP > 0 && tidalP <= 1.0f) {
            int alpha = (int) (255 * (1.0f - tidalP));
            if (alpha > 0) {
                GameUtils.setSeed(57);

                // 1. NGỌN SÓNG CÀN QUÉT (Chạy thẳng từ Ta sang Địch)
                int curX = (int) GameUtils.lerp(atkCx, defCx, tidalP);
                int curY = (int) GameUtils.lerp(atkCy, defCy, tidalP);

                AffineTransform oldTx = g2.getTransform();
                g2.translate(curX, curY + 40); // Sóng càn trên mặt đất

                int frontH = 150 + (int)(50 * (1.0f - tidalP));
                // Mũi sóng chĩa về phía trước, Đuôi sóng dài ra phía sau
                int crestX = 150 * dir;
                int tailX = -250 * dir;

                // Vẽ mặt sóng lướt đi (Curling Wave)
                Path2D.Double waveFront = new Path2D.Double();
                waveFront.moveTo(tailX, 20);
                waveFront.lineTo(crestX, 20);
                // Vút cong lên mũi sóng
                waveFront.curveTo(crestX, -frontH * 0.3f, crestX * 0.5f, -frontH, 0, -frontH);
                // Tuột cong xuống đuôi sóng
                waveFront.curveTo(tailX * 0.5f, -frontH * 0.8f, tailX, -frontH * 0.5f, tailX, 20);
                waveFront.closePath();

                // Đổ màu mượt cho bụng sóng
                RadialGradientPaint frontGrad = new RadialGradientPaint(
                        new Point(crestX/2, -frontH/2), 200,
                        new float[]{0.0f, 0.6f, 1.0f},
                        new Color[]{waterFoam, waterMid, waterDeep}
                );
                g2.setPaint(frontGrad);
                g2.fill(waveFront);

                // Bọt nước văng ngược lại phía sau
                g2.setColor(waterFoam);
                for(int i = 0; i < 20; i++) {
                    double sx = tailX + GameUtils.vfxRandomInt(150) * dir;
                    double sy = -frontH + GameUtils.vfxRandomInt(frontH);
                    int size = 15 + GameUtils.vfxRandomInt(30);

                    sx -= 150 * tidalP * dir; // Bị gió tạt tuột về sau
                    size *= (int) (1.0f - tidalP);

                    if (size > 0) g2.fillOval((int)sx, (int)sy, size, size);
                }
                g2.setTransform(oldTx);

                // 2. VỤ NỔ NƯỚC TẠI MỤC TIÊU (Khi sóng ập vào)
                float impactP = clampProgress(counter, 45, maxFrames);
                if (impactP > 0) {
                    int impactAlpha = (int)(255 * (1.0f - impactP));

                    // Vòng sóng xung kích bè dạt
                    int swW = (int) (220 * easeOutQuart(impactP));
                    int swH = (int) (70 * easeOutQuart(impactP));

                    g2.setStroke(GameUtils.getStroke(12f * (1.0f - impactP)));
                    g2.setColor(GameUtils.getColor(220, 245, 255, impactAlpha));
                    g2.drawOval(defCx - swW/2, defCy + 20 - swH/2, swW, swH);

                    g2.setStroke(GameUtils.getStroke(5f * (1.0f - impactP)));
                    g2.setColor(waterMid);
                    g2.drawOval(defCx - swW/2 - 10, defCy + 25 - swH/2, swW + 20, swH);

                    // Tia nước bắn tóe lòa
                    int numTiaNuoC = 14;
                    g2.setStroke(GameUtils.getStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    for(int i = 0; i < numTiaNuoC; i++) {
                        double a = GameUtils.vfxRandomDouble() * Math.PI * 2;
                        int dist = (int)((40 + GameUtils.vfxRandomInt(80)) * easeOutQuart(impactP));

                        int ex = defCx + (int)(dist * Math.cos(a));
                        int ey = defCy + 20 + (int)(dist * Math.sin(a)*0.4);

                        int len = 20 + GameUtils.vfxRandomInt(30);
                        int sx = ex - (int)(len * Math.cos(a));
                        int sy = ey - (int)(len * Math.sin(a)*0.4);

                        g2.setColor(i % 2 == 0 ? waterFoam : waterMid);
                        g2.drawLine(sx, sy, ex, ey);
                    }
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 61: BUBBLE BEAM (CHÙM BONG BÓNG)
    /// Xả một loạt bong bóng nước lấp lánh xối xả vào mục tiêu.
    /// Các bong bóng bay theo quỹ đạo lượn sóng xoắn xuýt vào nhau.
    /// Khi chạm đích, bong bóng vỡ tung lụp bụp tạo ra bọt nước.
    /// =======================================================
    public static void drawBubbleBeam(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 55; // Kéo dài một chút để xả hết trọn vẹn băng đạn bong bóng
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Góc bắn từ Kẻ tấn công tới Mục tiêu
        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);

        // Bảng màu Bong bóng lấp lánh (Iridescent Water)
        Color bubbleFill = GameUtils.getColor(180, 240, 255, 150); // Xanh nhạt trong suốt
        Color bubbleEdge = GameUtils.getColor(100, 200, 255, 255); // Viền xanh lam
        Color bubbleShine = GameUtils.getColor(255, 255, 255, 220); // Đốm sáng phản chiếu trắng

        GameUtils.setSeed(61);
        int numBubbles = 25; // Số lượng bong bóng trong chùm đạn

        // =======================================================
        // VÒNG LẶP XỬ LÝ TỪNG BONG BÓNG ĐỘC LẬP
        // =======================================================
        for (int i = 0; i < numBubbles; i++) {
            // Mỗi bong bóng xuất phát trễ hơn nhau 1 frame để tạo thành 1 dải bắn liên tục
            int startFrame = i;
            int endFrame = startFrame + 20; // Mỗi bong bóng mất 20 frame để bay tới đích

            float flyP = clampProgress(counter, startFrame, endFrame);

            // Random kích thước và biên độ dao động của từng bong bóng
            int size = 12 + GameUtils.vfxRandomInt(16);
            int amplitude = 15 + GameUtils.vfxRandomInt(30);
            // Đảo chiều dao động luân phiên
            if (i % 2 == 0) amplitude = -amplitude;

            // ---------------------------------------------------
            // PHASE 1: BONG BÓNG ĐANG BAY (flyP từ 0 -> 1)
            // ---------------------------------------------------
            if (flyP > 0 && flyP < 1.0f) {
                // Tọa độ gốc đi thẳng
                double baseX = GameUtils.lerp(atkCx, defCx, easeOutQuart(flyP));
                double baseY = GameUtils.lerp(atkCy, defCy, easeOutQuart(flyP));

                // Tính toán độ lượn sóng (Wobble) VUÔNG GÓC với hướng bắn
                // Giúp bong bóng luôn lượn đẹp mắt dù bắn từ trái sang hay phải sang
                double offsetMag = Math.sin(flyP * Math.PI * 3 + i) * amplitude;

                int bx = (int) (baseX + offsetMag * Math.cos(angle + Math.PI/2));
                int by = (int) (baseY + offsetMag * Math.sin(angle + Math.PI/2));

                // Vẽ Bong bóng (Bubble)
                g2.setColor(bubbleFill);
                g2.fillOval(bx - size/2, by - size/2, size, size);

                g2.setStroke(GameUtils.getStroke(2f));
                g2.setColor(bubbleEdge);
                g2.drawOval(bx - size/2, by - size/2, size, size);

                // Vẽ đốm chớp sáng chéo trên bong bóng (Reflection Highlight)
                g2.setColor(bubbleShine);
                g2.fillOval(bx - size/4, by - size/4, size/3, size/3);
            }

            // ---------------------------------------------------
            // PHASE 2: BONG BÓNG CHẠM ĐÍCH VÀ VỠ (Sau endFrame)
            // ---------------------------------------------------
            else if (flyP == 1.0f && counter <= endFrame + 10) {
                // Bong bóng vỡ trong vòng 10 frame sau khi chạm đích
                float popP = clampProgress(counter, endFrame, endFrame + 10);
                int popAlpha = (int)(255 * (1.0f - popP));

                if (popAlpha > 0) {
                    // Tọa độ vỡ hơi lệch lộn xộn quanh mục tiêu
                    int popX = defCx + (-30 + GameUtils.vfxRandomInt(60));
                    int popY = defCy + (-30 + GameUtils.vfxRandomInt(60));

                    // Vòng nước nhỏ nổ bung ra
                    int ringSize = size + (int)(25 * popP);
                    g2.setStroke(GameUtils.getStroke(3f * (1.0f - popP)));
                    g2.setColor(GameUtils.getColor(180, 240, 255, popAlpha));
                    g2.drawOval(popX - ringSize/2, popY - ringSize/2, ringSize, ringSize);

                    // Mấy giọt bọt nước lắt nhắt văng ra
                    for (int j = 0; j < 3; j++) {
                        double dropAngle = GameUtils.vfxRandomDouble() * Math.PI * 2;
                        int dropDist = (int)(15 * easeOutQuart(popP));
                        int dx = popX + (int)(dropDist * Math.cos(dropAngle));
                        int dy = popY + (int)(dropDist * Math.sin(dropAngle));

                        g2.setColor(GameUtils.getColor(255, 255, 255, popAlpha));
                        g2.fillOval(dx - 2, dy - 2, 4, 4);
                    }
                }
            }
        }
    }

    /// =======================================================
    /// 127. WATERFALL - LEO THÁC / THÁC NƯỚC (HỆ WATER - PHYSICAL)
    /// =======================================================
    public static void drawWaterfall(Graphics2D g2, Rectangle defenderRect, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Lấy tâm X và Mép Dưới Y của mục tiêu
        int defCx = defenderRect.x + defenderRect.width / 2;
        // [CẬP NHẬT TRỌNG TÂM]: Lấy mép dưới cùng của khung ảnh làm gốc phun nước!
        int bottomY = defenderRect.y + defenderRect.height;

        // Palette màu Hệ Nước
        Color waterDark = utils.GameUtils.getColor(0, 80, 200, 220);
        Color waterLight = utils.GameUtils.getColor(50, 200, 255, 220);
        Color foam = utils.GameUtils.getColor(255, 255, 255, 230);

        // Hiệu ứng Fade in/out
        float alpha = 1.0f;
        if (counter < 10) alpha = counter / 10f;
        if (counter > 45) alpha = Math.max(0f, 1.0f - ((counter - 45) / 15f));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Thông số Cột Nước
        int pillarWidth = defenderRect.width + 20 + (int)(Math.sin(counter * 0.5) * 10); // Rộng hơn Pokemon một chút
        int maxTopY = defenderRect.y - 40; // Phun vượt qua đầu Pokemon 40px
        int currentTopY = maxTopY;

        // PHASE 1: Cột nước trồi lên cực mạnh (Frame 0 -> 15)
        if (counter < 15) {
            float p = counter / 15f;
            currentTopY = bottomY - (int)((bottomY - maxTopY) * p);
        }
        // PHASE 3: Cột nước đổ sập xuống (Frame 46 -> 60)
        else if (counter > 45) {
            float p = (counter - 45) / 15f;
            currentTopY = maxTopY + (int)((bottomY - maxTopY) * p);
        }

        int pillarHeight = bottomY - currentTopY;

        // 1. VẼ CỘT NƯỚC CHÍNH BẰNG LINEAR GRADIENT
        if (pillarHeight > 0) {
            LinearGradientPaint pillarPaint = new LinearGradientPaint(
                    defCx - pillarWidth / 2f, currentTopY,
                    defCx + pillarWidth / 2f, currentTopY,
                    new float[]{0.0f, 0.2f, 0.5f, 0.8f, 1.0f},
                    new Color[]{waterDark, waterLight, Color.WHITE, waterLight, waterDark}
            );
            g2.setPaint(pillarPaint);
            g2.fillRoundRect(defCx - pillarWidth / 2, currentTopY, pillarWidth, pillarHeight, 15, 15);

            // Vẽ các vệt nước (Speed lines) cuộn ngược lên trên
            g2.setColor(foam);
            for (int i = 0; i < 6; i++) {
                int streakX = defCx - pillarWidth / 2 + 8 + i * (pillarWidth / 6);

                int streakY = bottomY - ((counter * 30 + i * 50) % Math.max(1, pillarHeight));
                int streakLength = 30 + (i % 3) * 15;

                if (streakY - streakLength > currentTopY) {
                    g2.fillRoundRect(streakX, streakY - streakLength, 4, streakLength, 2, 2);
                }
            }
        }

        // 2. VỤNG BỌT NƯỚC SÔI SỤC DƯỚI CHÂN (Splash Base)
        int splashW = pillarWidth + 40 + (int)(Math.sin(counter * 0.8) * 20);
        int splashH = 25 + (int)(Math.cos(counter * 0.8) * 8);
        g2.setColor(foam);
        // Vẽ ngay tại đáy cột nước (mép dưới ảnh Pokemon)
        g2.fillOval(defCx - splashW / 2, bottomY - splashH / 2, splashW, splashH);

        g2.setColor(waterLight);
        g2.setStroke(new BasicStroke(3));
        g2.drawOval(defCx - splashW / 2 + 5, bottomY - splashH / 2 + 5, splashW - 10, splashH - 10);

        // 3. CÁC GIỌT NƯỚC VĂNG TUNG TÓE LÊN TRỜI
        for (int i = 0; i < 10; i++) {
            double angle = Math.PI + (i * Math.PI / 9) + (counter * 0.05);
            int dist = 15 + ((counter * 5 + i * 18) % 80);

            int dropX = defCx + (int)(Math.cos(angle) * dist);
            int dropY = bottomY + (int)(Math.sin(angle) * dist);

            g2.setColor(waterLight);
            g2.fillOval(dropX, dropY, 8, 8);
            g2.setColor(Color.WHITE);
            g2.fillOval(dropX + 1, dropY + 1, 3, 3);
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 128. CLAMP - KẸP VỎ TRAI (HỆ WATER - PHYSICAL)
    /// =======================================================
    public static void drawClamp(Graphics2D g2, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Hiệu ứng Fade out lúc nhả kẹp (Frame 45 -> 60)
        float alpha = 1.0f;
        if (counter > 45) {
            alpha = Math.max(0f, 1.0f - ((counter - 45) / 15f));
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Kích thước Vỏ Trai
        int shellW = 80;  // Bán kính ngang
        int shellH = 140; // Đường kính dọc (độ cao vỏ)

        // 1. TÍNH TOÁN KHOẢNG CÁCH KẸP (Offset)
        int offset;
        if (counter < 15) {
            // Bay từ 2 bên vào (Frame 0 -> 15)
            offset = 120 - (int)((counter / 15f) * 120);
        } else if (counter <= 45) {
            // Kẹp chặt và rung bần bật ép mục tiêu (Frame 16 -> 45)
            offset = (int)(Math.sin(counter * 2.0) * 4); // Rung qua lại
        } else {
            // Nhả kẹp và mờ dần (Frame 46 -> 60)
            offset = (int)(((counter - 45) / 15f) * 30);
        }

        // 2. VỤ NỔ NƯỚC KHI VỪA SẬP KẸP (Water Splash)
        if (counter >= 15 && counter <= 50) {
            g2.setColor(utils.GameUtils.getColor(50, 200, 255, 200)); // Nước màu Cyan lấp lánh
            for(int i = 0; i < 8; i++) {
                // Nước xịt mạnh theo chiều dọc ra từ khe hở của vỏ trai
                double ang = (i % 2 == 0) ? (Math.PI/2 - 0.3 + Math.random()*0.6) : (3*Math.PI/2 - 0.3 + Math.random()*0.6);
                int dist = 10 + ((counter * 8 + i * 20) % 80);

                int dropX = defCx + (int)(Math.cos(ang) * dist * 0.3); // Xịt dọc lên xuống
                int dropY = defCy - (int)(Math.sin(ang) * dist);

                g2.fillOval(dropX - 4, dropY - 4, 8, 8);

                // Bọt bong bóng
                g2.setColor(Color.WHITE);
                g2.drawOval(dropX - 6, dropY - 6, 12, 12);
                g2.setColor(utils.GameUtils.getColor(50, 200, 255, 200)); // Trả màu
            }
        }

        // 3. VẼ HAI MẢNH VỎ TRAI (Clam Shells)
        Color shellBase = utils.GameUtils.getColor(200, 210, 225); // Xám xanh nhạt (Màu vỏ)
        Color shellLine = utils.GameUtils.getColor(100, 110, 130); // Xám đậm (Viền nếp gấp)
        Color shellInside = utils.GameUtils.getColor(255, 160, 180); // Hồng nhạt (Thịt trai bên trong)

        // ================= MẢNH BÊN TRÁI =================
        int leftX = defCx - offset;

        // Vẽ phần thịt lòi ra khi vỏ chưa sập hẳn (Tạo góc nhìn 3D)
        if (offset > 5) {
            g2.setColor(shellInside);
            g2.fillArc(leftX - 15, defCy - shellH/2 + 10, 30, shellH - 20, 270, 180);
        }

        // Vỏ ngoài bên trái (Vẽ nửa cung tròn trái)
        g2.setColor(shellBase);
        g2.fillArc(leftX - shellW, defCy - shellH/2, shellW * 2, shellH, 90, 180);
        g2.setColor(shellLine);
        g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(leftX - shellW, defCy - shellH/2, shellW * 2, shellH, 90, 180);

        // Vẽ nếp gấp của vỏ trai (Ridges)
        g2.setStroke(new BasicStroke(2));
        g2.drawArc(leftX - shellW + 20, defCy - shellH/2 + 15, shellW * 2 - 40, shellH - 30, 90, 180);
        g2.drawArc(leftX - shellW + 40, defCy - shellH/2 + 30, shellW * 2 - 80, shellH - 60, 90, 180);
        g2.drawLine(leftX, defCy - shellH/2, leftX, defCy + shellH/2); // Sống kẹp dọc


        // ================= MẢNH BÊN PHẢI =================
        int rightX = defCx + offset;

        // Vẽ phần thịt lòi ra
        if (offset > 5) {
            g2.setColor(shellInside);
            g2.fillArc(rightX - 15, defCy - shellH/2 + 10, 30, shellH - 20, 90, 180);
        }

        // Vỏ ngoài bên phải (Vẽ nửa cung tròn phải)
        g2.setColor(shellBase);
        g2.fillArc(rightX - shellW, defCy - shellH/2, shellW * 2, shellH, 270, 180);
        g2.setColor(shellLine);
        g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(rightX - shellW, defCy - shellH/2, shellW * 2, shellH, 270, 180);

        // Nếp gấp
        g2.setStroke(new BasicStroke(2));
        g2.drawArc(rightX - shellW + 20, defCy - shellH/2 + 15, shellW * 2 - 40, shellH - 30, 270, 180);
        g2.drawArc(rightX - shellW + 40, defCy - shellH/2 + 30, shellW * 2 - 80, shellH - 60, 270, 180);
        g2.drawLine(rightX, defCy - shellH/2, rightX, defCy + shellH/2); // Sống kẹp dọc

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 152: CRABHAMMER (BÚA CUA KẸP - CÚ GIÁNG THỦY THẦN)
    /// =======================================================
    public static void drawCrabhammer(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int MAX_FRAMES = 75;
        if (counter > MAX_FRAMES) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Check hướng đánh để lật (Flip) hình cái càng cua
        boolean isFacingRight = defCx >= atkCx;
        int dir = isFacingRight ? 1 : -1;

        int clawX = 0, clawY = 0;
        double clawAngle = 0;
        float clawAlpha = 1f;

        // =======================================================
        // GIAI ĐOẠN 1: GỒNG CÀNG NĂNG LƯỢNG LÊN CAO (Counter 0 -> 25)
        // =======================================================
        if (counter < 25) {
            float p = counter / 25f;
            // Vọt lên trên không trung
            clawX = (int) GameUtils.lerp(atkCx, defCx - dir * 40, p);
            clawY = (int) GameUtils.lerp(atkCy, defCy - 150, (float) Math.sin(p * Math.PI / 2));
            clawAngle = GameUtils.lerp((float) -Math.PI/6, (float) -Math.PI/3, p); // Ngửa càng ra sau lấy đà
        }
        // =======================================================
        // GIAI ĐOẠN 2: BỔ XUỐNG VỚI TỐC ĐỘ BÀN THỜ (Counter 25 -> 30)
        // =======================================================
        else if (counter <= 30) {
            float p = (counter - 25) / 5f; // Quét trong 5 frame
            clawX = (int) GameUtils.lerp(defCx - dir * 40, defCx, p);
            clawY = (int) GameUtils.lerp(defCy - 150, defCy - 20, p);
            clawAngle = GameUtils.lerp((float) -Math.PI/3, (float) Math.PI/3, p); // Quập càng cắm thẳng xuống đất
        }
        // =======================================================
        // GIAI ĐOẠN 3: DƯ ÂM VÀ TAN BIẾN (Counter 30 -> 40)
        // =======================================================
        else {
            float p = Math.min(1f, (counter - 30) / 10f);
            clawAlpha = 1f - p;
            clawX = defCx;
            clawY = defCy - 20;
            clawAngle = Math.PI/3;
        }

        // --- VẼ CÀNG CUA NĂNG LƯỢNG NƯỚC (ZERO ALLOCATION TRANSFORM) ---
        if (clawAlpha > 0) {
            // Tịnh tiến tọa độ, lật hình nếu đánh từ phải qua trái, rồi xoay góc
            g2.translate(clawX, clawY);
            if (!isFacingRight) g2.scale(-1, 1);
            g2.rotate(clawAngle);

            int alphaInt = (int)(255 * clawAlpha);

            // Khối năng lượng gốc (Cổ tay / Base)
            g2.setColor(GameUtils.getColor(20, 100, 220, alphaInt)); // Xanh đại dương sẫm
            g2.fillOval(-35, -25, 50, 50);

            // Hai gọng kìm (Pincers) - Dùng stroke tròn bao ngầu
            g2.setStroke(GameUtils.getStroke(20f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(-10, -10, 30, -35); // Gọng trên (dài và to hơn)
            g2.drawLine(-10, 5, 20, 25);    // Gọng dưới (ngắn)

            // Lõi năng lượng phát sáng rực (Inner Glow)
            g2.setColor(GameUtils.getColor(120, 220, 255, alphaInt)); // Trắng xanh
            g2.fillOval(-25, -15, 30, 30);
            g2.setStroke(GameUtils.getStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(-5, -5, 25, -30);
            g2.drawLine(-5, 5, 15, 20);

            // HOÀN TRẢ LẠI HỆ TỌA ĐỘ VỀ GỐC (Làm ngược lại với lúc nãy)
            g2.rotate(-clawAngle);
            if (!isFacingRight) g2.scale(-1, 1);
            g2.translate(-clawX, -clawY);
        }

        // =======================================================
        // VỤ NỔ IMPACT: CỘT NƯỚC & HẠT BẮN TUNG TÓE (Counter 30 -> 75)
        // =======================================================
        if (counter >= 30) {
            int impactFrame = counter - 30;

            // 1. Cột nước áp lực cao phun trào từ mặt đất
            if (impactFrame < 20) {
                float pillarP = impactFrame / 20f;
                float pillarAlpha = 1f - pillarP;
                int pw = (int)(60 * (1f - pillarP) + 20); // Cột thuôn nhọn dần về cuối
                int ph = (int)(180 * Math.sin(pillarP * Math.PI)); // Bắn thẳng lên cao 180px

                g2.setColor(GameUtils.getColor(30, 144, 255, (int)(180 * pillarAlpha)));
                g2.fillRoundRect(defCx - pw/2, defCy + 20 - ph, pw, ph, 15, 15);

                // Lõi sủi bọt trắng của cột nước
                g2.setColor(GameUtils.getColor(150, 220, 255, (int)(180 * pillarAlpha)));
                g2.fillRoundRect(defCx - pw/4, defCy + 20 - ph + 10, pw/2, ph - 20, 10, 10);
            }

            // 2. Chớp sáng vụ nổ Critical
            if (impactFrame < 6) {
                float fAlpha = 1f - (impactFrame / 6f);
                g2.setColor(GameUtils.getColor(255, 255, 255, (int)(255 * fAlpha)));
                g2.fillOval(defCx - 90, defCy - 70, 180, 140);
            }

            // 3. Các hạt nước lớn văng ra xung quanh (Công thức ném xiên Parabola bạo lực)
            int numDrops = 14; // Sôi động hẳn lên với 14 hạt
            for (int i = 0; i < numDrops; i++) {
                float dropP = impactFrame / 45f; // Bay 45 frame mới rơi hết
                if (dropP > 1f) continue;

                float dropAlpha = 1f - dropP;
                // Cày bung nước lên nửa trên màn hình (0 đến -180 độ)
                double angle = -Math.PI + (i * Math.PI / (numDrops - 1));
                float speed = 12f + (i % 3) * 3; // Lực bắn cực bạo (Tới 18px/frame)
                float gravity = 1.5f;            // Rơi nặng như búa tạ

                // Xoay quanh trục mục tiêu
                int dx = defCx + (int)(Math.cos(angle) * speed * impactFrame);
                int dy = defCy + 10 + (int)(Math.sin(angle) * speed * impactFrame + 0.5f * gravity * impactFrame * impactFrame);

                int dSize = 5 + (i % 4);
                g2.setColor(GameUtils.getColor(50, 150, 255, (int)(255 * dropAlpha))); // Viền xanh lam
                g2.fillOval(dx - dSize/2, dy - dSize/2, dSize, dSize);

                g2.setColor(GameUtils.getColor(200, 255, 255, (int)(255 * dropAlpha))); // Lõi nước sáng bóng
                g2.fillOval(dx - dSize/4, dy - dSize/4, dSize/2, dSize/2);
            }
        }
    }





}
