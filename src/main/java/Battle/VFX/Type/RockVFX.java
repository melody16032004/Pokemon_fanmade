package Battle.VFX.Type;

import utils.GameUtils;

import java.awt.*;

import static Battle.VFX.VFXHelper.drawBoulderShape;

public class RockVFX {
    /// =======================================================
    /// ROLLOUT (205) / ICE BALL (301) - LĂN TRÒN / CẦU BĂNG
    /// =======================================================
    public static void drawRollout(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter, int rolloutCount, int moveId) {
        // Kéo dài 50 frame
        float alpha = (counter < 40) ? 1.0f : Math.max(0f, (50 - counter) / 10f);
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Phân biệt màu sắc: Rollout (Hệ Đá) vs Ice Ball (Hệ Băng)
        Color mainColor, shadowColor, dustColor, blastColor;
        if (moveId == 301) { // Ice Ball
            mainColor = GameUtils.getColor(180, 240, 255);      // Tuyết trắng xanh
            shadowColor = GameUtils.getColor(100, 200, 255);    // Băng lạnh
            dustColor = GameUtils.getColor(220, 250, 255, 150); // Bụi tuyết
            blastColor = GameUtils.getColor(200, 255, 255);     // Sáng chói
        } else { // Rollout mặc định
            mainColor = GameUtils.getColor(130, 115, 100);      // Nâu đá
            shadowColor = GameUtils.getColor(80, 70, 60);       // Nứt nẻ tối màu
            dustColor = GameUtils.getColor(150, 140, 120, 150); // Bụi đất mù mịt
            blastColor = GameUtils.getColor(255, 220, 130);     // Tia lửa va chạm
        }

        // KÍCH THƯỚC ĐÁ TỈ LỆ THUẬN VỚI SỐ HIỆP ĐÃ LĂN
        // (Lượt 1: ~50px | Lượt 5: ~120px)
        if (rolloutCount <= 0) rolloutCount = 1;
        int rockSize = 40 + (rolloutCount * 15);

        // 1. GIAI ĐOẠN 1 (0 -> 30): LĂN TỚI MỤC TIÊU VỚI TỐC ĐỘ CAO
        if (counter < 30) {
            float progress = counter / 30f;
            progress = progress * progress; // Lăn có gia tốc (nhanh dần)

            int currentX = atkCx + (int)((defCx - atkCx) * progress);
            int currentY = atkCy + (int)((defCy - atkCy) * progress);

            // A. Cuốn theo đám bụi đằng sau xe lu
            g2.setColor(dustColor);
            for (int i = 0; i < 6; i++) {
                int trailX = currentX - (defCx - atkCx)/8 - (int)(Math.random() * rockSize/2);
                int trailY = currentY - (defCy - atkCy)/8 - (int)(Math.random() * rockSize/2) + rockSize/4;
                int trailSize = rockSize/2 + (int)(Math.random() * 15);
                g2.fillOval(trailX - trailSize/2, trailY - trailSize/2, trailSize, trailSize);
            }

            // B. Vẽ Tảng Đá Xoay Tròn
            java.awt.geom.AffineTransform oldTx = g2.getTransform();
            g2.translate(currentX, currentY);

            // Đá càng to xoay càng nặng nề, xoay theo hướng mục tiêu
            double spinDir = (atkCx < defCx) ? 1.0 : -1.0;
            g2.rotate(counter * (0.8 - rolloutCount*0.05) * spinDir);

            // Lõi tảng đá / cầu tuyết
            g2.setColor(mainColor);
            g2.fillOval(-rockSize/2, -rockSize/2, rockSize, rockSize);

            // Điểm xuyết các vết nứt, lồi lõm cho có texture
            g2.setColor(shadowColor);
            g2.setStroke(new BasicStroke(Math.max(2, rockSize/15)));
            g2.drawArc(-rockSize/2 + 5, -rockSize/2 + 5, rockSize-10, rockSize-10, 45, 90);
            g2.drawArc(-rockSize/2 + 10, -rockSize/2 + 10, rockSize-20, rockSize-20, 225, 90);
            g2.fillOval(-rockSize/4, -rockSize/4, rockSize/3, rockSize/3);
            g2.fillOval(rockSize/8, -rockSize/6, rockSize/5, rockSize/5);

            g2.setTransform(oldTx);
        }

        // 2. GIAI ĐOẠN 2 (30 -> 50): VA CHẠM DỮ DỘI TRÊN MỤC TIÊU
        if (counter >= 30) {
            int impactTime = counter - 30;

            // A. Tâm va chạm nổ chói lòa
            int blastR = rockSize + (int)(Math.sin(impactTime * 0.5) * 20);
            g2.setColor(GameUtils.getColor(blastColor.getRed(), blastColor.getGreen(), blastColor.getBlue(), Math.max(0, 220 - impactTime * 10)));
            g2.fillOval(defCx - blastR/2, defCy - blastR/2, blastR, blastR);

            // B. Chấn động sóng âm (Sóng vỡ lan tỏa)
            int shockR = rockSize + impactTime * 12;
            if (shockR < 300) {
                g2.setColor(GameUtils.getColor(mainColor.getRed(), mainColor.getGreen(), mainColor.getBlue(), Math.max(0, 200 - impactTime * 10)));
                g2.setStroke(new BasicStroke(Math.max(1f, 8f - impactTime/3f)));
                g2.drawOval(defCx - shockR/2, defCy - shockR/2, shockR, shockR);
            }

            // C. Mảnh vỡ đá vụn / tuyết vụn văng tung tóe (Chịu tác động của trọng lực)
            int fragments = 6 + rolloutCount * 2; // Lăn càng lâu, đá văng càng nhiều
            for (int i = 0; i < fragments; i++) {
                double angle = (i * Math.PI * 2 / fragments);
                int rStart = rockSize/2;
                int rEnd = rStart + impactTime * (6 + (i%3)*4); // Tốc độ bay tản mác

                int px = defCx + (int)(Math.cos(angle) * rEnd);
                // Rớt xuống đất theo trọng lực
                int py = defCy + (int)(Math.sin(angle) * rEnd) + (impactTime * impactTime / 4);

                int fragSize = Math.max(2, (rockSize/4) - impactTime/2);

                g2.setColor(shadowColor);
                // Vẽ mảnh vụn hình chữ nhật xoay xoay cho giống vụn vỡ
                g2.fillRect(px - fragSize/2, py - fragSize/2, fragSize, fragSize);
            }
        }

        g2.setComposite(oldComp);
    }

