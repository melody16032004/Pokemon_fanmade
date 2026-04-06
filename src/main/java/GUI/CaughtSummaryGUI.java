package GUI;

import main.GamePanel;
import Pokemon.Pokemon;
import Pokemon.SpriteAnim;
import Pokemon.PokemonType;
import Pokemon.TypeChart;
import Pokemon.AbilityManager;
import main.Size;
import utils.GameUtils;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

public class CaughtSummaryGUI {
    GamePanel gp;
    Pokemon pkm;
    BufferedImage bgImage;

    int x, y, width, height;

    private boolean isDragging = false;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;
    public boolean isFinished = false;

    // [THÊM MỚI] Cờ xác định Pokemon đã được nhìn thấy chưa
    public boolean isUnknown = false;
    private String tooltipText = null;

    private List<String> cachedPokedexLore = null;
    private List<String> cachedAbilityDesc = null;

    public CaughtSummaryGUI(GamePanel gp, Pokemon caughtPokemon) {
        this.gp = gp;
        this.pkm = caughtPokemon;

        this.width = 760;
        this.height = 540;

        this.x = (gp.uiWidth - this.width) / 2;
        this.y = (gp.uiHeight - this.height) / 2;

        // Kiểm tra xem đã seen chưa, chỉ áp dụng nếu mở từ Radar
        if (gp.battleM != null && gp.battleM.justCaughtThisBattle) {
            this.isUnknown = false; // Vừa bắt thì chắc chắn là Seen rồi
        } else {
            this.isUnknown = !gp.player.party.pokedexSeen[pkm.base.id];
        }
    }

    public void update() {
        if (isFinished) return;
        gp.mouseClaimedThisFrame = true;

        if (gp.keyH.cPressed || gp.keyH.xPressed) {
            gp.keyH.cPressed = false; gp.keyH.xPressed = false;
            isFinished = true; return;
        }

//        Point mouse = gp.getMousePosition();
        int mx = GameUtils.getMouseX();
        int my = GameUtils.getMouseY();

        if (mx < 0 || mx > gp.uiWidth || my < 0 || my > gp.uiHeight) {
            isDragging = false; return;
        }

        if (isDragging) {
            if (!gp.mouseH.mousePressed) isDragging = false;
            else {
                x = mx - dragOffsetX;
                y = my - dragOffsetY;
                x = GameUtils.clamp(x, 0, gp.uiWidth - width);
                y = GameUtils.clamp(y, 0, gp.uiHeight - height);
            }
            return;
        }

        Rectangle windowRect = new Rectangle(x, y, width, height);
        if (windowRect.contains(mx, my)) {
            BufferedImage closeImg = gp.uiAssets.atlas.get("close_caught");
            if (closeImg != null) {
                Rectangle closeBtnRect = new Rectangle(x + width - 35, y + 12, closeImg.getWidth()*2, closeImg.getHeight()*2);
                if (closeBtnRect.contains(mx, my) && gp.mouseH.mousePressed) {
                    gp.mouseH.mousePressed = false; isFinished = true; return;
                }
            }
            if (new Rectangle(x, y, width, 45).contains(mx, my) && gp.mouseH.mousePressed) {
                isDragging = true; dragOffsetX = mx - x; dragOffsetY = my - y;
            }
        }
    }

    public void draw(Graphics2D g2) {
        if (isFinished || pkm == null) return;

//        Point mouse = gp.getMousePosition();
        int mx = GameUtils.getMouseX();
        int my = GameUtils.getMouseY();
        tooltipText = null;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(GameUtils.getColor(0, 0, 0, 180));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        g2.setColor(GameUtils.getColor(30, 35, 45, 250));
        g2.fillRoundRect(x, y, width, height, 20, 20);
        g2.setColor(GameUtils.getColor(20, 25, 30, 255));
        g2.fillRoundRect(x, y, width, 45, 20, 20);
        g2.fillRect(x, y + 25, width, 20);

        g2.setColor(GameUtils.getColor(100, 200, 255, 150));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x, y, width, height, 20, 20);
        g2.drawLine(x, y + 45, x + width, y + 45);

        BufferedImage closeImg = gp.uiAssets.atlas.get("close_caught");
        if (closeImg != null) {
            GameUtils.importImage(closeImg);
            int btnX = x + width - 35;
            int btnY = y + 12;
            int btnDrawW = GameUtils.upScaleWidth(2);
            int btnDrawH = GameUtils.upScaleHeight(2);

            g2.drawImage(closeImg, btnX, btnY, btnDrawW, btnDrawH, gp);

            // Kiểm tra chuột có chỉ vào nút Close không
            Rectangle closeRect = new Rectangle(btnX, btnY, btnDrawW, btnDrawH);
            if (closeRect.contains(mx, my)) {
                tooltipText = "Close"; // Gán text để lát nữa vẽ
            }
        }

