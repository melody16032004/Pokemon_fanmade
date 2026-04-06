package Battle.VFX.Type;

import utils.GameUtils;

import java.awt.*;
import java.awt.geom.Path2D;

import static Battle.VFX.VFXHelper.clampProgress;
import static Battle.VFX.VFXHelper.easeOutQuart;

public class PoisonVFX {
    /// =======================================================
    /// CHIÊU POISON STING (ID 40) - MŨI TIÊM ĐỘC XUYÊN THẤU
    /// =======================================================
    public static void drawPoisonSting(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int travelDuration = 15; // Mất 15 frame để bay tới đích
        int maxDuration = 40;
        if (counter > maxDuration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();

        // 1. TÍNH TOÁN VỊ TRÍ BAY (TRAVELING)
        if (counter <= travelDuration) {
            float progress = (float) counter / travelDuration;

            // Tọa độ hiện tại của mũi kim dựa trên progress (từ Atk sang Def)
            int curX = atkCx + (int)((defCx - atkCx) * progress);
            int curY = atkCy + (int)((defCy - atkCy) * progress);

            // Tính góc xoay để mũi kim luôn hướng đầu về phía địch
            double angle = Math.atan2(defCy - atkCy, defCx - atkCx);

            java.awt.geom.AffineTransform oldAt = g2.getTransform();
            g2.translate(curX, curY);
            g2.rotate(angle);

            // Vẽ vệt gió phía sau (Motion Blur)
            g2.setColor(GameUtils.getColor(200, 100, 255, 100));
            g2.fillOval(-40, -3, 40, 6);

            // Vẽ thân mũi kim (Hình thoi dài sắc lẹm)
            Path2D.Double needle = new Path2D.Double();
            needle.moveTo(20, 0);   // Đầu kim
            needle.lineTo(0, 5);    // Bụng trên
            needle.lineTo(-25, 0);  // Đuôi kim
            needle.lineTo(0, -5);   // Bụng dưới
            needle.closePath();

            // Lớp 1: Hào quang tím độc hại
            g2.setStroke(new BasicStroke(5));
            g2.setColor(GameUtils.getColor(150, 0, 255, 150));
            g2.draw(needle);

            // Lớp 2: Lõi kim trắng tím
            g2.setColor(GameUtils.getColor(230, 180, 255));
            g2.fill(needle);

            g2.setTransform(oldAt);
        }

        // 2. HIỆU ỨNG VA CHẠM (IMPACT POISON)
        if (counter > travelDuration - 2) {
            int impactAge = counter - (travelDuration - 2);
            float impactAlpha = 1.0f - (impactAge / 25f);
            impactAlpha = Math.max(0, Math.min(1.0f, impactAlpha));

            if (impactAlpha > 0) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, impactAlpha));

                // Vẽ các bong bóng độc văng ra
                java.util.Random rand = new java.util.Random(40); // Seed cố định theo ID chiêu
                g2.setColor(GameUtils.getColor(128, 0, 128)); // Tím đậm

                for (int i = 0; i < 8; i++) {
                    double pAngle = Math.toRadians(i * 45 + rand.nextInt(30));
                    int dist = impactAge * 6;
                    int px = defCx + (int)(Math.cos(pAngle) * dist);
                    int py = defCy + (int)(Math.sin(pAngle) * dist);
                    int size = 10 - (impactAge / 3);
                    if (size > 0) {
                        g2.fillOval(px - size/2, py - size/2, size, size);
                        // Thêm đốm sáng nhỏ trên bong bóng
                        g2.setColor(Color.WHITE);
                        g2.fillOval(px - size/4, py - size/4, size/4, size/4);
                        g2.setColor(GameUtils.getColor(128, 0, 128));
                    }
                }

                // Vụ nổ hình chữ X màu tím chói
                g2.setStroke(new BasicStroke(4));
                g2.setColor(GameUtils.getColor(200, 50, 255));
                int xSize = 20 + impactAge * 4;
                g2.drawLine(defCx - xSize, defCy - xSize, defCx + xSize, defCy + xSize);
                g2.drawLine(defCx + xSize, defCy - xSize, defCx - xSize, defCy + xSize);
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 7. CHIÊU SLUDGE (ID 124) - BONG BÓNG BÙN ĐỘC NỔ
    /// =======================================================
    public static void drawSludge(Graphics2D g2, int cx, int cy, int counter) {
        GameUtils.setSeed(124);
        int numBlobs = 8;

        for(int i = 0; i < numBlobs; i++) {
            int blobLife = (counter - i * 5); // Xuất hiện lần lượt
            if (blobLife > 0 && blobLife < 30) {
                int offsetX = GameUtils.vfxRandomInt(60) - 30;
                int offsetY = GameUtils.vfxRandomInt(60) - 30;

                int size = blobLife * 2; // Phình to ra
                float alpha = Math.max(0, 1.0f - blobLife / 30f); // Mờ dần

                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                g2.setColor(GameUtils.getColor(100, 40, 140)); // Tím bùn
                g2.fillOval(cx + offsetX - size/2, cy + offsetY - size/2, size, size);
            }
        }
    }

    /// =======================================================
    /// ACID (51) - DUNG DỊCH ĂN MÒN (HỆ ĐỘC)
    /// =======================================================
    public static void drawAcid(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int duration = 70; // Kéo dài 70 frame cho đủ độ nhớp nháp và sủi bọt
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Bảng màu noxious (độc hại): Tím sẫm làm nền, Hồng cánh sen/Xanh lơ làm lõi
        Color acidBaseColor = GameUtils.getColor(130, 0, 130, 180); // Tím Độc (bán trong suốt)
        Color acidCoreColor = GameUtils.getColor(220, 50, 220);     // Hồng cánh sen (chói)
        Color bubbleColor = GameUtils.getColor(180, 255, 200, 200); // Xanh lơ sủi bọt

        // =========================================================
        // GIAI ĐOẠN 1: BẮN CỤC DUNG DỊCH (Frame 1 -> 35)
        // =========================================================
        if (counter <= 35) {
            float p = counter / 35f;

            // Dùng Ease-Out để tảng goo bay chậm lại lúc gần tới đích
            float easeP = (float) Math.sin(p * Math.PI / 2);

            // Nội suy tọa độ đường bay
            int curX = atkCx + (int)((defCx - atkCx) * easeP);
            int curY = atkCy + (int)((defCy - atkCy) * easeP);

            // Vẽ "Tảng Dung Dịch" (A glob of goo)
//            java.util.Random rand = new java.util.Random(51);
            for (int i = 0; i < 6; i++) {
                g2.setTransform(oldTx);
                g2.translate(curX, curY);
                // Xoay các mảnh gio lộn xộn
                g2.rotate(p * Math.PI * GameUtils.randomDouble() * 2);

                int size = 20 + GameUtils.randomIntWithTarget(30);
                // Biến dạng Oval cho nó giống chất lỏng
                float stretchX = 1.0f + (float)(GameUtils.randomDouble() * 0.4 - 0.2);
                float stretchY = 1.0f + (float)(GameUtils.randomDouble() * 0.4 - 0.2);
                g2.scale(stretchX, stretchY);

                // Độ mờ mờ lúc bay
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f * easeP));

                // Vẽ vỏ
                g2.setColor(acidBaseColor);
                g2.fillOval(-size/2, -size/2, size, size);
                // Vẽ lõi
                g2.setColor(acidCoreColor);
                g2.fillOval(-size/4, -size/4, size/2, size/2);
            }
        }

