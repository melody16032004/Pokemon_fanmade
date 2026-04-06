package Battle.VFX.Type;

import utils.GameUtils;

import java.awt.*;

public class GhostVFX {
    /// =======================================================
    /// CHIÊU ASTONISH (ID 310) - BÓNG MA HÙ DỌA (JUMPSCARE)
    /// =======================================================
    public static void drawAstonish(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int duration = 60; // Kéo dài 60 frame (1 giây)
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // =========================================================
        // GIAI ĐOẠN 1: BÓNG ĐÊM LÉN LÚT TIẾP CẬN (Frame 0 - 15)
        // =========================================================
        if (counter < 15) {
            float p = counter / 15f;
            // Bay theo hình vòng cung nhấp nhô (Wobble arc)
            int curX = atkCx + (int)((defCx - atkCx) * p);
            int curY = atkCy + (int)((defCy - atkCy) * p) - (int)(Math.sin(p * Math.PI) * 40);

            // Cục sương mù bóng tối lõi đen, viền tím
            g2.setColor(GameUtils.getColor(60, 20, 100, 200));
            g2.fillOval(curX - 20, curY - 20, 40, 40);
            g2.setColor(GameUtils.getColor(20, 0, 40, 250));
            g2.fillOval(curX - 10, curY - 10, 20, 20);

            // Hiệu ứng vệt mờ kéo dài phía sau
            g2.setColor(GameUtils.getColor(80, 30, 120, 100));
            g2.fillOval(curX - 15 - (int)((defCx - atkCx)*0.1f), curY - 15 - (int)((defCy - atkCy)*0.1f), 30, 30);
        }
        // =========================================================
        // GIAI ĐOẠN 2: BÓNG MA BẬT DẬY HÙ DỌA (Frame 15 - 60)
        // =========================================================
        else {
            float p = (counter - 15) / 45f; // Tiến trình hù dọa từ 0.0 đến 1.0

            // Fade out (Mờ dần) ở những frame cuối để biến mất
            float alpha = 1.0f;
            if (p > 0.6f) {
                alpha = Math.max(0f, 1.0f - ((p - 0.6f) / 0.4f));
            }
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // Hiệu ứng Pop-up (Phình to đột ngột ở frame đầu, sau đó lớn từ từ)
            float scale = 1.0f + (p * 1.5f);
            if (p < 0.1f) scale = p * 12f; // Giật mình phình to cực mạnh

            int gw = (int)(60 * scale);
            int gh = (int)(80 * scale);
            int gx = defCx - gw/2;
            int gy = defCy - gh/2 - (int)(p * 40); // Bóng ma lơ lửng bay vút lên cao

            // 1. Vẽ thân bóng ma (Nửa trên bo tròn, nửa dưới hình chữ nhật)
            g2.setColor(GameUtils.getColor(40, 10, 70, 230)); // Tím đen u ám
            g2.fillArc(gx, gy, gw, gh, 0, 180); // Đầu tròn
            g2.fillRect(gx, gy + gh/2, gw, gh/2); // Thân dưới

            // 2. Vẽ vạt áo rách rưới ở bên dưới (Tail)
            int[] xPoints = {gx, gx + gw/4, gx + gw/2, gx + gw*3/4, gx + gw};
            int[] yPoints = {gy + gh, gy + gh + (int)(15*scale), gy + gh, gy + gh + (int)(15*scale), gy + gh};
            g2.fillPolygon(xPoints, yPoints, 5);

            // 3. Hào quang tỏa ra xung quanh bóng ma
            g2.setStroke(new BasicStroke(4));
            g2.setColor(GameUtils.getColor(120, 50, 200, 100));
            g2.drawArc(gx, gy, gw, gh, 0, 180);

            // 4. Vẽ cặp mắt tức giận màu đỏ rực (Angry glowing eyes)
            int eyeW = (int)(18 * scale);
            int eyeH = (int)(12 * scale);
            int eyeSpace = (int)(8 * scale);

            g2.setColor(GameUtils.getColor(255, 30, 30));
            // Mắt trái (Tam giác xếch xuống)
            int lx = gx + gw/2 - eyeSpace - eyeW;
            int ly = gy + gh/2 - (int)(10 * scale);
            g2.fillPolygon(new int[]{lx, lx + eyeW, lx + eyeW/2}, new int[]{ly, ly + eyeH/2, ly + eyeH}, 3);

            // Mắt phải (Tam giác xếch xuống ngược lại)
            int rx = gx + gw/2 + eyeSpace;
            g2.fillPolygon(new int[]{rx, rx + eyeW, rx + eyeW/2}, new int[]{ly + eyeH/2, ly, ly + eyeH}, 3);

            // 5. Hiệu ứng giật mình của kẻ bị hù (Tia sét vàng nổ xung quanh)
            if (p < 0.4f) {
                g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(255, 230, 50));
                for(int i = 0; i < 4; i++) {
                    double angle = Math.PI/4 + (i * Math.PI/2);
                    int r1 = (int)(50 + p * 100);
                    int r2 = r1 + 25;
                    int x1 = defCx + (int)(Math.cos(angle)*r1);
                    int y1 = defCy + (int)(Math.sin(angle)*r1);
                    int x2 = defCx + (int)(Math.cos(angle)*r2);
                    int y2 = defCy + (int)(Math.sin(angle)*r2);
                    g2.drawLine(x1, y1, x2, y2);
                }
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 101. NIGHT SHADE - BÓNG ĐÊM KINH HOÀNG (HỆ MA)
    /// =======================================================
    public static void drawNightShade(Graphics2D g2, Rectangle attackerRect, Rectangle defenderRect, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        // Lấy tâm của nạn nhân
        int cx = defenderRect.x + defenderRect.width / 2;
        int cy = defenderRect.y + defenderRect.height / 2;

        // Lưu lại cài đặt cũ
        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. VŨNG HẮC KHÍ BAO TRÙM (Màu Tím Đen)
        float darkAlpha = (float) Math.sin((counter / (float) maxFrames) * Math.PI) * 0.8f;
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, darkAlpha));

        // Tạo vũng bóng tối rung động
        int auraSize = defenderRect.width + 60 + (int)(Math.sin(counter * 0.3) * 15);
        RadialGradientPaint darkGlow = new RadialGradientPaint(
                new Point(cx, cy), auraSize / 2f,
                new float[]{0.0f, 1.0f},
                new Color[]{utils.GameUtils.getColor(20, 0, 40, 255), utils.GameUtils.getColor(0, 0, 0, 0)}
        );
        g2.setPaint(darkGlow);
        g2.fillOval(cx - auraSize / 2, cy - auraSize / 2, auraSize, auraSize);

        // 2. CẶP MẮT QUỶ ĐỎ NGẦU (Xuất hiện ở giữa Phase)
        if (counter > 15 && counter < 50) {
            float eyeAlpha = (float) Math.sin(((counter - 15) / 35f) * Math.PI);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, eyeAlpha));

