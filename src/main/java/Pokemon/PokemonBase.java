package Pokemon;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PokemonBase {
    public int id;
    public String name;
    public PokemonType type1;
    public PokemonType type2;

    // --- [Info] ---
    public float height; // Chiều cao (m)
    public float weight; // Cân nặng (kg)

    // --- [Base Stat] ---
    public int baseHP;
    public int baseAtk;
    public int baseDef;
    public int baseSpAtk; // [Thêm mới] Tấn công đặc biệt
    public int baseSpDef; // [Thêm mới] Phòng thủ đặc biệt
    public int baseSpd;

    // --- [Abilities] ---
    public int ability1Id;
    public int ability2Id = -1;       // -1 nghĩa là con này chỉ có 1 slot ability thường
    public int hiddenAbilityId = -1;  // -1 nghĩa là chưa có hidden ability

    // --- [Training] ---
    public int baseExp; // Điểm kinh nghiệm gốc
    // EV Yield (Lượng EV nhận được khi đánh bại con này)
    public int evYieldHP, evYieldAtk, evYieldDef, evYieldSpAtk, evYieldSpDef, evYieldSpd;
    public GrowthRate growthRate;

    // --- [Evolution] ---
    public int evolveToId; // ID của dạng tiến hóa tiếp theo (-1 nếu không có)
    public int evolveLevel;
    public EvolveCondition evolveCondition;

    public Map<Integer, List<Integer>> learnset;
    public List<Integer> learnableMachines = new ArrayList<>();
    public List<Integer> eggMoves = new ArrayList<>();
    public String description = "...";

    public PokemonBase() {
        this.learnset = new HashMap<>();
    }

    public PokemonBase(int id, String name, PokemonType type1, PokemonType type2,
                       float height, float weight,
                       int baseHP, int baseAtk, int baseDef, int baseSpAtk, int baseSpDef, int baseSpd,
                       int baseExp,
                       int evHP, int evAtk, int evDef, int evSpA, int evSpD, int evSpd,
                       GrowthRate growthRate,
                       int evolveToId, int evolveLevel, EvolveCondition evolveCondition,
                       int ability1Id, int ability2Id, int hiddenAbilityId, String description) {
        this.id = id; this.name = name; this.type1 = type1; this.type2 = type2;
        this.height = height; this.weight = weight;
        this.baseHP = baseHP; this.baseAtk = baseAtk; this.baseDef = baseDef;
        this.baseSpAtk = baseSpAtk; this.baseSpDef = baseSpDef; this.baseSpd = baseSpd;
        this.baseExp = baseExp;
        this.evYieldHP = evHP; this.evYieldAtk = evAtk; this.evYieldDef = evDef;
        this.evYieldSpAtk = evSpA; this.evYieldSpDef = evSpD; this.evYieldSpd = evSpd;
        this.growthRate = growthRate;
        this.evolveToId = evolveToId; this.evolveLevel = evolveLevel;
        this.evolveCondition = evolveCondition;
        this.ability1Id = ability1Id; this.ability2Id = ability2Id;
        this.hiddenAbilityId = hiddenAbilityId;
        this.description = description;
    }

    public boolean canLearnMachine(int moveId) {
        return learnableMachines.contains(moveId);
    }

    // Hàm lấy Tổng Base Stat
    public int getTotalStats() {
        return baseHP + baseAtk + baseDef + baseSpAtk + baseSpDef + baseSpd;
    }
}