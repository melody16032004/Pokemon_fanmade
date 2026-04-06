package Pokemon;

public class TypeChart {

    // Trả về hệ số nhân: 2.0 (Siêu hiệu quả), 0.5 (Kháng), 0.0 (Miễn nhiễm), 1.0 (Bình thường)
    public static double getMultiplier(PokemonType attackType, PokemonType defendType) {
        if (attackType == null || defendType == null) return 1.0;

        switch (attackType) {
            case NORMAL:
                if (defendType == PokemonType.ROCK || defendType == PokemonType.STEEL) return 0.5;
                if (defendType == PokemonType.GHOST) return 0.0;
                break;

            case FIRE:
                if (defendType == PokemonType.FIRE || defendType == PokemonType.WATER || defendType == PokemonType.ROCK || defendType == PokemonType.DRAGON) return 0.5;
                if (defendType == PokemonType.GRASS || defendType == PokemonType.BUG || defendType == PokemonType.ICE || defendType == PokemonType.STEEL) return 2.0;
                break;

            case WATER:
                if (defendType == PokemonType.WATER || defendType == PokemonType.GRASS || defendType == PokemonType.DRAGON) return 0.5;
                if (defendType == PokemonType.FIRE || defendType == PokemonType.GROUND || defendType == PokemonType.ROCK) return 2.0;
                break;

            case ELECTRIC:
                if (defendType == PokemonType.ELECTRIC || defendType == PokemonType.GRASS || defendType == PokemonType.DRAGON) return 0.5;
                if (defendType == PokemonType.WATER || defendType == PokemonType.FLYING) return 2.0;
                if (defendType == PokemonType.GROUND) return 0.0;
                break;

            case GRASS:
                if (defendType == PokemonType.FIRE || defendType == PokemonType.GRASS || defendType == PokemonType.POISON || defendType == PokemonType.FLYING || defendType == PokemonType.BUG || defendType == PokemonType.DRAGON || defendType == PokemonType.STEEL) return 0.5;
                if (defendType == PokemonType.WATER || defendType == PokemonType.GROUND || defendType == PokemonType.ROCK) return 2.0;
                break;

            case ICE:
                if (defendType == PokemonType.FIRE || defendType == PokemonType.WATER || defendType == PokemonType.ICE || defendType == PokemonType.STEEL) return 0.5;
                if (defendType == PokemonType.GRASS || defendType == PokemonType.GROUND || defendType == PokemonType.FLYING || defendType == PokemonType.DRAGON) return 2.0;
                break;

            case FIGHTING:
                if (defendType == PokemonType.POISON || defendType == PokemonType.FLYING || defendType == PokemonType.PSYCHIC || defendType == PokemonType.BUG || defendType == PokemonType.FAIRY) return 0.5;
                if (defendType == PokemonType.NORMAL || defendType == PokemonType.ICE || defendType == PokemonType.ROCK || defendType == PokemonType.DARK || defendType == PokemonType.STEEL) return 2.0;
                if (defendType == PokemonType.GHOST) return 0.0;
                break;

            case POISON:
                if (defendType == PokemonType.POISON || defendType == PokemonType.GROUND || defendType == PokemonType.ROCK || defendType == PokemonType.GHOST) return 0.5;
                if (defendType == PokemonType.GRASS || defendType == PokemonType.FAIRY) return 2.0;
                if (defendType == PokemonType.STEEL) return 0.0;
                break;

            case GROUND:
                if (defendType == PokemonType.GRASS || defendType == PokemonType.BUG) return 0.5;
                if (defendType == PokemonType.FIRE || defendType == PokemonType.ELECTRIC || defendType == PokemonType.POISON || defendType == PokemonType.ROCK || defendType == PokemonType.STEEL) return 2.0;
                if (defendType == PokemonType.FLYING) return 0.0;
                break;

            case FLYING:
                if (defendType == PokemonType.ELECTRIC || defendType == PokemonType.ROCK || defendType == PokemonType.STEEL) return 0.5;
                if (defendType == PokemonType.GRASS || defendType == PokemonType.FIGHTING || defendType == PokemonType.BUG) return 2.0;
                break;

            case PSYCHIC:
                if (defendType == PokemonType.PSYCHIC || defendType == PokemonType.STEEL) return 0.5;
                if (defendType == PokemonType.FIGHTING || defendType == PokemonType.POISON) return 2.0;
                if (defendType == PokemonType.DARK) return 0.0;
                break;

            case BUG:
                if (defendType == PokemonType.FIRE || defendType == PokemonType.FIGHTING || defendType == PokemonType.POISON || defendType == PokemonType.FLYING || defendType == PokemonType.GHOST || defendType == PokemonType.STEEL || defendType == PokemonType.FAIRY) return 0.5;
                if (defendType == PokemonType.GRASS || defendType == PokemonType.PSYCHIC || defendType == PokemonType.DARK) return 2.0;
                break;

            case ROCK:
                if (defendType == PokemonType.FIGHTING || defendType == PokemonType.GROUND || defendType == PokemonType.STEEL) return 0.5;
                if (defendType == PokemonType.FIRE || defendType == PokemonType.ICE || defendType == PokemonType.FLYING || defendType == PokemonType.BUG) return 2.0;
                break;

            case GHOST:
                if (defendType == PokemonType.DARK) return 0.5;
                if (defendType == PokemonType.PSYCHIC || defendType == PokemonType.GHOST) return 2.0;
                if (defendType == PokemonType.NORMAL) return 0.0;
                break;

            case DRAGON:
                if (defendType == PokemonType.STEEL) return 0.5;
                if (defendType == PokemonType.DRAGON) return 2.0;
                if (defendType == PokemonType.FAIRY) return 0.0;
                break;

            case DARK:
                if (defendType == PokemonType.FIGHTING || defendType == PokemonType.DARK || defendType == PokemonType.FAIRY) return 0.5;
                if (defendType == PokemonType.PSYCHIC || defendType == PokemonType.GHOST) return 2.0;
                break;

            case STEEL:
                if (defendType == PokemonType.FIRE || defendType == PokemonType.WATER || defendType == PokemonType.ELECTRIC || defendType == PokemonType.STEEL) return 0.5;
                if (defendType == PokemonType.ICE || defendType == PokemonType.ROCK || defendType == PokemonType.FAIRY) return 2.0;
                break;

            case FAIRY:
                if (defendType == PokemonType.FIRE || defendType == PokemonType.POISON || defendType == PokemonType.STEEL) return 0.5;
                if (defendType == PokemonType.FIGHTING || defendType == PokemonType.DRAGON || defendType == PokemonType.DARK) return 2.0;
                break;

            default:
                return 1.0;
        }
        return 1.0;
    }
}