            // Rung nhẹ cặp mắt cho nó rùng rợn
            int shakeX = (int)(Math.random() * 4 - 2);
            int shakeY = (int)(Math.random() * 4 - 2);

            // Mắt trái
            g2.setColor(utils.GameUtils.getColor(220, 20, 20));
            g2.fillArc(cx - 35 + shakeX, cy - 25 + shakeY, 25, 15, 0, 180); // Cung tròn nửa trên
            // Mắt phải
            g2.fillArc(cx + 10 + shakeX, cy - 25 + shakeY, 25, 15, 0, 180);

            // Đồng tử chói sáng (Vàng)
            g2.setColor(utils.GameUtils.getColor(255, 255, 100));
            g2.fillOval(cx - 25 + shakeX, cy - 25 + shakeY, 5, 8);
            g2.fillOval(cx + 20 + shakeX, cy - 25 + shakeY, 5, 8);
        }

        // 3. SÓNG XUNG KÍCH BÓNG TỐI (Bóp nghẹt mục tiêu)
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, darkAlpha * 0.6f));
        g2.setColor(utils.GameUtils.getColor(50, 0, 80)); // Tím đậm
        g2.setStroke(new BasicStroke(6));

        // Vòng tròn thu hẹp dần vào tâm
        int ringRadius = 150 - (counter * 3);
        if (ringRadius > 0) {
            g2.drawOval(cx - ringRadius, cy - ringRadius, ringRadius * 2, ringRadius * 2);
        }

        int ringRadius2 = 200 - (counter * 3);
        if (ringRadius2 > 0) {
            g2.drawOval(cx - ringRadius2, cy - ringRadius2, ringRadius2 * 2, ringRadius2 * 2);
        }

        // Trả lại setting gốc
        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 109. CONFUSE RAY - TIA SÁNG LÚ LẪN (HỆ GHOST - STATUS)
    /// =======================================================
    public static void drawConfuseRay(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // PHASE 1: Quả cầu ma trơi lượn sóng bay tới mục tiêu (Frame 0 -> 30)
        if (counter <= 30) {
            float progress = counter / 30f;

            // Tính toán đường bay Ziczac (Hàm Sin)
            int currentX = (int) (atkCx + (defCx - atkCx) * progress);
            int wavyY = (int) (Math.sin(counter * 0.5) * 40); // Biên độ dao động 40px
            int currentY = (int) (atkCy + (defCy - atkCy) * progress) + wavyY;

            // Hào quang ma quái (Lõi vàng sáng, viền tím mờ)
            RadialGradientPaint glow = new RadialGradientPaint(
                    new Point(currentX, currentY), 40,
                    new float[]{0.0f, 0.4f, 1.0f},
                    new Color[]{
                            Color.WHITE,
                            utils.GameUtils.getColor(255, 200, 0, 200), // Vàng kim
                            utils.GameUtils.getColor(150, 0, 255, 0)    // Tím Ghost vỡ ra
                    }
            );
            g2.setPaint(glow);
            g2.fillOval(currentX - 40, currentY - 40, 80, 80);

            // Lõi quả cầu
            g2.setColor(utils.GameUtils.getColor(255, 255, 100));
            g2.fillOval(currentX - 10, currentY - 10, 20, 20);
        }
        // PHASE 2: Quả cầu nổ tung, tạo sóng thôi miên và chim bay quanh đầu (Frame 31 -> 60)
        else {
            int localCount = counter - 30;
            float alpha = Math.max(0f, 1.0f - (localCount / 30f)); // Mờ dần
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // 1. Sóng thôi miên lan tỏa (Concentric Rings)
            g2.setStroke(new BasicStroke(5));
            g2.setColor(utils.GameUtils.getColor(255, 200, 0)); // Sóng vàng
            int r1 = localCount * 4;
            g2.drawOval(defCx - r1, defCy - r1, r1 * 2, r1 * 2);

            g2.setStroke(new BasicStroke(3));
            g2.setColor(utils.GameUtils.getColor(150, 0, 255)); // Sóng tím
            int r2 = localCount * 2 + 10;
            g2.drawOval(defCx - r2, defCy - r2, r2 * 2, r2 * 2);

            // 2. Các đốm sáng bay quanh đỉnh đầu nạn nhân (Dizzy Effect)
            for (int i = 0; i < 3; i++) {
                // Chia 3 góc cho 3 đốm sáng
                double angle = (localCount * 0.25) + (i * (Math.PI * 2 / 3));

                // Quỹ đạo Elip quanh đỉnh đầu
                int orbitRadiusX = 45;
                int orbitRadiusY = 15;
                int ox = defCx + (int)(Math.cos(angle) * orbitRadiusX);
                int oy = defCy - 30 + (int)(Math.sin(angle) * orbitRadiusY);

                // Vẽ đốm sao lấp lánh
                g2.setColor(utils.GameUtils.getColor(255, 230, 50));
                g2.fillOval(ox - 8, oy - 8, 16, 16);
                g2.setColor(Color.WHITE);
                g2.fillOval(ox - 3, oy - 3, 6, 6);
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    // =======================================================
    // 122. LICK - LIẾM TRỘM (HỆ GHOST - PHYSICAL)
    // =======================================================
    public static void drawLick(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Xác định tiến độ vươn lưỡi
        float progress;
        if (counter <= 20) {
            progress = counter / 20f; // Phóng ra (0.0 -> 1.0)
        } else if (counter <= 40) {
            progress = 1.0f;          // Đạt đỉnh, giữ nguyên độ dài
        } else {
            progress = 1.0f - ((counter - 40) / 20f); // Thu về (1.0 -> 0.0)
        }

        // Tọa độ đầu lưỡi
        int currentX = (int) (atkCx + (defCx - atkCx) * progress);
        int currentY = (int) (atkCy + (defCy - atkCy) * progress);

        // Tọa độ điểm uốn (Control Point) để tạo độ cong cho lưỡi
        int ctrlX = (atkCx + currentX) / 2;
        int ctrlY = (atkCy + currentY) / 2 - 40; // Uốn vòng cung lên trên

        // PHASE 2: Quét lưỡi lên xuống và văng nước dãi
        if (counter > 20 && counter <= 40) {
            int lickWiggle = (int) (Math.sin((counter - 20) * 0.8) * 30); // Lưỡi trượt lên trượt xuống 30px
            currentY -= lickWiggle;
            ctrlY -= lickWiggle / 2; // Điểm uốn cũng nhịp theo

            // Vẽ các giọt nước bọt văng tung tóe (Saliva droplets)
            g2.setColor(utils.GameUtils.getColor(200, 230, 255, 180)); // Trắng xanh nhạt nhầy nhụa
            for (int i = 0; i < 4; i++) {
                int dropX = defCx + (int)(Math.cos(counter * 0.4 + i * 1.5) * 30);
                int dropY = defCy + (int)(Math.sin(counter * 0.4 + i * 1.5) * 30) - lickWiggle;

                // Vẽ giọt nước bọt hình giọt nước / hạt gạo
                g2.fillOval(dropX, dropY, 6, 10);
                g2.fillOval(dropX + 15, dropY - 10, 4, 7);
            }
        }

        // Dùng QuadCurve2D để vẽ đường cong mượt mà cho Lưỡi
        java.awt.geom.QuadCurve2D.Float tongueCurve = new java.awt.geom.QuadCurve2D.Float();
        tongueCurve.setCurve(atkCx, atkCy, ctrlX, ctrlY, currentX, currentY);

        // 1. Vẽ Hào quang hệ Ma (Purple Ghost Glow)
        g2.setColor(utils.GameUtils.getColor(130, 0, 200, 100)); // Tím ma mờ
        g2.setStroke(new BasicStroke((25 * progress) + 12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(tongueCurve);

        // 2. Vẽ cái Lưỡi thực sự (Thick Pink)
        g2.setColor(utils.GameUtils.getColor(220, 90, 150)); // Hồng tím thịt
        g2.setStroke(new BasicStroke(25 * progress, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(tongueCurve);

        // 3. Vẽ rãnh giữa của lưỡi (Tongue Crease)
        g2.setColor(utils.GameUtils.getColor(150, 40, 90)); // Đỏ mận thẫm
        g2.setStroke(new BasicStroke(5 * progress, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(tongueCurve);

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// HÀM VFX ĐỘC LẬP CHO CHIÊU NIGHTMARE (171)
    /// =======================================================
    public static void drawNightmare(Graphics2D g2, int dx, int dy, int counter) {
        Composite oldComp = g2.getComposite();

        // GIAI ĐOẠN 1 (Frame 0-20): Màn đêm buông xuống
        if (counter < 20) {
            float progress = counter / 20f;
            int radius = (int)(150 * progress);

            // Khí tím đen đặc quánh tụ lại
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, progress * 0.7f));
            g2.setColor(utils.GameUtils.getColor(30, 0, 50));
            g2.fillOval(dx - radius/2, dy - radius/2, radius, radius);
        }
        // GIAI ĐOẠN 2 (Frame 20-45): Con mắt đỏ trong bóng tối
        else if (counter < 45) {
            int t = counter - 20;

            // Phông nền đen tối giữ nguyên
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
            g2.setColor(utils.GameUtils.getColor(10, 0, 20));
            g2.fillOval(dx - 75, dy - 75, 150, 150);

            // Mắt đỏ xuất hiện rõ dần
            float eyeAlpha = Math.min(1.0f, t / 10f);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, eyeAlpha));

            // Rung lắc liên hồi tạo sự rùng rợn (Không xài random để tránh giật hình, dùng phép chia dư)
            int shakeX = (t % 2 == 0) ? 3 : -3;
            int shakeY = (t % 3 == 0) ? 2 : -2;

            // --- VẼ MẮT TRÁI ---
            g2.setColor(utils.GameUtils.getColor(255, 20, 20)); // Máu đỏ rực
            g2.fillOval(dx - 40 + shakeX, dy - 20 + shakeY, 24, 12);
            g2.setColor(Color.BLACK);
            g2.fillOval(dx - 32 + shakeX, dy - 20 + shakeY, 6, 12); // Con ngươi dọc

            // --- VẼ MẮT PHẢI --- (Lệch cao hơn một chút cho quái dị)
            g2.setColor(utils.GameUtils.getColor(255, 20, 20));
            g2.fillOval(dx + 15 + shakeX, dy - 25 + shakeY, 24, 12);
            g2.setColor(Color.BLACK);
            g2.fillOval(dx + 23 + shakeX, dy - 25 + shakeY, 6, 12);

            // Bóng ma trảo (Vuốt quỷ cào từ 2 bên vào)
            g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(utils.GameUtils.getColor(0, 0, 0, 200)); // Đen kịt
            int clawDist = 60 - t; // Móng vuốt khép lại dần dần
            if (clawDist < 20) clawDist = 20; // Dừng lại khi siết chặt

            g2.drawArc(dx - clawDist - 25, dy, 50, 50, 45, 90);  // Vuốt trái
            g2.drawArc(dx + clawDist - 25, dy - 10, 50, 50, 45, 90); // Vuốt phải
        }
        // GIAI ĐOẠN 3 (Frame 45-60): Nổ tung / Bừng tỉnh
        else if (counter <= 60) {
            int t = counter - 45;
            float fade = 1.0f - (t / 15f);
            if (fade < 0f) fade = 0f;

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fade));

            // Sóng xung kích hắc ám tỏa ra
            int explodeRadius = 150 + t * 6;
            g2.setColor(utils.GameUtils.getColor(60, 0, 90));
            g2.fillOval(dx - explodeRadius/2, dy - explodeRadius/2, explodeRadius, explodeRadius);

            g2.setColor(Color.BLACK);
            int innerRadius = 100 + t * 10;
            g2.fillOval(dx - innerRadius/2, dy - innerRadius/2, innerRadius, innerRadius);
        }

        g2.setComposite(oldComp);
    }

    /// =======================================================
    /// HÀM VFX ĐỘC LẬP CHO CHIÊU CURSE (174)
    /// =======================================================
    public static void drawCurse(Graphics2D g2, int ax, int ay, int dx, int dy, int counter, boolean isGhost) {
        Composite oldComp = g2.getComposite();

        if (isGhost) {
            // --- KỊCH BẢN 1: HỆ MA (NGUYỀN RỦA ĐỐI THỦ) ---

            if (counter < 25) {
                // Ép an toàn trong khoảng 0-1
                float progress = Math.max(0f, Math.min(1f, counter / 25f));
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, progress));

                int nailY = dy - 80 + (int)(30 * progress);
                drawGhostNail(g2, dx, nailY);
            }
            else if (counter < 45) {
                int t = counter - 25;
                int shake = (t % 2 == 0) ? 5 : -5;
                drawGhostNail(g2, dx + shake, dy - 50);

                g2.setColor(utils.GameUtils.getColor(120, 0, 150));
                for(int i = 0; i < 6; i++) {
                    double angle = i * 60;
                    int dist = 20 + t;
                    g2.fillOval(dx + (int)(Math.cos(angle)*dist) - 4, dy - 50 + (int)(Math.sin(angle)*dist) - 4, 8, 8);
                }
            }
            else {
                float fade = 1.0f - (counter - 45) / 15f;
                // CHỐT CHẶN FADE: Không cho phép < 0.0 hoặc > 1.0
                fade = Math.max(0f, Math.min(1f, fade));

                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fade * 0.8f));
                g2.setColor(utils.GameUtils.getColor(50, 0, 80));
                g2.fillOval(dx - 60, dy - 60, 120, 120);
            }

        } else {
            // --- KỊCH BẢN 2: KHÔNG PHẢI HỆ MA (TỰ BUFF BẢN THÂN) ---
            float progress = counter / 60f;
            float alpha = (counter < 30) ? counter / 30f : 1.0f - (counter - 30) / 30f;

            // CHỐT CHẶN ALPHA: Không cho phép < 0.0 hoặc > 1.0
            alpha = Math.max(0f, Math.min(1f, alpha));

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.7f));
            g2.setColor(utils.GameUtils.getColor(100, 0, 100)); // Tím đậm

            for (int i = 0; i < 3; i++) {
                int yOffset = (int)((counter + i * 20) % 40);
                g2.fillRect(ax - 50, ay - 60 + yOffset, 100, 5);
            }

            int auraSize = 60 + (int)(Math.max(0f, Math.min(1f, progress)) * 40);
            g2.fillOval(ax - auraSize/2, ay - 20, auraSize, 40);
        }

        g2.setComposite(oldComp);
    }
    // Hàm phụ vẽ chiếc đinh ma quái (Giữ nguyên)
    private static void drawGhostNail(Graphics2D g2, int x, int y) {
        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(x - 4, y, 8, 40);
        g2.fillRect(x - 15, y - 5, 30, 10);
        int[] px = {x - 4, x + 4, x};
        int[] py = {y + 40, y + 40, y + 55};
        g2.fillPolygon(px, py, 3);
    }



}
