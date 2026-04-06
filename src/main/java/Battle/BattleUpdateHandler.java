package Battle;

import Pokemon.Pokemon;
import Pokemon.EvolveCondition;
import Pokemon.StatusCondition;
import Pokemon.AbilityManager;
import Pokemon.PokemonBase;
import Pokemon.AbilityLogic;
import Pokemon.AbilityRegistry;
import Pokemon.PokemonType;
import Pokemon.Move;
import Pokemon.MoveRegistry;
import utils.GameUtils;

import java.awt.*;

public class BattleUpdateHandler {
    BattleManager bm;

    public BattleUpdateHandler(BattleManager bm) {
        this.bm = bm;
    }

    // ĐÂY LÀ HÀM UPDATE Y NGUYÊN CỦA BẠN, CHỈ THÊM CHỮ "bm." PHÍA TRƯỚC CÁC BIẾN
    public void update() {
        if (bm.isEncountering) {
            bm.encounterCounter++;
            if (bm.encounterCounter <= 60) bm.transitionAlpha = ((bm.encounterCounter / 10) % 2 == 0) ? 0.4f : 0f;
            else if (bm.encounterCounter <= 90) { bm.transitionAlpha += (1.0f / 30f); if (bm.transitionAlpha > 1f) bm.transitionAlpha = 1f; }
            else if (bm.encounterCounter <= 120) {
                if (bm.encounterCounter == 91) bm.inBattle = true;
                bm.transitionAlpha -= (1.0f / 30f); if (bm.transitionAlpha < 0f) bm.transitionAlpha = 0f;
            } else { bm.isEncountering = false; bm.transitionAlpha = 0f; }
            return;
        }

        if (bm.isExitingBattle) {
            bm.exitCounter++;

            // Nửa đầu (Frame 1-15): Màn hình tối dần (Fade-out trận đấu)
            if (bm.exitCounter <= 15) {
                bm.transitionAlpha += (1.0f / 15f);
                if (bm.transitionAlpha > 1f) bm.transitionAlpha = 1f;
            }
            // Nửa sau (Frame 16-30): Màn hình sáng dần (Fade-in ra Map)
            else if (bm.exitCounter <= 30) {

                // --- THỜI ĐIỂM VÀNG: MÀN HÌNH ĐEN THUI 100% ---
                if (bm.exitCounter == 16) {
                    bm.inBattle = false;
                    bm.battleAnimFinished = false;
                    bm.battleAnimCounter = 0;
                    bm.pointerCol = 0;
                    bm.pointerRow = 0;

                    // [THÊM 1 DÒNG NÀY Ở ĐÂY]: Hốt sạch rác khi thợ vẽ đã nghỉ việc!
                    bm.cleanUpBattleData();

                    if (bm.isBlackedOut) {
                        bm.gp.player.blackOutAndHeal();
                    }
                }
                // ----------------------------------------------

                bm.transitionAlpha -= (1.0f / 15f);
                if (bm.transitionAlpha < 0f) bm.transitionAlpha = 0f;
            }
            else {
                bm.isExitingBattle = false;
                bm.transitionAlpha = 0f;
            }
            return;
        }

        if (bm.inBattle && !bm.battleAnimFinished) {
            bm.battleAnimCounter++;
            if (bm.battleAnimCounter >= 210) {
                bm.battleAnimFinished = true;

                if (bm.battleState == BattleState.INTRO_SWITCH) {
                    bm.setDialog("Go! %s!", bm.playerPokemon.base.name);
                    bm.waitingForNextDialog = false;
                    bm.battleState = BattleState.WAIT_FOR_INPUT;
                    bm.nextState = BattleState.TRAINER_THROWING;
                }
                else if (bm.battleState == BattleState.ENEMY_SEND_NEXT) {
                    bm.setDialog("Opponent sent out %s!", bm.enemyPokemon.base.name);
                    bm.waitingForNextDialog = false;
                    bm.battleState = BattleState.WAIT_FOR_INPUT;
                    bm.nextState = BattleState.MAIN_MENU;
                }
            }
            return;
        }

        if (bm.inBattle && bm.battleAnimFinished) {
            if (bm.battleState == BattleState.REVERT_TRANSFORM) {

                // Xác định hướng đi dựa trên dấu của biến đếm (Âm = Chạy, Dương = Nhận EXP)
                boolean isRunningAway = (bm.revertAnimCounter < 0);

                // Nếu chạy thì đếm lùi (-1, -2...), nếu EXP thì đếm tới (1, 2...)
                if (isRunningAway) bm.revertAnimCounter--;
                else bm.revertAnimCounter++;

                // Lấy trị tuyệt đối để check Frame cho dễ
                int currentFrame = Math.abs(bm.revertAnimCounter);

                if (currentFrame == 30) {
                    bm.playerPokemon.resetVolatileStatuses(); // Lột xác ngay lúc chớp sáng
                }
                if (currentFrame >= 60) {
                    // Flash tan đi -> Tự động phân luồng đích đến
                    if (isRunningAway) {
                        bm.battleState = BattleState.RUN_AWAY;
                    } else {
                        // [QUAN TRỌNG]: Tự động nạp câu thoại nhận EXP vào để máy chữ chạy
                        bm.setDialog("GAIN_EXP", bm.playerPokemon.base.name, bm.gainedExp);
                        bm.battleState = BattleState.EXP_GAIN;
                    }
                    bm.revertAnimCounter = 0; // Dọn rác
                }
                return; // Khóa màn hình không cho các Update khác chạy đè
            }

            if (bm.battleState == BattleState.LEARNING_MOVE_SELECT || bm.battleState == BattleState.LEARNING_MOVE_CONFIRM) {
                if (bm.gp.mouseH.mousePressed) {
                    Point mouse = bm.gp.getMousePosition();
                    if (mouse != null) {
                        if (bm.battleState == BattleState.LEARNING_MOVE_SELECT) {
                            for (int i = 0; i < 5; i++) {
                                if (bm.forgetMoveRects[i].contains(mouse)) {
                                    if (i < 4 && bm.playerPokemon.moves[i] != null && bm.playerPokemon.moves[i].isHM) {
                                    } else {
                                        bm.selectedMoveToForget = i;
                                        bm.battleState = BattleState.LEARNING_MOVE_CONFIRM;
                                    }
                                    break;
                                }
                            }
                        }
                        else if (bm.battleState == BattleState.LEARNING_MOVE_CONFIRM) {
                            if (bm.btnYesRect.contains(mouse)) {
                                if (bm.selectedMoveToForget < 4) {
                                    Move oldMove = bm.playerPokemon.moves[bm.selectedMoveToForget];
                                    bm.playerPokemon.setMove(bm.selectedMoveToForget, bm.currentLearningMove);
                                    bm.playerPokemon.currentPP[bm.selectedMoveToForget] = bm.currentLearningMove.maxPP;
                                    bm.setDialog("1, 2, and... Poof!\n%s forgot %s and learned %s!", bm.playerPokemon.base.name, oldMove.name, bm.currentLearningMove.name);
                                } else {
                                    bm.setDialog("%s gave up on learning %s.", bm.playerPokemon.base.name, bm.currentLearningMove.name);
                                }

                                bm.battleState = BattleState.WAIT_FOR_INPUT;
                                if (bm.pendingMoves.isEmpty()) bm.nextState = bm.stateAfterLearningMove;
                                else bm.nextState = BattleState.LEARNING_MOVE;

                            } else if (bm.btnNoRect.contains(mouse)) {
                                bm.battleState = BattleState.LEARNING_MOVE_SELECT;
                            }
                        }
                    }
                    bm.gp.mouseH.mousePressed = false;
                }
                return;
            }

            bm.pointerBounceCounter++;

            if ((bm.battleState == BattleState.INTRO || bm.battleState == BattleState.ENEMY_SEND_NEXT) && bm.enemyPokemon.isShiny) {
                bm.showEnemyShinySparkle = true;
                bm.enemyShinyCounter++;
                if (bm.enemyShinyCounter >= 60) {
                    bm.showEnemyShinySparkle = false;
                }
            }

            if ((bm.battleState == BattleState.TRAINER_THROWING || bm.battleState == BattleState.PLAYER_SEND_NEXT)
                    && bm.isPlayerPokemonOut && bm.playerPokemon.isShiny) {
                bm.showPlayerShinySparkle = true;
                bm.playerShinyCounter++;
                if (bm.playerShinyCounter < 60) {
                    bm.waitingForNextDialog = true;
                } else {
                    bm.showPlayerShinySparkle = false;
                    bm.waitingForNextDialog = false;
                    bm.battleState = BattleState.WAIT_FOR_INPUT;

                    // =======================================================
                    // [LOGIC MẤT LƯỢT CHO SHINY]: Giống hệt ở trên
                    // =======================================================
                    if (bm.lockedEnemyMove != null) {
                        bm.nextState = BattleState.ENEMY_ATTACKING;
                    } else {
                        bm.nextState = BattleState.MAIN_MENU;
                    }
                }
            }

            if (!bm.isPlayingMoveAnim) {

                if (bm.damageDisplayDelay > 0) {
                    bm.damageDisplayDelay--; // Đếm lùi từ 30 về 0
                }
                else {
                    if (bm.isEnemyHit) {
                        bm.enemyHitCounter++;
                        if (bm.enemyHitCounter > 40) {
                            bm.isEnemyHit = false;
                            bm.enemyHitCounter = 0;
                        }
                    }
                    if (bm.isPlayerHit) {
                        bm.playerHitCounter++;
                        if (bm.playerHitCounter > 40) {
                            bm.isPlayerHit = false;
                            bm.playerHitCounter = 0;
                        }
                    }

                    int speed = 10;
                    int deltaTime = 60 * speed;
                    // --- Trừ máu động (Ép thời gian tụt máu tối đa chỉ mất 0.5s) ---
                    if (bm.enemyPokemon.currentHp > bm.targetEnemyHp) {
                        int step = Math.max(1, (bm.enemyPokemon.currentHp - bm.targetEnemyHp) / deltaTime);
                        bm.enemyPokemon.currentHp -= step;
                        if (bm.enemyPokemon.currentHp < bm.targetEnemyHp) bm.enemyPokemon.currentHp = bm.targetEnemyHp;
                    }
                    if (bm.playerPokemon.currentHp > bm.targetPlayerHp) {
                        int step = Math.max(1, (bm.playerPokemon.currentHp - bm.targetPlayerHp) / deltaTime);
                        bm.playerPokemon.currentHp -= step;
                        if (bm.playerPokemon.currentHp < bm.targetPlayerHp)
                            bm.playerPokemon.currentHp = bm.targetPlayerHp;
                    }

                    if (bm.playerPokemon.isTransformed && bm.playerPokemon.transformBackup != null) {
                        bm.playerPokemon.transformBackup.currentHp = bm.playerPokemon.currentHp;
                    }
                    if (bm.enemyPokemon.isTransformed && bm.enemyPokemon.transformBackup != null) {
                        bm.enemyPokemon.transformBackup.currentHp = bm.enemyPokemon.currentHp;
                    }

                    // --- Bơm máu động (Khi dùng chiêu hồi phục/hút máu) ---
                    if (bm.enemyPokemon.currentHp < bm.targetEnemyHp) {
                        int step = Math.max(1, (bm.targetEnemyHp - bm.enemyPokemon.currentHp) / deltaTime);
                        bm.enemyPokemon.currentHp += step;
                        if (bm.enemyPokemon.currentHp > bm.targetEnemyHp) bm.enemyPokemon.currentHp = bm.targetEnemyHp;
                    }
                    if (bm.playerPokemon.currentHp < bm.targetPlayerHp) {
                        int step = Math.max(1, (bm.targetPlayerHp - bm.playerPokemon.currentHp) / deltaTime);
                        bm.playerPokemon.currentHp += step;
                        if (bm.playerPokemon.currentHp > bm.targetPlayerHp)
                            bm.playerPokemon.currentHp = bm.targetPlayerHp;
                    }
                }
            }


            if (bm.battleState == BattleState.EXP_ANIMATING) {
                if (bm.playerPokemon.currentExp < bm.targetExp) {
                    // =======================================================
                    // [ĐÃ SỬA] THUẬT TOÁN TĂNG TỐC ĐỘ THANH EXP ĐỘNG (DYNAMIC SPEED)
                    // =======================================================
                    // Tính tổng lượng EXP cần nhận thêm trong đợt này
                    int totalExpToGain = bm.targetExp - bm.playerPokemon.currentExp;

                    // Chia tốc độ sao cho không bao giờ vượt quá 60 frame (1 giây) để lấp đầy thanh
                    // Lấy số lớn hơn giữa 1% tổng exp và con số 4 cũ của sếp (để đảm bảo nhích ít nhất 4 điểm)
                    int dynamicExpStep = Math.max(4, totalExpToGain / 60);

                    bm.playerPokemon.currentExp += dynamicExpStep;

                    if (bm.playerPokemon.currentExp > bm.targetExp) {
                        bm.playerPokemon.currentExp = bm.targetExp;
                    }
                    if (bm.playerPokemon.currentExp >= bm.playerPokemon.expToNextLevel) {
                        bm.playerPokemon.currentExp = bm.playerPokemon.expToNextLevel;
                        bm.battleState = BattleState.LEVEL_UP_ANIMATING;
                        bm.levelUpBlinkCounter = 0;
                        bm.showLevelUpBlink = true;
                    }
                }
                else if (bm.playerPokemon.currentExp == bm.targetExp) {
                    bm.waitingForNextDialog = true;

                    if (!bm.hasEvolvedThisBattle &&
                            !bm.playerPokemon.isTransformed &&
                            bm.playerPokemon.base.evolveToId != -1 &&
                            bm.playerPokemon.base.evolveCondition == EvolveCondition.LEVEL_UP &&
                            bm.playerPokemon.level >= bm.playerPokemon.base.evolveLevel) {

                        bm.setDialog("What? %s is evolving!", bm.playerPokemon.base.name);
                        bm.battleState = BattleState.WAIT_FOR_INPUT;
                        bm.nextState = BattleState.EVOLVE_START;
                    }
                    else {
                        if (bm.isTrainerBattle && bm.enemyTrainer.getFirstAlivePokemon() == null) {
                            bm.enemyTrainer.isDefeated = true;
                            bm.gp.trainerM.saveTrainersState();
                            bm.nextState = BattleState.MONEY_GAIN;
                        } else if (bm.enemyTrainer.getFirstAlivePokemon() == null){
                            bm.nextState = BattleState.BATTLE_END;
                        } else {
                            Pokemon nextEnemy = bm.enemyTrainer.getFirstAlivePokemon();
                            bm.enemyPokemon = nextEnemy;
                            bm.enemyPokemon.resetVolatileStatuses();
                            bm.targetEnemyHp = nextEnemy.currentHp;

                            if (!bm.gp.player.party.pokedexSeen[nextEnemy.base.id]) {
                                bm.gp.player.party.pokedexSeen[nextEnemy.base.id] = true;
                                bm.gp.player.party.saveParty();
                            }

                            bm.isEnemyFainting = false;
                            bm.enemyFaintCounter = 0;
                            bm.showEnemyShinySparkle = false;
                            bm.enemyShinyCounter = 0;
                            bm.isEnemyCaught = bm.gp.player.party.pokedexCaught[bm.enemyPokemon.base.id];

                            double a = bm.isTrainerBattle ? 1.5 : 1.0;
                            int b = bm.enemyPokemon.base.baseExp;
                            int L = bm.enemyPokemon.level;
                            bm.gainedExp = (int) ((a * b * L) / 7.0);
                            if (bm.gainedExp <= 0) bm.gainedExp = 1;

                            bm.currentDialogText = "";
                            bm.wrappedDialogText = "";
                            bm.dialogCharIndex = 0;

                            bm.battleState = BattleState.ENEMY_SEND_NEXT;
                            bm.battleAnimFinished = false;
                            bm.battleAnimCounter = 0;
                        }
                    }
                }
            }

            if (bm.battleState == BattleState.LEVEL_UP_ANIMATING) {
                bm.levelUpBlinkCounter++;
                if (bm.levelUpBlinkCounter % 8 == 0) { bm.showLevelUpBlink = !bm.showLevelUpBlink; }
                if (bm.levelUpBlinkCounter > 60) {
                    int oldMaxHp = bm.playerPokemon.maxHp;
                    int oldLevel = bm.playerPokemon.level;
                    bm.playerPokemon.level++;
                    bm.checkNewMoves(oldLevel, bm.playerPokemon.level);
                    bm.playerPokemon.calculateStats();

                    int hpGained = bm.playerPokemon.maxHp - oldMaxHp;
                    bm.playerPokemon.currentHp += hpGained;
                    bm.targetPlayerHp += hpGained;

                    PokemonBase actualBase = (bm.playerPokemon.isTransformed && bm.playerPokemon.transformBackup != null) ? bm.playerPokemon.transformBackup.base : bm.playerPokemon.base;

                    int excessExp = bm.targetExp - bm.playerPokemon.expToNextLevel;
                    int expCurrentLv = actualBase.growthRate.getExpForLevel(bm.playerPokemon.level);
                    int expNextLv = actualBase.growthRate.getExpForLevel(bm.playerPokemon.level + 1);
                    bm.playerPokemon.expToNextLevel = expNextLv - expCurrentLv;

                    bm.playerPokemon.currentExp = 0;
                    bm.targetExp = excessExp;

                    bm.battleState = BattleState.EXP_ANIMATING;
                    bm.showLevelUpBlink = false;
                }
            }
            if (bm.battleState == BattleState.EVOLVE_ANIM) {
                bm.evolveAnimCounter++;

                if (bm.evolveAnimCounter < 120) {
                    if (bm.evolveAnimCounter < 40) bm.drawNewEvolveSprite = (bm.evolveAnimCounter / 10) % 2 != 0;
                    else if (bm.evolveAnimCounter < 80) bm.drawNewEvolveSprite = (bm.evolveAnimCounter / 5) % 2 != 0;
                    else bm.drawNewEvolveSprite = (bm.evolveAnimCounter / 2) % 2 != 0;
                }
                else if (bm.evolveAnimCounter <= 150) {
                    bm.evolveWhiteScreenAlpha = (bm.evolveAnimCounter - 120) / 30f;
                    if (bm.evolveWhiteScreenAlpha > 1.0f) bm.evolveWhiteScreenAlpha = 1.0f;

                    if (bm.evolveAnimCounter == 150) {
                        bm.hasEvolvedThisBattle = true;
                        bm.playerPokemon.base = bm.newBaseForAnim;
                        bm.playerPokemon.calculateStats();

                        int slot = bm.playerPokemon.abilitySlot;
                        int newAbilityId = bm.newBaseForAnim.ability1Id;

                        if (slot == 3 && bm.newBaseForAnim.hiddenAbilityId != -1) {
                            newAbilityId = bm.newBaseForAnim.hiddenAbilityId;
                        }
                        else if (slot == 2 && bm.newBaseForAnim.ability2Id != -1) {
                            newAbilityId = bm.newBaseForAnim.ability2Id;
                        }

                        bm.playerPokemon.ability = AbilityManager.getAbilityById(newAbilityId);

                        int oldHp = bm.targetPlayerHp;
                        bm.targetPlayerHp = bm.playerPokemon.maxHp;
                        bm.playerPokemon.currentHp += (bm.targetPlayerHp - oldHp);
                        bm.checkNewMoves(bm.playerPokemon.level - 1, bm.playerPokemon.level);
                    }
                }
                else if (bm.evolveAnimCounter <= 180) {
                    bm.evolveWhiteScreenAlpha = 1.0f - ((bm.evolveAnimCounter - 150) / 30f);
                    if (bm.evolveWhiteScreenAlpha < 0.0f) bm.evolveWhiteScreenAlpha = 0.0f;
                }
                else if (bm.evolveAnimCounter <= 300) {
                }
                else {
                    bm.evolveWhiteScreenAlpha = 0f;
                    bm.setDialog("Congratulations! Your %s evolved into %s!", bm.oldBaseForAnim.name, bm.newBaseForAnim.name);
                    bm.battleState = BattleState.WAIT_FOR_INPUT;

                    if (bm.isTrainerBattle && bm.enemyTrainer.getFirstAlivePokemon() == null) {
                        bm.nextState = BattleState.MONEY_GAIN;
                    } else if (bm.enemyTrainer.getFirstAlivePokemon() == null){
                        bm.nextState = BattleState.BATTLE_END;
                    } else {
                        Pokemon nextEnemy = bm.enemyTrainer.getFirstAlivePokemon();
                        bm.enemyPokemon = nextEnemy;
                        bm.enemyPokemon.resetVolatileStatuses();
                        bm.targetEnemyHp = nextEnemy.currentHp;

                        bm.isEnemyFainting = false;
                        bm.enemyFaintCounter = 0;
                        bm.showEnemyShinySparkle = false;
                        bm.enemyShinyCounter = 0;
                        bm.isEnemyCaught = bm.gp.player.party.pokedexCaught[bm.enemyPokemon.base.id];

                        double a = bm.isTrainerBattle ? 1.5 : 1.0;
                        int b = bm.enemyPokemon.base.baseExp;
                        int L = bm.enemyPokemon.level;
                        bm.gainedExp = (int) ((a * b * L) / 7.0);
                        if (bm.gainedExp <= 0) bm.gainedExp = 1;

                        bm.currentDialogText = "";
                        bm.wrappedDialogText = "";
                        bm.dialogCharIndex = 0;

                        bm.battleState = BattleState.ENEMY_SEND_NEXT;
                        bm.battleAnimFinished = false;
                        bm.battleAnimCounter = 0;
                    }
                }
            }

            if (bm.battleState == BattleState.FAINT_SEQ) {
                if (bm.targetEnemyHp <= 0 && !bm.isEnemyFainting) bm.isEnemyFainting = true;
                if (bm.isEnemyFainting && bm.enemyFaintCounter < 50) bm.enemyFaintCounter++;

                if (bm.targetPlayerHp <= 0 && !bm.isPlayerFainting) bm.isPlayerFainting = true;
                if (bm.isPlayerFainting && bm.playerFaintCounter < 50) bm.playerFaintCounter++;

                if ((bm.isEnemyFainting && bm.enemyFaintCounter >= 50) || (bm.isPlayerFainting && bm.playerFaintCounter >= 50)) {
                    // =======================================================
                    // [ĐÃ SỬA CHUẨN] CHẠY HOẠT ẢNH LỘT XÁC NGAY TẠI ĐÂY!
                    // =======================================================
                    if (bm.isEnemyFainting) {
                        boolean isBattleWon = !bm.isTrainerBattle || bm.enemyTrainer.getFirstAlivePokemon() == null;

                        // Nếu thắng trận và ĐANG BIẾN HÌNH (hoặc ĐANG CHẠY ANIMATION LỘT XÁC)
                        if (isBattleWon && (bm.playerPokemon.isTransformed || bm.playerPokemon.hasSubstitute || bm.revertAnimCounter > 0)) {
                            bm.revertAnimCounter++;

                            if (bm.revertAnimCounter == 30) {
                                // Frame 30: Màn hình đang Flash trắng bóc, lột da trả lại Ditto!
                                bm.playerPokemon.resetVolatileStatuses();
                            }
                            if (bm.revertAnimCounter < 60) {
                                return; // KHÓA MÀN HÌNH: Đợi lột xác xong 60 frame mới cho chạy tiếp!
                            } else {
                                bm.revertAnimCounter = 0; // Dọn dẹp cờ
                            }
                        }
                    }
                    // =======================================================

                    if (!bm.waitingForNextDialog) {
                        bm.waitingForNextDialog = true;

                        // =======================================================
                        // [FIX LỖI NGHIÊM TRỌNG]: DỌN DẸP CHIÊU THỨC KHI CÓ KẺ TỬ TRẬN
                        // Xóa sạch trí nhớ về lượt đánh hiện tại để:
                        // 1. Kẻ địch không đấm bồi thêm 1 nhát vào con mới ra sân.
                        // 2. Con mới ra sân không tự động dùng chiêu của người chết!
                        // =======================================================
                        bm.lockedPlayerMove = null;
                        bm.lockedEnemyMove = null;

                        if (bm.isEnemyFainting) {
                            bm.enemyPokemon.resetVolatileStatuses();

                            PokemonBase eBase = bm.enemyPokemon.base;
                            bm.playerPokemon.gainEV(
                                    eBase.evYieldHP, eBase.evYieldAtk, eBase.evYieldDef,
                                    eBase.evYieldSpAtk, eBase.evYieldSpDef, eBase.evYieldSpd
                            );
                            System.out.println("Đã cộng EV từ " + eBase.name + " thành công! Tổng EV hiện tại: " + bm.playerPokemon.getTotalEV());

                            bm.nextState = BattleState.EXP_GAIN;
                        }
                        else if (bm.isPlayerFainting) {
                            bm.playerPokemon.resetVolatileStatuses();

                            if (bm.gp.player.party.isPartyWipedOut()) {
                                bm.isBlackedOut = true;
                                bm.setDialog("%s is out of usable Pokemon! Player blacked out!", bm.gp.player.party.members[0].base.name);
                                bm.battleState = BattleState.WAIT_FOR_INPUT;
                                bm.nextState = BattleState.BATTLE_END;
                            } else {
                                // =======================================================
                                // [CẬP NHẬT MỚI]: KHÔNG TỰ ĐỘNG CHỌN NỮA, ÉP BUNG BẢNG PARTY MENU
                                // =======================================================
                                bm.isPlayerFainting = false;
                                bm.playerFaintCounter = 0;
                                bm.isPlayerPokemonOut = false;
                                bm.throwFrame = 0;
                                bm.throwCounter = 0;
                                bm.showPlayerShinySparkle = false;
                                bm.playerShinyCounter = 0;

                                // Báo hiệu gọi thú mới và đẩy vào màn hình Party Screen
                                bm.setDialog("Choose next Pokemon!");
                                bm.battleState = BattleState.WAIT_FOR_INPUT;
                                bm.nextState = BattleState.PARTY_SCREEN;
                            }
                        }
                    }
                }
            }
            if ((bm.battleState == BattleState.TRAINER_THROWING || bm.battleState == BattleState.PLAYER_SEND_NEXT) && !bm.uiDebugger.isActive) {
                if (!bm.isPlayerPokemonOut) {
                    bm.throwCounter++;
                    if (bm.throwCounter > 6) { bm.throwCounter = 0; bm.throwFrame++; }

                    if (bm.throwFrame >= 6) {
                        bm.isPlayerPokemonOut = true;
                        bm.isPlayerFainting = false;
                        bm.playerFaintCounter = 0;

                        if (!bm.playerPokemon.isShiny) {
                            bm.battleState = BattleState.WAIT_FOR_INPUT;

                            // =======================================================
                            // [LOGIC MẤT LƯỢT]: Kiểm tra xem địch có đang chờ chém không?
                            // =======================================================
                            if (bm.lockedEnemyMove != null) {
                                bm.nextState = BattleState.ENEMY_ATTACKING;
                            } else {
                                bm.nextState = BattleState.MAIN_MENU;
                            }
                        }
                    }
                }
            }

            if (bm.battleState == BattleState.CATCH_TRAINER_THROWING && !bm.uiDebugger.isActive) {
                bm.throwCounter++; if (bm.throwCounter > 6) { bm.throwCounter = 0; bm.throwFrame++; }
                if (bm.throwFrame >= 5) { bm.isPlayerPokemonOut = true; bm.battleState = BattleState.CATCH_THROW; }
            } else if (bm.battleState == BattleState.CATCH_THROW) {
                bm.catchTimer++; float t = bm.catchTimer / 45f;
                Rectangle targetRect = bm.uiDebugger.uiElements[27]; Rectangle startRect = bm.uiDebugger.uiElements[22];
                bm.catchBallX = startRect.x + startRect.width / 2f + (targetRect.x - (startRect.x + startRect.width / 2f)) * t;
                bm.catchBallY = startRect.y + (targetRect.y - startRect.y) * t - (float)Math.sin(t * Math.PI) * 150f;
                if (bm.catchTimer >= 45) { bm.battleState = BattleState.CATCH_OPEN_FLASH; bm.catchTimer = 0; bm.catchBallX = targetRect.x; bm.catchBallY = targetRect.y; }
            } else if (bm.battleState == BattleState.CATCH_OPEN_FLASH) {
                bm.catchTimer++;
                if (bm.catchTimer <= 5) bm.catchBallFrame = 1; else if (bm.catchTimer <= 10) bm.catchBallFrame = 2;
                else if (bm.catchTimer <= 30) { bm.catchFlashAlpha = (float)Math.sin((bm.catchTimer - 10) / 20f * Math.PI); if (bm.catchTimer == 20) bm.isEnemyInBall = true; }
                else if (bm.catchTimer <= 35) bm.catchBallFrame = 1; else { bm.catchBallFrame = 0; bm.battleState = BattleState.CATCH_SHAKE; bm.catchTimer = 0; bm.catchFlashAlpha = 0; }
            } else if (bm.battleState == BattleState.CATCH_SHAKE) {
                bm.catchTimer++;
                if (bm.catchTimer == 40) bm.catchBallAngle = 0.3f; else if (bm.catchTimer == 45) bm.catchBallAngle = -0.3f; else if (bm.catchTimer == 50) bm.catchBallAngle = 0f;
                else if (bm.catchTimer >= 80) { bm.catchShakeCount++; bm.catchTimer = 0; if (bm.catchShakeCount >= bm.catchMaxShakes) bm.battleState = BattleState.CATCH_RESULT; }
            }
            else if (bm.battleState == BattleState.CATCH_RESULT) {
                if (bm.willCatch) {
                    bm.catchStarYOffset -= 1f; if (bm.catchStarAlpha > 0.02f) bm.catchStarAlpha -= 0.02f; if (bm.catchBallFade > 0.02f) bm.catchBallFade -= 0.02f;
                    if (bm.catchStarAlpha <= 0.02f) {
                        // =======================================================
                        // [ĐÃ SỬA CHUẨN] LỘT XÁC SAU KHI BẮT XONG
                        // =======================================================
                        if (bm.playerPokemon.isTransformed || bm.playerPokemon.hasSubstitute || bm.revertAnimCounter > 0) {
                            bm.revertAnimCounter++;
                            if (bm.revertAnimCounter == 30) {
                                bm.playerPokemon.resetVolatileStatuses();
                            }
                            if (bm.revertAnimCounter < 60) {
                                return; // Chờ Flash xong
                            } else {
                                bm.revertAnimCounter = 0;
                            }
                        }
                        // =======================================================

                        bm.isEnemyCaught = true;
                        bm.justCaughtThisBattle = true;
                        bm.gp.player.party.pokedexCaught[bm.enemyPokemon.base.id] = true;
                        bm.gp.player.party.addPokemon(bm.enemyPokemon);
                        bm.gp.player.party.saveParty();

                        PokemonBase eBase = bm.enemyPokemon.base;
                        bm.playerPokemon.gainEV(
                                eBase.evYieldHP, eBase.evYieldAtk, eBase.evYieldDef,
                                eBase.evYieldSpAtk, eBase.evYieldSpDef, eBase.evYieldSpd
                        );
                        System.out.println("Đã bắt " + eBase.name + "! Nhận thêm EV. Tổng EV: " + bm.playerPokemon.getTotalEV());

                        if (!bm.isTrainerBattle) {
                            bm.enemyTrainer.party[0] = null;
                        }

                        bm.setDialog("CATCH_SUCCESS", bm.enemyPokemon.base.name);
                        bm.battleState = BattleState.WAIT_FOR_INPUT;

                        bm.nextState = BattleState.EXP_GAIN;
                    }
                } else {
                    if (bm.catchTimer == 0) { bm.isEnemyInBall = false; bm.catchFlashAlpha = 1f; }
                    bm.catchTimer++; bm.catchFlashAlpha -= 0.05f; if (bm.catchFlashAlpha < 0) bm.catchFlashAlpha = 0; bm.catchBallFade -= 0.1f;
                    if (bm.catchTimer > 30) {
                        bm.setDialog("CATCH_FAIL");
                        bm.battleState = BattleState.WAIT_FOR_INPUT;
                        bm.lockedEnemyMove = bm.inputHandler.getEnemyRandomMove();

                        bm.nextState = BattleState.ENEMY_ATTACKING;
                    }
                }
            }

            // =======================================================
            // XỬ LÝ END_TURN_EFFECTS Ở ĐÂY
            // =======================================================
            if (bm.battleState == BattleState.END_TURN_EFFECTS) {
                boolean isTextFinished = (bm.dialogCharIndex >= bm.wrappedDialogText.length());
                boolean isHpDrained = (bm.enemyPokemon.currentHp == bm.targetEnemyHp && bm.playerPokemon.currentHp == bm.targetPlayerHp);

                // Chỉ chạy Step tiếp theo khi chữ đã gõ xong, máu đã rút xong và không có VFX nào đang chạy
                if (isTextFinished && isHpDrained && !bm.isPlayingMoveAnim) {

                    int pAbIdMg = (bm.playerPokemon.ability != null) ? bm.playerPokemon.ability.id : -1;
                    int eAbIdMg = (bm.enemyPokemon.ability != null) ? bm.enemyPokemon.ability.id : -1;
                    boolean pImmuneIndirect = AbilityRegistry.getLogic(pAbIdMg).onPreventIndirectDamage(bm.playerPokemon, bm);
                    boolean eImmuneIndirect = AbilityRegistry.getLogic(eAbIdMg).onPreventIndirectDamage(bm.enemyPokemon, bm);

                    /// ===========================
                    /// BƯỚC 0: LEECH SEED BÊN ĐỊCH
                    /// ===========================
                    if (bm.endTurnStep == 0) {
                        bm.endTurnStep++;
                        if (bm.enemyPokemon.isSeeded && bm.enemyPokemon.currentHp > 0 && !eImmuneIndirect) {
                            int drainAmount = Math.max(1, bm.enemyPokemon.maxHp / 8);
                            bm.targetEnemyHp = Math.max(0, bm.enemyPokemon.currentHp - drainAmount);
                            bm.targetPlayerHp = Math.min(bm.playerPokemon.maxHp, bm.playerPokemon.currentHp + drainAmount);
                            bm.setDialog("%s's health is sapped by Leech Seed!", bm.enemyPokemon.base.name);
                            bm.isEnemyHit = true;
                        }
                    }
                    /// =========================
                    /// BƯỚC 1: LEECH SEED BÊN TA
                    /// =========================
                    else if (bm.endTurnStep == 1) {
                        bm.endTurnStep++;
                        if (bm.playerPokemon.isSeeded && bm.playerPokemon.currentHp > 0 && !pImmuneIndirect) {
                            int drainAmount = Math.max(1, bm.playerPokemon.maxHp / 8);
                            bm.targetPlayerHp = Math.max(0, bm.playerPokemon.currentHp - drainAmount);
                            bm.targetEnemyHp = Math.min(bm.enemyPokemon.maxHp, bm.enemyPokemon.currentHp + drainAmount);
                            bm.setDialog("%s's health is sapped by Leech Seed!", bm.playerPokemon.base.name);
                            bm.isPlayerHit = true;
                        }
                    }
                    /// ==============================
                    /// BƯỚC 2: BURN / POISON BÊN ĐỊCH
                    /// ==============================
                    else if (bm.endTurnStep == 2) {
                        bm.endTurnStep++;
                        if (bm.enemyPokemon.status != null && bm.enemyPokemon.status != StatusCondition.NONE && bm.enemyPokemon.currentHp > 0) {
                            if (bm.enemyPokemon.status == StatusCondition.BADLY_POISONED) bm.enemyPokemon.toxicTurns++;

                            if (!eImmuneIndirect) {
                                if (bm.enemyPokemon.status == StatusCondition.BURN) {
                                    bm.targetEnemyHp = Math.max(0, bm.enemyPokemon.currentHp - Math.max(1, bm.enemyPokemon.maxHp / 8));
                                    bm.setDialog("%s is hurt by its burn!", bm.enemyPokemon.base.name);
                                    bm.isEnemyHit = true;
                                    bm.isShowingStatusVFX = true; bm.statusAnimCounter = 0; bm.statusTarget = bm.enemyPokemon;
                                }
                                else if (bm.enemyPokemon.status == StatusCondition.POISON) {
                                    bm.targetEnemyHp = Math.max(0, bm.enemyPokemon.currentHp - Math.max(1, bm.enemyPokemon.maxHp / 8));
                                    bm.setDialog("%s is hurt by poison!", bm.enemyPokemon.base.name);
                                    bm.isEnemyHit = true;
                                    bm.isShowingStatusVFX = true; bm.statusAnimCounter = 0; bm.statusTarget = bm.enemyPokemon;
                                }
                                else if (bm.enemyPokemon.status == StatusCondition.BADLY_POISONED) {
                                    int toxicDamage = Math.max(1, (bm.enemyPokemon.maxHp * bm.enemyPokemon.toxicTurns) / 16);
                                    bm.targetEnemyHp = Math.max(0, bm.enemyPokemon.currentHp - toxicDamage);
                                    bm.setDialog("%s is hurt by toxic!", bm.enemyPokemon.base.name);
                                    bm.isEnemyHit = true;
                                    bm.isShowingStatusVFX = true; bm.statusAnimCounter = 0; bm.statusTarget = bm.enemyPokemon;
                                }
                            }
                        }
                    }
                    /// ============================
                    /// BƯỚC 3: BURN / POISON BÊN TA
                    /// ============================
                    else if (bm.endTurnStep == 3) {
                        bm.endTurnStep++;
                        if (bm.playerPokemon.status != null && bm.playerPokemon.status != StatusCondition.NONE && bm.playerPokemon.currentHp > 0) {
                            if (bm.playerPokemon.status == StatusCondition.BADLY_POISONED) bm.playerPokemon.toxicTurns++;

                            if (!pImmuneIndirect) {
                                if (bm.playerPokemon.status == StatusCondition.BURN) {
                                    bm.targetPlayerHp = Math.max(0, bm.playerPokemon.currentHp - Math.max(1, bm.playerPokemon.maxHp / 8));
                                    bm.setDialog("%s is hurt by its burn!", bm.playerPokemon.base.name);
                                    bm.isPlayerHit = true;
                                    bm.isShowingStatusVFX = true; bm.statusAnimCounter = 0; bm.statusTarget = bm.playerPokemon;
                                }
                                else if (bm.playerPokemon.status == StatusCondition.POISON) {
                                    bm.targetPlayerHp = Math.max(0, bm.playerPokemon.currentHp - Math.max(1, bm.playerPokemon.maxHp / 8));
                                    bm.setDialog("%s is hurt by poison!", bm.playerPokemon.base.name);
                                    bm.isPlayerHit = true;
                                    bm.isShowingStatusVFX = true; bm.statusAnimCounter = 0; bm.statusTarget = bm.playerPokemon;
                                }
                                else if (bm.playerPokemon.status == StatusCondition.BADLY_POISONED) {
                                    int toxicDamage = Math.max(1, (bm.playerPokemon.maxHp * bm.playerPokemon.toxicTurns) / 16);
                                    bm.targetPlayerHp = Math.max(0, bm.playerPokemon.currentHp - toxicDamage);
                                    bm.setDialog("%s is hurt by toxic!", bm.playerPokemon.base.name);
                                    bm.isPlayerHit = true;
                                    bm.isShowingStatusVFX = true; bm.statusAnimCounter = 0; bm.statusTarget = bm.playerPokemon;
                                }
                            }
                        }
                    }
                    /// ===================================================
                    /// BƯỚC 4: KÍCH HOẠT ABILITY CUỐI LƯỢT (SPEED BOOST...)
                    /// ===================================================
                    else if (bm.endTurnStep == 4) {
                        bm.endTurnStep++;
                        if (bm.playerPokemon.currentHp > 0) {
                            int pAbId = (bm.playerPokemon.ability != null) ? bm.playerPokemon.ability.id : -1;
                            AbilityRegistry.getLogic(pAbId).onEndTurn(bm.playerPokemon, bm);
                        }
                        if (bm.enemyPokemon.currentHp > 0) {
                            int eAbId = (bm.enemyPokemon.ability != null) ? bm.enemyPokemon.ability.id : -1;
                            AbilityRegistry.getLogic(eAbId).onEndTurn(bm.enemyPokemon, bm);
                        }
                    }
                    /// ===================================================
                    /// BƯỚC 5: XỬ LÝ THỜI TIẾT (WEATHER EFFECTS)
                    /// ===================================================
                    else if (bm.endTurnStep == 5) {
                        bm.endTurnStep++;
                        processWeatherEndTurn();
                        if (!bm.currentDialogText.isEmpty()) {
                            bm.isPlayerHit = (bm.targetPlayerHp < bm.playerPokemon.currentHp);
                            bm.isEnemyHit = (bm.targetEnemyHp < bm.enemyPokemon.currentHp);
                        }
                    }
                    /// ===================================================
                    /// BƯỚC 6: HẾT HẠN DISABLE (VÔ HIỆU HÓA)
                    /// ===================================================
                    else if (bm.endTurnStep == 6) {
                        bm.endTurnStep++;
                        if (bm.enemyPokemon.disabledMove != null) {
                            bm.enemyPokemon.disableTurns--;
                            if (bm.enemyPokemon.disableTurns <= 0) {
                                bm.setDialog("%s's %s is no longer disabled!", bm.enemyPokemon.base.name, bm.enemyPokemon.disabledMove.name);
                                bm.enemyPokemon.disabledMove = null;
                            }
                        }
                        if (bm.playerPokemon.disabledMove != null && bm.currentDialogText.isEmpty()) {
                            bm.playerPokemon.disableTurns--;
                            if (bm.playerPokemon.disableTurns <= 0) {
                                bm.setDialog("%s's %s is no longer disabled!", bm.playerPokemon.base.name, bm.playerPokemon.disabledMove.name);
                                bm.playerPokemon.disabledMove = null;
                            }
                        }
                    }
                    /// ===================================================
                    /// BƯỚC 7: HẾT HẠN ENCORE (ÉP LẶP CHIÊU)
                    /// ===================================================
                    else if (bm.endTurnStep == 7) {
                        bm.endTurnStep++;
                        if (bm.enemyPokemon.encoreTurns > 0) {
                            bm.enemyPokemon.encoreTurns--;
                            if (bm.enemyPokemon.encoreTurns <= 0) {
                                bm.setDialog("%s's encore ended!", bm.enemyPokemon.base.name);
                                bm.enemyPokemon.encoredMove = null;
                            }
                        }
                        if (bm.playerPokemon.encoreTurns > 0 && bm.currentDialogText.isEmpty()) {
                            bm.playerPokemon.encoreTurns--;
                            if (bm.playerPokemon.encoreTurns <= 0) {
                                bm.setDialog("%s's encore ended!", bm.playerPokemon.base.name);
                                bm.playerPokemon.encoredMove = null;
                            }
                        }
                    }
                    /// ===================================================
                    /// BƯỚC 8: CẤU RỈA BỞI CHIÊU TRÓI BUỘC (BÊN ĐỊCH BỊ TRÓI)
                    /// ===================================================
                    else if (bm.endTurnStep == 8) {
                        bm.endTurnStep++;
                        if (bm.enemyPokemon.isTrapped && bm.enemyPokemon.currentHp > 0) {
                            bm.enemyPokemon.trapTurns--;
                            if (bm.enemyPokemon.trapTurns <= 0) {
                                bm.enemyPokemon.isTrapped = false;
                                bm.setDialog("%s was freed from %s!", bm.enemyPokemon.base.name, bm.enemyPokemon.trappingMoveName);
                            } else {
                                bm.targetEnemyHp = Math.max(0, bm.enemyPokemon.currentHp - Math.max(1, bm.enemyPokemon.maxHp / 8));
                                bm.setDialog("%s is hurt by %s!", bm.enemyPokemon.base.name, bm.enemyPokemon.trappingMoveName);
                                bm.isEnemyHit = true;
                                bm.activeMoveId = bm.enemyPokemon.trappingMoveId;
                                bm.isPlayingMoveAnim = true; bm.moveAnimFrame = 0; bm.moveAnimCounter = 0; bm.isPlayerAttackingAnim = true;
                            }
                        }
                    }
                    /// ===================================================
                    /// BƯỚC 9: CẤU RỈA BỞI CHIÊU TRÓI BUỘC (BÊN TA BỊ TRÓI)
                    /// ===================================================
                    else if (bm.endTurnStep == 9) {
                        bm.endTurnStep++;
                        if (bm.playerPokemon.isTrapped && bm.playerPokemon.currentHp > 0) {
                            bm.playerPokemon.trapTurns--;
                            if (bm.playerPokemon.trapTurns <= 0) {
                                bm.playerPokemon.isTrapped = false;
                                bm.setDialog("%s was freed from %s!", bm.playerPokemon.base.name, bm.playerPokemon.trappingMoveName);
                            } else {
                                bm.targetPlayerHp = Math.max(0, bm.playerPokemon.currentHp - Math.max(1, bm.playerPokemon.maxHp / 8));
                                bm.setDialog("%s is hurt by %s!", bm.playerPokemon.base.name, bm.playerPokemon.trappingMoveName);
                                bm.isPlayerHit = true;
                                bm.activeMoveId = bm.playerPokemon.trappingMoveId;
                                bm.isPlayingMoveAnim = true; bm.moveAnimFrame = 0; bm.moveAnimCounter = 0; bm.isPlayerAttackingAnim = false;
                            }
                        }
                    }
                    /// ===================================================
                    /// BƯỚC 10: HẾT HẠN LIGHT SCREEN (MÀN CHẮN ÁNH SÁNG)
                    /// ===================================================
                    else if (bm.endTurnStep == 10) {
                        bm.endTurnStep++;

                        boolean hasDialog = false; // Cờ báo hiệu có cần đọc thoại hay không

                        // --- KIỂM TRA KHIÊN PHE ĐỊCH ---
                        if (bm.enemyPokemon.hasLightScreen) {
                            bm.enemyPokemon.lightScreenTurns--;
                            if (bm.enemyPokemon.lightScreenTurns <= 0) {
                                bm.enemyPokemon.hasLightScreen = false;
                                bm.setDialog("%s's Light Screen wore off!", bm.enemyPokemon.base.name);
                                hasDialog = true;
                            }
                        }
                        if (!hasDialog && bm.enemyPokemon.hasReflect) {
                            bm.enemyPokemon.reflectTurns--;
                            if (bm.enemyPokemon.reflectTurns <= 0) {
                                bm.enemyPokemon.hasReflect = false;
                                bm.setDialog("%s's Reflect wore off!", bm.enemyPokemon.base.name);
                                hasDialog = true;
                            }
                        }
                        if (!hasDialog && bm.enemyPokemon.hasSafeguard) {
                            bm.enemyPokemon.safeguardTurns--;
                            if (bm.enemyPokemon.safeguardTurns <= 0) {
                                bm.enemyPokemon.hasSafeguard = false;
                                bm.setDialog("%s's Safeguard wore off!", bm.enemyPokemon.base.name);
                                hasDialog = true;
                            }
                        }

                        // --- KIỂM TRA KHIÊN PHE TA ---
                        if (!hasDialog && bm.playerPokemon.hasLightScreen) {
                            bm.playerPokemon.lightScreenTurns--;
                            if (bm.playerPokemon.lightScreenTurns <= 0) {
                                bm.playerPokemon.hasLightScreen = false;
                                bm.setDialog("Your team's Light Screen wore off!");
                                hasDialog = true;
                            }
                        }
                        if (!hasDialog && bm.playerPokemon.hasReflect) {
                            bm.playerPokemon.reflectTurns--;
                            if (bm.playerPokemon.reflectTurns <= 0) {
                                bm.playerPokemon.hasReflect = false;
                                bm.setDialog("Your team's Reflect wore off!");
                                hasDialog = true;
                            }
                        }
                        if (!hasDialog && bm.playerPokemon.hasSafeguard) {
                            bm.playerPokemon.safeguardTurns--;
                            if (bm.playerPokemon.safeguardTurns <= 0) {
                                bm.playerPokemon.hasSafeguard = false;
                                bm.setDialog("Your team's Safeguard wore off!");
                                hasDialog = true;
                            }
                        }

                        // Nếu có thoại, lùi step lại 1 bậc để nhịp Update sau check tiếp (Phòng khi vỡ 2 khiên cùng lúc)
                        if (hasDialog) {
                            bm.endTurnStep--;
                        }
                    }
                    /// ===================================================
                    /// BƯỚC 11: TỔNG KẾT & QUAY VỀ MENU
                    /// ===================================================
                    else if (bm.endTurnStep == 11) {
                        bm.lockedPlayerMove = null;
                        bm.lockedEnemyMove = null;

                        if (bm.targetEnemyHp <= 0 || bm.targetPlayerHp <= 0) {
                            bm.battleState = BattleState.WAIT_FOR_INPUT;
                            bm.nextState = BattleState.FAINT_SEQ;
                        } else {
                            bm.battleState = BattleState.WAIT_FOR_INPUT;
                            bm.nextState = BattleState.MAIN_MENU;
                        }
                        bm.endTurnStep = 0;
                    }
                }
            }

            // TÌM ĐOẠN NÀY VÀ CHÉP ĐÈ VÀO:
            if (!bm.wrappedDialogText.isEmpty() && bm.dialogCharIndex < bm.wrappedDialogText.length()) {

                char nextChar = bm.wrappedDialogText.charAt(bm.dialogCharIndex);

                int newlineCount = 0;
                for (int i = 0; i < bm.dialogCharIndex; i++) {
                    if (bm.wrappedDialogText.charAt(i) == '\n') newlineCount++;
                }

                // [ĐÃ SỬA LỖI]: Tách riêng lệnh check Pause ra để nó không nhảy vào else!
                if (nextChar == '\n' && newlineCount >= 1) {

                    if (!bm.waitingForNextDialog) {
                        bm.waitingForNextDialog = true; // Bật cờ chờ sếp bấm C
                    }
                    // KHI CỜ ĐANG BẬT -> ĐỨNG IM KHÔNG LÀM GÌ CẢ! (Chờ phím C)

                } else {
                    bm.dialogCounter++;
                    if (bm.dialogCounter >= bm.DIALOG_SPEED) {
                        bm.dialogCounter = 0;
                        bm.dialogCharIndex++;
                    }
                }
            }
            else if (!bm.waitingForNextDialog && bm.battleState != BattleState.WAIT_FOR_INPUT &&
                    bm.battleState != BattleState.MAIN_MENU && bm.battleState != BattleState.SKILL_MENU &&
                    bm.battleState != BattleState.FAINT_SEQ && bm.battleState != BattleState.EVOLVE_ANIM &&
                    bm.battleState != BattleState.CATCH_TRAINER_THROWING && bm.battleState != BattleState.CATCH_THROW &&
                    bm.battleState != BattleState.CATCH_OPEN_FLASH && bm.battleState != BattleState.CATCH_SHAKE &&
                    bm.battleState != BattleState.CATCH_RESULT &&
                    bm.battleState != BattleState.INTRO_SWITCH &&
                    bm.battleState != BattleState.ENEMY_SEND_NEXT &&
                    bm.battleState != BattleState.TRAINER_INTRO) {

                boolean isTextFinished = (bm.dialogCharIndex >= bm.wrappedDialogText.length());
                boolean isHpDrained = (bm.enemyPokemon.currentHp == bm.targetEnemyHp && bm.playerPokemon.currentHp == bm.targetPlayerHp);
                boolean isHitEffectDone = (!bm.isEnemyHit && !bm.isPlayerHit);
                boolean isShinyDone = (!bm.showEnemyShinySparkle && !bm.showPlayerShinySparkle);

                if (isTextFinished && isHpDrained && isHitEffectDone && isShinyDone && !bm.isPlayingMoveAnim) {

                    // ========================================================
                    // HOÁN ĐỔI POKEMON VÀ KÍCH HOẠT FLASH HIỆN RA
                    // ========================================================
                    if (bm.pendingSwitchMon != null) {

                        // --- 1. KIỂM TRA XEM CON CHUẨN BỊ RA SÂN LÀ CỦA AI ---
                        boolean isPlayerParty = false;
                        for (Pokemon p : bm.gp.player.party.members) {
                            if (p == bm.pendingSwitchMon) { isPlayerParty = true; break; }
                        }

                        // --- 2. CHIẾU PHIM THU HỒI POKEMON CŨ VÀO BÓNG (20 FRAMES) ---
                        if (!bm.isWithdrawing && bm.withdrawCounter == 0) {
                            bm.isWithdrawing = true;
                            bm.isPlayerWithdrawing = isPlayerParty; // Xác định bên nào đang bị rút về
                            return; // Ngắt để frame sau bắt đầu đếm
                        }

                        if (bm.isWithdrawing) {
                            bm.withdrawCounter++;
                            if (bm.withdrawCounter < 20) {
                                return; // Đang chiếu phim rút thú, cấm chạy tiếp!
                            } else {
                                bm.isWithdrawing = false; // Phim chiếu xong, nhả chốt đi tiếp!
                            }
                        }

                        // --- 3. TIẾN HÀNH TRÁO ĐỔI VÀ LÔI CON MỚI RA ---
                        bm.withdrawCounter = 0; // Dọn rác biến đếm

                        if (!isPlayerParty) {
                            if (bm.enemyPokemon != null) {
                                bm.enemyPokemon.resetVolatileStatuses();
                                bm.enemyPokemon.isCharging = false;
                                bm.enemyPokemon.isHidden = false;
                            }

                            // Thuộc phe Địch -> Nhét vào ô của Địch
                            bm.enemyPokemon = bm.pendingSwitchMon;
                            bm.targetEnemyHp = bm.pendingSwitchMon.currentHp;
                            if (!bm.gp.player.party.pokedexSeen[bm.enemyPokemon.base.id]) {
                                bm.gp.player.party.pokedexSeen[bm.enemyPokemon.base.id] = true;
                                bm.gp.player.party.saveParty();
                            }
                            // Cờ Flash bên Địch
                            bm.activeMoveId = 9999;
                            bm.isPlayingMoveAnim = true; bm.moveAnimCounter = 0; bm.isPlayerAttackingAnim = true;
                        } else {
                            if (bm.playerPokemon != null) {
                                bm.playerPokemon.resetVolatileStatuses();
                                bm.playerPokemon.isCharging = false;
                                bm.playerPokemon.isHidden = false;
                            }

                            // Thuộc phe Ta -> Nhét vào ô của Ta
                            bm.playerPokemon = bm.pendingSwitchMon;
                            bm.targetPlayerHp = bm.pendingSwitchMon.currentHp;
                            bm.targetExp = bm.pendingSwitchMon.currentExp;

                            // Cờ Flash bên Ta
                            bm.activeMoveId = 9999;
                            bm.isPlayingMoveAnim = true; bm.moveAnimCounter = 0; bm.isPlayerAttackingAnim = false;
                        }
                        bm.pendingSwitchMon = null; // Xóa phòng chờ
                        return; // Ngắt luồng cho Renderer vẽ Flash chói lóa!
                    }
                    // ========================================================

                    if (bm.battleState == BattleState.PLAYER_ATTACKING) {
                        if (bm.targetEnemyHp <= 0) {
                            bm.battleState = BattleState.WAIT_FOR_INPUT;
                            bm.nextState = BattleState.FAINT_SEQ;
                        }
                        else {
                            bm.battleState = BattleState.WAIT_FOR_INPUT;

                            // =======================================================
                            // [THÊM MỚI] CHECK CHIÊU GÂY SÁT THƯƠNG RỒI ĐỔI THÚ (U-TURN, VOLT SWITCH...)
                            // =======================================================
                            boolean isDamagePivot = (bm.lockedPlayerMove != null &&
                                    (bm.lockedPlayerMove.id == 369 || bm.lockedPlayerMove.id == 521 || bm.lockedPlayerMove.id == 812));

                            if (isDamagePivot) {
                                bm.setDialog("%s went back to {party}!", bm.playerPokemon.base.name/*, bm.gp.player.name*/);
                                bm.nextState = BattleState.PARTY_SCREEN; // Ép bung bảng chọn thú
                            }
                            else if (bm.isPlayerFirstThisTurn && bm.lockedEnemyMove != null) {
                                bm.nextState = BattleState.ENEMY_ATTACKING;
                            } else {
                                bm.nextState = BattleState.END_TURN_EFFECTS;
                                bm.hasProcessedEndTurn = false;
                            }
                        }
                    }
                    else if (bm.battleState == BattleState.ENEMY_ATTACKING) {
                        if (bm.targetPlayerHp <= 0) {
                            bm.battleState = BattleState.WAIT_FOR_INPUT;
                            bm.nextState = BattleState.FAINT_SEQ;
                        }
                        else {
                            bm.battleState = BattleState.WAIT_FOR_INPUT;

                            // =======================================================
                            // [THÊM MỚI] ĐỊCH DÙNG U-TURN / VOLT SWITCH SẼ TỰ ĐỘNG ĐỔI TƯỚNG
                            // =======================================================
                            boolean isEnemyDamagePivot = (bm.lockedEnemyMove != null &&
                                    (bm.lockedEnemyMove.id == 369 || bm.lockedEnemyMove.id == 521 || bm.lockedEnemyMove.id == 812));

                            if (isEnemyDamagePivot && bm.isTrainerBattle) {
                                java.util.List<Pokemon> availableMons = new java.util.ArrayList<>();
                                for (Pokemon p : bm.enemyTrainer.party) {
                                    if (p != null && p != bm.enemyPokemon && p.currentHp > 0) availableMons.add(p);
                                }
                                if (!availableMons.isEmpty()) {
                                    Pokemon nextMon = availableMons.get(new java.util.Random().nextInt(availableMons.size()));
                                    nextMon.resetVolatileStatuses();
                                    bm.pendingSwitchMon = nextMon; // Gán vào phòng chờ để lát flash ra
                                    bm.setDialog("%s went back to %s!", bm.enemyPokemon.base.name, bm.enemyTrainer.name);
                                }
                            }

                            // Chạy tiếp luồng turn
                            if (!bm.isPlayerFirstThisTurn && bm.lockedPlayerMove != null) {
                                bm.nextState = BattleState.PLAYER_ATTACKING;
                            } else {
                                bm.nextState = BattleState.END_TURN_EFFECTS;
                                bm.hasProcessedEndTurn = false;
                            }
                        }
                    }
                    else if (bm.battleState == BattleState.INTRO) {
                        bm.battleState = BattleState.WAIT_FOR_INPUT; bm.nextState = BattleState.TRAINER_THROWING;
                    }
                    else if (bm.battleState == BattleState.RUN_AWAY || bm.battleState == BattleState.MONEY_GAIN) { bm.battleState = BattleState.WAIT_FOR_INPUT; bm.nextState = BattleState.BATTLE_END; }
                    else if (bm.battleState == BattleState.EXP_GAIN) { bm.battleState = BattleState.EXP_ANIMATING; bm.targetExp = bm.playerPokemon.currentExp + bm.gainedExp; }
                    else if (bm.battleState == BattleState.EVOLVE_START) { bm.battleState = BattleState.EVOLVE_ANIM; }
                }
            }

            boolean canInput = false;

            if (bm.dialogCharIndex < bm.wrappedDialogText.length()) {
                canInput = true;
            }
            else if (bm.battleState == BattleState.WAIT_FOR_INPUT ||
                    bm.battleState == BattleState.MAIN_MENU ||
                    bm.battleState == BattleState.SKILL_MENU ||
                    bm.waitingForNextDialog) {
                canInput = true;
            }

            if (bm.showEnemyShinySparkle || bm.showPlayerShinySparkle ||
                    bm.battleState == BattleState.INTRO_SWITCH || bm.battleState == BattleState.ENEMY_SEND_NEXT) {
                canInput = false;
            }

            if (canInput) {
                if (bm.gp.keyH.cPressed) {
                    bm.selectAction();
                    bm.gp.keyH.cPressed = false;
                }
                if (bm.gp.keyH.xPressed) { bm.cancelAction(); bm.gp.keyH.xPressed = false; }
                if (bm.gp.keyH.upPressed) { bm.movePointer("up"); bm.gp.keyH.upPressed = false; }
                if (bm.gp.keyH.downPressed) { bm.movePointer("down"); bm.gp.keyH.downPressed = false; }
                if (bm.gp.keyH.leftPressed) { bm.movePointer("left"); bm.gp.keyH.leftPressed = false; }
                if (bm.gp.keyH.rightPressed) { bm.movePointer("right"); bm.gp.keyH.rightPressed = false; }
            } else {
                bm.gp.keyH.cPressed = false; bm.gp.keyH.xPressed = false;
                bm.gp.keyH.upPressed = false; bm.gp.keyH.downPressed = false;
                bm.gp.keyH.leftPressed = false; bm.gp.keyH.rightPressed = false;
            }
        }
    }

