package Battle;

import Battle.VFX.StatusCondition.StatusConditionVFX;
import Battle.VFX.VFXHelper;
import Pokemon.Pokemon;
import Pokemon.SpriteAnim;
import main.GamePanel;
import utils.GameUtils;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.awt.image.RescaleOp;

import static Battle.VFX.Ability.AbilityVFX.drawInfatuation;
import static Battle.VFX.VFXHelper.drawStaticSubstituteDoll;

public class BattleRenderer {
    GamePanel gp;
    BattleManager bm;
    BattleAssets assets;

    // Khai báo 2 class hỗ trợ mới
    BattleTextRenderer textRenderer;
    BattleUIRenderer uiRenderer;
    BattleVFX vfx;

    // --- Biến lưu trữ ảnh trắng ---
    private BufferedImage cachedWhiteOldSprite = null;
    private BufferedImage cachedWhiteNewSprite = null;
    private int cachedOldId = -1;
    private int cachedNewId = -1;

    private ImageObserver gifObserver = (img, infoflags, x, y, width, height) -> true;

    public BattleRenderer(GamePanel gp, BattleManager bm, BattleAssets assets) {
        this.gp = gp;
        this.bm = bm;
        this.assets = assets;

        // Khởi tạo Helper
        this.textRenderer = new BattleTextRenderer(assets);
        this.uiRenderer = new BattleUIRenderer(gp, bm, assets, textRenderer);
        this.vfx = new BattleVFX();
    }

    private BufferedImage getWhiteSilhouette(BufferedImage source) {
        if (source == null) return null;
        BufferedImage whiteImage = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = whiteImage.createGraphics();
        g.drawImage(source, 0, 0, null);
        g.dispose();

        float[] scales = { 255f, 255f, 255f, 1.0f };
        float[] offsets = { 255f, 255f, 255f, 0f };
        RescaleOp rop = new RescaleOp(scales, offsets, null);

        return rop.filter(whiteImage, null);
    }

    public void draw(Graphics2D g2) {
        if (bm == null || bm.playerPokemon == null || bm.enemyPokemon == null) {
            return; // Đuổi cổ thằng thợ vẽ đi về, không vẽ vời gì sất!
        }

        if (bm.inBattle) drawBattleUI(g2);

        if ((bm.isEncountering || bm.isExitingBattle) && bm.transitionAlpha > 0) {
            int alpha = (int) (bm.transitionAlpha * 255);
            if (alpha > 255) alpha = 255; if (alpha < 0) alpha = 0;
            g2.setColor(GameUtils.getColor(0, 0, 0, alpha));
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        }

        if (bm.battleState == BattleState.EVOLVE_ANIM && bm.evolveWhiteScreenAlpha > 0) {
            int alpha = (int) (bm.evolveWhiteScreenAlpha * 255);
            if (alpha > 255) alpha = 255; if (alpha < 0) alpha = 0;
            g2.setColor(GameUtils.getColor(255, 255, 255, alpha));
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        }
    }

    private void drawBattleUI(Graphics2D g2) {
        if (bm.playerPokemon == null || bm.enemyPokemon == null) {
            return;
        }

        // ===============================================
        // BỌC KHUNG ẢNH VỪA KHÍT TRƯỚC KHI VẼ MỌI THỨ
        // ===============================================
        if (bm.uiDebugger != null) {
            bm.uiDebugger.updateSpriteBounds();
        }

        // =======================================================
        // [THÊM MỚI 1]: LƯU MA TRẬN GỐC & RUNG LẮC TOÀN MÀN HÌNH
        // =======================================================
        java.awt.geom.AffineTransform globalOldTx = g2.getTransform(); // LƯU LẠI

        // Check xem có đang đánh chiêu Động đất (89) hoặc Magnitude (222) không
        if (bm.isPlayingMoveAnim && (bm.activeMoveId == 222 || bm.activeMoveId == 89)) {
            int duration = 60;
            if (bm.moveAnimCounter <= duration) {
                float intensity = 1.0f - ((float) bm.moveAnimCounter / duration);

                // --- TÍNH TOÁN LỰC RUNG (SHAKE FORCE) ---
                float shakeForce = 1.0f; // Lực mặc định

                if (bm.activeMoveId == 222) {
                    // Nếu là Magnitude: Mag 4 -> Force 0.2 (Rung rất nhẹ)
                    // Mag 10 -> Force 2.6 (Rung bay màu cái màn hình)
                    shakeForce = 0.2f + (bm.currentMagnitudeLevel - 4) * 0.4f;
                }
                else if (bm.activeMoveId == 89) {
                    // Nếu là Earthquake (Động đất chuẩn): Mặc định rung mạnh ngang Mag 8
                    shakeForce = 1.8f;
                }

                // Tạo độ rung
                int globalShakeX = (int) (Math.sin(bm.moveAnimCounter * 2.0) * (12 * shakeForce) * intensity);
                int globalShakeY = (int) (Math.cos(bm.moveAnimCounter * 2.5) * (8 * shakeForce) * intensity);

                // RUNG TOÀN BỘ KHÔNG GIAN VẼ (Kéo theo mọi thứ rung theo)
                g2.translate(globalShakeX, globalShakeY);
            }
        }
        // =======================================================

        Rectangle r;
        int eSlotOffset = 0, pSlotOffset = 0, eFrameOffset = 0, pFrameOffset = 0;
        int eTrainerOffset = 0;

        // Tính toán độ lệch trượt của UI (Offsets)
        if (!bm.battleAnimFinished && !bm.uiDebugger.isActive) {
            float progress;

            // [THÊM MỚI] Giấu toàn bộ UI lúc đang hiện dòng "Wants to battle"
            if (bm.battleState == BattleState.TRAINER_INTRO) {
                eSlotOffset = -2000; pSlotOffset = 2000;
                eFrameOffset = -2000; pFrameOffset = 2000;
            }
            // =======================================================
            // TRƯỜNG HỢP 1: VÀO TRẬN LÚC ĐẦU (TRƯỢT CẢ 2 BÊN)
            // =======================================================
            else if (bm.battleState == BattleState.INTRO) {
                if (bm.battleAnimCounter <= 60) {
                    progress = (float) bm.battleAnimCounter / 60f; progress = progress * (2 - progress);
                    eSlotOffset = (int) ((-800) * (1f - progress)); pSlotOffset = (int) ((800) * (1f - progress));
                    eFrameOffset = -2000; pFrameOffset = 2000;
                } else if (bm.battleAnimCounter <= 150) {
                    eSlotOffset = 0; pSlotOffset = 0; eFrameOffset = -2000; pFrameOffset = 2000;
                } else {
                    progress = (float) (bm.battleAnimCounter - 150) / 60f; progress = progress * (2 - progress);
                    eSlotOffset = (int) ((-800) * progress); pSlotOffset = (int) ((800) * progress);
                    eFrameOffset = (int) ((-800) * (1f - progress)); pFrameOffset = (int) ((800) * (1f - progress));
                }
            }
            else if (bm.battleState == BattleState.INTRO_SWITCH) {
                eSlotOffset = -2000;
                eFrameOffset = 0;
                if (bm.battleAnimCounter <= 60) {
                    progress = (float) bm.battleAnimCounter / 60f; progress = progress * (2 - progress);
                    pSlotOffset = (int) ((800) * (1f - progress)); pFrameOffset = 2000;
                } else if (bm.battleAnimCounter <= 150) {
                    pSlotOffset = 0; pFrameOffset = 2000;
                } else {
                    progress = (float) (bm.battleAnimCounter - 150) / 60f; progress = progress * (2 - progress);
                    pSlotOffset = (int) ((800) * progress); pFrameOffset = (int) ((800) * (1f - progress));
                }
            }
            else if (bm.battleState == BattleState.ENEMY_SEND_NEXT) {
                pSlotOffset = 2000;
                pFrameOffset = 0;
                if (bm.battleAnimCounter <= 60) {
                    progress = (float) bm.battleAnimCounter / 60f; progress = progress * (2 - progress);
                    eSlotOffset = (int) ((-800) * (1f - progress)); eFrameOffset = -2000;
                } else if (bm.battleAnimCounter <= 150) {
                    eSlotOffset = 0; eFrameOffset = -2000;
                } else {
                    progress = (float) (bm.battleAnimCounter - 150) / 60f; progress = progress * (2 - progress);
                    eSlotOffset = (int) ((-800) * progress); eFrameOffset = (int) ((-800) * (1f - progress));
                }
            }
        }

        // Vẽ Background
        if (assets.bg != null && bm.uiDebugger.isVisible[6]) {
            r = bm.uiDebugger.uiElements[6];
            g2.drawImage(assets.bg, r.x, r.y, r.width, r.height, null);
        }
        else {
            g2.setColor(Color.BLACK); g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        }
        if (assets.battleField != null) {
            g2.drawImage(assets.battleField, 20, 10, 900, 730, null);
        }

        // Phủ màu ngày đêm
        if (gp.eManager != null && gp.eManager.filterColor != null && gp.eManager.filterColor.getAlpha() > 0) {
            g2.setColor(gp.eManager.filterColor); g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        }

        boolean isEvolving = (bm.battleState == BattleState.EVOLVE_START || bm.battleState == BattleState.EVOLVE_ANIM);
        if (isEvolving) {
            g2.setColor(GameUtils.getColor(0, 0, 0, 150)); g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        }

        // Vẽ Kẻ địch
        if (!isEvolving) {
            // Nhận diện lúc đang nhận tiền hoặc đang chờ bấm C tắt bảng tiền
            boolean isBattleEnding = (bm.battleState == BattleState.MONEY_GAIN) ||
                    (bm.battleState == BattleState.WAIT_FOR_INPUT && bm.nextState == BattleState.BATTLE_END);

            // 1. VẼ TRAINER ĐỊCH
            // Chỉ vẽ lúc Intro ban đầu hoặc lúc 60 frame đầu tiên của lúc trượt
            boolean drawEnemyTrainer = (bm.battleState == BattleState.TRAINER_INTRO) ||
                    (bm.battleState == BattleState.INTRO && bm.battleAnimCounter <= 60) ||
                    isBattleEnding; // [CẬP NHẬT] Dùng biến isBattleEnding

            if (drawEnemyTrainer && bm.isTrainerBattle && assets.enemyTrainerImg != null) {
                Rectangle eTrainerRect = (bm.uiDebugger.uiElements.length > 30) ? bm.uiDebugger.uiElements[30] : new Rectangle(560, 110, 220, 220);
                float trainerAlpha = 1.0f; int currentTrainerOffset = isBattleEnding ? 800 : eTrainerOffset;

                if (bm.battleState == BattleState.TRAINER_INTRO) {
                    int totalFrames = bm.dialogCharIndex * bm.DIALOG_SPEED + bm.dialogCounter;
                    trainerAlpha = totalFrames / 20f;
                    if (trainerAlpha > 1.0f) trainerAlpha = 1.0f;
                } else if (bm.battleState == BattleState.INTRO) {
                    trainerAlpha = 1.0f - (bm.battleAnimCounter / 45f);
                    if (trainerAlpha < 0.0f) trainerAlpha = 0.0f;
                } else if (isBattleEnding) { // [CẬP NHẬT] Dùng biến isBattleEnding
                    trainerAlpha = 1.0f;

                    int totalFrames = bm.dialogCharIndex * bm.DIALOG_SPEED + bm.dialogCounter;
                    float slideProgress = totalFrames / 45f;
                    if (slideProgress > 1.0f) slideProgress = 1.0f;

                    slideProgress = 1.0f - (float) Math.pow(1.0f - slideProgress, 3);
                    currentTrainerOffset = (int) (800 * (1f - slideProgress));
                }

                Composite originalComposite = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, trainerAlpha));
                g2.drawImage(assets.enemyTrainerImg, eTrainerRect.x + currentTrainerOffset, eTrainerRect.y, eTrainerRect.width, eTrainerRect.height, null);
                g2.setComposite(originalComposite);
            }

