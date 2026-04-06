package Pokemon;

import java.util.Random;

public enum Nature {
    // Tên Tính Cách | Atk | Def | SpA | SpD | Spd
    HARDY(1.0, 1.0, 1.0, 1.0, 1.0),
    LONELY(1.1, 0.9, 1.0, 1.0, 1.0),
    BRAVE(1.1, 1.0, 1.0, 1.0, 0.9),
    ADAMANT(1.1, 1.0, 0.9, 1.0, 1.0),
    NAUGHTY(1.1, 1.0, 1.0, 0.9, 1.0),

    BOLD(0.9, 1.1, 1.0, 1.0, 1.0),
    DOCILE(1.0, 1.0, 1.0, 1.0, 1.0),
    RELAXED(1.0, 1.1, 1.0, 1.0, 0.9),
    IMPISH(1.0, 1.1, 0.9, 1.0, 1.0),
    LAX(1.0, 1.1, 1.0, 0.9, 1.0),

    TIMID(0.9, 1.0, 1.0, 1.0, 1.1),
    HASTY(1.0, 0.9, 1.0, 1.0, 1.1),
    SERIOUS(1.0, 1.0, 1.0, 1.0, 1.0),
    JOLLY(1.0, 1.0, 0.9, 1.0, 1.1),
    NAIVE(1.0, 1.0, 1.0, 0.9, 1.1),

    MODEST(0.9, 1.0, 1.1, 1.0, 1.0),
    MILD(1.0, 0.9, 1.1, 1.0, 1.0),
    QUIET(1.0, 1.0, 1.1, 1.0, 0.9),
    BASHFUL(1.0, 1.0, 1.0, 1.0, 1.0),
    RASH(1.0, 1.0, 1.1, 0.9, 1.0),

    CALM(0.9, 1.0, 1.0, 1.1, 1.0),
    GENTLE(1.0, 0.9, 1.0, 1.1, 1.0),
    SASSY(1.0, 1.0, 1.0, 1.1, 0.9),
    CAREFUL(1.0, 1.0, 0.9, 1.1, 1.0),
    QUIRKY(1.0, 1.0, 1.0, 1.0, 1.0);

    public final double atkMult, defMult, spAMult, spDMult, spdMult;

    Nature(double atk, double def, double spa, double spd, double spe) {
        this.atkMult = atk;
        this.defMult = def;
        this.spAMult = spa;
        this.spDMult = spd;
        this.spdMult = spe;
    }

    // Hàm viết hoa chữ cái đầu cho đẹp (VD: ADAMANT -> Adamant)
    public String getDisplayName() {
        String name = this.name();
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
    }

    // Hàm quay Gacha tính cách lúc đẻ trứng / gặp wild pokemon
    public static Nature getRandomNature() {
        Nature[] natures = values();
        return natures[new Random().nextInt(natures.length)];
    }
}