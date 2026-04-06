package Battle;

import GUI.UIAssets;
import Pokemon.Move;
import Pokemon.Pokemon;
import Pokemon.StatusCondition;
import Pokemon.SpriteAnim;
import Pokemon.PokemonType;
import Pokemon.TypeChart;
import Pokemon.MoveRegistry;
import main.GamePanel;
import utils.GameUtils;

import java.awt.*;
import java.awt.image.BufferedImage;

public class BattleUIRenderer {
    GamePanel gp;
    BattleManager bm;
    BattleAssets assets;
    BattleTextRenderer textR;

    public int selectedPartySlot = -1;
    private Pokemon lastEnemyPokemon = null;
    private StatusCondition displayedEnemyStatus = StatusCondition.NONE;
    private Pokemon lastPlayerPokemon = null;
    private StatusCondition displayedPlayerStatus = StatusCondition.NONE;

    public BattleUIRenderer(GamePanel gp, BattleManager bm, BattleAssets assets, BattleTextRenderer textR) {
        this.gp = gp;
        this.bm = bm;
        this.assets = assets;
        this.textR = textR;
    }

    public void drawUI(Graphics2D g2, boolean isEvolving, int eFrameOffset, int pFrameOffset, int eSlotOffset, int pSlotOffset) {
        if (assets.enemyHpBox == null || assets.playerHpBox == null || assets.dialogBox == null || assets.menuBox == null) return;

        if (bm.enemyPokemon != null) {
            if (!bm.isPlayingMoveAnim || lastEnemyPokemon != bm.enemyPokemon) {
                displayedEnemyStatus = bm.enemyPokemon.status;
                lastEnemyPokemon = bm.enemyPokemon;
            }
        }
        if (bm.playerPokemon != null) {
            if (!bm.isPlayingMoveAnim || lastPlayerPokemon != bm.playerPokemon) {
                displayedPlayerStatus = bm.playerPokemon.status;
                lastPlayerPokemon = bm.playerPokemon;
            }
        }

        Rectangle r;
        int textScale = 2;

        if (!isEvolving) {
            // ENEMY HP BOX
            // [CẬP NHẬT] Gộp trạng thái: Đang nhận tiền HOẶC đang chờ bấm nút để kết thúc trận
            boolean isBattleEnding = (bm.battleState == BattleState.MONEY_GAIN) ||
                    (bm.battleState == BattleState.WAIT_FOR_INPUT && bm.nextState == BattleState.BATTLE_END);

            // ==========================================
            // ENEMY HP BOX
            // ==========================================
            // Giấu sạch UI nếu đang Intro Entity.Trainer HOẶC đang kết thúc trận
            boolean hideEnemyUI = (bm.battleState == BattleState.TRAINER_INTRO)
                    || isBattleEnding
                    || (!bm.isTrainerBattle && bm.enemyTrainer.party[0] == null)
                    ;

            if (!hideEnemyUI) {
                if (bm.uiDebugger.isVisible[0]) {
                    r = bm.uiDebugger.uiElements[0];
                    g2.drawImage(assets.enemyHpBox, r.x + eFrameOffset, r.y, r.width, r.height, null);
                }
                if (bm.enemyPokemon != null) {
                    if (bm.uiDebugger.isVisible[1]) {
                        r = bm.uiDebugger.uiElements[1];
                        float enemyHpPercent = (float) bm.enemyPokemon.currentHp / bm.enemyPokemon.maxHp;
                        if (enemyHpPercent > 0.5f) g2.setColor(Color.GREEN);
                        else if (enemyHpPercent > 0.2f) g2.setColor(Color.YELLOW);
                        else g2.setColor(Color.RED);
                        g2.fillRect(r.x + eFrameOffset, r.y, (int) (r.width * enemyHpPercent), r.height);
                    }
                    if (bm.uiDebugger.isVisible[12]) {
                        r = bm.uiDebugger.uiElements[12];
                        textR.drawCustomText(g2, bm.enemyPokemon.base.name, r.x + eFrameOffset, r.y, r.height / 10f, true, Color.DARK_GRAY);
                    }
                    if (bm.uiDebugger.isVisible[9]) {
                        r = bm.uiDebugger.uiElements[9];
                        textR.drawCustomText(g2, "" + bm.enemyPokemon.level, r.x + eFrameOffset, r.y, r.height / 10f, true, Color.DARK_GRAY);
                    }
                    if (bm.uiDebugger.isVisible[24]) {
                        r = bm.uiDebugger.uiElements[24];
                        BufferedImage enemyGenderIcon = null;
                        if (bm.enemyPokemon.gender == 0) enemyGenderIcon = assets.male;
                        else if (bm.enemyPokemon.gender == 1) enemyGenderIcon = assets.female;
                        if (enemyGenderIcon != null) g2.drawImage(enemyGenderIcon, r.x + eFrameOffset, r.y, r.width, r.height, null);
                    }
                    if (bm.enemyPokemon.isShiny && bm.uiDebugger.isVisible[29] && assets.blinkIcons[1] != null) {
                        r = bm.uiDebugger.uiElements[29];
                        g2.drawImage(assets.blinkIcons[1], r.x + eFrameOffset, r.y, r.width, r.height, null);
                    }
                    // ==========================================
                    // [THÊM MỚI] Vẽ Status cho Kẻ Địch
                    // ==========================================
                    if (bm.uiDebugger.isVisible[31]) {
                        r = bm.uiDebugger.uiElements[31];

                        // [CẬP NHẬT] Lấy Status từ Biến Đệm (Displayed) thay vì Data Gốc
                        String statusKey = getStatusIconKey(displayedEnemyStatus);

                        if (statusKey == null && bm.uiDebugger.isActive) statusKey = "sts_sleep";

                        if (statusKey != null) {
                            BufferedImage statusImg = gp.uiAssets.atlas.get(statusKey);
                            if (statusImg != null) {
                                g2.drawImage(statusImg, r.x + eFrameOffset, r.y, r.width, r.height, null);
                            }
                        }
                    }
                }



                if (bm.isEnemyCaught && bm.uiDebugger.isVisible[26]) {
                    r = bm.uiDebugger.uiElements[26];
                    g2.drawImage(assets.slotLive, r.x + eFrameOffset, r.y, r.width, r.height, null);
                }
            } // Kết thúc vẽ ENEMY HP BOX

            // PLAYER HP BOX
            if (bm.isPlayerPokemonOut || bm.uiDebugger.isActive) {
                if (bm.uiDebugger.isVisible[2]) { r = bm.uiDebugger.uiElements[2]; g2.drawImage(assets.playerHpBox, r.x + pFrameOffset, r.y, r.width, r.height, null); }
                if (bm.playerPokemon != null) {
                    if (bm.uiDebugger.isVisible[3]) {
                        r = bm.uiDebugger.uiElements[3];
                        float playerHpPercent = (float) bm.playerPokemon.currentHp / bm.playerPokemon.maxHp;
                        if (playerHpPercent > 0.5f) g2.setColor(Color.GREEN); else if (playerHpPercent > 0.2f) g2.setColor(Color.YELLOW); else g2.setColor(Color.RED);
                        g2.fillRect(r.x + pFrameOffset, r.y, (int) (r.width * playerHpPercent), r.height);
                    }
                    if (bm.uiDebugger.isVisible[13]) { r = bm.uiDebugger.uiElements[13]; textR.drawCustomText(g2, bm.playerPokemon.base.name, r.x + pFrameOffset, r.y, r.height / 10f,true, Color.DARK_GRAY); }
                    if (bm.uiDebugger.isVisible[10]) { r = bm.uiDebugger.uiElements[10]; textR.drawCustomText(g2, "" + bm.playerPokemon.level, r.x + pFrameOffset, r.y, r.height / 10f, true, Color.DARK_GRAY); }
                    if (bm.uiDebugger.isVisible[11]) { r = bm.uiDebugger.uiElements[11]; textR.drawCustomText(g2, String.format("%2d / %2d", bm.playerPokemon.currentHp, bm.playerPokemon.maxHp), r.x + pFrameOffset, r.y, r.height / 10f, true, Color.DARK_GRAY); }

                    if (bm.uiDebugger.isVisible[25]) {
                        r = bm.uiDebugger.uiElements[25];
                        BufferedImage playerGenderIcon = null;
                        if (bm.playerPokemon.gender == 0) playerGenderIcon = assets.male;
                        else if (bm.playerPokemon.gender == 1) playerGenderIcon = assets.female;
                        if (playerGenderIcon != null) g2.drawImage(playerGenderIcon, r.x + pFrameOffset, r.y, r.width, r.height, null);
                    }

                    if (bm.playerPokemon.isShiny && bm.uiDebugger.isVisible[29] && assets.blinkIcons[1] != null) {
                        r = bm.uiDebugger.uiElements[29];
                        int starX = 570;
                        int starY = 384;
                        g2.drawImage(assets.blinkIcons[1], starX, starY, r.width, r.height, null);
                    }

                    // ==========================================
                    // [THÊM MỚI] Vẽ Status (Trạng thái xấu) cho PHE TA
                    // ==========================================
                    if (bm.uiDebugger.isVisible[32]) {
                        r = bm.uiDebugger.uiElements[32];

                        // [CẬP NHẬT] Lấy Status từ Biến Đệm (Displayed) thay vì Data Gốc
                        String statusKey = getStatusIconKey(displayedPlayerStatus);

                        if (statusKey == null && bm.uiDebugger.isActive) statusKey = "sts_burn";

                        if (statusKey != null) {
                            BufferedImage statusImg = gp.uiAssets.atlas.get(statusKey);
                            if (statusImg != null) {
                                g2.drawImage(statusImg, r.x + pFrameOffset, r.y, r.width, r.height, null);
                            }
                        }
                    }

                    if (bm.uiDebugger.isVisible[8] && assets.expBar != null) {
                        r = bm.uiDebugger.uiElements[8];
                        float expPercent = Math.max(0f, Math.min(1.0f, (float) bm.playerPokemon.currentExp / bm.playerPokemon.expToNextLevel));
                        int currentExpWidth = (int) (r.width * expPercent);
                        if (currentExpWidth > 0) {
                            g2.setColor(GameUtils.getColor(64, 200, 248));
                            g2.fillRect(r.x + pFrameOffset, r.y, currentExpWidth, r.height);
                        }
                    }
                }
            }
        }

        // Quả Cầu Slots
        if (!bm.battleAnimFinished || bm.uiDebugger.isActive) {
            boolean isBattleEnding = (bm.battleState == BattleState.MONEY_GAIN) ||
                    (bm.battleState == BattleState.WAIT_FOR_INPUT && bm.nextState == BattleState.BATTLE_END);

            // Kẻ địch hoang dã (Hoặc team NPC)
            int[] enemyTeam = {0, 0, 0, 0, 0, 0};
            if (bm.enemyTrainer != null && !isBattleEnding) {
                for (int i = 0; i < 6; i++) {
                    if (bm.enemyTrainer.party[i] != null) {
                        if (bm.enemyTrainer.party[i].currentHp == bm.enemyTrainer.party[i].maxHp) enemyTeam[i] = 1;
                        else if (bm.enemyTrainer.party[i].currentHp > 0) enemyTeam[i] = 2;
                        else enemyTeam[i] = 3;
                    }
                }
            }

            int[] playerTeam = {0, 0, 0, 0, 0, 0};
            for (int i = 0; i < 6; i++) {
                Pokemon p = gp.player.party.members[i];
                if (p != null) {
                    if (p.currentHp == p.maxHp) playerTeam[i] = 1;
                    else if (p.currentHp > 0) playerTeam[i] = 2;
                    else playerTeam[i] = 3;
                }
            }

            if (bm.uiDebugger.isVisible[4] && !isBattleEnding) {
                r = bm.uiDebugger.uiElements[4]; g2.drawImage(assets.enemySlot, r.x + eSlotOffset, r.y, r.width, r.height, null);
                for (int i = 0; i < 6; i++) {
                    BufferedImage ballImg = (enemyTeam[i] == 1) ? assets.slotLive : (enemyTeam[i] == 2) ? assets.slotHalf : (enemyTeam[i] == 3) ? assets.slotDie : null;
                    if (ballImg != null) g2.drawImage(ballImg, 274 - (i * 27) + eSlotOffset, 149, 20, 20, null);
                }
            }
            if (bm.uiDebugger.isVisible[5]) {
                r = bm.uiDebugger.uiElements[5]; g2.drawImage(assets.playerSlot, r.x + pSlotOffset, r.y, r.width, r.height, null);
                for (int i = 0; i < 6; i++) {
                    BufferedImage ballImg = (playerTeam[i] == 1) ? assets.slotLive : (playerTeam[i] == 2) ? assets.slotHalf : (playerTeam[i] == 3) ? assets.slotDie : null;
                    if (ballImg != null) g2.drawImage(ballImg, 630 + (i * 30) + pSlotOffset, 389, 20, 20, null);
                }
            }
        }

        // HỘP THOẠI CHUNG VÀ CÁC MENU
        if (bm.battleState != BattleState.SKILL_MENU || bm.uiDebugger.isActive) {
            g2.drawImage(assets.dialogBox, 0, 480, 960, 192, null);

            if (bm.wrappedDialogText.isEmpty() && bm.currentDialogText != null && !bm.currentDialogText.isEmpty()) {
                boolean isMenuApproaching = (bm.battleState == BattleState.MAIN_MENU) ||
                        (bm.battleState == BattleState.WAIT_FOR_INPUT && bm.nextState == BattleState.MAIN_MENU);

                if (bm.battleState == BattleState.WAIT_FOR_INPUT &&
                        (bm.nextState == BattleState.TRAINER_THROWING || bm.nextState == BattleState.INTRO_SWITCH)) {
                    isMenuApproaching = false;
                }

                int maxTextWidth = isMenuApproaching ? 420 : 850;
                bm.wrappedDialogText = textR.calculateWrap(g2, bm.currentDialogText, textScale + 1, maxTextWidth);
            }

            if (!bm.wrappedDialogText.isEmpty() && bm.battleAnimFinished) {
                int safeIndex = Math.min(bm.dialogCharIndex, bm.wrappedDialogText.length());
                String visibleText = bm.wrappedDialogText.substring(0, safeIndex);
                textR.drawCustomText(g2, visibleText, 40, 520, textScale + 1, false, Color.WHITE);
            }

            // =======================================================
            // [ĐÃ NÂNG CẤP] CHỈ ĐIỂM MŨI TÊN ĐỎ CHỚP NHÁY
            // =======================================================
            // Mũi tên đỏ sẽ xuất hiện trong 2 trường hợp:
            // 1. Máy gõ chữ bị nghẹn do đầy 2 dòng (waitingForNextDialog == true)
            // 2. Chữ đã gõ xong hết sạch và đang ở trạng thái chờ người chơi (WAIT_FOR_INPUT)

            boolean isWaitingForScroll = bm.waitingForNextDialog;
            boolean isWaitingForState = (bm.battleState == BattleState.WAIT_FOR_INPUT && bm.dialogCharIndex >= bm.wrappedDialogText.length());

            if ((isWaitingForScroll || isWaitingForState) && (gp.eManager.timeCounter % 30 < 15)) {
                if (assets.pointerRed != null) {
                    g2.drawImage(assets.pointerRed, 450, 620, 10*3, 6*3, null);
                } else {
                    g2.setColor(Color.RED);
                    g2.fillPolygon(new int[]{420, 440, 430}, new int[]{620, 620, 640}, 3);
                }
            }

            if (bm.battleState == BattleState.MAIN_MENU && bm.dialogCharIndex >= bm.wrappedDialogText.length()) {
                g2.drawImage(assets.menuBox, 490, 480, 470, 190, null);
            }
        }

        // Bảng SKILL MENU
        if (bm.battleState == BattleState.SKILL_MENU && bm.playerPokemon != null) {
            if (bm.uiDebugger.isVisible[14]) {
                r = bm.uiDebugger.uiElements[14];
                g2.drawImage(assets.skill, r.x, r.y, r.width, r.height, null);
            }

            // 1. VÒNG LẶP CHỈ ĐỂ VẼ TÊN 4 CHIÊU LÊN BẢNG
            for (int i = 0; i < 4; i++) {
                Move m = bm.playerPokemon.moves[i];
                String moveName = (m != null) ? m.name : "-";
                if (bm.uiDebugger.isVisible[15 + i]) {
                    r = bm.uiDebugger.uiElements[15 + i];
                    textR.drawCustomText(g2, moveName, r.x, r.y, r.height / 10f, true, Color.DARK_GRAY);
                }
            }

            // 2. XÁC ĐỊNH CHIÊU THỨC ĐANG ĐƯỢC CON TRỎ (POINTER) CHỈ VÀO
            int targetIndex = (bm.pointerRow * 2) + bm.pointerCol;
            Move hoveredMove = bm.playerPokemon.moves[targetIndex];

            // Vẽ PP của chiêu đang chọn
            String currentPPText = (hoveredMove != null) ? String.format("%2d", bm.playerPokemon.currentPP[targetIndex]) : "--";
            String maxPPText = (hoveredMove != null) ? String.format("%2d", hoveredMove.maxPP) : "--";

            if (bm.uiDebugger.isVisible[19]) {
                r = bm.uiDebugger.uiElements[19];
                textR.drawCustomText(g2, currentPPText, r.x, r.y, r.height / 10f, true, Color.DARK_GRAY);
            }
            if (bm.uiDebugger.isVisible[20]) {
                r = bm.uiDebugger.uiElements[20];
                textR.drawCustomText(g2, maxPPText, r.x, r.y, r.height / 10f, true, Color.DARK_GRAY);
            }

            // =======================================================
            // 3. ĐÃ SỬA: VẼ ICON HỆ (TYPE) CHO CHIÊU ĐANG CHỌN (BÊN NGOÀI VÒNG LẶP)
            // =======================================================
            if (hoveredMove != null) {
                BufferedImage moveTypeImg = gp.uiAssets.atlas.get("t_" + hoveredMove.type.toString().toLowerCase());
                if (moveTypeImg != null) {
                    int moveTypeImgW = moveTypeImg.getWidth();
                    int moveTypeImgH = moveTypeImg.getHeight();
                    // Sửa gp thành null ở tham số ImageObserver cuối cùng cho an toàn
                    g2.drawImage(moveTypeImg, gp.uiWidth - 185, gp.uiHeight - 80, moveTypeImgW * 3, moveTypeImgH * 3, null);
                }
            }
        }

        // MŨI TÊN CHỈ ĐỊNH (POINTER)
        if (bm.uiDebugger.isVisible[7] && assets.pointer != null) {
            boolean canDrawPointer = false;
            if (bm.battleState == BattleState.MAIN_MENU && bm.dialogCharIndex >= bm.wrappedDialogText.length()) canDrawPointer = true;
            if (bm.battleState == BattleState.SKILL_MENU) canDrawPointer = true;

            if (canDrawPointer || bm.uiDebugger.isActive) {
                int targetIndex = (bm.pointerRow * 2) + bm.pointerCol;
                Rectangle targetRect;
                if (bm.battleState == BattleState.MAIN_MENU) targetRect = bm.pointerPositions[targetIndex];
                else {
                    Rectangle skillRect = bm.uiDebugger.uiElements[15 + targetIndex];
                    targetRect = new Rectangle(skillRect.x - 30, skillRect.y - 5, 23, 34);
                }

                if (bm.uiDebugger.isActive) {
                    g2.drawImage(assets.pointer, targetRect.x, targetRect.y, targetRect.width, targetRect.height, null);
                } else {
                    if (bm.pointerAnimCounter > 0) {
                        Rectangle oldRect;
                        int oldIndex = (bm.oldPointerRow * 2) + bm.oldPointerCol;
                        if (bm.battleState == BattleState.MAIN_MENU) oldRect = bm.pointerPositions[oldIndex];
                        else { Rectangle oldSkillRect = bm.uiDebugger.uiElements[15 + oldIndex]; oldRect = new Rectangle(oldSkillRect.x - 30, oldSkillRect.y - 5, 23, 34); }

                        int startX = oldRect.x, startY = oldRect.y;
                        if (bm.pointerAnimCounter == bm.POINTER_ANIM_SPEED && bm.currentDrawX != 0) { startX = bm.currentDrawX; startY = bm.currentDrawY; }

                        float progress = 1.0f - ((float) bm.pointerAnimCounter / bm.POINTER_ANIM_SPEED);
                        progress = 1.0f - (float) Math.pow(1.0f - progress, 3);
                        bm.currentDrawX = startX + (int) ((targetRect.x - startX) * progress);
                        bm.currentDrawY = startY + (int) ((targetRect.y - startY) * progress);
                        bm.pointerAnimCounter--;
                    } else {
                        bm.currentDrawX = targetRect.x; bm.currentDrawY = targetRect.y;
                        bm.currentDrawX += (int) (Math.abs(Math.sin(bm.pointerBounceCounter * 0.1)) * 5);
                    }
                    g2.drawImage(assets.pointer, bm.currentDrawX, bm.currentDrawY, targetRect.width, targetRect.height, null);
                }
            }
        }

        // =======================================================
        // [THÊM MỚI] GIAO DIỆN QUÊN CHIÊU ĐỂ HỌC CHIÊU MỚI
        // =======================================================
        if (bm.battleState == BattleState.LEARNING_MOVE_SELECT || bm.battleState == BattleState.LEARNING_MOVE_CONFIRM) {

            // Lấy tọa độ chuột hiện tại để xử lý Hover
            Point mouse = gp.getMousePosition();

            // Vẽ khung nền xanh khổng lồ ở dưới đáy
            g2.drawImage(assets.dialogBox, 0, 480, 960, 192, null);

            // Dòng chữ hướng dẫn bên PHẢI (Ngay trên đầu chiêu mới)
            textR.drawCustomText(g2, "Which move should", 535, 520, 2.0f, false, Color.WHITE);
            textR.drawCustomText(g2, "be forgotten?", 535, 550, 2.0f, false, Color.WHITE);

            // Vẽ 5 hộp chứa chiêu (4 cũ + 1 mới)
            for (int i = 0; i < 5; i++) {
                Rectangle moveRect = bm.forgetMoveRects[i];

                // =======================================================
                // [NÂNG CẤP] XỬ LÝ HOVER ĐỔI ẢNH NỀN
                // (Chỉ sáng lên khi đang ở bước chọn chiêu, nếu đang hỏi Yes/No thì tắt sáng)
                // =======================================================
                boolean isHovered = (bm.battleState == BattleState.LEARNING_MOVE_SELECT && mouse != null && moveRect.contains(mouse));
                String boxKey = isHovered ? "move_box_hover" : "move_box";

                // Vẽ hộp nền với ảnh tương ứng
                g2.drawImage(gp.uiAssets.atlas.get(boxKey), moveRect.x, moveRect.y + 5, moveRect.width, moveRect.height, null);

                Move m = (i < 4) ? bm.playerPokemon.moves[i] : bm.currentLearningMove;
                if (m != null) {
                    // DÒNG 1: Tên chiêu thức (To, rõ ràng)
                    textR.drawCustomText(g2, m.name, moveRect.x + 12, moveRect.y + 15, 1.5f, false, Color.WHITE);

                    // DÒNG 2: Thông số Pow và Acc (Nhỏ hơn, màu xám nhạt)
                    String powStr = (m.power > 0) ? String.valueOf(m.power) : "--";
                    String accStr = (m.accuracy > 0) ? String.valueOf(m.accuracy) : "--";
                    String infoText = "Pow: " + powStr + " | Acc: " + accStr;
                    textR.drawCustomText(g2, infoText, moveRect.x + 12, moveRect.y + 40, 1.0f, false, GameUtils.getColor(200, 200, 200));

                    // VẼ ICON HỆ (Căn sát lề phải của khung box)
                    BufferedImage moveTypeImg = gp.uiAssets.atlas.get("t_" + m.type.toString().toLowerCase());
                    if (moveTypeImg != null) {
                        int iconW = moveTypeImg.getWidth();
                        int iconH = moveTypeImg.getHeight();
                        // Tính toán để Icon nằm ngay chính giữa chiều dọc và sát lề phải
                        int iconX = moveRect.x + moveRect.width - iconW - 30;
                        int iconY = moveRect.y + (moveRect.height - iconH) / 2 + 10;
                        g2.drawImage(moveTypeImg, iconX, iconY, iconW * 3/2, iconH * 3/2, null);
                    }
                }

                // Highlight khung bằng texture overlay nếu chiêu này đang bị chọn để Confirm
                if (bm.battleState == BattleState.LEARNING_MOVE_CONFIRM && i == bm.selectedMoveToForget) {

                    // [NÂNG CẤP] Lấy texture từ atlas thay vì dùng màu đỏ trơn
                    BufferedImage overlayImg = gp.uiAssets.atlas.get("overlay_select");

                    if (overlayImg != null) {
                        // Lưu lại Composite gốc để lát khôi phục
                        Composite originalComposite = g2.getComposite();

                        // Thiết lập độ trong suốt (0.4f ~ 40%, tương đương mức 100 alpha cũ) để tạo hiệu ứng overlay
                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));

                        // Vẽ ảnh ép kích thước khớp hoàn toàn với khung box (để nó căn giữa và fit frame)
                        g2.drawImage(overlayImg, moveRect.x, moveRect.y + 5, moveRect.width, moveRect.height, null);

                        // Khôi phục lại Composite gốc
                        g2.setComposite(originalComposite);
                    } else {
                        // Fallback: nếu lỡ mất asset thì xài lại màu đỏ cũ cho an toàn
                        g2.setColor(GameUtils.getColor(255, 50, 50, 100));
                        g2.fillRoundRect(moveRect.x, moveRect.y + 5, moveRect.width, moveRect.height, 10, 10);
                    }
                }
            }

