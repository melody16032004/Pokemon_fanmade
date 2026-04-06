package utils;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class GameConfig {
    // Kho chứa toàn bộ thông số cấu hình
    private static final Map<String, String> configMap = new HashMap<>();

    // =======================================================
    // 1. HÀM LOAD DATA TỪ FILE CSV
    // (Chỉ gọi 1 lần khi khởi động game)
    // =======================================================
    public static void loadConfig() {
        configMap.clear();
        try {
            // Sửa lại đường dẫn này cho đúng với cấu trúc thư mục của sếp
            InputStream is = GameConfig.class.getResourceAsStream("/config/game_config.csv");
            if (is == null) {
                System.out.println("Không tìm thấy file game_config.csv! Đang dùng thông số mặc định.");
                return;
            }

            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line;
            br.readLine(); // Bỏ qua dòng tiêu đề (Key,Value)

            while ((line = br.readLine()) != null) {
                // limit = -1 để giữ lại các chuỗi rỗng nếu có dấu phẩy ở cuối (vd: "speed,")
                String[] parts = line.split(",", -1);

                if (parts.length >= 2) {
                    String key = parts[0].trim();
                    String value = parts[1].trim();

                    // Chỉ lưu nếu Key không bị trống
                    if (!key.isEmpty()) {
                        configMap.put(key, value);
                    }
                }
            }
            br.close();
            System.out.println("Đã load xong Game Config!");

        } catch (Exception e) {
            System.out.println("Lỗi đọc file game_config.csv!");
            e.printStackTrace();
        }
    }

    // =======================================================
    // 2. CÁC HÀM LẤY DỮ LIỆU ĐA DẠNG CÓ FALLBACK (MẶC ĐỊNH)
    // =======================================================

    /**
     * Lấy số nguyên (int). VD: ID chiêu thức, lượng tiền khởi đầu...
     */
    public static int getInt(String key, int defaultValue) {
        String val = configMap.get(key);
        if (val == null || val.isEmpty()) return defaultValue;
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            System.out.println("Config sai định dạng số nguyên ở key: " + key);
            return defaultValue;
        }
    }

    /**
     * Lấy số thực (float). VD: Hệ số nhân EXP, hệ số sát thương...
     */
    public static float getFloat(String key, float defaultValue) {
        String val = configMap.get(key);
        if (val == null || val.isEmpty()) return defaultValue;
        try {
            return Float.parseFloat(val);
        } catch (NumberFormatException e) {
            System.out.println("Config sai định dạng số thực ở key: " + key);
            return defaultValue;
        }
    }

    /**
     * Lấy đúng sai (boolean). VD: Bật/tắt Debug, auto win...
     */
    public static boolean getBoolean(String key, boolean defaultValue) {
        String val = configMap.get(key);
        if (val == null || val.isEmpty()) return defaultValue;
        return Boolean.parseBoolean(val); // Trả về true nếu val là "true" (không phân biệt hoa thường)
    }

    /**
     * Lấy chuỗi (String). VD: Tên người chơi mặc định...
     */
    public static String getString(String key, String defaultValue) {
        String val = configMap.get(key);
        if (val == null || val.isEmpty()) return defaultValue;
        return val;
    }

    // =======================================================
    // 3. CÁC HÀM XỬ LÝ KIỂU DỮ LIỆU CUSTOM (NÂNG CAO)
    // =======================================================

    /**
     * Lấy dữ liệu kiểu ENUM. VD: Weather.RAIN, BattleState.MAIN_MENU...
     * @param key Tên cột trong CSV
     * @param enumClass Class của Enum (VD: Weather.class)
     * @param defaultValue Giá trị mặc định nếu CSV trống hoặc nhập sai
     */
    public static <T extends Enum<T>> T getEnum(String key, Class<T> enumClass, T defaultValue) {
        String val = configMap.get(key);
        if (val == null || val.isEmpty()) return defaultValue;
        try {
            // Chuyển String thành Enum tương ứng (Bỏ qua viết hoa/thường)
            return Enum.valueOf(enumClass, val.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Config sai định dạng Enum ở key: " + key + ". Đang dùng mặc định: " + defaultValue);
            return defaultValue;
        }
    }

    /**
     * Lấy dữ liệu Custom Object tự định nghĩa bằng cách truyền vào một hàm Parser.
     * @param key Tên cột trong CSV
     * @param defaultValue Giá trị mặc định dạng Object
     * @param parser Hàm Lambda hướng dẫn cách biến String thành Object
     */
    public static <T> T getCustom(String key, T defaultValue, Function<String, T> parser) {
        String val = configMap.get(key);
        if (val == null || val.isEmpty()) return defaultValue;
        try {
            // Áp dụng bộ dịch (parser) mà sếp truyền vào để biến String thành Object T
            T result = parser.apply(val);
            return result != null ? result : defaultValue;
        } catch (Exception e) {
            System.out.println("Config lỗi khi parse Custom Type ở key: " + key + ". Đang dùng mặc định.");
            return defaultValue;
        }
    }
}