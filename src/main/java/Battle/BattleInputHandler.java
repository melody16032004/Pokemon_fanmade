package Battle;

import Pokemon.*;
import utils.GameConfig;
import utils.GameUtils;

import java.awt.*;

import static Battle.AttackHandler.performAttack;

public class BattleInputHandler {
    BattleManager bm;

    public BattleInputHandler(BattleManager bm) {
        this.bm = bm;
    }

    public void movePointer(String direction) {
        if (!bm.inBattle || !bm.battleAnimFinished) return;
        if (bm.battleState != BattleState.MAIN_MENU && bm.battleState != BattleState.SKILL_MENU) return;
        bm.oldPointerCol = bm.pointerCol; bm.oldPointerRow = bm.pointerRow; boolean moved = false;
        switch (direction) {
            case "up": if (bm.pointerRow > 0) { bm.pointerRow--; moved = true; } break;
            case "down": if (bm.pointerRow < 1) { bm.pointerRow++; moved = true; } break;
            case "left": if (bm.pointerCol > 0) { bm.pointerCol--; moved = true; } break;
            case "right": if (bm.pointerCol < 1) { bm.pointerCol++; moved = true; } break;
        }
        if (moved) { bm.pointerAnimCounter = bm.POINTER_ANIM_SPEED; bm.pointerBounceCounter = 0; }
    }

