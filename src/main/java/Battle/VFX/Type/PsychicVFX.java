package Battle.VFX.Type;

import Pokemon.Pokemon;
import utils.GameUtils;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

import static Battle.VFX.VFXHelper.*;

public class PsychicVFX {
    /// =======================================================
    /// CHIÊU CONFUSION (ID 93) - NIỆM LỰC THÔI MIÊN
    /// =======================================================
    public static void drawConfusion(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        // Tổng thời gian 55 frame
        int duration = 55;
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        // Bật Khử răng cưa tối đa cho mượt
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        AffineTransform oldAt = g2.getTransform();
        g2.translate(defCx, defCy); // Vẽ tại tâm mục tiêu

        java.util.Random rand = new java.util.Random(93); // Seed cố định theo ID chiêu

        // =========================================================
        // === PHẦN MỚI: ĐÁM MÂY BỤI TÂM LINH (PSYCHIC DUST CLOUDS) ===
        // (Hiện ra ban đầu làm nền và tồn tại về cuối đòn)
        // =========================================================
        if (counter > 5 && counter < 50) {
            float dustAge = counter - 5;
            float dustAlpha;
            if (dustAge < 20) dustAlpha = dustAge / 20f; // Fade in mượt
            else if (dustAge > 35) dustAlpha = 1.0f - (dustAge - 35) / 10f; // Fade out
            else dustAlpha = 1.0f; // Solid middle

            dustAlpha *= 0.5f; // Giữ độ trong suốt vừa phải để làm nền
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, dustAlpha));

