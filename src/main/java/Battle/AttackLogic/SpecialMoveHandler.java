package Battle.AttackLogic;

import Battle.BattleManager;
import Battle.BattleState;
import Battle.Weather;
import Pokemon.Pokemon;
import Pokemon.Move;
import Pokemon.PokemonType;
import utils.GameUtils;

import static Battle.AttackLogic.AttackUtils.setupAnimation;
import static Battle.AttackLogic.AttackUtils.triggerAnimationAndEnd;

public class SpecialMoveHandler {
    public static boolean handle(BattleManager bm, Pokemon attacker, Pokemon defender, Move move, boolean isPlayerAttacking) {
        if (move.id != 182 && move.id != 197) {
            attacker.protectTurns = 0;
        }

        // =======================================================
        // 1. GỒNG CHIÊU VÀ ẨN MÌNH (CHARGE & SEMI-INVULNERABLE MOVES)
        // Bao gồm: Đào hang (Dig), Bay (Fly), Lặn (Dive), Vận nội công...
        // =======================================================
        int id = move.id;
        boolean isChargeMove = (id == 76 || id == 669 || id == 130 || id == 711 ||
                id == 19 || id == 91 || id == 291 || id == 340 ||
                id == 467 || id == 566 || id == 13 || id == 143 ||
                id == 554 || id == 793);

        if (isChargeMove) {
            boolean skipCharge = false;

            // Solar Beam (76) & Solar Blade (669) bỏ qua gồng nếu trời Nắng
            if ((id == 76 || id == 669) && bm.weather == Weather.SUN) {
                skipCharge = true;
            }

            if (!skipCharge && !attacker.isCharging) {
                // ĐÁNH DẤU TRẠNG THÁI GỒNG / ẨN MÌNH (TURN 1)
                attacker.isCharging = true;
                attacker.lastUsedMove = move;

                // Xử lý Hội thoại và Hiệu ứng phụ ngay hiệp 1 tùy theo chiêu
                switch (id) {
                    case 76: case 669: // Solar Beam, Solar Blade
                        GameUtils.appendLog("\n%s absorbed light!", attacker.base.name);
                        break;
                    case 130: // Skull Bash
                        GameUtils.appendLog("\n%s tucked in its head!", attacker.base.name);
                        if (attacker.defStage < 6) {
                            attacker.defStage++;
                            GameUtils.appendLog("\n%s's Defense rose!", attacker.base.name);
                        }
                        break;
                    case 711: // Meteor Beam
                        GameUtils.appendLog("\n%s is overflowing with space power!", attacker.base.name);
                        if (attacker.spAStage < 6) {
                            attacker.spAStage++;
                            GameUtils.appendLog("\n%s's Sp. Atk rose!", attacker.base.name);
                        }
                        break;
                    case 19: // Fly
                        GameUtils.appendLog("\n%s flew up high!", attacker.base.name);
                        break;
                    case 91: // Dig
                        GameUtils.appendLog("\n%s burrowed its way under the ground!", attacker.base.name);
                        break;
                    case 291: // Dive
                        GameUtils.appendLog("\n%s hid underwater!", attacker.base.name);
                        break;
                    case 340: // Bounce
                        GameUtils.appendLog("\n%s sprang up!", attacker.base.name);
                        break;
                    case 467: case 566: // Shadow Force, Phantom Force
                        GameUtils.appendLog("\n%s vanished instantly!", attacker.base.name);
                        break;
                    case 13: // Razor Wind
                        GameUtils.appendLog("\n%s whipped up a whirlwind!", attacker.base.name);
                        break;
                    case 143: // Sky Attack
                        GameUtils.appendLog("\n%s became cloaked in a harsh light!", attacker.base.name);
                        break;
                    default: // Ice Burn, Freeze Shock...
                        GameUtils.appendLog("\n%s is charging its attack!", attacker.base.name);
                        break;
                }

                bm.setDialog(GameUtils.getLog());
                bm.battleState = isPlayerAttacking ? BattleState.PLAYER_ATTACKING : BattleState.ENEMY_ATTACKING;

                // Báo cho hệ thống VFX biết đây là hiệp gồng (Truyền ID âm)
                bm.activeMoveId = -move.id;

                bm.isPlayingMoveAnim = true;
                bm.moveAnimFrame = 0;
                bm.moveAnimCounter = 0;
                bm.isPlayerAttackingAnim = isPlayerAttacking;

                return true; // Ngắt hàm, chờ hiệp 2 mới chém!
            }
            else if (attacker.isCharging) {
                // XẢ CHIÊU (TURN 2) -> Tắt cờ gồng để lao xuống tính sát thương ở đoạn dưới
                attacker.isCharging = false;
                attacker.isHidden = false;
            }
        }

        // =======================================================
        // [CẬP NHẬT] 1.5. CHIÊU QUÁ NHIỆT (MUST RECHARGE MOVES)
        // Bao gồm: Hyper Beam (63), Giga Impact, Blast Burn, Frenzy Plant, Hydro Cannon...
        // Đánh xong hiệp trước, hiệp này phải nghỉ ngơi.
        // =======================================================
        if (attacker.isRecharging) {
            // Tắt cờ nghỉ ngơi để turn sau đánh lại bình thường
            attacker.isRecharging = false;

            GameUtils.appendLog("\n%s must recharge!", attacker.base.name);
            bm.setDialog(GameUtils.getLog());
            bm.battleState = isPlayerAttacking ? BattleState.PLAYER_ATTACKING : BattleState.ENEMY_ATTACKING;

            // Gọi VFX Khói bốc lên (ID 63)
            bm.activeMoveId = -move.id;
            bm.isPlayingMoveAnim = true;
            bm.moveAnimFrame = 0;
            bm.moveAnimCounter = 0;
            bm.isPlayerAttackingAnim = isPlayerAttacking;

            return true; // Ngắt hàm, mất nguyên 1 lượt chỉ để đứng thở!
        }

        // 2. Magnitude (Đổi power trước)
        if (move.id == 222) {
            int roll = GameUtils.randomIntWithTarget(100);
            int magLevel = (roll < 5) ? 4 : (roll < 15) ? 5 : (roll < 35) ? 6 : (roll < 65) ? 7 : (roll < 85) ? 8 : (roll < 95) ? 9 : 10;
            move.power = (magLevel == 4) ? 10 : (magLevel == 5) ? 30 : (magLevel == 6) ? 50 : (magLevel == 7) ? 70 : (magLevel == 8) ? 90 : (magLevel == 9) ? 110 : 150;

            bm.currentMagnitudeLevel = magLevel;

            GameUtils.appendLog("\n%s used %s! Magnitude %d!", attacker.base.name, move.name, magLevel);
        } else {
            GameUtils.appendLog("\n%s used %s!", attacker.base.name, move.name);
        }
        attacker.lastUsedMove = move;

        // 3. Protect / Detect
        if (move.id == 182 || move.id == 197) {
            attacker.lastUsedMove = move;

            // Giới hạn đáy ở mức 6 lần spam (Tỉ lệ 1/729 ~ 0.13%)
            int effectiveTurns = Math.min(attacker.protectTurns, 6);
            double successChance = 100.0 / Math.pow(3, effectiveTurns);

            // Quay xổ số bằng số thực (từ 0.0 đến 100.0) để bắt được cả số lẻ 0.13%
            double roll = GameUtils.randomDouble() * 100.0;

            if (roll <= successChance) {
                attacker.isProtected = true;
                attacker.protectTurns++; // Tăng bộ đếm spam
                GameUtils.appendLog("\n%s protected itself!", attacker.base.name);
            } else {
                attacker.protectTurns = 0; // Xịt thì reset bộ đếm về 0
                GameUtils.appendLog("\nBut it failed!");
            }

            triggerAnimationAndEnd(bm, move, isPlayerAttacking);

            return true;
        }

        // 4. Belly Drum
        if (move.id == 187) {
            int hpCost = attacker.maxHp / 2;
            if (attacker.currentHp > hpCost) {
                if (isPlayerAttacking) { bm.targetPlayerHp = Math.max(0, attacker.currentHp - hpCost); bm.isPlayerHit = true; }
                else { bm.targetEnemyHp = Math.max(0, attacker.currentHp - hpCost); bm.isEnemyHit = true; }
                GameUtils.appendLog("\n%s cut its own HP and maximized its ATTACK!", attacker.base.name);
            } else {
                GameUtils.appendLog("\nBut it failed!");
            }
            bm.setDialog(GameUtils.getLog());
            bm.battleState = isPlayerAttacking ? BattleState.PLAYER_ATTACKING : BattleState.ENEMY_ATTACKING;
            return true;
        }

        // =======================================================
        // [THÊM MỚI Ở ĐÂY] - XỬ LÝ CHIÊU SUBSTITUTE (164)
        // =======================================================
        if (move.id == 164) {
            attacker.lastUsedMove = move;
            int hpCost = attacker.maxHp / 4; // Cost: 25% máu tối đa

            // Điều kiện thành công: Máu hiện tại phải lớn hơn lượng máu tiêu hao VÀ chưa có thế thân
            if (attacker.currentHp > hpCost && !attacker.hasSubstitute) {
                // 1. Trừ 25% HP
                if (isPlayerAttacking) {
                    bm.targetPlayerHp = Math.max(0, attacker.currentHp - hpCost);
                    bm.isPlayerHit = true;
                } else {
                    bm.targetEnemyHp = Math.max(0, attacker.currentHp - hpCost);
                    bm.isEnemyHit = true;
                }

                // 2. Bật cờ Thế Thân
//                attacker.hasSubstitute = true;
                attacker.substituteHp = hpCost; // [THÊM DÒNG NÀY]: Bơm lượng máu đã hiến tế sang cho búp bê!

                GameUtils.appendLog("\n%s put in a substitute!", attacker.base.name);
            } else {
                // Nếu máu <= 25% hoặc đã có búp bê rồi thì chiêu xịt
                GameUtils.appendLog("\nBut it failed!");
            }

            // Gọi hàm chạy VFX và kết thúc turn (sẽ tự động bắn sang BattleVFX case 164 sếp đã làm)
            boolean isFromMetronome = GameUtils.getLog().contains("wagged its finger");

            if (isFromMetronome) {
                bm.queuedAnimId = 164; // Nhét Substitute vào hàng chờ
                setupAnimation(bm, 118, move, isPlayerAttacking); // Chiếu phim vẫy ngón tay (118) trước!

                // Ép State để giấu Menu và hiện thoại
                bm.setDialog(GameUtils.getLog());
                bm.battleState = isPlayerAttacking ? BattleState.PLAYER_ATTACKING : BattleState.ENEMY_ATTACKING;
            } else {
                // Nếu đánh bình thường thì gọi hàm kết thúc như cũ
                triggerAnimationAndEnd(bm, move, isPlayerAttacking);
            }
            return true;
        }
        // =======================================================

        // 5. Explosion / Self-Destruct
        if (move.id == 153 || move.id == 120) {
            int pAbId = (bm.playerPokemon.ability != null) ? bm.playerPokemon.ability.id : -1;
            int eAbId = (bm.enemyPokemon.ability != null) ? bm.enemyPokemon.ability.id : -1;
            if (pAbId == 43 || eAbId == 43) {
                Pokemon dampMon = (pAbId == 43) ? bm.playerPokemon : bm.enemyPokemon;
                GameUtils.appendLog("\n%s's %s prevents %s from using %s!", dampMon.base.name, dampMon.ability.name, attacker.base.name, move.name);
                bm.updateHandler.triggerAbilityPopup(dampMon.ability.name, pAbId == 43);
                bm.setDialog(GameUtils.getLog());
                bm.battleState = isPlayerAttacking ? BattleState.PLAYER_ATTACKING : BattleState.ENEMY_ATTACKING;
                return true;
            }
            if (isPlayerAttacking) { bm.targetPlayerHp = 0; bm.isPlayerHit = true; }
            else { bm.targetEnemyHp = 0; bm.isEnemyHit = true; }
            GameUtils.appendLog("\n%s blew up!", attacker.base.name);
        }

        // 6. Disable
        if (move.id == 50) {
            if (defender.disabledMove != null || defender.lastUsedMove == null || defender.lastUsedMove.id == 165) {
                GameUtils.appendLog("\nBut it failed!");
            } else {
                defender.disabledMove = defender.lastUsedMove;
                defender.disableTurns = 4;
                GameUtils.appendLog("\n%s's %s was disabled!", defender.base.name, defender.disabledMove.name);
            }
            triggerAnimationAndEnd(bm, move, isPlayerAttacking);
            return true;
        }

        // 7. Focus Energy
        if (move.id == 116) {
            if (!attacker.hasFocusEnergy) {
                attacker.hasFocusEnergy = true;
                GameUtils.appendLog("\n%s is getting pumped!", attacker.base.name);
            }
            else GameUtils.appendLog("\nBut it failed!");
            triggerAnimationAndEnd(bm, move, isPlayerAttacking);
            return true;
        }

        // 8. Encore
        if (move.id == 227) {
            if (defender.lastUsedMove == null || defender.lastUsedMove.id == 165 || defender.lastUsedMove.id == 227 || defender.encoreTurns > 0) {
                GameUtils.appendLog("\nBut it failed!");
            } else {
                defender.encoredMove = defender.lastUsedMove; defender.encoreTurns = 3;
                GameUtils.appendLog("\n%s received an encore!", defender.base.name);
            }
            triggerAnimationAndEnd(bm, move, isPlayerAttacking);
            return true;
        }

        // =======================================================
        // 9. NHÓM CHIÊU HỒI MÁU (HEALING MOVES)
        // Bao gồm: Hồi theo thời tiết (Moonlight, Synthesis...) và Hồi cố định (Recover, Roost...)
        // =======================================================
        boolean isWeatherHeal = (move.id == 235 || move.id == 236 || move.id == 234 || move.id == 659);
        boolean isNormalHeal = (move.id == 105 || move.id == 135 || move.id == 355 || move.id == 281 || move.id == 208 || move.id == 456);

        if (isWeatherHeal || isNormalHeal) {
            attacker.lastUsedMove = move;

            // Nếu máu đã đầy -> Báo Full HP và kết thúc lượt!
            if (attacker.currentHp >= attacker.maxHp) {
                GameUtils.appendLog("\n%s's HP is full!", attacker.base.name);
            }
            // Nếu đang mất máu -> Tiến hành hồi phục
            else {
                int healAmount = attacker.maxHp / 2; // Mặc định hồi 50% cho nhóm Recover, Roost...

                // Riêng nhóm thời tiết thì hồi theo buff/debuff của bầu trời
                if (isWeatherHeal) {
                    if (bm.weather == Weather.SUN) healAmount = (attacker.maxHp * 2) / 3; // Nắng: Hồi 66%
                    else if (bm.weather != Weather.NONE) healAmount = attacker.maxHp / 4; // Mưa, Tuyết, Cát: Hồi 25%
                }

                if (isPlayerAttacking) bm.targetPlayerHp = Math.min(attacker.maxHp, attacker.currentHp + healAmount);
                else bm.targetEnemyHp = Math.min(attacker.maxHp, attacker.currentHp + healAmount);

                GameUtils.appendLog("\n%s's HP was restored.", attacker.base.name);
            }

            triggerAnimationAndEnd(bm, move, isPlayerAttacking);
            return true;
        }

        // 10. Growth
        if (move.id == 74) {
            int stageInc = (bm.weather == Weather.SUN) ? 2 : 1;
            boolean changed = false;
            if (attacker.atkStage < 6) { attacker.atkStage = Math.min(6, attacker.atkStage + stageInc); changed = true; }
            if (attacker.spAStage < 6) { attacker.spAStage = Math.min(6, attacker.spAStage + stageInc); changed = true; }

            if (!changed) GameUtils.appendLog("\n%s's stats won't go any higher!", attacker.base.name);
            else {
                String txt = (stageInc == 2) ? "rose sharply" : "rose";
                GameUtils.appendLog("\n%s's Attack and Sp. Atk %s!", attacker.base.name, txt);
            }
            triggerAnimationAndEnd(bm, move, isPlayerAttacking);
            return true;
        }

        // =======================================================
        // 11. GỌI THỜI TIẾT (WEATHER MOVES)
        // Xử lý thẳng ở đây để 100% xuyên mọi loại khiên (Protect) hay né (Fly, Dig)
        // =======================================================
        if (move.id == 241 || move.id == 240 || move.id == 201 || move.id == 258) {
            attacker.lastUsedMove = move;

            if (move.id == 241) {
                if (bm.weather != Weather.SUN) { bm.weather = Weather.SUN; bm.weatherTurns = 5; GameUtils.appendLog("\nThe sunlight got bright!"); }
                else GameUtils.appendLog("\nBut it failed!");
            }
            else if (move.id == 240) {
                if (bm.weather != Weather.RAIN) { bm.weather = Weather.RAIN; bm.weatherTurns = 5; GameUtils.appendLog("\nIt started to rain!"); }
                else GameUtils.appendLog("\nBut it failed!");
            }
            else if (move.id == 201) {
                if (bm.weather != Weather.SANDSTORM) { bm.weather = Weather.SANDSTORM; bm.weatherTurns = 5; GameUtils.appendLog("\nA sandstorm brewed!"); }
                else GameUtils.appendLog("\nBut it failed!");
            }
            else if (move.id == 258) {
                if (bm.weather != Weather.HAIL) { bm.weather = Weather.HAIL; bm.weatherTurns = 5; GameUtils.appendLog("\nIt started to hail!"); }
                else GameUtils.appendLog("\nBut it failed!");
            }

            triggerAnimationAndEnd(bm, move, isPlayerAttacking);
            return true;
        }

        // =======================================================
        // 12. WHIRLWIND (18) & ROAR (46) - Lốc cuốn / Gầm rú ép đổi mục tiêu
        // =======================================================
        if (move.id == 18 || move.id == 46) {
            attacker.lastUsedMove = move;

            // (Tùy chọn) Chống chỉ định với đặc tính Suction Cups (Cốc hút) hoặc chiêu Ingrain (Bám rễ)
            int defAbId = (defender.ability != null) ? defender.ability.id : -1;
            if (defAbId == 121) { // 121 là ID của Suction Cups
                GameUtils.appendLog("\n%s anchors itself with Suction Cups!", defender.base.name);
                triggerAnimationAndEnd(bm, move, isPlayerAttacking);
                return true;
            }

            if (!bm.isTrainerBattle) {
                // ---------------------------------------------------
                // TRƯỜNG HỢP 1: ĐÁNH WILD POKEMON -> KẾT THÚC TRẬN TỨC THÌ
                // ---------------------------------------------------
                GameUtils.appendLog("\n%s was blown away!", defender.base.name);
                bm.setDialog(GameUtils.getLog());

                // Set trạng thái chuẩn bị thoát trận
                bm.nextState = BattleState.BATTLE_END; // (Sếp check lại tên biến thoát trận bên sếp nhé)
                bm.battleState = BattleState.WAIT_FOR_INPUT;
                return true;
            }
            else {
                // ---------------------------------------------------
                // TRƯỜNG HỢP 2: ĐÁNH TRAINER -> LÔI RANDOM POKEMON KHÁC RA
                // ---------------------------------------------------
                java.util.List<Pokemon> availableMons = new java.util.ArrayList<>();

                // Trỏ đúng vào mảng party của enemyTrainer (NPC)
                if (isPlayerAttacking && bm.enemyTrainer != null && bm.enemyTrainer.party != null) {
                    for (Pokemon p : bm.enemyTrainer.party) {
                        // Chỉ bốc những con còn sống và đang ở ngoài Pokéball
                        if (p != null && p != defender && p.currentHp > 0) availableMons.add(p);
                    }
                }
                // Trỏ đúng vào túi đồ của người chơi (Player)
                else if (!isPlayerAttacking && bm.gp.player.party != null && bm.gp.player.party.members != null) {
                    for (Pokemon p : bm.gp.player.party.members) {
                        if (p != null && p != defender && p.currentHp > 0) availableMons.add(p);
                    }
                }

                // Nếu đội hình địch không còn ai sống sót ngoài con đang đứng trên sân -> Xịt
                if (availableMons.isEmpty()) {
                    GameUtils.appendLog("\nBut it failed!");
                }
                else {
                    // Lấy ngẫu nhiên 1 nạn nhân mới
                    Pokemon nextMon = availableMons.get(new java.util.Random().nextInt(availableMons.size()));

                    // Xóa sạch các buff/debuff cũ của con bị lôi ra
                    nextMon.resetVolatileStatuses();

                    // =======================================================
                    // [SỬA Ở ĐÂY]: NHÉT VÀO PHÒNG CHỜ, KHÔNG ĐỔI ẢNH VỘI!
                    // =======================================================
                    bm.pendingSwitchMon = nextMon;

                    if (isPlayerAttacking) {
                        GameUtils.appendLog("\n%s was dragged out!", nextMon.base.name);
                    }
                    else {
                        GameUtils.appendLog("\n%s was dragged out!", nextMon.base.name);
                    }
                }

                // Trả về State đánh nhau bình thường
                triggerAnimationAndEnd(bm, move, isPlayerAttacking);
                return true;
            }
        }

        // 13. BỘ 3 MÀN CHẮN BẢO VỆ (Light Screen, Reflect, Safeguard)
        if (move.id == 113|| move.id == 115 || move.id == 219) {
            attacker.lastUsedMove = move;

            if (move.id == 113) { // Light Screen
                if (attacker.hasLightScreen) GameUtils.appendLog("\nBut it failed!");
                else {
                    attacker.hasLightScreen = true; attacker.lightScreenTurns = 5;
                    GameUtils.appendLog("\nLight Screen made %s's team stronger against special moves!", attacker.base.name);
                }
            }
            else if (move.id == 115) { // Reflect
                if (attacker.hasReflect) GameUtils.appendLog("\nBut it failed!");
                else {
                    attacker.hasReflect = true; attacker.reflectTurns = 5;
                    GameUtils.appendLog("\nReflect made %s's team stronger against physical moves!", attacker.base.name);
                }
            }
            else if (move.id == 219) { // Safeguard
                if (attacker.hasSafeguard) GameUtils.appendLog("\nBut it failed!");
                else {
                    attacker.hasSafeguard = true; attacker.safeguardTurns = 5;
                    GameUtils.appendLog("\n%s's team became cloaked in a mystical veil!", attacker.base.name);
                }
            }
            triggerAnimationAndEnd(bm, move, isPlayerAttacking);
            return true;
        }

        // =======================================================
        // 14. STOCKPILE (254) - Nuốt năng lượng, buff Thủ & Thủ Phép
        // =======================================================
        if (move.id == 254) {
            attacker.lastUsedMove = move;
            if (attacker.stockpileCount >= 3) {
                GameUtils.appendLog("\nBut it failed!"); // Max 3 lần
            } else {
                attacker.stockpileCount++;
                GameUtils.appendLog("\n%s stockpiled %d!", attacker.base.name, attacker.stockpileCount);

                boolean defChanged = false;
                boolean spdChanged = false;
                if (attacker.defStage < 6) { attacker.defStage++; attacker.stockpileDefBoost++; defChanged = true; }
                if (attacker.spDStage < 6) { attacker.spDStage++; attacker.stockpileSpDefBoost++; spdChanged = true; }

                if (defChanged) GameUtils.appendLog("\n%s's Defense rose!", attacker.base.name);
                if (spdChanged) GameUtils.appendLog("\n%s's Sp. Def rose!", attacker.base.name);
            }
            triggerAnimationAndEnd(bm, move, isPlayerAttacking);
            return true;
        }

        // =======================================================
        // 15. SWALLOW (256) - Nuốt chửng năng lượng để hồi máu
        // =======================================================
        if (move.id == 256) {
            attacker.lastUsedMove = move;
            if (attacker.stockpileCount == 0 || attacker.currentHp >= attacker.maxHp) {
                if (attacker.currentHp >= attacker.maxHp && attacker.stockpileCount > 0) {
                    GameUtils.appendLog("\n%s's HP is full!", attacker.base.name);
                } else {
                    GameUtils.appendLog("\nBut it failed!");
                }
            } else {
                // Hồi máu: 1 cục = 25%, 2 cục = 50%, 3 cục = 100%
                int healFraction = (attacker.stockpileCount == 1) ? 4 : (attacker.stockpileCount == 2) ? 2 : 1;
                int healAmount = attacker.maxHp / healFraction;

                if (isPlayerAttacking) bm.targetPlayerHp = Math.min(attacker.maxHp, attacker.currentHp + healAmount);
                else bm.targetEnemyHp = Math.min(attacker.maxHp, attacker.currentHp + healAmount);

                GameUtils.appendLog("\n%s's HP was restored.", attacker.base.name);

                // Tiêu hóa xong thì trừ lại Giáp
                attacker.defStage -= attacker.stockpileDefBoost;
                attacker.spDStage -= attacker.stockpileSpDefBoost;
                attacker.stockpileCount = 0;
                attacker.stockpileDefBoost = 0;
                attacker.stockpileSpDefBoost = 0;
                GameUtils.appendLog("\n%s's stockpiled effect wore off!", attacker.base.name);
            }
            triggerAnimationAndEnd(bm, move, isPlayerAttacking);
            return true;
        }

        // =======================================================
        // 16. HAZE (114) - SƯƠNG BĂNG TẨY TRẦN (RESET TOÀN BỘ CHỈ SỐ)
        // =======================================================
        if (move.id == 114) {
            attacker.lastUsedMove = move;

            // 1. Reset 7 chỉ số của phe Ta về 0
            attacker.atkStage = 0;
            attacker.defStage = 0;
            attacker.spAStage = 0;
            attacker.spDStage = 0;
            attacker.spdStage = 0;
            attacker.accStage = 0;
            attacker.evaStage = 0;

            // 2. Reset 7 chỉ số của phe Địch về 0
            defender.atkStage = 0;
            defender.defStage = 0;
            defender.spAStage = 0;
            defender.spDStage = 0;
            defender.spdStage = 0;
            defender.accStage = 0;
            defender.evaStage = 0;

            // Báo cáo khung thoại
            GameUtils.appendLog("\nAll stat changes were eliminated!");

            // Chạy Animation Sương Băng và kết thúc lượt
            triggerAnimationAndEnd(bm, move, isPlayerAttacking);
            return true;
        }

        // =======================================================
        // 17. NHÓM STATUS PIVOT: Teleport (100), Baton Pass (226), Parting Shot (575)
        // =======================================================
        if (move.id == 100 || move.id == 226 || move.id == 575) {
            attacker.lastUsedMove = move;

            if (bm.isTrainerBattle) {
                // ĐẤU VỚI TRAINER: Hóa thành chiêu đổi tướng (Pivot Free Switch)
                if (isPlayerAttacking) {
                    if (move.id == 226) GameUtils.appendLog("\n%s is preparing to pass the baton!", attacker.base.name);
                    else if (move.id == 575) GameUtils.appendLog("\n%s left with a parting shot!", attacker.base.name);
                    else GameUtils.appendLog("\n%s is preparing to switch out!", attacker.base.name);

                    bm.setDialog(GameUtils.getLog());

                    bm.activeMoveId = move.id;
                    bm.isPlayingMoveAnim = true; bm.moveAnimFrame = 0; bm.moveAnimCounter = 0; bm.isPlayerAttackingAnim = true;

                    bm.nextState = BattleState.PARTY_SCREEN;
                    bm.battleState = BattleState.WAIT_FOR_INPUT;
                } else {
                    // Kẻ địch AI xài: Đổi ngẫu nhiên
                    java.util.List<Pokemon> availableMons = new java.util.ArrayList<>();
                    for (Pokemon p : bm.enemyTrainer.party) {
                        if (p != null && p != attacker && p.currentHp > 0) availableMons.add(p);
                    }
                    if (availableMons.isEmpty()) {
                        GameUtils.appendLog("\nBut it failed!");
                        triggerAnimationAndEnd(bm, move, false);
                    } else {
                        Pokemon nextMon = availableMons.get(new java.util.Random().nextInt(availableMons.size()));
                        nextMon.resetVolatileStatuses(); // (Lưu ý: Baton pass xịn sẽ không reset mà copy status, nhưng ta cứ xài tạm reset cho mượt game nhé)
                        bm.pendingSwitchMon = nextMon;
                        GameUtils.appendLog("\n%s went back to %s!", attacker.base.name, bm.enemyTrainer.name);
                        triggerAnimationAndEnd(bm, move, false);
                    }
                }
                return true;
            }
            else {
                // ĐÁNH WILD POKEMON
                if (move.id == 100) {
                    GameUtils.appendLog("\n%s fled from battle!", attacker.base.name);
                    bm.nextState = BattleState.BATTLE_END;
                } else {
                    GameUtils.appendLog("\nBut it failed!"); // Baton Pass ở Wild Battle thì xịt
                    triggerAnimationAndEnd(bm, move, isPlayerAttacking);
                    return true;
                }

                bm.setDialog(GameUtils.getLog());
                bm.activeMoveId = move.id;
                bm.isPlayingMoveAnim = true; bm.moveAnimFrame = 0; bm.moveAnimCounter = 0; bm.isPlayerAttackingAnim = isPlayerAttacking;
                bm.battleState = BattleState.WAIT_FOR_INPUT;
                return true;
            }
        }

        // =======================================================
        // 18. BIDE (117) - NHẪN NHỊN (TÍCH LŨY VÀ PHẢN SÁT THƯƠNG x2)
        // =======================================================
        if (move.id == 117) {
            attacker.lastUsedMove = move;

            // NẾU CHƯA GỒNG -> BẮT ĐẦU GỒNG (Hiệp 1)
            if (!attacker.isBiding) {
                attacker.isBiding = true;
                attacker.bideTurns = 2; // 2 hiệp đứng im làm bao cát
                attacker.bideDamage = 0; // Khởi tạo bình chứa rỗng
                GameUtils.appendLog("\n%s is storing energy!", attacker.base.name);

                // Kích hoạt VFX Gồng (ID âm)
                bm.activeMoveId = -move.id;
                bm.isPlayingMoveAnim = true; bm.moveAnimFrame = 0; bm.moveAnimCounter = 0; bm.isPlayerAttackingAnim = isPlayerAttacking;
                bm.setDialog(GameUtils.getLog());
                bm.battleState = isPlayerAttacking ? BattleState.PLAYER_ATTACKING : BattleState.ENEMY_ATTACKING;
                return true;
            }
            // NẾU ĐANG GỒNG
            else {
                attacker.bideTurns--;

                // NẾU VẪN CÒN LƯỢT GỒNG
                if (attacker.bideTurns > 0) {
                    GameUtils.appendLog("\n%s is storing energy!", attacker.base.name);
                    bm.activeMoveId = -move.id; // Chạy lại VFX gồng
                    bm.isPlayingMoveAnim = true; bm.moveAnimFrame = 0; bm.moveAnimCounter = 0; bm.isPlayerAttackingAnim = isPlayerAttacking;
                    bm.setDialog(GameUtils.getLog());
                    bm.battleState = isPlayerAttacking ? BattleState.PLAYER_ATTACKING : BattleState.ENEMY_ATTACKING;
                    return true;
                }
                // NẾU ĐÃ HẾT LƯỢT GỒNG -> XẢ CHIÊU!
                else {
                    attacker.isBiding = false;

                    // Kiểm tra xem có tích được tí sát thương nào không (Địch không đánh hoặc đánh miss)
                    if (attacker.bideDamage == 0) {
                        GameUtils.appendLog("\nBut it failed!");
                        triggerAnimationAndEnd(bm, move, isPlayerAttacking);
                        return true;
                    }

                    // Kiểm tra kháng hệ (Bide là hệ Normal, không có tác dụng với hệ Ghost)
                    if (defender.base.type1 == PokemonType.GHOST || defender.base.type2 == PokemonType.GHOST) {
                        GameUtils.appendLog("\nIt doesn't affect %s...", defender.base.name);
                        triggerAnimationAndEnd(bm, move, isPlayerAttacking);
                        return true;
                    }

                    // =======================================================
                    // VƯỢT QUA HẾT -> XẢ SÁT THƯƠNG GẤP ĐÔI!
                    // =======================================================
                    int finalDamage = attacker.bideDamage * 2;
                    GameUtils.appendLog("\n%s unleashed energy!", attacker.base.name);

                    if (isPlayerAttacking) {
                        bm.targetEnemyHp = Math.max(0, defender.currentHp - finalDamage);
                        bm.isEnemyHit = true;
                        bm.pendingDamage = finalDamage; // Đẩy vào hàng đợi để nảy số Popup
                    } else {
                        bm.targetPlayerHp = Math.max(0, defender.currentHp - finalDamage);
                        bm.isPlayerHit = true;
                        bm.pendingDamage = finalDamage;
                    }

                    attacker.bideDamage = 0; // Đổ xong thì úp bình

                    // Kích hoạt VFX xả chiêu thực sự (ID dương)
                    bm.activeMoveId = move.id;
                    bm.isPlayingMoveAnim = true; bm.moveAnimFrame = 0; bm.moveAnimCounter = 0; bm.isPlayerAttackingAnim = isPlayerAttacking;
                    bm.setDialog(GameUtils.getLog());
                    bm.battleState = isPlayerAttacking ? BattleState.PLAYER_ATTACKING : BattleState.ENEMY_ATTACKING;
                    return true;
                }
            }
        }

        /// =======================================================
        /// 19. TRANSFORM (144) - ĐÃ SỬA LỖI STATE KẸT MENU
        /// =======================================================
        else if (move.id == 144) {
            boolean isFromMetronome = GameUtils.getLog().contains("wagged its finger");

            if (defender.isTransformed || defender.base.id == 132 || defender.base.id == 151) {
                GameUtils.appendLog("\nBut it failed!");
                // [ĐÃ SỬA]: Nếu xịt mà do Metronome gọi thì vẫn phải chiếu phim lắc ngón tay!
                setupAnimation(bm, isFromMetronome ? 118 : move.id, move, isPlayerAttacking);
            } else {
                // CHỈ ĐẨY VÀO HÀNG ĐỢI, CHỜ RENDERER FRAME 50 BÚNG DATA
                bm.pendingTransformAttacker = attacker;
                bm.pendingTransformTarget = defender;
                GameUtils.appendLog("\n%s transformed into %s!", attacker.base.name, defender.base.name);

                if (isFromMetronome) {
                    bm.queuedAnimId = 144; // Nhét Transform vào hàng chờ
                    setupAnimation(bm, 118, move, isPlayerAttacking); // Chạy VFX vẫy ngón tay trước
                } else {
                    setupAnimation(bm, 144, move, isPlayerAttacking); // Chạy thẳng Transform
                }
            }

            // =======================================================
            // [ĐÃ SỬA TẠI ĐÂY]: BẮT BUỘC PHẢI ÉP STATE VÀ DIALOG!
            // Chuyển sang ATTACKING để giấu Skill Menu đi và hiện khung chữ!
            // =======================================================
            bm.setDialog(GameUtils.getLog());
            bm.battleState = isPlayerAttacking ? BattleState.PLAYER_ATTACKING : BattleState.ENEMY_ATTACKING;

            return true;
        }

        return false;
    }
}
