package GUI;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import main.GamePanel;
import Pokemon.PokemonBase;
import Pokemon.Pokemon;
import utils.GameUtils;

public class EncounterUI {
    // =========================================================
    // 1. THÀNH PHẦN HỆ THỐNG & DỮ LIỆU (CORE & DATA)
    // =========================================================
    GamePanel gp;
    UIAssets uiAssets;
    public List<Integer> currentMapEncounters = new ArrayList<>(); // Danh sách hiển thị hiện tại
    public List<Integer> baseMapEncounters = new ArrayList<>();    // [THÊM MỚI] Bản sao lưu gốc của Map

    // =========================================================
    // 2. KÍCH THƯỚC VÀ TRẠNG THÁI HIỂN THỊ (LAYOUT & STATE)
    // =========================================================
    public int x, y;
    public boolean isVisible = false;
    public boolean isExpanded = true;    // Trạng thái đóng/mở của bảng
    public float currentX = 10;          // Tọa độ X hiện tại (phục vụ animation trượt ngang)

    // Biến theo dõi ID của Pokemon đang đụng độ
    private int currentEncounterId = -1;

    private final int boxW = 160;        // Bề ngang của bảng
    // Giới hạn chiều cao tối đa (Khoảng 4.5 dòng để người chơi nhìn thấy bị cắt nửa -> tự biết đường cuộn)
    private final int MAX_BOX_HEIGHT = 40 + (int)(4.5 * 38);

    // =========================================================
    // 3. TƯƠNG TÁC CUỘN CHUỘT (DRAG & SCROLL LOGIC)
    // =========================================================
    private boolean isDragging = false;   // Cờ xác nhận đang giữ chuột kéo
    private int startMouseY = 0;          // Tọa độ Y lúc bắt đầu nhấn chuột
    private float scrollOffset = 0;       // Độ trượt thực tế của danh sách (Càng âm thì càng trượt xuống)
    private float targetScrollOffset = 0; // Đích đến của thao tác cuộn (Để nội dung trượt mượt mà - Smooth scroll)
    private int clickCooldown = 0;        // Chống spam click nhầm khi đang cuộn
    private int totalDragY = 0;           // [THÊM MỚI] Quãng đường chuột đã kéo để phân biệt Click và Drag

    // =========================================================
    // 4. HIỆU ỨNG THỊ GIÁC (HOVER & VISUALS)
    // =========================================================
    private boolean isHoveringToggle = false; // Chuột có đang chỉ vào nút Mở/Đóng không?
    private int hoveredRowIndex = -1;         // Dòng Pokemon đang được chuột chỉ vào (-1 là không chỉ)

    // Bảng màu cho nút bấm
    private final Color toggleBorderColorNormal = GameUtils.getColor(100, 150, 200, 150);
    private final Color toggleBorderColorHover = GameUtils.getColor(150, 200, 255, 200);

    public EncounterUI(GamePanel gp, UIAssets uiAssets) {
        this.gp = gp;
        this.uiAssets = uiAssets;
    }

    public void setEncounterList(List<Integer> encounterIds) {
        if (encounterIds == null) {
            this.baseMapEncounters = new ArrayList<>();
        } else {
            this.baseMapEncounters = new ArrayList<>(encounterIds);
        }
        this.currentMapEncounters = new ArrayList<>(this.baseMapEncounters);

        scrollOffset = 0;
        targetScrollOffset = 0;
        currentEncounterId = -1;
    }

    private boolean isPokemonSeen(int pokemonId) {
        if (gp.player != null && gp.player.party != null) {
            if (pokemonId >= 0 && pokemonId < gp.player.party.pokedexSeen.length) {
                return gp.player.party.pokedexSeen[pokemonId];
            }
        }
        return false;
    }

