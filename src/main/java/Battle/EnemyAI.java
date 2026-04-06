package Battle;

import Pokemon.Move;
import Pokemon.Pokemon;
import Pokemon.PokemonType;
import Pokemon.StatusCondition;
import Pokemon.TypeChart;
import Pokemon.MoveCategory;
import Pokemon.MoveRegistry;
import utils.GameUtils;

import java.util.ArrayList;
import java.util.List;

public class EnemyAI {

    public static Move getBestMove(BattleManager bm, Pokemon attacker, Pokemon defender) {
        if (attacker.isLockedInMove && attacker.lockedMove != null) return attacker.lockedMove;
        if (attacker.isCharging && attacker.lastUsedMove != null) return attacker.lastUsedMove;

        if (attacker.encoreTurns > 0 && attacker.encoredMove != null) {
            for (int i = 0; i < 4; i++) {
                if (attacker.moves[i] == attacker.encoredMove && attacker.currentPP[i] > 0) return attacker.encoredMove;
            }
            attacker.encoreTurns = 0; attacker.encoredMove = null;
        }

        List<Move> validMoves = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            Move m = attacker.moves[i];
            if (m != null && attacker.currentPP[i] > 0 && m != attacker.disabledMove) validMoves.add(m);
        }

        if (validMoves.isEmpty()) return MoveRegistry.getMove(165);

        Move bestMove = validMoves.getFirst();
        int highestScore = -9999;