    /// =======================================================
    /// CHIÊU ROCK THROW (ID 88) - NÉM ĐÁ
    /// =======================================================
    public static void drawRockThrow(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int duration = 60; // Kéo dài 1 giây (60 frame)
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Cố định Seed để các tảng đá sinh ra có hình dạng và quỹ đạo nổ giống nhau
        java.util.Random rand = new java.util.Random(88);

        int numRocks = 3; // Ném liên tiếp 3 cục đá
        for (int i = 0; i < numRocks; i++) {
            int delay = i * 8; // Khoảng cách giữa các cục đá là 8 frame
            int age = counter - delay;
            int flightTime = 25; // Thời gian bay trên không của mỗi cục đá

            // =========================================================
            // GIAI ĐOẠN 1: ĐÁ BAY TRÊN KHÔNG (Parabol Arc)
            // =========================================================
            if (age > 0 && age <= flightTime) {
                float p = (float) age / flightTime; // Tiến trình bay 0.0 -> 1.0

                // Quỹ đạo Parabol: Bay từ kẻ đánh (atk) sang kẻ địch (def)
                int curX = atkCx + (int)((defCx - atkCx) * p);
                // Math.sin(p * PI) tạo thành một hình bán nguyệt vồng lên trên. Nhân với 80 để tạo độ cao của đường ném.
                int curY = atkCy + (int)((defCy - atkCy) * p) - (int)(Math.sin(p * Math.PI) * 80);

                // Lưu lại ma trận vẽ hiện tại
                java.awt.geom.AffineTransform oldTx = g2.getTransform();

                // Di chuyển bút vẽ đến vị trí cục đá và xoay nó liên tục (tạo cảm giác đá lăn lộn trên không)
                g2.translate(curX, curY);
                g2.rotate(age * 0.3 + i);

                // Vẽ tảng đá lởm chởm (Dùng Polygon thay vì hình tròn cho nó "cục súc")
                g2.setColor(GameUtils.getColor(105, 95, 85)); // Màu xám nâu của đá
                int[] rx = {-15, -5, 10, 15, 5, -10};
                int[] ry = {-10, -15, -10, 5, 15, 10};
                g2.fillPolygon(rx, ry, 6);

                // Vẽ mảng sáng/tối (Highlight) trên cục đá tạo khối 3D
                g2.setColor(GameUtils.getColor(140, 130, 120));
                g2.fillPolygon(new int[]{-5, 5, 0}, new int[]{-10, -5, 5}, 3);
                g2.setColor(GameUtils.getColor(70, 60, 50));
                g2.fillPolygon(new int[]{5, 15, 5}, new int[]{5, 5, 15}, 3);

                g2.setTransform(oldTx); // Trả bút vẽ về chỗ cũ
            }
            // =========================================================
            // GIAI ĐOẠN 2: VỠ VỤN TRÊN MẶT ĐỊCH (Debris & Dust)
            // =========================================================
            else if (age > flightTime && age < flightTime + 15) {
                float shatterProgress = (age - flightTime) / 15f; // 0.0 -> 1.0

                // Mờ dần theo thời gian
                float alpha = 1.0f - shatterProgress;
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, alpha)));

