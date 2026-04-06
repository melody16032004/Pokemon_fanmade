package Battle.VFX.Ability;

import java.awt.*;

public class AbilityVFX {
    /// =======================================================
    /// TRẠNG THÁI INFATUATION (SAY ĐẮM / LÚ TÌNH)
    /// =======================================================
    public static void drawInfatuation(Graphics2D g2, int cx, int cy, int counter) {
        int duration = 60; // Kéo dài 60 frame (1 giây)
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Khóa seed để quỹ đạo tim bay không bị giật lag
        java.util.Random rand = new java.util.Random(42);
        int numHearts = 6; // Sẽ đẻ ra 6 quả tim bay lượn

        for (int i = 0; i < numHearts; i++) {
            int spawnDelay = i * 8; // Đẻ so le nhau
            int heartAge = counter - spawnDelay;

            if (heartAge > 0 && heartAge < 45) {
                float progress = heartAge / 45f;

                // 1. Quỹ đạo bay: Bay từ dưới lên trên và lượn sóng (Sine wave) sang 2 bên
                int startX = cx + rand.nextInt(50) - 25;
                int startY = cy + 20;
                int endY = cy - 70 - rand.nextInt(30);

                int currentY = startY + (int)((endY - startY) * progress);
                int currentX = startX + (int)(Math.sin(heartAge * 0.15 + i) * 20); // Lắc qua lắc lại

                // 2. Độ mờ: Sáng dần khi mới hiện và mờ dần khi bay lên cao
                float alpha = 1.0f;
                if (heartAge < 10) alpha = heartAge / 10f;
                else if (heartAge > 30) alpha = 1.0f - (heartAge - 30) / 15f;

                alpha = Math.max(0f, Math.min(1.0f, alpha));
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                // 3. Phình to đập nhịp tim (Pulse effect)
                float scale = 1.0f + (float)Math.sin(heartAge * 0.3) * 0.2f;

                java.awt.geom.AffineTransform oldTx = g2.getTransform();
                g2.translate(currentX, currentY);
                g2.scale(scale, scale);

                // 4. VẼ TRÁI TIM BẰNG TOÁN HỌC (BEZIER CURVE)
                java.awt.geom.Path2D.Double heart = new java.awt.geom.Path2D.Double();
                int size = 12; // Kích thước cơ bản của tim
                heart.moveTo(0, size * 0.25);
                // Nửa vòng cung trái
                heart.curveTo(-size * 0.6, -size * 0.3, -size * 1.2, size * 0.4, 0, size);
                // Nửa vòng cung phải
                heart.curveTo(size * 1.2, size * 0.4, size * 0.6, -size * 0.3, 0, size * 0.25);

                // Glow mờ bên ngoài
                g2.setColor(new Color(255, 105, 180, 100)); // Hot Pink mờ
                g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(heart);

                // Lõi rực rỡ bên trong
                g2.setColor(new Color(255, 182, 193)); // Pink nhạt
                g2.fill(heart);
                g2.setColor(new Color(255, 20, 147)); // Viền Deep Pink
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(heart);

                g2.setTransform(oldTx);
            }
        }
        g2.setComposite(oldComposite);
    }






}
