package Pokemon;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class PokemonPokedex {
    // Kho chứa thông tin Base của mọi loài Pokemon
    public static Map<Integer, PokemonBase> baseStats = new HashMap<>();

    public PokemonPokedex() {
        loadPokedexFromCSV("/guide/pokedex.csv");
        loadTMCompatibility("/guide/pokemon_tm_compatibility.csv");
        loadEggMoves("/guide/pokemon_eggMoves.csv");
        loadLearnsets("/guide/learnsets.csv");
    }

    private void loadPokedexFromCSV(String filePath) {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(
                    Objects.requireNonNull(getClass().getResourceAsStream(filePath))));
            String line;
            br.readLine(); // Bỏ qua dòng Header đầu tiên

            while ((line = br.readLine()) != null) {
                // =======================================================
                // [ĐÃ SỬA LỖI] GỌI HÀM PARSE XỊN XÒ ĐỂ CHỐNG CẮT NHẦM DẤU PHẨY
                // =======================================================
                String[] parts = parseCSV(line);

                if (parts.length >= 27) {
                    int id = Integer.parseInt(parts[0].trim());
                    String name = parts[1].trim();
                    PokemonType type1 = PokemonType.valueOf(parts[2].trim().toUpperCase());

                    PokemonType type2 = null;
                    String t2Str = parts[3].trim().toUpperCase();
                    if (!t2Str.equals("NONE") && !t2Str.isEmpty()) type2 = PokemonType.valueOf(t2Str);

                    float height = Float.parseFloat(parts[4].trim());
                    float weight = Float.parseFloat(parts[5].trim());

                    int hp = Integer.parseInt(parts[6].trim());
                    int atk = Integer.parseInt(parts[7].trim());
                    int def = Integer.parseInt(parts[8].trim());
                    int spA = Integer.parseInt(parts[9].trim());
                    int spD = Integer.parseInt(parts[10].trim());
                    int spd = Integer.parseInt(parts[11].trim());

                    int baseExp = Integer.parseInt(parts[12].trim());

                    int evHp = Integer.parseInt(parts[13].trim());
                    int evAtk = Integer.parseInt(parts[14].trim());
                    int evDef = Integer.parseInt(parts[15].trim());
                    int evSpA = Integer.parseInt(parts[16].trim());
                    int evSpD = Integer.parseInt(parts[17].trim());
                    int evSpd = Integer.parseInt(parts[18].trim());

                    GrowthRate growthRate = GrowthRate.valueOf(parts[19].trim().toUpperCase());

                    int evolveTo = Integer.parseInt(parts[20].trim());
                    int evolveLv = Integer.parseInt(parts[21].trim());
                    EvolveCondition evolveCond = EvolveCondition.valueOf(parts[22].trim().toUpperCase());

                    int ab1 = Integer.parseInt(parts[23].trim());
                    int ab2 = Integer.parseInt(parts[24].trim());
                    int hiddenAb = Integer.parseInt(parts[25].trim());

                    // ==========================================
                    // [ĐÃ SỬA] Hàm parseCSV đã tự bóc vỏ ngoặc kép, lấy nguyên xi câu văn
                    // ==========================================
                    String desc = parts[26].trim();

                    baseStats.put(id, new PokemonBase(id, name, type1, type2, height, weight,
                            hp, atk, def, spA, spD, spd, baseExp,
                            evHp, evAtk, evDef, evSpA, evSpD, evSpd,
                            growthRate, evolveTo, evolveLv, evolveCond,
                            ab1, ab2, hiddenAb, desc));
                }
            }
            br.close();
            System.out.println("Đã load thành công dữ liệu Pokedex!");
        } catch (Exception e) {
            System.out.println("Lỗi load pokedex.csv: " + e.getMessage());
        }
    }

    // =======================================================
    // [HÀM MỚI] THUẬT TOÁN ĐỌC CSV BẤT BẠI (CHỐNG LỖI DẤU PHẨY BÊN TRONG CÂU)
    // =======================================================
    private String[] parseCSV(String line) {
        java.util.List<String> result = new java.util.ArrayList<>();
        StringBuilder currentStr = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\"') {
                inQuotes = !inQuotes; // Gặp ngoặc kép thì bật/tắt chế độ "đang đọc chữ", KHÔNG LƯU ngoặc kép vào chuỗi
            } else if (c == ',' && !inQuotes) {
                // Nếu gặp dấu phẩy và KHÔNG nằm trong ngoặc kép -> Cắt cột!
                result.add(currentStr.toString());
                currentStr.setLength(0); // Reset để đọc cột tiếp theo
            } else {
                currentStr.append(c); // Cộng dồn ký tự vào cột hiện tại
            }
        }
        result.add(currentStr.toString()); // Lưu nốt cột cuối cùng (Description)
        return result.toArray(new String[0]);
    }

    public void loadTMCompatibility(String filePath) {
        try {
            // Nhớ trỏ đúng đường dẫn tới file CSV của sếp nhé
            BufferedReader br = new BufferedReader(new InputStreamReader(
                    Objects.requireNonNull(getClass().getResourceAsStream(filePath))));
            String line;

            // Bỏ qua dòng Header (PokemonID,MoveID)
            br.readLine();

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    int pokeId = Integer.parseInt(parts[0].trim());
                    int moveId = Integer.parseInt(parts[1].trim());

                    PokemonBase base = getBase(pokeId); // Hàm lấy PokemonBase hiện tại của sếp
                    if (base != null) {
                        if (!base.learnableMachines.contains(moveId)) {
                            base.learnableMachines.add(moveId);
                        }
                    }
                }
            }
            br.close();
            System.out.println("Đã tải thành công Dữ liệu Tương thích TM/HM!");
        } catch (Exception e) {
            System.out.println("Lỗi nạp file Pokemon_TMCompatibility.csv: " + e.getMessage());
        }
    }

    public void loadEggMoves(String filePath) {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(
                    Objects.requireNonNull(getClass().getResourceAsStream(filePath))));
            String line;
            br.readLine(); // Bỏ qua Header

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    int pokeId = Integer.parseInt(parts[0].trim());
                    int moveId = Integer.parseInt(parts[1].trim());

                    PokemonBase base = getBase(pokeId);
                    if (base != null) {
                        if (!base.eggMoves.contains(moveId)) {
                            base.eggMoves.add(moveId);
                        }
                    }
                }
            }
            br.close();
            System.out.println("Đã tải thành công Dữ liệu Egg Moves (Di truyền)!");
        } catch (Exception e) {
            System.out.println("Lỗi nạp file Pokemon_EggMoves.csv: " + e.getMessage());
        }
    }

    // Hàm lấy thông tin Base theo ID
    public static PokemonBase getBase(int id) {
        return baseStats.get(id);
    }

    public void loadLearnsets(String filePath) {
        try {
            // =======================================================
            // [SỬA LỖI] Đọc file từ thư mục resources bằng InputStream
            // =======================================================
            BufferedReader br = new BufferedReader(new InputStreamReader(
                    Objects.requireNonNull(getClass().getResourceAsStream(filePath))));

            String line;
            br.readLine(); // Bỏ qua dòng Header (PokemonID,Level,MoveID)

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    int pokeId = Integer.parseInt(parts[0].trim());
                    int level = Integer.parseInt(parts[1].trim());
                    int moveId = Integer.parseInt(parts[2].trim());

                    // Lấy PokemonBase tương ứng ra từ danh sách đã nạp
                    PokemonBase base = this.getBase(pokeId);

                    if (base != null) {
                        // Nếu cấp độ này chưa có trong Map, tạo list mới
                        if (base.learnset == null) {
                            base.learnset = new HashMap<>(); // Đề phòng lỗi NullPointerException ở biến learnset
                        }
                        if (!base.learnset.containsKey(level)) {
                            base.learnset.put(level, new ArrayList<>());
                        }
                        // Thêm ID chiêu thức vào danh sách của cấp độ đó
                        base.learnset.get(level).add(moveId);
                    }
                }
            }
            br.close();
            System.out.println("Đã nạp thành công Learnsets (Danh sách học chiêu)!");

        } catch (Exception e) {
            System.out.println("Lỗi nạp file learnsets.csv!");
            e.printStackTrace();
        }
    }
}