package Pokemon;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class AbilityManager {
    // Kho chứa tất cả Ability
    public static Map<Integer, Ability> abilityDex = new HashMap<>();

    // Hàm này sếp gọi lúc màn hình Loading của game nhé
    public static void loadAbilities() {
        try {
            InputStream is = AbilityManager.class.getResourceAsStream("/guide/abilities.csv");
            BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"));

            String line;
            br.readLine(); // Bỏ qua dòng tiêu đề (Header) của file CSV

            while ((line = br.readLine()) != null) {
                // Dùng Regex này để cắt bằng dấu phẩy, NHƯNG bỏ qua dấu phẩy nằm bên trong ngoặc kép ""
                String[] values = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                // Khi lấy description ra thì nhớ xóa cái ngoặc kép đi cho đẹp
                if (values.length >= 3) {
                    int id = Integer.parseInt(values[0].trim());
                    String name = values[1].trim();
                    String desc = values[2].trim().replaceAll("^\"|\"$", ""); // Cắt ngoặc kép ở 2 đầu

                    Ability ab = new Ability(id, name, desc);
                    abilityDex.put(id, ab);
                }
            }
            br.close();
            System.out.println(">>> Đã nạp thành công " + abilityDex.size() + " Abilities!");

        } catch (Exception e) {
            System.out.println("❌ Lỗi load file abilities.csv");
            e.printStackTrace();
        }
    }

    // Hàm trích xuất Ability an toàn (tránh lỗi null)
    public static Ability getAbilityById(int id) {
        return abilityDex.getOrDefault(id, new Ability(0, "???", "Lỗi không tìm thấy Ability"));
    }
}