                // Vẽ 6 mảnh vụn văng tung tóe
                for(int j = 0; j < 6; j++) {
                    int angle = rand.nextInt(360);
                    int dist = (int)(shatterProgress * 50) + rand.nextInt(15);

                    int dx = defCx + (int)(Math.cos(Math.toRadians(angle)) * dist);
                    int dy = defCy + (int)(Math.sin(Math.toRadians(angle)) * dist);

                    g2.setColor(GameUtils.getColor(105, 95, 85));
                    int size = 4 + rand.nextInt(6);
                    // Mảnh vỡ là các hình vuông nhỏ
                    g2.fillRect(dx, dy, size, size);
                }

                // Đám bụi khói bùm lên vào đúng khoảnh khắc đập trúng mặt (1-3 frame đầu của va chạm)
                if (age <= flightTime + 3) {
                    g2.setColor(GameUtils.getColor(220, 210, 190, 180)); // Màu cát khói
                    int dustSize = 40 + (age - flightTime) * 10;
                    g2.fillOval(defCx - dustSize/2, defCy - dustSize/2, dustSize, dustSize);
                }

                g2.setComposite(oldComposite);
            }
        }

        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 157: ROCK SLIDE (ĐÁ LỞ - THIÊN THẠCH GIÁNG TRẦN)
    /// =======================================================
    public static void drawRockSlide(Graphics2D g2, int defCx, int defCy, int counter) {
        int MAX_FRAMES = 85;
        if (counter > MAX_FRAMES) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int NUM_ROCKS = 4; // Số lượng tảng đá khổng lồ sẽ rơi xuống

        for (int i = 0; i < NUM_ROCKS; i++) {
            int startFrame = i * 8; // Từng tảng đá rơi so le nhau cách 8 frame
            if (counter < startFrame) continue;

            int rockLife = counter - startFrame;
            int fallTime = 16; // Tốc độ rơi cực nhanh (Chỉ 16 frame để chạm đất)

            // Dùng ID của đá (i) để tạo độ lệch X ảo (Tránh dùng Random)
            int offsetX = (i % 2 == 0 ? -1 : 1) * (20 + i * 15);

            // Tọa độ bắt đầu (Trên trời cao) và Kết thúc (Mặt đất)
            int startX = defCx + offsetX * 2;
            int startY = defCy - 300 - (i * 20); // Rất cao
            int endX = defCx + offsetX;
            int endY = defCy + 10 - (i * 5);     // Vùng chân mục tiêu

            // =======================================================
            // GIAI ĐOẠN 1: ĐÁ RƠI (Falling)
            // =======================================================
            if (rockLife <= fallTime) {
                float p = rockLife / (float) fallTime;
                // Áp dụng gia tốc trọng trường (Càng gần đất rơi càng nhanh)
                float gravityEase = p * p;

                int curX = (int) GameUtils.lerp(startX, endX, p);
                int curY = (int) GameUtils.lerp(startY, endY, gravityEase);

                // Đá vừa rơi vừa xoay vòng vòng
                double angle = rockLife * 0.25 * (i % 2 == 0 ? 1 : -1);
                int size = 45 + (i % 3) * 15; // Tảng đá to nhỏ khác nhau (45px - 75px)

                // Vẽ vệt gió rít (Speed lines) bám theo sau tảng đá
                g2.setColor(GameUtils.getColor(150, 140, 130, 100)); // Màu xám cát
                g2.setStroke(GameUtils.getStroke(4f));
                g2.drawLine(curX, curY - size/2, startX, curY - size*2);

                drawBoulderShape(g2, curX, curY, size, angle, 1f);
            }
            // =======================================================
            // GIAI ĐOẠN 2: VA CHẠM VÀ VỠ VỤN (Impact & Shatter)
            // =======================================================
            else {
                int impactLife = rockLife - fallTime;
                int maxImpact = 25; // 25 frame để bụi và vụn đá tan biến
                if (impactLife <= maxImpact) {
                    float ip = impactLife / (float) maxImpact; // 0.0 -> 1.0
                    float alpha = 1f - ip;
                    if (alpha < 0) alpha = 0;

                    // 1. Mây bụi khổng lồ lan tỏa (Dust Cloud)
                    // Bụi lan ngang nhanh hơn lan dọc (ép dẹp trục Y)
                    int dustSizeW = (int)(60 + 80 * Math.sqrt(ip));
                    int dustSizeH = (int)(30 + 40 * Math.sqrt(ip));
                    g2.setColor(GameUtils.getColor(180, 170, 150, (int)(150 * alpha))); // Bụi mù
                    g2.fillOval(endX - dustSizeW/2, endY - dustSizeH/2, dustSizeW, dustSizeH);

                    // 2. Các mảnh vụn vỡ văng ra theo Parabola
                    for (int j = 0; j < 3; j++) { // Mỗi cục vỡ ra 3 mảnh nhỏ
                        // Quạt góc văng lên trên
                        double fAngle = -Math.PI/2 + (j - 1) * 0.5 + (i * 0.1);
                        float fSpeed = 6f + (j % 2) * 2;
                        float fGravity = 0.9f;

                        // Công thức ném xiên Parabola cho vụn đá
                        int fX = endX + (int)(Math.cos(fAngle) * fSpeed * impactLife);
                        int fY = endY + (int)(Math.sin(fAngle) * fSpeed * impactLife + 0.5f * fGravity * impactLife * impactLife);

                        int fSize = 12 + j * 3; // Mảnh vụn cỡ 12-18px
                        double fAngleSpin = impactLife * 0.3 * (j % 2 == 0 ? 1 : -1);

                        drawBoulderShape(g2, fX, fY, fSize, fAngleSpin, alpha);
                    }
                }
            }
        }
    }










}