    public void selectAction() {
        if (!bm.inBattle || !bm.battleAnimFinished) return;
        if (bm.showEnemyShinySparkle || bm.showPlayerShinySparkle) return;
        if (bm.dialogCharIndex < bm.wrappedDialogText.length()) {
            if (bm.waitingForNextDialog) {
                // Đang bị Pause ở cuối dòng -> Bấm C để nhảy qua dấu \n, cuộn dòng dưới lên
                bm.waitingForNextDialog = false;
                bm.dialogCharIndex++;
            } else {
                // Đang gõ lỡ dở -> Bấm C tua nhanh gõ vèo phát cho xong dòng hiện tại (đến dấu \n tiếp theo)
                int nextNewline = bm.wrappedDialogText.indexOf('\n', bm.dialogCharIndex);
                if (nextNewline != -1) {
                    // [ĐÃ SỬA LỖI KẸT]: Nếu con trỏ đang đứng ngay dấu xuống dòng, ép nó tiến lên 1 bước!
                    if (nextNewline == bm.dialogCharIndex) {
                        bm.dialogCharIndex++;
                    } else {
                        bm.dialogCharIndex = nextNewline;
                    }
                } else {
                    bm.dialogCharIndex = bm.wrappedDialogText.length();
                }
            }
            return;
        }

        if (bm.battleState == BattleState.TRAINER_INTRO) {
            bm.setDialog("%s %s sent out %s!", bm.enemyTrainer.trainerClass, bm.enemyTrainer.name, bm.enemyPokemon.base.name);
            bm.battleState = BattleState.INTRO;
            bm.nextState = BattleState.TRAINER_THROWING;
            bm.battleAnimFinished = false; bm.battleAnimCounter = 0; return;
        }

        if (bm.battleState == BattleState.WAIT_FOR_INPUT || bm.waitingForNextDialog) {
            if (bm.waitingForNextDialog) bm.waitingForNextDialog = false;

            // XỬ LÝ HỌC CHIÊU
            if (!bm.pendingMoves.isEmpty() &&
                    bm.nextState != BattleState.LEARNING_MOVE &&
                    bm.nextState != BattleState.LEARNING_MOVE_SELECT) {

                bm.stateAfterLearningMove = bm.nextState;
                bm.nextState = BattleState.LEARNING_MOVE;
            }
            if (bm.nextState == BattleState.LEARNING_MOVE) {
                int moveId = bm.pendingMoves.poll();
                Move newMove = MoveRegistry.getMove(moveId);
                if (newMove != null) {
                    int emptySlot = -1;
                    for (int i = 0; i < 4; i++) {
                        if (bm.playerPokemon.moves[i] == null) {
                            emptySlot = i; break;
                        }
                    }

                    if (emptySlot != -1) {
                        bm.playerPokemon.setMove(emptySlot, newMove);
                        bm.playerPokemon.currentPP[emptySlot] = newMove.maxPP;
                        bm.setDialog("%s learned %s!", bm.playerPokemon.base.name, newMove.name);
                        if (bm.pendingMoves.isEmpty()) bm.nextState = bm.stateAfterLearningMove;
                        else bm.nextState = BattleState.LEARNING_MOVE;
                    }
                    else {
                        bm.currentLearningMove = newMove;
                        bm.setDialog("%s wants to learn %s.\nBut it already knows 4 moves!", bm.playerPokemon.base.name, newMove.name);
                        bm.battleState = BattleState.WAIT_FOR_INPUT;
                        bm.nextState = BattleState.LEARNING_MOVE_SELECT;
                        return;
                    }
                }
                return;
            }
            else if (bm.nextState == BattleState.LEARNING_MOVE_SELECT){
                bm.battleState = BattleState.LEARNING_MOVE_SELECT;
                int bw = 230, bh = 55;
                bm.forgetMoveRects[0] = new Rectangle(40, 510, bw, bh);
                bm.forgetMoveRects[1] = new Rectangle(285, 510, bw, bh);
                bm.forgetMoveRects[2] = new Rectangle(40, 575, bw, bh);
                bm.forgetMoveRects[3] = new Rectangle(285, 575, bw, bh);
                bm.forgetMoveRects[4] = new Rectangle(525, 575, bw, bh);
                bm.setDialog("");
                return;
            }

            if (bm.nextState == BattleState.MAIN_MENU) {
                // =======================================================
                // [AUTO-PLAY]: BỎ QUA MENU NẾU ĐANG BỊ KHÓA CHIÊU HOẶC GỒNG
                // Ép người chơi dùng Rollout, Ice Ball, Fly, Dig... liên tục
                // =======================================================
                if (bm.playerPokemon.isLockedInMove && bm.playerPokemon.lockedMove != null) {
                    bm.lockedPlayerMove = bm.playerPokemon.lockedMove;
                    bm.lockedEnemyMove = getEnemyRandomMove();
                    setupTurnOrder();
                    return;
                }
                if (bm.playerPokemon.isCharging && bm.playerPokemon.lastUsedMove != null) {
                    bm.lockedPlayerMove = bm.playerPokemon.lastUsedMove;
                    bm.lockedEnemyMove = getEnemyRandomMove();
                    setupTurnOrder();
                    return;
                }
                if (bm.playerPokemon.isRecharging && bm.playerPokemon.lastUsedMove != null) {
                    // Gán lại chiêu cũ để AttackHandler có thông tin, nhưng nó sẽ bị chặn lại bởi cờ isRecharging
                    bm.lockedPlayerMove = bm.playerPokemon.lastUsedMove;
                    bm.lockedEnemyMove = getEnemyRandomMove();
                    setupTurnOrder();
                    return;
                }
                if (bm.playerPokemon.isBiding && bm.playerPokemon.lastUsedMove != null) {
                    bm.lockedPlayerMove = bm.playerPokemon.lastUsedMove;
                    bm.lockedEnemyMove = getEnemyRandomMove();
                    setupTurnOrder();
                    return;
                }

                bm.setDialog("ACTION_SELECT", bm.playerPokemon.base.name);
                bm.battleState = BattleState.MAIN_MENU;
            }
            else if (bm.nextState == BattleState.TRAINER_THROWING) {
                bm.setDialog("SEND_OUT", bm.playerPokemon.base.name);
                bm.battleState = BattleState.TRAINER_THROWING;
                bm.nextState = BattleState.MAIN_MENU;
                bm.throwFrame = 0; bm.throwCounter = 0;
                resolveSwitchInAbilities();
            }
            else if (bm.nextState == BattleState.PLAYER_SEND_NEXT) {
                bm.battleState = BattleState.PLAYER_SEND_NEXT;
                bm.nextState = BattleState.MAIN_MENU;
                bm.throwFrame = 5;
                bm.throwCounter = 0;
                bm.isPlayerPokemonOut = false;
                resolveSwitchInAbilities();
            }
            else if (bm.nextState == BattleState.ENEMY_ATTACKING) {
                if (bm.enemyPokemon.currentHp > 0 && bm.playerPokemon.currentHp > 0) {
                    performAttack(bm, bm.enemyPokemon, bm.playerPokemon, bm.lockedEnemyMove, false);
                } else {
                    bm.battleState = BattleState.WAIT_FOR_INPUT;
                    bm.nextState = BattleState.FAINT_SEQ;
                }
            }
            else if (bm.nextState == BattleState.PLAYER_ATTACKING) {
                if (bm.playerPokemon.currentHp > 0 && bm.enemyPokemon.currentHp > 0) {
                    performAttack(bm, bm.playerPokemon, bm.enemyPokemon, bm.lockedPlayerMove, true);
                } else {
                    bm.battleState = BattleState.WAIT_FOR_INPUT;
                    bm.nextState = BattleState.FAINT_SEQ;
                }
            }
            else if (bm.nextState == BattleState.FAINT_SEQ) { if (bm.targetEnemyHp == 0) bm.setDialog("FAINT_ENEMY", bm.enemyPokemon.base.name); else bm.setDialog("FAINT_PLAYER", bm.playerPokemon.base.name); bm.battleState = BattleState.FAINT_SEQ; }
            else if (bm.nextState == BattleState.EXP_GAIN) { bm.setDialog("GAIN_EXP", bm.playerPokemon.base.name, bm.gainedExp); bm.battleState = BattleState.EXP_GAIN; }
            else if (bm.nextState == BattleState.MONEY_GAIN) { bm.setDialog("GAIN_MONEY", bm.gainedMoney); bm.battleState = BattleState.MONEY_GAIN; }
            else if (bm.nextState == BattleState.BATTLE_END) {
                boolean hack = GameConfig.getBoolean("show_pokemon_caught", bm.justCaughtThisBattle);
                if (hack) {
                    bm.gp.pokemonToShowAfterBattle = bm.enemyPokemon;
                    bm.justCaughtThisBattle = false;
                }

                if (bm.hasEvolvedThisBattle) {
                    bm.gp.player.party.pokedexCaught[bm.playerPokemon.base.id] = true;
                    bm.gp.player.party.saveParty();
                }
                bm.exitBattle();
            }
            else if (bm.nextState == BattleState.EVOLVE_START) { bm.battleState = BattleState.EVOLVE_START; bm.oldBaseForAnim = bm.playerPokemon.base; bm.newBaseForAnim = PokemonPokedex.getBase(bm.playerPokemon.base.evolveToId); bm.evolveAnimCounter = 0; bm.evolveWhiteScreenAlpha = 0f; }
            else if (bm.nextState == BattleState.ENEMY_SEND_NEXT) {
                bm.setDialog("Opponent sent out %s!", bm.enemyPokemon.base.name);
                bm.battleState = BattleState.ENEMY_SEND_NEXT;
                bm.nextState = BattleState.MAIN_MENU;
                resolveSwitchInAbilities();
            }
            else if (bm.nextState == BattleState.SKILL_MENU) { bm.battleState = BattleState.SKILL_MENU; }
            else if (bm.nextState == BattleState.END_TURN_EFFECTS) { bm.battleState = BattleState.END_TURN_EFFECTS; }
            else if (bm.nextState == BattleState.PARTY_SCREEN) { bm.battleState = BattleState.PARTY_SCREEN; bm.setDialog(""); bm.pointerCol = 0; bm.pointerRow = 0; }
            else if (bm.nextState == BattleState.REVERT_TRANSFORM) { bm.battleState = BattleState.REVERT_TRANSFORM; }
            return;
        }

        // --- XỬ LÝ MENU CHÍNH ---
        if (bm.battleState == BattleState.MAIN_MENU) {
            if (bm.dialogCharIndex < bm.wrappedDialogText.length()) return;
            int pointerIndex = (bm.pointerRow * 2) + bm.pointerCol;
            switch (pointerIndex) {
                case 0:
                    // =======================================================
                    // [THÊM MỚI] CHECK GỒNG CHIÊU (CHARGE MOVES)
                    // Nếu đang gồng, bấm FIGHT sẽ bỏ qua bảng chọn Skill và bắn luôn!
                    // =======================================================
                    if (bm.playerPokemon.isCharging && bm.playerPokemon.lastUsedMove != null) {
                        bm.lockedPlayerMove = bm.playerPokemon.lastUsedMove;
                        bm.lockedEnemyMove = getEnemyRandomMove();
                        setupTurnOrder();
                        break;
                    }
                    if (bm.playerPokemon.isBiding && bm.playerPokemon.lastUsedMove != null) {
                        bm.lockedPlayerMove = bm.playerPokemon.lastUsedMove;
                        bm.lockedEnemyMove = getEnemyRandomMove();
                        setupTurnOrder();
                        break;
                    }
                    // =======================================================
                    // CHECK VỠ ENCORE NẾU CHIÊU BỊ ÉP ĐÃ HẾT PP
                    // =======================================================
                    if (bm.playerPokemon.encoreTurns > 0) {
                        int eIdx = -1;
                        for(int i = 0; i < 4; i++) {
                            if(bm.playerPokemon.moves[i] == bm.playerPokemon.encoredMove) { eIdx = i; break; }
                        }
                        if (eIdx == -1 || bm.playerPokemon.currentPP[eIdx] <= 0) {
                            bm.playerPokemon.encoreTurns = 0;
                            bm.playerPokemon.encoredMove = null;
                        }
                    }

                    boolean hasPP = false;
                    for (int i = 0; i < 4; i++) { if (bm.playerPokemon.moves[i] != null && bm.playerPokemon.currentPP[i] > 0) { hasPP = true; break; } }
                    if (!hasPP) {
                        bm.lockedPlayerMove = MoveRegistry.getMove(165); // Struggle
                        bm.lockedEnemyMove = getEnemyRandomMove(); // [NÂNG CẤP] Gọi hàm an toàn
                        setupTurnOrder();
                    } else {
                        bm.battleState = BattleState.SKILL_MENU; bm.pointerCol = 0; bm.pointerRow = 0; bm.currentDrawX = 0;
                    }
                    break;
                case 1:
                    bm.lockedPlayerMove = null;
                    if (bm.isTrainerBattle) { bm.setDialog("You can't catch another foe's Pokemon!"); return; }
                    bm.setDialog("THROW_BALL"); bm.battleState = BattleState.CATCH_TRAINER_THROWING;
                    bm.throwFrame = 0; bm.throwCounter = 0; bm.isPlayerPokemonOut = false; bm.catchTimer = 0; bm.catchShakeCount = 0; bm.catchBallAngle = 0f; bm.catchBallFrame = 0; bm.catchFlashAlpha = 0f; bm.catchStarYOffset = 0f; bm.catchStarAlpha = 1f; bm.catchBallFade = 1f; bm.isEnemyInBall = false;
                    int catchValue = ((3 * bm.enemyPokemon.maxHp - 2 * bm.enemyPokemon.currentHp) * bm.enemyPokemon.catchRate) / (3 * bm.enemyPokemon.maxHp);
                    bm.willCatch = (new java.util.Random().nextInt(256) <= catchValue);
                    break;
                case 2:
                    bm.lockedPlayerMove = null;
                    // Xóa trắng hộp thoại để lấy chỗ trống vẽ bảng Party
                    bm.setDialog("");

                    // Chuyển trạng thái sang màn hình Party
                    bm.battleState = BattleState.PARTY_SCREEN;

                    // Reset lại con trỏ về ô đầu tiên
                    bm.pointerCol = 0;
                    bm.pointerRow = 0;
                    break;
                case 3: // RUN
                    bm.lockedPlayerMove = null;
                    if (bm.isTrainerBattle) {
                        bm.setDialog("No! There's no running from a Trainer battle!");
                        return;
                    }

                    boolean canRunAway = false;
                    int pAbId = (bm.playerPokemon.ability != null) ? bm.playerPokemon.ability.id : -1;

                    if (pAbId == 204) canRunAway = true; // Run Away Ability
                    else if (GameUtils.randomIntWithTarget(256) > bm.enemyPokemon.runAwayRate) canRunAway = true;

                    if (canRunAway) {
                        if (pAbId == 204)
                            bm.setDialog(bm.playerPokemon.base.name + " fled using Run Away!");
                        else
                            bm.setDialog("Got away safely!");

                        if (bm.playerPokemon.isTransformed|| bm.playerPokemon.hasSubstitute) {
                            bm.battleState = BattleState.WAIT_FOR_INPUT;
                            bm.nextState = BattleState.REVERT_TRANSFORM;
                            bm.revertAnimCounter = -1; // Tín hiệu -1 để báo chạy trốn!
                        } else {
                            bm.battleState = BattleState.RUN_AWAY; // Bình thường thì chạy luôn
                        }
                    }
                    else {
                        bm.setDialog("Can't escape!");
                        bm.battleState = BattleState.WAIT_FOR_INPUT;

                        // [NÂNG CẤP] Gọi hàm an toàn, đảm bảo nó bốc đúng chiêu của nó
                        bm.lockedEnemyMove = getEnemyRandomMove();

                        bm.isPlayerFirstThisTurn = false;
                        bm.nextState = BattleState.ENEMY_ATTACKING;
                    }
                    break;
            }
            return;
        }

        // --- XỬ LÝ KHI CHỌN CHIÊU TRONG SKILL MENU ---
        if (bm.battleState == BattleState.SKILL_MENU) {
            int pointerIndex = (bm.pointerRow * 2) + bm.pointerCol;
            Move selectedMove = bm.playerPokemon.moves[pointerIndex];

            if (selectedMove == null) return;

            // =======================================================
            // CHECK ENCORE: ÉP NGƯỜI CHƠI PHẢI BẤM ĐÚNG CHIÊU
            // =======================================================
            if (bm.playerPokemon.encoreTurns > 0 && bm.playerPokemon.encoredMove != null) {
                if (selectedMove != bm.playerPokemon.encoredMove) {
                    bm.setDialog("%s must use %s because of Encore!", bm.playerPokemon.base.name, bm.playerPokemon.encoredMove.name);
                    bm.battleState = BattleState.WAIT_FOR_INPUT;
                    bm.nextState = BattleState.SKILL_MENU; // Đuổi về bắt chọn lại cho đúng
                    return;
                }
            }

            // =======================================================
            // CHECK XEM CHIÊU CÓ ĐANG BỊ DISABLE KHÔNG?
            // =======================================================
            if (selectedMove == bm.playerPokemon.disabledMove) {
                bm.setDialog("%s is disabled!", selectedMove.name);
                bm.battleState = BattleState.WAIT_FOR_INPUT;
                bm.nextState = BattleState.SKILL_MENU; // Đuổi về bắt chọn lại
                return;
            }

            if (bm.playerPokemon.currentPP[pointerIndex] > 0) {
                bm.playerPokemon.currentPP[pointerIndex]--; // Trừ PP
                bm.lockedPlayerMove = selectedMove;

                // [NÂNG CẤP] Gọi hàm an toàn, chặn hoàn toàn vụ bốc nhầm chiêu rác
                bm.lockedEnemyMove = getEnemyRandomMove();

                setupTurnOrder(); // Tính toán ai đi trước
            } else {
                bm.setDialog("There's no PP left for this move!");
                bm.battleState = BattleState.WAIT_FOR_INPUT;
                bm.nextState = BattleState.SKILL_MENU;
            }
        }
    }

