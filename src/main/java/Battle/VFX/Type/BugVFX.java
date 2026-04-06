package Battle.VFX.Type;

import utils.GameUtils;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

import static Battle.VFX.VFXHelper.*;

public class BugVFX {
    /// =======================================================
    /// CHIÊU LEECH LIFE (ID 141) - VẾT CẮN 4 RĂNG NANH (ĐÃ CĂN CHỈNH TÂM)
    /// =======================================================
    public static void drawLeechLife(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int duration = 60; // Tổng thời gian 60 frame (1 giây)
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // =========================================================
        // [QUAN TRỌNG] CĂN CHỈNH LẠI TÂM CẮN (Dịch sang trái)
        // Sếp có thể tăng giảm số 10 này (ví dụ: 15, 20) nếu thấy vẫn chưa ngay giữa mồm nhé!
        // =========================================================
        int shiftX = 10;
        int cx = defCx - shiftX;

        // =========================================================
        // GIAI ĐOẠN 1: CÚ CẮN 4 NANH (DOUBLE BITE) (Frame 0 - 25)
        // =========================================================
        if (counter < 25) {
            float biteProgress = Math.min(1f, counter / 10f); // Cắn phập vào cực nhanh trong 10 frame đầu
            int dist = (int)(40 * (1f - biteProgress)); // Khoảng cách 2 hàm răng co lại dần

            // Hiệu ứng mờ dần sau khi cắn xong (Frame 10 - 25)
            float alpha = 1.0f;
            if (counter > 10) alpha = Math.max(0f, 1.0f - (counter - 10) / 15f);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // THÔNG SỐ RĂNG NANH
            int fangWidth = 12;  // Chiều rộng nanh
            int offset = 15;     // Khoảng cách dạt ra 2 bên tính từ tâm mới (cx)

            // --- HÀM TRÊN (Top Jaws) ---
            g2.setColor(GameUtils.getColor(255, 30, 50)); // Viền Đỏ máu

            // Nanh trên bên trái
            int tLx = cx - offset;
            g2.fillPolygon(new int[]{tLx - fangWidth, tLx + fangWidth, tLx}, new int[]{defCy - dist - 30, defCy - dist - 30, defCy - dist + 10}, 3);
            // Nanh trên bên phải
            int tRx = cx + offset;
            g2.fillPolygon(new int[]{tRx - fangWidth, tRx + fangWidth, tRx}, new int[]{defCy - dist - 30, defCy - dist - 30, defCy - dist + 10}, 3);

            g2.setColor(Color.WHITE); // Lõi Trắng
            g2.fillPolygon(new int[]{tLx - 6, tLx + 6, tLx}, new int[]{defCy - dist - 20, defCy - dist - 20, defCy - dist + 5}, 3);
            g2.fillPolygon(new int[]{tRx - 6, tRx + 6, tRx}, new int[]{defCy - dist - 20, defCy - dist - 20, defCy - dist + 5}, 3);

            // --- HÀM DƯỚI (Bottom Jaws) ---
            g2.setColor(GameUtils.getColor(255, 30, 50)); // Viền Đỏ máu

            // Nanh dưới bên trái
            int bLx = cx - offset;
            g2.fillPolygon(new int[]{bLx - fangWidth, bLx + fangWidth, bLx}, new int[]{defCy + dist + 30, defCy + dist + 30, defCy + dist - 10}, 3);
            // Nanh dưới bên phải
            int bRx = cx + offset;
            g2.fillPolygon(new int[]{bRx - fangWidth, bRx + fangWidth, bRx}, new int[]{defCy + dist + 30, defCy + dist + 30, defCy + dist - 10}, 3);

            g2.setColor(Color.WHITE); // Lõi Trắng
            g2.fillPolygon(new int[]{bLx - 6, bLx + 6, bLx}, new int[]{defCy + dist + 20, defCy + dist + 20, defCy + dist - 5}, 3);
            g2.fillPolygon(new int[]{bRx - 6, bRx + 6, bRx}, new int[]{defCy + dist + 20, defCy + dist + 20, defCy + dist - 5}, 3);


            // Hiệu ứng văng máu (Gia tăng sướng mắt cho vết cắn kép)
            if (counter > 8 && counter < 18) {
                g2.setColor(GameUtils.getColor(255, 0, 0, 150));
                g2.fillOval(cx - 40 - (counter-8)*2, defCy - 15, 12, 12); // Văng bên trái
                g2.fillOval(cx + 30 + (counter-8)*2, defCy + 10, 10, 10); // Văng bên phải
                if (counter % 2 == 0) g2.fillOval(cx - 5, defCy - 5, 10, 10); // Máu bắn ngay tâm
            }
        }

        // =========================================================
        // GIAI ĐOẠN 2: HÚT TINH LỰC (Energy Drain)
        // =========================================================
        if (counter >= 15) {
            int numOrbs = 12; // Số lượng hạt tinh lực hút về
            for(int i = 0; i < numOrbs; i++) {
                int delay = 15 + i * 3; // Bay ra liên tiếp nhau tạo thành dòng chảy
                int age = counter - delay;

                if(age > 0 && age < 20) {
                    float p = age / 20f; // Tiến trình bay của từng hạt (0.0 đến 1.0)

                    // Bay từ vết cắn (cx, defCy) trôi về phía mình (atkCx, atkCy)
                    int curX = cx + (int)((atkCx - cx) * p);
                    int curY = defCy + (int)((atkCy - defCy) * p);

                    // Hiệu ứng uốn lượn (Wobble) để tia sáng lượn lờ ma mị
                    curX += (int)(Math.sin(p * Math.PI * 4 + i) * 30 * Math.sin(p * Math.PI));
                    curY += (int)(Math.cos(p * Math.PI * 4 + i) * 30 * Math.sin(p * Math.PI));

                    // Mờ dần đi khi nó "chui" vào người mình
                    float orbAlpha = (p > 0.8f) ? (1f - p) * 5f : 1.0f;
                    orbAlpha = Math.max(0f, Math.min(1f, orbAlpha));
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, orbAlpha));

                    // Lớp hào quang màu xanh lá (Đại diện cho Hồi máu / Sinh mệnh)
                    g2.setColor(GameUtils.getColor(50, 255, 50, 150));
                    g2.fillOval(curX - 8, curY - 8, 16, 16);

                    // Lõi sáng trắng / xanh ngọc
                    g2.setColor(GameUtils.getColor(200, 255, 200, 255));
                    g2.fillOval(curX - 4, curY - 4, 8, 8);

                    // Vẽ đuôi vệt sáng vệt theo hướng bay
                    g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(GameUtils.getColor(50, 200, 50, 100));
                    int tailX = curX - (int)((atkCx - cx) * 0.05f);
                    int tailY = curY - (int)((atkCy - defCy) * 0.05f);
                    g2.drawLine(curX, curY, tailX, tailY);
                }
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// TWINEEDLE (41) - SONG CHÂM CỐT ĐỘC
    /// =======================================================
    public static void drawTwineedle(Graphics2D g2, int counter) {
        // Chiêu multi-hit ta chạy VFX nhanh, gọn để lặp lại 2 lần không bị chán.
        int duration = 60;
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Kẻ địch (Nạn nhân) nằm ở Cx, Cy. Ta muốn kim lao tới đó.
        int cx = 700; // default enemy cx
        int cy = 200; // default enemy cy

        // =========================================================
        // ĐÒN 1 (PHE TRÊN): Chạy từ frame 1 -> 25
        // =========================================================
        int attack1_start = 1;
        int attack1_duration = 24; // 0.4s
        int age1 = counter - attack1_start;

        if (age1 > 0 && age1 < attack1_duration) {
            float p = age1 / (float)attack1_duration; // Tiến độ (0.0 -> 1.0)
            int yOffset = -30; // Vị trí kim trên

            // Hàm vẽ 1 mũi kim
            drawSingleNeedle(g2, cx, cy, yOffset, p, age1);
        }

        // =========================================================
        // ĐÒN 2 (PHE DƯỚI): Chạy từ frame 30 -> 55 (Trễ hơn đòn 1 xíu)
        // =========================================================
        int attack2_start = 30;
        int attack2_duration = 24;
        int age2 = counter - attack2_start;

        if (age2 > 0 && age2 < attack2_duration) {
            float p = age2 / (float)attack2_duration;
            int yOffset = 30; // Vị trí kim dưới (đối xứng)

            drawSingleNeedle(g2, cx, cy, yOffset, p, age2);
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// BUG BUZZ (405) - SÓNG ÂM CÔN TRÙNG (TẦN SỐ CAO)
    /// =======================================================
    public static void drawBugBuzz(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        float alpha = (counter < 45) ? 1.0f : Math.max(0f, (60 - counter) / 15f);
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Tính góc bắn và khoảng cách
        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);
        int distance = (int) Math.hypot(defCx - atkCx, defCy - atkCy);

        // 1. GIAI ĐOẠN 1 (0 -> 25): CÔN TRÙNG RUNG CÁNH PHÁT RA TIẾNG KÊU
        if (counter < 25) {
            g2.setStroke(new BasicStroke(4));
            // 3 vòng sóng âm liên tục phát ra từ người tấn công
            for (int i = 0; i < 3; i++) {
                int r = (counter * 5) - (i * 20); // Các vòng đuổi theo nhau
                if (r > 0) {
                    g2.setColor(GameUtils.getColor(170, 255, 50, Math.max(0, 200 - r * 2))); // Màu xanh neon hệ Bọ
                    g2.drawOval(atkCx - r, atkCy - r, r * 2, r * 2);
                }
            }
        }

        // 2. GIAI ĐOẠN 2 (10 -> 50): DẢI SÓNG ÂM RĂNG CƯA BAY TỚI ĐÍCH (Oscilloscope Waves)
        if (counter >= 10 && counter <= 50) {
            java.awt.geom.AffineTransform oldTx = g2.getTransform();
            g2.translate(atkCx, atkCy);
            g2.rotate(angle);

            int currentDist = Math.min(distance, (counter - 10) * 45); // Sóng bay cực nhanh

            // Vẽ 3 dải tần số xoắn vào nhau tạo thành 1 chùm tia âm thanh đặc
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int w = 0; w < 3; w++) {
                if (w == 0) g2.setColor(GameUtils.getColor(150, 255, 50, 200));       // Lớp ngoài: Xanh Lục
                else if (w == 1) g2.setColor(GameUtils.getColor(220, 255, 100, 200));  // Lớp giữa: Vàng Chanh
                else g2.setColor(Color.WHITE);                                // Lớp lõi: Trắng

                int lastX = 0, lastY = 0;
                for (int x = 0; x <= currentDist; x += 12) { // Rải các điểm dọc theo tia bắn
                    // Biên độ dao động (Amplitude)
                    int amplitude = 20 + (w * 8);

                    // Dùng Sine wave nhưng bóp méo nó thành hình RĂNG CƯA nhọn hoắt
                    int y = (int)(Math.sin(x * 0.4 + counter * 0.8 + w * Math.PI/3) * amplitude);

                    // Cố tình bẻ gập xen kẽ để tạo cảm giác sóng âm chói tai (Harsh Noise)
                    if (x % 24 == 0) y = -y;

                    g2.drawLine(lastX, lastY, x, y);
                    lastX = x;
                    lastY = y;
                }
            }
            g2.setTransform(oldTx);
        }

        // 3. GIAI ĐOẠN 3 (20 -> 60): SONIC BOOM CHẤN ĐỘNG TRÊN MỤC TIÊU
        if (counter >= 20) {
            int impactTime = counter - 20;
            int blastR = impactTime * 12; // Bùng nổ rất nhanh

            if (blastR < 300) {
                // Rung lắc nhẹ tâm nổ để tạo cảm giác "đinh tai nhức óc"
                int shakeX = (int)(Math.sin(counter * 3.0) * 6);
                int shakeY = (int)(Math.cos(counter * 3.5) * 6);

                float thick = Math.max(1f, 8f - impactTime/4f);
                g2.setStroke(new BasicStroke(thick));
                g2.setColor(GameUtils.getColor(180, 255, 80, Math.max(0, 220 - impactTime * 5)));

                // 2 vòng sóng âm đồng tâm dội thẳng vào tai đối thủ
                g2.drawOval(defCx - blastR + shakeX, defCy - blastR + shakeY, blastR * 2, blastR * 2);
                g2.drawOval(defCx - blastR/2 - shakeX, defCy - blastR/2 - shakeY, blastR, blastR);
            }

            // Các nốt âm thanh / hạt năng lượng vỡ vụn văng ra
            g2.setColor(GameUtils.getColor(200, 255, 150, 200));
            for (int i = 0; i < 8; i++) {
                double a = (i * Math.PI / 4) + (impactTime * 0.15);
                int r = 20 + impactTime * 8;
                int px = defCx + (int)(Math.cos(a) * r);
                int py = defCy + (int)(Math.sin(a) * r);

                // Kích thước nhỏ dần
                int size = Math.max(2, 12 - impactTime/3);
                // Dùng hình VUÔNG thay vì hình tròn để nét nổ trông gai góc, "chói tai" hơn
                g2.fillRect(px - size/2, py - size/2, size, size);
            }
        }

        g2.setComposite(oldComp);
    }

    /// =======================================================
    /// SILVER WIND (318) - GIÓ BẠC / BỤI VẢY CÁNH BƯỚM
    /// =======================================================
    public static void drawSilverWind(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        // Hiệu ứng kéo dài 60 frame (1 giây), fade out ở 15 frame cuối
        float alpha = (counter < 45) ? 1.0f : Math.max(0f, (60 - counter) / 15f);
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Màu chủ đạo: Trắng bạc, Xám nhạt, pha chút Vàng kim nhạt
        Color silverColor = GameUtils.getColor(240, 248, 255, 200); // Alice Blue
        Color particleColor = GameUtils.getColor(255, 255, 220, 230); // Vàng kim nhạt

        // Tính góc bắn và khoảng cách
        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);
        int distance = (int) Math.hypot(defCx - atkCx, defCy - atkCy);

        // 🛠️ 1. GIAI ĐOẠN 1 (0 -> 25): CÔN TRÙNG ĐẬP CÁNH TẠO GIÓ VÀ PHẤN
        if (counter < 25) {
            java.awt.geom.AffineTransform oldTx = g2.getTransform();

            // Dời tâm về người đánh
            g2.translate(atkCx, atkCy);
            g2.rotate(angle);

            // Vẽ 2 vòng gió tụ hình phễu co rúm lại trước khi bắn
            g2.setStroke(new BasicStroke(4));
            for (int i = 0; i < 2; i++) {
                int r = (counter * 8) - (i * 25); // Các vòng co đuổi theo nhau
                if (r > 0 && r < 150) {
                    g2.setColor(GameUtils.getColor(230, 230, 230, Math.max(0, 180 - r)));
                    g2.drawOval(0 - r/2, 0 - r/4, r, r/2); // Vòng elip gió
                }
            }

            // Hạt phấn bạc tụ lại
            for(int i = 0; i < 10; i++) {
                java.util.Random rand = new java.util.Random(i * 777);
                int r = 10 + (25 - counter) * 5; // Hạt co lại
                if (r < 0) continue;
                double a = rand.nextDouble() * Math.PI * 2;
                int px = (int)(Math.cos(a) * r);
                int py = (int)(Math.sin(a) * r);
                g2.setColor(i % 2 == 0 ? silverColor : Color.WHITE);
                g2.fillOval(px - 4, py - 4, 8, 8);
            }
            g2.setTransform(oldTx);
        }

        // 🛠️ 2. GIAI ĐOẠN 2 (10 -> 50): CƠN MƯA VẢY BẠC XOÁY BAY TỚI ĐÍCH (Swirling Particles)
        if (counter >= 10 && counter <= 50) {
            int currentDist = Math.min(distance, (counter - 10) * 45); // Bay cực nhanh

            java.awt.geom.AffineTransform oldTx = g2.getTransform();
            g2.translate(atkCx, atkCy);
            g2.rotate(angle);

            // --- Lõi gió nhẹ (Fade in dần) ---
            g2.setStroke(new BasicStroke(3));
            g2.setColor(GameUtils.getColor(255, 255, 255, 60)); // Gió nền mờ
            g2.drawLine(0, 0, currentDist, 0);

            // --- HÀNG NGÀN VẢY BẠC XOÁY BAY (DNA Swirl) ---
            // Tăng số lượng hạt lên để tạo cảm giác "cơn mưa"
            int particleCount = 40;
            for (int i = 0; i < particleCount; i++) {
                // Phân bố hạt dọc theo chiều dài dải gió
                // Dùng random dựa trên i để các hạt có vị trí cố định nhưng bay xa dần
                java.util.Random rand = new java.util.Random(i * 999);

                // Vị trí X dọc theo tia bắn (coi currentDist là giới hạn đầu đạn)
                int px = rand.nextInt(Math.max(1, currentDist));

                // Tốc độ xoáy: i càng lớn xoáy càng rộng, thời gian counter làm xoáy bay tản ra
                int swirlY = (int)(Math.sin((px * 0.04) - (counter * 0.3) + (i * 0.5)) * (20 + (i % 3) * 8));

                // Màu hạt: pha trộn Trắng bạc và Vàng kim nhạt
                if (i % 3 == 0) g2.setColor(particleColor);
                else if (i % 5 == 0) g2.setColor(Color.WHITE);
                else g2.setColor(silverColor);

                // Kích thước hạt lấp lánh (to nhỏ nhấp nháy nhịp nhàng)
                int size = 5 + (int)(Math.sin(counter * 0.5 + i) * 3);

                if (size > 0) {
                    // Dùng hình THOI (Diamond) để net nổ trông sắc bén, lấp lánh hơn hình tròn
                    java.awt.geom.Path2D diamond = new java.awt.geom.Path2D.Double();
                    diamond.moveTo(px, swirlY - size);
                    diamond.lineTo(px + size, swirlY);
                    diamond.lineTo(px, swirlY + size);
                    diamond.lineTo(px - size, swirlY);
                    diamond.closePath();
                    g2.fill(diamond);
                }

                // Vẽ hiệu ứng trail (đuôi ánh sáng) ngắn thể hiện tốc độ
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawLine(px, swirlY, px - 15, swirlY);
            }

            g2.setTransform(oldTx);
        }

        // 🛠️ 3. GIAI ĐOẠN 3 (20 -> 60): VỤ NỔ CHÓI LÒA TRÊN MỤC TIÊU
        if (counter >= 20) {
            int impactTime = counter - 20;

            // 2 vòng sóng ánh sáng chói lóa (Flash) lan tỏa ra từ người nạn nhân
            int blastR = impactTime * 10;
            if (blastR < 250) {
                // Vòng ngoài màu Bạc
                float thick1 = Math.max(1f, 8f - impactTime/3f);
                g2.setStroke(new BasicStroke(thick1));
                g2.setColor(GameUtils.getColor(240, 240, 255, Math.max(0, 220 - impactTime * 6)));
                g2.drawOval(defCx - blastR, defCy - blastR, blastR * 2, blastR * 2);

                // Vòng trong màu Vàng kim
                int blastR2 = impactTime * 6;
                g2.drawOval(defCx - blastR2, defCy - blastR2, blastR2 * 2, blastR2 * 2);
                g2.setColor(GameUtils.getColor(255, 255, 180, Math.max(0, 200 - impactTime * 5)));
            }

            // Mảnh vụn vảy bạc vỡ vụn và tản ra xung quanh
            for(int i = 0; i < 10; i++) {
                double a = (i * Math.PI / 5) + (impactTime * 0.1);
                int r = 15 + impactTime * 7;
                int px = defCx + (int)(Math.cos(a) * r);
                int py = defCy + (int)(Math.sin(a) * r);

                int size = Math.max(1, 15 - (impactTime / 2));
                g2.setColor(i % 2 == 0 ? silverColor : Color.WHITE);

                // Dùng Path2D vẽ ngôi sao 4 cánh nhỏ lấp lánh
                java.awt.geom.Path2D star = new java.awt.geom.Path2D.Double();
                star.moveTo(px, py - size);
                star.lineTo(px + size/4, py - size/4);
                star.lineTo(px + size, py);
                star.lineTo(px + size/4, py + size/4);
                star.lineTo(px, py + size);
                star.lineTo(px - size/4, py + size/4);
                star.lineTo(px - size, py);
                star.lineTo(px - size/4, py - size/4);
                star.closePath();
                g2.fill(star);
            }
        }

        g2.setComposite(oldComp);
    }

