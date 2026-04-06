package Entity;

import Pokemon.Pokemon;

public class Trainer {
    public String trainerId;
    public String name;
    public String trainerClass;
    public Pokemon[] party = new Pokemon[6];
    public int baseMoneyReward;
    public boolean isWildEncounter;
    public boolean isDefeated;
    public String defeatDialogId;

    // ==========================================
    // [THÊM MỚI] TẦM NHÌN 4 HƯỚNG (Tính bằng số Ô / Tile)
    // ==========================================
    public int sightUp;
    public int sightDown;
    public int sightLeft;
    public int sightRight;

    // Khởi tạo Trainer (NPC) có thêm 4 biến tầm nhìn
    public Trainer(String trainerId, String name, String trainerClass, int baseMoneyReward, String defeatDialogId, boolean isDefeated, int sUp, int sDown, int sLeft, int sRight) {
        this.trainerId = trainerId;
        this.name = name;
        this.trainerClass = trainerClass;
        this.baseMoneyReward = baseMoneyReward;
        this.defeatDialogId = defeatDialogId;
        this.isDefeated = isDefeated;
        this.isWildEncounter = false;

        // Nạp tầm nhìn
        this.sightUp = sUp;
        this.sightDown = sDown;
        this.sightLeft = sLeft;
        this.sightRight = sRight;
    }

    // Khởi tạo cho Wild Encounter (Giữ nguyên)
    public Trainer(Pokemon wildPokemon) {
        this.name = "Wild " + wildPokemon.base.name;
        this.trainerClass = "";
        this.baseMoneyReward = 0;
        this.isWildEncounter = true;
        this.party[0] = wildPokemon;
        this.sightUp = 0; this.sightDown = 0; this.sightLeft = 0; this.sightRight = 0;
    }

    public void addPokemon(Pokemon p) {
        for (int i = 0; i < party.length; i++) {
            if (party[i] == null) {
                party[i] = p;
                break;
            }
        }
    }

    public Pokemon getFirstAlivePokemon() {
        for (int i = 0; i < party.length; i++) {
            if (party[i] != null && party[i].currentHp > 0) {
                return party[i];
            }
        }
        return null;
    }

    public int calculateReward() {
        if (isWildEncounter) return 0;
        int maxLevel = 1;
        for (Pokemon p : party) {
            if (p != null && p.level > maxLevel) maxLevel = p.level;
        }
        return maxLevel * baseMoneyReward;
    }
}