            // =======================================================
            // Vẽ UI Xác nhận Yes/No đè lên trên (Nếu đã lỡ click chọn)
            // =======================================================
            if (bm.battleState == BattleState.LEARNING_MOVE_CONFIRM) {
                // Làm tối màn hình
                g2.setColor(GameUtils.getColor(0, 0, 0, 180));
                g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

                // Khung đen cho câu hỏi
                g2.setColor(GameUtils.getColor(40, 50, 60, 240));
                g2.fillRoundRect(bm.btnYesRect.x - 30, bm.btnYesRect.y - 60, 180, 180, 15, 15);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(bm.btnYesRect.x - 30, bm.btnYesRect.y - 60, 180, 180, 15, 15);

                // Câu hỏi
                textR.drawCustomText(g2, "Are you sure?", bm.btnYesRect.x - 10, bm.btnYesRect.y - 45, 2.0f, false, Color.WHITE);

                // =======================================================
                // [NÂNG CẤP] Check Hover cho nút YES
                // =======================================================
                boolean isYesHovered = (mouse != null && bm.btnYesRect.contains(mouse));
                String yesKey = isYesHovered ? "move_box_hover" : "move_box";

                g2.drawImage(gp.uiAssets.atlas.get(yesKey), bm.btnYesRect.x, bm.btnYesRect.y, bm.btnYesRect.width, bm.btnYesRect.height, null);
                textR.drawCustomText(g2, "YES", bm.btnYesRect.x + 35, bm.btnYesRect.y + 15, 2.0f, false, Color.WHITE);

                // =======================================================
                // [NÂNG CẤP] Check Hover cho nút NO
                // =======================================================
                boolean isNoHovered = (mouse != null && bm.btnNoRect.contains(mouse));
                String noKey = isNoHovered ? "move_box_hover" : "move_box";

                g2.drawImage(gp.uiAssets.atlas.get(noKey), bm.btnNoRect.x, bm.btnNoRect.y, bm.btnNoRect.width, bm.btnNoRect.height, null);
                textR.drawCustomText(g2, "NO", bm.btnNoRect.x + 42, bm.btnNoRect.y + 15, 2.0f, false, Color.WHITE);
            }
        }

        // =======================================================
        // [THÊM MỚI] GIAO DIỆN CHỌN POKEMON (PARTY SCREEN)
        // =======================================================
        if (bm.battleState == BattleState.PARTY_SCREEN) {
            // Lấy tọa độ chuột hiện tại
            Point mouse = gp.getMousePosition();
            boolean isMouseClicked = gp.mouseH.mousePressed;

            // =======================================================
            // [PHÍM TẮT]: LẤY TRẠNG THÁI PHÍM BẤM C VÀ X
            // Sếp tự sửa tên biến (enterPressed / cPressed) cho khớp với file KeyHandler của sếp nhé!
            // =======================================================
            boolean isCPressed = false;
            boolean isXPressed = false;
            try {
                isCPressed = gp.keyH.enterPressed; // Phím C (Confirm)
                isXPressed = gp.keyH.cancelPressed; // Phím X (Cancel)
            } catch (Exception e) {}

            // 1. Vẽ khung trống Dialog Box làm nền (Đè lên mọi menu cũ)
            g2.drawImage(assets.dialogBox, 0, 480, 960, 192, null);

            // Móc ảnh từ UI Atlas
            BufferedImage slotImg = gp.uiAssets.atlas.get("party_slot");
            BufferedImage slotHoverImg = gp.uiAssets.atlas.get("party_slot_hover");
            BufferedImage slotActiveImg = gp.uiAssets.atlas.get("party_slot_active");
            BufferedImage slotDisabledImg = gp.uiAssets.atlas.get("party_slot_disabled");
            BufferedImage cancelImg = gp.uiAssets.atlas.get("cancel_button");
            BufferedImage cancelHoverImg = gp.uiAssets.atlas.get("cancel_button_hover");
            BufferedImage confirmImg = gp.uiAssets.atlas.get("confirm_button");
            BufferedImage confirmHoverImg = gp.uiAssets.atlas.get("confirm_button_hover");

            // TÌM POKEMON ĐANG TRÊN SÂN & GÁN MẶC ĐỊNH
            int activeMonIndex = -1;
            for (int i = 0; i < 6; i++) {
                if (gp.player.party.members[i] != null && gp.player.party.members[i] == bm.playerPokemon) {
                    activeMonIndex = i;
                    break;
                }
            }
            // Nếu mới mở Menu (chưa chọn gì), gán mặc định con đang trên sân được Focus
            if (selectedPartySlot == -1) {
                selectedPartySlot = activeMonIndex;
            }

            // Thông số lưới 2 dòng x 3 cột (Bên trái)
            int startX = 40;
            int startY = 516;
            int slotW = 207 * 8/7;
            int slotH = 47 * 6/5;
            int paddingX = 9;
            int paddingY = 9;

            // 2. Vẽ 6 slot Pokemon
            for (int i = 0; i < 6; i++) {
                int row = i / 3;
                int col = i % 3;
                int x = startX + col * (slotW + paddingX);
                int y = startY + row * (slotH + paddingY);

                Rectangle slotRect = new Rectangle(x, y, slotW, slotH);
                boolean isHoveredRaw = (mouse != null && slotRect.contains(mouse));

                // Lấy data Pokemon trong đội hình ra để kiểm tra trước khi vẽ nền
                Pokemon p = gp.player.party.members[i];

                // =======================================================
                // [CẬP NHẬT LOGIC]: KIỂM TRA THÚ NGẤT XỈU (FAINT)
                // =======================================================
                boolean isFaintedMon = (p != null && p.currentHp <= 0);
                boolean isActiveMon = (i == activeMonIndex);

                // Khóa hiệu ứng Hover nếu thú đã chết hoặc đang đứng trên sân
                boolean isHovered = isHoveredRaw && !isFaintedMon && !isActiveMon;

                if (isHovered && isMouseClicked) {
                    selectedPartySlot = i;
                }

                boolean isHighlighted = isHovered || (selectedPartySlot == i);

                // =======================================================
                // [XỬ LÝ ẢNH NỀN SLOT]
                // Ưu tiên 1: Đang trên sân hoặc Đã chết -> Disabled
                // Ưu tiên 2: Được chọn/Hover -> HoverImg
                // Ưu tiên 3: Bình thường -> NormalImg
                // =======================================================
                BufferedImage currentSlotImg;
                if (isActiveMon && slotActiveImg != null) {
                    currentSlotImg = slotActiveImg;
                }
                else if (isFaintedMon && slotDisabledImg != null) {
                    currentSlotImg = slotDisabledImg;
                }
                else {
                    currentSlotImg = (isHighlighted && slotHoverImg != null) ? slotHoverImg : slotImg;
                }

                if (currentSlotImg != null) {
                    g2.drawImage(currentSlotImg, x, y, slotW, slotH, null);
                } else {
                    // Fallback màu nếu thiếu ảnh: Thú chết/Trên sân -> Xám đen
                    if (isActiveMon || isFaintedMon) g2.setColor(GameUtils.getColor(30, 30, 30, 240));
                    else g2.setColor(isHighlighted ? GameUtils.getColor(80, 90, 100, 240) : GameUtils.getColor(50, 60, 70, 240));
                    g2.fillRoundRect(x, y, slotW, slotH, 10, 10);
                }

                // Vẽ nội dung đè lên Slot
                if (p != null) {
                    Image pkmImg = null;
                    int pId = p.base.id;

                    SpriteAnim pkmAnim = p.isShiny ? gp.spriteM.animEnemyShiny.get(pId) : gp.spriteM.animEnemyNormal.get(pId);
                    if (pkmAnim != null) {
                        pkmAnim.update();
                        pkmImg = pkmAnim.getCurrentFrame();
                    } else {
                        pkmImg = p.isShiny ? gp.spriteM.gifEnemyShiny.get(pId) : gp.spriteM.gifEnemyNormal.get(pId);
                    }

                    if (pkmImg != null) {
                        int imgSize = 46;
                        int imgX = x + 5;
                        int bounceY = 0;
                        // Nếu thú đã chết thì ép không cho nhún nhảy (Dù có click nhầm)
                        if (isHighlighted && !isFaintedMon) {
                            bounceY = (int)(Math.sin(gp.eManager.timeCounter * 0.15 + i) * 3);
                        }
                        int imgY = y - 4 + bounceY;

                        // Nếu thú chết, làm mờ luôn cái ảnh Pokemon cho nó "Dark"
                        if (isFaintedMon) g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
                        g2.drawImage(pkmImg, imgX, imgY, imgSize, imgSize, null);
                        if (isFaintedMon) g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                    }

                    textR.drawCustomText(g2, p.base.name, x + 55, y + 10, 1.5f, false, Color.WHITE);
                    textR.drawCustomText(g2, "Lv. " + p.level, x + 55, y + 35, 1.0f, false, GameUtils.getColor(200, 200, 200));

                    float hpPercent = (float) p.currentHp / p.maxHp;
                    int barW = 125;
                    int barH = 6;
                    int barX = x + 105;
                    int barY = y + 37;

                    g2.setColor(Color.DARK_GRAY);
                    g2.fillRect(barX, barY, barW, barH);

                    if (hpPercent > 0.5f) g2.setColor(Color.GREEN);
                    else if (hpPercent > 0.2f) g2.setColor(Color.YELLOW);
                    else g2.setColor(Color.RED);

                    g2.fillRect(barX, barY, (int)(barW * hpPercent), barH);

                    String hpText = String.format("%3d / %3d", p.currentHp, p.maxHp);
                    textR.drawCustomText(g2, hpText, barX + 68, barY - 15, 1.1f, false, Color.WHITE);
                }
            }

            // =======================================================
            // [LOGIC BẮT BUỘC CHỌN POKEMON] (FORCED SWITCH)
            // Nếu đang dùng các chiêu Pivot (Teleport, U-Turn...), cấm Cancel!
            // =======================================================
            boolean isPivotMove = (bm.lockedPlayerMove != null &&
                    (bm.lockedPlayerMove.id == 100 || bm.lockedPlayerMove.id == 226 ||
                            bm.lockedPlayerMove.id == 369 || bm.lockedPlayerMove.id == 521 ||
                            bm.lockedPlayerMove.id == 575 || bm.lockedPlayerMove.id == 812));

            // Cờ kiểm tra: Có phải Pokemon vừa chết không?
            boolean isFainted = (bm.playerPokemon.currentHp <= 0);

            // Bắt buộc phải chọn tướng mới nếu dính 1 trong 2 trường hợp trên
            boolean isForcedSwitch = isPivotMove || isFainted;

            boolean canCancel = !isForcedSwitch;

            // 3. Khởi tạo Thông số nút bấm chung
            int cancelX = 776;
            int cancelY = 585;
            int scale = 2;
            int btnW = 94 * scale - 50;
            int btnH = 27 * scale - 5;
            int paddingBtnY = 10;

            // =======================================================
            // 4. VẼ NÚT CONFIRM (LUÔN CỐ ĐỊNH Ở PHÍA TRÊN)
            // =======================================================
            int confirmX = cancelX;
            // [ĐÃ SỬA LỖI]: Bỏ vụ dồn Y đi, chốt cứng vị trí của nút Confirm luôn
            int confirmY = cancelY - btnH - paddingBtnY;

            Rectangle confirmRect = new Rectangle(confirmX, confirmY, btnW, btnH);
            boolean isConfirmHovered = (mouse != null && confirmRect.contains(mouse));

            // Điều kiện cho phép Xác nhận
            boolean canConfirm = false;
            if (selectedPartySlot != -1 && selectedPartySlot != activeMonIndex) {
                Pokemon selectedP = gp.player.party.members[selectedPartySlot];
                if (selectedP != null && selectedP.currentHp > 0) {
                    canConfirm = true;
                }
            }

            // [LOGIC CHỐT ĐƠN]
            // [LOGIC CHỐT ĐƠN]
            if (canConfirm && ((isConfirmHovered && isMouseClicked) || isCPressed)) {
                if (isCPressed) gp.keyH.enterPressed = false;
                if (isMouseClicked) gp.mouseH.mousePressed = false;

                Pokemon selectedP = gp.player.party.members[selectedPartySlot];

                // =========================================================
                // KIỂM TRA XEM CON TRÊN SÂN CÒN SỐNG HAY ĐÃ CHẾT
                // =========================================================
                if (bm.playerPokemon.currentHp > 0) {
                    // --- TRƯỜNG HỢP 1: ĐỔI THÚ CHỦ ĐỘNG TỪ MAIN MENU KHI CÒN SỐNG ---

                    // 1. Nhét vào phòng chờ & Bật cờ bóp ảnh lùi xuống lỗ
                    bm.pendingSwitchMon = selectedP;
                    bm.isWithdrawing = false;
                    bm.withdrawCounter = 0;

                    // 2. Ép thông báo thu hồi thú cũ
                    utils.GameUtils.clearBattleLog();
                    utils.GameUtils.appendLog("\n%s, that's enough! Come back!", bm.playerPokemon.base.name);
                    utils.GameUtils.appendLog("\n...Go! %s", selectedP.base.name);
                    bm.setDialog(utils.GameUtils.getLog());

                    // 3. [QUAN TRỌNG NHẤT]: Bắt buộc phải mượn 1 "Chiêu ảo" để ép hệ thống đánh giá Turn Order
                    // Mượn tạm Teleport (100) để đánh lừa hệ thống rằng người chơi vừa dùng chiêu ưu tiên
                    bm.lockedPlayerMove = MoveRegistry.getMove(100);

                    if (isForcedSwitch) {
                        bm.lockedEnemyMove = null;
                    } else {
                        bm.lockedEnemyMove = bm.inputHandler.getEnemyRandomMove();
                    }

                    // Setup Turn Order thủ công để ép phe Ta "đánh" trước (vì đổi thú có Priority cao nhất)
                    bm.isPlayerFirstThisTurn = true;

                    // 4. CHUYỂN STATE VỀ PLAYER_ATTACKING (Để nó khóa menu và chiếu phim)
                    bm.battleState = BattleState.PLAYER_ATTACKING;

                } else {
                    // --- TRƯỜNG HỢP 2: ĐỔI THÚ VÌ CON CŨ ĐÃ XỈU ---
                    bm.playerPokemon.resetVolatileStatuses();
                    bm.playerPokemon.isCharging = false;
                    bm.playerPokemon.isHidden = false;
                    bm.playerPokemon.isLockedInMove = false;

                    bm.playerPokemon = selectedP;
                    bm.targetPlayerHp = selectedP.currentHp;
                    bm.targetExp = selectedP.currentExp;

                    bm.setDialog("Go! %s!", selectedP.base.name);

                    bm.battleState = BattleState.PLAYER_SEND_NEXT;
                    bm.battleAnimFinished = false;
                    bm.battleAnimCounter = 0;
                    bm.isPlayerPokemonOut = false;
                    bm.throwFrame = 0;
                    bm.throwCounter = 0;
                    bm.showPlayerShinySparkle = false;
                    bm.playerShinyCounter = 0;

                    // Vì con cũ đã xỉu nên turn này là Free Switch, không cần đánh nhau
                    bm.lockedPlayerMove = null;
                    if (isForcedSwitch) {
                        bm.lockedEnemyMove = null;
                    } else {
                        bm.lockedEnemyMove = bm.inputHandler.getEnemyRandomMove();
                        bm.isPlayerFirstThisTurn = true;
                    }
                }

                // --- Dọn dẹp UI ---
                selectedPartySlot = -1;
                bm.pointerCol = 0;
                bm.pointerRow = 0;
            }

            BufferedImage currentConfirmImg = (isConfirmHovered && canConfirm && confirmHoverImg != null) ? confirmHoverImg : confirmImg;

            if (currentConfirmImg != null) {
                if (!canConfirm) g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));

                g2.drawImage(currentConfirmImg, confirmX, confirmY - 5, btnW, btnH, null);
                textR.drawCustomText(g2, "CONFIRM", confirmX + 38, confirmY + 15, 2.0f, false, Color.WHITE);

                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            } else {
                g2.setColor(isConfirmHovered && canConfirm ? GameUtils.getColor(70, 150, 220, 240) : GameUtils.getColor(50, 100, 200, 240));
                g2.fillRoundRect(confirmX, confirmY, btnW, btnH, 15, 15);
                textR.drawCustomText(g2, "CONFIRM", confirmX + 35, confirmY + 30, 1.5f, false, Color.WHITE);
            }

            // =======================================================
            // 5. VẼ NÚT CANCEL (CHỈ VẼ KHI KHÔNG BỊ CẤM, LUÔN CỐ ĐỊNH Ở PHÍA DƯỚI)
            // =======================================================
            if (canCancel) {
                Rectangle cancelRect = new Rectangle(cancelX, cancelY, btnW, btnH);
                boolean isCancelHovered = (mouse != null && cancelRect.contains(mouse));

                if ((isCancelHovered && isMouseClicked) || isXPressed) {
                    if (isXPressed) gp.keyH.cancelPressed = false;
                    if (isMouseClicked) gp.mouseH.mousePressed = false;

                    bm.battleState = BattleState.MAIN_MENU;
                    selectedPartySlot = -1;
                    bm.pointerCol = 0;
                    bm.pointerRow = 0;
                    bm.setDialog("ACTION_SELECT", bm.playerPokemon.base.name);
                }

                BufferedImage currentCancelImg = (isCancelHovered && cancelHoverImg != null) ? cancelHoverImg : cancelImg;

                if (currentCancelImg != null) {
                    g2.drawImage(currentCancelImg, cancelX, cancelY, btnW, btnH, null);
                    textR.drawCustomText(g2, "CANCEL", cancelX + 47, cancelY + 15, 2.0f, false, Color.WHITE);
                } else {
                    g2.setColor(isCancelHovered ? GameUtils.getColor(220, 70, 70, 240) : GameUtils.getColor(200, 50, 50, 240));
                    g2.fillRoundRect(cancelX, cancelY, btnW, btnH, 15, 15);
                    textR.drawCustomText(g2, "CANCEL", cancelX + 45, cancelY + 30, 1.5f, false, Color.WHITE);
                }
            } else {
                // [KHÓA PHÍM] Hấp thụ phím X để người chơi không bị lỗi âm báo/nháy phím khi spam
                if (isXPressed) gp.keyH.cancelPressed = false;
            }
        }

        // =======================================================
        // GỌI HÀM VẼ TOOLTIP STATS Ở LỚP TRÊN CÙNG
        // =======================================================
        drawHoverStats(g2);
    }

    // =======================================================
    // HOVER ĐỂ XEM STATS POKEMON & TOOLTIP CHIÊU THỨC
    // =======================================================
    private void drawHoverStats(Graphics2D g2) {
        Point mouse = gp.getMousePosition();
        if (mouse == null) return;

        // 1. Kiểm tra trạng thái trận đấu
        boolean isBattleActive = (
                bm.battleState != BattleState.TRAINER_INTRO &&
                        bm.battleState != BattleState.INTRO &&
                        bm.battleState != BattleState.TRAINER_THROWING &&
                        bm.battleState != BattleState.INTRO_SWITCH &&
                        bm.battleState != BattleState.PLAYER_SEND_NEXT &&
                        bm.battleState != BattleState.ENEMY_SEND_NEXT &&
                        bm.battleState != BattleState.MONEY_GAIN &&
                        bm.battleState != BattleState.BATTLE_END &&
                        bm.battleState != BattleState.EVOLVE_START &&
                        bm.battleState != BattleState.EVOLVE_ANIM &&
                        bm.battleState != BattleState.CATCH_THROW &&
                        bm.battleState != BattleState.CATCH_OPEN_FLASH &&
                        bm.battleState != BattleState.CATCH_SHAKE &&
                        bm.battleState != BattleState.CATCH_RESULT &&
                        bm.battleState != BattleState.RUN_AWAY &&
                        bm.battleAnimFinished
        );

        if (!isBattleActive) return;

        // ========================================================
        // [CẬP NHẬT MỚI] CHECK HOVER VÀO KHUNG CHỌN ĐỘI HÌNH (PARTY_SCREEN)
        // ========================================================
        if (bm.battleState == BattleState.PARTY_SCREEN) {
            int startX = 40;
            int startY = 516;
            int slotW = 207 * 8/7;
            int slotH = 47 * 6/5;
            int paddingX = 9;
            int paddingY = 9;

            for (int i = 0; i < 6; i++) {
                Pokemon p = gp.player.party.members[i];
                if (p != null) {
                    int row = i / 3;
                    int col = i % 3;
                    int slotX = startX + col * (slotW + paddingX);
                    int slotY = startY + row * (slotH + paddingY);
                    Rectangle slotRect = new Rectangle(slotX, slotY, slotW, slotH);

                    if (slotRect.contains(mouse)) {
                        drawPartyPokemonTooltip(g2, p, mouse.x, mouse.y);
                        return; // Đã vẽ bảng thông tin xong thì thoát luôn, không đè check khác
                    }
                }
            }
        }

        // ========================================================
        // CHECK HOVER KHI ĐANG MỞ BẢNG QUÊN CHIÊU
        // ========================================================
        if (bm.battleState == BattleState.LEARNING_MOVE_SELECT || bm.battleState == BattleState.LEARNING_MOVE_CONFIRM) {
            for (int i = 0; i < 5; i++) {
                if (bm.forgetMoveRects[i] != null && bm.forgetMoveRects[i].contains(mouse)) {
                    Move hoveredMove = (i < 4) ? bm.playerPokemon.moves[i] : bm.currentLearningMove;
                    if (hoveredMove != null) {
                        drawMoveTooltip(g2, hoveredMove, mouse.x, mouse.y);
                        return; // Đang hover chiêu thì KHÔNG hiện Stats Pokemon nữa
                    }
                }
            }
        }

        // ========================================================
        // CHECK HOVER VÀO CHIÊU THỨC (KHI ĐANG Ở SKILL MENU)
        // ========================================================
        if (bm.battleState == BattleState.SKILL_MENU && bm.playerPokemon != null) {
            for (int i = 0; i < 4; i++) {
                Rectangle moveRect = bm.uiDebugger.uiElements[15 + i];
                if (moveRect.contains(mouse)) {
                    Move hoveredMove = bm.playerPokemon.moves[i];
                    if (hoveredMove != null) {
                        drawMoveTooltip(g2, hoveredMove, mouse.x, mouse.y);
                        return;
                    }
                }
            }
        }

        // ========================================================
        // CHECK HOVER VÀO POKEMON ĐANG TRÊN SÂN
        // ========================================================
        Rectangle pRect = bm.uiDebugger.uiElements[22];
        Rectangle eRect = bm.uiDebugger.uiElements[21];

        if (pRect.contains(mouse) && bm.playerPokemon != null && bm.isPlayerPokemonOut && !bm.isPlayerFainting) {
            drawStatBox(g2, bm.playerPokemon, mouse.x, mouse.y);
        }
        else if (eRect.contains(mouse) && bm.enemyPokemon != null && !bm.isEnemyInBall && !bm.isEnemyFainting) {
            drawStatBox(g2, bm.enemyPokemon, mouse.x, mouse.y);
        }
    }

    // =======================================================
    // [THÊM MỚI] HÀM VẼ BẢNG THÔNG TIN POKEMON KHI Ở PARTY SCREEN
    // Hiển thị: Tên, Lv, Hệ, Trạng thái xấu, ABILITY và Bộ 4 chiêu thức + PP + ĐỘ TƯƠNG KHẮC
    // =======================================================
    private void drawPartyPokemonTooltip(Graphics2D g2, Pokemon p, int mouseX, int mouseY) {
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = 250;
        int height = 205; // [ĐÃ TĂNG CHIỀU CAO] Thêm 25px để lấy chỗ chứa dòng Ability
        int x = mouseX + 15;
        int y = mouseY - height - 15;

        // Ép Box không được trào ra ngoài màn hình
        if (x + width > gp.getWidth()) x = mouseX - width - 10;
        if (y < 0) y = mouseY + 20;

        // 1. VẼ NỀN TOOLTIP (Hộp đen trong suốt giống Move)
        boolean drawnImage = false;
        try {
            if (gp.uiAssets.atlas != null) {
                BufferedImage tooltipImg = gp.uiAssets.atlas.get("black_box");
                if (tooltipImg != null) {
                    g2.drawImage(tooltipImg, x, y, width, height, null);
                    drawnImage = true;
                }
            }
        } catch (Exception e) {}

        if (!drawnImage) {
            g2.setColor(GameUtils.getColor(20, 20, 20, 240));
            g2.fillRoundRect(x, y, width, height, 15, 15);
            g2.setColor(GameUtils.getColor(100, 100, 100));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(x, y, width, height, 15, 15);
        }

        int textX = x + 15;
        int textY = y + 25;

        // =====================================================
        // 2. VẼ HEADER: TÊN VÀ LEVEL
        // =====================================================
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        g2.setColor(Color.WHITE);
        g2.drawString(p.base.name, textX, textY);

        g2.setFont(new Font("Arial", Font.PLAIN, 14));
        String lvlStr = "Lv. " + p.level;
        g2.drawString(lvlStr, x + width - 15 - g2.getFontMetrics().stringWidth(lvlStr), textY);

        textY += 12; // Dịch xuống dòng dưới

        // =====================================================
        // 3. VẼ HỆ (TYPE)
        // =====================================================
        int typeX = textX;

        // Check kỹ cả type1 cho chắc cú
        if (p.base.type1 != null) {
            BufferedImage type1Img = gp.uiAssets.atlas.get("t_" + p.base.type1.toString().toLowerCase());
            if (type1Img != null) {
                g2.drawImage(type1Img, typeX, textY, type1Img.getWidth() * 3/2, type1Img.getHeight() * 3/2, null);
                typeX += type1Img.getWidth() * 3/2 + 5;
            }
        }

        // Bắt buộc phải check != null trước khi check != NONE
        if (p.base.type2 != null && p.base.type2 != PokemonType.NONE) {
            BufferedImage type2Img = gp.uiAssets.atlas.get("t_" + p.base.type2.toString().toLowerCase());
            if (type2Img != null) {
                g2.drawImage(type2Img, typeX, textY, type2Img.getWidth() * 3/2, type2Img.getHeight() * 3/2, null);
            }
        }

        // =====================================================
        // 4. VẼ TRẠNG THÁI XẤU (Góc phải hàng thứ 2)
        // =====================================================
        if (p.status != StatusCondition.NONE) {
            String statusKey = getStatusIconKey(p.status);
            if (statusKey != null) {
                BufferedImage statusImg = gp.uiAssets.atlas.get(statusKey);
                if (statusImg != null) {
                    int stW = statusImg.getWidth() * 3/2;
                    int stH = statusImg.getHeight() * 3/2;
                    // Canh lề phải y như cái Label LV
                    g2.drawImage(statusImg, x + width - 15 - stW, textY - 2, stW, stH, null);
                }
            }
        }

        // =====================================================
        // [THÊM MỚI] 4.5. VẼ ĐẶC TÍNH (ABILITY)
        // =====================================================
        textY += 40; // Dịch xuống 1 hàng
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        g2.setColor(GameUtils.getColor(255, 215, 0)); // Chữ "Ability:" màu Vàng Gold
        g2.drawString("Ability: ", textX, textY);

        int abW = g2.getFontMetrics().stringWidth("Ability: ");
        g2.setColor(Color.WHITE);
        String abName = (p.ability != null) ? p.ability.name : "None";
        g2.drawString(abName, textX + abW, textY);

        textY += 10; // Dịch xuống chuẩn bị kẻ vạch

        // Vạch kẻ ngang mờ phân cách
        g2.setColor(GameUtils.getColor(200, 200, 200, 100));
        g2.drawLine(x + 10, textY, x + width - 10, textY);
        textY += 22; // Dịch xuống khung Move

        // =====================================================
        // 5. VẼ BỘ 4 CHIÊU THỨC KÈM ICON VÀ LƯỢNG PP
        // =====================================================
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        for (int i = 0; i < 4; i++) {
            Move m = p.moves[i];
            if (m != null) {
                // 5.1. Icon hệ thu nhỏ của chiêu (Size gốc 1x)
                BufferedImage mTypeImg = gp.uiAssets.atlas.get("t_" + m.type.toString().toLowerCase());
                if (mTypeImg != null) {
                    g2.drawImage(mTypeImg, textX, textY - 12, mTypeImg.getWidth(), mTypeImg.getHeight(), null);
                }

                // 5.2 Tên chiêu
                g2.setColor(Color.WHITE);
                g2.drawString(m.name, textX + 53, textY);

                // =====================================================
                // [THÊM MỚI] 5.3. CHỈ BÁO TƯƠNG KHẮC HỆ (EFFECTIVENESS)
                // =====================================================
                if (bm.enemyPokemon != null) {
                    double eff = TypeChart.getMultiplier(m.type, bm.enemyPokemon.base.type1);
                    if (bm.enemyPokemon.base.type2 != null && bm.enemyPokemon.base.type2 != PokemonType.NONE) {
                        eff *= TypeChart.getMultiplier(m.type, bm.enemyPokemon.base.type2);
                    }

                    // Tọa độ chỉ báo luôn được canh thẳng một cột (cách mép phải 75px)
                    int indX = x + width - 75;
                    int indY = textY - 1;

                    if (eff == 0.0) {
                        // Vô hiệu (Immune) -> Cục gạch ngang màu Xám
                        g2.setColor(GameUtils.getColor(150, 150, 150));
                        g2.fillRoundRect(indX, indY - 6, 10, 4, 2, 2);
                    }
                    else if (m.power > 0) { // Chỉ hiện Khắc/Bị Khắc đối với chiêu gây sát thương
                        if (eff > 1.0) {
                            // Khắc hệ (Super Effective) -> Mũi tên Xanh lá chỉ LÊN
                            g2.setColor(GameUtils.getColor(50, 255, 50));
                            g2.fillPolygon(new int[]{indX, indX + 10, indX + 5}, new int[]{indY, indY, indY - 10}, 3);
                        } else if (eff < 1.0) {
                            // Bị khắc (Not Very Effective) -> Mũi tên Đỏ chỉ XUỐNG
                            g2.setColor(GameUtils.getColor(255, 60, 60));
                            g2.fillPolygon(new int[]{indX, indX + 10, indX + 5}, new int[]{indY - 10, indY - 10, indY}, 3);
                        }
                    }
                }

                // 5.4 Số PP bên phải (Đổi màu cảnh báo nếu cạn PP)
                g2.setFont(new Font("Arial", Font.PLAIN, 14));
                String ppStr = p.currentPP[i] + "/" + m.maxPP;
                int ppW = g2.getFontMetrics().stringWidth(ppStr);

                if (p.currentPP[i] == 0) g2.setColor(GameUtils.getColor(255, 80, 80));          // Hết sạch PP -> Đỏ
                else if (p.currentPP[i] <= m.maxPP / 4) g2.setColor(GameUtils.getColor(255, 200, 50)); // Dưới 25% PP -> Vàng Cam
                else g2.setColor(Color.WHITE);                                            // Bình thường -> Trắng

                g2.drawString(ppStr, x + width - 15 - ppW, textY);
                g2.setFont(new Font("Arial", Font.BOLD, 14)); // Trả lại font Bold cho chiêu kế
            } else {
                // Nếu slot chiêu rỗng
                g2.setColor(Color.GRAY);
                g2.drawString("-", textX + 38, textY);
            }
            textY += 25; // Xuống dòng chiêu tiếp theo
        }
    }

    // =======================================================
    // HÀM VẼ TOOLTIP THÔNG TIN CHIÊU THỨC (CẤU TRÚC 5 DÒNG)
    // =======================================================
    private void drawMoveTooltip(Graphics2D g2, Move move, int mouseX, int mouseY) {
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // 1. TÍNH TOÁN KÍCH THƯỚC BOX DỰA VÀO TEXT (AUTO-RESIZE)
        int paddingX = 15;
        int paddingY = 20;
        int lineH = 26;

        int boxWidth = 320;
        // [CẬP NHẬT] Đổi từ lineH * 3 thành lineH * 4 vì bây giờ có 4 dòng trước phần mô tả
        int boxHeight = paddingY * 2 + (lineH * 4);

        g2.setFont(gp.uiAssets.getFont("DejaVu", 12f));
        String desc = move.description;
        if (desc == null) desc = "No description available.";
        String[] words = desc.split(" ");
        StringBuilder currentLine = new StringBuilder();
        int descLines = 1;

        for (String word : words) {
            if (g2.getFontMetrics().stringWidth(currentLine + word) < boxWidth - (paddingX * 2)) {
                currentLine.append(word).append(" ");
            } else {
                descLines++;
                currentLine = new StringBuilder(word).append(" ");
            }
        }

        // Cộng thêm chiều cao của các dòng mô tả
        boxHeight += (descLines * 20);

        // 2. CHỐT TỌA ĐỘ VẼ
        int x = mouseX + 15;
        int y = mouseY - boxHeight - 10;

        // Ép Box không được trào ra ngoài lề màn hình
        if (x + boxWidth > gp.getWidth()) x = gp.getWidth() - boxWidth - 10;
        if (y < 0) y = mouseY + 20;

        // 3. VẼ NỀN TOOLTIP VỪA KHÍT
        boolean drawnImage = false;
        try {
            if (gp != null && gp.uiAssets != null && gp.uiAssets.atlas != null) {
                BufferedImage tooltipImg = gp.uiAssets.atlas.get("black_box");
                if (tooltipImg != null) {
                    g2.drawImage(tooltipImg, x, y, boxWidth, boxHeight, null);
                    drawnImage = true;
                }
            }
        } catch (Exception e) {}

        if (!drawnImage) {
            g2.setColor(GameUtils.getColor(20, 20, 20, 240)); // Nền đen dự phòng
            g2.fillRoundRect(x, y, boxWidth, boxHeight, 15, 15);
            g2.setColor(GameUtils.getColor(100, 100, 100));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(x, y, boxWidth, boxHeight, 15, 15);
        }

        // 4. BẮT ĐẦU VẼ CHỮ
        int textX = x + paddingX;
        int textY = y + paddingY + 10;

        // ===========================================
        // DÒNG 1: TÊN CHIÊU & HỆ
        // ===========================================
        g2.setFont(new Font("Arial", Font.BOLD, 15));
        g2.setColor(Color.WHITE);
        g2.drawString(move.name, textX, textY);

        String typeStr = move.type.toString();
        int typeW = g2.getFontMetrics().stringWidth(typeStr);
        BufferedImage moveTypeImg = gp.uiAssets.atlas.get("t_" + move.type.toString().toLowerCase());
        if (moveTypeImg != null) {
            int moveTypeImgW = moveTypeImg.getWidth();
            int moveTypeImgH = moveTypeImg.getHeight();

            g2.drawImage(moveTypeImg, x + boxWidth - 95, textY - 15, moveTypeImgW * 3/2, moveTypeImgH * 3/2, gp);
        }

        textY += lineH;

        // ===========================================
        // DÒNG 2: CATEGORY
        // ===========================================
        g2.setFont(new Font("Arial", Font.BOLD, 15));
        g2.setColor(GameUtils.getColor(218, 218, 218));
        g2.drawString("Cat: ", textX, textY);
        int catW = g2.getFontMetrics().stringWidth("Cat: ");

        BufferedImage moveCateImg = gp.uiAssets.atlas.get("s_dmg_" + move.category.toString().toLowerCase());
        if (moveCateImg != null) {
            int moveCateImgW = moveCateImg.getWidth();
            int moveCateImgH = moveCateImg.getHeight();
            g2.drawImage(moveCateImg, textX + catW + 3, textY - 16, moveCateImgW * 3/2, moveCateImgH * 3/2, null);
        } else {
            g2.setFont(new Font("Arial", Font.PLAIN, 15));
            g2.setColor(Color.WHITE);
            String catStr = move.category.toString();
            g2.drawString(catStr, textX + catW, textY);
        }

        textY += lineH;

        // ===========================================
        // DÒNG 3: POWER & ACCURACY
        // ===========================================
        g2.setFont(new Font("Arial", Font.BOLD, 15));
        g2.setColor(GameUtils.getColor(218, 218, 218));
        g2.drawString("Power: ", textX, textY);
        int powW = g2.getFontMetrics().stringWidth("Power: ");

        g2.setFont(new Font("Arial", Font.PLAIN, 15));
        g2.setColor(Color.WHITE);
        String powStr = (move.power > 0) ? String.valueOf(move.power) : "--";
        g2.drawString(powStr, textX + powW, textY);
        int powValW = g2.getFontMetrics().stringWidth(powStr + "     "); // Khoảng cách rộng ra chút

        int accStartX = textX + powW + powValW;
        g2.setFont(new Font("Arial", Font.BOLD, 15));
        g2.setColor(GameUtils.getColor(218, 218, 218));
        g2.drawString("Acc: ", accStartX, textY);
        int accW = g2.getFontMetrics().stringWidth("Acc: ");

        g2.setFont(new Font("Arial", Font.PLAIN, 15));
        g2.setColor(Color.WHITE);
        String accStr = (move.accuracy > 0) ? move.accuracy + "%" : "--";
        g2.drawString(accStr, accStartX + accW, textY);

        textY += lineH;

        // ===========================================
        // DÒNG 4: PRIORITY (ĐỘ ƯU TIÊN)
        // ===========================================
        g2.setFont(new Font("Arial", Font.BOLD, 15));
        g2.setColor(GameUtils.getColor(218, 218, 218));
        g2.drawString("Prior: ", textX, textY);
        int priW = g2.getFontMetrics().stringWidth("Prior: ");

        g2.setFont(new Font("Arial", Font.BOLD, 15));
        if (move.priority > 0) g2.setColor(GameUtils.getColor(100, 255, 100)); // Xanh lá sáng
        else if (move.priority < 0) g2.setColor(GameUtils.getColor(255, 100, 100)); // Đỏ sáng
        else g2.setColor(Color.WHITE); // Trắng nếu bằng 0

        String priStr = (move.priority > 0) ? "+" + move.priority : String.valueOf(move.priority);
        g2.drawString(priStr, textX + priW, textY);

        textY += lineH;

        // ===========================================
        // DÒNG 5: DESCRIPTION
        // ===========================================
        g2.setColor(Color.WHITE);
        g2.setFont(gp.uiAssets.getFont("DejaVu", 12f));
        currentLine = new StringBuilder();

        for (String word : words) {
            if (g2.getFontMetrics().stringWidth(currentLine + word) < boxWidth - (paddingX * 2)) {
                currentLine.append(word).append(" ");
            } else {
                g2.drawString(currentLine.toString(), textX, textY);
                textY += 20;
                currentLine = new StringBuilder(word).append(" ");
            }
        }
        g2.drawString(currentLine.toString(), textX, textY);
    }

    // =======================================================
    // HÀM VẼ TOOLTIP THÔNG TIN CHỈ SỐ POKEMON (STYLE MỚI NỀN TRẮNG)
    // =======================================================
    private void drawStatBox(Graphics2D g2, Pokemon p, int mouseX, int mouseY) {
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Nới rộng bảng ra một tí xíu để chữ mô tả nhìn thoáng hơn
        int width = 240;
        int x = mouseX + 15;
        int y = mouseY + 15;

        // =========================================================
        // [TỰ ĐỘNG HÓA] TÍNH TOÁN CHIỀU CAO DỰA TRÊN ĐỘ DÀI MÔ TẢ ABILITY
        // =========================================================
        String abName = (p.ability != null) ? p.ability.name : "None";
        String abDesc = (p.ability != null && p.ability.description != null) ? p.ability.description : "No description available.";

        // Dùng font nhỏ để tính toán số dòng sẽ bị ngắt
        g2.setFont(gp.uiAssets.getFont("DejaVu", 12f));
        FontMetrics descFm = g2.getFontMetrics();
        int maxTextWidth = width - 40; // Trừ hao lề trái phải (20px mỗi bên)
        String[] words = abDesc.split(" ");
        java.util.List<String> descLines = new java.util.ArrayList<>();
        StringBuilder currentLine = new StringBuilder();

        // Thuật toán ngắt dòng chữ (Word Wrap)
        for (String word : words) {
            if (descFm.stringWidth(currentLine + word) < maxTextWidth) {
                currentLine.append(word).append(" ");
            } else {
                descLines.add(currentLine.toString());
                currentLine = new StringBuilder(word).append(" ");
            }
        }
        descLines.add(currentLine.toString());

        // Chiều cao tự động = 190 (Khung cơ bản) + 25 (Dòng Tên Ability) + (Số dòng mô tả * 18px) + 15px (Lề đáy)
        int height = 190 + 25 + (descLines.size() * 18) + 15;

        // Cân viền nếu trồi ra ngoài màn hình
        if (x + width > gp.getWidth()) x = mouseX - width - 10;
        if (y + height > gp.getHeight()) y = mouseY - height - 10;

        // 1. VẼ NỀN TOOLTIP
        boolean drawnImage = false;
        try {
            if (gp != null && gp.uiAssets != null && gp.uiAssets.atlas != null) {
                BufferedImage tooltipImg = gp.uiAssets.atlas.get("black_box");
                if (tooltipImg != null) {
                    g2.drawImage(tooltipImg, x, y, width, height, null);
                    drawnImage = true;
                }
            }
        } catch (Exception e) {}

        if (!drawnImage) {
            g2.setColor(GameUtils.getColor(245, 245, 245, 245));
            g2.fillRoundRect(x, y, width, height, 15, 15);
            g2.setColor(GameUtils.getColor(100, 100, 100));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(x, y, width, height, 15, 15);
        }

        // 2. VẼ NỘI DUNG CHỮ
        int textX = x + 20;
        int textY = y + 25;
        int lineH = 22;

        Font titleFont = new Font("Arial", Font.BOLD, 15);
        Font statFont = new Font("Monospaced", Font.BOLD, 15);

        // Tiêu đề Tên Pokemon
        g2.setFont(titleFont);
        g2.setColor(Color.WHITE);
        g2.drawString(p.base.name.toUpperCase() + " STATS", textX, textY);

        // Vẽ đường gạch ngang mờ dưới tiêu đề
        g2.setColor(GameUtils.getColor(200, 200, 200));
        g2.drawLine(x + 10, textY + 6, x + width - 10, textY + 6);

        textY += lineH + 5; // Dịch xuống

        // Bắt đầu vẽ các chỉ số nhiều màu
        g2.setFont(statFont);
        FontMetrics fm = g2.getFontMetrics(statFont);

        drawStatLine(g2, fm, "ATK:", p.statAtk, p.atkStage, textX, textY); textY += lineH;
        drawStatLine(g2, fm, "DEF:", p.statDef, p.defStage, textX, textY); textY += lineH;
        drawStatLine(g2, fm, "SPA:", p.statSpAtk, p.spAStage, textX, textY); textY += lineH;
        drawStatLine(g2, fm, "SPD:", p.statSpDef, p.spDStage, textX, textY); textY += lineH;
        drawStatLine(g2, fm, "SPE:", p.statSpd, p.spdStage, textX, textY); textY += lineH + 5;

        drawAccEvaLine(g2, fm, p.accStage, p.evaStage, textX, textY);

        // =========================================================
        // 3. VẼ ĐẶC TÍNH (ABILITY) & MÔ TẢ Ở ĐÁY BẢNG
        // =========================================================
        textY += lineH + 5; // Dịch xuống thêm 1 dòng nữa

        // Dòng Tên Ability
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        g2.setColor(GameUtils.getColor(255, 215, 0)); // Chữ "Ability:" màu Vàng Gold
        g2.drawString("Ability: ", textX, textY);

        int abW = g2.getFontMetrics().stringWidth("Ability: ");
        g2.setColor(Color.WHITE); // Tên Ability màu trắng
        g2.drawString(abName, textX + abW, textY);

        // Dòng Mô tả chi tiết (Tự động xuống hàng nếu quá dài)
        textY += 18;
        g2.setFont(gp.uiAssets.getFont("DejaVu", 12f));
        g2.setColor(GameUtils.getColor(200, 200, 200)); // Màu xám nhạt để dễ đọc, không lấn lướt các thông số chính

        for (String line : descLines) {
            g2.drawString(line.trim(), textX, textY);
            textY += 18; // Nhích xuống 18px cho mỗi dòng mô tả
        }
    }

    // ĐOẠN 1: Hàm hỗ trợ vẽ chỉ số chiến đấu (Đã đổi màu tương thích nền trắng)
    private void drawStatLine(Graphics2D g2, FontMetrics fm, String label, int baseStat, int stage, int x, int y) {
        int modifiedStat = getModifiedStat(baseStat, stage);

        // Khúc 1: Tên chỉ số (Xám đậm) và giá trị (Đen) - VD: "ATK:  45 ("
        String labelStr = String.format("%-4s", label);
        g2.setColor(GameUtils.getColor(220, 220, 220)); // Màu Xám đậm
        g2.drawString(labelStr, x, y);
        int currentX = x + fm.stringWidth(labelStr);

        String valStr = String.format("%4d (", modifiedStat);
        g2.setColor(Color.WHITE);
        g2.drawString(valStr, currentX, y);
        currentX += fm.stringWidth(valStr);

        // Khúc 2: Bậc chỉ số (Màu tùy biến) - VD: "+1", "-2", " 0"
        String stageStr = formatStage(stage);
        if (stage > 0) g2.setColor(GameUtils.getColor(0, 150, 0)); // Xanh lá đậm
        else if (stage < 0) g2.setColor(GameUtils.getColor(200, 0, 0)); // Đỏ đô
        else g2.setColor(Color.WHITE);

        g2.drawString(stageStr, currentX, y);
        currentX += fm.stringWidth(stageStr);

        // Khúc 3: Dấu ngoặc đóng (Màu Đen)
        g2.setColor(Color.WHITE);
        g2.drawString(")", currentX, y);
    }

    // ĐOẠN 2: Hàm hỗ trợ vẽ ACC và EVA (Đã đổi màu tương thích nền trắng)
    private void drawAccEvaLine(Graphics2D g2, FontMetrics fm, int accStage, int evaStage, int x, int y) {
        Color cyanTheme = GameUtils.getColor(0, 120, 200); // Xanh dương đậm để nổi trên nền trắng

        // Chữ ACC:
        g2.setColor(cyanTheme);
        String p1 = "ACC: ";
        g2.drawString(p1, x, y);
        int cx = x + fm.stringWidth(p1);

        // Giá trị ACC
        String accStr = formatStage(accStage);
        if (accStage > 0) g2.setColor(GameUtils.getColor(0, 150, 0));
        else if (accStage < 0) g2.setColor(GameUtils.getColor(200, 0, 0));
        else g2.setColor(Color.WHITE);
        g2.drawString(accStr, cx, y);
        cx += fm.stringWidth(accStr);

        // Chữ | EVA:
        g2.setColor(cyanTheme);
        String p2 = " | EVA: ";
        g2.drawString(p2, cx, y);
        cx += fm.stringWidth(p2);

        // Giá trị EVA
        String evaStr = formatStage(evaStage);
        if (evaStage > 0) g2.setColor(GameUtils.getColor(0, 150, 0));
        else if (evaStage < 0) g2.setColor(GameUtils.getColor(200, 0, 0));
        else g2.setColor(Color.WHITE);
        g2.drawString(evaStr, cx, y);
    }

    // Hàm tính trực tiếp chỉ số hiện tại dựa vào Stage
    private int getModifiedStat(int baseStat, int stage) {
        double multiplier = 1.0;
        if (stage > 0) multiplier = (2.0 + stage) / 2.0;
        else if (stage < 0) multiplier = 2.0 / (2.0 + Math.abs(stage));
        return Math.max(1, (int)(baseStat * multiplier));
    }

    // Trả về tên Key của ảnh trong UI Atlas dựa vào Status
    private String getStatusIconKey(StatusCondition status) {
        if (status == null) return null;
        switch (status) {
            case BURN: return "sts_burn";
            case FREEZE: return "sts_freeze";
            case PARALYZE: return "sts_paralyze";
            case POISON: return "sts_poison";
            case BADLY_POISONED: return "sts_bad_poison";
            case SLEEP: return "sts_sleep";
            default: return null;
        }
    }

    // Hàm trang trí thêm dấu + cho số dương
    private String formatStage(int stage) {
        if (stage > 0) return "+" + stage;
        if (stage < 0) return String.valueOf(stage);
        return "0";
    }
}