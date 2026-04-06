package Battle.VFX.Type;

import utils.GameUtils;

import java.awt.*;

import static Battle.VFX.VFXHelper.*;

public class SteelVFX {
    /// =======================================================
    /// CHIÊU METAL CLAW (ID 232) - VUỐT KIM LOẠI CÓ TIA LỬA BẠC
    /// =======================================================
    public static void drawMetalClaw(Graphics2D g2, Rectangle targetRect, int counter) {
        int cx = targetRect.x + targetRect.width / 2;
        int cy = targetRect.y + targetRect.height / 2;

        int progress = counter * 25;
        int maxLength = targetRect.width + 30;
        if (progress > maxLength) progress = maxLength;

        // Vuốt kim loại sẽ lưu hình lâu hơn vuốt thường 1 tẹo để khoe độ bóng
        float alpha = 1.0f;
        if (counter > 8) {
            alpha = Math.max(0, 1.0f - (counter - 8) / 12f);
        }
        if (alpha <= 0.01f) return;

        Composite oldComposite = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // ĐỊNH NGHĨA MÀU KIM LOẠI (Bạc pha viền sáng Cyan)
        Color metalGlow = GameUtils.getColor(150, 220, 255, 120); // Hào quang xanh bạc trong suốt
        Color metalCore = GameUtils.getColor(240, 250, 255);      // Lõi thép trắng sáng chói

        int startX = cx + 45;
        int startY = cy - 45;

        // 1. VẼ 3 VẾT CÀO KIM LOẠI
        for (int i = 0; i < 3; i++) {
            int spacing = (i - 1) * 20;
            int stagger = (i == 1) ? 25 : -10;

            int px1 = startX - spacing + stagger;
            int py1 = startY - spacing - stagger;
            int px2 = px1 - progress;
            int py2 = py1 + progress;

            // Vẽ lớp GLOW (Hào quang to và mờ) bên dưới
            g2.setStroke(new BasicStroke(14, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(metalGlow);
            g2.drawLine(px1, py1, px2, py2);

            // Vẽ lớp LÕI THÉP (Nhỏ và sắc bén) đè lên trên
            g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(metalCore);
            g2.drawLine(px1, py1, px2, py2);
        }

        // 2. VẼ TIA LỬA MA SÁT (SPARKS) BẮN RA TUNG TOÉ
        // Khi móng vuốt xẹt qua nửa đường (counter > 3) thì tia lửa mới tóe ra
        if (counter > 3 && counter < 15) {
            // Thay đổi random seed liên tục theo counter để hạt văng hỗn loạn
            java.util.Random rand = new java.util.Random(232 + counter * 10L);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2));

            int numSparks = 8 + rand.nextInt(5); // 8 đến 12 tia lửa mỗi frame
            for(int j = 0; j < numSparks; j++) {
                // Vị trí tóe lửa tập trung xung quanh trung tâm vết cào
                int sparkX = cx + rand.nextInt(100) - 50;
                int sparkY = cy + rand.nextInt(100) - 50;
                int sparkLen = rand.nextInt(15) + 5; // Chiều dài tia lửa

                // Tia lửa văng ngược hướng cào (văng lên trên, sang phải)
                g2.drawLine(sparkX, sparkY, sparkX + sparkLen, sparkY - sparkLen/2);
            }
        }

        g2.setComposite(oldComposite);
    }

