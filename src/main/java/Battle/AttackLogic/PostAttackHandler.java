package Battle.AttackLogic;

import Battle.BattleManager;
import Pokemon.Pokemon;
import Pokemon.Move;
import Pokemon.AbilityRegistry;
import Pokemon.PokemonType;
import Pokemon.StatusCondition;
import Pokemon.AbilityLogic;
import Pokemon.MoveEffect;
import Pokemon.EffectTarget;
import utils.GameUtils;

import static Battle.AttackLogic.AttackUtils.isGrassType;
import static Battle.AttackLogic.AttackUtils.isImmuneToStatus;

public class PostAttackHandler {
    // 1. XỬ LÝ EFFECT PHỤ VÀ ABILITY (Ruột hàm handlePostDamageEffects cũ)
    public static void handlePostDamageEffects(BattleManager bm, Pokemon attacker, Pokemon defender, Move move, int defAbId) {

        if (move.power > 0 || move.id == 49 || move.id == 69 || move.id == 82 || move.id == 101 || move.id == 149 || move.id == 162 || move.id == 283) {
            String oldDialog = bm.currentDialogText;

            if (move.makesContact) {
                AbilityRegistry.getLogic(defAbId).onHitByContactMove(defender, attacker, move, bm);
            }

            AbilityRegistry.getLogic(defAbId).onAfterBeingHit(defender, attacker, move, false, bm);

            int atkAbId = (attacker.ability != null) ? attacker.ability.id : -1;
            AbilityRegistry.getLogic(atkAbId).onAfterAttack(attacker, defender, move, bm);

            if (!bm.currentDialogText.equals(oldDialog)) {
                GameUtils.appendLog("\n%s",  bm.currentDialogText);
            }
        }

        if (move.type == PokemonType.FIRE && defender.status == StatusCondition.FREEZE) {
            defender.status = StatusCondition.NONE;
            GameUtils.appendLog("\n%s's ice was melted by the fire!", defender.base.name);
        }
        if (move.id == 664 && defender.status == StatusCondition.BURN) {
            defender.status = StatusCondition.NONE;
            GameUtils.appendLog("\n%s's burn was healed by Sparkling Aria!", defender.base.name);
        }

//        boolean isSecondaryBlocked = (move.power > 0) && AbilityRegistry.getLogic(defAbId).onPreventSecondaryEffects(defender);
//        AbilityLogic defAbilityLogic = AbilityRegistry.getLogic(defAbId);
//        int atkAbIdAbility = (attacker.ability != null) ? attacker.ability.id : -1;
//        boolean ignoresScreens = AbilityRegistry.getLogic(atkAbIdAbility).onIgnoresScreens(attacker);
//        boolean isProtectedBySafeguard = (defender.hasSafeguard && !ignoresScreens);
        // ---------------- THAY THẾ BẰNG KHỐI NÀY ----------------
        AbilityLogic defAbilityLogic = AbilityRegistry.getLogic(defAbId);
        int atkAbIdAbility = (attacker.ability != null) ? attacker.ability.id : -1;
        boolean ignoresScreens = AbilityRegistry.getLogic(atkAbIdAbility).onIgnoresScreens(attacker);
        boolean isProtectedBySafeguard = (defender.hasSafeguard && !ignoresScreens);

        // [THÊM MỚI] Cờ kiểm tra Búp Bê (Đặc tính Infiltrator sẽ đánh xuyên được búp bê)
        boolean isProtectedBySubstitute = (defender.hasSubstitute && !ignoresScreens);

        // [CẬP NHẬT] Gom cờ Búp Bê vào để tự động chặn TẤT CẢ các lệnh trừ Stat từ chiêu đánh trúng
        boolean isSecondaryBlocked = ((move.power > 0) && AbilityRegistry.getLogic(defAbId).onPreventSecondaryEffects(defender)) || isProtectedBySubstitute;
        // --------------------------------------------------------

        // HIỆU ỨNG STAT TỪ MOVE (Move.effects)
        if (move.effects != null && !move.effects.isEmpty()) {
            if (move.id != 130 && move.id != 711) {

                // [ĐÃ FIX LỖI ĐỒNG BỘ]: Quay xổ số 1 lần duy nhất cho toàn bộ các Effect của chiêu này
                // (Để tránh tình trạng Silver Wind 10% mà chỉ buff mỗi Attack)
                int rngRoll = GameUtils.randomIntWithTarget(100);

                for (MoveEffect effect : move.effects) {
                    // Dùng chung kết quả rngRoll cho mọi effect có cùng chance
                    if (rngRoll <= effect.chance) {
                        Pokemon effectTarget = (effect.target == EffectTarget.OPPONENT) ? defender : attacker;
                        if (effectTarget == defender && isSecondaryBlocked) continue;

                        int targetAbId = (effectTarget.ability != null) ? effectTarget.ability.id : -1;
                        AbilityLogic targetAbility = AbilityRegistry.getLogic(targetAbId);

                        if (effect.statToChange != null) {
                            String statName = effect.statToChange.toString().toLowerCase();

                            if (effect.stageChange < 0 && targetAbility.onPreventStatDrop(effectTarget, statName, bm)) {
                                GameUtils.appendLog("\n%s's %s prevents %s loss!", effectTarget.base.name, effectTarget.ability.name, statName);
                            } else {
                                boolean canChange = true;
                                switch (effect.statToChange) {
                                    case ACCURACY: effectTarget.accStage += effect.stageChange; if (effectTarget.accStage < -6) { effectTarget.accStage = -6; canChange = false; } if (effectTarget.accStage > 6) { effectTarget.accStage = 6; canChange = false; } break;
                                    case ATTACK: effectTarget.atkStage += effect.stageChange; if (effectTarget.atkStage < -6) { effectTarget.atkStage = -6; canChange = false; } if (effectTarget.atkStage > 6) { effectTarget.atkStage = 6; canChange = false; } break;
                                    case DEFENSE: effectTarget.defStage += effect.stageChange; if (effectTarget.defStage < -6) { effectTarget.defStage = -6; canChange = false; } if (effectTarget.defStage > 6) { effectTarget.defStage = 6; canChange = false; } break;
                                    case SP_ATTACK: effectTarget.spAStage += effect.stageChange; if (effectTarget.spAStage < -6) { effectTarget.spAStage = -6; canChange = false; } if (effectTarget.spAStage > 6) { effectTarget.spAStage = 6; canChange = false; } break;
                                    case SP_DEFENSE: effectTarget.spDStage += effect.stageChange; if (effectTarget.spDStage < -6) { effectTarget.spDStage = -6; canChange = false; } if (effectTarget.spDStage > 6) { effectTarget.spDStage = 6; canChange = false; } break;
                                    case SPEED: effectTarget.spdStage += effect.stageChange; if (effectTarget.spdStage < -6) { effectTarget.spdStage = -6; canChange = false; } if (effectTarget.spdStage > 6) { effectTarget.spdStage = 6; canChange = false; } break;
                                    case EVASION: effectTarget.evaStage += effect.stageChange; if (effectTarget.evaStage < -6) { effectTarget.evaStage = -6; canChange = false; } if (effectTarget.evaStage > 6) { effectTarget.evaStage = 6; canChange = false; } break;
                                }

                                if (!canChange) GameUtils.appendLog("\n%s's %s won't go any %s!", effectTarget.base.name, statName, effect.stageChange > 0 ? "higher" : "lower");
                                else {
                                    GameUtils.appendLog("\n%s's %s %s!", effectTarget.base.name, statName, effect.stageChange > 0 ? "rose" : "fell");
                                    if (effect.stageChange < 0) targetAbility.onStatDecreased(effectTarget, attacker, statName, bm);

                                    // Bật cờ Combo Rollout nếu chiêu là Defense Curl (111)
                                    if (move.id == 111 && effectTarget == attacker) {
                                        attacker.usedDefenseCurl = true;
                                    }
                                }
                            }
                        }

                        if (effect.status != StatusCondition.NONE) {
                            if (!isImmuneToStatus(effectTarget, effect.status) && !targetAbility.onPreventStatus(effectTarget, effect.status)) {
                                if (effectTarget.status == StatusCondition.NONE) {
                                    effectTarget.status = effect.status;
                                    GameUtils.appendLog("\n%s was inflicted with %s!", effectTarget.base.name, effect.status.toString());
                                }
                            } else if (isImmuneToStatus(effectTarget, effect.status)) {
                                GameUtils.appendLog("\nIt doesn't affect %s...", effectTarget.base.name);
                            }
                        }
                    }
                }
            }
        }

        // =======================================================
        // GÂY STATUS TỪ EFFECT CHANCE VÀ CHIÊU STATUS CHUYÊN DỤNG
        // =======================================================
//        if (move.power == 0 && isProtectedBySafeguard) {
//            if (!GameUtils.containsAnyString("It doesn't affect"))
//                GameUtils.appendLog("\n%s is protected by Safeguard!", defender.base.name);
//        }
        // ---------------- THAY THẾ BẰNG ĐOẠN MỚI NÀY ----------------
        // [THAY BẰNG KHỐI MỚI NÀY]
        // Kiểm tra xem đây có phải là chiêu tự buff cho bản thân (VD: Defense Curl, Swords Dance)
        boolean isSelfBuff = false;
        if (move.effects != null) {
            for (MoveEffect effect : move.effects) {
                if (effect.target == EffectTarget.SELF || effect.target == EffectTarget.ALLEY) {
                    isSelfBuff = true; break;
                }
            }
        }

        // 2. [THÊM MỚI] Bổ sung danh sách Hardcode các chiêu chắc chắn là tự Buff để không bị cản bởi Búp Bê phe địch
        boolean isShieldOrHeal = (move.id == 113 || move.id == 115 || move.id == 219 ||
                move.id == 235 || move.id == 236 || move.id == 234 ||
                move.id == 105 || move.id == 135 || move.id == 355 ||
                move.id == 281 || move.id == 208 || move.id == 456);
        if (isShieldOrHeal) {
            isSelfBuff = true;
        }

        // Chỉ in chữ "failed!" nếu chiêu đó KHÔNG PHẢI là tự buff bản thân!
        if (move.power == 0 && (isProtectedBySafeguard || isProtectedBySubstitute)) {
            if (!GameUtils.containsAnyString("It doesn't affect", "failed")) {
                if (isProtectedBySubstitute) {
                    if (!isSelfBuff) GameUtils.appendLog("\nBut it failed!");
                }
                else {
                    if (!isSelfBuff) GameUtils.appendLog("\n%s is protected by Safeguard!", defender.base.name);
                }
            }
        }
        // ------------------------------------------------------------

        else if (!isSecondaryBlocked && (move.power == 0 || (move.effectChance > 0 && GameUtils.chance(move.effectChance)))) {
            boolean isPowder = (move.id == 77 || move.id == 78 || move.id == 79 || move.id == 147);

            if (isPowder && isGrassType(defender)) {
                GameUtils.appendLog("\nIt doesn't affect %s...", defender.base.name);
            } else {
                boolean statusApp = false;

                if (move.id == 77 || move.id == 40 || move.id == 41 || move.id == 123 || move.id == 124 || move.id == 188 || move.id == 139) {
                    if (defender.status == StatusCondition.NONE && !isImmuneToStatus(defender, StatusCondition.POISON) && !defAbilityLogic.onPreventStatus(defender, StatusCondition.POISON) && !isProtectedBySafeguard) {
                        defender.status = StatusCondition.POISON; GameUtils.appendLog("\n%s was poisoned!", defender.base.name); statusApp = true;
                    }
                }
                else if (move.id == 92 || move.id == 305) {
                    if (defender.status == StatusCondition.NONE && !isImmuneToStatus(defender, StatusCondition.POISON) && !defAbilityLogic.onPreventStatus(defender, StatusCondition.POISON) && !isProtectedBySafeguard) {
                        defender.status = StatusCondition.BADLY_POISONED; defender.toxicTurns = 0; GameUtils.appendLog("\n%s was badly poisoned!", defender.base.name); statusApp = true;
                    }
                }
                else if (move.id == 52 || move.id == 7 || move.id == 53 || move.id == 126 || move.id == 172 || move.id == 257 || move.id == 299 || move.id == 261) {
                    if (defender.status == StatusCondition.NONE && !isImmuneToStatus(defender, StatusCondition.BURN) && !defAbilityLogic.onPreventStatus(defender, StatusCondition.BURN) && !isProtectedBySafeguard) {
                        defender.status = StatusCondition.BURN; GameUtils.appendLog("\n%s was burned!", defender.base.name); statusApp = true;
                    }
                }
                else if (move.id == 78 || move.id == 86 || move.id == 9 || move.id == 34 || move.id == 84 || move.id == 85 || move.id == 87 || move.id == 122 || move.id == 192 || move.id == 137) {
                    if (defender.status == StatusCondition.NONE && !isImmuneToStatus(defender, StatusCondition.PARALYZE) && !defAbilityLogic.onPreventStatus(defender, StatusCondition.PARALYZE) && !isProtectedBySafeguard) {
                        if (move.id == 86 && (defender.base.type1 == PokemonType.GROUND || defender.base.type2 == PokemonType.GROUND)) {
                            GameUtils.appendLog("\nIt doesn't affect %s...", defender.base.name); statusApp = true;
                        } else {
                            defender.status = StatusCondition.PARALYZE; GameUtils.appendLog("\n%s is paralyzed! It may be unable to move!", defender.base.name); statusApp = true;
                        }
                    }
                }
                else if (move.id == 79 || move.id == 47 || move.id == 95 || move.id == 142 || move.id == 147) {
                    if (defender.status == StatusCondition.NONE && !defAbilityLogic.onPreventStatus(defender, StatusCondition.SLEEP) && !isProtectedBySafeguard) {
                        defender.status = StatusCondition.SLEEP; defender.sleepTurns = GameUtils.randomRange(1, 3);
                        GameUtils.appendLog("\n%s fell asleep!", defender.base.name); statusApp = true;
                        bm.isShowingStatusVFX = true; bm.statusAnimCounter = 0; bm.statusTarget = defender;
                    }
                }
                else if (move.id == 58 || move.id == 59 || move.id == 8 || move.id == 181) {
                    if (defender.status == StatusCondition.NONE && !isImmuneToStatus(defender, StatusCondition.FREEZE) && !defAbilityLogic.onPreventStatus(defender, StatusCondition.FREEZE) && !isProtectedBySafeguard) {
                        defender.status = StatusCondition.FREEZE; GameUtils.appendLog("\n%s was frozen solid!", defender.base.name); statusApp = true;
                    }
                }
                else if ((move.id == 93 || move.id == 352 || move.id == 542) && !defender.isConfused) {
                    if (!isProtectedBySafeguard) {
                        if (!defAbilityLogic.onPreventVolatile(defender, "confusion")) {
                            defender.isConfused = true; GameUtils.appendLog("\n%s became confused!", defender.base.name); statusApp = true;
                        } else GameUtils.appendLog("\n%s's %s prevents confusion!", defender.base.name, defender.ability.name);
                    }
                }
                else if ((move.id == 310 || move.id == 44 || move.id == 157 || move.id == 403 || move.id == 23 || move.id == 27 || move.id == 29 || move.id == 125 || move.id == 127) && !defender.isFlinching) {
                    if (!defAbilityLogic.onPreventVolatile(defender, "flinch")) {
                        defender.isFlinching = true; statusApp = true;
                    }
                }

                if (move.power == 0 && !statusApp && (move.id == 77 || move.id == 92 || move.id == 261 || move.id == 78 || move.id == 86 || move.id == 137 || move.id == 79 || move.id == 47 || move.id == 95 || move.id == 142 || move.id == 147)) {
                    if (!GameUtils.containsAnyString("It doesn't affect", "Safeguard")) {
                        if (defender.status != StatusCondition.NONE) {
                            GameUtils.appendLog("\n%s is already %s!", defender.base.name, defender.status.toString());
                        } else {
                            GameUtils.appendLog("\nBut it failed!");
                        }
                    }
                }
            }
        }

        // GÂY LÚ LẪN TỪ CHIÊU 100%
//        if (move.id == 109 || move.id == 48 || move.id == 186 || move.id == 207 || move.id == 271) {
//            if (isProtectedBySafeguard) {
//                if (!GameUtils.containsAnyString("Safeguard")) GameUtils.appendLog("\n%s is protected by Safeguard!", defender.base.name);
//            }
        // ---------------- THAY THẾ BẰNG ĐOẠN MỚI NÀY ----------------
        // GÂY LÚ LẪN TỪ CHIÊU 100%
        if (move.id == 109 || move.id == 48 || move.id == 186 || move.id == 207 || move.id == 271) {
            if (isProtectedBySubstitute) {
                GameUtils.appendLog("\nBut it failed!");
            }
            else if (isProtectedBySafeguard) {
                if (!GameUtils.containsAnyString("Safeguard")) GameUtils.appendLog("\n%s is protected by Safeguard!", defender.base.name);
            }
            // ------------------------------------------------------------

            else if (defender.isConfused) GameUtils.appendLog("\n%s is already confused!", defender.base.name);
            else if (!defAbilityLogic.onPreventVolatile(defender, "confusion")) {
                defender.isConfused = true; GameUtils.appendLog("\n%s became confused!", defender.base.name);
            }
            else GameUtils.appendLog("\n%s's %s prevents confusion!", defender.base.name, defender.ability.name);
        }

        // THỜI TIẾT, LEECH SEED
        if (move.id == 73) {
            if (isGrassType(defender)) GameUtils.appendLog("\nIt doesn't affect %s...", defender.base.name);
            else if (isProtectedBySubstitute) GameUtils.appendLog("\nBut it failed!"); // <--- [THÊM MỚI] Cản hạt giống ký sinh
            else if (!defender.isSeeded) {
                defender.isSeeded = true; GameUtils.appendLog("\n%s was seeded!", defender.base.name);
            }
            else GameUtils.appendLog("\n%s is already seeded!", defender.base.name);
        }

        if (move.id == 63) {
            attacker.isRecharging = true;
        }
    }