            // 2. VẼ POKEMON ĐỊCH
            boolean drawEnemyPokemon = true;
            if (bm.battleState == BattleState.TRAINER_INTRO) {
                drawEnemyPokemon = false;
            } else if (bm.battleState == BattleState.INTRO && bm.battleAnimCounter <= 60) {
                drawEnemyPokemon = false;
            } else if (bm.battleState == BattleState.ENEMY_SEND_NEXT && bm.battleAnimCounter <= 60) {
                drawEnemyPokemon = false;
            } else if (isBattleEnding) { // [CẬP NHẬT] Dùng biến isBattleEnding
                drawEnemyPokemon = false;
            }

            if (drawEnemyPokemon && !bm.isEnemyInBall && bm.uiDebugger.isVisible[21] && bm.enemyPokemon != null) {
                r = bm.uiDebugger.uiElements[21];
                int pkmId = bm.enemyPokemon.base.id;
//                BufferedImage enemyImg = bm.enemyPokemon.isShiny ? gp.spriteM.pkmEnemyShiny.get(pkmId) : gp.spriteM.pkmEnemyNormal.get(pkmId);
//                Image enemyImg = bm.enemyPokemon.isShiny ? gp.spriteM.gifEnemyShiny.get(pkmId) : gp.spriteM.gifEnemyNormal.get(pkmId);
                Image enemyImg = null;

                // ==========================================================
                // HỆ THỐNG AUTO-FALLBACK: ƯU TIÊN SPRITE SHEET TRƯỚC
                // ==========================================================
                // 1. Thử lấy SpriteAnim xịn ra xem đã có chưa
                SpriteAnim enemyNewAnim = bm.enemyPokemon.isShiny ? gp.spriteM.animEnemyShiny.get(pkmId) : gp.spriteM.animEnemyNormal.get(pkmId);

                if (enemyNewAnim != null) {
                    // Nếu ĐÃ LÀM XONG SpriteSheet (Ví dụ ID 1 -> 26)
                    enemyNewAnim.update(); // Ép cuộn phim chạy
                    enemyImg = enemyNewAnim.getCurrentFrame(); // Lấy khung hình
                } else {
                    // Nếu CHƯA LÀM (ID > 26), tự động gọi lại GIF cũ
                    enemyImg = bm.enemyPokemon.isShiny ? gp.spriteM.gifEnemyShiny.get(pkmId) : gp.spriteM.gifEnemyNormal.get(pkmId);
                }
                // ==========================================================

                if (bm.enemyPokemon.hasSubstitute) {
                    bm.enemyPokemon.isHidden = true; // Ép tàng hình ảnh gốc
                    int cx = r.x + r.width / 2;
                    int cy = r.y + r.height / 2;
                    // Gọi hàm vẽ tĩnh từ class BattleVFX. Địch quay trái (false), lùi 45px
                    drawStaticSubstituteDoll(g2, cx - 45, cy + 35, false);
                }

                // =========================================================
                // [THÊM MỚI] BÓP KHÔNG GIAN ĐỂ RÚT THÚ ĐỊCH (SHRINK DOWN)
                // =========================================================
                AffineTransform oldEnemyTx = null;
                Composite oldEnemyComp = null;
                if (bm.isWithdrawing && !bm.isPlayerWithdrawing) {
                    oldEnemyTx = g2.getTransform();
                    oldEnemyComp = g2.getComposite();

                    float progress = bm.withdrawCounter / 20f;
                    float scale = 1.0f - progress;

                    // Dời tâm bóp về đáy hình (Mặt đất)
                    int bottomX = r.x + r.width / 2;
                    int bottomY = r.y + r.height;

                    g2.translate(bottomX, bottomY);
                    g2.scale(scale, scale);
                    g2.translate(-bottomX, -bottomY);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, scale)); // Làm mờ dần
                }

                boolean isEnemyVisible = !bm.enemyPokemon.isHidden || (bm.isWithdrawing && !bm.isPlayerWithdrawing);
                if (enemyImg != null && bm.enemyFaintCounter < 50 && isEnemyVisible) {                    g2.setClip(r.x, r.y, r.width, r.height);
                    boolean drawHit = true;
                    if (bm.isEnemyHit && (bm.enemyHitCounter / 4) % 2 != 0) drawHit = false;

                    if (bm.uiDebugger.isActive) {
                        g2.drawImage(enemyImg, r.x, r.y, r.width, r.height, gifObserver);
//                        drawSafeScaledImage(g2, enemyImg, r.x, r.y, r.width, r.height);
                    }
                    else if (drawHit) {

                        // HIỆU ỨNG POKEMON ĐỊCH XUẤT HIỆN HOẶC NGẤT
                        float currentAlpha = 0f; int currentOffset = 0;
                        if (bm.isEnemyFainting) {
                            currentAlpha = Math.max(0f, 1.0f - (bm.enemyFaintCounter / 40f));
                            if (bm.enemyFaintCounter > 30) currentOffset = (bm.enemyFaintCounter - 30) * 8;
                        }
                        else {
                            // Cờ kiểm tra xem có đang nằm trong hoạt ảnh quăng bóng Địch không
                            // [FIX LỖI] Tính cả state ENEMY_SEND_NEXT
                            boolean isAnimatingEnemyIntro = (!bm.battleAnimFinished &&
                                    (bm.battleState == BattleState.INTRO || bm.battleState == BattleState.ENEMY_SEND_NEXT));

                            if (isAnimatingEnemyIntro) {
                                if (bm.battleAnimCounter >= 150) {
                                    currentAlpha = Math.max(0f, Math.min(1.0f, (bm.battleAnimCounter - 150) / 40f));
                                    if (bm.battleAnimCounter <= 170) {
                                        float boomProgress = (bm.battleAnimCounter - 150) / 20f;
                                        int radius = (int) ((r.width * 1.5) * boomProgress);
                                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f - boomProgress));
                                        g2.setColor(Color.WHITE);
                                        g2.fillOval(r.x + r.width / 2 - radius / 2, r.y + r.height / 2 - radius / 2, radius, radius);
                                    }
                                }
                            } else {
                                currentAlpha = 1.0f; // Trạng thái bình thường luôn hiện 100%
                            }
                        }

                        // =========================================================
                        // [THÊM MỚI] TÀNG HÌNH KHI KẺ ĐỊCH XÀI QUICK ATTACK (ID 98)
                        // Giấu hình ảnh trong 14 frame đầu tiên (Lúc đang biến thành vệt sáng)
                        // =========================================================
                        if (bm.isPlayingMoveAnim && bm.activeMoveId == 98 && !bm.isPlayerAttackingAnim && bm.moveAnimCounter <= 14) {
                            currentAlpha = 0f;
                        }

                        if (bm.showEnemyShinySparkle && bm.enemyShinyCounter > 0) {
                            int cx = r.x + r.width / 2; int cy = r.y + r.height / 2;
                            float pulse = (float) Math.abs(Math.sin(bm.enemyShinyCounter * 0.4));
                            int radius = (int) (80 + (40 * pulse));

                            RadialGradientPaint glow = new RadialGradientPaint(
                                    new Point(cx, cy), radius, new float[]{0.0f, 1.0f},
                                    new Color[]{GameUtils.getColor(255, 230, 100, 180), GameUtils.getColor(255, 255, 255, 0)}
                            );
                            g2.setPaint(glow); g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);

                            if (currentAlpha > 0f) {
                                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, currentAlpha));
                                g2.drawImage(enemyImg, r.x, r.y + currentOffset, r.width, r.height, gifObserver);