        g2.setColor(Color.WHITE);
        g2.setFont(gp.uiAssets.getFont("Noto-Bold", 18f).deriveFont(Font.ITALIC));

        // [CẬP NHẬT] Đổi tiêu đề thành ??? nếu chưa seen
        String titleText = isUnknown ? "???" : pkm.base.name;
        int textW = g2.getFontMetrics().stringWidth(titleText);
        g2.drawString(titleText, x + (width - textW) / 2, y + 32);

        if(gp.battleM != null && gp.battleM.justCaughtThisBattle){
            int spaceX = x + (width - textW) / 2;
            int spaceY = y + 12;
            String genderStr = pkm.gender == 0 ? "i_gen_lg_male" : (pkm.gender == 1 ? "i_gen_lg_female" : null);
            if (genderStr != null) {
                BufferedImage genImg = gp.uiAssets.atlas.get(genderStr);
                if (genImg != null) {
                    GameUtils.importImage(genImg);
                    int genImgW = GameUtils.getOriginWidth();
                    int genImgH = GameUtils.getOriginHeight();
                    g2.drawImage(genImg, spaceX + textW + 10, spaceY, genImgW + genImgW/2, genImgH + genImgH/2, gp);
                }
            }
        }

        int leftColX = x + 40;
        int leftCenterX = leftColX + 100;

        g2.setColor(GameUtils.getColor(0, 0, 0, 80));
        g2.fillOval(leftCenterX - 80, y + 240, 160, 35);

        int circleSize = 190;
        int circleY = y + 90;

        Image pkmImg = getPokemonSprite();
        if (pkmImg != null) {
            int imgW = pkmImg.getWidth(null);
            int imgH = pkmImg.getHeight(null);
            int circleCenterY = circleY + (circleSize / 2);

            // [CẬP NHẬT] Nếu chưa seen, vẽ bóng đen
            if (isUnknown) {
                BufferedImage shadowImg = createSilhouette(pkmImg, imgW, imgH);
                g2.drawImage(shadowImg, leftCenterX - (imgW / 2) + 5, circleCenterY - (imgH / 2), null);
            } else {
                g2.drawImage(pkmImg, leftCenterX - (imgW / 2) + 5, circleCenterY - (imgH / 2), imgW, imgH, null);
            }
        }

        int infoY = y + 310;
        drawInfoRow(g2, "No.", String.format("%03d", pkm.base.id), leftColX, infoY);

        infoY += 35;
        drawInfoRow(g2, "Name", isUnknown ? "???" : pkm.base.name, leftColX, infoY);

        infoY += 35;
        drawInfoRow(g2, "Weight", isUnknown ? "???" : GameUtils.parseFloatToString(pkm.base.weight) + " (kg)", leftColX, infoY);

        infoY += 35;
        drawInfoRow(g2, "Height", isUnknown ? "???" : GameUtils.parseFloatToString(pkm.base.height) + " (m)", leftColX, infoY);

        infoY += 35;
        g2.setColor(Color.WHITE);
        g2.setFont(gp.uiAssets.getFont("DejaVu", 15f).deriveFont(Font.BOLD));
        g2.drawString("Type", leftColX, infoY);

        // [CẬP NHẬT] Ẩn Type nếu chưa seen
        if (isUnknown) {
            g2.setColor(GameUtils.getColor(150, 150, 150));
            g2.setFont(gp.uiAssets.getFont("DejaVu", 15f).deriveFont(Font.PLAIN));
            g2.drawString("???", leftColX + 70, infoY);
        } else {
            drawTypeIcons(g2, leftColX + 70, infoY - 12);
        }

        int rightColX = x + 310;
        int rightColW = width - 340;

        drawSectionTitle(g2, "Pokemon Description", rightColX, y + 75);
        g2.setColor(new Color(220, 230, 240));
        g2.setFont(gp.uiAssets.getFont("DejaVu", 12f).deriveFont(Font.ITALIC));

        // [CẬP NHẬT] Đổi lore nếu chưa seen
        String lore = isUnknown ? "Data unknown. Encounter or catch this Pokemon to register its details." : pkm.base.description;
        if (cachedPokedexLore == null) cachedPokedexLore = GameUtils.wrapText(g2, lore, rightColW);

