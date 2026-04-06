package Battle;

import Pokemon.Move;
import Pokemon.Pokemon;
import Pokemon.MoveCategory;
import Pokemon.TypeChart;
import Pokemon.StatusCondition;
import Pokemon.PokemonType;
import Pokemon.AbilityRegistry;

public class DamageCalculator {

    // Object chứa thông tin trả về sau khi tính toán (để hiện Text thoại)
    public static class DamageResult {
        public int damage;
        public boolean isCritical;
        public double effectivenessMultiplier;
    }

    // ========================================================
    // HÀM TÍNH HỆ SỐ TỪ STAT STAGE (-6 ĐẾN +6)
    // ========================================================
    private static double getStatMultiplier(int stage) {
        if (stage > 0) {
            return (2.0 + stage) / 2.0; // VD: +1 -> 3/2 = 1.5x
        } else if (stage < 0) {
            return 2.0 / (2.0 + Math.abs(stage)); // VD: -1 -> 2/3 = ~0.66x
        }
        return 1.0; // Stage = 0 thì nhân 1 (bình thường)
    }

    public static DamageResult calculateDamage(Pokemon attacker, Pokemon defender, Move move, Weather weather) {
        DamageResult result = new DamageResult();

        // ========================================================
        // 1. [ĐƯA LÊN TRÊN CÙNG] XỬ LÝ CHIÊU GÂY SÁT THƯƠNG CỐ ĐỊNH / NGOẠI LỆ
        // Bắt buộc đặt ở đây vì các chiêu này trong CSV có Power = 0
        // ID: 49(SonicBoom), 69(SeismicToss), 82(DragonRage), 101(NightShade), 149(Psywave), 162(SuperFang), 283(Endeavor)
        // ========================================================
        if (move.id == 49 || move.id == 69 || move.id == 82 || move.id == 101 || move.id == 149 || move.id == 162 || move.id == 283) {

            double type1Mult = TypeChart.getMultiplier(move.type, defender.base.type1);
            double type2Mult = TypeChart.getMultiplier(move.type, defender.base.type2);
            result.effectivenessMultiplier = type1Mult * type2Mult;

            // Nếu bị miễn nhiễm (Immune) -> 0 sát thương (VD: Night Shade đánh vào hệ Normal)
            if (result.effectivenessMultiplier == 0) {
                result.damage = 0;
            } else {
                // Phân loại sát thương theo từng chiêu
                if (move.id == 82) { // Dragon Rage
                    result.damage = 40;
                }
                else if (move.id == 49) { // Sonic Boom
                    result.damage = 20;
                }
                else if (move.id == 69 || move.id == 101) { // Seismic Toss, Night Shade
                    result.damage = attacker.level; // Sát thương = Level
                }
                else if (move.id == 149) { // Psywave (Sát thương ngẫu nhiên 0.5x -> 1.5x Level)
                    int minDmg = Math.max(1, attacker.level / 2);
                    int maxDmg = (int)(attacker.level * 1.5);
                    result.damage = new java.util.Random().nextInt((maxDmg - minDmg) + 1) + minDmg;
                }
                else if (move.id == 162) { // Super Fang (Cắt nửa bình máu hiện tại)
                    result.damage = Math.max(1, defender.currentHp / 2);
                }
                else if (move.id == 283) { // Endeavor (Ép máu)
                    if (defender.currentHp > attacker.currentHp) {
                        result.damage = defender.currentHp - attacker.currentHp;
                    } else {
                        result.damage = 0; // Xịt nếu máu mình đã cao hơn hoặc bằng địch
                    }
                }

                // Tắt thông báo khắc hệ (vì sát thương chuẩn không quan tâm hệ số x2 hay x0.5)
                result.effectivenessMultiplier = 1.0;
            }

            result.isCritical = false; // Các chiêu này không bao giờ chí mạng
            return result; // Ngắt hàm luôn!
        }

        /// (Sau này thêm Sonic Boom - ID 101 hay Seismic Toss - ID 69 thì sếp cứ ném hết vào khu vực này nhé)

        // ========================================================
        // 2. CHỐT CHẶN CÁC CHIÊU KHÔNG GÂY SÁT THƯƠNG
        // (Lúc này đã an toàn vì Dragon Rage đã được lọc ở trên rồi)
        // ========================================================
        if (move.category == MoveCategory.STATUS || move.power == 0) {
            result.damage = 0;
            result.effectivenessMultiplier = 1.0;
            return result;
        }

        // ========================================================
        // 1. GỌI HÀM ROLL CHÍ MẠNG (TÍCH HỢP NỘI TẠI KARATE CHOP + FOCUS ENERGY)
        // ========================================================
        result.isCritical = rollCriticalHit(attacker, move);

        // ========================================================
        // 2. ÁP DỤNG STAT STAGE VÀO CHỈ SỐ THỰC TẾ
        // ========================================================
        int attackStat;
        int defenseStat;

        // CHECK ĐẶC TÍNH UNAWARE (BỎ QUA CHỈ SỐ ĐỊCH)
        int atkAbIdUnaware = (attacker.ability != null) ? attacker.ability.id : -1;
        int defAbIdUnaware = (defender.ability != null) ? defender.ability.id : -1;
        boolean attackerUnaware = AbilityRegistry.getLogic(atkAbIdUnaware).onIgnoreOpponentStatStages(attacker);
        boolean defenderUnaware = AbilityRegistry.getLogic(defAbIdUnaware).onIgnoreOpponentStatStages(defender);

        if (move.category == MoveCategory.SPECIAL) {
            // Lấy chỉ số gốc nhân với hệ số Stage
            double atkMult = defenderUnaware ? 1.0 : getStatMultiplier(attacker.spAStage);
            double defMult = attackerUnaware ? 1.0 : getStatMultiplier(defender.spDStage);

            // Chí mạng: Xuyên phá giáp (Nếu địch buff giáp thì bỏ qua)
            if (result.isCritical && defMult > 1.0) defMult = 1.0;
            // Chí mạng: Không bị yếu đi (Nếu mình bị debuff công thì bỏ qua)
            if (result.isCritical && atkMult < 1.0) atkMult = 1.0;

            attackStat = (int) (attacker.statSpAtk * atkMult);
            defenseStat = (int) (defender.statSpDef * defMult);

            // [THÊM MỚI] BÃO CÁT (SANDSTORM): Tăng 50% Sp.Def cho Pokemon hệ Đá (Rock)
            if (weather == Weather.SANDSTORM && (defender.base.type1 == PokemonType.ROCK || defender.base.type2 == PokemonType.ROCK)) {
                defenseStat = (int) (defenseStat * 1.5);
            }

        }
        else { // PHYSICAL
            double atkMult = defenderUnaware ? 1.0 : getStatMultiplier(attacker.atkStage);
            double defMult = attackerUnaware ? 1.0 : getStatMultiplier(defender.defStage);

            if (result.isCritical && defMult > 1.0) defMult = 1.0;
            if (result.isCritical && atkMult < 1.0) atkMult = 1.0;

            attackStat = (int) (attacker.statAtk * atkMult);
            defenseStat = (int) (defender.statDef * defMult);

            if (move.id == 153) {
                defenseStat = Math.max(1, defenseStat / 2);
            }
        }

        // Đảm bảo chỉ số sau khi nhân hệ số không bị tụt xuống 0 (Tối thiểu là 1)
        attackStat = Math.max(1, attackStat);
        defenseStat = Math.max(1, defenseStat);

        // ========================================================
        // [CÔNG NGHỆ LÕI] ĐÁNH TRÁO HỆ CHO HIDDEN POWER (ID 237)
        // ========================================================
        PokemonType actualMoveType = move.type;

        // Nếu dùng chiêu Hidden Power (ID 237), lấy hệ ẩn của con Pokémon đó ra xài!
        if (move.id == 237 && attacker.hiddenPowerType != null) {
            actualMoveType = attacker.hiddenPowerType;
        }

        // 3. Tính sát thương cơ bản (Base Damage)
        double step1 = (2.0 * attacker.level) / 5.0 + 2.0;
        double step2 = step1 * move.power * ((double) attackStat / defenseStat);
        double baseDamage = (step2 / 50.0) + 2.0;

        // ========================================================
        // X2 SÁT THƯƠNG KHI ĐỊCH ĐANG GỒNG CHIÊU ẨN MÌNH
        // ========================================================
        // Kiểm tra cờ isCharging và lastUsedMove để biết địch đang làm gì
        if (defender.isCharging && defender.lastUsedMove != null) {

            // 1. Đang độn thổ (Dig - ID 91) bị Earthquake (89) hoặc Magnitude (248) nện x2
            if (defender.lastUsedMove.id == 91 && (move.id == 89 || move.id == 248)) {
                baseDamage *= 2.0;
            }
            // 2. Đang bay (Fly - ID 19) bị Thunder (87), Gust (16) hoặc Twister (239) giật x2
            else if (defender.lastUsedMove.id == 19 && (move.id == 87 || move.id == 16 || move.id == 239)) {
                baseDamage *= 2.0;
            }
        }

        // ========================================================
        // 4. Tính hệ số STAB (Dùng hệ đã được đánh tráo)
        // ========================================================
        double stab = 1.0;
        if (actualMoveType == attacker.base.type1 || actualMoveType == attacker.base.type2) {
            stab = 1.5;

            // [THÊM MỚI] Nếu attacker có Đặc tính Adaptability (Thích ứng - ID 1), STAB tăng lên 2.0
            int atkAbId = (attacker.ability != null) ? attacker.ability.id : -1;
            if (atkAbId == 1) {
                stab = 2.0;
            }
        }

        // ========================================================
        // 5. Tính Khắc hệ (Type Effectiveness - Dùng hệ đã được đánh tráo)
        // ========================================================
        double type1Mult = TypeChart.getMultiplier(actualMoveType, defender.base.type1);
        double type2Mult = TypeChart.getMultiplier(actualMoveType, defender.base.type2);
        result.effectivenessMultiplier = type1Mult * type2Mult;

        if (result.effectivenessMultiplier == 0) {
            result.damage = 0; // Miễn nhiễm
            return result;
        }

        // ========================================================
        // 6. Tính hệ số nhân bạo kích (Gen 6 trở đi là 1.5x)
        // ========================================================
        double critical = result.isCritical ? 1.5 : 1.0;

        // 7. Yếu tố Ngẫu nhiên (Random Modifier từ 0.85 đến 1.00)
        double randomFactor = 0.85 + (Math.random() * 0.15);

        // ========================================================
        // 8. HIỆU ỨNG THỜI TIẾT (NẮNG & MƯA - Dùng hệ đã được đánh tráo)
        // ========================================================
        double weatherModifier = 1.0;
        if (weather == Weather.SUN) {
            if (actualMoveType == PokemonType.FIRE) weatherModifier = 1.5;
            else if (actualMoveType == PokemonType.WATER) weatherModifier = 0.5;
        }
        else if (weather == Weather.RAIN) {
            if (actualMoveType == PokemonType.WATER) weatherModifier = 1.5;
            else if (actualMoveType == PokemonType.FIRE) weatherModifier = 0.5;
        }

        // ========================================================
        // 9. HIỆU ỨNG BURN (BỎNG) GIẢM 50% SÁT THƯƠNG VẬT LÝ
        // ========================================================
        double burnModifier = 1.0;
        if (attacker.status == StatusCondition.BURN && move.category == MoveCategory.PHYSICAL) {
            burnModifier = 0.5;

            // [THÊM MỚI] Guts (Bền bỉ - ID 90) bỏ qua giảm sát thương từ Bỏng
            int atkAbId = (attacker.ability != null) ? attacker.ability.id : -1;
            if (atkAbId == 90) {
                burnModifier = 1.0;
            }
        }

        // ========================================================
        // HIỆU ỨNG MÀN CHẮN & ABILITY INFILTRATOR (XUYÊN GIÁP)
        // ========================================================
        double screenModifier = 1.0;
        int atkAbId2 = (attacker.ability != null) ? attacker.ability.id : -1;
        boolean ignoresScreens = AbilityRegistry.getLogic(atkAbId2).onIgnoresScreens(attacker);

        // Nếu KHÔNG có đặc tính Infiltrator (Xuyên màn chắn) -> Bị cản sát thương
        if (!ignoresScreens) {
            if (defender.hasAuroraVeil) {
                screenModifier = 0.5; // Aurora Veil cản cả Vật lý lẫn Phép
            } else if (defender.hasReflect && move.category == MoveCategory.PHYSICAL) {
                screenModifier = 0.5; // Reflect cản Vật lý
            } else if (defender.hasLightScreen && move.category == MoveCategory.SPECIAL) {
                screenModifier = 0.5; // Light Screen cản Phép
            }
        }

        // --- GOM LẠI THÀNH TOTAL MODIFIER ---
        double finalModifier = stab
                * result.effectivenessMultiplier
                * critical
                * randomFactor
                * burnModifier
                * weatherModifier
                * screenModifier;

        int finalDamage = (int) (baseDamage * finalModifier);

        // Cú chốt cuối cùng: Cập nhật biến damage trả về (Tối thiểu 1 máu trừ khi Immune)
        result.damage = Math.max(1, finalDamage);

        return result;
    }