    // 2. TÁCH LOGIC DỌN DẸP BẪY (Rapid Spin, Defog) TỪ MAIN CLASS SANG ĐÂY CHO GỌN
    public static void handleHazardClearing(BattleManager bm, Pokemon attacker, Pokemon defender, Move move, boolean isPlayerAttacking) {
        // NHÓM 1: Dọn sân nhà & Thoát thân (Rapid Spin, Mortal Spin)
        if (move.id == 229 || move.id == 836) {
            if (attacker.isTrapped) {
                attacker.isTrapped = false; attacker.trapTurns = 0;
                GameUtils.appendLog("\n%s got free of %s!", attacker.base.name, attacker.trappingMoveName != null ? attacker.trappingMoveName : "its bind");
            }
            if (attacker.isSeeded) {
                attacker.isSeeded = false; GameUtils.appendLog("\n%s shed Leech Seed!", attacker.base.name);
            }

            boolean hasTrappedBeforeReset = AttackUtils.isAnyTrapExisted(bm);
            if (isPlayerAttacking) { bm.playerSpikes = 0; bm.playerToxicSpikes = 0; bm.playerStealthRock = false; }
            else { bm.enemySpikes = 0; bm.enemyToxicSpikes = 0; bm.enemyStealthRock = false; }
            boolean hasTrappedAfterReset = AttackUtils.isAnyTrapExisted(bm);

            if (hasTrappedAfterReset != hasTrappedBeforeReset) {
                GameUtils.appendLog("\nThe entry hazards disappeared from the ground around %s!", attacker.base.name);
            }

            if (move.id == 836 && defender.status == StatusCondition.NONE && !AttackUtils.isImmuneToStatus(defender, StatusCondition.POISON)) {
                defender.status = StatusCondition.POISON; GameUtils.appendLog("\n%s was poisoned!", defender.base.name);
            }
        }

        // NHÓM 2: Dọn sạch 2 sân & Phá Khiên (Defog)
        else if (move.id == 432) {
            bm.playerSpikes = 0; bm.playerToxicSpikes = 0; bm.playerStealthRock = false;
            bm.enemySpikes = 0; bm.enemyToxicSpikes = 0; bm.enemyStealthRock = false;
            GameUtils.appendLog("\nThe entry hazards were blown away!");

            if (defender.hasReflect) { defender.hasReflect = false; GameUtils.appendLog("\n%s's Reflect shattered!", defender.base.name); }
            if (defender.hasLightScreen) { defender.hasLightScreen = false; GameUtils.appendLog("\n%s's Light Screen shattered!", defender.base.name); }
            if (defender.hasSafeguard) { defender.hasSafeguard = false; GameUtils.appendLog("\n%s's Safeguard wore off!", defender.base.name); }
            if (defender.hasAuroraVeil) { defender.hasAuroraVeil = false; GameUtils.appendLog("\n%s's Aurora Veil shattered!", defender.base.name); }
        }
    }
}
