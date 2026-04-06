package Pokemon;

import Battle.BattleManager;
import utils.GameUtils;

public class Pokemon {
    // =========================================================
    // 1. THÔNG TIN ĐỊNH DANH (IDENTITY & CORE INFO)
    // =========================================================
    public PokemonBase base;
    public int level;
    public int gender;          // 0: Đực, 1: Cái, 2: Không giới tính
    public boolean isShiny;
    public Nature nature;

    public Ability ability;
    public int abilitySlot;     // 1: Ability 1 | 2: Ability 2 | 3: Hidden Ability
    public PokemonType hiddenPowerType; // Hệ của chiêu Hidden Power

    // =========================================================
    // 2. CHỈ SỐ SINH TỒN & KINH NGHIỆM (HP, EXP & HAPPINESS)
    // =========================================================
    public int currentHp;
    public int maxHp;

    public int currentExp;
    public int expToNextLevel;
    public int happiness = 0;

    // =========================================================
    // 3. CHỈ SỐ CHIẾN ĐẤU THỰC TẾ (ACTUAL COMBAT STATS)
    // =========================================================
    public int statAtk, statDef, statSpAtk, statSpDef, statSpd;

    // =========================================================
    // 4. TIỀM NĂNG & CÀY CUỐC (GENETICS: IVs & EVs)
    // =========================================================
    public int ivHP, ivAtk, ivDef, ivSpAtk, ivSpDef, ivSpd;
    public int evHP = 0, evAtk = 0, evDef = 0, evSpAtk = 0, evSpDef = 0, evSpd = 0;

    // =========================================================
    // 5. BỘ KỸ NĂNG (MOVESET)
    // =========================================================
    public Move[] moves = new Move[4];
    public int[] currentPP = new int[4];

    // =========================================================
    // 6. THÔNG SỐ CHẠM TRÁN MẶC ĐỊNH (ENCOUNTER METRICS)
    // =========================================================
    public int catchRate = 255;
    public int runAwayRate = 0;
    public int expGain = 45;

    // =========================================================
    // 7. TRẠNG THÁI VĨNH VIỄN (NON-VOLATILE STATUSES)
    // =========================================================
    public StatusCondition status = StatusCondition.NONE;
    public int toxicTurns = 0;
    public int sleepTurns = 0;

    // =========================================================
    // 8. TRẠNG THÁI TẠM THỜI BẬC 1: BIẾN ĐỔI CHỈ SỐ (STAT STAGES)
    // =========================================================
    public int atkStage = 0;
    public int defStage = 0;
    public int spAStage = 0;
    public int spDStage = 0;
    public int spdStage = 0;
    public int accStage = 0;
    public int evaStage = 0;

    // =========================================================
    // 9. TRẠNG THÁI TẠM THỜI BẬC 2: HIỆU ỨNG TRẬN ĐẤU (VOLATILE STATUSES)
    // =========================================================
    public boolean isSeeded = false;
    public boolean isFlinching = false;
    public boolean isConfused = false;
    public boolean isAttracted = false;
    public Pokemon attractedTo = null;
    public boolean isCharging = false;
    public boolean isProtected = false;
    public boolean hasFocusEnergy = false;
    public boolean isSmoked = false; // Cờ kiểm tra xem có đang bị ám khói không
    public boolean isEnraged = false;
    public int stockpileCount = 0;       // Đếm số lần đã nuốt (Max 3)
    public int stockpileDefBoost = 0;    // Nhớ số bậc Defense đã nhận
    public int stockpileSpDefBoost = 0;  // Nhớ số bậc Sp.Def đã nhận
    public boolean isHidden = false;
    public boolean isRecharging = false;
    public boolean isBiding = false; // Cờ đánh dấu đang làm bao cát
    public int bideTurns = 0;        // Bộ đếm ngược số hiệp gồng
    public int bideDamage = 0;       // Bình chứa sát thương tích lũy

    // --- Trạng thái Trói Buộc (Trapping) ---
    public boolean isTrapped = false;
    public int trapTurns = 0;
    public int trappingMoveId = -1;
    public String trappingMoveName = "";
    public boolean isTransformed = false;
    public int originalBaseId = -1;
    public Pokemon transformBackup = null;

    // --- Khiên Bảo Vệ Đội (Team Screens / Safeguard) ---
    public boolean hasReflect = false;
    public boolean hasLightScreen = false;
    public boolean hasAuroraVeil = false;
    public boolean hasSafeguard = false;
    public boolean hasSubstitute = false;
    public int substituteHp = 0;

