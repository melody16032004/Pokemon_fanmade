package Battle.VFX.Type;

import utils.GameUtils;

import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;

import static Battle.VFX.VFXHelper.clampProgress;
import static Battle.VFX.VFXHelper.easeOutBack;

public class FairyVFX {
    public static void drawMoonlight(Graphics2D g2, int cx, int cy, int counter) {
        int maxFrames = 60; // Kéo dài 1 giây (60fps)

        // 1. PHASE 1: TRỜI TỐI DẦN ĐỂ LÀM NỔI BẬT ÁNH TRĂNG
        float darknessP = clampProgress(counter, 0, 15);
        if (counter > maxFrames - 15) {
            darknessP = 1.0f - clampProgress(counter, maxFrames - 15, maxFrames);
        }
        if (darknessP > 0) {
            g2.setColor(GameUtils.getColor(10, 15, 30, 150 * darknessP)); // Xanh đen bầu trời đêm

            // [SỬA LẠI CHỖ NÀY]: Ép tọa độ âm sâu và chiều rộng khổng lồ để bao trọn mọi tỷ lệ màn hình
            // Yên tâm là vẽ to cỡ nào thì Java cũng tự cắt rìa, không tốn thêm 1 giọt FPS nào đâu!
            g2.fillRect(-1000, -1000, 4000, 4000);
        }

        // 2. PHASE 2: VẦNG TRĂNG KHUYẾT (CRESCENT MOON) MỌC LÊN SAU LƯNG
        float moonP = clampProgress(counter, 5, 25);
        float moonFade = 1.0f;
        if (counter > maxFrames - 20) {
            moonFade = 1.0f - clampProgress(counter, maxFrames - 20, maxFrames);
        }

        if (moonP > 0 && moonFade > 0) {
            int moonRadius = (int) GameUtils.lerp(10, 80, easeOutBack(moonP));
            int moonY = cy - 60 - (int)(moonP * 40); // Trăng mọc từ dưới đẩy lên trên đầu

            // THUẬT TOÁN TẠO HÌNH TRĂNG KHUYẾT BẰNG AREA (TRỪ HAI HÌNH TRÒN)
            Ellipse2D fullMoon = new Ellipse2D.Double(cx - moonRadius, moonY - moonRadius, moonRadius * 2, moonRadius * 2);
            // Hình tròn bị cắt (Nằm lệch lên trên và sang phải một xíu)
            Ellipse2D cutCircle = new Ellipse2D.Double(cx - moonRadius + 15, moonY - moonRadius - 10, moonRadius * 2, moonRadius * 2);

            Area crescent = new Area(fullMoon);
            crescent.subtract(new Area(cutCircle)); // Đào khoét để lấy trăng khuyết

            // Vẽ viền sáng (Glow) cho mặt trăng
            int glowSize = (int)(15 * moonFade);
            for (int i = 0; i < 3; i++) {
                g2.setStroke(GameUtils.getStroke(glowSize - (i * 4), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(255, 255, 200, 30 * moonFade)); // Ánh sáng lơ nhạt
                g2.draw(crescent);
            }

            // Tô màu mặt trăng khuyết bên trong
            g2.setColor(GameUtils.getColor(255, 255, 220, 255 * moonFade));
            g2.fill(crescent);
        }

        // 3. PHASE 3: MƯA SAO BĂNG RƠI XUỐNG TỪ MẶT TRĂNG (HEALING PARTICLES)
        if (counter >= 15 && counter <= maxFrames) {
            // Chốt RANDOM Seed theo mốc 15 để hạt mưa cố định quỹ đạo
            GameUtils.setSeed(12345 + (counter - 15) / 3);

            for (int i = 0; i < 12; i++) {
                // Hạt rơi từ trên cao (ngang tầm mặt trăng) rớt xuống thân Pokemon
                int startX = cx - 60 + GameUtils.vfxRandomInt(120);
                int startY = cy - 120 + GameUtils.vfxRandomInt(40);
                int dropY = startY + (counter - 15) * (5 + GameUtils.vfxRandomInt(4)); // Tốc độ rơi

                if (dropY < cy + 30) { // Biến mất khi chạm gót chân Pokemon
                    int size = 3 + GameUtils.vfxRandomInt(4);

                    // Vẽ vệt sáng đuôi sao băng
                    g2.setStroke(GameUtils.getStroke(2f));
                    g2.setColor(GameUtils.getColor(255, 255, 150, 100 * moonFade));
                    g2.drawLine(startX, dropY - size*2, startX, dropY);

                    // Vẽ cục sao băng (Hình tròn nhỏ)
                    g2.setColor(GameUtils.getColor(255, 255, 255, 255 * moonFade));
                    g2.fillOval(startX - size / 2, dropY - size / 2, size, size);
                }
            }
        }
    }
}
