package utils;

import main.GamePanel;
import main.Size;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.concurrent.ThreadLocalRandom;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;

public final class GameUtils {
    private GameUtils() {} // Khóa class khởi tạo

    // =========================================================
    // 1. CÔNG CỤ CƠ BẢN & MÀU SẮC (CORE & COLORS)
    // =========================================================
    public static final Random VFX_RANDOM = new Random();
    public static StringBuilder BATTLELOG = new StringBuilder();
    private static Size SIZE;
    private static BufferedImage BIMG;
    private static Image IMG;
    public static int mouseX = 0;
    public static int mouseY = 0;
    public static int worldMouseX = 0; // Dùng riêng cho chức năng Tìm đường (PathFinding)
    public static int worldMouseY = 0;

    // --- HỆ THỐNG CACHE MÀU SẮC CHỐNG RÁC BỘ NHỚ (ANTI-GC) ---
    private static final int MAX_COLOR_CACHE = 1000; // Giới hạn lưu 1000 màu khác nhau
    private static final int MAX_STROKE_CACHE = 500;

    // Dùng LinkedHashMap cấu hình theo dạng LRU (Least Recently Used)
    // Màu nào lâu không xài sẽ tự động bị đá ra khỏi Cache để chống đầy RAM
    private static final java.util.Map<Integer, Color> COLOR_CACHE = new java.util.LinkedHashMap<Integer, Color>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(java.util.Map.Entry<Integer, Color> eldest) {
            return size() > MAX_COLOR_CACHE;
        }
    };

    /**
     * Lấy màu từ Cache. Nếu chưa có thì tạo mới và lưu lại.
     * Chống "rác" bộ nhớ khi gọi 60 lần/giây trong VFX.
     */
    public static Color getColor(int r, int g, int b, int a) {
        // Chốt chặn an toàn (Clamp) ép giá trị luôn nằm trong 0-255 để chống Crash game
        r = clamp(r, 0, 255);
        g = clamp(g, 0, 255);
        b = clamp(b, 0, 255);
        a = clamp(a, 0, 255);

        // Nén 4 số (r, g, b, a) thành 1 mã ID duy nhất (Bitwise Shift)
        int rgbaId = (a << 24) | (r << 16) | (g << 8) | b;

        // Tìm trong kho, có thì lấy ra xài, chưa có thì tự new Color rồi cất vào kho
        int finalR = r;
        int finalG = g;
        int finalB = b;
        int finalA = a;
        return COLOR_CACHE.computeIfAbsent(rgbaId, k -> new Color(finalR, finalG, finalB, finalA));
    }

    /**
     * Hàm gọi nhanh cho màu không có độ mờ (Mặc định Alpha = 255)
     */
    public static Color getColor(int r, int g, int b) {
        return getColor(r, g, b, 255);
    }

    /**
     * Nhận đầu vào là float (từ 0.0 đến 255.0), tự động ép về int và cache.
     * Cực kỳ tiện khi dùng các phép toán: getColor(255 * fadeOut, 0, 0, 255)
     */
    public static Color getColor(float r, float g, float b, float a) {
        // 1. Ép kiểu (cast) từ float sang int VÀ chốt chặn trong khoảng 0-255
        int intR = clamp((int) r, 0, 255);
        int intG = clamp((int) g, 0, 255);
        int intB = clamp((int) b, 0, 255);
        int intA = clamp((int) a, 0, 255);

        // 2. Nén 4 số nguyên thành 1 mã ID duy nhất (Bitwise Shift giờ đã chạy mượt)
        int rgbaId = (intA << 24) | (intR << 16) | (intG << 8) | intB;

        // 3. Tìm trong kho, có thì lấy ra xài, chưa có thì tự new Color rồi cất vào kho
        return COLOR_CACHE.computeIfAbsent(rgbaId, k -> new Color(intR, intG, intB, intA));
    }

    /**
     * Hàm gọi nhanh cho float không có độ mờ (Mặc định Alpha = 255)
     */
    public static Color getColor(float r, float g, float b) {
        return getColor(r, g, b, 255f);
    }

    // Dùng LinkedHashMap dạng LRU. Key là Long để lưu 3 tham số mà không tạo rác String
    private static final java.util.Map<Long, Stroke> STROKE_CACHE = new java.util.LinkedHashMap<Long, Stroke>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(java.util.Map.Entry<Long, Stroke> eldest) {
            return size() > MAX_STROKE_CACHE;
        }
    };

    /**
     * Lấy Stroke từ Cache. Cực kỳ tối ưu cho Animation vì đã làm tròn số.
     */
    public static Stroke getStroke(float width, int cap, int join) {
        // Làm tròn 1 chữ số thập phân (VD: 1.54f -> 1.5f) để nhóm các nét vẽ giống nhau lại
        float roundedWidth = Math.round(width * 10f) / 10f;
        if (roundedWidth <= 0.1f) roundedWidth = 0.1f;

        // Nén 3 thông số (width, cap, join) vào 1 biến Long duy nhất bằng Bitwise Shift
        long strokeId = ((long) Float.floatToIntBits(roundedWidth) << 32) | ((long) cap << 16) | join;

        float finalRoundedWidth = roundedWidth;
        return STROKE_CACHE.computeIfAbsent(strokeId, k -> new BasicStroke(finalRoundedWidth, cap, join));
    }

    /**
     * Hàm gọi nhanh cho Stroke nét thẳng mặc định của Java (Sử dụng chủ yếu trong MiniMap, UI)
     */
    public static Stroke getStroke(float width) {
        return getStroke(width, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER);
    }

    // =========================================================
    // 2. TOÁN HỌC & VẬT LÝ (MATH & PHYSICS)
    // =========================================================
    public static boolean chance(int percent) {
        if (percent <= 0) return false;
        if (percent >= 100) return true;
        return ThreadLocalRandom.current().nextInt(100) < percent;
    }

    public static double randomDouble() {
        return ThreadLocalRandom.current().nextDouble();
    }

    public static boolean randomBoolean() {
        return ThreadLocalRandom.current().nextBoolean();
    }

    public static void setSeed(long seed) {
        VFX_RANDOM.setSeed(seed);
    }

    // Lấy số int ngẫu nhiên được khóa bởi Seed (Chỉ dùng trong VFX)
    public static int vfxRandomInt(int max) {
        return VFX_RANDOM.nextInt(max);
    }

    // Lấy số double ngẫu nhiên được khóa bởi Seed (Chỉ dùng trong VFX)
    public static double vfxRandomDouble() {
        return VFX_RANDOM.nextDouble();
    }

    public static boolean vfxRandomBoolean() {
        return VFX_RANDOM.nextBoolean();
    }

    public static int randomInt() {
        return ThreadLocalRandom.current().nextInt();
    }

    public static int randomIntWithTarget(int target){
        return ThreadLocalRandom.current().nextInt(target + 1);
    }

    public static int randomRange(int min, int max) {
        if (min >= max) return min;
        return ThreadLocalRandom.current().nextInt((max - min) + 1) + min;
    }

    // Ép một số luôn nằm trong khoảng [min, max] (Rất hay dùng để chặn HP không bị âm)
    public static int clamp(int val, int min, int max) {
        return Math.max(min, Math.min(max, val));
    }

    // Tính khoảng cách giữa 2 điểm (Dùng để check AI, check tầm nhìn NPC)
    public static double getDistance(int x1, int y1, int x2, int y2) {
        int dx = x1 - x2;
        int dy = y1 - y2;
        return Math.sqrt(dx * dx + dy * dy);
    }

    // Lerp (Linear Interpolation): Trượt mượt mà từ A đến B (Dùng cho Camera hoặc UI trượt)
    // amount: từ 0.0f đến 1.0f (Vd: 0.1f là trượt 10% quãng đường mỗi frame)
    public static float lerp(float start, float end, float amount) {
        return start + (end - start) * amount;
    }

    // =========================================================
    // 3. TỌA ĐỘ GRID (GRID COORDINATES)
    // =========================================================
    // Đổi tọa độ Pixel thật ra tọa độ Ô gạch (Col/Row)
    public static int getGridPos(int worldPixel, int tileSize) {
        return Math.floorDiv(worldPixel, tileSize);
    }

    // Đổi tọa độ Ô gạch ra tọa độ Pixel để vẽ
    public static int getWorldPixel(int gridPos, int tileSize) {
        return gridPos * tileSize;
    }

    // =========================================================
    // 4. TIỆN ÍCH ĐỒ HỌA & ẢNH (GRAPHICS & IMAGES)
    // =========================================================
    // Resize ảnh an toàn và nhanh nhất bằng Graphics2D
    public static BufferedImage scaleImage(BufferedImage original, int width, int height) {
        if (original == null) return null;
        BufferedImage scaledImage = new BufferedImage(width, height, original.getType());
        Graphics2D g2 = scaledImage.createGraphics();
        g2.drawImage(original, 0, 0, width, height, null);
        g2.dispose();
        return scaledImage;
    }

    // TẠO BÓNG TRẮNG / BÓNG ĐEN CHO POKEMON (Cực kỳ cần thiết cho hoạt ảnh Tiến Hóa / Trúng đòn)
    public static BufferedImage createSilhouette(BufferedImage source, Color color) {
        if (source == null) return null;
        BufferedImage silhouette = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        int rgb = color.getRGB();

        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                int pixel = source.getRGB(x, y);
                int alpha = (pixel >> 24) & 0xff; // Lấy độ mờ
                if (alpha > 0) { // Nếu pixel không trong suốt -> tô màu đè lên
                    silhouette.setRGB(x, y, (alpha << 24) | (rgb & 0x00ffffff));
                }
            }
        }
        return silhouette;
    }

    // =========================================================
    // 5. TIỆN ÍCH VẼ CHỮ (TEXT RENDERING)
    // =========================================================
    // Vẽ chữ có viền đen ở ngoài (Chống mù mắt khi nền phía sau quá sáng)
    public static void drawOutlinedText(Graphics2D g2, String text, int x, int y, Color fillColor, Color outlineColor) {
        g2.setColor(outlineColor);
        // Vẽ viền (Vẽ lệch ra 4 hướng)
        g2.drawString(text, x - 1, y - 1);
        g2.drawString(text, x + 1, y - 1);
        g2.drawString(text, x - 1, y + 1);
        g2.drawString(text, x + 1, y + 1);
        // Vẽ chữ chính
        g2.setColor(fillColor);
        g2.drawString(text, x, y);
    }

    // Căn giữa chữ hoàn hảo vào một khung Hình chữ nhật (Rectangle)
    public static void drawCenteredText(Graphics2D g2, String text, Rectangle rect) {
        FontMetrics metrics = g2.getFontMetrics(g2.getFont());
        int x = rect.x + (rect.width - metrics.stringWidth(text)) / 2;
        int y = rect.y + ((rect.height - metrics.getHeight()) / 2) + metrics.getAscent();
        g2.drawString(text, x, y);
    }

    // Căn lề phải cho chữ (Dùng để vẽ số HP, Tiền)
    public static void drawRightAlignedText(Graphics2D g2, String text, int rightX, int y) {
        FontMetrics metrics = g2.getFontMetrics(g2.getFont());
        int x = rightX - metrics.stringWidth(text);
        g2.drawString(text, x, y);
    }

    public static void appendLog(String text, Object... args) {
        if (text == null) return; // Chốt chặn an toàn lỡ truyền null

        // 1. Lắp ráp chuỗi: Nếu có tham số phụ thì format, không thì xài chuỗi gốc
        String finalText = (args == null || args.length == 0) ? text : String.format(text, args);

        // 2. Xử lý thông minh: Nếu bảng Log đang trống VÀ câu thoại bắt đầu bằng "\n"
        // -> Tự động chặt bỏ dấu "\n" ở đầu đi để dòng đầu tiên không bị hụt.
        if (BATTLELOG.isEmpty() && finalText.startsWith("\n")) {
            finalText = finalText.substring(1);
        }

        // 3. Nạp vào Log
        BATTLELOG.append(finalText);
    }

    public static boolean containsAnyString(String... keywords){
        if (keywords == null || keywords.length == 0) return false;

        for (String keyword : keywords) {
            if (keyword != null && getLog().contains(keyword)) {
                return true; // Chỉ cần tìm thấy 1 từ khóa là BÁO ĐỘNG (trả về true) ngay lập tức!
            }
        }
        return false;
    }

    public static boolean isLogEmpty(){
        return BATTLELOG.isEmpty();
    }

    public static void clearBattleLog(){
        BATTLELOG.setLength(0);
    }

    public static String getLog() {
        return BATTLELOG.toString();
    }

    public static StringBuilder getBattleLog(){
        return BATTLELOG;
    }

    public static String parseIntToString(int num){
        return Integer.toString(num);
    }

    // HÀM TỔNG TÍNH TOÁN (Gọi 1 lần duy nhất trong MouseHandler)
    public static void updateMousePosition(MouseEvent e, GamePanel gp) {
        // 1. Tọa độ dành cho giao diện UI (Kích thước gốc 960x672)
        float uiScaleX = (float) gp.uiWidth / gp.getWidth();
        float uiScaleY = (float) gp.uiHeight / gp.getHeight();
        mouseX = (int) (e.getX() * uiScaleX);
        mouseY = (int) (e.getY() * uiScaleY);

        // 2. Tọa độ dành cho Bản đồ / Tìm đường (Kích thước gốc 1344x960)
        float worldScaleX = (float) gp.screenWidth / gp.getWidth();
        float worldScaleY = (float) gp.screenHeight / gp.getHeight();
        worldMouseX = (int) (e.getX() * worldScaleX);
        worldMouseY = (int) (e.getY() * worldScaleY);
    }

    // Các hàm Getter để các class khác gọi
    public static int getMouseX() { return mouseX; }
    public static int getMouseY() { return mouseY; }
    public static int getWorldMouseX() { return worldMouseX; }
    public static int getWorldMouseY() { return worldMouseY; }

    public static void importImage(BufferedImage img){
        BIMG = img;
        int imgWidth = img.getWidth();
        int imgHeight = img.getHeight();
        SIZE = new Size(imgWidth, imgHeight);
    }

    public static void importImage(Image img){
        IMG = img;
        int imgWidth = img.getWidth(null);
        int imgHeight = img.getHeight(null);
        SIZE = new Size(imgWidth, imgHeight);
    }

    public static int getOriginWidth() {
        return SIZE.getWidth();
    }

    public static int upScaleWidth(int scale) {
        return SIZE.upScaleWidth(scale);
    }

    public static int upScaleWidth(double scale) {
        return SIZE.upScaleWidth(scale);
    }

    public static int downScaleWidth(int scale) {
        return SIZE.downScaleWidth(scale);
    }

    public static int downScaleWidth(double scale) {
        return SIZE.downScaleWidth(scale);
    }

    public static int getOriginHeight() {
        return SIZE.getHeight();
    }

    public static int upScaleHeight(int scale) {
        return SIZE.upScaleHeight(scale);
    }

    public static int upScaleHeight(double scale) {
        return SIZE.upScaleHeight(scale);
    }

    public static int downScaleHeight(int scale) {
        return SIZE.downScaleHeight(scale);
    }

    public static int downScaleHeight(double scale) {
        return SIZE.downScaleHeight(scale);
    }

    public static String parseFloatToString(float num){
        return Float.toString(num);
    }

    // =========================================================
    // 6. XỬ LÝ CHUỖI & ĐOẠN VĂN (STRING FORMATTING)
    // =========================================================
    // Cắt đoạn văn bản dài thành nhiều dòng để nhét vừa Dialog Box
    public static List<String> wrapText(Graphics2D g2, String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        FontMetrics fm = g2.getFontMetrics();
        String[] words = text.split(" ");
        StringBuilder currentLine = new StringBuilder();

        for (String word : words) {
            if (fm.stringWidth(currentLine + word) < maxWidth) {
                currentLine.append(word).append(" ");
            } else {
                lines.add(currentLine.toString().trim());
                currentLine = new StringBuilder(word + " ");
            }
        }
        if (!currentLine.isEmpty()) {
            lines.add(currentLine.toString().trim());
        }
        return lines;
    }

    // Format thời gian chơi game (từ số giây -> mm:ss hoặc hh:mm:ss)
    public static String formatTime(int totalSeconds) {
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;
        if (hours > 0) {
            return String.format("%02d:%02d:%02d", hours, minutes, seconds);
        } else {
            return String.format("%02d:%02d", minutes, seconds);
        }
    }

    // 1. Hàm nạp ảnh an toàn (Gom hết try-catch vào đây cho file khác đỡ rác)
    public static BufferedImage loadImage(String path) {
        try {
            return ImageIO.read(java.util.Objects.requireNonNull(GameUtils.class.getResourceAsStream(path)));
        } catch (Exception e) {
            System.out.println("❌ Lỗi GameUtils: Không tìm thấy ảnh tại " + path);
            return null;
        }
    }

    // 2. Màng lọc ảnh GIF (Bứng từ PokemonSpriteManager sang làm đồ dùng chung)
    public static Image smoothGif(Image originalImage) {
        if (originalImage == null) return null;
        java.awt.image.RGBImageFilter filter = new java.awt.image.RGBImageFilter() {
            { canFilterIndexColorModel = true; }
            @Override
            public int filterRGB(int x, int y, int rgb) { return rgb; }
        };
        return java.awt.Toolkit.getDefaultToolkit().createImage(
                new java.awt.image.FilteredImageSource(originalImage.getSource(), filter));
    }
}