    // =========================================================
    // 10. KIỂM SOÁT CHIÊU THỨC (MOVE RESTRICTIONS)
    // =========================================================
    public Move lastUsedMove = null;
    public Move disabledMove = null;
    public int disableTurns = 0;
    public boolean isLockedInMove = false;
    public Move lockedMove = null;
    public int lockedTurns = 0;
    public Move encoredMove = null;
    public int encoreTurns = 0;
    public int protectTurns = 0;
    public int lightScreenTurns = 0;
    public int reflectTurns = 0;
    public int safeguardTurns = 0;
    // --- Rollout,... & Defense Curl ---
    public boolean usedDefenseCurl = false; // Bật true nếu đã gồng Defense Curl
    public int rolloutCount = 0;            // Đếm số lượt đã lăn (0 đến 5)
    public int furyCutterCount = 0;  // Dành cho Fury Cutter
    public int echoedVoiceCount = 0; // Dành cho Echoed Voice

    // =========================================================
    // [THÊM MỚI] HÀM CLONE DEEP COPY (NHÂN BẢN POKEMON)
    // Tạo ra một thực thể mới độc lập hoàn toàn, dùng để Backup
    // =========================================================
    public Pokemon clonePokemon() {
        // 1. Khởi tạo bộ khung cơ bản bằng Constructor có sẵn (Tính luôn cả IV, EV, Stats)
        Pokemon clone = new Pokemon(this.base, this.level, this.currentHp, this.currentExp, this.gender, this.isShiny,
                this.ivHP, this.ivAtk, this.ivDef, this.ivSpAtk, this.ivSpDef, this.ivSpd,
                this.evHP, this.evAtk, this.evDef, this.evSpAtk, this.evSpDef, this.evSpd,
                this.nature.name());

        // 2. Kế thừa Định danh
        clone.happiness = this.happiness;
        clone.ability = this.ability;
        clone.abilitySlot = this.abilitySlot;
        clone.hiddenPowerType = this.hiddenPowerType;

        // 3. COPY ĐỘC LẬP MẢNG KỸ NĂNG (Cực kỳ quan trọng để không bị dính PP chung)
        for (int i = 0; i < 4; i++) {
            clone.moves[i] = this.moves[i];
            clone.currentPP[i] = this.currentPP[i];
        }

        // 4. Trạng thái vĩnh viễn (Status)
        clone.status = this.status;
        clone.toxicTurns = this.toxicTurns;
        clone.sleepTurns = this.sleepTurns;

        // 5. Trạng thái bậc 1 (Stat Stages)
        clone.atkStage = this.atkStage; clone.defStage = this.defStage;
        clone.spAStage = this.spAStage; clone.spDStage = this.spDStage;
        clone.spdStage = this.spdStage; clone.accStage = this.accStage;
        clone.evaStage = this.evaStage;

        // 6. Trạng thái bậc 2 (Volatile)
        clone.isSeeded = this.isSeeded; clone.isFlinching = this.isFlinching;
        clone.isConfused = this.isConfused; clone.isAttracted = this.isAttracted;
        clone.attractedTo = this.attractedTo; clone.isCharging = this.isCharging;
        clone.isProtected = this.isProtected; clone.hasFocusEnergy = this.hasFocusEnergy;
        clone.isSmoked = this.isSmoked; clone.isEnraged = this.isEnraged;
        clone.stockpileCount = this.stockpileCount; clone.stockpileDefBoost = this.stockpileDefBoost;
        clone.stockpileSpDefBoost = this.stockpileSpDefBoost; clone.isHidden = this.isHidden;
        clone.isRecharging = this.isRecharging; clone.isBiding = this.isBiding;
        clone.bideTurns = this.bideTurns; clone.bideDamage = this.bideDamage;

        // 7. Trói buộc & Biến hình
        clone.isTrapped = this.isTrapped; clone.trapTurns = this.trapTurns;
        clone.trappingMoveId = this.trappingMoveId; clone.trappingMoveName = this.trappingMoveName;
        clone.isTransformed = this.isTransformed; clone.originalBaseId = this.originalBaseId;

        // 8. Khiên (Screens)
        clone.hasReflect = this.hasReflect; clone.hasLightScreen = this.hasLightScreen;
        clone.hasAuroraVeil = this.hasAuroraVeil; clone.hasSafeguard = this.hasSafeguard;
        clone.hasSubstitute = this.hasSubstitute;

        // 9. Khóa chiêu (Move Restrictions)
        clone.lastUsedMove = this.lastUsedMove; clone.disabledMove = this.disabledMove;
        clone.disableTurns = this.disableTurns; clone.isLockedInMove = this.isLockedInMove;
        clone.lockedMove = this.lockedMove; clone.lockedTurns = this.lockedTurns;
        clone.encoredMove = this.encoredMove; clone.encoreTurns = this.encoreTurns;
        clone.protectTurns = this.protectTurns; clone.lightScreenTurns = this.lightScreenTurns;
        clone.reflectTurns = this.reflectTurns; clone.safeguardTurns = this.safeguardTurns;
        clone.usedDefenseCurl = this.usedDefenseCurl; clone.rolloutCount = this.rolloutCount;
        clone.furyCutterCount = this.furyCutterCount; clone.echoedVoiceCount = this.echoedVoiceCount;

        return clone;
    }

