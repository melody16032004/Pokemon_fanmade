package Battle.VFX.Type.Normal;

import Pokemon.SpriteAnim;
import utils.GameUtils;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.GeneralPath;
import java.awt.geom.Path2D;

import static Battle.VFX.VFXHelper.*;

public class NormalStatusVFX {
    /// =======================================================
    /// WHIRLWIND (18) - CƠN CUỒNG PHONG THỔI BAY ĐỐI THỦ
    /// =======================================================
    public static void drawWhirlwind(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        // Hiệu ứng kéo dài khoảng 60 frame (1 giây), fade out ở 15 frame cuối
        float alpha = (counter < 45) ? 1.0f : Math.max(0f, (60 - counter) / 15f);
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Màu chủ đạo: Trắng, Xám nhạt, pha chút Xanh lơ (Cyan) của không khí nén
        Color windColor = GameUtils.getColor(230, 245, 255, 200);
        Color coreColor = GameUtils.getColor(255, 255, 255, 230);

        // ---------------------------------------------------
        // 1. VẼ LÕI LỐC XOÁY DỮ DỘI (Centered on Defender)
        // ---------------------------------------------------
        if (counter > 5) {
            java.awt.geom.AffineTransform oldTx = g2.getTransform();

            // Dời tâm về kẻ bị đánh, cao lên một chút để bao trùm sprite
            g2.translate(defCx, defCy + 20);

            // Vẽ 8 vòng elip xếp chồng lên nhau tạo hình phễu lốc xoáy xoay cực nhanh
            for (int i = 0; i < 8; i++) {
                // Tốc độ xoay chóng mặt (0.8), i*0.4 tạo độ xoắn DNA
                double angle = (counter * 0.8) + (i * 0.4);

                // Kích thước vòng gió: dưới nhỏ (gốc lốc), trên to (miệng lốc)
                // Math.abs(Math.sin) tạo hiệu ứng vòng tròn 3D đang quay tít
                int baseWidth = 60 + (i * 12);
                int baseHeight = 15 + (i * 3);
                int w = (int)(baseWidth * (0.8 + Math.abs(Math.sin(angle)) * 0.2));
                int h = baseHeight;

                // Dời các vòng lên dần tạo thành cột lốc (funnel)
                int yOffset = - (i * 14);

                // Màu sắc đậm dần lên trên
                float colorMod = 1.0f - (i * 0.05f);
                g2.setColor(GameUtils.getColor(
                        (int)(windColor.getRed() * colorMod),
                        (int)(windColor.getGreen() * colorMod),
                        (int)(windColor.getBlue() * colorMod),
                        180));

                g2.setStroke(new BasicStroke(3 + i/2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                // Vẽ vòng gió (nét vẽ)
                g2.drawOval(-w/2, yOffset - h/2, w, h);

                // Vẽ lõi gió (tô màu nhẹ bên trong để tạo độ đặc)
                if (i > 2 && i < 6) {
                    g2.setColor(GameUtils.getColor(255, 255, 255, 40));
                    g2.fillOval(-w/2, yOffset - h/2, w, h);
                }
            }
            g2.setTransform(oldTx);
        }

        // ---------------------------------------------------
        // 2. VẼ MẢNH VỠ & BỤI ĐẤT BỊ THỔI VĂNG (Particles)
        // ---------------------------------------------------
        if (counter > 10) {
            g2.setStroke(new BasicStroke(2));
            int particleCount = 15;

            for (int i = 0; i < particleCount; i++) {
                // Dùng random dựa trên i để các hạt văng cố định góc nhưng bay xa dần
                java.util.Random rand = new java.util.Random(i * 100);
                double angle = rand.nextDouble() * Math.PI * 2; // Góc văng 360 độ

                // Tốc độ văng cực nhanh, xa dần theo thời gian
                float speed = 8f + rand.nextFloat() * 5f;
                float dist = (counter - 10) * speed;

                // Giới hạn khoảng cách văng
                if (dist > 250) continue;

                int px = defCx + (int)(Math.cos(angle) * dist);
                // Thổi văng ngang và hơi xếch lên trên một chút
                int py = defCy + (int)(Math.sin(angle) * dist * 0.7f) - (int)(dist * 0.3f);

                // Màu hạt: pha trộn giữa màu gió và màu đất (nâu/xám)
                if (i % 3 == 0) g2.setColor(GameUtils.getColor(160, 140, 120, 200)); // Màu đất bụi
                else g2.setColor(Color.WHITE); // Màu gió nét

                // Vẽ hạt bụi (đường kẻ nhỏ thể hiện tốc độ)
                int trailLen = 10 + (int)(dist / 10f);
                int x2 = px + (int)(Math.cos(angle) * trailLen);
                int y2 = py + (int)(Math.sin(angle) * trailLen);

                g2.drawLine(px, py, x2, y2);
            }
        }

        // ---------------------------------------------------
        // 3. SÓNG XUNG KÍCH LÚC BẮT ĐẦU (Gió tụ)
        // ---------------------------------------------------
        if (counter < 15) {
            int radius = counter * 8;
            g2.setColor(GameUtils.getColor(255, 255, 255, Math.max(0, 200 - counter * 10)));
            g2.setStroke(new BasicStroke(4));
            // Sóng tròn bóp mạnh vào tâm kẻ địch thể hiện gió tụ lại
            g2.drawOval(defCx - radius, defCy - 10 - radius/2, radius * 2, radius);
        }

        g2.setComposite(oldComp);
    }

    /// =======================================================
    /// ID 230: SWEET SCENT (HƯƠNG THƠM NGỌT NGÀO)
    /// Hiệu ứng: Tỏa sóng hương hồng từ người dùng, sau đó lấp lánh
    /// bao vây đối thủ.
    /// =======================================================
    public static void drawSweetScent(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color hotPink = GameUtils.getColor(255, 20, 147);
        Color palePink = GameUtils.getColor(255, 192, 203);
        Color whiteHalo = GameUtils.getColor(255, 255, 255, 180);

        int totalDuration = 80; // Kéo dài chiêu lên 80 frame để phấn hoa bay được xa nhất

        // =======================================================
        // TẦNG 1: SÓNG HƯƠNG TỎA RA TỪ TÂM (0 - 40 frame)
        // =======================================================
        if (counter < 40) {
            float progress = counter / 40.0f;
            for (int wave = 0; wave < 3; wave++) {
                float waveProg = progress - (wave * 0.15f);
                if (waveProg > 0 && waveProg < 1.0f) {
                    int alphaWave = (int) (120 * (1.0f - waveProg));
                    g2.setColor(GameUtils.getColor(palePink.getRed(), palePink.getGreen(), palePink.getBlue(), alphaWave));

                    int maxExpand = 450; // Sóng lan cực rộng
                    int curExpand = (int) (20 + maxExpand * waveProg);

                    g2.setStroke(new BasicStroke(6.0f * (1.0f - waveProg)));
                    g2.drawOval(atkCx - curExpand/2, atkCy - curExpand/2, curExpand, curExpand);
                }
            }
        }

        // =======================================================
        // TẦNG 2: [MỚI] HẠT PHẤN HOA LẤP LÁNH LAN TỎA KHẮP SÂN ĐẤU
        // Bay lơ lửng 360 độ từ đầu đến cuối chiêu (0 - 80 frame)
        // =======================================================
        if (counter < totalDuration) {
            float lifeProg = counter / (float)totalDuration; // 0.0 -> 1.0

            // Fade in (hiện dần) rồi Fade out (mờ dần) cho phấn hoa
            int globalAlpha = 255;
            if (lifeProg < 0.2f) globalAlpha = (int)(255 * (lifeProg / 0.2f));
            else if (lifeProg > 0.7f) globalAlpha = (int)(255 * (1.0f - (lifeProg - 0.7f) / 0.3f));
            globalAlpha = Math.max(0, Math.min(255, globalAlpha));

            int numPollen = 80; // TUNG RA 80 HẠT PHẤN KHẮP BẢN ĐỒ

            for (int i = 0; i < numPollen; i++) {
                // Phân bố đều 360 độ bằng góc vàng (Golden Angle ~ 137.5 độ) để hạt tủa ra tự nhiên nhất
                double angle = (i * 137.51) * Math.PI / 180.0;

                // Tốc độ bay khác nhau (từ 3 đến 8 px/frame)
                double speed = 3.0 + (i % 6);
                double distance = speed * counter; // Quãng đường đã bay được

                // Thêm hiệu ứng gió thổi bồng bềnh (Wobble drift)
                double driftX = Math.cos(counter * 0.05 + i) * 20;
                double driftY = Math.sin(counter * 0.05 + i) * 20;

                int px = (int) (atkCx + distance * Math.cos(angle) + driftX);
                int py = (int) (atkCy + distance * Math.sin(angle) + driftY);

                int size = 3 + (i % 4); // Kích cỡ hạt từ 3 đến 6

                // Trộn 3 màu: Trắng, Hồng nhạt, Hồng đậm
                if (i % 3 == 0) g2.setColor(GameUtils.getColor(255, 255, 255, globalAlpha));
                else if (i % 2 == 0) g2.setColor(GameUtils.getColor(255, 182, 193, globalAlpha));
                else g2.setColor(GameUtils.getColor(255, 105, 180, globalAlpha));

                // Vẽ hạt tròn
                g2.fillOval(px - size/2, py - size/2, size, size);

                // Vẽ tia lấp lánh (Sparkle cross) cho một số hạt đặc biệt
                if (i % 5 == 0) {
                    g2.setColor(GameUtils.getColor(255, 255, 255, globalAlpha / 2));
                    g2.drawLine(px - size - 2, py, px + size + 2, py);
                    g2.drawLine(px, py - size - 2, px, py + size + 2);
                }
            }
        }

        // =======================================================
        // TẦNG 3: CÁNH HOA BAY THEO MỤC TIÊU ĐỂ BÁO HIỆU TRÚNG ĐÒN
        // (15 - 80 frame)
        // =======================================================
        if (counter >= 15 && counter < totalDuration) {
            float gatherProgress = (counter - 15) / 65.0f; // 0.0 -> 1.0

            int alpha = 255;
            if (gatherProgress < 0.1f) alpha = (int) (255 * (gatherProgress / 0.1f));
            else if (gatherProgress > 0.8f) alpha = (int) (255 * ((1.0f - gatherProgress) / 0.2f));
            alpha = Math.max(0, Math.min(255, alpha));

            int numPetals = 12; // 12 cánh hoa bay về phía địch
            for (int i = 0; i < numPetals; i++) {
                double initAng = i * (Math.PI * 2 / numPetals);
                int initR = 60 + ((i * 13) % 40);
                int startX = (int) (atkCx + initR * Math.cos(initAng));
                int startY = (int) (atkCy + initR * Math.sin(initAng));

                float flyProg = (gatherProgress * 1.5f) - (i * 0.06f);
                flyProg = Math.max(0, Math.min(1.0f, flyProg));

                // Bay vòng cung tới mục tiêu
                int curX = (int) (startX + (defCx - startX) * flyProg);
                int curY = (int) (startY + (defCy - startY) * flyProg);

                int arc = (int) (Math.sin(flyProg * Math.PI) * 60 * ((i % 2 == 0) ? 1 : -1));
                curY += arc;

                // Xoắn ốc khi tới nơi
                int wobble = (int) (Math.sin(counter * 0.2 + i) * 15);
                curX += wobble;

                // Vẽ Cánh hoa 5 cánh
                java.awt.geom.AffineTransform oldXForm = g2.getTransform();
                g2.translate(curX, curY);
                g2.rotate(counter * 0.15 + i); // Cánh hoa xoay mạnh hơn

                int petalSize = 9;
                g2.setColor(GameUtils.getColor(hotPink.getRed(), hotPink.getGreen(), hotPink.getBlue(), alpha));
                for (int p = 0; p < 5; p++) {
                    double pAng = p * (Math.PI * 2 / 5.0);
                    g2.fillOval((int)(petalSize/2 * Math.cos(pAng)) - petalSize/2,
                            (int)(petalSize/2 * Math.sin(pAng)) - petalSize/2,
                            petalSize, petalSize);
                }

                g2.setColor(GameUtils.getColor(whiteHalo.getRed(), whiteHalo.getGreen(), whiteHalo.getBlue(), alpha));
                g2.fillOval(-petalSize/4, -petalSize/4, petalSize/2, petalSize/2);

                g2.setTransform(oldXForm);
            }
        }
    }

    /// =======================================================
    /// CHIÊU LEER (ID 43) - ÁNH MẮT HÌNH VIÊN ĐẠN (GIẢM DEF)
    /// =======================================================
    public static void drawLeer(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxDuration = 45;
        if (counter > maxDuration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();

        // Mờ dần toàn bộ ở 15 frame cuối
        float globalAlpha = 1.0f;
        if (counter > 30) {
            globalAlpha = 1.0f - (counter - 30) / 15f;
            globalAlpha = Math.max(0f, Math.min(1.0f, globalAlpha));
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));

        // =========================================================
        // GIAI ĐOẠN 1: ĐÔI MẮT QUỶ DỮ XUẤT HIỆN TẠI PHE MÌNH
        // =========================================================
        if (counter < 25) {
            // Mắt sáng lên nhanh và mờ đi từ từ
            float eyeAlpha = (counter < 5) ? (counter / 5f) : (counter > 15 ? 1.0f - (counter - 15) / 10f : 1.0f);
            eyeAlpha = Math.max(0f, Math.min(1.0f, eyeAlpha * globalAlpha));

            if (eyeAlpha > 0) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, eyeAlpha));

                // Vẽ 2 hình tam giác xếch ngược tạo hình mắt Anime đang tức giận
                java.awt.geom.Path2D.Double leftEye = new java.awt.geom.Path2D.Double();
                leftEye.moveTo(atkCx - 30, atkCy - 25); // Góc ngoài cùng trên
                leftEye.lineTo(atkCx - 5, atkCy - 15);  // Góc trong (hướng xuống)
                leftEye.lineTo(atkCx - 15, atkCy - 10); // Góc ngoài cùng dưới
                leftEye.closePath();

                java.awt.geom.Path2D.Double rightEye = new java.awt.geom.Path2D.Double();
                rightEye.moveTo(atkCx + 30, atkCy - 25);
                rightEye.lineTo(atkCx + 5, atkCy - 15);
                rightEye.lineTo(atkCx + 15, atkCy - 10);
                rightEye.closePath();

                // Viền ngoài phát sáng (Glow màu đỏ máu)
                g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(255, 0, 0, 150));
                g2.draw(leftEye);
                g2.draw(rightEye);

                // Lõi mắt đỏ rực
                g2.setColor(Color.RED);
                g2.fill(leftEye);
                g2.fill(rightEye);

                // Đồng tử (Con ngươi) màu trắng chói sáng lườm về phía kẻ địch
                g2.setColor(Color.WHITE);
                g2.fillOval(atkCx - 12, atkCy - 18, 5, 5); // Đồng tử trái
                g2.fillOval(atkCx + 8, atkCy - 18, 5, 5);  // Đồng tử phải
            }
        }

        // =========================================================
        // GIAI ĐOẠN 2: TIA SÁT KHÍ CHIẾU THẲNG VÀO KẺ ĐỊCH
        // =========================================================
        if (counter > 5 && counter < 25) {
            float beamAlpha = 1.0f;
            if (counter > 15) beamAlpha = 1.0f - (counter - 15) / 10f;
            beamAlpha = Math.max(0f, Math.min(1.0f, beamAlpha * globalAlpha));

            if (beamAlpha > 0) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, beamAlpha));

                // Vùng quang phổ nón (Cone) bao trùm kẻ địch
                java.awt.geom.Path2D.Double cone = new java.awt.geom.Path2D.Double();
                cone.moveTo(atkCx - 10, atkCy - 15);
                cone.lineTo(atkCx + 10, atkCy - 15);
                cone.lineTo(defCx + 40, defCy + 20);
                cone.lineTo(defCx - 40, defCy + 20);
                cone.closePath();
                g2.setColor(GameUtils.getColor(255, 50, 50, 60)); // Đỏ mờ ảo
                g2.fill(cone);

                // Hai tia laser sắc lẹm từ 2 mắt phóng tới
                g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(255, 200, 200, 200)); // Trắng hồng sắc nét
                g2.drawLine(atkCx - 10, atkCy - 15, defCx - 20, defCy);
                g2.drawLine(atkCx + 10, atkCy - 15, defCx + 20, defCy);
            }
        }

        // =========================================================
        // GIAI ĐOẠN 3: HIỆU ỨNG "GIẬT MÌNH / HOẢNG SỢ" CỦA KẺ ĐỊCH
        // =========================================================
        if (counter > 10) {
            int impactAge = counter - 10;
            float impactAlpha = 1.0f - (impactAge / 30f);
            impactAlpha = Math.max(0f, Math.min(1.0f, impactAlpha * globalAlpha));

            if (impactAlpha > 0) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, impactAlpha));

                // Các tia nhọn hoắt đâm ngược vào tâm (Thể hiện sự ớn lạnh, giật mình)
                g2.setColor(GameUtils.getColor(200, 220, 255)); // Màu xanh nhạt lạnh lẽo (giảm Def)
                g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                // Mở rộng ra rồi hút hờ vào trong một chút
                int size = 45 + (impactAge < 5 ? impactAge * 2 : 10);
                java.util.Random rand = new java.util.Random(43); // Cố định seed

                for (int i = 0; i < 7; i++) {
                    double angle = Math.toRadians(i * (360/7) + rand.nextInt(20));

                    // Điểm xuất phát (bên ngoài)
                    int sx = defCx + (int)(Math.cos(angle) * size);
                    int sy = defCy + (int)(Math.sin(angle) * size);
                    // Điểm kết thúc (đâm sâu vào trong người địch)
                    int ex = defCx + (int)(Math.cos(angle) * (size * 0.3));
                    int ey = defCy + (int)(Math.sin(angle) * (size * 0.3));

                    // Lớp viền glow xám lạnh
                    g2.setColor(GameUtils.getColor(150, 180, 255, 100));
                    g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(sx, sy, ex, ey);

                    // Lớp lõi sắc bén
                    g2.setColor(GameUtils.getColor(240, 248, 255));
                    g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(sx, sy, ex, ey);
                }
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU GROWL (ID 45) - SÓNG ÂM THANH ÁP ĐẢO (( O ))
    /// =======================================================
    public static void drawGrowl(Graphics2D g2, int cx, int cy, int counter) {
        // Tốc độ mờ dần của sóng âm (tan biến sau khoảng 45 frame)
        float alpha = 1.0f - (counter / 45f);
        if (alpha <= 0.01f) return;

        Composite oldComposite = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Màu trắng bạc đặc trưng của hệ Normal/Sóng âm
        g2.setColor(GameUtils.getColor(240, 248, 255));

        // Vẽ 3 đợt sóng âm liên tiếp nhau
        int numWaves = 3;
        for (int i = 0; i < numWaves; i++) {
            // Tính toán thời gian trễ cho từng đợt sóng (sóng 2 xuất hiện sau sóng 1...)
            int waveCounter = counter - (i * 8);

            if (waveCounter > 0) {
                // Sóng nở to ra theo thời gian
                int radius = 40 + waveCounter * 8;

                // Độ dày của nét vẽ: Lúc đầu rất dày (âm thanh mạnh), to ra thì mỏng dần
                float thickness = Math.max(1f, 10f - (waveCounter * 0.2f));
                g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                // Tạo hiệu ứng rung lắc (wobble) nhẹ do tần số âm thanh
                int wobbleY = (int)(Math.sin(waveCounter * 0.5) * 5);

                // Vẽ cung tròn bên TRÁI (Góc 135 độ, mở rộng 90 độ)
                g2.drawArc(cx - radius/2, cy - radius/2 + wobbleY, radius, radius, 135, 90);

                // Vẽ cung tròn bên PHẢI (Góc -45 độ, mở rộng 90 độ)
                g2.drawArc(cx - radius/2, cy - radius/2 - wobbleY, radius, radius, -45, 90);
            }
        }

        // Vẽ thêm một vài nốt nhạc văng ra để ra dáng "Growl" (Tiếng kêu cute/đe dọa)
        if (counter > 5 && counter < 25) {
            g2.setStroke(new BasicStroke(2));
            java.util.Random rand = new java.util.Random(45);

            for(int j = 0; j < 3; j++) {
                int noteX = cx + (rand.nextInt(80) - 40) + (counter * (rand.nextBoolean() ? 2 : -2));
                int noteY = cy - 30 - counter * 3 + rand.nextInt(20);

                // Vẽ nốt nhạc đơn giản (Ovals + Line)
                g2.fillOval(noteX, noteY, 8, 6);
                g2.drawLine(noteX + 8, noteY + 3, noteX + 8, noteY - 10);
                g2.drawLine(noteX + 8, noteY - 10, noteX + 13, noteY - 5);
            }
        }

        g2.setComposite(oldComposite);
    }

    /// =======================================================
    /// CHIÊU TAIL WHIP (ID 39) - ĐUÔI CÁO CỰC BÔNG XÙ
    /// =======================================================
    public static void drawTailWhip(Graphics2D g2, int cx, int cy, int counter) {
        // 1. KÉO DÀI THỜI GIAN: Tăng từ 45 lên 75 frame để nó vẫy được lâu hơn trước khi mờ đi
        float alpha = Math.max(0, 1.0f - (counter / 75f));
        if (alpha <= 0.01f) return;

        Composite oldComposite = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // 2. GIẢM TỐC ĐỘ VẪY: Giảm hệ số nhân từ 0.6 xuống 0.25
        double wagSpeed = 0.25;
        double wagAngle = Math.sin(counter * wagSpeed) * (Math.PI / 4); // Lắc biên độ 45 độ nhưng rất từ tốn

        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.translate(cx, cy);

        // Giảm độ nảy (wobble) lại cho mượt, không bị giật cục
        int bounceX = (int)(Math.abs(wagAngle) * 10);
        g2.translate(bounceX, 0);
        g2.rotate(wagAngle);

        // [GIỮ NGUYÊN VECTOR VẼ ĐUÔI CÁO BÔNG XÙ]
        java.awt.geom.Path2D.Double tail = new java.awt.geom.Path2D.Double();
        tail.moveTo(0, 0);
        tail.curveTo(-20, -50, -60, -80, 0, -120);
        tail.curveTo(60, -80, 20, -50, 0, 0);
        tail.closePath();

        // TÔ MÀU 3D RADIAL GRADIENT
        Point center = new Point(10, -100);
        float radiusPaint = 80f;
        float[] dist = {0.0f, 0.7f, 1.0f};
        Color[] colors = {
                GameUtils.getColor(255, 255, 255, 255), // Lõi Trắng tinh
                GameUtils.getColor(245, 250, 255, 255), // Lớp bông
                GameUtils.getColor(180, 210, 230, 255)  // Viền bóng
        };

        RadialGradientPaint paint = new RadialGradientPaint(center, radiusPaint, dist, colors);
        g2.setPaint(paint);
        g2.fill(tail);

        // NÉT PHÁC LÔNG XÙ
        g2.setColor(GameUtils.getColor(160, 190, 210));
        g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(-15, -45, 20, 20, 100, 100);
        g2.drawArc(10, -65, 15, 15, -80, 100);

        // NÉT VUNG GIÓ (QUICK SWOOSH) - Đồng bộ tốc độ với đuôi
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (Math.sin(counter * wagSpeed) > 0) {
            g2.drawArc(-90, -80, 70, 70, 130, 70);
            g2.drawArc(-80, -70, 50, 50, 130, 60);
        } else {
            g2.drawArc(30, -80, 70, 70, -20, 70);
            g2.drawArc(30, -70, 50, 50, -10, 60);
        }

        g2.setTransform(oldTx);

        // 3. LÀM CHẬM NHỊP TIM BAY LÊN CHÚT XÍU CHO KHỚP
        java.util.Random rand = new java.util.Random(39);
        for (int i = 0; i < 4; i++) {
            int heartLife = (counter - i * 15); // Dãn khoảng cách tim xuất hiện (từ 10 lên 15)
            if (heartLife > 0 && heartLife < 45) { // Sống lâu hơn chút
                int hx = cx + rand.nextInt(80) - 40;
                int hy = cy - (int)(heartLife * 1.5) + rand.nextInt(20); // Bay chậm lại (nhân 1.5 thay vì 2)

                float hAlpha = Math.max(0, 1.0f - heartLife / 45f) * alpha;
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, hAlpha));
                g2.setColor(GameUtils.getColor(255, 105, 180));

                g2.fillOval(hx, hy, 12, 12);
                g2.fillOval(hx + 12, hy, 12, 12);
                int[] xPts = {hx, hx + 24, hx + 12};
                int[] yPts = {hy + 8, hy + 8, hy + 22};
                g2.fillPolygon(xPts, yPts, 3);
            }
        }
        g2.setComposite(oldComposite);
    }

    /// =======================================================
    /// CHIÊU HARDEN (ID 106) - CỨNG HÓA CHỈ SỐ DEFENSE
    /// =======================================================
    public static void drawHarden(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int maxDuration = 45;
        if (counter > maxDuration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();

        // Hiệu ứng mờ dần về cuối
        float alpha = 1.0f;
        if (counter > 30) {
            alpha = 1.0f - (counter - 30) / 15f;
            alpha = Math.max(0, alpha);
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // =========================================================
        // 1. HIỆU ỨNG CHỚP SÁNG TOÀN THÂN (BODY FLASH)
        // =========================================================
        if (counter < 15) {
            float flashAlpha = (float) Math.abs(Math.sin(counter * 0.5)) * 0.6f;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashAlpha * alpha));
            g2.setColor(Color.WHITE);
            // Vẽ một hình tròn trắng mờ bao quanh vị trí Pokemon để tạo cảm giác phát sáng
            g2.fillOval(atkCx - 80, atkCy - 80, 160, 160);
        }

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // =========================================================
        // 2. LỚP GIÁP LỤC GIÁC (MÀU VÀNG ÓNG - ĐẬM NÉT)
        // =========================================================
        if (counter < 35) {
            // Vòng giáp nở ra rồi co lại nhẹ nhàng
            int radius = 75 + (int)(Math.sin(counter * 0.3) * 8);

            // Vẽ 2 lớp lục giác lồng nhau cho dày dặn
            for (int j = 0; j < 2; j++) {
                int r = radius - (j * 12);
                int[] px = new int[6];
                int[] py = new int[6];
                for (int i = 0; i < 6; i++) {
                    double angle = Math.toRadians(i * 60 - 30);
                    px[i] = atkCx + (int) (Math.cos(angle) * r);
                    py[i] = atkCy + (int) (Math.sin(angle) * r);
                }

                // Viền ngoài: Vàng nghệ đậm cho rõ
                g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(255, 200, 0, 200));
                g2.drawPolygon(px, py, 6);

                // Viền trong: Vàng chói
                g2.setStroke(new BasicStroke(2));
                g2.setColor(Color.YELLOW);
                g2.drawPolygon(px, py, 6);

                // Đổ màu khối (Gradient giả) nếu ở giữa hoạt ảnh
                if (counter > 5 && counter < 30) {
                    g2.setColor(GameUtils.getColor(255, 255, 150, 40));
                    g2.fillPolygon(px, py, 6);
                }
            }
        }

        // =========================================================
        // 3. VỆT SÁNG PHẢN CHIẾU (CHẠY CỰC NHANH)
        // =========================================================
        if (counter > 10 && counter < 30) {
            float progress = (counter - 10) / 20f;
            int xMove = (int)(-120 + progress * 240);

            g2.setStroke(new BasicStroke(25));
            // Trắng xanh tạo cảm giác lạnh lùng của kim loại
            g2.setColor(GameUtils.getColor(200, 240, 255, 180));
            g2.drawLine(atkCx + xMove - 40, atkCy + 60, atkCx + xMove + 40, atkCy - 60);

            // Thêm vệt nhỏ song song
            g2.setStroke(new BasicStroke(8));
            g2.drawLine(atkCx + xMove - 10, atkCy + 60, atkCx + xMove + 70, atkCy - 60);
        }

        // =========================================================
        // 4. CÁC BIỂU TƯỢNG DEFENSE UP (BAY LÊN)
        // =========================================================
        java.util.Random rand = new java.util.Random(106);
        for (int i = 0; i < 5; i++) {
            int pAge = (counter + i * 8) % 30;
            int px = atkCx + (rand.nextInt(100) - 50);
            int py = (atkCy + 50) - (pAge * 5);

            // Vẽ biểu tượng cái khiên nhỏ hoặc hình thoi vàng
            g2.setColor(GameUtils.getColor(255, 215, 0)); // Gold
            g2.fillRect(px, py, 10, 10);
            g2.setColor(Color.WHITE);
            g2.drawRect(px, py, 10, 10);
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU SING (ID 47) - GIAI ĐIỆU RU NGỦ
    /// =======================================================
    public static void drawSing(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int duration = 90; // Kéo dài khoảng 1.5 giây
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Khóa seed để quỹ đạo nốt nhạc không bị giật lag
        java.util.Random rand = new java.util.Random(47);
        int numNotes = 12; // Tổng số nốt nhạc sinh ra

        for (int i = 0; i < numNotes; i++) {
            // Mỗi nốt xuất hiện cách nhau 5 frame
            int spawnTime = i * 5;
            int noteAge = counter - spawnTime;

            if (noteAge > 0 && noteAge < 45) { // Mỗi nốt sống 45 frame
                // 1. Tính toán đường bay thẳng (LERP) từ phe mình sang phe địch
                float progress = Math.min(1.0f, noteAge / 45f);
                int currentX = atkCx + (int)((defCx - atkCx) * progress);
                int currentY = atkCy + (int)((defCy - atkCy) * progress);

                // 2. Tạo quỹ đạo lượn sóng Sin (bay bồng bềnh)
                int waveOffset = rand.nextInt(360); // Lệch pha sóng
                float waveAmplitude = 25f + rand.nextInt(15); // Biên độ sóng
                int waveY = (int)(Math.sin((noteAge * 0.15f) + waveOffset) * waveAmplitude);

                // 3. Phân tán nhẹ các nốt ra xung quanh
                int scatterX = rand.nextInt(40) - 20;

                int px = currentX + scatterX;
                int py = currentY + waveY;

                // 4. Tính toán độ mờ (Sáng lên lúc bay ra, mờ đi lúc chạm đích)
                float alpha = 1.0f;
                if (noteAge < 10) alpha = noteAge / 10f; // Fade in
                else if (noteAge > 30) alpha = 1.0f - (noteAge - 30) / 15f; // Fade out

                alpha = Math.max(0f, Math.min(1.0f, alpha));
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                // 5. Ngẫu nhiên chọn ký tự và màu sắc
                boolean isDoubleNote = rand.nextBoolean();
                String symbol = isDoubleNote ? "♫" : "♪";

                // Random màu hồng hoặc xanh lơ (màu ru ngủ kinh điển)
                Color noteColor = isDoubleNote ? GameUtils.getColor(255, 182, 193) : GameUtils.getColor(135, 206, 250);

                // Vẽ viền Glow nhẹ mờ phía sau
                g2.setFont(new Font("Arial", Font.BOLD, 36)); // Phông chữ to một chút
                g2.setColor(GameUtils.getColor(noteColor.getRed(), noteColor.getGreen(), noteColor.getBlue(), 100));
                g2.drawString(symbol, px - 2, py + 2);

                // Vẽ nốt nhạc chính
                g2.setColor(noteColor);
                g2.drawString(symbol, px, py);
            }
        }

        g2.setComposite(oldComposite);
    }

    /// =======================================================
    /// CHIÊU DEFENSE CURL (ID 111) - CUỘN TRÒN PHÒNG THỦ
    /// =======================================================
    public static void drawDefenseCurl(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int duration = 45; // Kéo dài 45 frame
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Hiệu ứng mờ dần về cuối
        float globalAlpha = 1.0f;
        if (counter > 30) {
            globalAlpha = 1.0f - (counter - 30) / 15f;
            globalAlpha = Math.max(0, globalAlpha);
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));

        // =========================================================
        // 1. CÁC VỆT SÁNG XOẮN ỐC CUỘN VÀO TÂM (CURLING ARCS)
        // =========================================================
        if (counter < 25) {
            float progress = counter / 25f; // Chạy từ 0.0 đến 1.0

            // Bán kính thu nhỏ dần từ 100 về 20
            int radius = (int)(80 * (1.0f - progress)) + 20;

            // Góc xoay tăng liên tục tạo cảm giác cuộn tròn rất nhanh
            double rotation = Math.toRadians(counter * 20);

            java.awt.geom.AffineTransform oldTx = g2.getTransform();
            g2.translate(atkCx, atkCy);
            g2.rotate(rotation);

            // Nét vẽ dày lúc ở ngoài, mỏng dần khi cuộn vào trong
            float strokeWidth = 5f * (1.0f - progress) + 1f;
            g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Màu bạc/xanh lơ nhạt, mờ dần khi chạm tâm
            int arcAlpha = (int)(255 * (1.0f - progress));
            g2.setColor(GameUtils.getColor(200, 220, 240, Math.max(0, arcAlpha)));

            // Vẽ 3 cung tròn (lưỡi liềm) đuổi nhau
            for (int i = 0; i < 3; i++) {
                g2.drawArc(-radius, -radius, radius * 2, radius * 2, i * 120, 70);
            }

            g2.setTransform(oldTx);
        }

        // =========================================================
        // 2. KHIÊN BẢO VỆ HÌNH CẦU BÙNG LÊN (SPHERICAL SHIELD)
        // =========================================================
        if (counter > 15 && counter < 40) {
            float shieldProgress = (counter - 15) / 25f;

            // Bán kính khiên hơi đập nhịp (pulse) nhẹ một cái rồi giữ nguyên
            int shieldRadius = 45 + (int)(Math.sin(shieldProgress * Math.PI) * 8);

            // Độ mờ của khiên sáng lên rồi tắt
            float shieldAlpha = (float)Math.sin(shieldProgress * Math.PI) * 0.7f;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, shieldAlpha * globalAlpha));

            // Lớp Glow (Tỏa sáng ngoài)
            g2.setColor(GameUtils.getColor(150, 200, 255)); // Xanh lơ nhạt
            g2.fillOval(atkCx - shieldRadius, atkCy - shieldRadius, shieldRadius * 2, shieldRadius * 2);

            // Lớp Core (Lõi cứng cáp)
            g2.setColor(GameUtils.getColor(230, 245, 255));
            g2.fillOval(atkCx - shieldRadius + 10, atkCy - shieldRadius + 10, (shieldRadius - 10) * 2, (shieldRadius - 10) * 2);

            // Viền sắc nét bọc ngoài cùng
            g2.setStroke(new BasicStroke(3));
            g2.setColor(Color.WHITE);
            g2.drawOval(atkCx - shieldRadius, atkCy - shieldRadius, shieldRadius * 2, shieldRadius * 2);
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU DISABLE (ID 50) - VÔ HIỆU HÓA / KHÓA CHIÊU
    /// =======================================================
    public static void drawDisable(Graphics2D g2, int defCx, int defCy, int counter) {
        int duration = 50; // Kéo dài 50 frame
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Hiệu ứng mờ dần ở 15 frame cuối
        float alpha = 1.0f;
        if (counter > 35) {
            alpha = Math.max(0f, 1.0f - (counter - 35) / 15f);
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // =========================================================
        // 1. VÒNG TRÒN KHÓA MỤC TIÊU CO RÚT LẠI (LOCK-ON RINGS)
        // =========================================================
        if (counter < 20) {
            float progress = counter / 20f; // Từ 0.0 đến 1.0

            // Bán kính thu nhỏ từ 120 về 0
            int radius = (int)(120 * (1.0f - progress));

            g2.setStroke(new BasicStroke(3));
            // Màu đỏ đậm, càng thu nhỏ càng rõ nét
            g2.setColor(GameUtils.getColor(200, 20, 20, (int)(255 * progress)));

            // Vẽ 2 vòng tròn đồng tâm khóa chặt đối thủ
            g2.drawOval(defCx - radius, defCy - radius, radius * 2, radius * 2);
            g2.drawOval(defCx - radius/2, defCy - radius/2, radius, radius);
        }

        // =========================================================
        // 2. DẤU ẤN CẤM ĐOÁN "X" BÙNG NỔ LÊN (THE RESTRICTION SEAL)
        // =========================================================
        if (counter >= 15) {
            int sealAge = counter - 15;

            // Hiệu ứng "Giật nảy" (Snap): Dấu X hiện ra rất to rồi thu về kích thước chuẩn
            float scale = 1.0f;
            if (sealAge < 5) {
                scale = 1.6f - (sealAge * 0.12f);
            }

            int size = (int)(35 * scale); // Kích thước lõi của dấu X

            // Lớp Glow (Phát sáng ngoài)
            g2.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(255, 0, 0, 80)); // Đỏ mờ
            g2.drawLine(defCx - size, defCy - size, defCx + size, defCy + size);
            g2.drawLine(defCx + size, defCy - size, defCx - size, defCy + size);
            g2.drawOval(defCx - size - 8, defCy - size - 8, (size + 8)*2, (size + 8)*2);

            // Lớp Core (Lõi sắt nét)
            g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(255, 50, 50)); // Đỏ tươi
            g2.drawLine(defCx - size, defCy - size, defCx + size, defCy + size);
            g2.drawLine(defCx + size, defCy - size, defCx - size, defCy + size);
            g2.drawOval(defCx - size - 8, defCy - size - 8, (size + 8)*2, (size + 8)*2);
        }

        // =========================================================
        // 3. TIA NHIỄU SÓNG THẦN KINH (STATIC/GLITCH)
        // =========================================================
        // Xuất hiện liên tục, chớp giật để thể hiện việc bị "chặn kết nối" não bộ
        if (counter >= 15 && counter % 2 == 0) {
            java.util.Random rand = new java.util.Random();
            g2.setColor(GameUtils.getColor(255, 255, 255, 180));
            g2.setStroke(new BasicStroke(2));

            // Vẽ 4 tia nhiễu quét ngang người kẻ địch
            for(int i = 0; i < 4; i++) {
                int yOff = defCy + rand.nextInt(80) - 40;
                int xStart = defCx - 50 - rand.nextInt(20);
                int xEnd = defCx + 50 + rand.nextInt(20);
                // Kẻ ngang hơi chệch lên chệch xuống để giống màn hình bị nhiễu
                g2.drawLine(xStart, yOff, xEnd, yOff + rand.nextInt(10) - 5);
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU FOCUS ENERGY (ID 116) - TẬP TRUNG NĂNG LƯỢNG (BẢN RỰC RỠ)
    /// =======================================================
    public static void drawFocusEnergy(Graphics2D g2, int cx, int cy, int counter) {
        int duration = 50; // Kéo dài 50 frame
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Hiệu ứng mờ dần ở 15 frame cuối để tan biến mượt mà
        float globalAlpha = 1.0f;
        if (counter > 35) {
            globalAlpha = Math.max(0f, 1.0f - (counter - 35) / 15f);
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));

        // =========================================================
        // 1. CÁC TIA NĂNG LƯỢNG HÚT VÀO TÂM (CÓ LÕI SÁNG TRẮNG)
        // =========================================================
        if (counter < 25) {
            java.util.Random rand = new java.util.Random(116);
            for (int i = 0; i < 12; i++) { // Tăng số tia lên 12
                float progress = (counter + rand.nextInt(10)) / 25f;
                if (progress > 1.0f) progress = 1.0f;

                int startDist = 140 + rand.nextInt(50);
                int currentDist = (int)(startDist * (1.0f - progress));

                double angle = rand.nextDouble() * Math.PI * 2;

                int px = cx + (int)(Math.cos(angle) * currentDist);
                int py = cy + (int)(Math.sin(angle) * currentDist);
                int tailX = px + (int)(Math.cos(angle) * 20); // Đuôi tia dài hơn
                int tailY = py + (int)(Math.sin(angle) * 20);

                int alpha = (int)(255 * (1.0f - progress));

                // Lớp Glow (Hào quang Cam Đỏ bọc ngoài)
                g2.setColor(GameUtils.getColor(255, 60, 0, alpha));
                g2.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(px, py, tailX, tailY);

                // Lớp Lõi (Trắng Vàng chói lóa)
                g2.setColor(GameUtils.getColor(255, 255, 180, alpha));
                g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(px, py, tailX, tailY);
            }
        }

        // =========================================================
        // 2. LUỒNG KHÍ BÙNG NỔ (AURA BURST + GLOW TỎA TRÒN)
        // =========================================================
        if (counter > 15 && counter < 45) {
            float burstProgress = (counter - 15) / 30f;
            float auraAlpha = (float) Math.sin(burstProgress * Math.PI);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, auraAlpha * globalAlpha));

            int auraWidth = 80 + (int)(Math.sin(counter * 0.6) * 12);
            int auraHeight = 130 + (counter * 3);

            // [NÂNG CẤP] Đổ Gradient tỏa hào quang chói mắt đằng sau
            int glowRadius = auraHeight;
            RadialGradientPaint auraGlow = new RadialGradientPaint(
                    new Point(cx, cy), glowRadius,
                    new float[]{0.0f, 0.3f, 1.0f},
                    new Color[]{
                            GameUtils.getColor(255, 255, 255, 220), // Lõi Trắng rực
                            GameUtils.getColor(255, 150, 0, 120),   // Quầng Vàng Cam
                            GameUtils.getColor(255, 50, 0, 0)       // Mờ dần ra Đỏ rồi biến mất
                    }
            );
            g2.setPaint(auraGlow);
            g2.fillOval(cx - glowRadius, cy - glowRadius, glowRadius * 2, glowRadius * 2);

            // Vẽ đường khối cột khí (Aura) bọc sát cơ thể
            java.awt.geom.Path2D.Double aura = new java.awt.geom.Path2D.Double();
            aura.moveTo(cx, cy - auraHeight/2);
            aura.curveTo(cx + auraWidth/2, cy - auraHeight/4, cx + auraWidth/2, cy + auraHeight/4, cx, cy + auraHeight/2);
            aura.curveTo(cx - auraWidth/2, cy + auraHeight/4, cx - auraWidth/2, cy - auraHeight/4, cx, cy - auraHeight/2);

            g2.setColor(GameUtils.getColor(255, 220, 50, 180)); // Màu Vàng óng rực
            g2.fill(aura);

            g2.setColor(GameUtils.getColor(255, 80, 0, 240)); // Viền ngoài đỏ cam gắt
            g2.setStroke(new BasicStroke(5));
            g2.draw(aura);
        }

        // =========================================================
        // 3. HẠT KIẾM TÍNH BẮN LÊN (POWER SPARKS)
        // =========================================================
        if (counter > 20) {
            java.util.Random rand2 = new java.util.Random(117);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));

            for (int i = 0; i < 10; i++) { // Tăng lượng tia lửa lên 10
                int pAge = counter - 20 - rand2.nextInt(12);
                if (pAge > 0) {
                    int px = cx + rand2.nextInt(100) - 50; // Bay tản rộng hơn
                    int py = cy + 50 - (pAge * 6); // Tốc độ văng lên nhanh hơn

                    int size = 5 + rand2.nextInt(5); // Tia lửa to hơn

                    // Viền chớp tắt (Cam khét)
                    if (pAge % 4 < 2) {
                        g2.setColor(GameUtils.getColor(255, 80, 0, 200));
                        g2.fillOval(px - 4, py - 4, size + 8, size + 8);
                    }

                    // Lõi tia lửa (Trắng chói)
                    g2.setColor(GameUtils.getColor(255, 255, 255));
                    g2.fillOval(px, py, size, size);
                }
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU SUPERSONIC (ID 48) - SÓNG SIÊU ÂM
    /// =======================================================
    public static void drawSupersonic(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int duration = 60; // Kéo dài 60 frame (1 giây)
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Tính toán góc bắn (Từ kẻ ra đòn -> Kẻ bị đánh)
        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);

        // =========================================================
        // 1. NHỮNG VÒNG SÓNG ÂM BAY ĐI (Frame 0 - 45)
        // =========================================================
        int numWaves = 5; // Bắn ra 5 đợt sóng
        for (int i = 0; i < numWaves; i++) {
            int delay = i * 6; // Mỗi đợt cách nhau 6 frame
            int age = counter - delay;

            if (age > 0 && age < 30) {
                float progress = age / 30f; // Tiến trình bay 0.0 -> 1.0

                // Tọa độ hiện tại trên đường bay
                int curX = (int) (atkCx + (defCx - atkCx) * progress);
                int curY = (int) (atkCy + (defCy - atkCy) * progress);

                // Kích thước sóng âm to dần khi bay
                int radius = (int) (20 + progress * 100);

                // Hiệu ứng mờ dần
                float alpha = 1.0f - progress;
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                // Cài đặt ma trận xoay để vòng cung luôn hướng về phía địch
                java.awt.geom.AffineTransform oldTx = g2.getTransform();
                g2.translate(curX, curY);
                g2.rotate(angle);

                // Vẽ sóng âm (Màu Xanh ngọc - Cyan)
                g2.setColor(GameUtils.getColor(100, 220, 255));
                g2.setStroke(new BasicStroke(5 + (1f - progress) * 5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                // Vẽ cung tròn (Arc) mở góc 100 độ hướng về phía trước
                g2.drawArc(-radius / 2, -radius / 2, radius, radius, -50, 100);

                // Lớp sóng phụ bên trong màu trắng xanh (tạo độ dày cho âm thanh)
                g2.setColor(GameUtils.getColor(220, 250, 255));
                g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(-radius / 2 + 8, -radius / 2 + 8, radius - 16, radius - 16, -40, 80);

                g2.setTransform(oldTx); // Trả lại ma trận cũ
            }
        }

        // =========================================================
        // 2. HIỆU ỨNG LÙNG BÙNG LỖ TAI TẠI ĐÍCH ĐẾN (Frame 20 - 60)
        // =========================================================
        if (counter > 20) {
            float hitAlpha = 1.0f - (counter - 20) / 40f;
            hitAlpha = Math.max(0, Math.min(1, hitAlpha));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, hitAlpha));

            // Hiệu ứng rung lắc (Shake) điên cuồng bằng hàm Sin/Cos
            int shakeX = (int)(Math.sin(counter * 1.5) * 6);
            int shakeY = (int)(Math.cos(counter * 1.3) * 6);

            g2.setStroke(new BasicStroke(3));
            g2.setColor(GameUtils.getColor(255, 255, 100)); // Màu vàng báo hiệu trạng thái lú lẫn

            // Vẽ 2 vòng tròn ảo ảnh giật lag lảo đảo quanh kẻ địch
            g2.drawOval(defCx - 30 + shakeX, defCy - 30 + shakeY, 60, 60);
            g2.drawOval(defCx - 45 - shakeX, defCy - 45 - shakeY, 90, 90);
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU ENCORE (ID 227) - SÂN KHẤU VỖ TAY
    /// =======================================================
    public static void drawEncore(Graphics2D g2, int defCx, int defCy, int counter) {
        int duration = 60; // 1 giây
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Hiệu ứng mờ dần ở đầu và cuối (Fade in / Fade out)
        float lightAlpha = 1.0f;
        if (counter < 10) lightAlpha = counter / 10f;
        if (counter > 50) lightAlpha = (60 - counter) / 10f;

        // =========================================================
        // 1. ÁNH ĐÈN SÂN KHẤU (SPOTLIGHT) TỪ TRÊN CHIẾU XUỐNG
        // =========================================================
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, lightAlpha * 0.4f));
        g2.setColor(GameUtils.getColor(255, 240, 100)); // Màu vàng nhạt

        // Vẽ chùm sáng hình thang (từ trên nhỏ, tỏa to dần xuống dưới)
        int[] sx = {defCx - 70, defCx + 70, defCx + 20, defCx - 20};
        int[] sy = {defCy + 60, defCy + 60, defCy - 150, defCy - 150};
        g2.fillPolygon(sx, sy, 4);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, lightAlpha));

        // =========================================================
        // 2. HAI BÀN TAY VỖ VÀO NHAU (CLAPPING)
        // =========================================================
        // Nhịp vỗ tay dập dồn ~3 lần trong 60 frame nhờ hàm cos
        float clapWave = (float) Math.abs(Math.cos(counter * 0.25));
        int handDist = 15 + (int)(clapWave * 45); // Khoảng cách từ tâm đến mỗi bàn tay

        // NẾU TAY VỪA ĐẬP VÀO NHAU (Khoảng cách hẹp) -> TẠO HIỆU ỨNG SÓNG ÂM
        if (handDist < 25) {
            g2.setColor(GameUtils.getColor(255, 255, 0, 150));
            int popSize = 40 + (25 - handDist) * 2;
            g2.fillOval(defCx - popSize/2, defCy - popSize/2, popSize, popSize);
        }

        // Vẽ tay trái (isRight = false)
        drawCartoonGlove(g2, defCx - handDist, defCy, false);
        // Vẽ tay phải (isRight = true)
        drawCartoonGlove(g2, defCx + handDist, defCy, true);

        // =========================================================
        // 3. NỐT NHẠC BAY LÊN (ÂM THANH VUI NHỘN)
        // =========================================================
        g2.setFont(new Font("Arial", Font.BOLD, 24));

        // Nốt nhạc 1 (Màu hồng)
        g2.setColor(GameUtils.getColor(255, 100, 150));
        int noteY1 = defCy - 30 - (counter);
        int noteX1 = defCx - 40 - (int)(Math.sin(counter * 0.1) * 15); // Lắc lư sang 2 bên
        if(counter > 10) g2.drawString("♪", noteX1, noteY1);

        // Nốt nhạc 2 (Màu xanh dương bay lên chậm hơn)
        g2.setColor(GameUtils.getColor(100, 200, 255));
        int noteY2 = defCy - 10 - (counter);
        int noteX2 = defCx + 30 + (int)(Math.sin(counter * 0.15) * 15);
        if(counter > 20) g2.drawString("♫", noteX2, noteY2);

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// SCREECH (TIẾNG THÉT - ID 103)
    /// Hiệu ứng: Các sóng âm hình bán nguyệt sắc bén bắn ra liên tục
    /// =======================================================
    public static void drawScreech(Graphics2D g2, int startX, int startY, int endX, int endY, int counter) {
        // Tính toán góc bắn sóng âm từ Kẻ tấn công -> Kẻ bị tấn công
        double angle = Math.atan2(endY - startY, endX - startX);

        // Cường độ dao động của sóng âm (càng rung càng chói tai)
        int wobble = (int) (Math.sin(counter * 0.8) * 8);

        // Vẽ 3 đợt sóng âm liên tiếp đuổi theo nhau
        for (int i = 0; i < 3; i++) {
            // Mỗi đợt sóng sẽ trễ hơn đợt trước một chút để tạo thành chuỗi
            int waveTime = counter - (i * 8);
            if (waveTime < 0 || waveTime > 40) continue; // Vòng đời của 1 sóng là 40 frames

            // Tính toán vị trí hiện tại của sóng âm trên đường bay
            float progress = waveTime / 30f; // Sóng bay mất 30 frame để đến đích
            int currentX = (int) (startX + (endX - startX) * progress);
            int currentY = (int) (startY + (endY - startY) * progress) + wobble;

            // Tính toán độ lớn và độ mờ của sóng
            int size = 20 + waveTime * 2; // Sóng to dần khi bay
            int alpha = 255 - (waveTime * 6); // Sóng mờ dần
            if (alpha < 0) alpha = 0;
            if (alpha > 255) alpha = 255;

            // Phối màu chói lóa (Đỏ/Vàng/Trắng xen kẽ)
            Color waveColor;
            if (i == 0) waveColor = GameUtils.getColor(255, 50, 50, alpha);       // Đỏ chói
            else if (i == 1) waveColor = GameUtils.getColor(255, 255, 50, alpha); // Vàng khè
            else waveColor = GameUtils.getColor(255, 255, 255, alpha);            // Trắng lóa

            g2.setColor(waveColor);

            // Thiết lập độ sắc nét cho gợn sóng
            g2.setStroke(new BasicStroke(4f + (i * 1.5f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Lưu lại Transform cũ để không làm xoay cả bàn đấu
            java.awt.geom.AffineTransform oldTransform = g2.getTransform();

            // Xoay bản vẽ hướng thẳng vào mặt mục tiêu
            g2.translate(currentX, currentY);
            g2.rotate(angle);

            // Vẽ gợn sóng bán nguyệt (Arc)
            // Arc2D(x, y, width, height, startAngle, arcAngle, closure)
            g2.drawArc(-size / 2, -size / 2, size, size, -60, 120);

            // Vẽ thêm vài gai nhọn đâm ra từ sóng âm để tăng độ chói tai
            if (waveTime % 4 < 2) {
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(size/2, -size/3, size/2 + 15, -size/2); // Gai trên
                g2.drawLine(size/2, size/3, size/2 + 15, size/2);   // Gai dưới
                g2.drawLine(size/2 + 5, 0, size/2 + 25, 0);         // Gai giữa
            }

            // Trả lại Transform cũ
            g2.setTransform(oldTransform);
        }

        // Hiệu ứng "đau màng nhĩ" trên mặt nạn nhân khi sóng chạm tới
        if (counter > 20 && counter < 40) {
            int hurtAlpha = (int) (Math.abs(Math.sin(counter * 0.5)) * 150);
            g2.setColor(GameUtils.getColor(255, 0, 0, hurtAlpha));
            g2.fillOval(endX - 30, endY - 30, 60, 60);
        }
    }

    /// =======================================================
    /// ID 74: GROWTH (PHÁT TRIỂN / QUANG HỢP)
    /// Hiệu ứng: Cột hào quang xanh lá bốc lên từ lòng đất kèm theo
    /// các hạt ánh sáng mặt trời bay vút lên cao.
    /// =======================================================
    public static void drawGrowth(Graphics2D g2, int atkCx, int atkCy, int counter) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int totalFrames = 45; // Kéo dài 45 frame để nhìn đã mắt

        if (counter < totalFrames) {
            float prog = counter / (float)totalFrames; // 0.0 -> 1.0

            // ==========================================
            // 1. CỘT SÁNG HÀO QUANG (PILLAR OF LIGHT)
            // Bốc từ dưới chân lên trên, mờ dần theo hình Sin
            // ==========================================
            int alphaAura = (int)(160 * Math.sin(prog * Math.PI));
            alphaAura = Math.max(0, Math.min(255, alphaAura));

            // Vòng ngoài màu Xanh đọt chuối (Lime Green)
            g2.setColor(GameUtils.getColor(50, 205, 50, alphaAura));
            int auraW = 80 + (int)(prog * 30); // Phình to bề ngang theo thời gian
            int auraH = (int)(160 * prog);     // Bốc cao dần lên

            // Vẽ Elip từ chân Pokémon kéo dài lên đầu
            g2.fillOval(atkCx - auraW/2, atkCy + 40 - auraH, auraW, auraH);

            // Lõi trong màu Vàng nắng (Gold)
            g2.setColor(GameUtils.getColor(255, 215, 0, alphaAura));
            g2.fillOval(atkCx - auraW/4, atkCy + 40 - auraH, auraW/2, auraH);

            // ==========================================
            // 2. HẠT NĂNG LƯỢNG BAY TỪ DƯỚI LÊN (RISING ORBS)
            // ==========================================
            int numOrbs = 20;
            for(int i = 0; i < numOrbs; i++) {
                // Từng hạt xuất hiện so le nhau
                float orbProg = (counter - i * 1.5f) / 25.0f;

                if (orbProg > 0 && orbProg < 1.0f) {
                    int alphaOrb = (int)(255 * Math.sin(orbProg * Math.PI));
                    alphaOrb = Math.max(0, Math.min(255, alphaOrb));

                    // Tọa độ bay từ lòng đất (atkCy + 60) vút lên cao (atkCy - 80)
                    int startY = atkCy + 60;
                    int endY = atkCy - 80 - (i * 5);
                    int orbY = startY + (int)((endY - startY) * orbProg);

                    // Các hạt tản ra 2 bên theo đường zích zắc nhẹ
                    int spread = (i % 2 == 0 ? 1 : -1) * (15 + (i * 7) % 40);
                    int orbX = atkCx + spread + (int)(Math.sin(orbProg * Math.PI * 2 + i) * 15);

                    int size = 5 + (i % 5);

                    // Trộn 3 màu: Vàng Gold, Xanh Lục, Trắng
                    if (i % 3 == 0) g2.setColor(GameUtils.getColor(255, 215, 0, alphaOrb));
                    else if (i % 2 == 0) g2.setColor(GameUtils.getColor(124, 252, 0, alphaOrb)); // Lawn Green
                    else g2.setColor(GameUtils.getColor(255, 255, 255, alphaOrb));

                    g2.fillOval(orbX - size/2, orbY - size/2, size, size);

                    // Vẽ tia lấp lánh (Sparkle cross) cho các hạt bự
                    if (i % 4 == 0) {
                        g2.setColor(GameUtils.getColor(255, 255, 255, alphaOrb / 2));
                        g2.drawLine(orbX - size - 2, orbY, orbX + size + 2, orbY);
                        g2.drawLine(orbX, orbY - size - 2, orbX, orbY + size + 2);
                    }
                }
            }

            // ==========================================
            // 3. VÒNG SÓNG BÙNG NỔ KHI ĐẠT ĐỈNH (PULSE RING)
            // ==========================================
            if (counter > 25 && counter < 40) {
                float pulseProg = (counter - 25) / 15.0f;
                int pAlpha = (int)(200 * (1.0f - pulseProg));
                pAlpha = Math.max(0, Math.min(255, pAlpha));

                int pSize = (int)(100 + 150 * pulseProg);

                // Sóng màu vàng chanh chói lóa
                g2.setColor(GameUtils.getColor(173, 255, 47, pAlpha)); // GreenYellow
                g2.setStroke(new BasicStroke(4.0f * (1.0f - pulseProg)));
                g2.drawOval(atkCx - pSize/2, atkCy - pSize/2, pSize, pSize);
            }
        }
    }

    /// =======================================================
    /// ID 108: SMOKESCREEN (MÀN KHÓI)
    /// Hiệu ứng: Phun một luồng khói đen lao tới mục tiêu,
    /// bùng lên thành đám mây mù mịt che khuất tầm nhìn.
    /// =======================================================
    public static void drawSmokescreen(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Kéo dài chiêu lên 90 frame để tàn khói có thời gian bay lơ lửng
        int totalFrames = 90;
        if (counter >= totalFrames) return;

        // ==========================================
        // GIAI ĐOẠN 1: PHUN LUỒNG KHÓI BAY TỚI (0 - 20 frame)
        // ==========================================
        if (counter < 20) {
            float prog = counter / 20.0f; // 0.0 -> 1.0
            int numTrail = 6;

            for (int i = 0; i < numTrail; i++) {
                float trailProg = prog - (i * 0.1f);

                if (trailProg > 0 && trailProg <= 1.0f) {
                    int tx = (int) (atkCx + (defCx - atkCx) * trailProg);
                    int ty = (int) (atkCy + (defCy - atkCy) * trailProg);

                    int wobble = (int) (Math.sin(counter * 0.8 + i) * 15);
                    ty += wobble;

                    int size = 20 + (i * 6) + (int)(trailProg * 20);
                    int alpha = Math.max(0, Math.min(255, 220 - (i * 30)));

                    g2.setColor(GameUtils.getColor(40, 40, 40, alpha));
                    g2.fillOval(tx - size/2, ty - size/2, size, size);
                    g2.setColor(GameUtils.getColor(90, 90, 90, alpha));
                    g2.fillOval(tx - size/3, ty - size/3, size*2/3, size*2/3);
                }
            }
        }

        // ==========================================
        // GIAI ĐOẠN 2: ĐÁM MÂY MÙ MỊT TRÙM KÍN ĐỐI THỦ (10 - 60 frame)
        // ==========================================
        if (counter >= 10 && counter < 60) {
            float cloudProg = (counter - 10) / 50.0f; // 0.0 -> 1.0

            int alpha;
            if (cloudProg < 0.2f) alpha = (int) (230 * (cloudProg / 0.2f));
            else if (cloudProg > 0.6f) alpha = (int) (230 * (1.0f - (cloudProg - 0.6f) / 0.4f)); // Tan nhanh hơn 1 chút để nhường chỗ cho tàn dư
            else alpha = 230;

            alpha = Math.max(0, Math.min(255, alpha));

            int numClouds = 15;
            for (int i = 0; i < numClouds; i++) {
                double angle = i * (Math.PI * 2 / numClouds) + (cloudProg * 1.5);
                int dist = (int) (50 * Math.sin(cloudProg * Math.PI / 2) + (i % 4) * 15);

                int cx = (int) (defCx + dist * Math.cos(angle));
                int cy = (int) (defCy + dist * Math.sin(angle)) - (int)(cloudProg * 40);

                int size = (int) (60 + 70 * Math.sin(cloudProg * Math.PI)) + (i % 3) * 20;

                if (i % 3 == 0) g2.setColor(GameUtils.getColor(25, 25, 25, alpha));
                else if (i % 2 == 0) g2.setColor(GameUtils.getColor(70, 70, 70, alpha));
                else g2.setColor(GameUtils.getColor(110, 110, 110, alpha));

                g2.fillOval(cx - size/2, cy - size/2, size, size);
            }
        }

        // ==========================================
        // GIAI ĐOẠN 3: TÀN DƯ MÀN KHÓI (RESIDUE) LƠ LỬNG RỒI TAN GIAO (30 - 90 frame)
        // Bắt đầu hiện ra khi đám mây chính đang tan
        // ==========================================
        if (counter >= 30) {
            float resProg = (counter - 30) / 60.0f; // 0.0 -> 1.0

            // Tàn khói mờ dần về 0 khi kết thúc chiêu
            int resAlpha = (int)(180 * (1.0f - resProg));
            resAlpha = Math.max(0, Math.min(255, resAlpha));

            // 1. TÀN KHÓI MỎNG BAY LÀ LÀ (Wisps)
            int numWisps = 8;
            for(int i = 0; i < numWisps; i++) {
                // Tản mạn xung quanh đối thủ
                int offsetX = (int)(Math.cos(i * 2.0) * 60);
                int offsetY = (int)(Math.sin(i * 2.0) * 30);

                // Bốc lên lượn lờ (Drift up)
                int driftX = (int)(Math.sin(counter * 0.08 + i) * 25);
                int driftY = (int)(resProg * -80); // Bốc lên cao 80px

                int cx = defCx + offsetX + driftX;
                int cy = defCy + offsetY + driftY;
                int size = 40 + (i * 15); // Khói loãng to bản

                // Trộn màu xám nhạt và xám đen trong suốt
                if (i % 2 == 0) g2.setColor(GameUtils.getColor(80, 80, 80, resAlpha / 2));
                else g2.setColor(GameUtils.getColor(40, 40, 40, resAlpha / 2));

                g2.fillOval(cx - size/2, cy - size/2, size, size);
            }

            // 2. MẠT THAN/TÀN TRO BAY TUNG TÓE (Ash Particles)
            int numAsh = 20;
            for(int i = 0; i < numAsh; i++) {
                // Phân bố bán kính ngẫu nhiên
                double aAngle = (i * 137.5) * Math.PI / 180.0;
                int startR = 20 + (i * 5) % 60;

                int aX = (int)(defCx + startR * Math.cos(aAngle));
                int aY = (int)(defCy + startR * Math.sin(aAngle));

                // Mạt tro bay hỗn loạn theo chiều gió (bay xéo lên trên)
                int aDriftX = (int)(Math.cos(counter * 0.1 + i) * 30) - (int)(resProg * 40);
                int aDriftY = (int)(Math.sin(counter * 0.1 + i) * 20) - (int)(resProg * 100);

                int finalX = aX + aDriftX;
                int finalY = aY + aDriftY;
                int aSize = 2 + (i % 4); // Hạt li ti 2-5px

                // Tro tàn màu đen kịt
                g2.setColor(GameUtils.getColor(20, 20, 20, resAlpha));
                g2.fillOval(finalX, finalY, aSize, aSize);
            }
        }
    }

    /// =======================================================
    /// ID 184: SCARY FACE (MẶT QUỶ ĐÁNG SỢ)
    /// Hiệu ứng: Hiện ra đôi mắt quỷ khổng lồ đỏ rực trên không,
    /// sau đó phóng luồng sát khí tím đen dọa nạt đối thủ.
    /// =======================================================
    public static void drawScaryFace(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int totalFrames = 65;
        if (counter >= totalFrames) return;

        // Vị trí tâm của Khuôn mặt quỷ (Nổi lơ lửng trên đầu kẻ tấn công)
        int faceX = atkCx;
        int faceY = atkCy - 50;

        // ==========================================
        // GIAI ĐOẠN 1: MẶT QUỶ HIỆN HÌNH (0 - 35 frame)
        // ==========================================
        if (counter < 45) {
            float glareProg = counter / 30.0f; // Đạt max ở frame 30
            if (glareProg > 1.0f) glareProg = 1.0f;

            // 1. Quầng tối áp bức (Dark Aura) bao quanh kẻ tấn công
            int auraAlpha = (int) (150 * glareProg);
            if (counter > 35) auraAlpha = (int) (150 * (45 - counter) / 10.0f); // Mờ dần khi phóng sát khí
            auraAlpha = Math.max(0, Math.min(255, auraAlpha));

            g2.setColor(GameUtils.getColor(20, 10, 30, auraAlpha)); // Tím đen xịt
            int auraSize = 150 + (int)(glareProg * 50);
            g2.fillOval(faceX - auraSize/2, faceY - auraSize/2, auraSize, auraSize);

            // 2. Đôi mắt quỷ (Demon Eyes) - Sáng rực rỡ
            int eyeAlpha = (int) (255 * glareProg);
            if (counter > 35) eyeAlpha = (int) (255 * (45 - counter) / 10.0f);
            eyeAlpha = Math.max(0, Math.min(255, eyeAlpha));

            // Hiệu ứng hù dọa (Mắt giật to lên ở frame 25)
            float eyeScale = 1.0f;
            if (counter >= 25 && counter <= 28) eyeScale = 1.3f; // Giật thót

            int eyeWidth = (int)(40 * eyeScale);
            int eyeHeight = (int)(25 * eyeScale);
            int eyeOffset = 35; // Khoảng cách giữa 2 mắt

            java.awt.geom.AffineTransform oldXForm = g2.getTransform();

            // VẼ MẮT TRÁI (Lưu ý: Mắt trái xếch chéo xuống bên phải)
            g2.translate(faceX - eyeOffset, faceY);
            g2.rotate(Math.toRadians(20)); // Xếch 20 độ tạo vẻ giận dữ
            drawAngryEye(g2, eyeWidth, eyeHeight, eyeAlpha);
            g2.setTransform(oldXForm);

            // VẼ MẮT PHẢI (Lưu ý: Mắt phải xếch chéo xuống bên trái)
            g2.translate(faceX + eyeOffset, faceY);
            g2.rotate(Math.toRadians(-20)); // Xếch ngược lại -20 độ
            drawAngryEye(g2, eyeWidth, eyeHeight, eyeAlpha);
            g2.setTransform(oldXForm);
        }

        // ==========================================
        // GIAI ĐOẠN 2: PHÓNG SÁT KHÍ VÀ VA CHẠM (25 - 65 frame)
        // ==========================================
        if (counter >= 25) {
            float shockProg = (counter - 25) / 20.0f; // 0.0 -> 1.0, bay tới đích ở frame 45

            if (shockProg <= 1.0f) {
                // Luồng sát khí bay hình răng cưa
                int curX = (int) (faceX + (defCx - faceX) * shockProg);
                int curY = (int) (faceY + (defCy - faceY) * shockProg);

                int wobble = (int)(Math.sin(counter * 1.5) * 20); // Giật cục lộn xộn

                int size = 50 + (int)(shockProg * 40);

                g2.setColor(GameUtils.getColor(75, 0, 130, 200)); // Tím Indigo đậm
                g2.fillOval(curX - size/2, curY + wobble - size/2, size, size);
                g2.setColor(GameUtils.getColor(0, 0, 0, 200)); // Lõi đen
                g2.fillOval(curX - size/3, curY - wobble - size/3, size*2/3, size*2/3);
            }

            // ==========================================
            // GIAI ĐOẠN 3: NỔ SÁT KHÍ TRÙM LÊN ĐỊCH (45 - 65 frame)
            // ==========================================
            if (counter > 45) {
                float blastProg = (counter - 45) / 20.0f;
                int blastAlpha = (int)(255 * (1.0f - blastProg));
                blastAlpha = Math.max(0, Math.min(255, blastAlpha));

                // 3 vòng tròn tím đen bung ra dọa nạt
                g2.setStroke(new BasicStroke(8.0f * (1.0f - blastProg)));
                for(int i = 0; i < 3; i++) {
                    int r = (int)(40 + 150 * blastProg) + (i * 30);

                    if (i == 0) g2.setColor(GameUtils.getColor(0, 0, 0, blastAlpha));
                    else if (i == 1) g2.setColor(GameUtils.getColor(138, 43, 226, blastAlpha)); // Blue Violet
                    else g2.setColor(GameUtils.getColor(75, 0, 130, blastAlpha));

                    // Méo mó một chút cho đáng sợ
                    int distort = (int)(Math.sin(counter + i) * 10);
                    g2.drawOval(defCx - r/2 + distort, defCy - r/2 - distort, r, r);
                }

                // Vài bóng ma/sọ dừa li ti bay tản ra (tạo hiệu ứng hoảng loạn)
                g2.setColor(GameUtils.getColor(50, 50, 50, blastAlpha));
                for(int j = 0; j < 6; j++) {
                    double ang = j * (Math.PI * 2 / 6.0) + (blastProg * 2.0);
                    int d = (int)(30 + 80 * blastProg);
                    int px = defCx + (int)(d * Math.cos(ang));
                    int py = defCy + (int)(d * Math.sin(ang));
                    g2.fillOval(px - 6, py - 6, 12, 12);
                }
            }
        }
    }

    /// =======================================================
    /// VẼ KHIÊN NĂNG LƯỢNG CHO PROTECT / DETECT
    /// =======================================================
    public static void drawProtect(Graphics2D g2, Rectangle targetRect, int counter) {
        // Lấy tâm của Pokemon xài chiêu
        int cx = targetRect.x + targetRect.width / 2;
        int cy = targetRect.y + targetRect.height / 2;

        // Đường kính của khiên sẽ bao trọn lấy Pokemon
        int maxRadius = Math.max(targetRect.width, targetRect.height) + 30;

        // Xử lý Fade in (hiện ra) và Fade out (biến mất)
        float alpha = 1.0f;
        if (counter < 10) {
            alpha = counter / 10f; // Bơm màng chắn lên từ từ trong 10 frame đầu
        } else if (counter > 45) {
            alpha = Math.max(0f, (60 - counter) / 15f); // Tan biến trong 15 frame cuối
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Tạo hiệu ứng nhịp đập (Pulsating) của màng năng lượng
        double pulse = Math.sin(counter * 0.4) * 8;
        int currentRadius = (int) (maxRadius + pulse);

        // 1. Vẽ quầng sáng lục lọi mờ ảo bên ngoài (Cyan nhạt)
        g2.setColor(GameUtils.getColor(0, 255, 255, 80));
        g2.fillOval(cx - currentRadius / 2, cy - currentRadius / 2, currentRadius, currentRadius);

        // 2. Vẽ viền khiên sắc nét (Cyan đậm / Trắng)
        g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(GameUtils.getColor(150, 255, 255, 220));
        g2.drawOval(cx - currentRadius / 2 + 5, cy - currentRadius / 2 + 5, currentRadius - 10, currentRadius - 10);

        // 3. Vẽ 2 dải sáng chạy dọc viền khiên để tạo độ bóng 3D
        g2.setStroke(new BasicStroke(3));
        g2.setColor(Color.WHITE);
        // Dải sáng góc trên bên phải
        g2.drawArc(cx - currentRadius / 2 + 10, cy - currentRadius / 2 + 10, currentRadius - 20, currentRadius - 20, 45, 60);
        // Dải sáng góc dưới bên trái
        g2.drawArc(cx - currentRadius / 2 + 10, cy - currentRadius / 2 + 10, currentRadius - 20, currentRadius - 20, 225, 60);
    }

    /// =======================================================
    /// DOUBLE TEAM (104) - PHÂN THÂN ẢO ẢNH TỐC ĐỘ CAO
    /// =======================================================
    public static void drawDoubleTeam(Graphics2D g2, int cx, int cy, int counter, SpriteAnim pokemonSprite) {
        // Nếu không có ảnh thì chịu, không vẽ được
        if (pokemonSprite == null) return;

        // Hiệu ứng kéo dài 60 frame, mờ dần toàn bộ ở 15 frame cuối
        float globalAlpha = (counter < 45) ? 1.0f : Math.max(0f, (60 - counter) / 15f);
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));

        // Lấy kích thước ảnh để căn giữa
        int spriteW = pokemonSprite.getCurrentFrame().getWidth();
        int spriteH = pokemonSprite.getCurrentFrame().getHeight();
        // Tọa độ góc trên bên trái để vẽ ảnh căn giữa tại cx, cy
        int drawX = cx - spriteW / 2;
        int drawY = cy - spriteH / 2;

        // Khoảng cách bóng trượt ra xa tối đa (Pixel)
        int maxOffset = 60;
        float progress = 0f;

        // 🛠️ ĐỊNH NGHĨA CÁC GIAI ĐOẠN ĐỘNG TÁC
        if (counter < 15) {
            // Giai đoạn 1 (0-15): Trượt 2 bóng ra 2 bên mượt mà (Easing out)
            progress = counter / 15f;
            progress = (float)Math.sin(progress * Math.PI / 2);
        } else if (counter < 40) {
            // Giai đoạn 2 (15-40): Giữ nguyên vị trí tách bóng để "lừa tình"
            progress = 1f;
        } else {
            // Giai đoạn 3 (40-50): Thu bóng về cực nhanh (10 frame)
            progress = 1f - ((counter - 40) / 10f);
            progress = Math.max(0f, progress);
        }

        // Tính khoảng cách hiện tại của tàn ảnh
        int currentOffset = (int)(maxOffset * progress);

        // Hiệu ứng nhấp nháy (Blink) của tàn ảnh để tạo cảm giác "ảo" (Tốc độ nháy cực nhanh)
        // Mỗi 2 frame nháy 1 lần. Lúc thu về (counter > 40) thì hiện rõ luôn.
        boolean isCloneVisible = (counter % 2 == 0) || (counter > 40);

        // -------------------------------------------------------
        // 1. VẼ 2 TÀN ẢNH (AFTERIMAGES) - CHỈ VẼ KHI ĐANG TÁCH BÓNG
        // -------------------------------------------------------
        if (isCloneVisible && progress > 0.1f) {
            // Thiết lập độ mờ cho tàn ảnh (Alpha tầm 0.4f - 0.5f nhìn cho nó ảo)
            float cloneAlpha = 0.45f * globalAlpha;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, cloneAlpha));

            // Rung lắc nhẹ theo trục Y khi đang phân thân (jitter)
            int jitterY = (counter >= 15 && counter < 40) ? (int)(Math.sin(counter * 2.5) * 5) : 0;

            // --- Tàn ảnh bên TRÁI ---
            int leftX = drawX - currentOffset;
            g2.drawImage(pokemonSprite.getCurrentFrame(), leftX, drawY + jitterY, null);

            // --- Tàn ảnh bên PHẢI ---
            int rightX = drawX + currentOffset;
            g2.drawImage(pokemonSprite.getCurrentFrame(), rightX, drawY - jitterY, null); // Rung lắc ngược hướng

            // [NÂNG CẤP TÙY CHỌN]: Nếu muốn bóng có màu ảo giác (ví dụ ám xanh lam),
            // sếp cần dùng RescaleOp hoặc vẽ một hình elip màu đè SrcAtop lên.
            // Đoạn code dưới đây vẽ viền phát sáng bọc quanh tàn ảnh cho đẹp:
            g2.setStroke(new BasicStroke(2));
            g2.setColor(GameUtils.getColor(150, 230, 255, 150)); // Màu xanh lam chói lóa
            g2.drawOval(leftX + spriteW/4, drawY + jitterY + spriteH/4, spriteW/2, spriteH/2);
            g2.drawOval(rightX + spriteW/4, drawY - jitterY + spriteH/4, spriteW/2, spriteH/2);
        }

        // -------------------------------------------------------
        // 2. VẼ BẢN THỂ THỰC (LUÔN HIỆN RÕ Ở TÂM)
        // -------------------------------------------------------
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));

        // Khi thu bóng về (40-50), bản thể thực sẽ chớp tắt nhẹ tạo cảm giác nhập thể
        if (counter >= 40 && counter < 50 && counter % 4 < 2) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f * globalAlpha));
        }
        g2.drawImage(pokemonSprite.getCurrentFrame(), drawX, drawY, null);


        // -------------------------------------------------------
        // 3. VÒNG SÁNG BÙNG NỔ KHI BÓNG NHẬP VÀO NGƯỜI (40 -> 60)
        // -------------------------------------------------------
        // (Phần này giữ nguyên như cũ sếp nhé, nhìn cho nó biết là đã buff xong)
        if (counter >= 40) {
            int impactTime = counter - 40;
            if (impactTime < 20) {
                int ringR = impactTime * 8;
                float thick = Math.max(1f, 6f - impactTime / 3f);
                g2.setStroke(new BasicStroke(thick));
                g2.setColor(GameUtils.getColor(255, 255, 255, Math.max(0, 210 - impactTime * 10)));
                g2.drawOval(cx - ringR, cy - ringR/2, ringR * 2, ringR);     // Sóng ngang
                g2.drawOval(cx - ringR/2, cy - ringR, ringR, ringR * 2);     // Sóng dọc

                // Bụi lấp lánh lúc hợp thể
                g2.setColor(GameUtils.getColor(180, 240, 255, Math.max(0, 255 - impactTime * 12)));
                for (int i = 0; i < 6; i++) {
                    double a = (i * Math.PI * 2 / 6);
                    int px = cx + (int)(Math.cos(a) * ringR * 1.3);
                    int py = cy + (int)(Math.sin(a) * ringR * 1.3);
                    g2.fillOval(px - 3, py - 3, 6, 6);
                }
            }
        }

        g2.setComposite(oldComp);
    }

    /// =======================================================
    /// GLARE (137) - ÁNH NHÌN CHẾT CHÓC (TÊ LIỆT)
    /// =======================================================
    public static void drawGlare(Graphics2D g2, int defCx, int defCy, int counter) {
        int duration = 75; // Kéo dài 75 frame cho đủ thời gian "thao túng tâm lý"
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Tâm của đôi mắt khổng lồ (Lơ lửng vắt vẻo trên đầu nạn nhân)
        int eyeCx = defCx;
        int eyeCy = defCy - 140;

        // =========================================================
        // GIAI ĐOẠN 1: KHÔNG GIAN TỐI SẦM (NỖI SỢ HÃI ẬP TỚI)
        // =========================================================
        // Tối dần trong 20 frame đầu, giữ nguyên, rồi sáng lại ở 15 frame cuối
        float darkAlpha = (counter < 20) ? Math.min(0.6f, counter / 20f) :
                (counter > 60) ? Math.max(0f, (75 - counter) / 15f * 0.6f) : 0.6f;

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, darkAlpha));
        g2.setColor(GameUtils.getColor(20, 0, 30)); // Đen ám tím (Màu của sự chết chóc)
        // Vẽ một hình nón bóng tối khổng lồ che lấp khu vực kẻ địch
        g2.fillOval(defCx - 200, defCy - 200, 400, 300);

        // =========================================================
        // GIAI ĐOẠN 2: ĐÔI MẮT RẮN KHỔNG LỒ HÉ MỞ (Frame 10 -> 65)
        // =========================================================
        if (counter > 10 && counter <= 65) {
            int eyeAge = counter - 10;
            float openP = Math.min(1.0f, eyeAge / 15f); // Mắt từ từ mở ra trong 15 frame
            float fadeOut = (counter > 50) ? Math.max(0f, (65 - counter) / 15f) : 1.0f;
            float eyeAlpha = openP * fadeOut;

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, eyeAlpha));

            int eyeDist = 55; // Khoảng cách giữa 2 mắt
            int eyeWidth = 70;
            int eyeHeight = (int)(35 * openP); // Hé mở Y theo tiến độ

            // Vẽ 2 con mắt (Trái và Phải)
            for (int i = -1; i <= 1; i += 2) {
                int ex = eyeCx + (i * eyeDist);
                int ey = eyeCy;

                // 1. Hào quang đỏ rực túa ra quanh mắt
                RadialGradientPaint glow = new RadialGradientPaint(
                        new Point(ex, ey), 80,
                        new float[]{0f, 0.4f, 1f},
                        new Color[]{GameUtils.getColor(255, 0, 0, 220), GameUtils.getColor(150, 0, 0, 100), GameUtils.getColor(0, 0, 0, 0)}
                );
                g2.setPaint(glow);
                g2.fillOval(ex - 80, ey - 80, 160, 160);

                // 2. Lòng trắng (Tròng mắt bò sát màu Vàng Khè)
                g2.setColor(GameUtils.getColor(255, 230, 0));
                g2.fillOval(ex - eyeWidth/2, ey - eyeHeight/2, eyeWidth, eyeHeight);

                // 3. Con ngươi (Pupil hẹp dọc đặc trưng của loài Rắn)
                g2.setColor(Color.BLACK);
                // Con ngươi không bị bóp méo quá nhiều, giữ nguyên độ sắc lẹm
                int pupilH = Math.max(2, eyeHeight - 4);
                g2.fillOval(ex - 5, ey - pupilH/2, 10, pupilH);
            }

            // =========================================================
            // GIAI ĐOẠN 3: TIA NHÌN ÁP ĐẢO CHẾT ĐỨNG (Gaze Beam)
            // =========================================================
            if (eyeAge > 20) {
                float beamP = Math.min(1.0f, (eyeAge - 20) / 10f);
                float beamAlpha = beamP * fadeOut * 0.4f; // Trong suốt mờ ảo

                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, beamAlpha));
                g2.setColor(GameUtils.getColor(255, 255, 100)); // Ánh sáng vàng chói lóa

                // Chùm tia hình thang quét từ mắt chụp xuống đầu nạn nhân
                int[] beamX = {eyeCx - eyeDist - 20, eyeCx + eyeDist + 20, defCx + 120, defCx - 120};
                int[] beamY = {eyeCy, eyeCy, defCy + 60, defCy + 60};
                g2.fillPolygon(beamX, beamY, 4);

                // Các gợn sóng áp lực (Ripple of fear) chạy dọc theo luồng nhìn
                g2.setStroke(new BasicStroke(4f));
                g2.setColor(GameUtils.getColor(255, 255, 255, (int)(150 * beamAlpha)));

                // Tạo hiệu ứng sóng quét liên tục từ trên xuống dưới
                int rippleOffset = (counter * 8) % (defCy + 60 - eyeCy);
                int rippleY = eyeCy + rippleOffset;
                int rippleW = 60 + (rippleY - eyeCy); // Sóng càng xuống dưới càng rộng ra
                g2.drawOval(defCx - rippleW/2, rippleY - 15, rippleW, 30);
            }
        }

        // =========================================================
        // GIAI ĐOẠN 4: SỐC TÊ LIỆT (Paralyze Shock - Frame 45 -> 75)
        // =========================================================
        if (counter > 45) {
            int shockAge = counter - 45;
            float shockP = shockAge / 30f;
            float shockAlpha = Math.max(0f, 1.0f - shockP);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, shockAlpha));
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Tia chớp giật liên hồi bao vây nạn nhân (nhấp nháy Vàng / Trắng)
            java.util.Random rand = new java.util.Random(137 + counter / 2); // Seed đổi mỗi 2 frame để giật liên tục
            g2.setColor(counter % 3 == 0 ? Color.WHITE : GameUtils.getColor(255, 220, 0));

            for (int i = 0; i < 5; i++) {
                int startX = defCx + rand.nextInt(100) - 50;
                int startY = defCy + rand.nextInt(100) - 50;

                // Vẽ nhánh tia sét zíc-zắc (3 khúc)
                int curX = startX;
                int curY = startY;
                for (int j = 0; j < 3; j++) {
                    int nextX = curX + rand.nextInt(50) - 25;
                    int nextY = curY + rand.nextInt(50) - 25;
                    g2.drawLine(curX, curY, nextX, nextY);
                    curX = nextX;
                    curY = nextY;
                }
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
        g2.setTransform(oldTx);
    }

    /// =======================================================
    /// STOCKPILE (254) - TÍCH TRỮ NĂNG LƯỢNG (TĂNG DEF & SP.DEF)
    /// =======================================================
    public static void drawStockpile(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int duration = 65; // Kéo dài 65 frame
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // =========================================================
        // GIAI ĐOẠN 1: LỐC XOÁY HÚT NĂNG LƯỢNG (Frame 1 -> 40)
        // =========================================================
        if (counter <= 40) {
            float p = counter / 40f; // 0.0 -> 1.0
            float reverseP = 1.0f - p; // 1.0 -> 0.0 (Thu hẹp dần vào tâm)

            // Lực hút mạnh dần về cuối
            float suckEase = reverseP * reverseP;

            java.util.Random rand = new java.util.Random(254);

            // Vẽ 25 hạt năng lượng (Thức ăn/Khí) bị hút xoáy vào miệng
            for (int i = 0; i < 25; i++) {
                // Góc xoay liên tục tạo cảm giác lốc xoáy (Vortex)
                double angle = rand.nextDouble() * Math.PI * 2 + (counter * 0.15);

                // Bán kính xuất phát ngẫu nhiên từ 100 đến 250, thu hẹp về 0
                int maxRadius = 100 + rand.nextInt(150);
                int currentRadius = (int) (maxRadius * suckEase);

                int px = atkCx + (int) (Math.cos(angle) * currentRadius);
                int py = atkCy + (int) (Math.sin(angle) * currentRadius);

                // Hạt năng lượng to nhỏ khác nhau
                int size = 5 + rand.nextInt(12);

                // Mờ lúc đầu, sáng rực lúc gần chạm vào tâm, tan biến khi chui vào bụng
                float alpha = (float) Math.sin(p * Math.PI);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                // Phối màu: Vàng Cam (Năng lượng/Thực phẩm) và Trắng sáng
                g2.setColor(i % 2 == 0 ? GameUtils.getColor(255, 200, 50) : Color.WHITE);
                g2.fillOval(px - size/2, py - size/2, size, size);

                // Vẽ thêm cái vệt kéo dài (Trail) cho hạt năng lượng bị hút nhanh
                if (currentRadius > 20) {
                    g2.setStroke(new BasicStroke(2f));
                    int tailX = atkCx + (int) (Math.cos(angle - 0.2) * (currentRadius + 30));
                    int tailY = atkCy + (int) (Math.sin(angle - 0.2) * (currentRadius + 30));
                    g2.drawLine(px, py, tailX, tailY);
                }
            }
        }

        // =========================================================
        // GIAI ĐOẠN 2: NUỐT VÀO BỤNG (GULP) - (Frame 35 -> 50)
        // =========================================================
        if (counter > 35 && counter <= 50) {
            float p = (counter - 35) / 15f;
            float fadeOut = 1.0f - p;

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            // Chớp sáng bụng phình to
            int r = (int)(120 * p); // Căng to ra
            RadialGradientPaint gulpGlow = new RadialGradientPaint(
                    new Point(atkCx, atkCy), Math.max(1, r),
                    new float[]{0.0f, 0.6f, 1.0f},
                    new Color[]{Color.WHITE, GameUtils.getColor(255, 220, 100), GameUtils.getColor(255, 200, 50, 0)}
            );
            g2.setPaint(gulpGlow);
            g2.fillOval(atkCx - r, atkCy - r, r * 2, r * 2);
        }

        // =========================================================
        // GIAI ĐOẠN 3: BUNG GIÁP DEF & SP.DEF (Frame 45 -> 65)
        // =========================================================
        if (counter > 45) {
            int auraAge = counter - 45;
            float p = auraAge / 20f;
            float fadeOut = 1.0f - p;

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            // Vòng khiên bảo vệ màu Xanh Lam (Màu chuẩn của Defense buff trong game)
            int auraR = 70 + (int)(30 * p); // Khiên nảy nhẹ ra ngoài

            // Viền khiên ngoài dày cộp
            g2.setStroke(new BasicStroke(15f * fadeOut, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(100, 180, 255, 200));
            g2.drawOval(atkCx - auraR, atkCy - auraR, auraR * 2, auraR * 2);

            // Lõi khiên trong màu trắng sắc nét
            g2.setStroke(new BasicStroke(5f * fadeOut));
            g2.setColor(Color.WHITE);
            g2.drawOval(atkCx - auraR, atkCy - auraR, auraR * 2, auraR * 2);

            // Bốn tia chớp khiên (như dấu + đập vào khiên)
            g2.drawLine(atkCx, atkCy - auraR - 20, atkCx, atkCy - auraR + 10);
            g2.drawLine(atkCx, atkCy + auraR - 10, atkCx, atkCy + auraR + 20);
            g2.drawLine(atkCx - auraR - 20, atkCy, atkCx - auraR + 10, atkCy);
            g2.drawLine(atkCx + auraR - 10, atkCy, atkCx + auraR + 20, atkCy);
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// SWALLOW (256) - TIÊU HÓA NĂNG LƯỢNG ĐỂ HỒI MÁU
    /// =======================================================
    public static void drawSwallow(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int duration = 75; // Kéo dài 75 frame cho cảm giác hồi phục khoan khoái
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Bảng màu: Vàng Cam (Năng lượng Stockpile) -> Xanh Lá (Hồi máu)
        Color energyColor = GameUtils.getColor(255, 200, 50);
        Color healColor = GameUtils.getColor(50, 255, 100);
        Color auraColor = GameUtils.getColor(150, 255, 150, 150);

        // =========================================================
        // GIAI ĐOẠN 1: DẠ DÀY PHÁT SÁNG & CHUYỂN HÓA (Frame 1 -> 40)
        // =========================================================
        if (counter <= 40) {
            float p = counter / 40f;

            // Lõi bụng sáng rực lên rồi lan tỏa ra
            int r = (int)(90 * Math.sin(p * Math.PI)); // Căng to ra rồi xẹp lại

            // Chuyển màu từ Vàng Cam sang Xanh Lá theo tiến độ (Tiêu hóa)
            int rCol = (int)(energyColor.getRed() + (healColor.getRed() - energyColor.getRed()) * p);
            int gCol = (int)(energyColor.getGreen() + (healColor.getGreen() - energyColor.getGreen()) * p);
            int bCol = (int)(energyColor.getBlue() + (healColor.getBlue() - energyColor.getBlue()) * p);
            Color currentColor = GameUtils.getColor(rCol, gCol, bCol);

            RadialGradientPaint digestGlow = new RadialGradientPaint(
                    new Point(atkCx, atkCy), Math.max(1, r),
                    new float[]{0.0f, 0.4f, 1.0f},
                    new Color[]{Color.WHITE, currentColor, GameUtils.getColor(rCol, gCol, bCol, 0)}
            );

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float)Math.sin(p * Math.PI)));
            g2.setPaint(digestGlow);
            g2.fillOval(atkCx - r, atkCy - r + 20, r * 2, r * 2); // Thấp xuống vùng bụng xíu
        }

        // =========================================================
        // GIAI ĐOẠN 2: HÀO QUANG SINH LỰC TỦA RA BÊN NGOÀI (Frame 20 -> 60)
        // =========================================================
        if (counter >= 20 && counter <= 60) {
            float p = (counter - 20) / 40f;
            float fadeOut = 1.0f - p;

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            // Vẽ 2 vòng sóng âm màu xanh lá lan tỏa mượt mà từ trong cơ thể ra
            for (int i = 0; i < 2; i++) {
                int waveR = (int)(150 * p) - (i * 30);
                if (waveR > 0) {
                    g2.setStroke(new BasicStroke(10f * fadeOut));
                    g2.setColor(auraColor);
                    g2.drawOval(atkCx - waveR, atkCy - waveR, waveR * 2, waveR * 2);

                    g2.setStroke(new BasicStroke(3f * fadeOut));
                    g2.setColor(Color.WHITE);
                    g2.drawOval(atkCx - waveR, atkCy - waveR, waveR * 2, waveR * 2);
                }
            }
        }

        // =========================================================
        // GIAI ĐOẠN 3: NHỮNG CHỮ THẬP (+) HỒI MÁU BAY LÊN (Frame 30 -> 75)
        // =========================================================
        if (counter >= 30) {
            int healAge = counter - 30;
            float p = healAge / 45f;
            float fadeOut = Math.max(0, 1.0f - p);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            java.util.Random rand = new java.util.Random(256);

            // Vẽ 15 dấu cộng (+) đặc trưng của RPG bay lơ lửng lên trời
            for (int i = 0; i < 15; i++) {
                int delay = rand.nextInt(20);
                if (healAge < delay) continue; // Từng cái bay lên lác đác

                int flyAge = healAge - delay;
                float flyP = flyAge / 25f; // Thời gian sống của từng hạt
                if (flyP > 1.0f) continue;

                int startX = atkCx + rand.nextInt(120) - 60;
                int startY = atkCy + 50 + rand.nextInt(40);

                // Bay ngược lên trời nhẹ nhàng
                int fx = startX + (int)(Math.sin(flyAge * 0.1 + i) * 15); // Lắc lư trái phải
                int fy = startY - (int)(flyAge * 3.5);

                int size = 8 + rand.nextInt(8); // Độ lớn của chữ thập

                g2.setTransform(oldTx);
                g2.translate(fx, fy);

                // Độ mờ mượt mà cho từng hạt
                float particleAlpha = flyP < 0.5f ? flyP * 2 : (1.0f - flyP) * 2;
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, particleAlpha * fadeOut));

                // Phối màu xen kẽ Xanh Lá mạ và Trắng
                g2.setColor(i % 2 == 0 ? healColor : Color.WHITE);

                // Vẽ chữ thập (+) bằng 2 hình chữ nhật vắt chéo nhau
                g2.fillRect(-size/2, -size/6, size, size/3); // Nét ngang
                g2.fillRect(-size/6, -size/2, size/3, size); // Nét dọc

                g2.setTransform(oldTx);
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
        g2.setTransform(oldTx);
    }

    /// =======================================================
    /// METRONOME (118) - VŨ ĐIỆU NHỊP ĐIỆU HỖN LOẠN (QUAY XỔ SỐ)
    /// =======================================================
    public static void drawMetronome(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int duration = 80; // Kéo dài 80 frame (1.3 giây) cho đủ độ "múa"
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Bảng màu lấp lánh (Chaotic Magical): Vàng Ma Thuật, Bạc, Cầu Vồng Particles
        Color goldMagical = GameUtils.getColor(255, 230, 100);
        Color silverMagical = GameUtils.getColor(200, 200, 220, 200);

        // =========================================================
        // GIAI ĐOẠN 1 & 2: VŨ ĐIỆU NHỊP ĐIỆU (Frame 1 -> 50)
        // =========================================================
        if (counter <= 50) {
            float p = counter / 50f; // 0.0 -> 1.0

            // 1. Luồng hào quang Bụi Sao tích tụ (Gathering Ethereal Dust)
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, p * 0.7f));
            for(int i = 0; i < 3; i++) {
                int r = 100 + (int)(30 * p) + i*15;
                RadialGradientPaint gather = new RadialGradientPaint(
                        new Point(atkCx, atkCy), Math.max(1, r),
                        new float[]{0.0f, 0.7f, 1.0f},
                        new Color[]{GameUtils.getColor(255, 255, 255, 150), silverMagical, GameUtils.getColor(0,0,0,0)}
                );
                g2.setPaint(gather);
                g2.fillOval(atkCx - r, atkCy - r, r * 2, r * 2);
            }

            // 2. KIM ĐỒNG HỒ METRONOME QUÉT NHỊP ĐIỆU (Rhythmic Pointers)
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Dùng hàm Sine để tạo nhịp điệu quét mượt mà
            double rhythmAngle = Math.sin(counter * 0.15) * Math.toRadians(45); // Quét 45 độ

            for(int i = -1; i <= 1; i += 2) {
                g2.setTransform(oldTx);
                g2.translate(atkCx + i*40, atkCy); // Đặt 2 kim 2 bên (vẫy tay)
                g2.rotate(rhythmAngle * i); // Kim 2 bên quét ngược chiều nhau

                // Vẽ kim đồng hồ ma thuật (Hào quang Oval)
                RadialGradientPaint pointerGlow = new RadialGradientPaint(
                        new Point(0, -60), 30,
                        new float[]{0f, 0.5f, 1f},
                        new Color[]{Color.WHITE, goldMagical, GameUtils.getColor(255, 230, 100, 0)}
                );
                g2.setPaint(pointerGlow);
                g2.fillOval(-15, -75, 30, 100); // Kim dài 100px
                g2.setColor(Color.WHITE);
                g2.drawOval(-15, -75, 30, 100);
            }

            g2.setTransform(oldTx); // Khôi phục để vẽ question mark
        }

        // =========================================================
        // GIAI ĐOẠN 3: DẤU CHẤM HỎI QUAY XỔ SỐ & FLASH TẨY TRẦN (Frame 45 -> 80)
        // =========================================================
        if (counter >= 45) {
            int flashAge = counter - 45;
            float p = flashAge / 35f;
            float fadeOut = Math.max(0, 1.0f - p);

            // 1. DẤU CHẤM HỎI CẦU VỒNG XUẤT HIỆN & PHÌNH TO (Question Mark)
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut * 0.9f));
            int sizeMark = (int)(150 * Math.sin(p * Math.PI)); // Phình to ra rồi xẹp lại

            // Dùng GeneralPath để vẽ dấu hỏi Ma Thuật
            GeneralPath qMark = new GeneralPath();
            qMark.moveTo(atkCx - 30, atkCy - 120);
            qMark.curveTo(atkCx - 50, atkCy - 180, atkCx + 50, atkCy - 180, atkCx + 30, atkCy - 120);
            qMark.curveTo(atkCx + 10, atkCy - 100, atkCx - 10, atkCy - 100, atkCx - 10, atkCy - 80);
            qMark.moveTo(atkCx - 10, atkCy - 60);
            qMark.lineTo(atkCx + 10, atkCy - 60);

            g2.setStroke(new BasicStroke(15f * fadeOut, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Viền Cầu Vồng lấp lánh cho dấu hỏi
            g2.setColor(Color.WHITE); g2.draw(qMark);
            g2.setStroke(new BasicStroke(8f * fadeOut));
            java.util.Random randCol = new java.util.Random(counter); // Seed đổi màu cầu vồng
            g2.setColor(GameUtils.getColor(randCol.nextInt(256), randCol.nextInt(256), randCol.nextInt(256)));
            g2.draw(qMark);

            // 2. VỤ NỔ CHỌN CHIÊU (The Final Chosen Flash)
            if (flashAge > 10) {
                float flashP = (flashAge - 10) / 25f;
                float flashFade = 1.0f - flashP;
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashFade));

                // Màn hình rung lắc dữ dội khi "Ping!" chọn chiêu
                if (flashAge < 20) {
                    g2.translate(GameUtils.randomRange(-15, 15), GameUtils.randomRange(-15, 15));
                }

                // Luồng ánh sáng trắng tẩy trần che lấp Pokémon
                int rFlash = (int)(250 * flashP);
                RadialGradientPaint flashGlow = new RadialGradientPaint(
                        new Point(atkCx, atkCy - 30), Math.max(1, rFlash),
                        new float[]{0.0f, 0.4f, 1.0f},
                        new Color[]{Color.WHITE, goldMagical, GameUtils.getColor(255, 230, 100, 0)}
                );
                g2.setPaint(flashGlow);
                g2.fillOval(atkCx - rFlash, atkCy - 30 - rFlash, rFlash * 2, rFlash * 2);
            }
        }

        g2.setTransform(oldTx);
        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// MINIMIZE (107) - THU NHỎ CƠ THỂ (+2 EVASION)
    /// =======================================================
    public static void drawMinimize(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int duration = 60; // Kéo dài 60 frame
        if (counter > duration) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        java.awt.geom.AffineTransform oldTx = g2.getTransform();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // =========================================================
        // GIAI ĐOẠN 1: ÉP NHỎ CƠ THỂ (Frame 1 -> 30)
        // =========================================================
        if (counter <= 30) {
            float p = counter / 30f; // 0.0 -> 1.0
            float reverseP = 1.0f - p; // 1.0 -> 0.0 (Thu hẹp từ ngoài vào tâm)

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, p)); // Hiện rõ dần

            // 1. Vẽ 3 vòng tròn năng lượng đồng tâm đang co rụt lại cực nhanh
            g2.setStroke(new BasicStroke(4f + (reverseP * 4f))); // Viền mỏng dần khi vào tâm
            for (int i = 0; i < 3; i++) {
                // Các vòng tròn cách nhau một khoảng, cùng bóp nghẹt vào tâm
                int r = (int)(150 * reverseP) + (i * 30);
                if (r > 0) {
                    g2.setColor(GameUtils.getColor(255, 255, 255, 150 - (i * 40))); // Vòng ngoài mờ hơn vòng trong
                    g2.drawOval(atkCx - r, atkCy - r, r * 2, r * 2);
                }
            }

            // 2. Lõi sáng trung tâm bị nén chặt (Squeeze Core)
            int coreR = (int)(80 * reverseP);
            if (coreR > 0) {
                RadialGradientPaint squeeze = new RadialGradientPaint(
                        new Point(atkCx, atkCy), Math.max(1, coreR),
                        new float[]{0.0f, 1.0f},
                        new Color[]{Color.WHITE, GameUtils.getColor(200, 240, 255, 0)}
                );
                g2.setPaint(squeeze);
                g2.fillOval(atkCx - coreR, atkCy - coreR, coreR * 2, coreR * 2);
            }
        }

        // =========================================================
        // GIAI ĐOẠN 2: CHỚP SÁNG BÙNG NỔ & ẢO ẢNH TÍ HON (Frame 31 -> 60)
        // =========================================================
        if (counter > 30) {
            int popAge = counter - 30;
            float p = popAge / 30f;
            float fadeOut = Math.max(0, 1.0f - p);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeOut));

            // 1. Chớp sáng "Pop!" (Tượng trưng cho việc cơ thể vừa tụt kích thước đột ngột)
            if (popAge <= 12) {
                float flashP = 1.0f - (popAge / 12f);
                int flashR = (int)(120 * flashP);
                g2.setColor(GameUtils.getColor(255, 255, 255, (int)(200 * flashP)));
                g2.fillOval(atkCx - flashR, atkCy - flashR, flashR * 2, flashR * 2);
            }

            // 2. Ảo ảnh lắt léo (Evasion Illusion)
            // Vẽ 4 quả cầu nhỏ xíu (bản thể tí hon) bay lượn lách léo với tốc độ cao xung quanh
            g2.setColor(GameUtils.getColor(200, 240, 255, 220));
            for (int i = 0; i < 4; i++) {
                // Quỹ đạo xoay tròn nhưng bị bóp méo bởi hàm Sine tạo cảm giác lách léo
                double angle = popAge * 0.4 + (i * Math.PI / 2);
                int radius = 50 + (int)(30 * Math.sin(popAge * 0.3 + i));

                int px = atkCx + (int)(Math.cos(angle) * radius);
                int py = atkCy + (int)(Math.sin(angle) * radius);

                // Cục bản thể tí hon
                g2.fillOval(px - 8, py - 8, 16, 16);

                // Vệt đuôi (Motion Trail) thể hiện tốc độ lẹ làng
                g2.setStroke(new BasicStroke(6f * fadeOut, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int tailX = atkCx + (int)(Math.cos(angle - 0.4) * radius);
                int tailY = atkCy + (int)(Math.sin(angle - 0.4) * radius);

                // Đổi sang màu trắng để làm đuôi
                g2.setColor(GameUtils.getColor(255, 255, 255, (int)(150 * fadeOut)));
                g2.drawLine(px, py, tailX, tailY);
                g2.setColor(GameUtils.getColor(200, 240, 255, 220)); // Trả lại màu cho vòng lặp sau
            }
        }

        g2.setTransform(oldTx);
        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// CHIÊU 14: SWORDS DANCE (KIẾM VŨ)
    /// Triệu hồi 3 thanh kiếm ánh sáng xoay vòng quanh người sử dụng
    /// theo quỹ đạo 3D (elip). Sau khi xoay xong, các thanh kiếm
    /// chĩa thẳng lên trời, lóe sáng và một luồng năng lượng đỏ rực
    /// (tượng trưng cho Attack) bốc lên từ dưới chân.
    /// =======================================================
    public static void drawSwordsDance(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int maxFrames = 50; // Chiêu buff kéo dài xíu cho đẹp
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Các mốc thời gian
        float spinP = clampProgress(counter, 0, 35);   // Thời gian kiếm xoay
        float boostP = clampProgress(counter, 30, maxFrames); // Thời gian bùng nổ năng lượng

        // =======================================================
        // PHASE 2: CỘT NĂNG LƯỢNG BỐC LÊN (ATTACK BOOST AURA)
        // =======================================================
        if (boostP > 0) {
            float auraAlpha = 1.0f - boostP; // Mờ dần khi bốc lên cao

            // Cột sáng đỏ rực bốc từ dưới đất lên
            int auraW = 70;
            int auraH = (int)(120 * easeOutQuart(boostP));

            // Radial Gradient để tâm sáng chói, rìa mờ ảo
            RadialGradientPaint auraPaint = new RadialGradientPaint(
                    new Point(atkCx, atkCy + 20), 80,
                    new float[]{0.0f, 0.6f, 1.0f},
                    new Color[]{
                            GameUtils.getColor(255, 255, 255, (int)(150 * auraAlpha)),
                            GameUtils.getColor(255, 80, 0, (int)(200 * auraAlpha)),
                            GameUtils.getColor(255, 0, 0, 0)
                    }
            );
            g2.setPaint(auraPaint);
            g2.fillOval(atkCx - auraW/2, atkCy + 30 - auraH, auraW, auraH);

            // Vẽ các hạt năng lượng (Buff particles) bay vụt lên
            GameUtils.setSeed(14);
            g2.setStroke(GameUtils.getStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 8; i++) {
                int lineX = atkCx - 35 + GameUtils.vfxRandomInt(70);
                int lineY = atkCy + 30 - (int)(150 * boostP) + GameUtils.vfxRandomInt(50);
                int len = 10 + GameUtils.vfxRandomInt(20);

                g2.setColor(GameUtils.getColor(255, 200, 100, (int)(255 * auraAlpha)));
                g2.drawLine(lineX, lineY, lineX, lineY - len);
            }
        }

        // =======================================================
        // PHASE 1: CÁC THANH KIẾM XOAY QUANH NGƯỜI
        // =======================================================
        if (spinP > 0 && boostP < 1.0f) {
            int numSwords = 3;

            // Hiệu ứng Fade in (lúc mới gọi) và Fade out (lúc buff xong)
            float swordAlpha = 1.0f;
            if (spinP < 0.2f) swordAlpha = spinP / 0.2f;
            if (boostP > 0) swordAlpha = 1.0f - boostP;

            int alphaInt = (int)(255 * swordAlpha);
            Color swordBlade = GameUtils.getColor(220, 240, 255, alphaInt); // Lưỡi đao sáng xanh
            Color swordEdge = GameUtils.getColor(100, 150, 255, alphaInt);  // Viền lưỡi
            Color swordHilt = GameUtils.getColor(255, 200, 50, alphaInt);   // Chuôi vàng hoàng gia

            for (int i = 0; i < numSwords; i++) {
                // Chia đều 3 góc, quay tít theo biến counter
                double angle = (Math.PI * 2 / numSwords) * i + (counter * 0.25);

                int radius = 50;
                if (boostP > 0) {
                    radius += (int)(30 * boostP); // Kiếm dạt ra xa khi nổ aura
                }

                // Dùng trục Y * 0.3 để bóp dẹt quỹ đạo tròn thành hình Elip (Tạo phối cảnh 3D giả lập)
                int sx = (int) (atkCx + radius * Math.cos(angle));
                int sy = (int) (atkCy + 10 + radius * Math.sin(angle) * 0.3);

                // Kiếm bốc vút lên trời ở Phase 2
                if (boostP > 0) {
                    sy -= (int)(80 * easeOutQuart(boostP));
                }

                AffineTransform oldTx = g2.getTransform();
                g2.translate(sx, sy);

                // Lúc xoay, kiếm hơi nghiêng theo quỹ đạo. Lúc nổ aura, kiếm dựng thẳng đứng 90 độ
                double tilt = (boostP == 0) ? (Math.sin(angle) * 0.25) : 0;
                g2.rotate(tilt);

                // --- 1. LƯỠI KIẾM ---
                Path2D.Double blade = new Path2D.Double();
                blade.moveTo(0, -30); // Mũi kiếm
                blade.lineTo(-6, 5);  // Rìa trái
                blade.lineTo(6, 5);   // Rìa phải
                blade.closePath();

                g2.setColor(swordBlade);
                g2.fill(blade);
                g2.setStroke(GameUtils.getStroke(1.5f));
                g2.setColor(swordEdge);
                g2.draw(blade);

                // --- 2. THANH CHẮN TAY (CROSSGUARD) ---
                g2.setColor(swordHilt);
                g2.fillRect(-12, 5, 24, 4);

                // --- 3. CHUÔI KIẾM (HILT) ---
                g2.setColor(GameUtils.getColor(120, 60, 20, alphaInt)); // Bọc da nâu
                g2.fillRect(-3, 9, 6, 12);
                g2.setColor(swordHilt);
                g2.fillOval(-5, 19, 10, 6); // Núm chuôi

                // --- 4. CHỚP SÁNG TẠI MŨI KIẾM ---
                if (boostP > 0 && boostP < 0.3f) {
                    g2.setColor(GameUtils.getColor(255, 255, 255, (int)(255 * (1.0f - boostP/0.3f))));
                    int flashR = 20;
                    g2.fillOval(-flashR/2, -30 - flashR/2, flashR, flashR);
                }

                g2.setTransform(oldTx);
            }
        }
    }

    /// =======================================================
    /// CHIÊU 46: ROAR (TIẾNG GẦM / SÓNG ÂM)
    /// Kẻ tấn công hút không khí vào (Inhale) rồi tung ra một
    /// tiếng gầm chấn động. Kỹ xảo tạo ra nhiều vòng sóng âm
    /// (Sonic Waves) hình cung mở rộng dần và rít gào bay thẳng
    /// về phía mục tiêu, thổi bạt đối thủ ra phía sau.
    /// =======================================================
    public static void drawRoar(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 45; // Đủ dài để sóng âm bay tới đích
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Chia mốc: Hít sâu (0-15) -> Gầm thét sóng âm (15-45)
        float chargeP = clampProgress(counter, 0, 15);
        float roarP = clampProgress(counter, 15, maxFrames);

        // Tính góc và tổng quãng đường từ miệng Kẻ tấn công tới Mục tiêu
        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);
        double distTotal = Math.hypot(defCx - atkCx, defCy - atkCy);

        // =======================================================
        // PHASE 1: HÍT SÂU TỤ LỰC (Frame 0 - 15)
        // =======================================================
        if (chargeP > 0 && roarP == 0) {
            int alpha = (int)(255 * chargeP);

            // 1. Luồng gió hút ngược vào tâm (Mô phỏng lấy hơi)
            int numWinds = 6;
            g2.setStroke(GameUtils.getStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < numWinds; i++) {
                // Xoay tròn và co dần về 0
                double a = i * (Math.PI * 2 / numWinds) + (counter * 0.15);
                int r = (int)(60 * (1.0f - chargeP)); // Bán kính thu hẹp

                int px = atkCx + (int)(r * Math.cos(a));
                int py = atkCy + (int)(r * Math.sin(a));

                g2.setColor(GameUtils.getColor(200, 220, 255, alpha));
                g2.drawLine(px, py, atkCx + (int)((r-15)*Math.cos(a)), atkCy + (int)((r-15)*Math.sin(a)));
            }

            // 2. Điểm sáng năng lượng tụ tại miệng
            int coreR = (int)(30 * chargeP);
            g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
            g2.fillOval(atkCx - coreR/2, atkCy - coreR/2, coreR, coreR);
        }

        // =======================================================
        // PHASE 2: BÙNG NỔ SÓNG ÂM (Frame 15 - 45)
        // =======================================================
        if (roarP > 0 && roarP <= 1.0f) {
            int alpha = (int)(255 * (1.0f - roarP));
            if (alpha > 0) {
                AffineTransform oldTx = g2.getTransform();
                g2.translate(atkCx, atkCy);
                g2.rotate(angle); // Hướng luồng sóng âm thẳng vào mặt mục tiêu

                // 1. Vẽ chuỗi làn sóng âm (Sonic Waves) nối đuôi nhau
                int numWaves = 4;
                for (int i = 0; i < numWaves; i++) {
                    // Tạo độ trễ: Sóng 1 bay trước, sóng 2,3 bay sau
                    float waveP = Math.max(0f, roarP - (i * 0.12f));
                    if (waveP <= 0 || waveP >= 1.0f) continue;

                    float waveAlphaF = 1.0f - waveP;
                    int waveAlpha = (int)(255 * waveAlphaF);

                    // Sóng bay vượt qua mục tiêu 20% (1.2) để tạo cảm giác bị thổi bay
                    int travelDist = (int)(distTotal * easeOutQuart(waveP) * 1.2);

                    // Kích thước sóng âm khuếch đại to dần khi bay xa
                    int arcW = 40 + (int)(travelDist * 0.6);
                    int arcH = 80 + (int)(travelDist * 1.2); // Sóng mở rộng dọc nhiều hơn

                    // Vẽ cung tròn (Arc) thể hiện luồng âm thanh phía trước
                    g2.setStroke(GameUtils.getStroke(12f * waveAlphaF, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(GameUtils.getColor(180, 230, 255, waveAlpha));
                    g2.drawArc(travelDist - arcW/2, -arcH/2, arcW, arcH, -60, 120);

                    // Lõi trắng sắc nhọn của làn sóng
                    g2.setStroke(GameUtils.getStroke(4f * waveAlphaF));
                    g2.setColor(GameUtils.getColor(255, 255, 255, waveAlpha));
                    g2.drawArc(travelDist - arcW/2 + 5, -arcH/2 + 10, arcW - 10, arcH - 20, -50, 100);
                }

                // 2. Quầng răng cưa chớp nhoáng tại miệng (Shout Bubble)
                // Thể hiện tiếng thét gai góc bật ra khỏi cổ họng
                if (roarP < 0.3f) {
                    float shoutP = roarP / 0.3f;
                    int shoutAlpha = (int)(255 * (1.0f - shoutP));
                    GameUtils.setSeed(46);

                    Path2D.Double shoutShape = new Path2D.Double();
                    int numPoints = 12;
                    for (int i = 0; i < numPoints; i++) {
                        double a = (i * Math.PI * 2 / numPoints);
                        double r = 40 + GameUtils.vfxRandomInt(50);

                        // Kéo dài các gai răng cưa hướng về phía trước (hướng đòn đánh)
                        if (Math.cos(a) > 0) r *= 1.8;
                        r *= easeOutQuart(shoutP); // Bung rộng ra

                        double px = r * Math.cos(a);
                        double py = r * Math.sin(a);

                        if (i == 0) shoutShape.moveTo(px, py);
                        else shoutShape.lineTo(px, py);
                    }
                    shoutShape.closePath();

                    g2.setColor(GameUtils.getColor(255, 255, 255, shoutAlpha));
                    g2.setStroke(GameUtils.getStroke(5f));
                    g2.draw(shoutShape);
                }

                g2.setTransform(oldTx);

                // 3. Hiệu ứng gió thổi bạt mục tiêu (Rung lắc gió tại defCx, defCy)
                if (roarP > 0.3f && roarP < 0.8f) {
                    GameUtils.setSeed(counter);
                    int jitterX = -8 + GameUtils.vfxRandomInt(16);
                    int jitterY = -8 + GameUtils.vfxRandomInt(16);

                    // Vòng lốc gió quét qua người mục tiêu
                    g2.setColor(GameUtils.getColor(200, 240, 255, alpha/2));
                    g2.setStroke(GameUtils.getStroke(6f));
                    int swirl = (int)(120 * (1.0f - roarP));
                    g2.drawOval(defCx + jitterX - swirl/2, defCy + jitterY - swirl/2, swirl, swirl);
                }
            }
        }
    }

    /// =======================================================
    /// 102. MIMIC - BẮT CHƯỚC (HỆ NORMAL - STATUS)
    /// =======================================================
    public static void drawMimic(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Màu chủ đạo: Xanh ngọc (Tượng trưng cho Data / Trí tuệ)
        Color mimicColor = utils.GameUtils.getColor(50, 255, 200);

        if (counter <= 20) {
            // PHASE 1: Quét mục tiêu (Scanning)
            float alpha = (float) Math.sin((counter / 20f) * Math.PI);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(mimicColor);
            g2.setStroke(new BasicStroke(3));

            // Vòng tròn thu hẹp dần vào mục tiêu
            int scanRadius = 120 - (counter * 5);
            if (scanRadius > 0) {
                g2.drawOval(defCx - scanRadius, defCy - scanRadius, scanRadius * 2, scanRadius * 2);
                g2.drawRect(defCx - scanRadius - 10, defCy - scanRadius - 10, 20, 20); // Vẽ thêm viền định vị ngắm
            }

            // Điểm ảnh Data bay lơ lửng xung quanh Địch
            for (int i = 0; i < 4; i++) {
                int dx = defCx + (int)(Math.sin(counter * 0.5 + i * 1.5) * 50);
                int dy = defCy + (int)(Math.cos(counter * 0.5 + i * 1.5) * 50);
                g2.fillRect(dx, dy, 6, 6);
            }
        }
        else if (counter <= 40) {
            // PHASE 2: Quả cầu thông tin bay từ Địch về Ta
            float progress = (counter - 20) / 20f; // Chạy từ 0.0 đến 1.0
            int currentX = defCx + (int)((atkCx - defCx) * progress);

            // Bay theo đường vòng cung (Parabol)
            int arcHeight = 80;
            int currentY = defCy + (int)((atkCy - defCy) * progress) - (int)(Math.sin(progress * Math.PI) * arcHeight);

            // Vẽ cái đuôi sao chổi bám theo
            g2.setColor(utils.GameUtils.getColor(50, 255, 200, 150));
            g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(currentX, currentY, currentX + (defCx - atkCx)/8, currentY + (defCy - atkCy)/8);

            // Lõi quả cầu Data
            g2.setColor(Color.WHITE);
            g2.fillOval(currentX - 8, currentY - 8, 16, 16);
            g2.setColor(mimicColor);
            g2.drawOval(currentX - 14, currentY - 14, 28, 28);
        }
        else if (counter <= 60) {
            // PHASE 3: Hấp thụ và lóe chữ "EUREKA" (!?)
            float alpha = (float) Math.sin(((counter - 40) / 20f) * Math.PI);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // Lóe sáng bao quanh người tung chiêu
            RadialGradientPaint glow = new RadialGradientPaint(
                    new Point(atkCx, atkCy), 80f,
                    new float[]{0.0f, 1.0f},
                    new Color[]{utils.GameUtils.getColor(50, 255, 200, 200), utils.GameUtils.getColor(50, 255, 200, 0)}
            );
            g2.setPaint(glow);
            g2.fillOval(atkCx - 80, atkCy - 80, 160, 160);

            // Nổi text lên đỉnh đầu
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Impact", Font.BOLD, 40));
            // Text trôi nhẹ từ dưới lên
            g2.drawString("!?", atkCx - 15, atkCy - 40 - (int)(alpha * 15));
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 105. RECOVER - PHỤC HỒI (HỆ NORMAL - STATUS)
    /// =======================================================
    public static void drawRecover(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. HÀO QUANG PHỤC HỒI (Healing Aura)
        // Ánh sáng nhịp thở: Sáng lên ở giữa rồi mờ dần
        float auraAlpha = (float) Math.sin((counter / (float) maxFrames) * Math.PI) * 0.7f;
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, auraAlpha));

        int auraSize = 80 + (int)(Math.sin(counter * 0.2) * 15); // Vòng sáng co bóp nhẹ
        RadialGradientPaint glow = new RadialGradientPaint(
                new Point(atkCx, atkCy), auraSize,
                new float[]{0.0f, 0.4f, 1.0f},
                new Color[]{
                        utils.GameUtils.getColor(200, 255, 200, 220), // Trắng xanh lõi
                        utils.GameUtils.getColor(100, 255, 100, 150), // Xanh lục viền
                        utils.GameUtils.getColor(50, 255, 50, 0)      // Tan biến vào nền
                }
        );
        g2.setPaint(glow);
        g2.fillOval(atkCx - auraSize, atkCy - auraSize, auraSize * 2, auraSize * 2);

        // 2. CÁC HẠT NĂNG LƯỢNG HÌNH CHỮ THẬP (+) BAY LÊN
        for (int i = 0; i < 7; i++) {
            // Toán học vòng lặp: Giúp các hạt bay so le nhau liên tục
            float pProgress = ((counter + i * 9) % 60) / 60f;

            // Xòe ra các phía xung quanh Pokemon
            int px = atkCx - 50 + (i * 16) + (int)(Math.sin(counter * 0.1 + i) * 10);
            // Bay ngược từ dưới chân lên đỉnh đầu
            int py = atkCy + 60 - (int)(pProgress * 120);

            // Hạt mờ dần khi lên cao hoặc lúc mới xuất hiện
            float pAlpha = (float) Math.sin(pProgress * Math.PI);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, pAlpha));

            // Viền ngoài (Xanh lá đậm, nét to) để tạo độ phát sáng
            g2.setColor(utils.GameUtils.getColor(50, 200, 50, 180));
            g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(px - 5, py, px + 5, py); // Ngang
            g2.drawLine(px, py - 5, px, py + 5); // Dọc

            // Lõi trong (Trắng sáng, nét nhỏ)
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(px - 6, py, px + 6, py); // Ngang
            g2.drawLine(px, py - 6, px, py + 6); // Dọc
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 135. SOFT-BOILED - TRỨNG LUỘC LÒNG ĐÀO (HỆ NORMAL - STATUS)
    /// =======================================================
    public static void drawSoftBoiled(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Màu sắc đặc trưng của Trứng Chansey
        Color eggShell = utils.GameUtils.getColor(255, 220, 230); // Trắng hồng nhạt
        Color eggLine = utils.GameUtils.getColor(200, 150, 160); // Viền xám hồng
        Color yolkColor = utils.GameUtils.getColor(255, 200, 0); // Lòng đỏ vàng ươm
        Color healAura = utils.GameUtils.getColor(150, 255, 100); // Xanh lơ / Vàng chanh hồi máu

        int eggW = 30;
        int eggH = 40;
        int breakY = atkCy - 40; // Điểm trứng vỡ trên đầu

        // PHASE 1: Quả trứng rơi từ trên cao xuống (Frame 0 -> 25)
        if (counter <= 25) {
            float p = counter / 25f;
            int startY = atkCy - 120;
            int currentY = startY + (int)((breakY - startY) * p);

            // Hiệu ứng mờ ảo lúc mới xuất hiện
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1.0f, p * 3f)));

            // Vẽ quả trứng nguyên vẹn
            g2.setColor(eggShell);
            g2.fillOval(atkCx - eggW/2, currentY - eggH/2, eggW, eggH);
            g2.setColor(eggLine);
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(atkCx - eggW/2, currentY - eggH/2, eggW, eggH);

            // Highlight bóng bẩy
            g2.setColor(Color.WHITE);
            g2.fillOval(atkCx - eggW/4, currentY - eggH/4, 10, 15);
        }

        // PHASE 2: Trứng tách làm đôi, lòng đỏ rơi xuống (Frame 26 -> 45)
        if (counter > 25 && counter <= 45) {
            float p = (counter - 25) / 20f;

            // Hai nửa vỏ dạt ra hai bên và mờ dần
            int splitOffset = (int)(p * 30);
            float shellAlpha = 1.0f - p;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, shellAlpha));

            g2.setStroke(new BasicStroke(2));
            // Nửa bên trái
            g2.setColor(eggShell);
            g2.fillArc(atkCx - eggW/2 - splitOffset, breakY - eggH/2 + splitOffset/2, eggW, eggH, 90, 180);
            g2.setColor(eggLine);
            g2.drawArc(atkCx - eggW/2 - splitOffset, breakY - eggH/2 + splitOffset/2, eggW, eggH, 90, 180);

            // Nửa bên phải
            g2.setColor(eggShell);
            g2.fillArc(atkCx - eggW/2 + splitOffset, breakY - eggH/2 + splitOffset/2, eggW, eggH, 270, 180);
            g2.setColor(eggLine);
            g2.drawArc(atkCx - eggW/2 + splitOffset, breakY - eggH/2 + splitOffset/2, eggW, eggH, 270, 180);

            // Lòng đỏ (Yolk) rớt thẳng xuống người
            int yolkY = breakY + (int)(p * 50);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f - (p * 0.5f))); // Lòng đỏ tan vào người
            g2.setColor(yolkColor);
            g2.fillOval(atkCx - 12, yolkY - 12, 24, 24);
            g2.setColor(Color.WHITE);
            g2.fillOval(atkCx - 6, yolkY - 6, 8, 8); // Highlight lòng đỏ
        }

        // PHASE 3: Hào quang dinh dưỡng và dấu cộng (Frame 30 -> 60)
        if (counter >= 30) {
            int healCount = counter - 30;
            float healAlpha = (float) Math.sin((healCount / 30f) * Math.PI); // Sáng lên rồi tắt
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1.0f, healAlpha * 1.5f)));

            // 1. Vầng hào quang bung tỏa (Radial Glow)
            int auraSize = 60 + (int)(Math.sin(healCount * 0.3) * 15);
            RadialGradientPaint aura = new RadialGradientPaint(
                    new Point(atkCx, atkCy), auraSize,
                    new float[]{0.0f, 0.4f, 1.0f},
                    new Color[]{
                            Color.WHITE,
                            healAura,
                            utils.GameUtils.getColor(150, 255, 100, 0)
                    }
            );
            g2.setPaint(aura);
            g2.fillOval(atkCx - auraSize, atkCy - auraSize, auraSize * 2, auraSize * 2);

            // 2. Chữ thập (+) y tế bay lơ lửng xung quanh
            for (int i = 0; i < 5; i++) {
                float crossP = ((healCount + i * 6) % 30) / 30f; // Vòng lặp liên tục cho các dấu cộng

                int cx = atkCx - 40 + (i * 20) + (int)(Math.sin(healCount * 0.1 + i) * 10);
                int cy = atkCy + 30 - (int)(crossP * 80); // Bay từ dưới lên

                float crossAlpha = (float) Math.sin(crossP * Math.PI);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, crossAlpha));

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(cx - 5, cy, cx + 5, cy); // Ngang
                g2.drawLine(cx, cy - 5, cx, cy + 5); // Dọc
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 142. LOVELY KISS - NỤ HÔN NGỌT NGÀO (HỆ NORMAL - STATUS)
    /// =======================================================
    public static void drawLovelyKiss(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color lipColor = utils.GameUtils.getColor(255, 50, 100); // Hồng đỏ quyến rũ
        Color lipDark = utils.GameUtils.getColor(200, 20, 70);   // Màu tối của rãnh môi
        Color heartColor = utils.GameUtils.getColor(255, 100, 150); // Hồng phấn (Trái tim)

        // PHASE 1: NỤ HÔN BAY TỚI (Frame 0 -> 30)
        if (counter <= 30) {
            float p = counter / 30f;

            // Bay theo đường cong lượn sóng điệu đà (Hàm Sin)
            int curX = atkCx + (int)((defCx - atkCx) * p);
            int curY = atkCy + (int)((defCy - atkCy) * p) + (int)(Math.sin(p * Math.PI * 2) * 35);

            // Bờ môi phình to dần khi bay tới gần
            int lipW = 30 + (int)(p * 25);
            int lipH = 15 + (int)(p * 15);

            // Vệt hồng rớt lại phía sau (Kiss Trail)
            for(int i = 1; i <= 3; i++) {
                float trailP = Math.max(0, p - i * 0.1f);
                if(trailP > 0) {
                    int tx = atkCx + (int)((defCx - atkCx) * trailP);
                    int ty = atkCy + (int)((defCy - atkCy) * trailP) + (int)(Math.sin(trailP * Math.PI * 2) * 35);
                    g2.setColor(utils.GameUtils.getColor(255, 100, 150, (int)(150 * (1 - trailP))));
                    g2.fillOval(tx - 4, ty - 4, 8, 8);
                }
            }

            // ================= VẼ ĐÔI MÔI CHÚM CHÍM =================
            g2.setColor(lipColor);
            // Môi trên (2 vòng cung nối nhau)
            g2.fillArc(curX - lipW/2, curY - lipH/2, lipW/2, lipH, 0, 180); // Nửa trái
            g2.fillArc(curX, curY - lipH/2, lipW/2, lipH, 0, 180);          // Nửa phải
            // Môi dưới (1 vòng cung bự úp ngược)
            g2.fillArc(curX - lipW/2, curY - lipH/4, lipW, lipH, 180, 180);

            // Rãnh giữa môi (Đường kẻ ngang)
            g2.setColor(lipDark);
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(curX - lipW/2 + 4, curY + lipH/4 - 2, curX + lipW/2 - 4, curY + lipH/4 - 2);
        }

        // PHASE 2: HÔN TRÚNG ĐÍCH -> TỎA TRÁI TIM & BUỒN NGỦ (Frame 31 -> 60)
        if (counter > 30) {
            int localCount = counter - 30;
            float alpha = Math.max(0f, 1.0f - (localCount / 30f)); // Mờ dần
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // 1. Trái tim nổ tung tóe ra 6 hướng
            for (int i = 0; i < 6; i++) {
                double angle = i * (Math.PI / 3) + (localCount * 0.05); // Tỏa tròn
                int dist = localCount * 4;
                int hx = defCx + (int)(Math.cos(angle) * dist);
                int hy = defCy + (int)(Math.sin(angle) * dist);

                drawSimpleHeart(g2, hx, hy, 18, heartColor);
            }

            // 2. Ký tự "Zzz" bay lượn lên từ đỉnh đầu (Báo hiệu dính ru ngủ)
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1.0f, localCount / 10f)));
            g2.setFont(new Font("Comic Sans MS", Font.BOLD, 20 + localCount / 2)); // Font chữ mập mạp

            // Chữ Z lớn (Bay trước)
            int zX = defCx - 10 + (int)(Math.sin(localCount * 0.2) * 15);
            int zY = defCy - 30 - localCount * 2;

            g2.setColor(utils.GameUtils.getColor(50, 50, 50)); // Viền đen
            g2.drawString("Z", zX + 2, zY + 2);
            g2.setColor(utils.GameUtils.getColor(200, 240, 255)); // Lõi chữ xanh lơ nhạt
            g2.drawString("Z", zX, zY);

            // Chữ z nhỏ (Bay sau)
            if (localCount > 10) {
                int zX2 = defCx + 20 + (int)(Math.sin((localCount - 10) * 0.2) * 15);
                int zY2 = defCy - 10 - (localCount - 10) * 2;

                g2.setColor(utils.GameUtils.getColor(50, 50, 50));
                g2.drawString("z", zX2 + 2, zY2 + 2);
                g2.setColor(utils.GameUtils.getColor(200, 240, 255));
                g2.drawString("z", zX2, zY2);
            }
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 144. TRANSFORM - BIẾN HÌNH (HỆ NORMAL - STATUS)
    /// =======================================================
    public static void drawTransform(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 60;
        if (counter > maxFrames) return;

        Composite oldComp = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Màu sắc đặc trưng
        Color morphColor = utils.GameUtils.getColor(200, 100, 200); // Tím hồng (Ditto)
        Color scanColor = utils.GameUtils.getColor(100, 255, 200);  // Xanh lục lam (DNA Scan)

        // PHASE 1: Quét DNA mục tiêu (Frame 0 -> 30)
        if (counter <= 30) {
            float scanProgress = counter / 30f;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0, 1.0f - scanProgress)));

            // Vẽ vòng tròn quét (Scan ring) chạy từ trên đầu xuống dưới chân kẻ địch
            int scanY = defCy - 60 + (int)(120 * scanProgress);
            g2.setColor(scanColor);
            g2.setStroke(new BasicStroke(4));
            g2.drawOval(defCx - 40, scanY - 10, 80, 20);

            // Highlight của vòng quét
            g2.setColor(Color.WHITE);
            g2.fillOval(defCx - 40, scanY - 3, 10, 6);

            // Các vệt dữ liệu (Data particles) bay từ địch về phe ta
            if (counter > 10) {
                float dataProgress = (counter - 10) / 20f;
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));

                for (int i = 0; i < 4; i++) {
                    // Quỹ đạo bay lượn sóng
                    int offsetX = (int)(Math.sin(counter * 0.5 + i) * 25);
                    int curX = defCx + (int)((atkCx - defCx) * dataProgress) + offsetX;
                    int curY = defCy + (int)((atkCy - defCy) * dataProgress);

                    g2.setColor(scanColor);
                    g2.fillOval(curX - 4, curY - 4, 8, 8);
                    g2.setColor(Color.WHITE);
                    g2.fillOval(curX - 1, curY - 1, 3, 3); // Lõi sáng
                }
            }
        }

        // PHASE 2: Bao bọc bởi kén năng lượng dẻo (Frame 20 -> 50)
        if (counter >= 20 && counter <= 50) {
            float morphProgress = (counter - 20) / 30f;
            // Hiện lên rồi mờ đi
            float morphAlpha = (morphProgress < 0.5f) ? (morphProgress * 2f) : (1.0f - (morphProgress - 0.5f) * 2f);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, morphAlpha * 0.85f));

            // Quả cầu năng lượng co giãn liên tục (Jelly effect)
            int blobW = 90 + (int)(Math.sin(counter * 0.8) * 15);
            int blobH = 110 + (int)(Math.cos(counter * 0.8) * 15);

            g2.setColor(morphColor);
            g2.fillOval(atkCx - blobW/2, atkCy - blobH/2 + 10, blobW, blobH);

            // Lõi kén sáng hơn
            g2.setColor(utils.GameUtils.getColor(255, 180, 255));
            g2.fillOval(atkCx - blobW/3, atkCy - blobH/3 + 10, blobW*2/3, blobH*2/3);
        }

        // PHASE 3: Flash chớp sáng lóa che mắt người chơi (Frame 45 -> 60)
        if (counter >= 45) {
            float flashProgress = (counter - 45) / 15f;
            float flashAlpha = Math.max(0, 1.0f - flashProgress);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashAlpha));

            // Quầng sáng bùng ra cực to
            int flashSize = (int)(200 * Math.sin(flashProgress * Math.PI));
            g2.setColor(Color.WHITE);
            g2.fillOval(atkCx - flashSize/2, atkCy - flashSize/2, flashSize, flashSize);

            // Hai vệt sáng chéo hình chữ X (Starburst)
            g2.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(atkCx - flashSize + 20, atkCy - flashSize + 20, atkCx + flashSize - 20, atkCy + flashSize - 20);
            g2.drawLine(atkCx - flashSize + 20, atkCy + flashSize - 20, atkCx + flashSize - 20, atkCy - flashSize + 20);
        }

        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// 148: FLASH (CHỚP SÁNG LÀM MÙ LÒA)
    /// =======================================================
    public static void drawFlash(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int MAX_FRAMES = 65;
        if (counter > MAX_FRAMES) return; // Kết thúc hoạt ảnh

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // =======================================================
        // GIAI ĐOẠN 1 (Counter 0 -> 15): TÍCH TỤ ÁNH SÁNG Ở KẺ RA ĐÒN
        // =======================================================
        if (counter <= 15) {
            float progress = counter / 15f; // 0.0 -> 1.0

            // Lõi ánh sáng phình to dần
            int size = (int)(120 * progress);
            g2.setColor(GameUtils.getColor(255, 255, 200, (int)(255 * progress)));
            g2.fillOval(atkCx - size/2, atkCy - size/2, size, size);

            // Vẽ 8 tia sáng chớp nháy bắn ra xung quanh
            g2.setColor(GameUtils.getColor(255, 255, 255, (int)(255 * progress)));
            g2.setStroke(GameUtils.getStroke(2f + (3f * progress))); // Nét vẽ dày dần

            for (int i = 0; i < 8; i++) {
                // Xoay các tia sáng mượt mà theo counter
                double angle = (i * Math.PI / 4) + (counter * 0.15);
                int r1 = size / 2;               // Điểm bắt đầu tia sáng
                int r2 = r1 + (int)(40 * progress); // Điểm kết thúc tia sáng

                int x1 = atkCx + (int)(Math.cos(angle) * r1);
                int y1 = atkCy + (int)(Math.sin(angle) * r1);
                int x2 = atkCx + (int)(Math.cos(angle) * r2);
                int y2 = atkCy + (int)(Math.sin(angle) * r2);

                g2.drawLine(x1, y1, x2, y2);
            }
        }

        // =======================================================
        // GIAI ĐOẠN 2 (Counter 12 -> 45): CHỚP SÁNG TOÀN MÀN HÌNH (WHITEOUT)
        // =======================================================
        if (counter >= 12 && counter <= 45) {
            float flashAlpha = 1f;

            // Fade-in nhanh (3 frame)
            if (counter <= 15) {
                flashAlpha = (counter - 12) / 3f;
            }
            // Fade-out chậm rãi (30 frame)
            else {
                flashAlpha = 1f - ((counter - 15) / 30f);
            }

            // Chốt chặn an toàn cho dải màu 0-255
            if (flashAlpha < 0) flashAlpha = 0f;
            if (flashAlpha > 1) flashAlpha = 1f;

            g2.setColor(GameUtils.getColor(255, 255, 255, (int)(255 * flashAlpha)));

            // Vẽ 1 hình chữ nhật KHỔNG LỒ che phủ hoàn toàn mọi độ phân giải màn hình
            // Bất chấp sếp đang zoom camera hay UI thế nào
            g2.fillRect(-2000, -2000, 6000, 6000);
        }

        // =======================================================
        // GIAI ĐOẠN 3 (Counter 35 -> 65): MỤC TIÊU BỊ HOA MẮT (GIẢM ACCURACY)
        // =======================================================
        if (counter >= 35) {
            int dizzyFrames = counter - 35;
            float dizzyProgress = dizzyFrames / 30f; // 0.0 -> 1.0

            // Mờ dần về cuối
            float alpha = 1f - dizzyProgress;
            if (alpha < 0) alpha = 0;

            // Dùng màu xám đen để thể hiện việc "tối sầm mặt mũi"
            g2.setColor(GameUtils.getColor(40, 40, 40, (int)(200 * alpha)));
            g2.setStroke(GameUtils.getStroke(4f));

            // Vẽ 3 vòng tròn thu hẹp dần trói chặt vào mắt mục tiêu
            // Vòng tròn ép dẹp trục Y để trông có chiều sâu 3D
            int maxRadius = 150;
            int r1 = (int)(maxRadius * (1f - dizzyProgress));
            int r2 = (int)(maxRadius * 0.7f * (1f - dizzyProgress));
            int r3 = (int)(maxRadius * 0.4f * (1f - dizzyProgress));

            int eyeY = defCy - 20; // Nhích lên vùng đỉnh đầu/mắt

            if (r1 > 0) g2.drawOval(defCx - r1/2, eyeY - r1/4, r1, r1/2);
            if (r2 > 0) g2.drawOval(defCx - r2/2, eyeY - r2/4, r2, r2/2);
            if (r3 > 0) g2.drawOval(defCx - r3/2, eyeY - r3/4, r3, r3/2);
        }
    }

    /// =======================================================
    /// 150: SPLASH (TÓE NƯỚC - NHẢY CHỒM CHỒM VÔ DỤNG)
    /// =======================================================
    public static void drawSplash(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter, Image attackerImg) {
        int MAX_FRAMES = 95;
        if (counter > MAX_FRAMES) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Tọa độ mặt đất (Dưới chân kẻ ra đòn)
        int groundY = atkCy + 30;

        // Tính toán độ nhấp nhô (Y-offset) của Pokemon
        int jumpOffset = 0;

        // =======================================================
        // GIAI ĐOẠN 1 (Counter 0 -> 60): GIÃY GIỤA 3 NHỊP LÀM TÓE NƯỚC
        // =======================================================
        if (counter < 60) {
            int jumpDuration = 20; // Mỗi nhịp nhảy dài 20 frame
            int jumpFrame = counter % jumpDuration; // Chạy lặp lại 0 -> 19

            // Công thức Parabola úp ngược tạo cảm giác nảy lên (0 -> max -> 0)
            float progress = jumpFrame / (float) jumpDuration;
            jumpOffset = (int) (Math.sin(progress * Math.PI) * 45); // Nảy cao 45 pixel

            // 1. VẼ ẢNH POKEMON ĐANG NHÚN NHẢY
            if (attackerImg != null) {
                int imgW = attackerImg.getWidth(null);
                int imgH = attackerImg.getHeight(null);
                // Trừ đi jumpOffset để ảnh bị kéo lên trên
                g2.drawImage(attackerImg, atkCx - imgW/2, atkCy - imgH/2 - jumpOffset, null);
            }

            // 2. VẼ GỢN NƯỚC LAN TỎA DƯỚI CHÂN (Cố định ở mặt đất)
            int maxRippleW = 60;
            int maxRippleH = 20;

            float alphaRipple = 1f - progress; // Mờ dần khi lan rộng
            if (alphaRipple < 0) alphaRipple = 0;

            g2.setColor(GameUtils.getColor(100, 200, 255, (int) (255 * alphaRipple)));
            g2.setStroke(GameUtils.getStroke(2.5f));

            int currentW = (int) (maxRippleW * progress);
            int currentH = (int) (maxRippleH * progress);
            g2.drawOval(atkCx - currentW/2, groundY - currentH/2, currentW, currentH);

            int currentW2 = (int) (maxRippleW * 0.6f * progress);
            int currentH2 = (int) (maxRippleH * 0.6f * progress);
            g2.drawOval(atkCx - currentW2/2, groundY - currentH2/2, currentW2, currentH2);

            // 3. VẼ CÁC GIỌT NƯỚC BẮN LÊN THEO QUỸ ĐẠO PARABOLA
            int numDroplets = 6;
            g2.setColor(GameUtils.getColor(150, 230, 255, (int) (255 * alphaRipple)));

            for(int i = 0; i < numDroplets; i++) {
                double angle = -Math.PI/4 - (i * (Math.PI / 2 / (numDroplets - 1)));
                float speed = 7f + (i % 2);
                float gravity = 0.8f;

                int dropX = atkCx + (int) (Math.cos(angle) * speed * jumpFrame);
                // CẬP NHẬT: Nước bắn ra từ vị trí Pokemon đang nhảy (atkCy - jumpOffset)
                int dropY = (atkCy - jumpOffset + 20) + (int) (Math.sin(angle) * speed * jumpFrame + 0.5f * gravity * jumpFrame * jumpFrame);

                int dropSize = 3 + (i % 4);
                g2.fillOval(dropX - dropSize/2, dropY - dropSize/2, dropSize, dropSize);
            }
        } else {
            // Giai đoạn 2: Vẽ Pokemon đứng im lại trên mặt đất
            if (attackerImg != null) {
                int imgW = attackerImg.getWidth(null);
                int imgH = attackerImg.getHeight(null);
                g2.drawImage(attackerImg, atkCx - imgW/2, atkCy - imgH/2, null);
            }
        }

        // =======================================================
        // GIAI ĐOẠN 2 (Counter 60 -> 95): SỰ IM LẶNG NGƯỢNG NGÙNG "..."
        // =======================================================
        if (counter >= 60) {
            int dotFrame = counter - 60;
            int dotY = atkCy - 40 - (int)(dotFrame * 0.3f);
            int startX = atkCx - 18;
            int gap = 14;

            float alpha = 1f;
            if (dotFrame > 25) {
                alpha = 1f - ((dotFrame - 25) / 10f);
                if (alpha < 0) alpha = 0;
            }

            g2.setColor(GameUtils.getColor(50, 50, 50, (int)(255 * alpha)));
            if (dotFrame > 5)  g2.fillOval(startX, dotY, 6, 6);
            if (dotFrame > 10) g2.fillOval(startX + gap, dotY, 6, 6);
            if (dotFrame > 15) g2.fillOval(startX + gap * 2, dotY, 6, 6);
        }
    }

    /// =======================================================
    /// 159: SHARPEN (MÀI SẮC - SẮC BÉN HÓA CƠ THỂ)
    /// =======================================================
    public static void drawSharpen(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int MAX_FRAMES = 75;
        if (counter > MAX_FRAMES) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // =======================================================
        // GIAI ĐOẠN 1: CÁC LƯỠI DAO HỘI TỤ (Counter 0 -> 35)
        // =======================================================
        if (counter <= 35) {
            float p = counter / 35f; // 0.0 -> 1.0

            // Lưỡi dao mờ dần khi chạm vào tâm
            float alpha = 1f;
            if (p > 0.8f) alpha = 1f - ((p - 0.8f) * 5f);
            if (alpha < 0) alpha = 0;

            // Vòng tròn hội tụ thu nhỏ dần từ 150px về 0px
            int radius = (int) GameUtils.lerp(150, 0, p);

            // Ép nét vẽ thành góc vuông sắc cạnh (CAP_SQUARE) thay vì bo tròn
            g2.setColor(GameUtils.getColor(200, 230, 255, (int)(255 * alpha))); // Xanh thép / Kim loại
            g2.setStroke(GameUtils.getStroke(3f, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));

            // Triệu hồi 6 mũi dao/kim loại sắc lẹm từ ngoài đâm vào
            int numBlades = 6;
            for (int i = 0; i < numBlades; i++) {
                // Vừa tụ vào vừa xoay nhẹ như máy phay
                double angle = i * (Math.PI * 2 / numBlades) + (p * Math.PI / 2);

                g2.translate(atkCx, atkCy);
                g2.rotate(angle);

                // Vẽ cấu trúc mũi dao chữ V (Mũi nhọn hướng vào tâm)
                g2.drawLine(radius, 0, radius + 25, -12); // Lưỡi trên
                g2.drawLine(radius, 0, radius + 25, 12);  // Lưỡi dưới

                // Trục sống dao mờ hơn ở giữa
                g2.setColor(GameUtils.getColor(255, 255, 255, (int)(150 * alpha)));
                g2.drawLine(radius, 0, radius + 40, 0);

                // Trả lại màu cũ cho vòng lặp sau
                g2.setColor(GameUtils.getColor(200, 230, 255, (int)(255 * alpha)));

                // Hoàn trả tọa độ (Zero Allocation)
                g2.rotate(-angle);
                g2.translate(-atkCx, -atkCy);
            }
        }

        // =======================================================
        // GIAI ĐOẠN 2: ĐIỂM LÓE SÁNG GÓC CẠNH (GLINT) (Counter 25 -> 45)
        // =======================================================
        if (counter >= 25 && counter <= 45) {
            float p = (counter - 25) / 20f;
            // Dùng đồ thị Sin để ánh sáng bùng lên rồi vụt tắt (0 -> 1 -> 0)
            float scale = (float) Math.sin(p * Math.PI);
            int size = (int) (120 * scale);

            g2.setColor(GameUtils.getColor(255, 255, 255, (int)(255 * scale)));

            // Vẽ tia sáng hình chữ thập (Ngôi sao 4 cánh mài giũa)
            // Lõi mỏng dần về 2 đầu
            g2.setStroke(GameUtils.getStroke(4f * scale, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
            g2.drawLine(atkCx - size/2, atkCy, atkCx + size/2, atkCy);
            g2.drawLine(atkCx, atkCy - size/2, atkCx, atkCy + size/2);

            // Điểm chói ở lõi
            g2.fillOval(atkCx - size/8, atkCy - size/8, size/4, size/4);
        }

        // =======================================================
        // GIAI ĐOẠN 3: HÀO QUANG SẮC NHỌN TĂNG ATTACK (Counter 40 -> 75)
        // =======================================================
        if (counter >= 40) {
            float p = (counter - 40) / 35f; // 0.0 -> 1.0
            float alpha = 1f - p;
            if (alpha < 0) alpha = 0;

            // Chuyển sang màu Vàng Cam (Tượng trưng cho buff Attack)
            g2.setColor(GameUtils.getColor(255, 180, 50, (int)(220 * alpha)));
            g2.setStroke(GameUtils.getStroke(5f, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));

            // Dựng 5 trụ năng lượng đâm thẳng lên trời
            for (int i = 0; i < 5; i++) {
                int offsetX = -50 + i * 25; // Trải đều quanh người

                // Trụ bay ngược từ dưới lên
                int startY = atkCy + 50 - (int)(p * 80);
                int length = 30 + (i % 2 == 0 ? 20 : 0); // So le ngắn dài
                int endY = startY - length;

                // Thêm độ giật (Jitter) trục X để vệt sáng trông sắc bén như gai nhọn
                int jitterX = (int)(Math.sin(counter * 0.6 + i) * 4);

                g2.drawLine(atkCx + offsetX + jitterX, startY, atkCx + offsetX + jitterX, endY);
            }
        }
    }

    /// =======================================================
    /// 160: CONVERSION (BIẾN ĐỔI - QUÉT DỮ LIỆU ĐỔI HỆ)
    /// =======================================================
    public static void drawConversion(Graphics2D g2, int atkCx, int atkCy, int counter) {
        int MAX_FRAMES = 85;
        if (counter > MAX_FRAMES) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // =======================================================
        // GIAI ĐOẠN 1: LƯỚI QUÉT ĐỊNH VỊ (Counter 0 -> 40)
        // =======================================================
        if (counter <= 40) {
            float p = counter / 40f; // 0.0 -> 1.0
            float alpha = 1f;
            if (p > 0.8f) alpha = 1f - ((p - 0.8f) * 5f); // Fade out ở cuối
            if (alpha < 0) alpha = 0;

            g2.setColor(GameUtils.getColor(0, 255, 255, (int)(200 * alpha))); // Lục lam điện tử (Cyan)
            g2.setStroke(GameUtils.getStroke(2f));

            // 1. Khung ngoặc vuông (Targeting Brackets) nhấp nháy
            int boxW = 80;
            int boxH = 80;
            int bracketLen = 15;
            int edgeX = atkCx - boxW/2;
            int edgeY = atkCy - boxH/2;

            if (counter % 6 < 4) { // Hiệu ứng nhấp nháy On/Off liên tục
                // Góc Trái Trên
                g2.drawLine(edgeX, edgeY, edgeX + bracketLen, edgeY);
                g2.drawLine(edgeX, edgeY, edgeX, edgeY + bracketLen);
                // Góc Phải Trên
                g2.drawLine(atkCx + boxW/2, edgeY, atkCx + boxW/2 - bracketLen, edgeY);
                g2.drawLine(atkCx + boxW/2, edgeY, atkCx + boxW/2, edgeY + bracketLen);
                // Góc Trái Dưới
                g2.drawLine(edgeX, atkCy + boxH/2, edgeX + bracketLen, atkCy + boxH/2);
                g2.drawLine(edgeX, atkCy + boxH/2, edgeX, atkCy + boxH/2 - bracketLen);
                // Góc Phải Dưới
                g2.drawLine(atkCx + boxW/2, atkCy + boxH/2, atkCx + boxW/2 - bracketLen, atkCy + boxH/2);
                g2.drawLine(atkCx + boxW/2, atkCy + boxH/2, atkCx + boxW/2, atkCy + boxH/2 - bracketLen);
            }

            // 2. Tia quét (Scanline) di chuyển dọc từ trên xuống dưới
            int scanY = edgeY + (int)(boxH * p);
            g2.setColor(GameUtils.getColor(0, 255, 255, (int)(255 * alpha)));
            g2.drawLine(edgeX - 10, scanY, atkCx + boxW/2 + 10, scanY);

            // Dư ảnh (Trail) mờ mờ của tia quét
            g2.setColor(GameUtils.getColor(0, 255, 255, (int)(80 * alpha)));
            g2.fillRect(edgeX, scanY - 5, boxW, 5);
        }

        // =======================================================
        // GIAI ĐOẠN 2: DỮ LIỆU MÃ HÓA BAY XUNG QUANH (Counter 15 -> 65)
        // =======================================================
        if (counter >= 15 && counter <= 65) {
            int dataLife = counter - 15;
            float p = dataLife / 50f;
            float alpha = 1f;
            if (p < 0.2f) alpha = p * 5f; // Fade in
            if (p > 0.8f) alpha = 1f - ((p - 0.8f) * 5f); // Fade out
            if (alpha < 0) alpha = 0;

            int numBlocks = 6;
            for (int i = 0; i < numBlocks; i++) {
                // Quỹ đạo Elip xoay 3D (Ép dẹp trục Y, rX lớn hơn rY)
                double angle = (i * Math.PI * 2 / numBlocks) + (dataLife * 0.15);
                int rX = 55 - (int)(25 * p); // Quỹ đạo thu hẹp dần xoáy vào tâm
                int rY = 25 - (int)(12 * p);

                int dX = atkCx + (int)(Math.cos(angle) * rX);
                int dY = atkCy + (int)(Math.sin(angle) * rY);

                // RGB xoay vòng: Đỏ (Lửa/Đấu) - Xanh lá (Cỏ/Bọ) - Xanh lam (Nước/Bay)
                Color blockColor;
                if (i % 3 == 0) blockColor = GameUtils.getColor(255, 50, 50, (int)(200 * alpha));
                else if (i % 3 == 1) blockColor = GameUtils.getColor(50, 255, 50, (int)(200 * alpha));
                else blockColor = GameUtils.getColor(50, 150, 255, (int)(200 * alpha));

                g2.setColor(blockColor);

                // Dịch tọa độ và xoay từng khối dữ liệu (Data block)
                g2.translate(dX, dY);
                double spin = dataLife * 0.2 + i;
                g2.rotate(spin);

                // Vẽ khối vuông giả lập 3D Low-Poly
                int size = 8 + (i % 3) * 2;
                g2.drawRect(-size/2, -size/2, size, size);
                // Ô đặc xen kẽ ô rỗng cho đậm chất Matrix
                if (i % 2 == 0) g2.fillRect(-size/4, -size/4, size/2, size/2);

                // TRẢ TỌA ĐỘ NGAY LẬP TỨC (Zero Allocation)
                g2.rotate(-spin);
                g2.translate(-dX, -dY);
            }
        }

        // =======================================================
        // GIAI ĐOẠN 3: BUNG TỎA NĂNG LƯỢNG ĐỔI HỆ (Counter 50 -> 85)
        // =======================================================
        if (counter >= 50) {
            int burstLife = counter - 50;
            float p = burstLife / 35f;
            float alpha = 1f - p;
            if (alpha < 0) alpha = 0;

            // 1. Chớp flash thay máu (Giây phút kích hoạt đổi hệ)
            if (burstLife < 8) {
                float flashP = burstLife / 8f;
                g2.setColor(GameUtils.getColor(255, 255, 255, (int)(255 * (1f - flashP))));
                g2.fillOval(atkCx - 50, atkCy - 50, 100, 100);
            }

            // 2. Vẽ 2 khung đa giác nở to đan chéo nhau (Chất Cybernetics)
            g2.setStroke(GameUtils.getStroke(4f * alpha, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
            int bSize = (int)(150 * Math.pow(p, 0.5)); // Nở to rất nhanh (hàm pow)

            g2.translate(atkCx, atkCy);

            // Khung 1 (Vàng nhạt) xoay theo chiều kim đồng hồ
            g2.rotate(Math.PI / 4 + burstLife * 0.05);
            g2.setColor(GameUtils.getColor(255, 255, 100, (int)(200 * alpha)));
            g2.drawRect(-bSize/2, -bSize/2, bSize, bSize); // Vẽ Rect nhưng xoay 45 độ thành hình thoi
            g2.rotate(-(Math.PI / 4 + burstLife * 0.05));

            // Khung 2 (Tím neon) xoay ngược chiều kim đồng hồ
            g2.rotate(Math.PI / 4 - burstLife * 0.03);
            g2.setColor(GameUtils.getColor(255, 100, 255, (int)(150 * alpha)));
            g2.drawRect(-(bSize*2/3)/2, -(bSize*2/3)/2, bSize*2/3, bSize*2/3);
            g2.rotate(-(Math.PI / 4 - burstLife * 0.03));

            g2.translate(-atkCx, -atkCy);
        }
    }

    /// =======================================================
    /// 164: SUBSTITUTE (THẾ THÂN - BÚP BÊ KHỦNG LONG XANH)
    /// =======================================================
    public static void drawSubstitute(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int MAX_FRAMES = 90;
        if (counter > MAX_FRAMES) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Xác định hướng để ném búp bê ra phía trước mặt
        boolean isFacingRight = defCx >= atkCx;
        int dir = isFacingRight ? 1 : -1;

        // Tọa độ đặt búp bê (Ra trước mặt kẻ ra đòn một chút)
        int dollX = atkCx + dir * 45;
        int groundY = atkCy + 35; // Tọa độ mặt đất

        // =======================================================
        // GIAI ĐOẠN 1: TRỪ HP & NGƯNG TỤ NĂNG LƯỢNG (Counter 0 -> 25)
        // =======================================================
        if (counter < 25) {
            float p = counter / 25f; // 0.0 -> 1.0

            // Các vệt năng lượng sinh mệnh (Màu đỏ/trắng) rút từ cơ thể tụ lại phía trước
            int numSparks = 8;
            g2.setStroke(GameUtils.getStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            for (int i = 0; i < numSparks; i++) {
                double angle = i * (Math.PI * 2 / numSparks) + (counter * 0.2);
                // Bắt đầu từ rìa cơ thể, hút dần vào tâm (dollX, groundY - 20)
                int startRadius = 50 - (int)(50 * p);

                int sx = dollX + (int)(Math.cos(angle) * startRadius);
                int sy = (groundY - 20) + (int)(Math.sin(angle) * startRadius);

                g2.setColor(GameUtils.getColor(255, 100, 100, (int)(255 * (1f - p))));
                g2.drawLine(sx, sy, sx + (int)(Math.cos(angle)*5), sy + (int)(Math.sin(angle)*5));
            }
        }

        // =======================================================
        // GIAI ĐOẠN 2: BÙM! KHÓI NỔ BIẾN HÌNH (Counter 20 -> 50)
        // =======================================================
        if (counter >= 20 && counter <= 50) {
            int smokeLife = counter - 20;
            float p = smokeLife / 30f;
            float alpha = 1f - p;
            if (alpha < 0) alpha = 0;

            // Mây khói phình to
            int cloudSize = (int)(100 * Math.pow(p, 0.5)); // Nở bung nhanh ở đầu

            g2.setColor(GameUtils.getColor(220, 220, 220, (int)(255 * alpha))); // Khói trắng xám
            g2.fillOval(dollX - cloudSize/2, groundY - 20 - cloudSize/2, cloudSize, cloudSize);

            // Vòng sóng xung kích (Shockwave)
            g2.setStroke(GameUtils.getStroke(4f * alpha));
            int waveSize = (int)(150 * p);
            g2.drawOval(dollX - waveSize/2, groundY - 20 - waveSize/2, waveSize, waveSize);
        }

        // =======================================================
        // GIAI ĐOẠN 3: BÚP BÊ THẾ THÂN RƠI XUỐNG VÀ NẢY (Counter 25 -> 90)
        // =======================================================
        if (counter >= 25) {
            int dollLife = counter - 25;
            float alpha = 1f;
            if (counter > 80) alpha = 1f - ((counter - 80) / 10f); // Mờ đi ở 10 frame cuối
            if (alpha < 0) alpha = 0;

            // Toán học nảy (Bouncing): Dùng trị tuyệt đối của Sin giảm dần biên độ
            int bounceY = 0;
            if (dollLife < 30) { // Nảy trong 30 frame đầu
                float bounceP = dollLife / 30f; // 0 -> 1
                // Math.abs(sin) tạo đường cong nhấp nhô, nhân với (1-p) để nảy thấp dần
                bounceY = (int)(Math.abs(Math.sin(bounceP * Math.PI * 3)) * 40 * (1f - bounceP));
            }

            int drawY = groundY - bounceY;

            // --- BẮT ĐẦU VẼ BÚP BÊ (THỦ TỤC ZERO ALLOCATION) ---
            g2.translate(dollX, drawY);
            if (!isFacingRight) g2.scale(-1, 1); // Lật búp bê quay mặt về phía địch

            int a = (int)(255 * alpha);
            Color darkGreen = GameUtils.getColor(70, 160, 90, a);
            Color lightGreen = GameUtils.getColor(120, 220, 130, a);
            Color bellyColor = GameUtils.getColor(240, 250, 210, a);
            Color blackLines = GameUtils.getColor(40, 50, 40, a);

            // 1. Hai cái tai nấm/sừng nhỏ trên đầu
            g2.setColor(darkGreen);
            g2.fillOval(-15, -45, 12, 18);
            g2.fillOval(5, -45, 12, 18);

            // 2. Thân hình mập mạp (Body dưới)
            g2.setColor(lightGreen);
            g2.fillOval(-22, -25, 44, 35);

            // 3. Đầu tròn (Head)
            g2.fillOval(-18, -40, 36, 32);

            // 4. Cái bụng màu kem (Belly)
            g2.setColor(bellyColor);
            g2.fillOval(-15, -15, 30, 22);
            // Các đường sọc ngang bụng đặc trưng
            g2.setColor(blackLines);
            g2.setStroke(GameUtils.getStroke(2f));
            g2.drawLine(-10, -5, 10, -5);
            g2.drawLine(-8, 0, 8, 0);

            // 5. Tay ngắn mập mạp
            g2.setColor(lightGreen);
            g2.fillOval(12, -20, 14, 12); // Tay trước
            g2.fillOval(-26, -20, 14, 12); // Tay sau

            // 6. Đôi mắt hạt đậu đen (Cực kỳ vô tri và dễ thương)
            g2.setColor(blackLines);
            g2.fillOval(4, -32, 5, 7); // Mắt phải (Hướng ra trước)
            g2.fillOval(-12, -32, 5, 7); // Mắt trái

            // Viền Outline cho toàn bộ búp bê để mang phong cách hoạt hình (Anime)
            g2.setStroke(GameUtils.getStroke(2.5f));
            g2.drawOval(-18, -40, 36, 32); // Đầu
            g2.drawOval(-22, -25, 44, 35); // Thân

            // Trả lại hệ tọa độ (Tuyệt đối không rớt rác)
            if (!isFacingRight) g2.scale(-1, 1);
            g2.translate(-dollX, -drawY);
        }
    }

    /// =======================================================
    /// HÀM VFX ĐỘC LẬP CHO CHIÊU SKETCH (166)
    /// =======================================================
    public static void drawSketchVFX(Graphics2D g2, Rectangle attackerRect, Rectangle defenderRect, int counter) {
        int ax = attackerRect.x + attackerRect.width / 2;
        int ay = attackerRect.y + attackerRect.height / 2;
        int dx = defenderRect.x + defenderRect.width / 2;
        int dy = defenderRect.y + defenderRect.height / 2;

        Composite oldComp = g2.getComposite();

        // GIAI ĐOẠN 1 (Frame 0-30): Họa sĩ pha màu (Vòng cung cầu vồng xoay quanh)
        if (counter < 30) {
            float progress = counter / 30f;
            g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Vẽ 3 quỹ đạo màu sắc khác nhau xoay quanh người ra đòn
            Color[] colors = { Color.RED, Color.GREEN, Color.BLUE };
            for (int i = 0; i < 3; i++) {
                int angle = (counter * 15) + (i * 120);
                int px = ax + (int) (Math.cos(Math.toRadians(angle)) * 40);
                int py = ay + (int) (Math.sin(Math.toRadians(angle)) * 20);

                g2.setColor(colors[i]);
                g2.fillOval(px - 6, py - 6, 12, 12); // Đầu cọ

                // Vệt sơn mờ dần
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f - progress));
                g2.drawArc(ax - 40, ay - 20, 80, 40, angle, 90);
                g2.setComposite(oldComp);
            }
        }
        // GIAI ĐOẠN 2 (Frame 30-60): Vung cọ phác họa mục tiêu
        else if (counter < 60) {
            int t = counter - 30;

            // Vẽ nét cọ chữ Z màu trắng viền đen quét qua kẻ địch
            if (t < 20) {
                int lineLen = t * 6; // Độ dài nét vẽ tăng dần
                g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                // Viền đen
                g2.setColor(GameUtils.getColor(50, 50, 50, 150));
                g2.drawLine(dx - 50, dy - 20, dx - 50 + lineLen, dy - 20); // Nét ngang

                // Lõi trắng
                g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(Color.WHITE);
                g2.drawLine(dx - 50, dy - 20, dx - 50 + lineLen, dy - 20);
            }

            // Giọt sơn (Paint splatters) bắn tung tóe quanh mục tiêu
            Color[] paintColors = { GameUtils.getColor(255, 100, 100), GameUtils.getColor(100, 255, 100), GameUtils.getColor(100, 100, 255), GameUtils.getColor(255, 255, 100) };
            for (int i = 0; i < 4; i++) {
                int spread = t * 2;
                int px = dx + (int) (Math.cos(i * Math.PI / 2 + t * 0.1) * spread);
                int py = dy + (int) (Math.sin(i * Math.PI / 2 + t * 0.1) * spread);

                // Hạt sơn teo nhỏ dần
                int radius = 16 - (t / 2);
                if (radius > 0) {
                    g2.setColor(paintColors[i]);
                    g2.fillOval(px - radius / 2, py - radius / 2, radius, radius);
                }
            }
        }
        // GIAI ĐOẠN 3 (Frame 60-90): Sao chép dữ liệu (Hút tinh hoa về)
        else if (counter < 90) {
            int t = counter - 60;
            float progress = t / 20f; // Bay về mất 20 frame
            if (progress > 1.0f) progress = 1.0f;

            // Quả cầu tri thức bay từ Địch về Ta
            int orbX = dx + (int) ((ax - dx) * progress);
            int orbY = dy + (int) ((ay - dy) * progress);

            if (t < 20) {
                // Quả cầu bay
                g2.setColor(Color.WHITE);
                g2.fillOval(orbX - 6, orbY - 6, 12, 12);

                // Vệt sáng bao quanh quả cầu
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
                g2.setColor(GameUtils.getColor(150, 200, 255));
                g2.fillOval(orbX - 12, orbY - 12, 24, 24);
                g2.setComposite(oldComp);
            }
            else {
                // Chạm đích (Frame 80-90): Lóe sáng "Eureka!"
                float flashProgress = (t - 20) / 10f; // 10 frame lóe sáng
                float flashAlpha = 1.0f - flashProgress;
                if (flashAlpha < 0f) flashAlpha = 0f;

                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashAlpha));
                g2.setColor(GameUtils.getColor(255, 255, 200)); // Vàng nhạt chói lóa
                int flashR = (int) (40 + (flashProgress * 60)); // Phình to ra
                g2.fillOval(ax - flashR / 2, ay - flashR / 2, flashR, flashR);
                g2.setComposite(oldComp);
            }
        }
    }

    /// =======================================================
    /// HÀM VFX ĐỘC LẬP CHO CHIÊU MIND READER (170)
    /// =======================================================
    public static void drawMindReader(Graphics2D g2, int dx, int dy, int counter) {
        Composite oldComp = g2.getComposite();

        // GIAI ĐOẠN 1 (Frame 0-25): Quét dữ liệu (Scanning)
        if (counter < 25) {
            float progress = counter / 25f;
            int scanY = dy - 50 + (int) (100 * progress); // Laser lướt từ trên đỉnh đầu xuống chân

            // Vẽ màn quét mờ mờ lưu lại phía sau
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
            g2.setColor(utils.GameUtils.getColor(100, 200, 255)); // Xanh điện tử (Cyan)
            g2.fillRect(dx - 40, dy - 50, 80, (int) (100 * progress));

            // Tia laser quét ngang
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            g2.setStroke(new BasicStroke(3));
            g2.setColor(utils.GameUtils.getColor(50, 255, 255));
            g2.drawLine(dx - 50, scanY, dx + 50, scanY);

            // Chấm tròn chớp nháy 2 bên tia laser
            if (counter % 4 < 2) {
                g2.setColor(Color.WHITE);
                g2.fillOval(dx - 55, scanY - 4, 8, 8);
                g2.fillOval(dx + 47, scanY - 4, 8, 8);
            }
        }
        // GIAI ĐOẠN 2 & 3 (Frame 25-60): Khóa tâm ngắm (Lock-on Reticle)
        else if (counter <= 60) {
            int t = counter - 25;
            float progress = Math.min(1.0f, t / 20f); // Hoàn thành thu nhỏ ở frame 45

            // Tâm ngắm bóp nhỏ từ 100px xuống 50px
            int size = 100 - (int) (50 * progress);
            int half = size / 2;

            // Đổi màu: Đang khóa (Đỏ), Khóa xong chớp nháy (Vàng)
            Color reticleColor = utils.GameUtils.getColor(255, 50, 50);
            if (t > 20 && t % 6 < 3) {
                reticleColor = utils.GameUtils.getColor(255, 255, 0); // Chớp vàng báo hiệu "Đã khóa chết"
            }

            g2.setColor(reticleColor);
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // 1. Vẽ vòng tròn tâm ngắm
            g2.drawOval(dx - half, dy - half, size, size);

            // 2. Vẽ 4 góc chữ thập (Crosshairs) xoay vòng vòng
            for (int i = 0; i < 4; i++) {
                // Xoay tâm ngắm liên tục
                double angle = Math.toRadians((t * 8) + (i * 90));

                // Điểm bắt đầu và kết thúc của 1 vạch chữ thập
                int x1 = (int) (Math.cos(angle) * (half - 10));
                int y1 = (int) (Math.sin(angle) * (half - 10));
                int x2 = (int) (Math.cos(angle) * (half + 15));
                int y2 = (int) (Math.sin(angle) * (half + 15));

                g2.drawLine(dx + x1, dy + y1, dx + x2, dy + y2);
            }

            // 3. Chấm đỏ hồng tâm
            g2.fillOval(dx - 3, dy - 3, 6, 6);

            // GIAI ĐOẠN 3: Lóe sáng chốt hạ ở 10 frame cuối
            if (counter > 50) {
                float flashFade = 1.0f - ((counter - 50) / 10f);
                if (flashFade > 0) {
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashFade));
                    g2.setColor(Color.WHITE);
                    g2.fillOval(dx - 40, dy - 40, 80, 80);
                }
            }
        }

        g2.setComposite(oldComp);
    }

}
