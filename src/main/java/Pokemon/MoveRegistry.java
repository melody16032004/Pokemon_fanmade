package Pokemon;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class MoveRegistry {
    // 1. Sửa Key thành Integer thay vì String
    private static Map<Integer, Move> moves = new HashMap<>();

    // 2. Hàm Init giờ sẽ làm nhiệm vụ đọc file CSV
    public static void init() {
        loadMovesFromCSV("/guide/move.csv"); // Đảm bảo bạn đã bỏ file moves.csv vào thư mục resource
        loadMoveEffectsFromCSV("/guide/move_effects.csv");
        // (Tùy chọn) Bạn vẫn có thể add cứng các Effect ở đây nếu muốn
        // Ví dụ: moves.get(45).addEffect(new MoveEffect(EffectTarget.ENEMY, Stat.ATTACK, -1, 100));
        setHighCritMoves();
        setOHKOMoves();
        setMultiHitMoves();
    }

    private static void loadMovesFromCSV(String path) {
        try {
            InputStream is = MoveRegistry.class.getResourceAsStream(path);
            if (is == null) {
                System.out.println("LỖI: Không tìm thấy file " + path);
                return;
            }
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line;
            br.readLine(); // Bỏ qua dòng tiêu đề

            while ((line = br.readLine()) != null) {
                // Regex xịn: Cắt theo dấu phẩy, nhưng BỎ QUA dấu phẩy nằm trong ngoặc kép ""
                String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);

                // [BỔ SUNG] Điều kiện kiểm tra length >= 12 để lấy cột thứ 12 (Contact)
                if (parts.length >= 12) {
                    int id = Integer.parseInt(parts[0].trim());
                    String name = parts[1].trim();
                    PokemonType type = PokemonType.valueOf(parts[2].trim().toUpperCase());
                    MoveCategory category = MoveCategory.valueOf(parts[3].trim().toUpperCase());
                    int power = Integer.parseInt(parts[4].trim());
                    int accuracy = Integer.parseInt(parts[5].trim());
                    int maxPP = Integer.parseInt(parts[6].trim());

                    int priority = parts[7].trim().isEmpty() ? 0 : Integer.parseInt(parts[7].trim());
                    // String target = parts[8].trim(); // Dành cho sau này nếu bạn làm đánh đôi
                    int effectChance = parts[9].trim().isEmpty() ? 0 : Integer.parseInt(parts[9].trim());

                    String description = parts[10].trim().replaceAll("^\"|\"$", ""); // Bỏ ngoặc kép 2 đầu

                    // [BỔ SUNG] Đọc cột thứ 12 (Contact) - ép kiểu String thành boolean
                    boolean isContact = Boolean.parseBoolean(parts[11].trim());

                    // Tạo đối tượng Move và nạp vào Map
                    Move newMove = new Move(id, name, description, type, category, power, accuracy, maxPP, priority, effectChance);

                    // [BỔ SUNG] Gán giá trị contact vào thuộc tính makesContact của Move
                    newMove.makesContact = isContact;

                    moves.put(id, newMove);
                }
            }
            br.close();
            System.out.println("Đã nạp thành công dữ liệu Chiêu thức từ file CSV!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadMoveEffectsFromCSV(String filePath) {
        try {
            // Tùy vào cách ông quản lý file, có thể dùng FileInputStream hoặc getResourceAsStream
            InputStream is = MoveRegistry.class.getResourceAsStream(filePath);
            if (is == null) {
                System.out.println("Không tìm thấy file " + filePath);
                return;
            }

            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line;

            // Đọc dòng đầu tiên (Header) và bỏ qua
            br.readLine();

            while ((line = br.readLine()) != null) {
                // Bỏ qua dòng trống
                if (line.trim().isEmpty()) continue;

                String[] cols = line.split(",");

                int moveId = Integer.parseInt(cols[0].trim());
                String targetStr = cols[1].trim();
                String statStr = cols[2].trim();
                int stageChange = Integer.parseInt(cols[3].trim());
                int chance = Integer.parseInt(cols[4].trim());

                // Tìm chiêu thức dựa vào ID
                Move move = getMove(moveId);

                if (move != null) {
                    // Chuyển đổi String từ CSV thành Enum
                    EffectTarget targetEnum = EffectTarget.valueOf(targetStr);
                    Stat statEnum = Stat.valueOf(statStr);

                    // Gắn hiệu ứng vào chiêu thức
                    move.addEffect(new MoveEffect(targetEnum, statEnum, stageChange, chance));
                } else {
                    System.out.println("Cảnh báo: Move ID " + moveId + " không tồn tại trong Registry!");
                }
            }
            br.close();
            System.out.println("Đã tải thành công file hiệu ứng: " + filePath);

        } catch (Exception e) {
            System.out.println("Lỗi khi đọc file move_effects.csv!");
            e.printStackTrace();
        }
    }

    /// =======================================================
    /// GẮN NỘI TẠI 1-HIT KO (TỬ HÌNH CHIÊU)
    /// =======================================================
    private static void setOHKOMoves() {
        // Tứ đại sát thủ trong thế giới Pokemon:
        int[] ohkoMoveIds = {
                12,  // Guillotine (Máy chém)
                32,  // Horn Drill (Sừng mũi khoan)
                90,  // Fissure (Nứt đất)
                329  // Sheer Cold (Độ không tuyệt đối)
        };

        for (int id : ohkoMoveIds) {
            Move move = moves.get(id);
            if (move != null) {
                move.isOHKO = true;
            }
        }
        System.out.println("Đã kích hoạt nội tại TỬ HÌNH 1-HIT KO cho " + ohkoMoveIds.length + " chiêu thức!");
    }

    /// =======================================================
    /// HÀM GẮN CỜ CHÍ MẠNG CAO CHO CÁC CHIÊU ĐẶC BIỆT
    /// =======================================================
    private static void setHighCritMoves() {
        // Danh sách ID các chiêu thức có Tỉ lệ chí mạng cao (Gen 1 - Gen 5)
        int[] highCritMoveIds = {
                2,   // Karate Chop
                75,  // Razor Leaf
                143, // Sky Attack
                152, // Crabhammer
                163, // Slash
                177, // Aeroblast
                238, // Cross Chop
                299, // Blaze Kick
                314, // Air Cutter
                348, // Leaf Blade
                400, // Night Slash
                401, // Cross Poison
                416, // Attack Order
                421, // Shadow Claw
                427, // Psycho Cut
                444, // Stone Edge
                460, // Spacial Rend
                529  // Drill Run
        };

        // Lặp qua mảng và bật cờ hasHighCritRatio lên true
        for (int id : highCritMoveIds) {
            Move move = moves.get(id);
            if (move != null) {
                move.hasHighCritRatio = true;
            }
        }
        System.out.println("Đã kích hoạt nội tại Chí mạng cao cho " + highCritMoveIds.length + " chiêu thức!");
    }

    /// =======================================================
    /// THIẾT LẬP SỐ LẦN ĐÁNH CHO CÁC CHIÊU MULTI-HIT
    /// =======================================================
    private static void setMultiHitMoves() {
        // 1. Nhóm các chiêu đánh ngẫu nhiên từ 2 đến 5 lần
        int[] hits2to5 = {
                31,  // Double Slap
                42,  // Pin Missile
                131, // Spike Cannon
                140, // Barrage
                154, // Fury Swipes (CÀO LIÊN HOÀN CỦA SẾP ĐÂY)
                198, // Bone Rush
                333, // Icicle Spear
                337  // Bullet Seed
        };
        for (int id : hits2to5) {
            Move m = moves.get(id);
            if (m != null) { m.minHits = 2; m.maxHits = 5; }
        }

        // 2. Nhóm các chiêu đánh CỐ ĐỊNH 2 lần
        int[] hitsFixed2 = {
                3,   // Double Kick
                24,  // Double Attack
                41,  // Twineedle
                155, // Bonemerang
                168, // Triple Kick (Thực tế 3 nhưng Gen 2 tính toán hơi khác, để 2-3 tùy sếp)
                458,  // Double Hit
        };
        for (int id : hitsFixed2) {
            Move m = moves.get(id);
            if (m != null) { m.minHits = 2; m.maxHits = 2; }
        }

        System.out.println("Đã kích hoạt nội tại Multi-hit cho các chiêu thức đặc biệt!");
    }

    // 3. Sửa tham số truyền vào thành int
    public static Move getMove(int id) {
        if (moves.containsKey(id)) {
            return moves.get(id);
        }
        System.out.println("LỖI: Không tìm thấy chiêu thức có ID: " + id);
        return null;
    }
}