        int loreY = y + 100;
        for (String line : cachedPokedexLore) {
            g2.drawString(line, rightColX, loreY); loreY += 18;
        }

        if(gp.battleM != null && gp.battleM.justCaughtThisBattle && !isUnknown) {
            int abilityY = loreY + 15;
            drawSectionTitle(g2, "Ability", rightColX, abilityY);
            g2.setColor(new Color(255, 215, 0));
            g2.setFont(gp.uiAssets.getFont("Noto-Bold", 14f));
            g2.drawString(pkm.ability.name, rightColX, abilityY + 25);

            g2.setColor(new Color(220, 230, 240));
            g2.setFont(gp.uiAssets.getFont("DejaVu", 12f).deriveFont(Font.ITALIC));
            if (cachedAbilityDesc == null)
                cachedAbilityDesc = GameUtils.wrapText(g2, pkm.ability.description, rightColW);
            int descY = abilityY + 45;
            for (String line : cachedAbilityDesc) {
                g2.drawString(line, rightColX, descY);
                descY += 18;
            }
        }
        else {
            // [CẬP NHẬT MỚI]: Bảng Encounter Radar
            int abilityY = loreY + 15;
            drawSectionTitle(g2, "Possible Abilities", rightColX, abilityY);

            // Nếu chưa bắt được/chưa seen -> Che giấu toàn bộ
            if (isUnknown) {
                g2.setColor(GameUtils.getColor(150, 150, 150));
                g2.setFont(gp.uiAssets.getFont("DejaVu", 12f).deriveFont(Font.ITALIC));
                g2.drawString("???", rightColX, abilityY + 25);
            }
            else {
                // Đã seen -> Hiển thị danh sách Ability có thể có từ ID
                g2.setColor(new Color(255, 215, 0));
                g2.setFont(gp.uiAssets.getFont("Noto-Bold", 13f));
                int drawY = abilityY + 25;

                // ========================================================
                // [CẬP NHẬT]: Load Ability từ ID. Bỏ qua nếu ID = -1
                // Sửa lại đoạn AbilityManager.getAbility(...) cho khớp với code của sếp!
                // ========================================================

                // Ability 1
                if (pkm.base.ability1Id != -1) {
                    String ab1Name = AbilityManager.getAbilityById(pkm.base.ability1Id).name;
                    g2.drawString("• " + ab1Name, rightColX, drawY);
                    drawY += 18;
                }

                // Ability 2
                if (pkm.base.ability2Id != -1) {
                    String ab2Name = AbilityManager.getAbilityById(pkm.base.ability2Id).name;
                    g2.drawString("• " + ab2Name, rightColX, drawY);
                    drawY += 18;
                }

                // Hidden Ability (HA)
                if (pkm.base.hiddenAbilityId != -1) {
                    String haName = AbilityManager.getAbilityById(pkm.base.hiddenAbilityId).name;
                    g2.setColor(new Color(255, 100, 100)); // Đổi màu đỏ nhạt báo hiệu Đặc tính Ẩn
                    g2.drawString("• " + haName + " (HA)", rightColX, drawY);
                }
            }
        }

        drawRadarChart(g2, rightColX + 90, y + 360);

        int gridX = rightColX + 225;
        int gridY = y + 270;

        gridY = drawWeaknesses(g2, gridX, gridY);
        gridY = drawStrengths(g2, gridX, gridY);
        drawImmunities(g2, gridX, gridY);

        g2.setFont(gp.uiAssets.getFont("DejaVu", 12f).deriveFont(Font.ITALIC));
        g2.setColor(GameUtils.getColor(150, 160, 170));
        String footer = "Press C or X to close...";
        g2.drawString(footer, x + (width - g2.getFontMetrics().stringWidth(footer))/2, y + height - 15);

