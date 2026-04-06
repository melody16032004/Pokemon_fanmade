package Battle.AttackLogic;

import Battle.BattleManager;
import Battle.BattleState;
import Pokemon.Pokemon;
import Pokemon.StatusCondition;
import Pokemon.PokemonType;
import Pokemon.Move;
import utils.GameUtils;

public class AttackUtils {
    public static boolean isImmuneToStatus(Pokemon p, StatusCondition status) {
        PokemonType type1 = p.base.type1;
        PokemonType type2 = p.base.type2;

        if (status == StatusCondition.BURN) {
            return type1 == PokemonType.FIRE || type2 == PokemonType.FIRE;
        }
        if (status == StatusCondition.FREEZE) {
            return type1 == PokemonType.ICE || type2 == PokemonType.ICE;
        }
        if (status == StatusCondition.PARALYZE) {
            return type1 == PokemonType.ELECTRIC || type2 == PokemonType.ELECTRIC;
        }
        if (status == StatusCondition.POISON || status == StatusCondition.BADLY_POISONED) {
            return type1 == PokemonType.POISON || type2 == PokemonType.POISON ||
                    type1 == PokemonType.STEEL || type2 == PokemonType.STEEL;
        }
        return false;
    }

    public static boolean isGrassType(Pokemon p) {
        return p.base.type1 == PokemonType.GRASS || p.base.type2 == PokemonType.GRASS;
    }

    public static boolean isAnyTrapExisted(BattleManager bm){
        return bm.playerSpikes > 0 || bm.playerToxicSpikes > 0 || bm.playerStealthRock ||
                bm.enemySpikes > 0 || bm.enemyToxicSpikes > 0 || bm.enemyStealthRock;
    }

    public static void setupAnimation(BattleManager bm, int originalId, Move finalMove, boolean isPlayerAttacking){        // Nếu ID gốc là chiêu copy (119, 382, 383) VÀ đã copy thành công 1 chiêu khác
        if (originalId != finalMove.id && (originalId == 119 || originalId == 382 || originalId == 383 || originalId == 118)) {
            bm.activeMoveId = originalId;       // Chiếu Tấm Gương (119) trước
            bm.queuedAnimId = finalMove.id;     // Cất chiêu Lửa/Nước (bị copy) vào hàng đợi
        } else {
            // Đánh bình thường
            bm.activeMoveId = finalMove.id;
            bm.queuedAnimId = -1; // Rỗng kho
        }

        bm.isPlayingMoveAnim = true;
        bm.moveAnimFrame = 0;
        bm.moveAnimCounter = 0;
        bm.isPlayerAttackingAnim = isPlayerAttacking;
    }

    static void triggerAnimationAndEnd(BattleManager bm, Move move, boolean isPlayerAttacking) {
        bm.setDialog(GameUtils.getLog());
        bm.battleState = isPlayerAttacking ? BattleState.PLAYER_ATTACKING : BattleState.ENEMY_ATTACKING;
        bm.activeMoveId = move.id; bm.isPlayingMoveAnim = true;
        bm.moveAnimFrame = 0; bm.moveAnimCounter = 0; bm.isPlayerAttackingAnim = isPlayerAttacking;
    }
}