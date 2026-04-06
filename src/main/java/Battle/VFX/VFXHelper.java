package Battle.VFX;

import Battle.BattleManager;
import Battle.Weather;
import utils.GameUtils;

import java.awt.*;

public class VFXHelper {
    // =======================================================
    // HÀM VẼ DÂY LEO KÝ SINH TỒN TẠI LIÊN TỤC TRÊN SÂN
    // =======================================================
    public static void drawSeededEffect(Graphics2D g2, int cx, int cy, int tick) {
        Composite oldComposite = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.85f));

        // Nhịp thở của cây (Chỉ nhúc nhích 2 pixel cho tự nhiên)
        int pulse = (int)(Math.sin(tick * 0.1) * 2);

        // Góc cố định 280 (khớp với lúc hoạt ảnh kết thúc)
        draw3DVines(g2, cx, cy, 280, pulse);

        // Hạt năng lượng bay lên liên tục
        g2.setColor(GameUtils.getColor(152, 251, 152, 180));
        for(int i = 0; i < 3; i++) {
            int floatY = (tick * 2 + i * 35) % 100;
            int ox = cx - 40 + (i * 40) + (int)(Math.sin(tick * 0.1 + i) * 10);
            int oy = cy + 40 - floatY;
            g2.fillOval(ox, oy, 6, 6);
        }

        g2.setComposite(oldComposite);
    }
    // =======================================================
    // [HÀM HỖ TRỢ] VẼ DÂY LEO 3D CÓ ĐỔ BÓNG VÀ LÁ CÂY TỰ NHIÊN
    // =======================================================
    public static void draw3DVines(Graphics2D g2, int cx, int cy, int extAngle, int pulse) {
        Stroke oldStroke = g2.getStroke();

        int[][] arcs = {
                // x Offset, y Offset, width, height, startAngle, sweepMult
                {-55, -40, 110, 80, -45, 1},   // Dây 1: Bụng
                {-45, -70, 90, 140, 135, 1},   // Dây 2: Dọc trái
                {-65, -20, 130, 50, 180, -1},  // Dây 3: Ngang
                {-20, -60, 80, 110, 45, 1}     // Dây 4: Dọc phải
        };

        // LỚP 1: VẼ VIỀN TỐI (SHADOW / BORDER) ĐỂ TẠO CẢM GIÁC 3D
        g2.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(GameUtils.getColor(0, 50, 0)); // Xanh rêu cực tối
        for (int[] a : arcs) {
            g2.drawArc(cx + a[0] - pulse/2, cy + a[1] - pulse/2, a[2] + pulse, a[3] + pulse, a[4], extAngle * a[5]);
        }

        // LỚP 2: VẼ LÕI SÁNG (CORE VINE) NẰM ĐÈ LÊN TRÊN
        g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(GameUtils.getColor(34, 139, 34)); // Xanh lá thân cây
        for (int[] a : arcs) {
            g2.drawArc(cx + a[0] - pulse/2, cy + a[1] - pulse/2, a[2] + pulse, a[3] + pulse, a[4], extAngle * a[5]);
        }

        // LỚP 3: VẼ LÁ CÂY (Chỉ mọc ra khi dây đã quấn gần xong)
        if (extAngle > 150) {
            java.util.Random rand = new java.util.Random(73); // Cố định seed
            g2.setColor(GameUtils.getColor(50, 205, 50)); // Xanh mạ non

            for(int i = 0; i < 8; i++) {
                double angle = i * (Math.PI * 2 / 8);
                int dist = 45 + rand.nextInt(15) + pulse;
                int lx = cx + (int)(Math.cos(angle) * dist);
                int ly = cy + (int)(Math.sin(angle) * dist);

                // Vẽ chiếc lá xéo
                g2.fillOval(lx - 6, ly - 3, 12, 6);

                // Vẽ gân lá bên trong
                g2.setColor(GameUtils.getColor(0, 100, 0));
                g2.setStroke(new BasicStroke(1));
                g2.drawLine(lx - 4, ly, lx + 4, ly);
                g2.setColor(GameUtils.getColor(50, 205, 50)); // Trả lại màu lá
            }
        }
        g2.setStroke(oldStroke);
    }

    public static Color getPsychicColor(float alpha) {
        // Tím Neon chói
        return GameUtils.getColor(1.0f, 0.2f, 1.0f, Math.max(0f, Math.min(1.0f, alpha)));
    }

    /// =======================================================
    ///
    /// 8. DEFAULT (HÀM DỰ PHÒNG NẾU QUÊN CODE CHIÊU)
    ///
    /// =======================================================
    public static void drawDefaultHit(Graphics2D g2, int cx, int cy, Rectangle targetRect, int counter) {
        int radius = counter * 5;
        float alpha = Math.max(0, 1.0f - counter/30f);
        if (radius < targetRect.width && alpha > 0) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(Color.WHITE);
            g2.fillOval(cx - radius/2, cy - radius/2, radius, radius);
        }
    }

    /// =======================================================
    /// HÀM HỖ TRỢ: VẼ BÀN TAY HOẠT HÌNH
    /// =======================================================
    public static void drawCartoonGlove(Graphics2D g2, int cx, int cy, boolean isRight) {
        g2.setColor(Color.WHITE);

        // Lòng bàn tay (Hình Ovan)
        g2.fillOval(cx - 12, cy - 15, 24, 30);

        // Ngón cái (Chĩa vào trong tâm)
        int thumbDir = isRight ? -1 : 1;
        g2.fillOval(cx + (12 * thumbDir) - 6, cy - 5, 12, 16);

        // 3 ngón tay vểnh lên
        g2.fillOval(cx - 10, cy - 25, 8, 18);
        g2.fillOval(cx - 2, cy - 28, 8, 20);
        g2.fillOval(cx + 6, cy - 24, 8, 18);

        // Kẻ viền đen cho mượt mắt
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));
        g2.drawOval(cx - 12, cy - 15, 24, 30);
    }

    /// =======================================================
    /// VFX TÀN DƯ MÀN KHÓI (BAY LƠ LỬNG VĨNH VIỄN)
    /// Dùng biến timeCounter của game để lặp lại liên tục
    /// =======================================================
    public static void drawPersistentSmoke(Graphics2D g2, int cx, int cy, int globalCounter) {
        int numWisps = 6;
        for(int i = 0; i < numWisps; i++) {
            // Tản mạn xung quanh chân mục tiêu
            int offsetX = (int)(Math.cos(i * 2.0) * 50);
            int offsetY = (int)(Math.sin(i * 2.0) * 30);

            // Dùng phép chia dư (%) để khói cứ bay lên cao rồi tự động reset lại ở dưới chân (Loop)
            int localCounter = (globalCounter + i * 25) % 150;
            float loopProg = localCounter / 150.0f; // 0.0 -> 1.0

            // Khói bay dập dềnh sang 2 bên
            int driftX = (int)(Math.sin(globalCounter * 0.05 + i) * 20);
            // Khói bốc thẳng lên trời 120px
            int driftY = (int)(loopProg * -120);

            int drawX = cx + offsetX + driftX;
            int drawY = cy + offsetY + driftY;
            int size = 30 + (i * 10) + (int)(loopProg * 30); // Càng bay lên cao càng phình to ra

            // Alpha mờ dần: Hiện rõ ở đầu chu kỳ, mờ tịt khi lên cao
            int alpha;
            if (loopProg < 0.2f) alpha = (int)(150 * (loopProg / 0.2f)); // Fade in
            else alpha = (int)(150 * (1.0f - (loopProg - 0.2f) / 0.8f)); // Fade out
            alpha = Math.max(0, Math.min(255, alpha));

            // Trộn màu Xám và Xám đậm
            if (i % 2 == 0) g2.setColor(GameUtils.getColor(60, 60, 60, alpha));
            else g2.setColor(GameUtils.getColor(30, 30, 30, alpha));

            g2.fillOval(drawX - size/2, drawY - size/2, size, size);
        }
    }

    /// =======================================================
    /// Hàm hỗ trợ vẽ 1 con mắt Quỷ Đỏ giận dữ (Đã được xoay hướng)
    /// =======================================================
    public static void drawAngryEye(Graphics2D g2, int width, int height, int alpha) {
        // Hào quang đỏ rực quanh mắt
        g2.setColor(GameUtils.getColor(255, 0, 0, alpha / 2));
        g2.fillOval(-width/2 - 10, -height/2 - 10, width + 20, height + 20);

        // Tròng mắt Vàng chanh / Đỏ cam quỷ dị
        g2.setColor(GameUtils.getColor(255, 69, 0, alpha)); // Orange Red
        g2.fillOval(-width/2, -height/2, width, height);
        g2.setColor(GameUtils.getColor(255, 215, 0, alpha)); // Sclera Vàng
        g2.fillOval(-width/2 + 4, -height/2 + 4, width - 8, height - 8);

        // Đồng tử xếch dọc (Slit pupil - giống mắt rắn/rồng)
        g2.setColor(GameUtils.getColor(0, 0, 0, alpha));
        g2.fillOval(-3, -height/2 + 2, 6, height - 4);

        // Mí mắt cau có (Vẽ một đa giác đen đè lên nửa trên của mắt để tạo độ sắc/hung dữ)
        g2.setColor(GameUtils.getColor(20, 10, 30, alpha));
        Polygon eyebrow = new Polygon();
        eyebrow.addPoint(-width/2 - 5, -height/2 - 5); // Đỉnh trái
        eyebrow.addPoint(width/2 + 5, -height/2 + 5);  // Kéo xéo xuống đỉnh phải
        eyebrow.addPoint(width/2 + 5, -height);        // Góc trên cùng
        eyebrow.addPoint(-width/2 - 5, -height);
        g2.fillPolygon(eyebrow);
    }

    // =======================================================
    // VẼ HOẠT ẢNH LÚC VỪA THI TRIỂN GỌI THỜI TIẾT
    // =======================================================
    public static void drawWeatherCast(Graphics2D g2, int cx, int cy, int counter) {
        // Cấu trúc thời gian: Tổng 60 frame
        // 0-15: Tụ lực (Fade in)
        // 15-45: Duy trì cột sáng
        // 45-60: Tan biến (Fade out)

        float alpha = 0f;
        if (counter < 15) alpha = counter / 15f;
        else if (counter < 45) alpha = 1f;
        else alpha = Math.max(0f, (60 - counter) / 15f);

        Composite oldComposite = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // 1. VÒNG HÀO QUANG (AURA) TỤ LỰC XUNG QUANH POKEMON
        // Hào quang tỏa sáng nhịp nhàng
        int auraRadius = 60 + (int)(Math.sin(counter * 0.2) * 20);
        RadialGradientPaint auraGlow = new RadialGradientPaint(
                new Point(cx, cy), auraRadius,
                new float[]{0.0f, 1.0f},
                new Color[]{GameUtils.getColor(255, 255, 255, 200), GameUtils.getColor(180, 230, 255, 0)}
        );
        g2.setPaint(auraGlow);
        g2.fillOval(cx - auraRadius, cy - auraRadius, auraRadius * 2, auraRadius * 2);

        // 2. CỘT SÁNG NĂNG LƯỢNG BẮN THẲNG LÊN TRỜI (ENERGY PILLAR)
        // Đợi tụ lực 10 frame rồi mới bắn vút lên
        if (counter > 10) {
            float pillarAlpha = (counter < 20) ? (counter - 10) / 10f : alpha;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, pillarAlpha));

            int pillarWidth = 50 - (counter / 3); // Cột sáng bóp hẹp dần
            if (pillarWidth < 8) pillarWidth = 8;

            // Gradient ngang cho cột sáng (Sáng chói ở giữa, mờ dần sang 2 bên viền)
            GradientPaint pillarPaint = new GradientPaint(
                    cx - pillarWidth / 2f, 0, GameUtils.getColor(255, 255, 255, 0),
                    cx, 0, GameUtils.getColor(150, 240, 255, 250),
                    true
            );
            g2.setPaint(pillarPaint);

            // Cột sáng vút lên với tốc độ cực nhanh
            int pillarHeight = (counter - 10) * 50;
            int startY = cy + 20 - pillarHeight;
            g2.fillRect(cx - pillarWidth / 2, startY, pillarWidth, pillarHeight);

            // Lõi trắng rực rỡ bên trong cột sáng
            g2.setColor(Color.WHITE);
            g2.fillRect(cx - pillarWidth / 4, startY, pillarWidth / 2, pillarHeight);
        }

        // 3. CÁC HẠT ÁNH SÁNG BAY LÊN THEO CỘT (RISING PARTICLES)
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.setColor(Color.WHITE);
        for (int i = 0; i < 15; i++) {
            // Tính tốc độ và độ tản mát ngang của từng hạt
            int speed = 10 + (i % 6);
            int pX = cx - 40 + (i * 37) % 80;
            int pY = cy + 30 - (counter * speed); // Bay ngược lên trời

            // Hiệu ứng lượn sóng zic-zắc nhẹ khi bay
            pX += (int)(Math.sin(counter * 0.15 + i) * 12);

            // Kích thước hạt nhỏ dần khi bay lên cao
            int pSize = Math.max(2, 7 - (counter / 10));

            // Vẽ hạt nếu nó đã bay lên khỏi mặt đất
            if (pY < cy + 50) {
                g2.fillOval(pX, pY, pSize, pSize);
            }
        }

        // Trả lại composite gốc
        g2.setComposite(oldComposite);
    }

    // =======================================================
    // VẼ THỜI TIẾT LIÊN TỤC TRÊN SÂN ĐẤU
    // =======================================================
    public static void drawContinuousWeather(Graphics2D g2, BattleManager bm, int screenWidth, int screenHeight) {
        if (bm.weather == Weather.NONE) return;

        // Dùng timeCounter của game để tạo chuyển động không bao giờ dừng
        int counter = bm.gp.eManager.timeCounter;
        Composite oldComposite = g2.getComposite();

        if (bm.weather == Weather.RAIN) RAIN(counter, g2, screenWidth, screenHeight);
        else if (bm.weather == Weather.SUN) SUN(counter, g2, screenWidth, screenHeight);
        else if (bm.weather == Weather.SANDSTORM) SANDSTORM(counter, g2, screenWidth, screenHeight);
        else if (bm.weather == Weather.HAIL) HAIL(counter, g2, screenWidth, screenHeight);

        g2.setComposite(oldComposite);
    }
    public static void RAIN(int counter, Graphics2D g2, int screenWidth, int screenHeight){
        // 1. LÀM TỐI BẦU TRỜI: Phủ một lớp sương mây đen mờ ảo toàn màn hình
        g2.setColor(GameUtils.getColor(15, 25, 45, 80));
        g2.fillRect(0, 0, screenWidth, screenHeight);

        // 2. VẼ HẠT MƯA THEO KỸ THUẬT PARALLAX (3 LỚP ĐỘ SÂU)
        // Tăng lên 180 hạt để tạo cảm giác mưa rào xối xả (Downpour)
        for (int i = 0; i < 180; i++) {
            int layer = i % 3; // Lớp 0: Xa nhất, Lớp 1: Khúc giữa, Lớp 2: Gần màn hình nhất

            // Tốc độ, chiều dài và độ mờ thay đổi theo từng lớp (Tạo hiệu ứng 3D)
            int speed = 25 + (layer * 15) + (i % 10);
            int length = 20 + (layer * 12) + (i % 5);
            int thickness = (layer == 2) ? 2 : 1;
            int alpha = 70 + (layer * 70); // Hạt càng gần càng rõ (70 -> 140 -> 210)

            // Phân bổ tọa độ ngẫu nhiên ban đầu (dùng số nguyên tố để không bị trùng lặp)
            int startX = (i * 251) % (screenWidth + 400);
            int startY = (i * 137) % (screenHeight + 400);

            // Tính toán tọa độ hiện tại (Có Gió thổi sang trái tốc độ 6)
            // Dùng công thức modulo an toàn để hạt mưa luôn loop tuần hoàn không bị giật
            int W = screenWidth + 400;
            int H = screenHeight + 400;
            int x = (((startX - counter * 6) % W) + W) % W - 200;
            int y = (((startY + counter * speed) % H) + H) % H - 200;

            // Vẽ vệt mưa rơi nghiêng theo gió
            g2.setColor(GameUtils.getColor(160, 210, 255, alpha));
            g2.setStroke(new BasicStroke(thickness));
            g2.drawLine(x, y, x - (length / 4), y + length);

            // 3. HIỆU ỨNG BỌT NƯỚC (SPLASH) KHI MƯA CHẠM ĐẤT
            // Chỉ áp dụng cho lớp mưa gần nhất và rơi xuống khu vực mặt sân (y > 450)
            if (layer == 2 && y > 450 && (i % 2 == 0)) {
                // Cứ vài frame thì vẽ gợn sóng bắn lên một lần
                if ((y + counter) % 7 < 3) {
                    g2.setColor(GameUtils.getColor(200, 230, 255, 150));
                    g2.setStroke(new BasicStroke(1));
                    g2.drawOval(x - 6, y + length, 12, 3); // Gợn sóng ngang
                    g2.drawLine(x, y + length, x - 3, y + length - 4); // Bọt bắn lên
                    g2.drawLine(x, y + length, x + 2, y + length - 3);
                }
            }
        }
    }
    public static void SUN(int counter, Graphics2D g2, int screenWidth, int screenHeight) {
        // =======================================================
        // LỚP 1: BẦU KHÔNG KHÍ OI BỨC (Cực gắt)
        // Tăng baseAlpha lên 0.35 (gấp đôi cũ) để màu rực rỡ hơn
        // =======================================================
        float baseAlpha = 0.35f + (float) Math.sin(counter * 0.03) * 0.05f;
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, baseAlpha));

        GradientPaint sunGradient = new GradientPaint(
                0, 0, GameUtils.getColor(255, 200, 0, 240),          // Góc trên: Vàng rực chói lóa
                0, screenHeight, GameUtils.getColor(255, 50, 0, 180) // Góc dưới: Đỏ cam hầm hập
        );
        g2.setPaint(sunGradient);
        g2.fillRect(0, 0, screenWidth, screenHeight);

        // =======================================================
        // LỚP 2: TIA NẮNG CHÉO (GOD RAYS) - Hiện Rõ Hơn
        // Tăng rayAlpha lên 0.25 để tia nắng cắt mạnh vào khung cảnh
        // =======================================================
        float rayAlpha = 0.25f + (float) Math.sin(counter * 0.04) * 0.06f;
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, rayAlpha));
        g2.setColor(GameUtils.getColor(255, 255, 150)); // Ám vàng nhẹ thay vì trắng bóc

        for (int i = 0; i < 4; i++) {
            double angle = Math.toRadians(25 + (i * 20) + Math.sin(counter * 0.01 + i) * 5);
            int rayLength = screenWidth + 400;
            int rayWidth = 100 + (i % 3) * 60;

            int[] xPoints = {
                    -50,
                    (int)(Math.cos(angle) * rayLength),
                    (int)(Math.cos(angle + 0.15) * rayLength),
                    -50
            };
            int[] yPoints = {
                    -50,
                    (int)(Math.sin(angle) * rayLength),
                    (int)(Math.sin(angle + 0.15) * rayLength),
                    rayWidth
            };

            g2.fillPolygon(xPoints, yPoints, 4);
        }

        // =======================================================
        // LỚP 3: HẠT BỤI NẮNG LƠ LỬNG (SUN MOTES)
        // =======================================================
        for (int i = 0; i < 35; i++) {
            int speed = 1 + (i % 3);

            int startX = (i * 173) % screenWidth;
            int startY = (i * 113) % screenHeight;

            int x = (((startX - counter * speed / 2) % screenWidth) + screenWidth) % screenWidth;
            int y = (((startY - counter * speed) % screenHeight) + screenHeight) % screenHeight;

            // Hạt bụi chớp sáng rõ ràng hơn
            float moteAlpha = 0.4f + 0.6f * (float) Math.abs(Math.sin(counter * 0.05 + i));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, moteAlpha));

            int size = 3 + (i % 3);

            g2.setColor(GameUtils.getColor(255, 150, 0, 180)); // Viền cam đỏ gắt
            g2.fillOval(x - 2, y - 2, size + 4, size + 4);

            g2.setColor(GameUtils.getColor(255, 255, 100)); // Lõi vàng sáng
            g2.fillOval(x, y, size, size);
        }
    }
    public static void SANDSTORM(int counter, Graphics2D g2, int screenWidth, int screenHeight) {
        // =======================================================
        // LỚP 1: BẦU KHÔNG KHÍ NGỘT NGẠT (Dust Haze)
        // Ám một lớp sương mù màu vàng nâu, chớp nháy nhẹ theo gió
        // =======================================================
        float baseAlpha = 0.2f + (float) Math.sin(counter * 0.05) * 0.05f;
        g2.setColor(GameUtils.getColor(180, 140, 80, (int)(baseAlpha * 255)));
        g2.fillRect(0, 0, screenWidth, screenHeight);

        // =======================================================
        // LỚP 2: NHỮNG CUỘN MÂY CÁT DƯỚI MẶT ĐẤT (Rolling Dust Clouds)
        // Tạo cảm giác bão cát đang cuộn tròn quét qua sân đấu
        // =======================================================
        g2.setColor(GameUtils.getColor(190, 150, 90, 50)); // Màu cát sẫm, độ mờ cao
        for (int j = 0; j < 5; j++) {
            // Đám mây trôi từ Phải sang Trái
            int cloudSpeed = 8 + (j * 2);
            int startX = j * 350;

            int cloudX = (((startX - counter * cloudSpeed) % (screenWidth + 800)) + screenWidth + 800) % (screenWidth + 800) - 400;

            // Lượn lờ lên xuống nhè nhẹ
            int cloudY = screenHeight - 300 + (j * 40) + (int)(Math.sin(counter * 0.02 + j) * 40);

            g2.fillOval(cloudX, cloudY, 500, 300); // Vẽ từng mảng mây khổng lồ
        }

        // =======================================================
        // LỚP 3: HẠT CÁT XÉ GIÓ TỐC ĐỘ CAO (Parallax Particles)
        // =======================================================
        for (int i = 0; i < 150; i++) { // Tăng lên 150 hạt cho mù mịt
            int layer = i % 3; // 0: Xa xăm, 1: Tầm trung, 2: Cận cảnh đập thẳng vào mắt

            // Tốc độ bay ngang cực gắt (Gió bão)
            int speedX = 25 + (layer * 20) + (i % 10);

            // Gió nhiễu loạn lượn sóng (Turbulence)
            int speedY = (int)(Math.sin(counter * 0.1 + i) * 6);

            int thickness = 1 + layer * 2; // Hạt gần thì dày cộp
            int alpha = 80 + (layer * 50); // Hạt gần thì rõ nét (Tối đa 180)

            // Dải tọa độ ngẫu nhiên
            int startX = (i * 251) % (screenWidth + 400);
            int startY = (i * 137) % (screenHeight + 200);

            // Công thức Modulo bọc vòng tròn an toàn để hạt trôi mượt mà
            int x = (((startX - counter * speedX) % (screenWidth + 400)) + screenWidth + 400) % (screenWidth + 400) - 200;
            int y = (((startY + counter * speedY) % screenHeight) + screenHeight) % screenHeight;

            // --- VẼ VỆT XÉ GIÓ (Motion Blur) ---
            g2.setColor(GameUtils.getColor(220, 190, 130, alpha));
            g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Vẽ dải cát vút ngang dài thòng lọng
            int tailLength = speedX; // Đuôi cát dài đúng bằng vận tốc
            g2.drawLine(x, y, x + tailLength, y - speedY);

            // --- VẼ CỤC ĐẤT/SỎI VĂNG (Chỉ áp dụng cho lớp cận cảnh) ---
            if (layer == 2 && i % 3 == 0) {
                g2.setColor(GameUtils.getColor(150, 110, 60, alpha)); // Sỏi màu đậm hơn
                g2.fillOval(x, y - 2, thickness + 3, thickness + 3);
            }
        }
    }
    public static void HAIL(int counter, Graphics2D g2, int screenWidth, int screenHeight) {
        // =======================================================
        // LỚP 1: BẦU KHÔNG KHÍ BUỐT GIÁ (Freezing Atmosphere)
        // Ám một lớp sương mờ màu Xanh Lạnh (Icy Blue) lên toàn sân
        // =======================================================
        g2.setColor(GameUtils.getColor(150, 200, 255, 60));
        g2.fillRect(0, 0, screenWidth, screenHeight);

        // =======================================================
        // LỚP 2: KHỐI BĂNG RƠI VỚI TỐC ĐỘ CAO (Parallax 3 lớp)
        // =======================================================
        for (int i = 0; i < 70; i++) { // 70 cục băng bay liên tục
            int layer = i % 3; // 0: Xa mờ, 1: Vừa, 2: Cận cảnh to và rõ nhất

            // Mưa đá rơi rất nhanh và tạt nghiêng theo gió
            int speedY = 15 + (layer * 12) + (i % 6); // Rơi vèo vèo
            int speedX = 5 + (layer * 4); // Tạt xéo sang trái

            int size = 5 + (layer * 4); // Kích thước hạt: 5px, 9px, 13px (To chà bá)
            int alpha = 100 + (layer * 60); // Càng gần càng rõ nét (Tối đa 220)

            // Dùng số nguyên tố để tản khối băng đều khắp màn hình
            int startX = (i * 223) % (screenWidth + 300);
            int startY = (i * 151) % (screenHeight + 300);

            int x = (((startX - counter * speedX) % (screenWidth + 300)) + screenWidth + 300) % (screenWidth + 300) - 150;
            int y = (((startY + counter * speedY) % (screenHeight + 300)) + screenHeight + 300) % (screenHeight + 300) - 150;

            // --- VẼ VỆT XÉ GIÓ (Motion Blur) ---
            g2.setColor(GameUtils.getColor(200, 230, 255, alpha / 3));
            g2.setStroke(new BasicStroke(size / 2.0f));
            g2.drawLine(x + size/2, y, x + size/2 + speedX * 2, y - speedY);

            // --- VẼ CỤC BĂNG (2 Lớp màu tạo độ khối 3D) ---
            // Viền ngoài ánh xanh dương băng giá
            g2.setColor(GameUtils.getColor(130, 220, 255, alpha));
            g2.fillOval(x, y, size, size);

            // Lõi băng trắng toát, sắc nét bên trong
            g2.setColor(GameUtils.getColor(255, 255, 255, Math.min(255, alpha + 50)));
            g2.fillOval(x + 1, y + 1, size - 2, size - 2);

            // =======================================================
            // LỚP 3: BĂNG VỠ VỤN KHI CHẠM ĐẤT (Shatter Effect)
            // =======================================================
            // Chỉ áp dụng cho các khối băng to (Lớp 2) khi rớt xuống nửa dưới màn hình
            if (layer == 2 && y > 400 && y < 550 && (i % 2 == 0)) {
                // Cứ vài frame thì vẽ băng văng tung tóe 1 lần
                if ((y + counter) % 9 < 3) {
                    g2.setColor(GameUtils.getColor(255, 255, 255, 200));
                    // Vẽ 3 mảnh vỡ li ti nảy lên
                    g2.fillRect(x - 6, y + size, 3, 3);        // Mảnh văng trái
                    g2.fillRect(x + size + 4, y + size - 2, 2, 2); // Mảnh văng phải
                    g2.fillRect(x + size/2, y + size + 6, 4, 3);   // Mảnh vụn giữa
                }
            }
        }
    }

    /// =======================================================
    /// POKEMON SPAWN FLASH (Dùng cho Whirlwind / Roar kéo ra)
    /// =======================================================
    public static void drawForcedSpawn(Graphics2D g2, int cx, int cy, int counter) {
        // Tốc độ flash kéo dài 30 frame (Nửa giây)
        if (counter > 30) return;

        float alpha = Math.max(0f, 1.0f - (counter / 30f));
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // 1. Quả cầu năng lượng rực sáng che kín Pokémon lúc ban đầu
        int radius = 100 + counter * 2; // Nở to dần ra
        g2.setColor(Color.WHITE);
        g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);

        // 2. Viền ánh sáng lóe lên như Pokéball vừa vỡ ra
        g2.setColor(GameUtils.getColor(255, 255, 150, 180)); // Vàng nhạt chói lóa
        g2.setStroke(new BasicStroke(15));
        g2.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);

        // 3. Các hạt năng lượng lấp lánh bắn vụt ra xung quanh
        for (int i = 0; i < 5; i++) {
            double angle = (i * Math.PI * 2 / 5) + (counter * 0.1);
            int rStart = counter * 6; // Hạt bay tản ra xa
            int px = cx + (int)(Math.cos(angle) * rStart);
            int py = cy + (int)(Math.sin(angle) * rStart);

            g2.setColor(Color.WHITE);
            g2.fillOval(px - 5, py - 5, 10, 10);
        }

        g2.setComposite(oldComp);
    }

    /// Hàm hỗ trợ vẽ 1 mũi kim đang bay và cắm vào
    public static void drawSingleNeedle(Graphics2D g2, int defCx, int defCy, int yOffset, float p, int age) {
        // Tọa độ bắt đầu (Hơi lệch về phe ta)
        int startX = defCx - 200;
        int startY = defCy + yOffset;

        // Tọa độ kết thúc (Cắm phập vào mục tiêu)
        int endX = defCx;
        int endY = defCy + yOffset;

        // Di chuyển tịnh tiến
        int curX = startX + (int)((endX - startX) * p);
        int curY = startY;

        // --- LỚP 1: VỆT SÁNG XÉ GIÓ (TRAIL) ---
        // Vệt sáng phai dần theo tiến độ, màu xanh côn trùng
        if (p < 0.9f) {
            int trailLength = (int)(150 * p);
            if (trailLength > 0) {
                g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                float trailAlpha = (1.0f - p) * 0.7f;
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, trailAlpha));

                // Gradient từ màu xanh côn trùng -> Trắng sáng
                GradientPaint trailGrad = new GradientPaint(curX - trailLength, curY, GameUtils.getColor(50, 150, 50, 0), curX, curY, Color.WHITE);
                g2.setPaint(trailGrad);
                g2.drawLine(curX - trailLength, curY, curX, curY);
            }
        }

        // --- LỚP 2: LÕI KIM ĐỘC SẮC NHỌN (THE NEEDLE) ---
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        int needleW = 60; // Chiều dài kim
        int needleH = 8;  // Độ dày kim

        // Thân kim (Màu vàng đất)
        g2.setColor(GameUtils.getColor(160, 130, 90));
        g2.fillOval(curX - needleW, curY - needleH/2, needleW, needleH);
        // Mũi kim (Nhọn, màu trắng)
        g2.setColor(Color.WHITE);
        int[] nx = {curX, curX - needleW/2, curX - needleW/2};
        int[] ny = {curY, curY - needleH/2, curY + needleH/2};
        g2.fillPolygon(nx, ny, 3);
        // Viền kim (Đen sắc nét)
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawOval(curX - needleW, curY - needleH/2, needleW, needleH);
        g2.drawPolygon(nx, ny, 3);

        // =========================================================
        // HIỆU ỨNG TÁC ĐỘNG LÚC CẮM VÀO (IMPACT)
        // =========================================================
        // Khi kim chạm mục tiêu (p gần bằng 1.0 hoặc frame cuối)
        if (p > 0.85f) {
            float impactP = (p - 0.85f) / 0.15f; // Tiến độ nổ (0.0 -> 1.0)
            int hitX = endX;
            int hitY = endY;

            // 1. Tia máu/bụi văng (Blood/Dust Particles) - Màu tím (Độc)
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f - impactP));
            g2.setColor(GameUtils.getColor(130, 50, 150)); // Màu tím côn trùng
            java.util.Random rand = new java.util.Random(4141 + age);
            for (int i = 0; i < 8; i++) {
                int angle = rand.nextInt(360);
                int spd = 3 + rand.nextInt(6);
                int px = hitX + (int)(Math.cos(Math.toRadians(angle)) * spd * impactP * 10);
                int py = hitY + (int)(Math.sin(Math.toRadians(angle)) * spd * impactP * 10);
                int size = 5 - (int)(3 * impactP);
                if (size > 0) g2.fillOval(px, py, size, size);
            }

            // 2. Vòng tròn lực (Flash ring)
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(Color.WHITE);
            int radius = (int)(20 * impactP);
            g2.drawOval(hitX - radius, hitY - radius, radius * 2, radius * 2);
        }
    }

    /// Hàm hỗ trợ vẽ 1 chiếc lông vũ
    public static void drawSingleFeather(Graphics2D g2, int x, int y, Color fill, Color glow) {
        // Viền hào quang
        g2.setColor(glow);
        g2.setStroke(new BasicStroke(5f));
        g2.drawOval(x - 20, y - 8, 40, 16);

        // Lõi lông vũ
        g2.setColor(fill);
        g2.fillOval(x - 20, y - 8, 40, 16);

        // Gân lông chim
        g2.setColor(GameUtils.getColor(200, 200, 200));
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(x - 18, y, x + 18, y);
    }

    /// Hàm hỗ trợ vẽ 1 bàn tay physical
    public static void drawPhysicalHand(Graphics2D g2, int x, int y, Color fill, Color outline) {
        // Tọa độ các điểm tạo nên 1 bàn tay cách điệu (Polygon)
        int[] hx = {0, 10, 20, 30, 45, 60, 75, 80, 70, 60, 50, 40, 30, 15, 0};
        int[] hy = {0, -10, -25, -30, -35, -30, -20, 0, 30, 40, 45, 50, 50, 40, 20};

        g2.translate(x, y);
        g2.setColor(fill);
        g2.fillPolygon(hx, hy, hx.length);

        g2.setColor(outline);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawPolygon(hx, hy, hx.length);

        // Vẽ thêm 4 cái kẽ ngón tay cho rõ là bàn tay
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(20, -10, 35, 20); // Giữa ngón cái & trỏ
        g2.drawLine(35, -20, 45, 25); // Giữa trỏ & giữa
        g2.drawLine(50, -20, 55, 30); // Giữa giữa & nhẫn
        g2.drawLine(65, -10, 65, 30); // Giữa nhẫn & út
    }
    /// Seed ngẫu nhiên góc dấu tay mỗi frame
    public static double randAngle() {
        return GameUtils.randomDouble() * 20 - 10;
    }

    // =======================================================
    // CÁC HÀM HỖ TRỢ TÍNH TOÁN ANIMATION (MATH & EASING)
    // =======================================================

    /**
     * Chuyển đổi bộ đếm Frame thành phần trăm tiến trình (từ 0.0f đến 1.0f)
     * Ví dụ: startFrame = 5, endFrame = 25. Nếu counter = 15 thì trả về 0.5f (50%).
     */
    public static float clampProgress(int counter, int startFrame, int endFrame) {
        if (counter <= startFrame) return 0f;
        if (counter >= endFrame) return 1f;
        return (float) (counter - startFrame) / (endFrame - startFrame);
    }

    /**
     * Thuật toán Ease-Out-Back: Trượt nhanh về đích, lố qua vạch đích một tí rồi nảy ngược lại.
     * Cực kỳ thích hợp để làm các hiệu ứng pop-up (Mặt trăng mọc, Bảng UI hiện lên, Chữ giật tung).
     */
    public static float easeOutBack(float t) {
        // Hằng số tạo độ nảy (Sếp có thể vặn to lên nếu thích nó nảy mạnh hơn)
        float c1 = 1.70158f;
        float c3 = c1 + 1f;

        // Công thức chuẩn của Easing
        return 1f + c3 * (float)Math.pow(t - 1, 3) + c1 * (float)Math.pow(t - 1, 2);
    }

    /**
     * Thuật toán Ease-Out-Quart: Chuyển động cực nhanh lúc đầu, sau đó chậm dần về đích.
     * Thích hợp cho các vụ nổ bùng phát hoặc va chạm mạnh.
     */
    public static float easeOutQuart(float t) {
        return 1f - (float)Math.pow(1f - t, 4);
    }

    // Hàm hỗ trợ vẽ cấu trúc chữ "大" relative với tâm 0,0
    public static void drawKanjiDai(Graphics2D g2, int size) {
        int h = size / 2;
        // Nét ngang (一)
        g2.drawLine(-size, -h/2, size, -h/2);
        // Nét sổ thẳng và phẩy trái (丿)
        g2.drawLine(0, -size/2, 0, 0); // Sổ thẳng ngắn
        g2.drawArc(-size*2, -size/2, size*2, size*2, 0, -50); // Phẩy trái cong
        // Nét mác phải (乀)
        g2.drawArc(0, -size/2, size*2, size*2, 180, 50); // Mác phải cong
    }

    // =======================================================
    // HÀM TIỆN ÍCH: Vẽ Trái Tim (Dùng chung cho các chiêu hệ Tiên/Hút máu)
    // =======================================================
    public static void drawSimpleHeart(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setColor(color);
        int w = size;
        int h = size;
        // Hai nửa nắp trái tim
        g2.fillArc(x - w/2, y - h/2, w/2, h/2, 0, 180);
        g2.fillArc(x, y - h/2, w/2, h/2, 0, 180);
        // Đáy tam giác trái tim
        int[] px = {x - w/2, x + w/2, x};
        int[] py = {y - h/4, y - h/4, y + h/2};
        g2.fillPolygon(px, py, 3);
    }

    // =======================================================
    // HÀM HỖ TRỢ VẼ NGÔI SAO 5 CÁNH
    // (Bưng hàm này ném xuống cuối file của sếp)
    // =======================================================
    public static void drawStarShape(Graphics2D g2, int x, int y, int radius) {
        Polygon star = new Polygon();
        int innerRadius = radius / 2;

        // Vẽ 10 điểm (5 đỉnh nhô ra, 5 lõm vào)
        for (int i = 0; i < 10; i++) {
            // Xoay đỉnh đầu tiên chỉ thẳng lên trên (Trừ đi PI/2)
            double angle = (i * Math.PI / 5) - (Math.PI / 2);
            int r = (i % 2 == 0) ? radius : innerRadius;

            star.addPoint((int) (x + r * Math.cos(angle)), (int) (y + r * Math.sin(angle)));
        }

        g2.fillPolygon(star);
    }

    // =======================================================
    // HÀM HỖ TRỢ VẼ CHỮ "Z" (KHÔNG DÙNG FONT ĐỂ CHỐNG XẢ RÁC RAM)
    // =======================================================
    public static void drawZShape(Graphics2D g2, int x, int y, int size) {
        g2.drawLine(x, y, x + size, y);                 // Nét gạch ngang trên
        g2.drawLine(x + size, y, x, y + size);          // Nét chéo xuống
        g2.drawLine(x, y + size, x + size, y + size);   // Nét gạch ngang dưới
    }

    /// =======================================================
    /// HÀM HỖ TRỢ: VẼ TIA SÁNG LÚC VA CHẠM
    /// =======================================================
    public static void drawBonemerangImpact(Graphics2D g2, int cx, int cy, int impactFrame) {
        float p = impactFrame / 5f; // 0.0 -> 1.0
        float alpha = 1f - p;
        if (alpha < 0) alpha = 0;

        int size = (int)(80 * p) + 20; // Bung tỏa ra ngoài

        // Tia chớp văng ra (Màu vàng đất)
        g2.setColor(GameUtils.getColor(255, 200, 100, (int)(255 * alpha)));
        g2.setStroke(GameUtils.getStroke(5f * alpha, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        for(int i = 0; i < 6; i++) {
            // Hiệu ứng xoáy nhẹ lúc va chạm
            double angle = i * Math.PI / 3 + (impactFrame * 0.15);
            int x1 = cx + (int)(Math.cos(angle) * (size * 0.2));
            int y1 = cy + (int)(Math.sin(angle) * (size * 0.2));
            int x2 = cx + (int)(Math.cos(angle) * size);
            int y2 = cy + (int)(Math.sin(angle) * size);
            g2.drawLine(x1, y1, x2, y2);
        }

        // Lõi vụn đất vỡ
        g2.setColor(GameUtils.getColor(255, 255, 200, (int)(255 * alpha)));
        g2.fillOval(cx - size/4, cy - size/4, size/2, size/2);
    }

    /// =======================================================
    /// HÀM HỖ TRỢ: VẼ CHỮ "Z" LƠ LỬNG
    /// =======================================================
    public static void drawSleepingZ(Graphics2D g2, int cx, int cy, int counter, int startFrame, int xOffset, int baseOffsetY) {
        if (counter < startFrame) return; // Chưa tới lượt xuất hiện

        int life = counter - startFrame;
        int maxLife = 45; // Mỗi chữ Z sống được 45 frame
        if (life > maxLife) return;

        float p = life / (float)maxLife;

        // Mờ dần ở 40% cuối vòng đời
        float alpha = 1f;
        if (p > 0.6f) alpha = 1f - ((p - 0.6f) / 0.4f);
        if (alpha < 0) alpha = 0;

        // Quỹ đạo bay: Nổi lềnh bềnh lên trên và đung đưa sang hai bên (Sway)
        int swayX = (int)(Math.sin(life * 0.12) * 12);
        int zX = cx + xOffset + swayX;
        int zY = cy + baseOffsetY - (int)(life * 1.5f); // Bay lên 1.5px mỗi frame

        // Kích thước chữ Z: Nở ra từ từ ở lúc mới xuất hiện
        int baseSize = 8;
        int currentSize = baseSize + (int)(12 * Math.min(1f, p * 3)); // Đạt size tối đa sau 1/3 quãng đời

        g2.setColor(GameUtils.getColor(255, 255, 255, (int)(255 * alpha)));
        g2.setStroke(GameUtils.getStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Vẽ 3 nét cấu tạo nên chữ Z hoàn hảo
        g2.drawLine(zX, zY, zX + currentSize, zY);                               // Nét ngang trên
        g2.drawLine(zX + currentSize, zY, zX, zY + currentSize);                 // Nét chéo
        g2.drawLine(zX, zY + currentSize, zX + currentSize, zY + currentSize);   // Nét ngang dưới
    }

    /// =======================================================
    /// HÀM HỖ TRỢ: VẼ TẢNG ĐÁ KÈM TEXTURE (ZERO ALLOCATION)
    /// =======================================================
    public static void drawBoulderShape(Graphics2D g2, int cx, int cy, int size, double angle, float alpha) {
        // Dịch hệ tọa độ để xoay khối đá
        g2.translate(cx, cy);
        g2.rotate(angle);

        int a = (int)(255 * alpha);

        // 1. Vẽ khối đá chính (Dùng RoundRect để tạo hình thù lồi lõm nhẹ)
        g2.setColor(GameUtils.getColor(100, 90, 80, a)); // Xám nâu sẫm
        g2.fillRoundRect(-size/2, -size/2, size, (int)(size * 0.8), size/3, size/3);

        // 2. Vẽ Texture (Các mảng khối sáng hơn trên bề mặt đá)
        g2.setColor(GameUtils.getColor(130, 120, 110, a)); // Xám sáng
        g2.fillOval(-size/4, -size/3, size/2, size/4); // Mảng sáng chóp trên
        g2.fillOval(0, 0, size/3, size/4);             // Mảng sáng góc phải dưới

        // 3. Viền khối đá sắc nét (Tạo cảm giác 2D Anime)
        g2.setColor(GameUtils.getColor(50, 45, 40, a));
        g2.setStroke(GameUtils.getStroke(2f));
        g2.drawRoundRect(-size/2, -size/2, size, (int)(size * 0.8), size/3, size/3);

        // Hoàn trả hệ tọa độ (Tuyệt đối không rớt lại rác Memory)
        g2.rotate(-angle);
        g2.translate(-cx, -cy);
    }

    /// =======================================================
    /// HÀM HỖ TRỢ: VẼ BÚP BÊ THẾ THÂN TĨNH (ĐỨNG YÊN)
    /// =======================================================
    public static void drawStaticSubstituteDoll(Graphics2D g2, int x, int y, boolean isFacingRight) {
        g2.translate(x, y);
        if (!isFacingRight) g2.scale(-1, 1);

        Color darkGreen = GameUtils.getColor(70, 160, 90);
        Color lightGreen = GameUtils.getColor(120, 220, 130);
        Color bellyColor = GameUtils.getColor(240, 250, 210);
        Color blackLines = GameUtils.getColor(40, 50, 40);

        g2.setColor(darkGreen);
        g2.fillOval(-15, -45, 12, 18);
        g2.fillOval(5, -45, 12, 18);

        g2.setColor(lightGreen);
        g2.fillOval(-22, -25, 44, 35);
        g2.fillOval(-18, -40, 36, 32);

        g2.setColor(bellyColor);
        g2.fillOval(-15, -15, 30, 22);
        g2.setColor(blackLines);
        g2.setStroke(GameUtils.getStroke(2f));
        g2.drawLine(-10, -5, 10, -5);
        g2.drawLine(-8, 0, 8, 0);

        g2.setColor(lightGreen);
        g2.fillOval(12, -20, 14, 12);
        g2.fillOval(-26, -20, 14, 12);

        g2.setColor(blackLines);
        g2.fillOval(4, -32, 5, 7);
        g2.fillOval(-12, -32, 5, 7);

        g2.setStroke(GameUtils.getStroke(2.5f));
        g2.drawOval(-18, -40, 36, 32);
        g2.drawOval(-22, -25, 44, 35);

        if (!isFacingRight) g2.scale(-1, 1);
        g2.translate(-x, -y);
    }








}