        for (Move move : validMoves) {
            int score = evaluateMove(bm, attacker, defender, move);
            if (score > highestScore || (score == highestScore && GameUtils.randomBoolean())) {
                highestScore = score;
                bestMove = move;
            }
        }
        return bestMove;
    }

    private static int evaluateMove(BattleManager bm, Pokemon attacker, Pokemon defender, Move move) {
        int score = 0;
        int estimatedDamage = 0;
        boolean canKill = false;
        double eff = 1.0;

        // =======================================================
        // [ANTI-SPAM]: CHỐNG XÀI LẠI 1 CHIÊU LIÊN TỤC
        // =======================================================
        if (attacker.lastUsedMove == move) {
            if (move.category == MoveCategory.STATUS) score -= 50; // Phạt cực nặng nếu xài chiêu Buff 2 lần liên tiếp
            else score -= 10; // Phạt nhẹ đòn đánh để AI biết đổi chiêu cho phong phú
        }

        // =======================================================
        // 0. ƯỚC TÍNH SÁT THƯƠNG CƠ BẢN VÀ KHẢ NĂNG KẾT LIỄU
        // =======================================================
        if (move.category != MoveCategory.STATUS) {
            estimatedDamage = move.power;
            if (move.type == attacker.base.type1 || move.type == attacker.base.type2) estimatedDamage *= 1.5; // STAB

            eff = TypeChart.getMultiplier(move.type, defender.base.type1);
            if (defender.base.type2 != null && defender.base.type2 != PokemonType.NONE) {
                eff *= TypeChart.getMultiplier(move.type, defender.base.type2);
            }

            if (eff == 0.0) return -1000;
            estimatedDamage *= eff;

            // [COMBO KHÁT MÁU]: Thấy giáp sếp bị rách -> Tăng cảm giác thèm đấm
            if (move.category == MoveCategory.PHYSICAL && defender.defStage < 0) {
                estimatedDamage += Math.abs(defender.defStage) * 20; // Giáp càng âm, đấm vật lý điểm càng cao!
            }
            if (move.category == MoveCategory.SPECIAL && defender.spDStage < 0) {
                estimatedDamage += Math.abs(defender.spDStage) * 20;
            }

            // [CHỐNG HỤT]: Địch đang buff né -> Né xài chiêu hụt
            int accDiff = attacker.accStage - defender.evaStage;
            if (accDiff < 0 && move.accuracy > 0 && move.accuracy <= 100) {
                // Giảm giá trị đòn đánh đi tương ứng với tỉ lệ hụt
                estimatedDamage = (int)(estimatedDamage * (1.0 - Math.min(0.5, Math.abs(accDiff) * 0.15)));
            }

            if (estimatedDamage >= defender.currentHp || defender.currentHp < defender.maxHp / 5) {
                canKill = true;
            }
        }

        // =======================================================
        // PHÂN TÍCH TÌNH HUỐNG HIỆN TẠI
        // =======================================================
        boolean isEnemyCharging = defender.isCharging && defender.lastUsedMove != null;
        boolean isEnemyInaccessible = false;
        if (isEnemyCharging) {
            int chargeId = defender.lastUsedMove.id;
            if (chargeId == 19 || chargeId == 91 || chargeId == 291 || chargeId == 340 || chargeId == 467 || chargeId == 566) {
                isEnemyInaccessible = true;
            }
        }
        boolean isMyHpLow = attacker.currentHp <= attacker.maxHp / 3;
        boolean amIFaster = (attacker.statSpd > defender.statSpd);

        // =======================================================
        // TÌNH HUỐNG 1: ĐỊCH GỒNG + TÀNG HÌNH (FLY, DIG...)
        // =======================================================
        if (isEnemyInaccessible) {
            if (move.category != MoveCategory.STATUS || isEnemyDebuffMove(move.id) || isStatusAilmentMove(move.id)) return -1000;

            if (isProtectMove(move.id)) return 800;
            if (isSelfBuffMove(move.id) && !isStatMaxed(attacker, move.id)) return 600;
            if (!amIFaster && isInaccessibleChargeMove(move.id)) return 500;
            return 0;
        }

        // =======================================================
        // TÌNH HUỐNG 2: ĐỊCH GỒNG TRÊN SÂN (SOLAR BEAM...)
        // =======================================================
        if (isEnemyCharging && !isEnemyInaccessible) {
            if (canKill && move.category != MoveCategory.STATUS) return 2000 + estimatedDamage;

            if (move.category == MoveCategory.STATUS) {
                if (isProtectMove(move.id)) return 900;
                if (isEnemyAtkDebuffMove(move.id) && !isStatMin(defender, move.id)) return 800;
                if (isEvasionOrAccMove(move.id) && !isStatMaxed(attacker, move.id) && !isStatMin(defender, move.id)) return 700;
                if (isStatusAilmentMove(move.id) && defender.status == StatusCondition.NONE) return 600;
                if (isHealingMove(move.id) && attacker.currentHp < attacker.maxHp) return 500;
                if (isSelfDefenseBuffMove(move.id) && !isStatMaxed(attacker, move.id)) return 400;
            }

            if (move.category != MoveCategory.STATUS) return estimatedDamage;
        }

        // =======================================================
        // TÌNH HUỐNG 3: MÁU AI THẤP (SINH TỒN)
        // =======================================================
        if (isMyHpLow) {
            if (canKill && move.category != MoveCategory.STATUS && amIFaster) return 2000 + estimatedDamage;
            if (move.priority > 0 && defender.currentHp <= 50) return 1500;

            if (move.category == MoveCategory.STATUS) {
                if (isHealingMove(move.id)) return 1000;
                if (isProtectMove(move.id) && attacker.protectTurns == 0) return 800;
                if (isEvasionOrAccMove(move.id) && !isStatMaxed(attacker, move.id)) return 600;
                if (isEnemyAtkDebuffMove(move.id) && !isStatMin(defender, move.id)) return 500;
                if (isStatusAilmentMove(move.id) && defender.status == StatusCondition.NONE) return 400;
            }

            if (move.category != MoveCategory.STATUS) return estimatedDamage;
        }

        // =======================================================
        // TÌNH HUỐNG 4: COMBAT BÌNH THƯỜNG
        // =======================================================
        if (move.category != MoveCategory.STATUS) {
            score += estimatedDamage;
            if (canKill) score += 1000;
            if (move.priority > 0 && defender.currentHp <= 40 && !amIFaster) score += 300;
        } else {
            // [THÔNG MINH HƠN TẠI ĐÂY]: LỢI TỨC GIẢM DẦN CHO BUFF/DEBUFF
            if (isHealingMove(move.id)) {
                float hpPercent = (float) attacker.currentHp / attacker.maxHp;
                if (hpPercent >= 0.7f) return -1000;
                score += 150;
            }
            if (isStatusAilmentMove(move.id)) {
                if (defender.status != StatusCondition.NONE) return -500;
                if (move.id == 92 && (defender.base.type1 == PokemonType.POISON || defender.base.type1 == PokemonType.STEEL)) return -1000;
                if (move.id == 261 && (defender.base.type1 == PokemonType.FIRE || defender.base.type2 == PokemonType.FIRE)) return -1000;
                score += 80;
            }
            if (isSelfBuffMove(move.id)) {
                if (isStatMaxed(attacker, move.id)) return -1000;
                int currentStage = getRelevantStatStage(attacker, move.id);
                // Buff lần 1: +70đ, Lần 2: +40đ, Lần 3: +10đ... Sẽ hiếm khi buff quá 2 lần!
                if (currentStage > 0) score += Math.max(0, 70 - (currentStage * 30));
                else score += 70;
            }
            if (isEnemyDebuffMove(move.id)) {
                if (isStatMin(defender, move.id)) return -1000;
                int currentStage = getRelevantStatStage(defender, move.id);
                // Debuff lần 1: +60đ, Lần 2: +30đ, Lần 3: 0đ... Tự động dẹp trò Spam Vẫy Đuôi!
                if (currentStage < 0) score += Math.max(0, 60 - (Math.abs(currentStage) * 30));
                else score += 60;
            }
            if (isProtectMove(move.id)) {
                if (attacker.protectTurns > 0) return -500;
                score += 30;
            }
            if (move.id == 240 || move.id == 241 || move.id == 201 || move.id == 258) {
                if (bm.weather != Weather.NONE) return -100;
                score += 50;
            }
        }

        return score;
    }

    // =======================================================
    // 3. LOGIC TỰ ĐỘNG ĐỔI POKEMON
    // =======================================================
    public static Pokemon getBestSwitchCandidate(BattleManager bm, Pokemon currentEnemy, Pokemon playerPokemon) {
        if (!bm.isTrainerBattle || currentEnemy.isLockedInMove || currentEnemy.isCharging || currentEnemy.isTrapped) return null;
        if (!isShouldSwitch(currentEnemy, playerPokemon)) return null;

        Pokemon bestSwitch = null;
        double bestDefenseScore = 999.0;

        for (Pokemon p : bm.enemyTrainer.party) {
            // [ĐÃ SỬA]: Tuyệt đối KHÔNG đổi sang một con đang ngắc ngoải (Máu phải lớn hơn 1/3)
            // Nếu lôi con máu đỏ ra đỡ đòn thì nó chết ngay lập tức, tốn 1 turn vô ích!
            if (p != null && p.currentHp > (p.maxHp / 3) && p != currentEnemy) {
                double incomingDamageFactor = 1.0;
                incomingDamageFactor *= TypeChart.getMultiplier(playerPokemon.base.type1, p.base.type1);
                if (p.base.type2 != PokemonType.NONE) incomingDamageFactor *= TypeChart.getMultiplier(playerPokemon.base.type1, p.base.type2);

                if (incomingDamageFactor < bestDefenseScore && incomingDamageFactor <= 1.0) {
                    bestDefenseScore = incomingDamageFactor;
                    bestSwitch = p;
                }
            }
        }
        return bestSwitch;
    }

    private static boolean isShouldSwitch(Pokemon currentEnemy, Pokemon playerPokemon) {
        double threatLevel = 1.0;
        if (playerPokemon.base.type1 != null) {
            threatLevel *= TypeChart.getMultiplier(playerPokemon.base.type1, currentEnemy.base.type1);
            if (currentEnemy.base.type2 != PokemonType.NONE) threatLevel *= TypeChart.getMultiplier(playerPokemon.base.type1, currentEnemy.base.type2);
        }

        // [ĐÃ SỬA CHUẨN COMPETITIVE]:
        // 1. CHỈ rút lui khi bị khắc hệ quá nặng (Sát thương x2 hoặc x4)
        // 2. BỎ LUÔN cái logic "Máu dưới 1/4 thì bỏ chạy". Sắp chết thì đứng lại tử chiến luôn!
        return (threatLevel >= 2.0);
    }

    // =======================================================
    // 4. CÁC HÀM HỖ TRỢ KIỂM TRA THÔNG TIN CHIÊU THỨC
    // =======================================================

    private static boolean isSelfBuffMove(int id) {
        return id == 14 || id == 96 || id == 349 || id == 106 || id == 110 || id == 111 || id == 112 || id == 334 || id == 97 || id == 116 || id == 104 || id == 107;
    }

    private static boolean isSelfDefenseBuffMove(int id) {
        return id == 106 || id == 110 || id == 111 || id == 112 || id == 334;
    }

    private static boolean isEnemyDebuffMove(int id) {
        return id == 43 || id == 45 || id == 39 || id == 28 || id == 108 || id == 103 || id == 297;
    }

    private static boolean isEnemyAtkDebuffMove(int id) {
        return id == 45 || id == 297;
    }

    private static boolean isEvasionOrAccMove(int id) {
        return id == 104 || id == 107 || id == 28 || id == 108;
    }

    private static boolean isStatusAilmentMove(int id) {
        return id == 92 || id == 73 || id == 79 || id == 78 || id == 77 || id == 109 || id == 137 || id == 47 || id == 95 || id == 48 || id == 261;
    }

    private static boolean isHealingMove(int id) {
        return id == 105 || id == 355 || id == 235 || id == 236 || id == 234 || id == 256;
    }

    private static boolean isProtectMove(int id) {
        return id == 182 || id == 197;
    }

    private static boolean isInaccessibleChargeMove(int id) {
        return id == 19 || id == 91 || id == 291 || id == 340 || id == 467 || id == 566;
    }

    private static boolean isStatMaxed(Pokemon p, int moveId) {
        if (moveId == 14 || moveId == 96 || moveId == 349) return p.atkStage >= 6;
        if (moveId == 106 || moveId == 110 || moveId == 111 || moveId == 112 || moveId == 334) return p.defStage >= 6;
        if (moveId == 97) return p.spdStage >= 6;
        if (moveId == 104 || moveId == 107) return p.evaStage >= 6;
        if (moveId == 116) return p.hasFocusEnergy;
        return false;
    }

    private static boolean isStatMin(Pokemon p, int moveId) {
        if (moveId == 45 || moveId == 297) return p.atkStage <= -6;
        if (moveId == 43 || moveId == 39 || moveId == 103) return p.defStage <= -6;
        if (moveId == 28 || moveId == 108) return p.accStage <= -6;
        return false;
    }

    // [THÊM MỚI] Lấy ra đúng chỉ số mà chiêu đó đang muốn buff/debuff
    private static int getRelevantStatStage(Pokemon p, int moveId) {
        if (moveId == 14 || moveId == 96 || moveId == 349) return p.atkStage;
        if (moveId == 106 || moveId == 110 || moveId == 111 || moveId == 112 || moveId == 334) return p.defStage;
        if (moveId == 97) return p.spdStage;
        if (moveId == 104 || moveId == 107) return p.evaStage;
        if (moveId == 45 || moveId == 297) return p.atkStage;
        if (moveId == 43 || moveId == 39 || moveId == 103) return p.defStage;
        if (moveId == 28 || moveId == 108) return p.accStage;
        return 0;
    }
}