    /// =======================================================
    /// CHIÊU STRING SHOT (ID 81) - BẮN TƠ QUẤN CHẶT KẺ ĐỊCH
    /// =======================================================
    public static void drawStringShot(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int duration = 65; // Kéo dài 65 frame cho đã mắt
        if (counter > duration) return;

        // Mờ dần ở 15 frame cuối cùng
        float alpha = 1.0f;
        if (counter > duration - 15) {
            alpha = Math.max(0, 1.0f - (counter - (duration - 15)) / 15f);
        }
        if (alpha <= 0.01f) return;

        Composite oldComposite = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Màu tơ trắng ngà, hơi mờ, độ dày vừa phải
        g2.setColor(GameUtils.getColor(245, 250, 255, 230));
        g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Khóa seed random để các sợi tơ không bị giật lag khi vẽ lại mỗi frame
        java.util.Random rand = new java.util.Random(81);
        int numStrings = 15;  // Số lượng sợi tơ bắn ra
        int flyDuration = 18; // Mất 18 frame để tơ bay từ phe mình sang phe địch

        // ===================================================
        // GIAI ĐOẠN 1: TƠ ĐANG BAY TRÊN KHÔNG
        // ===================================================
        if (counter <= flyDuration) {
            float progress = (float)counter / flyDuration;

            for (int i = 0; i < numStrings; i++) {
                // Điểm bắt đầu (Bắn ra từ đầu/miệng của Pokemon)
                int startX = atkCx + rand.nextInt(40) - 20;
                int startY = atkCy + rand.nextInt(40) - 20;

                // Đích đến (Lan tỏa ngẫu nhiên khắp người địch)
                int targetX = defCx + rand.nextInt(120) - 60;
                int targetY = defCy + rand.nextInt(120) - 60;

                // Thuật toán LERP (Tìm điểm bay hiện tại)
                int currentX = startX + (int)((targetX - startX) * progress);
                int currentY = startY + (int)((targetY - startY) * progress);

                // Dùng đường cong Vector (QuadCurve) để làm tơ võng xuống/bay lượn chứ không thẳng băng
                java.awt.geom.QuadCurve2D.Double curve = new java.awt.geom.QuadCurve2D.Double();
                // Điểm uốn cong (Control Point)
                int ctrlX = (startX + currentX) / 2 + (rand.nextInt(80) - 40);
                int ctrlY = (startY + currentY) / 2 - rand.nextInt(60); // Tơ thường võng xuống/vút lên

                curve.setCurve(startX, startY, ctrlX, ctrlY, currentX, currentY);
                g2.draw(curve);

                // Vẽ chóp mũi tơ (giống cục kẹo cao su bay tới)
                g2.fillOval(currentX - 4, currentY - 4, 8, 8);
            }
        }
        // ===================================================
        // GIAI ĐOẠN 2: TƠ ĐÃ TRÚNG ĐÍCH VÀ QUẤN LẤY NGƯỜI ĐỊCH
        // ===================================================
        else {
            // 1. Vẫn giữ các sợi dây vắt ngang không trung, nhưng cho mờ dần đi
            float connectAlpha = Math.max(0, 1.0f - (counter - flyDuration) / 20f);
            if (connectAlpha > 0) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, connectAlpha * alpha));
                for (int i = 0; i < numStrings; i++) {
                    int startX = atkCx + rand.nextInt(40) - 20;
                    int startY = atkCy + rand.nextInt(40) - 20;
                    int targetX = defCx + rand.nextInt(120) - 60;
                    int targetY = defCy + rand.nextInt(120) - 60;

                    java.awt.geom.QuadCurve2D.Double curve = new java.awt.geom.QuadCurve2D.Double();
                    int ctrlX = (startX + targetX) / 2 + (rand.nextInt(80) - 40);
                    int ctrlY = (startY + targetY) / 2 - rand.nextInt(60);
                    curve.setCurve(startX, startY, ctrlX, ctrlY, targetX, targetY);
                    g2.draw(curve);
                }
            }

            // 2. Vẽ lưới tơ trói chặt (Quấn chằng chịt trên Sprite kẻ địch)
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); // Tơ quấn sẽ dày hơn

            // Vẽ 25 đường tơ đè lên nhau
            for (int i = 0; i < 25; i++) {
                // Các vệt tơ xuất hiện tuần tự (So le) để tạo cảm giác "đang quấn"
                int wrapAge = counter - flyDuration - (i * 1);

                if (wrapAge > 0) {
                    // Random 2 điểm trên cơ thể kẻ địch để giăng tơ
                    int x1 = defCx + rand.nextInt(140) - 70;
                    int y1 = defCy + rand.nextInt(140) - 70;
                    int x2 = defCx + rand.nextInt(140) - 70;
                    int y2 = defCy + rand.nextInt(140) - 70;

                    g2.drawLine(x1, y1, x2, y2);

                    // Thêm mấy cục tơ nhầy nhụa dính ở các khớp
                    if (rand.nextBoolean()) {
                        g2.fillOval(x1 - 5, y1 - 5, 10, 10);
                    }
                }
            }
        }

        g2.setComposite(oldComposite);
    }

    /// =======================================================
    /// CHIÊU 42: PIN MISSILE (TÊN LỬA KIM / GAI ĐỘC)
    /// Phóng ra một chùm gai nhọn hoắt (kim sắc) bay với tốc độ
    /// cực cao về phía mục tiêu. Va chạm tạo ra các vụ nổ nhỏ,
    /// sắc bén mang đặc trưng của hệ Bug (Bọ).
    /// =======================================================
    public static void drawPinMissile(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 30; // Nhanh gọn vì là đòn Multi-hit, xả liên tục
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float flyP = clampProgress(counter, 0, 15);
        float hitP = clampProgress(counter, 15, maxFrames);

        // Bảng màu hệ Bọ (Xanh ngọc/Xanh lá/Trắng)
        Color pinCore = GameUtils.getColor(255, 255, 255, 255); // Trắng buốt
        Color pinAura = GameUtils.getColor(150, 255, 50, 220);  // Xanh lá đọt chuối sáng
        Color pinEdge = GameUtils.getColor(50, 150, 20, 255);   // Xanh lá đậm

        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);

        // =======================================================
        // PHASE 1: CHÙM GAI ĐỘC PHÓNG TỚI (Frame 0 - 15)
        // =======================================================
        if (flyP > 0 && flyP < 1.0f) {
            GameUtils.setSeed(42); // Khóa seed để chùm gai bay ổn định

            int numPins = 4; // Bắn 1 chùm 4 cây kim
            for (int i = 0; i < numPins; i++) {
                // Tạo độ trễ nhẹ cho từng cây kim để bay so le nhau
                float localP = Math.max(0f, flyP - (i * 0.05f));
                if (localP <= 0) continue;

                // Tọa độ hiện tại của cây kim này
                int curX = (int) GameUtils.lerp(atkCx, defCx, easeOutQuart(localP));
                int curY = (int) GameUtils.lerp(atkCy, defCy, easeOutQuart(localP));

                // Độ lệch chùm (Spread) để không bay dính cục vào nhau
                int spreadX = -20 + GameUtils.vfxRandomInt(40);
                int spreadY = -20 + GameUtils.vfxRandomInt(40);

                AffineTransform oldTx = g2.getTransform();
                g2.translate(curX + spreadX, curY + spreadY);
                g2.rotate(angle);

                // Vẽ vệt đuôi gió (Motion Trail)
                g2.setStroke(GameUtils.getStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(150, 255, 50, (int)(150 * (1.0f - localP))));
                g2.drawLine(-30, 0, -10, 0);

                // Vẽ hình dạng cây kim (Sharp Missile)
                Path2D.Double pin = new Path2D.Double();
                pin.moveTo(15, 0);   // Mũi kim cực nhọn
                pin.lineTo(-10, 4);  // Đuôi trên
                pin.lineTo(-10, -4); // Đuôi dưới
                pin.closePath();

                // Đổ màu kim
                g2.setColor(pinCore);
                g2.fill(pin);
                g2.setStroke(GameUtils.getStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER));
                g2.setColor(pinEdge);
                g2.draw(pin);

                g2.setTransform(oldTx);
            }
        }

        // =======================================================
        // PHASE 2: GĂM VÀO MỤC TIÊU VÀ NỔ (Frame 15 - 30)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(4242);
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Chớp sáng xanh lục tại điểm găm
                int blastR = (int)(70 * easeOutQuart(hitP));
                g2.setColor(GameUtils.getColor(150, 255, 50, alpha));
                g2.fillOval(defCx - blastR/2, defCy - blastR/2, blastR, blastR);

                int coreR = (int)(30 * easeOutQuart(hitP));
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                g2.fillOval(defCx - coreR/2, defCy - coreR/2, coreR, coreR);

                // 2. Tia năng lượng / mảnh gai gãy văng tủa ra sắc nhọn
                int numSparks = 8;
                g2.setStroke(GameUtils.getStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                for(int i = 0; i < numSparks; i++) {
                    double sparkAngle = GameUtils.randomDouble() * Math.PI * 2;
                    // Văng ra theo hình ngôi sao nhọn
                    int dist = (int) ((20 + GameUtils.vfxRandomInt(40)) * easeOutQuart(hitP));

                    int sx = defCx + (int) (dist * Math.cos(sparkAngle));
                    int sy = defCy + (int) (dist * Math.sin(sparkAngle));

                    int len = 8 + GameUtils.randomIntWithTarget(15);
                    int ex = sx + (int) (len * Math.cos(sparkAngle));
                    int ey = sy + (int) (len * Math.sin(sparkAngle));

                    g2.setColor(i % 2 == 0 ? pinCore : pinAura);
                    g2.drawLine(sx, sy, ex, ey);
                }

                // 3. Vòng nổ ghim (Needle Ring) - Một vòng sóng dẹt tản ra
                int ringW = (int) (100 * easeOutQuart(hitP));
                g2.setStroke(GameUtils.getStroke(4f * (1.0f - hitP)));
                g2.setColor(pinEdge);
                g2.drawOval(defCx - ringW/2, defCy - ringW/2, ringW, ringW);
            }
        }
    }

    // =======================================================
    // HÀM VFX ĐỘC LẬP CHO CHIÊU SPIDER WEB (169)
    // =======================================================
    public static void drawSpiderWeb(Graphics2D g2, int ax, int ay, int dx, int dy, int counter) {
        Composite oldComp = g2.getComposite();

        // GIAI ĐOẠN 1 (Frame 0-20): Bắn tơ nhện
        if (counter < 20) {
            float progress = counter / 20f;
            int currentX = ax + (int) ((dx - ax) * progress);
            int currentY = ay + (int) ((dy - ay) * progress);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Sợi tơ dích dắc uốn lượn một chút trong lúc bay cho tự nhiên
            int waveX = (int)(Math.sin(progress * Math.PI * 6) * 12);
            int waveY = (int)(Math.cos(progress * Math.PI * 6) * 12);
            g2.drawLine(ax, ay, currentX + waveX, currentY + waveY);

            // Cục tơ nhện bay ở đầu
            g2.setColor(utils.GameUtils.getColor(240, 240, 240));
            g2.fillOval(currentX + waveX - 10, currentY + waveY - 10, 20, 20);
        }
        // GIAI ĐOẠN 2 (Frame 20-60): Tơ nhện bung ra thành lưới và trói chặt mục tiêu
        else if (counter <= 60) {
            int t = counter - 20;

            // Lưới bung nhanh trong 15 frame đầu, sau đó nằm im rồi mờ dần
            float expandProgress = Math.min(1f, t / 15f);
            float fadeProgress = (t > 20) ? 1f - ((t - 20) / 20f) : 1f;

            if (fadeProgress < 0f) fadeProgress = 0f;
            if (fadeProgress > 1f) fadeProgress = 1f;

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeProgress));
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2));

            int maxRadius = 70; // Độ to của mạng nhện
            int currentRadius = (int)(maxRadius * expandProgress);

            if (currentRadius > 0) {
                int sides = 8; // Mạng nhện 8 góc (bát giác)
                int[] xPoints = new int[sides];
                int[] yPoints = new int[sides];

                // Vẽ 3 lớp lưới đồng tâm từ trong ra ngoài
                for (int ring = 1; ring <= 3; ring++) {
                    int ringRadius = currentRadius * ring / 3;

                    // Tính toán tọa độ các góc của mạng nhện
                    for (int i = 0; i < sides; i++) {
                        double angle = i * (2 * Math.PI / sides);
                        xPoints[i] = dx + (int)(Math.cos(angle) * ringRadius);
                        yPoints[i] = dy + (int)(Math.sin(angle) * ringRadius);

                        // Ở vòng ngoài cùng (ring == 3), vẽ luôn các sợi tơ dọc nối từ tâm ra viền
                        if (ring == 3) {
                            g2.drawLine(dx, dy, xPoints[i], yPoints[i]);
                        }
                    }
                    // Nối các điểm lại thành hình bát giác (1 lớp lưới)
                    g2.drawPolygon(xPoints, yPoints, sides);
                }

                // Rắc thêm tí bụi tơ dính xung quanh cho đẹp
                if (t % 5 == 0) {
                    g2.setColor(utils.GameUtils.getColor(255, 255, 255, 150));
                    g2.fillOval(dx - maxRadius + utils.GameUtils.vfxRandomInt(maxRadius * 2),
                            dy - maxRadius + utils.GameUtils.vfxRandomInt(maxRadius * 2),
                            6, 6);
                }
            }
        }
        g2.setComposite(oldComp);
    }






}
