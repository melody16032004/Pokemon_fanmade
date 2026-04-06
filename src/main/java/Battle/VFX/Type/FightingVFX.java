package Battle.VFX.Type;

import utils.GameUtils;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

import static Battle.VFX.VFXHelper.*;

public class FightingVFX {
    /// =======================================================
    /// CHIÊU KARATE CHOP (ID 2) - CÚ CHẶT SẮC LẸM
    /// =======================================================
    public static void drawKarateChop(Graphics2D g2, int defCx, int defCy, int counter) {
        int slashDuration = 12;
        int maxDuration = 40;
        if (counter > maxDuration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();

        float globalAlpha = 1.0f;
        if (counter > maxDuration - 10) {
            globalAlpha = 1.0f - (counter - (maxDuration - 10)) / 10f;
            globalAlpha = Math.max(0f, Math.min(1.0f, globalAlpha));
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));

        // =========================================================
        // 1. VẼ BÀN TAY VÀ VỆT CHÉM DỌC
        // =========================================================
        if (counter <= slashDuration + 5) {
            float progress = Math.min(1.0f, (float) counter / slashDuration);

            // Tọa độ vệt chém
            int startY = defCy - 100;
            int endY = startY + (int)(180 * progress);

            // Vẽ vệt chém (Slash Trace)
            g2.setStroke(new BasicStroke(15, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(255, 255, 255, 80));
            g2.drawLine(defCx, startY, defCx, endY);

            // [THÊM MỚI] VẼ BÀN TAY CHẶT (SHUTO)
            // Bàn tay sẽ bám theo điểm đầu (endY) của vệt chém
            int handY = endY;
            java.awt.geom.Path2D.Double hand = new java.awt.geom.Path2D.Double();
            // Vẽ hình dáng bàn tay đang khép các ngón (bàn tay kiếm)
            hand.moveTo(defCx - 5, handY); // Cổ tay trái
            hand.lineTo(defCx - 15, handY - 40); // Cạnh bàn tay
            hand.lineTo(defCx, handY - 60); // Đầu ngón tay
            hand.lineTo(defCx + 15, handY - 35); // Mu bàn tay
            hand.lineTo(defCx + 8, handY); // Cổ tay phải
            hand.closePath();

            // Lớp viền cho bàn tay (Màu da người hoặc màu vàng võ thuật)
            g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(139, 69, 19)); // Viền nâu đậm
            g2.draw(hand);

            // Lõi bàn tay (Màu da)
            g2.setColor(GameUtils.getColor(255, 224, 189));
            g2.fill(hand);

            // Thêm các vệt gió nhỏ xung quanh bàn tay để tăng tốc độ
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2));
            g2.drawLine(defCx - 20, handY - 40, defCx - 20, handY - 10);
            g2.drawLine(defCx + 20, handY - 40, defCx + 20, handY - 10);
        }

        // =========================================================
        // 2. HIỆU ỨNG VA CHẠM (IMPACT SPARK)
        // =========================================================
        if (counter > 10) {
            int impactAge = counter - 10;
            float impactAlpha = 1.0f - (impactAge / 25f);
            impactAlpha = Math.max(0f, Math.min(1.0f, impactAlpha * globalAlpha));

            if (impactAlpha > 0) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, impactAlpha));

                // Các vệt chấn động tỏa ra cực mạnh
                g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(255, 255, 100));

                int length = 30 + impactAge * 8;
                // Vệt nổ chấn động ngang
                g2.drawLine(defCx - length, defCy, defCx + length, defCy);
                // Vệt nổ đường chéo
                int d = (int)(length * 0.7);
                g2.drawLine(defCx - d, defCy - d, defCx + d, defCy + d);
                g2.drawLine(defCx + d, defCy - d, defCx - d, defCy + d);

                // Điểm nổ trung tâm trắng sáng
                g2.setColor(Color.WHITE);
                int flashSize = 50 - impactAge * 2;
                if (flashSize > 0) {
                    g2.fillOval(defCx - flashSize/2, defCy - flashSize/2, flashSize, flashSize);
                }

                // Văng đá vụn/khói khi chặt trúng
                java.util.Random rand = new java.util.Random(2);
                g2.setColor(GameUtils.getColor(200, 200, 200));
                for (int i = 0; i < 8; i++) {
                    int speedX = (rand.nextInt(20) - 10);
                    int speedY = (rand.nextInt(20) - 10);
                    g2.fillRect(defCx + speedX * impactAge, defCy + speedY * impactAge, 5, 5);
                }
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU DOUBLE KICK (ID 24) - VẼ 1 NHÁT ĐÁ VÀO TÂM
    /// =======================================================
    public static void drawDoubleKick(Graphics2D g2, Rectangle defenderRect, int counter) {
        // Mỗi cú đá diễn ra nhanh gọn trong 25 frame
        if (counter > 25) return;

        Composite oldComposite = g2.getComposite();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Lấy tâm chính xác của kẻ địch
        int cx = defenderRect.x + defenderRect.width / 2;
        int cy = defenderRect.y + defenderRect.height / 2;

        float progress = counter / 25f;

        // Hiệu ứng mờ dần theo thời gian
        float alpha = 1.0f - progress;
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0, alpha)));

        java.awt.geom.AffineTransform oldTx = g2.getTransform();

        // Di chuyển hệ tọa độ về đúng tâm kẻ địch
        g2.translate(cx, cy);

        // Xoay nhẹ một góc 20 độ để cú đá trông tự nhiên hơn là nằm ngang tuột
        g2.rotate(Math.toRadians(20));

        // Hiệu ứng phình to mạnh lúc đầu (Impact) rồi thu nhỏ lại
        float scale = 0.8f + (float)Math.sin(progress * Math.PI) * 0.7f;
        g2.scale(scale, scale);

        // --- VẼ HÌNH CÚ ĐÁ RỰC RỠ ---

        // 1. Quầng sáng Cam tỏa ra (Glow)
        g2.setColor(GameUtils.getColor(255, 100, 0, 150));
        g2.fillOval(-45, -18, 90, 36);

        // 2. Lõi màu trắng (Tâm điểm va chạm)
        g2.setColor(Color.WHITE);
        g2.fillOval(-35, -12, 70, 24);

        // 3. Viền Đỏ rực (Nét vẽ lực đá)
        g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(GameUtils.getColor(255, 30, 0));
        g2.drawOval(-35, -12, 70, 24);

        // 4. Vẽ thêm vài tia lửa văng ra từ tâm cho rực rỡ
        if (counter < 15) {
            g2.setStroke(new BasicStroke(2));
            for(int i = 0; i < 4; i++) {
                double angle = Math.toRadians(i * 90 + 45);
                int x1 = (int)(Math.cos(angle) * 30);
                int y1 = (int)(Math.sin(angle) * 30);
                int x2 = (int)(Math.cos(angle) * (50 + counter));
                int y2 = (int)(Math.sin(angle) * (50 + counter));
                g2.drawLine(x1, y1, x2, y2);
            }
        }

        g2.setTransform(oldTx);
        g2.setComposite(oldComposite);
    }

    /// =======================================================
    /// CHIÊU 26: JUMP KICK (CÚ ĐÁ NHẢY)
    /// Tụ lực thành hình bàn chân năng lượng, bật nhảy vút lên cao
    /// theo quỹ đạo Parabol, lộn nhào trên không và cắm thẳng cước
    /// xuống mục tiêu. Va chạm tạo sóng xung kích mặt đất và bụi bay ngược lên.
    /// =======================================================
    public static void drawJumpKick(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 45; // Đòn đánh dứt khoát
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Chia mốc thời gian: Nhảy vòng cung -> Nổ va chạm
        float jumpP = clampProgress(counter, 0, 25);
        float hitP = clampProgress(counter, 25, maxFrames);

        Color kickAura = GameUtils.getColor(255, 150, 50, 220); // Cam rực
        Color kickCore = GameUtils.getColor(255, 255, 200, 255); // Lõi chớp trắng

        // =======================================================
        // PHASE 1: NHẢY VÒNG CUNG (PARABOLA FLIGHT) (Frame 0 - 25)
        // =======================================================
        if (jumpP > 0 && hitP == 0) {
            // 1. TÍNH TOÁN QUỸ ĐẠO PARABOL
            // Tọa độ X đi tuyến tính từ Ta đến Địch
            int curX = (int) GameUtils.lerp(atkCx, defCx, jumpP);
            // Tọa độ Y uốn cong nhờ hàm Math.sin (Đạt đỉnh ở jumpP = 0.5, bốc cao 250px)
            int curY = (int) GameUtils.lerp(atkCy, defCy, jumpP) - (int) (Math.sin(jumpP * Math.PI) * 250);

            // 2. TÍNH TOÁN GÓC XOAY THEO TIẾP TUYẾN CỦA QUỸ ĐẠO
            // Bằng cách nhìn trước 1 tẹo vào tương lai (jumpP + 0.05)
            float nextP = Math.min(1.0f, jumpP + 0.05f);
            int nextX = (int) GameUtils.lerp(atkCx, defCx, nextP);
            int nextY = (int) GameUtils.lerp(atkCy, defCy, nextP) - (int) (Math.sin(nextP * Math.PI) * 250);

            double angle = Math.atan2(nextY - curY, nextX - curX);

            // 3. VẼ ĐUÔI SAO BĂNG (MOTION TRAIL) BÁM THEO QUỸ ĐẠO
            for (int i = 1; i <= 6; i++) {
                float tailP = Math.max(0f, jumpP - i * 0.04f);
                if (tailP > 0) {
                    int tx = (int) GameUtils.lerp(atkCx, defCx, tailP);
                    int ty = (int) GameUtils.lerp(atkCy, defCy, tailP) - (int) (Math.sin(tailP * Math.PI) * 250);
                    int tailSize = 25 - i * 3;

                    g2.setColor(GameUtils.getColor(255, 150, 50, (int)(150 * (1.0f - i/6.0f))));
                    g2.fillOval(tx - tailSize/2, ty - tailSize/2, tailSize, tailSize);
                }
            }

            // 4. VẼ BÀN CHÂN NĂNG LƯỢNG XOAY THEO QUỸ ĐẠO
            AffineTransform oldTx = g2.getTransform();
            g2.translate(curX, curY);
            g2.rotate(angle);

            // Hình Bàn Chân vươn thẳng
            Path2D.Double kickFoot = new Path2D.Double();
            kickFoot.moveTo(-25, -15);
            kickFoot.lineTo(0, -10);
            kickFoot.curveTo(20, -5, 30, 5, 30, 15); // Mũi chân đâm tới
            kickFoot.lineTo(-20, 15);  // Gót
            kickFoot.closePath();

            // Tô màu Lõi trắng, Viền cam
            g2.setColor(kickCore);
            g2.fill(kickFoot);
            g2.setStroke(GameUtils.getStroke(4f));
            g2.setColor(kickAura);
            g2.draw(kickFoot);

            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 2: VA CHẠM CẮM XUỐNG ĐẤT (Frame 25 - 45)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(26); // Khóa seed tia bụi văng
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Lõi vụ nổ năng lượng chớp lóa
                int coreR = (int)(60 * easeOutBack(hitP));
                g2.setColor(GameUtils.getColor(255, 255, 200, alpha));
                g2.fillOval(defCx - coreR, defCy - coreR, coreR*2, coreR*2);

                // 2. Sóng xung kích bị ép dẹt trên mặt đất (Chấn động)
                int swW = (int) (160 * easeOutQuart(hitP));
                int swH = (int) (50 * easeOutQuart(hitP));
                g2.setStroke(GameUtils.getStroke(8f * (1.0f - hitP)));
                g2.setColor(GameUtils.getColor(255, 180, 50, alpha));
                g2.drawOval(defCx - swW/2, defCy + 20 - swH/2, swW, swH);

                // 3. Đất đá và bụi bốc ngược lên trời (Upward Fan)
                int numDust = 12;
                for(int i = 0; i < numDust; i++) {
                    // Góc tủa lên trên (từ -180 độ đến 0 độ, dồn về phía trước)
                    double sparkAngle = -Math.PI/2 + (-0.6 + GameUtils.vfxRandomDouble() * 1.2) * Math.PI;

                    int dist = (int) ((40 + GameUtils.vfxRandomInt(60)) * easeOutQuart(hitP));
                    int dx = defCx + (int)(dist * Math.cos(sparkAngle));
                    int dy = defCy + 20 + (int)(dist * Math.sin(sparkAngle));

                    int size = (int)((10 + GameUtils.vfxRandomInt(15)) * (1.0f - hitP));
                    if (size > 0) {
                        g2.setColor(GameUtils.getColor(180, 160, 140, alpha)); // Bụi đất
                        g2.fillOval(dx - size/2, dy - size/2, size, size);
                    }
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 27: ROLLING KICK (CÚ ĐÁ VÒNG CẦU)
    /// Kẻ tấn công bật nhảy nhẹ và lộn vòng trên không tốc độ cao,
    /// tạo thành một bánh xe luân xa (Spinning Wheel) bằng năng lượng
    /// màu cam/đỏ. Khi va chạm, bánh xe bung ra thành một nhát chém
    /// vát chéo cực mạnh mang theo quán tính xoay.
    /// =======================================================
    public static void drawRollingKick(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 40; // Nhanh, xoay tít và dứt khoát
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Chia mốc: Lộn nhào tới (0-20) -> Vung chân nổ va chạm (20-40)
        float rollP = clampProgress(counter, 0, 20);
        float hitP = clampProgress(counter, 20, maxFrames);

        // Bảng màu của hệ Fighting (Cam rực, Đỏ, Trắng)
        Color kickAura = GameUtils.getColor(255, 120, 20, 220); // Cam chói
        Color kickEdge = GameUtils.getColor(200, 40, 0, 200);   // Đỏ sậm
        Color kickCore = GameUtils.getColor(255, 255, 255, 255); // Lõi trắng

        // =======================================================
        // PHASE 1: LỘN VÒNG TRÊN KHÔNG (Frame 0 - 20)
        // =======================================================
        if (rollP > 0 && hitP == 0) {
            // Tọa độ X đi tuyến tính
            int curX = (int) GameUtils.lerp(atkCx, defCx, rollP);
            // Tọa độ Y nảy lên một đoạn ngắn (Tạo cảm giác bật nhảy lộn nhào)
            int curY = (int) GameUtils.lerp(atkCy, defCy, rollP) - (int) (Math.sin(rollP * Math.PI) * 100);

            AffineTransform oldTx = g2.getTransform();
            g2.translate(curX, curY);

            // Tốc độ xoay cực gắt (0.6 rad mỗi frame)
            double rotation = counter * 0.6;
            g2.rotate(rotation);

            // Vẽ 3 lưỡi liềm (Crescent) đan chéo nhau tạo thành "Bánh xe luân xa"
            int numBlades = 3;
            for (int i = 0; i < numBlades; i++) {
                AffineTransform bladeTx = g2.getTransform();
                g2.rotate(i * (Math.PI * 2 / numBlades)); // Chia đều 3 góc 120 độ

                Path2D.Double blade = new Path2D.Double();
                blade.moveTo(0, -35); // Mũi cước sắc nhọn
                blade.curveTo(30, -20, 30, 20, 0, 35); // Vòng cung ngoài
                blade.curveTo(15, 10, 15, -10, 0, -35); // Vòng cung trong
                blade.closePath();

                // Lõi sáng cam, viền đỏ sậm xé gió
                g2.setColor(kickAura);
                g2.fill(blade);
                g2.setStroke(GameUtils.getStroke(3f));
                g2.setColor(kickEdge);
                g2.draw(blade);

                // Vệt sáng trắng ở mép (Tạo độ sắc)
                g2.setColor(kickCore);
                g2.setStroke(GameUtils.getStroke(2f));
                g2.drawArc(15, -20, 15, 40, -90, 180);

                g2.setTransform(bladeTx);
            }

            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 2: VA CHẠM - VUNG CHÂN CẮT CHÉO (Frame 20 - 40)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(27);
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Vệt chém cong (Sweep Kick Line) theo quán tính xoay
                // Thay vì nổ tròn, Rolling Kick sẽ nổ thành một đường cung vát chéo
                AffineTransform oldTx = g2.getTransform();
                g2.translate(defCx, defCy);

                // Xoay vết chém một góc chéo khoảng 30 độ
                g2.rotate(Math.PI / 6);

                int sweepW = (int) (180 * easeOutQuart(hitP));
                int sweepH = (int) (60 * easeOutQuart(hitP)); // Ép dẹt tạo hiệu ứng phối cảnh

                // Vẽ vệt gió quét
                g2.setStroke(GameUtils.getStroke(15f * (1.0f - hitP), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(255, 150, 50, alpha));
                g2.drawArc(-sweepW/2, -sweepH/2, sweepW, sweepH, -45, 180); // Quét nửa vòng cung

                g2.setStroke(GameUtils.getStroke(5f * (1.0f - hitP)));
                g2.setColor(kickCore);
                g2.drawArc(-sweepW/2 + 5, -sweepH/2 + 5, sweepW - 10, sweepH - 10, -45, 180);

                g2.setTransform(oldTx);

                // 2. Điểm chớp lóa tâm va chạm
                int coreR = (int)(50 * easeOutBack(hitP));
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                g2.fillOval(defCx - coreR, defCy - coreR, coreR*2, coreR*2);

                // 3. Tia năng lượng văng vát chéo (Bám theo hướng của cú vung chân)
                int numSparks = 8;
                g2.setStroke(GameUtils.getStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for(int i = 0; i < numSparks; i++) {
                    // Tia lửa văng chéo lên trên và xuống dưới
                    double sparkAngle = (Math.PI / 6) + (-0.5 + GameUtils.vfxRandomDouble()) * Math.PI;

                    int dist = (int) ((40 + GameUtils.vfxRandomInt(60)) * easeOutQuart(hitP));
                    int dx = defCx + (int)(dist * Math.cos(sparkAngle));
                    int dy = defCy + (int)(dist * Math.sin(sparkAngle));

                    int len = 15 + GameUtils.vfxRandomInt(20);
                    int ex = dx + (int)(len * Math.cos(sparkAngle));
                    int ey = dy + (int)(len * Math.sin(sparkAngle));

                    g2.setColor(i % 2 == 0 ? kickCore : kickAura);
                    g2.drawLine(dx, dy, ex, ey);
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 66: SUBMISSION (PHỤC SÁT / CÚ QUẬT NGÃ)
    /// Kẻ tấn công lao tới, bao bọc đối thủ trong một vòng xoáy
    /// lộn nhào (Rolling Vortex). Cả hai cùng xoay tít và giáng
    /// mạnh xuống mặt đất. Va chạm tạo ra vụ nổ chấn động kèm
    /// tia sét đỏ (Recoil) dội ngược về phía người dùng.
    /// =======================================================
    public static void drawSubmission(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 50;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc: Lao tới ôm (0-15) -> Xoay lộn nhào (15-30) -> Giáng đòn & Recoil (30-50)
        float dashP = clampProgress(counter, 0, 15);
        float rollP = clampProgress(counter, 15, 30);
        float hitP = clampProgress(counter, 30, maxFrames);

        Color fightOrange = GameUtils.getColor(255, 100, 0, 200); // Cam Fighting
        Color impactYellow = GameUtils.getColor(255, 220, 50, 255); // Vàng va chạm
        Color recoilRed = GameUtils.getColor(220, 20, 20, 255);    // Đỏ sát thương phản

        // =======================================================
        // PHASE 1 & 2: LAO TỚI & XOAY LỘN NHÀO (Rolling)
        // =======================================================
        if (hitP == 0) {
            // Tọa độ di chuyển
            int curX = (int) GameUtils.lerp(atkCx, defCx, dashP);
            int curY = (int) GameUtils.lerp(atkCy, defCy, dashP);

            // Khi bắt đầu Roll (Phần 2), tạo quỹ đạo nảy lên một chút
            if (rollP > 0) {
                curY -= (int) (Math.sin(rollP * Math.PI) * 60);
            }

            AffineTransform oldTx = g2.getTransform();
            g2.translate(curX, curY);

            // Hiệu ứng vòng xoáy vật lý (Rolling Vortex)
            double rotation = counter * 0.5;
            g2.rotate(rotation);

            // Vẽ các dải năng lượng Fighting quấn quýt (Mô phỏng 2 cơ thể đang vật lộn)
            for (int i = 0; i < 3; i++) {
                g2.rotate(Math.PI * 2 / 3);
                g2.setColor(i == 0 ? fightOrange : impactYellow);
                g2.setStroke(GameUtils.getStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(-40, -40, 80, 80, 0, 120);

                // Vệt gió xé không khí
                g2.setStroke(GameUtils.getStroke(2f));
                g2.drawLine(40, 0, 60, 0);
            }
            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 3: GIÁNG ĐÒN SẦM SẬP & RECOIL (Frame 30 - 50)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(66);
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Vụ nổ chấn động mặt đất (Impact)
                int blastR = (int) (140 * easeOutQuart(hitP));
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                g2.fillOval(defCx - blastR / 2, defCy - blastR / 2, blastR, blastR);

                g2.setStroke(GameUtils.getStroke(10f * (1.0f - hitP)));
                g2.setColor(fightOrange);
                g2.drawOval(defCx - blastR / 2 - 10, defCy - blastR / 2 - 10, blastR + 20, blastR + 20);

                // 2. TIA SÉT PHẢN LỰC (RECOIL) - Đâm ngược về Attacker
                g2.setStroke(GameUtils.getStroke(5f * (1.0f - hitP)));
                g2.setColor(recoilRed);
                Path2D.Double recoilPath = new Path2D.Double();
                recoilPath.moveTo(defCx, defCy);

                // Vẽ ziczac lùi về phía người dùng
                for (int j = 1; j <= 3; j++) {
                    float p = j / 3.0f;
                    double tx = GameUtils.lerp(defCx, atkCx, p);
                    double ty = GameUtils.lerp(defCy, atkCy, p);
                    double jx = (GameUtils.vfxRandomDouble() - 0.5) * 60;
                    double jy = (GameUtils.vfxRandomDouble() - 0.5) * 60;
                    if (j == 3) { jx = 0; jy = 0; }
                    recoilPath.lineTo(tx + jx, ty + jy);
                }
                g2.draw(recoilPath);

                // 3. Đá tảng văng ra (Ground Debris)
                int numRocks = 8;
                for (int i = 0; i < numRocks; i++) {
                    double a = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    int dist = (int) (80 * easeOutQuart(hitP));
                    int rx = defCx + (int) (dist * Math.cos(a));
                    int ry = defCy + (int) (dist * Math.sin(a) * 0.5); // Ép dẹt theo sàn

                    int size = (int) (10 * (1.0f - hitP));
                    g2.setColor(GameUtils.getColor(100, 80, 60, alpha)); // Màu nâu đất
                    g2.fillRect(rx, ry, size, size);
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 67: LOW KICK (ĐÁ HẠ ĐẲNG / QUÉT TRỤ)
    /// Kẻ tấn công tung cú đá quét tầm thấp. Một lưỡi cắt năng lượng
    /// màu cam (Fighting energy) quét ngang qua chân mục tiêu.
    /// Va chạm tạo ra chấn động dẹt và khói bụi dạt sang hai bên.
    /// =======================================================
    public static void drawLowKick(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 35; // Đòn quét chân thường cực nhanh
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc: Lao tới (0-10) -> Quét chân (10-35)
        float dashP = clampProgress(counter, 0, 10);
        float hitP = clampProgress(counter, 10, maxFrames);

        Color fightOrange = GameUtils.getColor(255, 120, 0, 255);
        Color dustColor = GameUtils.getColor(180, 160, 140, 200);

        // =======================================================
        // PHASE 1: TIẾP CẬN TẦM THẤP (Frame 0 - 10)
        // =======================================================
        if (dashP > 0 && hitP == 0) {
            int curX = (int) GameUtils.lerp(atkCx, defCx, dashP);
            // Pokémon hơi hạ thấp trọng tâm khi lao tới đá quét
            int curY = (int) GameUtils.lerp(atkCy, defCy, dashP) + (int)(20 * dashP);

            g2.setColor(GameUtils.getColor(255, 255, 255, (int)(150 * dashP)));
            g2.setStroke(GameUtils.getStroke(4f));
            g2.drawLine(atkCx, atkCy + 30, curX, curY + 30); // Vệt gió dưới đất
        }

        // =======================================================
        // PHASE 2: CÚ QUÉT CHÂN CHẤN ĐỘNG (Frame 10 - 35)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(67);
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Lưỡi cắt năng lượng quét ngang (The Sweep Arc)
                // Hình bán nguyệt dẹt nằm ngay dưới chân (defCy + 40)
                int arcW = (int) (180 * easeOutQuart(hitP));
                int arcH = (int) (40 * easeOutQuart(hitP));

                g2.setStroke(GameUtils.getStroke(12f * (1.0f - hitP), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(fightOrange.getRed(), fightOrange.getGreen(), fightOrange.getBlue(), alpha));

                // Vẽ cung quét từ trái sang phải hoặc ngược lại tùy hướng
                int startAngle = (defCx > atkCx) ? 180 : 0;
                g2.drawArc(defCx - arcW/2, defCy + 40 - arcH/2, arcW, arcH, startAngle, 180);

                // 2. Chấn động tại điểm va chạm (Impact Point)
                int impactR = (int)(60 * hitP);
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                g2.fillOval(defCx - impactR, defCy + 40 - impactR/4, impactR*2, impactR/2);

                // 3. Khói bụi dạt sang hai bên (Horizontal Dust)
                for (int i = 0; i < 12; i++) {
                    int dist = (int) (100 * easeOutQuart(hitP));
                    int side = (i % 2 == 0) ? 1 : -1;
                    int dx = defCx + (side * dist) + GameUtils.vfxRandomInt(30) * side;
                    int dy = defCy + 45 + GameUtils.vfxRandomInt(15); // Sát đất

                    int size = (int) (15 * (1.0f - hitP));
                    if (size > 0) {
                        g2.setColor(dustColor);
                        g2.fillOval(dx - size/2, dy - size/2, size, size);
                    }
                }

                // 4. Hiệu ứng rung màn hình nhẹ (Screen Shake hiệu ứng giả)
                // (Nếu sếp có hàm shake màn hình thì gọi ở đây, không thì vẽ tia chớp rung)
                g2.setStroke(GameUtils.getStroke(2f));
                g2.setColor(Color.WHITE);
                for(int i=0; i<4; i++) {
                    int rx = defCx - 50 + GameUtils.vfxRandomInt(100);
                    int ry = defCy + 30 + GameUtils.vfxRandomInt(20);
                    g2.drawLine(rx, ry, rx + 10, ry - 10);
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 68: COUNTER (PHẢN ĐÒN)
    /// Nén chịu đau đớn rồi dội ngược sát thương gấp đôi.
    /// Hiệp 1: Hút năng lượng xung quanh vào cơ thể (Màu cam).
    /// Hiệp 2: Vụ nổ phản đòn tàn bạo tạo ra một nhát chém
    /// hất tung (Uppercut Slash) màu đỏ thẫm xé toạc mục tiêu.
    /// =======================================================
    public static void drawCounter(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 45; // Nhịp độ: 20 frame gồng, 25 frame xả
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc thời gian
        float chargeP = clampProgress(counter, 0, 20);
        float hitP = clampProgress(counter, 20, maxFrames);

        // Bảng màu: Cam Giác đấu (Chịu đòn) -> Đỏ Thẫm (Trả thù)
        Color fightOrange = GameUtils.getColor(255, 100, 0, 255);
        Color counterRed = GameUtils.getColor(255, 20, 20, 255);
        Color coreWhite = GameUtils.getColor(255, 255, 255, 255);

        // =======================================================
        // PHASE 1: GỒNG MÌNH CHỊU ĐÒN & HÚT NĂNG LƯỢNG (Frame 0 - 20)
        // =======================================================
        if (chargeP > 0 && hitP == 0) {
            // 1. Quầng sáng bảo vệ nhấp nháy (Aura)
            int auraAlpha = (int)(150 * (1.0f - chargeP)); // Mờ dần khi nén xong
            int auraR = (int)(80 + Math.sin(counter * 1.5) * 15); // Rung giật

            g2.setColor(GameUtils.getColor(255, 100, 0, auraAlpha));
            g2.fillOval(atkCx - auraR/2, atkCy - auraR/2, auraR, auraR);

            // 2. Tia năng lượng bị hút ngược vào trong (Inward Energy)
            GameUtils.setSeed(68);
            g2.setStroke(GameUtils.getStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            for (int i = 0; i < 10; i++) {
                double angle = GameUtils.vfxRandomDouble() * Math.PI * 2;

                // lerp từ xa (120px) kéo giật vào tâm (20px)
                int distStart = 120;
                int distEnd = 20;
                int currentDist = (int) GameUtils.lerp(distStart, distEnd, easeOutQuart(chargeP));

                int len = 15 + GameUtils.vfxRandomInt(15);
                int sx = atkCx + (int)(currentDist * Math.cos(angle));
                int sy = atkCy + (int)(currentDist * Math.sin(angle));
                int ex = atkCx + (int)((currentDist + len) * Math.cos(angle));
                int ey = atkCy + (int)((currentDist + len) * Math.sin(angle));

                g2.setColor(fightOrange);
                g2.drawLine(sx, sy, ex, ey);
            }
        }

        // =======================================================
        // PHASE 2: TRẢ THÙ GẤP ĐÔI TÀN BẠO (Frame 20 - 45)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(6868);
            int alpha = (int)(255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Vòng sóng xung kích dội ngược (Revenge Blast)
                int blastR = (int)(180 * easeOutQuart(hitP));
                g2.setStroke(GameUtils.getStroke(12f * (1.0f - hitP)));
                g2.setColor(GameUtils.getColor(255, 20, 20, alpha));
                g2.drawOval(defCx - blastR/2, defCy - blastR/2, blastR, blastR);

                // 2. NHÁT CHÉM MÓC TỪ DƯỚI LÊN (Uppercut Slash)
                AffineTransform oldTx = g2.getTransform();
                g2.translate(defCx, defCy);
                g2.rotate(-Math.PI / 4); // Xoay chéo góc 45 độ (Từ dưới trái chém thốc lên trên phải)

                // Chiều dài nhát chém phóng cực nhanh
                int slashW = (int)(220 * easeOutBack(hitP));
                int slashH = 40 + (int)(20 * (1.0f - hitP)); // Độ cong xẹp dần

                Path2D.Double slash = new Path2D.Double();
                slash.moveTo((double) -slashW /2, 0); // Đuôi
                slash.curveTo(0, -slashH, 0, -slashH, (double) slashW /2, 0); // Vút cong lên mũi
                slash.curveTo(0, (double) -slashH /3, 0, (double) -slashH /3, (double) -slashW /2, 0); // Bụng lõm hẹp
                slash.closePath();

                // Đổ màu lõi trắng, viền đỏ máu
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                g2.fill(slash);
                g2.setStroke(GameUtils.getStroke(4f));
                g2.setColor(counterRed);
                g2.draw(slash);

                g2.setTransform(oldTx);

                // 3. Tia lửa đỏ tóe ra từ nhát chém
                g2.setStroke(GameUtils.getStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < 12; i++) {
                    double angle = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    int dist = (int)((40 + GameUtils.vfxRandomInt(80)) * easeOutQuart(hitP));

                    int sx = defCx + (int)(dist * Math.cos(angle));
                    int sy = defCy + (int)(dist * Math.sin(angle));
                    int len = 15 + GameUtils.vfxRandomInt(25);
                    int ex = sx + (int)(len * Math.cos(angle));
                    int ey = sy + (int)(len * Math.sin(angle));

                    // Random đan xen trắng và đỏ
                    g2.setColor(i % 3 == 0 ? coreWhite : counterRed);
                    g2.setColor(new Color(g2.getColor().getRed(), g2.getColor().getGreen(), g2.getColor().getBlue(), alpha));
                    g2.drawLine(sx, sy, ex, ey);
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 69: SEISMIC TOSS (NÉM ĐỊA CHẤN / QUĂNG QUẬT)
    /// Ôm mục tiêu bay vút lên bầu trời, sau đó cắm đầu rơi
    /// tự do xuống đất như một quả sao băng rực lửa. Va chạm
    /// tạo ra miệng núi lửa, đất đá nổ tung và sóng địa chấn.
    /// =======================================================
    public static void drawSeismicToss(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 75; // Kéo dài để đủ 3 Phase (Bay lên -> Rơi xuống -> Nổ)
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Chia mốc thời gian: Nhún & Bay lên (0-25) -> Rơi cắm đầu (25-45) -> Địa chấn (45-75)
        float liftP = clampProgress(counter, 0, 25);
        float dropP = clampProgress(counter, 25, 45);
        float hitP = clampProgress(counter, 45, maxFrames);

        // Bảng màu Sao băng & Đất đá
        Color meteorCore = GameUtils.getColor(255, 255, 255, 255);
        Color meteorFire = GameUtils.getColor(255, 100, 0, 220);
        Color earthBrown = GameUtils.getColor(120, 70, 40, 255);
        Color shockWhite = GameUtils.getColor(255, 240, 200, 200);

        // =======================================================
        // PHASE 1: NHÚN LẤY ĐÀ VÀ PHÓNG LÊN TRỜI (Frame 0 - 25)
        // =======================================================
        if (liftP > 0 && dropP == 0) {
            // Hiệu ứng "Squat & Jump": Nhún xuống (Math.sin) rồi phóng vụt lên cao (liftP^3)
            int squat = (int)(Math.sin(liftP * Math.PI) * 40);
            int jumpHeight = (int)(800 * Math.pow(liftP, 3));

            // Tọa độ hiện tại: Khởi đầu từ vị trí mục tiêu (Đã ôm được địch)
            int curY = defCy + squat - jumpHeight;

            // Quả cầu năng lượng ôm địch bay lên
            int size = 60 + (int)(Math.random() * 10);

            // Vẽ vệt gió kéo tụt xuống dưới (Speed lines)
            g2.setStroke(GameUtils.getStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(meteorFire);
            for (int i = 0; i < 6; i++) {
                int lineX = defCx - 30 + GameUtils.randomIntWithTarget(60);
                int lineLen = 40 + GameUtils.randomIntWithTarget(60);
                g2.drawLine(lineX, curY, lineX, curY + lineLen + (int)(100 * liftP));
            }

            // Quả cầu lõi
            g2.setColor(meteorFire);
            g2.fillOval(defCx - size/2, curY - size/2, size, size);
            g2.setColor(meteorCore);
            g2.fillOval(defCx - size/4, curY - size/4, size/2, size/2);
        }

        // =======================================================
        // PHASE 2: SAO BĂNG RƠI CẮM ĐẦU (Frame 25 - 45)
        // =======================================================
        if (dropP > 0 && hitP == 0) {
            // Rơi tự do từ trên cao tít (defCy - 800) xuống lại mặt đất
            int dropDist = (int)(800 * Math.pow(dropP, 3)); // Gia tốc rơi cực gắt
            int curY = (defCy - 800) + dropDist;

            int size = 70 + (int)(Math.random() * 15);

            // Vệt lửa kéo ngược lên trên (Ma sát khí quyển)
            g2.setStroke(GameUtils.getStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 8; i++) {
                int lineX = defCx - 40 + GameUtils.randomIntWithTarget(80);
                int lineLen = 60 + GameUtils.randomIntWithTarget(100);
                g2.setColor(GameUtils.getColor(255, 50 + GameUtils.randomIntWithTarget(150), 0, 200));
                g2.drawLine(lineX, curY, lineX, curY - lineLen - (int)(150 * dropP));
            }

            // Quả sao băng bọc giáp lửa
            g2.setColor(meteorFire);
            g2.fillOval(defCx - size/2, curY - size/2, size, size);
            g2.setColor(meteorCore);
            g2.fillOval(defCx - size/3, curY - size/3 + 10, size*2/3, size*2/3); // Lõi dồn về phía trước
        }

        // =======================================================
        // PHASE 3: VA CHẠM ĐỊA CHẤN TÀN BẠO (Frame 45 - 75)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(69);
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Vẽ Miệng núi lửa (Crater) lún sâu xuống đất
                int craterW = (int)(200 * easeOutQuart(hitP));
                int craterH = (int)(60 * easeOutQuart(hitP));
                g2.setColor(GameUtils.getColor(40, 20, 10, alpha)); // Hố đen ngòm
                g2.fillOval(defCx - craterW/2, defCy + 40 - craterH/2, craterW, craterH);
                g2.setStroke(GameUtils.getStroke(5f));
                g2.setColor(earthBrown); // Viền nứt nẻ
                g2.drawOval(defCx - craterW/2 - 5, defCy + 40 - craterH/2 - 5, craterW + 10, craterH + 10);

                // 2. Cột sáng nổ tung thẳng đứng (Energy Pillar)
                int pillarW = (int)(120 * (1.0f - hitP));
                int pillarH = (int)(400 * easeOutQuart(hitP));
                g2.setPaint(new LinearGradientPaint(
                        defCx, defCy + 40, defCx, defCy + 40 - pillarH,
                        new float[]{0.0f, 1.0f},
                        new Color[]{shockWhite, GameUtils.getColor(255, 255, 255, 0)}
                ));
                g2.fillRect(defCx - pillarW/2, defCy + 40 - pillarH, pillarW, pillarH);

                // 3. Sóng địa chấn dạt ngang (Shockwave)
                int swW = (int)(350 * easeOutQuart(hitP));
                int swH = (int)(100 * easeOutQuart(hitP));
                g2.setStroke(GameUtils.getStroke(15f * (1.0f - hitP)));
                g2.setColor(GameUtils.getColor(255, 200, 50, alpha));
                g2.drawOval(defCx - swW/2, defCy + 40 - swH/2, swW, swH);

                // 4. Mảnh vỡ mặt đất văng lên (Earth Spikes & Debris)
                g2.setColor(earthBrown);
                for (int i = 0; i < 15; i++) {
                    double a = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    // Đá văng ra xa và nảy lên
                    int dist = (int)((50 + GameUtils.vfxRandomInt(100)) * easeOutQuart(hitP));
                    int rx = defCx + (int)(dist * Math.cos(a));
                    int ry = defCy + 40 + (int)(dist * Math.sin(a) * 0.4) - (int)(150 * hitP * (1.0f - hitP)); // Parabol

                    int size = (int)((15 + GameUtils.vfxRandomInt(20)) * (1.0f - hitP));

                    // Vẽ các khối đa giác (mảnh đá vỡ) xoay tít
                    AffineTransform rTx = g2.getTransform();
                    g2.translate(rx, ry);
                    g2.rotate(a + counter * 0.4);
                    g2.fillPolygon(
                            new int[]{0, size, size/2, -size/2},
                            new int[]{-size, 0, size, 0},
                            4
                    );
                    g2.setTransform(rTx);
                }
            }
        }
    }

    /// =======================================================
    /// 136. HIGH JUMP KICK - ĐÁ NHẢY CAO (HỆ FIGHTING - PHYSICAL)
    /// =======================================================
    public static void drawHighJumpKick(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Bảng màu võ thuật (Fighting type)
        Color fightOrange = utils.GameUtils.getColor(255, 120, 0);
        Color fightRed = utils.GameUtils.getColor(200, 30, 0);
        Color flashWhite = utils.GameUtils.getColor(255, 255, 230);

        // PHASE 1: NHẢY VỌT LÊN TRỜI (Frame 0 -> 20)
        if (counter <= 20) {
            float p = counter / 20f;
            float alpha = 1.0f - p; // Mờ dần khi lên cao
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // Vệt xé gió phóng vút lên thẳng đứng
            int jumpY = atkCy - (int)(p * 200);

            g2.setColor(fightOrange);
            g2.setStroke(new BasicStroke(16, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(atkCx, atkCy, atkCx, jumpY);

            g2.setColor(flashWhite);
            g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(atkCx, atkCy, atkCx, jumpY);

            // Đám bụi bốc lên dưới chân lúc lấy đà bật nhảy
            g2.setColor(utils.GameUtils.getColor(200, 180, 150, (int)(150 * alpha)));
            g2.fillOval(atkCx - 40, atkCy + 30, 80, 20);
            g2.fillOval(atkCx - 60, atkCy + 20, 40, 15);
            g2.fillOval(atkCx + 20, atkCy + 20, 40, 15);
        }

        // PHASE 2: TÍCH TỤ ĐIỂM RƠI TRÊN KHÔNG (Frame 21 -> 35)
        if (counter > 20 && counter <= 35) {
            int localCount = counter - 20;
            // Ánh chớp nháy xa xăm tít trên trời, chuẩn bị lao xuống
            int glintX = defCx + 120; // Nằm ở góc chéo phía trên kẻ địch
            int glintY = defCy - 180;
            float alpha = (float) Math.sin((localCount / 15f) * Math.PI);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            g2.setColor(Color.WHITE);
            g2.drawLine(glintX - 25, glintY, glintX + 25, glintY);
            g2.drawLine(glintX, glintY - 25, glintX, glintY + 25);
            g2.fillOval(glintX - 6, glintY - 6, 12, 12);
        }

        // PHASE 3: CÚ ĐÁ SAO BĂNG LAO XUỐNG (Frame 36 -> 45)
        if (counter > 35 && counter <= 45) {
            float p = (counter - 35) / 10f;
            int startX = defCx + 120;
            int startY = defCy - 180;

            // Tọa độ lao chéo xuống mục tiêu cực nhanh
            int curX = startX + (int)((defCx - startX) * p);
            int curY = startY + (int)((defCy - startY) * p);

            // Vệt cước hỏa viêm (Cam viền ngoài)
            g2.setColor(fightOrange);
            g2.setStroke(new BasicStroke(25, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(startX, startY, curX, curY);

            // Lõi cước (Trắng chói)
            g2.setColor(flashWhite);
            g2.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(startX, startY, curX, curY);

            // Đầu mũi chân / Đầu gối tóe lửa đỏ
            g2.setColor(fightRed);
            g2.fillOval(curX - 20, curY - 20, 40, 40);
        }

        // PHASE 4: VA CHẠM NỔ TUNG DƯỚI ĐẤT (Frame 46 -> 60)
        if (counter > 45) {
            int localCount = counter - 45;
            float alpha = Math.max(0f, 1.0f - (localCount / 15f));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // 1. Ngôi sao 8 cánh hệ Fighting (Dùng 2 hình vuông chồng lên nhau)
            java.awt.geom.AffineTransform oldAt = g2.getTransform();
            g2.translate(defCx, defCy);

            // Xoay nhẹ ngôi sao khi nổ
            g2.rotate(Math.toRadians(localCount * 3));
            int starSize = 50 + localCount * 5;

            g2.setColor(fightOrange);
            g2.fillRect(-starSize/2, -starSize/2, starSize, starSize); // Hình vuông 1
            g2.rotate(Math.toRadians(45));
            g2.fillRect(-starSize/2, -starSize/2, starSize, starSize); // Hình vuông 2 xoay chéo

            g2.setTransform(oldAt); // Trả lại tọa độ

            // 2. Lõi vụ nổ
            g2.setColor(flashWhite);
            g2.fillOval(defCx - 30, defCy - 30, 60, 60);

            // 3. Sóng xung kích chấn động bung ra
            g2.setColor(fightRed);
            g2.setStroke(new BasicStroke(6));
            int waveR = localCount * 10;
            g2.drawOval(defCx - waveR, defCy - waveR, waveR * 2, waveR * 2);
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    // =======================================================
    // HÀM VFX ĐỘC LẬP CHO CHIÊU TRIPLE KICK (167)
    // =======================================================
    public static void drawTripleKick(Graphics2D g2, int dx, int dy, int counter) {
        // Chia 60 frame thành 3 giai đoạn (mỗi giai đoạn 20 frame)
        int phase = counter / 20;
        int t = counter % 20;

        if (phase > 2) return; // Kết thúc sau 3 cú đá

        Composite oldComp = g2.getComposite();

        // Cú sau mạnh và to hơn cú trước
        int size = 50 + (phase * 25);
        int angleOffset = 0;
        Color kickColor = Color.WHITE;

        // Thiết lập hướng đá và màu sắc cho từng nhịp
        if (phase == 0) {
            angleOffset = 45; // Đá hất từ dưới lên
            kickColor = utils.GameUtils.getColor(220, 220, 220); // Trắng xám
        } else if (phase == 1) {
            angleOffset = -45; // Đá tạt từ trên xuống
            kickColor = utils.GameUtils.getColor(255, 200, 50);  // Vàng cam
        } else if (phase == 2) {
            angleOffset = 0;   // Đá thẳng sấm sét
            kickColor = utils.GameUtils.getColor(255, 50, 50);   // Đỏ rực
        }

        // 1. Nửa đầu nhịp (0-8): Vung chân tạo vệt gió (Sweep Arc)
        if (t < 8) {
            float progress = t / 8f;
            g2.setStroke(new BasicStroke(4 + phase * 3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(kickColor);

            int sweepAngle = (int)(180 * progress);
            int startAngle = angleOffset - 90;

            // Vẽ cung chém của cú đá
            g2.drawArc(dx - size / 2, dy - size / 2, size, size, startAngle, sweepAngle);
        }
        // 2. Nửa sau nhịp (8-20): Chạm mục tiêu nổ tia lửa
        else if (t < 20) {
            float fade = 1.0f - ((t - 8) / 12f);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fade));

            // Tâm chấn nổ chớp nhoáng
            if (t < 12) {
                g2.setColor(Color.WHITE);
                g2.fillOval(dx - size / 4, dy - size / 4, size / 2, size / 2);
            }

            // Vòng sóng xung kích lan ra
            g2.setColor(kickColor);
            g2.setStroke(new BasicStroke(3 + phase));
            int shockWaveSize = size + (t * 4);
            g2.drawOval(dx - shockWaveSize / 2, dy - shockWaveSize / 2, shockWaveSize, shockWaveSize);

            // Tia lửa văng tung tóe
            for (int i = 0; i < 5; i++) {
                double angle = (i * Math.PI * 2 / 5) + angleOffset;
                int sparkDist = size / 2 + (t * 5);
                int sx = dx + (int)(Math.cos(angle) * sparkDist);
                int sy = dy + (int)(Math.sin(angle) * sparkDist);

                g2.fillOval(sx - 4, sy - 4, 8 + phase * 2, 8 + phase * 2);
            }
            g2.setComposite(oldComp);
        }
    }




}
