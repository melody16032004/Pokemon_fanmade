package Battle;

import Pokemon.Pokemon;
import Pokemon.StatusCondition;
import Pokemon.Move;
import Pokemon.MoveRegistry;
import Pokemon.TypeChart;
import Pokemon.PokemonType;
import Pokemon.AbilityRegistry;
import Pokemon.AbilityLogic;
import Pokemon.MoveEffect;
import Pokemon.EffectTarget;
import Pokemon.MoveCategory;
import utils.GameUtils;

import static Battle.AttackLogic.AttackUtils.*;
import static Battle.AttackLogic.PostAttackHandler.handleHazardClearing;
import static Battle.AttackLogic.PostAttackHandler.handlePostDamageEffects;
import static Battle.AttackLogic.PreAttackHandler.checkBeforeAttack;
import static Battle.AttackLogic.SpecialMoveHandler.handle;

public class AttackHandler {

    public static void performAttack(BattleManager bm, Pokemon attacker, Pokemon defender, Move move, boolean isPlayerAttacking) {
        GameUtils.clearBattleLog();
        int originalMoveId = move.id;

        // =======================================================
        // 1. KIỂM TRA TRƯỚC KHI ĐÁNH (PRE-ATTACK CHECKS)
        // Kiểm tra xem có bị Ngủ, Đóng Băng, Tê Liệt, Lú Lẫn, Say Đắm, Disable cản trở không.
        // =======================================================
        boolean canAttack = checkBeforeAttack(bm, attacker, defender, move, isPlayerAttacking);
        if (!canAttack) {
            bm.isPlayingMoveAnim = false;
            bm.setDialog(GameUtils.getLog());
            bm.battleState = isPlayerAttacking ? BattleState.PLAYER_ATTACKING : BattleState.ENEMY_ATTACKING;
            return; // Dừng luôn hàm nếu không thể đánh
        }

        // =======================================================
        // 2. NHÓM CHIÊU SAO CHÉP (COPY / STEAL MOVES)
        // =======================================================

        /// --- Nhóm 1: Mirror Move (119) & Copycat (383) ---
        if (move.id == 119 || move.id == 383) {
            GameUtils.appendLog("\n%s used %s!", attacker.base.name, move.name);

            if (defender.lastUsedMove == null || defender.lastUsedMove.id == 119 || defender.lastUsedMove.id == 383 || defender.lastUsedMove.id == 165) {
                GameUtils.appendLog("\nBut it failed!");
                bm.setDialog(GameUtils.getLog());
                bm.battleState = isPlayerAttacking ? BattleState.PLAYER_ATTACKING : BattleState.ENEMY_ATTACKING;
                setupAnimation(bm, originalMoveId, move, isPlayerAttacking);
                return;
            } else {
                move = defender.lastUsedMove; // Đánh tráo chiêu cũ của địch!
            }
        }

        /// --- Nhóm 2: Me First (382) - Cướp chiêu sắp đánh ---
        else if (move.id == 382) {
            GameUtils.appendLog("\n%s used %s!", attacker.base.name, move.name);

            // Moi lấy chiêu mà mục tiêu ĐÃ CHỌN để đánh trong turn này
            Move intendedMove = isPlayerAttacking ? bm.lockedEnemyMove : bm.lockedPlayerMove;

            // Điều kiện: Phải đi trước (bm.isPlayerFirstThisTurn) VÀ địch định xài chiêu gây sát thương
            boolean isFaster = (isPlayerAttacking && bm.isPlayerFirstThisTurn) || (!isPlayerAttacking && !bm.isPlayerFirstThisTurn);

            if (isFaster && intendedMove != null && intendedMove.power > 0) {
                GameUtils.appendLog("\n%s stole the target's move!", attacker.base.name);
                move = intendedMove; // Đánh tráo chiêu sắp đánh của địch!

                // Hack sức mạnh tăng 50% (x1.5).
                // Do ở dưới có phần lưu lại originalPower rồi khôi phục, nên yên tâm không bị hỏng Data gốc.
                move.power = (int)(move.power * 1.5);
            } else {
                GameUtils.appendLog("\nBut it failed!");
                bm.setDialog(GameUtils.getLog());
                bm.battleState = isPlayerAttacking ? BattleState.PLAYER_ATTACKING : BattleState.ENEMY_ATTACKING;
                setupAnimation(bm, originalMoveId, move, isPlayerAttacking);
                return;
            }
        }

        /// --- Nhóm 3: Metronome (118) - Quay xổ số nhân phẩm ---
        else if (move.id == 118) {
            GameUtils.appendLog("\n%s wagged its finger!", attacker.base.name);

            Move randomMove = null;
            int maxMoveId = 166; // Sếp đã code tới 140 rồi nhé!

            // =======================================================
            // 1. ĐỌC CONFIG VÀ KIỂM DUYỆT (DATA-DRIVEN)
            // =======================================================
            int forcedId = utils.GameConfig.getInt("metronome_forced_move_id", -1);

            if (forcedId != -1) {
                if (isMetronomeBanned(forcedId)) {
                    System.out.println("[CẢNH BÁO CSV] Metronome ép dùng ID " + forcedId + " dính Ban List! Chuyển về Random.");
                } else {
                    Move temp = MoveRegistry.getMove(forcedId);
                    if (temp == null) {
                        System.out.println("[CẢNH BÁO CSV] Metronome ép dùng ID " + forcedId + " chưa có data! Chuyển về Random.");
                    } else {
                        randomMove = temp; // Vượt qua mọi ải -> Chốt đơn!
                    }
                }
            }

            // =======================================================
            // 2. FALLBACK TỰ ĐỘNG CỨU HỘ KHỎI LỖI (CHỐNG ĐƠ GAME)
            // Nếu randomMove vẫn là null (do file config trống, hoặc do nãy giờ bị từ chối),
            // vòng while này sẽ lập tức kích hoạt để tìm 1 chiêu an toàn!
            // =======================================================
            while (randomMove == null) {
                int randomId = GameUtils.randomRange(1, maxMoveId);

                // Dùng hàm kiểm tra cho gọn code
                if (isMetronomeBanned(randomId)) {
                    continue;
                }

                Move tempMove = MoveRegistry.getMove(randomId);
                if (tempMove != null) {
                    randomMove = tempMove;
                }
            }

            // Đánh tráo chiêu thành công!
            move = randomMove;
        }

        // =======================================================
        // [FIX LỖI METRONOME / MIRROR MOVE]: ĐỒNG BỘ LẠI CHIÊU THỨC
        // Ép hệ thống Quản lý (BattleManager) ghi nhận chiêu vừa bị tráo
        // để các logic UI (Teleport, U-Turn) đọc đúng ID!
        // =======================================================
        if (isPlayerAttacking) bm.lockedPlayerMove = move;
        else bm.lockedEnemyMove = move;

        // =======================================================
        // [CẬP NHẬT 1: ĐÃ DỜI XUỐNG ĐÂY]
        // LƯU POWER GỐC *SAU KHI* CHIÊU ĐÃ BỊ TRÁO ĐỔI BỞI METRONOME/MIRROR MOVE
        // Đảm bảo không lấy Power 0 của Metronome đè lên các chiêu khác!
        // =======================================================
        int originalPower = move.power;

        // [CẬP NHẬT 2] BƠM POWER ĐỘNG CHO LOW KICK (67) & GRASS KNOT (447) TRƯỚC KHI LÀM GÌ KHÁC
        if (move.id == 67 || move.id == 447) {
            double w = defender.base.weight;
            if (w < 10.0) move.power = 20;
            else if (w < 25.0) move.power = 40;
            else if (w < 50.0) move.power = 60;
            else if (w < 100.0) move.power = 80;
            else if (w < 200.0) move.power = 100;
            else move.power = 120;
        }

        // =======================================================
        // [BYPASS ĐẶC BIỆT] KẺ ĐỊCH RÚT LUI ĐỔI THÚ (AI HARD SWITCH)
        // Bỏ qua toàn bộ hệ thống đánh đấm nếu đây là lệnh rút lui của AI
        // =======================================================
        if (!isPlayerAttacking && move.id == 100 && bm.isTrainerBattle) {

            // Tự động tìm lại con AI muốn đổi nếu nó lỡ quên gán vào phòng chờ
            Pokemon nextMon = bm.pendingSwitchMon;
            if (nextMon == null) {
                nextMon = Battle.EnemyAI.getBestSwitchCandidate(bm, attacker, defender);
            }

            // Lỡ team địch toàn con ngắc ngoải, AI không tìm được -> Fallback bốc đại 1 con sống
            if (nextMon == null) {
                for (Pokemon p : bm.enemyTrainer.party) {
                    if (p != null && p != attacker && p.currentHp > 0) { nextMon = p; break; }
                }
            }

            if (nextMon != null) {
                GameUtils.appendLog("\n%s %s withdrew %s!", bm.enemyTrainer.trainerClass, bm.enemyTrainer.name, attacker.base.name);
                attacker.resetVolatileStatuses();
                bm.pendingSwitchMon = nextMon; // Đút vào phòng chờ

                GameUtils.appendLog("\nGo, %s!", nextMon.base.name);
                bm.setDialog(GameUtils.getLog());

                bm.activeMoveId = 9999;
                bm.isPlayingMoveAnim = true; bm.moveAnimFrame = 0; bm.moveAnimCounter = 0; bm.isPlayerAttackingAnim = true;
                bm.battleState = BattleState.ENEMY_ATTACKING;
                return; // NGẮT LUÔN KHÔNG XUỐNG DƯỚI NỮA!
            }
        }

        // =======================================================
        // 3. XỬ LÝ NHANH CÁC CHIÊU ĐẶC BIỆT / KHÔNG GÂY SÁT THƯƠNG
        // (Gồng chiêu, Protect, Thời tiết, Hồi máu, Buff chỉ số...)
        // =======================================================
        boolean isSpecialMoveHandled = handle(bm, attacker, defender, move, isPlayerAttacking);
        if (isSpecialMoveHandled) {
            return; // Nếu đã xử lý xong chiêu đặc biệt thì ngắt hàm, không cần xuống phần tính sát thương.
        }

        // =======================================================
        // 4. XỬ LÝ CHÍNH XÁC (ACCURACY) VÀ MIỄN NHIỄM (IMMUNITY)
        // =======================================================
        boolean isOHKOMove = move.isOHKO;
        boolean ohkoImmune = false;

        double type1Mult = TypeChart.getMultiplier(move.type, defender.base.type1);
        double type2Mult = TypeChart.getMultiplier(move.type, defender.base.type2);
        if (type1Mult * type2Mult == 0) ohkoImmune = true;

        if (move.id == 329 && (defender.base.type1 == PokemonType.ICE || defender.base.type2 == PokemonType.ICE)) ohkoImmune = true;

        int defAbId = (defender.ability != null) ? defender.ability.id : -1;
        if (isOHKOMove && AbilityRegistry.getLogic(defAbId).onPreventOHKO(defender)) {
            ohkoImmune = true;
            bm.updateHandler.triggerAbilityPopup(defender.ability.name, defender == bm.playerPokemon);
        }

        // TÍNH TOÁN ĐỘ CHÍNH XÁC
        int finalAccuracy;
        if (isOHKOMove) {
            if (attacker.level < defender.level) finalAccuracy = 0;
            else finalAccuracy = move.accuracy + (attacker.level - defender.level);
        }
        else {
            int effectiveAccStage = attacker.accStage;
            int effectiveEvaStage = defender.evaStage;

            int atkAbIdUnaware = (attacker.ability != null) ? attacker.ability.id : -1;
            int defAbIdUnaware = (defender.ability != null) ? defender.ability.id : -1;

            if (AbilityRegistry.getLogic(atkAbIdUnaware).onIgnoreOpponentStatStages(attacker)) effectiveEvaStage = 0;
            if (AbilityRegistry.getLogic(defAbIdUnaware).onIgnoreOpponentStatStages(defender)) effectiveAccStage = 0;

            int stage = effectiveAccStage - effectiveEvaStage;
            stage = Math.max(-6, Math.min(6, stage));
            double modifier = (stage >= 0) ? ((3.0 + stage) / 3.0) : (3.0 / (3.0 + Math.abs(stage)));

            float modAcc = move.accuracy;
            int atkAbId = (attacker.ability != null) ? attacker.ability.id : -1;
            modAcc = AbilityRegistry.getLogic(atkAbId).onModifyAccuracy(attacker, move, modAcc);
            modAcc = AbilityRegistry.getLogic(defAbId).onModifyIncomingAccuracy(defender, attacker, move, modAcc, bm);

            finalAccuracy = (int) (modAcc * modifier);
        }

        int hitRoll = GameUtils.randomRange(0, 100);
        boolean alwaysHits = false;
        boolean isEvadedByInvulnerability = false; // Cờ đánh dấu mục tiêu đang tàng hình/né tránh tuyệt đối

        if (bm.weather == Weather.HAIL && move.id == 59) alwaysHits = true;
        else if (bm.weather == Weather.RAIN && (move.id == 87 || move.id == 542)) alwaysHits = true;

        if (defender.isCharging && defender.lastUsedMove != null) {
            int chargeId = defender.lastUsedMove.id;

            // A. Đang bay trên trời (Fly: 19, Bounce: 340)
            if (chargeId == 19 || chargeId == 340) {
                // Khắc tinh đánh trúng được trên không: Gust(16), Thunder(87), Twister(239), Hurricane(542), Sky Uppercut(327), Smack Down(479)
                if (move.id == 16 || move.id == 87 || move.id == 239 || move.id == 542 || move.id == 327 || move.id == 479) {
                    alwaysHits = true;
                    if (move.id == 16 || move.id == 239) move.power *= 2; // Gió lốc x2 sát thương khi địch đang bay
                } else {
                    isEvadedByInvulnerability = true; // Trượt mọi chiêu còn lại
                }
            }
            // B. Đang đào hang dưới đất (Dig: 91)
            else if (chargeId == 91) {
                // Khắc tinh đánh xuyên lòng đất: Earthquake(89), Magnitude(222), Fissure(32)
                if (move.id == 89 || move.id == 222 || move.id == 32) {
                    alwaysHits = true;
                    if (move.id == 89 || move.id == 222) move.power *= 2; // Động đất x2 sát thương khi địch dưới hang
                } else {
                    isEvadedByInvulnerability = true;
                }
            }
            // C. Đang lặn dưới đáy biển (Dive: 291)
            else if (chargeId == 291) {
                // Khắc tinh đánh xuyên mặt nước: Surf(57), Whirlpool(250)
                if (move.id == 57 || move.id == 250) {
                    alwaysHits = true;
                    if (move.id == 57 || move.id == 250) move.power *= 2; // Lướt sóng x2 sát thương khi lặn
                } else {
                    isEvadedByInvulnerability = true;
                }
            }
            // D. Các chiêu tàng hình biến mất khỏi không gian (Phantom Force: 566, Shadow Force: 467)
            else if (chargeId == 566 || chargeId == 467) {
                isEvadedByInvulnerability = true; // Né mọi đòn 100%
            }
        }

        boolean isTypeImmune = false;
        if (move.category != MoveCategory.STATUS) {
            PokemonType actualType = move.type;
            if (move.id == 237 && attacker.hiddenPowerType != null) actualType = attacker.hiddenPowerType;

            double t1_check = TypeChart.getMultiplier(actualType, defender.base.type1);
            double t2_check = TypeChart.getMultiplier(actualType, defender.base.type2);
            if (t1_check * t2_check == 0) isTypeImmune = true;
        }

        // =======================================================
        // 5. KIỂM TRA TRƯỢT/TRÚNG VÀ TÍNH TOÁN SÁT THƯƠNG CHÍNH
        // =======================================================
        /// Spit Up: 100 Power cho mỗi lần Stockpile
        if (move.id == 255) {
            move.power = attacker.stockpileCount * 100;
        }

        if (defender.isProtected && move.id != 364 && move.id != 467) {
            GameUtils.appendLog("\n%s protected itself!", defender.base.name);
            move.power = originalPower; // Trả lại power cho Magnitude nếu có
        }
        else if (isOHKOMove && ohkoImmune) {
            GameUtils.appendLog("\nIt doesn't affect %s...", defender.base.name);
            move.power = originalPower;
        }
        else if (isTypeImmune) {
            GameUtils.appendLog("\nIt doesn't affect %s...", defender.base.name);
            move.power = originalPower;
        }
        else if (isEvadedByInvulnerability) {
            GameUtils.appendLog("\n%s avoided the attack!", defender.base.name); // Thông báo né đòn

            // Xử lý ngắt combo nếu đánh hụt
            if (move.id == 205 || move.id == 301) { attacker.isLockedInMove = false; attacker.lockedMove = null; }
            else if (move.id == 210) attacker.furyCutterCount = 0;
            else if (move.id == 496) attacker.echoedVoiceCount = 0;
            else if (move.id == 200 || move.id == 37 || move.id == 80) { attacker.isLockedInMove = false; attacker.lockedMove = null; attacker.lockedTurns = 0; }

            // High Jump Kick tự sát thương
            if (move.id == 26 || move.id == 136) {
                int crashDamage = attacker.maxHp / 2;
                if (isPlayerAttacking) { bm.targetPlayerHp = Math.max(0, attacker.currentHp - crashDamage); bm.isPlayerHit = true; }
                else { bm.targetEnemyHp = Math.max(0, attacker.currentHp - crashDamage); bm.isEnemyHit = true; }
                GameUtils.appendLog("\n%s kept going and crashed!", attacker.base.name);
            }
            move.power = originalPower; // Trả lại power
        }
        else if (!alwaysHits && hitRoll > finalAccuracy && move.accuracy > 0) {
            GameUtils.appendLog("\nBut it missed!");

            // =======================================================
            // [GỘP CHUNG] NGẮT CHUỖI COMBO KHI ĐÁNH HỤT
            // =======================================================
            if (move.id == 205 || move.id == 301) { // Rollout, Ice Ball
                attacker.isLockedInMove = false; attacker.lockedMove = null; // attacker.rolloutCount = 0;
            }
            else if (move.id == 210) { // Fury Cutter
                attacker.furyCutterCount = 0;
            }
            else if (move.id == 496) { // Echoed Voice
                attacker.echoedVoiceCount = 0;
            }
            else if (move.id == 200 || move.id == 37 || move.id == 80) { // Outrage, Thrash, Petal Dance
                attacker.isLockedInMove = false; attacker.lockedMove = null; attacker.lockedTurns = 0;
            }

            // Xử lý tự sát thương khi xịt High Jump Kick (136) / Jump Kick (26)
            if (move.id == 26 || move.id == 136) {
                int crashDamage = attacker.maxHp / 2;
                if (isPlayerAttacking) { bm.targetPlayerHp = Math.max(0, attacker.currentHp - crashDamage); bm.isPlayerHit = true; }
                else { bm.targetEnemyHp = Math.max(0, attacker.currentHp - crashDamage); bm.isEnemyHit = true; }
                GameUtils.appendLog("\n%s kept going and crashed!", attacker.base.name);
            }
            move.power = originalPower;
        }
        else if (move.id == 283 && attacker.currentHp >= defender.currentHp) {
            GameUtils.appendLog("\nBut it failed!");
        }
        else if (move.id == 255 && attacker.stockpileCount == 0) {
            GameUtils.appendLog("\nBut it failed!");
        }
        else {
            // CHIÊU OHKO TRÚNG ĐÍCH
            if (isOHKOMove) {
                if (isPlayerAttacking) { bm.targetEnemyHp = 0; bm.isEnemyHit = true; }
                else { bm.targetPlayerHp = 0; bm.isPlayerHit = true; }
                GameUtils.appendLog("\nIt's a one-hit KO!");

                int atkAbId = (attacker.ability != null) ? attacker.ability.id : -1;
                AbilityRegistry.getLogic(defAbId).onFaint(defender, attacker, bm);
                AbilityRegistry.getLogic(atkAbId).onKnockOutFoe(attacker, defender, bm);
            }
            // CHIÊU GÂY SÁT THƯƠNG BÌNH THƯỜNG / CỐ ĐỊNH TRÚNG ĐÍCH
            else if (move.power > 0 || move.id == 49 || move.id == 69 || move.id == 82 || move.id == 101 || move.id == 149 || move.id == 162 || move.id == 283) {

                /// =======================================================
                /// [GỘP CHUNG] LOGIC TĂNG SÁT THƯƠNG & KHÓA CHIÊU (TRÚNG ĐÍCH)
                /// =======================================================
                // Reset bộ đếm tự do nếu người chơi đổi sang xài chiêu khác
                if (move.id != 210) attacker.furyCutterCount = 0;
                if (move.id != 496) attacker.echoedVoiceCount = 0;

                // Hủy trạng thái Thịnh nộ nếu sếp xài chiêu khác
                if (move.id != 99) attacker.isEnraged = false;

                // Bật trạng thái Thịnh nộ khi xài Rage (99)
                if (move.id == 99) {
                    attacker.isEnraged = true;
                }

                // 1. Rollout (205) / Ice Ball (301): Khóa 5 hiệp, damage x2
                if (move.id == 205 || move.id == 301) {
                    if (!attacker.isLockedInMove) {
                        attacker.rolloutCount = 0;
                    }

                    attacker.isLockedInMove = true; attacker.lockedMove = move;

                    if (attacker.usedDefenseCurl) move.power *= 2;
                    move.power = move.power << attacker.rolloutCount;
                    attacker.rolloutCount++;

                    GameUtils.appendLog("\nCombo Stack [ %d ]!", attacker.rolloutCount);

                    if (attacker.rolloutCount >= 5) {
                        attacker.isLockedInMove = false; attacker.lockedMove = null; // attacker.rolloutCount = 0;
                    }
                }
                // 2. Fury Cutter (210): Không khóa, damage x2 (Max 160)
                else if (move.id == 210) {
                    move.power = Math.min(160, move.power << attacker.furyCutterCount);
                    attacker.furyCutterCount++;
                }
                // 3. Echoed Voice (496): Không khóa, damage +40 (Max 200)
                else if (move.id == 496) {
                    move.power = Math.min(200, move.power + (40 * attacker.echoedVoiceCount));
                    attacker.echoedVoiceCount++;
                }
                // 4. Outrage (200), Thrash (37), Petal Dance (80): Khóa 2-3 hiệp
                else if (move.id == 200 || move.id == 37 || move.id == 80) {
                    if (!attacker.isLockedInMove) {
                        attacker.isLockedInMove = true; attacker.lockedMove = move;
                        attacker.lockedTurns = GameUtils.randomRange(2, 3); // Nổi điên trong 2 hoặc 3 hiệp
                    }
                }

                ///-------------------------------------------------------------------

                int actualHits = 1;
                if (move.maxHits > 1) {
                    actualHits = GameUtils.randomRange(move.minHits, move.maxHits);
                }

                bm.multiHitDamageList.clear();
                bm.totalMultiHits = actualHits;
                bm.multiHitCount = 0;

                int hitsDone = 0;
                boolean isCritical = false;
                double totalEffectiveness = 1.0;
                int tempDefenderHp = defender.currentHp;
                int totalDamageDealt = 0;

                for (int h = 0; h < actualHits; h++) {
                    DamageCalculator.DamageResult result = DamageCalculator.calculateDamage(attacker, defender, move, bm.weather);
                    float finalDamage = result.damage;

                    int atkAbId = (attacker.ability != null) ? attacker.ability.id : -1;

                    finalDamage = AbilityRegistry.getLogic(atkAbId).onModifyDamageDealt(attacker, defender, move, finalDamage);
                    finalDamage = AbilityRegistry.getLogic(atkAbId).onModifyDamageWithEffectiveness(attacker, defender, move, finalDamage, result.effectivenessMultiplier, bm);
                    finalDamage = AbilityRegistry.getLogic(atkAbId).onModifyCriticalDamage(attacker, defender, move, finalDamage, result.isCritical, bm);
                    finalDamage = AbilityRegistry.getLogic(defAbId).onModifyDamageTaken(defender, attacker, move, finalDamage);

                    if (finalDamage > 0 || result.damage > 0) {
                        int dmgInt = (int)finalDamage;

                        dmgInt = AbilityRegistry.getLogic(defAbId).onLethalDamage(defender, tempDefenderHp, dmgInt, bm);

                        int actualDamageToTarget = Math.min(tempDefenderHp, dmgInt);
                        totalDamageDealt += actualDamageToTarget;

                        if (defender.isBiding && actualDamageToTarget > 0) {
                            defender.bideDamage += actualDamageToTarget;
                            System.out.println(defender.base.name + " vừa hấp thụ " + actualDamageToTarget + " sát thương vào bình Bide!");
                        }

                        bm.multiHitDamageList.add(dmgInt);

                        tempDefenderHp -= dmgInt;
                        hitsDone++;

                        if (defender.isEnraged && tempDefenderHp > 0) {
                            if (defender.atkStage < 6) {
                                defender.atkStage++;
                                GameUtils.appendLog("\n%s's rage is building!", defender.base.name);
                            }
                        }

                        if (result.isCritical) isCritical = true;
                        totalEffectiveness = result.effectivenessMultiplier;

                        if (tempDefenderHp <= 0) break;
                    }
                }

                // =======================================================
                // [GỘP CHUNG] HẬU QUẢ KHI KẾT THÚC CHUỖI KHÓA CHIÊU (OUTRAGE...)
                // =======================================================
                if (move.id == 200 || move.id == 37 || move.id == 80) {
                    attacker.lockedTurns--;
                    // Khi đánh đủ số hiệp, mở khóa và phạt trạng thái Lú Lẫn
                    if (attacker.lockedTurns <= 0) {
                        attacker.isLockedInMove = false;
                        attacker.lockedMove = null;
                        if (!attacker.isConfused) {
                            attacker.isConfused = true;
                            GameUtils.appendLog("\n%s became confused due to fatigue!", attacker.base.name);
                        }
                    }
                }

                if (!bm.multiHitDamageList.isEmpty()) {
                    int firstHitDmg = bm.multiHitDamageList.getFirst();
                    if (defender.hasSubstitute) {
                        defender.substituteHp -= firstHitDmg; // Trừ máu búp bê
                        GameUtils.appendLog("\nThe substitute took damage for %s!", defender.base.name);

                        // Nếu búp bê hết máu -> Vỡ!
                        if (defender.substituteHp <= 0) {
                            defender.hasSubstitute = false;
                            defender.isHidden = false; // Lập tức hiện lại mặt Pokemon gốc!
                            GameUtils.appendLog("\n%s's substitute faded!", defender.base.name);
                        }
                    } else {
                        if (isPlayerAttacking) {
                            bm.targetEnemyHp = Math.max(0, defender.currentHp - firstHitDmg);
                            bm.isEnemyHit = true;
                        } else {
                            bm.targetPlayerHp = Math.max(0, defender.currentHp - firstHitDmg);
                            bm.isPlayerHit = true;
                        }
                    }
                }
                if (move.maxHits <= 1 && !bm.multiHitDamageList.isEmpty()) {
                    bm.pendingDamage = bm.multiHitDamageList.getFirst();
                    bm.pendingCrit = isCritical;
                }
                setupAnimation(bm, originalMoveId, move, isPlayerAttacking);

                // XỬ LÝ HÚT MÁU
                if (move.id == 141 || move.id == 72 || move.id == 202) {
                    int healAmount = Math.max(1, totalDamageDealt / 2);

                    if (defAbId == 64) { // Liquid Ooze
                        if (isPlayerAttacking) { bm.targetPlayerHp = Math.max(0, attacker.currentHp - healAmount); bm.isPlayerHit = true; }
                        else { bm.targetEnemyHp = Math.max(0, attacker.currentHp - healAmount); bm.isEnemyHit = true; }
                        GameUtils.appendLog("\n%s sucked up the liquid ooze!", attacker.base.name);
                    }
                    else {
                        if (isPlayerAttacking) { bm.targetPlayerHp = Math.min(attacker.maxHp, attacker.currentHp + healAmount); }
                        else { bm.targetEnemyHp = Math.min(attacker.maxHp, attacker.currentHp + healAmount); }
                        GameUtils.appendLog("\n%s had its energy drained!", defender.base.name);
                    }
                }

                // Xử lý Recoil cho Struggle (165)
                if (move.id == 165) {
                    int recoil = Math.max(1, attacker.maxHp / 4);
                    if (isPlayerAttacking) { bm.targetPlayerHp = Math.max(0, attacker.currentHp - recoil); bm.isPlayerHit = true; }
                    else { bm.targetEnemyHp = Math.max(0, attacker.currentHp - recoil); bm.isEnemyHit = true; }
                }

                // KHỞI ĐỘNG BẪY TRÓI BUỘC
                if (move.id == 20 || move.id == 35 || move.id == 83 || move.id == 128 || move.id == 250 || move.id == 328) {
                    if (!defender.isTrapped) {
                        defender.isTrapped = true;
                        defender.trapTurns = GameUtils.randomRange(4, 5); // Kéo dài 4 hoặc 5 hiệp
                        defender.trappingMoveId = move.id;
                        defender.trappingMoveName = move.name;
                        GameUtils.appendLog("\n%s was trapped by %s!", defender.base.name, move.name);
                    }
                }

                if (isCritical) GameUtils.appendLog("\nA critical hit!");
                if (totalEffectiveness > 1.0) GameUtils.appendLog(" - It's super effective!");
                else if (totalEffectiveness < 1.0 && totalEffectiveness > 0) GameUtils.appendLog("\nIt's not very effective...");

                if (actualHits > 1) {
                    GameUtils.appendLog("\nHit %d time(s)!", hitsDone);
                }
            }

            // =======================================================
            // 5. GỌI HÀM PHỤ ĐỂ XỬ LÝ CÁC HIỆU ỨNG SAU ĐÒN ĐÁNH
            // (Buff/Debuff Stats, Gây Trạng thái xấu, Trigger Ability)
            // =======================================================
            handlePostDamageEffects(bm, attacker, defender, move, defAbId);

            // XỬ LÝ RIÊNG VFX CHO CHIÊU SMOKESCREEN
            if (move.id == 108 && !GameUtils.containsAnyString("missed", "won't go any lower", "doesn't affect")){
                defender.isSmoked = true;
            }

            // =======================================================
            // [THÊM MỚI] DỌN DẸP BẪY VÀ TRÓI BUỘC (HAZARD CLEARING)
            // Hỗ trợ: Rapid Spin (229), Mortal Spin (836), Defog (432)
            // =======================================================
            handleHazardClearing(bm, attacker, defender, move, isPlayerAttacking);

            // SETUP ANIMATION
            setupAnimation(bm, originalMoveId, move, isPlayerAttacking);
        }

        // 6. XỬ LÝ LỘT GIÁP CUỐI TURN (Spit Up)
        if (move.id == 255 && attacker.stockpileCount > 0) {
            attacker.defStage -= attacker.stockpileDefBoost;
            attacker.spDStage -= attacker.stockpileSpDefBoost;
            attacker.stockpileCount = 0;
            attacker.stockpileDefBoost = 0;
            attacker.stockpileSpDefBoost = 0;
            GameUtils.appendLog("\n%s's stockpiled effect wore off!", attacker.base.name);
        }

        // =======================================================
        // [CẬP NHẬT 3] PHỤC HỒI POWER GỐC VỀ LẠI CSV SAU KHI ĐÃ ĐÁNH XONG TOÀN BỘ
        // =======================================================
        move.power = originalPower;

        bm.setDialog(GameUtils.getLog());
        bm.battleState = isPlayerAttacking ? BattleState.PLAYER_ATTACKING : BattleState.ENEMY_ATTACKING;
    }

    // =======================================================
    // HÀM KIỂM TRA DANH SÁCH CẤM CỦA METRONOME
    // =======================================================
    private static boolean isMetronomeBanned(int moveId) {
        return moveId == 68 || moveId == 102 || moveId == 118 || moveId == 119 ||
                moveId == 165 || moveId == 166 || moveId == 182 || moveId == 194 ||
                moveId == 197 || moveId == 243 || moveId == 264 || moveId == 382 || moveId == 383;
    }
}