    /// =======================================================
    /// Hàm AI tự động chọn chiêu (Đã nâng cấp Bộ Não)
    /// =======================================================
    public Move getEnemyRandomMove() {
        // Vẫn giữ lại phần ép dùng chiêu nếu đang gồng / khóa
        if (bm.enemyPokemon.isLockedInMove && bm.enemyPokemon.lockedMove != null) return bm.enemyPokemon.lockedMove;
        if (bm.enemyPokemon.isCharging && bm.enemyPokemon.lastUsedMove != null) return bm.enemyPokemon.lastUsedMove;
        if (bm.enemyPokemon.isBiding && bm.enemyPokemon.lastUsedMove != null) return bm.enemyPokemon.lastUsedMove;
        if (bm.enemyPokemon.encoreTurns > 0 && bm.enemyPokemon.encoredMove != null) {
            boolean hasPP = false;
            for (int i = 0; i < 4; i++) {
                if (bm.enemyPokemon.moves[i] == bm.enemyPokemon.encoredMove && bm.enemyPokemon.currentPP[i] > 0) {
                    hasPP = true; break;
                }
            }
            if (hasPP) return bm.enemyPokemon.encoredMove;
            else { bm.enemyPokemon.encoreTurns = 0; bm.enemyPokemon.encoredMove = null; }
        }

        // =======================================================
        // GỌI BỘ NÃO AI LÊN ĐỂ ĐÁNH GIÁ VÀ CHỌN CHIÊU / ĐỔI THÚ
        // =======================================================
        // 1. Hỏi ý kiến AI xem có nên bỏ chạy đổi con khác không?
        Pokemon bestSwitch = EnemyAI.getBestSwitchCandidate(bm, bm.enemyPokemon, bm.playerPokemon);
        if (bestSwitch != null) {
            bm.pendingSwitchMon = bestSwitch; // Gán sẵn con sẽ được lôi ra
            return MoveRegistry.getMove(100); // Mượn tạm Teleport để kích hoạt luồng Switch
        }

        // =======================================================
        // GỌI BỘ NÃO AI LÊN ĐỂ ĐÁNH GIÁ VÀ CHỌN CHIÊU
        // =======================================================
        return EnemyAI.getBestMove(bm, bm.enemyPokemon, bm.playerPokemon);
    }