        if (tooltipText != null) {
            TooltipUI.drawIconTooltip(g2, gp, tooltipText, mx, my);
        }
    }

    private void drawInfoRow(Graphics2D g2, String label, String value, int dx, int dy) {
        g2.setColor(Color.WHITE);
        g2.setFont(gp.uiAssets.getFont("DejaVu", 15f).deriveFont(Font.BOLD));
        g2.drawString(label, dx, dy);

        g2.setFont(gp.uiAssets.getFont("DejaVu", 15f).deriveFont(Font.PLAIN));
        g2.drawString(value, dx + 70, dy);
    }

    private void drawSectionTitle(Graphics2D g2, String title, int dx, int dy) {
        g2.setColor(new Color(100, 180, 255));
        g2.setFont(gp.uiAssets.getFont("DejaVu", 14f).deriveFont(Font.PLAIN));
        g2.drawString(title, dx, dy);
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(dx, dy + 6, dx + g2.getFontMetrics().stringWidth(title), dy + 6);
    }

    private void drawTypeIcons(Graphics2D g2, int dx, int dy) {
        PokemonType[] types = {pkm.base.type1, pkm.base.type2};
        int curX = dx;
        for (PokemonType t : types) {
            if (t != null && t != PokemonType.NONE) {
                BufferedImage img = gp.uiAssets.atlas.get("t_" + t.name().toLowerCase());
                if (img != null) {
                    g2.drawImage(img, curX, dy, img.getWidth(), img.getHeight(), null);
                    curX += 65;
                }
            }
        }
    }

    private void drawRadarChart(Graphics2D g2, int cx, int cy) {
        int maxR = 80;
        double[] angles = {-Math.PI/2, -Math.PI/6, Math.PI/6, Math.PI/2, 5*Math.PI/6, -5*Math.PI/6};
        String[] labels = {"HP", "ATK", "DEF", "SPE", "SPD", "SPA"};

        // [CẬP NHẬT] Nếu chưa seen, cho các chỉ số Base = 0
        int[] baseStats;
        if (isUnknown) {
            baseStats = new int[]{0, 0, 0, 0, 0, 0};
        } else {
            baseStats = new int[]{pkm.base.baseHP, pkm.base.baseAtk, pkm.base.baseDef, pkm.base.baseSpd, pkm.base.baseSpDef, pkm.base.baseSpAtk};
        }

        g2.setStroke(new BasicStroke(1f));
        g2.setColor(GameUtils.getColor(255, 255, 255, 40));
        for (int i=1; i<=3; i++) {
            Polygon p = new Polygon();
            for (int j=0; j<6; j++) {
                double r = maxR * (i/3.0);
                p.addPoint((int)(cx + r*Math.cos(angles[j])), (int)(cy + r*Math.sin(angles[j])));
            }
            g2.drawPolygon(p);
        }

        for (int i = 0; i < 6; i++) {
            g2.drawLine(cx, cy, (int) (cx + maxR * Math.cos(angles[i])), (int) (cy + maxR * Math.sin(angles[i])));
            g2.setFont(gp.uiAssets.getFont("DejaVu", 10f));
            g2.setColor(Color.WHITE);
            int lx = (int) (cx + (maxR + 14) * Math.cos(angles[i])) - 8;
            int ly = (int) (cy + (maxR + 12) * Math.sin(angles[i])) + 4;

            if (i == 1 || i == 2) lx += 2;
            if (i == 4 || i == 5) lx -= 2;
            if (i == 0) { lx += 2; ly -= 2; }
            if (i == 3) { lx += 2; ly += 2; }
            g2.drawString(labels[i], lx, ly);
        }

        Polygon statP = new Polygon();
        double scaleFactor = 1.6;

        for (int i=0; i<6; i++) {
            double r = maxR * (Math.min(baseStats[i], 130) / 130.0) * scaleFactor;
            if (r > maxR) {
                r = maxR;
            }
            statP.addPoint((int)(cx + r*Math.cos(angles[i])), (int)(cy + r*Math.sin(angles[i])));
        }

        g2.setColor(GameUtils.getColor(50, 255, 200, 150));
        g2.fillPolygon(statP);
        g2.setColor(new Color(50, 255, 200));
        g2.drawPolygon(statP);
    }

    private int drawWeaknesses(Graphics2D g2, int dx, int dy) {
        drawSectionTitle(g2, "Weakness", dx, dy);

        // [CẬP NHẬT] Ẩn nếu chưa seen
        if (isUnknown) {
            g2.setColor(GameUtils.getColor(150, 150, 150));
            g2.setFont(gp.uiAssets.getFont("DejaVu", 11f));
            g2.drawString("???", dx + 5, dy + 35);
            return dy + 35 + 28;
        }

        int iconCol = 0, iconRow = 0;
        int gapX = 68;
        int gapY = 28;

        for (PokemonType type : PokemonType.values()) {
            if (type == PokemonType.NONE) continue;
            double mult = TypeChart.getMultiplier(type, pkm.base.type1) * TypeChart.getMultiplier(type, pkm.base.type2);
            if (mult > 1.0) {
                BufferedImage img = gp.uiAssets.atlas.get("t_" + type.name().toLowerCase());
                if (img != null) {
                    int drawX = dx + (iconCol * gapX), drawY = dy + 20 + (iconRow * gapY);
                    g2.drawImage(img, drawX, drawY, img.getWidth(), img.getHeight(), null);
                    if (mult >= 4.0) {
                        g2.setColor(Color.RED); g2.setFont(new Font("Arial", Font.BOLD, 10));
                        g2.drawString("x4", drawX + 53, drawY + 10);
                    } else if (mult >= 2.0) {
                        g2.setColor(Color.YELLOW); g2.setFont(new Font("Arial", Font.BOLD, 10));
                        g2.drawString("x2", drawX + 53, drawY + 10);
                    }
                    if (++iconCol >= 3) { iconCol = 0; iconRow++; }
                }
            }
        }
        int rows = iconRow + (iconCol > 0 ? 1 : 0);
        return dy + 35 + (rows * gapY);
    }

    private int drawStrengths(Graphics2D g2, int dx, int dy) {
        drawSectionTitle(g2, "Strength", dx, dy);

        // [CẬP NHẬT] Ẩn nếu chưa seen
        if (isUnknown) {
            g2.setColor(GameUtils.getColor(150, 150, 150));
            g2.setFont(gp.uiAssets.getFont("DejaVu", 11f));
            g2.drawString("???", dx + 5, dy + 35);
            return dy + 35 + 28;
        }

        int iconCol = 0, iconRow = 0;
        int gapX = 68;
        int gapY = 28;

        for (PokemonType type : PokemonType.values()) {
            if (type == PokemonType.NONE) continue;

            double dmg1 = (pkm.base.type1 != null && pkm.base.type1 != PokemonType.NONE) ? TypeChart.getMultiplier(pkm.base.type1, type) : 1.0;
            double dmg2 = (pkm.base.type2 != null && pkm.base.type2 != PokemonType.NONE) ? TypeChart.getMultiplier(pkm.base.type2, type) : 1.0;

            double maxDmg = Math.max(dmg1, dmg2);

            if (maxDmg > 1.0) {
                BufferedImage img = gp.uiAssets.atlas.get("t_" + type.name().toLowerCase());
                if (img != null) {
                    int drawX = dx + (iconCol * gapX), drawY = dy + 20 + (iconRow * gapY);
                    g2.drawImage(img, drawX, drawY, img.getWidth(), img.getHeight(), null);

                    if (++iconCol >= 3) { iconCol = 0; iconRow++; }
                }
            }
        }
        int rows = iconRow + (iconCol > 0 ? 1 : 0);
        return dy + 35 + (rows * gapY);
    }

    private void drawImmunities(Graphics2D g2, int dx, int dy) {
        drawSectionTitle(g2, "Immune", dx, dy);

        // [CẬP NHẬT] Ẩn nếu chưa seen
        if (isUnknown) {
            g2.setColor(GameUtils.getColor(150, 150, 150));
            g2.setFont(gp.uiAssets.getFont("DejaVu", 11f));
            g2.drawString("???", dx + 5, dy + 35);
            return; // Đáy cùng rồi, không cần return Y
        }

        int iconCol = 0, iconRow = 0;
        int gapX = 68;
        int gapY = 28;
        boolean hasImmunity = false;

        for (PokemonType type : PokemonType.values()) {
            if (type == PokemonType.NONE) continue;
            double mult = TypeChart.getMultiplier(type, pkm.base.type1) * TypeChart.getMultiplier(type, pkm.base.type2);

            if (mult == 0.0) {
                hasImmunity = true;
                BufferedImage img = gp.uiAssets.atlas.get("t_" + type.name().toLowerCase());
                if (img != null) {
                    int drawX = dx + (iconCol * gapX), drawY = dy + 20 + (iconRow * gapY);
                    g2.drawImage(img, drawX, drawY, img.getWidth(), img.getHeight(), null);
                    if (++iconCol >= 3) { iconCol = 0; iconRow++; }
                }
            }
        }
        if (!hasImmunity) {
            g2.setColor(GameUtils.getColor(150, 150, 150));
            g2.setFont(gp.uiAssets.getFont("DejaVu", 11f));
            g2.drawString("None", dx + 5, dy + 35);
        }
    }

    private Image getPokemonSprite() {
        SpriteAnim anim = pkm.isShiny ? gp.spriteM.animEnemyShiny.get(pkm.base.id) : gp.spriteM.animEnemyNormal.get(pkm.base.id);
        if (anim != null) { anim.update(); return anim.getCurrentFrame(); }
        return pkm.isShiny ? gp.spriteM.gifEnemyShiny.get(pkm.base.id) : gp.spriteM.gifEnemyNormal.get(pkm.base.id);
    }

    // [THÊM MỚI] Hàm biến ảnh màu thành bóng đen (Silhouette)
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