    public static Pokemon createPokemonUnknown(int idPkm, int level){
        PokemonBase pkmBase = PokemonPokedex.getBase(idPkm);

        if (pkmBase == null) {
            System.out.printf("❌ LỖI: Chưa load được data của %s (ID %d) trong Pokedex!%n", idPkm, level);
            return null;
        }

        // Khởi tạo Ditto: Giới tính 2 (Không giới tính), Không Shiny, Không ép Hidden Ability
        Pokemon pkm = new Pokemon(pkmBase, level, 2, false, false);

        // [TÙY CHỌN BÁ ĐẠO]: Bơm Max 31 IV tất cả chỉ số để test cho trâu chó
        pkm.ivHP = 31; pkm.ivAtk = 31; pkm.ivDef = 31;
        pkm.ivSpAtk = 31; pkm.ivSpDef = 31; pkm.ivSpd = 31;

        // Tính toán lại lượng máu và chỉ số sau khi bơm thuốc
        pkm.calculateStats();
        pkm.currentHp = pkm.maxHp;

        return pkm;
    }
    // =========================================================
    // [THÊM MỚI] HÀM TẠO DITTO MẶC ĐỊNH ĐỂ TEST LUỒNG TRANSFORM
    // =========================================================
    public static Pokemon createTestDitto(int level) {
        // Gọi phôi của Ditto từ Pokedex (ID chuẩn của Ditto là 132)
        PokemonBase dittoBase = PokemonPokedex.getBase(132);

        if (dittoBase == null) {
            System.out.println("❌ LỖI: Chưa load được data của Ditto (ID 132) trong Pokedex!");
            return null;
        }

        // Khởi tạo Ditto: Giới tính 2 (Không giới tính), Không Shiny, Không ép Hidden Ability
        Pokemon ditto = new Pokemon(dittoBase, level, 2, false, false);

        // [TÙY CHỌN BÁ ĐẠO]: Bơm Max 31 IV tất cả chỉ số để test cho trâu chó
        ditto.ivHP = 31; ditto.ivAtk = 31; ditto.ivDef = 31;
        ditto.ivSpAtk = 31; ditto.ivSpDef = 31; ditto.ivSpd = 31;

        // Tính toán lại lượng máu và chỉ số sau khi bơm thuốc
        ditto.calculateStats();
        ditto.currentHp = ditto.maxHp;

        // Ép học chiêu Transform (ID 144) ngay slot đầu tiên
        Move transformMove = MoveRegistry.getMove(144);
        if (transformMove != null) {
            ditto.setMove(0, transformMove);
        } else {
            System.out.println("⚠️ CẢNH BÁO: Chưa tìm thấy chiêu Transform (ID 144) trong MoveRegistry!");
        }

        return ditto;
    }

    public Pokemon(PokemonBase base, int level, int gender, boolean isShiny, boolean forceHiddenAbility) {
        // [GIỮ LẠI]: Bắt buộc dùng this. vì trùng tên tham số truyền vào
        this.base = base;
        this.level = level;
        this.gender = gender;
        this.isShiny = isShiny;

        // [ĐÃ XÓA this.]: Không trùng tên, gọi thẳng cho sạch
        nature = Nature.getRandomNature();

        generateIVs();
        calculateStats();
        calculateHiddenPowerType();

        maxHp = StatType.HP.calculateStat(base.baseHP, level, 15, 0);
        currentHp = maxHp;
        currentExp = 0;

        int expCurrentLv = base.growthRate.getExpForLevel(level);
        int expNextLv = base.growthRate.getExpForLevel(level + 1);
        expToNextLevel = expNextLv - expCurrentLv;

        ability = generateAbility(forceHiddenAbility);
    }