        // =========================================================
        // GIAI ĐOẠN 2: BÙNG NỔ & SỦI BỌT ĂN MÒN (Frame 30 -> 70)
        // =========================================================
        if (counter >= 30) {
            int impactAge = counter - 30;
            float p = impactAge / 40f; // Tiến độ sủi bọt (0.0 -> 1.0)
            float fadeOut = Math.max(0, 1.0f - p);

            g2.setTransform(oldTx);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            // 1. Luồng sương mù độc hại bùng nổ (Expanding noxious cloud)
            RadialGradientPaint gradient = new RadialGradientPaint(
                    new Point(defCx, defCy), 200 + 1, // Tránh lỗi bán kính = 0
                    new float[]{0.0f, 0.5f, 1.0f},
                    new Color[]{acidCoreColor, acidBaseColor, GameUtils.getColor(50, 0, 50, 0)}
            );
            g2.setPaint(gradient);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut * 0.6f));
            int rCloud = (int)(200 * p);
            g2.fillOval(defCx - rCloud, defCy - rCloud, rCloud * 2, rCloud * 2);

            // 2. Các hạt Axit sủi bọt (Bubbling Particles) quanh mục tiêu
            java.util.Random rand = new java.util.Random(impactAge + 5151); // Seed động để bong bóng nhảy
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            for (int i = 0; i < 30; i++) {
                int angle = rand.nextInt(360);
                // Phân tán bong bóng, có độ trễ tùy frame
                float distRand = (float) (0.2 + 0.8 * rand.nextDouble());
                int dist = (int)(180 * p * distRand);

                int px = defCx + (int)(Math.cos(Math.toRadians(angle)) * dist);
                int py = defCy + (int)(Math.sin(Math.toRadians(angle)) * dist);

                int size = 5 + rand.nextInt(15);
                // Bong bóng bay lên nhẹ (Cảm giác ga/khí thoát ra lúc ăn mòn)
                py -= impactAge * 2 * distRand;

                // Màu bong bóng xen kẽ
                g2.setColor(i % 3 == 0 ? Color.WHITE : bubbleColor);
                g2.setStroke(new BasicStroke(1.5f));
                // Vẽ viền bong bóng (bán trong suốt)
                g2.drawOval(px, py, size, size);
                // Vẽ lõi bong bóng
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut * 0.3f));
                g2.fillOval(px, py, size, size);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));
            }

            // 3. Hiệu ứng sương mù ăn mòn (Light corrosion smoke)
            if (impactAge > 10) {
                float smokeP = (impactAge - 10) / 30f;
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut * smokeP));
                g2.setColor(GameUtils.getColor(255, 255, 255, 100)); // Màu khói trắng nhẹ

                for(int i = 0; i < 5; i++) {
                    int offsetX = rand.nextInt(80) - 40;
                    int offsetY = rand.nextInt(60) - 30;
                    int sSize = (int)(100 * smokeP);
                    g2.fillOval(defCx + offsetX - sSize/2, defCy + offsetY - sSize/2 - impactAge, sSize, sSize);
                }
            }
        }

        g2.setTransform(oldTx);
        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU POISON POWDER (ID 77) - BỘT ĐỘC ĂN MÒN
    /// =======================================================
    public static void drawPoisonPowder(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int duration = 60;
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Hiệu ứng mờ dần (Fade out) ở 15 frame cuối
        float alpha = 1.0f;
        if (counter > 45) {
            alpha = Math.max(0f, 1.0f - (counter - 45) / 15f);
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Nắn tọa độ giống Sleep Powder
        int offsetX = -15;

        float travelProgress = Math.min(1.0f, counter / 35f);
        float easeOut = 1.0f - (float)Math.pow(1.0f - travelProgress, 3);

        // Tâm của đám mây bào tử
        int cloudCx = atkCx + (int)((defCx + offsetX - atkCx) * easeOut);
        int cloudCy = atkCy + (int)((defCy - atkCy) * easeOut);

        // =========================================================
        // 1. VẼ LỚP SƯƠNG MÙ NỀN (TOXIC MIST)
        // =========================================================
        int cloudSize1 = 40 + (int)(travelProgress * 90);
        int cloudSize2 = 60 + (int)(travelProgress * 110);

        // Lớp mây Tím sậm (Dark Purple) u ám
        g2.setColor(GameUtils.getColor(120, 0, 150, 40));
        g2.fillOval(cloudCx - cloudSize1/2, cloudCy - cloudSize1/2, cloudSize1, cloudSize1);

        g2.setColor(GameUtils.getColor(80, 0, 120, 30));
        g2.fillOval(cloudCx - cloudSize2/2 - 10, cloudCy - cloudSize2/2 - 10, cloudSize2, cloudSize2);

        // Hào quang tím bao trùm kẻ địch khi mây chạm đích
        if (counter > 20 && counter < 55) {
            float auraAlpha = (float)Math.sin((counter - 20) / 35.0 * Math.PI) * 0.4f;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, auraAlpha * alpha));
            g2.setColor(GameUtils.getColor(180, 50, 220)); // Tím rực
            g2.fillOval(defCx + offsetX - 70, defCy - 70, 140, 140);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        }

        // =========================================================
        // 2. VẼ CÁC HẠT BÀO TỬ LẤP LÁNH (CORROSIVE SPORES)
        // =========================================================
        java.util.Random rand = new java.util.Random(77); // Seed ID 77
        int numSpores = 45;

        for (int i = 0; i < numSpores; i++) {
            int delay = rand.nextInt(20);
            int pAge = counter - delay;

            if (pAge > 0) {
                float pProgress = Math.min(1.0f, pAge / 40f);

                int spreadX = (int)((rand.nextInt(120) - 60) * pProgress);
                int spreadY = (int)((rand.nextInt(120) - 60) * pProgress);

                // Độ lượn sóng bay bồng bềnh
                int waveX = (int)(Math.sin(pAge * 0.2 + i) * 20);
                int waveY = (int)(Math.cos(pAge * 0.15 + i) * 15) - (pAge / 2);

                int px = cloudCx + spreadX + waveX;
                int py = cloudCy + spreadY + waveY;

                int size = 3 + rand.nextInt(6);
                float twinkle = (float)Math.abs(Math.sin(pAge * 0.3 + i));

                // Pha 3 màu: Xanh Lục Độc, Tím Magenta, Tím Sậm
                if (i % 3 == 0) g2.setColor(GameUtils.getColor(50, 255, 100, (int)(150 + 100 * twinkle))); // Xanh Lục (Toxic Green)
                else if (i % 3 == 1) g2.setColor(GameUtils.getColor(200, 50, 255, 200)); // Tím sáng
                else g2.setColor(GameUtils.getColor(100, 0, 150, 150)); // Tím sậm

                g2.fillOval(px, py, size, size);

                // Viền Glow nhòe màu Tím
                if (i % 4 == 0) {
                    g2.setColor(GameUtils.getColor(150, 0, 200, 50));
                    g2.fillOval(px - size, py - size, size * 3, size * 3);
                }
            }
        }

        g2.setComposite(oldComposite);
    }

    /// =======================================================
    /// CHIÊU 92: TOXIC (KỊCH ĐỘC)
    /// Tuyệt kỹ gieo rắc mầm bệnh chết chóc.
    /// Giai đoạn 1: Một khối bùn độc tím ngắt bay theo quỹ đạo
    /// vòng cung tấp vào mặt mục tiêu.
    /// Giai đoạn 2: Khối độc nát bét thành vũng lầy dưới chân,
    /// sủi bọt axit và tỏa ra vòng hào quang màu hồng gắt bào mòn.
    /// =======================================================
    public static void drawToxic(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 50;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc thời gian: Ném cục độc (0-20) -> Vỡ tung & Ăn mòn (20-50)
        float throwP = clampProgress(counter, 0, 20);
        float hitP = clampProgress(counter, 20, maxFrames);

        // Bảng màu: Tím chết chóc & Xanh axit
        Color poisonPurple = GameUtils.getColor(110, 0, 150, 230);  // Tím đậm (Lõi)
        Color acidGreen = GameUtils.getColor(170, 255, 50, 200);    // Xanh chuối (Chất nhờn)
        Color deadlyPink = GameUtils.getColor(255, 20, 147, 255);   // Hồng gắt (Sóng bào mòn)

        // =======================================================
        // PHASE 1: NÉM KHỐI BÙN ĐỘC (Frame 0 - 20)
        // =======================================================
        if (throwP > 0 && hitP == 0) {
            // Quỹ đạo Parabol: Bay vòng cung lên cao rồi rớt xuống
            int arcHeight = 80;
            int curX = (int) GameUtils.lerp(atkCx, defCx, throwP);
            int curY = (int) GameUtils.lerp(atkCy, defCy, throwP) - (int)(Math.sin(throwP * Math.PI) * arcHeight);

            // 1. Lõi khối độc bập bùng (Wobble effect)
            int wobble = (int)(Math.sin(counter * 0.8) * 5);
            int size = 30 + wobble;

            g2.setColor(poisonPurple);
            g2.fillOval(curX - size/2, curY - size/2, size, size);

            // 2. Điểm xuyết mảng xanh axit lởm chởm bên trong khối độc
            g2.setColor(acidGreen);
            g2.fillOval(curX - 8, curY - 12, 16, 12);
            g2.fillOval(curX + 2, curY + 2, 10, 10);

            // 3. Vài giọt độc rớt lại phía sau tạo vệt văng (Trail)
            GameUtils.setSeed(92);
            for (int i = 0; i < 4; i++) {
                int dropX = curX - (defCx > atkCx ? 15 : -15) + GameUtils.vfxRandomInt(20) - 10;
                int dropY = curY + GameUtils.vfxRandomInt(20) - 10;
                int dropSize = 4 + GameUtils.vfxRandomInt(6);

                g2.setColor(i % 2 == 0 ? poisonPurple : acidGreen);
                g2.fillOval(dropX, dropY, dropSize, dropSize);
            }
        }

        // =======================================================
        // PHASE 2: BÙN ĐỘC SỤT LỞ VÀ BÀO MÒN (Frame 20 - 50)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(9292);
            int alpha = (int)(255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Vũng lầy kịch độc (Toxic Puddle) loang lổ dưới chân
                int puddleW = (int)(120 * easeOutQuart(hitP));
                int puddleH = (int)(45 * easeOutQuart(hitP));

                g2.setColor(GameUtils.getColor(poisonPurple.getRed(), poisonPurple.getGreen(), poisonPurple.getBlue(), alpha));
                g2.fillOval(defCx - puddleW/2, defCy + 30 - puddleH/2, puddleW, puddleH);

                // Viền vũng lầy lấp lánh xanh axit
                g2.setStroke(GameUtils.getStroke(3f));
                g2.setColor(GameUtils.getColor(acidGreen.getRed(), acidGreen.getGreen(), acidGreen.getBlue(), alpha));
                g2.drawOval(defCx - puddleW/2 + 5, defCy + 30 - puddleH/2 + 5, puddleW - 10, puddleH - 10);

                // 2. Bọt axit sôi sùng sục (Bubbling Acid)
                int numBubbles = 8;
                for (int i = 0; i < numBubbles; i++) {
                    int bx = defCx - 50 + GameUtils.vfxRandomInt(100);
                    // Bọt nổi từ vũng lầy bốc thẳng lên người nạn nhân
                    int by = defCy + 30 - (int)(90 * hitP) + GameUtils.vfxRandomInt(40);

                    int bSize = (int)((8 + GameUtils.vfxRandomInt(10)) * (1.0f - hitP));

                    if (bSize > 0) {
                        g2.setColor(GameUtils.getColor(acidGreen.getRed(), acidGreen.getGreen(), acidGreen.getBlue(), alpha));
                        g2.fillOval(bx - bSize/2, by - bSize/2, bSize, bSize);

                        // Vẽ chấm sáng chói trên bong bóng
                        g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                        g2.fillOval(bx - bSize/4, by - bSize/4, bSize/3, bSize/3);
                    }
                }

                // 3. Giọt độc văng tung tóe (Splatter) lúc mới chạm đất
                for (int i = 0; i < 12; i++) {
                    double angle = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    int dist = (int)((40 + GameUtils.vfxRandomInt(40)) * easeOutQuart(hitP));

                    int dx = defCx + (int)(dist * Math.cos(angle));
                    int dy = defCy + 10 + (int)(dist * Math.sin(angle));

                    int size = (int)((6 + GameUtils.vfxRandomInt(6)) * (1.0f - hitP));

                    if (size > 0) {
                        g2.setColor(GameUtils.getColor(poisonPurple.getRed(), poisonPurple.getGreen(), poisonPurple.getBlue(), alpha));
                        g2.fillOval(dx - size/2, dy - size/2, size, size);
                    }
                }

                // 4. Vòng sóng âm ăn mòn (Deadly Pulse) siết chặt lấy mục tiêu
                int auraR = (int)(90 * easeOutQuart(hitP));
                g2.setStroke(GameUtils.getStroke(15f * (1.0f - hitP)));
                g2.setColor(GameUtils.getColor(deadlyPink.getRed(), deadlyPink.getGreen(), deadlyPink.getBlue(), alpha));
                g2.drawOval(defCx - auraR, defCy - auraR, auraR*2, auraR*2);
            }
        }
    }

    /// =======================================================
    /// 123. SMOG - KHÍ ĐỘC / KHÓI MÙ (HỆ POISON - SPECIAL)
    /// =======================================================
    public static void drawSmog(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Toán học tính tiến độ (0.0 -> 1.0)
        float globalProgress = counter / (float) maxFrames;

        // PHASE 1: Khói bay từ người tung chiêu sang mục tiêu (Nhanh trong 20 frame đầu)
        float travelProgress = Math.min(1.0f, counter / 20f);
        int baseX = (int) (atkCx + (defCx - atkCx) * travelProgress);
        int baseY = (int) (atkCy + (defCy - atkCy) * travelProgress);

        // Vẽ 9 cuộn khói (Puffs) xếp chồng lên nhau tạo thành một đám mây độc lớn
        for (int i = 0; i < 9; i++) {
            // Hiệu ứng bay tản ra xung quanh và trôi nhẹ lên trên (Giống khí nóng bay lên)
            float offsetX = (float) Math.sin(i * 1.5 + counter * 0.15) * 45 * travelProgress;
            float offsetY = (float) Math.cos(i * 2.1 + counter * 0.15) * 45 * travelProgress - (counter * 0.8f);

            int puffX = baseX + (int) offsetX;
            int puffY = baseY + (int) offsetY;

            // Kích thước các cuộn khói phình to ra khi chạm địch
            float sizeFactor = (float) Math.sin(globalProgress * Math.PI);
            int size = (int) (30 + (i * 8) + (70 * sizeFactor));

            // Pha trộn màu sắc: Đan xen giữa Tím Độc (Poison Purple) và Xám Xịt (Dirty Grey)
            Color puffColor;
            if (i % 2 == 0) {
                puffColor = utils.GameUtils.getColor(130, 40, 160, 200); // Tím đậm hệ Độc
            } else {
                puffColor = utils.GameUtils.getColor(100, 110, 100, 200); // Xám xanh xỉn màu
            }

            // Độ mờ nhạt dần ở hai đầu mút của Animation
            float alpha = (float) Math.sin(globalProgress * Math.PI) * 0.85f;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // Vẽ cục khói mềm mại bằng Radial Gradient
            RadialGradientPaint smogPuff = new RadialGradientPaint(
                    new Point(puffX, puffY), size / 2f,
                    new float[]{0.0f, 0.6f, 1.0f},
                    new Color[]{
                            puffColor,
                            GameUtils.getColor(puffColor.getRed(), puffColor.getGreen(), puffColor.getBlue(), 120),
                            GameUtils.getColor(puffColor.getRed(), puffColor.getGreen(), puffColor.getBlue(), 0)
                    }
            );
            g2.setPaint(smogPuff);
            g2.fillOval(puffX - size / 2, puffY - size / 2, size, size);

            // PHASE 2: Khi khói đã bao trùm địch (sau frame 20), nổi lên các bong bóng axit nổ lộp bộp!
            if (counter > 20 && i % 3 == 0) {
                // Bong bóng co bóp
                int bubbleSize = (int) (12 + Math.sin(counter * 0.6 + i) * 8);

                g2.setColor(utils.GameUtils.getColor(150, 255, 50, 200)); // Xanh lục huỳnh quang lấp lánh
                g2.setStroke(new BasicStroke(3));
                g2.drawOval(puffX - bubbleSize / 2, puffY - bubbleSize / 2 - 15, bubbleSize, bubbleSize);

                // Điểm lóe sáng trên bong bóng
                g2.setColor(Color.WHITE);
                g2.fillOval(puffX - bubbleSize / 2 + 3, puffY - bubbleSize / 2 - 12, 4, 4);
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 139. POISON GAS - KHÍ ĐỘC (HỆ POISON - STATUS)
    /// =======================================================
    public static void drawPoisonGas(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Màu Khí độc đặc trưng (Tím sẫm pha Xanh lục huỳnh quang)
        Color toxicGreen = utils.GameUtils.getColor(120, 255, 50, 180);
        Color poisonPurple = utils.GameUtils.getColor(150, 40, 200, 180);

        // Vẽ 12 cụm mây khói (gas clouds) cuồn cuộn trườn tới
        int numClouds = 12;
        for (int i = 0; i < numClouds; i++) {
            // Mỗi đám mây có một tốc độ và thời điểm xuất hiện hơi khác nhau
            int startDelay = i * 2;
            if (counter > startDelay) {
                // Tiến độ của từng cụm mây (0.0 -> 1.0)
                float cloudP = Math.min(1.0f, (counter - startDelay) / 35f);

                // 1. Quỹ đạo: Trườn sát mặt đất rồi bốc lên khi đến gần mục tiêu
                int curX = atkCx + (int)((defCx - atkCx) * cloudP);
                // Rớt nhẹ xuống dưới chân (defCy + 30) rồi mới lướt đi
                int curY = atkCy + (int)((defCy + 30 - atkCy) * Math.pow(cloudP, 0.5));

                // Khi đến gần địch (cloudP > 0.6), khói bắt đầu cuộn ngược lên trên đầu
                if (cloudP > 0.6f) {
                    float riseP = (cloudP - 0.6f) / 0.4f; // Normalize lại từ 0->1 cho đoạn cuối
                    curY -= (int)(riseP * 90); // Bốc lên bao trùm cả người
                }

                // Độ lan tỏa (Dùng hàm Sin để khói lượn lờ qua lại cho tự nhiên)
                int spreadX = (int)(Math.sin(cloudP * Math.PI * 3 + i) * 35);
                curX += spreadX;

                // 2. Kích thước mây to dần khi trườn và nhỏ lại khi tan biến
                int size = 25 + (int)(Math.sin(cloudP * Math.PI) * 65) + (i % 3 * 15);

                // Alpha fade in/out theo hình parabol
                float alpha = (float) Math.sin(cloudP * Math.PI) * 0.85f;
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                // Đan xen màu Tím và Xanh Lục
                Color cloudColor = (i % 2 == 0) ? toxicGreen : poisonPurple;

                // Vẽ cụm chướng khí bằng RadialGradient mềm mại
                RadialGradientPaint gasCloud = new RadialGradientPaint(
                        new Point(curX, curY), Math.max(1, size / 2f),
                        new float[]{0.0f, 0.5f, 1.0f},
                        new Color[]{
                                GameUtils.getColor(cloudColor.getRed(), cloudColor.getGreen(), cloudColor.getBlue(), 200),
                                GameUtils.getColor(cloudColor.getRed(), cloudColor.getGreen(), cloudColor.getBlue(), 100),
                                GameUtils.getColor(cloudColor.getRed(), cloudColor.getGreen(), cloudColor.getBlue(), 0)
                        }
                );
                g2.setPaint(gasCloud);
                g2.fillOval(curX - size / 2, curY - size / 2, size, size);

                // 3. Vài bong bóng độc nổi lên nổ lách tách bên trong làn khói
                if (i % 3 == 0 && cloudP > 0.3f && cloudP < 0.8f) {
                    g2.setColor(toxicGreen);
                    g2.setStroke(new BasicStroke(2));
                    int bubbleSize = 10 + (int)(Math.sin(counter * 0.5 + i) * 6);
                    g2.drawOval(curX - bubbleSize/2 + 10, curY - bubbleSize/2 - 15, bubbleSize, bubbleSize);

                    // Điểm sáng nhỏ xíu trên bong bóng
                    g2.setColor(Color.WHITE);
                    g2.fillOval(curX - bubbleSize/2 + 12, curY - bubbleSize/2 - 13, 3, 3);
                }
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    // =======================================================
    // 151: ACID ARMOR (GIÁP AXIT - HÓA LỎNG & BỌC THÂN)
    // =======================================================
    public static void drawAcidArmor(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int MAX_FRAMES = 80;
        if (counter > MAX_FRAMES) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Tọa độ mặt đất dưới chân kẻ ra đòn
        int groundY = atkCy + 35;

        // =======================================================
        // GIAI ĐOẠN 1: VŨNG AXIT DƯỚI CHÂN (Counter 0 -> 65)
        // =======================================================
        if (counter < 65) {
            // Mở rộng nhanh ở 15 frame đầu, sau đó duy trì
            float puddleProgress = Math.min(1f, counter / 15f);

            // Mờ dần dọn dẹp ở 15 frame cuối
            float alphaPuddle = 1f;
            if (counter > 50) alphaPuddle = 1f - ((counter - 50) / 15f);
            if (alphaPuddle < 0) alphaPuddle = 0;

            // Toán học tạo độ nhấp nhô (Wobble) cho chất lỏng
            int w = (int) (80 * puddleProgress + Math.sin(counter * 0.3) * 12);
            int h = (int) (25 * puddleProgress + Math.cos(counter * 0.3) * 6);

            // Nền vũng axit (Xanh lá độc)
            g2.setColor(GameUtils.getColor(120, 255, 50, (int)(150 * alphaPuddle)));
            g2.fillOval(atkCx - w/2, groundY - h/2, w, h);

            // Viền sáng bóng của chất lỏng
            g2.setColor(GameUtils.getColor(180, 255, 100, (int)(200 * alphaPuddle)));
            g2.setStroke(GameUtils.getStroke(3f));
            g2.drawOval(atkCx - w/2, groundY - h/2, w, h);
        }

        // =======================================================
        // GIAI ĐOẠN 2: BỌT KHÍ SỦI LÊN TỪ VŨNG (Counter 10 -> 70)
        // =======================================================
        if (counter > 10 && counter < 70) {
            int numBubbles = 8;
            for (int i = 0; i < numBubbles; i++) {
                int startFrame = 10 + (i * 5); // Các bọt khí xuất hiện so le nhau
                if (counter < startFrame) continue;

                float bubbleProgress = (counter - startFrame) / 30f; // Sống trong 30 frame
                if (bubbleProgress > 1f) continue;

                // Bọt bay lên theo trục Y và hơi lắc lư theo trục X
                int bY = groundY - (int)(90 * bubbleProgress);
                int bX = atkCx + (int)(Math.sin(bubbleProgress * Math.PI * 2 + i) * 20);

                // Nổ bọt (Pop) ở cuối dòng đời
                float alphaBubble = 1f;
                if (bubbleProgress > 0.7f) {
                    alphaBubble = 1f - ((bubbleProgress - 0.7f) * 3.33f);
                }
                if (alphaBubble < 0) alphaBubble = 0;

                int bSize = 6 + (i % 5) + (int)(bubbleProgress * 10); // Phình to dần khi bay lên

                // Đan xen màu bọt (Tím độc và Xanh huỳnh quang)
                if (i % 2 == 0) {
                    g2.setColor(GameUtils.getColor(150, 50, 200, (int)(180 * alphaBubble))); // Tím
                } else {
                    g2.setColor(GameUtils.getColor(120, 255, 50, (int)(180 * alphaBubble))); // Xanh
                }

                g2.setStroke(GameUtils.getStroke(2f));
                g2.drawOval(bX - bSize/2, bY - bSize/2, bSize, bSize);

                // Điểm lóe sáng trên bọt khí (Gloss)
                g2.setColor(GameUtils.getColor(255, 255, 255, (int)(150 * alphaBubble)));
                g2.fillOval(bX - bSize/4, bY - bSize/4, bSize/3, bSize/3);
            }
        }

        // =======================================================
        // GIAI ĐOẠN 3: MÀNG NHẦY BAO BỌC VÀ HÓA CỨNG (Counter 20 -> 80)
        // =======================================================
        if (counter >= 20) {
            float coatProgress = Math.min(1f, (counter - 20) / 20f); // Màng nhầy dâng lên bọc cơ thể

            float alphaCoat = 1f;
            if (counter > 60) alphaCoat = 1f - ((counter - 60) / 20f);
            if (alphaCoat < 0) alphaCoat = 0;

            // Màng bọc (Capsule) co bóp nhịp nhàng như chất dẻo
            int coatW = (int) (65 * coatProgress + Math.sin(counter * 0.4) * 8);
            int coatH = (int) (80 * coatProgress + Math.cos(counter * 0.4) * 8);

            // Vẽ lớp nhầy bọc xung quanh người
            g2.setColor(GameUtils.getColor(120, 255, 50, (int)(70 * alphaCoat))); // Xanh nhạt mờ
            g2.fillOval(atkCx - coatW/2, atkCy - coatH/2, coatW, coatH);
            g2.setColor(GameUtils.getColor(180, 255, 100, (int)(150 * alphaCoat)));
            g2.setStroke(GameUtils.getStroke(4f));
            g2.drawOval(atkCx - coatW/2, atkCy - coatH/2, coatW, coatH);

            // CÚ CHỚP SÁNG HÓA CỨNG LÀM GIÁP (Harden Flash - Tại frame 45)
            if (counter >= 40 && counter <= 55) {
                float flashScale = 1f - Math.abs(counter - 47.5f) / 7.5f; // Đỉnh sáng ở frame ~47
                if (flashScale > 0) {
                    g2.setColor(GameUtils.getColor(255, 255, 255, (int)(200 * flashScale)));
                    g2.fillOval(atkCx - coatW/2, atkCy - coatH/2, coatW, coatH);

                    // Vẽ tia sáng chớp ra 4 hướng (Giáp đã kích hoạt)
                    g2.setStroke(GameUtils.getStroke(3f));
                    int gleamLen = (int)(40 * flashScale);
                    g2.drawLine(atkCx, atkCy - coatH/2, atkCx, atkCy - coatH/2 - gleamLen);
                    g2.drawLine(atkCx, atkCy + coatH/2, atkCx, atkCy + coatH/2 + gleamLen);
                    g2.drawLine(atkCx - coatW/2, atkCy, atkCx - coatW/2 - gleamLen, atkCy);
                    g2.drawLine(atkCx + coatW/2, atkCy, atkCx + coatW/2 + gleamLen, atkCy);
                }
            }
        }
    }




}
