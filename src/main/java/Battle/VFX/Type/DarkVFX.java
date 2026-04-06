package Battle.VFX.Type;

import utils.GameUtils;

import java.awt.*;

public class DarkVFX {
    /// =======================================================
    /// CHIÊU BITE (ID 44) - CÚ CẮN (HỆ DARK)
    /// =======================================================
    public static void drawBite(Graphics2D g2, int defCx, int defCy, int counter) {
        int duration = 30; // Nhanh, gọn, lẹ (Nửa giây)
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Thông số bộ hàm khổng lồ
        int numTeeth = 4; // Mỗi hàm 4 cái răng
        int toothWidth = 12; // Nửa chiều rộng 1 cái răng
        int toothHeight = 25; // Độ sắc nhọn
        int jawWidth = numTeeth * toothWidth * 2; // Tổng chiều ngang bộ hàm (~96px)

        // Tính toán khoảng cách sập bẫy (Từ ngoài lao vào giữa)
        float progress = Math.min(1f, counter / 6f); // Cắn phập cực mạnh chỉ trong 6 frame
        int dist = (int)(45 * (1f - progress));

        // Hiệu ứng mờ dần (Fade out) sau khi cắn trúng để biến mất
        float alpha = 1.0f;
        if (counter > 15) alpha = Math.max(0f, 1.0f - (counter - 15) / 15f);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // =========================================================
        // VẼ HÀM TRÊN (Lao từ trên xuống)
        // =========================================================
        int topY = defCy - dist - 15;
        g2.setColor(GameUtils.getColor(30, 30, 30)); // Phần nướu màu xám đen (Hệ Dark)
        g2.fillRoundRect(defCx - jawWidth/2, topY - 15, jawWidth, 15, 10, 10);

        // Vẽ dãy răng trên
        for(int i = 0; i < numTeeth; i++) {
            int tx = defCx - jawWidth/2 + (i * toothWidth * 2) + toothWidth; // Tâm của từng răng
            int[] xPoints = {tx - toothWidth, tx + toothWidth, tx};
            int[] yPoints = {topY, topY, topY + toothHeight};

            g2.setColor(Color.WHITE); // Răng trắng nhởn
            g2.fillPolygon(xPoints, yPoints, 3);
            g2.setColor(Color.DARK_GRAY); // Kẻ viền răng cho sắc nét
            g2.drawPolygon(xPoints, yPoints, 3);
        }

        // =========================================================
        // VẼ HÀM DƯỚI (Lao từ dưới lên)
        // =========================================================
        int botY = defCy + dist + 15;
        g2.setColor(GameUtils.getColor(30, 30, 30));
        g2.fillRoundRect(defCx - jawWidth/2, botY, jawWidth, 15, 10, 10);

        // Vẽ dãy răng dưới (Mọc ngược lên)
        for(int i = 0; i < numTeeth; i++) {
            int tx = defCx - jawWidth/2 + (i * toothWidth * 2) + toothWidth;
            int[] xPoints = {tx - toothWidth, tx + toothWidth, tx};
            int[] yPoints = {botY, botY, botY - toothHeight};

            g2.setColor(Color.WHITE);
            g2.fillPolygon(xPoints, yPoints, 3);
            g2.setColor(Color.DARK_GRAY);
            g2.drawPolygon(xPoints, yPoints, 3);
        }

        // =========================================================
        // TIA LỬA VA CHẠM KHI HAI HÀM RĂNG ĐẬP VÀO NHAU (Frame 6 - 14)
        // =========================================================
        if (counter >= 6 && counter <= 14) {
            int sparkSize = 40 + (counter - 6) * 8; // Vòng tròn to dần

            // Vòng sóng chấn động màu đen
            g2.setStroke(new BasicStroke(4));
            g2.setColor(GameUtils.getColor(0, 0, 0, 150));
            g2.drawOval(defCx - sparkSize/2, defCy - sparkSize/2, sparkSize, sparkSize);

            // Vết xé (Clash mark) hình dấu X chéo ngay giữa tâm
            g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Color.WHITE);
            g2.drawLine(defCx - 25, defCy - 20, defCx + 25, defCy + 20);
            g2.drawLine(defCx + 25, defCy - 20, defCx - 25, defCy + 20);

            // Viền đen cho vết xé
            g2.setStroke(new BasicStroke(2));
            g2.setColor(Color.BLACK);
            g2.drawLine(defCx - 25, defCy - 20, defCx + 25, defCy + 20);
            g2.drawLine(defCx + 25, defCy - 20, defCx - 25, defCy + 20);
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// PURSUIT (228) - RƯỢT ĐUỔI TRONG BÓNG TỐI (HỆ ÁC)
    /// =======================================================
    public static void drawPursuit(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int duration = 60; // Kéo dài 60 frame (1 giây)
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // =========================================================
        // GIAI ĐOẠN 1: CÁI BÓNG LAO TỚI (Frame 1 -> 30)
        // =========================================================
        if (counter <= 30) {
            float p = counter / 30f;

            // Dùng hàm Ease-In Cubic: Lúc đầu lờ đờ trốn trong bóng tối, lúc sau lao vọt đi cực nhanh!
            float easeP = p * p * p;

            // Vẽ tàn ảnh (Trail) của cái bóng, vẽ từ đuôi lên đầu để lõi đen nằm trên cùng
            for (int i = 4; i >= 0; i--) {
                float trailP = Math.max(0, p - (i * 0.05f));
                if (trailP <= 0) continue;

                float tEase = trailP * trailP * trailP;
                int tx = atkCx + (int)((defCx - atkCx) * tEase);
                int ty = atkCy + (int)((defCy - atkCy) * tEase);

                // Bóng càng ở đuôi càng to và mờ dần
                int size = 50 + (i * 10);
                float alpha = 0.8f - (i * 0.15f);
                if (alpha < 0) alpha = 0;

                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                // Vầng hào quang Ác (Tím sẫm)
                g2.setColor(GameUtils.getColor(50, 0, 80));
                g2.fillOval(tx - size/2, ty - size/4, size, size/2); // Bóp dẹt hình Oval cho giống cái bóng đang lướt

                // Lõi bóng tối (Đen kịt)
                g2.setColor(GameUtils.getColor(10, 10, 15));
                g2.fillOval(tx - size/4, ty - size/8, size/2, size/4);
            }
        }

        // =========================================================
        // GIAI ĐOẠN 2: CHÉM XÉ MỤC TIÊU (Frame 31 -> 60)
        // =========================================================
        if (counter > 30) {
            int impactAge = counter - 30;
            float p = impactAge / 30f; // Tiến độ chém (0.0 -> 1.0)
            float fadeOut = 1.0f - p;  // Mờ dần về 0

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            // Vẽ 2 vết xé chéo (Cross Slash) cực tàn bạo
            // Nét chém to lúc đầu, thuôn nhọn thu nhỏ lại lúc sau
            g2.setStroke(new BasicStroke(25f * fadeOut, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Nhát chém 1: Tím chói (Phải trên xuống Trái dưới)
            g2.setColor(GameUtils.getColor(120, 20, 180));
            int slashDist = (int)(40 * p); // Vết chém trượt dài ra
            g2.drawLine(defCx + 60 + slashDist, defCy - 60 - slashDist, defCx - 60 - slashDist, defCy + 60 + slashDist);

            // Nhát chém 2: Đỏ thẫm/Đen (Trái trên xuống Phải dưới)
            g2.setColor(GameUtils.getColor(20, 0, 30));
            g2.drawLine(defCx - 50 - slashDist, defCy - 50 - slashDist, defCx + 50 + slashDist, defCy + 50 + slashDist);

            // =========================================================
            // MẢNH VỠ BÓNG TỐI (DARK PARTICLES)
            // =========================================================
            java.util.Random rand = new java.util.Random(228); // Seed cố định để không bị giật hạt
            for (int i = 0; i < 15; i++) {
                int angle = rand.nextInt(360);
                int dist = (int)(100 * p * (0.4 + rand.nextDouble())); // Bắn tủa ra xung quanh
                int px = defCx + (int)(Math.cos(Math.toRadians(angle)) * dist);
                int py = defCy + (int)(Math.sin(Math.toRadians(angle)) * dist);

                int size = 5 + rand.nextInt(12);

                // Mảnh vỡ đan xen màu Đen, Tím, Đỏ thẫm
                int colorRoll = rand.nextInt(3);
                if (colorRoll == 0) g2.setColor(GameUtils.getColor(15, 15, 15));       // Đen
                else if (colorRoll == 1) g2.setColor(GameUtils.getColor(100, 0, 150)); // Tím
                else g2.setColor(GameUtils.getColor(150, 0, 50));                      // Đỏ máu

                // Xoay các mảnh vỡ cho nó lộn xộn
                java.awt.geom.AffineTransform tx = g2.getTransform();
                g2.translate(px, py);
                g2.rotate(p * Math.PI * rand.nextDouble());
                g2.fillRect(-size/2, -size/2, size, size);
                g2.setTransform(tx);
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// HÀM VFX ĐỘC LẬP CHO CHIÊU THIEF (168)
    /// =======================================================
    public static void drawThief(Graphics2D g2, int ax, int ay, int dx, int dy, int counter) {
        Composite oldComp = g2.getComposite();

        // GIAI ĐOẠN 1 (Frame 0-20): Bàn tay hắc ám thò ra
        if (counter < 20) {
            float progress = counter / 20f;
            int currentX = ax + (int) ((dx - ax) * progress);
            int currentY = ay + (int) ((dy - ay) * progress);

            // Vệt bóng dài kéo từ người attacker tới defender
            g2.setColor(utils.GameUtils.getColor(30, 30, 30, 180));
            g2.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(ax, ay, currentX, currentY);

            // Đầu bàn tay bóng tối
            g2.setColor(utils.GameUtils.getColor(10, 10, 10));
            g2.fillOval(currentX - 12, currentY - 12, 24, 24);
        }
        // GIAI ĐOẠN 2 (Frame 20-40): Chộp lấy mục tiêu
        else if (counter < 40) {
            int t = counter - 20;

            // Nhát cào bóng tối (Snatch)
            g2.setColor(utils.GameUtils.getColor(20, 20, 20));
            g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int slashLen = t * 5;
            if (slashLen > 40) slashLen = 40;
            g2.drawLine(dx - slashLen, dy - slashLen, dx + slashLen, dy + slashLen);

            // Cục vàng (Item) bị đánh văng ra khỏi người mục tiêu
            if (t > 10) {
                int popY = dy - (t - 10) * 3; // Nảy lên trên
                g2.setColor(utils.GameUtils.getColor(255, 215, 0)); // Vàng rực
                g2.fillOval(dx - 8, popY - 8, 16, 16);
                g2.setColor(Color.WHITE);
                g2.fillOval(dx - 4, popY - 4, 8, 8);
            }
        }
        // GIAI ĐOẠN 3 (Frame 40-60): Thu chiến lợi phẩm về túi
        else if (counter < 60) {
            int t = counter - 40;
            float progress = t / 20f;

            // Item bay ngược từ đỉnh đầu Địch về lại Ta (Vẽ theo đường Parabol nhẹ)
            int startX = dx;
            int startY = dy - 30; // Điểm bắt đầu là chỗ văng ra ở phase 2

            int currentX = startX + (int) ((ax - startX) * progress);
            int currentY = startY + (int) ((ay - startY) * progress) - (int)(Math.sin(progress * Math.PI) * 40); // Đường cong Parabol

            // Vệt sáng kéo dài
            g2.setColor(utils.GameUtils.getColor(255, 215, 0, 150));
            g2.setStroke(new BasicStroke(4));
            g2.drawLine(startX, startY, currentX, currentY);

            // Cục sáng Item đang bay
            g2.setColor(utils.GameUtils.getColor(255, 215, 0));
            g2.fillOval(currentX - 8, currentY - 8, 16, 16);
            g2.setColor(Color.WHITE);
            g2.fillOval(currentX - 4, currentY - 4, 8, 8);

            // Khi chạm tới tay người ra đòn -> Lóe sáng báo hiệu ăn trộm thành công!
            if (t > 15) {
                float flashAlpha = (t - 15) / 5f;
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashAlpha));
                g2.setColor(Color.WHITE);
                g2.fillOval(ax - 25, ay - 25, 50, 50);
            }
        }

        g2.setComposite(oldComp);
    }






}