    // =================================================================
    // HÀM XỬ LÝ ĐẶC TÍNH KHI RA SÂN (ÁP DỤNG LUẬT THỜI TIẾT)
    // =================================================================
    public void resolveSwitchInAbilities() {
        if (bm.playerPokemon == null || bm.enemyPokemon == null) return;

        int playerSpeed = getActualSpeed(bm.playerPokemon);
        int enemySpeed = getActualSpeed(bm.enemyPokemon);

        int pAbId = (bm.playerPokemon.ability != null) ? bm.playerPokemon.ability.id : -1;
        int eAbId = (bm.enemyPokemon.ability != null) ? bm.enemyPokemon.ability.id : -1;

        AbilityLogic pLogic = AbilityRegistry.getLogic(pAbId);
        AbilityLogic eLogic = AbilityRegistry.getLogic(eAbId);

        // Nhanh chạy trước, Chậm chạy sau đè lên!
        if (playerSpeed > enemySpeed) {
            pLogic.onSwitchIn(bm.playerPokemon, bm.enemyPokemon, bm);
            eLogic.onSwitchIn(bm.enemyPokemon, bm.playerPokemon, bm);
        }
        else if (enemySpeed > playerSpeed) {
            eLogic.onSwitchIn(bm.enemyPokemon, bm.playerPokemon, bm);
            pLogic.onSwitchIn(bm.playerPokemon, bm.enemyPokemon, bm);
        }
        else {
            // Tốc độ bằng nhau -> Random 50/50
            if (new java.util.Random().nextBoolean()) {
                pLogic.onSwitchIn(bm.playerPokemon, bm.enemyPokemon, bm);
                eLogic.onSwitchIn(bm.enemyPokemon, bm.playerPokemon, bm);
            } else {
                eLogic.onSwitchIn(bm.enemyPokemon, bm.playerPokemon, bm);
                pLogic.onSwitchIn(bm.playerPokemon, bm.enemyPokemon, bm);
            }
        }
    }

