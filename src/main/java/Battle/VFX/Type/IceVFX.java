package Battle.VFX.Type;

import utils.GameUtils;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;

import static Battle.VFX.VFXHelper.*;

public class IceVFX {
    /// =======================================================
    /// HAZE (114) - SƯƠNG BĂNG TẨY TRẦN (RESET STATS TO 0)
    /// =======================================================
    public static void drawHaze(Graphics2D g2, int centerX, int centerY, int counter) {
        int duration = 80; // Kéo dài 80 frame cho đủ độ bao phủ
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Bảng màu: Trắng Tinh Khiết, Xanh Băng Lơ, Tím Ám Lạnh
        Color iceWhite = Color.WHITE;
        Color iceBlue = GameUtils.getColor(200, 240, 255);
        Color coldPurple = GameUtils.getColor(100, 0, 100, 100); // Tím bán trong suốt tạo cảm giác lạnh lẽo

        // =========================================================
        // GIAI ĐOẠN 1: XOÁY BĂNG TỤ TÂM (Frame 1 -> 35)
        // =========================================================
        if (counter <= 35) {
            float p = counter / 35f; // 0.0 -> 1.0
            float reverseP = 1.0f - p; // 1.0 -> 0.0

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, p));

            java.util.Random rand = new java.util.Random(114);

