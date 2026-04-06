package Battle.VFX.Type.Normal;

import utils.GameUtils;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

import static Battle.VFX.VFXHelper.*;

public class NormalSpecialVFX {
    /// =======================================================
    /// SPIT UP (255) - PHUN TRÀO NĂNG LƯỢNG TÍCH LŨY
    /// =======================================================
    public static void drawSpitUp(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int duration = 80; // Kéo dài 80 frame cho vụ nổ tàn bạo
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color coreColor = Color.WHITE;
        Color energyColor = GameUtils.getColor(255, 220, 50); // Vàng sáng
        Color auraColor = GameUtils.getColor(255, 100, 0, 150); // Cam chói (bán trong suốt)

        // =========================================================
        // GIAI ĐOẠN 1: GỒNG ÉP TỪ BỤNG LÊN MIỆNG (Frame 1 -> 20)
        // =========================================================
        if (counter <= 20) {
            float p = counter / 20f;
            // Ánh sáng tụ lại ở miệng rồi phình to ra
            int r = (int)(60 * Math.sin(p * Math.PI));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, p));

            RadialGradientPaint charge = new RadialGradientPaint(
                    new Point(atkCx, atkCy - 20), Math.max(1, r),
                    new float[]{0.0f, 0.5f, 1.0f},
                    new Color[]{coreColor, energyColor, auraColor}
            );
            g2.setPaint(charge);
            g2.fillOval(atkCx - r, atkCy - 20 - r, r * 2, r * 2);
        }

        // =========================================================
        // GIAI ĐOẠN 2: PHỤT ĐẠI BÁC NĂNG LƯỢNG (Frame 10 -> 40)
        // =========================================================
        if (counter >= 10 && counter <= 40) {
            float p = (counter - 10) / 20f; // 0.0 -> 1.0 (Bay cực nhanh)
            if (p > 1.0f) p = 1.0f;

            // Nội suy tọa độ đường đạn
            int blastX = atkCx + (int)((defCx - atkCx) * p);
            int blastY = atkCy - 20 + (int)((defCy - (atkCy - 20)) * p);

            // Tính góc xoay lao vào địch
            double angle = Math.atan2(defCy - (atkCy - 20), defCx - atkCx);

            g2.setTransform(oldTx);
            g2.translate(blastX, blastY);
            g2.rotate(angle);

            // 1. Cái đuôi xé gió vệt dài (Tail)
            float tailFade = Math.max(0, 1.0f - p); // Mờ dần khi tới đích
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, tailFade));
            int[] tx = {-40, -200, -40};
            int[] ty = {-25, 0, 25};
            g2.setColor(auraColor);
            g2.fillPolygon(tx, ty, 3);

            // 2. Lõi đầu đạn bọc thép năng lượng (Blast Core)
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));

            // Vầng sáng ngoài
            g2.setColor(energyColor);
            g2.fillOval(-60, -40, 120, 80);

            // Lõi trắng chói
            g2.setColor(coreColor);
            g2.fillOval(-35, -20, 70, 40);

            // Các tia lửa điện phụt ra xung quanh viên đạn
            g2.setStroke(new BasicStroke(3f));
            g2.setColor(Color.WHITE);
            java.util.Random rand = new java.util.Random(counter);
            for(int i = 0; i < 4; i++) {
                int sparkX = rand.nextInt(40) - 20;
                int sparkY = rand.nextInt(60) - 30;
                g2.drawLine(sparkX, sparkY, sparkX - 30, sparkY + (rand.nextInt(20)-10));
            }

            g2.setTransform(oldTx);
        }

        // =========================================================
        // GIAI ĐOẠN 3: VỤ NỔ GIẢI PHÓNG ÁP LỰC (Frame 30 -> 80)
        // =========================================================
        if (counter >= 30) {
            int expAge = counter - 30;
            float p = expAge / 50f;
            float fadeOut = Math.max(0, 1.0f - p);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            // 1. Vòng sóng âm chấn động khổng lồ (Shockwave)
            int rRing = (int)(250 * Math.sin(p * Math.PI / 2)); // Lan rộng ra 250px
            g2.setStroke(new BasicStroke(20f * fadeOut));
            g2.setColor(Color.WHITE);
            g2.drawOval(defCx - rRing, defCy - rRing, rRing * 2, rRing * 2);

            // 2. Lõi vụn nổ hình cầu tỏa nhiệt
            int rCore = (int)(180 * Math.sin(p * Math.PI / 2));
            RadialGradientPaint boom = new RadialGradientPaint(
                    new Point(defCx, defCy), Math.max(1, rCore),
                    new float[]{0.0f, 0.4f, 1.0f},
                    new Color[]{coreColor, energyColor, auraColor}
            );
            g2.setPaint(boom);
            g2.fillOval(defCx - rCore, defCy - rCore, rCore * 2, rCore * 2);

            // 3. Mảnh vụn năng lượng (Vomit Particles) văng tung tóe
            java.util.Random rand = new java.util.Random(255);
            for (int i = 0; i < 25; i++) {
                int angle = rand.nextInt(360);
                int speed = 6 + rand.nextInt(12); // Bắn rất mạnh
                int dist = (int)(speed * expAge);

                int px = defCx + (int)(Math.cos(Math.toRadians(angle)) * dist);
                // Bắn theo vòng cung rớt xuống đất
                int py = defCy + (int)(Math.sin(Math.toRadians(angle)) * dist) + (int)(expAge * expAge * 0.15);

                int size = 15 + rand.nextInt(20); // Cục bự

                g2.setTransform(oldTx);
                g2.translate(px, py);
                g2.rotate(expAge * 0.2 + i);

                // Màu sắc xen kẽ
                g2.setColor(i % 3 == 0 ? coreColor : energyColor);

                // Cục năng lượng hình Oval méo mó
                g2.fillOval(-size/2, -size/3, size, (int)(size * 0.7));
                g2.setTransform(oldTx);
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
        g2.setTransform(oldTx);
    }

    /// =======================================================
    /// CHIÊU -13: RAZOR WIND CHARGE (GỒNG LỰC TỤ GIÓ)
    /// Hiệp 1: Tạo ra một luồng lốc xoáy (Vortex) hút không khí
    /// và các luồng gió trắng xanh xung quanh tụ vào tâm của
    /// kẻ tấn công. Gió xoay nhanh dần theo thời gian.
    /// =======================================================
    public static void drawRazorWindCharge(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int maxFrames = 50;
        float chargeP = clampProgress(counter, 0, maxFrames);
        if (chargeP <= 0 || chargeP >= 1.0f) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Khóa seed để quỹ đạo gió hội tụ mượt mà không bị giật
        GameUtils.setSeed(-13);

        int alpha = (int) (200 * Math.sin(chargeP * Math.PI)); // Sáng lên ở giữa rồi mờ dần lúc cuối gồng

        // 1. VẼ CÁC LUỒNG GIÓ HÚT VÀO TÂM (VORTEX)
        int numWinds = 8;
        g2.setStroke(GameUtils.getStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        for (int i = 0; i < numWinds; i++) {
            // Gió xoay ngày càng nhanh khi sắp gồng xong
            double spinSpeed = 0.1 + (chargeP * 0.3);
            double angle = (Math.PI * 2 / numWinds) * i + (counter * spinSpeed);

            // Bán kính hút dần từ 120px về 0px
            int radius = (int) GameUtils.lerp(120, 0, chargeP);

            // Thêm độ nhiễu để lốc xoáy trông tự nhiên
            int offset = -10 + GameUtils.vfxRandomInt(20);
            radius += offset;

            if (radius > 0) {
                // Tạo không gian 3D giả bằng cách bóp trục Y (0.5)
                int windX = (int) (atkCx + radius * Math.cos(angle));
                int windY = (int) (atkCy + radius * Math.sin(angle) * 0.5);

                int arcSize = 20 + GameUtils.vfxRandomInt(30);
                g2.setColor(GameUtils.getColor(200, 240, 255, alpha));
                g2.drawArc(windX - arcSize/2, windY - arcSize/2, arcSize, arcSize, (int)Math.toDegrees(angle), 120);
            }
        }

        // 2. VÒNG SÁNG HỘI TỤ DƯỚI CHÂN (Tornado Base)
        int baseR = (int) (60 * (1.0f - chargeP));
        if (baseR > 0) {
            g2.setStroke(GameUtils.getStroke(2f));
            g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
            g2.drawOval(atkCx - baseR, atkCy + 20 - baseR/4, baseR*2, baseR/2);
        }
    }
    /// =======================================================
    /// CHIÊU 13: RAZOR WIND ATTACK (PHÓNG ĐAO GIÓ VÀ CHÉM)
    /// Hiệp 2: Bắn ra hai lưỡi đao gió (crescent blades) xoay tít
    /// lướt tới mục tiêu. Chạm đích sẽ tạo sóng xung kích và
    /// vô số vết chém tàn nhẫn xé toạc không gian.
    /// =======================================================
    public static void drawRazorWindAttack(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 40;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color windBase = GameUtils.getColor(200, 240, 255, 200);
        Color windGlow = GameUtils.getColor(255, 255, 255, 255);
        Color windFade = GameUtils.getColor(150, 220, 255, 100);

        float flyP = clampProgress(counter, 0, 15);
        float hitP = clampProgress(counter, 15, maxFrames);

        // =======================================================
        // PHASE 1: ĐAO GIÓ BAY TỚI (Frame 0 - 15)
        // =======================================================
        if (flyP > 0 && flyP < 1.0f) {
            int curX = (int) GameUtils.lerp(atkCx, defCx, flyP);
            int curY = (int) GameUtils.lerp(atkCy, defCy, flyP);

            g2.setStroke(GameUtils.getStroke(30f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(windFade);
            g2.drawLine(atkCx, atkCy, curX, curY);

            AffineTransform oldTx = g2.getTransform();
            g2.translate(curX, curY);

            double rotation = counter * 0.8;

            for (int i = 0; i < 2; i++) {
                AffineTransform bladeTx = g2.getTransform();
                g2.rotate(rotation + (i * Math.PI));

                Path2D.Double blade = new Path2D.Double();
                blade.moveTo(0, -35);
                blade.curveTo(30, -20, 30, 20, 0, 35);
                blade.curveTo(15, 10, 15, -10, 0, -35);
                blade.closePath();

                g2.setColor(windBase);
                g2.fill(blade);
                g2.setStroke(GameUtils.getStroke(2.5f));
                g2.setColor(windGlow);
                g2.draw(blade);

                g2.setTransform(bladeTx);
            }

            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 2: CẮT TOẠC VÀ SÓNG GIÓ (Frame 15 - 40)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(13);

            int alpha = (int) (255 * (1.0f - hitP));
            if (alpha > 0) {
                // Sóng xung kích gió bung ra
                int windRingR = (int) (90 * easeOutQuart(hitP));
                g2.setStroke(GameUtils.getStroke(8f * (1.0f - hitP)));
                g2.setColor(GameUtils.getColor(220, 250, 255, alpha));
                g2.drawOval(defCx - windRingR, defCy - windRingR, windRingR * 2, windRingR * 2);

                int coreR = (int)(50 * easeOutBack(hitP));
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha / 2));
                g2.fillOval(defCx - coreR, defCy - coreR, coreR * 2, coreR * 2);

                // Các vết chém tàn nhẫn cắt ngang
                int numSlashes = 4;
                for (int i = 0; i < numSlashes; i++) {
                    double angle = GameUtils.vfxRandomDouble() * Math.PI;
                    int slashLen = 60 + GameUtils.vfxRandomInt(40);
                    int currentLen = (int) (slashLen * easeOutQuart(hitP));

                    int dx = (int) (currentLen * Math.cos(angle));
                    int dy = (int) (currentLen * Math.sin(angle));

                    int offsetX = -20 + GameUtils.vfxRandomInt(40);
                    int offsetY = -20 + GameUtils.vfxRandomInt(40);

                    g2.setStroke(GameUtils.getStroke(5f * (1.0f - hitP), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                    g2.drawLine(defCx + offsetX - dx, defCy + offsetY - dy, defCx + offsetX + dx, defCy + offsetY + dy);
                }
            }
        }
    }

    /// =======================================================
    /// HÀM VFX ĐỘC LẬP CHO CHIÊU SNORE (173)
    /// =======================================================
    public static void drawSnore(Graphics2D g2, int ax, int ay, int dx, int dy, int counter) {
        Composite oldComp = g2.getComposite();

        // GIAI ĐOẠN 1 (Frame 0-20): Bong bóng "Zzz" phình to
        if (counter < 20) {
            float progress = counter / 20f;
            int bubbleSize = (int)(10 + progress * 30);
            int bx = ax + 20; // Lệch sang phải một chút trên đầu
            int by = ay - 40;

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(bx - bubbleSize/2, by - bubbleSize/2, bubbleSize, bubbleSize);

            // Vẽ chữ Z nhỏ bên trong
            g2.setFont(new Font("Arial", Font.BOLD, (int)(10 + progress * 15)));
            g2.drawString("Z", bx - 5, by + 5);
        }
        // GIAI ĐOẠN 2 (Frame 20-50): Sóng âm lan truyền (Snoring Waves)
        else if (counter < 50) {
            int t = counter - 20;
            float progress = t / 30f;

            // Kẻ tấn công rung lắc theo nhịp ngáy
            int shakeX = (t % 4 < 2) ? 4 : -4;

            // Vẽ các vòng sóng âm bay đi
            for (int i = 0; i < 3; i++) {
                float ringProgress = (progress + (i * 0.3f)) % 1.0f;
                int currentX = ax + (int)((dx - ax) * ringProgress);
                int currentY = ay + (int)((dy - ay) * ringProgress);

                int ringSize = (int)(20 + ringProgress * 60);
                float alpha = 1.0f - ringProgress;

                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                g2.setColor(utils.GameUtils.getColor(150, 200, 255)); // Xanh nhạt
                g2.setStroke(new BasicStroke(3));
                g2.drawOval(currentX - ringSize/2, currentY - ringSize/2, ringSize, ringSize);

                // Vẽ các gợn sóng nhỏ bên trong
                g2.drawArc(currentX - ringSize/3, currentY - ringSize/3, ringSize*2/3, ringSize*2/3, 0, 360);
            }

            // Thêm hiệu ứng chữ "Zzz" bay theo sóng âm
            if (t % 10 == 0) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f));
                g2.setColor(Color.WHITE);
                g2.drawString("Zzz!", ax + (int)((dx-ax)*progress), ay - 30 + (int)((dy-ay)*progress));
            }
        }
        // GIAI ĐOẠN 3 (Frame 50-60): Tác động vào mục tiêu
        else if (counter <= 60) {
            int t = counter - 50;
            float fade = 1.0f - (t / 10f);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fade));
            g2.setColor(utils.GameUtils.getColor(200, 230, 255));

            // Chấn động hình vòng tròn tại mục tiêu
            int impactSize = 40 + t * 5;
            g2.setStroke(new BasicStroke(5));
            g2.drawOval(dx - impactSize/2, dy - impactSize/2, impactSize, impactSize);

            // Các tia sóng âm vỡ vụn
            for (int i = 0; i < 8; i++) {
                double angle = Math.toRadians(i * 45);
                int d = 20 + t * 4;
                g2.drawLine(dx, dy, dx + (int)(Math.cos(angle)*d), dy + (int)(Math.sin(angle)*d));
            }
        }

        g2.setComposite(oldComp);
    }



}
