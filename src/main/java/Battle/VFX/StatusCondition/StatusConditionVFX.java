package Battle.VFX.StatusCondition;

import java.awt.*;
import java.awt.geom.Path2D;

public class StatusConditionVFX {

    /// =======================================================
    /// 1. POISON (ĐỘC BÌNH THƯỜNG) - BONG BÓNG ĐỘC NỔ
    /// =======================================================
    public static void drawPoison(Graphics2D g2, int cx, int cy, int counter) {
        int duration = 40;
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float alpha = 1.0f - (counter / (float) duration);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        java.util.Random rand = new java.util.Random(1); // Seed cố định

        // Vẽ 6 bong bóng độc nổi lên từ dưới lên
        for (int i = 0; i < 6; i++) {
            int pAge = (counter + i * 8) % duration;
            int px = cx + rand.nextInt(60) - 30;
            int py = (cy + 40) - (pAge * 2); // Nổi lên trên

            int size = 15 + rand.nextInt(10) + (pAge / 3); // To dần ra

            // Màu tím độc
            g2.setColor(new Color(150, 0, 220, 200));
            g2.fillOval(px - size / 2, py - size / 2, size, size);

            // Đốm sáng trên bong bóng (Highlight)
            g2.setColor(new Color(255, 150, 255, 200));
            g2.fillOval(px - size / 4, py - size / 4, size / 3, size / 3);
        }
        g2.setComposite(oldComposite);
    }

    /// =======================================================
    /// 2. BAD POISON (ĐỘC NẶNG / TOXIC) - CHẤT THẢI ĂN MÒN
    /// =======================================================
    public static void drawBadPoison(Graphics2D g2, int cx, int cy, int counter) {
        int duration = 45;
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float alpha = 1.0f - (counter / (float) duration);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Màn sương độc đen tím dâng lên
        g2.setColor(new Color(50, 0, 80, 150));
        int mistSize = 80 + counter;
        g2.fillOval(cx - mistSize / 2, cy - 10 - counter, mistSize, mistSize / 2);

        java.util.Random rand = new java.util.Random(2);

        // Bong bóng sậm màu và vỡ bạo lực hơn
        for (int i = 0; i < 8; i++) {
            int pAge = (counter + i * 5) % duration;
            int px = cx + rand.nextInt(80) - 40;
            int py = (cy + 50) - (pAge * 3);

            int size = 10 + (pAge / 2);

            g2.setColor(new Color(100, 0, 150, 220)); // Tím sậm
            g2.fillOval(px - size / 2, py - size / 2, size, size);

            g2.setColor(new Color(200, 0, 255)); // Lõi hồng neon chói
            g2.drawOval(px - size / 2, py - size / 2, size, size);
        }
        g2.setComposite(oldComposite);
    }

    /// =======================================================
    /// 3. BURN (BỎNG) - NGỌN LỬA BÙNG CHÁY
    /// =======================================================
    public static void drawBurn(Graphics2D g2, int cx, int cy, int counter) {
        int duration = 40;
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float alpha = 1.0f - (counter / (float) duration);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        java.util.Random rand = new java.util.Random(counter / 5); // Đổi ngọn lửa liên tục mỗi 5 frame

        // Vẽ 3 lớp lửa (Đỏ -> Cam -> Vàng)
        Color[] flameColors = {new Color(200, 0, 0, 200), new Color(255, 120, 0, 200), new Color(255, 220, 0, 200)};

        for (int j = 0; j < 3; j++) {
            g2.setColor(flameColors[j]);
            Path2D.Double flame = new Path2D.Double();
            int baseWidth = 60 - j * 15;
            int fireHeight = 70 + rand.nextInt(20) - j * 20;

            flame.moveTo(cx - baseWidth / 2.0, cy + 40);
            // Đường cong lửa cháy liếm lên trên
            flame.curveTo(
                    cx - baseWidth, cy,
                    cx - rand.nextInt(30), cy - fireHeight / 2.0,
                    cx + rand.nextInt(20) - 10, cy - fireHeight
            );
            flame.curveTo(
                    cx + rand.nextInt(30), cy - fireHeight / 2.0,
                    cx + baseWidth, cy,
                    cx + baseWidth / 2.0, cy + 40
            );
            flame.closePath();
            g2.fill(flame);
        }

        // Tia lửa li ti bay lên (Sparks)
        g2.setColor(Color.YELLOW);
        for (int i = 0; i < 5; i++) {
            int px = cx + rand.nextInt(60) - 30;
            int py = cy + 30 - rand.nextInt(60) - (counter * 2);
            g2.fillOval(px, py, 4, 4);
        }

        g2.setComposite(oldComposite);
    }

