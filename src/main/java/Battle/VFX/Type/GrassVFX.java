package Battle.VFX.Type;

import utils.GameUtils;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

import static Battle.VFX.VFXHelper.*;

public class GrassVFX {
    /// =======================================================
    /// CHIÊU LEECH SEED (ID 73) - BẮN HẠT GIỐNG & DÂY LEO QUẤN CHẶT
    /// =======================================================
    public static void drawLeechSeed(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int flyDuration = 25;
        int maxDuration = 90;
        if (counter > maxDuration) return;

        float globalAlpha = (counter > maxDuration - 10) ? Math.max(0, 1.0f - (counter - (maxDuration - 10)) / 10f) : 1.0f;
        Composite oldComposite = g2.getComposite();

        // 1. HẠT GIỐNG BAY (CÓ VỆT SÁNG NĂNG LƯỢNG)
        if (counter <= flyDuration) {
            float progress = (float) counter / flyDuration;
            int currentX = (int) (atkCx + (defCx - atkCx) * progress);
            int currentY = (int) (atkCy + (defCy - atkCy) * progress - Math.sin(progress * Math.PI) * 120);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));

            // Vẽ vệt sáng (Trail) phía sau hạt giống
            g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(144, 238, 144, 150)); // Xanh nhạt trong suốt
            g2.drawLine(atkCx, atkCy, currentX, currentY);

            // Hạt giống lõi
            g2.setColor(GameUtils.getColor(101, 67, 33)); // Nâu đậm
            g2.fillOval(currentX - 8, currentY - 12, 16, 24);
            g2.setColor(GameUtils.getColor(50, 205, 50)); // Mầm xanh
            g2.fillOval(currentX - 6, currentY - 16, 12, 14);
        }
        // 2. DÂY LEO MỌC RA VÀ SIẾT CHẶT
        else {
            int vineAge = counter - flyDuration;

            // Ánh sáng chớp rễ
            if (vineAge < 15) {
                float flashAlpha = 1.0f - (vineAge / 15f);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashAlpha * globalAlpha));
                g2.setColor(GameUtils.getColor(144, 238, 144, 200));
                int flashSize = 40 + vineAge * 10;
                g2.fillOval(defCx - flashSize/2, defCy - flashSize/2, flashSize, flashSize);
            }

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));

            // Góc mọc của dây (Tối đa 280 độ để tạo kén hở)
            int growthAngle = Math.min(280, vineAge * 15);

            // GỌI HÀM VẼ DÂY LEO (Tái sử dụng code vẽ để khớp 100% với hàm vĩnh viễn)
            draw3DVines(g2, defCx, defCy, growthAngle, 0);

            // Hạt năng lượng hút máu (Chỉ bốc lên khi đang hút)
            if (vineAge > 20) {
                java.util.Random rand = new java.util.Random(73);
                for(int i = 0; i < 6; i++) {
                    int orbAge = vineAge - 20 - (i * 5);
                    if (orbAge > 0 && orbAge < 30) {
                        int ox = defCx + rand.nextInt(80) - 40;
                        int oy = defCy + 20 - (orbAge * 3) + rand.nextInt(20);

                        float orbAlpha = Math.max(0, 1.0f - (orbAge / 30f));
                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, orbAlpha * globalAlpha));
                        g2.setColor(GameUtils.getColor(152, 251, 152));
                        g2.fillOval(ox, oy, 8, 8);
                        g2.setColor(Color.WHITE);
                        g2.fillOval(ox + 2, oy + 2, 4, 4);
                    }
                }
            }
        }
        g2.setComposite(oldComposite);
    }

    /// =======================================================
    /// CHIÊU VINE WHIP (ID 22) - QUẤT ROI MÂY CHỮ X (ĐÃ FIX CRASH)
    /// =======================================================
    public static void drawVineWhip(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxDuration = 55;
        if (counter > maxDuration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();

        // 1. VẼ 2 SỢI ROI MÂY (Whip 1 và Whip 2)
        for (int w = 0; w < 2; w++) {
            int whipAge = counter - (w * 4);

            if (whipAge > 0 && whipAge < 40) {
                float t = Math.min(1.0f, whipAge / 8f);
                float u = 1.0f - t;

                float alpha = 1.0f;
                if (whipAge > 20) {
                    alpha = 1.0f - (whipAge - 20) / 20f;
                }
                // Ép cứng giới hạn Alpha cho cực kỳ an toàn
                alpha = Math.max(0f, Math.min(1.0f, alpha));
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                int startX = atkCx + (w == 0 ? -20 : 20);
                int startY = atkCy + 10;

                int targetX, targetY, ctrlX, ctrlY;
                if (w == 0) {
                    targetX = defCx + 70;
                    targetY = defCy + 50;
                    ctrlX = defCx - 90;
                    ctrlY = defCy - 90;
                } else {
                    targetX = defCx - 70;
                    targetY = defCy - 50;
                    ctrlX = defCx + 90;
                    ctrlY = defCy + 90;
                }

                int nP1x = (int)(u * startX + t * ctrlX);
                int nP1y = (int)(u * startY + t * ctrlY);
                int nP2x = (int)(u*u * startX + 2*u*t * ctrlX + t*t * targetX);
                int nP2y = (int)(u*u * startY + 2*u*t * ctrlY + t*t * targetY);

                java.awt.geom.QuadCurve2D.Double vine = new java.awt.geom.QuadCurve2D.Double(
                        startX, startY, nP1x, nP1y, nP2x, nP2y
                );

                g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(0, 80, 0));
                g2.draw(vine);

                g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(GameUtils.getColor(50, 205, 50));
                g2.draw(vine);

                g2.setColor(GameUtils.getColor(34, 139, 34));
                for (float leafT = 0.15f; leafT <= t; leafT += 0.15f) {
                    float lu = 1.0f - leafT;
                    int lx = (int)(lu*lu * startX + 2*lu*leafT * ctrlX + leafT*leafT * targetX);
                    int ly = (int)(lu*lu * startY + 2*lu*leafT * ctrlY + leafT*leafT * targetY);

                    double dx = 2*lu*(ctrlX - startX) + 2*leafT*(targetX - ctrlX);
                    double dy = 2*lu*(ctrlY - startY) + 2*leafT*(targetY - ctrlY);
                    double angle = Math.atan2(dy, dx);

                    int leafIndex = (int)(leafT * 100);
                    double leafAngle = angle + (leafIndex % 2 == 0 ? 0.8 : -0.8);

                    java.awt.geom.AffineTransform tx = g2.getTransform();
                    g2.translate(lx, ly);
                    g2.rotate(leafAngle);
                    g2.fillOval(-6, -3, 12, 6);
                    g2.setTransform(tx);
                }

                // [ĐÃ KHÓA TỬ TẠI ĐÂY] HIỆU ỨNG VA CHẠM KHI ROI TRÚNG ĐÍCH
                if (t >= 0.8f && whipAge < 16) {
                    float impactAlpha = 1.0f;
                    if (whipAge > 8) {
                        impactAlpha = 1.0f - (whipAge - 8) / 8f;
                    }

                    // Khóa 2 đầu: không bao giờ cho nhỏ hơn 0 hoặc lớn hơn 1
                    float finalAlpha = Math.max(0f, Math.min(1.0f, impactAlpha * alpha));

                    if (finalAlpha > 0) {
                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, finalAlpha));
                        g2.setColor(Color.WHITE);
                        g2.setStroke(new BasicStroke(4));

                        int hitX = defCx + (w == 0 ? 10 : -10);
                        int hitY = defCy + (w == 0 ? 10 : -10);
                        g2.drawLine(hitX - 20, hitY - 20, hitX + 20, hitY + 20);
                        g2.drawLine(hitX - 20, hitY + 20, hitX + 20, hitY - 20);
                        g2.fillOval(hitX - 8, hitY - 8, 16, 16);
                    }
                }
            }
        }

        // 2. VẼ LÁ CÂY VĂNG TUNG TOÉ
        if (counter > 10) {
            int leafAge = counter - 10;
            // Khóa an toàn nốt chỗ này
            float leafAlpha = Math.max(0f, Math.min(1.0f, 1.0f - (leafAge / 35f)));

            if (leafAlpha > 0) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, leafAlpha));

                java.util.Random rand = new java.util.Random(22);
                for (int i = 0; i < 8; i++) {
                    int speedX = (rand.nextInt(20) - 10);
                    int speedY = -(rand.nextInt(12) + 5);

                    int lx = defCx + speedX * leafAge;
                    int ly = defCy + speedY * leafAge + (int)(0.6 * leafAge * leafAge); // Trọng lực rơi
                    double angle = leafAge * 0.2 * (i % 2 == 0 ? 1 : -1);

                    java.awt.geom.AffineTransform oldTx = g2.getTransform();
                    g2.translate(lx, ly);
                    g2.rotate(angle);

                    g2.setColor(GameUtils.getColor(34, 139, 34));
                    g2.fillOval(-7, -4, 14, 8);
                    g2.setColor(GameUtils.getColor(144, 238, 144));
                    g2.drawLine(-5, 0, 5, 0);

                    g2.setTransform(oldTx);
                }
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// ID 75: RAZOR LEAF (PHI TIÊU LÁ)
    /// Hiệu ứng: Phóng liên tiếp 5 chiếc lá xoay tít tủa ra hai bên.
    /// Chạm mục tiêu sẽ để lại vết chém lóe sáng sắc lẹm.
    /// =======================================================
    public static void drawRazorLeaf(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int numLeaves = 18;          // Số lượng lá
        int gatherTime = 20;         // Thời gian múa tụ lá quanh người (20 frame)
        int flyDuration = 16;        // Thời gian bay của 1 lá (16 frame)
        int delayBetweenLeaves = 2;  // Tốc độ xả đạn

        for (int i = 0; i < numLeaves; i++) {
            int launchFrame = gatherTime + i * delayBetweenLeaves;
            int hitFrame = launchFrame + flyDuration;

            // Kích cỡ lá (nhỏ to xen kẽ)
            float scale = 0.5f + ((i * 7) % 10) / 10.0f;
            int length = (int) (16 * scale);
            int width = (int) (7 * scale);

            // Vẽ hình lá
            Polygon leaf = new Polygon();
            leaf.addPoint(length, 0);
            leaf.addPoint(0, width);
            leaf.addPoint(-length, 0);
            leaf.addPoint(0, -width);

            // --- GIAI ĐOẠN 1: TUNG LÁ XOAY QUANH NGƯỜI (TỤ KHÍ) ---
            if (counter < launchFrame) {
                int r = 30 + ((i * 11) % 25);
                double theta = (i * Math.PI * 2 / numLeaves) + counter * 0.25;

                int lx = (int) (atkCx + r * Math.cos(theta));
                int ly = (int) (atkCy + r * Math.sin(theta) + Math.sin(counter * 0.2 + i) * 10);

                double rotAngle = counter * 0.4 + i; // Lá tự xoay quanh nó
                int alpha = Math.min(255, counter * 20);

                java.awt.geom.AffineTransform oldXForm = g2.getTransform();
                g2.translate(lx, ly);
                g2.rotate(rotAngle);

                g2.setColor(GameUtils.getColor(34, 139, 34, alpha));
                g2.fillPolygon(leaf);
                g2.setColor(GameUtils.getColor(173, 255, 47, alpha));
                g2.setStroke(new BasicStroke(1.0f + scale));
                g2.drawPolygon(leaf);
                g2.setColor(GameUtils.getColor(0, 100, 0, alpha));
                g2.drawLine(-length + 2, 0, length - 2, 0);

                g2.setTransform(oldXForm);

            }
            // --- GIAI ĐOẠN 2: BAY TỦA RA 2 BÊN SƯỜN BẰNG ĐƯỜNG CONG BÉZIER ---
            else if (counter <= hitFrame) {
                // Lấy lại vị trí cuối cùng của lá trước khi tách lốc xoáy
                int r_start = 30 + ((i * 11) % 25);
                double theta_start = (i * Math.PI * 2 / numLeaves) + launchFrame * 0.25;
                int startX = (int) (atkCx + r_start * Math.cos(theta_start));
                int startY = (int) (atkCy + r_start * Math.sin(theta_start) + Math.sin(launchFrame * 0.2 + i) * 10);

                float prog = (counter - launchFrame) / (float)flyDuration; // 0.0 -> 1.0

                // Thuật toán Bézier chia gọng kìm 2 bên
                int midX = (startX + defCx) / 2;
                int midY = (startY + defCy) / 2;
                double angleToDef = Math.atan2(defCy - startY, defCx - startX);

                // Nửa chẵn bay vồng sang Tả, nửa lẻ bay vồng sang Hữu
                int spreadDirection = (i % 2 == 0 ? 1 : -1);

                // Độ phình của vòng cung (Cách đường chim bay từ 80px đến 160px)
                int curveRadius = 80 + ((i * 27) % 80);

                // Điểm bẻ cong (Control Point)
                int ctrlX = (int) (midX + curveRadius * spreadDirection * Math.cos(angleToDef + Math.PI/2));
                int ctrlY = (int) (midY + curveRadius * spreadDirection * Math.sin(angleToDef + Math.PI/2));

                // Công thức Quadratic Bézier
                float u = 1.0f - prog;
                int lx = (int) (u * u * startX + 2 * u * prog * ctrlX + prog * prog * defCx);
                int ly = (int) (u * u * startY + 2 * u * prog * ctrlY + prog * prog * defCy);

                // Lá xoay tít như cối xay gió
                double rotAngle = counter * 0.5 + i;

                java.awt.geom.AffineTransform oldXForm = g2.getTransform();
                g2.translate(lx, ly);
                g2.rotate(rotAngle);

                g2.setColor(GameUtils.getColor(34, 139, 34));
                g2.fillPolygon(leaf);
                g2.setColor(GameUtils.getColor(173, 255, 47));
                g2.setStroke(new BasicStroke(1.0f + scale));
                g2.drawPolygon(leaf);
                g2.setColor(GameUtils.getColor(0, 100, 0));
                g2.drawLine(-length + 2, 0, length - 2, 0);

                g2.setTransform(oldXForm);

            }
            // --- GIAI ĐOẠN 3: [ĐÃ SỬA] VẾT CẮT SẮC BÉN DỒN DẬP Ở PHÍA ĐỐI THỦ ---
            else if (counter < hitFrame + 10) {
                float slashProg = (counter - hitFrame) / 10.0f; // Vết chém tồn tại trong 10 frame (mượt hơn)
                int alpha = (int)(255 * (1.0f - slashProg));
                alpha = Math.max(0, Math.min(255, alpha));

                // Xoay góc chém hỗn loạn để trông như chém băm vằm
                double slashAngle = Math.atan2(defCy - atkCy, defCx - atkCx) + Math.PI/4 + ((i * 17) % 6) * (Math.PI/3.0);

                // ==========================================
                // TẠO ĐA GIÁC VẾT CHÉM (SẮC VÀ ĐẬM NÉT)
                // ==========================================
                java.awt.geom.AffineTransform oldXForm = g2.getTransform();
                g2.translate(defCx, defCy); // Dời trục tọa độ về tâm kẻ phòng thủ
                g2.rotate(slashAngle);      // Xoay góc vết chém

                // Thước đo vết chém to bản và dài
                int slashLen = 35 + ((i * 11) % 30);
                int slashThick = 5; // Độ dày con thoi

                // Đa giác con thoi sắc nhọn
                Polygon slashPoly = new Polygon();
                slashPoly.addPoint(slashLen / 2, 0);   // Mũi nhọn 1
                slashPoly.addPoint(0, slashThick);      // Bụng phình
                slashPoly.addPoint(-slashLen / 2, 0);  // Mũi nhọn 2
                slashPoly.addPoint(0, -slashThick);     // Bụng phình

                // 1. Tô màu viền (Neon xanh đọt chuối - Lime Green) sáng chói
                g2.setColor(GameUtils.getColor(173, 255, 47, alpha));
                g2.setStroke(new BasicStroke(3.0f));
                g2.drawPolygon(slashPoly);

                // 2. Tô màu lõi (Trắng lóe sáng - White) nổi bật
                g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
                g2.fillPolygon(slashPoly);

                g2.setTransform(oldXForm);
            }
        }
    }

    /// =======================================================
    /// ID -76: SOLAR BEAM (GIAI ĐOẠN 1 - TỤ QUANG NĂNG)
    /// Hiệu ứng: Quầng sáng mặt trời bùng lên quanh cơ thể,
    /// hút hàng chục vệt sáng lấp lánh từ môi trường vào tâm.
    /// =======================================================
    public static void drawSolarCharge(Graphics2D g2, int atkCx, int atkCy, int counter) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int totalFrames = 50; // Quá trình tụ khí kéo dài 50 frame
        if (counter >= totalFrames) return;

        float prog = counter / (float)totalFrames;

        // ==========================================
        // 1. TẠO HÀO QUANG MẶT TRỜI XUNG QUANH (SUN AURA)
        // ==========================================
        // Ánh sáng bùng lên mạnh nhất ở giữa chu kỳ (Đồ thị Sin)
        int alphaAura = (int) (180 * Math.sin(prog * Math.PI));
        alphaAura = Math.max(0, Math.min(255, alphaAura));

        // Phập phồng như nhịp thở
        int auraSize = (int) (60 + 40 * Math.sin(counter * 0.3));

        g2.setColor(GameUtils.getColor(255, 215, 0, alphaAura)); // Lớp Vàng rực rỡ
        g2.fillOval(atkCx - auraSize/2, atkCy - auraSize/2, auraSize, auraSize);

        g2.setColor(GameUtils.getColor(255, 255, 255, alphaAura)); // Lõi Trắng chói lóa
        g2.fillOval(atkCx - auraSize/4, atkCy - auraSize/4, auraSize/2, auraSize/2);

        // ==========================================
        // 2. HÚT CÁC TIA SÁNG TỪ MÔI TRƯỜNG VÀO TÂM (IMPLOSION)
        // ==========================================
        int numParticles = 35;
        for (int i = 0; i < numParticles; i++) {
            // Thời gian xuất hiện của từng hạt bị delay so le nhau
            float particleProg = (counter - i * 1.2f) / 25.0f;

            if (particleProg > 0 && particleProg < 1.0f) {
                // Phân bố góc dựa trên Tỉ lệ vàng (Golden Angle) để tạo luồng xoáy tự nhiên
                double angle = (i * 137.5) * Math.PI / 180.0 + (counter * 0.05);

                // Hạt sáng bắt đầu từ khoảng cách xa (200px) hút mạnh vào tâm (0px)
                // Math.pow(particleProg, 3) giúp nó hút vào với gia tốc cực gắt ở cuối!
                int radius = (int) (200 * (1.0f - Math.pow(particleProg, 3)));

                if (radius > 0) {
                    int px = (int) (atkCx + radius * Math.cos(angle));
                    int py = (int) (atkCy + radius * Math.sin(angle));

                    int size = 4 + (i % 4); // Kích cỡ 4-7px

                    // Sáng chói lên khi càng bay sát vào tâm
                    int pAlpha = (int) (255 * particleProg);
                    pAlpha = Math.max(0, Math.min(255, pAlpha));

                    // Đổi màu xen kẽ giữa Vàng và Trắng
                    if (i % 3 == 0) g2.setColor(GameUtils.getColor(255, 255, 255, pAlpha));
                    else g2.setColor(GameUtils.getColor(255, 215, 0, pAlpha));

                    g2.fillOval(px - size/2, py - size/2, size, size);

                    // Vẽ các tia chớp đứt đoạn bám theo luồng hút
                    if (i % 4 == 0) {
                        g2.setColor(GameUtils.getColor(255, 255, 255, pAlpha/2));
                        g2.drawLine(px - size*2, py, px + size*2, py);
                        g2.drawLine(px, py - size*2, px, py + size*2);
                    }
                }
            }
        }
    }
    /// =======================================================
    /// ID 76: SOLAR BEAM (TIA SÁNG MẶT TRỜI)
    /// Hiệu ứng: Bắn tia Laser khổng lồ chuẩn Railgun,
    /// kèm vòng điện từ và vụ nổ ánh sáng chói lóa tại mục tiêu.
    /// =======================================================
    public static void drawSolarBeam(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int totalFrames = 60; // Bắn liên tục trong 1 giây (60 frame)
        if (counter >= totalFrames) return;

        // Tính góc bắn và khoảng cách từ Kẻ tấn công đến Mục tiêu
        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);
        double distance = Math.hypot(defCx - atkCx, defCy - atkCy);

        // ==========================================
        // TÍNH TOÁN QUY MÔ CỦA TIA LASER THEO THỜI GIAN
        // ==========================================
        float beamScale = 1.0f;
        int alpha = 255;

        if (counter < 10) {
            beamScale = counter / 10.0f; // Bùng to ra ở 10 frame đầu
        } else if (counter > 45) {
            beamScale = (60 - counter) / 15.0f; // Tắt dần ở 15 frame cuối
            alpha = (int)(255 * beamScale);
        } else {
            // Giật dập dềnh (Pulsing) khi đang bắn max công suất
            beamScale = 1.0f + (float)Math.sin(counter * 0.8) * 0.15f;
        }

        alpha = Math.max(0, Math.min(255, alpha));

        // Lưu hệ trục tọa độ cũ, xoay súng hướng thẳng vào mục tiêu
        java.awt.geom.AffineTransform oldXForm = g2.getTransform();
        g2.translate(atkCx, atkCy);
        g2.rotate(angle);

        // ==========================================
        // 1. VẼ LÕI TIA LASER CHÍNH (BEAM)
        // ==========================================
        int maxBeamWidth = 80; // Bề ngang khổng lồ của tia laser
        int currentWidth = (int)(maxBeamWidth * beamScale);

        if (currentWidth > 0) {
            // Lớp 1: Hào quang ngoài cùng (Xanh đọt chuối mờ)
            g2.setColor(GameUtils.getColor(50, 205, 50, alpha / 2)); // Lime
            g2.fillRect(0, -currentWidth/2, (int)distance, currentWidth);

            // Lớp 2: Lõi năng lượng (Vàng ánh kim rực rỡ)
            g2.setColor(GameUtils.getColor(255, 215, 0, alpha)); // Gold
            g2.fillRect(0, -currentWidth / 3, (int)distance, currentWidth * 2/3);

            // Lớp 3: Tâm chói sáng (Trắng tinh khiết)
            g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
            g2.fillRect(0, -currentWidth / 6, (int)distance, currentWidth / 3);

            // Lớp 4: Tia chớp gia tốc (Lao vun vút bên trong luồng beam)
            g2.setColor(GameUtils.getColor(255, 255, 255, alpha / 2));
            for (int i = 0; i < 6; i++) {
                int streakX = (int)((counter * 60 + i * 80) % distance);
                int streakY = (int)(Math.sin(counter + i) * (currentWidth / 4));
                int streakLength = 60 + (i * 30); // Độ dài vệt chớp
                g2.fillRect(streakX, streakY - 2, streakLength, 4);
            }

            // ==========================================
            // 2. VẼ VÒNG ĐIỆN TỪ GIA TỐC (RAILGUN RINGS)
            // ==========================================
            g2.setColor(GameUtils.getColor(173, 255, 47, alpha)); // GreenYellow
            g2.setStroke(new BasicStroke(4.0f));
            for (int i = 0; i < 4; i++) {
                // Vòng chạy dọc theo chiều dài tia laser
                int ringX = (int)((counter * 25 + i * (distance/4)) % distance);
                int ringW = 30; // Độ dẹt của vòng
                int ringH = currentWidth + 30; // Vòng to hơn tia laser một chút

                // Vẽ elip dọc để tạo cảm giác 3D bao quanh tia sáng
                g2.drawOval(ringX - ringW/2, -ringH/2, ringW, ringH);
            }
        }

        // ==========================================
        // 3. VỤ NỔ CHÓI LÓA TẠI MỤC TIÊU (IMPACT BLAST)
        // ==========================================
        if (counter > 3 && currentWidth > 0) { // Trễ 3 frame cho tia sáng "bay tới"
            g2.translate(distance, 0); // Dời trục tọa độ từ nòng súng sang mặt kẻ địch

            int blastRadius = (int)(100 * beamScale) + (int)(Math.random() * 30); // Giật rung

            // Hào quang vụ nổ (Vàng chanh)
            g2.setColor(GameUtils.getColor(255, 215, 0, alpha / 2));
            g2.fillOval(-blastRadius/2, -blastRadius/2, blastRadius, blastRadius);

            // Lõi vụ nổ (Trắng chói)
            g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
            int coreRadius = blastRadius / 2;
            g2.fillOval(-coreRadius/2, -coreRadius/2, coreRadius, coreRadius);

            // Mảnh năng lượng văng tung tóe (Scatter Particles)
            g2.setColor(GameUtils.getColor(124, 252, 0, alpha)); // Lawn Green
            for (int i = 0; i < 15; i++) {
                double pAngle = (i * Math.PI * 2 / 15.0) + (counter * 0.3);
                // Bắn hạt văng xa dần theo thời gian
                int pDist = (int)(coreRadius + (counter * 8 % 80));
                int px = (int)(pDist * Math.cos(pAngle));
                int py = (int)(pDist * Math.sin(pAngle));

                int pSize = 8 + (i % 5);
                g2.fillOval(px - pSize/2, py - pSize/2, pSize, pSize);
            }
        }

        // Trả lại hệ trục tọa độ cũ để không làm móp méo game
        g2.setTransform(oldXForm);

        // ==========================================
        // 4. HIỆU ỨNG CHỚP LÓA TOÀN MÀN HÌNH (SCREEN FLASH)
        // Khi tia laser đạt công suất cực đại (Frame 10 - 20)
        // ==========================================
        if (counter > 10 && counter < 25) {
            // Tính độ chói (đỉnh điểm ở frame 15)
            float flashAlpha = 1.0f - Math.abs((counter - 17) / 8.0f);
            int a = (int)(80 * flashAlpha); // Độ mờ tối đa 80/255 để không mù mắt người chơi
            a = Math.max(0, Math.min(255, a));

            g2.setColor(GameUtils.getColor(255, 255, 200, a)); // Phủ màu vàng nhạt
            // Phủ một hình chữ nhật siêu to khổng lồ lên toàn màn hình
            g2.fillRect(0, 0, 1500, 1000);
        }
    }

    /// =======================================================
    /// CHIÊU SLEEP POWDER (ID 79) - BỘT NGỦ THÔI MIÊN
    /// =======================================================
    public static void drawSleepPowder(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int duration = 60;
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float alpha = 1.0f;
        if (counter > 45) {
            alpha = Math.max(0f, 1.0f - (counter - 45) / 15f);
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // =========================================================
        // [CÔNG CỤ NẮN CHỈNH TỌA ĐỘ CHO SẾP]
        // Kéo toàn bộ hiệu ứng sang trái (-) hoặc phải (+)
        // =========================================================
        int offsetX = -10; // Đang để lệch trái 15 pixel, sếp có thể sửa số này (ví dụ -20, -10) nếu thấy chưa ưng

        float travelProgress = Math.min(1.0f, counter / 35f);
        float easeOut = 1.0f - (float)Math.pow(1.0f - travelProgress, 3);

        // Tâm của đám mây bào tử hiện tại (Đã cộng offsetX vào đích đến)
        int cloudCx = atkCx + (int)((defCx + offsetX - atkCx) * easeOut);
        int cloudCy = atkCy + (int)((defCy - atkCy) * easeOut);

        // =========================================================
        // VẼ LỚP SƯƠNG MÙ NỀN (SOFT MIST)
        // =========================================================
        int cloudSize1 = 40 + (int)(travelProgress * 90);
        int cloudSize2 = 60 + (int)(travelProgress * 110);

        g2.setColor(GameUtils.getColor(100, 255, 200, 30));
        g2.fillOval(cloudCx - cloudSize1/2, cloudCy - cloudSize1/2, cloudSize1, cloudSize1);

        // [ĐÃ SỬA] Đổi +10 thành -10 để đám mây phồng sang trái tự nhiên hơn
        g2.setColor(GameUtils.getColor(50, 200, 255, 20));
        g2.fillOval(cloudCx - cloudSize2/2 - 10, cloudCy - cloudSize2/2 - 10, cloudSize2, cloudSize2);

        if (counter > 20 && counter < 55) {
            float auraAlpha = (float)Math.sin((counter - 20) / 35.0 * Math.PI) * 0.4f;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, auraAlpha * alpha));
            g2.setColor(GameUtils.getColor(150, 255, 220));
            // Căn hào quang sang trái luôn
            g2.fillOval(defCx + offsetX - 70, defCy - 70, 140, 140);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        }

        // =========================================================
        // VẼ CÁC HẠT BÀO TỬ LẤP LÁNH (SPARKLING SPORES)
        // =========================================================
        java.util.Random rand = new java.util.Random(79);
        int numSpores = 45;

        for (int i = 0; i < numSpores; i++) {
            int delay = rand.nextInt(20);
            int pAge = counter - delay;

            if (pAge > 0) {
                float pProgress = Math.min(1.0f, pAge / 40f);

                int spreadX = (int)((rand.nextInt(120) - 60) * pProgress);
                int spreadY = (int)((rand.nextInt(120) - 60) * pProgress);

                int waveX = (int)(Math.sin(pAge * 0.2 + i) * 20);
                int waveY = (int)(Math.cos(pAge * 0.15 + i) * 15) - (pAge / 2);

                int px = cloudCx + spreadX + waveX;
                int py = cloudCy + spreadY + waveY;

                int size = 3 + rand.nextInt(6);
                float twinkle = (float)Math.abs(Math.sin(pAge * 0.3 + i));

                if (i % 3 == 0) g2.setColor(GameUtils.getColor(255, 255, 255, (int)(150 + 100 * twinkle)));
                else if (i % 3 == 1) g2.setColor(GameUtils.getColor(150, 255, 220, 200));
                else g2.setColor(GameUtils.getColor(50, 200, 200, 150));

                g2.fillOval(px, py, size, size);

                if (i % 4 == 0) {
                    g2.setColor(GameUtils.getColor(150, 255, 220, 50));
                    g2.fillOval(px - size, py - size, size * 3, size * 3);
                }
            }
        }

        g2.setComposite(oldComposite);
    }

    /// =======================================================
    /// CHIÊU STUN SPORE (ID 78) - BỘT TÊ LIỆT
    /// =======================================================
    public static void drawStunSpore(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int duration = 60; // Kéo dài 60 frame (1 giây)
        if (counter > duration) return;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Cố định Seed để các hạt bột bay theo một quỹ đạo nhất định trong suốt animation
        java.util.Random rand = new java.util.Random(78);
        int numSpores = 45; // Số lượng hạt phấn

        // =========================================================
        // 1. ĐÁM MÂY PHẤN BAY TỪ NGƯỜI ĐÁNH SANG KẺ ĐỊCH
        // =========================================================
        for (int i = 0; i < numSpores; i++) {
            int delay = rand.nextInt(15); // Tạo độ trễ bay ra khác nhau
            int pAge = counter - delay;

            if (pAge > 0 && pAge < 45) {
                float progress = pAge / 45f; // Tiến trình bay từ 0.0 đến 1.0

                // Hiệu ứng bay nhanh lúc đầu, chậm dần lúc sau (Ease Out)
                float easeOut = (float) (1.0 - Math.pow(1.0 - progress, 3));

                // Tọa độ bay cơ bản
                int currentX = (int) (atkCx + (defCx - atkCx) * easeOut);
                int currentY = (int) (atkCy + (defCy - atkCy) * easeOut);

                // Hiệu ứng uốn lượn (Flutter) rập rờn như phấn hoa bay trong gió
                float waveMagnitude = 15f + rand.nextInt(25);
                float waveFrequency = 0.1f + rand.nextFloat() * 0.2f;
                int offsetX = (int) (Math.sin(pAge * waveFrequency + i) * waveMagnitude * (1.0f - progress));
                int offsetY = (int) (Math.cos(pAge * waveFrequency + i) * waveMagnitude * (1.0f - progress));

                // Tỏa ra xung quanh mục tiêu khi lại gần
                int spreadX = (int) ((rand.nextFloat() - 0.5f) * 80 * progress);
                int spreadY = (int) ((rand.nextFloat() - 0.5f) * 80 * progress);

                currentX += offsetX + spreadX;
                currentY += offsetY + spreadY;

                // Hiệu ứng mờ dần (Fade In - Fade Out)
                float alpha = 1.0f;
                if (progress < 0.2f) alpha = progress * 5f;
                else if (progress > 0.8f) alpha = (1.0f - progress) * 5f;
                alpha = Math.max(0f, Math.min(1f, alpha));

                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                // Màu phấn: Pha trộn giữa Vàng rực và Cam điện
                if (i % 3 == 0) g2.setColor(GameUtils.getColor(255, 150, 0)); // Cam
                else g2.setColor(GameUtils.getColor(255, 255, 50)); // Vàng sáng

                int size = 3 + rand.nextInt(4);
                g2.fillOval(currentX, currentY, size, size);

                // Điểm nhấn: Vài hạt sẽ chớp sáng hình chữ thập (tạo cảm giác tĩnh điện)
                if (progress > 0.6f && i % 4 == 0) {
                    g2.setColor(Color.WHITE);
                    g2.fillRect(currentX + size/2 - 1, currentY - 3, 2, size + 6);
                    g2.fillRect(currentX - 3, currentY + size/2 - 1, size + 6, 2);
                }
            }
        }

        // =========================================================
        // 2. QUẦNG ĐIỆN BÙNG LÊN KHI PHẤN BÁM VÀO NGƯỜI ĐỊCH
        // =========================================================
        if (counter > 30) {
            float burstProgress = (counter - 30) / 30f; // Từ 0.0 -> 1.0
            float alpha = 1.0f - burstProgress;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0, alpha)));

            int radius = (int) (40 + burstProgress * 70); // Vòng tròn to dần

            // Quầng sương mù màu vàng bọc quanh người
            g2.setColor(GameUtils.getColor(255, 220, 0, 80));
            g2.fillOval(defCx - radius/2, defCy - radius/2, radius, radius);

            // Vẽ các tia sét nhỏ giật lách tách quanh mục tiêu
            g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GameUtils.getColor(255, 255, 200, 200));

            for (int j = 0; j < 5; j++) {
                int angle = rand.nextInt(360);
                int r1 = rand.nextInt(radius / 2);
                int r2 = r1 + 10 + rand.nextInt(15);

                // Tọa độ 2 đầu tia sét
                int x1 = defCx + (int)(Math.cos(Math.toRadians(angle)) * r1);
                int y1 = defCy + (int)(Math.sin(Math.toRadians(angle)) * r1);
                int x2 = defCx + (int)(Math.cos(Math.toRadians(angle)) * r2);
                int y2 = defCy + (int)(Math.sin(Math.toRadians(angle)) * r2);

                // Điểm gãy ở giữa để tạo đường ziczac của tia sét
                int midX = (x1 + x2) / 2 + (rand.nextInt(10) - 5);
                int midY = (y1 + y2) / 2 + (rand.nextInt(10) - 5);

                // Chớp tắt random
                if (rand.nextBoolean()) {
                    g2.drawLine(x1, y1, midX, midY);
                    g2.drawLine(midX, midY, x2, y2);
                }
            }
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
    }

    /// =======================================================
    /// ID 235: SYNTHESIS (TỔNG HỢP / QUANG HỢP)
    /// Hiệu ứng: Hút các hạt ánh sáng từ tứ phía vào cơ thể,
    /// sau đó tỏa quầng sáng xanh lục và nổi các dấu (+) hồi máu.
    /// =======================================================
    public static void drawSynthesis(Graphics2D g2, int atkCx, int atkCy, int counter) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int totalFrames = 60; // Kéo dài 1 giây (60 frame)

        if (counter < totalFrames) {

            // ==========================================
            // GIAI ĐOẠN 1: HÚT TINH HOA MẶT TRỜI VÀO TÂM (0 - 40 frame)
            // ==========================================
            if (counter < 40) {
                float gatherProg = counter / 40.0f; // 0.0 -> 1.0
                int numParticles = 24;

                for (int i = 0; i < numParticles; i++) {
                    // Xoay nhẹ khung hạt để tạo cảm giác xoáy ốc hút vào
                    double angle = (i * Math.PI * 2) / numParticles + (counter * 0.05);

                    // Bắt đầu từ khoảng cách xa (150px)
                    int startRadius = 150 + (i % 3) * 30;

                    // Dùng hàm mũ (Pow) để hạt bay rút vào tâm với gia tốc nhanh dần
                    int currentRadius = (int) (startRadius * (1.0f - Math.pow(gatherProg, 2)));

                    // Khi chưa chạm tới tâm thì tiếp tục vẽ
                    if (currentRadius > 0) {
                        int px = (int) (atkCx + currentRadius * Math.cos(angle));
                        int py = (int) (atkCy + currentRadius * Math.sin(angle));

                        int size = 4 + (i % 4);

                        // Hạt sáng chói dần lên khi bay gần vào tâm
                        int alpha = (int) (255 * gatherProg);
                        alpha = Math.max(0, Math.min(255, alpha));

                        // Trộn xen kẽ màu Vàng Nắng (Gold) và Xanh Lá sáng (GreenYellow)
                        if (i % 2 == 0) g2.setColor(GameUtils.getColor(255, 215, 0, alpha));
                        else g2.setColor(GameUtils.getColor(173, 255, 47, alpha));

                        g2.fillOval(px - size/2, py - size/2, size, size);
                    }
                }
            }

            // ==========================================
            // GIAI ĐOẠN 2: BÙNG NỔ HỒI PHỤC VÀ DẤU CỘNG (+) (30 - 60 frame)
            // Giao thoa 10 frame với giai đoạn 1 để tạo độ mượt
            // ==========================================
            if (counter >= 30 && counter < 60) {
                float pulseProg = (counter - 30) / 30.0f; // 0.0 -> 1.0
                int alphaPulse = (int) (200 * (1.0f - pulseProg)); // Mờ dần
                alphaPulse = Math.max(0, Math.min(255, alphaPulse));

                // 1. Quầng sáng xanh lục xoa dịu bao bọc cơ thể
                int auraSize = (int) (40 + 80 * pulseProg);
                g2.setColor(GameUtils.getColor(50, 205, 50, alphaPulse)); // Lime green
                g2.fillOval(atkCx - auraSize/2, atkCy - auraSize/2, auraSize, auraSize);

                // 2. Sóng âm lan tỏa mỏng nhẹ
                int ringSize = (int) (60 + 120 * pulseProg);
                g2.setColor(GameUtils.getColor(144, 238, 144, alphaPulse)); // Light green
                g2.setStroke(new BasicStroke(4.0f * (1.0f - pulseProg))); // Mỏng dần đi
                g2.drawOval(atkCx - ringSize/2, atkCy - ringSize/2, ringSize, ringSize);

                // 3. Biểu tượng hồi máu (Dấu +) bay bồng bềnh lên trên
                int numCrosses = 5;
                for (int i = 0; i < numCrosses; i++) {
                    // Từng dấu cộng bay so le nhau
                    float crossProg = (counter - 30 - i * 3) / 20.0f;

                    if (crossProg > 0 && crossProg < 1.0f) {
                        // Tọa độ X phân bố đều quanh người, Y bay thẳng lên trời
                        int cx = atkCx - 30 + (i * 15);
                        int cy = atkCy - (int)(crossProg * 70);

                        // Hiện rõ ở giữa chu kỳ và mờ đi ở 2 đầu (Đồ thị Sin)
                        int cAlpha = (int)(255 * Math.sin(crossProg * Math.PI));
                        cAlpha = Math.max(0, Math.min(255, cAlpha));

                        g2.setColor(GameUtils.getColor(0, 255, 127, cAlpha)); // Spring Green (Xanh tươi)
                        int cSize = 14; // Kích thước dấu cộng
                        int cThick = 4; // Độ dày nét vẽ

                        // Ghép 2 hình chữ nhật lại thành dấu CỘNG
                        g2.fillRect(cx - cSize/2, cy - cThick/2, cSize, cThick); // Nét ngang
                        g2.fillRect(cx - cThick/2, cy - cSize/2, cThick, cSize); // Nét dọc
                    }
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 71: ABSORB (HẤP THỤ SINH LỰC)
    /// Rút cạn sinh lực của đối thủ.
    /// Giai đoạn 1: Các luồng năng lượng màu xanh lục bị hút từ
    /// mục tiêu, bay uốn lượn về phía kẻ tấn công.
    /// Giai đoạn 2: Kẻ tấn công lóe sáng aura xanh lá để hồi máu.
    /// =======================================================
    public static void drawAbsorb(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 50;
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc thời gian: Hút năng lượng (0-35) -> Hồi máu tỏa sáng (25-50)
        float drainP = clampProgress(counter, 0, 35);
        float healP = clampProgress(counter, 25, maxFrames);

        Color energyColor = GameUtils.getColor(120, 255, 100, 200); // Xanh lá sáng (Lõi năng lượng)
        Color healAura = GameUtils.getColor(180, 255, 150, 150);    // Xanh nhạt (Aura hồi phục)

        // =======================================================
        // PHASE 1: HÚT NĂNG LƯỢNG TỪ KẺ ĐỊCH (Energy Drain)
        // =======================================================
        if (drainP > 0 && drainP < 1.0f) {
            GameUtils.setSeed(71);
            int numOrbs = 15; // Số hạt sinh lực bị hút

            for (int i = 0; i < numOrbs; i++) {
                // Mỗi viên năng lượng xuất phát trễ một chút tạo thành luồng kéo dài liên tục
                float delay = i * 0.05f;
                float orbP = (drainP - delay) / (1.0f - delay);

                if (orbP > 0 && orbP < 1.0f) {
                    // Dùng easeIn để viên năng lượng bay chậm lúc đầu và hút cực nhanh khi gần tới
                    float easeOrb = orbP * orbP;

                    // Quỹ đạo gốc: Từ Địch (def) bay về Ta (atk)
                    int curX = (int) GameUtils.lerp(defCx, atkCx, easeOrb);
                    int curY = (int) GameUtils.lerp(defCy, atkCy, easeOrb);

                    // Thêm độ nhiễu (wobble) để quỹ đạo bay uốn lượn dập dềnh như ma thuật
                    int amplitude = 30 + GameUtils.vfxRandomInt(40);
                    if (i % 2 == 0) amplitude = -amplitude; // Hạt lượn lên, hạt lượn xuống đan xen

                    // Biên độ lượn sóng giảm dần khi tới đích (để chui trúng vào người)
                    double wobbleFactor = 1.0f - easeOrb;
                    curX += (int) (Math.sin(orbP * Math.PI * 3 + i) * amplitude * wobbleFactor);
                    curY += (int) (Math.cos(orbP * Math.PI * 3 + i) * amplitude * wobbleFactor);

                    int size = 8 + GameUtils.vfxRandomInt(8);

                    // Làm mờ (Fade in/Fade out) mượt mà
                    int orbAlpha = 200;
                    if (orbP < 0.2f) orbAlpha = (int)(200 * (orbP / 0.2f)); // Vừa chui ra thì mờ
                    if (orbP > 0.8f) orbAlpha = (int)(200 * ((1.0f - orbP) / 0.2f)); // Gần chui vào cũng mờ

                    g2.setColor(new Color(energyColor.getRed(), energyColor.getGreen(), energyColor.getBlue(), orbAlpha));
                    g2.fillOval(curX - size/2, curY - size/2, size, size);

                    // Vẽ cái đuôi vệt sáng kéo theo (Speed tail)
                    g2.setStroke(GameUtils.getStroke(2f));
                    double angle = Math.atan2(atkCy - defCy, atkCx - defCx);
                    int tailX = curX - (int)(15 * Math.cos(angle));
                    int tailY = curY - (int)(15 * Math.sin(angle));
                    g2.drawLine(curX, curY, tailX, tailY);
                }
            }
        }

        // =======================================================
        // PHASE 2: TỎA SÁNG HỒI MÁU (Heal Glow) TẠI KẺ TẤN CÔNG
        // =======================================================
        if (healP > 0) {
            int alpha = (int)(255 * (1.0f - healP));
            if (alpha > 0) {
                // 1. Quầng sáng xanh lục bung ra từ Kẻ Tấn Công
                int glowR = (int)(120 * easeOutQuart(healP));
                RadialGradientPaint glowPaint = new RadialGradientPaint(
                        new Point(atkCx, atkCy), glowR + 1, // Tránh lỗi radius = 0
                        new float[]{0.0f, 0.5f, 1.0f},
                        new Color[]{
                                new Color(healAura.getRed(), healAura.getGreen(), healAura.getBlue(), alpha),
                                new Color(healAura.getRed(), healAura.getGreen(), healAura.getBlue(), alpha/2),
                                new Color(healAura.getRed(), healAura.getGreen(), healAura.getBlue(), 0)
                        }
                );
                g2.setPaint(glowPaint);
                g2.fillOval(atkCx - glowR, atkCy - glowR, glowR*2, glowR*2);

                // 2. Những hạt lấp lánh (Sparkles) bốc lên lơ lửng
                GameUtils.setSeed(7171);
                for(int i = 0; i < 10; i++) {
                    int hx = atkCx - 50 + GameUtils.vfxRandomInt(100);
                    // Hạt sáng bốc từ dưới chân bay lơ lửng lên trên
                    int hy = atkCy + 30 - (int)(80 * healP) + GameUtils.vfxRandomInt(30);
                    int hSize = 4 + GameUtils.vfxRandomInt(6);

                    // Hạt nhấp nháy
                    int sparkAlpha = (int)(alpha * (0.5 + Math.sin(counter * 0.5 + i) * 0.5));
                    g2.setColor(new Color(200, 255, 200, sparkAlpha));
                    g2.fillOval(hx, hy, hSize, hSize);
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 72: MEGA DRAIN (SIÊU HẤP THỤ)
    /// Bản nâng cấp bạo lực của Absorb.
    /// Giai đoạn 1: 3 luồng năng lượng khổng lồ dạng chuỗi xoắn ốc
    /// (Triple Helix) cuồn cuộn rút cạn sinh lực đối thủ.
    /// Giai đoạn 2: Vụ nổ hào quang xanh lục chói lóa kèm các
    /// dấu thập (+) hồi máu vút lên trời từ Kẻ Tấn Công.
    /// =======================================================
    public static void drawMegaDrain(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 55; // Kéo dài hơn Absorb một chút để thị uy sức mạnh
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc thời gian: Rút năng lượng tàn bạo (0-40) -> Bơm máu chói lóa (30-55)
        float drainP = clampProgress(counter, 0, 40);
        float healP = clampProgress(counter, 30, maxFrames);

        Color megaGreen = GameUtils.getColor(50, 255, 50, 220);   // Xanh dạ quang rực rỡ
        Color coreWhite = GameUtils.getColor(200, 255, 200, 255); // Lõi trắng chói
        Color auraGreen = GameUtils.getColor(100, 255, 100, 150); // Hào quang tỏa rộng

        double mainAngle = Math.atan2(atkCy - defCy, atkCx - defCx);

        // =======================================================
        // PHASE 1: RÚT CẠN SINH LỰC (Triple Helix Drain)
        // =======================================================
        if (drainP > 0 && drainP < 1.0f) {
            // 1. Quầng sáng rò rỉ tại Kẻ Bị Hại (Aura Drain)
            int defAuraR = (int)(120 * (1.0f - drainP)); // Teo tóp dần
            g2.setColor(new Color(megaGreen.getRed(), megaGreen.getGreen(), megaGreen.getBlue(), (int)(150 * (1.0f - drainP))));
            g2.fillOval(defCx - defAuraR/2, defCy - defAuraR/2, defAuraR, defAuraR);

            // 2. Ba luồng năng lượng xoắn ốc (3 Streams)
            int numStreams = 3;
            for (int s = 0; s < numStreams; s++) {
                double phaseOffset = (s * Math.PI * 2) / numStreams; // Lệch pha 120 độ cho mỗi luồng

                // Mỗi luồng là một dải gồm 15 viên bi năng lượng nối đuôi nhau
                for (int i = 0; i < 15; i++) {
                    float trailP = drainP - (i * 0.02f); // Hạt sau trễ hơn hạt trước

                    if (trailP > 0 && trailP < 1.0f) {
                        float easeP = trailP * trailP; // Bay chậm lúc đầu, xé gió lúc sau

                        double baseX = GameUtils.lerp(defCx, atkCx, easeP);
                        double baseY = GameUtils.lerp(defCy, atkCy, easeP);

                        // Xoắn ốc tít mù: Tần số cao hơn Absorb, biên độ lớn dần rồi thắt lại ở đích
                        double wobbleMag = Math.sin(trailP * Math.PI * 5 - counter * 0.4 + phaseOffset) * 60 * (1.0f - easeP);

                        int cx = (int) (baseX + wobbleMag * Math.cos(mainAngle + Math.PI/2));
                        int cy = (int) (baseY + wobbleMag * Math.sin(mainAngle + Math.PI/2));

                        // Đầu luồng to (16px), đuôi luồng nhỏ dần
                        int size = 16 + (int)(10 * (1.0f - i/15.0f));
                        int alpha = (int)(255 * (1.0f - i/15.0f));

                        // Fade mượt 2 đầu
                        if (trailP < 0.1f) alpha = (int)(alpha * (trailP / 0.1f));
                        if (trailP > 0.9f) alpha = (int)(alpha * ((1.0f - trailP) / 0.1f));

                        // Vẽ quầng xanh của hạt năng lượng
                        g2.setColor(new Color(megaGreen.getRed(), megaGreen.getGreen(), megaGreen.getBlue(), alpha));
                        g2.fillOval(cx - size/2, cy - size/2, size, size);

                        // 3 hạt dẫn đầu có lõi trắng chói lóa
                        if (i < 3) {
                            g2.setColor(new Color(coreWhite.getRed(), coreWhite.getGreen(), coreWhite.getBlue(), alpha));
                            g2.fillOval(cx - size/4, cy - size/4, size/2, size/2);
                        }
                    }
                }
            }
        }

        // =======================================================
        // PHASE 2: BÙNG NỔ HỒI MÁU TẠI KẺ TẤN CÔNG (Mega Heal)
        // =======================================================
        if (healP > 0) {
            int alpha = (int)(255 * (1.0f - healP));
            if (alpha > 0) {
                // 1. Quả cầu năng lượng nổ bung (Mega Pulse)
                int glowR = (int)(180 * easeOutQuart(healP));
                RadialGradientPaint glowPaint = new RadialGradientPaint(
                        new Point(atkCx, atkCy), glowR + 1,
                        new float[]{0.0f, 0.3f, 1.0f},
                        new Color[]{
                                new Color(coreWhite.getRed(), coreWhite.getGreen(), coreWhite.getBlue(), alpha),
                                new Color(megaGreen.getRed(), megaGreen.getGreen(), megaGreen.getBlue(), alpha),
                                new Color(auraGreen.getRed(), auraGreen.getGreen(), auraGreen.getBlue(), 0)
                        }
                );
                g2.setPaint(glowPaint);
                g2.fillOval(atkCx - glowR, atkCy - glowR, glowR*2, glowR*2);

                // 2. Dấu cộng (+) hồi máu y tế vút lên
                GameUtils.setSeed(7272);
                g2.setStroke(GameUtils.getStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                for(int i = 0; i < 8; i++) {
                    int px = atkCx - 80 + GameUtils.vfxRandomInt(160);
                    // Bốc lên rất cao
                    int py = atkCy + 40 - (int)(150 * healP) + GameUtils.vfxRandomInt(40);
                    int size = 10 + GameUtils.vfxRandomInt(8); // Dấu cộng to bự

                    g2.setColor(new Color(50, 255, 50, alpha));

                    // Vẽ dấu cộng (+)
                    g2.drawLine(px - size/2, py, px + size/2, py); // Thanh ngang
                    g2.drawLine(px, py - size/2, px, py + size/2); // Thanh dọc
                }
            }
        }
    }

    /// =======================================================
    /// CHIÊU 80: PETAL DANCE (CÁNH HOA VŨ / VŨ ĐIỆU NGÀN HOA)
    /// Cơn cuồng phong bạo lực ngụy trang dưới vẻ đẹp của hoa.
    /// Giai đoạn 1: Một lốc xoáy gồm hàng chục cánh hoa đỏ/hồng
    /// rực rỡ lao từ kẻ tấn công về phía mục tiêu.
    /// Giai đoạn 2: Lốc hoa bao trùm, cắt xé đối thủ điên cuồng
    /// rồi nổ tung thành vô số cánh hoa rơi lả tả.
    /// =======================================================
    public static void drawPetalDance(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int maxFrames = 65; // Đòn đánh kéo dài thể hiện sự nhảy múa điên cuồng
        if (counter > maxFrames) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Mốc thời gian: Lốc hoa bay tới (0-45) -> Bão hoa cắt xé mục tiêu (35-65)
        float stormP = clampProgress(counter, 0, 45);
        float hitP = clampProgress(counter, 35, maxFrames);

        // Bảng màu Hoa Hồng đỏ rực & Hồng dạ quang
        Color hotPink = GameUtils.getColor(255, 105, 180, 220); // Hồng cánh sen rực
        Color crimson = GameUtils.getColor(220, 20, 60, 240);   // Đỏ thẫm máu
        Color petalLight = GameUtils.getColor(255, 200, 220, 255); // Viền hồng phấn

        // Tạo hình Cánh Hoa (Asymmetrical Petal Shape) - Hơi bất đối xứng để tạo cảm giác tự nhiên
        Path2D.Double petal = new Path2D.Double();
        petal.moveTo(0, 0); // Cuống hoa
        petal.curveTo(8, -8, 16, -4, 20, 5); // Đường cong mép trên (phình to)
        petal.curveTo(10, 10, 2, 8, 0, 0);   // Đường cong mép dưới (thuôn về cuống)
        petal.closePath();

        double angle = Math.atan2(defCy - atkCy, defCx - atkCx);

        // =======================================================
        // PHASE 1: LỐC XOÁY HOA HỒNG (TORNADO OF PETALS)
        // =======================================================
        if (stormP > 0 && stormP < 1.0f) {
            GameUtils.setSeed(80);
            int numPetals = 40; // Mật độ hoa dày đặc

            for(int i = 0; i < numPetals; i++) {
                // Mỗi cánh hoa xuất phát trễ hơn nhau vài frame để tạo dải lốc kéo dài
                float delay = i * 0.02f;
                float p = (stormP - delay) / (1.0f - delay);

                if (p > 0 && p < 1.0f) {
                    float easeP = easeOutQuart(p);

                    // Bay từ Ta sang Địch
                    int curX = (int) GameUtils.lerp(atkCx, defCx, easeP);
                    int curY = (int) GameUtils.lerp(atkCy, defCy, easeP);

                    // Hiệu ứng lốc xoáy (Swirl): Cánh hoa xoay quanh trục đường bay
                    // Ở giữa đường bay lốc phình to ra, về đích thì thóp lại chém vào mục tiêu
                    int swirlRadius = 15 + (int)(Math.sin(p * Math.PI) * 70);
                    double spinAngle = p * Math.PI * 10 + i; // Xoay cực nhanh (5 vòng)

                    // Thêm 3D giả bằng cách bóp dẹt vòng xoay (0.5)
                    int px = curX + (int)(Math.cos(spinAngle) * swirlRadius);
                    int py = curY + (int)(Math.sin(spinAngle) * swirlRadius * 0.5);

                    // Vẽ cánh hoa xoay lộn nhào (Tumble)
                    AffineTransform pTx = g2.getTransform();
                    g2.translate(px, py);
                    g2.rotate(counter * 0.4 + i); // Cánh hoa tự quay tít

                    // Lót màu: 3 màu đan xen
                    Color pColor = (i % 3 == 0) ? petalLight : ((i % 2 == 0) ? crimson : hotPink);

                    // Fade mượt 2 đầu
                    int alpha = 255;
                    if (p < 0.1f) alpha = (int)(255 * (p / 0.1f));
                    if (p > 0.8f) alpha = (int)(255 * ((1.0f - p) / 0.2f));

                    g2.setColor(new Color(pColor.getRed(), pColor.getGreen(), pColor.getBlue(), alpha));
                    g2.fill(petal);
                    g2.setStroke(GameUtils.getStroke(1f));
                    g2.setColor(petalLight);
                    g2.draw(petal); // Viền lấp lánh nhẹ

                    g2.setTransform(pTx);
                }
            }
        }

        // =======================================================
        // PHASE 2: BÃO HOA NUỐT CHỬNG MỤC TIÊU & PHÂN TÁN
        // =======================================================
        if (hitP > 0 && hitP <= 1.0f) {
            GameUtils.setSeed(8080);
            int alpha = (int)(255 * (1.0f - hitP));

            if (alpha > 0) {
                // 1. Quầng sáng đỏ rực dưới chân mục tiêu (Bão hoa bào mòn)
                int stormR = (int)(160 * easeOutQuart(hitP));
                g2.setColor(GameUtils.getColor(255, 20, 100, alpha/3));
                g2.fillOval(defCx - stormR/2, defCy - stormR/4, stormR, stormR/2); // Bóng dẹt

                // 2. Các lưỡi dao gió cắt xé (Wind Slashes) đan xen
                g2.setStroke(GameUtils.getStroke(5f * (1.0f - hitP), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(new Color(255, 200, 220, alpha));
                for(int i = 0; i < 5; i++) {
                    int w = 80 + GameUtils.vfxRandomInt(60);
                    int h = 30 + GameUtils.vfxRandomInt(20);
                    // Cắt ngang dọc lởm chởm trên người kẻ địch
                    g2.drawArc(defCx - w/2, defCy - 60 + i*20, w, h, GameUtils.vfxRandomInt(360), 120);
                }

                // 3. Vô số cánh hoa nổ tung văng lả tả (Exploding Petals)
                int numBurst = 30;
                for(int i = 0; i < numBurst; i++) {
                    double a = GameUtils.vfxRandomDouble() * Math.PI * 2;
                    int dist = (int)((50 + GameUtils.vfxRandomInt(120)) * easeOutQuart(hitP));

                    int px = defCx + (int)(dist * Math.cos(a));
                    // Cánh hoa văng tung lên trời rồi rơi xuống (Mô phỏng trọng lực nhẹ)
                    int py = defCy + (int)(dist * Math.sin(a)) - (int)(80 * hitP * (1.0f - hitP));

                    AffineTransform bTx = g2.getTransform();
                    g2.translate(px, py);
                    g2.rotate(a + counter * 0.3); // Xoay lộn xộn

                    Color bColor = (i % 2 == 0) ? hotPink : crimson;
                    g2.setColor(new Color(bColor.getRed(), bColor.getGreen(), bColor.getBlue(), alpha));
                    g2.fill(petal);
                    g2.setTransform(bTx);
                }
            }
        }
    }

    /// =======================================================
    /// 147: SPORE (BÀO TỬ GÂY NGỦ)
    /// =======================================================
    public static void drawSpore(Graphics2D g2, int atkCx, int atkCy, int defCx, int defCy, int counter) {
        int MAX_FRAMES = 85;
        if (counter > MAX_FRAMES) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // =======================================================
        // GIAI ĐOẠN 1 & 2: BÀO TỬ BAY LƠ LỬNG (Counter 0 -> 65)
        // =======================================================
        int NUM_SPORES = 20; // Số lượng hạt phấn

        for (int i = 0; i < NUM_SPORES; i++) {
            // Mỗi hạt phấn sẽ xuất phát chậm hơn nhau một chút (Tạo thành từng làn sóng)
            int startFrame = i * 2;
            if (counter < startFrame) continue;

            // Tính tiến trình bay của hạt này (Chạy từ 0.0 -> 1.0 trong 40 frame)
            float progress = Math.min(1f, (counter - startFrame) / 40f);

            // Hiệu ứng mờ dần ở cuối vòng đời
            float alpha = 1f;
            if (progress > 0.8f) {
                alpha = 1f - ((progress - 0.8f) * 5f);
            }
            if (alpha < 0) alpha = 0;

            // Tính tọa độ bay thẳng cơ bản (Lerp)
            int baseX = (int) GameUtils.lerp(atkCx, defCx, progress);
            int baseY = (int) GameUtils.lerp(atkCy, defCy, progress);

            // THUẬT TOÁN BAY HỖN LOẠN (Không dùng Random để tránh rác/sai đồng bộ)
            // Độ nhiễu (Spread) sẽ phình to ở giữa đường và thu hẹp khi tới đích
            float spread = (float) Math.sin(progress * Math.PI) * 60f;

            // Dùng Sin/Cos kết hợp ID của hạt phấn (i) để rẽ nhánh quỹ đạo
            int offsetX = (int) (Math.sin(counter * 0.15f + i) * spread);
            // Càng về cuối càng nổi nhẹ lên trên (progress * 20)
            int offsetY = (int) (Math.cos(counter * 0.1f + i * 1.5f) * spread) - (int)(progress * 20);

            int sporeX = baseX + offsetX;
            int sporeY = baseY + offsetY;

            // Chia làm 3 màu xen kẽ: Xanh mạ non, Vàng nhạt, Trắng
            Color sporeColor;
            if (i % 3 == 0) sporeColor = GameUtils.getColor(180, 255, 150, (int)(255 * alpha));
            else if (i % 3 == 1) sporeColor = GameUtils.getColor(255, 255, 150, (int)(255 * alpha));
            else sporeColor = GameUtils.getColor(255, 255, 255, (int)(200 * alpha));

            // Thay đổi kích thước hạt (từ 5px đến 8px)
            int size = 5 + (i % 4);

            // Vẽ hào quang sáng bên ngoài
            g2.setColor(GameUtils.getColor(sporeColor.getRed(), sporeColor.getGreen(), sporeColor.getBlue(), (int)(60 * alpha)));
            g2.fillOval(sporeX - size, sporeY - size, size * 2, size * 2);

            // Vẽ lõi hạt bên trong
            g2.setColor(sporeColor);
            g2.fillOval(sporeX - size/2, sporeY - size/2, size, size);
        }

        // =======================================================
        // GIAI ĐOẠN 3: BONG BÓNG NGỦ "Zzz" Ở ĐẦU MỤC TIÊU (Counter 40 -> 85)
        // =======================================================
        if (counter > 40) {
            int zzzCounter = counter - 40;
            float zzzProgress = zzzCounter / 45f;
            float zzzAlpha = 1f;

            // Mờ dần ở 30% cuối
            if (zzzProgress > 0.7f) zzzAlpha = 1f - ((zzzProgress - 0.7f) * 3.33f);
            if (zzzAlpha < 0) zzzAlpha = 0;

            g2.setColor(GameUtils.getColor(255, 255, 255, (int)(255 * zzzAlpha)));
            g2.setStroke(GameUtils.getStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Z1 (Nhỏ nhất, ở dưới cùng)
            int z1X = defCx + 10 + (int)(Math.sin(zzzCounter * 0.1) * 4);
            int z1Y = defCy - 20 - (int)(zzzCounter * 0.4);
            drawZShape(g2, z1X, z1Y, 8);

            // Z2 (Vừa, xuất hiện sau 10 frame)
            if (zzzCounter > 10) {
                int z2X = defCx + 25 + (int)(Math.sin(zzzCounter * 0.1 + 1) * 5);
                int z2Y = defCy - 35 - (int)((zzzCounter-10) * 0.5);
                drawZShape(g2, z2X, z2Y, 12);
            }

            // Z3 (Lớn nhất, trên cùng, xuất hiện sau 20 frame)
            if (zzzCounter > 20) {
                int z3X = defCx + 45 + (int)(Math.sin(zzzCounter * 0.1 + 2) * 6);
                int z3Y = defCy - 55 - (int)((zzzCounter-20) * 0.6);
                drawZShape(g2, z3X, z3Y, 16);
            }
        }
    }








}