    // =================================================================
    // HÀM TÍNH TOÁN TURN ORDER (TỐC ĐỘ + PRIORITY)
    // =================================================================
    private void setupTurnOrder() {
        bm.playerPokemon.isProtected = false;
        bm.enemyPokemon.isProtected = false;

        int pPriority = bm.lockedPlayerMove.priority;
        int ePriority = bm.lockedEnemyMove.priority;

        // =======================================================
        // [HACK ƯU TIÊN] ÉP KẺ ĐỊCH ĐI TRƯỚC NẾU AI CHỌN SWITCH
        // Đổi tướng luôn có priority +6 (nhanh hơn mọi chiêu đấm)
        // =======================================================
        if (bm.pendingSwitchMon != null && bm.lockedEnemyMove.id == 100) {
            ePriority = 6;
        }

        if (pPriority > ePriority) {
            bm.isPlayerFirstThisTurn = true;
        } else if (ePriority > pPriority) {
            bm.isPlayerFirstThisTurn = false;
        } else {
            int pSpeed = getActualSpeed(bm.playerPokemon);
            int eSpeed = getActualSpeed(bm.enemyPokemon);

            if (pSpeed > eSpeed) bm.isPlayerFirstThisTurn = true;
            else if (eSpeed > pSpeed) bm.isPlayerFirstThisTurn = false;
            else bm.isPlayerFirstThisTurn = new java.util.Random().nextBoolean();
        }

        if (bm.isPlayerFirstThisTurn) {
            performAttack(bm, bm.playerPokemon, bm.enemyPokemon, bm.lockedPlayerMove, true);
        } else {
            performAttack(bm, bm.enemyPokemon, bm.playerPokemon, bm.lockedEnemyMove, false);
        }

        bm.pointerCol = 0;
        bm.pointerRow = 0;
    }