    // =======================================================
    // [THÊM MỚI] HÀM KÍCH HOẠT THANH ABILITY POP-UP
    // Sếp gọi hàm này bất cứ khi nào Ability kích hoạt (VD: Intimidate, Sturdy...)
    // =======================================================
    public void triggerAbilityPopup(String abilityName, boolean isPlayer) {
        if (isPlayer) {
            bm.pAbilityName = abilityName;
            bm.isShowingPlayerAbility = true;
            bm.pAbilityAnimCounter = 0;
        } else {
            bm.eAbilityName = abilityName;
            bm.isShowingEnemyAbility = true;
            bm.eAbilityAnimCounter = 0;
        }
    }

    // =================================================================
    // 1. HÀM XỬ LÝ THỜI TIẾT CUỐI HIỆP (GỌI SAU KHI CẢ 2 ĐÃ ĐÁNH XONG)
    // =================================================================
    public void processWeatherEndTurn() {
        // Không có thời tiết thì bỏ qua luôn cho nhẹ máy
        if (bm.weather == Weather.NONE) return;

        GameUtils.clearBattleLog();

        // 1. Trừ đi 1 hiệp thời tiết
        bm.weatherTurns--;

        // 2. Gây sát thương / Cập nhật Log nếu thời tiết còn duy trì
        if (bm.weatherTurns > 0) {
            if (bm.weather == Weather.SANDSTORM) {
                applyWeatherDamage(bm.playerPokemon, "sandstorm");
                applyWeatherDamage(bm.enemyPokemon, "sandstorm");
                GameUtils.appendLog("\nThe sandstorm rages - [ %d %s left].", bm.weatherTurns, bm.weatherTurns > 1 ? "turns" : "turn");
            }
            else if (bm.weather == Weather.HAIL) {
                applyWeatherDamage(bm.playerPokemon, "hail");
                applyWeatherDamage(bm.enemyPokemon, "hail");
                GameUtils.appendLog("\nThe hail continues to fall - [ %d %s left]", bm.weatherTurns, bm.weatherTurns > 1 ? "turns" : "turn");
            }
            // Mưa và Nắng thường không gây sát thương, nếu muốn sếp có thể mở cmt để in log
             else if (bm.weather == Weather.SUN) GameUtils.appendLog("\nThe sunlight is strong - [ %d %s left]", bm.weatherTurns, bm.weatherTurns > 1 ? "turns" : "turn");
             else if (bm.weather == Weather.RAIN) GameUtils.appendLog("\nRain continues to fall - [ %d %s left]", bm.weatherTurns, bm.weatherTurns > 1 ? "turns" : "turn");
        }
        // 3. Kết thúc thời tiết khi đếm ngược về 0
        else {
            switch (bm.weather) {
                case SUN: GameUtils.appendLog("\nThe sunlight faded."); break;
                case RAIN: GameUtils.appendLog("\nThe rain stopped."); break;
                case SANDSTORM: GameUtils.appendLog("\nThe sandstorm subsided."); break;
                case HAIL: GameUtils.appendLog("\nThe hail stopped."); break;
            }
            bm.weather = Weather.NONE; // Dọn dẹp bầu trời
        }

        if (!GameUtils.isLogEmpty()) {
            bm.setDialog(GameUtils.getLog());
        }
    }

