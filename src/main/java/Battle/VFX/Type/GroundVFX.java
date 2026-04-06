package Battle.VFX.Type;

import Pokemon.Pokemon;
import utils.GameUtils;

import java.awt.*;
import java.awt.geom.AffineTransform;

import static Battle.VFX.VFXHelper.*;

public class GroundVFX {
    /// =======================================================
    /// EARTHQUAKE (89) - ĐỘNG ĐẤT KINH HOÀNG
    /// =======================================================
    public static void drawEarthquake(Graphics2D g2, int counter) {
        int duration = 90; // Chiêu này kéo dài lâu hơn Magnitude để xả hết uy lực
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Tâm chấn nằm ở giữa chiến trường
        int cx = 470;
        int cy = 450;

        // Dùng seed cố định để các vết nứt không bị giật lag qua từng frame
        java.util.Random rand = new java.util.Random(8989);

        // =========================================================
        // 1. SÓNG BỤI TỎA RA TỪ TÂM CHẤN (DUST SHOCKWAVES)
        // =========================================================
        for (int i = 0; i < 6; i++) {
            int waveAge = counter - (i * 12);
            if (waveAge > 0 && waveAge < 50) {
                float p = waveAge / 50f;
                // Sóng lan tỏa hình elip dẹt ra hai bên màn hình
                int rx = (int) (600 * Math.sin(p * Math.PI / 2));
                int ry = (int) (180 * Math.sin(p * Math.PI / 2));

                float alpha = 1.0f - p;
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.8f));
                g2.setStroke(new BasicStroke(20 * (1f - p))); // Bụi cuộn dày
                g2.setColor(GameUtils.getColor(160, 130, 90)); // Màu cát bụi mù mịt
                g2.drawOval(cx - rx, cy - ry + 50, rx * 2, ry * 2);
            }
        }

        // =========================================================
        // 2. NỨT TOÁC ĐỊA TẦNG VÀ DUNG NHAM TRÀO LÊN (MAGMA CRACKS)
        // =========================================================
        // Bắt đầu mờ dần ở những frame cuối để dọn dẹp màn hình
        float crackAlpha = Math.max(0f, 1f - ((counter - 65) / 25f));
        if (crackAlpha > 1f) crackAlpha = 1f;
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, crackAlpha));

        if (counter > 10) {
            for (int i = 0; i < 10; i++) { // Vẽ 10 mảng đứt gãy
                int angle = rand.nextInt(360);
                int crackLength = 150 + rand.nextInt(250);
                int startX = cx + rand.nextInt(300) - 150;
                int startY = cy + rand.nextInt(120) - 60;

                int curX = startX;
                int curY = startY;

                for (int seg = 0; seg < 5; seg++) {
                    int nextX = curX + (int)(Math.cos(Math.toRadians(angle)) * (crackLength/5)) + (rand.nextInt(50)-25);
                    int nextY = curY + (int)(Math.sin(Math.toRadians(angle)) * (crackLength/10)) + (rand.nextInt(20)-10);

                    // Hé lộ từng đoạn nứt theo thời gian (lan dần ra)
                    if (counter > 10 + (seg * 4)) {
                        // Lớp 1: Rãnh nứt màu đen sâu thẳm
                        g2.setStroke(new BasicStroke(12 + (5 - seg), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g2.setColor(GameUtils.getColor(20, 10, 0));
                        g2.drawLine(curX, curY, nextX, nextY);

                        // Lớp 2: Dung nham đỏ cam trào lên
                        g2.setStroke(new BasicStroke(6 + (5 - seg) / 2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g2.setColor(GameUtils.getColor(255, 80, 0));
                        g2.drawLine(curX, curY, nextX, nextY);

                        // Lớp 3: Lõi dung nham vàng rực chói lóa
                        g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g2.setColor(GameUtils.getColor(255, 200, 50));
                        g2.drawLine(curX, curY, nextX, nextY);
                    }
                    curX = nextX;
                    curY = nextY;
                    angle += rand.nextInt(80) - 40; // Rẽ nhánh zig-zag
                }
            }
        }

        // =========================================================
        // 3. NHỮNG TẢNG ĐÁ KHỔNG LỒ BỊ HẤT TUNG (MASSIVE BOULDERS)
        // =========================================================
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));

        for (int i = 0; i < 30; i++) { // Số lượng đá văng nhiều gấp đôi Magnitude
            int delay = rand.nextInt(40);
            int age = counter - delay;

            if (age > 0) {
                float p = age / 45f; // Thời gian bay trên không trung
                if (p < 1.0f) {
                    int startX = cx + rand.nextInt(700) - 350; // Trải rộng khắp sàn
                    int startY = cy + 100 + rand.nextInt(150) - 75;
                    int height = 120 + rand.nextInt(200); // Bay cực cao

                    // Lệch hướng xíu xiu
                    int rockX = startX + (rand.nextInt(80) - 40) * age / 25;
                    // Chuyển động Parabol (Vọt lên rồi rớt xuống)
                    int rockY = startY - (int)(Math.sin(p * Math.PI) * height);

                    g2.setTransform(oldTx);
                    g2.translate(rockX, rockY);
                    g2.rotate(age * (0.05 + rand.nextDouble() * 0.15));

                    int shade = 50 + rand.nextInt(60); // Đá ngầm màu tối
                    g2.setColor(GameUtils.getColor(shade, shade - 15, shade - 30));
                    int size = 20 + rand.nextInt(35); // Đá cục siêu to khổng lồ

                    // Vẽ đa giác bất quy tắc để tạo cảm giác đá nhọn hoắt
                    int[] xPoints = {-size/2,  size/2,  size/3, -size/3};
                    int[] yPoints = {-size/2, -size/3,  size/2,  size/2};
                    g2.fillPolygon(xPoints, yPoints, 4);

                    // Phết lớp Highlight (mặt sáng) của đá cho giống 3D
                    g2.setColor(GameUtils.getColor(shade + 30, shade + 15, shade));
                    g2.fillPolygon(new int[]{-size/2, size/2, 0}, new int[]{-size/2, -size/3, 0}, 3);
                }
            }
        }

        // Trả lại các cờ đồ họa
        g2.setTransform(oldTx);
        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU SAND ATTACK (ID 28) - HẤT CÁT BỤI MÙ MỊT
    /// =======================================================
    public static void drawSandAttack(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxDuration = 45;
        if (counter > maxDuration) return;

        Composite oldComposite = g2.getComposite();

        // [ĐÃ SỬA] Hạ tâm ngắm xuống dưới chân/bụng dưới một xíu (+25 pixel)
        int offsetY = 25;
        int targetY = defCy + offsetY;

        // Tính toán góc bắn và vận tốc gốc
        double baseAngle = Math.atan2(targetY - atkCy, defCx - atkCx);
        double distance = Math.hypot(defCx - atkCx, targetY - atkCy);
        double baseSpeed = distance / 15.0;

        // =========================================================
        // GIAI ĐOẠN 1: BẮN HẠT CÁT (PARTICLES)
        // =========================================================
        for (int i = 0; i < 60; i++) {
            java.util.Random pRand = new java.util.Random(2828 + i);
            int delay = pRand.nextInt(12);
            int pAge = counter - delay;

            if (pAge > 0 && pAge < 20) {
                double spread = Math.toRadians(pRand.nextInt(50) - 25);
                double angle = baseAngle + spread;

                double speed = baseSpeed * (0.6 + pRand.nextDouble() * 0.8);
                double gravity = 0.4 * pAge * pAge; // Cát rớt cong xuống

                int px = atkCx + (int)(Math.cos(angle) * speed * pAge);
                int py = atkCy + (int)(Math.sin(angle) * speed * pAge + gravity);

                float alpha = 1.0f - (pAge / 20f);
                alpha = Math.max(0f, Math.min(1.0f, alpha));
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                int size = 3 + pRand.nextInt(4);

                int colorType = pRand.nextInt(3);
                if (colorType == 0) g2.setColor(GameUtils.getColor(210, 180, 140)); // Khaki
                else if (colorType == 1) g2.setColor(GameUtils.getColor(194, 178, 128)); // Sand
                else g2.setColor(GameUtils.getColor(139, 115, 85)); // Nâu nhạt

                java.awt.geom.AffineTransform oldTx = g2.getTransform();
                g2.translate(px, py);
                g2.rotate(pAge * 0.3 * (i % 2 == 0 ? 1 : -1));
                g2.fillRect(-size/2, -size/2, size, size);
                g2.setTransform(oldTx);
            }
        }

        // =========================================================
        // GIAI ĐOẠN 2: ĐÁM BỤI MÙ MỊT BỐC TỪ DƯỚI LÊN
        // =========================================================
        if (counter > 12) {
            int dustPhaseAge = counter - 12;

            for (int j = 0; j < 6; j++) {
                java.util.Random dRand = new java.util.Random(28 + j);
                int delay = dRand.nextInt(8);
                int dAge = dustPhaseAge - delay;

                if (dAge > 0 && dAge < 25) {
                    float dAlpha = 1.0f - (dAge / 25f);
                    dAlpha = Math.max(0f, Math.min(0.7f, dAlpha)); // Alpha max là 0.7
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, dAlpha));

                    // [ĐÃ SỬA] Đám bụi xuất phát thấp hơn (nhờ offsetY) và từ từ bốc lên
                    int dx = defCx + dRand.nextInt(50) - 25;
                    int dy = defCy + offsetY + dRand.nextInt(40) - 20 - (int)(dAge * 0.5f);

                    int dSize = 30 + dAge * 3 + dRand.nextInt(15); // Bụi nở to ra

                    g2.setColor(GameUtils.getColor(210, 180, 140));
                    g2.fillOval(dx - dSize/2, dy - dSize/2, dSize, dSize);

                    g2.setColor(GameUtils.getColor(194, 178, 128));
                    int innerSize = (int)(dSize * 0.6);
                    g2.fillOval(dx - innerSize/2, dy - innerSize/2, innerSize, innerSize);
                }
            }
        }

        g2.setComposite(oldComposite);
    }

    /// =======================================================
    /// CHIÊU MAGNITUDE (ID 222) - ĐỊA CHẤN / ĐỘNG ĐẤT
    /// =======================================================
    public static void drawMagnitude(Graphics2D g2, int defCx, int defCy, int counter) {
        int duration = 60; // Kéo dài 60 frame (1 giây)
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform(); // Lưu lại ma trận gốc
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int groundY = defCy + 30; // Trọng tâm mặt đất

        // =========================================================
        // 1. SÓNG XUNG KÍCH DƯỚI MẶT ĐẤT (SHOCKWAVES)
        // =========================================================
        for (int i = 0; i < 4; i++) {
            int waveAge = counter - (i * 8);
            if (waveAge > 0 && waveAge < 30) {
                float p = waveAge / 30f;
                int rx = (int) (180 * p);
                int ry = (int) (60 * p);

                float alpha = 1.0f - p;
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                g2.setStroke(new BasicStroke(5 * (1f - p)));
                g2.setColor(GameUtils.getColor(139, 69, 19));
                g2.drawOval(defCx - rx, groundY - ry, rx * 2, ry * 2);
            }
        }

        // =========================================================
        // 2. VẾT NỨT MẶT ĐẤT (GROUND CRACKS)
        // =========================================================
        java.util.Random rand = new java.util.Random(248);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, 1f - (counter / 60f))));
        g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(GameUtils.getColor(40, 20, 5));

        if (counter > 5) {
            for (int i = 0; i < 6; i++) {
                int angle = rand.nextInt(360);
                int crackLength = 50 + rand.nextInt(60);
                int curX = defCx;
                int curY = groundY;

                for (int seg = 0; seg < 3; seg++) {
                    int nextX = curX + (int)(Math.cos(Math.toRadians(angle)) * (crackLength/3)) + (rand.nextInt(16)-8);
                    int nextY = curY + (int)(Math.sin(Math.toRadians(angle)) * (crackLength/6)) + (rand.nextInt(10)-5);

                    if (counter > 5 + seg * 4) {
                        g2.drawLine(curX, curY, nextX, nextY);
                    }
                    curX = nextX;
                    curY = nextY;
                }
            }
        }

        // =========================================================
        // 3. ĐÁ VỤN BỊ HẤT TUNG LÊN TRỜI (FLYING DEBRIS)
        // =========================================================
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        for (int i = 0; i < 15; i++) {
            int delay = rand.nextInt(20);
            int age = counter - delay;

            if (age > 0) {
                float p = age / 40f;
                if (p < 1.0f) {
                    int startX = defCx + rand.nextInt(120) - 60;
                    int startY = groundY + rand.nextInt(30) - 15;
                    int height = 40 + rand.nextInt(60);

                    int rockX = startX + (rand.nextInt(40) - 20) * age / 20;
                    int rockY = startY - (int)(Math.sin(p * Math.PI) * height);

                    g2.setTransform(oldTx);
                    // [ĐÃ XÓA] dòng g2.translate(shakeX, shakeY) cũ ở đây
                    g2.translate(rockX, rockY);
                    g2.rotate(age * 0.3);

                    int shade = 80 + rand.nextInt(60);
                    g2.setColor(GameUtils.getColor(shade, shade - 20, shade - 40));
                    int size = 6 + rand.nextInt(8);
                    g2.fillRect(-size/2, -size/2, size, size);
                }
            }
        }

        g2.setTransform(oldTx);
        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU 90: FISSURE (KHE NỨT ĐỊA NGỤC - OHKO)
    /// Tuyệt kỹ Nhất Kích Tất Sát.
    /// Giai đoạn 1: Vết nứt ziczac xé mặt đất lao tới mục tiêu.
    /// Giai đoạn 2: Đất dưới chân kẻ địch sụt lở thành hố đen sâu thẳm.
    /// Giai đoạn 3: Cột dung nham và đá tảng phun trào từ lõi trái đất.
    /// =======================================================
    public static void drawFissure(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 80;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float crackP = clampProgress(counter, 0, 20);
        float openP = clampProgress(counter, 20, 45);
        float burstP = clampProgress(counter, 45, maxFrames);

        Color abyssBlack = GameUtils.getColor(10, 10, 15, 255);
        Color earthDark = GameUtils.getColor(50, 30, 20, 255);
        Color magmaGlow = GameUtils.getColor(255, 60, 0, 200);
        Color magmaCore = GameUtils.getColor(255, 200, 50, 255);

        // =======================================================
        // TÁCH BIỆT ĐỘ CAO MẶT ĐẤT 2 BÊN
        // =======================================================
        int atkGroundY = atkCy + 40;  // Giữ nguyên độ cao cũ bên Kẻ tấn công
        int defGroundY = defCy + 120; // Hạ thấp độ cao bên Kẻ bị hại (Sếp có thể chỉnh số 120 này)

        // Tính toán góc và khoảng cách chéo từ mặt đất phe ta xuống mặt đất phe địch
        double angle = Math.atan2(defGroundY - atkGroundY, defCx - atkCx);
        double totalDist = Math.hypot(defCx - atkCx, defGroundY - atkGroundY);

        // =======================================================
        // PHASE 1: VẾT NỨT ZICZAC (Chạy dốc từ Ta sang Địch)
        // =======================================================
        GameUtils.setSeed(90);

        int numSegments = 15;
        double segLen = totalDist / numSegments;
        int segmentsToDraw = (int)(numSegments * crackP);

        if (crackP > 0) {
            int currentX = atkCx;
            int currentY = atkGroundY; // Khởi điểm từ mặt đất bên ta

            g2.setStroke(GameUtils.getStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            for (int i = 0; i < segmentsToDraw; i++) {
                int nextX = atkCx + (int)((i + 1) * segLen * Math.cos(angle));
                int nextY = atkGroundY + (int)((i + 1) * segLen * Math.sin(angle));

                int offset = GameUtils.vfxRandomInt(40) - 20;
                nextX += (int)(offset * Math.cos(angle + Math.PI/2));
                nextY += (int)(offset * Math.sin(angle + Math.PI/2));

                g2.setColor(magmaGlow);
                g2.drawLine(currentX, currentY + 3, nextX, nextY + 3);
                g2.setColor(earthDark);
                g2.drawLine(currentX, currentY, nextX, nextY);

                currentX = nextX;
                currentY = nextY;
            }
        }

        // =======================================================
        // PHASE 2: SỤT LỞ THÀNH HỐ ĐEN (Chỉ nổ dưới chân Địch: defGroundY)
        // =======================================================
        if (openP > 0) {
            int holeW = (int)(250 * easeOutBack(openP));
            int holeH = (int)(70 * easeOutBack(openP));

            g2.setColor(magmaGlow);
            g2.fillOval(defCx - holeW/2 - 5, defGroundY - holeH/2 - 5, holeW + 10, holeH + 10);

            g2.setColor(abyssBlack);
            g2.fillOval(defCx - holeW/2, defGroundY - holeH/2, holeW, holeH);

            g2.setStroke(GameUtils.getStroke(3f));
            for(int i = 0; i < 6; i++) {
                double crackAngle = GameUtils.vfxRandomDouble() * Math.PI * 2;
                int startR = holeW/2;
                int endR = startR + 20 + GameUtils.vfxRandomInt(40);

                int sx = defCx + (int)(startR * Math.cos(crackAngle));
                int sy = defGroundY + (int)(((double) holeH /2) * Math.sin(crackAngle));
                int ex = defCx + (int)(endR * Math.cos(crackAngle));
                int ey = defGroundY + (int)(((double) holeH /2 + 20) * Math.sin(crackAngle));

                g2.setColor(earthDark);
                g2.drawLine(sx, sy, ex, ey);
            }
        }

        // =======================================================
        // PHASE 3: CỘT DUNG NHAM PHUN TRÀO (Tại defGroundY)
        // =======================================================
        if (burstP > 0 && burstP <= 1.0f) {
            GameUtils.setSeed(9090);
            int alpha = (int)(255 * (1.0f - burstP));

            if (alpha > 0) {
                int pillarW = (int)(140 * easeOutQuart(1.0f - burstP));
                int pillarH = 600;

                LinearGradientPaint pillarPaint = new LinearGradientPaint(
                        defCx, defGroundY, defCx, defGroundY - pillarH,
                        new float[]{0.0f, 0.4f, 1.0f},
                        new Color[]{
                                new Color(magmaCore.getRed(), magmaCore.getGreen(), magmaCore.getBlue(), alpha),
                                new Color(magmaGlow.getRed(), magmaGlow.getGreen(), magmaGlow.getBlue(), alpha),
                                new Color(magmaGlow.getRed(), magmaGlow.getGreen(), magmaGlow.getBlue(), 0)
                        }
                );
                g2.setPaint(pillarPaint);
                g2.fillRect(defCx - pillarW/2, defGroundY - pillarH, pillarW, pillarH);

                int numRocks = 20;
                for (int i = 0; i < numRocks; i++) {
                    double a = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    int distY = (int)((150 + GameUtils.vfxRandomInt(300)) * easeOutQuart(burstP));
                    int distX = (int)((GameUtils.vfxRandomInt(200) - 100) * easeOutQuart(burstP));

                    int rx = defCx + distX;
                    int ry = defGroundY - distY + (int)(100 * burstP * burstP);

                    int size = (int)((20 + GameUtils.vfxRandomInt(30)) * (1.0f - burstP));

                    if (size > 0) {
                        AffineTransform rTx = g2.getTransform();
                        g2.translate(rx, ry);
                        g2.rotate(burstP * Math.PI * 6 + i);

                        g2.setColor(earthDark);
                        g2.fillPolygon(new int[]{0, size, size/2, -size/2}, new int[]{-size, 0, size, 0}, 4);
                        g2.setStroke(GameUtils.getStroke(2f));
                        g2.setColor(magmaGlow);
                        g2.drawPolygon(new int[]{0, size, size/2, -size/2}, new int[]{-size, 0, size, 0}, 4);

                        g2.setTransform(rTx);
                    }
                }

                for (int i = 0; i < 8; i++) {
                    int smokeX = defCx - 100 + GameUtils.vfxRandomInt(200);
                    int smokeY = defGroundY - 50 - (int)(150 * burstP) + GameUtils.vfxRandomInt(100);
                    int smokeSize = (int)(60 * easeOutQuart(burstP));
                    g2.setColor(GameUtils.getColor(50, 40, 30, alpha / 2));
                    g2.fillOval(smokeX - smokeSize/2, smokeY - smokeSize/2, smokeSize, smokeSize);
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU -91: DIG (HIỆP 1 - CHUI XUỐNG ĐẤT)
    /// Kẻ tấn công đào một cái hang dẹt dưới chân.
    /// Đất đá văng tung tóe lên trên, để lại một cái hố đen ngòm.
    /// =======================================================
    public static void drawDigCharge(Graphics2D g2, int atkCx, int atkCy, int counter, Pokemon attacker) {
        int maxFrames = 40;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float progress = clampProgress(counter, 0, maxFrames);

        // =======================================================
        // [BẮT CHƯỚC FLY]: Ẩn Pokémon đi khi đào được một nửa.
        // Lúc này đất đá và khói bụi đang văng lên sẽ che khuất
        // sự biến mất này, tạo cảm giác chui xuống rất mượt!
        // =======================================================
        if (progress > 0.5f && attacker != null) {
            attacker.isHidden = true;
        }

        int atkGroundY = atkCy + 80; // Mặt đất dưới chân phe Ta (Sếp có thể chỉnh số 80 này)

        Color abyssBlack = GameUtils.getColor(15, 10, 5, 255);
        Color earthBrown = GameUtils.getColor(80, 50, 30, 255);
        Color dustColor  = GameUtils.getColor(130, 100, 80, 200);

        GameUtils.setSeed(91);

        // 1. Mở rộng cái hố đen dưới chân
        int holeW = (int)(120 * easeOutQuart(progress));
        int holeH = (int)(35 * easeOutQuart(progress));

        g2.setColor(abyssBlack);
        g2.fillOval(atkCx - holeW/2, atkGroundY - holeH/2, holeW, holeH);

        // Viền nứt nẻ quanh miệng hố
        g2.setStroke(GameUtils.getStroke(3f));
        g2.setColor(earthBrown);
        g2.drawOval(atkCx - holeW/2 - 5, atkGroundY - holeH/2 - 5, holeW + 10, holeH + 10);

        // 2. Đá tảng văng lên
        int numRocks = 12;
        for (int i = 0; i < numRocks; i++) {
            double angle = Math.PI + (GameUtils.vfxRandomDouble() * Math.PI);
            int dist = (int)((40 + GameUtils.vfxRandomInt(60)) * easeOutQuart(progress));

            int rx = atkCx + (int)(dist * Math.cos(angle));
            int ry = atkGroundY + (int)(dist * Math.sin(angle)) + (int)(80 * progress * progress);

            int size = (int)((10 + GameUtils.vfxRandomInt(15)) * (1.0f - progress));

            if (size > 0) {
                AffineTransform rTx = g2.getTransform();
                g2.translate(rx, ry);
                g2.rotate(progress * Math.PI * 4 + i);

                g2.setColor(earthBrown);
                g2.fillPolygon(new int[]{0, size, size/2, -size/2}, new int[]{-size, 0, size, 0}, 4);
                g2.setTransform(rTx);
            }
        }

        // 3. Khói bụi tung mù mịt
        for (int i = 0; i < 6; i++) {
            int dx = atkCx - 60 + GameUtils.vfxRandomInt(120);
            int dy = atkGroundY - 40 - (int)(40 * progress) + GameUtils.vfxRandomInt(30);
            int dSize = (int)(50 * easeOutQuart(progress));
            int dAlpha = (int)(200 * (1.0f - progress));

            if (dAlpha > 0) {
                g2.setColor(new Color(dustColor.getRed(), dustColor.getGreen(), dustColor.getBlue(), dAlpha));
                g2.fillOval(dx - dSize/2, dy - dSize/2, dSize, dSize);
            }
        }
    }

    /// =======================================================
    /// CHIÊU 91: DIG (HIỆP 2 - HÚC TỪ DƯỚI LÊN)
    /// Mặt đất dưới chân kẻ địch phát nổ. Một chấn động cực mạnh
    /// hất tung đất đá và tạc thẳng lên người mục tiêu.
    /// =======================================================
    public static void drawDigAttack(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter, Pokemon attacker) {
        int maxFrames = 45;

        // =======================================================
        // [BẮT CHƯỚC FLY]: Hiện nguyên hình ngay từ Frame 1 để húc
        // =======================================================
        if (counter == 1 && attacker != null) {
            attacker.isHidden = false;
        }

        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float hitP = clampProgress(counter, 0, maxFrames);
        int defGroundY = defCy + 80;

        Color earthBrown = GameUtils.getColor(80, 50, 30, 255);
        Color dirtLight  = GameUtils.getColor(150, 110, 80, 255);
        Color impactWhite = GameUtils.getColor(255, 240, 220, 200);

        GameUtils.setSeed(9191);
        int alpha = (int) (255 * (1.0f - hitP));

        if (alpha > 0) {
            // 1. Sóng xung kích
            int blastW = (int)(180 * easeOutQuart(hitP));
            int blastH = (int)(60 * easeOutQuart(hitP));
            g2.setStroke(GameUtils.getStroke(10f * (1.0f - hitP)));
            g2.setColor(GameUtils.getColor(255, 200, 100, alpha));
            g2.drawOval(defCx - blastW/2, defGroundY - blastH/2, blastW, blastH);

            // 2. Cột đất đâm thẳng
            int pillarW = (int)(80 * (1.0f - hitP));
            int pillarH = (int)(150 * easeOutQuart(hitP));
            g2.setColor(new Color(impactWhite.getRed(), impactWhite.getGreen(), impactWhite.getBlue(), alpha));
            g2.fillOval(defCx - pillarW/2, defGroundY - pillarH, pillarW, pillarH);

            // 3. Đất đá khổng lồ bị hất tung
            int numRocks = 15;
            for (int i = 0; i < numRocks; i++) {
                double a = Math.PI + (GameUtils.vfxRandomDouble() * Math.PI);
                int dist = (int)((80 + GameUtils.vfxRandomInt(120)) * easeOutQuart(hitP));

                int rx = defCx + (int)(dist * Math.cos(a));
                int ry = defGroundY + (int)(dist * Math.sin(a));

                int size = (int)((15 + GameUtils.vfxRandomInt(25)) * (1.0f - hitP));

                if (size > 0) {
                    AffineTransform rTx = g2.getTransform();
                    g2.translate(rx, ry);
                    g2.rotate(hitP * Math.PI * 8 + i);

                    g2.setColor(earthBrown);
                    g2.fillPolygon(new int[]{0, size, size/2, -size/2}, new int[]{-size, 0, size, 0}, 4);
                    g2.setStroke(GameUtils.getStroke(2f));
                    g2.setColor(dirtLight);
                    g2.drawPolygon(new int[]{0, size, size/2, -size/2}, new int[]{-size, 0, size, 0}, 4);

                    g2.setTransform(rTx);
                }
            }

            // 4. Bụi đất dạt sang 2 bên
            for (int i = 0; i < 8; i++) {
                int side = (i % 2 == 0) ? 1 : -1;
                int dustX = defCx + side * (int)(100 * easeOutQuart(hitP)) + GameUtils.vfxRandomInt(30) * side;
                int dustY = defGroundY - 20 + GameUtils.vfxRandomInt(20);
                int dustSize = (int)(40 * (1.0f - hitP));

                g2.setColor(new Color(130, 100, 80, alpha/2));
                g2.fillOval(dustX - dustSize/2, dustY - dustSize/2, dustSize, dustSize);
            }
        }
    }

    /// =======================================================
    /// 125. BONE CLUB - GẬY XƯƠNG (HỆ GROUND - PHYSICAL)
    /// =======================================================
    public static void drawBoneClub(Graphics2D g2, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // PHASE 1: Vung khúc xương khổng lồ nện xuống (Frame 0 -> 25)
        if (counter <= 25) {
            float progress = counter / 25f;

            // Góc xoay: Vung từ 45 độ (Ngả ra sau) đập mạnh xuống -60 độ (Chúi tới trước)
            double angle = Math.toRadians(45 - (105 * progress));

            // Hiệu ứng mờ ảo lúc mới xuất hiện (Frame 0-5)
            float alpha = Math.min(1.0f, progress * 4f);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // Lưu tọa độ cũ để chuẩn bị xoay
            java.awt.geom.AffineTransform oldAt = g2.getTransform();

            // Dịch chuyển tâm xoay về giữa người kẻ địch (Điểm va chạm)
            g2.translate(defCx, defCy);
            g2.rotate(angle);

            // Tọa độ vẽ Khúc Xương (Phần đầu xương nằm ở tọa độ 0,0 để nện trúng đích)
            // Màu sắc: Trắng ngà ngà của xương cũ
            Color boneColor = utils.GameUtils.getColor(240, 235, 220);
            Color boneShadow = utils.GameUtils.getColor(180, 170, 150);

            // Vẽ đổ bóng trước (Dịch xuống 1 chút)
            g2.setColor(utils.GameUtils.getColor(0, 0, 0, 60));
            g2.fillRoundRect(-10, -90, 24, 80, 10, 10);
            g2.fillOval(-20, -100, 24, 24);
            g2.fillOval(-4, -100, 24, 24);

            // VẼ KHÚC XƯƠNG CHÍNH
            g2.setColor(boneColor);

            // 1. Cán xương (Trục giữa)
            g2.fillRoundRect(-12, -90, 24, 80, 10, 10);
            // 2. Hai khớp xương phía trên (Tay cầm)
            g2.fillOval(-22, -100, 26, 26);
            g2.fillOval(-4, -100, 26, 26);
            // 3. Hai khớp xương phía dưới (Phần nện vào đầu địch)
            g2.fillOval(-22, -20, 26, 26);
            g2.fillOval(-4, -20, 26, 26);

            // Viền khúc xương cho sắc nét
            g2.setColor(boneShadow);
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(-12, -90, 24, 80, 10, 10);
            g2.drawOval(-22, -100, 26, 26);
            g2.drawOval(-4, -100, 26, 26);
            g2.drawOval(-22, -20, 26, 26);
            g2.drawOval(-4, -20, 26, 26);

            // Vệt sáng gió rít khi vung (Speed lines)
            if (progress > 0.3f) {
                g2.setColor(utils.GameUtils.getColor(255, 255, 255, 150));
                g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(-60, -80, 120, 120, 110, 60);
                g2.drawArc(-80, -100, 160, 160, 120, 40);
            }

            // Khôi phục tọa độ
            g2.setTransform(oldAt);
        }

        // PHASE 2: Chấn động và đất cát văng tung tóe (Frame 26 -> 60)
        if (counter > 25) {
            int localCount = counter - 25;
            float alpha = Math.max(0f, 1.0f - (localCount / 35f)); // Mờ dần

            // 1. Ngôi sao nổ điểm va chạm (Trắng cam)
            if (localCount <= 10) {
                float flashAlpha = 1.0f - (localCount / 10f);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashAlpha));
                g2.setColor(utils.GameUtils.getColor(255, 200, 50));

                int[] xPoints = {defCx, defCx + 25, defCx + 80, defCx + 20, defCx, defCx - 20, defCx - 80, defCx - 25};
                int[] yPoints = {defCy - 80, defCy - 25, defCy - 10, defCy + 20, defCy + 70, defCy + 20, defCy - 10, defCy - 25};
                g2.fillPolygon(xPoints, yPoints, 8);

                g2.setColor(Color.WHITE);
                g2.fillOval(defCx - 20, defCy - 20, 40, 40);
            }

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // 2. Bụi đất văng lên từ dưới chân (Đặc trưng hệ Đất)
            for (int i = 0; i < 6; i++) {
                // Tỏa ra xung quanh và bay ngược lên trên
                double angle = Math.PI + (i * Math.PI / 5) + (localCount * 0.05);
                int dist = localCount * 6 + 10;

                int rockX = defCx + (int)(Math.cos(angle) * dist);
                int rockY = defCy + 20 + (int)(Math.sin(angle) * dist); // Xuất phát từ dưới chân

                // Đất đá màu nâu Khaki
                g2.setColor(utils.GameUtils.getColor(180, 130, 80));
                g2.fillOval(rockX - 8, rockY - 8, 16, 16);

                // Cát bụi màu vàng nhạt bay theo
                g2.setColor(utils.GameUtils.getColor(220, 190, 140, 180));
                g2.fillOval(rockX - 15, rockY - 5, 12, 12);
            }

            // Vòng sóng xung kích bằng đất
            g2.setStroke(new BasicStroke(4));
            g2.setColor(utils.GameUtils.getColor(180, 130, 80, 150));
            int waveRadius = localCount * 5;
            g2.drawOval(defCx - waveRadius, defCy - waveRadius + 20, waveRadius * 2, waveRadius * 2 - 20); // Hình Elip bẹp
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 155: BONEMERANG (XƯƠNG BOOMERANG - ĐÁNH KÉP)
    /// =======================================================
    public static void drawBonemerang(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int MAX_FRAMES = 70; // Tổng thời gian bay đi và về
        if (counter > MAX_FRAMES) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float progress = counter / (float) MAX_FRAMES; // 0.0 -> 1.0

        // =======================================================
        // 1. TÍNH TOÁN QUỸ ĐẠO BOOMERANG (ELIP)
        // =======================================================
        double dx = defCx - atkCx;
        double dy = defCy - atkCy;
        double length = Math.hypot(dx, dy);

        // Vectơ vuông góc để tạo độ cong cho đường bay
        double perpX = length > 0 ? -dy / length : 0;
        double perpY = length > 0 ? dx / length : 0;

        // Vươn xa hơn mục tiêu 25% (Overshoot) để có chỗ cua lại
        float distRatio = (float) Math.sin(progress * Math.PI) * 1.25f;

        // Độ cong của đường bay (Bay ra một đường, bay về một đường khác)
        // Dùng Math.PI * 2 để tạo thành một vòng lặp kín (Loop)
        float curveOffset = (float) Math.sin(progress * Math.PI * 2) * 80f;

        int boneX = (int) (atkCx + dx * distRatio + perpX * curveOffset);
        int boneY = (int) (atkCy + dy * distRatio + perpY * curveOffset);

        // Góc xoay của khúc xương (Xoay như chong chóng)
        double spinAngle = counter * 0.6;

        // =======================================================
        // 2. VẼ VỆT GIÓ XOÁY CỦA BOOMERANG (Motion Blur)
        // =======================================================
        g2.setColor(GameUtils.getColor(220, 220, 200, 100)); // Màu bụi mờ
        g2.fillOval(boneX - 25, boneY - 25, 50, 50);
        g2.setStroke(GameUtils.getStroke(2f));
        g2.drawOval(boneX - 30, boneY - 30, 60, 60);

        // =======================================================
        // 3. VẼ KHÚC XƯƠNG (ZERO ALLOCATION TRANSFORM)
        // =======================================================
        g2.translate(boneX, boneY);
        g2.rotate(spinAngle);

        // Thân xương
        g2.setColor(GameUtils.getColor(245, 245, 235)); // Trắng ngà
        g2.fillRoundRect(-18, -5, 36, 10, 5, 5);
        g2.setColor(GameUtils.getColor(150, 140, 120)); // Viền tối
        g2.drawRoundRect(-18, -5, 36, 10, 5, 5);

        // Khớp xương (4 cục tròn ở 2 đầu)
        g2.setColor(GameUtils.getColor(245, 245, 235));
        g2.fillOval(-22, -9, 12, 12); // Trái trên
        g2.fillOval(-22, -3, 12, 12); // Trái dưới
        g2.fillOval(10, -9, 12, 12);  // Phải trên
        g2.fillOval(10, -3, 12, 12);  // Phải dưới

        g2.setColor(GameUtils.getColor(150, 140, 120));
        g2.drawOval(-22, -9, 12, 12);
        g2.drawOval(-22, -3, 12, 12);
        g2.drawOval(10, -9, 12, 12);
        g2.drawOval(10, -3, 12, 12);

        // HOÀN TRẢ TỌA ĐỘ VỀ GỐC
        g2.rotate(-spinAngle);
        g2.translate(-boneX, -boneY);

        // =======================================================
        // 4. KIỂM TRA VA CHẠM KÉP (DOUBLE HIT)
        // =======================================================
        // Hit 1: Xảy ra trên đường bay ra (Frame 20 -> 25)
        if (counter >= 20 && counter <= 25) {
            drawBonemerangImpact(g2, defCx, defCy, counter - 20);
        }
        // Hit 2: Xảy ra trên đường bay về (Frame 49 -> 54)
        if (counter >= 49 && counter <= 54) {
            drawBonemerangImpact(g2, defCx, defCy, counter - 49);
        }
    }








}
