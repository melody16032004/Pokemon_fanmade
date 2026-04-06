package World;

import Pokemon.EncounterMethod;

public class SpawnData {
    public int pokemonId, minLevel, maxLevel, spawnRate;
    public int mRate, fRate, catchRate, runAwayRate, expGain;
    public EncounterMethod method; // [THÊM MỚI]

    public SpawnData(int id, int min, int max, int rate, int mR, int fR, int cRate, int rRate, int exp, EncounterMethod method) {
        this.pokemonId = id; this.minLevel = min; this.maxLevel = max; this.spawnRate = rate;
        this.mRate = mR; this.fRate = fR; this.catchRate = cRate;
        this.runAwayRate = rRate; this.expGain = exp;
        this.method = method; // [THÊM MỚI]
    }
}