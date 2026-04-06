package Battle.AttackLogic;

import Battle.BattleManager;
import Pokemon.Pokemon;
import Pokemon.Move;
import Pokemon.StatusCondition;
import utils.GameUtils;

public class PreAttackHandler {
    public static boolean checkBeforeAttack(BattleManager bm, Pokemon attacker, Pokemon defender, Move move, boolean isPlayerAttacking) {
        boolean canAttack = true;

        if (attacker.status == StatusCondition.SLEEP) {
            attacker.sleepTurns--;
            if (attacker.sleepTurns <= 0) {
                attacker.status = StatusCondition.NONE;
                GameUtils.appendLog("%s woke up!", attacker.base.name);
            } else {
                GameUtils.appendLog("%s is fast asleep.", attacker.base.name);
                canAttack = false;
                bm.isShowingStatusVFX = true; bm.statusAnimCounter = 0; bm.statusTarget = attacker;
            }
        }
        else if (attacker.status == StatusCondition.FREEZE) {
            if (GameUtils.chance(20)) {
                attacker.status = StatusCondition.NONE;
                GameUtils.appendLog("%s thawed out!", attacker.base.name);
            } else {
                GameUtils.appendLog("%s is frozen solid!", attacker.base.name);
                canAttack = false;
                bm.isShowingStatusVFX = true; bm.statusAnimCounter = 0; bm.statusTarget = attacker;
            }
        }
        else if (attacker.isFlinching) {
            GameUtils.appendLog("%s flinched and couldn't move!", attacker.base.name);
            canAttack = false;
        }
        else if (attacker.status == StatusCondition.PARALYZE) {
            if (GameUtils.chance(25)) {
                GameUtils.appendLog("%s is paralyzed! It can't move!", attacker.base.name);
                canAttack = false;
                bm.isShowingStatusVFX = true; bm.statusAnimCounter = 0; bm.statusTarget = attacker;
            }
        }
        else if (attacker.isConfused) {
            GameUtils.appendLog("%s is confused!", attacker.base.name);
            bm.isShowingStatusVFX = true; bm.statusAnimCounter = 0; bm.statusTarget = attacker;

            if (GameUtils.chance(35)) {
                GameUtils.appendLog("\nIt hurt itself in its confusion!");
                canAttack = false;

                double atkMult = (attacker.atkStage >= 0) ? (2.0 + attacker.atkStage) / 2.0 : 2.0 / (2.0 + Math.abs(attacker.atkStage));
                double defMult = (attacker.defStage >= 0) ? (2.0 + attacker.defStage) / 2.0 : 2.0 / (2.0 + Math.abs(attacker.defStage));
                int aStat = Math.max(1, (int)(attacker.statAtk * atkMult));
                int dStat = Math.max(1, (int)(attacker.statDef * defMult));

                double step1 = (2.0 * attacker.level) / 5.0 + 2.0;
                double step2 = step1 * 40.0 * ((double) aStat / dStat);
                double baseDmg = (step2 / 50.0) + 2.0;

                int selfDamage = Math.max(1, (int)(baseDmg * (0.85 + (GameUtils.randomDouble() * 0.15))));

                if (isPlayerAttacking) { bm.targetPlayerHp = Math.max(0, attacker.currentHp - selfDamage); bm.isPlayerHit = true; }
                else { bm.targetEnemyHp = Math.max(0, attacker.currentHp - selfDamage); bm.isEnemyHit = true; }
            }
            else if (GameUtils.chance(25)) {
                attacker.isConfused = false;
                GameUtils.appendLog("\n%s snapped out of confusion!", attacker.base.name);
            }
        }

        attacker.isFlinching = false;

        if (canAttack && attacker.isAttracted) {
            if (attacker.attractedTo != null && attacker.attractedTo == defender) {
                GameUtils.appendLog("%s is in love with %s!", attacker.base.name, defender.base.name);
                if (GameUtils.chance(50)) {
                    GameUtils.appendLog("\nIt is immobilized by love!");
                    canAttack = false;
                    bm.isShowingStatusVFX = true; bm.statusAnimCounter = 0; bm.statusTarget = attacker;
                }
            } else {
                attacker.isAttracted = false; attacker.attractedTo = null;
            }
        }

        if (canAttack && move == attacker.disabledMove) {
            GameUtils.appendLog("\n%s's %s is disabled!", attacker.base.name, move.name);
            canAttack = false;
            if (attacker.isCharging) attacker.isCharging = false;
            if (attacker.isLockedInMove) { attacker.isLockedInMove = false; attacker.lockedTurns = 0; }
        }

        if (!canAttack && attacker.isCharging) {
            attacker.isCharging = false;
            attacker.isHidden = false;
        }

        return canAttack;
    }
}