    /// =======================================================
    /// Chiêu METEOR MASH (ID 309)
    /// =======================================================
    public static void drawMeteorMash(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 50; // Tốc độ nhanh, dứt khoát (0.8 giây)

        // BỘ MÀU CỐT LÕI CỦA THÉP VÀ THIÊN THẠCH
        Color steelCore = GameUtils.getColor(200, 210, 230); // Màu thép sáng
        Color moltenEdge = GameUtils.getColor(255, 100, 50, 200); // Màu đỏ cam nóng chảy
        Color cosmicGlow = GameUtils.getColor(100, 200, 255, 150); // Màu xanh vũ trụ

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // =======================================================
        // GIAI ĐOẠN 1: GỒNG NĂNG LƯỢNG (TÍCH TỤ TẠI TÂM KẺ RA ĐÒN)
        // =======================================================
        float chargeP = clampProgress(counter, 0, 15);
        if (chargeP > 0 && chargeP < 1.0f) {
            float scale = easeOutBack(chargeP);
            int coreR = (int) (30 * scale);

            // Vẽ vòng sáng vũ trụ bao quanh
            g2.setColor(GameUtils.getColor(cosmicGlow.getRed(), cosmicGlow.getGreen(), cosmicGlow.getBlue(), (int)(150 * chargeP)));
            g2.fillOval(atkCx - coreR - 10, atkCy - coreR - 10, coreR * 2 + 20, coreR * 2 + 20);

            // Vẽ khối cầu Thép đang nóng chảy
            g2.setPaint(new GradientPaint(atkCx - coreR, atkCy - coreR, moltenEdge, atkCx + coreR, atkCy + coreR, steelCore));
            g2.fillOval(atkCx - coreR, atkCy - coreR, coreR * 2, coreR * 2);
        }

        // =======================================================
        // GIAI ĐOẠN 2: PHÓNG BAY TỚI MỤC TIÊU (LÚC NÀY KHỐI CẦU BIẾN THÀNH CÚ ĐẤM VÀ ĐUÔI SAO BĂNG)
        // =======================================================
        float flyP = clampProgress(counter, 10, 25);
        if (flyP > 0 && flyP < 1.0f) {
            // Tính tọa độ di chuyển tuyến tính từ Ta đến Địch
            int curX = (int) GameUtils.lerp(atkCx, defCx, flyP);
            int curY = (int) GameUtils.lerp(atkCy, defCy, flyP);

            // Vẽ đuôi sao băng lấp lánh (Vệt dài)
            g2.setStroke(GameUtils.getStroke(15f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(255, 150, 100, (int) (180 * (1.0f - flyP))));
            g2.drawLine(atkCx, atkCy, curX, curY);

            // Vẽ "Đầu tên lửa" (Cú đấm thiên thạch)
            int fistR = 25;
            g2.setColor(steelCore);
            g2.fillOval(curX - fistR, curY - fistR, fistR * 2, fistR * 2);
            g2.setColor(Color.WHITE);
            g2.fillOval(curX - fistR/2, curY - fistR/2, fistR, fistR); // Lõi trắng sáng
        }

        // =======================================================
        // GIAI ĐOẠN 3: VỤ NỔ VA CHẠM (TẠI TÂM KẺ BỊ ĐÁNH)
        // =======================================================
        float hitP = clampProgress(counter, 22, 40);
        if (hitP > 0 && hitP < 1.0f) {
            GameUtils.setSeed(999 + 309); // Cố định seed cho mảnh vỡ

            // 3a. Khối cầu ánh sáng va chạm bùng ra
            int explodeR = (int) (80 * easeOutQuart(hitP));
            int alpha = (int) (220 * (1.0f - hitP));
            if (alpha > 0) {
                // Radial Gradient: Trắng sáng ở tâm, đỏ cam nóng chảy ở rìa
                float[] dist = {0.0f, 0.6f, 1.0f};
                Color[] colors = {Color.WHITE, moltenEdge, GameUtils.getColor(255, 50, 0, 0)};
                RadialGradientPaint p = new RadialGradientPaint(new Point(defCx, defCy), explodeR + 10, dist, colors);
                g2.setPaint(p);
                g2.fillOval(defCx - explodeR, defCy - explodeR, explodeR * 2, explodeR * 2);
            }

            // 3b. Tung tóe mảnh vỡ kim loại nóng đỏ
            if (counter < 35) {
                int shardCount = 15;
                g2.setStroke(GameUtils.getStroke(3f));
                for (int i = 0; i < shardCount; i++) {
                    double angle = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    double speed = 5 + GameUtils.vfxRandomInt(8);

                    // Mảnh vỡ bay xa dần theo thời gian
                    double dist = speed * (counter - 22);
                    int shardX = (int) (defCx + dist * Math.cos(angle));
                    int shardY = (int) (defCy + dist * Math.sin(angle));

                    // Màu mảnh vỡ chuyển từ Trắng Trắng (nóng nhất) sang Đỏ Cam
                    g2.setColor(hitP < 0.5f ? Color.WHITE : moltenEdge);
                    g2.fillOval(shardX - 3, shardY - 3, 6, 6);
                }
            }
        }

        // =======================================================
        // GIAI ĐOẠN 4: KHÓI BỤI VÀ DƯ CHẤN TAN DẦN
        // =======================================================
        float fadeP = clampProgress(counter, 35, 50);
        if (fadeP > 0 && fadeP < 1.0f) {
            int smokeR = (int) (100 * fadeP);
            // Khói xám kim loại lạnh dần
            g2.setColor(GameUtils.getColor(150, 160, 180, (int) (100 * (1.0f - fadeP))));
            g2.fillOval(defCx - smokeR, defCy - smokeR - 20, smokeR * 2, smokeR * 2);
        }
    }














}