//                                drawSafeScaledImage(g2, enemyImg, r.x, r.y + currentOffset, r.width, r.height);
                            }

                            if (assets.blinkIcons[0] != null) {
                                int time = bm.enemyShinyCounter;
                                for(int i = 0; i < 5; i++) {
                                    double angle = (time * 0.05) + (i * (Math.PI * 2 / 5)); int starRadius = (int)(time * 2.5);
                                    if (starRadius > 100) starRadius = 100;
                                    int starX = cx + (int)(Math.cos(angle) * starRadius) - 15; int starY = cy + (int)(Math.sin(angle) * starRadius) - 15;
                                    float starAlpha = 1.0f - (time / 60f); if(starAlpha < 0) starAlpha = 0f; if(starAlpha > 1) starAlpha = 1f;

                                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, starAlpha));
                                    g2.drawImage(assets.blinkIcons[0], starX, starY, 30, 30, null);
                                }
                            }
                            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                        }
                        else {
                            if (currentAlpha > 0f) {
                                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, currentAlpha));
                                g2.drawImage(enemyImg, r.x, r.y + currentOffset, r.width, r.height, gifObserver);
//                                drawSafeScaledImage(g2, enemyImg, r.x, r.y + currentOffset, r.width, r.height);
                                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                            }
                        }
                    }

                    // =========================================================
                    // [THÊM MỚI] Vẽ dây leo bám vĩnh viễn lên người kẻ địch
                    // =========================================================
                    int currentOffset = 0;
                    boolean isLeechSeedHittingEnemy = (bm.isPlayingMoveAnim && bm.activeMoveId == 73 && bm.isPlayerAttackingAnim);
                    if (bm.enemyPokemon.isSeeded && bm.enemyFaintCounter < 30 && !isLeechSeedHittingEnemy) {
                        int cx = r.x + r.width / 2;
                        int cy = r.y + r.height / 2 + currentOffset;
                        VFXHelper.drawSeededEffect(g2, cx, cy, gp.eManager.timeCounter);
                    }

                    g2.setClip(null);

                    if (oldEnemyTx != null) {
                        g2.setTransform(oldEnemyTx);
                        g2.setComposite(oldEnemyComp);
                    }
                }
            }
        }

        // Vẽ bóng ném lúc bắt Quái
        boolean isCatchingState = (bm.battleState == BattleState.CATCH_THROW ||
                bm.battleState == BattleState.CATCH_OPEN_FLASH || bm.battleState == BattleState.CATCH_SHAKE ||
                bm.battleState == BattleState.CATCH_RESULT);

        if (isCatchingState && assets.catchPokeballs[bm.catchBallType][bm.catchBallFrame] != null) {
            Rectangle ballRect = bm.uiDebugger.uiElements[27]; BufferedImage ballImg = assets.catchPokeballs[bm.catchBallType][bm.catchBallFrame];
            if (bm.catchBallFade < 1f) g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, bm.catchBallFade)));
            AffineTransform oldTransform = g2.getTransform();
            if (bm.catchBallAngle != 0f) g2.rotate(bm.catchBallAngle, bm.catchBallX + ballRect.width / 2.0, bm.catchBallY + ballRect.height / 2.0);

            g2.drawImage(ballImg, (int)bm.catchBallX, (int)bm.catchBallY, ballRect.width, ballRect.height, null);
            g2.setTransform(oldTransform); g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));

            if (bm.catchFlashAlpha > 0f) {
                Rectangle enemyRect = bm.uiDebugger.uiElements[21]; int cx = enemyRect.x + enemyRect.width / 2; int cy = enemyRect.y + enemyRect.height / 2;
                int radius = (int) (120 * bm.catchFlashAlpha);
                g2.setColor(GameUtils.getColor(255, 255, 255, (int)(255 * bm.catchFlashAlpha))); g2.fillOval(cx - radius/2, cy - radius/2, radius, radius);
            }
            if (bm.battleState == BattleState.CATCH_RESULT && bm.willCatch && assets.blinkIcons[0] != null) {
                Rectangle starRect = bm.uiDebugger.uiElements[28];
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, bm.catchStarAlpha)));
                g2.drawImage(assets.blinkIcons[0], starRect.x, (int)(starRect.y + bm.catchStarYOffset), starRect.width, starRect.height, null);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            }
        }
        else if (bm.uiDebugger.isActive && bm.uiDebugger.isVisible[27] && assets.catchPokeballs[0][0] != null) {
            Rectangle ballRect = bm.uiDebugger.uiElements[27];
            g2.drawImage(assets.catchPokeballs[0][0],ballRect.x, ballRect.y, ballRect.width, ballRect.height, null);
        }
        if (bm.uiDebugger.isActive && bm.uiDebugger.isVisible[28] && assets.blinkIcons[0] != null) {
            Rectangle starRect = bm.uiDebugger.uiElements[28]; g2.drawImage(assets.blinkIcons[0], starRect.x, starRect.y, starRect.width, starRect.height, null);
        }

        // Vẽ Entity.Trainer và Phe Ta
        Rectangle trainerRect = bm.uiDebugger.uiElements[23];
        Rectangle pkmRect = bm.uiDebugger.uiElements[22];

        if (bm.uiDebugger.isActive && assets.throwBallAnim[0] != null) {
            if (bm.uiDebugger.isVisible[23]) g2.drawImage(assets.throwBallAnim[0], trainerRect.x, trainerRect.y, trainerRect.width, trainerRect.height, null);
        }

        if ((bm.battleState == BattleState.TRAINER_THROWING || bm.battleState == BattleState.CATCH_TRAINER_THROWING ||
                bm.battleState == BattleState.INTRO_SWITCH) && !bm.uiDebugger.isActive) {
            if (bm.throwFrame < 5 && assets.throwBallAnim[bm.throwFrame] != null) {
                g2.drawImage(assets.throwBallAnim[bm.throwFrame], trainerRect.x, trainerRect.y, trainerRect.width, trainerRect.height, null);
            }
            else if (bm.throwFrame == 5 && bm.battleState == BattleState.TRAINER_THROWING) {
                int cx = pkmRect.x + pkmRect.width / 2; int cy = pkmRect.y + pkmRect.height / 2;
                g2.setColor(Color.WHITE); g2.fillOval(cx - 40, cy - 40, 80, 80);
            }
        }

        if ((bm.isPlayerPokemonOut || bm.uiDebugger.isActive) && bm.playerPokemon != null) {
            if (bm.uiDebugger.isVisible[22]) {
                int pId = bm.playerPokemon.base.id;
                Image playerImg = null;
                // ==========================================================
                // HỆ THỐNG AUTO-FALLBACK CHO PHE TA
                // ==========================================================
                SpriteAnim playerNewAnim = bm.playerPokemon.isShiny ? gp.spriteM.animPlayerShiny.get(pId) : gp.spriteM.animPlayerNormal.get(pId);
                int drawX = pkmRect.x;
                int drawY = pkmRect.y;
                int drawW = pkmRect.width;
                int drawH = pkmRect.height;

                if (isEvolving) {

                    // Căn giữa chuẩn xác theo Background Battle (900x730, X:20) -> Tâm X là 470
                    drawX = 470 - (drawW / 2);
                    // Kéo khung Pokemon lên cao hơn giữa màn hình một chút
                    drawY = 320 - (drawH / 2);

                    if (bm.evolveAnimCounter <= 150) {
                        if (bm.drawNewEvolveSprite && bm.newBaseForAnim != null) {
                            if (cachedNewId != bm.newBaseForAnim.id) {
                                BufferedImage src = bm.playerPokemon.isShiny ? gp.spriteM.pkmEnemyShiny.get(bm.newBaseForAnim.id) : gp.spriteM.pkmEnemyNormal.get(bm.newBaseForAnim.id);
                                cachedWhiteNewSprite = getWhiteSilhouette(src);
                                cachedNewId = bm.newBaseForAnim.id;
                            }
                            playerImg = cachedWhiteNewSprite;
                        }
                        else if (bm.oldBaseForAnim != null) {
                            if (cachedOldId != bm.oldBaseForAnim.id) {
                                BufferedImage src = bm.playerPokemon.isShiny ? gp.spriteM.pkmEnemyShiny.get(bm.oldBaseForAnim.id) : gp.spriteM.pkmEnemyNormal.get(bm.oldBaseForAnim.id);
                                cachedWhiteOldSprite = getWhiteSilhouette(src); cachedOldId = bm.oldBaseForAnim.id;
                            }
                            playerImg = cachedWhiteOldSprite;
                        }
                    }
                    else {
                        // =========================================================
                        // [SỬA LỖI Ở ĐÂY]: ÉP DÙNG ẢNH MẶT TRƯỚC SAU KHI TIẾN HÓA XONG
                        // =========================================================
                        SpriteAnim evolveFrontAnim = bm.playerPokemon.isShiny ? gp.spriteM.animEnemyShiny.get(pId) : gp.spriteM.animEnemyNormal.get(pId);

                        if (evolveFrontAnim != null) {
                            evolveFrontAnim.update();
                            playerImg = evolveFrontAnim.getCurrentFrame();
                        } else {
                            // Gọi GIF mặt trước (Enemy) thay vì mặt sau (Player)
                            playerImg = bm.playerPokemon.isShiny ? gp.spriteM.gifEnemyShiny.get(pId) : gp.spriteM.gifEnemyNormal.get(pId);
                        }

                        // =========================================================
                        // [FIX LỖI BÓP ẢNH]: LẤY ĐÚNG KÍCH THƯỚC THẬT CỦA ẢNH
                        // =========================================================
                        if (playerImg != null) {
                            int actualW = playerImg.getWidth(null);
                            int actualH = playerImg.getHeight(null);

                            // Đảm bảo ảnh đã load xong mới lấy kích thước
                            if (actualW > 0 && actualH > 0) {

                                int scale = 1;
                                // MẸO NHỎ: Nếu ảnh gốc của ông là 64x64 pixel (chưa được làm to lên),
                                // thì ảnh vẽ ra sẽ bé tí. Lúc đó ông đổi biến scale = 3 hoặc 4 nhé!

                                drawW = actualW * scale;
                                drawH = actualH * scale;

                                // Tự động dời tọa độ X, Y lại để bức ảnh luôn nằm chuẩn giữa màn hình
                                drawX = 470 - (drawW / 2);
                                drawY = 320 - (drawH / 2) - 50;
                            }
                        }
                    }
                }
                else {
                    if (playerNewAnim != null) {
                        playerNewAnim.update();
                        playerImg = playerNewAnim.getCurrentFrame();
                    } else {
                        playerImg = bm.playerPokemon.isShiny ? gp.spriteM.gifPlayerShiny.get(pId) : gp.spriteM.gifPlayerNormal.get(pId);
                    }
                }

                if (bm.playerPokemon.hasSubstitute) {
                    bm.playerPokemon.isHidden = true; // Ép tàng hình ảnh gốc
                    int cx = drawX + drawW / 2;
                    int cy = drawY + drawH / 2;
                    // Phe ta quay phải (true), đẩy tới trước 45px
                    drawStaticSubstituteDoll(g2, cx + 45, cy + 35, true);
                }

                // =========================================================
                // [THÊM MỚI] BÓP KHÔNG GIAN ĐỂ RÚT THÚ PHE TA (SHRINK DOWN)
                // =========================================================
                AffineTransform oldPlayerTx = null;
                Composite oldPlayerComp = null;
                if (bm.isWithdrawing && bm.isPlayerWithdrawing) {
                    oldPlayerTx = g2.getTransform();
                    oldPlayerComp = g2.getComposite();

                    float progress = bm.withdrawCounter / 20f;
                    float scale = 1.0f - progress;

                    int bottomX = drawX + drawW / 2;
                    int bottomY = drawY + drawH;

                    g2.translate(bottomX, bottomY);
                    g2.scale(scale, scale);
                    g2.translate(-bottomX, -bottomY);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, scale));
                }

                boolean isPlayerVisible = !bm.playerPokemon.isHidden || (bm.isWithdrawing && bm.isPlayerWithdrawing);
                if (playerImg != null && bm.playerFaintCounter < 50 && isPlayerVisible) {                    if (bm.isPlayerFainting) g2.setClip(pkmRect.x, pkmRect.y, pkmRect.width, pkmRect.height);
                    boolean drawHit = !bm.isPlayerHit || (bm.playerHitCounter / 4) % 2 == 0;

                    if (bm.battleState == BattleState.LEVEL_UP_ANIMATING) {
                        float pulse = (float) Math.abs(Math.sin(bm.levelUpBlinkCounter * 0.15));
                        int cx = pkmRect.x + pkmRect.width / 2; int bottomY = pkmRect.y + pkmRect.height;
                        GradientPaint auraGradient = new GradientPaint(cx, bottomY, GameUtils.getColor(255, 230, 100, (int)(180 * pulse)), cx, pkmRect.y - 60, GameUtils.getColor(255, 255, 255, 0));
                        g2.setPaint(auraGradient); g2.fillOval(pkmRect.x - 30, pkmRect.y - 60, pkmRect.width + 60, pkmRect.height + 80);

                        int floatY = - (int)(Math.sin((double)bm.levelUpBlinkCounter / 60.0 * Math.PI) * 15);
                        g2.drawImage(playerImg, drawX, drawY + floatY, drawW, drawH, null);
                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f * pulse));
                        int bloom = (int)(12 * pulse);
                        g2.drawImage(playerImg, drawX - bloom, drawY + floatY - bloom, drawW + bloom * 2, drawH + bloom * 2, null);
                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                    }
                    else if (isEvolving) {
                        if (bm.evolveAnimCounter <= 150) {

                            int cx = drawX + drawW / 2;
                            // Hạ tâm vòng sáng xuống 1/4 chiều cao ảnh để khớp với body Pokemon
                            int cy = drawY + drawH / 2 + (drawH / 4);

                            float pulse = (float) Math.abs(Math.sin(bm.evolveAnimCounter * 0.4)); int radius = (int) (120 + (40 * pulse));
                            RadialGradientPaint glow = new RadialGradientPaint(
                                    new Point(cx, cy), radius,
                                    new float[]{0.0f, 1.0f},
                                    new Color[]{GameUtils.getColor(255, 255, 255, 200), GameUtils.getColor(255, 255, 255, 0)});
                            g2.setPaint(glow); g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
                            g2.drawImage(playerImg, drawX, drawY, drawW, drawH, null);
                        } else {
                            g2.drawImage(playerImg, drawX, drawY, drawW, drawH, null);
                            if (assets.blinkIcons[0] != null) {
                                int time = bm.evolveAnimCounter - 150;

                                int cx = drawX + drawW / 2;
                                // Hạ tâm chùm sao tương tự như vòng sáng
                                int cy = drawY + drawH / 2 + (drawH / 4);

                                for(int i = 0; i < 6; i++) {
                                    double angle = (time * 0.04) + (i * (Math.PI * 2 / 6)); int radius = 90 + (int)(Math.sin(time * 0.1 + i) * 30);
                                    int starX = cx + (int)(Math.cos(angle) * radius) - 15; int starY = cy + (int)(Math.sin(angle) * radius) - 15;
                                    float starAlpha = 0.4f + 0.6f * (float)Math.sin(time * 0.2 + i); if(starAlpha < 0) starAlpha = 0f; if(starAlpha > 1) starAlpha = 1f;
                                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, starAlpha)); g2.drawImage(assets.blinkIcons[0], starX, starY, 30, 30, null);
                                }
                                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                            }
                        }
                    }
                    else {
                        if (bm.showPlayerShinySparkle && bm.playerShinyCounter > 0) {
                            int cx = drawX + drawW / 2; int cy = drawY + drawH / 2;
                            float pulse = (float) Math.abs(Math.sin(bm.playerShinyCounter * 0.4)); int radius = (int) (100 + (30 * pulse));
                            RadialGradientPaint glow = new RadialGradientPaint(
                                    new Point(cx, cy), radius,
                                    new float[]{0.0f, 1.0f},
                                    new Color[]{GameUtils.getColor(255, 230, 100, 180), GameUtils.getColor(255, 255, 255, 0)});
                            g2.setPaint(glow); g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
                            g2.drawImage(playerImg, drawX, drawY, drawW, drawH, null);
                            if (assets.blinkIcons[0] != null) {
                                int time = bm.playerShinyCounter;
                                for(int i = 0; i < 5; i++) {
                                    double angle = -(time * 0.05) + (i * (Math.PI * 2 / 5)); int starRadius = (int)(time * 3); if (starRadius > 120) starRadius = 120;
                                    int starX = cx + (int)(Math.cos(angle) * starRadius) - 15; int starY = cy + (int)(Math.sin(angle) * starRadius) - 15;
                                    float starAlpha = 1.0f - (time / 60f); if(starAlpha < 0) starAlpha = 0f; if(starAlpha > 1) starAlpha = 1f;
                                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, starAlpha)); g2.drawImage(assets.blinkIcons[0], starX, starY, 30, 30, null);
                                }
                            }
                            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                        }
                        else {
                            if (bm.uiDebugger.isActive) {
                                g2.drawImage(playerImg, drawX, drawY, drawW, drawH, null);
                            }
                            else if (drawHit) {
                                float currentAlpha = 1.0f; int currentOffset = 0;
                                if (bm.isPlayerFainting) { currentAlpha = Math.max(0f, 1.0f - (bm.playerFaintCounter / 40f)); if (bm.playerFaintCounter > 30) currentOffset = (bm.playerFaintCounter - 30) * 8; }

                                // =========================================================
                                // TÀNG HÌNH KHI PHE TA XÀI QUICK ATTACK (ID 98)
                                // =========================================================
                                if (bm.isPlayingMoveAnim && bm.activeMoveId == 98 && bm.isPlayerAttackingAnim && bm.moveAnimCounter <= 14) {
                                    currentAlpha = 0f;
                                }

                                if (currentAlpha > 0f) { g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, currentAlpha)); g2.drawImage(playerImg, drawX, drawY + currentOffset, drawW, drawH, null); g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f)); }
                            }
                        }
                    }
                    if (bm.isPlayerFainting) g2.setClip(null);

                    // [THÊM MỚI] TRẢ LẠI KHÔNG GIAN BÌNH THƯỜNG
                    if (oldPlayerTx != null) {
                        g2.setTransform(oldPlayerTx);
                        g2.setComposite(oldPlayerComp);
                    }
                }
            }
        }

        // =========================================================
        // Vẽ dây leo bám vĩnh viễn lên người phe ta
        // =========================================================
        int drawX = pkmRect.x;
        int drawY = pkmRect.y;
        int drawW = pkmRect.width;
        int drawH = pkmRect.height;
        boolean isLeechSeedHittingPlayer = (bm.isPlayingMoveAnim && bm.activeMoveId == 73 && !bm.isPlayerAttackingAnim);
        if (bm.playerPokemon != null && bm.playerPokemon.isSeeded && bm.playerFaintCounter < 30 && !isLeechSeedHittingPlayer) {
            int cx = drawX + drawW / 2;
            int pOffset = 0;
            if (bm.isPlayerFainting && bm.playerFaintCounter > 30) pOffset = (bm.playerFaintCounter - 30) * 8;
            int cy = drawY + drawH / 2 + pOffset;
            VFXHelper.drawSeededEffect(g2, cx, cy, gp.eManager.timeCounter);
        }

        drawPersistentShields(g2);
        // =======================================================
        // VẼ THỜI TIẾT VĨNH VIỄN
        // Nó sẽ phủ lên nền và Pokémon, nhưng nằm dưới thanh Máu (UI)
        // =======================================================
        Battle.VFX.VFXHelper.drawContinuousWeather(g2, bm, gp.screenWidth, gp.screenHeight);

        // Gọi UI ra vẽ ở lớp trên cùng
        uiRenderer.drawUI(g2, isEvolving, eFrameOffset, pFrameOffset, eSlotOffset, pSlotOffset);
        bm.uiDebugger.draw(g2);

        // =======================================================
        // [THÊM MỚI] VẼ TÀN KHÓI ÁM LÊN NGƯỜI POKEMON (SMOKESCREEN)
        // =======================================================
        // 1. Nếu kẻ địch bị ám khói
        if (bm.enemyPokemon != null && bm.enemyPokemon.isSmoked && !bm.isEnemyInBall && !bm.isEnemyFainting) {
            Rectangle eRect = bm.uiDebugger.uiElements[21]; // Khung tọa độ của địch
            // Truyền thời gian hệ thống gp.eManager.timeCounter vào để khói trôi liên tục
            Battle.VFX.VFXHelper.drawPersistentSmoke(g2, eRect.x + eRect.width/2, eRect.y + eRect.height/2, gp.eManager.timeCounter);
        }

        // 2. Nếu phe ta bị ám khói (Dự phòng lỡ AI địch xịt mình)
        if (bm.playerPokemon != null && bm.playerPokemon.isSmoked && bm.isPlayerPokemonOut && !bm.isPlayerFainting) {
            Rectangle pRect = bm.uiDebugger.uiElements[22]; // Khung tọa độ phe ta
            Battle.VFX.VFXHelper.drawPersistentSmoke(g2, pRect.x + pRect.width/2, pRect.y + pRect.height/2, gp.eManager.timeCounter);
        }

        // =======================================================
        // [THÊM MỚI] VẼ ANIMATION THANH ABILITY (NỔI TRÊN CÙNG)
        // Đã kết nối với UIDebugger để sếp dễ nắn chỉnh
        // =======================================================
        if (bm.isShowingPlayerAbility || bm.isShowingEnemyAbility || bm.uiDebugger.isActive) {
            BufferedImage abilityLine = gp.uiAssets.atlas.get("ability_line");
            if (abilityLine != null) {
                int totalDuration = 150;
                int slideTime = 30;

                Rectangle pAbilityRect = bm.uiDebugger.uiElements[34];
                Rectangle eAbilityRect = bm.uiDebugger.uiElements[33];

                g2.setFont(gp.uiAssets.getFont("DejaVu", 18f));

                // 1. VẼ CHO NGƯỜI CHƠI (PLAYER) - Trượt từ Trái sang
                if (bm.isShowingPlayerAbility && !bm.uiDebugger.isActive) {
                    int targetX = pAbilityRect.x;
                    int targetY = pAbilityRect.y;
                    int barW = pAbilityRect.width;
                    int barH = pAbilityRect.height;
                    int hiddenX = -barW;
                    int currentX = hiddenX;

                    if (bm.pAbilityAnimCounter < slideTime) {
                        float progress = (float) bm.pAbilityAnimCounter / slideTime;
                        progress = 1.0f - (float) Math.pow(1.0f - progress, 3);
                        currentX = hiddenX + (int) ((targetX - hiddenX) * progress);
                    } else if (bm.pAbilityAnimCounter > totalDuration - slideTime) {
                        float progress = (float) (bm.pAbilityAnimCounter - (totalDuration - slideTime)) / slideTime;
                        progress = progress * progress * progress;
                        currentX = targetX + (int) ((hiddenX - targetX) * progress);
                    } else { currentX = targetX; }

                    g2.drawImage(abilityLine, currentX, targetY, barW, barH, null);
                    String txt = bm.pAbilityName.toUpperCase();
                    g2.setColor(GameUtils.getColor(0, 0, 0, 150)); g2.drawString(txt, currentX + 32, targetY + 30);
                    g2.setColor(Color.WHITE); g2.drawString(txt, currentX + 30, targetY + 28);

                    bm.pAbilityAnimCounter++;
                    if (bm.pAbilityAnimCounter >= totalDuration) bm.isShowingPlayerAbility = false;
                }

                // 2. VẼ CHO KẺ ĐỊCH (ENEMY) - Trượt từ Phải sang
                if (bm.isShowingEnemyAbility && !bm.uiDebugger.isActive) {
                    int targetX = eAbilityRect.x;
                    int targetY = eAbilityRect.y;
                    int barW = eAbilityRect.width;
                    int barH = eAbilityRect.height;
                    int hiddenX = gp.screenWidth;
                    int currentX = hiddenX;

                    if (bm.eAbilityAnimCounter < slideTime) {
                        float progress = (float) bm.eAbilityAnimCounter / slideTime;
                        progress = 1.0f - (float) Math.pow(1.0f - progress, 3);
                        currentX = hiddenX + (int) ((targetX - hiddenX) * progress);
                    } else if (bm.eAbilityAnimCounter > totalDuration - slideTime) {
                        float progress = (float) (bm.eAbilityAnimCounter - (totalDuration - slideTime)) / slideTime;
                        progress = progress * progress * progress;
                        currentX = targetX + (int) ((hiddenX - targetX) * progress);
                    } else { currentX = targetX; }

                    g2.drawImage(abilityLine, currentX, targetY, barW, barH, null);
                    String txt = bm.eAbilityName.toUpperCase();
                    g2.setColor(GameUtils.getColor(0, 0, 0, 150)); g2.drawString(txt, currentX + 32, targetY + 30);
                    g2.setColor(Color.WHITE); g2.drawString(txt, currentX + 30, targetY + 28);

                    bm.eAbilityAnimCounter++;
                    if (bm.eAbilityAnimCounter >= totalDuration) bm.isShowingEnemyAbility = false;
                }

                // 3. VẼ TĨNH CHO UI DEBUGGER
                if (bm.uiDebugger.isActive) {
                    if (bm.uiDebugger.isVisible[33]) {
                        g2.drawImage(abilityLine, eAbilityRect.x, eAbilityRect.y, eAbilityRect.width, eAbilityRect.height, null);
                        g2.setColor(GameUtils.getColor(0, 0, 0, 150)); g2.drawString("ENEMY ABILITY", eAbilityRect.x + 32, eAbilityRect.y + 30);
                        g2.setColor(Color.WHITE); g2.drawString("ENEMY ABILITY", eAbilityRect.x + 30, eAbilityRect.y + 28);
                    }
                    if (bm.uiDebugger.isVisible[34]) {
                        g2.drawImage(abilityLine, pAbilityRect.x, pAbilityRect.y, pAbilityRect.width, pAbilityRect.height, null);
                        g2.setColor(GameUtils.getColor(0, 0, 0, 150)); g2.drawString("PLAYER ABILITY", pAbilityRect.x + 32, pAbilityRect.y + 30);
                        g2.setColor(Color.WHITE); g2.drawString("PLAYER ABILITY", pAbilityRect.x + 30, pAbilityRect.y + 28);
                    }
                }
            }
        }

        // =======================================================
        // VẼ KỸ XẢO CHIÊU THỨC Ở LỚP CAO NHẤT
        // =======================================================
        if (bm.isPlayingMoveAnim) {
            // LẤY TỌA ĐỘ CỦA KẺ RA ĐÒN VÀ KẺ BỊ ĐÁNH
            Rectangle attackerRect = bm.isPlayerAttackingAnim ?
                    bm.uiDebugger.uiElements[22] : bm.uiDebugger.uiElements[21];
            Rectangle defenderRect = bm.isPlayerAttackingAnim ?
                    bm.uiDebugger.uiElements[21] : bm.uiDebugger.uiElements[22];

            bm.moveAnimCounter++;

            if (bm.moveAnimCounter % 4 == 0) bm.moveAnimFrame++;

            // Vẽ hiệu ứng đè lên trên tất cả mọi thứ (Truyền CẢ 2 tọa độ vào)
            vfx.drawProceduralVFX(bm, g2, bm.activeMoveId, attackerRect, defenderRect, bm.moveAnimCounter);

            if (bm.activeMoveId == 144 && bm.moveAnimCounter == 50) {
                bm.executePendingTransform();
            }

            if (bm.activeMoveId == 164 && bm.moveAnimCounter == 89) {
                Pokemon attacker = bm.isPlayerAttackingAnim ? bm.playerPokemon : bm.enemyPokemon;

                // Chỉ biến thành búp bê vĩnh viễn nếu chiêu dùng thành công (có máu)
                if (attacker.substituteHp > 0) {
                    attacker.hasSubstitute = true;
                } else {
                    // Cứu hộ: Nếu xịt (không đủ máu), trả lại hình dáng gốc tránh bị kẹt tàng hình
                    attacker.isHidden = false;
                }
            }

            if (bm.moveAnimCounter > 90) {
                // =======================================================
                // [THÊM MỚI]: KIỂM TRA XEM TRONG KHO CÓ BĂNG CHỜ KHÔNG?
                // Nếu có, thay băng diễn tiếp, CHƯA ĐƯỢC TRỪ MÁU!
                // =======================================================
                if (bm.queuedAnimId != -1) {
                    bm.activeMoveId = bm.queuedAnimId; // Nạp ID chiêu bị copy vào máy chiếu
                    bm.queuedAnimId = -1;              // Xóa kho
                    bm.moveAnimCounter = 0;            // Tua lại phim từ giây 0
                    bm.moveAnimFrame = 0;
                    return; // NGẮT LUÔN! Để hệ thống tự vẽ chiêu mới, cấm nảy damage!
                }

                if (bm.totalMultiHits > 1 && bm.multiHitCount < bm.multiHitDamageList.size() - 1) {

                    bm.multiHitCount++;
                    bm.moveAnimCounter = 0; // Reset để cào nhịp tiếp theo

                    // LẤY SÁT THƯƠNG TIẾP THEO TRONG KHO RA TRỪ TIẾP
                    int nextDmg = bm.multiHitDamageList.get(bm.multiHitCount);

                    // Lấy thông tin kẻ đang bị đánh
                    Pokemon defender = bm.isPlayerAttackingAnim ? bm.enemyPokemon : bm.playerPokemon;

                    // =======================================================
                    // [THÊM MỚI] BÚP BÊ ĐỠ ĐÒN ĐÁNH LIÊN HOÀN
                    // =======================================================
                    if (defender.hasSubstitute) {
                        defender.substituteHp -= nextDmg;

                        if (defender.substituteHp <= 0) {
                            defender.hasSubstitute = false;
                            defender.isHidden = false; // Vỡ búp bê giữa chừng, hiện mặt Pokemon ra để ăn các Hit sau
                            bm.setDialog(defender.base.name + "'s substitute faded!");
                        }

                        // Vẫn cho nảy số Damage để sếp thấy là búp bê đang bị đấm
                        bm.spawnDamageText(nextDmg, !bm.isPlayerAttackingAnim, false, false);
                    } else {
                        if (bm.isPlayerAttackingAnim) {
                            bm.targetEnemyHp = Math.max(0, bm.enemyPokemon.currentHp - nextDmg);
                            bm.isEnemyHit = true;
                            bm.spawnDamageText(nextDmg, false, false, false);
                        } else {
                            bm.targetPlayerHp = Math.max(0, bm.playerPokemon.currentHp - nextDmg);
                            bm.isPlayerHit = true;
                            bm.spawnDamageText(nextDmg, true, false, false);
                        }
                    }
                }
                else {
                    bm.isPlayingMoveAnim = false;
                    bm.moveAnimCounter = 0;
                    bm.multiHitCount = 0;
                    bm.totalMultiHits = 0;
                    bm.multiHitDamageList.clear();

                    // Lôi sát thương trong "phòng chờ" ra để nảy số
                    if (bm.pendingDamage > 0) {
                        if (bm.isPlayerAttackingAnim) {
                            // Hiện số lên đầu địch
                            bm.spawnDamageText(bm.pendingDamage, false, bm.pendingCrit, false);
                        } else {
                            // Hiện số lên đầu phe ta
                            bm.spawnDamageText(bm.pendingDamage, true, bm.pendingCrit, false);
                        }
                        // Dọn dẹp kho chứa sau khi hiện xong
                        bm.pendingDamage = 0;
                        bm.pendingCrit = false;

                        bm.damageDisplayDelay = 5;
                    }
                }
            }
        }

        // =======================================================
        // [THÊM MỚI] VẼ HIỆU ỨNG TRẠNG THÁI (STATUS CONDITION VFX)
        // =======================================================
        if (bm.isShowingStatusVFX && bm.statusTarget != null && !bm.isPlayingMoveAnim) {
            bm.statusAnimCounter++;

            // 1. Xác định tọa độ cần vẽ (Địch hay Ta?)
            Rectangle targetRect = (bm.statusTarget == bm.playerPokemon) ?
                    bm.uiDebugger.uiElements[22] : bm.uiDebugger.uiElements[21];

            // 2. Lấy tâm của Pokemon để vẽ cho chuẩn
            int cx = targetRect.x + targetRect.width / 2;
            int cy = targetRect.y + targetRect.height / 2;

            // Hạ tâm xuống một chút nếu là hệ thống vẽ mặt sau của Player
            if (bm.statusTarget == bm.playerPokemon) cy += (targetRect.height / 4);

            // 3. Phân loại và gọi hàm vẽ từ StatusConditionVFX
            if (bm.statusTarget.isAttracted && bm.battleState != BattleState.END_TURN_EFFECTS) {
                drawInfatuation(g2, cx, cy, bm.statusAnimCounter);
            }
            else if (bm.statusTarget.isConfused) {
                StatusConditionVFX.drawConfusionStatus(g2, targetRect, bm.statusAnimCounter);
            }
            else {
                switch (bm.statusTarget.status) {
                    case POISON:
                        StatusConditionVFX.drawPoison(g2, cx, cy, bm.statusAnimCounter);
                        break;
                    case BADLY_POISONED:
                        StatusConditionVFX.drawBadPoison(g2, cx, cy, bm.statusAnimCounter);
                        break;
                    case BURN:
                        StatusConditionVFX.drawBurn(g2, cx, cy, bm.statusAnimCounter);
                        break;
                    case SLEEP:
                        StatusConditionVFX.drawSleep(g2, cx, cy, bm.statusAnimCounter);
                        break;
                    case FREEZE:
                        StatusConditionVFX.drawFreeze(g2, cx, cy, bm.statusAnimCounter);
                        break;
                    case PARALYZE:
                        StatusConditionVFX.drawParalyze(g2, cx, cy, bm.statusAnimCounter);
                        break;
                }
            }

            // 4. Ngắt hoạt ảnh khi đã đủ thời lượng
            if (bm.statusAnimCounter > 60) {
                bm.isShowingStatusVFX = false;
                bm.statusAnimCounter = 0;
            }
        }

        // [THÊM MỚI]: VẼ SÁT THƯƠNG BAY LÊN Ở LỚP CAO NHẤT (ĐÈ LÊN MỌI THỨ)
        drawDamagePopups(g2);

        // =======================================================
        // [THÊM MỚI] VẼ FLASH KHI LỘT XÁC TRẢ LẠI DITTO CUỐI TRẬN
        // =======================================================
        if (bm.revertAnimCounter != 0) { // Check != 0 thay vì > 0

            // Lấy trị tuyệt đối để tính toán khung hình chuẩn xác
            int absCounter = Math.abs(bm.revertAnimCounter);

            int cx = pkmRect.x + pkmRect.width / 2;
            int cy = pkmRect.y + pkmRect.height / 2;

            float progress = absCounter / 60f; // Tính tiến trình theo số dương
            float flashAlpha = (progress < 0.5f) ? (progress * 2f) : (1.0f - (progress - 0.5f) * 2f);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashAlpha));
            int radius = (int) (180 * flashAlpha);
            g2.setColor(Color.WHITE);
            g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }

        // =======================================================
        // [THÊM MỚI 2]: TRẢ LẠI MA TRẬN GỐC CHO KHÔNG GIAN VẼ
        // Đảm bảo màn hình hết rung và không bị trôi vĩnh viễn
        // =======================================================
        g2.setTransform(globalOldTx);
    }

    private void drawDamagePopups(Graphics2D g2) {
        // Duyệt ngược mảng để nếu có xóa cũng không bị lỗi văng game
        for (int i = bm.damagePopups.size() - 1; i >= 0; i--) {
            DamagePopup p = bm.damagePopups.get(i);
            p.lifeTime++;

            // =======================================================
            // 1. VẬT LÝ VĂNG MIỂNG (Gravity & Velocity)
            // =======================================================
            p.x += p.velX;
            p.y += p.velY;
            p.velY += 0.5f; // Trọng lực kéo chữ rơi xuống dần (Tạo thành hình vòng cung parabol)

            // =======================================================
            // 2. ĐỘ MỜ (Fade out ở 15 frame cuối)
            // =======================================================
            float alpha = 1.0f;
            if (p.lifeTime > p.maxLife - 15) {
                alpha = Math.max(0f, (p.maxLife - p.lifeTime) / 15f);
            }

            Composite oldComp = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // =======================================================
            // 3. HIỆU ỨNG RUNG LẮC & BÙNG NỔ (Impact Juice)
            // =======================================================
            float drawX = p.x;
            float drawY = p.y;

            // Nhồi to chữ lúc mới xuất hiện (Frame 1-5) tạo cảm giác giật cục "BÙM"
            int currentSize = p.fontSize;
            if (p.lifeTime <= 5) {
                currentSize += (6 - p.lifeTime) * 5;
            }

            // Nếu damage vượt ngưỡng 100, chữ sẽ tự động rung xóc nảy trong 20 frame đầu!
            if (p.damage > 100 && !p.isHeal && p.lifeTime < 20) {
                drawX += (float) (Math.random() * 8 - 4);
                drawY += (float) (Math.random() * 8 - 4);
            }

            // =======================================================
            // 4. VẼ VĂN BẢN
            // =======================================================
            String text = (p.isHeal ? "+" : "") + p.damage;
            g2.setFont(new Font("Impact", Font.BOLD, currentSize));

            // Viền dày (Outline) giúp chữ nổi bần bật trên mọi Background
            g2.setColor(p.outlineColor);
            g2.drawString(text, drawX - 3, drawY - 3);
            g2.drawString(text, drawX + 3, drawY - 3);
            g2.drawString(text, drawX - 3, drawY + 3);
            g2.drawString(text, drawX + 3, drawY + 3);

            // Chữ lõi
            g2.setColor(p.mainColor);
            g2.drawString(text, drawX, drawY);

            // =======================================================
            // 5. TAG CRITICAL (Nằm đè phía trên)
            // =======================================================
            if (p.isCrit) {
                g2.setFont(new Font("Impact", Font.ITALIC, currentSize / 2));
                g2.setColor(Color.RED);
                g2.drawString("CRITICAL!", drawX - 20, drawY - currentSize);
            }

            g2.setComposite(oldComp);

            // Dọn dẹp
            if (p.lifeTime >= p.maxLife) {
                bm.damagePopups.remove(i);
            }
        }
    }

    /// =======================================================
    /// HÀM LẤY ẢNH SPRITE CHO VFX (DOUBLE TEAM...)
    /// =======================================================
    public SpriteAnim getPlayerSpriteImage() {
        if (bm.playerPokemon == null) return null;
        int id = bm.playerPokemon.base.id;

        // Ưu tiên lấy ảnh tĩnh (Static Sprite) vì vẽ VFX tàn ảnh bằng GIF sẽ rất giật/lỗi nét
        if (bm.playerPokemon.isShiny) {
            return bm.gp.spriteM.animPlayerShiny.get(id);
        }
        else {
            return bm.gp.spriteM.animPlayerNormal.get(id);
        }
    }
    public SpriteAnim getEnemySpriteImage() {
        if (bm.enemyPokemon == null) return null;
        int id = bm.enemyPokemon.base.id;

        if (bm.enemyPokemon.isShiny) {
            return bm.gp.spriteM.animEnemyShiny.get(id);
        } else {
            return bm.gp.spriteM.animEnemyNormal.get(id);
        }
    }

    /// =======================================================
    /// HIỂN THỊ MÀN CHẮN BẢO VỆ LIÊN TỤC TRÊN SÂN
    /// =======================================================
    public void drawPersistentShields(Graphics2D g2) {
        float pulse = 0.6f + (float)(Math.sin(bm.pointerBounceCounter * 0.05) * 0.2f);

        // 1. VẼ CHO KẺ ĐỊCH (Tự động đọc tọa độ từ khung Enemy 21)
        if (bm.enemyPokemon != null && bm.enemyPokemon.currentHp > 0 && !bm.isEnemyInBall) {
            Rectangle eRect = bm.uiDebugger.uiElements[21];
            int eCx = eRect.x + eRect.width / 2;
            int eCy = eRect.y + eRect.height / 2;

            // Nếu địch đang xỉu thì khiên cũng tụt theo
            if (bm.isEnemyFainting && bm.enemyFaintCounter > 30) {
                eCy += (bm.enemyFaintCounter - 30) * 8;
            }
            drawShieldBox(g2, eCx, eCy, pulse, bm.enemyPokemon);
        }

        // 2. VẼ CHO PHE TA (Tự động đọc tọa độ từ khung Player 22)
        if (bm.playerPokemon != null && bm.playerPokemon.currentHp > 0 && bm.isPlayerPokemonOut) {
            Rectangle pRect = bm.uiDebugger.uiElements[22];
            int pCx = pRect.x + pRect.width / 2;
            int pCy = pRect.y + pRect.height / 2;

            // Hạ tâm xuống 1 chút cho cân đối với hình mặt lưng phe ta
            pCy += pRect.height / 6;

            if (bm.isPlayerFainting && bm.playerFaintCounter > 30) {
                pCy += (bm.playerFaintCounter - 30) * 8;
            }
            drawShieldBox(g2, pCx, pCy, pulse, bm.playerPokemon);
        }
    }
    private void drawShieldBox(Graphics2D g2, int cx, int cy, float pulse, Pokemon p) {
        int w = 120; // Chiều rộng khiên
        int h = 140; // Chiều cao khiên
        int x = cx - w/2;
        int y = cy - h/2 + 20;

        Composite oldComp = g2.getComposite();

        // [NÂNG CẤP]: Xếp chồng lệch nhau 8px nếu Pokémon có nhiều hơn 1 khiên
        int offset = 0;

        // --- 1. LIGHT SCREEN (MÀN CHẮN ÁNH SÁNG - Vàng Kim) ---
        if (p.hasLightScreen) {
            // [MỚI]: Tính độ đậm dựa trên số lượt còn lại (5 hiệp -> Đậm nhất, 1 hiệp -> Mờ nhất)
            float turnFade = Math.max(0.1f, p.lightScreenTurns / 5.0f);
            // Trộn với nhịp thở để khiên mờ dần đi nhưng vẫn nhấp nháy
            float finalAlpha = pulse * turnFade;

            drawGrid(g2, x - offset, y - offset, w, h, GameUtils.getColor(255, 230, 100), finalAlpha);
            offset += 8;
        }

        // --- 2. REFLECT (PHẢN CHIẾU - Xanh Cyan) ---
        if (p.hasReflect) {
            float turnFade = Math.max(0.1f, p.reflectTurns / 5.0f);
            float finalAlpha = pulse * turnFade;

            drawGrid(g2, x - offset, y - offset, w, h, GameUtils.getColor(100, 200, 255), finalAlpha);
            offset += 8;
        }

        // --- 3. SAFEGUARD (RÀO CHẮN BẢO VỆ - Xanh Lá) ---
        if (p.hasSafeguard) {
            float turnFade = Math.max(0.1f, p.safeguardTurns / 5.0f);
            float finalAlpha = pulse * turnFade;

            drawGrid(g2, x - offset, y - offset, w, h, GameUtils.getColor(150, 255, 150), finalAlpha);
        }

        g2.setComposite(oldComp);
    }
    private void drawGrid(Graphics2D g2, int x, int y, int w, int h, Color color, float finalAlpha) {
        // [NÂNG CẤP]: Đặt độ mờ tổng thể của khiên (Pulsing + Turn Fade)
        // Khi còn 5 lượt -> finalAlpha ~ 0.6f. Khi còn 1 lượt -> finalAlpha ~ 0.12f.
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, finalAlpha));

        // 1. Vẽ kính nền (Fill)
        // Tăng độ đậm màu nền lên một chút (Alpha 60 -> 100) để lúc đầu nhìn đậm hơn
        g2.setColor(GameUtils.getColor(color.getRed(), color.getGreen(), color.getBlue(), 100));
        g2.fillRoundRect(x, y, w, h, 15, 15);

        // 2. Vẽ viền ngoài phát sáng rực rỡ
        g2.setColor(color);
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(x, y, w, h, 15, 15);

        // 3. Vẽ đường lưới ma trận chìm bên trong (Hạ độ mờ xuống 1/3)
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, finalAlpha / 3.0f));
        g2.setStroke(new BasicStroke(1));
        g2.drawLine(x + w/3, y, x + w/3, y + h);
        g2.drawLine(x + w*2/3, y, x + w*2/3, y + h);
        g2.drawLine(x, y + h/3, x + w, y + h/3);
        g2.drawLine(x, y + h*2/3, x + w, y + h*2/3);
    }
}