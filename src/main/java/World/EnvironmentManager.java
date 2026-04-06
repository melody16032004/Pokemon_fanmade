package World;

import main.GamePanel;
import utils.GameUtils;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class EnvironmentManager {
    // =========================================================
    // 1. THÀNH PHẦN HỆ THỐNG & CÔNG CỤ (CORE & UTILS)
    // =========================================================
    GamePanel gp;
    Random rand = new Random();

    // =========================================================
    // 2. CÔNG TẮC & GỠ LỖI (TOGGLES & DEBUG)
    // Phục vụ việc test game bằng các phím tắt (F1, F2...)
    // =========================================================
    public boolean dayNightEnabled = true;
    public boolean weatherEnabled = true;
    public boolean showHitbox = false;
    public boolean showGrid = false;

    // =========================================================
    // 3. CHU KỲ NGÀY ĐÊM & ÁNH SÁNG (DAY/NIGHT CYCLE & LIGHTING)
    // =========================================================
    public final int phaseLength = 3600; // Độ dài của một buổi (Sáng, Trưa, Chiều, Tối)
    public int currentState = 0;         // Buổi hiện tại
    public int timeCounter = 0;          // Đồng hồ đếm thời gian trôi qua

    // --- Bộ lọc màu và Đổ bóng ---
    public Color filterColor = GameUtils.getColor(0, 0, 0, 0); // Màn lọc màu phủ lên toàn màn hình (Tối đi, ám vàng...)
    public float shadowLength = 0f;                   // Độ dài bóng đổ
    public float shadowDirection = 0f;                // Hướng ngả của bóng (thay đổi theo giờ)

    // =========================================================
    // 4. HỆ THỐNG THỜI TIẾT (WEATHER STATES)
    // =========================================================
    public final int weatherDuration = 600; // Thời gian kéo dài của một kiểu thời tiết
    public int currentWeather = 0;          // Kiểu thời tiết hiện tại (Mưa, Tuyết, Nắng gắt...)
    public int weatherCounter = 0;          // Đồng hồ đếm ngược thời tiết

    // =========================================================
    // 5. HỆ THỐNG HẠT VẬT LÝ (PARTICLE EFFECTS - VFx)
    // Dùng nhiều mảng (Arrays) thay vì tạo Object để tối ưu RAM (Data-Oriented Design)
    // =========================================================
    public final int maxDrops = 300;        // Số lượng hạt (Mưa/Tuyết) tối đa trên màn hình

    // --- Các mảng dữ liệu song song (SoA - Structure of Arrays) ---
    public int[] dropX = new int[maxDrops];
    public int[] dropY = new int[maxDrops];
    public int[] dropSpeed = new int[maxDrops];
    public int[] dropSize = new int[maxDrops];
    public int[] dropState = new int[maxDrops]; // Trạng thái: 0(Rơi), 1(Vỡ tung tóe), -1(Chờ spawn)
    public int[] dropLife = new int[maxDrops];  // Thời gian tồn tại của hạt sau khi vỡ
    public int[] groundY = new int[maxDrops];   // Tọa độ mặt đất để hạt chạm vào là vỡ

    // --- Hiệu ứng phụ ---
    public int lightningFlashAlpha = 0;     // Độ sáng của màn hình khi có sét đánh
    private BufferedImage darkScreen;

    public EnvironmentManager(GamePanel gp) {
        this.gp = gp;
        initWeather();
    }

    public void initWeather() {
        for (int i = 0; i < maxDrops; i++) { resetDrop(i); dropY[i] = rand.nextInt(gp.screenHeight); }
    }

    private void resetDrop(int i) {
        dropX[i] = rand.nextInt(gp.screenWidth + 200) - 100;
        dropY[i] = -20 - rand.nextInt(100);
        dropSpeed[i] = rand.nextInt(5) + 8;
        dropSize[i] = rand.nextInt(3) + 1;
        dropState[i] = 0;
        dropLife[i] = 0;
        groundY[i] = rand.nextInt(gp.screenHeight - 100) + 100;
    }

    public void update() {
        if (dayNightEnabled) updateDayNightCycle();
        else { currentState = 0; timeCounter = 0; filterColor = GameUtils.getColor(0, 0, 0, 0); shadowLength = 0f; }

        if (weatherEnabled) {
            weatherCounter++;
            if (weatherCounter >= weatherDuration) { weatherCounter = 0; currentWeather++; if (currentWeather > 3) currentWeather = 0; }
        } else { currentWeather = 0; weatherCounter = 0; }

        if (currentWeather != 0) {
            for (int i = 0; i < maxDrops; i++) {
                if (dropState[i] == 0) {
                    if (currentWeather == 1 || currentWeather == 2) {
                        int speedMulti = (currentWeather == 2) ? 2 : 1;
                        dropY[i] += dropSpeed[i] * speedMulti; dropX[i] -= (dropSpeed[i] / 3) * speedMulti;
                    } else if (currentWeather == 3) {
                        dropY[i] += (dropSpeed[i] / 4) + 1; dropX[i] += Math.sin(weatherCounter * 0.05 + i) * 2;
                    }
                    if (dropY[i] >= groundY[i]) { dropState[i] = 1; dropLife[i] = (currentWeather == 3) ? 30 : 8; }
                    else if (dropX[i] < -50 || dropX[i] > gp.screenWidth + 50) resetDrop(i);
                } else { dropLife[i]--; if (dropLife[i] <= 0) resetDrop(i); }
            }
        }

        if (currentWeather == 2 && rand.nextInt(100) < 1) lightningFlashAlpha = 220;
        if (lightningFlashAlpha > 0) { lightningFlashAlpha -= 10; if (lightningFlashAlpha < 0) lightningFlashAlpha = 0; }
    }

    private void updateDayNightCycle() {
        timeCounter++; float fraction = (float) timeCounter / phaseLength;
        if (currentState == 0) { filterColor = GameUtils.getColor(0, 0, 0, 0); shadowDirection = -1f + (fraction * 2f); shadowLength = Math.abs(shadowDirection); if (timeCounter >= phaseLength) { currentState = 1; timeCounter = 0; } }
        else if (currentState == 1) { filterColor = GameUtils.getColor(80, 30, 20, (int) (80 * fraction)); shadowDirection = 1f; shadowLength = 1f - fraction; if (timeCounter >= phaseLength) { currentState = 2; timeCounter = 0; } }
        else if (currentState == 2) { filterColor = GameUtils.getColor((int) (80 - (70 * fraction)), (int) (30 - (20 * fraction)), (int) (20 + (20 * fraction)), 80 + (int) (60 * fraction)); shadowLength = 0f; if (timeCounter >= phaseLength) { currentState = 3; timeCounter = 0; } }
        else if (currentState == 3) { filterColor = GameUtils.getColor(10, 10, 40, 140 + (int) (50 * fraction)); shadowLength = 0f; if (timeCounter >= phaseLength) { currentState = 4; timeCounter = 0; } }
        else if (currentState == 4) { filterColor = GameUtils.getColor(10, 10, 40, 190 + (int) (50 * fraction)); shadowLength = 0f; if (timeCounter >= phaseLength) { currentState = 5; timeCounter = 0; } }
        else if (currentState == 5) { filterColor = GameUtils.getColor((int) (10 + (40 * fraction)), (int) (10 + (30 * fraction)), (int) (40 - (20 * fraction)), Math.max(0, 240 - (int) (240 * fraction))); shadowDirection = -1f; shadowLength = fraction; if (timeCounter >= phaseLength) { currentState = 0; timeCounter = 0; } }
    }

    public void draw(Graphics2D g2) {
        boolean isIndoor = gp.tileM.isIndoor(gp.player.worldX, gp.player.worldY);
        if (!isIndoor) {
            if (currentWeather != 0) {
                Stroke originalStroke = g2.getStroke();
                for (int i = 0; i < maxDrops; i++) {
                    if (dropState[i] == 0) {
                        if (currentWeather == 1 || currentWeather == 2) {
                            g2.setColor(GameUtils.getColor(210, 235, 255, 240)); g2.setStroke(new BasicStroke(2f));
                            int speedMulti = (currentWeather == 2) ? 2 : 1;
                            g2.drawLine(dropX[i], dropY[i], dropX[i] - (dropSize[i] * speedMulti), dropY[i] + (dropSize[i] * 5 * speedMulti));
                        } else if (currentWeather == 3) { g2.setColor(GameUtils.getColor(255, 255, 255, 240)); g2.fillOval(dropX[i], dropY[i], dropSize[i] + 2, dropSize[i] + 2); }
                    } else if (dropState[i] == 1) {
                        if (currentWeather == 1 || currentWeather == 2) {
                            g2.setColor(GameUtils.getColor(210, 235, 255, 120)); g2.setStroke(new BasicStroke(1f));
                            int w = dropSize[i] * 3 + (10 - dropLife[i]); g2.drawOval(dropX[i] - w/2, groundY[i], w, dropSize[i] + 1);
                        } else if (currentWeather == 3) {
                            g2.setColor(GameUtils.getColor(255, 255, 255, (int) ((dropLife[i] / 30f) * 200))); g2.fillOval(dropX[i] - 1, groundY[i], dropSize[i] + 4, dropSize[i] + 1);
                        }
                    }
                }
                g2.setStroke(originalStroke);
            }

            if (filterColor.getAlpha() > 0) {
                // [TỐI ƯU HÓA]: Chỉ tạo ảnh 1 LẦN DUY NHẤT khi game mới bật
                if (darkScreen == null) {
                    darkScreen = new BufferedImage(gp.screenWidth, gp.screenHeight, BufferedImage.TYPE_INT_ARGB);
                }
                Graphics2D gDark = darkScreen.createGraphics();

                // [QUAN TRỌNG]: Dùng AlphaComposite.SRC để ghi đè (Overwrite) hoàn toàn dữ liệu của frame trước
                // Giống như lấy giẻ lau sạch bảng rồi sơn lại, KHÔNG CẦN TẠO BẢNG MỚI!
                gDark.setComposite(AlphaComposite.Src);
                gDark.setColor(filterColor);
                gDark.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

                // 2. Nếu có Pokemon đi theo VÀ nó là Hệ Lửa -> Đục một lỗ sáng!
                if (gp.follower != null && gp.follower.currentPokemon != null && gp.follower.isFireType) {
                    int screenX = gp.follower.worldX - gp.player.worldX + gp.player.screenX;
                    int screenY = gp.follower.worldY - gp.player.worldY + gp.player.screenY;
                    int cx = screenX + (gp.tileSize / 2);
                    int cy = screenY + (gp.tileSize / 2);

                    int pulse = (int) (Math.sin(timeCounter * 0.1) * 10);
                    int radius = 150 + pulse;

                    float[] fractions = {0f, 1f};
                    Color[] colors = {GameUtils.getColor(0, 0, 0, 255), GameUtils.getColor(0, 0, 0, 0)};
                    RadialGradientPaint glow = new RadialGradientPaint(new Point(cx, cy), radius, fractions, colors);

                    // Chuyển lại chế độ XÓA XUYÊN THẤU để đục lỗ
                    gDark.setComposite(AlphaComposite.DstOut);
                    gDark.setPaint(glow);
                    gDark.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
                }

                gDark.dispose(); // Vẽ xong phải cất cọ vẽ đi

                // 3. Ốp cái ảnh phụ lên màn hình game chính
                g2.drawImage(darkScreen, 0, 0, null);

                // 4. Phủ nhẹ một lớp ánh vàng/cam đè lên vùng bị đục lỗ
                if (gp.follower != null && gp.follower.currentPokemon != null && gp.follower.isFireType) {
                    int screenX = gp.follower.worldX - gp.player.worldX + gp.player.screenX;
                    int screenY = gp.follower.worldY - gp.player.worldY + gp.player.screenY;
                    int cx = screenX + (gp.tileSize / 2);
                    int cy = screenY + (gp.tileSize / 2);
                    int pulse = (int) (Math.sin(timeCounter * 0.1) * 10);
                    int radius = 150 + pulse;

                    RadialGradientPaint fireGlow = new RadialGradientPaint(
                            new Point(cx, cy), radius, new float[]{0f, 1f},
                            new Color[]{GameUtils.getColor(255, 120, 0, 80), GameUtils.getColor(255, 120, 0, 0)});

                    g2.setPaint(fireGlow);
                    g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
                }
            }

            if (lightningFlashAlpha > 0) {
                g2.setColor(GameUtils.getColor(255, 255, 255, lightningFlashAlpha));
                g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
            }
        }
        drawHUD(g2);
    }

    private void drawHUD(Graphics2D g2) {
        int totalFrames = (currentState * phaseLength) + timeCounter;
        float dayFraction = (float) totalFrames / (6 * phaseLength);
        float simulatedHour = (dayFraction * 24 + 10) % 24;
        String inGameTime = String.format("Game Time: %02d:%02d", (int) simulatedHour, (int) ((simulatedHour - (int) simulatedHour) * 60));
        String realTime = "Real Time: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        String weatherStr = "Weather: " + getWeatherName(currentWeather);

        g2.setFont(new Font("Arial", Font.BOLD, 18));
        int x = gp.screenWidth - 250; int y = 30;

        g2.setColor(Color.BLACK);
        g2.drawString(inGameTime, x + 2, y + 2);
        g2.drawString(realTime, x + 2, y + 30 + 2);
        g2.drawString(weatherStr, x + 2, y + 60 + 2);
        g2.setColor(Color.WHITE);
        g2.drawString(inGameTime, x, y);
        g2.drawString(realTime, x, y + 30);
        if (currentWeather == 0) g2.setColor(Color.YELLOW);
        else if (currentWeather == 1) g2.setColor(Color.CYAN);
        else if (currentWeather == 2) g2.setColor(Color.RED);
        else if (currentWeather == 3) g2.setColor(Color.WHITE);
        g2.drawString(weatherStr, x, y + 60);

        int cbY1 = y + 90;
        int cbY2 = cbY1 + 30;
        int cbY3 = cbY2 + 30;
        int cbY4 = cbY3 + 30;
        g2.setFont(new Font("Arial", Font.BOLD, 17));
        g2.setColor(Color.BLUE);

        g2.drawRect(x, cbY1, 16, 16);

        if (dayNightEnabled) g2.fillRect(x + 3, cbY1 + 3, 11, 11);
        g2.setColor(Color.BLACK);
        g2.drawString("[Phím 1] Day/Night", x + 25 + 1, cbY1 + 14 + 1);
        g2.setColor(Color.BLUE);
        g2.drawString("[Phím 1] Day/Night", x + 25, cbY1 + 14);

        g2.drawRect(x, cbY2, 16, 16);

        if (weatherEnabled) g2.fillRect(x + 3, cbY2 + 3, 11, 11);
        g2.setColor(Color.BLACK);
        g2.drawString("[Phím 2] Weather", x + 25 + 1, cbY2 + 14 + 1);
        g2.setColor(Color.BLUE);
        g2.drawString("[Phím 2] Weather", x + 25, cbY2 + 14);

        g2.drawRect(x, cbY3, 16, 16);

        if (gp.battleM.uiDebugger.isActive) g2.fillRect(x + 3, cbY3 + 3, 11, 11);
        g2.setColor(Color.BLACK);
        g2.drawString("[Phím 3] Debug Battle", x + 25 + 1, cbY3 + 14 + 1);
        g2.setColor(Color.BLUE);
        g2.drawString("[Phím 3] Debug Battle", x + 25, cbY3 + 14);

        g2.drawRect(x, cbY4, 16, 16);

        if(showHitbox) g2.fillRect(x + 3, cbY4 + 3, 11, 11);
        g2.setColor(Color.BLACK);
        g2.drawString("[Phím 4] Hitbox", x + 25 + 1, cbY4 + 14 + 1);
        g2.setColor(Color.BLUE);
        g2.drawString("[Phím 4] Hitbox", x + 25, cbY4 + 14);
    }

    private String getWeatherName(int id) {
        return switch (id) { case 1 -> "Rain"; case 2 -> "Thunderstorm"; case 3 -> "Snow"; default -> "Clear"; };
    }
}