    public void update() {
        if (!isVisible) return;

        int activeId = -1;
        boolean isFighting = gp.battleM != null && (gp.battleM.inBattle || gp.battleM.isEncountering);

        if (isFighting && gp.battleM.enemyPokemon != null) {
            activeId = gp.battleM.enemyPokemon.base.id;
        }

        if (activeId != currentEncounterId) {
            currentEncounterId = activeId;
            currentMapEncounters.clear();
            currentMapEncounters.addAll(baseMapEncounters);

            if (currentEncounterId != -1) {
                if (currentMapEncounters.contains(currentEncounterId)) {
                    currentMapEncounters.remove(Integer.valueOf(currentEncounterId));
                }
                currentMapEncounters.add(0, currentEncounterId);
                targetScrollOffset = 0;
            }
        }

        if (clickCooldown > 0) clickCooldown--;

        int targetX = isExpanded ? 10 : -160;
        if (Math.abs(currentX - targetX) > 0.5f) {
            currentX += (targetX - currentX) * 0.2f;
        } else {
            currentX = targetX;
        }

        Point mouse = gp.getMousePosition();
        if (mouse == null) {
            hoveredRowIndex = -1;
            isDragging = false;
            return;
        }

        int btnX = (int) currentX + boxW + 5;
        int btnY = 200;
        Rectangle toggleBtn = new Rectangle(btnX, btnY, 29, 70);

        int rowH = 38;
        int displayCount = (currentMapEncounters == null || currentMapEncounters.isEmpty()) ? 1 : currentMapEncounters.size();
        int contentHeight = 40 + (displayCount * rowH);
        int boxH = Math.min(contentHeight, MAX_BOX_HEIGHT);

        Rectangle mainPanel = new Rectangle((int)currentX, 200, boxW, boxH);
        boolean mousePressed = gp.mouseH.mousePressed;
        hoveredRowIndex = -1;

        if (toggleBtn.contains(mouse)) {
            gp.mouseClaimedThisFrame = true;
            isHoveringToggle = true;
            if (gp.pathFinder != null && gp.pathFinder.pathList != null) gp.pathFinder.pathList.clear();

            if (mousePressed) {
                if (clickCooldown == 0) {
                    isExpanded = !isExpanded;
                    clickCooldown = 15;
                }
                gp.mouseH.mousePressed = false;
            }
        }
        else if (mainPanel.contains(mouse)) {
            gp.mouseClaimedThisFrame = true;
            isHoveringToggle = false;
            if (gp.pathFinder != null && gp.pathFinder.pathList != null) gp.pathFinder.pathList.clear();

            // TÍNH TOÁN DÒNG ĐANG ĐƯỢC HOVER
            if (currentMapEncounters != null && !currentMapEncounters.isEmpty() && isExpanded) {
                int listStartY = 200 + 35 + (int)scrollOffset;
                if (mouse.y >= 200 + 35 && mouse.y < 200 + boxH) {
                    if (mouse.y >= listStartY) {
                        hoveredRowIndex = (mouse.y - listStartY) / rowH;
                        if (hoveredRowIndex >= currentMapEncounters.size()) hoveredRowIndex = -1;
                    }
                }
            }

            // ==========================================
            // [CẬP NHẬT] LOGIC CUỘN CHUỘT VÀ CLICK MỞ POKEDEX
            // ==========================================
            if (mousePressed) {
                if (!isDragging) {
                    isDragging = true;
                    startMouseY = mouse.y;
                    totalDragY = 0; // Reset bộ đếm rê chuột
                } else {
                    int deltaY = mouse.y - startMouseY;
                    totalDragY += Math.abs(deltaY); // Cầm cộng quãng đường đã rê
                    targetScrollOffset += deltaY;
                    startMouseY = mouse.y;
                }
            } else {
                if (isDragging) {
                    isDragging = false;
                    // Phân biệt: Nếu nhả chuột ra mà khoảng cách rê < 5px thì đó là một cú Click!
                    if (totalDragY < 5 && hoveredRowIndex != -1 && clickCooldown == 0) {
                        int clickedId = currentMapEncounters.get(hoveredRowIndex);
                        // Tạo 1 con Pokemon giả với Level 1 để truyền vào Bảng Summary
                        Pokemon dummyPkm = Pokemon.createPokemonUnknown(clickedId, 1);
                        gp.caughtGUI = new GUI.CaughtSummaryGUI(gp, dummyPkm);
                        clickCooldown = 15;
                    }
                }
            }

        } else {
            isHoveringToggle = false;
            if (!mousePressed) isDragging = false;
        }

        int maxScroll = 0;
        int minScroll = Math.min(0, boxH - contentHeight - 10);

        if (targetScrollOffset > maxScroll) targetScrollOffset = maxScroll;
        if (targetScrollOffset < minScroll) targetScrollOffset = minScroll;

        scrollOffset += (targetScrollOffset - scrollOffset) * 0.3f;
    }