            for (int i = 0; i < 15; i++) {
                // Màu sắc phức tạp: từ Tím đậm -> Hồng chói -> Xanh mờ
                Color[] dustColors = {
                        GameUtils.getColor(100, 0, 150, 150), // Deep Purple
                        GameUtils.getColor(150, 50, 200, 120), // Magenta
                        GameUtils.getColor(50, 0, 100, 100)   // Dark Purple edge
                };
                g2.setColor(dustColors[i % dustColors.length]);

                // Kích thước và tọa độ ngẫu nhiên
                int size = 30 + rand.nextInt(40);
                // Bụi lướt nhẹ ra ngoài và xoay
                int dist = 10 + (int)(dustAge * 1.5f + rand.nextInt(15));
                double angle = Math.toRadians(rand.nextInt(360) + dustAge * 5); // Có xoay nhẹ

                int px = (int)(Math.cos(angle) * dist) - size/2;
                int py = (int)(Math.sin(angle) * dist) - size/2;

                g2.fillOval(px, py, size, size);

                // Thêm đốm bụi sao lấp lánh (Particle)
                if (rand.nextInt(100) < 30) {
                    g2.setColor(Color.WHITE);
                    g2.fillOval(px + size/2 - 2, py + size/2 - 2, 4, 4);
                }
            }
        }

        // Trả composite về chuẩn để các phần sau hiện rõ nét
        g2.setComposite(oldComposite);

        // =========================================================
        // PHẦN 1: ĐƯỜNG CONG TÂM LINH (WARP LINES) - BÓP MÉO KHÔNG GIAN
        // (Diễn ra xuyên suốt, counter 0 -> 40)
        // =========================================================
        if (counter < 40) {
            float warpAlpha = 1.0f - counter / 40f;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, warpAlpha * 0.7f));

            int numLines = 6;
            // Dùng ID chiêu làm seed random để các đường giống nhau
            rand = new java.util.Random(93); // Reset seed cho phần này

            for (int i = 0; i < numLines; i++) {
                double baseAngle = Math.toRadians(i * (360.0 / numLines) + counter * 3);

                // Chiều dài vệt bóp méo (nở ra)
                int length = 40 + counter * 2;
                int thickness = 6 + rand.nextInt(8);

                // Tính tọa độ cong
                int x1 = (int)(Math.cos(baseAngle) * length);
                int y1 = (int)(Math.sin(baseAngle) * length);

                // Góc vuông để tạo độ cong xéo
                double perpAngle = baseAngle + Math.PI / 2;
                int ox = x1 + (int)(Math.cos(perpAngle) * thickness);
                int oy = y1 + (int)(Math.sin(perpAngle) * thickness);

                // Lớp 1: Hào quang tím đậm bao quanh
                g2.setColor(GameUtils.getColor(150, 0, 200, 100));
                g2.setStroke(new BasicStroke(thickness + 4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x1, y1, ox, oy);

                // Lớp 2: Lõi tím neon chói
                g2.setColor(getPsychicColor(1.0f));
                g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x1, y1, ox, oy);

                // Lớp 3: Tâm trắng chói
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2));
                g2.drawLine(x1, y1, ox, oy);
            }
        }

        // =========================================================
        // PHẦN 2: XOÁY THÔI MIÊN GALAXY (MESMERIZING SWIRL)
        // (Nở ra rực rỡ ở giữa đòn, frame 10 -> 45)
        // =========================================================
        if (counter > 10 && counter < 45) {
            int swirlAge = counter - 10;
            float swirlAlpha = 1.0f;
            if (swirlAge > 25) {
                swirlAlpha = Math.max(0, 1.0f - (swirlAge - 25) / 10f);
            }
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, swirlAlpha));

            // Quay xoáy nhanh và co giãn
            g2.rotate(Math.toRadians(swirlAge * 20));

            // Vẽ 3 tầng xoáy Elip lồng nhau (Neon)
            for (int i = 0; i < 3; i++) {
                // Elip nở ra rồi thu nhỏ lại
                float sizeMult = (float)Math.abs(Math.sin(swirlAge * 0.15f + i * 0.5f));
                int ew = (int)((140 - i * 30) * sizeMult);
                int eh = (int)((60 + i * 20) * sizeMult);

                // Màu neon xen kẽ chói mắt
                if (i % 2 == 0) g2.setColor(GameUtils.getColor(255, 100, 255, 180)); // Hồng chói
                else g2.setColor(GameUtils.getColor(100, 200, 255, 200)); // Xanh Neon chói

                g2.setStroke(new BasicStroke(5 + i));
                g2.draw(new Ellipse2D.Double(-ew / 2, -eh / 2, ew, eh));
            }
        }

        // =========================================================
        // PHẦN 3: "CON MẮT THỨ BA" & FLASH SÁNG TÂM (PEAK EFFECT)
        // (Chớp chói khi đòn mạnh nhất, frame 15 -> 30)
        // =========================================================
        if (counter > 15 && counter < 30) {
            int peekAge = counter - 15;
            float pulse = (float)Math.abs(Math.sin(peekAge * 0.4f));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f - peekAge / 15f));

            // flash trắng tâm
            g2.setColor(Color.WHITE);
            g2.fillOval(-30, -30, 60, 60);

            // Vẽ biểu tượng "Con mắt" tâm linh (Vàng chói)
            g2.setColor(GameUtils.getColor(255, 255, 100, (int)(180 + 75 * pulse)));
            Path2D.Double eye = new Path2D.Double();
            eye.moveTo(0, -25); // Đỉnh trên
            eye.curveTo(30, -25, 30, 25, 0, 25); // Phải
            eye.curveTo(-30, 25, -30, -25, 0, -25); // Trái
            eye.closePath();
            g2.fill(eye);

            // Đồng tử
            g2.setColor(Color.WHITE);
            g2.fillOval(-8, -8, 16, 16);
            g2.setColor(Color.BLACK);
            g2.fillOval(-4, -4, 8, 8);
        }

        // =========================================================
        // PHẦN 4: VÒNG TRÒN LÚ LẪN (CONFUSION RINGS)
        // (Tồn tại về cuối, quay quanh đầu)
        // =========================================================
        if (counter > 35) {
            g2.setTransform(oldAt); // Khôi phục tọa độ thẳng để vẽ vòng quanh đầu
            // Giả lập tọa độ đầu đối thủ (nhích lên 50px từ tâm)
            int headX = defCx;
            int headY = defCy - 50;

            float endAlpha = 1.0f - (counter - 35) / 20f;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0, endAlpha)));

            // Vẽ 3 vòng tròn vàng nhỏ quay quanh đầu
            rand = new java.util.Random(93); // Reset seed cho phần này
            for (int i = 0; i < 3; i++) {
                g2.setColor(GameUtils.getColor(255, 255, 0)); // Vàng chói
                int r = 10 + rand.nextInt(10); // Kích thước vòng

                // Quay theo góc ngẫu nhiên quanh đầu
                double angle = Math.toRadians((counter - 35) * 15 + i * 120);
                int rx = headX + (int)(Math.cos(angle) * 30) - r/2;
                int ry = headY + (int)(Math.sin(angle) * 15) - r/2; // Elip dẹt

                g2.fillOval(rx, ry, r, r);
                g2.setColor(Color.WHITE); // Viền trắng chói
                g2.drawOval(rx, ry, r, r);
            }
        }

        g2.setTransform(oldAt);
        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// PSYBEAM (60) - TIA SÁNG MA QUÁI / THÔI MIÊN
    /// =======================================================
    public static void drawPsybeam(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        float alpha = (counter < 45) ? 1.0f : Math.max(0f, (60 - counter) / 15f);
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Tính góc bắn và khoảng cách
        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);
        int distance = (int) Math.hypot(defCx - atkCx, defCy - atkCy);

        // 1. TỤ LỰC MA QUÁI (0 -> 20 frame)
        if (counter < 20) {
            // Quầng sáng to nhỏ nhịp nhàng
            int radius = 10 + (int)(Math.sin(counter * 0.5) * 20);

            g2.setColor(GameUtils.getColor(255, 100, 200, 180)); // Hồng tím
            g2.fillOval(atkCx - radius, atkCy - radius, radius * 2, radius * 2);

            g2.setStroke(new BasicStroke(3));
            g2.setColor(GameUtils.getColor(100, 255, 255, 150)); // Viền vòng tròn Xanh Cyan
            g2.drawOval(atkCx - radius - 15, atkCy - radius - 15, (radius + 15) * 2, (radius + 15) * 2);
        }

        // 2. PHÓNG TIA SÁNG ẢO GIÁC (10 -> 50 frame)
        if (counter >= 10 && counter <= 50) {
            java.awt.geom.AffineTransform oldTx = g2.getTransform();

            // Dời gốc tọa độ về người đánh và xoay chĩa thẳng vào mục tiêu
            g2.translate(atkCx, atkCy);
            g2.rotate(angle);

            int currentDist = Math.min(distance, (counter - 10) * 45); // Tốc độ xẹt qua nhanh

            // --- Lõi tia sáng (Chớp nháy to nhỏ) ---
            float thickness = 8 + (float)Math.sin(counter * 0.4) * 4;
            g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(200, 50, 255, 220)); // Tím gắt
            g2.drawLine(0, 0, currentDist, 0);

            // Lõi siêu sáng trắng ở giữa
            g2.setStroke(new BasicStroke(3));
            g2.setColor(Color.WHITE);
            g2.drawLine(0, 0, currentDist, 0);

            // --- Vòng xoắn ma thuật (Sine Waves DNA) ---
            for (int i = 0; i < currentDist; i += 12) { // Rải các hạt dọc theo chiều dài tia sáng
                // Sóng 1: Hạt màu Hồng ngoằn ngoèo lên xuống
                int waveY1 = (int)(Math.sin((i * 0.05) - (counter * 0.3)) * 25);
                g2.setColor(GameUtils.getColor(255, 50, 180, 200));
                g2.fillOval(i - 4, waveY1 - 4, 8, 8);

                // Sóng 2: Hạt màu Cyan ngoằn ngoèo NGƯỢC LẠI (Tạo hình xoắn ốc DNA)
                int waveY2 = (int)(Math.sin((i * 0.05) - (counter * 0.3) + Math.PI) * 25);
                g2.setColor(GameUtils.getColor(50, 255, 255, 200));
                g2.fillOval(i - 4, waveY2 - 4, 8, 8);
            }

            g2.setTransform(oldTx);
        }

        // 3. VỤ NỔ RỐI LOẠN TÂM TRÍ KHI VA CHẠM (15 -> 60)
        if (counter >= 15) {
            int impactTime = counter - 15;

            // Các vòng thôi miên (Hypnotic rings) lan tỏa ra từ người nạn nhân
            int ringRadius = impactTime * 6;
            if (ringRadius < 180) {
                g2.setStroke(new BasicStroke(5));

                // Vòng ngoài màu Tím
                g2.setColor(GameUtils.getColor(200, 0, 255, Math.max(0, 200 - impactTime * 4)));
                g2.drawOval(defCx - ringRadius, defCy - ringRadius, ringRadius * 2, ringRadius * 2);

                // Vòng trong màu Cyan
                g2.setColor(GameUtils.getColor(0, 255, 255, Math.max(0, 200 - impactTime * 4)));
                g2.drawOval(defCx - ringRadius/2, defCy - ringRadius/2, ringRadius, ringRadius);
            }

            // Bóng bóng ảo giác văng tung tóe và lượn lờ (Không rớt xuống đất)
            for(int i = 0; i < 8; i++) {
                double a = (i * Math.PI / 4) + (impactTime * 0.05); // Xoay vòng tròn
                int r = 10 + impactTime * 4;

                int px = defCx + (int)(Math.cos(a) * r);
                int py = defCy + (int)(Math.sin(a) * r);

                // Lắc lư zic zac (Hiệu ứng bong bóng xà phòng)
                px += (int)(Math.sin(impactTime * 0.2 + i) * 10);

                int size = 15 - (impactTime / 4);
                if (size > 0) {
                    g2.setColor(i % 2 == 0 ? GameUtils.getColor(255, 50, 200, 180) : GameUtils.getColor(50, 255, 255, 180));
                    g2.fillOval(px - size/2, py - size/2, size, size);
                }
            }
        }

        g2.setComposite(oldComp);
    }

    /// =======================================================
    /// AGILITY (97) - TỐC HÀNH (TĂNG MẠNH TỐC ĐỘ)
    /// =======================================================
    public static void drawAgility(Graphics2D g2, int cx, int cy, int counter) {
        // Chiêu buff kéo dài khoảng 60 frame, mờ dần ở 15 frame cuối
        float alpha = (counter < 45) ? 1.0f : Math.max(0f, (60 - counter) / 15f);
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // 1. GIAI ĐOẠN 1 (0 -> 20): SONIC BOOM (Phá vỡ rào cản âm thanh)
        // Một vòng elip dẹt nổ ngang ra xung quanh Pokémon
        if (counter < 20) {
            int radiusX = counter * 12; // Lan ngang cực nhanh
            int radiusY = counter * 3;  // Lan dọc chậm hơn (Tạo hình đĩa bay)

            float thick = Math.max(1f, 5f - counter / 4f);
            g2.setStroke(new BasicStroke(thick, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Màu xanh lơ (Cyan/White) của không khí bị nén
            g2.setColor(GameUtils.getColor(150, 255, 255, Math.max(0, 200 - counter * 10)));
            g2.drawOval(cx - radiusX, cy - radiusY + 20, radiusX * 2, radiusY * 2);

            // Thêm 1 vòng nhỏ chạy theo sau
            if (counter > 5) {
                int rX2 = (counter - 5) * 12;
                int rY2 = (counter - 5) * 3;
                g2.drawOval(cx - rX2, cy - rY2 + 20, rX2 * 2, rY2 * 2);
            }
        }

        // 2. GIAI ĐOẠN 2 (5 -> 50): SPEED LINES (Vạch tốc độ Anime)
        if (counter >= 5 && counter <= 50) {
            g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Rải 15 vạch xé gió bay ngang qua người Pokémon
            for (int i = 0; i < 15; i++) {
                // Tốc độ bay cực gắt (từ trái qua phải hoặc ngược lại tùy sếp)
                int speed = 35 + (i % 5) * 10;
                int lineLen = 30 + (i % 4) * 15; // Độ dài vạch gió

                // Thuật toán bọc vòng Modulo: Khi vạch chạy quá 300px, nó sẽ tự lặp lại từ đầu
                int startX = cx + 150 - ((counter * speed + i * 50) % 300);

                // Rải ngẫu nhiên độ cao (Y) của các vạch bao quanh người
                int yOffset = (i % 2 == 0 ? 1 : -1) * ((i * 17) % 60);

                g2.setColor(GameUtils.getColor(200, 255, 255, 180 - (i * 5)));
                g2.drawLine(startX, cy + yOffset, startX + lineLen, cy + yOffset);
            }
        }

        // 3. GIAI ĐOẠN 3 (20 -> 60): MŨI TÊN GIA TỐC BAY NGƯỢC LÊN TRỜI (+2 Speed)
        if (counter >= 20) {
            int auraTime = counter - 20;

            for (int i = 0; i < 6; i++) {
                // Dàn đều các mũi tên sáng sang 2 bên
                int px = cx - 40 + (i * 16);

                // Mũi tên bay ngược lên trên với gia tốc tăng dần
                int py = cy + 50 - (auraTime * (6 + i % 3));

                // Chỉ vẽ khi mũi tên chưa bay khuất dạng
                if (py > cy - 80) {
                    g2.setColor(GameUtils.getColor(255, 255, 255, Math.max(0, 200 - auraTime * 6)));

                    // Vẽ Path2D dạng mũi tên đi lên (Gợi nhớ hiệu ứng Stat sharply rose)
                    java.awt.geom.Path2D arrow = new java.awt.geom.Path2D.Double();
                    arrow.moveTo(px, py - 12);     // Đỉnh mũi tên
                    arrow.lineTo(px + 6, py);      // Góc phải
                    arrow.lineTo(px + 2, py);      // Lõm phải
                    arrow.lineTo(px + 2, py + 10); // Đuôi phải
                    arrow.lineTo(px - 2, py + 10); // Đuôi trái
                    arrow.lineTo(px - 2, py);      // Lõm trái
                    arrow.lineTo(px - 6, py);      // Góc trái
                    arrow.closePath();

                    g2.fill(arrow);
                }
            }
        }

        g2.setComposite(oldComp);
    }

    /// =======================================================
    /// VẼ BỘ 3 MÀN CHẮN: LIGHT SCREEN / REFLECT / SAFEGUARD
    /// =======================================================
    public static void drawScreenVFX(Graphics2D g2, int cx, int cy, int counter, int moveId) {
        float globalAlpha = (counter < 45) ? 1.0f : Math.max(0f, (60 - counter) / 15f);
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));

        // Phân loại màu sắc theo chiêu thức
        Color baseColor, gridColor, glowColor;
        if (moveId == 113) { // Light Screen (Vàng Chanh)
            baseColor = GameUtils.getColor(255, 250, 150, 100);
            gridColor = GameUtils.getColor(255, 255, 255, 130);
            glowColor = GameUtils.getColor(255, 230, 100, 220);
        } else if (moveId == 115) { // Reflect (Xanh Cyan)
            baseColor = GameUtils.getColor(100, 200, 255, 100);
            gridColor = GameUtils.getColor(200, 255, 255, 150);
            glowColor = GameUtils.getColor(50, 150, 255, 220);
        } else { // Safeguard (Xanh Lá)
            baseColor = GameUtils.getColor(150, 255, 150, 100);
            gridColor = GameUtils.getColor(200, 255, 200, 150);
            glowColor = GameUtils.getColor(100, 255, 100, 220);
        }

        int targetW = 100;
        int targetH = 130;
        float progress = Math.min(1f, counter / 15f);
        progress = (float)Math.sin(progress * Math.PI / 2);

        int w = (int)(targetW * progress);
        int h = (int)(targetH * progress);
        int x = cx - w / 2;
        int y = cy - h / 2 + 10;

        if (w > 0 && h > 0) {
            // A. Lớp kính nền
            g2.setColor(baseColor);
            g2.fillRoundRect(x, y, w, h, 20, 20);

            // B. Lưới ma trận
            g2.setStroke(new BasicStroke(2));
            g2.setColor(gridColor);
            for (int i = 1; i <= 3; i++) {
                int lineX = x + i * (w / 4);
                int lineY = y + i * (h / 4);
                g2.drawLine(lineX, y, lineX, y + h);
                g2.drawLine(x, lineY, x + w, lineY);
            }

            // C. Khung viền phát sáng
            g2.setStroke(new BasicStroke(4));
            g2.setColor(glowColor);
            g2.drawRoundRect(x, y, w, h, 20, 20);

            // Tia quét (Scanner Beam)
            if (counter >= 15) {
                int scanOffset = (int)(Math.sin((counter - 15) * 0.25) * (h / 2 - 5));
                int scanY = cy + 10 + scanOffset;

                g2.setColor(GameUtils.getColor(255, 255, 255, 230));
                g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x, scanY, x + w, scanY);

                g2.setColor(baseColor);
                g2.setStroke(new BasicStroke(15));
                g2.drawLine(x, scanY, x + w, scanY);
            }
        }

        // Vỡ kính
        if (counter >= 45) {
            int shatterTime = counter - 45;
            g2.setColor(glowColor);
            for (int i = 0; i < 8; i++) {
                double angle = (i * Math.PI / 4) + (shatterTime * 0.05);
                int dist = 30 + shatterTime * 5;
                int px = cx + (int)(Math.cos(angle) * dist);
                int py = cy + 10 + (int)(Math.sin(angle) * dist);

                int size = Math.max(0, 12 - shatterTime / 2);
                java.awt.geom.Path2D shard = new java.awt.geom.Path2D.Double();
                shard.moveTo(px, py - size); shard.lineTo(px + size/2, py);
                shard.lineTo(px, py + size); shard.lineTo(px - size/2, py);
                shard.closePath();
                g2.fill(shard);
            }
        }
        g2.setComposite(oldComp);
    }

    /// =======================================================
    /// COSMIC POWER (322) - SỨC MẠNH VŨ TRỤ (+1 DEF, +1 SP.DEF)
    /// =======================================================
    public static void drawCosmicPower(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int duration = 80; // Kéo dài 80 frame
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Bảng màu Vũ trụ (Cosmic Colors)
        Color spacePurple = GameUtils.getColor(50, 0, 100, 150);
        Color galaxyMagenta = GameUtils.getColor(200, 50, 255);
        Color starCyan = GameUtils.getColor(100, 255, 255);

        // =========================================================
        // GIAI ĐOẠN 1: TINH VÂN & QUỸ ĐẠO CÁC VÌ SAO (Frame 1 -> 50)
        // =========================================================
        if (counter <= 50) {
            float p = counter / 50f; // 0.0 -> 1.0
            float fadeInOut = (p < 0.2f) ? (p * 5f) : (p > 0.8f) ? ((1.0f - p) * 5f) : 1.0f;

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeInOut));

            // 1. Tinh vân lõi vũ trụ (Nebula Core) tụ dưới chân
            int nebulaR = 120 + (int)(30 * Math.sin(p * Math.PI));
            RadialGradientPaint nebula = new RadialGradientPaint(
                    new Point(atkCx, atkCy + 20), Math.max(1, nebulaR),
                    new float[]{0.0f, 0.5f, 1.0f},
                    new Color[]{Color.WHITE, galaxyMagenta, GameUtils.getColor(50, 0, 100, 0)}
            );
            // Bóp dẹp hình Oval để tạo cảm giác mặt phẳng 3D dưới chân
            g2.setPaint(nebula);
            g2.fillOval(atkCx - nebulaR, atkCy + 20 - nebulaR/3, nebulaR * 2, (nebulaR * 2)/3);

            // 2. Các vì sao bay theo quỹ đạo xoắn ốc (Spiral Galaxy)
            java.util.Random rand = new java.util.Random(292);
            for (int i = 0; i < 25; i++) {
                // Tốc độ bay lên và xoáy vào trong
                double angle = rand.nextDouble() * Math.PI * 2 + (counter * 0.1);
                int radius = 150 - (int)(100 * p) + rand.nextInt(30);

                int px = atkCx + (int)(Math.cos(angle) * radius);
                // Bay xoắn ốc từ dưới lên trên
                int py = atkCy + 50 - (int)(150 * p) + (int)(Math.sin(angle) * radius * 0.3);

                int starSize = 3 + rand.nextInt(6);

                // Màu sao chớp tắt lấp lánh xen kẽ
                g2.setColor(i % 2 == 0 ? Color.WHITE : starCyan);
                if (counter % 3 == i % 3) {
                    // Hiệu ứng lóe sáng chéo chữ thập của vì sao
                    g2.drawLine(px - starSize, py, px + starSize, py);
                    g2.drawLine(px, py - starSize, px, py + starSize);
                }
                g2.fillOval(px - starSize/2, py - starSize/2, starSize, starSize);
            }
        }

        // =========================================================
        // GIAI ĐOẠN 2: CỘT SÁNG THIÊN HÀ & BUNG GIÁP KÉP (Frame 40 -> 80)
        // =========================================================
        if (counter >= 40) {
            int auraAge = counter - 40;
            float p = auraAge / 40f;
            float fadeOut = Math.max(0, 1.0f - p);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            // 1. Cột ánh sáng từ trên trời chiếu xuống (Cosmic Pillar)
            if (auraAge <= 20) {
                float pillarAlpha = 1.0f - (auraAge / 20f);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, pillarAlpha * fadeOut));
                LinearGradientPaint pillar = new LinearGradientPaint(
                        atkCx - 50, 0, atkCx + 50, 0,
                        new float[]{0.0f, 0.5f, 1.0f},
                        new Color[]{GameUtils.getColor(255, 255, 255, 0), starCyan, GameUtils.getColor(255, 255, 255, 0)}
                );
                g2.setPaint(pillar);
                g2.fillRect(atkCx - 80, atkCy - 400, 160, 450); // Cột sáng dội từ trên cao xuống
            }

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            // 2. BUNG HAI LỚP GIÁP KÉP (DEF & SP.DEF)
            // Lớp 1: Giáp Vật Lý (Magenta) bung ra trước
            int ring1R = (int)(150 * p);
            g2.setStroke(new BasicStroke(8f * fadeOut));
            g2.setColor(galaxyMagenta);
            g2.drawOval(atkCx - ring1R, atkCy - ring1R, ring1R * 2, ring1R * 2);

            // Lớp 2: Giáp Phép thuật (Cyan) bung ra sau một chút (độ trễ)
            int ring2R = (int)(150 * Math.max(0, p - 0.2f));
            if (ring2R > 0) {
                g2.setStroke(new BasicStroke(6f * fadeOut));
                g2.setColor(starCyan);
                g2.drawOval(atkCx - ring2R, atkCy - ring2R, ring2R * 2, ring2R * 2);

                // Tâm sáng lấp lánh (Core Burst)
                g2.setColor(GameUtils.getColor(255, 255, 255, (int)(150 * fadeOut)));
                g2.fillOval(atkCx - ring2R/2, atkCy - ring2R/2, ring2R, ring2R);
            }
        }

        g2.setTransform(oldTx);
        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU 94: PSYCHIC (TÂM LINH / SÓNG TÂM GIAO)
    /// Giai đoạn 1: Kẻ tấn công phát sáng, kẻ địch bị bao vây
    /// bởi các vòng sáng năng lượng ngoại cảm (Telekinetic Rings).
    /// Giai đoạn 2: Sóng tâm linh nén lại rồi bùng nổ tàn phá
    /// tâm trí mục tiêu, làm đất đá xung quanh lơ lửng rồi vỡ nát.
    /// =======================================================
    public static void drawPsychic(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc thời gian: Trói buộc ngoại cảm (0-25) -> Bùng nổ não bộ (25-60)
        float chargeP = clampProgress(counter, 0, 25);
        float blastP = clampProgress(counter, 25, maxFrames);

        // Bảng màu Psychic: Tím huyền bí, Hồng dạ quang, Xanh Cyan
        Color psyPurple = GameUtils.getColor(138, 43, 226, 220); // BlueViolet
        Color neonPink  = GameUtils.getColor(255, 20, 147, 240); // DeepPink
        Color cyanGlow  = GameUtils.getColor(0, 255, 255, 200);  // Cyan

        // =======================================================
        // PHASE 1: TRÓI BUỘC TÂM TRÍ VÀ MẤT TRỌNG LỰC (Frame 0 - 25)
        // =======================================================
        if (chargeP > 0 && blastP == 0) {
            // 1. Hào quang phát sáng tại tâm điểm Kẻ tấn công
            int auraR = (int)(80 * easeOutQuart(chargeP));
            g2.setStroke(GameUtils.getStroke(4f));
            g2.setColor(GameUtils.getColor(psyPurple.getRed(), psyPurple.getGreen(), psyPurple.getBlue(), (int)(150 * (1.0f - chargeP))));
            g2.drawOval(atkCx - auraR, atkCy - auraR, auraR*2, auraR*2);

            // 2. Các vòng xuyến tâm linh (Psychic Rings) trói chặt kẻ địch
            GameUtils.setSeed(94);
            int numRings = 3;
            for (int i = 0; i < numRings; i++) {
                // Vòng sáng từ ngoài to (240px) siết chặt vào trong (40px)
                int ringW = (int)(200 * (1.0f - easeOutQuart(chargeP)) + 40);
                int ringH = 30 + GameUtils.vfxRandomInt(20);

                int ry = defCy - 40 + i * 40; // Trói từ đầu xuống chân

                AffineTransform oldTx = g2.getTransform();
                g2.translate(defCx, ry);
                // Các vòng xoay lộn xộn quanh trục z
                g2.rotate(chargeP * Math.PI * 2 + i * Math.PI/4);

                // Đan xen màu Hồng và Xanh
                g2.setColor(i % 2 == 0 ? neonPink : cyanGlow);
                g2.setStroke(GameUtils.getStroke(6f * chargeP)); // Nét viền hiện rõ dần
                g2.drawOval(-ringW/2, -ringH/2, ringW, ringH);

                g2.setTransform(oldTx);
            }

            // 3. Đất đá mất trọng lượng bay lơ lửng lên (Anti-Gravity)
            for (int i=0; i<8; i++) {
                int rx = defCx - 50 + GameUtils.vfxRandomInt(100);
                // Đá trôi ngược từ dưới đất lên trời
                int ry = defCy + 40 - (int)(80 * chargeP) + GameUtils.vfxRandomInt(20);
                int rSize = 5 + GameUtils.vfxRandomInt(10);

                g2.setColor(GameUtils.getColor(100, 90, 110, (int)(255 * chargeP)));
                g2.fillOval(rx, ry, rSize, rSize);
            }
        }

        // =======================================================
        // PHASE 2: BÙNG NỔ NGOẠI CẢM TÀN PHÁ (Frame 25 - 60)
        // =======================================================
        if (blastP > 0 && blastP <= 1.0f) {
            GameUtils.setSeed(9494);
            int alpha = (int)(255 * (1.0f - blastP));

            if (alpha > 0) {
                // 1. Quả cầu cực quang chớp lóa vỡ tung tại não mục tiêu
                int coreR = (int)(150 * easeOutBack(blastP));
                RadialGradientPaint psyPaint = new RadialGradientPaint(
                        new Point(defCx, defCy), coreR + 1,
                        new float[]{0.0f, 0.4f, 1.0f},
                        new Color[]{
                                GameUtils.getColor(255, 255, 255, alpha), // Lõi trắng lóa
                                GameUtils.getColor(neonPink.getRed(), neonPink.getGreen(), neonPink.getBlue(), alpha),
                                GameUtils.getColor(psyPurple.getRed(), psyPurple.getGreen(), psyPurple.getBlue(), 0)
                        }
                );
                g2.setPaint(psyPaint);
                g2.fillOval(defCx - coreR, defCy - coreR, coreR*2, coreR*2);

                // 2. Tia sóng não bắn ra tứ phía (Mind Waves)
                g2.setStroke(GameUtils.getStroke(8f * (1.0f - blastP), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int numWaves = 12;
                for (int i = 0; i < numWaves; i++) {
                    // Cả chùm tia xoay như chong chóng
                    double angle = (i * Math.PI * 2) / numWaves + (blastP * Math.PI);
                    int startDist = (int)(20 + 50 * blastP);
                    int endDist = (int)(20 + 200 * easeOutQuart(blastP));

                    int sx = defCx + (int)(startDist * Math.cos(angle));
                    int sy = defCy + (int)(startDist * Math.sin(angle));
                    int ex = defCx + (int)(endDist * Math.cos(angle));
                    int ey = defCy + (int)(endDist * Math.sin(angle));

                    g2.setColor(i % 2 == 0 ? cyanGlow : neonPink);
                    g2.setColor(GameUtils.getColor(g2.getColor().getRed(), g2.getColor().getGreen(), g2.getColor().getBlue(), alpha));
                    g2.drawLine(sx, sy, ex, ey);
                }

                // 3. Đất đá lơ lửng bị nhiễm sóng ngoại cảm và nghiền nát văng ra
                for (int i=0; i<15; i++) {
                    double a = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    int dist = (int)((40 + GameUtils.vfxRandomInt(100)) * easeOutQuart(blastP));
                    int rx = defCx + (int)(dist * Math.cos(a));
                    int ry = defCy + (int)(dist * Math.sin(a));

                    int rSize = (int)((8 + GameUtils.vfxRandomInt(12)) * (1.0f - blastP));

                    if (rSize > 0) {
                        AffineTransform rTx = g2.getTransform();
                        g2.translate(rx, ry);
                        g2.rotate(blastP * Math.PI * 5 + i); // Vừa văng vừa xoay tít

                        // Đá bị ám màu tím/hồng của phép Psychic
                        g2.setColor(GameUtils.getColor(150, 100, 200, alpha));
                        g2.fillPolygon(new int[]{0, rSize, rSize/2, -rSize/2}, new int[]{-rSize, 0, rSize, 0}, 4);
                        g2.setTransform(rTx);
                    }
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 95: HYPNOSIS (THÔI MIÊN)
    /// Tuyệt kỹ ru ngủ đối phương bằng ảo giác tâm linh.
    /// Giai đoạn 1: Các vòng sóng thôi miên đa sắc bay lượn
    /// từ kẻ tấn công, phình to dần bao trùm kẻ địch.
    /// Giai đoạn 2: Bọt khí mộng mị và chữ "Z" lơ lửng bay lên,
    /// báo hiệu mục tiêu đã chìm vào giấc ngủ.
    /// =======================================================
    public static void drawHypnosis(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 65;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc thời gian: Phóng sóng thôi miên (0-45) -> Ngủ gật (35-65)
        float waveP = clampProgress(counter, 0, 45);
        float sleepP = clampProgress(counter, 35, maxFrames);

        // Bảng màu: Hồng ảo giác và Xanh lơ mộng mị
        Color hypnoPink = GameUtils.getColor(255, 105, 180, 200);
        Color hypnoCyan = GameUtils.getColor(0, 255, 255, 200);
        Color dreamyBlue = GameUtils.getColor(150, 200, 255, 255);

        // =======================================================
        // PHASE 1: SÓNG THÔI MIÊN (Hypnotic Waves)
        // =======================================================
        if (waveP > 0 && waveP < 1.0f) {
            int numRings = 6; // Bắn ra 6 vòng sóng liên tục

            for (int i = 0; i < numRings; i++) {
                // Mỗi vòng xuất phát trễ một nhịp tạo thành chuỗi sóng
                float p = waveP - (i * 0.08f);

                if (p > 0 && p < 1.0f) {
                    // Sóng bay từ Ta sang Địch
                    int curX = (int) GameUtils.lerp(atkCx, defCx, p);
                    int curY = (int) GameUtils.lerp(atkCy, defCy, p);

                    // Sóng lắc lư trôi nổi (Wobble) như con lắc thôi miên
                    int wobbleY = (int) (Math.sin(p * Math.PI * 4 + i) * 30);
                    curY += wobbleY;

                    // Vòng càng bay xa càng phình to ra (Mở rộng ảo giác)
                    int r = 20 + (int) (150 * p);

                    // Fade mượt mà (Sáng rõ ở giữa, mờ ở 2 đầu quỹ đạo)
                    int alpha = (int) (200 * Math.sin(p * Math.PI));

                    // Đan xen màu Hồng và Xanh
                    Color ringColor = (i % 2 == 0) ? hypnoPink : hypnoCyan;
                    g2.setColor(GameUtils.getColor(ringColor.getRed(), ringColor.getGreen(), ringColor.getBlue(), alpha));

                    // Vẽ vòng sóng âm (Chỉnh độ dày to dần)
                    g2.setStroke(GameUtils.getStroke(4f + (10f * p)));
                    g2.drawOval(curX - r/2, curY - r/2, r, r);

                    // Vòng lõi mỏng lấp lánh bên trong
                    g2.setStroke(GameUtils.getStroke(2f));
                    g2.setColor(GameUtils.getColor(255, 255, 255, alpha / 2));
                    g2.drawOval(curX - r/2 + 5, curY - r/2 + 5, r - 10, r - 10);
                }
            }
        }

        // =======================================================
        // PHASE 2: CƠN BUỒN NGỦ (Drowsy Zzz)
        // =======================================================
        if (sleepP > 0 && sleepP <= 1.0f) {
            GameUtils.setSeed(9595);
            int alpha = (int) (255 * (1.0f - sleepP));

            if (alpha > 0) {
                g2.setStroke(GameUtils.getStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                int numZ = 3; // 3 luồng buồn ngủ bốc lên
                for (int i = 0; i < numZ; i++) {
                    // Chữ Z nổi từ dưới lên trên, trôi ngang qua lại nhẹ nhàng
                    int bx = defCx - 30 + i * 30 + (int)(Math.sin(sleepP * Math.PI * 2 + i) * 15);
                    int by = defCy - 40 - (int)(80 * sleepP) + GameUtils.vfxRandomInt(20);

                    int size = 12 + i * 4; // Chữ Z càng bay cao càng to ra

                    g2.setColor(GameUtils.getColor(dreamyBlue.getRed(), dreamyBlue.getGreen(), dreamyBlue.getBlue(), alpha));

                    // Thay vì dùng Font phức tạp, tôi vẽ trực tiếp chữ "Z" bằng drawLine cho an toàn tuyệt đối!
                    // Nét ngang trên
                    g2.drawLine(bx, by, bx + size, by);
                    // Nét chéo xuống
                    g2.drawLine(bx + size, by, bx, by + size);
                    // Nét ngang dưới
                    g2.drawLine(bx, by + size, bx + size, by + size);

                    // Bong bóng mộng mị nhỏ đi kèm
                    int bubbleSize = size / 2;
                    g2.setColor(GameUtils.getColor(255, 255, 255, alpha / 2));
                    g2.fillOval(bx - 10, by + 10, bubbleSize, bubbleSize);
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 96: MEDITATE (THIỀN ĐỊNH)
    /// Tuyệt kỹ tịnh tâm để khai mở sức mạnh thể chất.
    /// Giai đoạn 1: Tụ khí tâm linh, hiện viên ngọc (Third Eye)
    /// và các hạt năng lượng tĩnh lặng bay ngược lên không trung.
    /// Giai đoạn 2: Vụ nổ hào quang màu Đỏ/Cam bùng phát, báo hiệu
    /// chỉ số Tấn công (Attack) đã được cường hóa mạnh mẽ!
    /// =======================================================
    public static void drawMeditate(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int maxFrames = 50;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc thời gian: Tĩnh tâm (0-30) -> Bộc phát sức mạnh (30-50)
        float zenP = clampProgress(counter, 0, 30);
        float burstP = clampProgress(counter, 30, maxFrames);

        // Bảng màu: Tím tâm linh (Psychic) chuyển sang Đỏ rực (Attack)
        Color zenPurple = GameUtils.getColor(150, 100, 255, 200);
        Color calmBlue  = GameUtils.getColor(100, 200, 255, 220);
        Color atkRed    = GameUtils.getColor(255, 80, 40, 255);

        // =======================================================
        // PHASE 1: TĨNH TÂM TỤ KHÍ (Inner Peace)
        // =======================================================
        if (zenP > 0 && burstP == 0) {
            // 1. Quầng sáng êm dịu nhịp nhàng (Pulsing Aura)
            int auraR = 60 + (int)(10 * Math.sin(zenP * Math.PI * 4)); // Thở ra hít vào
            g2.setColor(GameUtils.getColor(zenPurple.getRed(), zenPurple.getGreen(), zenPurple.getBlue(), (int)(120 * zenP)));
            g2.fillOval(atkCx - auraR, atkCy - auraR, auraR*2, auraR*2);

            // 2. Viên ngọc khai nhãn (Third Eye / Lotus Diamond) hiện rõ dần ở giữa
            int eyeSize = (int)(25 * zenP);
            g2.setColor(GameUtils.getColor(255, 255, 255, (int)(255 * zenP)));
            // Vẽ hình thoi (Diamond shape) phát sáng
            g2.fillPolygon(
                    new int[]{atkCx, atkCx + eyeSize/2, atkCx, atkCx - eyeSize/2},
                    new int[]{atkCy - 20 - eyeSize, atkCy - 20, atkCy - 20 + eyeSize, atkCy - 20},
                    4
            );
            // Viền xanh lấp lánh cho ngọc
            g2.setStroke(GameUtils.getStroke(2f));
            g2.setColor(calmBlue);
            g2.drawPolygon(
                    new int[]{atkCx, atkCx + eyeSize/2, atkCx, atkCx - eyeSize/2},
                    new int[]{atkCy - 20 - eyeSize, atkCy - 20, atkCy - 20 + eyeSize, atkCy - 20},
                    4
            );

            // 3. Các hạt bụi tâm linh lơ lửng bay ngược lên (Anti-gravity)
            GameUtils.setSeed(96);
            for (int i = 0; i < 8; i++) {
                int px = atkCx - 50 + GameUtils.vfxRandomInt(100);
                // Bắt đầu từ dưới đất bay là đà lên cao
                int pyStart = atkCy + 40 + GameUtils.vfxRandomInt(20);
                int py = pyStart - (int)(120 * zenP);

                int size = 4 + GameUtils.vfxRandomInt(6);

                // Hạt lấp lánh
                int sparkAlpha = (int)(200 * Math.sin(zenP * Math.PI));
                g2.setColor(GameUtils.getColor(calmBlue.getRed(), calmBlue.getGreen(), calmBlue.getBlue(), Math.max(0, sparkAlpha)));
                g2.fillOval(px, py, size, size);
            }
        }

        // =======================================================
        // PHASE 2: BỘC PHÁT SỨC MẠNH VẬT LÝ (Attack Boost)
        // =======================================================
        if (burstP > 0 && burstP <= 1.0f) {
            int alpha = (int)(255 * (1.0f - burstP));

            if (alpha > 0) {
                // 1. Vòng sóng âm màu Đỏ rực nổ bung ra
                int ringR = (int)(120 * easeOutQuart(burstP));
                g2.setStroke(GameUtils.getStroke(10f * (1.0f - burstP)));
                g2.setColor(GameUtils.getColor(atkRed.getRed(), atkRed.getGreen(), atkRed.getBlue(), alpha));
                g2.drawOval(atkCx - ringR, atkCy - ringR, ringR*2, ringR*2);

                // 2. Hào quang bốc cháy quanh người (Lửa nhiệt huyết)
                int fireR = (int)(70 * easeOutQuart(burstP));
                g2.setColor(GameUtils.getColor(255, 150, 50, alpha / 2)); // Cam rực
                g2.fillOval(atkCx - fireR, atkCy - fireR, fireR*2, fireR*2);

                // 3. Hai cột năng lượng bứt tốc vút thẳng lên trời báo hiệu "Stat Rose!"
                int pW = 20;
                int pH = (int)(100 * easeOutQuart(burstP));
                g2.setColor(GameUtils.getColor(atkRed.getRed(), atkRed.getGreen(), atkRed.getBlue(), alpha));

                // Cột bên trái
                g2.fillRect(atkCx - 40 - pW/2, atkCy + 30 - pH, pW, pH);
                // Cột bên phải
                g2.fillRect(atkCx + 40 - pW/2, atkCy + 30 - pH, pW, pH);

                // Mũi tên trắng bên trong cột để nhấn mạnh sự "Thăng tiến"
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                g2.fillPolygon(
                        new int[]{atkCx - 40, atkCx - 40 + 6, atkCx - 40 - 6},
                        new int[]{atkCy + 30 - pH - 15, atkCy + 30 - pH, atkCy + 30 - pH},
                        3
                );
                g2.fillPolygon(
                        new int[]{atkCx + 40, atkCx + 40 + 6, atkCx + 40 - 6},
                        new int[]{atkCy + 30 - pH - 15, atkCy + 30 - pH, atkCy + 30 - pH},
                        3
                );
            }
        }
    }

    /// =======================================================
    /// CHIÊU 100: TELEPORT (DỊCH CHUYỂN TỨC THỜI)
    /// Giai đoạn 1: Các vòng sáng không gian xoắn ốc siết chặt
    /// vào người kẻ tấn công.
    /// Giai đoạn 2: Một cột sáng chói lóa bắn thẳng lên trời,
    /// bao trùm và làm kẻ tấn công biến mất khỏi sân đấu.
    /// =======================================================
    public static void drawTeleport(Graphics2D g2, int atkCx, int atkCy, int counter, Pokemon attacker) {
        int maxFrames = 45;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc thời gian: Vòng xoáy tụ năng lượng (0-25) -> Cột sáng bốc hơi (20-45)
        float warpP = clampProgress(counter, 0, 25);
        float vanishP = clampProgress(counter, 20, maxFrames);

        // =======================================================
        // [CẬP NHẬT TÀNG HÌNH]: Ẩn Pokémon đi khi luồng sáng bao trùm
        // Kỹ thuật y chang Fly và Dig: Che khuất tầm nhìn rồi tắt cờ!
        // =======================================================
        if (vanishP > 0.3f && attacker != null) {
            attacker.isHidden = true;
        }

        // Bảng màu không gian: Xanh Lơ, Hồng Tím, Trắng Lõi
        Color warpCyan = GameUtils.getColor(0, 255, 255, 200);
        Color warpMagenta = GameUtils.getColor(255, 0, 255, 200);
        Color beamWhite = GameUtils.getColor(255, 255, 255, 255);

        // =======================================================
        // PHASE 1: VÒNG SÁNG DỊCH CHUYỂN (Warp Rings)
        // =======================================================
        if (warpP > 0 && warpP < 1.0f) {
            GameUtils.setSeed(100);
            int numRings = 4;

            for(int i = 0; i < numRings; i++) {
                // Các vòng sáng xuất hiện lần lượt và thu nhỏ từ ngoài (150px) vào trong
                float ringP = clampProgress(counter, i * 4, 25);

                if (ringP > 0 && ringP < 1.0f) {
                    // Dùng (1.0f - ease) để vòng to thu lại thành bé xíu
                    int rW = (int)(180 * (1.0f - easeOutQuart(ringP)));
                    int rH = (int)(60 * (1.0f - easeOutQuart(ringP)));

                    int alpha = (int)(255 * (1.0f - ringP));

                    g2.setStroke(GameUtils.getStroke(5f));
                    Color ringColor = (i % 2 == 0) ? warpCyan : warpMagenta;
                    g2.setColor(GameUtils.getColor(ringColor.getRed(), ringColor.getGreen(), ringColor.getBlue(), alpha));

                    // Các vòng xoay chéo nhau tạo thành lốc xoáy không gian
                    AffineTransform oldTx = g2.getTransform();
                    g2.translate(atkCx, atkCy);
                    g2.rotate(ringP * Math.PI * 2 + (i * Math.PI / 3));

                    g2.drawOval(-rW/2, -rH/2, rW, rH);
                    g2.setTransform(oldTx);
                }
            }
        }

        // =======================================================
        // PHASE 2: CỘT SÁNG BỐC HƠI (Teleport Beam)
        // =======================================================
        if (vanishP > 0 && vanishP <= 1.0f) {
            int alpha = (int)(255 * (1.0f - vanishP));

            if (alpha > 0) {
                // Cột sáng vuốt thẳng lên trời, chiều ngang (beamW) ép hẹp dần về 0
                int beamW = (int)(90 * (1.0f - easeOutQuart(vanishP)));
                int beamH = 600; // Cột cao vút lên tận trời

                LinearGradientPaint beamPaint = new LinearGradientPaint(
                        atkCx, atkCy + 40, atkCx, atkCy + 40 - beamH,
                        new float[]{0.0f, 0.4f, 1.0f},
                        new Color[]{
                                GameUtils.getColor(beamWhite.getRed(), beamWhite.getGreen(), beamWhite.getBlue(), alpha),
                                GameUtils.getColor(warpCyan.getRed(), warpCyan.getGreen(), warpCyan.getBlue(), alpha),
                                GameUtils.getColor(warpMagenta.getRed(), warpMagenta.getGreen(), warpMagenta.getBlue(), 0)
                        }
                );
                g2.setPaint(beamPaint);
                g2.fillRect(atkCx - beamW/2, atkCy + 40 - beamH, beamW, beamH);

                // Các hạt ánh sáng li ti (Particles) bị hút theo cột sáng bắn lên trời
                GameUtils.setSeed(100100);
                for(int i = 0; i < 15; i++) {
                    int px = atkCx - 40 + GameUtils.vfxRandomInt(80);
                    // Hạt sáng bắt đầu từ chân, bay vụt lên cực nhanh
                    int pyStart = atkCy + 40 + GameUtils.vfxRandomInt(20);
                    int py = pyStart - (int)(300 * vanishP * GameUtils.vfxRandomDouble());

                    int size = 4 + GameUtils.vfxRandomInt(8);

                    g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                    g2.fillOval(px, py, size, size);
                }
            }
        }
    }

    /// =======================================================
    /// 112. BARRIER - RÀO CHẮN TÂM LINH (HỆ PSYCHIC - STATUS)
    /// =======================================================
    public static void drawBarrier(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Hiệu ứng mờ dần ở đầu và cuối chiêu (Fade in/out)
        float globalAlpha = (float) Math.sin((counter / (float) maxFrames) * Math.PI);

        // 1. DỰNG 3 TẤM KÍNH NĂNG LƯỢNG LÊN (Psychic Glass Panes)
        // Vẽ 3 tấm: Trái, Phải và Giữa (Giữa vẽ cuối để nằm đè lên trên)
        int[] offsetX = {-35, 35, 0};
        int[] offsetY = {10, 10, -10};

        for (int i = 0; i < 3; i++) {
            int paneW = 60; // Chiều rộng 1 tấm kính
            int paneH = 90; // Chiều cao 1 tấm kính

            // Tọa độ tấm kính
            int px = atkCx - paneW / 2 + offsetX[i];
            int py = atkCy - paneH / 2 + offsetY[i];

            // Hiệu ứng trồi lên từ dưới đất trong 20 frame đầu
            int slideY = Math.max(0, 20 - counter) * 3;
            py += slideY;

            // Nền kính: Màu Hồng Tím (Psychic) trong suốt
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha * 0.6f));
            g2.setColor(utils.GameUtils.getColor(255, 100, 255, 180));
            g2.fillRoundRect(px, py, paneW, paneH, 10, 10);

            // Viền kính phát sáng: Trắng pha tím
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));
            g2.setColor(utils.GameUtils.getColor(255, 200, 255));
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(px, py, paneW, paneH, 10, 10);

            // Vệt sáng phản chiếu trên kính (Hiệu ứng kính cường lực)
            g2.setStroke(new BasicStroke(2));
            g2.drawLine(px + 15, py + paneH - 10, px + paneW - 10, py + 15);
            g2.drawLine(px + 25, py + paneH - 10, px + paneW - 10, py + 25);
        }

        // 2. VỤ NỔ HÀO QUANG KHI KÍNH ĐÃ DỰNG XONG (Frame 20 -> 40)
        // Thể hiện khoảnh khắc Phòng thủ (Defense) tăng vọt!
        if (counter > 20 && counter < 40) {
            float flashAlpha = (float) Math.sin(((counter - 20) / 20f) * Math.PI) * 0.7f;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashAlpha));

            RadialGradientPaint flash = new RadialGradientPaint(
                    new Point(atkCx, atkCy), 100,
                    new float[]{0.0f, 0.5f, 1.0f},
                    new Color[]{
                            Color.WHITE,
                            utils.GameUtils.getColor(255, 150, 255, 200),
                            utils.GameUtils.getColor(255, 0, 255, 0)
                    }
            );
            g2.setPaint(flash);
            g2.fillOval(atkCx - 100, atkCy - 100, 200, 200);
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 133. AMNESIA - MẤT TRÍ NHỚ (HỆ PSYCHIC - STATUS)
    /// =======================================================
    public static void drawAmnesia(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // PHASE 1: DẤU HỎI CHẤM BAY LÊN (Sự lú lẫn)
        if (counter < 45) {
            g2.setFont(new Font("Arial", Font.BOLD, 45));

            // 3 dấu hỏi xuất hiện lần lượt theo thời gian
            for (int i = 0; i < 3; i++) {
                int startFrame = i * 10; // Dấu sau trễ hơn dấu trước 10 frame

                if (counter > startFrame) {
                    int localCount = counter - startFrame;

                    // Fade in rồi Fade out mượt mà
                    float alpha = Math.min(1.0f, localCount / 10f);
                    if (localCount > 25) alpha = Math.max(0f, 1.0f - (localCount - 25)/10f);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                    // Tọa độ bay lên và lắc lư qua lại (Hàm Sin)
                    int qx = atkCx - 35 + (i * 35) + (int)(Math.sin(localCount * 0.2) * 10);
                    int qy = atkCy - 30 - localCount;

                    // Vẽ viền đen cho chữ (Tạo hiệu ứng Outline 2D)
                    g2.setColor(utils.GameUtils.getColor(50, 50, 50));
                    g2.drawString("?", qx - 2, qy - 2);
                    g2.drawString("?", qx + 2, qy + 2);
                    g2.drawString("?", qx - 2, qy + 2);
                    g2.drawString("?", qx + 2, qy - 2);

                    // Lõi chữ màu Hồng Tâm Linh
                    g2.setColor(utils.GameUtils.getColor(255, 180, 255));
                    g2.drawString("?", qx, qy);
                }
            }
        }

        // PHASE 2: CỘT SÁNG NĂNG LƯỢNG BUFF SP.DEF (Sự khai sáng)
        if (counter >= 40) {
            int localCount = counter - 40;
            float alpha = Math.max(0f, 1.0f - (localCount / 20f)); // Tàn dần
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // 1. Vòng sóng lan tỏa dưới chân
            int radius = 40 + localCount * 6;
            g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(utils.GameUtils.getColor(255, 100, 255)); // Tím hồng chói
            g2.drawOval(atkCx - radius, atkCy - radius + 30, radius * 2, radius * 2 - 20); // Elip bẹp

            // 2. Cột sáng bốc lên (Linear Gradient)
            int pillarW = 80 + (int)(Math.sin(localCount * 0.5) * 10); // Rung rinh bề ngang
            int pillarH = 150 + localCount * 3; // Cao dần lên

            LinearGradientPaint pillarPaint = new LinearGradientPaint(
                    atkCx - pillarW/2f, atkCy,
                    atkCx + pillarW/2f, atkCy,
                    new float[]{0.0f, 0.5f, 1.0f},
                    new Color[]{
                            utils.GameUtils.getColor(255, 100, 255, 0),
                            utils.GameUtils.getColor(255, 150, 255, 200),
                            utils.GameUtils.getColor(255, 100, 255, 0)
                    }
            );
            g2.setPaint(pillarPaint);
            g2.fillRect(atkCx - pillarW/2, atkCy + 40 - pillarH, pillarW, pillarH);

            // Các hạt sáng nhỏ bay lên trong cột sáng
            g2.setColor(Color.WHITE);
            for (int i = 0; i < 5; i++) {
                int sparkX = atkCx - 30 + (i * 15);
                int sparkY = atkCy + 20 - (localCount * 5 + i * 20) % pillarH;
                g2.fillOval(sparkX, sparkY, 6, 6);
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 134. KINESIS - BẺ CONG THÌA (HỆ PSYCHIC - STATUS)
    /// =======================================================
    public static void drawKinesis(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // PHASE 1: HIỆN THÌA VÀ BẺ CONG TẠI CHỖ PHE TA (Frame 0 -> 45)
        float spoonAlpha = 1.0f;
        if (counter < 10) spoonAlpha = counter / 10f; // Fade in
        if (counter > 45) spoonAlpha = Math.max(0f, 1.0f - ((counter - 45) / 10f)); // Fade out

        int spoonX = atkCx + 40; // Bay lơ lửng phía trước mặt
        int spoonY = atkCy - 10 - (int)(Math.sin(counter * 0.15) * 6); // Hiệu ứng bồng bềnh

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, spoonAlpha));

        Color silver = utils.GameUtils.getColor(210, 215, 225); // Bạc sáng
        Color silverShadow = utils.GameUtils.getColor(120, 130, 150); // Bạc tối (Viền/Bóng)

        // Tính toán góc bẻ cong của chiếc thìa
        double bendAngle = 0;
        if (counter > 15 && counter <= 35) {
            // Bẻ từ từ gập xuống 80 độ
            bendAngle = Math.toRadians((counter - 15) * 4);
        } else if (counter > 35) {
            bendAngle = Math.toRadians(80); // Giữ nguyên độ cong
        }

        // 1. Vẽ cán thìa (Phần thẳng đứng)
        g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(silver);
        g2.drawLine(spoonX, spoonY, spoonX, spoonY + 50);
        g2.setStroke(new BasicStroke(2));
        g2.setColor(silverShadow);
        g2.drawLine(spoonX - 2, spoonY, spoonX - 2, spoonY + 50); // Đổ bóng cho cán cán

        // 2. Vẽ hõm thìa (Phần bị bẻ cong)
        java.awt.geom.AffineTransform oldAt = g2.getTransform();
        g2.translate(spoonX, spoonY); // Dời tâm xoay về chỗ nối giữa cán và hõm
        g2.rotate(bendAngle);

        // Vẽ hõm thìa hình Ovan
        g2.setColor(silver);
        g2.fillOval(-12, -35, 24, 40);
        g2.setColor(silverShadow);
        g2.drawOval(-12, -35, 24, 40);

        // Vệt sáng lấp lánh kim loại (Highlight)
        g2.setColor(Color.WHITE);
        g2.fillOval(-4, -28, 6, 15);

        g2.setTransform(oldAt); // Khôi phục ma trận xoay


        // PHASE 2: SÓNG TÂM LINH GÂY HOA MẮT TẠI PHE ĐỊCH (Frame 30 -> 60)
        if (counter > 30) {
            int waveCount = counter - 30;
            float waveAlpha = Math.max(0f, 1.0f - (waveCount / 30f)); // Mờ dần
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, waveAlpha));

            // Sóng lan tỏa hình con mắt (Mở rộng theo chiều ngang nhanh hơn chiều dọc)
            int eyeWidth = waveCount * 12;
            int eyeHeight = waveCount * 4;

            // Vòng sóng màu Hồng chói
            g2.setColor(utils.GameUtils.getColor(255, 100, 255, 180));
            g2.setStroke(new BasicStroke(5));
            g2.drawOval(defCx - eyeWidth/2, defCy - eyeHeight/2, eyeWidth, eyeHeight);

            // Vòng sóng màu Tím sẫm
            g2.setColor(utils.GameUtils.getColor(150, 0, 255, 150));
            g2.setStroke(new BasicStroke(3));
            g2.drawOval(defCx - (eyeWidth-20)/2, defCy - (eyeHeight-10)/2, eyeWidth-20, eyeHeight-10);

            // Ánh chớp Flash chói lóa lúc nổ (Khúc đầu của phase)
            if (waveCount < 10) {
                float flashA = 1.0f - (waveCount / 10f);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashA));
                g2.setColor(Color.WHITE);
                g2.fillOval(defCx - 40, defCy - 40, 80, 80);
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 138. DREAM EATER - ĂN GIẤC MƠ (HỆ PSYCHIC - SPECIAL)
    /// =======================================================
    public static void drawDreamEater(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Bảng màu ác mộng và hồi phục
        Color nightmareColor = utils.GameUtils.getColor(50, 0, 80, 200); // Tím đen ác mộng
        Color dreamColor = utils.GameUtils.getColor(255, 150, 255, 220); // Hồng rực rỡ (Giấc mơ)
        Color healColor = utils.GameUtils.getColor(150, 255, 100);       // Xanh chanh (Hồi máu)

        // PHASE 1: HÀM RĂNG ÁC MỘNG CẮN NUỐT GIẤC MƠ (Frame 0 -> 25)
        if (counter <= 25) {
            float p = counter / 25f;
            float alpha = (p < 0.8f) ? 1.0f : 1.0f - ((p - 0.8f) * 5f); // Tàn mờ ở cuối phase
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // Khoảng cách 2 hàm răng khép lại cực nhanh (Ngậm chặt ở frame 25)
            int jawOffset = 45 - (int)(p * 45);

            g2.setColor(nightmareColor);

            // Vẽ Hàm trên (Răng cưa nhọn)
            int[] topX = {defCx - 40, defCx - 20, defCx, defCx + 20, defCx + 40};
            int[] topY = {defCy - jawOffset - 30, defCy - jawOffset, defCy - jawOffset - 20, defCy - jawOffset, defCy - jawOffset - 30};
            g2.fillPolygon(topX, topY, 5);
            g2.fillOval(defCx - 45, defCy - jawOffset - 60, 90, 50); // Vòm miệng trên

            // Vẽ Hàm dưới (Răng cưa nhọn)
            int[] botX = {defCx - 40, defCx - 20, defCx, defCx + 20, defCx + 40};
            int[] botY = {defCy + jawOffset + 30, defCy + jawOffset, defCy + jawOffset + 20, defCy + jawOffset, defCy + jawOffset + 30};
            g2.fillPolygon(botX, botY, 5);
            g2.fillOval(defCx - 45, defCy + jawOffset + 10, 90, 50); // Vòm miệng dưới

            // Cặp mắt quỷ sáng lên ngay trước khi ngoạm
            if (counter > 5 && counter < 20) {
                g2.setColor(utils.GameUtils.getColor(255, 20, 20)); // Mắt đỏ rực
                g2.fillOval(defCx - 25, defCy - jawOffset - 40, 12, 8);
                g2.fillOval(defCx + 13, defCy - jawOffset - 40, 12, 8);
            }
        }

        // PHASE 2: HÚT LẤY TINH HOA GIẤC MƠ BAY VỀ (Frame 15 -> 45)
        if (counter >= 15 && counter <= 45) {
            int numOrbs = 4; // 4 luồng sinh khí
            for (int i = 0; i < numOrbs; i++) {
                int startF = 15 + i * 5; // Hút lần lượt
                if (counter >= startF && counter <= startF + 15) {
                    float p = (counter - startF) / 15f; // Quãng đường bay (0->1)

                    // Đường bay lượn sóng hình Sin từ địch về phe ta
                    int spread = (i % 2 == 0 ? 1 : -1) * 50;
                    int curX = defCx + (int)((atkCx - defCx) * p);
                    int curY = defCy + (int)((atkCy - defCy) * p) + (int)(Math.sin(p * Math.PI) * spread);

                    // 1. Đuôi tàn dư kéo dài phía sau
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
                    g2.setColor(utils.GameUtils.getColor(255, 100, 255));
                    g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                    float tailP = Math.max(0, p - 0.2f);
                    int tailX = defCx + (int)((atkCx - defCx) * tailP);
                    int tailY = defCy + (int)((atkCy - defCy) * tailP) + (int)(Math.sin(tailP * Math.PI) * spread);
                    g2.drawLine(curX, curY, tailX, tailY);

                    // 2. Lõi viên bi giấc mơ (Hồng sáng chói)
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                    g2.setColor(dreamColor);
                    g2.fillOval(curX - 8, curY - 8, 16, 16);
                    g2.setColor(Color.WHITE);
                    g2.fillOval(curX - 3, curY - 3, 6, 6); // Highlight
                }
            }
        }

        // PHASE 3: TIÊU HÓA VÀ BÙNG NỔ HỒI MÁU (Frame 40 -> 60)
        if (counter >= 40) {
            int healCount = counter - 40;
            float healAlpha = Math.max(0f, 1.0f - (healCount / 20f));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, healAlpha));

            // Vầng hào quang hồi phục lan tỏa dưới chân
            int auraSize = 40 + healCount * 3;
            RadialGradientPaint aura = new RadialGradientPaint(
                    new Point(atkCx, atkCy), auraSize,
                    new float[]{0.0f, 0.4f, 1.0f},
                    new Color[]{
                            Color.WHITE,
                            healColor,
                            utils.GameUtils.getColor(150, 255, 100, 0)
                    }
            );
            g2.setPaint(aura);
            g2.fillOval(atkCx - auraSize, atkCy - auraSize, auraSize * 2, auraSize * 2);

            // Dấu cộng bay lên cực lẹ
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 4; i++) {
                int cx = atkCx - 30 + (i * 20);
                int cy = atkCy + 20 - (healCount * 3) + (i * 8); // Trôi lên trên

                g2.drawLine(cx - 5, cy, cx + 5, cy); // Nét ngang
                g2.drawLine(cx, cy - 5, cx, cy + 5); // Nét dọc
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 149: PSYWAVE (SÓNG TÂM LINH - QUỸ ĐẠO XOẮN ỐC KÉP)
    /// =======================================================
    public static void drawPsywave(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int MAX_FRAMES = 75;
        if (counter > MAX_FRAMES) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // =======================================================
        // GIAI ĐOẠN 1 (Counter 0 -> 30): TỤ SÓNG TRÊN KẺ RA ĐÒN
        // =======================================================
        if (counter <= 30) {
            float progress = counter / 30f; // 0.0 -> 1.0
            float alpha = 1f - progress;    // Mờ dần khi phóng to

            int radius = (int)(120 * progress);

            // Vẽ 2 vòng sóng Tâm linh (Màu Tím & Hồng) nở rộng
            g2.setStroke(GameUtils.getStroke(5f * alpha));
            g2.setColor(GameUtils.getColor(180, 50, 255, (int)(255 * alpha))); // Tím
            g2.drawOval(atkCx - radius/2, atkCy - radius/2, radius, radius);

            int innerRadius = (int)(80 * progress);
            g2.setStroke(GameUtils.getStroke(3f * alpha));
            g2.setColor(GameUtils.getColor(255, 100, 255, (int)(255 * alpha))); // Hồng nhạt
            g2.drawOval(atkCx - innerRadius/2, atkCy - innerRadius/2, innerRadius, innerRadius);
        }

        // =======================================================
        // GIAI ĐOẠN 2 (Counter 10 -> 60): CHUỖI SÓNG XOẮN ỐC KÉP
        // =======================================================
        if (counter >= 10 && counter <= 60) {
            int waveFrames = counter - 10;
            float waveProgress = Math.min(1f, waveFrames / 35f); // Đạt tới mục tiêu ở frame 45

            // Tính toán góc bắn từ Attacker sang Defender
            double dx = defCx - atkCx;
            double dy = defCy - atkCy;
            double angle = Math.atan2(dy, dx);

            // Góc vuông góc (Perpendicular) để tạo độ võng cho sóng (Zíc Zắc)
            double perpAngle = angle + Math.PI / 2;

            // Vẽ một chuỗi các quả cầu bám theo nhau tạo thành vệt sóng
            int numSegments = 6;
            for (int i = 0; i < numSegments; i++) {
                // Mỗi quả cầu chạy chậm hơn quả trước một chút tạo thành đuôi sao chổi
                float segmentProgress = waveProgress - (i * 0.05f);
                if (segmentProgress < 0 || segmentProgress > 1f) continue;

                // Tọa độ tịnh tiến thẳng tới mục tiêu
                int baseX = (int) GameUtils.lerp(atkCx, defCx, segmentProgress);
                int baseY = (int) GameUtils.lerp(atkCy, defCy, segmentProgress);

                // Độ mở rộng của vòng xoắn (Mở rộng ở giữa đường, thu hẹp khi tới đích)
                float amplitude = 40f * (float) Math.sin(segmentProgress * Math.PI);

                // Hiệu ứng uốn lượn liên tục theo thời gian (counter * 0.3)
                float waveOffset = (float) Math.sin(segmentProgress * Math.PI * 6 + counter * 0.3) * amplitude;

                // Tọa độ SÓNG 1 (Sóng Tím)
                int wave1X = baseX + (int)(Math.cos(perpAngle) * waveOffset);
                int wave1Y = baseY + (int)(Math.sin(perpAngle) * waveOffset);

                // Tọa độ SÓNG 2 (Sóng Hồng - Ngược chiều với Sóng 1)
                int wave2X = baseX - (int)(Math.cos(perpAngle) * waveOffset);
                int wave2Y = baseY - (int)(Math.sin(perpAngle) * waveOffset);

                // Độ mờ và kích thước nhỏ dần về phía đuôi
                float alpha = 1f - (i * (1f / numSegments));
                int size = 20 - (i * 2);

                // Vẽ SÓNG 1
                g2.setColor(GameUtils.getColor(180, 50, 255, (int)(255 * alpha)));
                g2.fillOval(wave1X - size/2, wave1Y - size/2, size, size);
                g2.setColor(GameUtils.getColor(255, 180, 255, (int)(255 * alpha))); // Lõi sáng
                g2.fillOval(wave1X - size/4, wave1Y - size/4, size/2, size/2);

                // Vẽ SÓNG 2
                g2.setColor(GameUtils.getColor(255, 50, 200, (int)(255 * alpha)));
                g2.fillOval(wave2X - size/2, wave2Y - size/2, size, size);
                g2.setColor(Color.WHITE); // Lõi trắng chói
                g2.fillOval(wave2X - size/4, wave2Y - size/4, size/2, size/2);
            }
        }

        // =======================================================
        // GIAI ĐOẠN 3 (Counter 40 -> 75): MỤC TIÊU BỊ NHIỄU SÓNG TÂM LINH
        // =======================================================
        if (counter >= 40) {
            int impactFrames = counter - 40;
            float impactProgress = impactFrames / 35f; // 0.0 -> 1.0

            float alpha = 1f - impactProgress;
            if (alpha < 0) alpha = 0;

            // Vẽ vụn nổ tâm linh
            int flashSize = (int)(100 * (1f - Math.pow(impactProgress, 3))); // Nổ to rụt nhanh
            if (flashSize > 0) {
                g2.setColor(GameUtils.getColor(255, 200, 255, (int)(150 * alpha)));
                g2.fillOval(defCx - flashSize/2, defCy - flashSize/2, flashSize, flashSize);
            }

            // Vẽ 3 vòng nhiễu sóng (Distortion Rings) siết chặt mục tiêu
            g2.setStroke(GameUtils.getStroke(4f * alpha));
            for (int i = 0; i < 3; i++) {
                // Vòng tròn thu hẹp dần
                int radius = (int)(160 * (1f - impactProgress)) + (i * 20);

                // Hiệu ứng giật lag (Glitch) cho vòng tâm linh
                int glitchX = (int) (Math.sin(counter * 0.5 + i) * 5);
                int glitchY = (int) (Math.cos(counter * 0.4 - i) * 5);

                if (radius > 0) {
                    g2.setColor(GameUtils.getColor(180, 50, 255, (int)(255 * alpha)));
                    g2.drawOval(defCx - radius/2 + glitchX, defCy - radius/4 + glitchY, radius, radius/2); // Oval ép dẹp
                }
            }
        }
    }

    /// =======================================================
    /// 156: REST (NGHỈ NGƠI - HỒI MÁU & NGỦ)
    /// =======================================================
    public static void drawRest(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int MAX_FRAMES = 90;
        if (counter > MAX_FRAMES) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // =======================================================
        // GIAI ĐOẠN 1: HÀO QUANG HỒI PHỤC (Counter 0 -> 40)
        // =======================================================
        if (counter <= 40) {
            float healProgress = counter / 40f; // 0.0 -> 1.0
            float alphaHeal = 1f - healProgress;
            if (alphaHeal < 0) alphaHeal = 0;

            // 1. Vòng sáng (Aura) bơm máu nở to dần
            int radius = (int)(60 + 40 * Math.sin(healProgress * Math.PI)); // Nở ra rồi thu lại nhẹ

            // Lõi vầng sáng (Xanh ngọc / Xanh lá hồi phục)
            g2.setColor(GameUtils.getColor(100, 255, 150, (int)(120 * alphaHeal)));
            g2.fillOval(atkCx - radius/2, atkCy - radius/2, radius, radius);

            // Viền vầng sáng
            g2.setColor(GameUtils.getColor(200, 255, 200, (int)(255 * alphaHeal)));
            g2.setStroke(GameUtils.getStroke(3f));
            g2.drawOval(atkCx - radius/2, atkCy - radius/2, radius, radius);

            // 2. Các hạt phấn hồi máu bay bồng bềnh lên trên
            for(int i = 0; i < 5; i++) {
                // Tỏa ra hình quạt hướng lên trên
                double angle = -Math.PI/2 + (i - 2) * 0.4;

                int sparkX = atkCx + (int)(Math.cos(angle) * 50 * healProgress);
                // Càng bay lên càng lắc lư qua lại nhẹ
                int sparkY = atkCy + (int)(Math.sin(angle) * 70 * healProgress) - (int)(30 * healProgress);
                sparkX += (int)(Math.sin(counter * 0.2 + i) * 5); // Lắc lư trục X

                int sparkSize = 4 + (i % 3);
                g2.fillOval(sparkX - sparkSize/2, sparkY - sparkSize/2, sparkSize, sparkSize);
            }
        }

        // =======================================================
        // GIAI ĐOẠN 2: BONG BÓNG GIẤC NGỦ "Zzz" (Counter 10 -> 90)
        // =======================================================
        if (counter > 10) {
            // Hàm vẽ 3 chữ Z với thời điểm xuất hiện, vị trí X, và vị trí Y khác nhau
            // Cú pháp: (g2, cx, cy, counter, frame_Bắt_Đầu, lệch_X, lệch_Y)
            drawSleepingZ(g2, atkCx, atkCy, counter, 10, 10, -30); // Chữ Z thứ 1 (Thấp, nhỏ)
            drawSleepingZ(g2, atkCx, atkCy, counter, 25, 25, -50); // Chữ Z thứ 2 (Vừa)
            drawSleepingZ(g2, atkCx, atkCy, counter, 40, 45, -70); // Chữ Z thứ 3 (Cao, to nhất)
        }
    }






}