    // Tính tốc độ thực tế (Bao gồm Bậc tốc độ, Tê Liệt và ABILITY)
    private int getActualSpeed(Pokemon p) {
        int speed = p.statSpd;
        int stage = p.spdStage;
        double multiplier = 1.0;

        // 1. Tính bậc tốc độ (Stage)
        if (stage > 0) multiplier = (2.0 + stage) / 2.0;
        else if (stage < 0) multiplier = 2.0 / (2.0 + Math.abs(stage));

        // 2. Tính Tê liệt giảm 50% tốc độ
        if (p.status == StatusCondition.PARALYZE) multiplier *= 0.5;

        // 3. TÍNH ABILITY BẰNG SYSTEM ĐÃ ĐƯỢC ĐĂNG KÝ TRONG AbilityRegistry
        float currentSpeed = (float)(speed * multiplier);
        if (p.ability != null) {
            // [BUFF Ở ĐÂY] Sand Rush sẽ tự động nhảy vào x2 tốc độ thông qua lệnh này!
            currentSpeed = AbilityRegistry.getLogic(p.ability.id).onModifyStat(p, "speed", currentSpeed, bm);
        }

        return Math.max(1, (int)currentSpeed);
    }

    public void cancelAction() {
        if (!bm.inBattle || !bm.battleAnimFinished) return;
        if (bm.battleState == BattleState.SKILL_MENU) {
            bm.battleState = BattleState.MAIN_MENU;
            bm.pointerCol = 0; bm.pointerRow = 0; bm.currentDrawX = 0;
        }
    }
}