    public void draw(Graphics2D g2) {
        if (!isVisible) return;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int rowH = 38;
        int displayCount = (currentMapEncounters == null || currentMapEncounters.isEmpty()) ? 1 : currentMapEncounters.size();
        int contentHeight = 40 + (displayCount * rowH);
        int boxH = Math.min(contentHeight, MAX_BOX_HEIGHT);

        this.x = (int) currentX;
        this.y = 200;

        int btnX = x + boxW + 15;
        int btnY = y;
        g2.setColor(GameUtils.getColor(10, 15, 20, 180));
        g2.fillRoundRect(btnX - 10, btnY, 24 + 5, 70, 15, 15);
        g2.setColor(isHoveringToggle ? toggleBorderColorHover : toggleBorderColorNormal);
        g2.setStroke(new BasicStroke(isHoveringToggle ? 3f : 2f));
        g2.drawRoundRect(btnX - 10, btnY, 24 + 5, 70, 15, 15);

        g2.setColor(GameUtils.getColor(255, 255, 255, 200));
        g2.setStroke(new BasicStroke(2f));
        int centerX = btnX + 6;
        int centerY = btnY + 35;
        if (isExpanded) {
            g2.drawLine(centerX + 3, centerY - 6, centerX - 3, centerY);
            g2.drawLine(centerX - 3, centerY, centerX + 3, centerY + 6);
        }
        else {
            g2.drawLine(centerX - 3, centerY - 6, centerX + 3, centerY);
            g2.drawLine(centerX + 3, centerY, centerX - 3, centerY + 6);
        }

        g2.setColor(GameUtils.getColor(15, 20, 25, 200));
        g2.fillRoundRect(x, y, boxW, boxH, 15, 15);
        g2.setColor(GameUtils.getColor(100, 150, 200, 150));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x, y, boxW, boxH, 15, 15);