    // =================================================================
    // 2. HÀM TÍNH SÁT THƯƠNG MÔI TRƯỜNG & KIỂM TRA HỆ MIỄN NHIỄM
    // =================================================================
    private void applyWeatherDamage(Pokemon p, String weatherType) {
        if (p.currentHp <= 0) return;

        boolean takesDamage = true;

        if (weatherType.equals("sandstorm")) {
            if (p.base.type1 == PokemonType.ROCK || p.base.type2 == PokemonType.ROCK ||
                    p.base.type1 == PokemonType.GROUND || p.base.type2 == PokemonType.GROUND ||
                    p.base.type1 == PokemonType.STEEL || p.base.type2 == PokemonType.STEEL) {
                takesDamage = false;
            }
            if (p.ability != null && (p.ability.id == 98 || p.ability.id == 8 || p.ability.id == 146)) takesDamage = false;
        }
        else if (weatherType.equals("hail")) {
            if (p.base.type1 == PokemonType.ICE || p.base.type2 == PokemonType.ICE) {
                takesDamage = false;
            }
            if (p.ability != null && (p.ability.id == 98 || p.ability.id == 81 || p.ability.id == 115)) takesDamage = false;
        }

        if (p.isCharging && p.lastUsedMove != null && (p.lastUsedMove.id == 91 || p.lastUsedMove.id == 291)) {
            takesDamage = false;
        }

        if (takesDamage) {
            int dmg = Math.max(1, p.maxHp / 16);

            // [ĐÃ SỬA] - Trừ vào targetHp thay vì trừ thẳng vào currentHp
            if (p == bm.playerPokemon) {
                bm.targetPlayerHp = Math.max(0, bm.playerPokemon.currentHp - dmg);
            } else {
                bm.targetEnemyHp = Math.max(0, bm.enemyPokemon.currentHp - dmg);
            }

            GameUtils.appendLog("\n%s is buffeted by the %s!", p.base.name, weatherType);
        }
    }
}