    public Pokemon(PokemonBase base, int level, int currentHp, int currentExp, int gender, boolean isShiny,
                   int ivHP, int ivAtk, int ivDef, int ivSpAtk, int ivSpDef, int ivSpd,
                   int evHP, int evAtk, int evDef, int evSpAtk, int evSpDef, int evSpd,
                   String natureName) {

        // [GIỮ LẠI]: Bắt buộc dùng this. vì trùng tên toàn bộ
        this.base = base;
        this.level = level;
        this.currentHp = currentHp;
        this.currentExp = currentExp;
        this.gender = gender;
        this.isShiny = isShiny;

        this.ivHP = ivHP; this.ivAtk = ivAtk; this.ivDef = ivDef;
        this.ivSpAtk = ivSpAtk; this.ivSpDef = ivSpDef; this.ivSpd = ivSpd;

        this.evHP = evHP; this.evAtk = evAtk; this.evDef = evDef;
        this.evSpAtk = evSpAtk; this.evSpDef = evSpDef; this.evSpd = evSpd;

        try {
            nature = Nature.valueOf(natureName.toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("❌ Lỗi: Nature '" + natureName + "' không hợp lệ! Set mặc định HARDY.");
            nature = Nature.HARDY;
        }

        calculateStats();

        int expCurrentLv = base.growthRate.getExpForLevel(level);
        int expNextLv = base.growthRate.getExpForLevel(level + 1);
        expToNextLevel = expNextLv - expCurrentLv;
    }

    private Ability generateAbility(boolean forceHidden) {
        int chosenId = base.ability1Id;
        abilitySlot = 1;

        if (forceHidden && base.hiddenAbilityId != -1) {
            chosenId = base.hiddenAbilityId;
            abilitySlot = 3;
        }
        else if (base.hiddenAbilityId != -1 && GameUtils.chance(5)) {
            chosenId = base.hiddenAbilityId;
            abilitySlot = 3;
        }
        else if (base.ability2Id != -1) {
            if (GameUtils.chance(50)) {
                chosenId = base.ability2Id;
                abilitySlot = 2;
            }
        }

        return AbilityManager.getAbilityById(chosenId);
    }

    private void generateIVs() {
        ivHP = GameUtils.randomRange(0, 31);
        ivAtk = GameUtils.randomRange(0, 31);
        ivDef = GameUtils.randomRange(0, 31);
        ivSpAtk = GameUtils.randomRange(0, 31);
        ivSpDef = GameUtils.randomRange(0, 31);
        ivSpd = GameUtils.randomRange(0, 31);
    }

    public void calculateStats() {
        // Lấy Base gốc nếu đang biến hình, để tính đúng lượng HP max theo gen gốc!
        PokemonBase actualBase = (this.isTransformed && this.transformBackup != null) ? this.transformBackup.base : this.base;

        maxHp = ((2 * actualBase.baseHP + ivHP + (evHP / 4)) * level) / 100 + level + 10;

        // Nếu đang biến hình, KHÔNG ĐƯỢC phép tính lại Atk, Def... vì nó đang mượn thân xác địch!
        if (!this.isTransformed) {
            statAtk = (int) ((((2 * actualBase.baseAtk + ivAtk + (evAtk / 4)) * level) / 100 + 5) * nature.atkMult);
            statDef = (int) ((((2 * actualBase.baseDef + ivDef + (evDef / 4)) * level) / 100 + 5) * nature.defMult);
            statSpAtk = (int) ((((2 * actualBase.baseSpAtk + ivSpAtk + (evSpAtk / 4)) * level) / 100 + 5) * nature.spAMult);
            statSpDef = (int) ((((2 * actualBase.baseSpDef + ivSpDef + (evSpDef / 4)) * level) / 100 + 5) * nature.spDMult);
            statSpd = (int) ((((2 * actualBase.baseSpd + ivSpd + (evSpd / 4)) * level) / 100 + 5) * nature.spdMult);
        }
    }

    public void setMove(int slot, Move move) {
        if (slot >= 0 && slot < 4) {
            moves[slot] = move;
            currentPP[slot] = move.maxPP;
        }
    }

    public void takeDamage(int damage) {
        currentHp = GameUtils.clamp(currentHp - damage, 0, maxHp);
    }

    public void gainEV(int hp, int atk, int def, int spa, int spd, int spe) {
        evHP = addSingleEV(evHP, hp);
        evAtk = addSingleEV(evAtk, atk);
        evDef = addSingleEV(evDef, def);
        evSpAtk = addSingleEV(evSpAtk, spa);
        evSpDef = addSingleEV(evSpDef, spd);
        evSpd = addSingleEV(evSpd, spe);
        calculateStats();
    }

    private int addSingleEV(int currentEv, int gainedEv) {
        if (gainedEv <= 0) return currentEv;
        if (currentEv >= 252) return currentEv;
        if (getTotalEV() >= 510) return currentEv;

        int spaceLeftInStat = 252 - currentEv;
        int spaceLeftInTotal = 510 - getTotalEV();
        int actualGain = Math.min(gainedEv, Math.min(spaceLeftInStat, spaceLeftInTotal));
        return currentEv + actualGain;
    }

    public boolean isFainted() {
        return currentHp <= 0;
    }

    public int getTotalEV() {
        return evHP + evAtk + evDef + evSpAtk + evSpDef + evSpd;
    }

    public int getTotalIV() {
        return ivHP + ivAtk + ivDef + ivSpAtk + ivSpDef + ivSpd;
    }

    public void resetVolatileStatuses() {
        isSeeded = false;
        isFlinching = false;
        isConfused = false;
        toxicTurns = 0;
        sleepTurns = 0;
        atkStage = 0;
        defStage = 0;
        spAStage = 0;
        spDStage = 0;
        spdStage = 0;
        accStage = 0;
        evaStage = 0;
        lastUsedMove = null;
        disabledMove = null;
        disableTurns = 0;
        hasFocusEnergy = false;
        hasReflect = false;
        hasLightScreen = false;
        hasAuroraVeil = false;
        hasSafeguard = false;
        hasSubstitute = false;
        encoredMove = null;
        encoreTurns = 0;
        isTrapped = false;
        trapTurns = 0;
        trappingMoveId = -1;
        trappingMoveName = "";
        isSmoked = false;
        isLockedInMove = false;
        lockedMove = null;
        lockedTurns = 0;
        usedDefenseCurl = false;
        rolloutCount = 0;
        furyCutterCount = 0;
        echoedVoiceCount = 0;
        isEnraged = false;
        stockpileCount = 0;
        stockpileDefBoost = 0;
        stockpileSpDefBoost = 0;
        isBiding = false;
        bideTurns = 0;
        bideDamage = 0;
        // =======================================================
        // [TỰ ĐỘNG HÓA] HỦY TRANSFORM KHI ĐỔI TƯỚNG / HẾT TRẬN
        // Trả lại hình hài, hệ, đặc tính và chỉ số gốc cho Ditto
        // =======================================================
        if (this.isTransformed && this.transformBackup != null) {
            this.base = this.transformBackup.base;
            this.ability = this.transformBackup.ability;

            this.statAtk = this.transformBackup.statAtk;
            this.statDef = this.transformBackup.statDef;
            this.statSpAtk = this.transformBackup.statSpAtk;
            this.statSpDef = this.transformBackup.statSpDef;
            this.statSpd = this.transformBackup.statSpd;

            for (int i = 0; i < 4; i++) {
                this.moves[i] = this.transformBackup.moves[i];
                this.currentPP[i] = this.transformBackup.currentPP[i];
            }

            this.isTransformed = false;
            this.originalBaseId = -1;
            this.transformBackup = null;
        }
        substituteHp = 0;
        isHidden = false;
    }

    public void calculateHiddenPowerType() {
        int a = ivHP % 2;
        int b = ivAtk % 2;
        int c = ivDef % 2;
        int d = ivSpd % 2;
        int e = ivSpAtk % 2;
        int f = ivSpDef % 2;

        int typeIndex = (int) Math.floor(((a + 2*b + 4*c + 8*d + 16*e + 32*f) * 15) / 63.0);

        PokemonType[] hpTypes = {
                PokemonType.FIGHTING, PokemonType.FLYING, PokemonType.POISON,
                PokemonType.GROUND, PokemonType.ROCK, PokemonType.BUG,
                PokemonType.GHOST, PokemonType.STEEL, PokemonType.FIRE,
                PokemonType.WATER, PokemonType.GRASS, PokemonType.ELECTRIC,
                PokemonType.PSYCHIC, PokemonType.ICE, PokemonType.DRAGON,
                PokemonType.DARK
        };

        hiddenPowerType = hpTypes[typeIndex];
    }

    public boolean isAnyStatWithIV31(){
        return ivHP == 31 || ivAtk == 31 || ivDef == 31 || ivSpAtk == 31 || ivSpDef == 31 || ivSpd == 31;
    }

    public boolean hasHiddenAbility(){
        return abilitySlot == 3;
    }
}