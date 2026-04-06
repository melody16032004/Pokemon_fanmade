package Battle.VFX.Type.Normal;

import utils.GameUtils;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

import static Battle.VFX.VFXHelper.*;

public class NormalPhysicalVFX {
    /// =======================================================
    /// CHIÊU POUND (ID 1) - VỖ / ĐẬP MẠNH
    /// =======================================================
    public static void drawPound(Graphics2D g2, int defCx, int defCy, int counter) {
        int duration = 30; // Chiêu này đánh rất nhanh và dứt khoát, chỉ 30 frame
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Hiệu ứng mờ dần ở 10 frame cuối
        float alpha = 1.0f;
        if (counter > 20) {
            alpha = Math.max(0, 1.0f - (counter - 20) / 10f);
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // =========================================================
        // 1. VỆT VUNG TAY THẲNG ĐỨNG TỪ TRÊN XUỐNG (HEAVY VERTICAL SWOOSH)
        // =========================================================
        if (counter <= 12) {
            float progress = counter / 12f; // Từ 0.0 -> 1.0

            // [ĐÃ SỬA] Cố định trục X ở giữa kẻ địch (defCx), chỉ cho chạy trục Y từ trên xuống
            int startX = defCx;
            int startY = defCy - 90; // Bắt đầu tít trên cao
            int endX = defCx;
            int endY = defCy + 20;   // Đập lún xuống đất một chút

            // Thuật toán LERP để vệt vung chạy theo thời gian
            int currentX = startX + (int)((endX - startX) * progress);
            int currentY = startY + (int)((endY - startY) * progress);

            // Nét vẽ siêu dày (Blunt attack - đòn đánh cùn chứ không sắc như cào)
            g2.setStroke(new BasicStroke(25, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Màu trắng với vệt mờ dần theo đuôi
            int trailAlpha = (int)(200 * (1.0f - progress));
            g2.setColor(GameUtils.getColor(255, 255, 255, Math.max(0, trailAlpha)));
            g2.drawLine(startX, startY, currentX, currentY);

            // Lõi vệt vung sắc nét
            g2.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(255, 255, 255, 255));
            g2.drawLine(startX, startY, currentX, currentY);
        }

        // =========================================================
        // 2. VỤ NỔ VA CHẠM HÌNH NGÔI SAO (IMPACT BURST)
        // =========================================================
        if (counter >= 10 && counter <= 25) {
            int impactAge = counter - 10;

            // Ngôi sao to ra theo thời gian
            float scale = 1.0f + (impactAge * 0.15f);

            // [ĐÃ SỬA] Tâm vụ nổ nằm ngay chính giữa kẻ địch
            int burstX = defCx;
            int burstY = defCy;

            // Toán học để vẽ ngôi sao 16 cánh (8 cánh dài, 8 cánh ngắn)
            int numPoints = 16;
            int[] xPoints = new int[numPoints];
            int[] yPoints = new int[numPoints];
            int outerRadius = (int)(45 * scale);
            int innerRadius = (int)(20 * scale);

            for(int i = 0; i < numPoints; i++) {
                double angle = i * (Math.PI / 8);
                // Các cánh chẵn thì dài, lẻ thì ngắn
                int r = (i % 2 == 0) ? outerRadius : innerRadius;
                xPoints[i] = burstX + (int)(Math.cos(angle) * r);
                yPoints[i] = burstY + (int)(Math.sin(angle) * r);
            }

            // Tô lõi vụ nổ màu vàng rực
            g2.setColor(GameUtils.getColor(255, 220, 100));
            g2.fillPolygon(xPoints, yPoints, numPoints);

            // Vẽ viền trắng chói lóa
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(4));
            g2.drawPolygon(xPoints, yPoints, numPoints);

            // =========================================================
            // 3. TIA LỰC VĂNG RA XUNG QUANH (KINETIC LINES)
            // =========================================================
            g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for(int i = 0; i < 4; i++) {
                // 4 tia bắn ra 4 góc chéo
                double angle = i * (Math.PI / 2) + Math.PI / 4;

                // Tia văng xa dần
                int lineStart = (int)(35 * scale + impactAge * 2);
                int lineEnd = (int)(55 * scale + impactAge * 8);

                int lx1 = burstX + (int)(Math.cos(angle) * lineStart);
                int ly1 = burstY + (int)(Math.sin(angle) * lineStart);
                int lx2 = burstX + (int)(Math.cos(angle) * lineEnd);
                int ly2 = burstY + (int)(Math.sin(angle) * lineEnd);

                g2.drawLine(lx1, ly1, lx2, ly2);
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// DOUBLE SLAP (3) - VẢ LIÊN HOÀN (2-5 HIT)
    /// =======================================================
    public static void drawDoubleSlap(Graphics2D g2, int defCx, int defCy, int counter) {
        int duration = 18; // Rất nhanh để loop đa hit
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Bảng màu: Hệ Thường (Beige/Vàng kem) và Physical Impact (Trắng/Đỏ tía)
        Color energyHandColor = GameUtils.getColor(255, 230, 180, 200); // Bàn tay năng lượng bán trong suốt
        Color handOutlineColor = GameUtils.getColor(200, 150, 100);
        Color impactColor = GameUtils.getColor(255, 100, 100, 200);     // Dấu tay rát mặt

        // Tần số rung lắc (Frames 13-15) - Chỉ rung khi chạm mặt
        if (counter >= 13 && counter <= 15) {
            g2.translate(GameUtils.randomRange(-6, 6), GameUtils.randomRange(-6, 6));
        }

        // =========================================================
        // VẼ HÌNH DÁNG BÀN TAY NĂNG LƯỢNG (Vả từ Trái sang Phải)
        // =========================================================

        // Vị trí bàn tay (Cocking back -> Swing -> Impact)
        int hx = defCx - 80;
        int hy = defCy - 20;

        // 1. Cocking back (Frame 1-5)
        if (counter <= 5) {
            float p = counter / 5f;
            hx -= (int)(30 * p); // Hếch ra xa
            hy += (int)(10 * p);
            g2.rotate(Math.toRadians(-20 * p), defCx, defCy);
        }
        // 2. Swing (Frame 6-12)
        else if (counter <= 12) {
            float p = (counter - 5) / 7f;
            hx += (int)(110 * p); // Quét nhanh vào
            hy -= (int)(20 * p);
            g2.rotate(Math.toRadians(-20 + 70 * p), defCx, defCy);

            // Vẽ Motion Trails (Vệt mờ chuyển động dày đặc)
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
            for(int i = 1; i < 4; i++) {
                g2.translate(-(int)(i*10*p), 0);
                drawPhysicalHand(g2, hx, hy, energyHandColor, handOutlineColor);
            }
            g2.setTransform(oldTx);
            if (counter >= 13 && counter <= 15) g2.translate(GameUtils.randomRange(-6, 6), GameUtils.randomRange(-6, 6)); // Khôi phục screen shake
        }
        // 3. Impact & Tan biến (Frame 13 -> 18)
        else {
            float p = (counter - 13) / 5f;
            hx = defCx + 30; // Nằm ở mặt địch
            hy = defCy - 40;
            g2.rotate(Math.toRadians(50), defCx, defCy);

            // Alpha tạ ơn mờ dần
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0, 1.0f - p * 1.5f)));
        }

        // Vẽ bàn tay chính (Năng lượng)
        drawPhysicalHand(g2, hx, hy, energyHandColor, handOutlineColor);

        // =========================================================
        // HIỆU ỨNG IMPACT & DẤU VÂN TAY RÁT MẶT (Frame 13 -> 18)
        // =========================================================
        if (counter >= 13) {
            float p = (counter - 13) / 5f;
            float fadeOut = Math.max(0, 1.0f - p);

            g2.setTransform(oldTx);
            g2.translate(0, 0); // Trả lại tọa độ gốc

            // 1. Chớp sáng Physical Impact (Pulsing)
            int r = (int)(120 * Math.sin(p * Math.PI)); // Phình to ra rồi xẹp lại
            RadialGradientPaint gradient = new RadialGradientPaint(
                    new Point(defCx, defCy), Math.max(1, r),
                    new float[]{0.0f, 0.6f, 1.0f},
                    new Color[]{Color.WHITE, GameUtils.getColor(255, 100, 100), GameUtils.getColor(255, 50, 50, 0)}
            );
            g2.setPaint(gradient);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut * 0.8f));
            g2.fillOval(defCx - r, defCy - r, r * 2, r * 2);

            // 2. DẤU VÂN TAY RÁT MẶT (Handprint Mark) chình ình trên người nạn nhân
            if (counter <= 16) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f * fadeOut));
                // Dấu tay méo mó
                g2.rotate(Math.toRadians(randAngle()), defCx, defCy);
                g2.translate(GameUtils.randomRange(-5, 5), GameUtils.randomRange(-5, 5));

                drawPhysicalHand(g2, defCx - 20, defCy - 30, impactColor, GameUtils.getColor(150, 0, 0, 100));
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
        g2.setTransform(oldTx);
    }

    /// =======================================================
    /// 1. CHIÊU SCRATCH (ID 10) - VẾT CÀO 3 NGÓN (SO LE CHUẨN)
    /// =======================================================
    public static void drawScratch(Graphics2D g2, Rectangle targetRect, int counter) {
        int progress = counter * 25; // Tốc độ xé rách màn hình cực nhanh
        int maxLength = targetRect.width + 20;
        if (progress > maxLength) progress = maxLength;

        // Fade out sau 5 frame đầu
        float alpha = 1.0f;
        if (counter > 5) {
            alpha = Math.max(0, 1.0f - (counter - 5) / 10f);
        }
        if (alpha <= 0.01f) return;

        Composite oldComposite = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); // Vuốt dày hơn chút
        g2.setColor(Color.WHITE);

        // Lấy tâm mục tiêu làm chuẩn
        int cx = targetRect.x + targetRect.width / 2;
        int cy = targetRect.y + targetRect.height / 2;

        // Vị trí vung trảo gốc (Góc trên bên phải)
        int startX = cx + 40;
        int startY = cy - 40;

        for (int i = 0; i < 3; i++) {
            // 1. THU HẸP KHOẢNG CÁCH: Giảm xuống 18px để 3 sọc khít vào nhau
            // i=0 (ngón dưới), i=1 (ngón giữa), i=2 (ngón trên)
            int spacing = (i - 1) * 18;

            // 2. TẠO ĐỘ SO LE (Stagger):
            // Ngón giữa (i=1) vươn lên trước 25px. Hai ngón cạnh thụt lùi lại -10px.
            int stagger = (i == 1) ? 25 : -10;

            // Tọa độ ngón vuốt đâm vào (Dịch chuyển vuông góc để tạo khoảng cách, và dịch dọc để tạo so le)
            int px1 = startX - spacing + stagger;
            int py1 = startY - spacing - stagger;

            // Tọa độ ngón vuốt kéo ra (Chém chéo xé xuống góc dưới bên trái)
            int px2 = px1 - progress;
            int py2 = py1 + progress;

            g2.drawLine(px1, py1, px2, py2);
        }

        g2.setComposite(oldComposite);
    }

    /// =======================================================
    /// BIND (TRÓI BUỘC / SIẾT CHẶT - ID 20)
    /// Hiệu ứng: Các vòng dây xuất hiện quấn quanh người đối thủ,
    /// sau đó liên tục co bóp (siết chặt) làm nháy đỏ màn hình.
    /// =======================================================
    public static void drawBind(Graphics2D g2, Rectangle defenderRect, int counter) {
        // Vòng đời của animation là 60 frame
        if (counter > 60) return;

        // Lấy tâm và kích thước của nạn nhân để quấn dây cho vừa vặn
        int cx = defenderRect.x + defenderRect.width / 2;
        int cy = defenderRect.y + defenderRect.height / 2;
        int targetWidth = defenderRect.width + 20; // Rộng hơn người nạn nhân 1 chút

        // 1. TÍNH TOÁN ĐỘ SIẾT (WOBBLE)
        // Hàm Sin tạo nhịp đập: Siết vào -> Nhả ra liên tục
        int squeeze = (int) (Math.sin(counter * 0.7) * 8);

        // 2. TÍNH TOÁN CHIỀU DÀI DÂY (XUẤT HIỆN TỪ TỪ)
        // Trong 15 frame đầu, dây sẽ lan rộng ra để ôm trọn nạn nhân
        int wrapWidth = Math.min(targetWidth, counter * 15) - squeeze;
        if (wrapWidth < 0) wrapWidth = 0;

        // 3. TÍNH TOÁN ĐỘ MỜ (FADE OUT Ở CUỐI)
        int alpha = 255;
        if (counter > 45) {
            alpha = (60 - counter) * 17;
            if (alpha < 0) alpha = 0;
            if (alpha > 255) alpha = 255;
        }

        // Bắt đầu vẽ các vòng quấn
        // Vẽ 3 vòng: trên, giữa, dưới
        for (int i = -1; i <= 1; i++) {
            int yOffset = i * 25; // Khoảng cách giữa các dây

            // Vẽ thân dây chính (Màu nâu vàng như dây thừng/thân rắn)
            g2.setColor(GameUtils.getColor(180, 130, 60, alpha));
            g2.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Vẽ nửa dưới của hình elip (Arc) để tạo cảm giác 3D quấn lên trước bụng nạn nhân
            // Góc 180 đến 180: Vẽ đúng 1 nửa cung tròn vắt ngang
            g2.drawArc(cx - wrapWidth / 2, cy + yOffset - 15, wrapWidth, 30, 180, 180);

            // Vẽ thêm 1 đường viền/bóng đen mỏng hơn ở giữa lõi dây để nhìn chân thực, có khối nổi
            g2.setColor(GameUtils.getColor(90, 50, 15, alpha));
            g2.setStroke(new BasicStroke(3f));
            g2.drawArc(cx - wrapWidth / 2, cy + yOffset - 15, wrapWidth, 30, 180, 180);
        }

        // 4. HIỆU ỨNG NHỨC NHỐI (NHÁY ĐỎ NẠN NHÂN KHI BỊ SIẾT MẠNH)
        // Mỗi khi nhịp Sin chạm đỉnh (siết chặt nhất), nạn nhân sẽ lóe sáng đỏ
        if (Math.sin(counter * 0.7) > 0.8 && counter < 50) {
            g2.setColor(GameUtils.getColor(255, 0, 0, 120)); // Đỏ trong suốt
            g2.fillOval(defenderRect.x - 10, defenderRect.y - 10, defenderRect.width + 20, defenderRect.height + 20);
        }
    }

    /// =======================================================
    /// SLAM (21) - CÚ QUẬT NGÃ NẶNG NỀ (HEAVY SMASH)
    /// =======================================================
    public static void drawSlam(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        // Chiêu vật lý nhanh gọn, kéo dài tầm 45-50 frame
        float alpha = (counter < 35) ? 1.0f : Math.max(0f, (50 - counter) / 15f);
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // 1. GIAI ĐOẠN 1 (0 -> 15): CÚ VUNG ĐÒN VÒNG CUNG TỪ TRÊN XUỐNG
        if (counter < 15) {
            float progress = counter / 15f;
            progress = progress * progress * progress; // Gia tốc cực gắt (Easting In)

            // Dùng đường cong Bezier (QuadCurve) để vẽ quỹ đạo quật từ trên không giáng xuống
            int startX = atkCx;
            int startY = atkCy - 100; // Vung lên rất cao
            int ctrlX = (atkCx + defCx) / 2;
            int ctrlY = atkCy - 200;  // Điểm uốn cong tít trên trời
            int endX = defCx;
            int endY = defCy;

            // Tính toán vị trí hiện tại của đòn đánh trên đường cong
            double t = progress;
            int currentX = (int)((1-t)*(1-t)*startX + 2*(1-t)*t*ctrlX + t*t*endX);
            int currentY = (int)((1-t)*(1-t)*startY + 2*(1-t)*t*ctrlY + t*t*endY);

            // Vẽ vệt mờ xé gió đằng sau đòn đánh
            g2.setStroke(new BasicStroke(25, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(255, 255, 255, 100)); // Vệt trắng mờ
            g2.drawLine(currentX - 20, currentY - 30, currentX, currentY);

            // Vẽ "Lõi" vật thể đang quật xuống (Màu trắng đục cứng cáp)
            g2.setColor(GameUtils.getColor(220, 220, 230));
            g2.fillOval(currentX - 25, currentY - 25, 50, 50);

            // Viền ngoài tạo cảm giác rát gió
            g2.setStroke(new BasicStroke(4));
            g2.setColor(GameUtils.getColor(150, 150, 170, 200));
            g2.drawOval(currentX - 30, currentY - 30, 60, 60);
        }

        // 2. GIAI ĐOẠN 2 (15 -> 50): VA CHẠM CỰC MẠNH LÀM VĂNG BỤI ĐẤT
        if (counter >= 15 && counter <= 50) {
            int impactTime = counter - 15;

            // A. Tâm vụ nổ va chạm (Phình to chớp nhoáng rồi xẹp)
            int blastR = (impactTime < 10) ? (50 + impactTime * 8) : Math.max(0, 130 - (impactTime - 10) * 10);
            if (blastR > 0) {
                // Quầng sáng vàng chói (Sát thương vật lý nặng)
                g2.setColor(GameUtils.getColor(255, 200, 50, Math.max(0, 255 - impactTime * 7)));
                g2.fillOval(defCx - blastR/2, defCy - blastR/2, blastR, blastR);

                // Lõi trắng chói lòa
                g2.setColor(GameUtils.getColor(255, 255, 255, Math.max(0, 255 - impactTime * 10)));
                g2.fillOval(defCx - blastR/3, defCy - blastR/3, blastR*2/3, blastR*2/3);
            }

            // B. Mảng vỡ chấn động (Ngôi sao xé rách không khí)
            g2.setStroke(new BasicStroke(8 - impactTime/5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(255, 255, 255, Math.max(0, 200 - impactTime * 6)));
            for (int i = 0; i < 6; i++) {
                double a = (i * Math.PI * 2 / 6) + (impactTime * 0.1);
                int rStart = 30 + impactTime * 4;
                int rEnd = rStart + 40 - impactTime * 2;

                int x1 = defCx + (int)(Math.cos(a) * rStart);
                int y1 = defCy + (int)(Math.sin(a) * rStart);
                int x2 = defCx + (int)(Math.cos(a) * rEnd);
                int y2 = defCy + (int)(Math.sin(a) * rEnd);
                g2.drawLine(x1, y1, x2, y2);
            }

            // C. Bụi đất / Đất đá văng tung tóe (Cảm giác quật mạnh xuống nền)
            for (int i = 0; i < 12; i++) {
                // Các cục đá bay tản ra và "rớt" xuống do trọng lực
                double a = (i * Math.PI * 2 / 12);
                int speed = 10 + (i % 4) * 3;
                int r = 20 + impactTime * speed;

                int px = defCx + (int)(Math.cos(a) * r);
                // Trọng lực kéo hạt bụi rớt xuống đất
                int py = defCy + (int)(Math.sin(a) * r) + (impactTime * impactTime / 4);

                // Trộn màu Cát (Nâu xám) và Khói (Xám nhạt)
                if (i % 2 == 0) g2.setColor(GameUtils.getColor(130, 110, 90, Math.max(0, 200 - impactTime * 5))); // Nâu đất
                else g2.setColor(GameUtils.getColor(180, 180, 180, Math.max(0, 200 - impactTime * 5)));          // Xám khói

                int size = Math.max(3, 15 - impactTime / 2);
                // Đá/Bụi hình vuông vuông nhìn gai góc hơn
                g2.fillRect(px - size/2, py - size/2, size, size);
            }
        }

        g2.setComposite(oldComp);
    }

    /// =======================================================
    /// 2. CHIÊU TACKLE (ID 33) - HIỆU ỨNG TÔNG MẠNH (NGÔI SAO VA CHẠM)
    /// =======================================================
    public static void drawTackleImpact(Graphics2D g2, int cx, int cy, int counter) {
        if (counter > 20) return; // Va đập diễn ra rất nhanh

        float alpha = Math.max(0, 1.0f - (counter / 20f));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Vẽ ngôi sao gai góc nhiều cánh
        int numPoints = 8;
        int outerRadius = 40 + counter * 3; // Nở to ra
        int innerRadius = 20 + counter;

        Path2D star = new Path2D.Double();
        for (int i = 0; i < numPoints * 2; i++) {
            double angle = i * Math.PI / numPoints;
            double r = (i % 2 == 0) ? outerRadius : innerRadius;
            double x = cx + Math.cos(angle) * r;
            double y = cy + Math.sin(angle) * r;
            if (i == 0) star.moveTo(x, y);
            else star.lineTo(x, y);
        }
        star.closePath();

        g2.setColor(Color.WHITE);
        g2.fill(star);
        g2.setColor(Color.ORANGE);
        g2.setStroke(new BasicStroke(3));
        g2.draw(star);
    }

    /// =======================================================
    /// CHIÊU QUICK ATTACK (ID 40) - LAO TỚI XÉ GIÓ & VA ĐẬP MẠNH
    /// =======================================================
    public static void drawQuickAttack(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int dashDuration = 8;  // Thời gian lao tới CỰC NHANH (chỉ 8 frame)
        int maxDuration = 30;  // Tổng thời gian chiêu thức ngắn gọn dứt khoát

        if (counter > maxDuration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();

        // =========================================================
        // GIAI ĐOẠN 1: TÀN ẢNH XÉ GIÓ LAO TỚI (DASH)
        // =========================================================
        if (counter <= dashDuration) {
            float progress = (float) counter / dashDuration;

            // Tính toán tọa độ đầu vệt sáng (Đang lao đi)
            int headX = (int) (atkCx + (defCx - atkCx) * progress);
            int headY = (int) (atkCy + (defCy - atkCy) * progress);

            // Tính toán tọa độ đuôi vệt sáng (Dài ra rồi thu ngắn lại khi tới đích)
            float tailProgress = Math.max(0f, progress - 0.4f);
            int tailX = (int) (atkCx + (defCx - atkCx) * tailProgress);
            int tailY = (int) (atkCy + (defCy - atkCy) * tailProgress);

            // Vector vuông góc để tạo 2 vệt gió bay song song 2 bên
            double dx = defCx - atkCx;
            double dy = defCy - atkCy;
            double length = Math.sqrt(dx*dx + dy*dy);
            double nx = -dy / length;
            double ny = dx / length;

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f));

            // Vệt chớp chính giữa (Lõi to, màu Trắng bạc)
            g2.setStroke(new BasicStroke(16, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(255, 255, 255, 200));
            g2.drawLine(tailX, tailY, headX, headY);

            // Lõi phát sáng xanh nhạt bên trong
            g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(200, 240, 255));
            g2.drawLine(tailX, tailY, headX, headY);

            // Vệt gió phụ 1 (Bên trên)
            g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(220, 245, 255, 150));
            g2.drawLine((int)(tailX + nx*25), (int)(tailY + ny*25), (int)(headX + nx*25), (int)(headY + ny*25));

            // Vệt gió phụ 2 (Bên dưới, tụt lại phía sau 1 chút)
            g2.drawLine((int)(tailX - nx*25 - dx*0.1), (int)(tailY - ny*25 - dy*0.1),
                    (int)(headX - nx*25 - dx*0.1), (int)(headY - ny*25 - dy*0.1));
        }

        // =========================================================
        // GIAI ĐOẠN 2: VA ĐẬP CHẤN ĐỘNG (IMPACT STAR)
        // =========================================================
        if (counter >= dashDuration) {
            int impactAge = counter - dashDuration;

            // Nổ to ra trong 3 frame đầu, sau đó thu nhỏ và mờ dần
            float impactAlpha = 1.0f - (impactAge / (float)(maxDuration - dashDuration));
            impactAlpha = Math.max(0f, Math.min(1.0f, impactAlpha));

            if (impactAlpha > 0) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, impactAlpha));

                // Độ lớn của vụ nổ
                int scale = (impactAge < 3) ? (10 + impactAge * 15) : (55 - impactAge * 2);
                scale = Math.max(0, scale);

                // Ngôi sao 8 cánh tạo cảm giác va đập vật lý (Hit Spark)
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                // 4 tia chính (Dài)
                g2.drawLine(defCx - scale, defCy, defCx + scale, defCy);
                g2.drawLine(defCx, defCy - scale, defCx, defCy + scale);

                // 4 tia phụ (Ngắn)
                int diag = (int)(scale * 0.7);
                g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(defCx - diag, defCy - diag, defCx + diag, defCy + diag);
                g2.drawLine(defCx - diag, defCy + diag, defCx + diag, defCy - diag);

                // Điểm nổ lõi (Màu Vàng chanh sáng)
                g2.setColor(GameUtils.getColor(255, 255, 150));
                int coreSize = scale / 2;
                g2.fillOval(defCx - coreSize/2, defCy - coreSize/2, coreSize, coreSize);

                // Tâm trắng chói
                g2.setColor(Color.WHITE);
                g2.fillOval(defCx - coreSize/4, defCy - coreSize/4, coreSize/2, coreSize/2);

                // Vòng sóng xung kích (Shockwave ring) bung ra
                if (impactAge < 10) {
                    g2.setStroke(new BasicStroke(3));
                    g2.setColor(GameUtils.getColor(255, 255, 255, 150));
                    int ringRadius = impactAge * 12;
                    g2.drawOval(defCx - ringRadius/2, defCy - ringRadius/2, ringRadius, ringRadius);
                }
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU FURY SWIPES (ID 154) - CÀO LIÊN HOÀN
    /// =======================================================
    public static void drawFurySwipes(Graphics2D g2, int defCx, int defCy, int counter) {
        int numHits = 2; // [ĐÃ SỬA] Chỉ còn 2 nhát cào cho 1 lần tính sát thương
        int hitInterval = 10; // Khoảng cách giữa 2 nhát là 10 frame cho dễ nhìn
        int maxDuration = numHits * hitInterval + 20;

        if (counter > maxDuration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();

        for (int hit = 0; hit < numHits; hit++) {
            int hitStartFrame = hit * hitInterval;
            int hitAge = counter - hitStartFrame;

            if (hitAge > 0 && hitAge < 18) {
                // Giữ nguyên công thức Alpha mờ dần của bản đẹp
                float hitAlpha = 1.0f - (hitAge / 18f);
                hitAlpha = Math.max(0f, Math.min(1.0f, hitAlpha));
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, hitAlpha));

                // [ĐÃ SỬA] Cố định góc để tạo hình chữ X (Nhát 1 xéo trái, Nhát 2 xéo phải)
                int angleDeg = (hit == 0) ? 45 : -45;
                double angle = Math.toRadians(angleDeg);
                int slashLength = 110 + (hit * 10); // Dài và sắc lẹm

                // Giữ nguyên độ lệch nhẹ cho tự nhiên
                int offX = (hit == 0) ? -5 : 5;
                int offY = (hit == 0) ? -5 : 5;

                for (int i = 0; i < 3; i++) {
                    int spacing = (i - 1) * 18; // Giữ nguyên khoảng cách móng vuốt

                    int sx = (defCx + offX) + spacing + (int)(Math.cos(angle + Math.PI) * slashLength/2);
                    int sy = (defCy + offY) + (int)(Math.sin(angle + Math.PI) * slashLength/2);
                    int ex = (defCx + offX) + spacing + (int)(Math.cos(angle) * slashLength/2);
                    int ey = (defCy + offY) + (int)(Math.sin(angle) * slashLength/2);

                    // --- GIỮ NGUYÊN 3 LỚP HIỆU ỨNG ĐẸP CỦA SẾP ---
                    // LỚP 1: HÀO QUANG ĐỎ CAM
                    g2.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(GameUtils.getColor(255, 69, 0, 120));
                    g2.drawLine(sx, sy, ex, ey);

                    // LỚP 2: VIỀN CAM CHÁY (Glow)
                    g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(GameUtils.getColor(255, 140, 0, 180));
                    g2.drawLine(sx, sy, ex, ey);

                    // LỚP 3: LÕI TRẮNG SẮC LẸM
                    g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(Color.WHITE);
                    g2.drawLine(sx, sy, ex, ey);
                }

                // --- GIỮ NGUYÊN HIỆU ỨNG TÉ LỬA VÀ TIA CHỚP ---
                if (hitAge < 10) {
                    g2.setColor(GameUtils.getColor(255, 255, 200));
                    int flashSize = 50 - hitAge * 3;
                    if (flashSize > 0) {
                        g2.fillOval(defCx + offX - flashSize/2, defCy + offY - flashSize/2, flashSize, flashSize);
                    }

                    g2.setStroke(new BasicStroke(3));
                    g2.setColor(Color.YELLOW);
                    for(int j=0; j<4; j++) {
                        int sSize = 20 + hitAge * 10;
                        double sAngle = Math.toRadians(j * 90 + (hit * 45));
                        g2.drawLine(defCx + offX, defCy + offY,
                                defCx + offX + (int)(Math.cos(sAngle)*sSize),
                                defCy + offY + (int)(Math.sin(sAngle)*sSize));
                    }
                }
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU HYPER FANG (ID 158) - RĂNG NANH KHỔNG LỒ CẮN NÁT ĐỐI THỦ
    /// =======================================================
    public static void drawHyperFang(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int snapFrame = 12; // Khóa mồi trong 12 frame
        int maxDuration = 45; // Kéo dài thêm để xem rõ vụ nổ
        if (counter > maxDuration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();

        // Mờ dần mượt mà ở 15 frame cuối
        float alpha = 1.0f;
        if (counter > 30) {
            alpha = 1.0f - (counter - 30) / 15f;
            alpha = Math.max(0f, Math.min(1.0f, alpha));
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        int cx = defCx;
        int cy = defCy;

        // =========================================================
        // GIAI ĐOẠN 1: TÍNH TOÁN CÚ CẮP (GIA TỐC RẤT MẠNH)
        // =========================================================
        int offsetY = 0;
        if (counter < snapFrame) {
            float progress = (float) counter / snapFrame;
            // Ép gia tốc hàm bậc 3: Lúc đầu hé miệng cực chậm, sau đó táp CỰC NHANH
            offsetY = (int) (80 * (1.0f - progress * progress * progress));
        }

        // =========================================================
        // GIAI ĐOẠN 2: VẼ HÀM RĂNG QUÁI THÚ CHI TIẾT
        // =========================================================
        // Răng sẽ biến mất sau khi cắn xong 10 frame để nhường chỗ cho vụ nổ
        if (counter < snapFrame + 10) {
            for (int jaw = 0; jaw < 2; jaw++) {
                java.awt.geom.Path2D.Double fang = new java.awt.geom.Path2D.Double();
                int sign = (jaw == 0) ? -1 : 1; // Trên đánh xuống, dưới móc lên
                int yPos = cy + sign * offsetY;

                // Thiết kế hàm răng 160px: Có nanh nhọn 2 bên và răng cưa ở giữa
                if (jaw == 0) { // Hàm trên
                    fang.moveTo(cx - 80, yPos);
                    fang.quadTo(cx, yPos - 110, cx + 80, yPos); // Vòm miệng cong lên
                    // Răng cưa đâm xuống (Từ phải sang trái)
                    fang.lineTo(cx + 50, yPos + 35); // Nanh phải
                    fang.lineTo(cx + 30, yPos - 10);
                    fang.lineTo(cx + 10, yPos + 20); // Răng cửa
                    fang.lineTo(cx - 10, yPos - 10);
                    fang.lineTo(cx - 30, yPos + 20); // Răng cửa
                    fang.lineTo(cx - 50, yPos - 10);
                    fang.lineTo(cx - 80, yPos + 35); // Nanh trái
                    fang.closePath();
                } else { // Hàm dưới
                    fang.moveTo(cx - 80, yPos);
                    fang.quadTo(cx, yPos + 110, cx + 80, yPos); // Vòm miệng cong xuống
                    // Răng cưa đâm lên
                    fang.lineTo(cx + 50, yPos - 35);
                    fang.lineTo(cx + 30, yPos + 10);
                    fang.lineTo(cx + 10, yPos - 20);
                    fang.lineTo(cx - 10, yPos + 10);
                    fang.lineTo(cx - 30, yPos - 20);
                    fang.lineTo(cx - 50, yPos + 10);
                    fang.lineTo(cx - 80, yPos - 35);
                    fang.closePath();
                }

                // LỚP 1: Hào quang đỏ lửa rực rỡ ngoài cùng
                g2.setStroke(new BasicStroke(14, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(255, 50, 0, 150)); // Đỏ cam mờ
                g2.draw(fang);

                // LỚP 2: Viền Cam cháy (Glow nhỏ)
                g2.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(255, 140, 0, 220));
                g2.draw(fang);

                // LỚP 3: Viền Vàng chói sắc lẹm
                g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(Color.YELLOW);
                g2.draw(fang);

                // LỚP 4: Lõi răng Trắng ngà
                g2.setColor(GameUtils.getColor(255, 250, 240));
                g2.fill(fang);
            }
        }

        // =========================================================
        // GIAI ĐOẠN 3: VỤ NỔ CHẤN ĐỘNG & SÓNG XUNG KÍCH
        // =========================================================
        if (counter >= snapFrame) {
            int impactAge = counter - snapFrame;
            float impactAlpha = 1.0f - (impactAge / 25f);
            impactAlpha = Math.max(0f, Math.min(1.0f, impactAlpha * alpha));

            if (impactAlpha > 0) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, impactAlpha));

                // HIỆU ỨNG MỚI: Sóng xung kích (Shockwave) bung ra
                float ringStroke = 8f - (impactAge / 3f);
                if (ringStroke > 0) {
                    g2.setStroke(new BasicStroke(ringStroke));
                    g2.setColor(GameUtils.getColor(255, 200, 0, 180));
                    int ringRadius = impactAge * 15; // Vòng bung cực nhanh
                    g2.drawOval(cx - ringRadius/2, cy - ringRadius/2, ringRadius, ringRadius);
                }

                // Ngôi sao nổ xé rách không gian (Bự hơn bản cũ)
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int hitSize = 60 + impactAge * 3;
                g2.drawLine(cx - hitSize, cy, cx + hitSize, cy);
                g2.drawLine(cx, cy - hitSize, cx, cy + hitSize);

                g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int diagSize = (int)(hitSize * 0.7);
                g2.drawLine(cx - diagSize, cy - diagSize, cx + diagSize, cy + diagSize);
                g2.drawLine(cx - diagSize, cy + diagSize, cx + diagSize, cy - diagSize);

                // Tâm nổ rực sáng
                g2.setColor(GameUtils.getColor(255, 255, 150));
                g2.fillOval(cx - 35, cy - 35, 70, 70);
                g2.setColor(Color.WHITE);
                g2.fillOval(cx - 20, cy - 20, 40, 40);

                // Mảnh văng năng lượng xen kẽ Cam/Vàng
                java.util.Random rand = new java.util.Random(158);
                for (int i = 0; i < 12; i++) {
                    double angle = Math.toRadians(i * 30 + rand.nextInt(15));
                    int dist = 30 + impactAge * 12;
                    int sx = cx + (int)(Math.cos(angle) * dist);
                    int sy = cy + (int)(Math.sin(angle) * dist);
                    int ex = sx + (int)(Math.cos(angle) * 20);
                    int ey = sy + (int)(Math.sin(angle) * 20);

                    g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    if (i % 2 == 0) g2.setColor(Color.YELLOW);
                    else g2.setColor(GameUtils.getColor(255, 140, 0)); // Màu cam xen kẽ

                    g2.drawLine(sx, sy, ex, ey);
                }
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU FURY ATTACK (ID 31) - MỔ LIÊN HOÀN (STYLE 1 NHỊP)
    /// =======================================================
    public static void drawFuryAttack(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        // Tăng tổng thời gian lên 35 frame để đủ diễn 2 nhát liên tiếp
        int maxDuration = 35;
        if (counter > maxDuration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();

        // TÍNH GÓC CƠ BẢN TỪ MÌNH SANG ĐỊCH
        double baseAngle = Math.atan2(defCy - atkCy, defCx - atkCx);

        // VẼ 2 NHÁT THEO NHỊP (i=0: Trái đâm trước, i=1: Phải đâm sau)
        for (int i = 0; i < 2; i++) {
            // [CÔNG NGHỆ LÕI]: Tách nhịp! Nhát 2 sẽ xuất hiện trễ hơn nhát 1 khoảng 10 frame
            int startFrame = i * 10;
            int age = counter - startFrame;

            // Chỉ vẽ nhát đâm khi tới đúng lượt của nó
            if (age >= 0 && age < 20) {
                // Hiệu ứng mờ dần riêng biệt cho từng nhát
                float alpha = 1.0f - (age / 20f);
                alpha = Math.max(0f, Math.min(1.0f, alpha));
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                // Nhát 0: Xéo trái 30 độ | Nhát 1: Xéo phải 30 độ
                double offsetAngle = Math.toRadians(i == 0 ? -30 : 30);
                double finalAngle = baseAngle + offsetAngle;

                int length = 120;
                int sx = defCx + (int)(Math.cos(finalAngle + Math.PI) * length);
                int sy = defCy + (int)(Math.sin(finalAngle + Math.PI) * length);
                int ex = defCx + (int)(Math.cos(finalAngle) * 5);
                int ey = defCy + (int)(Math.sin(finalAngle) * 5);

                // --- VẼ LƯỠI ĐÂM 3 LỚP ---
                // Lớp 1: Hào quang gió cam/vàng
                g2.setStroke(new BasicStroke(15, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(255, 200, 100, 100));
                g2.drawLine(sx, sy, ex, ey);

                // Lớp 2: Lõi vàng rực
                g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(255, 255, 100));
                g2.drawLine(sx, sy, ex, ey);

                // Lớp 3: Tâm trắng chói sắc lẹm
                g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(Color.WHITE);
                g2.drawLine(sx, sy, ex, ey);

                // --- HIỆU ỨNG VA CHẠM ĐỘC LẬP CHO MỖI NHÁT ---
                if (age < 10) {
                    float impactAlpha = 1.0f - (age / 10f);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, impactAlpha));

                    // Nổ sáng tâm
                    g2.setColor(Color.WHITE);
                    int flashSize = 50 - age * 5;
                    if (flashSize > 0) {
                        g2.fillOval(defCx - flashSize/2, defCy - flashSize/2, flashSize, flashSize);
                    }

                    // Vệt chớp (+) khi đâm trúng
                    g2.setStroke(new BasicStroke(4));
                    g2.setColor(GameUtils.getColor(255, 255, 150));
                    int crossSize = 20 + age * 6;
                    g2.drawLine(defCx - crossSize, defCy, defCx + crossSize, defCy);
                    g2.drawLine(defCx, defCy - crossSize, defCx, defCy + crossSize);
                }
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// WRAP (QUẤN - ID 35)
    //// Hiệu ứng: Các vòng cơ thể trơn bóng (màu hồng/tím) quấn quanh đối thủ
    /// và siết chặt nhịp nhàng giống như loài rắn.
    /// =======================================================
    public static void drawWrap(Graphics2D g2, Rectangle defenderRect, int counter) {
        // Vòng đời của animation là 60 frame
        if (counter > 60) return;

        // Lấy tâm và kích thước của nạn nhân
        int cx = defenderRect.x + defenderRect.width / 2;
        int cy = defenderRect.y + defenderRect.height / 2;
        int targetWidth = defenderRect.width + 30; // Tròn và bè hơn Bind một chút

        // 1. TÍNH TOÁN ĐỘ SIẾT (WOBBLE)
        // Hàm Sin tạo nhịp đập: Siết vào -> Nhả ra
        int squeeze = (int) (Math.sin(counter * 0.8) * 10);

        // 2. TÍNH TOÁN CHIỀU DÀI VÒNG QUẤN
        int wrapWidth = Math.min(targetWidth, counter * 16) - squeeze;
        if (wrapWidth < 0) wrapWidth = 0;

        // 3. TÍNH TOÁN ĐỘ MỜ (FADE OUT)
        int alpha = 255;
        if (counter > 45) {
            alpha = (60 - counter) * 17;
            if (alpha < 0) alpha = 0;
            if (alpha > 255) alpha = 255;
        }

        // Vẽ các vòng quấn (Dùng 2 vòng to để tạo cảm giác cơ thể con rắn)
        for (int i = -1; i <= 1; i += 2) {
            int yOffset = i * 18;

            // Vẽ viền ngoài cơ thể rắn (Màu tím/hồng đậm)
            g2.setColor(GameUtils.getColor(160, 50, 120, alpha));
            g2.setStroke(new BasicStroke(16f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawArc(cx - wrapWidth / 2, cy + yOffset - 10, wrapWidth, 25, 180, 180);

            // Vẽ lõi trong cơ thể rắn (Màu hồng nhạt/sáng bóng để tạo độ trơn tuột 3D)
            g2.setColor(GameUtils.getColor(240, 140, 180, alpha));
            g2.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawArc(cx - wrapWidth / 2, cy + yOffset - 10, wrapWidth, 25, 180, 180);
        }

        // 4. HIỆU ỨNG NHỨC NHỐI (NHÁY ĐỎ) KHI BỊ SIẾT MẠNH
        if (Math.sin(counter * 0.8) > 0.8 && counter < 50) {
            g2.setColor(GameUtils.getColor(255, 0, 0, 120)); // Đỏ trong suốt
            g2.fillOval(defenderRect.x - 10, defenderRect.y - 10, defenderRect.width + 20, defenderRect.height + 20);
        }
    }

    /// =======================================================
    /// ID 163: SLASH (CÀO XÉ / CHÉM)
    /// Hiệu ứng: 3 vết móng vuốt chém chéo xuống mục tiêu cực nhanh,
    /// để lại tàn ảnh và tia lửa văng tung tóe.
    /// =======================================================
    public static void drawSlash(Graphics2D g2, int defCx, int defCy, int counter) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int totalFrames = 40; // Chiêu ra đòn cực nhanh, dứt khoát trong 40 frame
        if (counter >= totalFrames) return;

        java.awt.geom.AffineTransform oldXForm = g2.getTransform();

        // ==========================================
        // 1. GIAI ĐOẠN 1: 3 VẾT CHÉM (CLAW MARKS)
        // ==========================================
        // 3 vết móng vuốt, mỗi vết bắt đầu trễ hơn vết trước 4 frame
        for (int i = 0; i < 3; i++) {
            int startFrame = i * 4;
            int slashDuration = 8; // Tốc độ chém 1 vệt siêu nhanh (8 frame)

            if (counter >= startFrame && counter < startFrame + 20) {
                // Tính tiến trình cào (từ 0.0 đến 1.0)
                float prog = Math.min(1.0f, (counter - startFrame) / (float)slashDuration);

                // Mờ dần tàn ảnh sau khi chém xong
                int alpha = 255;
                if (counter > startFrame + slashDuration) {
                    alpha = (int)(255 * (1.0f - (counter - startFrame - slashDuration) / 12.0f));
                }
                alpha = Math.max(0, Math.min(255, alpha));

                // Khoảng cách giữa các móng vuốt (Chém chéo từ góc Trái-Trên xuống Phải-Dưới)
                int offsetX = (i - 1) * 30; // Móng 1 bên trái, Móng 2 ở giữa, Móng 3 bên phải
                int offsetY = (i - 1) * -15;

                // Tọa độ bắt đầu và kết thúc của vệt cào
                int startX = defCx - 60 + offsetX;
                int startY = defCy - 70 + offsetY;
                int endX = defCx + 60 + offsetX;
                int endY = defCy + 70 + offsetY;

                // Cập nhật điểm nhọn của vệt chém theo tiến trình thời gian
                int curX = (int)(startX + (endX - startX) * prog);
                int curY = (int)(startY + (endY - startY) * prog);

                // --- VẼ KIẾM KHÍ (SLASH AURA) ---
                // Lớp 1: Hào quang ngoài cùng (Xanh lơ bạc / Light Steel Blue)
                g2.setColor(GameUtils.getColor(176, 196, 222, alpha / 2));
                g2.setStroke(new BasicStroke(12.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(startX, startY, curX, curY);

                // Lớp 2: Hào quang giữa (Trắng bạc)
                g2.setColor(GameUtils.getColor(230, 240, 255, alpha));
                g2.setStroke(new BasicStroke(6.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(startX, startY, curX, curY);

                // Lớp 3: Lõi sắc lẹm (Trắng tinh)
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(startX, startY, curX, curY);
            }
        }

        // ==========================================
        // 2. GIAI ĐOẠN 2: CHỚP SÁNG VÀ TIA LỬA VĂNG (IMPACT SPARKS)
        // Kích hoạt khi móng vuốt số 2 chạm giữa tâm mục tiêu
        // ==========================================
        int impactFrame = 12;
        if (counter >= impactFrame && counter < impactFrame + 25) {
            float sparkProg = (counter - impactFrame) / 25.0f; // 0.0 -> 1.0
            int sparkAlpha = (int)(255 * (1.0f - sparkProg));
            sparkAlpha = Math.max(0, Math.min(255, sparkAlpha));

            // Hiệu ứng chớp lóa chớp nhoáng 1 frame lúc va chạm
            if (counter == impactFrame || counter == impactFrame + 1) {
                g2.setColor(GameUtils.getColor(255, 255, 255, 150));
                g2.fillOval(defCx - 80, defCy - 80, 160, 160);
            }

            // Hạt tia lửa (Sparks) văng ra xung quanh
            int numSparks = 8;
            for (int s = 0; s < numSparks; s++) {
                // Phân bố tia lửa bung tròn
                double angle = s * (Math.PI * 2 / numSparks) + (counter * 0.1);
                int dist = (int)(10 + 80 * sparkProg); // Bắn xa ra 80px

                int px = defCx + (int)(dist * Math.cos(angle));
                int py = defCy + (int)(dist * Math.sin(angle));

                // Méo mó quỹ đạo (giật giật)
                px += (int)(Math.sin(counter * 0.5 + s) * 10);

                // Các hạt tia lửa có hình thoi nhỏ
                g2.translate(px, py);
                g2.rotate(angle);

                g2.setColor(GameUtils.getColor(255, 255, 200, sparkAlpha)); // Vàng nhạt
                g2.fillOval(-6, -2, 12, 4); // Hình bầu dục dẹt giống tia lửa
                g2.setColor(Color.WHITE);
                g2.fillOval(-3, -1, 6, 2);

                g2.setTransform(oldXForm);
            }
        }
    }

    /// =======================================================
    /// 1. SKULL BASH (HIỆP 1) - TỤ LỰC VÀ TĂNG GIÁP
    /// =======================================================
    public static void drawSkullBashCharge(Graphics2D g2, int cx, int cy, int counter) {
        float alpha = (counter < 45) ? 1.0f : Math.max(0f, (60 - counter) / 15f);
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // 1. Vòng năng lượng co rút dần vào trong (Thể hiện sự "tích tụ" sức mạnh)
        g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(GameUtils.getColor(220, 220, 220, 180)); // Màu Bạc/Trắng thép

        int radius1 = 120 - (counter * 2); // Vòng 1 rút nhanh
        if (radius1 > 0) {
            g2.drawOval(cx - radius1, cy - radius1, radius1 * 2, radius1 * 2);
        }

        int radius2 = 180 - (counter * 3); // Vòng 2 rút cực nhanh
        if (radius2 > 0) {
            g2.drawOval(cx - radius2, cy - radius2, radius2 * 2, radius2 * 2);
        }

        // 2. Tỏa hào quang thép bảo vệ (Tượng trưng cho buff Defense)
        if (counter > 15) {
            int shieldRadius = 40 + (int)(Math.sin(counter * 0.3) * 15);
            RadialGradientPaint shieldGlow = new RadialGradientPaint(
                    new Point(cx, cy), shieldRadius,
                    new float[]{0.0f, 1.0f},
                    new Color[]{GameUtils.getColor(255, 255, 255, 200), GameUtils.getColor(150, 180, 200, 0)}
            );
            g2.setPaint(shieldGlow);
            g2.fillOval(cx - shieldRadius, cy - shieldRadius, shieldRadius * 2, shieldRadius * 2);
        }

        g2.setComposite(oldComp);
    }
    /// =======================================================
    /// 2. SKULL BASH (HIỆP 2) - LAO TỚI HÚC TUNG MỤC TIÊU
    /// =======================================================
    public static void drawSkullBashAttack(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        float alpha = (counter < 45) ? 1.0f : Math.max(0f, (60 - counter) / 15f);
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // GIAI ĐOẠN 1: LAO NHƯ MỘT QUẢ TINH TÚ (Từ khung 0 -> 15)
        if (counter <= 15) {
            float progress = counter / 15f;
            // Gia tốc cong (Easting) để húc lao đi cực gắt
            progress = progress * progress;

            int currentX = atkCx + (int)((defCx - atkCx) * progress);
            int currentY = atkCy + (int)((defCy - atkCy) * progress);

            // Vệt tàn ảnh lao đi (Màu xám/trắng)
            g2.setColor(GameUtils.getColor(255, 255, 255, 150));
            g2.setStroke(new BasicStroke(25, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(atkCx, atkCy, currentX, currentY);

            // Lõi đầu húc đằng trước
            g2.setColor(Color.WHITE);
            g2.fillOval(currentX - 20, currentY - 20, 40, 40);
        }
        // GIAI ĐOẠN 2: VA CHẠM BÙNG NỔ (Từ khung 15 -> 60)
        else {
            int impactTime = counter - 15;

            // 1. Quầng sáng nổ cực mạnh tại tâm kẻ địch
            int boomRadius = 60 + (int)(Math.sin(impactTime * 0.4) * 20);
            if (impactTime < 25) {
                RadialGradientPaint boomGlow = new RadialGradientPaint(
                        new Point(defCx, defCy), boomRadius,
                        new float[]{0.0f, 0.8f, 1.0f},
                        new Color[]{Color.WHITE, GameUtils.getColor(255, 180, 50, 180), GameUtils.getColor(255, 50, 0, 0)}
                );
                g2.setPaint(boomGlow);
                g2.fillOval(defCx - boomRadius, defCy - boomRadius, boomRadius * 2, boomRadius * 2);
            }

            // 2. Tia năng lượng tóe ra xung quanh (Hình ngôi sao chấn động)
            if (impactTime < 20) {
                g2.setColor(GameUtils.getColor(255, 220, 100, 200));

                // [ĐÃ FIX LỖI CRASH]: Dùng Math.max chốt đáy để nét vẽ luôn >= 1.0f (Không bao giờ bị âm)
                float thickness = Math.max(1.0f, 5 + (20 - impactTime) / 4f);
                g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                for (int i = 0; i < 8; i++) {
                    double angle = i * (Math.PI / 4) + (impactTime * 0.05);
                    int rStart = 20 + impactTime * 3;
                    int rEnd = rStart + 30 + impactTime * 2;
                    int x1 = defCx + (int)(Math.cos(angle) * rStart);
                    int y1 = defCy + (int)(Math.sin(angle) * rStart);
                    int x2 = defCx + (int)(Math.cos(angle) * rEnd);
                    int y2 = defCy + (int)(Math.sin(angle) * rEnd);
                    g2.drawLine(x1, y1, x2, y2);
                }
            }
        }

        g2.setComposite(oldComp);
    }

    /// =======================================================
    /// RAPID SPIN (229) - LỐC XOÁY QUÉT BÃI MÌN
    /// =======================================================
    public static void drawRapidSpin(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        float alpha = (counter < 45) ? 1.0f : Math.max(0f, (60 - counter) / 15f);
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // 1. GIAI ĐOẠN 1 (0 -> 20 frame đầu): Bùng nổ luồng gió quét sạch bẫy (Spikes, Leech Seed...)
        if (counter < 25) {
            int burstRadius = counter * 6; // Gió thổi phình to cực nhanh
            int burstAlpha = Math.max(0, 200 - counter * 8);

            g2.setColor(GameUtils.getColor(220, 240, 255, burstAlpha));
            g2.setStroke(new BasicStroke(4));
            // Sóng xung kích tỏa ra xung quanh kẻ ra đòn
            g2.drawOval(atkCx - burstRadius, atkCy - burstRadius, burstRadius * 2, burstRadius * 2);
            g2.drawOval(atkCx - burstRadius + 10, atkCy - burstRadius + 10, (burstRadius - 10) * 2, (burstRadius - 10) * 2);
        }

        // 2. TÍNH TOÁN TỌA ĐỘ DI CHUYỂN (Lao từ Ta sang Địch)
        float progress = 0f;
        if (counter < 10) progress = 0f; // Đứng gồng gió 10 frame
        else if (counter < 25) {
            progress = (counter - 10) / 15f;
            progress = progress * progress; // Gia tốc cong (Lao đi vun vút)
        } else if (counter < 40) {
            progress = 1f; // Chạm mục tiêu
        } else {
            progress = Math.max(0f, 1f - (counter - 40) / 10f); // Bật ngược về
        }

        int currentX = atkCx + (int)((defCx - atkCx) * progress);
        int currentY = atkCy + (int)((defCy - atkCy) * progress);

        // 3. VẼ LỐC XOÁY BAO BỌC POKEMON (Spinning Tornado)
        g2.setColor(GameUtils.getColor(200, 230, 255, 200)); // Màu trắng xanh của gió
        g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Vẽ 5 vòng elip xếp chồng lên nhau tạo hình phễu lốc xoáy
        for (int i = 0; i < 5; i++) {
            // Tốc độ xoay chóng mặt (0.6)
            double angle = (counter * 0.6) + (i * Math.PI / 2);

            // Chiều rộng vòng gió thay đổi để tạo hiệu ứng 3D xoay tít
            int width = 70 + (int)(Math.sin(angle) * 30) - (i * 5);
            int height = 20 + (int)(Math.cos(angle) * 10);

            // Dời các vòng lên dần tạo thành cột lốc xoáy
            int yOffset = -30 + (i * 15);

            g2.drawOval(currentX - width/2, currentY + yOffset - height/2, width, height);
        }

        // 4. HIỆU ỨNG VA CHẠM (Chỉ nổ khi vừa chạm vào Địch từ frame 25 -> 40)
        if (counter >= 25 && counter <= 40) {
            int impactTime = counter - 25;
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(4));

            // Vẽ các tia chớp/vết xé gió văng ra tứ tung
            for(int i = 0; i < 6; i++) {
                double a = (i * Math.PI * 2 / 6) + (impactTime * 0.2);
                int rStart = 20 + impactTime * 4;
                int rEnd = rStart + 20;
                int x1 = defCx + (int)(Math.cos(a) * rStart);
                int y1 = defCy + (int)(Math.sin(a) * rStart);
                int x2 = defCx + (int)(Math.cos(a) * rEnd);
                int y2 = defCy + (int)(Math.sin(a) * rEnd);
                g2.drawLine(x1, y1, x2, y2);
            }
        }

        g2.setComposite(oldComp);
    }

    /// =======================================================
    /// MASSIVE EXPLOSION (120 - Self-Destruct, 153 - Explosion)
    /// =======================================================
    public static void drawMassiveExplosion(Graphics2D g2, int atkCx, int atkCy, Rectangle defenderRect, int counter, int moveId) {
        float alpha = (counter < 75) ? 1.0f : Math.max(0f, (90 - counter) / 15f);
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        java.awt.geom.AffineTransform oldTx = g2.getTransform();

        // [HIỆU ỨNG ĐẶC BIỆT]: Rung màn hình (Screen Shake) cực mạnh
        if (counter >= 20 && counter <= 60) {
            int intensity = (moveId == 153) ? 15 : 10; // Explosion rung mạnh hơn
            g2.translate(GameUtils.randomRange(-intensity, intensity), GameUtils.randomRange(-intensity, intensity));
        }

        // 1. GIAI ĐOẠN TÍCH TỤ (0 -> 25 frame)
        if (counter < 25) {
            float pulse = (float) Math.abs(Math.sin(counter * 0.4));
            int radius = (int) (40 + (counter * 3) + (20 * pulse));
            // Cầu năng lượng Vàng/Cam nén chặt, nhấp nháy
            g2.setColor(GameUtils.getColor(255, 200, 50, 200));
            g2.fillOval(atkCx - radius / 2, atkCy - radius / 2, radius, radius);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(3));
            g2.drawOval(atkCx - (radius - 10) / 2, atkCy - (radius - 10) / 2, radius - 10, radius - 10);
        }

        // 2. CHỚP SÁNG BLINDING (20 -> 35 frame)
        if (counter >= 20 && counter <= 35) {
            int flashAlpha = Math.max(0, 255 - (counter - 20) * 15);
            g2.setColor(GameUtils.getColor(255, 255, 255, flashAlpha));
            // Phủ trắng toàn màn hình
            g2.fillRect(-1000, -1000, 3000, 3000);
        }

        // 3. VỤ NỔ COLOSSAL & KHÓI BỤI (25 -> 80 frame)
        if (counter >= 25) {
            int time = counter - 25;
            int baseRadius = (moveId == 153) ? 300 : 200; // Explosion to hơn
            int radius = (int) (baseRadius * (1.0f - (float) Math.pow(1.0f - Math.min(1.0f, time / 40.0f), 3)));

            // [FIX CRASH TẠI ĐÂY]: Ép bán kính (radius) luôn >= 1 để Java không bị văng lỗi
            int safeRadius = Math.max(1, radius);

            // A. Lõi nổ chói lòa
            if (time < 30) {
                RadialGradientPaint glow = new RadialGradientPaint(
                        new Point(atkCx, atkCy), safeRadius, new float[]{0.0f, 0.7f, 1.0f},
                        new Color[]{GameUtils.getColor(255, 255, 200, 255), GameUtils.getColor(255, 100, 0, 200), GameUtils.getColor(255, 50, 0, 0)}
                );
                g2.setPaint(glow);
                g2.fillOval(atkCx - safeRadius, atkCy - safeRadius, safeRadius * 2, safeRadius * 2);
            }

            // B. Khói bụi cuồn cuộn
            g2.setStroke(new BasicStroke(2));
            java.util.Random rand = new java.util.Random(moveId); // Dùng seed cố định
            for (int i = 0; i < 20; i++) {
                double angle = rand.nextDouble() * Math.PI * 2;
                int dist = (int) (safeRadius * (0.5f + rand.nextDouble() * 0.5f));
                int cloudR = 40 + rand.nextInt(40) + (time / 2);
                int cloudX = atkCx + (int) (Math.cos(angle) * dist);
                int cloudY = atkCy + (int) (Math.sin(angle) * dist);

                int smokeAlpha = Math.max(0, 200 - time * 3 - rand.nextInt(50));

                // Chỉ vẽ khói nếu nó chưa mờ hẳn
                if (smokeAlpha > 0) {
                    if (rand.nextBoolean()) g2.setColor(GameUtils.getColor(50, 50, 50, smokeAlpha)); // Khói đen
                    else g2.setColor(GameUtils.getColor(150, 150, 150, smokeAlpha)); // Khói xám

                    g2.fillOval(cloudX - cloudR, cloudY - cloudR, cloudR * 2, cloudR * 2);
                }
            }
        }

        // 4. HẬU QUẢ: TARGETS BỊ THỔI BAY & USER NGẤT (30 -> 90 frame)
        if (counter >= 30) {
            int time = counter - 30;

            // A. Thổi bay targets (Defender)
            if (defenderRect != null && time < 40) {
                g2.setColor(GameUtils.getColor(255, 255, 255, Math.max(0, 200 - time * 5)));
                g2.setFont(new Font("Arial", Font.BOLD, 40));
                g2.drawString("HIT ALL!", defenderRect.x, defenderRect.y - 50);

                // Vẽ sóng xung kích bọc targets
                g2.setStroke(new BasicStroke(5 + time / 2));
                int shockR = 50 + time * 10;
                g2.drawOval(defenderRect.x + defenderRect.width / 2 - shockR, defenderRect.y + defenderRect.height / 2 - shockR, shockR * 2, shockR * 2);
            }

            // B. User ngất, hiện spirals
            if (time < 50) {
                g2.setColor(GameUtils.getColor(255, 255, 255, Math.max(0, 200 - time * 4)));
                g2.setFont(new Font("Arial", Font.ITALIC, 25));
                g2.drawString("FAINTED", atkCx - 50, atkCy - 20);

                // Vẽ spirals quanh user
                for (int i = 0; i < 3; i++) {
                    int spirR = 20 + time / 2;
                    double spirA = time * 0.2 + i * Math.PI * 2 / 3;
                    int spirX = atkCx + (int) (Math.cos(spirA) * spirR);
                    int spirY = atkCy + (int) (Math.sin(spirA) * spirR);
                    g2.fillOval(spirX - 5, spirY - 5, 10, 10);
                }
            }
        }

        g2.setTransform(oldTx);
        g2.setComposite(oldComp);
    }

    /// =======================================================
    /// RAGE (99) - CƠN THỊNH NỘ ĐIÊN CUỒNG
    /// =======================================================
    public static void drawRage(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int duration = 60; // Kéo dài 60 frame
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // =========================================================
        // GIAI ĐOẠN 1: TÍCH TỤ CƠN ĐIÊN (Frame 1 -> 30)
        // =========================================================
        if (counter <= 30) {
            float p = counter / 30f; // 0.0 -> 1.0

            // 1. Hào quang nộ khí đỏ rực bốc lên như lửa
            int auraRadius = 40 + (int)(p * 60);
            float alpha = p < 0.8f ? p : (1.0f - p) * 5f; // Hiện rõ dần rồi chớp tắt
            if (alpha > 1f) alpha = 1f;

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.7f));
            for (int i = 0; i < 3; i++) {
                int r = auraRadius - (i * 15);
                if (r > 0) {
                    // Lửa rung giật hỗn loạn
                    int offsetX = (int)(Math.random() * 12 - 6);
                    int offsetY = (int)(Math.random() * 12 - 6);
                    // Lõi vàng cam, vỏ đỏ thẫm
                    g2.setColor(i == 0 ? GameUtils.getColor(200, 0, 0) : i == 1 ? GameUtils.getColor(255, 80, 0) : GameUtils.getColor(255, 200, 0));
                    g2.fillOval(atkCx - r + offsetX, atkCy - r + offsetY - (int)(p * 40), r * 2, r * 2);
                }
            }

            // 2. Biểu tượng tức giận Anime (Gân máu 💢 nổi lên góc phải trên đầu)
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            int veinX = atkCx + 40;
            int veinY = atkCy - 50;
            int vSize = 10 + (int)(p * 15); // Phình to dần

            // Vẽ viền outline trắng cho gân
            g2.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Color.WHITE);
            g2.drawLine(veinX - vSize, veinY - vSize, veinX + vSize, veinY + vSize);
            g2.drawLine(veinX - vSize, veinY + vSize, veinX + vSize, veinY - vSize);

            // Vẽ lõi gân máu đỏ tươi
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Color.RED);
            g2.drawLine(veinX - vSize, veinY - vSize, veinX + vSize, veinY + vSize);
            g2.drawLine(veinX - vSize, veinY + vSize, veinX + vSize, veinY - vSize);
        }

        // =========================================================
        // GIAI ĐOẠN 2: XẢ GIẬN BẠO LỰC (Frame 31 -> 60)
        // =========================================================
        if (counter > 30) {
            int impactAge = counter - 30;
            float p = impactAge / 30f;
            float fadeOut = 1.0f - p;

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            // Tâm va chạm bùng nổ màu Cam Đỏ
            if (impactAge < 10) {
                float starP = impactAge / 10f;
                int radius = (int)(120 * Math.sin(starP * Math.PI));
                g2.setColor(GameUtils.getColor(255, 50, 0, 150));
                g2.fillOval(defCx - radius/2, defCy - radius/2, radius, radius);
            }

            // Vẽ 5-6 nhát cào/đấm lộn xộn đỏ rực hiện ra liên tiếp
            java.util.Random rand = new java.util.Random(99); // Seed cố định để nét chém không bị giật

            for (int i = 0; i < 6; i++) {
                // Mỗi nhát cào xuất hiện cách nhau 3 frame tạo cảm giác đấm liên hoàn
                if (impactAge > i * 3) {
                    int length = 50 + rand.nextInt(50); // Nét dài ngắn lộn xộn
                    int angle = rand.nextInt(360);
                    int cx = defCx + rand.nextInt(60) - 30;
                    int cy = defCy + rand.nextInt(60) - 30;

                    int x1 = cx + (int)(Math.cos(Math.toRadians(angle)) * length);
                    int y1 = cy + (int)(Math.sin(Math.toRadians(angle)) * length);
                    int x2 = cx - (int)(Math.cos(Math.toRadians(angle)) * length);
                    int y2 = cy - (int)(Math.sin(Math.toRadians(angle)) * length);

                    // Lớp viền nhát chém (Đỏ tối)
                    g2.setColor(GameUtils.getColor(150, 0, 0));
                    g2.setStroke(new BasicStroke(18f * fadeOut, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(x1, y1, x2, y2);

                    // Lớp lõi nhát chém (Cam chói hoặc Trắng)
                    g2.setColor(i % 2 == 0 ? GameUtils.getColor(255, 100, 0) : Color.WHITE);
                    g2.setStroke(new BasicStroke(6f * fadeOut, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(x1, y1, x2, y2);
                }
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
        g2.setTransform(oldTx);
    }

    /// =======================================================
    /// ENDEAVOR (283) - NỖ LỰC SINH TỒN (CHIA SẺ NỖI ĐAU)
    /// =======================================================
    public static void drawEndeavor(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int duration = 85; // Tăng thêm xíu thời gian để diễn tả cú đứt dây
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Tâm điểm giữa 2 Pokémon (Nơi sợi dây sẽ bị đứt)
        int midX = (atkCx + defCx) / 2;
        int midY = (atkCy + defCy) / 2;

        // =========================================================
        // GIAI ĐOẠN 1: BẮN SỢI DÂY & DUY TRÌ LIÊN KẾT (Frame 1 -> 45)
        // =========================================================
        if (counter <= 45) {
            float p = counter / 15f; // Tốc độ phóng dây lúc đầu
            if (p > 1.0f) p = 1.0f;

            int curX = atkCx + (int)((defCx - atkCx) * p);
            int curY = atkCy + (int)((defCy - atkCy) * p);

            // Dây liên kết nhịp đập (Pulsing) khi đã nối xong
            float pulse = (counter > 15) ? (float)Math.abs(Math.sin(counter * 0.3)) : 1.0f;

            // 1. Dây liên kết màu Đỏ Sẫm
            g2.setStroke(new BasicStroke(6f + (2f * pulse), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(150, 0, 20, 200));
            g2.drawLine(atkCx, atkCy, curX, curY);

            // 2. Lõi dây màu Trắng rực
            g2.setStroke(new BasicStroke(2f + pulse, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(255, 200, 200));
            g2.drawLine(atkCx, atkCy, curX, curY);
        }

        // =========================================================
        // GIAI ĐOẠN 2: SIẾT CHẶT VÀ RÚT LẤY SINH MỆNH (Frame 15 -> 55)
        // =========================================================
        if (counter > 15 && counter <= 55) {
            float p = (counter - 15) / 40f;
            float alpha = p < 0.5f ? p * 2 : (1.0f - p) * 2;

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // Vòng tròn ép sát thương thu hẹp dần trên đầu kẻ địch
            int radius = 120 - (int)(p * 100);
            g2.setStroke(new BasicStroke(8f));
            g2.setColor(GameUtils.getColor(180, 0, 0));
            g2.drawOval(defCx - radius, defCy - radius, radius * 2, radius * 2);

            g2.setStroke(new BasicStroke(3f));
            g2.setColor(Color.WHITE);
            g2.drawOval(defCx - radius, defCy - radius, radius * 2, radius * 2);

            // Quả cầu linh hồn bị hút ngược từ Địch về Ta
            int transferX = defCx + (int)((atkCx - defCx) * p);
            int transferY = defCy + (int)((atkCy - defCy) * p);

            g2.setColor(GameUtils.getColor(255, 50, 50, 150));
            g2.fillOval(transferX - 25, transferY - 25, 50, 50);
            g2.setColor(Color.WHITE);
            g2.fillOval(transferX - 10, transferY - 10, 20, 20);
        }

        // =========================================================
        // GIAI ĐOẠN 3: ĐỨT PHỰT SỢI DÂY (Frame 46 -> 65)
        // =========================================================
        if (counter > 45 && counter <= 65) {
            float snapP = (counter - 45) / 20f; // 0.0 -> 1.0
            float fadeOut = 1.0f - snapP;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            // Tọa độ 2 đầu dây bị đứt (Văng ngược lại về phía chủ nhân như dây thun)
            int aEndX = midX + (int)((atkCx - midX) * snapP);
            int aEndY = midY + (int)((atkCy - midY) * snapP);

            int dEndX = midX + (int)((defCx - midX) * snapP);
            int dEndY = midY + (int)((defCy - midY) * snapP);

            // Vẽ 2 nửa sợi dây đang co rút lại
            g2.setStroke(new BasicStroke(8f * fadeOut, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(150, 0, 20));
            g2.drawLine(atkCx, atkCy, aEndX, aEndY); // Nửa của ta
            g2.drawLine(defCx, defCy, dEndX, dEndY); // Nửa của địch

            // Các mảnh vỡ năng lượng bắn tung tóe tại điểm đứt (midX, midY)
            java.util.Random rand = new java.util.Random(283);
            for (int i = 0; i < 15; i++) {
                int angle = rand.nextInt(360);
                int dist = (int)(60 * snapP * (0.5 + rand.nextDouble()));
                int px = midX + (int)(Math.cos(Math.toRadians(angle)) * dist);
                int py = midY + (int)(Math.sin(Math.toRadians(angle)) * dist) + (int)(snapP * 20); // Rớt xuống nhẹ

                int size = (int)(8 * fadeOut);
                g2.setColor(i % 2 == 0 ? Color.WHITE : Color.RED);

                // Vẽ các mảnh kính/dây vỡ xoay lộn xộn
                g2.setTransform(oldTx);
                g2.translate(px, py);
                g2.rotate(snapP * Math.PI * rand.nextDouble());
                g2.fillRect(-size/2, -size/2, size, size);
                g2.setTransform(oldTx);
            }
        }

        // =========================================================
        // GIAI ĐOẠN 4: BÙNG NỔ ÉP MÁU (Frame 60 -> 85)
        // =========================================================
        if (counter > 60) {
            int impactAge = counter - 60;
            float p = impactAge / 25f;
            float fadeOut = Math.max(0, 1.0f - p);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            // Vụ nổ xám-đỏ tại vị trí kẻ thù (Màu của sự suy kiệt)
            int r = Math.max(1, (int)(180 * Math.sin(p * Math.PI / 2)));
            RadialGradientPaint boom = new RadialGradientPaint(
                    new Point(defCx, defCy), r,
                    new float[]{0.0f, 0.6f, 1.0f},
                    new Color[]{Color.WHITE, GameUtils.getColor(150, 0, 30), GameUtils.getColor(50, 0, 0, 0)}
            );
            g2.setPaint(boom);
            g2.fillOval(defCx - r, defCy - r, r * 2, r * 2);

            // Hai cột áp lực khổng lồ giáng thẳng xuống đè bẹp mục tiêu
            g2.setColor(GameUtils.getColor(200, 20, 20));
            g2.setStroke(new BasicStroke(15f * fadeOut, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Cột bên trái
            g2.drawLine(defCx - 50, defCy - 200 + (int)(p * 80), defCx - 50, defCy + 80);
            // Cột bên phải
            g2.drawLine(defCx + 50, defCy - 200 + (int)(p * 80), defCx + 50, defCy + 80);
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
        g2.setTransform(oldTx);
    }

    /// =======================================================
    /// SUPER FANG (162) - SIÊU RĂNG CỬA (CẮN ĐỨT NỬA MÁU)
    /// =======================================================
    public static void drawSuperFang(Graphics2D g2, int defCx, int defCy, int counter) {
        int duration = 50; // Kéo dài 50 frame: Nhanh, mạnh, dứt khoát!
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // =========================================================
        // GIAI ĐOẠN 1: HÁ MÕM & CẮN PHẬP (Frame 1 -> 15)
        // =========================================================
        float p = Math.min(1.0f, counter / 12f); // Nhanh chóng đạt 1.0 ở frame 12

        int yOffset = 0; // Khoảng cách há miệng
        if (counter <= 12) {
            // Hiệu ứng "Há ra rồi đập mạnh vào nhau" (Ease-In Cubic)
            yOffset = (int)(100 * (1.0f - (p * p * p)));
        }

        // Độ mờ: Bắt đầu mờ đi sau frame 35
        float alpha = (counter < 35) ? 1.0f : Math.max(0f, 1.0f - ((counter - 35) / 15f));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Rung lắc dữ dội khi 2 hàm răng đập vào nhau (Frame 13 -> 20)
        int trembleX = 0, trembleY = 0;
        if (counter >= 12 && counter <= 20) {
            trembleX = (int)(Math.random() * 8 - 4);
            trembleY = (int)(Math.random() * 8 - 4);
        }

        g2.translate(trembleX, trembleY);

        // =========================================================
        // VẼ HÌNH DÁNG RĂNG NĂNG LƯỢNG (ENERGY INCISORS)
        // =========================================================
        // Màu răng phát sáng (Trắng tinh khiết & Viền Vàng Kim)
        Color toothColor = GameUtils.getColor(255, 255, 255);
        Color outlineColor = GameUtils.getColor(255, 200, 50, 200);

        // Tọa độ HÀM TRÊN (Top Fangs) - 2 chiếc răng cửa nhọn hoắt chĩa xuống
        // Răng Trái
        int[] tlX = {defCx - 30, defCx - 2, defCx - 2, defCx - 15};
        int[] tlY = {defCy - yOffset - 80, defCy - yOffset - 80, defCy - yOffset + 10, defCy - yOffset + 35};
        // Răng Phải
        int[] trX = {defCx + 2, defCx + 30, defCx + 15, defCx + 2};
        int[] trY = {defCy - yOffset - 80, defCy - yOffset - 80, defCy - yOffset + 35, defCy - yOffset + 10};

        // Tọa độ HÀM DƯỚI (Bottom Fangs) - chĩa lên
        // Răng Trái
        int[] blX = {defCx - 25, defCx - 2, defCx - 2, defCx - 12};
        int[] blY = {defCy + yOffset + 80, defCy + yOffset + 80, defCy + yOffset - 10, defCy + yOffset - 30};
        // Răng Phải
        int[] brX = {defCx + 2, defCx + 25, defCx + 12, defCx + 2};
        int[] brY = {defCy + yOffset + 80, defCy + yOffset + 80, defCy + yOffset - 30, defCy + yOffset - 10};

        // VẼ VIỀN HÀO QUANG (OUTLINE)
        g2.setColor(outlineColor);
        g2.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawPolygon(tlX, tlY, 4); g2.drawPolygon(trX, trY, 4); // Hàm trên
        g2.drawPolygon(blX, blY, 4); g2.drawPolygon(brX, brY, 4); // Hàm dưới

        // VẼ LÕI RĂNG CỬA (FILL)
        g2.setColor(toothColor);
        g2.fillPolygon(tlX, tlY, 4); g2.fillPolygon(trX, trY, 4); // Hàm trên
        g2.fillPolygon(blX, blY, 4); g2.fillPolygon(brX, brY, 4); // Hàm dưới

        g2.setTransform(oldTx); // Trả lại ma trận chống rung lây sang các hiệu ứng khác

        // =========================================================
        // GIAI ĐOẠN 2: CHẤN ĐỘNG & TIA SÁNG KHI CẮN PHẬP (Frame 12 -> 35)
        // =========================================================
        if (counter >= 12 && counter <= 35) {
            float impactP = (counter - 12) / 23f; // 0.0 -> 1.0
            float fadeOut = 1.0f - impactP;

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            // 1. Vòng sóng âm chấn động khi 2 hàm đập vào nhau
            int r = (int)(150 * impactP);
            g2.setStroke(new BasicStroke(15f * fadeOut));
            g2.setColor(Color.WHITE);
            g2.drawOval(defCx - r, defCy - r, r * 2, r * 2);

            // 2. Vệt sao chớp xé nát mục tiêu (Starburst)
            g2.translate(defCx, defCy);
            g2.scale(1.0 + impactP * 0.5, 1.0 + impactP * 0.5); // Nở to ra

            int[] starX = {0, 15, 80, 15, 0, -15, -80, -15};
            int[] starY = {-80, -15, 0, 15, 80, 15, 0, -15};

            // Ngôi sao vàng cam chói lóa
            g2.setColor(GameUtils.getColor(255, 200, 50, 200));
            g2.fillPolygon(starX, starY, 8);

            // Ngôi sao lõi trắng sắc nhọn
            g2.scale(0.6, 0.6);
            g2.setColor(Color.WHITE);
            g2.fillPolygon(starX, starY, 8);
        }

        g2.setTransform(oldTx);
        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU 4: COMET PUNCH (CÚ ĐẤM SAO CHỔI)
    /// Nắm đấm phát sáng bay tốc độ cao từ kẻ đánh tới mục tiêu,
    /// kéo theo vệt đuôi sao chổi. Khi va chạm nổ tung ra các tia sáng.
    /// =======================================================
    public static void drawCometPunch(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 25; // Tốc độ siêu nhanh vì là chiêu Multi-hit

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. PHASE 1: SAO CHỔI BAY TỚI (Frame 0 - 10)
        float flyP = clampProgress(counter, 0, 10);
        if (flyP > 0 && flyP < 1.0f) {
            // Tọa độ hiện tại của "đầu" sao chổi
            int curX = (int) GameUtils.lerp(atkCx, defCx, flyP);
            int curY = (int) GameUtils.lerp(atkCy, defCy, flyP);

            // Tọa độ của "đuôi" sao chổi (luôn đi chậm hơn đầu 1 nhịp)
            float tailP = Math.max(0f, flyP - 0.4f);
            int tailX = (int) GameUtils.lerp(atkCx, defCx, tailP);
            int tailY = (int) GameUtils.lerp(atkCy, defCy, tailP);

            // Vẽ đuôi sao chổi (Vệt dài trong suốt)
            g2.setStroke(GameUtils.getStroke(18f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(180, 220, 255, 120)); // Xanh lơ nhạt
            g2.drawLine(tailX, tailY, curX, curY);

            // Lớp viền sáng (Glow) bao quanh nắm đấm
            int glowSize = 30;
            g2.setColor(GameUtils.getColor(100, 200, 255, 180)); // Xanh lấp lánh
            g2.fillOval(curX - glowSize / 2, curY - glowSize / 2, glowSize, glowSize);

            // Lõi sao chổi (Nắm đấm trắng sáng)
            int coreSize = 16;
            g2.setColor(Color.WHITE);
            g2.fillOval(curX - coreSize / 2, curY - coreSize / 2, coreSize, coreSize);
        }

        // 2. PHASE 2: VA CHẠM NỔ TIA SÁNG (Frame 10 - 25)
        float hitP = clampProgress(counter, 10, maxFrames);
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(4); // Khóa quỹ đạo nổ để không bị giật khung hình

            int alpha = (int) (255 * (1.0f - hitP));
            if (alpha > 0) {
                // Vòng sóng xung kích chớp nở ra ở tâm
                int impactR = (int) (40 * easeOutQuart(hitP));
                g2.setColor(GameUtils.getColor(255, 255, 200, alpha));
                g2.fillOval(defCx - impactR, defCy - impactR, impactR * 2, impactR * 2);

                g2.setStroke(GameUtils.getStroke(4f));
                g2.setColor(GameUtils.getColor(100, 200, 255, alpha));
                g2.drawOval(defCx - impactR, defCy - impactR, impactR * 2, impactR * 2);

                // Các tia sáng (Sparks) bắn tóe ra xung quanh như biểu tượng ngôi sao
                int sparkCount = 6;
                g2.setStroke(GameUtils.getStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < sparkCount; i++) {
                    // Tia sáng hơi xoay đi một chút tạo cảm giác xoáy
                    double angle = (Math.PI * 2 / sparkCount) * i + (hitP * Math.PI / 4);

                    int innerR = (int) (10 + 25 * hitP);
                    int outerR = innerR + (int) (15 * (1.0f - hitP)); // Đầu nhọn tụt dần lại

                    int x1 = defCx + (int) (innerR * Math.cos(angle));
                    int y1 = defCy + (int) (innerR * Math.sin(angle));
                    int x2 = defCx + (int) (outerR * Math.cos(angle));
                    int y2 = defCy + (int) (outerR * Math.sin(angle));

                    g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                    g2.drawLine(x1, y1, x2, y2);
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 5: MEGA PUNCH (CÚ ĐẤM NGÀN CÂN)
    /// Tụ lực tạo luồng khí trắng/cam xung quanh tay, phóng tới
    /// như một quả pháo và nổ tung thành một ngôi sao xung kích (Impact Star)
    /// cực lớn tại vị trí mục tiêu kèm các vòng sóng lan tỏa.
    /// =======================================================
    public static void drawMegaPunch(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 45; // Chiêu thức nặng, kéo dài khoảng 0.75s

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. PHASE 1: GỒNG LỰC (Frame 0 - 15)
        float chargeP = clampProgress(counter, 0, 15);
        if (chargeP > 0 && chargeP < 1.0f) {
            // Vòng tròn năng lượng hút ngược vào trong nắm đấm
            int radius = (int) (60 * (1.0f - chargeP));
            int alpha = (int) (255 * chargeP);

            g2.setStroke(GameUtils.getStroke(4f));
            g2.setColor(GameUtils.getColor(255, 200, 100, alpha)); // Màu cam rực
            g2.drawOval(atkCx - radius, atkCy - radius, radius * 2, radius * 2);

            // Cốt lõi tụ lực to dần
            int coreSize = (int) (20 * easeOutBack(chargeP));
            g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
            g2.fillOval(atkCx - coreSize, atkCy - coreSize, coreSize * 2, coreSize * 2);
        }

        // 2. PHASE 2: LAO TỚI (Frame 15 - 25)
        float dashP = clampProgress(counter, 15, 25);
        if (dashP > 0 && dashP < 1.0f) {
            int curX = (int) GameUtils.lerp(atkCx, defCx, dashP);
            int curY = (int) GameUtils.lerp(atkCy, defCy, dashP);

            // Vẽ vệt gió xé không khí theo sau nắm đấm
            g2.setStroke(GameUtils.getStroke(20f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(255, 220, 150, 150));
            g2.drawLine(atkCx, atkCy, curX, curY);

            // Nắm đấm bọc năng lượng
            g2.setColor(Color.WHITE);
            g2.fillOval(curX - 15, curY - 15, 30, 30);
            g2.setColor(GameUtils.getColor(255, 150, 0, 180)); // Viền lửa cam
            g2.setStroke(GameUtils.getStroke(6f));
            g2.drawOval(curX - 20, curY - 20, 40, 40);
        }

        // 3. PHASE 3: VA CHẠM NỔ TUNG (Frame 25 - 45)
        float hitP = clampProgress(counter, 25, maxFrames);
        if (hitP > 0 && hitP <= 1.0f) {
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // A. Sóng xung kích khổng lồ dạt ra (Shockwave ring)
                int shockWaveR = (int) (120 * easeOutQuart(hitP));
                g2.setStroke(GameUtils.getStroke(8f * (1.0f - hitP)));
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                g2.drawOval(defCx - shockWaveR, defCy - shockWaveR, shockWaveR * 2, shockWaveR * 2);

                // B. Vụ nổ ngôi sao răng cưa (Comic-style Impact Star)
                Polygon impactStar = new Polygon();
                int starPoints = 12; // 12 cánh
                for (int i = 0; i < starPoints * 2; i++) {
                    double angle = i * Math.PI / starPoints;
                    // Nở rộ chớp nhoáng rồi thu lại
                    float starScale = (hitP < 0.2f) ? (hitP / 0.2f) : (1.0f - (hitP - 0.2f) / 0.8f);

                    // Điểm đỉnh (Dài) và điểm hõm (Ngắn) xen kẽ nhau
                    int r = (i % 2 == 0) ? (int)(80 * starScale) : (int)(30 * starScale);
                    impactStar.addPoint((int)(defCx + r * Math.cos(angle)), (int)(defCy + r * Math.sin(angle)));
                }

                // Đổ màu cam rực ở ngoài, viền vàng
                g2.setColor(GameUtils.getColor(255, 150, 0, alpha));
                g2.fill(impactStar);
                g2.setColor(GameUtils.getColor(255, 255, 100, alpha));
                g2.setStroke(GameUtils.getStroke(3f));
                g2.draw(impactStar);

                // Lõi vụ nổ chớp sáng
                int coreImpact = (int) (60 * (1.0f - hitP));
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                g2.fillOval(defCx - coreImpact, defCy - coreImpact, coreImpact * 2, coreImpact * 2);
            }
        }
    }

    /// =======================================================
    /// CHIÊU 6: PAY DAY (NGÀY PHÁT LƯƠNG / NÉM TIỀN)
    /// Tung ra một loạt các đồng tiền vàng sáng chói bay liên tục
    /// về phía kẻ địch. Tiền có hiệu ứng xoay 3D, khi chạm mục tiêu
    /// sẽ nảy tung tóe lên trời và lóe sáng lấp lánh.
    /// =======================================================
    public static void drawPayDay(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 50;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Khóa Seed để quỹ đạo bay và nảy của các đồng tiền không bị giật (jitter)
        GameUtils.setSeed(666);

        int numCoins = 10; // Tổng cộng ném 10 đồng tiền
        for (int i = 0; i < numCoins; i++) {
            // Mỗi đồng tiền bay trễ hơn đồng trước 2 frame
            int delay = i * 2;
            int localCounter = counter - delay;

            if (localCounter < 0) continue; // Chưa tới thời điểm xuất hiện của đồng tiền này

            // Random vị trí bắt đầu (quanh người ném) và vị trí rớt (quanh người bị ném)
            int startX = atkCx - 20 + GameUtils.vfxRandomInt(40);
            int startY = atkCy - 20 + GameUtils.vfxRandomInt(40);
            int targetX = defCx - 30 + GameUtils.vfxRandomInt(60);
            int targetY = defCy - 20 + GameUtils.vfxRandomInt(50);

            // Phase 1: Bay tới (Frame 0 -> 15) | Phase 2: Nảy tung tóe (Frame 15 -> 30)
            float flyP = clampProgress(localCounter, 0, 15);
            float scatterP = clampProgress(localCounter, 15, 35);

            float alpha = 1.0f;
            int curX = 0, curY = 0;
            boolean drawSparkle = false;

            if (flyP > 0 && flyP <= 1.0f && scatterP == 0) {
                // ĐANG BAY: Dùng easeOutQuart để tiền phóng vút đi rồi hơi chậm lại khi trúng đích
                curX = (int) GameUtils.lerp(startX, targetX, easeOutQuart(flyP));
                curY = (int) GameUtils.lerp(startY, targetY, easeOutQuart(flyP));
            }
            else if (scatterP > 0 && scatterP < 1.0f) {
                // VA CHẠM & NẢY LÊN (Bouncing with Gravity)
                int scatterVX = -15 + GameUtils.vfxRandomInt(30); // Văng sang 2 bên
                int scatterVY = -30 - GameUtils.vfxRandomInt(20); // Bật ngược lên trên cao

                curX = targetX + (int)(scatterVX * scatterP * 2);
                // Giả lập trọng lực (Parabola): Bay lên rồi rớt xuống (dùng scatterP^2)
                curY = targetY + (int)(scatterVY * scatterP * 2 + 100 * scatterP * scatterP);

                alpha = 1.0f - scatterP; // Mờ dần khi rớt

                // Kích hoạt lóe sáng ở 20% đầu tiên của Phase 2 (Lúc vừa va chạm)
                if (scatterP < 0.2f) drawSparkle = true;
            }
            else {
                continue; // Hết tuổi thọ thì bỏ qua
            }

            // =======================================================
            // VẼ ĐỒNG TIỀN XOAY 3D (SPINNING COIN)
            // Dùng hàm Cosine làm thay đổi chiều rộng (Width) của hình tròn
            // =======================================================
            int alphaInt = (int)(255 * alpha);
            int baseSize = 16;

            // Tốc độ xoay (0.4) thay đổi liên tục tạo cảm giác đồng xu lật mặt
            double spin = Math.cos(localCounter * 0.4);
            int currentWidth = (int) Math.max(2, baseSize * Math.abs(spin));

            // 1. Viền đồng tiền (Vàng sậm/Đồng)
            g2.setColor(GameUtils.getColor(200, 150, 20, alphaInt));
            g2.fillOval(curX - currentWidth / 2, curY - baseSize / 2, currentWidth, baseSize);

            // 2. Lõi đồng tiền (Vàng chói)
            g2.setColor(GameUtils.getColor(255, 220, 0, alphaInt));
            g2.fillOval(curX - currentWidth / 2 + 1, curY - baseSize / 2 + 1, currentWidth - 2, baseSize - 2);

            // 3. Hiệu ứng lấp lánh trên mặt đồng xu (Chỉ hiện khi đồng xu xoay trực diện)
            if (Math.abs(spin) > 0.8) {
                g2.setColor(GameUtils.getColor(255, 255, 255, alphaInt));
                g2.fillOval(curX - currentWidth / 4, curY - baseSize / 4, currentWidth / 2, baseSize / 2);
            }

            // =======================================================
            // VẼ TIA SÁNG CHỚP NHOÁNG LÚC VA CHẠM (IMPACT SPARKLES)
            // =======================================================
            if (drawSparkle) {
                float sparkScale = 1.0f - (scatterP / 0.2f);
                int sparkSize = (int)(15 * sparkScale);

                g2.setColor(GameUtils.getColor(255, 255, 200, (int)(255 * sparkScale)));
                g2.setStroke(GameUtils.getStroke(2f));

                // Vẽ dấu thập lấp lánh (Cross Sparkle)
                g2.drawLine(targetX - sparkSize, targetY, targetX + sparkSize, targetY);
                g2.drawLine(targetX, targetY - sparkSize, targetX, targetY + sparkSize);
            }
        }
    }

    /// =======================================================
    /// CHIÊU 11: VISE GRIP (KẸP GỌNG KÌM)
    /// Hai gọng kìm kim loại khổng lồ xuất hiện từ 2 bên và
    /// sập mạnh vào mục tiêu ở giữa. Khi ngàm kẹp đóng lại,
    /// chúng sẽ rung lắc bạo lực (hiệu ứng nghiến) và xẹt ra
    /// các tia lửa điện do ma sát kim loại.
    /// =======================================================
    public static void drawViseGrip(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 40; // Chiêu dứt khoát, sập kìm và nhả ra
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Các mốc thời gian (Phases)
        float slideP = clampProgress(counter, 0, 10);  // Sập gọng kìm vào
        float crushP = clampProgress(counter, 10, 30); // Nghiến chặt và xẹt lửa
        float fadeP = clampProgress(counter, 30, maxFrames); // Nhả ra và mờ dần

        if (counter > maxFrames) return;

        int alpha = 255;
        if (fadeP > 0) {
            alpha = (int) (255 * (1.0f - fadeP));
        }

        if (alpha > 0) {
            // 1. TÍNH TOÁN TỌA ĐỘ VÀ ĐỘ RUNG LẮC
            // Khoảng cách ban đầu là 100px (hai bên), khi sập vào còn 15px (khoảng cách khe hở)
            int offsetX = (int) GameUtils.lerp(100, 15, easeOutQuart(slideP));

            // Hiệu ứng nghiến (Rung lắc khi gọng kìm đã đóng)
            int jitterX = 0;
            int jitterY = 0;
            if (crushP > 0 && crushP < 1.0f) {
                jitterX = -2 + GameUtils.randomIntWithTarget(5);
                jitterY = -2 + GameUtils.randomIntWithTarget(5);
            }

            int leftX = defCx - offsetX + jitterX;
            int rightX = defCx + offsetX - jitterX; // Trừ jitter để 2 gọng ép ngược chiều nhau
            int drawY = defCy + jitterY;

            // Bảng màu Kim loại sắc lạnh
            Color metalBase = GameUtils.getColor(180, 190, 200, alpha);
            Color metalEdge = GameUtils.getColor(80, 90, 100, alpha);

            // =======================================================
            // 2. VẼ GỌNG KÌM TRÁI BẰNG PATH2D (HÌNH LƯỠI LIỀM KHOÉT BỤNG)
            // =======================================================
            AffineTransform oldTx = g2.getTransform();
            g2.translate(leftX, drawY);

            Path2D.Double leftClaw = new Path2D.Double();
            leftClaw.moveTo(10, -45); // Mũi nhọn trên cùng
            leftClaw.curveTo(-35, -30, -45, 30, 10, 45); // Đường cung ngoài lưng
            leftClaw.curveTo(-15, 20, -15, -20, 10, -45); // Đường khoét mấu kẹp bên trong
            leftClaw.closePath();

            // Đổ màu kim loại cong (Gradient)
            GradientPaint clawPaint = new GradientPaint(-40, 0, metalEdge, 0, 0, metalBase);
            g2.setPaint(clawPaint);
            g2.fill(leftClaw);
            g2.setStroke(GameUtils.getStroke(2f));
            g2.setColor(metalEdge);
            g2.draw(leftClaw);

            // =======================================================
            // 3. VẼ GỌNG KÌM PHẢI (LẬT NGƯỢC GỌNG TRÁI 180 ĐỘ)
            // =======================================================
            g2.setTransform(oldTx); // Khôi phục tâm tọa độ cũ
            g2.translate(rightX, drawY);
            g2.rotate(Math.PI); // Xoay 180 độ

            g2.setPaint(clawPaint);
            g2.fill(leftClaw);
            g2.setColor(metalEdge);
            g2.draw(leftClaw);

            g2.setTransform(oldTx); // Khôi phục hoàn toàn tọa độ

            // =======================================================
            // 4. VẼ TIA LỬA MA SÁT KHI NGHIẾN CHẶT (Phase 2)
            // =======================================================
            if (crushP > 0 && crushP < 1.0f) {
                // Chớp sáng nổ ra ngay khe hẹp lúc gọng kìm vừa đập vào nhau
                if (crushP < 0.2f) {
                    int flashR = (int)(60 * (1.0f - crushP / 0.2f));
                    g2.setColor(GameUtils.getColor(255, 255, 200, 180 * alpha / 255));
                    g2.fillOval(defCx - flashR, defCy - flashR, flashR * 2, flashR * 2);
                }

                // Cập nhật tia lửa văng ra liên tục mỗi frame
                GameUtils.setSeed(11 + counter);
                int sparkCount = 4 + GameUtils.vfxRandomInt(5);

                g2.setStroke(GameUtils.getStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                for (int i = 0; i < sparkCount; i++) {
                    // Tia lửa xuất phát dọc theo đường va chạm ở giữa (defCx)
                    int sparkX = defCx - 5 + GameUtils.vfxRandomInt(10);
                    int sparkY = defCy - 30 + GameUtils.vfxRandomInt(60);

                    int sparkLen = 5 + GameUtils.vfxRandomInt(15);
                    int sparkDirX = GameUtils.vfxRandomBoolean() ? 1 : -1; // Văng sang trái/phải
                    int sparkDirY = -1; // Văng bốc lên trên

                    g2.setColor(GameUtils.getColor(255, 255, GameUtils.randomIntWithTarget(150) + 100, alpha));
                    g2.drawLine(sparkX, sparkY, sparkX + sparkLen * sparkDirX, sparkY + sparkLen * sparkDirY);
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 12: GUILLOTINE (MÁY CHÉM)
    /// Triệu hồi một lưỡi dao thép khổng lồ rơi tự do từ trên cao
    /// giáng thẳng xuống mục tiêu (có gia tốc trọng trường).
    /// Khi chạm đích, màn hình chớp đỏ tàn bạo và để lại
    /// một vết chém chéo xé toạc mục tiêu. (Đặc trưng của chiêu OHKO)
    /// =======================================================
    public static void drawGuillotine(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 50; // Kéo dài để hiệu ứng vết chém lưu lại lâu một chút
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Các mốc thời gian (Phases)
        float dropP = clampProgress(counter, 0, 15);   // Lưỡi dao rơi xuống
        float hitP = clampProgress(counter, 15, 30);   // Vết chém xé rách
        float fadeP = clampProgress(counter, 30, maxFrames); // Mờ dần

        // =======================================================
        // PHASE 1: LƯỠI DAO MÁY CHÉM RƠI XUỐNG (Frame 0 - 15)
        // =======================================================
        if (dropP > 0 && hitP == 0) {
            int startY = defCy - 300; // Xuất phát từ tít trên cao

            // Ép gia tốc trọng trường (Mũ 3) để rơi chậm lúc đầu và rớt cực nhanh lúc chạm đích
            float easeDrop = dropP * dropP * dropP;
            int curY = (int) GameUtils.lerp(startY, defCy, easeDrop);

            AffineTransform oldTx = g2.getTransform();
            g2.translate(defCx, curY);

            // Vẽ lưỡi dao máy chém bằng Path2D
            Path2D.Double blade = new Path2D.Double();
            blade.moveTo(-70, -80); // Góc trên trái
            blade.lineTo(70, -80);  // Góc trên phải
            blade.lineTo(70, 0);    // Góc dưới phải
            blade.lineTo(-70, 50);  // Góc dưới trái (Tạo độ vát nhọn chéo của máy chém)
            blade.closePath();

            // Đổ màu thép lạnh cho thân đao
            GradientPaint metal = new GradientPaint(-70, 0, GameUtils.getColor(220, 220, 230, 255),
                    70, 0, GameUtils.getColor(60, 60, 70, 255));
            g2.setPaint(metal);
            g2.fill(blade);

            // Viền sáng chói ngay mép sắc của lưỡi dao
            g2.setColor(Color.WHITE);
            g2.setStroke(GameUtils.getStroke(4f));
            g2.drawLine(-70, 50, 70, 0);

            // Lỗ đinh tán trên thân đao
            g2.setColor(GameUtils.getColor(40, 40, 40, 200));
            g2.fillOval(-50, -60, 8, 8);
            g2.fillOval(50, -60, 8, 8);

            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 2 & 3: VA CHẠM VÀ VẾT CHÉM TÀN BẠO (Frame 15 - 50)
        // =======================================================
        if (hitP > 0 && fadeP < 1.0f) {
            float totalFade = 1.0f - fadeP; // Biến tính độ mờ cho toàn bộ Phase 2 & 3
            int alpha = (int)(255 * totalFade);

            if (alpha > 0) {
                // 1. Phủ màn hình chớp Đỏ sẫm (Đặc trưng của sự chết chóc OHKO)
                // Chỉ nháy gắt ở đoạn đầu rồi mờ nhanh
                int bgAlpha = (int)(150 * (1.0f - hitP) * totalFade);
                if (bgAlpha > 0) {
                    g2.setColor(GameUtils.getColor(200, 0, 0, bgAlpha));
                    g2.fillRect(-1000, -1000, 4000, 4000);
                }

                // 2. Vết chém chéo xé toạc không gian
                // Chiều dài vết chém nới rộng theo hitP
                int slashLen = (int)(200 * easeOutQuart(hitP));

                // Máu đỏ xé ra
                g2.setStroke(GameUtils.getStroke(12f * totalFade, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(255, 20, 20, alpha));
                g2.drawLine(defCx - slashLen/2, defCy - slashLen/2 + 30, defCx + slashLen/2, defCy + slashLen/2 - 30);

                // Lõi chớp trắng xé gió
                g2.setStroke(GameUtils.getStroke(4f * totalFade, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(Color.WHITE);
                g2.drawLine(defCx - slashLen/2, defCy - slashLen/2 + 30, defCx + slashLen/2, defCy + slashLen/2 - 30);

                // 3. Tia lửa/Huyết tinh bắn tung tóe
                GameUtils.setSeed(12); // Cố định seed
                for(int i = 0; i < 10; i++) {
                    double angle = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    int sparkDist = (int)(80 * easeOutQuart(hitP) * GameUtils.vfxRandomDouble());
                    int sx = defCx + (int)(sparkDist * Math.cos(angle));
                    int sy = defCy + (int)(sparkDist * Math.sin(angle));

                    int size = (int)(6 * totalFade);
                    if (size > 0) {
                        g2.setColor(i % 2 == 0 ? GameUtils.getColor(255, 50, 50, alpha) : Color.WHITE);
                        g2.fillOval(sx, sy, size, size);
                    }
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 15: CUT (CẮT / CHÉM)
    /// Tạo ra một nhát chém đơn giản nhưng cực kỳ sắc lẹm, dứt khoát
    /// xé toạc không gian tại vị trí kẻ địch. Vết chém sáng lóa
    /// di chuyển với tốc độ cao, sau đó tan biến và văng ra
    /// các tia chớp kim loại (sparks) sắc bén.
    /// =======================================================
    public static void drawCut(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 25; // Đòn đánh vật lý cơ bản, tốc độ ra đòn cực nhanh
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Chia làm 2 mốc thời gian: Vung đao (cực nhanh) và Mờ dần (bay vụn tia lửa)
        float slashP = clampProgress(counter, 0, 8);
        float fadeP = clampProgress(counter, 8, maxFrames);

        // =======================================================
        // 1. TÍNH TOÁN QUỸ ĐẠO NHÁT CHÉM (Chéo từ Trên-Phải xuống Dưới-Trái)
        // =======================================================
        int length = 75; // Độ dài một nửa nhát chém
        double angle = Math.PI / 4; // Góc 45 độ

        // Điểm bắt đầu (Top-Right)
        int startX = defCx + (int)(length * Math.cos(angle));
        int startY = defCy - (int)(length * Math.sin(angle));

        // Điểm kết thúc (Bottom-Left)
        int endX = defCx - (int)(length * Math.cos(angle));
        int endY = defCy + (int)(length * Math.sin(angle));

        // Tọa độ hiện tại của mũi đao (Dùng easeOutQuart để đòn chém dứt khoát, khựng lại lúc cuối)
        int curX = (int) GameUtils.lerp(startX, endX, easeOutQuart(slashP));
        int curY = (int) GameUtils.lerp(startY, endY, easeOutQuart(slashP));

        // =======================================================
        // PHASE 1 & 2: VẼ VẾT CHÉM SẮC LẸM
        // =======================================================
        if (slashP > 0) {
            float alpha = 1.0f - fadeP; // Mờ dần ở Phase 2
            int alphaInt = (int)(255 * alpha);

            if (alphaInt > 0) {
                // Viền mờ (Glow) của vết chém (Màu xám xanh kim loại)
                g2.setStroke(GameUtils.getStroke(14f * alpha, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(200, 220, 240, alphaInt));
                g2.drawLine(startX, startY, curX, curY);

                // Lõi trắng sắc nhọn của vết chém (Sáng chói)
                g2.setStroke(GameUtils.getStroke(4f * alpha, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(255, 255, 255, alphaInt));
                g2.drawLine(startX, startY, curX, curY);
            }
        }

        // =======================================================
        // PHASE 2: TIA LỬA BẮN RA TỪ GIỮA VẾT CHÉM
        // =======================================================
        if (fadeP > 0 && fadeP < 1.0f) {
            GameUtils.setSeed(15); // Cố định quỹ đạo tia lửa
            int sparkCount = 6;
            float sparkAlpha = 1.0f - fadeP;

            g2.setStroke(GameUtils.getStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(255, 255, 255, (int)(255 * sparkAlpha)));

            for (int i = 0; i < sparkCount; i++) {
                // Tia lửa văng vuông góc với vết chém (Góc chém 45 độ -> Vuông góc là thêm 90 độ)
                // Thêm một chút random (-0.5 đến 0.5) để tia lửa tỏa ra tự nhiên như hình quạt
                double sparkAngle = angle + (Math.PI / 2) + (-0.5 + GameUtils.randomDouble()) * Math.PI;

                int sparkSpeed = 20 + GameUtils.vfxRandomInt(40);
                int dist = (int)(sparkSpeed * easeOutQuart(fadeP));

                // Tâm xuất phát của các tia lửa là ở giữa vết chém (defCx, defCy)
                int sx = defCx + (int)(dist * Math.cos(sparkAngle));
                int sy = defCy - (int)(dist * Math.sin(sparkAngle)); // Trừ Y vì hệ tọa độ Java2D hướng xuống

                // Vẽ tia lửa mỏng, sắc nét (Dạng vạch kẻ di chuyển)
                int sparkLen = 5 + GameUtils.vfxRandomInt(10);
                int ex = sx + (int)(sparkLen * Math.cos(sparkAngle));
                int ey = sy - (int)(sparkLen * Math.sin(sparkAngle));

                g2.drawLine(sx, sy, ex, ey);
            }
        }
    }

    /// =======================================================
    /// CHIÊU 23: STOMP (GIẪM ĐẠP)
    /// Triệu hồi một cái bóng đế giày/bàn chân khổng lồ từ trên
    /// trời giáng với gia tốc cực mạnh xuống mục tiêu.
    /// Khi chạm đất sẽ tạo ra sóng xung kích chấn động ngang,
    /// mặt đất nứt nẻ (cracks) và bụi mù mịt bốc lên.
    /// =======================================================
    public static void drawStomp(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 40; // Nhanh, mạnh, dứt khoát
        if (counter > maxFrames) return;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float dropP = clampProgress(counter, 0, 12);  // Rớt xuống cực nhanh
        float hitP = clampProgress(counter, 12, maxFrames); // Nứt đất và khói bụi

        // =======================================================
        // PHASE 1: BÀN CHÂN KHỔNG LỒ GIÁNG XUỐNG
        // =======================================================
        if (dropP > 0 && dropP < 1.0f) {
            int startY = defCy - 400; // Rớt từ trên cao

            // Rớt gia tốc (mũ 3) tạo cảm giác cực kỳ nặng nề
            float easeDrop = dropP * dropP * dropP;
            int curY = (int) GameUtils.lerp(startY, defCy, easeDrop);

            AffineTransform oldTx = g2.getTransform();
            g2.translate(defCx, curY);

            // Vẽ hình dạng đế giày khổng lồ bằng Path2D
            Path2D.Double foot = new Path2D.Double();
            foot.moveTo(-20, -10); // Gót chân trái
            foot.curveTo(-30, 30, 30, 30, 20, -10); // Bo tròn gót
            foot.curveTo(40, -40, 50, -80, 20, -100); // Lên nửa bàn chân phải
            foot.curveTo(0, -110, -20, -110, -40, -80); // Bo mũi giày
            foot.curveTo(-50, -40, -40, -10, -20, -10); // Về gót chân trái
            foot.closePath();

            // Bóng mờ tốc độ (Vẽ chệch lên trên một chút)
            g2.setColor(GameUtils.getColor(100, 100, 100, 100));
            g2.fill(foot);

            // Khối năng lượng hình bàn chân (Màu cam đất/be)
            g2.translate(0, -30 * (1.0f - dropP)); // Gây hiệu ứng dồn nén khi sắp chạm đất
            g2.setColor(GameUtils.getColor(240, 210, 180, 240));
            g2.fill(foot);

            // Viền bàn chân dày, thô bạo
            g2.setStroke(GameUtils.getStroke(5f));
            g2.setColor(GameUtils.getColor(120, 90, 70, 255));
            g2.draw(foot);

            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 2: VA CHẠM, CHẤN ĐỘNG VÀ NỨT ĐẤT
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(23); // Khóa seed để rạn nứt đất cố định
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Sóng chấn động mặt đất (Hình Elip bè dạt sang 2 bên)
                int shockW = (int) (180 * easeOutQuart(hitP));
                int shockH = (int) (50 * easeOutQuart(hitP)); // Bóp dẹt trục Y để nằm lên mặt đất giả lập 3D
                g2.setStroke(GameUtils.getStroke(12f * (1.0f - hitP)));
                g2.setColor(GameUtils.getColor(255, 240, 200, alpha));
                g2.drawOval(defCx - shockW/2, defCy + 20 - shockH/2, shockW, shockH);

                // 2. Vết nứt đất (Cracks) tủa ra từ tâm
                g2.setStroke(GameUtils.getStroke(4f * (1.0f - hitP), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(50, 40, 30, alpha)); // Nét nứt màu xám đen

                int numCracks = 5;
                for (int i = 0; i < numCracks; i++) {
                    double angle = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    double crackRadius = 90 * easeOutQuart(hitP);

                    Path2D.Double crack = new Path2D.Double();
                    crack.moveTo(defCx, defCy + 20); // Điểm bắt đầu vết nứt

                    // Vẽ vết nứt ziczac 3 khúc
                    double curY = defCy + 20;
                    for (int j = 1; j <= 3; j++) {
                        double r = (crackRadius / 3) * j;
                        double jitter = -15 + GameUtils.vfxRandomInt(30);

                        double nextX = (double) defCx + r * Math.cos(angle) + jitter;
                        // Ép tỷ lệ 0.4 cho trục Y để vết nứt ngả dẹt xuống sàn
                        double nextY = curY + (r * Math.sin(angle) * 0.4) + (jitter * 0.4);

                        crack.lineTo(nextX, nextY);
                    }
                    g2.draw(crack);
                }

                // 3. Khói bụi mù mịt bốc lên
                int numDust = 15;
                for (int i = 0; i < numDust; i++) {
                    double angle = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    // Bụi lan ra theo vòng tròn chấn động
                    double dist = 70 * easeOutQuart(hitP) * (0.5 + GameUtils.vfxRandomDouble());

                    int dustX = defCx + (int)(dist * Math.cos(angle));
                    int dustY = defCy + 20 + (int)(dist * Math.sin(angle) * 0.4);

                    // Bụi lơ lửng bốc dần lên cao (Trừ Y)
                    dustY -= (int)(40 * hitP);

                    int size = (int)((15 + GameUtils.vfxRandomInt(20)) * (1.0f - hitP));
                    if (size > 0) {
                        g2.setColor(GameUtils.getColor(200, 180, 150, alpha)); // Bụi màu cát
                        g2.fillOval(dustX - size/2, dustY - size/2, size, size);
                    }
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 25: MEGA KICK (CÚ ĐÁ NGÀN CÂN)
    /// Tụ lực nhanh, sau đó tung một cú cước (hình dáng bàn chân bọc
    /// năng lượng) lao vút về phía mục tiêu. Khi va chạm, tạo ra
    /// một vụ nổ định hướng (Directional Blast) hất tung không khí
    /// và tia lửa về phía sau lưng kẻ địch.
    /// =======================================================
    public static void drawMegaKick(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 45; // Kéo dài khoảng 0.75s
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Chia mốc thời gian: Gồng lực -> Lao tới tung cước -> Nổ va chạm
        float chargeP = clampProgress(counter, 0, 10);
        float dashP = clampProgress(counter, 10, 20);
        float hitP = clampProgress(counter, 20, maxFrames);

        // Bảng màu Năng lượng (Trắng/Vàng/Cam)
        Color energyCore = GameUtils.getColor(255, 255, 255, 255);
        Color energyAura = GameUtils.getColor(255, 200, 50, 200);
        Color energyFade = GameUtils.getColor(255, 100, 0, 150);

        // TÍNH TOÁN GÓC ĐÁ (Từ Kẻ tấn công -> Mục tiêu)
        double dx = defCx - atkCx;
        double dy = defCy - atkCy;
        double angle = Math.atan2(dy, dx);

        // =======================================================
        // PHASE 1: GỒNG LỰC TẠI CHỖ (Frame 0 - 10)
        // =======================================================
        if (chargeP > 0 && dashP == 0) {
            int radius = (int) (50 * (1.0f - chargeP)); // Vòng sáng thu nhỏ vào tâm
            int alpha = (int) (255 * chargeP);

            g2.setStroke(GameUtils.getStroke(4f));
            g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
            g2.drawOval(atkCx - radius, atkCy - radius, radius * 2, radius * 2);

            // Chớp sáng tụ tại chân
            int coreSize = (int) (30 * easeOutQuart(chargeP));
            g2.setColor(energyAura);
            g2.fillOval(atkCx - coreSize/2, atkCy - coreSize/2, coreSize, coreSize);
        }

        // =======================================================
        // PHASE 2: TUNG CƯỚC BAY TỚI (Frame 10 - 20)
        // =======================================================
        if (dashP > 0 && hitP == 0) {
            int curX = (int) GameUtils.lerp(atkCx, defCx, dashP);
            int curY = (int) GameUtils.lerp(atkCy, defCy, dashP);

            // Vệt xé gió lao theo
            g2.setStroke(GameUtils.getStroke(25f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(energyFade);
            g2.drawLine(atkCx, atkCy, curX, curY);
            g2.setStroke(GameUtils.getStroke(12f));
            g2.setColor(energyAura);
            g2.drawLine(atkCx, atkCy, curX, curY);

            // Vẽ khối năng lượng hình Bàn Chân vươn thẳng
            AffineTransform oldTx = g2.getTransform();
            g2.translate(curX, curY);
            g2.rotate(angle);

            Path2D.Double kickFoot = new Path2D.Double();
            kickFoot.moveTo(-30, -15); // Cổ chân trên
            kickFoot.lineTo(0, -10);   // Mu bàn chân
            kickFoot.curveTo(20, -5, 35, 5, 35, 15); // Mũi giày vươn tới đằng trước
            kickFoot.lineTo(-20, 15);  // Gót / Đế giày
            kickFoot.closePath();

            // Lõi trắng, viền vàng cam
            g2.setColor(energyCore);
            g2.fill(kickFoot);
            g2.setStroke(GameUtils.getStroke(4f));
            g2.setColor(energyAura);
            g2.draw(kickFoot);

            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 3: VA CHẠM NỔ ĐỊNH HƯỚNG (Frame 20 - 45)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(25); // Khóa seed tia lửa

            int alpha = (int) (255 * (1.0f - hitP));
            if (alpha > 0) {
                // 1. Sóng xung kích hình Bán Nguyệt hất về phía sau (Directional Shockwave)
                AffineTransform oldTx = g2.getTransform();
                g2.translate(defCx, defCy);
                g2.rotate(angle); // Xoay theo hướng đá

                // Vẽ cung tròn mở rộng hất về phía trước (Góc từ -60 đến 60 độ)
                int arcSize = (int) (150 * easeOutQuart(hitP));
                g2.setStroke(GameUtils.getStroke(12f * (1.0f - hitP), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                // x, y, w, h, startAngle, arcAngle (Java2D dùng độ ngược chiều kim đồng hồ)
                g2.drawArc(-arcSize/2, -arcSize/2, arcSize, arcSize, -60, 120);

                // Vòng sóng phụ mờ hơn
                int arcSize2 = (int) (100 * easeOutQuart(hitP));
                g2.setStroke(GameUtils.getStroke(20f * (1.0f - hitP)));
                g2.setColor(energyFade);
                g2.drawArc(-arcSize2/2 + 20, -arcSize2/2, arcSize2, arcSize2, -75, 150);

                // Khối nổ tâm va chạm (Bóp dẹt thành hình elip đứng để tạo cảm giác bị nén)
                int coreW = (int) (40 * easeOutBack(hitP));
                int coreH = (int) (80 * easeOutBack(hitP));
                g2.setColor(GameUtils.getColor(255, 255, 200, alpha));
                g2.fillOval(-coreW/2, -coreH/2, coreW, coreH);

                // 2. Tia lửa xé gió văng tới tấp về phía sau (Cone of Sparks)
                int numSparks = 12;
                g2.setStroke(GameUtils.getStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < numSparks; i++) {
                    // Tia lửa văng trong góc nón hình quạt (-45 đến 45 độ so với hướng đá)
                    double sparkAngle = (-Math.PI/4) + (Math.PI/2) * GameUtils.vfxRandomDouble();

                    int sparkSpeed = 30 + GameUtils.vfxRandomInt(50);
                    int dist = (int) (sparkSpeed * easeOutQuart(hitP));

                    int sx = (int) (dist * Math.cos(sparkAngle));
                    int sy = (int) (dist * Math.sin(sparkAngle));

                    int len = 10 + GameUtils.vfxRandomInt(20);
                    int ex = sx + (int) (len * Math.cos(sparkAngle));
                    int ey = sy + (int) (len * Math.sin(sparkAngle));

                    g2.setColor(i % 2 == 0 ? energyCore : energyAura);
                    g2.drawLine(sx, sy, ex, ey);
                }

                g2.setTransform(oldTx);
            }
        }
    }

    /// =======================================================
    /// CHIÊU 29: HEADBUTT (THIẾT ĐẦU CÔNG)
    /// Kẻ tấn công bọc phần đầu bằng một khối năng lượng hình vòm
    /// (Battering Ram / Dome) và lao thẳng vào mục tiêu với gia tốc cao.
    /// Khi va chạm, tạo ra một vụ nổ ngôi sao chấn động (Blunt Impact)
    /// kèm theo nhiều vòng sóng xung kích tản ra.
    /// =======================================================
    public static void drawHeadbutt(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 40; // Nhanh, lao thẳng và dội ngược
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc thời gian: Lấy đà lao tới (0-15) -> Húc nổ va chạm (15-40)
        float dashP = clampProgress(counter, 0, 15);
        float hitP = clampProgress(counter, 15, maxFrames);

        // =======================================================
        // PHASE 1: LAO TỚI NHƯ XE TĂNG (Frame 0 - 15)
        // =======================================================
        if (dashP > 0 && hitP == 0) {
            // Gia tốc lao tới (Bình phương để lúc đầu lấy đà, sau phóng cực nhanh)
            float easeDash = dashP * dashP;
            int curX = (int) GameUtils.lerp(atkCx, defCx, easeDash);
            int curY = (int) GameUtils.lerp(atkCy, defCy, easeDash);

            double angle = Math.atan2(defCy - atkCy, defCx - atkCx);

            AffineTransform oldTx = g2.getTransform();
            g2.translate(curX, curY);
            g2.rotate(angle);

            // 1. Vệt gió tốc độ (Speed Lines) kéo dài đằng sau
            g2.setColor(GameUtils.getColor(200, 200, 220, 150)); // Màu xám nhạt
            g2.setStroke(GameUtils.getStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(-80, -20, 0, -20);
            g2.drawLine(-80, 20, 0, 20);
            g2.setStroke(GameUtils.getStroke(12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(-100, 0, -20, 0);

            // 2. Vẽ khối năng lượng bảo vệ đầu (Hình vòm/Đầu đạn) bằng Path2D
            Path2D.Double ramDome = new Path2D.Double();
            ramDome.moveTo(0, -35); // Điểm trên cùng
            ramDome.curveTo(40, -35, 50, 0, 40, 35); // Đường cung phình ra đằng trước mặt
            ramDome.lineTo(-10, 35); // Lùi về đáy dưới
            ramDome.lineTo(-10, -35); // Lên đáy trên
            ramDome.closePath();

            // Lõi trắng, viền xám thép (Tạo độ cứng cáp của "Thiết Đầu")
            g2.setColor(GameUtils.getColor(255, 255, 255, 220));
            g2.fill(ramDome);
            g2.setStroke(GameUtils.getStroke(4f));
            g2.setColor(GameUtils.getColor(180, 190, 200, 255));
            g2.draw(ramDome);

            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 2: VA CHẠM CÙN (BLUNT IMPACT) (Frame 15 - 40)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(29);
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Vòng sóng xung kích chấn động (Concentric Rings)
                int sw1 = (int)(100 * easeOutQuart(hitP));
                int sw2 = (int)(150 * easeOutQuart(hitP));

                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                g2.setStroke(GameUtils.getStroke(8f * (1.0f - hitP)));
                g2.drawOval(defCx - sw1/2, defCy - sw1/2, sw1, sw1);

                g2.setStroke(GameUtils.getStroke(3f * (1.0f - hitP)));
                g2.setColor(GameUtils.getColor(220, 230, 250, alpha));
                g2.drawOval(defCx - sw2/2, defCy - sw2/2, sw2, sw2);

                // 2. Ngôi sao va chạm tù/cùn (Comic Blunt Star)
                // Khác với vụ nổ nhọn hoắt, ngôi sao này có các cánh tù và bè ra hơn
                int starPoints = 8;
                Path2D.Double bluntStar = new Path2D.Double();
                for(int i = 0; i < starPoints * 2; i++) {
                    double a = i * Math.PI / starPoints;
                    // Bán kính đỉnh và hõm chênh lệch ít hơn tạo độ "Cùn"
                    double r = (i % 2 == 0) ? 70 * easeOutQuart(hitP) : 40 * easeOutQuart(hitP);
                    double px = defCx + r * Math.cos(a);
                    double py = defCy + r * Math.sin(a);

                    if(i == 0) bluntStar.moveTo(px, py);
                    else bluntStar.lineTo(px, py);
                }
                bluntStar.closePath();

                g2.setColor(GameUtils.getColor(255, 255, 220, alpha));
                g2.fill(bluntStar);
                g2.setColor(GameUtils.getColor(255, 200, 50, alpha));
                g2.setStroke(GameUtils.getStroke(5f));
                g2.draw(bluntStar);

                // 3. Tia chớp văng đều tứ phía do lực ép
                int numSparks = 10;
                g2.setStroke(GameUtils.getStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for(int i = 0; i < numSparks; i++) {
                    double sa = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    int dist = (int)(60 * easeOutQuart(hitP));

                    int sx = defCx + (int)(dist * Math.cos(sa));
                    int sy = defCy + (int)(dist * Math.sin(sa));

                    int len = 15 + GameUtils.vfxRandomInt(15);
                    int ex = sx + (int)(len * Math.cos(sa));
                    int ey = sy + (int)(len * Math.sin(sa));

                    g2.setColor(i % 2 == 0 ? GameUtils.getColor(255, 255, 255, alpha) : GameUtils.getColor(255, 200, 50, alpha));
                    g2.drawLine(sx, sy, ex, ey);
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 30: HORN ATTACK (HÚC SỪNG)
    /// Tụ năng lượng thành một chiếc sừng sắc nhọn (Màu xám/trắng bạc)
    /// đâm chớp nhoáng tới mục tiêu. Va chạm tạo ra một vụ nổ
    /// xuyên thấu (Piercing Impact) với các tia sáng nhọn hoắt
    /// bắn tủa ra để thể hiện lực đâm thủng cực mạnh.
    /// =======================================================
    public static void drawHornAttack(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 35; // Đòn đâm (Stab) thường rất nhanh và hiểm
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc thời gian: Đâm tới (0-12) -> Nổ xuyên thấu (12-35)
        float dashP = clampProgress(counter, 0, 12);
        float hitP = clampProgress(counter, 12, maxFrames);

        Color hornCore = GameUtils.getColor(255, 255, 255, 255); // Trắng buốt
        Color hornEdge = GameUtils.getColor(180, 200, 220, 220); // Xám bạc (Kim loại/Xương)
        Color hornGlow = GameUtils.getColor(220, 240, 255, 150); // Hào quang xanh nhạt

        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);

        // =======================================================
        // PHASE 1: SỪNG NHỌN ĐÂM TỚI (Frame 0 - 12)
        // =======================================================
        if (dashP > 0 && hitP == 0) {
            // Gia tốc đâm: Phóng vút đi bằng easeOutQuart
            int curX = (int) GameUtils.lerp(atkCx, defCx, easeOutQuart(dashP));
            int curY = (int) GameUtils.lerp(atkCy, defCy, easeOutQuart(dashP));

            AffineTransform oldTx = g2.getTransform();
            g2.translate(curX, curY);
            g2.rotate(angle);

            // 1. Vệt gió xé không gian do sừng quá nhọn
            g2.setStroke(GameUtils.getStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(hornGlow);
            g2.drawLine(-100, 0, -20, 0);
            g2.setStroke(GameUtils.getStroke(4f));
            g2.drawLine(-80, -15, -10, -15);
            g2.drawLine(-80, 15, -10, 15);

            // 2. Định hình chiếc Sừng (Horn Shape) bằng Path2D
            Path2D.Double horn = new Path2D.Double();
            horn.moveTo(-20, -18); // Gốc sừng trên
            horn.lineTo(50, 0);    // MŨI SỪNG SẮC NHỌN ĐÂM TỚI
            horn.lineTo(-20, 18);  // Gốc sừng dưới
            horn.quadTo(-10, 0, -20, -18); // Bo hơi lõm ở phần gốc
            horn.closePath();

            // Bóng mờ hào quang bao quanh sừng
            g2.setColor(hornGlow);
            g2.fill(horn);

            // Lõi sừng cứng cáp
            g2.translate(-5, 0); // Lùi lại 1 chút
            g2.setColor(hornCore);
            g2.fill(horn);

            // Viền sừng sắc lạnh
            g2.setStroke(GameUtils.getStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER));
            g2.setColor(hornEdge);
            g2.draw(horn);

            // Điểm nhấn (Highlight) dọc theo sống sừng
            g2.setColor(GameUtils.getColor(200, 200, 200, 200));
            g2.setStroke(GameUtils.getStroke(2f));
            g2.drawLine(-15, 0, 35, 0);

            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 2: VA CHẠM ĐIỂM XUYÊN THẤU (Frame 12 - 35)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(30);
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                AffineTransform oldTx = g2.getTransform();
                g2.translate(defCx, defCy);
                g2.rotate(angle); // Giữ góc xoay để vụ nổ đâm xuyên về phía sau

                // 1. Sóng xung kích đâm thủng (Piercing Ring)
                // Thay vì bung tròn, nó bung thành một hình elip chéo trượt về phía trước
                int pierceW = (int) (120 * easeOutQuart(hitP));
                int pierceH = (int) (40 * easeOutQuart(hitP));

                g2.setColor(GameUtils.getColor(220, 240, 255, alpha));
                g2.setStroke(GameUtils.getStroke(6f * (1.0f - hitP)));
                g2.drawOval((int)(30 * hitP) - pierceW/2, -pierceH/2, pierceW, pierceH);

                // 2. Ngôi sao xuyên thấu (Spiky Piercing Star)
                // Các cánh của ngôi sao cực kỳ dài và nhọn, đặc biệt là cánh đâm tới
                int starPoints = 4; // Ngôi sao 4 cánh hình chữ Thập vát
                Path2D.Double pierceStar = new Path2D.Double();

                for(int i = 0; i < starPoints * 2; i++) {
                    double a = i * Math.PI / starPoints;
                    double r;
                    if (i % 2 != 0) {
                        r = 10 * easeOutBack(hitP); // Điểm hõm rất hẹp
                    } else {
                        // Điểm đỉnh: Cánh đâm tới (Góc 0) sẽ dài nhất xé toạc mục tiêu
                        if (i == 0) r = 100 * easeOutQuart(hitP); // Đâm tới
                        else if (i == 4) r = 40 * easeOutQuart(hitP); // Đâm lùi
                        else r = 60 * easeOutQuart(hitP); // Cánh tủa ra 2 bên
                    }

                    double px = r * Math.cos(a);
                    double py = r * Math.sin(a);

                    if(i == 0) pierceStar.moveTo(px, py);
                    else pierceStar.lineTo(px, py);
                }
                pierceStar.closePath();

                g2.setColor(hornCore);
                g2.fill(pierceStar);
                g2.setColor(hornEdge);
                g2.setStroke(GameUtils.getStroke(3f));
                g2.draw(pierceStar);

                // 3. Vụn mảnh vỡ / Chớp sáng bắn tủa ra theo hướng đâm
                int numSparks = 8;
                g2.setStroke(GameUtils.getStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for(int i = 0; i < numSparks; i++) {
                    // Tia lửa văng thành chùm về phía trước (Cone)
                    double sparkAngle = (-Math.PI/3) + (Math.PI*2/3) * GameUtils.vfxRandomDouble();

                    int dist = (int) ((30 + GameUtils.vfxRandomInt(40)) * easeOutQuart(hitP));
                    int sx = (int) (dist * Math.cos(sparkAngle));
                    int sy = (int) (dist * Math.sin(sparkAngle));

                    int len = 10 + GameUtils.vfxRandomInt(15);
                    int ex = sx + (int) (len * Math.cos(sparkAngle));
                    int ey = sy + (int) (len * Math.sin(sparkAngle));

                    g2.setColor(i % 2 == 0 ? hornCore : hornEdge);
                    g2.drawLine(sx, sy, ex, ey);
                }

                g2.setTransform(oldTx);
            }
        }
    }

    /// =======================================================
    /// CHIÊU 32: HORN DRILL (KHOAN SỪNG - OHKO)
    /// Chiêu thức OHKO Normal-type tàn khốc. Kẻ tấn công gồng lực
    /// làm sừng xoay tít, sau đó lao tới biến thành một mũi khoan
    /// năng lượng xoắn ốc khổng lồ đâm xuyên thấu mục tiêu.
    /// Va chạm tạo ra vụ nổ xuyên thấu dữ dội (Piercing Star).
    /// =======================================================
    public static void drawHornDrill(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60; // OHKO cần dài và kịch tính hơn
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Bảng màu của Khoan và Năng lượng
        Color drillCore = GameUtils.getColor(255, 255, 255, 255); // Trắng buốt
        Color drillAura = GameUtils.getColor(250, 240, 200, 220); // Vàng nhạt/Xám bạc
        Color drillFade = GameUtils.getColor(200, 180, 140, 150); // Xám đất/Bụi
        Color finalBlast = GameUtils.getColor(255, 255, 255, 255); // Trắng buốt cuối cùng

        // Mốc thời gian
        float chargeP = clampProgress(counter, 0, 20);
        float dashP = clampProgress(counter, 20, 35);
        float hitP = clampProgress(counter, 35, maxFrames);

        // Góc tấn công
        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);

        // =======================================================
        // PHASE 1: GỒNG LỰC VÀ XOAY SỪNG (Frame 0 - 20)
        // =======================================================
        if (chargeP > 0 && dashP == 0) {
            // Hiệu ứng tụ khí quanh sừng
            GameUtils.setSeed(321);
            int numParticles = 8;
            g2.setStroke(GameUtils.getStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Sừng xoay tít (quay nhanh dần)
            AffineTransform oldTx = g2.getTransform();
            g2.translate(atkCx, atkCy);
            g2.rotate(angle); // Hướng về phía trước

            double spinSpeed = counter * 0.8 * easeOutQuart(chargeP);

            for(int i = 0; i < numParticles; i++) {
                double a = i * Math.PI / ((double) numParticles / 2) + spinSpeed;
                double r = 40 * (1.0f - chargeP) + GameUtils.vfxRandomInt(10);

                int px = (int) (r * Math.cos(a));
                int py = (int) (r * Math.sin(a));

                int size = (int)(15 * chargeP);
                if (size > 0) {
                    g2.setColor(i % 2 == 0 ? drillAura : drillCore);
                    g2.fillOval(px - size/2, py - size/2, size, size);
                }
            }
            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 2: LAO KHOAN (DASH/DRILL) (Frame 20 - 35)
        // =======================================================
        if (dashP > 0 && hitP == 0) {
            // Quỹ đạo lao Parabol nhẹ
            int curX = (int) GameUtils.lerp(atkCx, defCx, easeOutQuart(dashP));
            int curY = (int) GameUtils.lerp(atkCy, defCy, easeOutQuart(dashP)) - (int) (Math.sin(dashP * Math.PI) * 50);

            AffineTransform oldTx = g2.getTransform();
            g2.translate(curX, curY);
            g2.rotate(angle);

            // Tốc độ xoay drill kinh hoàng (cực nhanh)
            double drillSpin = counter * 2.5;

            // Vẽ khối năng lượng Khoan xoắn ốc khổng lồ (Spiral Vortex)
            int numSpirals = 5;
            for(int i = 0; i < numSpirals; i++) {
                AffineTransform spiralTx = g2.getTransform();
                g2.rotate(drillSpin + i * (Math.PI*2/numSpirals));

                Path2D.Double vortex = new Path2D.Double();
                vortex.moveTo(0, 0); // Mũi khoan
                vortex.curveTo(40, -10, 80, -30, 80, 0); // Vòng xoắn ngoài
                vortex.curveTo(80, 10, 60, 20, 0, 0); // Vòng xoắn trong
                vortex.closePath();

                // Hiệu ứng mờ dần về phía sau
                float finalAlpha = 1.0f - (i/(float)numSpirals);
                Color currentAura = GameUtils.getColor(250, 240, 200, (int)(220 * finalAlpha));

                g2.setColor(currentAura);
                g2.fill(vortex);
                g2.setStroke(GameUtils.getStroke(3f));
                g2.setColor(GameUtils.getColor(180, 200, 220, (int)(150 * finalAlpha)));
                g2.draw(vortex);

                g2.setTransform(spiralTx);
            }
            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 3: VA CHẠM VÀ CHUNG CUỘC (Frame 35 - 60)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(32);
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                AffineTransform oldTx = g2.getTransform();
                g2.translate(defCx, defCy);
                g2.rotate(angle); // Hướng đâm

                // 1. Ngôi sao va chạm xuyên thấu dữ dội (Piercing Star - OHKO)
                // Cực kỳ dài và nhọn, đặc biệt là cánh đâm tới xé toạc mục tiêu
                int starPoints = 6; // Ngôi sao 6 cánh hình chữ Thập
                Path2D.Double ohkoStar = new Path2D.Double();

                for(int i = 0; i < starPoints * 2; i++) {
                    double a = i * Math.PI / starPoints;
                    double r;
                    if (i % 2 != 0) {
                        r = 20 * easeOutBack(hitP); // Điểm hõm hẹp
                    } else {
                        // Cánh: Đâm tới (0) dài nhất, Đâm lùi (3*PI/6) ngắn hơn, 2 bên tủa ra
                        if (i == 0) r = 200 * easeOutQuart(hitP); // Đâm tới
                        else if (i == 6) r = 80 * easeOutQuart(hitP); // Đâm lùi
                        else r = 120 * easeOutQuart(hitP); // Cánh tủa ra 2 bên
                    }

                    double px = r * Math.cos(a);
                    double py = r * Math.sin(a);

                    if(i == 0) ohkoStar.moveTo(px, py);
                    else ohkoStar.lineTo(px, py);
                }
                ohkoStar.closePath();

                g2.setColor(finalBlast);
                g2.fill(ohkoStar);
                g2.setColor(drillAura);
                g2.setStroke(GameUtils.getStroke(6f)); // Viền dày hơn OHKO
                g2.draw(ohkoStar);

                // 2. Chớp sáng va chạm xuyên thấu
                int flashR = (int)(100 * easeOutBack(hitP));
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                g2.fillOval(-flashR/2, -flashR/2, flashR, flashR);

                // 3. Tia lửa và vụn xuyên thấu tủa ra (Cone of Piercing Sparks)
                int numSparks = 15;
                g2.setStroke(GameUtils.getStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for(int i = 0; i < numSparks; i++) {
                    // Tia lửa văng thành chùm về phía trước
                    double sparkAngle = (-Math.PI/3) + (Math.PI*2/3) * GameUtils.vfxRandomDouble();

                    int dist = (int) ((50 + GameUtils.vfxRandomInt(100)) * easeOutQuart(hitP));
                    int sx = (int) (dist * Math.cos(sparkAngle));
                    int sy = (int) (dist * Math.sin(sparkAngle));

                    int len = 15 + GameUtils.vfxRandomInt(30);
                    int ex = sx + (int) (len * Math.cos(sparkAngle));
                    int ey = sy + (int) (len * Math.sin(sparkAngle));

                    g2.setColor(i % 2 == 0 ? finalBlast : drillAura);
                    g2.drawLine(sx, sy, ex, ey);
                }
                g2.setTransform(oldTx);
            }
        }
    }

    /// =======================================================
    /// CHIÊU 34: BODY SLAM (LẤY THỊT ĐÈ NGƯỜI / CÚ VA CHẠM TOÀN THÂN)
    /// Kẻ tấn công bọc toàn thân trong khối năng lượng khổng lồ,
    /// nhảy vọt lên cao và giáng toàn bộ sức nặng xuống mục tiêu.
    /// Va chạm tạo ra một vụ nổ chấn động diện rộng ép dẹt xuống mặt đất,
    /// kèm theo khói bụi mù mịt văng tứ phía do lực ép quá lớn.
    /// =======================================================
    public static void drawBodySlam(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 45; // Chiêu có độ trễ lúc nhảy lên và rớt xuống cực nặng
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc thời gian: Nhảy vòng cung béo ú (0-20) -> Đè bẹp và chấn động (20-45)
        float jumpP = clampProgress(counter, 0, 20);
        float hitP = clampProgress(counter, 20, maxFrames);

        Color bodyCore = GameUtils.getColor(255, 255, 240, 240); // Lõi trắng ngà
        Color bodyAura = GameUtils.getColor(255, 200, 100, 200); // Hào quang cam vàng (nặng nề)
        Color dustColor = GameUtils.getColor(190, 170, 150, 200); // Bụi đất

        // =======================================================
        // PHASE 1: KHỐI THỊT KHỔNG LỒ NHẢY LÊN VÀ RỚT XUỐNG (Frame 0 - 20)
        // =======================================================
        if (jumpP > 0 && hitP == 0) {
            // Quỹ đạo nhảy Parabol (Bốc cao 200px ở giữa chừng rồi rớt phịch xuống)
            int curX = (int) GameUtils.lerp(atkCx, defCx, jumpP);
            int curY = (int) GameUtils.lerp(atkCy, defCy, jumpP) - (int) (Math.sin(jumpP * Math.PI) * 200);

            // Bóng mờ (Trail) rớt theo
            for (int i = 1; i <= 3; i++) {
                float tailP = Math.max(0f, jumpP - i * 0.05f);
                if (tailP > 0) {
                    int tx = (int) GameUtils.lerp(atkCx, defCx, tailP);
                    int ty = (int) GameUtils.lerp(atkCy, defCy, tailP) - (int) (Math.sin(tailP * Math.PI) * 200);
                    int trailW = 70 - i * 10;
                    int trailH = 90 - i * 10;
                    g2.setColor(GameUtils.getColor(255, 200, 100, (int)(100 * (1.0f - i/3.0f))));
                    g2.fillOval(tx - trailW/2, ty - trailH/2, trailW, trailH);
                }
            }

            // Vẽ "Khối thịt" năng lượng
            // Dùng khối Oval to, mập mạp thể hiện Body
            int bodyW = 80;
            int bodyH = 100;

            // Hiệu ứng bóp méo (Squash & Stretch): Khi rơi nhanh thì thân dãn dài ra
            if (jumpP > 0.6f) {
                bodyW -= 10;
                bodyH += 20;
            }

            // Hào quang ngoài
            g2.setColor(bodyAura);
            g2.fillOval(curX - bodyW/2 - 10, curY - bodyH/2 - 10, bodyW + 20, bodyH + 20);

            // Lõi nặng nề bên trong
            g2.setColor(bodyCore);
            g2.fillOval(curX - bodyW/2, curY - bodyH/2, bodyW, bodyH);

            // Viền uy lực
            g2.setStroke(GameUtils.getStroke(5f));
            g2.setColor(GameUtils.getColor(255, 150, 50, 255));
            g2.drawOval(curX - bodyW/2, curY - bodyH/2, bodyW, bodyH);
        }

        // =======================================================
        // PHASE 2: CÚ ĐÈ BẸP CHẤN ĐỘNG MẶT ĐẤT (Frame 20 - 45)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(34); // Khóa seed cho khói bụi
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Dấu ấn bị đè bẹp (Squashed Core)
                // Năng lượng tóe ra bị ép sát xuống sàn
                int crushW = (int) (120 * easeOutQuart(hitP));
                int crushH = (int) (40 * easeOutQuart(hitP));
                g2.setColor(GameUtils.getColor(255, 255, 200, alpha));
                g2.fillOval(defCx - crushW/2, defCy + 10 - crushH/2, crushW, crushH);

                // 2. Sóng xung kích khổng lồ quét ngang mặt đất
                int shockW = (int) (250 * easeOutQuart(hitP));
                int shockH = (int) (70 * easeOutQuart(hitP)); // Ép rất dẹt (trục Y nhỏ)

                g2.setStroke(GameUtils.getStroke(15f * (1.0f - hitP)));
                g2.setColor(GameUtils.getColor(255, 200, 100, alpha));
                g2.drawOval(defCx - shockW/2, defCy + 15 - shockH/2, shockW, shockH);

                g2.setStroke(GameUtils.getStroke(5f * (1.0f - hitP)));
                g2.setColor(bodyCore);
                g2.drawOval(defCx - shockW/2 - 10, defCy + 15 - shockH/2 - 5, shockW + 20, shockH + 10);

                // 3. Khói bụi và đất đá dạt tung tóe ra xung quanh
                int numDust = 20; // Lượng bụi cực lớn
                for (int i = 0; i < numDust; i++) {
                    double angle = GameUtils.vfxRandomDouble() * Math.PI * 2;

                    // Lực đẩy ngang cực mạnh
                    int dist = (int) ((80 + GameUtils.vfxRandomInt(80)) * easeOutQuart(hitP));

                    int dx = defCx + (int)(dist * Math.cos(angle));
                    // Trục Y ép dẹt (0.3) để bụi lan dọc theo mặt sàn
                    int dy = defCy + 20 + (int)(dist * Math.sin(angle) * 0.3);

                    // Khói bụi bốc dần lên theo thời gian
                    dy -= (int)(30 * hitP);

                    int size = (int)((15 + GameUtils.vfxRandomInt(25)) * (1.0f - hitP));
                    if (size > 0) {
                        // Đan xen màu bụi đất và màu vụn năng lượng
                        g2.setColor(i % 3 == 0 ? bodyAura : dustColor);
                        g2.setColor(new Color(g2.getColor().getRed(), g2.getColor().getGreen(), g2.getColor().getBlue(), alpha));
                        g2.fillOval(dx - size/2, dy - size/2, size, size);
                    }
                }

                // 4. Vệt rách chấn động thẳng đứng (Tạo cảm giác bị đóng đinh xuống)
                g2.setStroke(GameUtils.getStroke(4f * (1.0f - hitP), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                for(int i = 0; i < 4; i++) {
                    int lineX = defCx - 40 + GameUtils.vfxRandomInt(80);
                    int lineY = defCy - 80 + GameUtils.vfxRandomInt(40);
                    int len = 40 + GameUtils.vfxRandomInt(40);
                    g2.drawLine(lineX, lineY, lineX, lineY + (int)(len * easeOutQuart(hitP)));
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 36: TAKE DOWN (HÚC ĐỔ / LIỀU LĨNH LĂN XẢ)
    /// Kẻ tấn công bọc toàn thân trong hào quang rực rỡ mang tính
    /// bạo lực, lao sầm sập vào mục tiêu với tốc độ kinh hoàng.
    /// Va chạm tạo ra vụ nổ hỗn loạn tủa ra vô số tia năng lượng chéo,
    /// thể hiện sự liều lĩnh của đòn đánh có sát thương phản lại (Recoil).
    /// =======================================================
    public static void drawTakeDown(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 40;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float dashP = clampProgress(counter, 0, 15);
        float hitP = clampProgress(counter, 15, maxFrames);

        // Bảng màu bạo lực (Đỏ sậm - Cam rực - Trắng chói)
        Color auraCore = GameUtils.getColor(255, 255, 255, 240);
        Color auraMid = GameUtils.getColor(255, 120, 20, 200);
        Color auraEdge = GameUtils.getColor(200, 30, 10, 150);

        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);

        // =======================================================
        // PHASE 1: LAO TỚI NHƯ THIÊU THÂN (Frame 0 - 15)
        // =======================================================
        if (dashP > 0 && hitP == 0) {
            // Gia tốc lao tới (Bình phương để lấy đà)
            float easeDash = dashP * dashP;
            int curX = (int) GameUtils.lerp(atkCx, defCx, easeDash);
            int curY = (int) GameUtils.lerp(atkCy, defCy, easeDash);

            AffineTransform oldTx = g2.getTransform();
            g2.translate(curX, curY);
            g2.rotate(angle);

            // 1. Hào quang tốc độ xé không khí bao quanh người
            // Dùng counter làm Seed để các tia gió giật tung lên liên tục mỗi frame
            GameUtils.setSeed(counter);
            for (int i = 0; i < 10; i++) {
                int lineLen = 60 + GameUtils.vfxRandomInt(100);
                int yOffset = -50 + GameUtils.vfxRandomInt(100);

                g2.setStroke(GameUtils.getStroke(4f + GameUtils.vfxRandomInt(5), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(i % 2 == 0 ? auraMid : auraEdge);

                // Mũi nhọn tụ về phía trước (x = 20), xòe ra phía sau (x = -lineLen)
                g2.drawLine(-lineLen, yOffset, 30, yOffset / 3);
            }

            // 2. Cục lõi bọc toàn thân (Body Aura)
            int bodyW = 110;
            int bodyH = 70;
            // Ép dẹt dần khi tăng tốc
            bodyW += (int)(40 * dashP);
            bodyH -= (int)(20 * dashP);

            g2.setColor(auraEdge);
            g2.fillOval(-bodyW/2 - 20, -bodyH/2, bodyW + 40, bodyH);
            g2.setColor(auraMid);
            g2.fillOval(-bodyW/2 - 10, -bodyH/2 + 5, bodyW + 20, bodyH - 10);
            g2.setColor(auraCore);
            g2.fillOval(-bodyW/2, -bodyH/2 + 10, bodyW, bodyH - 20);

            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 2: VA CHẠM HỖN LOẠN (Frame 15 - 40)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(36);
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Quả cầu năng lượng nổ bùng tàn bạo tại tâm
                int blastR = (int)(90 * easeOutBack(hitP));
                RadialGradientPaint blastPaint = new RadialGradientPaint(
                        new Point(defCx, defCy), blastR + 10,
                        new float[]{0.0f, 0.4f, 1.0f},
                        new Color[]{
                                GameUtils.getColor(255, 255, 255, alpha),
                                GameUtils.getColor(255, 100, 20, alpha),
                                GameUtils.getColor(200, 0, 0, 0)
                        }
                );
                g2.setPaint(blastPaint);
                g2.fillOval(defCx - blastR, defCy - blastR, blastR*2, blastR*2);

                // 2. Sóng dội ngược (Phản lực - Nhấn mạnh yếu tố Recoil của Take Down)
                int recoilR = (int)(160 * easeOutQuart(hitP));
                g2.setStroke(GameUtils.getStroke(10f * (1.0f - hitP)));
                g2.setColor(GameUtils.getColor(255, 100, 50, alpha));
                g2.drawOval(defCx - recoilR/2, defCy - recoilR/2, recoilR, recoilR);

                // 3. Mảnh vụn năng lượng văng tán loạn tứ phía
                int numSparks = 25; // Số lượng tia lửa rất nhiều thể hiện sự va đập mạnh
                g2.setStroke(GameUtils.getStroke(6f * (1.0f - hitP), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for(int i = 0; i < numSparks; i++) {
                    double sparkAngle = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    int dist = (int)((40 + GameUtils.vfxRandomInt(100)) * easeOutQuart(hitP));

                    int sx = defCx + (int)(dist * Math.cos(sparkAngle));
                    int sy = defCy + (int)(dist * Math.sin(sparkAngle));

                    int len = 15 + GameUtils.vfxRandomInt(35);
                    int ex = sx + (int)(len * Math.cos(sparkAngle));
                    int ey = sy + (int)(len * Math.sin(sparkAngle));

                    // Lấy màu từ bảng màu, gắn độ mờ (alpha) vào
                    Color sparkColor = (i % 3 == 0) ? auraCore : ((i % 3 == 1) ? auraMid : auraEdge);
                    g2.setColor(new Color(sparkColor.getRed(), sparkColor.getGreen(), sparkColor.getBlue(), alpha));

                    g2.drawLine(sx, sy, ex, ey);
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 37: THRASH (NỔI ĐIÊN / ĐẬP PHÁ)
    /// Kẻ tấn công chìm trong cơn cuồng nộ (Hào quang đỏ/cam),
    /// lao tới mục tiêu theo quỹ đạo giật cục (erratic jitter).
    /// Khi áp sát, tung ra một chuỗi các nhát chém và vụ nổ nhỏ
    /// liên tiếp xung quanh mục tiêu, kèm theo hiệu ứng chớp đỏ màn hình.
    /// =======================================================
    public static void drawThrash(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 50; // Kéo dài thời gian một chút để xả đủ chuỗi đòn đập phá
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float dashP = clampProgress(counter, 0, 15);
        float hitP = clampProgress(counter, 15, maxFrames);

        // Bảng màu cuồng nộ (Rage Colors)
        Color rageRed = GameUtils.getColor(220, 20, 20, 200);
        Color rageOrange = GameUtils.getColor(255, 120, 0, 220);
        Color rageCore = GameUtils.getColor(255, 255, 255, 255);

        // =======================================================
        // PHASE 1: LAO TỚI MẤT KIỂM SOÁT (Frame 0 - 15)
        // =======================================================
        if (dashP > 0 && dashP < 1.0f) {
            // Tọa độ gốc tuyến tính
            int baseX = (int) GameUtils.lerp(atkCx, defCx, dashP);
            int baseY = (int) GameUtils.lerp(atkCy, defCy, dashP);

            // [HIỆU ỨNG JITTER] Dùng sin/cos với tần số cao để bẻ cong quỹ đạo thành ziczac giật cục
            int jitterX = (int) (Math.sin(dashP * Math.PI * 8) * 20); // Giật ngang 20px
            int jitterY = (int) (Math.cos(dashP * Math.PI * 7) * 20); // Giật dọc 20px

            int curX = baseX + jitterX;
            int curY = baseY + jitterY;

            // Vệt cuồng nộ kéo lê đằng sau
            g2.setStroke(GameUtils.getStroke(35f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(rageRed);
            g2.drawLine(atkCx, atkCy, curX, curY);

            g2.setStroke(GameUtils.getStroke(18f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(rageOrange);
            g2.drawLine(atkCx, atkCy, curX, curY);

            // Cục lõi bọc người đang phát điên
            int coreSize = 50 + (int)(Math.random() * 20); // Phình to thu nhỏ liên tục
            g2.setColor(rageCore);
            g2.fillOval(curX - coreSize/2, curY - coreSize/2, coreSize, coreSize);
        }

        // =======================================================
        // PHASE 2: ĐẬP PHÁ LIÊN HOÀN (Frame 15 - 50)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(37); // Khóa seed để tọa độ các nhát chém cố định mỗi frame

            // 1. Chớp đỏ màn hình thể hiện cơn điên (Huyết áp tăng cao)
            int bgAlpha = (int)(80 * (1.0f - hitP));
            if (bgAlpha > 0) {
                g2.setColor(GameUtils.getColor(255, 0, 0, bgAlpha));
                g2.fillRect(-1000, -1000, 3000, 3000);
            }

            // 2. Chuỗi 5 nhát chém/đập phát nổ rải rác theo thời gian
            int numHits = 5;
            for (int i = 0; i < numHits; i++) {
                // Chia nhỏ mốc thời gian: Mỗi nhát đập chỉ kéo dài 15 frame và nối tiếp nhau
                int startFrame = 15 + (i * 6);
                int endFrame = startFrame + 15;

                float localHitP = clampProgress(counter, startFrame, endFrame);

                if (localHitP > 0 && localHitP < 1.0f) {
                    int localAlpha = (int)(255 * (1.0f - localHitP));

                    // Random vị trí đập phá (Tỏa ra xung quanh mục tiêu)
                    int hitX = defCx - 50 + GameUtils.vfxRandomInt(100);
                    int hitY = defCy - 50 + GameUtils.vfxRandomInt(100);

                    // A. Lõi nổ lụp bụp
                    int r = (int)(70 * easeOutQuart(localHitP));
                    g2.setColor(GameUtils.getColor(255, 200, 50, localAlpha));
                    g2.fillOval(hitX - r/2, hitY - r/2, r, r);

                    g2.setColor(rageCore);
                    g2.fillOval(hitX - r/4, hitY - r/4, r/2, r/2);

                    // B. Vết cào / xé không gian hình chữ X lệch
                    g2.setStroke(GameUtils.getStroke(8f * (1.0f - localHitP), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(GameUtils.getColor(255, 255, 255, localAlpha));

                    double angle1 = GameUtils.vfxRandomDouble() * Math.PI;
                    double angle2 = angle1 + Math.PI/2 + (GameUtils.vfxRandomDouble() - 0.5); // Vuông góc nhưng hơi lệch

                    int slashLen = 60 + GameUtils.vfxRandomInt(40);

                    // Nét 1
                    int dx1 = (int)(slashLen * Math.cos(angle1));
                    int dy1 = (int)(slashLen * Math.sin(angle1));
                    g2.drawLine(hitX - dx1, hitY - dy1, hitX + dx1, hitY + dy1);

                    // Nét 2
                    int dx2 = (int)(slashLen * Math.cos(angle2));
                    int dy2 = (int)(slashLen * Math.sin(angle2));
                    g2.drawLine(hitX - dx2, hitY - dy2, hitX + dx2, hitY + dy2);
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 38: DOUBLE-EDGE (CÚ LIỀU MÌNH / LƯỠI GƯƠM HAI LƯỠI)
    /// Đòn tấn công liều mạng với gia tốc cực lớn. Khi va chạm tạo ra
    /// 2 vết chém chéo (Double Edge) và vụ nổ kinh hoàng.
    /// Đặc biệt: Xuất hiện tia chớp đỏ (Recoil Lightning) đánh ngược
    /// trở lại kẻ tấn công để lột tả sát thương phản lại.
    /// =======================================================
    public static void drawDoubleEdge(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 45;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float dashP = clampProgress(counter, 0, 15);
        float hitP = clampProgress(counter, 15, maxFrames);

        // Bảng màu: Sức mạnh (Vàng/Trắng) & Hiểm họa (Đỏ sậm)
        Color edgeWhite = GameUtils.getColor(255, 255, 255, 255);
        Color edgeGold = GameUtils.getColor(255, 200, 50, 200);
        Color edgeRed = GameUtils.getColor(220, 20, 20, 180);

        // =======================================================
        // PHASE 1: LAO TỚI NHƯ TÊN LỬA (Frame 0 - 15)
        // =======================================================
        if (dashP > 0 && hitP == 0) {
            // Dùng gia tốc Mũ 3 (Cubic) để đòn đánh bắt đầu hơi chững lại tụ lực rồi phóng đi cực gắt!
            float easeDash = dashP * dashP * dashP;
            int curX = (int) GameUtils.lerp(atkCx, defCx, easeDash);
            int curY = (int) GameUtils.lerp(atkCy, defCy, easeDash);

            double angle = Math.atan2(defCy - atkCy, defCx - atkCx);

            AffineTransform oldTx = g2.getTransform();
            g2.translate(curX, curY);
            g2.rotate(angle);

            // 1. Kén năng lượng 3 lớp (Aura kẹp chả)
            int auraL = 140;
            int auraW = 80;

            // Lớp đỏ ngoài cùng (Sát khí)
            g2.setColor(edgeRed);
            g2.fillOval(-auraL/2 - 20, -auraW/2 - 10, auraL + 40, auraW + 20);
            // Lớp vàng ở giữa (Sức mạnh)
            g2.setColor(edgeGold);
            g2.fillOval(-auraL/2, -auraW/2, auraL, auraW);
            // Lõi trắng sắc nhọn
            g2.setColor(edgeWhite);
            g2.fillOval(-auraL/2 + 20, -auraW/2 + 10, auraL - 40, auraW - 20);

            // 2. Tia năng lượng gai góc xé rách không khí phía sau
            GameUtils.setSeed(counter); // Rung giật theo frame
            g2.setStroke(GameUtils.getStroke(5f));
            for(int i = 0; i < 8; i++) {
                int len = 50 + GameUtils.vfxRandomInt(80);
                int yOff = -40 + GameUtils.vfxRandomInt(80);
                g2.setColor(i % 2 == 0 ? edgeGold : edgeRed);
                g2.drawLine(-20, yOff/2, -len, yOff);
            }

            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 2: VA CHẠM KHỦNG KHIẾP & SÁT THƯƠNG PHẢN (Frame 15 - 45)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(38);
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Quả cầu năng lượng hủy diệt
                int blastR = (int)(150 * easeOutQuart(hitP));
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                g2.fillOval(defCx - blastR/2, defCy - blastR/2, blastR, blastR);

                g2.setStroke(GameUtils.getStroke(15f * (1.0f - hitP)));
                g2.setColor(GameUtils.getColor(255, 50, 50, alpha));
                g2.drawOval(defCx - blastR/2 - 20, defCy - blastR/2 - 20, blastR + 40, blastR + 40);

                // 2. Hai vết chém chéo (DOUBLE EDGE - Hình chữ X)
                int slashLen = (int)(220 * easeOutQuart(hitP));
                g2.setStroke(GameUtils.getStroke(15f * (1.0f - hitP), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                // Nhát chém 1 (Vàng kim)
                g2.setColor(GameUtils.getColor(255, 200, 50, alpha));
                g2.drawLine(defCx - slashLen/2, defCy - slashLen/2, defCx + slashLen/2, defCy + slashLen/2);

                // Nhát chém 2 (Đỏ máu)
                g2.setColor(GameUtils.getColor(255, 50, 50, alpha));
                g2.drawLine(defCx - slashLen/2, defCy + slashLen/2, defCx + slashLen/2, defCy - slashLen/2);

                // 3. TIA SÉT PHẢN LỰC (RECOIL LIGHTNING) - Dội ngược về kẻ tấn công
                if (hitP > 0.1f) {
                    g2.setStroke(GameUtils.getStroke(6f * (1.0f - hitP)));
                    g2.setColor(GameUtils.getColor(255, 0, 0, alpha)); // Sét đỏ tàn bạo

                    Path2D.Double recoilLine = new Path2D.Double();
                    recoilLine.moveTo(defCx, defCy);
                    int segments = 4; // Bẻ gãy ziczac 4 khúc
                    for (int j = 1; j <= segments; j++) {
                        float progress = (float) j / segments;
                        // Tính tọa độ chạy lùi về phía attacker
                        double nextX = GameUtils.lerp(defCx, atkCx, progress);
                        double nextY = GameUtils.lerp(defCy, atkCy, progress);

                        double jitterX = -40 + GameUtils.vfxRandomInt(80);
                        double jitterY = -40 + GameUtils.vfxRandomInt(80);

                        if (j == segments) { jitterX = 0; jitterY = 0; } // Điểm cuối ghim chuẩn xác vào attacker

                        recoilLine.lineTo(nextX + jitterX, nextY + jitterY);
                    }
                    g2.draw(recoilLine);

                    // Vụ nổ phụ (Recoil Flash) nổ lụp bụp trên người kẻ tấn công
                    int recoilFlashR = (int)(80 * easeOutQuart(hitP));
                    g2.setColor(GameUtils.getColor(255, 50, 50, alpha / 2));
                    g2.fillOval(atkCx - recoilFlashR/2, atkCy - recoilFlashR/2, recoilFlashR, recoilFlashR);
                }

                // 4. Tia lửa văng tung tóe từ vụ nổ chính
                int numSparks = 20;
                g2.setStroke(GameUtils.getStroke(5f * (1.0f - hitP), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for(int i = 0; i < numSparks; i++) {
                    double sa = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    int dist = (int)((60 + GameUtils.vfxRandomInt(120)) * easeOutQuart(hitP));
                    int sx = defCx + (int)(dist * Math.cos(sa));
                    int sy = defCy + (int)(dist * Math.sin(sa));

                    int len = 20 + GameUtils.vfxRandomInt(40);
                    int ex = sx + (int)(len * Math.cos(sa));
                    int ey = sy + (int)(len * Math.sin(sa));

                    Color sparkColor = i % 2 == 0 ? edgeWhite : edgeGold;
                    g2.setColor(new Color(sparkColor.getRed(), sparkColor.getGreen(), sparkColor.getBlue(), alpha));
                    g2.drawLine(sx, sy, ex, ey);
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 49: SONIC BOOM (QUẢ BOM ÂM THANH)
    /// Kẻ tấn công phóng ra một lưỡi đao chân không (Sonic Blade)
    /// phá vỡ rào cản âm thanh, để lại các vòng khuyên Mach (Mach Rings)
    /// giãn nở trên đường bay. Khi va chạm, tạo ra vụ nổ "Boom" chấn động
    /// cắt rách không khí thành hình chữ thập vát.
    /// =======================================================
    public static void drawSonicBoom(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 40; // Nhanh, gắt, chuẩn xác (Fixed 20 DMG)
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc thời gian: Lưỡi đao bay tới (0-15) -> Nổ chấn động âm thanh (15-40)
        float flyP = clampProgress(counter, 0, 15);
        float hitP = clampProgress(counter, 15, maxFrames);

        // Bảng màu Gió / Âm thanh (Trắng chói, Xanh lơ, Xanh lợt)
        Color sonicCore = GameUtils.getColor(255, 255, 255, 255);
        Color sonicGlow = GameUtils.getColor(150, 230, 255, 200);
        Color sonicFade = GameUtils.getColor(200, 240, 255, 100);

        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);

        // =======================================================
        // PHASE 1: LƯỠI ĐAO VƯỢT ÂM THANH & MACH RINGS (Frame 0 - 15)
        // =======================================================
        if (flyP > 0 && hitP == 0) {
            // Gia tốc bay cực nhanh (easeOutQuart để bay vút đi)
            int curX = (int) GameUtils.lerp(atkCx, defCx, easeOutQuart(flyP));
            int curY = (int) GameUtils.lerp(atkCy, defCy, easeOutQuart(flyP));

            AffineTransform oldTx = g2.getTransform();
            g2.translate(curX, curY);
            g2.rotate(angle);

            // 1. Vòng khuyên Mach (Mach Rings) bị bỏ lại phía sau
            int numRings = 3;
            for (int i = 1; i <= numRings; i++) {
                // Các vòng này rớt lại phía sau và giãn nở ra
                float ringP = Math.max(0f, flyP - (i * 0.15f));
                if (ringP > 0) {
                    int ringX = -(int)(150 * ringP); // Lùi về sau
                    int ringH = (int)(100 * easeOutQuart(ringP)); // Giãn nở chiều cao
                    int ringW = 20; // Bóp dẹt bề ngang tạo cảm giác 3D

                    int ringAlpha = (int)(255 * (1.0f - ringP));
                    g2.setStroke(GameUtils.getStroke(4f * (1.0f - ringP)));
                    g2.setColor(GameUtils.getColor(150, 230, 255, ringAlpha));

                    // Vẽ các vòng elip đứng dọc theo luồng bay
                    g2.drawOval(ringX - ringW/2, -ringH/2, ringW, ringH);
                }
            }

            // 2. Lưỡi đao sóng âm hình bán nguyệt (Sonic Blade)
            Path2D.Double blade = new Path2D.Double();
            blade.moveTo(30, 0); // Mũi đao xé gió
            blade.curveTo(10, -20, -10, -40, -20, -60); // Cánh trên
            blade.curveTo(0, -20, 0, 20, -20, 60);      // Bụng lõm phía sau
            blade.curveTo(-10, 40, 10, 20, 30, 0);      // Cánh dưới khép lại
            blade.closePath();

            // Lõi trắng, hào quang xanh
            g2.setColor(sonicGlow);
            g2.fill(blade);
            g2.translate(5, 0); // Đẩy lõi trắng nhích lên trước xíu
            g2.setColor(sonicCore);
            g2.fill(blade);
            g2.setStroke(GameUtils.getStroke(2f));
            g2.draw(blade);

            // Tia chớp thẳng lõi (Xé toạc không khí)
            g2.setStroke(GameUtils.getStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(sonicCore);
            g2.drawLine(-80, 0, 40, 0);

            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 2: VA CHẠM "BOOM" CẮT RÁCH KHÔNG GIAN (Frame 15 - 40)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(49);
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Quả cầu áp suất nổ tung (Sonic Boom Blast)
                int blastR = (int)(120 * easeOutQuart(hitP));
                g2.setStroke(GameUtils.getStroke(10f * (1.0f - hitP)));
                g2.setColor(GameUtils.getColor(150, 230, 255, alpha));
                g2.drawOval(defCx - blastR/2, defCy - blastR/2, blastR, blastR);

                // Vòng sóng phụ mờ lan rộng hơn
                int blastR2 = (int)(180 * easeOutQuart(hitP));
                g2.setStroke(GameUtils.getStroke(4f * (1.0f - hitP)));
                g2.setColor(sonicFade);
                g2.drawOval(defCx - blastR2/2, defCy - blastR2/2, blastR2, blastR2);

                // 2. Vết chém âm thanh xé toạc màn hình (X-Slash)
                g2.setStroke(GameUtils.getStroke(8f * (1.0f - hitP), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int slashLen = (int)(150 * easeOutBack(hitP)); // Slash phóng dài ra

                // Nét chéo 1
                g2.setColor(sonicCore);
                g2.drawLine(defCx - slashLen/2, defCy - slashLen/2 + 20, defCx + slashLen/2, defCy + slashLen/2 - 20);
                // Nét chéo 2
                g2.setColor(sonicGlow);
                g2.drawLine(defCx - slashLen/2, defCy + slashLen/2 - 20, defCx + slashLen/2, defCy - slashLen/2 + 20);

                // 3. Vụn không khí bị xé rách văng ra (Air Shards)
                int numShards = 12;
                for(int i = 0; i < numShards; i++) {
                    double sa = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    int dist = (int)((40 + GameUtils.vfxRandomInt(60)) * easeOutQuart(hitP));

                    int sx = defCx + (int)(dist * Math.cos(sa));
                    int sy = defCy + (int)(dist * Math.sin(sa));

                    int len = 10 + GameUtils.vfxRandomInt(20);
                    int ex = sx + (int)(len * Math.cos(sa));
                    int ey = sy + (int)(len * Math.sin(sa));

                    g2.setStroke(GameUtils.getStroke(3f * (1.0f - hitP)));
                    g2.setColor(i % 2 == 0 ? sonicCore : sonicGlow);
                    g2.drawLine(sx, sy, ex, ey);
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU -63: HYPER BEAM (TIA SÁNG HỦY DIỆT - LƯỢT 1)
    /// Tụ lực cực nhanh thành quả cầu quang năng chói lóa, sau đó
    /// phóng ra một luồng laser khổng lồ (Cam/Đỏ/Trắng) xé toạc màn hình.
    /// Va chạm tạo vụ nổ cực đại kèm sóng xung kích làm chấn động không gian.
    /// =======================================================
    public static void drawHyperBeamAttack(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 50;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc thời gian: Tụ lực chớp nhoáng (0-12) -> Phóng tia khổng lồ (12-30) -> Nổ (30-50)
        float chargeP = clampProgress(counter, 0, 12);
        float beamP = clampProgress(counter, 12, 30);
        float hitP = clampProgress(counter, 30, maxFrames);

        Color beamCore = GameUtils.getColor(255, 255, 255, 255); // Lõi trắng lóa
        Color beamMid = GameUtils.getColor(255, 200, 50, 220);   // Lõi giữa Vàng cam
        Color beamAura = GameUtils.getColor(255, 50, 0, 180);    // Viền Đỏ cam rực lửa

        double totalDist = Math.hypot(defCx - atkCx, defCy - atkCy);
        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);

        // =======================================================
        // PHASE 1: TỤ LỰC VÀ BẮN TIA KHỔNG LỒ (Frame 0 - 30)
        // =======================================================
        if (chargeP > 0 && hitP == 0) {
            AffineTransform oldTx = g2.getTransform();
            g2.translate(atkCx, atkCy);
            g2.rotate(angle);

            // 1. Quả cầu tụ năng lượng ngay miệng
            int orbR = (int)(80 * easeOutQuart(chargeP));
            if (beamP > 0) orbR = (int)(80 * (1.0f - beamP)); // Xẹp dần khi xả tia

            if (orbR > 0) {
                RadialGradientPaint orbPaint = new RadialGradientPaint(
                        new Point(0, 0), orbR + 10,
                        new float[]{0.0f, 0.4f, 1.0f},
                        new Color[]{beamCore, beamMid, GameUtils.getColor(255, 50, 0, 0)}
                );
                g2.setPaint(orbPaint);
                g2.fillOval(-orbR, -orbR, orbR*2, orbR*2);
            }

            // 2. Phóng tia năng lượng hủy diệt (Tia cực to và dày)
            if (beamP > 0) {
                int currentDist = (int) (totalDist * easeOutQuart(beamP));
                int beamWidth = 60 + (int)(Math.sin(counter * 0.8) * 10); // Rung giật độ dày tia

                // Viền đỏ ngoài cùng
                g2.setStroke(GameUtils.getStroke(beamWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(beamAura);
                g2.drawLine(0, 0, currentDist, 0);

                // Lõi vàng cam
                g2.setStroke(GameUtils.getStroke(beamWidth * 0.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(beamMid);
                g2.drawLine(0, 0, currentDist, 0);

                // Lõi trắng sắc lẹm xé không khí
                g2.setStroke(GameUtils.getStroke(beamWidth * 0.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(beamCore);
                g2.drawLine(0, 0, currentDist, 0);

                // 3. Vòng khuyên năng lượng dội ngược (Giật giật quanh gốc tia)
                int ringW = (int)(120 * easeOutQuart(beamP));
                int ringH = 30; // Dẹt để ra hình 3D
                g2.setStroke(GameUtils.getStroke(6f * (1.0f - beamP)));
                g2.setColor(beamMid);
                g2.drawOval(20 - ringW/2, -ringH/2, ringW, ringH);
                g2.drawOval(60 - ringW/2, -ringH/2, ringW, ringH);
            }
            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 2: VA CHẠM NỔ BANH XÁC (Frame 30 - 50)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(63);
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Quả cầu hạt nhân bùng nổ (Mega Blast)
                int blastR = (int)(250 * easeOutQuart(hitP));
                RadialGradientPaint blastPaint = new RadialGradientPaint(
                        new Point(defCx, defCy), blastR + 10,
                        new float[]{0.0f, 0.3f, 0.7f, 1.0f},
                        new Color[]{
                                GameUtils.getColor(255, 255, 255, alpha),
                                GameUtils.getColor(255, 200, 50, alpha),
                                GameUtils.getColor(200, 30, 0, alpha),
                                GameUtils.getColor(0, 0, 0, 0)
                        }
                );
                g2.setPaint(blastPaint);
                g2.fillOval(defCx - blastR, defCy - blastR, blastR*2, blastR*2);

                // 2. Vòng sóng xung kích đập xuống đất (Shockwave)
                int swW = (int)(300 * easeOutQuart(hitP));
                int swH = (int)(100 * easeOutQuart(hitP));
                g2.setStroke(GameUtils.getStroke(15f * (1.0f - hitP)));
                g2.setColor(GameUtils.getColor(255, 200, 50, alpha));
                g2.drawOval(defCx - swW/2, defCy + 20 - swH/2, swW, swH);

                // 3. Tia lửa phân hạch văng ra xa
                int numSparks = 20;
                g2.setStroke(GameUtils.getStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for(int i = 0; i < numSparks; i++) {
                    double sa = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    int dist = (int)((80 + GameUtils.vfxRandomInt(120)) * easeOutQuart(hitP));

                    int sx = defCx + (int)(dist * Math.cos(sa));
                    int sy = defCy + (int)(dist * Math.sin(sa));

                    int len = 30 + GameUtils.vfxRandomInt(50);
                    int ex = sx + (int)(len * Math.cos(sa));
                    int ey = sy + (int)(len * Math.sin(sa));

                    g2.setColor(i % 2 == 0 ? beamCore : beamMid);
                    g2.setColor(new Color(g2.getColor().getRed(), g2.getColor().getGreen(), g2.getColor().getBlue(), alpha));
                    g2.drawLine(sx, sy, ex, ey);
                }
            }
        }
    }
    /// =======================================================
    /// CHIÊU 63: HYPER BEAM (QUÁ NHIỆT / THỞ DỐC - LƯỢT 2)
    /// Sau khi giải phóng một lượng năng lượng khổng lồ, kẻ tấn công
    /// rơi vào trạng thái "Overheat" (Quá nhiệt). Cơ thể ửng đỏ nhẹ,
    /// khói trắng và hơi nước bốc lên nghi ngút từ miệng và người.
    /// =======================================================
    public static void drawHyperBeamRecharge(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int maxFrames = 60; // Nghỉ nguyên một lượt (kéo dài animation khói)
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float progress = clampProgress(counter, 0, maxFrames);
        float overheatAlpha = 1.0f - progress; // Nguội dần theo thời gian

        // 1. Hiệu ứng đỏ ửng (Overheat Glow) dưới chân/người
        if (overheatAlpha > 0) {
            int glowR = 120;
            RadialGradientPaint glowPaint = new RadialGradientPaint(
                    new Point(atkCx, atkCy + 20), glowR,
                    new float[]{0.0f, 1.0f},
                    new Color[]{
                            GameUtils.getColor(255, 50, 0, (int)(100 * overheatAlpha)), // Đỏ rực
                            GameUtils.getColor(255, 50, 0, 0)
                    }
            );
            g2.setPaint(glowPaint);
            g2.fillOval(atkCx - glowR, atkCy + 20 - glowR, glowR*2, glowR*2);
        }

        // 2. Khói xả quá nhiệt (Exhaust Smoke) bốc lên ngùn ngụt
        GameUtils.setSeed(6363);
        int numSmoke = 15;

        for (int i = 0; i < numSmoke; i++) {
            // Mỗi cụm khói xuất hiện dần dần
            float smokeP = Math.max(0f, progress - (i * 0.05f));
            if (smokeP > 0 && smokeP < 1.0f) {
                // Khói bốc thẳng lên trời, dạt nhẹ sang 2 bên
                int startX = atkCx - 30 + GameUtils.vfxRandomInt(60);
                int startY = atkCy + 10 + GameUtils.vfxRandomInt(20);

                // Trôi lên cao
                int curY = startY - (int)(150 * easeOutQuart(smokeP));
                // Lượn lờ dập dềnh
                int curX = startX + (int)(Math.sin(smokeP * Math.PI * 4 + i) * 20);

                int size = 20 + GameUtils.vfxRandomInt(30) + (int)(40 * smokeP); // Nở to dần

                int alpha = (int)(200 * (1.0f - smokeP)); // Mờ dần khi bốc cao

                // Đổ màu khói xám bạc (Steam)
                Color smokeCore = GameUtils.getColor(200, 200, 200, alpha);
                Color smokeEdge = GameUtils.getColor(200, 200, 200, 0);

                RadialGradientPaint fogPaint = new RadialGradientPaint(
                        new Point(curX, curY), size,
                        new float[]{0.0f, 1.0f},
                        new Color[]{smokeCore, smokeEdge}
                );

                g2.setPaint(fogPaint);
                g2.fillOval(curX - size, curY - size, size*2, size*2);
            }
        }
    }

    /// =======================================================
    /// CHIÊU 70: STRENGTH (SỨC MẠNH TỰ NHIÊN / NÉM ĐÁ TẢNG)
    /// Kẻ tấn công vận nội công (Hào quang vàng rực), nhấc bổng
    /// một tảng đá khổng lồ lên quá đầu rồi ném sầm sập vào mục tiêu.
    /// Va chạm làm tảng đá nát bấy, tạo chấn động vật lý nặng nề.
    /// =======================================================
    public static void drawStrength(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 50;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc thời gian: Vận công nhấc đá (0-20) -> Ném đá tảng (20-35) -> Nổ vỡ vụn (35-50)
        float chargeP = clampProgress(counter, 0, 20);
        float throwP = clampProgress(counter, 20, 35);
        float hitP = clampProgress(counter, 35, maxFrames);

        // Bảng màu Cơ bắp & Đá tảng
        Color powerAura = GameUtils.getColor(255, 200, 50, 200);  // Vàng rực nộ khí
        Color rockBase = GameUtils.getColor(100, 100, 100, 255);  // Xám đen tảng đá
        Color rockLight = GameUtils.getColor(150, 150, 150, 255); // Xám sáng viền đá

        GameUtils.setSeed(70); // Khóa seed để tảng đá giữ nguyên hình dạng các frame

        // Tạo hình khối tảng đá lởm chởm ngẫu nhiên bằng Path2D
        Path2D.Double boulder = new Path2D.Double();
        int numPoints = 10;
        int baseR = 60; // Tảng đá khổng lồ (bán kính 60px)
        for (int i = 0; i < numPoints; i++) {
            double a = i * Math.PI * 2 / numPoints;
            double r = baseR + (GameUtils.vfxRandomInt(30) - 15); // Lồi lõm tự nhiên
            if (i == 0) boulder.moveTo(r * Math.cos(a), r * Math.sin(a));
            else boulder.lineTo(r * Math.cos(a), r * Math.sin(a));
        }
        boulder.closePath();

        // =======================================================
        // PHASE 1: VẬN NỘI CÔNG & NHẤC BỔNG TẢNG ĐÁ (Frame 0 - 20)
        // =======================================================
        if (chargeP > 0 && throwP == 0) {
            // 1. Hào quang sức mạnh (Power Aura) tụ vào cơ thể
            int auraShrink = (int)(150 * (1.0f - chargeP));
            g2.setStroke(GameUtils.getStroke(6f * chargeP));
            g2.setColor(powerAura);
            g2.drawOval(atkCx - auraShrink/2, atkCy - auraShrink/2, auraShrink, auraShrink);

            // 2. Tảng đá từ dưới đất trồi lên đỉnh đầu
            int rockY = atkCy + 20 - (int)(120 * easeOutQuart(chargeP)); // Nâng lên cao 100px so với tâm
            float scale = chargeP; // Tảng đá hiện rõ dần

            AffineTransform oldTx = g2.getTransform();
            g2.translate(atkCx, rockY);
            g2.scale(scale, scale);
            g2.rotate(Math.sin(counter * 0.5) * 0.1); // Rung lắc vì nặng

            g2.setColor(rockBase);
            g2.fill(boulder);
            g2.setStroke(GameUtils.getStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(rockLight);
            g2.draw(boulder);

            // Vẽ vài nét nứt bên trong tảng đá
            g2.setColor(GameUtils.getColor(60, 60, 60, 255));
            g2.drawLine(-20, -10, 10, 20);
            g2.drawLine(10, 20, 30, 0);

            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 2: PHÓNG TẢNG ĐÁ KHỔNG LỒ (Frame 20 - 35)
        // =======================================================
        if (throwP > 0 && hitP == 0) {
            // Quỹ đạo ném: Vút đi và rơi nhẹ theo hình vòng cung Parabol
            int curX = (int) GameUtils.lerp(atkCx, defCx, easeOutQuart(throwP));
            // Khởi điểm Y là trên đỉnh đầu (atkCy - 100), đáp xuống mặt (defCy)
            int curY = (int) GameUtils.lerp(atkCy - 100, defCy, throwP) - (int)(Math.sin(throwP * Math.PI) * 50);

            // Vệt gió (Speed lines) bám theo tảng đá
            g2.setStroke(GameUtils.getStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(powerAura);
            g2.drawLine(curX, curY, curX - (defCx > atkCx ? 80 : -80), curY - 20);

            AffineTransform oldTx = g2.getTransform();
            g2.translate(curX, curY);
            g2.rotate(throwP * Math.PI * 4); // Xoay lộn vòng tròn 2 vòng trên không

            g2.setColor(rockBase);
            g2.fill(boulder);
            g2.setStroke(GameUtils.getStroke(4f));
            g2.setColor(rockLight);
            g2.draw(boulder);

            g2.setColor(GameUtils.getColor(60, 60, 60, 255));
            g2.drawLine(-20, -10, 10, 20);
            g2.drawLine(10, 20, 30, 0);

            g2.setTransform(oldTx);
        }

        // =======================================================
        // PHASE 3: VỤ NỔ NÁT TẢNG ĐÁ VÀ CHẤN ĐỘNG (Frame 35 - 50)
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(7070);
            int alpha = (int) (255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Chấn động lõi đập nát
                int blastR = (int)(150 * easeOutQuart(hitP));
                g2.setStroke(GameUtils.getStroke(15f * (1.0f - hitP)));
                g2.setColor(GameUtils.getColor(255, 200, 50, alpha));
                g2.drawOval(defCx - blastR/2, defCy - blastR/2, blastR, blastR);

                // 2. Mảnh vỡ tảng đá văng tứ tung (Boulders Shards)
                int numShards = 12;
                for (int i = 0; i < numShards; i++) {
                    double angle = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    // Văng mạnh ra các hướng
                    int dist = (int)((60 + GameUtils.vfxRandomInt(80)) * easeOutQuart(hitP));
                    int rx = defCx + (int)(dist * Math.cos(angle));
                    int ry = defCy + (int)(dist * Math.sin(angle));

                    int size = (int)((20 + GameUtils.vfxRandomInt(25)) * (1.0f - hitP));

                    if (size > 0) {
                        AffineTransform rTx = g2.getTransform();
                        g2.translate(rx, ry);
                        g2.rotate(angle + counter * 0.5); // Các khối đá vỡ vừa văng vừa lộn nhào

                        g2.setColor(rockBase);
                        // Dùng hình tam giác/đa giác để làm mảnh vỡ
                        g2.fillPolygon(
                                new int[]{0, size, size/2, -size/2},
                                new int[]{-size, 0, size, 0},
                                4
                        );
                        g2.setStroke(GameUtils.getStroke(2f));
                        g2.setColor(rockLight);
                        g2.drawPolygon(
                                new int[]{0, size, size/2, -size/2},
                                new int[]{-size, 0, size, 0},
                                4
                        );
                        g2.setTransform(rTx);
                    }
                }

                // 3. Khói bụi mù mịt từ vụ vỡ đá
                for (int i = 0; i < 6; i++) {
                    int dustX = defCx - 50 + GameUtils.vfxRandomInt(100);
                    int dustY = defCy - 50 + GameUtils.vfxRandomInt(100);
                    int dustSize = (int)(40 * easeOutQuart(hitP));
                    g2.setColor(GameUtils.getColor(150, 140, 130, alpha / 2));
                    g2.fillOval(dustX - dustSize/2, dustY - dustSize/2, dustSize, dustSize);
                }
            }
        }
    }

    /// =======================================================
    /// -117. BIDE (CHARGE) - TRẠNG THÁI GỒNG CHỊU SÁT THƯƠNG
    /// =======================================================
    public static void drawBideCharge(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. HÀO QUANG ĐỎ BĂM CHẶT SỰ TỨC GIẬN
        float auraAlpha = (float) Math.sin((counter / (float) maxFrames) * Math.PI) * 0.8f;
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, auraAlpha));

        int auraRadius = 70 + (int)(Math.sin(counter * 0.5) * 15); // Đập thình thịch
        RadialGradientPaint aura = new RadialGradientPaint(
                new Point(atkCx, atkCy), auraRadius,
                new float[]{0.0f, 0.5f, 1.0f},
                new Color[]{
                        Color.WHITE,
                        utils.GameUtils.getColor(200, 20, 20, 200), // Đỏ máu
                        utils.GameUtils.getColor(100, 0, 0, 0)
                }
        );
        g2.setPaint(aura);
        g2.fillOval(atkCx - auraRadius, atkCy - auraRadius, auraRadius * 2, auraRadius * 2);

        // 2. HÚT NĂNG LƯỢNG NGƯỢC VÀO TRONG CƠ THỂ
        g2.setColor(utils.GameUtils.getColor(255, 100, 100));
        for (int i = 0; i < 8; i++) {
            double angle = (i * Math.PI / 4) + (counter * 0.05); // Xoay vòng
            int dist = 120 - ((counter * 4 + i * 15) % 120);     // Chạy vút từ ngoài vào tâm

            if (dist > 15) {
                int px = atkCx + (int)(Math.cos(angle) * dist);
                int py = atkCy + (int)(Math.sin(angle) * dist);
                // Vẽ hạt năng lượng
                g2.fillOval(px - 4, py - 4, 8, 8);
                g2.setColor(Color.WHITE);
                g2.fillOval(px - 2, py - 2, 4, 4);
                g2.setColor(utils.GameUtils.getColor(255, 100, 100)); // Trả lại màu đỏ cho hạt sau
            }
        }
        g2.setComposite(oldComp);
    }

    /// =======================================================
    /// 117. BIDE (ATTACK) - TRẠNG THÁI XẢ TỔNG SÁT THƯƠNG
    /// =======================================================
    public static void drawBideAttack(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. TIA LASER TRẢ THÙ CỰC MẠNH (Frame 0 -> 30)
        if (counter <= 30) {
            float beamAlpha = (float) Math.sin((counter / 30f) * Math.PI);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, beamAlpha));

            // Lõi laser rung lắc giật cục
            int jitter = (int)(Math.random() * 10 - 5);

            // Viền Laser Đỏ cam rực
            g2.setStroke(new BasicStroke(25 + jitter, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(utils.GameUtils.getColor(255, 80, 0, 180));
            g2.drawLine(atkCx, atkCy, defCx, defCy);

            // Lõi Laser Trắng chói
            g2.setStroke(new BasicStroke(10 + jitter/2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Color.WHITE);
            g2.drawLine(atkCx, atkCy, defCx, defCy);
        }

        // 2. VỤ NỔ NĂNG LƯỢNG TẠI MỤC TIÊU (Frame 15 -> 60)
        if (counter > 15) {
            int expCounter = counter - 15;
            float expAlpha = Math.max(0f, 1.0f - (expCounter / 45f));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, expAlpha));

            int expSize = expCounter * 8; // Vụ nổ phình to cực nhanh
            RadialGradientPaint explosion = new RadialGradientPaint(
                    new Point(defCx, defCy), Math.max(1, expSize),
                    new float[]{0.0f, 0.2f, 1.0f},
                    new Color[]{
                            Color.WHITE,
                            utils.GameUtils.getColor(255, 50, 50),
                            utils.GameUtils.getColor(200, 0, 0, 0)
                    }
            );
            g2.setPaint(explosion);
            g2.fillOval(defCx - expSize, defCy - expSize, expSize * 2, expSize * 2);

            // Vòng sóng xung kích (Shockwave)
            g2.setColor(utils.GameUtils.getColor(255, 100, 100));
            g2.setStroke(new BasicStroke(5));
            g2.drawOval(defCx - expSize, defCy - expSize, expSize * 2, expSize * 2);
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 121. EGG BOMB - BOM TRỨNG (HỆ NORMAL - PHYSICAL)
    /// =======================================================
    public static void drawEggBomb(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // PHASE 1: Ném quả trứng khổng lồ bay vòng cung (Frame 0 -> 30)
        if (counter <= 30) {
            float progress = counter / 30f;

            // Tính toán quỹ đạo Parabol (Bay vút lên rồi rớt xuống)
            int currentX = (int) (atkCx + (defCx - atkCx) * progress);
            int arcHeight = 100; // Độ cao vòng cung
            int currentY = (int) (atkCy + (defCy - atkCy) * progress - Math.sin(progress * Math.PI) * arcHeight);

            // Quả trứng rung lắc nhẹ khi đang bay
            int wobbleX = (int)(Math.sin(counter * 0.8) * 3);

            // 1. Vẽ bóng (Shadow) của quả trứng in dưới mặt đất
            g2.setColor(utils.GameUtils.getColor(0, 0, 0, 80));
            int shadowY = (int) (atkCy + (defCy - atkCy) * progress) + 30; // Nằm sát đất
            g2.fillOval(currentX - 10, shadowY - 5, 20, 10);

            // 2. Vẽ quả trứng thật
            Color eggShellColor = utils.GameUtils.getColor(255, 245, 225); // Trắng ngà ngà
            g2.setColor(eggShellColor);
            g2.fillOval(currentX - 15 + wobbleX, currentY - 20, 30, 40); // Hình Ovan dọc

            // 3. Highlight tạo độ cong 3D cho vỏ trứng
            g2.setColor(Color.WHITE);
            g2.fillOval(currentX - 5 + wobbleX, currentY - 15, 10, 15);

            // 4. Viền mờ cho quả trứng sắc nét
            g2.setColor(utils.GameUtils.getColor(200, 180, 150));
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(currentX - 15 + wobbleX, currentY - 20, 30, 40);
        }
        // PHASE 2: Quả trứng nổ cái BÙM! (Frame 31 -> 60)
        else {
            int localCount = counter - 30;
            float alpha = Math.max(0f, 1.0f - (localCount / 30f)); // Mờ dần
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // 1. Vụ nổ Lòng đỏ (Yolk Explosion)
            int blastSize = localCount * 6 + 20; // Phình to cực nhanh
            RadialGradientPaint yolkBlast = new RadialGradientPaint(
                    new Point(defCx, defCy), Math.max(1, blastSize),
                    new float[]{0.0f, 0.4f, 1.0f},
                    new Color[]{
                            Color.WHITE,
                            utils.GameUtils.getColor(255, 180, 20), // Vàng cam đậm lòng đỏ
                            utils.GameUtils.getColor(255, 100, 0, 0)
                    }
            );
            g2.setPaint(yolkBlast);
            g2.fillOval(defCx - blastSize, defCy - blastSize, blastSize * 2, blastSize * 2);

            // 2. Mảnh vỡ vỏ trứng văng tung tóe (Eggshells)
            g2.setColor(utils.GameUtils.getColor(255, 245, 225)); // Màu vỏ trứng
            for (int i = 0; i < 6; i++) {
                // Chia 6 mảnh văng ra 6 hướng khác nhau
                double angle = i * (Math.PI / 3) + (localCount * 0.1); // Xoay vòng vòng khi văng
                int dist = localCount * 5 + 10;

                int shellX = defCx + (int)(Math.cos(angle) * dist);
                int shellY = defCy + (int)(Math.sin(angle) * dist);

                // Vẽ mảnh vỏ hình tam giác nham nhở
                int[] px = {shellX, shellX + 8 + (i % 3), shellX - 4};
                int[] py = {shellY - 6, shellY + 4, shellY + 8 - (i % 2)};
                g2.fillPolygon(px, py, 3);

                // Viền cho mảnh vỡ sắc nét
                g2.setColor(utils.GameUtils.getColor(200, 180, 150));
                g2.drawPolygon(px, py, 3);
                g2.setColor(utils.GameUtils.getColor(255, 245, 225)); // Trả lại màu trắng cho mảnh tiếp theo
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 129. SWIFT - NGÔI SAO TỐC ĐỘ / SAO CHỔI (HỆ NORMAL - SPECIAL)
    /// =======================================================
    public static void drawSwift(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int numStars = 8; // Bắn liên thanh 8 ngôi sao
        int framesPerStar = 20; // Mỗi ngôi sao bay trong 20 frame

        for (int i = 0; i < numStars; i++) {
            int startFrame = i * 4; // Ngôi sao sau bắn trễ hơn ngôi sao trước 4 frame

            if (counter >= startFrame && counter <= startFrame + framesPerStar) {
                float p = (counter - startFrame) / (float)framesPerStar;

                // Tọa độ cong: Bay tỏa ra 2 bên rồi chụm lại chính xác vào mục tiêu
                int spread = (i % 2 == 0 ? 1 : -1) * (40 + i * 8); // Tăng độ phình đường cong phù hợp sao to
                int curX = (int) (atkCx + (defCx - atkCx) * p);
                int curY = (int) (atkCy + (defCy - atkCy) * p) + (int)(Math.sin(p * Math.PI) * spread);

                // Hiệu ứng mờ dần khi sao va chạm vào mục tiêu
                float alpha = (p > 0.8f) ? (1.0f - p) * 5f : 1.0f;
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                // 1. VẼ ĐUÔI SAO CHỔI (Tia sáng bám theo sau)
                float tailP = Math.max(0, p - 0.25f); // Đuôi dài hơn chút
                int tailX = (int) (atkCx + (defCx - atkCx) * tailP);
                int tailY = (int) (atkCy + (defCy - atkCy) * tailP) + (int)(Math.sin(tailP * Math.PI) * spread);

                g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); // Đuôi dày hơn
                g2.setColor(utils.GameUtils.getColor(255, 255, 150, (int)(150 * alpha))); // Vàng chói mờ
                g2.drawLine(curX, curY, tailX, tailY);

                // 2. VẼ NGÔI SAO 5 CÁNH (Xoay tít mù)
                java.awt.geom.AffineTransform oldAt = g2.getTransform();
                g2.translate(curX, curY);
                g2.rotate(counter * 0.4 + i); // Tốc độ xoay

                // Thuật toán vẽ Hình đa giác Ngôi Sao 5 cánh (Polygon)
                java.awt.Polygon star = new java.awt.Polygon();
                // [CẬP NHẬT KÍCH THƯỚC]: Tăng bán kính sao
                double outerR = 22; // Cũ là 14 -> Tăng lên 22
                double innerR = 10; // Cũ là 6 -> Tăng lên 10

                for (int j = 0; j < 10; j++) {
                    double r = (j % 2 == 0) ? outerR : innerR; // Bán kính ngoài và trong
                    double a = j * (Math.PI / 5);
                    star.addPoint((int)(r * Math.sin(a)), (int)(-r * Math.cos(a)));
                }

                // Viền ngoài (Trắng lóe sáng)
                g2.setColor(utils.GameUtils.getColor(255, 255, 230));
                g2.fillPolygon(star);

                // Lõi trong (Vàng Gold rực rỡ)
                java.awt.Polygon innerStar = new java.awt.Polygon();
                // [CẬP NHẬT LÕI]: Tăng bán kính lõi tỉ lệ thuận
                double coreOuterR = 14; // Cũ là 9 -> Tăng lên 14
                double coreInnerR = 6;  // Cũ là 4 -> Tăng lên 6

                for (int j = 0; j < 10; j++) {
                    double r = (j % 2 == 0) ? coreOuterR : coreInnerR;
                    double a = j * (Math.PI / 5);
                    innerStar.addPoint((int)(r * Math.sin(a)), (int)(-r * Math.cos(a)));
                }
                g2.setColor(utils.GameUtils.getColor(255, 200, 0));
                g2.fillPolygon(innerStar);

                // Khôi phục ma trận xoay
                g2.setTransform(oldAt);
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 131. SPIKE CANNON - PHÁO GAI (HỆ NORMAL - PHYSICAL)
    /// =======================================================
    public static void drawSpikeCannon(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Tính toán góc bắn từ Kẻ tấn công tới Nạn nhân
        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);

        int numSpikes = 3; // Vẽ 3 mũi gai bắn liên thanh trong 1 nhịp
        int framesPerSpike = 12; // Bắn cực nhanh (12 frame tới nơi)

        for (int i = 0; i < numSpikes; i++) {
            int startFrame = i * 4; // Mũi sau bắn trễ hơn mũi trước 4 frame

            if (counter >= startFrame && counter <= startFrame + framesPerSpike + 10) {
                float p = Math.min(1.0f, (counter - startFrame) / (float)framesPerSpike);

                // Dàn hàng ngang ra một chút để gai không bay chồng lên nhau
                int perpOffset = (i == 1) ? -25 : (i == 2) ? 25 : 0;
                double perpAngle = angle + Math.PI / 2;

                int startX = atkCx + (int)(Math.cos(perpAngle) * perpOffset);
                int startY = atkCy + (int)(Math.sin(perpAngle) * perpOffset);
                // Các mũi gai hơi chụm lại khi tới gần mục tiêu
                int targetX = defCx + (int)(Math.cos(perpAngle) * (perpOffset / 2));
                int targetY = defCy + (int)(Math.sin(perpAngle) * (perpOffset / 2));

                int curX = (int)(startX + (targetX - startX) * p);
                int curY = (int)(startY + (targetY - startY) * p);

                // PHASE 1: Mũi gai đang bay xé gió
                if (p < 1.0f) {
                    java.awt.geom.AffineTransform oldAt = g2.getTransform();
                    g2.translate(curX, curY);
                    g2.rotate(angle);

                    // Hình dáng Mũi Gai (Sharp Thorn / Missile)
                    int[] sx = {25, -15, -10, -15}; // Mũi nhọn ở (25,0), đuôi lõm
                    int[] sy = {0, -8, 0, 8};

                    // Màu xám kim loại / xương
                    g2.setColor(utils.GameUtils.getColor(210, 210, 210));
                    g2.fillPolygon(sx, sy, 4);

                    // Vệt highlight sáng loáng (Độ sắc)
                    g2.setColor(Color.WHITE);
                    int[] hx = {20, -10, -8};
                    int[] hy = {0, -4, 0};
                    g2.fillPolygon(hx, hy, 3);

                    // Viền đen/xám đậm cho gai thêm ngầu
                    g2.setColor(utils.GameUtils.getColor(80, 80, 80));
                    g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawPolygon(sx, sy, 4);

                    // Đuôi gió xé không khí (Speed lines)
                    g2.setColor(utils.GameUtils.getColor(200, 200, 200, 150));
                    g2.drawLine(-15, 0, -45, 0);
                    g2.drawLine(-12, -5, -35, -5);
                    g2.drawLine(-12, 5, -35, 5);

                    g2.setTransform(oldAt);
                }
                // PHASE 2: Mũi gai ghim trúng đích -> Nổ tia lửa hình chéo
                else {
                    int hitFrame = counter - (startFrame + framesPerSpike);
                    if (hitFrame <= 10) {
                        float hitAlpha = 1.0f - (hitFrame / 10f); // Tàn mờ dần
                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, hitAlpha));

                        java.awt.geom.AffineTransform oldAt = g2.getTransform();
                        g2.translate(targetX, targetY);
                        g2.rotate(angle + Math.random()); // Xoay random vụ nổ

                        // Tia chớp va chạm
                        g2.setColor(Color.WHITE);
                        g2.setStroke(new BasicStroke(3));
                        g2.drawLine(-20, -20, 20, 20);
                        g2.drawLine(-20, 20, 20, -20);
                        g2.drawLine(-30, 0, 30, 0);
                        g2.drawLine(0, -30, 0, 30);

                        // Tâm vụ nổ
                        g2.setColor(utils.GameUtils.getColor(255, 255, 150)); // Vàng nhạt
                        g2.fillOval(-8, -8, 16, 16);

                        g2.setTransform(oldAt);
                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f)); // Reset Alpha
                    }
                }
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 132. CONSTRICT - SIẾT CHẶT (HỆ NORMAL - PHYSICAL)
    /// =======================================================
    public static void drawConstrict(Graphics2D g2, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Hiệu ứng Fade in / Fade out
        float alpha = 1.0f;
        if (counter < 10) alpha = counter / 10f;
        if (counter > 50) alpha = Math.max(0f, 1.0f - ((counter - 50) / 10f));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // 1. TÍNH TOÁN BÁN KÍNH SIẾT (SQUEEZE RADIUS)
        int maxRadius = 100; // Bắt đầu vòng từ ngoài xa
        int minRadius = 30;  // Thít chặt vào sát người

        int currentRadiusX;
        int currentRadiusY = 15; // Bề dày của vòng quấn (Elip bẹp)

        if (counter < 20) {
            // PHASE 1: Thòng lọng thít vào (Frame 0 -> 20)
            float p = counter / 20f;
            currentRadiusX = maxRadius - (int)((maxRadius - minRadius) * p);
        } else if (counter <= 45) {
            // PHASE 2: Đang siết chặt và rung bần bật (Frame 21 -> 45)
            currentRadiusX = minRadius + (int)(Math.sin(counter * 3.0) * 4); // Rung lắc bóp nghẹt
            currentRadiusY = 15 + (int)(Math.cos(counter * 3.0) * 2);
        } else {
            // PHASE 3: Nhả ra nhanh (Frame 46 -> 60)
            float p = (counter - 45) / 15f;
            currentRadiusX = minRadius + (int)((maxRadius - minRadius) * p * 1.5f); // Bung ra to hơn ban đầu
        }

        // 2. VẼ 3 VÒNG SIẾT (TENTACLES / ENERGY BANDS)
        Color bandColor = utils.GameUtils.getColor(180, 80, 200); // Màu tím xúc tu
        Color bandHighlight = utils.GameUtils.getColor(255, 150, 255); // Hồng sáng
        Color bandShadow = utils.GameUtils.getColor(100, 20, 120); // Tím đen viền

        for (int i = 0; i < 3; i++) {
            java.awt.geom.AffineTransform oldAt = g2.getTransform();

            // Xoay mỗi vòng một góc khác nhau để tạo cảm giác quấn kín người
            g2.translate(defCx, defCy);
            g2.rotate(i * (Math.PI / 3) + (counter * 0.05)); // Xoay vòng vòng theo thời gian

            // Bóp méo nhẹ bán kính của từng vòng cho tự nhiên
            int rx = currentRadiusX + (i * 5);
            int ry = currentRadiusY;

            // Nền vòng quấn (Đậm)
            g2.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(bandShadow);
            g2.drawOval(-rx, -ry, rx * 2, ry * 2);

            // Lõi vòng quấn (Màu chính)
            g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(bandColor);
            g2.drawOval(-rx, -ry, rx * 2, ry * 2);

            // Vệt sáng highlight (Độ căng)
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(bandHighlight);
            // Chỉ vẽ highlight ở 1 nửa cung tròn để tạo 3D
            g2.drawArc(-rx, -ry, rx * 2, ry * 2, 0, 180);

            g2.setTransform(oldAt);
        }

        // 3. VỤ NỔ CHẤN ĐỘNG LÚC SIẾT CHẶT NHẤT (IMPACT FLASH)
        if (counter >= 20 && counter <= 25) {
            float flashAlpha = 1.0f - ((counter - 20) / 5f);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashAlpha));

            // Dấu ấn va chạm nhọn hoắt
            g2.setColor(Color.WHITE);
            int[] px = {defCx, defCx + 40, defCx + 15, defCx + 35, defCx, defCx - 35, defCx - 15, defCx - 40};
            int[] py = {defCy - 40, defCy - 15, defCy, defCy + 25, defCy + 15, defCy + 25, defCy, defCy - 15};
            g2.fillPolygon(px, py, 8);

            // Vòng chớp sáng
            g2.setColor(utils.GameUtils.getColor(255, 255, 200));
            g2.setStroke(new BasicStroke(4));
            g2.drawOval(defCx - 50, defCy - 50, 100, 100);
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 140. BARRAGE - NÉM TRỨNG / NÉM HẠT (HỆ NORMAL - PHYSICAL)
    /// =======================================================
    public static void drawBarrage(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int numBalls = 5; // Ném liên thanh 5 quả (tượng trưng cho 5 hits)
        int framesPerBall = 18; // Tốc độ bay của mỗi quả (18 frame tới nơi)

        for (int i = 0; i < numBalls; i++) {
            int startFrame = i * 7; // Quả sau ném trễ hơn quả trước 7 frame

            if (counter >= startFrame && counter <= startFrame + framesPerBall + 10) {
                float p = Math.min(1.0f, (counter - startFrame) / (float)framesPerBall);

                // Độ cao của đường bay vòng cung (Parabol)
                // Quả cao quả thấp đan xen nhau cho tự nhiên
                int arcHeight = 70 + (i % 2 == 0 ? 25 : -15);

                // Tọa độ bay hiện tại của quả trứng/hạt
                int curX = atkCx + (int)((defCx - atkCx) * p);
                int curY = atkCy + (int)((defCy - atkCy) * p) - (int)(Math.sin(p * Math.PI) * arcHeight);

                // Tính toán điểm rơi hơi lệch nhau một chút (để không nổ chồng chéo lên đúng 1 điểm)
                int hitOffsetX = (int)(Math.sin(i * 123) * 25);
                int hitOffsetY = (int)(Math.cos(i * 321) * 20);

                if (p < 1.0f) {
                    // PHASE 1: Quả trứng / hạt đang bay trên không

                    // Vệt bóng mờ bám theo đuôi (Motion Blur)
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
                    g2.setColor(utils.GameUtils.getColor(200, 180, 140));
                    int tailX = atkCx + (int)((defCx - atkCx) * Math.max(0, p - 0.15f));
                    int tailY = atkCy + (int)((defCy - atkCy) * Math.max(0, p - 0.15f)) - (int)(Math.sin(Math.max(0, p - 0.15f) * Math.PI) * arcHeight);
                    g2.setStroke(new BasicStroke(16, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(curX, curY, tailX, tailY);

                    // Khôi phục độ nét để vẽ quả thực
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));

                    // Vẽ quả trứng/hạt tròn vo
                    g2.setColor(utils.GameUtils.getColor(235, 215, 180)); // Màu be sáng / ngà
                    g2.fillOval(curX - 12, curY - 12, 24, 24);

                    // Viền đậm bao quanh vỏ
                    g2.setColor(utils.GameUtils.getColor(140, 110, 80));
                    g2.setStroke(new BasicStroke(2));
                    g2.drawOval(curX - 12, curY - 12, 24, 24);

                    // Điểm lóa sáng 3D trên vỏ
                    g2.setColor(Color.WHITE);
                    g2.fillOval(curX - 5, curY - 7, 7, 7);
                }
                else {
                    // PHASE 2: Đập trúng đích và nổ vỡ vụn
                    int hitFrame = counter - (startFrame + framesPerBall);
                    if (hitFrame <= 10) {
                        float hitAlpha = 1.0f - (hitFrame / 10f); // Tàn mờ dần
                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, hitAlpha));

                        // Tọa độ nổ (đã cộng thêm độ lệch Random)
                        int hx = defCx + hitOffsetX;
                        int hy = defCy + hitOffsetY;

                        // Ngôi sao nổ sắc nhọn
                        g2.setColor(utils.GameUtils.getColor(255, 180, 50)); // Cam vàng
                        int[] px = {hx, hx + 18, hx + 35, hx + 12, hx + 8, hx - 18, hx - 30, hx - 12};
                        int[] py = {hy - 35, hy - 12, hy, hy + 18, hy + 35, hy + 12, hy, hy - 18};
                        g2.fillPolygon(px, py, 8);

                        // Lõi vụ nổ trắng chói
                        g2.setColor(Color.WHITE);
                        g2.fillOval(hx - 15, hy - 15, 30, 30);
                    }
                }
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 146: DIZZY PUNCH (CÚ ĐẤM QUAY CUỒNG)
    /// =======================================================
    public static void drawDizzyPunch(Graphics2D g2, int startX, int startY, int targetX, int targetY, int counter) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int MAX_FRAMES = 70;
        if (counter >= MAX_FRAMES) return; // Kết thúc hiệu ứng

        // Đẩy mục tiêu lên cao một chút (Vùng đỉnh đầu) để lát vẽ Sao cho đẹp
        int headY = targetY - 30;

        // =======================================================
        // GIAI ĐOẠN 1 (Counter 0 -> 25): NẮM ĐẤM BAY LẢO ĐẢO
        // =======================================================
        if (counter <= 25) {
            float progress = (float) counter / 25f; // Chạy từ 0.0 đến 1.0

            // Lượn sóng (Sine wave) để tạo cảm giác lảo đảo say rượu
            // Nhân với biên độ (Amplitude) thu hẹp dần khi gần tới đích
            float amplitude = 50f * (1f - progress);
            float waveOffset = (float) Math.sin(progress * Math.PI * 4) * amplitude;

            // Tính tọa độ nắm đấm hiện tại
            int currentX = (int) GameUtils.lerp(startX, targetX, progress);
            int currentY = (int) GameUtils.lerp(startY, headY, progress) + (int) waveOffset;

            // Vẽ "Vệt gió" (Motion blur) mờ mờ chạy theo sau
            g2.setColor(GameUtils.getColor(200, 200, 200, 100));
            g2.fillOval(currentX - 10, currentY - 10, 20, 20);

            // Vẽ Nắm đấm chính (Trắng/Xám nhạt)
            g2.setColor(Color.WHITE);
            g2.fillOval(currentX - 15, currentY - 15, 30, 30);
            g2.setColor(GameUtils.getColor(150, 150, 150));
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval(currentX - 15, currentY - 15, 30, 30);
        }

        // =======================================================
        // GIAI ĐOẠN 2 (Counter 25 -> 30): CHỚP SÁNG VA CHẠM (IMPACT)
        // =======================================================
        if (counter >= 25 && counter <= 30) {
            float flashScale = 1f - ((counter - 25) / 5f); // Thu nhỏ dần về 0
            int flashSize = (int) (80 * flashScale);

            // Nổ một vòng tròn màu vàng chói
            g2.setColor(GameUtils.getColor(255, 255, 200, (int)(255 * flashScale)));
            g2.fillOval(targetX - flashSize / 2, headY - flashSize / 2, flashSize, flashSize);
        }

        // =======================================================
        // GIAI ĐOẠN 3 (Counter 25 -> 70): SAO BAY TRÊN ĐẦU (DIZZY)
        // =======================================================
        if (counter > 25) {
            int dizzyFrames = counter - 25;
            float alphaProgress = 1f;

            // Fade out mờ dần ở 10 frame cuối cùng
            if (dizzyFrames > 35) {
                alphaProgress = 1f - ((dizzyFrames - 35) / 10f);
            }
            if (alphaProgress < 0) alphaProgress = 0;

            // Tính góc xoay tổng của cả cụm 3 ngôi sao (quay mòng mòng)
            double rotationSpeed = 0.15;
            double baseAngle = dizzyFrames * rotationSpeed;
            int orbitRadius = 40; // Bán kính vòng quay quanh đầu

            g2.setColor(GameUtils.getColor(255, 215, 0, (int) (255 * alphaProgress))); // Màu Vàng Gold

            // Vẽ 3 ngôi sao chênh nhau 120 độ (2 * PI / 3)
            for (int i = 0; i < 3; i++) {
                double angle = baseAngle + (i * (2 * Math.PI / 3));

                // Hiệu ứng Orbit Elip (Ép dẹp trục Y để trông giống đang xoay trong không gian 3D)
                int starX = targetX + (int) (Math.cos(angle) * orbitRadius);
                int starY = headY + (int) (Math.sin(angle) * (orbitRadius / 2)) - 20;

                drawStarShape(g2, starX, starY, 8); // Kích thước sao = 8px
            }
        }
    }

    /// =======================================================
    /// 161: TRI ATTACK (TAM HIỆP KÍCH - LỬA, BĂNG, SÉT)
    /// =======================================================
    public static void drawTriAttack(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int MAX_FRAMES = 85;
        if (counter > MAX_FRAMES) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Định nghĩa 3 màu cốt lõi của nguyên tố
        Color fireColor = GameUtils.getColor(255, 60, 20);   // Đỏ rực
        Color iceColor = GameUtils.getColor(50, 220, 255);   // Lục lam băng giá
        Color elecColor = GameUtils.getColor(255, 220, 0);   // Vàng chói

        // Tọa độ trung tâm của khối năng lượng
        int cX = atkCx;
        int cY = atkCy;
        int orbitRadius = 0;

        // =======================================================
        // GIAI ĐOẠN 1 & 2: TÍCH TỤ VÀ BAY ĐẾN MỤC TIÊU (Counter 0 -> 45)
        // =======================================================
        if (counter < 45) {
            // Tích tụ và mở rộng vòng quay ở 20 frame đầu
            if (counter < 20) {
                float p = counter / 20f;
                orbitRadius = (int)(45 * Math.sin(p * Math.PI / 2)); // Nở ra mượt mà
            }
            // Phóng đi ở 25 frame tiếp theo
            else {
                float p = (counter - 20) / 25f;
                orbitRadius = 45;
                cX = (int) GameUtils.lerp(atkCx, defCx, p);
                cY = (int) GameUtils.lerp(atkCy, defCy, p);
            }

            // Vẽ 3 quả cầu nguyên tố quay mòng mòng (Kèm dư ảnh đuôi sao chổi)
            double baseAngle = counter * 0.3; // Tốc độ xoay

            for (int i = 0; i < 3; i++) {
                double angleOffset = i * (Math.PI * 2 / 3); // Lệch nhau 120 độ
                Color orbColor = (i == 0) ? fireColor : (i == 1) ? iceColor : elecColor;

                // Vẽ 4 bóng mờ (Trail) nối đuôi nhau bằng cách lùi thời gian
                for (int trail = 3; trail >= 0; trail--) {
                    double trailAngle = baseAngle - (trail * 0.15) + angleOffset;
                    int orbX = cX + (int)(Math.cos(trailAngle) * orbitRadius);
                    int orbY = cY + (int)(Math.sin(trailAngle) * orbitRadius);

                    int size = 16 - (trail * 3); // Bóng đi sau thì nhỏ hơn
                    int alpha = 255 - (trail * 60);

                    g2.setColor(GameUtils.getColor(orbColor.getRed(), orbColor.getGreen(), orbColor.getBlue(), alpha));
                    g2.fillOval(orbX - size/2, orbY - size/2, size, size);

                    // Lõi trắng cho quả cầu thật (trail = 0)
                    if (trail == 0) {
                        g2.setColor(Color.WHITE);
                        g2.fillOval(orbX - size/4, orbY - size/4, size/2, size/2);
                    }
                }
            }

            // Vẽ liên kết năng lượng (Tia chớp nối 3 quả cầu)
            if (counter > 10) {
                g2.setColor(GameUtils.getColor(255, 255, 255, 100));
                g2.setStroke(GameUtils.getStroke(2f));

                int x1 = cX + (int)(Math.cos(baseAngle) * orbitRadius);
                int y1 = cY + (int)(Math.sin(baseAngle) * orbitRadius);
                int x2 = cX + (int)(Math.cos(baseAngle + Math.PI*2/3) * orbitRadius);
                int y2 = cY + (int)(Math.sin(baseAngle + Math.PI*2/3) * orbitRadius);
                int x3 = cX + (int)(Math.cos(baseAngle + Math.PI*4/3) * orbitRadius);
                int y3 = cY + (int)(Math.sin(baseAngle + Math.PI*4/3) * orbitRadius);

                g2.drawLine(x1, y1, x2, y2);
                g2.drawLine(x2, y2, x3, y3);
                g2.drawLine(x3, y3, x1, y1);
            }
        }

        // =======================================================
        // GIAI ĐOẠN 3: VỤ NỔ TAM TÀI TẠI MỤC TIÊU (Counter 45 -> 85)
        // =======================================================
        if (counter >= 45) {
            int impactLife = counter - 45;
            float p = impactLife / 40f; // 0.0 -> 1.0
            float alpha = 1f - p;
            if (alpha < 0) alpha = 0;

            // 1. Chớp sáng pha trộn 3 màu
            if (impactLife < 10) {
                float fP = impactLife / 10f;
                int burstSize = (int)(150 * Math.sin(fP * Math.PI));
                g2.setColor(GameUtils.getColor(255, 255, 255, (int)(200 * (1f - fP))));
                g2.fillOval(defCx - burstSize/2, defCy - burstSize/2, burstSize, burstSize);
            }

            // 2. VỤ NỔ LỬA (Vòng khói nở to và bốc lên)
            int fireRadius = (int)(100 * Math.sqrt(p));
            g2.setStroke(GameUtils.getStroke(8f * alpha, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(255, 60, 20, (int)(200 * alpha)));
            g2.drawOval(defCx - fireRadius/2, defCy - 10 - fireRadius/2 - (int)(p * 30), fireRadius, fireRadius);

            // 3. VỤ NỔ BĂNG (Các mảnh vỡ thủy tinh hình vuông xoay)
            g2.setColor(GameUtils.getColor(50, 220, 255, (int)(255 * alpha)));
            for (int j = 0; j < 5; j++) {
                double shardAngle = j * (Math.PI * 2 / 5) + (impactLife * 0.05);
                int dist = (int)(20 + p * 70);
                int shardX = defCx + (int)(Math.cos(shardAngle) * dist);
                int shardY = defCy + (int)(Math.sin(shardAngle) * dist);

                g2.translate(shardX, shardY);
                g2.rotate(shardAngle + impactLife * 0.2); // Vừa văng vừa xoay
                g2.fillRect(-8, -8, 16, 16); // Mảnh vỡ vuông
                g2.rotate(-(shardAngle + impactLife * 0.2));
                g2.translate(-shardX, -shardY);
            }

            // 4. VỤ NỔ SÉT (Các tia chớp giật ziczac ra ngoài)
            g2.setColor(GameUtils.getColor(255, 220, 0, (int)(255 * alpha)));
            g2.setStroke(GameUtils.getStroke(4f * alpha, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
            for (int k = 0; k < 4; k++) {
                double zapAngle = k * (Math.PI / 2) + Math.PI/4; // Bắn ra 4 góc chéo
                int startZap = (int)(20 * p);
                int midZap = (int)(50 * p);
                int endZap = (int)(90 * p);

                // Điểm bắt đầu
                int zx1 = defCx + (int)(Math.cos(zapAngle) * startZap);
                int zy1 = defCy + (int)(Math.sin(zapAngle) * startZap);
                // Điểm giữa (Bẻ gập một chút tạo hình tia sét)
                int zx2 = defCx + (int)(Math.cos(zapAngle + 0.3) * midZap);
                int zy2 = defCy + (int)(Math.sin(zapAngle + 0.3) * midZap);
                // Điểm ngọn
                int zx3 = defCx + (int)(Math.cos(zapAngle) * endZap);
                int zy3 = defCy + (int)(Math.sin(zapAngle) * endZap);

                g2.drawLine(zx1, zy1, zx2, zy2);
                g2.drawLine(zx2, zy2, zx3, zy3);
            }
        }
    }

    // =======================================================
    // HÀM VFX ĐỘC LẬP CHO CHIÊU STRUGGLE (165)
    // =======================================================
    public static void drawStruggleVFX(Graphics2D g2, Rectangle attackerRect, Rectangle defenderRect, int counter) {
        int ax = attackerRect.x + attackerRect.width / 2;
        int ay = attackerRect.y + attackerRect.height / 2;
        int dx = defenderRect.x + defenderRect.width / 2;
        int dy = defenderRect.y + defenderRect.height / 2;

        // GIAI ĐOẠN 1 (Frame 0-25): Tuyệt vọng & Cào cấu (Bọc sương xám quanh attacker)
        if (counter < 25) {
            float progress = counter / 25f;
            int radius = (int) (60 + Math.sin(counter * 1.5) * 10); // Hơi thở dồn dập

            // Vẽ sương xám tuyệt vọng mờ dần
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f - progress));
            g2.setColor(GameUtils.getColor(150, 150, 150));
            g2.fillOval(ax - radius / 2, ay - radius / 2, radius, radius);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }
        // GIAI ĐOẠN 2 (Frame 25-55): Đánh trúng đích (Vết cào chớp nhoáng x2)
        else if (counter < 55) {
            int t = counter - 25;

            g2.setStroke(new BasicStroke(4));
            // Cào nhát 1
            if (t < 15) {
                int lineLen = t * 8;
                g2.setColor(Color.WHITE);
                g2.drawLine(dx - 40, dy - 40, dx - 40 + lineLen, dy - 40 + lineLen);
            }
            // Cào nhát 2 (Chéo lại)
            if (t >= 10 && t < 25) {
                int lineLen = (t - 10) * 8;
                g2.setColor(GameUtils.getColor(200, 200, 200));
                g2.drawLine(dx + 40, dy - 40, dx + 40 - lineLen, dy - 40 + lineLen);
            }

            // Hạt bụi văng tung tóe từ người Defender
            for (int i = 0; i < 6; i++) {
                int px = dx + (int) (Math.cos(t * 0.4 + i) * t * 3);
                int py = dy + (int) (Math.sin(t * 0.4 + i) * t * 3);
                int alpha = Math.max(0, 255 - t * 8);
                g2.setColor(GameUtils.getColor(255, 255, 200, alpha));
                g2.fillOval(px, py, 6, 6);
            }
        }
        // GIAI ĐOẠN 3 (Frame 55-90): Phản phệ (Recoil bùng nổ đỏ trên người Attacker)
        else if (counter < 90) {
            int t = counter - 55;
            int maxR = 120;
            int radius = t * 6;

            if (radius < maxR) {
                float alpha = Math.max(0f, 1.0f - (float)radius / maxR);

                // Sóng xung kích ĐỎ bóp nghẹt kẻ ra đòn
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                g2.setColor(GameUtils.getColor(255, 50, 50));
                g2.fillOval(ax - radius / 2, ay - radius / 2, radius, radius);

                g2.setStroke(new BasicStroke(3));
                g2.setColor(Color.RED);
                g2.drawOval(ax - radius / 2 - 10, ay - radius / 2 - 10, radius + 20, radius + 20);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));

                // Tia điện đỏ gắt nổ xẹt xẹt trên người
                if (t % 4 == 0) {
                    int sparkX = ax + (int)(Math.random() * 60 - 30);
                    int sparkY = ay + (int)(Math.random() * 60 - 30);
                    g2.setColor(Color.RED);
                    g2.drawLine(ax, ay, sparkX, sparkY);
                }
            }
        }
    }

    /// =======================================================
    /// HÀM VFX ĐỘC LẬP CHO CHIÊU FLAIL (175)
    /// =======================================================
    public static void drawFlail(Graphics2D g2, int ax, int ay, int dx, int dy, int counter) {
        Composite oldComp = g2.getComposite();

        // GIAI ĐOẠN 1 (Frame 0-20): Gồng mình, tia năng lượng giật điên cuồng
        if (counter < 20) {
            float progress = Math.max(0f, Math.min(1f, counter / 20f));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, progress));
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Tia chớp giật quanh người (Dùng vfxRandom để khóa seed chống giật hình)
            for (int i = 0; i < 6; i++) {
                int rx = ax + utils.GameUtils.vfxRandomInt(80) - 40;
                int ry = ay + utils.GameUtils.vfxRandomInt(80) - 40;

                g2.setColor(utils.GameUtils.vfxRandomInt(2) == 0 ? Color.WHITE : utils.GameUtils.getColor(255, 50, 50));
                g2.drawLine(ax, ay, rx, ry);
            }
        }
        // GIAI ĐOẠN 2 (Frame 20-40): Lao vào quẫy đạp loạn xạ
        else if (counter < 40) {
            int t = counter - 20;
            g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Vẽ 4-5 nhát đập không theo quy luật tại vị trí địch
            for(int i = 0; i < 5; i++) {
                int rx = dx + utils.GameUtils.vfxRandomInt(60) - 30;
                int ry = dy + utils.GameUtils.vfxRandomInt(60) - 30;
                int length = 30 + utils.GameUtils.vfxRandomInt(30); // Độ dài vết cào
                double angle = utils.GameUtils.vfxRandomDouble() * Math.PI * 2;

                int x1 = rx - (int)(Math.cos(angle) * length);
                int y1 = ry - (int)(Math.sin(angle) * length);
                int x2 = rx + (int)(Math.cos(angle) * length);
                int y2 = ry + (int)(Math.sin(angle) * length);

                g2.setColor(utils.GameUtils.vfxRandomInt(2) == 0 ? Color.WHITE : utils.GameUtils.getColor(255, 80, 80));
                g2.drawLine(x1, y1, x2, y2);
            }

            // Chớp trắng lóe lên liên tục thể hiện uy lực
            if (t % 4 < 2) {
                g2.setColor(Color.WHITE);
                g2.fillOval(dx - 30, dy - 30, 60, 60);
            }
        }
        // GIAI ĐOẠN 3 (Frame 40-60): Vụ nổ chấn động lởm chởm
        else if (counter <= 60) {
            int t = counter - 40;
            float fade = Math.max(0f, Math.min(1f, 1.0f - (t / 20f))); // Chốt chặn Alpha an toàn
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fade));

            // Vẽ hình ngôi sao gai góc (Jagged Burst)
            g2.setColor(utils.GameUtils.getColor(255, 50, 50));
            int[] px = new int[16];
            int[] py = new int[16];
            int outerR = 70 + t * 2;
            int innerR = 30 + t;

            for(int i = 0; i < 16; i++) {
                double angle = Math.toRadians(i * 22.5 + (t * 5)); // Xoay nhẹ
                int r = (i % 2 == 0) ? outerR : innerR; // Đỉnh thò ra thụt vào
                px[i] = dx + (int)(Math.cos(angle) * r);
                py[i] = dy + (int)(Math.sin(angle) * r);
            }
            g2.fillPolygon(px, py, 16);

            // Lõi trắng bên trong
            g2.setColor(Color.WHITE);
            g2.fillOval(dx - innerR/2, dy - innerR/2, innerR, innerR);
        }

        g2.setComposite(oldComp);
    }





}
