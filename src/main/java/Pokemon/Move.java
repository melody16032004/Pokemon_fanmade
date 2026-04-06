package Pokemon;

import java.util.ArrayList;
import java.util.List;

public class Move {
    public int id;           // Mã ID định danh (VD: "TACKLE", "WATER_GUN")
    public String name;         // Tên hiển thị
    public String description;  // Mô tả chiêu thức
    public PokemonType type;
    public MoveCategory category;

    public int power;
    public int accuracy;
    public int maxPP;
    public int priority = 0;        // Độ ưu tiên (Mặc định 0. Quick Attack là 1)
    public int effectChance;
    public boolean isHM = false;
    public boolean hasHighCritRatio = false;
    public boolean isOHKO = false;
    public boolean makesContact = false;
    public int minHits = 1; // Mặc định là 1
    public int maxHits = 1;

    // Một chiêu có thể có nhiều hiệu ứng (Hoặc không có cái nào)
    public List<MoveEffect> effects;

    public Move(int id, String name, String description, PokemonType type, MoveCategory category, int power, int accuracy, int maxPP, int priority, int effectChance) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.type = type;
        this.category = category;
        this.power = power;
        this.accuracy = accuracy;
        this.maxPP = maxPP;
        this.priority = priority;
        this.effectChance = effectChance;
        this.effects = new ArrayList<>();
        if (id == 15 || id == 19 || id == 57 || id == 70 || id == 148) {
            this.isHM = true;
        }
    }

    // Hàm tiện ích để thêm hiệu ứng nhanh gọn
    public Move addEffect(MoveEffect effect) {
        this.effects.add(effect);
        return this; // Trả về chính nó để nối hàm (Method Chaining)
    }
}