    /// =======================================================
    /// 4. SLEEP (NGỦ) - CHỮ Zzz BAY LÊN LƠ LỬNG
    /// =======================================================
    public static void drawSleep(Graphics2D g2, int cx, int cy, int counter) {
        int duration = 60;
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Giả lập vị trí đầu Pokémon
        int headX = cx;
        int headY = cy - 30;

        for (int i = 0; i < 3; i++) {
            // Lệch pha thời gian cho từng chữ Z
            int zAge = (counter - i * 15);
            if (zAge > 0 && zAge < 45) {
                float alpha = 1.0f - (zAge / 45f);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0, alpha)));

                // Chữ Z to dần và bay lên chéo sang phải
                int fontSize = 15 + zAge;
                g2.setFont(new Font("Comic Sans MS", Font.BOLD, fontSize)); // Font nhìn cute hợp với Sleep

                // Quỹ đạo lượn sóng nhẹ
                int px = headX + (zAge) + (int)(Math.sin(zAge * 0.2) * 10);
                int py = headY - (zAge * 2);

                g2.setColor(Color.BLACK); // Viền đen
                g2.drawString("Z", px + 2, py + 2);
                g2.setColor(new Color(200, 240, 255)); // Trắng xanh (màu bong bóng mũi)
                g2.drawString("Z", px, py);
            }
        }
        g2.setComposite(oldComposite);
    }

    /// =======================================================
    /// 5. FREEZE (ĐÓNG BĂNG) - KHỐI BĂNG NHỌN KẾT TINH
    /// =======================================================
    public static void drawFreeze(Graphics2D g2, int cx, int cy, int counter) {
        int duration = 40;
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Băng kết tinh nhanh ở 10 frame đầu, sau đó mờ dần
        float alpha = (counter < 10) ? (counter / 10f) : (1.0f - (counter - 10) / 30f);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0, alpha)));

        // Hình khối băng lục giác nhọn hoắt bao quanh Pokemon
        Path2D.Double iceBlock = new Path2D.Double();
        iceBlock.moveTo(cx, cy - 80); // Đỉnh nhọn
        iceBlock.lineTo(cx + 60, cy - 30);
        iceBlock.lineTo(cx + 50, cy + 60);
        iceBlock.lineTo(cx - 50, cy + 60);
        iceBlock.lineTo(cx - 60, cy - 30);
        iceBlock.closePath();

        // Lõi băng (Xanh nhạt mờ)
        g2.setColor(new Color(150, 220, 255, 150));
        g2.fill(iceBlock);

        // Viền khối băng (Xanh đậm nét dày)
        g2.setStroke(new BasicStroke(4));
        g2.setColor(new Color(100, 200, 255, 220));
        g2.draw(iceBlock);

        // Vẽ vài đường nứt gãy (Reflection lines) chéo qua khối băng
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(cx - 30, cy - 40, cx + 40, cy + 30);
        g2.drawLine(cx + 30, cy - 20, cx - 10, cy + 50);

        // Tia chớp trắng lóe lên khi vừa kết tinh
        if (counter < 15) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f - (counter / 15f)));
            g2.setColor(Color.WHITE);
            g2.fillOval(cx - 60, cy - 60, 120, 120);
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 6. PARALYZE (TÊ LIỆT) - SÉT GIẬT TOÀN THÂN
    /// =======================================================
    public static void drawParalyze(Graphics2D g2, int cx, int cy, int counter) {
        int duration = 30;
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float alpha = 1.0f - (counter / (float) duration);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        java.util.Random rand = new java.util.Random(counter / 3); // Chớp điện thay đổi hình dạng mỗi 3 frame

        // Vẽ 4 tia sét giật xẹt qua thân
        for (int i = 0; i < 4; i++) {
            Path2D.Double lightning = new Path2D.Double();

            // Điểm bắt đầu của tia sét (Xung quanh rìa)
            int startX = cx + rand.nextInt(120) - 60;
            int startY = cy + rand.nextInt(120) - 60;
            lightning.moveTo(startX, startY);

            // Vẽ zic-zac 3 nhịp hướng vào tâm
            int curX = startX;
            int curY = startY;
            for (int j = 0; j < 3; j++) {
                curX = curX + (cx - curX) / 2 + rand.nextInt(40) - 20;
                curY = curY + (cy - curY) / 2 + rand.nextInt(40) - 20;
                lightning.lineTo(curX, curY);
            }

            // Lớp 1: Hào quang điện vàng
            g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER));
            g2.setColor(new Color(255, 255, 0, 150));
            g2.draw(lightning);

            // Lớp 2: Lõi sét xanh lục lam (Cyan)
            g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER));
            g2.setColor(Color.CYAN);
            g2.draw(lightning);
        }

        // Flash vàng toàn thân
        if (counter % 6 < 3) { // Chớp tắt chớp tắt
            g2.setColor(new Color(255, 255, 0, 80));
            g2.fillOval(cx - 50, cy - 50, 100, 100);
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 7. HIỆU ỨNG TRẠNG THÁI LÚ LẪN (CONFUSED) - BAY MỖI LƯỢT
    /// =======================================================
    public static void drawConfusionStatus(Graphics2D g2, Rectangle targetRect, int counter) {
        int duration = 60; // Kéo dài 1 giây (60 frame)
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Xác định tâm xoay: Nằm ở phần TRÊN ĐẦU của Pokemon thay vì giữa bụng
        int cx = targetRect.x + targetRect.width / 2;
        int cy = targetRect.y + targetRect.height / 4;

        // Hiệu ứng mờ dần ở những frame cuối
        float alpha = 1.0f;
        if (counter > 45) {
            alpha = Math.max(0, 1.0f - (counter - 45) / 15f);
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Vẽ 3 ngôi sao bay vòng quanh đầu
        int numStars = 3;
        for (int i = 0; i < numStars; i++) {
            // Tính toán quỹ đạo Elip (Tốc độ xoay: counter * 8)
            double angle = Math.toRadians((counter * 8) + (i * (360 / numStars)));
            int radiusX = 35; // Độ rộng vòng quay sang 2 bên
            int radiusY = 10; // Độ dẹt của vòng (tạo chiều sâu 3D)

            // Tọa độ của ngôi sao
            int starX = cx + (int) (Math.cos(angle) * radiusX);
            int starY = cy + (int) (Math.sin(angle) * radiusY) + (int)(Math.sin(counter * 0.2 + i) * 5); // +Sin để sao nhấp nhô lên xuống

            // Vẽ ngôi sao 5 cánh (Dùng Polygon)
            g2.setColor(new Color(255, 230, 50)); // Màu Vàng chói
            int[] xPoints = {starX, starX+2, starX+7, starX+3, starX+5, starX, starX-5, starX-3, starX-7, starX-2};
            int[] yPoints = {starY-7, starY-2, starY-2, starY+1, starY+6, starY+3, starY+6, starY+1, starY-2, starY-2};
            g2.fillPolygon(xPoints, yPoints, 10);

            // Kẻ viền màu Cam cho ngôi sao thêm nổi bật
            g2.setColor(new Color(255, 120, 0));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawPolygon(xPoints, yPoints, 10);
        }
        g2.setComposite(oldComposite);
    }
}