    // =================================================================
    // HÀM QUAY XỔ SỐ CHÍ MẠNG (TÍCH HỢP NỘI TẠI KARATE CHOP)
    // =================================================================
    private static boolean rollCriticalHit(Pokemon attacker, Move move) {
        // ==========================================
        // TÍNH TOÁN TỈ LỆ CHÍ MẠNG (CRITICAL HIT)
        // ==========================================
        int critStage = 0;

        // 1. Nếu chiêu thức có cờ "Tỉ lệ chí mạng cao" (như Karate Chop, Slash...) -> Tăng 1 bậc!
        if (move.hasHighCritRatio) {
            critStage += 1;
        }
        // 2. Nếu đã gồng Focus Energy
        if (attacker.hasFocusEnergy) {
            critStage += 2;
        }

        // (Sau này sếp làm item như Scope Lens hay buff Focus Energy thì cộng thêm critStage ở đây)

        int chance = switch (critStage) {
            case 0 -> 24; // Gen 7+: Mặc định 1/24 (~4.17%)
            case 1 -> 8;  // Bậc 1: 1/8 (12.5%)
            case 2 -> 2;  // Bậc 2: 1/2 (50%)
            default -> 1; // Bậc 3 trở lên: 1/1 (100% Chí mạng)
        };

        int roll = new java.util.Random().nextInt(chance);
        return roll == 0; // Trúng số 0 là Nổ Chí Mạng!
    }
}