        if (currentX > -boxW + 5) {
            boolean isTrainerBattle = (gp.battleM != null && (gp.battleM.inBattle || gp.battleM.isEncountering) && gp.battleM.isTrainerBattle);
            String title = isTrainerBattle ? "ENEMY TARGET" : "AREA POKEMON";

            g2.setFont(uiAssets.getFont("DejaVu", 11f).deriveFont(Font.BOLD));
            g2.setColor(GameUtils.getColor(255, 215, 0));
            int titleW = g2.getFontMetrics().stringWidth(title);
            g2.drawString(title, x + (boxW - titleW) / 2, y + 22);

            g2.setColor(GameUtils.getColor(255, 215, 0, 100));
            g2.drawLine(x + 15, y + 28, x + boxW - 15, y + 28);

            Shape oldClip = g2.getClip();
            g2.setClip(x, y + 30, boxW, boxH - 30);

            int currentY = y + 35 + (int)scrollOffset;

            if (currentMapEncounters == null || currentMapEncounters.isEmpty()) {
                g2.setFont(uiAssets.getFont("DejaVu", 11f));
                g2.setColor(GameUtils.getColor(255, 100, 100));
                String msg = "Signal Lost...";
                int msgW = g2.getFontMetrics().stringWidth(msg);
                g2.drawString(msg, x + (boxW - msgW) / 2, currentY + 22);
            } else {
                int rowIndex = 0;
                for (int id : currentMapEncounters) {
                    if (currentY + rowH >= y + 30 && currentY <= y + boxH) {
                        if (rowIndex == hoveredRowIndex) {
                            g2.setColor(GameUtils.getColor(255, 255, 255, 30));
                            g2.fillRoundRect(x + 5, currentY, boxW - 10, rowH, 10, 10);
                        }

                        if (id == currentEncounterId) {
                            Color radarColor = isTrainerBattle ? GameUtils.getColor(255, 50, 50, 220) : GameUtils.getColor(50, 255, 50, 220);
                            g2.setColor(radarColor);
                            g2.fillOval(x + 6, currentY + (rowH / 2) - 3, 6, 6);
                        }

                        boolean isSeen = isPokemonSeen(id);
                        PokemonBase baseInfo = gp.pokedex.getBase(id);
                        String pkmName = (baseInfo != null) ? baseInfo.name : "Unknown";
                        int spawnRate = gp.encounterManager.getSpawnRate(gp.player.mapId, id);
                        BufferedImage pkmAnim = gp.spriteM.pkmEnemyNormal.get(id);

                        if (pkmAnim != null) {
                            int pkmW = pkmAnim.getWidth(); int pkmH = pkmAnim.getHeight();
                            if (isSeen) {
                                g2.drawImage(pkmAnim, x + 15, currentY, pkmW/2, pkmH/2, gp);
                            } else {
                                BufferedImage shadowImg = createSilhouette(pkmAnim, pkmW/2, pkmH/2);
                                g2.drawImage(shadowImg, x + 15, currentY, gp);
                            }
                        }

                        if (isSeen) {
                            g2.setColor(Color.WHITE); g2.setFont(uiAssets.getFont("DejaVu", 11f));
                            String formattedName = pkmName.substring(0, 1).toUpperCase() + pkmName.substring(1).toLowerCase();
                            g2.drawString(formattedName, x + 55, currentY + 15);

                            if (id == currentEncounterId) {
                                g2.setColor(isTrainerBattle ? GameUtils.getColor(255, 100, 100) : GameUtils.getColor(120, 255, 120));
                            } else {
                                g2.setColor(GameUtils.getColor(120, 200, 180));
                            }

                            g2.setFont(uiAssets.getFont("DejaVu", 9f));
                            if (isTrainerBattle && id == currentEncounterId) {
                                g2.drawString("Trainer's Pkm", x + 55, currentY + 28);
                            } else {
                                g2.drawString("Spawn: " + spawnRate + "%", x + 55, currentY + 28);
                            }
                        } else {
                            g2.setColor(GameUtils.getColor(150, 150, 150)); g2.setFont(uiAssets.getFont("DejaVu", 11f));
                            g2.drawString("???", x + 55, currentY + 15);
                            g2.setFont(uiAssets.getFont("DejaVu", 9f));
                            g2.drawString("Spawn: ???%", x + 55, currentY + 28);
                        }
                    }
                    currentY += rowH;
                    rowIndex++;
                }
            }

            g2.setClip(oldClip);

            if (contentHeight > boxH) {
                int scrollTrackY = y + 35;
                int scrollTrackH = boxH - 40;
                float scrollPercentage = Math.abs(scrollOffset) / (float)(contentHeight - boxH + 10);
                int thumbH = Math.max(20, (int)(scrollTrackH * ((float)boxH / contentHeight)));
                int thumbY = scrollTrackY + (int)((scrollTrackH - thumbH) * scrollPercentage);

                g2.setColor(GameUtils.getColor(255, 255, 255, 50));
                g2.fillRoundRect(x + boxW - 8, thumbY, 4, thumbH, 4, 4);
            }
        }
    }

    private BufferedImage createSilhouette(Image originalImg, int width, int height) {
        BufferedImage shadow = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = shadow.createGraphics();
        g2d.drawImage(originalImg, 0, 0, width, height, null);
        g2d.setComposite(AlphaComposite.SrcIn);
        g2d.setColor(GameUtils.getColor(20, 20, 20, 240));
        g2d.fillRect(0, 0, width, height);
        g2d.dispose();
        return shadow;
    }
}