            // Vẽ 30 lông vũ băng giá xoáy mạnh tụ vào tâm sân
            for (int i = 0; i < 30; i++) {
                double angle = rand.nextDouble() * Math.PI * 2 + (counter * 0.2); // Xoáy nhanh

                // Bán kính xuất phát từ 300px, thu hẹp về tâm
                int maxRadius = 300 + rand.nextInt(100);
                int currentRadius = (int) (maxRadius * reverseP);

                int px = centerX + (int) (Math.cos(angle) * currentRadius);
                int py = centerY + (int) (Math.sin(angle) * currentRadius);

                // Lông vũ băng có hình Oval méo mó
                int width = 10 + rand.nextInt(15);
                int height = 20 + rand.nextInt(25);

                g2.setTransform(oldTx);
                g2.translate(px, py);
                g2.rotate(angle + Math.PI/2); // Quay lông vũ hướng vào tâm

                // Phối màu: Xanh băng lơ và Trắng
                g2.setColor(i % 2 == 0 ? iceBlue : iceWhite);

                // Vẽ lông vũ (Oval có lõi)
                g2.fillOval(-width/2, -height/2, width, height);
                g2.setColor(Color.WHITE);
                g2.fillOval(-width/4, -height/4, width/2, height/2);

                g2.setTransform(oldTx);
            }
        }

        // =========================================================
        // GIAI ĐOẠN 2: BÙNG NỔ SƯƠNG BĂNG PHỦ KÍN SÂN (Frame 30 -> 80)
        // =========================================================
        if (counter >= 30) {
            int cloudAge = counter - 30;
            float p = cloudAge / 50f; // 0.0 -> 1.0
            float fadeOut = Math.max(0, 1.0f - p);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            // 1. Vụ nổ sương băng khổng lồ (Bao phủ toàn màn hình)
            // Lấy bán kính cực lớn (từ tâm sân ra góc màn hình - tầm 800px)
            int rCloud = (int)(800 * Math.sin(p * Math.PI / 2));

            RadialGradientPaint gradient = new RadialGradientPaint(
                    new Point(centerX, centerY), Math.max(1, rCloud),
                    new float[]{0.0f, 0.6f, 0.8f, 1.0f},
                    new Color[]{Color.WHITE, iceBlue, coldPurple, GameUtils.getColor(0, 0, 0, 0)}
            );
            g2.setPaint(gradient);
            g2.fillOval(centerX - rCloud, centerY - rCloud, rCloud * 2, rCloud * 2);

            // 2. Mảnh vụn băng tan & Tuyết rơi (Haze Particles)
            java.util.Random rand = new java.util.Random(114114 + counter); // Seed động cho tuyết rơi
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut * 0.8f));
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(iceBlue);

            for (int i = 0; i < 40; i++) {
                // Phân tán tuyết rơi toàn màn hình
                int startX = rand.nextInt(1000) - 500 + centerX; // Rộng 1000px quanh tâm
                int startY = rand.nextInt(800) - 600 + centerY;  // Bắt đầu từ trên cao

                // Tuyết rơi chầm chậm theo trọng lực
                int fx = startX;
                int fy = startY + (int)(cloudAge * (2 + rand.nextInt(3)));

                // Hạt tuyết hình chữ thập (+) hoặc Oval nhỏ
                if (i % 3 == 0) {
                    // Chữ thập băng
                    int size = 6 + rand.nextInt(8);
                    g2.drawLine(fx - size/2, fy, fx + size/2, fy);
                    g2.drawLine(fx, fy - size/2, fx, fy + size/2);
                } else {
                    // Oval băng
                    int size = 5 + rand.nextInt(10);
                    g2.fillOval(fx, fy, size, size);
                }
            }

            // 3. Hiệu ứng "Mờ Ảo" (Screen Blur/Opacity)
            // Phủ một lớp màu tím lạnh rất mờ lên toàn bộ màn hình để tạo cảm giác không khí bị "lạnh còng"
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut * 0.15f));
            g2.setColor(coldPurple);
            g2.fillRect(centerX - 1000, centerY - 800, 2000, 1600);
        }

        g2.setTransform(oldTx);
        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU 8: ICE PUNCH (CÚ ĐẤM BĂNG GIÁ)
    /// Nắm đấm bọc trong luồng khí lạnh buốt (cyan/trắng) lao tới mục tiêu.
    /// Khi va chạm sẽ tạo ra hiệu ứng đóng băng tức thời, sau đó
    /// vỡ vụn thành các mảnh băng (Ice shards) sắc nhọn bay tứ tung
    /// kèm theo làn sương lạnh mờ ảo.
    /// =======================================================
    public static void drawIcePunch(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 45; // Tốc độ đòn đánh

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // BẢNG MÀU HỆ BĂNG
        Color iceWhite = GameUtils.getColor(240, 255, 255, 240);
        Color iceCyan = GameUtils.getColor(100, 220, 255, 200);
        Color iceBlue = GameUtils.getColor(30, 144, 255, 150);

        float flyP = clampProgress(counter, 0, 15);
        float hitP = clampProgress(counter, 15, maxFrames);

        // =======================================================
        // PHASE 1: NẮM ĐẤM BĂNG GIÁ LAO TỚI (Frame 0 - 15)
        // =======================================================
        if (flyP > 0 && flyP < 1.0f) {
            int curX = (int) GameUtils.lerp(atkCx, defCx, flyP);
            int curY = (int) GameUtils.lerp(atkCy, defCy, flyP);

            // 1. TÍNH TOÁN GÓC XOAY THEO HƯỚNG BAY
            double dx = defCx - atkCx;
            double dy = defCy - atkCy;
            double angle = Math.atan2(dy, dx);

            // 2. Vệt sương lạnh kéo theo sau (Đuôi băng)
            g2.setStroke(GameUtils.getStroke(22f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(iceBlue);
            g2.drawLine(atkCx, atkCy, curX, curY);

            g2.setStroke(GameUtils.getStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(iceCyan);
            g2.drawLine(atkCx, atkCy, curX, curY);

            // 3. VẼ NẮM ĐẤM PROCEDURAL XOAY THEO HƯỚNG BAY
            AffineTransform oldTransform = g2.getTransform();
            g2.translate(curX, curY);
            g2.rotate(angle);

            // Định hình cú đấm
            Path2D.Double fistPath = new Path2D.Double();
            fistPath.moveTo(-25, -15);
            fistPath.lineTo(-25, 15);
            fistPath.curveTo(-15, 20, 5, 20, 15, 15);
            fistPath.curveTo(25, 10, 28, 5, 28, 0);
            fistPath.curveTo(28, -5, 25, -10, 15, -15);
            fistPath.curveTo(5, -20, -15, -20, -25, -15);
            fistPath.closePath();

            // Tô màu gradient lạnh buốt cho nắm đấm
            RadialGradientPaint fistIcePaint = new RadialGradientPaint(
                    new Point2D.Double(10, 0), 35,
                    new float[]{0.0f, 0.4f, 1.0f},
                    new Color[]{Color.WHITE, iceWhite, iceCyan}
            );
            g2.setPaint(fistIcePaint);
            g2.fill(fistPath);

            // Viền sắc lạnh bọc ngoài nắm đấm
            g2.setColor(GameUtils.getColor(200, 255, 255, 200));
            g2.setStroke(GameUtils.getStroke(2.5f));
            g2.draw(fistPath);

            g2.setTransform(oldTransform);
        }

        // =======================================================
        // PHASE 2: VA CHẠM ĐÓNG BĂNG & VỠ VỤN (Frame 15 - 45)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(888); // Khóa quỹ đạo văng của mảnh băng

            int alpha = (int) (255 * (1.0f - hitP));
            if (alpha > 0) {
                // 1. Quả cầu năng lượng đóng băng bung ra
                int burstR = (int) (60 * easeOutQuart(hitP));
                RadialGradientPaint frostBlast = new RadialGradientPaint(
                        new Point(defCx, defCy), burstR + 10,
                        new float[]{0.0f, 0.5f, 1.0f},
                        new Color[]{
                                GameUtils.getColor(255, 255, 255, alpha),
                                GameUtils.getColor(150, 230, 255, alpha),
                                GameUtils.getColor(50, 150, 255, 0)
                        }
                );
                g2.setPaint(frostBlast);
                g2.fillOval(defCx - burstR, defCy - burstR, burstR * 2, burstR * 2);

                // 2. Sương giá tỏa ra xung quanh (Frost mist)
                int mistR = (int) (90 * easeOutQuart(hitP));
                g2.setColor(GameUtils.getColor(200, 240, 255, alpha / 2));
                g2.fillOval(defCx - mistR, defCy - mistR, mistR * 2, mistR * 2);

                // 3. Mảnh băng (Ice Shards) vỡ vụn bắn ra
                int numShards = 12;
                for (int i = 0; i < numShards; i++) {
                    double angle = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    double speed = 6 + GameUtils.vfxRandomInt(8);

                    // Khoảng cách mảnh băng bay xa dần
                    double dist = speed * (counter - 15) * easeOutQuart(hitP);

                    int shardX = (int) (defCx + dist * Math.cos(angle));
                    int shardY = (int) (defCy + dist * Math.sin(angle));

                    // Xoay từng mảnh băng nhỏ khi nó bay đi
                    AffineTransform oldTx = g2.getTransform();
                    g2.translate(shardX, shardY);
                    g2.rotate(counter * 0.2 + i); // Xoay tự do

                    // Vẽ mảnh băng hình thoi (Diamond shape)
                    int shardSize = (int) (8 * (1.0f - hitP)); // Mảnh vỡ nhỏ dần rồi biến mất
                    if (shardSize > 0) {
                        Polygon diamond = new Polygon();
                        diamond.addPoint(0, -shardSize);
                        diamond.addPoint(shardSize / 2, 0);
                        diamond.addPoint(0, shardSize * 2); // Kéo dài đuôi hình thoi tạo độ sắc nhọn
                        diamond.addPoint(-shardSize / 2, 0);

                        g2.setColor(iceWhite);
                        g2.fill(diamond);
                        g2.setColor(iceCyan);
                        g2.setStroke(GameUtils.getStroke(1f));
                        g2.draw(diamond);
                    }

                    g2.setTransform(oldTx);
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 54: MIST (SƯƠNG MÙ)
    /// Tự buff bảo vệ bản thân khỏi việc bị giảm chỉ số.
    /// Kỹ xảo tạo ra những cụm sương mù (Fog Clouds) màu trắng
    /// và xanh nhạt (Ice Blue) dâng lên cuồn cuộn từ dưới chân,
    /// bao bọc lấy Pokémon, kèm theo các tinh thể băng lấp lánh.
    /// =======================================================
    public static void drawMist(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int maxFrames = 60; // Kéo dài một chút để sương mù cuộn lên mượt mà
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float progress = clampProgress(counter, 0, maxFrames);

        // Hiệu ứng Fade In - Fade Out (Dùng hàm sin để sương đậm nhất ở giữa chu kỳ)
        float alphaMult = (float) Math.sin(progress * Math.PI);

        // =======================================================
        // 1. VẼ CÁC CỤM SƯƠNG MÙ CUỒN CUỘN LÊN CAO
        // =======================================================
        GameUtils.setSeed(54); // Khóa seed để các cụm mây sinh ra cố định
        int numClouds = 12; // Số lượng cụm mây

        for (int i = 0; i < numClouds; i++) {
            // Tọa độ ngẫu nhiên dạt xung quanh chân Pokémon
            int offsetX = -80 + GameUtils.vfxRandomInt(160);
            int offsetY = -20 + GameUtils.vfxRandomInt(60);

            // Chuyển động lơ lửng:
            // Sương trôi dạt nhẹ sang 2 bên (sin) và từ từ bốc lên cao (trừ đi trục Y)
            float driftX = (float) (Math.sin(progress * 3 + i) * 20);
            float driftY = -60 * progress - (GameUtils.vfxRandomInt(40) * progress);

            int cx = atkCx + offsetX + (int)driftX;
            int cy = atkCy + 30 + offsetY + (int)driftY; // Bắt đầu dâng từ dưới chân lên

            // Cụm sương giãn nở to dần theo thời gian
            int radius = 40 + GameUtils.vfxRandomInt(30) + (int)(30 * progress);

            // Đổ màu sương mù (Tâm trắng mờ, rìa lam nhạt trong suốt)
            Color mistCenter = GameUtils.getColor(255, 255, 255, (int)(180 * alphaMult));
            Color mistEdge = GameUtils.getColor(200, 240, 255, 0);

            // Dùng RadialGradient để tạo độ mềm mại (Soft edge) cho mây khói, không có viền cứng
            RadialGradientPaint fogPaint = new RadialGradientPaint(
                    new Point(cx, cy), radius,
                    new float[]{0.0f, 1.0f},
                    new Color[]{mistCenter, mistEdge}
            );

            g2.setPaint(fogPaint);
            g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
        }

        // =======================================================
        // 2. VẼ TINH THỂ BĂNG (ICE SPARKLES) LẤP LÁNH TRONG SƯƠNG
        // =======================================================
        GameUtils.setSeed(5454);
        int numSparkles = 10;
        for (int i = 0; i < numSparkles; i++) {
            // Tinh thể sinh ngẫu nhiên trong vùng sương
            int sx = atkCx - 70 + GameUtils.vfxRandomInt(140);
            // Bay lơ lửng bốc lên theo sương
            int sy = atkCy + 20 - (int)(80 * progress) + GameUtils.vfxRandomInt(100);

            // Hiệu ứng chớp nháy (Blink) dựa vào counter và i
            if ((counter + i) % 8 < 4) {
                g2.setColor(GameUtils.getColor(255, 255, 255, (int)(255 * alphaMult)));

                // Vẽ ngôi sao 4 cánh nhỏ li ti (Bằng 2 đoạn thẳng chéo nhau)
                g2.setStroke(GameUtils.getStroke(1.5f));
                g2.drawLine(sx - 3, sy, sx + 3, sy);
                g2.drawLine(sx, sy - 3, sx, sy + 3);
            }
        }
    }

    /// =======================================================
    /// CHIÊU 58: ICE BEAM (TIA SÁNG BĂNG GIÁ)
    /// Phóng ra một luồng tia laser trắng buốt, được bao bọc bởi
    /// 2 dải năng lượng băng giá xoắn ốc (Double Helix/DNA) bay
    /// với tốc độ cực nhanh. Khi chạm mục tiêu, luồng hàn khí
    /// ngưng tụ thành một khối pha lê băng và lập tức nổ vỡ vụn
    /// thành các mảnh sắc lẹm văng tứ tung.
    /// =======================================================
    public static void drawIceBeam(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 45;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc thời gian: Bắn tia sáng (0-20) -> Nổ pha lê băng (15-45)
        float beamP = clampProgress(counter, 0, 20);
        float hitP = clampProgress(counter, 15, maxFrames);

        // Bảng màu hệ Băng (Ice Type)
        Color iceCore = GameUtils.getColor(255, 255, 255, 255);       // Trắng buốt
        Color iceAura = GameUtils.getColor(120, 220, 255, 220);       // Xanh dương nhạt (Cyan)
        Color iceDeep = GameUtils.getColor(50, 150, 255, 200);        // Xanh lam đậm
        Color iceFade = GameUtils.getColor(180, 240, 255, 100);       // Sương giá mờ

        double totalDist = Math.hypot(defCx - atkCx, defCy - atkCy);
        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);

        // =======================================================
        // PHASE 1: TIA SÁNG XOẮN ỐC (DOUBLE HELIX BEAM) (Frame 0 - 20)
        // =======================================================
        if (beamP > 0 && beamP <= 1.0f) {
            // Chiều dài tia sáng lao tới đích
            int currentDist = (int) (totalDist * easeOutQuart(beamP));

            // Fade out tia sáng khi bắt đầu nổ
            int beamAlpha = 255;
            if (hitP > 0 && hitP < 0.5f) {
                beamAlpha = (int)(255 * (1.0f - hitP / 0.5f));
            } else if (hitP >= 0.5f) {
                beamAlpha = 0;
            }

            if (beamAlpha > 0) {
                AffineTransform oldTx = g2.getTransform();
                g2.translate(atkCx, atkCy);
                g2.rotate(angle);

                Color currentCore = GameUtils.getColor(255, 255, 255, beamAlpha);
                Color currentAura = GameUtils.getColor(120, 220, 255, (beamAlpha * 220 / 255));
                Color currentDeep = GameUtils.getColor(50, 150, 255, (beamAlpha * 200 / 255));

                // 1. Lõi tia sáng bắn thẳng (Core Laser)
                g2.setStroke(GameUtils.getStroke(12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(currentAura);
                g2.drawLine(0, 0, currentDist, 0);

                g2.setStroke(GameUtils.getStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(currentCore);
                g2.drawLine(0, 0, currentDist, 0);

                // 2. Hai dải băng xoắn ốc (Sine Waves / DNA style) bọc quanh lõi
                Path2D.Double spiral1 = new Path2D.Double();
                Path2D.Double spiral2 = new Path2D.Double();

                boolean first = true;
                // Bước nhảy 10px để vẽ đường cong mượt mà
                for (int x = 0; x <= currentDist; x += 10) {
                    // Sóng dao động với biên độ 25px, di chuyển lùi về sau (counter * 0.8) tạo cảm giác cuộn tới trước
                    double y1 = Math.sin(x * 0.05 - counter * 0.8) * 25;
                    // Sóng 2 ngược pha với sóng 1 (cộng thêm PI)
                    double y2 = Math.sin(x * 0.05 - counter * 0.8 + Math.PI) * 25;

                    if (first) {
                        spiral1.moveTo(x, y1);
                        spiral2.moveTo(x, y2);
                        first = false;
                    } else {
                        spiral1.lineTo(x, y1);
                        spiral2.lineTo(x, y2);
                    }
                }

                // Vẽ dải xoắn ốc
                g2.setStroke(GameUtils.getStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(currentDeep);
                g2.draw(spiral1);
                g2.draw(spiral2);

                // Điểm sáng lóe lên ở đầu tia
                g2.setColor(currentCore);
                g2.fillOval(currentDist - 10, -10, 20, 20);
                g2.setColor(currentAura);
                g2.fillOval(currentDist - 20, -20, 40, 40);

                g2.setTransform(oldTx);
            }
        }

        // =======================================================
        // PHASE 2: BÓNG BĂNG NỔ TUNG & MẢNH VỠ (Frame 15 - 45)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(58);
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Quầng sương giá lan tỏa (Freeze Nova)
                int novaR = (int)(160 * easeOutQuart(hitP));
                g2.setStroke(GameUtils.getStroke(15f * (1.0f - hitP)));
                g2.setColor(GameUtils.getColor(180, 240, 255, alpha));
                g2.drawOval(defCx - novaR/2, defCy - novaR/2, novaR, novaR);

                // Sương mờ bên trong
                int fogR = (int)(100 * easeOutQuart(hitP));
                g2.setColor(GameUtils.getColor(120, 220, 255, alpha / 2));
                g2.fillOval(defCx - fogR/2, defCy - fogR/2, fogR, fogR);

                // 2. Khối pha lê băng khổng lồ vỡ tung (Ice Crystal Shatter)
                // Pha lê to nhất nở ra trong vài frame đầu rồi vỡ
                if (hitP < 0.4f) {
                    float crystalScale = hitP / 0.4f;
                    int cSize = (int)(80 * easeOutBack(crystalScale));

                    Path2D.Double crystal = new Path2D.Double();
                    crystal.moveTo(defCx, defCy - cSize); // Đỉnh
                    crystal.lineTo(defCx + cSize*0.6, defCy); // Cạnh phải
                    crystal.lineTo(defCx, defCy + cSize); // Đáy
                    crystal.lineTo(defCx - cSize*0.6, defCy); // Cạnh trái
                    crystal.closePath();

                    g2.setColor(GameUtils.getColor(200, 250, 255, 200));
                    g2.fill(crystal);
                    g2.setStroke(GameUtils.getStroke(3f));
                    g2.setColor(iceCore);
                    g2.draw(crystal);
                }

                // 3. Các mảnh vụn pha lê bay tứ tung (Ice Shards)
                int numShards = 12;
                for (int i = 0; i < numShards; i++) {
                    double shardAngle = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    int dist = (int) ((30 + GameUtils.vfxRandomInt(80)) * easeOutQuart(hitP));

                    int sx = defCx + (int) (dist * Math.cos(shardAngle));
                    int sy = defCy + (int) (dist * Math.sin(shardAngle));

                    // Vẽ các hình thoi nhỏ (Mini diamonds) xoay tít văng ra
                    AffineTransform oldTx = g2.getTransform();
                    g2.translate(sx, sy);
                    g2.rotate(shardAngle + counter * 0.5); // Xoay vòng lộn xộn khi văng

                    int shardW = (int)((8 + GameUtils.vfxRandomInt(10)) * (1.0f - hitP));
                    int shardH = (int)((15 + GameUtils.vfxRandomInt(15)) * (1.0f - hitP));

                    if (shardW > 0 && shardH > 0) {
                        Path2D.Double shard = new Path2D.Double();
                        shard.moveTo(0, (double) -shardH /2);
                        shard.lineTo((double) shardW /2, 0);
                        shard.lineTo(0, shardH/2);
                        shard.lineTo((double) -shardW /2, 0);
                        shard.closePath();

                        g2.setColor(i % 2 == 0 ? iceCore : iceAura);
                        g2.fill(shard);
                        g2.setStroke(GameUtils.getStroke(1.5f));
                        g2.setColor(iceDeep);
                        g2.draw(shard);
                    }
                    g2.setTransform(oldTx);
                }

                // 4. Các luồng khói hàn khí bốc lên (Cold Mist Trails)
                for (int i = 0; i < 5; i++) {
                    int mistX = defCx - 40 + GameUtils.vfxRandomInt(80);
                    int mistY = defCy - 20 + GameUtils.vfxRandomInt(40) - (int)(60 * hitP); // Bốc lên cao
                    int mistSize = (int)((20 + GameUtils.vfxRandomInt(30)) * (1.0f - hitP));

                    if (mistSize > 0) {
                        g2.setColor(GameUtils.getColor(220, 245, 255, alpha/2));
                        g2.fillOval(mistX - mistSize/2, mistY - mistSize/2, mistSize, mistSize);
                    }
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 59: BLIZZARD (BÃO TUYẾT) - [ĐÃ FIX TỌA ĐỘ Y LÊN TRÊN]
    /// Cơn cuồng phong được nắn tọa độ để bốc cao lên trời,
    /// không còn bị kéo tuột xuống đất hay lệch khỏi sân đấu.
    /// =======================================================
    public static void drawBlizzard(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 65; // Cơn bão kéo dài để thể hiện sức tàn phá
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc thời gian: Bão kéo tới (0-15) -> Giật liên hồi -> Bão tan (50-65)
        float introP = clampProgress(counter, 0, 15);
        float outroP = clampProgress(counter, 50, maxFrames);
        float activeAlphaF = introP - outroP; // Lên 1.0 rồi tuột về 0.0

        int alpha = (int)(255 * activeAlphaF);
        if (alpha <= 0) return;

        // Bảng màu hệ Băng
        Color snowWhite = GameUtils.getColor(255, 255, 255, alpha);
        Color iceCyan = GameUtils.getColor(150, 240, 255, alpha);
        Color frostBlue = GameUtils.getColor(50, 150, 255, alpha / 2);

        // Hướng bão thổi: 1 (Từ trái sang phải) hoặc -1 (Từ phải sang trái)
        int dir = (defCx >= atkCx) ? 1 : -1;

        // =======================================================
        // 1. FROST OVERLAY (Bao phủ màn hình bằng sương giá)
        // =======================================================
        g2.setColor(GameUtils.getColor(180, 230, 255, alpha / 4));
        g2.fillRect(-1000, -1000, 3000, 3000); // Làm lạnh toàn bộ không gian trận đấu

        // =======================================================
        // 2. GALE WINDS (Gió giật cuồng phong xé không khí)
        // =======================================================
        GameUtils.setSeed(59);
        g2.setStroke(GameUtils.getStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int stormWidth = 1200; // Độ rộng của luồng lốc

        for (int i = 0; i < 25; i++) {
            // [CẬP NHẬT] Nắn dải Y dời lên trên:
            // -100px từ Gốc Y -> Dải random [-400, 199] (Thiên về số âm = lên trên)
            int yOff = -400 + GameUtils.vfxRandomInt(600); // Nắn bão bay bốc lên cao
            int speed = 40 + GameUtils.vfxRandomInt(50);
            int length = 150 + GameUtils.vfxRandomInt(250);
            int startOffset = GameUtils.vfxRandomInt(stormWidth);

            // Thuật toán Loop vô tận
            int travel = (speed * counter + startOffset) % stormWidth;
            int curX = (atkCx - dir * 300) + (dir * travel);
            int curY = atkCy - 100 + yOff; // [CẬP NHẬT] Dời Gốc Y lên 100px

            // Đan xen màu trắng và xanh lam cho gió
            g2.setColor(i % 3 == 0 ? snowWhite : frostBlue);

            // Vẽ vệt gió song song mặt đất
            g2.drawLine(curX, curY, curX - (dir * length), curY);
        }

        // =======================================================
        // 3. ICE CHUNKS & SNOWFLAKES (Đá tảng và bão tuyết lốc lượn)
        // =======================================================
        GameUtils.setSeed(5959); // Seed riêng cho hạt vật lý
        for (int i = 0; i < 40; i++) {
            // [CẬP NHẬT] Nắn dải Y dời lên trên:
            // Dải random [-300, 199]
            int yOff = -300 + GameUtils.vfxRandomInt(500); // Nắn tuyết rơi bốc lên
            int speed = 25 + GameUtils.vfxRandomInt(40);
            int startOffset = GameUtils.vfxRandomInt(stormWidth);

            int travel = (speed * counter + startOffset) % stormWidth;
            int curX = (atkCx - dir * 300) + (dir * travel);

            // Hàm Sin giúp các hạt tuyết lượn lờ dập dềnh
            int curY = atkCy - 100 + yOff + (int)(Math.sin(counter * 0.3 + i) * 40); // [CẬP NHẬT] Dời Gốc Y lên 100px

            int size = 10 + GameUtils.vfxRandomInt(25);

            AffineTransform oldTx = g2.getTransform();
            g2.translate(curX, curY);
            // Hạt văng lộn nhào
            g2.rotate(counter * 0.4 * (i % 2 == 0 ? 1 : -1));

            if (i % 4 == 0) {
                // Khối băng sắc lẹm (Ice Chunk - Hình thoi/Kim cương)
                Path2D.Double chunk = new Path2D.Double();
                chunk.moveTo(0, -size);
                chunk.lineTo(size/1.5, 0);
                chunk.lineTo(0, size);
                chunk.lineTo(-size/1.5, 0);
                chunk.closePath();

                g2.setColor(iceCyan);
                g2.fill(chunk);
                g2.setStroke(GameUtils.getStroke(2f));
                g2.setColor(snowWhite);
                g2.draw(chunk);
            } else {
                // Bông tuyết mù mịt (Snowballs)
                g2.setColor(snowWhite);
                g2.fillOval(-size/2, -size/2, size, size);
            }
            g2.setTransform(oldTx);
        }

        // =======================================================
        // 4. FREEZING VORTEX TẠI MỤC TIÊU (Lốc băng bao vây kẻ địch)
        // =======================================================
        if (activeAlphaF > 0.3f) {
            float vortexP = (activeAlphaF - 0.3f) / 0.7f; // Scale theo độ đậm của bão
            int vortexAlpha = (int)(255 * vortexP);

            int swirlR = 150;
            AffineTransform oldTx = g2.getTransform();
            // Lốc xoáy vẫn bao quanh người địch
            g2.translate(defCx, defCy);

            // Xoay tít mù quanh mục tiêu
            g2.rotate(counter * 0.5);

            g2.setStroke(GameUtils.getStroke(15f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(200, 240, 255, vortexAlpha));
            // Vẽ 2 vòng lốc cuộn quanh người mục tiêu
            g2.drawArc(-swirlR/2, -swirlR/2, swirlR, swirlR, 0, 180);
            g2.setStroke(GameUtils.getStroke(8f));
            g2.setColor(GameUtils.getColor(255, 255, 255, vortexAlpha));
            g2.drawArc(-swirlR/2 + 10, -swirlR/2 + 10, swirlR - 20, swirlR - 20, 180, 180);

            g2.setTransform(oldTx);
        }
    }

    /// =======================================================
    /// CHIÊU 62: AURORA BEAM (TIA SÁNG CỰC QUANG)
    /// Phóng ra một chùm tia sáng tuyệt đẹp mang hình dáng của
    /// Bắc Cực Quang. Gồm nhiều dải ruy-băng ánh sáng lượn sóng
    /// đan xen (Cyan, Magenta, Green, Yellow) bay về phía mục tiêu.
    /// Va chạm nổ tung thành một quầng sáng đa sắc lấp lánh băng giá.
    /// =======================================================
    public static void drawAuroraBeam(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 50; // Kéo dài để thưởng thức vẻ đẹp của cực quang
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float beamP = clampProgress(counter, 0, 25);
        float hitP = clampProgress(counter, 25, maxFrames);

        // Bảng màu Đa sắc Cực Quang (Aurora Colors) - Độ mờ 180 để khi đè lên nhau tạo hiệu ứng phát sáng
        Color aCyan   = GameUtils.getColor(0, 255, 255, 180);
        Color aPink   = GameUtils.getColor(255, 100, 255, 180);
        Color aGreen  = GameUtils.getColor(100, 255, 150, 180);
        Color aYellow = GameUtils.getColor(255, 255, 100, 180);
        Color aWhite  = GameUtils.getColor(255, 255, 255, 255);

        Color[] auroraColors = {aCyan, aPink, aGreen, aYellow};

        double totalDist = Math.hypot(defCx - atkCx, defCy - atkCy);
        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);

        // =======================================================
        // PHASE 1: DẢI LỤA CỰC QUANG BAY TỚI (Frame 0 - 25)
        // =======================================================
        if (beamP > 0 && beamP <= 1.0f) {
            int currentDist = (int) (totalDist * easeOutQuart(beamP));

            // Fade out dải sáng khi đã chạm đích và bắt đầu nổ
            int beamAlpha = 255;
            if (hitP > 0) {
                beamAlpha = (int)(255 * (1.0f - hitP * 2)); // Biến mất nhanh trong nửa đầu phase nổ
                if (beamAlpha < 0) beamAlpha = 0;
            }

            if (beamAlpha > 0) {
                AffineTransform oldTx = g2.getTransform();
                g2.translate(atkCx, atkCy);
                g2.rotate(angle);

                // Dùng Composite để màu sắc trộn vào nhau sáng rực rỡ hơn
                Composite oldComp = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, beamAlpha / 255f));

                // Lõi sáng trắng mờ dẫn đường
                g2.setStroke(GameUtils.getStroke(20f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(255, 255, 255, 80));
                g2.drawLine(0, 0, currentDist, 0);

                // Vẽ 4 dải ruy-băng ánh sáng lượn sóng (Aurora Ribbons)
                int numRibbons = 4;
                for (int r = 0; r < numRibbons; r++) {
                    Path2D.Double ribbon = new Path2D.Double();
                    boolean first = true;

                    // Tần số (nhịp sóng) và biên độ (độ rộng) khác nhau cho từng dải
                    double freq = 0.02 + (r * 0.005);
                    double amp = 20 + (r * 10);
                    // Độ lệch pha để các dải uốn lượn đan chéo nhau liên tục
                    double phase = (counter * 0.5) + (r * Math.PI / 2);

                    // Vẽ từng đoạn nhỏ để tạo thành đường cong mượt mà
                    for (int x = 0; x <= currentDist; x += 15) {
                        // Tính toán độ uốn lượn bằng hàm Sin
                        double y = Math.sin(x * freq - phase) * amp;

                        // Càng bay xa, dải lụa càng phình to ra (Cone effect)
                        double expand = 1.0 + (x / totalDist);
                        y *= expand;

                        if (first) {
                            ribbon.moveTo(x, y);
                            first = false;
                        } else {
                            ribbon.lineTo(x, y);
                        }
                    }

                    // Độ dày của dải sáng
                    g2.setStroke(GameUtils.getStroke(8f + r*2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(auroraColors[r % auroraColors.length]);
                    g2.draw(ribbon);
                }

                g2.setComposite(oldComp);
                g2.setTransform(oldTx);
            }
        }

        // =======================================================
        // PHASE 2: VA CHẠM ĐA SẮC TẠI ĐÍCH (Frame 25 - 50)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(62);
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Quầng sáng cầu vồng nở rộ (Rainbow Nova)
                int blastR = (int)(180 * easeOutQuart(hitP));

                // Vẽ nhiều vòng tròn lồng vào nhau, mỗi vòng 1 màu Cực Quang
                for (int i = 0; i < auroraColors.length; i++) {
                    int rScale = blastR - (i * 20); // Vòng trong nhỏ hơn vòng ngoài
                    if (rScale > 0) {
                        Color c = auroraColors[i];
                        g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha / 2));
                        g2.fillOval(defCx - rScale/2, defCy - rScale/2, rScale, rScale);

                        g2.setStroke(GameUtils.getStroke(4f * (1.0f - hitP)));
                        g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha));
                        g2.drawOval(defCx - rScale/2, defCy - rScale/2, rScale, rScale);
                    }
                }

                // 2. Lõi nổ trắng lóa
                int coreR = (int)(60 * easeOutBack(hitP));
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                g2.fillOval(defCx - coreR/2, defCy - coreR/2, coreR, coreR);

                // 3. Tinh thể băng và tia sáng đa sắc văng tung tóe
                int numSparks = 20;
                g2.setStroke(GameUtils.getStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for(int i = 0; i < numSparks; i++) {
                    double sa = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    int dist = (int)((50 + GameUtils.vfxRandomInt(80)) * easeOutQuart(hitP));

                    int sx = defCx + (int)(dist * Math.cos(sa));
                    int sy = defCy + (int)(dist * Math.sin(sa));

                    int len = 15 + GameUtils.vfxRandomInt(25);
                    int ex = sx + (int)(len * Math.cos(sa));
                    int ey = sy + (int)(len * Math.sin(sa));

                    // Lấy ngẫu nhiên màu từ mảng màu Cực Quang
                    Color sparkBase = auroraColors[i % auroraColors.length];
                    // Mix thêm chút trắng chói
                    Color sparkColor = (i % 3 == 0) ? aWhite : sparkBase;

                    g2.setColor(new Color(sparkColor.getRed(), sparkColor.getGreen(), sparkColor.getBlue(), alpha));
                    g2.drawLine(sx, sy, ex, ey);
                }
            }
        }
    }




}
