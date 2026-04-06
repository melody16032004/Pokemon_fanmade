package Battle.VFX.Type;

import utils.GameUtils;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;

import static Battle.VFX.VFXHelper.*;

public class FireVFX {
    /// =======================================================
    /// 3. CHIÊU EMBER (ID 52) - NHỮNG ĐỐM LỬA NHỎ NẢY LÊN
    /// =======================================================
    public static void drawEmber(Graphics2D g2, int cx, int cy, int counter) {
        java.util.Random random = new java.util.Random(52); // Seed cố định
        int numEmbers = 5; // Chỉ có 5 cục lửa thôi

        for (int i = 0; i < numEmbers; i++) {
            double startSpeedX = (random.nextDouble() - 0.5) * 6.0;
            double startSpeedY = -(random.nextDouble() * 8.0 + 5.0);

            // Quỹ đạo Parabol: Bắn lên rồi rớt xuống
            double x = cx + startSpeedX * counter;
            double y = cy + startSpeedY * counter + 0.3 * counter * counter; // Có trọng lực kéo xuống

            int size = Math.max(0, 20 - counter / 2);
            float alpha = Math.max(0, 1.0f - counter / 45f);

            if (size > 0 && alpha > 0.01f) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                g2.setColor(GameUtils.getColor(255, 100, 0)); // Cam lửa
                g2.fillOval((int)x - size/2, (int)y - size/2, size, size);
                g2.setColor(Color.YELLOW); // Lõi vàng
                g2.fillOval((int)x - size/4, (int)y - size/4, size/2, size/2);
            }
        }
    }

    /// =======================================================
    /// ID 53: FLAMETHROWER (PHUN LỬA)
    /// Hiệu ứng: Phun một luồng lửa dày đặc, dập dềnh và rực rỡ
    /// với các lớp màu trắng-vàng-cam và hạt tàn lửa bay tán loạn.
    /// =======================================================
    public static void drawFlamethrower(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int totalFrames = 60; // Chiêu kéo dài 1 giây
        if (counter >= totalFrames) return;

        // Tính góc phun lửa và khoảng cách
        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);
        double distance = Math.hypot(defCx - atkCx, defCy - atkCy);

        // ==========================================
        // TÍNH TOÁN QUY MÔ VÀ ĐỘ MỜ THEO THỜI GIAN
        // ==========================================
        float prog = counter / (float)totalFrames;
        int alpha;
        if (prog < 0.2f) alpha = (int)(255 * (prog / 0.2f)); // Hiện rõ dần
        else if (prog > 0.8f) alpha = (int)(255 * (1.0f - (prog - 0.8f) / 0.2f)); // Mờ dần
        else alpha = 255;
        alpha = Math.max(0, Math.min(255, alpha));

        java.awt.geom.AffineTransform oldXForm = g2.getTransform();
        g2.translate(atkCx, atkCy); // Dời trục tọa độ về nòng súng
        g2.rotate(angle); // Xoay nòng súng thẳng vào đối thủ

        // ==========================================
        // 1. VẼ LUỒNG LỬA CHÍNH (CORE FLAME)
        // Dập dềnh và rực rỡ
        // ==========================================
        int numSegments = 30; // Chia luồng lửa thành nhiều phân đoạn
        float segmentLength = (float)(distance / numSegments);

        for (int i = 0; i < numSegments; i++) {
            float segProg = i / (float)numSegments;
            float segTimeProg = (counter + i * 1.5f) / 20.0f; // Thời gian riêng cho phân đoạn

            // Luồng lửa nở to dần theo khoảng cách và thời gian
            int baseWidth = 40 + (int)(i * 2);
            int currentWidth = (int)(baseWidth * (1.0f + 0.3f * Math.sin(segTimeProg * Math.PI * 0.8f)));

            // Phập phồng nhẹ (Wobble)
            int wobble = (int)(20 * Math.sin(segTimeProg * Math.PI * 0.5f));

            if (currentWidth > 0 && alpha > 0) {
                // Lớp 1: Hào quang đỏ rực ngoài cùng
                g2.setColor(GameUtils.getColor(255, 69, 0, alpha / 2)); // Orange Red
                g2.fillOval((int)(i * segmentLength), -currentWidth/2 + wobble, (int)segmentLength + 5, currentWidth);

                // Lớp 2: Lõi năng lượng vàng ánh kim
                g2.setColor(GameUtils.getColor(255, 215, 0, alpha)); // Gold
                g2.fillOval((int)(i * segmentLength) + 5, -currentWidth/3 + wobble, (int)segmentLength + 5, currentWidth * 2/3);

                // Lớp 3: Tâm chói sáng trắng
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                g2.fillOval((int)(i * segmentLength) + 10, -currentWidth/6 + wobble, (int)segmentLength + 5, currentWidth / 3);
            }
        }

        // ==========================================
        // 2. VỤ NỔ CHÓI LÓA TẠI MỤC TIÊU (IMPACT BLAST)
        // Trùng hợp với thời điểm lửa đập vào người (trễ khoảng 10-15 frame)
        // ==========================================
        if (counter > 15 && distance > 0) {
            float blastProg = (counter - 15) / 45.0f; // 0.0 -> 1.0

            if (blastProg < 0.6f) { // Vụ nổ chính
                g2.translate(distance, 0); // Dời trục tọa độ từ nòng súng sang mặt đối thủ

                // Vụ nổ to dần rồi xẹp
                int blastAlpha;
                if (blastProg < 0.2f) blastAlpha = (int)(255 * (blastProg / 0.2f));
                else blastAlpha = (int)(255 * (1.0f - (blastProg - 0.2f) / 0.4f));
                blastAlpha = Math.max(0, Math.min(255, blastAlpha));

                int blastSize = (int)(120 * blastProg + (int)(Math.random() * 30)); // Giật rung

                // Hào quang vụ nổ trắng chói
                g2.setColor(GameUtils.getColor(255, 255, 255, blastAlpha));
                g2.fillOval(-blastSize/2, -blastSize/2, blastSize, blastSize);

                // Lõi vụ nổ vàng chanh
                g2.setColor(GameUtils.getColor(255, 255, 0, blastAlpha / 2));
                int coreSize = blastSize * 2/3;
                g2.fillOval(-coreSize/2, -coreSize/2, coreSize, coreSize);
            }
        }

        g2.setTransform(oldXForm); // Trả lại hệ trục tọa độ cũ

        // ==========================================
        // 3. HIỆU ỨNG TÀN LỬA BAY TÁN LOẠN (EMBER PARTICLES)
        // Hiển thị suốt chiêu
        // ==========================================
        int numEmbers = 30;
        float emberAlpha = alpha / 255.0f;

        for (int j = 0; j < numEmbers; j++) {
            float emberTimeProg = (counter - j * 0.8f) / 30.0f;
            if (emberTimeProg > 0 && emberTimeProg < 1.0f) {
                // Hạt bay xéo theo hướng phun
                int startX = atkCx + (int)(distance * emberTimeProg);
                int startY = atkCy + (int)((defCy - atkCy) * emberTimeProg);

                // Tán loạn nhẹ
                int scatter = (int)(Math.sin(counter * 0.3 + j) * 40);

                // Trộn màu vàng và cam
                if (j % 2 == 0) g2.setColor(GameUtils.getColor(255, 215, 0, (int)(200 * (1.0f - emberTimeProg) * emberAlpha)));
                else g2.setColor(GameUtils.getColor(255, 140, 0, (int)(200 * (1.0f - emberTimeProg) * emberAlpha)));

                int emberSize = 4 + (j % 4);
                g2.fillOval(startX + scatter - emberSize/2, startY + scatter - emberSize/2, emberSize, emberSize);
            }
        }
    }

    /// =======================================================
    /// ID 83: FIRE SPIN (VÒNG XOÁY LỬA) - VERSION 4.0 (TỰ ĐỘNG SCALE ĐỘ RỘNG)
    /// =======================================================
    public static void drawFireSpin(Graphics2D g2, int atkCx, int atkCy, Rectangle defRect, int counter) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int totalFrames = 75;
        if (counter >= totalFrames) return;

        // ==========================================
        // 1. TÍNH TOÁN CÁC THÔNG SỐ CĂN BẢN VÀ SCALING
        // ==========================================
        int defCx = defRect.x + defRect.width / 2;     // Tâm X
        int groundY = defRect.y + defRect.height;      // CẠNH DƯỚI CÙNG (Căn chuẩn mặt đất)

        // --- THUẬT TOÁN SCALE ĐỘ RỘNG ---
        // Sếp có thể tinh chỉnh các hệ số ở đây (x1.3, x1.0, x1.5...)
        int baseRadius = defRect.width / 2;            // Bán kính của chính cái ảnh

        // Bán kính rộng nhất (ở Peak của Helix). Thường lớn hơn Base để "bao quanh"
        // (x1.3 có nghĩa là rộng hơn ảnh 30%)
        int helixPeakRadius = (int)(baseRadius * 1.3f);

        // Bán kính bó sát tối thiểu (ở giữa Helix). Thường bằng Base để "ôm sát"
        // (x1.0 có nghĩa là bó đúng cạnh ảnh)
        int helixMinRadius = (int)(baseRadius * 1.0f);

        // Đảm bảo không quá nhỏ (VD: Nếu Pokemon tẹo, bó quá nhỏ nhìn sẽ phèn)
        helixPeakRadius = Math.max(50, helixPeakRadius);
        helixMinRadius = Math.max(30, helixMinRadius);

        // Bán kính cái đĩa nền neo đúng tâm vào cạnh dưới
        int groundOvalWidth = (int)(helixPeakRadius * 2.0f * 1.1f); // Rộng hơn đỉnh lốc 10%


        // ==========================================
        // 2. GIAI ĐOẠN 1: QUẢ CẦU LỬA BAY TỚI (0 - 18 frame)
        // ==========================================
        if (counter < 18) {
            float flyProg = counter / 18.0f; // 0.0 -> 1.0

            // Bay cong dập dềnh (Lao thẳng vào giữa bụng mục tiêu)
            int defCy = defRect.y + defRect.height / 2; // Giữ nguyên tâm Y của bụng
            int curX = (int) (atkCx + (defCx - atkCx) * flyProg);
            int curY = (int) (atkCy + (defCy - atkCy) * flyProg) + (int)(Math.sin(flyProg * Math.PI) * -35);

            g2.setColor(GameUtils.getColor(255, 69, 0, 180));
            g2.fillOval(curX - 25, curY - 25, 50, 50);

            g2.setColor(GameUtils.getColor(255, 140, 0));
            g2.fillOval(curX - 15, curY - 15, 30, 30);

            g2.setColor(GameUtils.getColor(255, 255, 0));
            g2.fillOval(curX - 8, curY - 8, 16, 16);
        }

        // ==========================================
        // 3. GIAI ĐOẠN 2: LỐC XOÁY LỬA KHỔNG LỒ (12 - 75 frame)
        // TẤT CẢ TỌA ĐỘ ĐÃ ĐƯỢC SCALED THEO defRect.width
        // ==========================================
        if (counter >= 12) {
            float spinProg = (counter - 12) / 63.0f; // 0.0 -> 1.0

            int alpha = 255;
            if (spinProg < 0.15f) alpha = (int)(255 * (spinProg / 0.15f));
            else if (spinProg > 0.85f) alpha = (int)(255 * (1.0f - (spinProg - 0.85f) / 0.15f));
            alpha = Math.max(0, Math.min(255, alpha));

            // Đĩa nền xoáy lửa neo đúng tâm vào cạnh dưới (groundY)
            g2.setColor(GameUtils.getColor(220, 20, 60, alpha / 4));
            g2.fillOval(defCx - groundOvalWidth / 2, groundY - 20, groundOvalWidth, 40);

            int numStreams = 6;
            int numParticlesPerStream = 16;

            for (int s = 0; s < numStreams; s++) {
                for (int p = 0; p < numParticlesPerStream; p++) {

                    float heightProg = (float) p / numParticlesPerStream;
                    double angle = (counter * 0.5) + (s * Math.PI * 2 / numStreams) + (p * 0.4);

                    // --- ÁP DỤNG SCALE THUẬT TOÁN HELIX ---
                    int radius = (int)(helixPeakRadius * Math.sin(heightProg * Math.PI));

                    // Đảm bảo không bó quá chặt ở giữa lốc (Neo vào MinRadius đã scale)
                    if (heightProg > 0.2f && heightProg < 0.8f) {
                        radius = Math.max(helixMinRadius, radius);
                    }

                    // Tọa độ đã được nhân với Radius động
                    int px = defCx + (int)(radius * Math.cos(angle));

                    // Lốc bốc từ sát cạnh dưới (groundY) lên đỉnh (Sếp có thể dìm/nâng bằng p * 13)
                    int py = groundY - (p * 13) + (int)(radius * 0.3 * Math.sin(angle));

                    // Kích thước hạt lửa cũng nên Scale nhẹ theo Width (optional, nhưng nhìn mượt hơn)
                    float particleScaleFactor = defRect.width / 120.0f; // Standard là 120px
                    particleScaleFactor = Math.max(0.6f, Math.min(1.5f, particleScaleFactor)); // Giới hạn Scale

                    int baseSize = (int)(15.0f * particleScaleFactor);
                    int size = baseSize + (int)(Math.sin(counter * 0.6 + p) * 7) - (int)(heightProg * 8);
                    size = Math.max(5, size);

                    // Trộn màu
                    if (p % 3 == 0) g2.setColor(GameUtils.getColor(220, 20, 60, alpha));
                    else if (p % 2 == 0) g2.setColor(GameUtils.getColor(255, 140, 0, alpha));
                    else g2.setColor(GameUtils.getColor(255, 215, 0, alpha));

                    g2.fillOval(px - size/2, py - size/2, size, size);
                }
            }

            // ==========================================
            // 4. TÀN LỬA VĂNG LÊN TRỜI (EMBERS)
            // TỌA ĐỘ CŨNG ĐƯỢC SCALED
            // ==========================================
            int numEmbers = 16;
            for (int e = 0; e < numEmbers; e++) {
                // Bay tàn lửa trong bán kính helixPeakRadius
                int ex = defCx + (int)(Math.cos(counter * 0.25 + e) * helixPeakRadius * 0.6f);

                // Tàn lửa bốc từ mặt đất (groundY) lên
                int ey = groundY - (int)(spinProg * 250) + (e * 15);

                ex += (int)(Math.sin(counter * 0.15 + e) * helixPeakRadius * 0.3f);

                int eSize = 4 + (e % 4);
                g2.setColor(GameUtils.getColor(255, 200, 0, alpha));
                g2.fillOval(ex, ey, eSize, eSize);
            }
        }
    }

    /// =======================================================
    /// CHIÊU 7: FIRE PUNCH (CÚ ĐẤM LỬA)
    /// Nắm đấm bọc trong ngọn lửa rực rỡ lao tốc độ cao đến mục tiêu.
    /// Khi va chạm tạo ra một vụ nổ nhiệt kèm theo các tàn lửa (ember)
    /// bay tung tóe và bốc dần lên cao.
    /// =======================================================
    public static void drawFirePunch(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 45; // Chiêu dứt khoát, nổ mạnh

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // BẢNG MÀU HỆ LỬA
        Color fireYellow = GameUtils.getColor(255, 250, 150, 240);
        Color fireOrange = GameUtils.getColor(255, 150, 0, 230);
        Color fireRed = GameUtils.getColor(220, 40, 0, 200);

        float flyP = clampProgress(counter, 0, 15);
        float hitP = clampProgress(counter, 15, maxFrames);

        // =======================================================
        // PHASE 1: NẮM ĐẤM LỬA LAO TỚI (Frame 0 - 15)
        // =======================================================
        if (flyP > 0 && flyP < 1.0f) {
            int curX = (int) GameUtils.lerp(atkCx, defCx, flyP);
            int curY = (int) GameUtils.lerp(atkCy, defCy, flyP);

            // 1. TÍNH TOÁN GÓC XOAY THEO HƯỚNG BAY
            double dx = defCx - atkCx;
            double dy = defCy - atkCy;
            double angle = Math.atan2(dy, dx); // Góc vector từ Ta đến Địch

            // 2. Vệt lửa kéo dài theo quỹ đạo (Đuôi lửa)
            g2.setStroke(GameUtils.getStroke(25f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(fireRed);
            g2.drawLine(atkCx, atkCy, curX, curY);

            g2.setStroke(GameUtils.getStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(fireYellow);
            g2.drawLine(atkCx, atkCy, curX, curY);

            // 3. [CẬP NHẬT CHÍNH]: VẼ NẮM ĐẤM PHẢI RA HÌNH NẮM ĐẤM
            AffineTransform oldTransform = g2.getTransform(); // Lưu trạng thái gốc

            // Di chuyển và xoay toàn bộ hệ trục tọa độ theo hướng đấm
            g2.translate(curX, curY);
            g2.rotate(angle);

            // --- ĐỊNH HÌNH CÚ ĐẤM (PROCEDURAL FIST SHAPE) ---
            // Vẽ bằng Path2D, lấy gốc tọa độ (0,0) làm tâm nắm đấm
            Path2D.Double fistPath = new Path2D.Double();
            // Phần cổ tay/lòng bàn tay
            fistPath.moveTo(-25, -15);
            fistPath.lineTo(-25, 15);
            fistPath.curveTo(-15, 20, 5, 20, 15, 15);
            // Các ngón tay khum lại (Knuckles) hướng về phía trước (trục X dương)
            fistPath.curveTo(25, 10, 28, 5, 28, 0);   // Ngón giữa
            fistPath.curveTo(28, -5, 25, -10, 15, -15); // Ngón trỏ
            fistPath.curveTo(5, -20, -15, -20, -25, -15);
            fistPath.closePath();

            // --- VẼ LỬA BÊN TRONG NẮM ĐẤM ---
            // Dùng Radial Gradient tô từ tâm nắm đấm (trắng nóng nhất) ra rìa (đỏ)
            // Focus gần phần các đốt ngón tay (Knuckles)
            RadialGradientPaint fistFirePaint = new RadialGradientPaint(
                    new Point2D.Double(10, 0), // Tâm lửa ở phần knuckles
                    35, // Bán kính lửa
                    new float[]{0.0f, 0.3f, 0.6f, 1.0f},
                    new Color[]{Color.WHITE, fireYellow, fireOrange, fireRed}
            );
            g2.setPaint(fistFirePaint);
            g2.fill(fistPath);

            // Thêm viền sáng (Glow) cho cú đấm rựcỡ hơn
            g2.setColor(GameUtils.getColor(255, 255, 200, 150));
            g2.setStroke(GameUtils.getStroke(3f));
            g2.draw(fistPath);

            g2.setTransform(oldTransform); // Khôi phục lại hệ trục tọa độ gốc
        }

        // =======================================================
        // PHASE 2: VA CHẠM VÀ BÙNG NỔ (Frame 15 - 45) -> Giữ nguyên logic nổ
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(7); // Khóa quỹ đạo nổ của tàn lửa

            int alpha = (int) (255 * (1.0f - hitP));
            if (alpha > 0) {
                // 1. Vụ nổ ánh sáng tại tâm
                int explodeR = (int) (70 * easeOutQuart(hitP));

                RadialGradientPaint blastPaint = new RadialGradientPaint(
                        new Point(defCx, defCy), explodeR + 10,
                        new float[]{0.0f, 0.4f, 1.0f},
                        new Color[]{
                                GameUtils.getColor(255, 255, 255, alpha),
                                GameUtils.getColor(255, 120, 0, alpha),
                                GameUtils.getColor(200, 30, 0, 0)
                        }
                );
                g2.setPaint(blastPaint);
                g2.fillOval(defCx - explodeR, defCy - explodeR, explodeR * 2, explodeR * 2);

                // 2. Tàn lửa văng tung tóe (Embers) bay ngược lên cao
                int numEmbers = 15;
                for (int i = 0; i < numEmbers; i++) {
                    double angle = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    double speed = 4 + GameUtils.vfxRandomInt(6);
                    double dist = speed * (counter - 15);

                    int emberX = (int) (defCx + dist * Math.cos(angle));
                    int emberY = (int) (defCy + dist * Math.sin(angle) - (dist * 0.8)); // Trọng lực ngược

                    int eSize = 4 + GameUtils.vfxRandomInt(8);
                    eSize = (int) (eSize * (1.0f - hitP)); // Nhỏ dần theo thời gian

                    if (eSize > 0) {
                        g2.setColor(i % 2 == 0 ? fireYellow : fireOrange);
                        g2.fillOval(emberX - eSize / 2, emberY - eSize / 2, eSize, eSize);
                    }
                }
            }
        }
    }

    /// =======================================================
    /// 126. FIRE BLAST - ĐẠI CHỮ BỘC (HỆ FIRE - SPECIAL)
    /// =======================================================
    public static void drawFireBlast(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Palette màu lửa Special nóng nhất
        Color cWhite = utils.GameUtils.getColor(255, 255, 255, 220); // Lõi nóng nhất
        Color cYellow = utils.GameUtils.getColor(255, 230, 100);
        Color cOrange = utils.GameUtils.getColor(255, 120, 0);
        Color cRed = utils.GameUtils.getColor(220, 20, 0);
        Color cSmoke = utils.GameUtils.getColor(50, 30, 30, 150); // Khói đen

        // PHẦN 1: QUẢ CẦU / KÝ TỰ ĐẠI (大) BAY ĐI (Frame 0 -> 35)
        if (counter <= 35) {
            float projProgress = Math.min(1.0f, counter / 30f);

            // Tọa độ hiện tại của tâm ngọn lửa
            int curX = atkCx + (int)((defCx - atkCx) * projProgress);
            int curY = atkCy + (int)((defCy - atkCy) * projProgress);

            // Độ mờ: Xuất hiện nhanh, biến mất khi nổ
            float projAlpha = (counter < 5) ? counter / 5f : (counter > 30) ? 1.0f - (counter - 30)/5f : 1.0f;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, projAlpha));

            if (counter < 10) {
                // Phase tích tụ: Quả cầu lửa nén
                int coreSize = counter * 6;
                g2.setColor(cYellow);
                g2.fillOval(atkCx - coreSize/2, atkCy - coreSize/2, coreSize, coreSize);
                g2.setColor(cWhite);
                g2.fillOval(atkCx - coreSize/4, atkCy - coreSize/4, coreSize/2, coreSize/2);
            } else {
                // Phase bay: Định hình chữ "ĐẠI" (大)
                java.awt.geom.AffineTransform oldAt = g2.getTransform();
                g2.translate(curX, curY);
                // Xoay nhẹ khi bay tạo cảm giác động
                g2.rotate(Math.toRadians(counter * 2 - 20));

                int size = 30 + counter; // Chữ to dần khi bay

                // Vẽ chữ "大" bằng 3 nét cọ lửa dày
                g2.setStroke(new BasicStroke(size / 4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                // 1. Viền đỏ ngoài cùng
                g2.setColor(cRed);
                drawKanjiDai(g2, size + 4);

                // 2. Lõi cam trung tâm
                g2.setStroke(new BasicStroke(size / 6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(cOrange);
                drawKanjiDai(g2, size);

                // 3. Highlight vàng nóng
                g2.setStroke(new BasicStroke(size / 12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(cYellow);
                drawKanjiDai(g2, size - 4);

                g2.setTransform(oldAt);
            }
        }

        // PHẦN 2: VỤ NỔ CHẤN ĐỘNG (Frame 30 -> 60)
        if (counter >= 30) {
            int expCount = counter - 30;
            float expProgress = expCount / 30f;
            float expAlpha = 1.0f - expProgress;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, expAlpha));

            // 1. Sóng chấn động lửa tản ra (Radial Expansion)
            int blastRad = 50 + expCount * 8;
            RadialGradientPaint pBlast = new RadialGradientPaint(
                    new Point(defCx, defCy),blastRad,
                    new float[]{0.0f, 0.2f, 0.6f, 1.0f},
                    new Color[]{cWhite, cYellow, cOrange, utils.GameUtils.getColor(200, 0, 0, 0)}
            );
            g2.setPaint(pBlast);
            g2.fillOval(defCx - blastRad, defCy - blastRad, blastRad * 2, blastRad * 2);

            // 2. Nền đất nung đỏ (Ground Scorch)
            g2.setColor(utils.GameUtils.getColor(255, 50, 0, (int)(150 * expAlpha)));
            int scorchW = 150 + expCount * 2;
            int scorchH = 60 + expCount;
            g2.fillOval(defCx - scorchW/2, defCy + 10, scorchW, scorchH); // Nằm dưới chân

            // 3. Tàn lửa (Embers) và Khói bay lên
            for (int i = 0; i < 15; i++) {
                // Bay tản ra loạn xạ
                double ang = Math.toRadians(i * 24 + expCount * 5);
                float dist = 30 + expCount * (4 + i%3);
                int pX = defCx + (int)(Math.cos(ang) * dist);
                int pY = defCy - (int)(Math.sin(ang) * dist) - (expCount * 2); // Bay lên cao

                float pAl = Math.max(0, expAlpha - (i*0.02f));
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, pAl));

                if (i % 3 == 0) {
                    // Khói đen
                    g2.setColor(cSmoke);
                    int sSize = 20 + i + expCount/2;
                    g2.fillOval(pX - sSize/2, pY - sSize/2, sSize, sSize);
                } else {
                    // Tàn lửa đỏ/vàng
                    g2.setColor((i%2==0) ? cYellow : cRed);
                    int eSize = 6 + (i%3);
                    g2.fillRect(pX - eSize/2, pY - eSize/2, eSize, eSize);
                }
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// HÀM VFX ĐỘC LẬP CHO CHIÊU FLAME WHEEL (172)
    /// =======================================================
    public static void drawFlameWheel(Graphics2D g2, int ax, int ay, int dx, int dy, int counter) {
        Composite oldComp = g2.getComposite();

        // GIAI ĐOẠN 1 (Frame 0-20): Bọc lửa quanh người và bắt đầu xoay (Ignition)
        if (counter < 20) {
            float progress = counter / 20f;
            int radius = (int)(60 * progress);
            int spinAngle = counter * 25; // Góc xoay tít thò lò

            // Vẽ vòng bánh xe lửa (Flame Wheel)
            g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // 3 lớp lửa đan xen: Đỏ, Cam, Vàng
            g2.setColor(utils.GameUtils.getColor(255, 50, 0));
            g2.drawArc(ax - radius/2, ay - radius/2, radius, radius, spinAngle, 120);
            g2.drawArc(ax - radius/2, ay - radius/2, radius, radius, spinAngle + 180, 120);

            g2.setColor(utils.GameUtils.getColor(255, 150, 0));
            g2.drawArc(ax - radius/2 + 5, ay - radius/2 + 5, radius - 10, radius - 10, -spinAngle, 150);

            g2.setColor(utils.GameUtils.getColor(255, 255, 0));
            g2.fillOval(ax - radius/4, ay - radius/4, radius/2, radius/2); // Lõi Vàng chói
        }
        // GIAI ĐOẠN 2 (Frame 20-45): Lăn bánh xe tông vào kẻ địch (Charge)
        else if (counter < 45) {
            int t = counter - 20;
            float progress = t / 25f;
            int currentX = ax + (int) ((dx - ax) * progress);
            int currentY = ay + (int) ((dy - ay) * progress);

            int spinAngle = counter * 35; // Xoay cực nhanh lúc di chuyển
            int radius = 60;

            // Vệt lửa kéo dài ở đuôi (Trail)
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
            g2.setStroke(new BasicStroke(25, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(utils.GameUtils.getColor(255, 100, 0));
            g2.drawLine(ax, ay, currentX, currentY);
            g2.setComposite(oldComp);

            // Bánh xe lửa đang lăn vù vù
            g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            g2.setColor(utils.GameUtils.getColor(255, 50, 0));
            g2.drawArc(currentX - radius/2, currentY - radius/2, radius, radius, spinAngle, 120);
            g2.drawArc(currentX - radius/2, currentY - radius/2, radius, radius, spinAngle + 180, 120);

            g2.setColor(utils.GameUtils.getColor(255, 150, 0));
            g2.drawArc(currentX - radius/2 + 5, currentY - radius/2 + 5, radius - 10, radius - 10, -spinAngle, 150);

            g2.setColor(utils.GameUtils.getColor(255, 255, 0));
            g2.fillOval(currentX - 15, currentY - 15, 30, 30);
        }
        // GIAI ĐOẠN 3 (Frame 45-60): Va chạm và bùng nổ (Explosion)
        else if (counter <= 60) {
            int t = counter - 45;
            float fade = 1.0f - (t / 15f);
            if (fade < 0f) fade = 0f;

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fade));

            // Vụ nổ lửa lan rộng dần từ trong ra ngoài
            int explodeRadius = 60 + t * 6;
            g2.setColor(utils.GameUtils.getColor(255, 50, 0)); // Lớp ngoài Đỏ
            g2.fillOval(dx - explodeRadius/2, dy - explodeRadius/2, explodeRadius, explodeRadius);

            int innerRadius = 40 + t * 4;
            g2.setColor(utils.GameUtils.getColor(255, 150, 0)); // Lớp giữa Cam
            g2.fillOval(dx - innerRadius/2, dy - innerRadius/2, innerRadius, innerRadius);

            int coreRadius = 20 + t * 2;
            g2.setColor(utils.GameUtils.getColor(255, 255, 0)); // Lõi Vàng chói
            g2.fillOval(dx - coreRadius/2, dy - coreRadius/2, coreRadius, coreRadius);

            // Bụi lửa văng tung tóe ra xung quanh
            for(int i = 0; i < 6; i++) {
                double angle = Math.toRadians(i * 60 + (t * 5));
                int sparkDist = explodeRadius/2 + t * 3;
                int sx = dx + (int)(Math.cos(angle) * sparkDist);
                int sy = dy + (int)(Math.sin(angle) * sparkDist);

                g2.setColor(Color.YELLOW);
                g2.fillOval(sx - 5, sy - 5, 10, 10);
            }
        }

        g2.setComposite(oldComp);
    }








}
