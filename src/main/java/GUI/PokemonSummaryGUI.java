package GUI;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

import main.GamePanel;
import Pokemon.Pokemon;
import Pokemon.SpriteAnim;
import Pokemon.Move;
import Pokemon.PokemonType;
import Pokemon.TypeChart;
import Pokemon.MoveRegistry;
import utils.GameUtils;

public class PokemonSummaryGUI {
    // =========================================================
    // 1. THÀNH PHẦN HỆ THỐNG & DỮ LIỆU (CORE & DATA)
    // =========================================================
    GamePanel gp;
    UIAssets uiAssets;
    public int partyIndex; // ID vị trí của Pokemon trong Party (từ 0 đến 5)

    // =========================================================
    // 2. KÍCH THƯỚC, TỌA ĐỘ & GIAO DIỆN (LAYOUT & VISUALS)
    // =========================================================
    public int x, y;
    public int width, height;
    public boolean isVisible = false;
    public Font battleFont;
    // 1. Thêm một biến cục bộ để lưu trữ tạm các dòng text đã được chẻ sẵn
    private List<String> cachedAbilityDesc = null;
    private List<String> cachedPokedexLore = null;
    private List<Integer> cachedLearnsetLevels = null; // Dành cho trang Move
    private int lastWindowWidth = -1; // Để check xem bảng có bị đổi kích thước không

    // Tái sử dụng Font in đậm (deriveFont cực kỳ tốn CPU)
    private Font cachedBold12 = null;
    private Font cachedBold11 = null;
    private Font cachedBold10 = null;
    private Font cachedBold9 = null;
    private String tooltipText = null;

    private static final DecimalFormat THOUSAND_FORMATTER = new DecimalFormat("#,###");

    // =========================================================
    // 3. QUẢN LÝ CHUYỂN TRANG (TABS NAVIGATION)
    // Quy ước: 0: summary | 1: stat | 2: ev | 3: iv | 4: move | 5: info
    // =========================================================
    public int currentTabIndex = 0;
    public final String[] tabNames = {"summary", "stat", "ev", "iv", "move", "info"};

    // =========================================================
    // 4. TƯƠNG TÁC KÉO THẢ CỬA SỔ (DRAGGING WINDOW LOGIC)
    // Dùng để nắm đầu cái bảng lôi đi chỗ khác trên màn hình
    // =========================================================
    private boolean isDragging = false;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    // =========================================================
    // 5. TƯƠNG TÁC CUỘN NỘI DUNG (SCROLLING CONTENT LOGIC)
    // Dùng để cuộn văn bản, danh sách hệ khắc chế ở bên trong bảng
    // =========================================================
    private float weaknessScrollY = 0;
    private float infoScrollY = 0;
    private float moveScrollY = 0;

    private boolean isDraggingWeakness = false;
    private boolean isDraggingScroll = false;
    private int lastMouseY;

    // =========================================================
    // 6. BIẾN HIỆU ỨNG LẬT ẢNH POKEMON (3D FLIP ANIMATION)
    // =========================================================
    public boolean showBackSprite = false;   // Cờ xác định đang xem mặt nào
    private boolean isFlippingOut = false;   // Trạng thái đang xẹp xuống
    private boolean isFlippingIn = false;    // Trạng thái đang nở ra
    private int flipScale = 100;             // Độ rộng (100 là max, 0 là dẹp lép)
    private final int FLIP_SPEED = 15;       // Tốc độ lật (Sếp có thể tăng giảm tùy ý)

    public PokemonSummaryGUI(GamePanel gp, UIAssets uiAssets, int partyIndex) {
        this.gp = gp;
        this.uiAssets = uiAssets;
        this.partyIndex = partyIndex;

        // Lấy kích thước bảng nền (summary_f) để làm chuẩn
        BufferedImage bg = uiAssets.atlas.get("summary_f");
        if (bg != null) {
            GameUtils.importImage(bg);
            this.width = GameUtils.getOriginWidth();
            this.height = GameUtils.getOriginHeight();
        }

        // =======================================================
        // CASCADING: Xếp chéo các cửa sổ để dễ nhìn (Offset mỗi bảng 35px)
        // =======================================================
        this.x = 80 + (partyIndex * 35);
        this.y = 50 + (partyIndex * 35);
    }

    public void update() {
        if (!isVisible) return;

        // =======================================================
        // XỬ LÝ ANIMATION LẬT ẢNH POKEMON (CHẠY ĐỘC LẬP)
        // =======================================================
        if (isFlippingOut) {
            flipScale -= FLIP_SPEED;
            if (flipScale <= 0) {
                flipScale = 0;
                showBackSprite = !showBackSprite;
                isFlippingOut = false;
                isFlippingIn = true;
            }
        } else if (isFlippingIn) {
            flipScale += FLIP_SPEED;
            if (flipScale >= 100) {
                flipScale = 100;
                isFlippingIn = false;
            }
        }

        // =======================================================
        // [THÊM MỚI CHỖ NÀY]: CUNG CẤP OXY CHO RIÊNG MẶT LƯNG CHẠY Ở TỐC ĐỘ 1X
        // =======================================================
        Pokemon currentPokemon = gp.player.party.members[partyIndex];
        if (currentPokemon != null) {
            // Chú ý: Ta chỉ update mặt lưng vì mặt trước đã có hệ thống UI khác lo giùm!
            if (showBackSprite) {
                SpriteAnim pkmB = currentPokemon.isShiny ? gp.spriteM.animPlayerShiny.get(currentPokemon.base.id) : gp.spriteM.animPlayerNormal.get(currentPokemon.base.id);
                if (pkmB != null) {
                    pkmB.update(); // Múa chuẩn nhịp 60FPS
                }
            }
        }

//        Point mouse = gp.getMousePosition();
        int mx = GameUtils.getMouseX();
        int my = GameUtils.getMouseY();
//        Point mouse = null;
//        if (gp.mouseH != null) {
//            mouse = new Point(gp.mouseH.mouseX, gp.mouseH.mouseY);
//        }
        // Nếu chuột văng ra ngoài cửa sổ game thì dừng kéo thả
        if (mx < 0 || mx > gp.uiWidth || my < 0 || my > gp.uiHeight) {
            isDragging = false;
            return;
        }

        Rectangle windowRect = new Rectangle(x, y, width, height);

        // =======================================================
        // ƯU TIÊN SỐ 1: NẾU ĐANG KÉO THẢ THÌ CHIẾM CHUỘT LUÔN TỚI KHI NHẢ RA
        // =======================================================
        if (isDragging) {
            gp.mouseClaimedThisFrame = true; // Khóa chuột, cấm các bảng khác tương tác

            if (!gp.mouseH.mousePressed) {
                isDragging = false; // Nhả chuột ra thì ngưng kéo
            }
            else {
                // Di chuyển bảng theo chuột
                int newX = mx - dragOffsetX;
                int newY = my - dragOffsetY;

                // Chặn không cho bay ra ngoài viền màn hình
                if (newX < 0) newX = 0;
                else if (newX + width > gp.uiWidth) newX = gp.uiWidth - width;

                if (newY < 0) newY = 0;
                else if (newY + height > gp.uiHeight) newY = gp.uiHeight - height;

                x = newX;
                y = newY;
            }
            return; // Đang kéo thì không bấm nút Tab hay Close được
        }

        // =======================================================
        // ƯU TIÊN SỐ 2: CHỐNG CLICK XUYÊN (Z-FIGHTING)
        // Nếu chuột đã bị bảng nằm trên ăn mất thì bảng này NGHỈ!
        // =======================================================
        if (gp.mouseClaimedThisFrame) return;

        // Nếu chuột đang trỏ vào bảng này (và chưa bị bảng trên cướp)
        if (windowRect.contains(mx, my)) {

            // Lập tức đánh dấu: "Bảng này đã cướp chuột, mấy bảng dưới đừng check nữa!"
            gp.mouseClaimedThisFrame = true;

            // 1. Z-INDEX FOCUS: Bấm vào đâu trên bảng cũng sẽ lôi nó lên trên cùng
            if (gp.mouseH.mousePressed) {
                gp.guiToBringToFront = this;
            }

            // 2. NÚT CLOSE
            BufferedImage closeImg = uiAssets.atlas.get("close_summary");
            if (closeImg != null) {
                GameUtils.importImage(closeImg);
                int w = GameUtils.getOriginWidth();
                int h = GameUtils.getOriginHeight();
                int closeBtnX = x + width - 20;
                int closeBtnY = y + 12;

                Rectangle closeBtnRect = new Rectangle(closeBtnX, closeBtnY, w, h);
                if (closeBtnRect.contains(mx, my) && gp.mouseH.mousePressed) {
                    resetState();
                    return;
                }
            }

            // 3. NÚT CHUYỂN TAB
            int xOrigin = x + 10;
            int yOrigin = y + 8;
            int space = 25;
            for (int i = 0; i < tabNames.length; i++) {
                int tabX = xOrigin + space * i;
                int tabY = yOrigin;
                BufferedImage imgNormal = uiAssets.atlas.get(tabNames[i] + "_n");

                if (imgNormal != null) {
                    GameUtils.importImage(imgNormal);
                    int w = GameUtils.getOriginWidth();
                    int h = GameUtils.getOriginHeight();
                    Rectangle tabRect = new Rectangle(tabX, tabY, w, h);
                    if (tabRect.contains(mx, my) && gp.mouseH.mousePressed) {
                        currentTabIndex = i;
                        gp.mouseH.mousePressed = false;
                        return;
                    }
                }
            }

            // 4. BẮT ĐẦU KÉO THẢ (Chỉ check khi bấm chuột vào thanh tiêu đề 30px trên cùng)
            Rectangle dragArea = new Rectangle(x, y, width, 30);
            if (dragArea.contains(mx, my) && gp.mouseH.mousePressed) {
                isDragging = true;
                dragOffsetX = mx - x;
                dragOffsetY = my - y;
            }

            // =======================================================
            // 5. CLICK VÀO KHU VỰC SPRITE POKEMON ĐỂ LẬT MẶT
            // (Đã tách độc lập, tạo một hitbox vô hình ở góc phải bảng)
            // =======================================================
            if (!isFlippingOut && !isFlippingIn) {
                // Tạo một vùng click rộng 180x180 ở bên phải bảng Summary
                int hitW = 180;
                int hitH = 180;
                int hitX = x + width - hitW - 10;
                int hitY = y + height - hitH - 40;

                Rectangle spriteRect = new Rectangle(hitX, hitY, hitW, hitH);

                if (spriteRect.contains(mx, my) && gp.mouseH.mousePressed) {
                    isFlippingOut = true; // Kích hoạt nổ máy lật ảnh
                    gp.mouseH.mousePressed = false; // Ngốn luôn cú click
                    return;
                }
            }
        }

        // Trong hàm update() - Xử lý Scroll cho cả trang Move và Info
        if (isVisible && (currentTabIndex == 4 || currentTabIndex == 5)) {
            Point m = gp.getMousePosition();
            if (m != null) {
                Rectangle fullScrollArea;

                if (currentTabIndex == 4) {
                    // TAB 4 (MOVE): Vùng scroll là cái bảng Lồi ra bên phải
                    fullScrollArea = new Rectangle(x + width, y + 40, 210, height - 50);
                } else {
                    // TAB 5 (INFO): Vùng scroll nằm ở BÊN TRÁI bảng Summary
                    fullScrollArea = new Rectangle(x, y + 30, width / 2 + 20, height - 30);
                }

                if (gp.mouseH.mousePressed) {
                    if (fullScrollArea.contains(m) && !isDraggingScroll) {
                        isDraggingScroll = true;
                        lastMouseY = m.y;
                    }
                    if (isDraggingScroll) {
                        int deltaY = m.y - lastMouseY;

                        // Đang ở Tab nào thì cuộn số của Tab đó
                        if (currentTabIndex == 4) moveScrollY += deltaY;
                        else infoScrollY += deltaY;

                        lastMouseY = m.y;
                        gp.mouseClaimedThisFrame = true;
                    }
                } else {
                    isDraggingScroll = false;
                }
            }
        }
    }

    public void draw(Graphics2D g2, Pokemon currentPokemon) {
        if (!isVisible) return;

//        Point mouse = gp.getMousePosition();
        int mx = GameUtils.getMouseX();
        int my = GameUtils.getMouseY();

        // 1. Vẽ nền bảng
        BufferedImage bg = uiAssets.atlas.get("summary_f");
        if (bg != null) {
            g2.drawImage(bg, x, y, gp);
        }

        // 2. Vẽ các Tab (summary, info, stat...) ở cạnh trên
        int xOrigin = x + 10;
        int yOrigin = y + 8;
        int space = 25;

        String hoveredTabName = null;
        Rectangle hoveredTabRect = null;
        String hoveredIconTooltip = null;

        for (int i = 0; i < tabNames.length; i++) {
            int tabX = xOrigin + space * i;
            int tabY = yOrigin;

            BufferedImage imgNormal = uiAssets.atlas.get(tabNames[i] + "_n");
            BufferedImage imgHover = uiAssets.atlas.get(tabNames[i] + "_h");

            if (imgNormal != null && imgHover != null) {
                GameUtils.importImage(imgNormal);
                int w = GameUtils.getOriginWidth();
                int h = GameUtils.getOriginHeight();
                Rectangle tabRect = new Rectangle(tabX, tabY, w, h);

                // [SỬA Ở ĐÂY]: Nếu là Tab ĐANG ĐƯỢC CHỌN (i == currentTabIndex) HOẶC chuột đang chỉ vào
                // thì vẽ ảnh Sáng (_h). Ngược lại vẽ ảnh Tối (_n).
                // Dùng biến 'mouse' vừa lấy ở trên để check chứa tọa độ
                if (i == currentTabIndex || (tabRect.contains(mx, my))) {
                    g2.drawImage(imgHover, tabX, tabY, gp);

                    // [THÊM MỚI] Bắt lấy tên và khung của Tab đang hover
                    if (tabRect.contains(mx, my)) {
                        hoveredTabName = tabNames[i];
                        hoveredTabRect = tabRect;
                    }
                } else {
                    g2.drawImage(imgNormal, tabX, tabY, gp);
                }
            }
        }

        // CLOSE BUTTON
        BufferedImage closeImg = uiAssets.atlas.get("close_summary");
        if (closeImg != null) {
            int closeBtnX = x + width - 20;
            int closeBtnY = y + 12;
            g2.drawImage(closeImg, closeBtnX, closeBtnY, gp);

            Rectangle closeRect = new Rectangle(closeBtnX, closeBtnY, closeImg.getWidth(), closeImg.getHeight());
            if (closeRect.contains(mx, my)) {
                hoveredIconTooltip = "Close"; // Gán chữ, lát nữa xuống đáy hàm mới vẽ!
            }
        }

        // Nếu không có Pokemon truyền vào thì dừng
        if (currentPokemon == null) return;

        // BỘ THẦN CHÚ KHỬ RĂNG CƯA
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_GASP);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);

        g2.setColor(Color.WHITE);

        // =======================================================
        // NHỮNG THÔNG TIN HIỂN THỊ CHUNG CHO MỌI TRANG (Tên, Level, Ảnh PKM)
        // (Sếp có thể bưng nó vào hàm riêng nếu trang Move/Info không cần hiển thị cái này)
        // =======================================================
        // POKEBALL
        Rectangle ball = gp.battleM.uiDebugger.uiElements[27];
        int bgWidth = bg != null ? bg.getWidth() : width;
        if(ball != null){
            Image ballImg = gp.battleM.assets.catchPokeballs[0][0];
            GameUtils.importImage(ballImg);
            int bWidth = GameUtils.getOriginWidth();
            int bHeight = GameUtils.getOriginHeight();

            g2.drawImage(ballImg,  x + bgWidth / 2 + 25, y + 31, bWidth/2, bHeight/2, gp);
        }

        // POKEMON NAME
        g2.setFont(uiAssets.getFont("DejaVu", 12f));
        String pkmName = capitalizeString(currentPokemon.base.name);
        g2.drawString(pkmName, x + bgWidth / 2 + 50, y + 48);

        // POKEMON GENDER
        String gender = currentPokemon.gender == 0 ? "i_gen_lg_male" : "i_gen_lg_female";
        BufferedImage genImg = uiAssets.atlas.get(gender);
        if (genImg != null) {
            g2.drawImage(genImg, x + width - 70, y + 34, gp);
        }

        // ==========================================
        // VẼ POKEMON TYPE (An toàn chống NullPointerException)
        // ==========================================
        // 1. Xử lý Type 1 (Gần như Pokemon nào cũng có)
        if (currentPokemon.base.type1 != null && !currentPokemon.base.type1.name().equals("NONE")) {
            String type1 = currentPokemon.base.type1.name().toLowerCase();
            BufferedImage imgType1 = uiAssets.atlas.get("t_" + type1);

            if (imgType1 != null) {
                g2.drawImage(imgType1, x + width / 2 + 30, y + height - 70, gp);
            }
        }
        // 2. Xử lý Type 2 (Phải check null TRƯỚC KHI gọi .name())
        if (currentPokemon.base.type2 != null && !currentPokemon.base.type2.name().equals("NONE")) {
            String type2 = currentPokemon.base.type2.name().toLowerCase();
            BufferedImage imgType2 = uiAssets.atlas.get("t_" + type2);

            if (imgType2 != null) {
                g2.drawImage(imgType2, x + width / 2 + 35 + 49, y + height - 70, gp);
            }
        }

        // =========================================================
        // VẼ CÁC ICON ĐẶC BIỆT (TỰ ĐỘNG DỒN HÀNG & BẮT HOVER TOOLTIP)
        // =========================================================
        int iconX = x + width - 30; // Trục X luôn cố định ở mép phải
        int currentIconY = y + 60;  // Tọa độ Y xuất phát
        int ySpacing = 25;          // Khoảng cách dồn hàng

        // 1. POKEMON SHINY CHECKED
        if (currentPokemon.isShiny) {
            BufferedImage shinyIco = uiAssets.atlas.get("shiny_ico");
            if (shinyIco != null) {
                GameUtils.importImage(shinyIco);
                int w = GameUtils.getOriginWidth();
                int h = GameUtils.getOriginHeight();
                Rectangle iconRect = new Rectangle(iconX, currentIconY, w, h);
                g2.drawImage(shinyIco, iconX, currentIconY, w, h, gp);

                if (iconRect.contains(mx, my)) {
                    hoveredIconTooltip = "Shiny: Thể đột biến có màu sắc cực hiếm.";
                }
                currentIconY += ySpacing;
            }
        }

        // 2. POKEMON IV31 CHECKED
        if (currentPokemon.isAnyStatWithIV31()) {
            BufferedImage iv31Ico = uiAssets.atlas.get("iv_31");
            if (iv31Ico != null) {
                GameUtils.importImage(iv31Ico);
                int w = GameUtils.getOriginWidth();
                int h = GameUtils.getOriginHeight();
                Rectangle iconRect = new Rectangle(iconX, currentIconY, w, h);
                g2.drawImage(iv31Ico, iconX, currentIconY, w, h, gp);

                if (iconRect.contains(mx, my)) {
                    hoveredIconTooltip = "Perfect IV: Có ít nhất 1 chỉ số Gen đạt mức tối đa (31).";
                }
                currentIconY += ySpacing;
            }
        }

        // 3. POKEMON HIDDEN ABILITY CHECKED
        // Lưu ý: Nếu method hasHiddenAbility() báo lỗi thì sếp đổi thành (currentPokemon.abilitySlot == 3) nhé!
        if (currentPokemon.hasHiddenAbility()) {
            BufferedImage haIco = uiAssets.atlas.get("h_a");
            if (haIco != null) {
                GameUtils.importImage(haIco);
                int w = GameUtils.getOriginWidth();
                int h = GameUtils.getOriginHeight();
                Rectangle iconRect = new Rectangle(iconX, currentIconY, w, h);
                g2.drawImage(haIco, iconX, currentIconY, w, h, gp);

                if (iconRect.contains(mx, my)) {
                    hoveredIconTooltip = "Hidden Ability: Sở hữu Đặc tính Ẩn.";
                }
                currentIconY += ySpacing;
            }
        }

        // POKEMON LEVEL
        g2.setFont(uiAssets.getFont("DejaVu", 12f));
        g2.drawString("Lv. " + String.format("%3d", currentPokemon.level) , x + width - 50, y + 48);

        // =========================================================
        // VẼ POKEMON SPRITE (ĐỘC LẬP, TỰ DO SCALE THEO ẢNH GỐC)
        // =========================================================
        Image pkmImg = null;

        // 1. LẤY ẢNH VÀ ÉP CHẠY HOẠT ẢNH (UPDATE FRAME)
        if (showBackSprite) {
            SpriteAnim pkmB = currentPokemon.isShiny ? gp.spriteM.animPlayerShiny.get(currentPokemon.base.id) : gp.spriteM.animPlayerNormal.get(currentPokemon.base.id);
            if (pkmB != null) {
                pkmImg = pkmB.getCurrentFrame();
            } else {
                pkmImg = currentPokemon.isShiny ? gp.spriteM.gifPlayerShiny.get(currentPokemon.base.id) : gp.spriteM.gifPlayerNormal.get(currentPokemon.base.id);
            }
        }
        else {
            SpriteAnim pkmF = currentPokemon.isShiny ? gp.spriteM.animEnemyShiny.get(currentPokemon.base.id) : gp.spriteM.animEnemyNormal.get(currentPokemon.base.id);
            if (pkmF != null) {
                pkmImg = pkmF.getCurrentFrame();
            } else {
                pkmImg = currentPokemon.isShiny ? gp.spriteM.gifEnemyShiny.get(currentPokemon.base.id) : gp.spriteM.gifEnemyNormal.get(currentPokemon.base.id);
            }
        }

        // 2. TÍNH TOÁN SCALE VÀ VẼ ẢNH
        if (pkmImg != null) {
            GameUtils.importImage(pkmImg);
            int imgW = GameUtils.getOriginWidth();
            int imgH = GameUtils.getOriginHeight();

            // Phải đảm bảo ảnh đã load xong mới lấy kích thước
            if (imgW > 0 && imgH > 0) {

                // --- THUẬT TOÁN SCALE TỰ DO ---
                // Sếp chỉnh hệ số này để Pokémon to/nhỏ tùy ý (VD: 2.0, 2.5, 3.0)
                double spriteScale = 1.0;

                int targetW = GameUtils.upScaleWidth(spriteScale);
                int targetH = GameUtils.upScaleHeight(spriteScale);

                // Cân chỉnh mặt lưng nhỏ hơn chút xíu để không choán màn hình
                if (showBackSprite) {
                    spriteScale = 0.85;
                    targetW = GameUtils.upScaleWidth(spriteScale);
                    targetH = GameUtils.upScaleHeight(spriteScale);
                }

                // --- TÍNH TỌA ĐỘ NEO (BOTTOM-CENTER ANCHOR) ---
                // Cố định một điểm mặt đất ở bên phải bảng Summary
                int anchorX = x + width - 110;  // Tâm X cách mép phải 100px
                int groundY = y + height - 80;  // Mặt đất cách mép đáy 65px

                // Đẩy ảnh lên trên mặt đất
                int drawY = groundY - targetH;

                // --- TÍNH TOÁN HIỆU ỨNG ÉP DẸP 3D (GIỮ NGUYÊN TÂM) ---
                int currentW = (targetW * flipScale) / 100 ;
                int currentX = anchorX - (currentW / 2);

                // Vẽ ảnh lên màn hình
                g2.drawImage(pkmImg, currentX, drawY, currentW, targetH, gp);
            }
        }

        // =======================================================
        // [THÊM MỚI] CHUYỂN HƯỚNG TRANG (ROUTING)
        // =======================================================
        switch (currentTabIndex) {
            case 0: summaryPage(g2, currentPokemon); break;
            case 1: statPage(g2, currentPokemon); break;
            case 2: evPage(g2, currentPokemon); break;
            case 3: ivPage(g2, currentPokemon); break;
            case 4: movePage(g2, currentPokemon); break;
            case 5: infoPage(g2, currentPokemon); break;
            default: break;
        }

        // =======================================================
        // [CẬP NHẬT] KIỂM TRA HOVER ĐỂ HIỂN THỊ TOOLTIP
        // Đoạn này phải nằm cuối cùng để Tooltip luôn nổi lên trên cùng
        // =======================================================
        if (mx >= 0 && mx <= gp.uiWidth && my >= 0 && my <= gp.uiHeight) {

            // [THÊM MỚI]: VẼ BONG BÓNG TOOLTIP CHO TAB
            if (hoveredTabName != null) {
                drawTabTooltip(g2, hoveredTabName, hoveredTabRect);
            }

            // [THÊM MỚI]: VẼ TOOLTIP CHO CÁC ICON NHỎ Ở GÓC PHẢI
            if (hoveredIconTooltip != null) {
                TooltipUI.drawIconTooltip(g2, gp, hoveredIconTooltip, mx, my);
            }

            // TRƯỜNG HỢP 1: Đang ở trang SUMMARY (Tab 0) -> Check Hover vào chữ Nature
            if (currentTabIndex == 0) {
                int offsetX = x + 30;
                int offsetY = y + 60;
                int spaceRow = 33;

                Rectangle natureRect = new Rectangle(offsetX, offsetY + spaceRow * 2 - 15, 200, 25);
                if (natureRect.contains(mx, my)) {
                    drawNatureTooltip(g2, currentPokemon, mx, my);
                }
            }
        }


    }

    public void summaryPage(Graphics2D g2, Pokemon currentPokemon) {
        int offsetX = x + 30;
        int offsetY = y + 60;
        int spaceRow = 33;

        BufferedImage barImg = uiAssets.atlas.get("bar");
        BufferedImage boxImg = uiAssets.atlas.get("stat_b");

        // SIGN
        g2.drawImage(uiAssets.atlas.get("circle_track_move"), offsetX - 15, offsetY - 8, gp);
        for (int i = 1; i <= 5; i++) {
            g2.drawImage(uiAssets.atlas.get("circle_track_move"), offsetX - 15, ((offsetY - 8)) + i * spaceRow, gp);
        }

        // TITLE
        g2.setFont(uiAssets.getFont("Noto-Bold", 11f));
        g2.drawString("Pokedex:", offsetX, offsetY);
        g2.drawString("Name:", offsetX, offsetY + spaceRow);
        g2.drawString("Nature:", offsetX, offsetY + spaceRow * 2);
        g2.drawString("OT:", offsetX, offsetY + spaceRow * 3);
        g2.drawString("XP:", offsetX, offsetY + spaceRow * 4);
        g2.drawString("To Next Lv.", offsetX, offsetY + spaceRow * 5);

        // BOX
        g2.drawImage(uiAssets.atlas.get("stat_b"), offsetX + 90, (offsetY - 17), gp);
        if (boxImg != null) {
            int yBox3 = offsetY - 17;
            GameUtils.importImage(boxImg);
            int boxHeight = GameUtils.getOriginHeight();
            int c = 7;
            for (int i = 1; i <= 5; i++) {
                g2.drawImage(uiAssets.atlas.get("stat_b"), offsetX + 90, yBox3 + (boxHeight + c) * i, gp);
            }
            // STAT
            g2.setFont(uiAssets.getFont("DejaVu", 11f));
            g2.drawString(formatPokedexId(currentPokemon.base.id), offsetX + 98, (offsetY + 1));
//            g2.setFont(uiAssets.getFont("Noto-Medium", 10f));
            g2.drawString(capitalizeString(currentPokemon.base.name), offsetX + 98, (yBox3 + 18) + (boxHeight + c));
            g2.drawString(currentPokemon.nature.getDisplayName(), offsetX + 98, (yBox3 + 18) + (boxHeight + c) * 2);
//            g2.setFont(uiAssets.getFont("Noto-Medium", 11f));
            g2.drawString("-", offsetX + 98, (yBox3 + 18) + (boxHeight + c) * 3);
            g2.drawString("" + currentPokemon.currentExp, offsetX + 98, (yBox3 + 18) + (boxHeight + c) * 4);
            String expToNextLv = currentPokemon.expToNextLevel == 0 ? "-" : formatThousand(currentPokemon.expToNextLevel - currentPokemon.currentExp);
            g2.drawString(expToNextLv, offsetX + 98, (yBox3 + 18) + (boxHeight + c) * 5);

            // BAR
            if (barImg != null) {
                GameUtils.importImage(barImg);
                int barWidth = GameUtils.getOriginWidth();
                int barHeight = GameUtils.getOriginHeight();
                GameUtils.importImage(boxImg);
                int boxWidth = GameUtils.getOriginWidth();

                int offsetBox = offsetX + 90;
                int widthTarget = offsetBox + boxWidth;
                int extraWidth = widthTarget - (offsetX - 15) - barWidth;
                g2.drawImage(uiAssets.atlas.get("bar"), offsetX - 15, (yBox3 + 18) + (boxHeight + c) * 5 + 16, barWidth + extraWidth, barHeight, gp);

                // =======================================================
                // OVERLAY HP: LẮP RÁP THANH HP BẰNG VÒNG LẶP (TILING)
                // =======================================================
                // 1. Tính tỷ lệ % EXP (Ép kiểu double để chia không bị ra 0)
                double hpRatio = (double) currentPokemon.currentExp / currentPokemon.expToNextLevel;
                hpRatio = Math.max(0.0, Math.min(1.0, hpRatio));

                // 2. Tự động đổi màu gạch lát (Xanh -> Vàng -> Đỏ)
                BufferedImage expBlockImg;
                expBlockImg = uiAssets.atlas.get("blue_b");

                if (expBlockImg != null && currentPokemon.currentExp > 0) {
                    GameUtils.importImage(expBlockImg);
                    int overlayHeight = GameUtils.getOriginHeight();
                    int overlayWidth = GameUtils.getOriginWidth(); // Chiều ngang 1 viên gạch (ví dụ: 5px)

                    // 3. Tính xem thanh máu lúc đầy (100%) lắp được TỐI ĐA bao nhiêu viên gạch
                    // Trừ hao 4px viền của khung bar (tùy sếp căn chỉnh)
                    int maxParts = (barWidth + extraWidth) / overlayWidth;

                    // 4. Số viên gạch THỰC TẾ cần lát dựa trên HP hiện tại
                    int partsToDraw = (int) Math.round(maxParts * hpRatio);

                    // Chốt an toàn: Còn sống (HP > 0) thì bèo nhất cũng phải lát được 1 viên gạch đỏ
                    if (partsToDraw == 0) partsToDraw = 1;

                    // 5. Bắt đầu lôi gạch ra lát (Dùng logic tọa độ của sếp, tôi chỉnh lại i=0 cho chuẩn mảng)
//                    int startX = offsetX - 14; // Tọa độ X bắt đầu lát viên đầu tiên
//                    int drawY = (yBox3 + 18) + (boxHeight + c) * 5 + 16;
//
//                    for (int i = 0; i < partsToDraw; i++) {
//                        int drawX = startX + (overlayWidth * i);
//                        g2.drawImage(expBlockImg, drawX, drawY, overlayWidth, overlayHeight, gp);
//                    }
                    int startX = offsetX - 14;
                    int drawY = (yBox3 + 18) + (boxHeight + c) * 5 + 16;
                    int totalDrawWidth = partsToDraw * overlayWidth;

                    if (totalDrawWidth > 0) {
                        // Tạo khuôn mẫu (Anchor) có kích thước bằng đúng 1 viên gạch
                        Rectangle anchor = new Rectangle(startX, drawY, overlayWidth, overlayHeight);
                        TexturePaint expPattern = new TexturePaint(expBlockImg, anchor);

                        // Đổ mực họa tiết lên toàn bộ chiều dài thanh EXP
                        g2.setPaint(expPattern);
                        g2.fillRect(startX, drawY, totalDrawWidth, overlayHeight);
                    }
                }
            }
        }
    }

    public void statPage (Graphics2D g2, Pokemon currentPokemon) {
        int offsetX = x + 30;
        int offsetY = y + 60;
        int spaceRow = 33;
        // SIGN
        g2.drawImage(uiAssets.atlas.get("circle_track_move"), offsetX - 15, offsetY - 8, gp);
        g2.drawImage(uiAssets.atlas.get("circle_track_move"), offsetX - 15, (offsetY + 1) + spaceRow, gp);
        g2.drawImage(uiAssets.atlas.get("circle_track_move"), offsetX - 15, (offsetY + 8) + spaceRow * 2, gp);
        for (int i = 1; i <= 2; i++) {
            g2.drawImage(uiAssets.atlas.get("circle_track_move"), offsetX - 15, ((offsetY + 5) + spaceRow * 2) + i * spaceRow, gp);
        }
        g2.drawImage(uiAssets.atlas.get("circle_track_move"), offsetX - 15, ((offsetY + 3) + spaceRow * 2) + 3 * spaceRow, gp);
        g2.drawImage(uiAssets.atlas.get("circle_track_move"), offsetX - 15, ((offsetY + 1) + spaceRow * 2) + 4 * spaceRow, gp);

        // BAR
        BufferedImage barImg = uiAssets.atlas.get("bar");
        BufferedImage boxImg = uiAssets.atlas.get("stat_b");
        if (barImg != null && boxImg != null) {
            GameUtils.importImage(barImg);
            int barWidth = GameUtils.getOriginWidth();
            int barHeight = GameUtils.getOriginHeight();

            GameUtils.importImage(boxImg);
            int boxWidth = GameUtils.getOriginWidth();

            int offsetBox = offsetX + 90;
            int widthTarget = offsetBox + boxWidth;
            int extraWidth = widthTarget - (offsetX - 15) - barWidth;
            g2.drawImage(uiAssets.atlas.get("bar"), offsetX - 15, (offsetY + 4) + spaceRow /3, barWidth + extraWidth, barHeight, gp);
            g2.drawImage(uiAssets.atlas.get("bar"), offsetX - 15, (offsetY + 12) + (spaceRow /3) * 4, barWidth + extraWidth, barHeight, gp);

            // =======================================================
            // OVERLAY HP: LẮP RÁP THANH HP BẰNG VÒNG LẶP (TILING)
            // =======================================================
            // 1. Tính tỷ lệ % HP (Ép kiểu double để chia không bị ra 0)
            double hpRatio = (double) currentPokemon.currentHp / currentPokemon.maxHp;
            hpRatio = Math.max(0.0, Math.min(1.0, hpRatio));

            // 2. Tự động đổi màu gạch lát (Xanh -> Vàng -> Đỏ)
            BufferedImage hpBlockImg;
            if (hpRatio <= 0.2) hpBlockImg = uiAssets.atlas.get("red_b");
            else if (hpRatio <= 0.5) hpBlockImg = uiAssets.atlas.get("gold_b");
            else hpBlockImg = uiAssets.atlas.get("green_b");

            if (hpBlockImg != null && currentPokemon.currentHp > 0) {
                GameUtils.importImage(hpBlockImg);
                int overlayHeight = GameUtils.getOriginHeight();
                int overlayWidth = GameUtils.getOriginWidth(); // Chiều ngang 1 viên gạch (ví dụ: 5px)

                // 3. Tính xem thanh máu lúc đầy (100%) lắp được TỐI ĐA bao nhiêu viên gạch
                // Trừ hao 4px viền của khung bar (tùy sếp căn chỉnh)
                int maxParts = (barWidth + extraWidth) / overlayWidth;

                // 4. Số viên gạch THỰC TẾ cần lát dựa trên HP hiện tại
                int partsToDraw = (int) Math.round(maxParts * hpRatio);

                // Chốt an toàn: Còn sống (HP > 0) thì bèo nhất cũng phải lát được 1 viên gạch đỏ
                if (partsToDraw == 0) partsToDraw = 1;

                // 5. Bắt đầu lôi gạch ra lát (Dùng logic tọa độ của sếp, tôi chỉnh lại i=0 cho chuẩn mảng)
//                int startX = offsetX - 14; // Tọa độ X bắt đầu lát viên đầu tiên
//                int drawY = (offsetY + 4) + spaceRow / 3 + 1;
//
//                for (int i = 0; i < partsToDraw; i++) {
//                    int drawX = startX + (overlayWidth * i);
//                    g2.drawImage(hpBlockImg, drawX, drawY, overlayWidth, overlayHeight, gp);
//                }
                int startX = offsetX - 14;
                int drawY = (offsetY + 4) + spaceRow / 3 + 1;
                int totalDrawWidth = partsToDraw * overlayWidth;

                if (totalDrawWidth > 0) {
                    // Tạo khuôn mẫu (Anchor) có kích thước bằng đúng 1 viên gạch
                    Rectangle anchor = new Rectangle(startX, drawY, overlayWidth, overlayHeight);
                    TexturePaint hpPattern = new TexturePaint(hpBlockImg, anchor);

                    // Đổ mực họa tiết lên toàn bộ chiều dài thanh HP
                    g2.setPaint(hpPattern);
                    g2.fillRect(startX, drawY, totalDrawWidth, overlayHeight);
                }
            }

            /// ---------
            /// HAPPINESS
            /// ---------
        }

        // TITLE
        g2.setColor(Color.WHITE);
        g2.setFont(uiAssets.getFont("DejaVu", 12f));
        g2.drawString("HP:", offsetX, offsetY);
        g2.drawString("Happiness:", offsetX, (offsetY + 9) + spaceRow);
        spaceRow += 5;
        g2.drawString("Attack:", offsetX, (offsetY + 6) + spaceRow * 2);
        g2.drawString("Defense:", offsetX, (offsetY - 1) + spaceRow * 3);
        g2.drawString("Sp. Atk:", offsetX, (offsetY - 7) + spaceRow * 4);
        g2.drawString("Sp. Def:", offsetX, (offsetY - 14) + spaceRow * 5);
        g2.drawString("Speed:", offsetX, (offsetY - 21) + spaceRow * 6);

        // BOX
        spaceRow -= 5;
        g2.drawImage(uiAssets.atlas.get("stat_b"), offsetX + 90, (offsetY - 17), gp);
        g2.drawImage(uiAssets.atlas.get("stat_b"), offsetX + 90, (offsetY - 8) + spaceRow, gp);
        g2.drawImage(uiAssets.atlas.get("stat_b"), offsetX + 90, (offsetY) + spaceRow * 2, gp);
        if (boxImg != null) {
            int yBox3 = offsetY + spaceRow * 2;
            GameUtils.importImage(boxImg);
            int boxHeight = GameUtils.getOriginHeight();
            int c = 5;
            for (int i = 1; i <= 4; i++) {
                g2.drawImage(uiAssets.atlas.get("stat_b"), offsetX + 90, yBox3 + (boxHeight + c) * i, gp);
            }

            // STAT
            // Đổ màu theo Nature (Đỏ = Tăng, Xanh ngọc = Giảm, Trắng = Bình thường)
            Color nerfColor = GameUtils.getColor(255, 120, 120);
            Color buffColor = GameUtils.getColor(22, 255, 69);

            g2.drawString(currentPokemon.currentHp + " / " + currentPokemon.maxHp, offsetX + 98, (offsetY + 1));
            g2.drawString(String.format("%3d", 0) + "%", offsetX + 98, (offsetY + 9) + spaceRow);

            g2.setColor(currentPokemon.nature.atkMult > 1 ? buffColor : currentPokemon.nature.atkMult < 1 ? nerfColor : Color.WHITE);
            g2.drawString(String.format("%3d", currentPokemon.statAtk), offsetX + 98, (offsetY + 18) + spaceRow * 2);
            g2.setColor(currentPokemon.nature.defMult > 1 ? buffColor : currentPokemon.nature.defMult < 1 ? nerfColor : Color.WHITE);
            g2.drawString(String.format("%3d", currentPokemon.statDef), offsetX + 98, (yBox3 + 18) + (boxHeight + c));
            g2.setColor(currentPokemon.nature.spAMult > 1 ? buffColor : currentPokemon.nature.spAMult < 1 ? nerfColor : Color.WHITE);
            g2.drawString(String.format("%3d", currentPokemon.statSpAtk), offsetX + 98, (yBox3 + 18) + (boxHeight + c) * 2);
            g2.setColor(currentPokemon.nature.spDMult > 1 ? buffColor : currentPokemon.nature.spDMult < 1 ? nerfColor : Color.WHITE);
            g2.drawString(String.format("%3d", currentPokemon.statSpDef), offsetX + 98, (yBox3 + 18) + (boxHeight + c) * 3);
            g2.setColor(currentPokemon.nature.spdMult > 1 ? buffColor : currentPokemon.nature.spdMult < 1 ? nerfColor : Color.WHITE);
            g2.drawString(String.format("%3d", currentPokemon.statSpd), offsetX + 98, (yBox3 + 18) + (boxHeight + c) * 4);
        }


    }

    public void evPage(Graphics2D g2, Pokemon currentPokemon) {
        int offsetX = x + 30;
        int offsetY = y + 60;
        int spaceRow = 33;

        BufferedImage boxImg = uiAssets.atlas.get("stat_b");
        if(boxImg != null) {
            GameUtils.importImage(boxImg);
        }

        // SIGN
        g2.drawImage(uiAssets.atlas.get("circle_track_move"), offsetX - 15, offsetY - 8, gp);
        for (int i = 1; i <= 6; i++) {
            g2.drawImage(uiAssets.atlas.get("circle_track_move"), offsetX - 15, ((offsetY - 8)) + i * spaceRow, gp);
        }

        // TITLE
        g2.setFont(uiAssets.getFont("DejaVu", 12f));
        g2.drawString("HP EV:", offsetX, offsetY);
        g2.drawString("Attack EV:", offsetX, offsetY + spaceRow);
        g2.drawString("Defense EV:", offsetX, offsetY + spaceRow * 2);
        g2.drawString("Sp. Atk EV:", offsetX, offsetY + spaceRow * 3);
        g2.drawString("Sp. Def EV:", offsetX, offsetY + spaceRow * 4);
        g2.drawString("Speed EV:", offsetX, offsetY + spaceRow * 5);
        g2.drawString("Total:", offsetX, offsetY + spaceRow * 6);

        // BOX
        g2.drawImage(uiAssets.atlas.get("stat_b"), offsetX + 90, (offsetY - 17), gp);
        if (boxImg != null) {
            int yBox3 = offsetY - 17;
            int boxHeight = GameUtils.getOriginHeight();
            int c = 7;
            for (int i = 1; i <= 6; i++) {
                g2.drawImage(uiAssets.atlas.get("stat_b"), offsetX + 90, yBox3 + (boxHeight + c) * i, gp);
            }
            // ==========================================
            // TRANG EV (EFFORT VALUES)
            // ==========================================
//            g2.setFont(uiAssets.getFont("Roboto-Regular", 12f));

            // 1. Gom 6 chỉ số EV vào mảng theo đúng thứ tự
            int[] evs = {
                    currentPokemon.evHP,    // Index 0
                    currentPokemon.evAtk,   // Index 1
                    currentPokemon.evDef,   // Index 2
                    currentPokemon.evSpAtk, // Index 3
                    currentPokemon.evSpDef, // Index 4
                    currentPokemon.evSpd    // Index 5
            };

            // 2. Dùng vòng lặp vẽ các chỉ số EV
            for (int i = 0; i < evs.length; i++) {
                // Tọa độ Y giống hệt bên IV
                int drawY = (i == 0) ? (offsetY + 1) : ((yBox3 + 18) + (boxHeight + c) * i);

                // [TÙY CHỌN]: Nếu sếp muốn bôi màu Vàng/Cam khi EV đạt max (252) thì dùng dòng này:
                // g2.setColor(evs[i] >= 252 ? GameUtils.getColor(255, 215, 0) : Color.WHITE);
                // Còn nếu không muốn đổi màu thì sếp mở cmt dòng g2.setColor(Color.WHITE);

                g2.drawString(String.format("%3d", evs[i]), offsetX + 98, drawY);
            }

            // 3. Vẽ dòng Total EV (Tổng giới hạn là 510)
            int totalEV = currentPokemon.getTotalEV();

            // [TÙY CHỌN]: Đổi màu khi tổng EV đã cày kịch trần 510
            // g2.setColor(totalEV >= 510 ? GameUtils.getColor(255, 215, 0) : Color.WHITE);

            // Đưa thẳng cái " / 510" vào format cho gọn
            g2.drawString(String.format("%3d / 510", totalEV), offsetX + 98, (yBox3 + 18) + (boxHeight + c) * 6);
        }
    }

    public void ivPage(Graphics2D g2, Pokemon currentPokemon) {
        int offsetX = x + 30;
        int offsetY = y + 60;
        int spaceRow = 33;

        BufferedImage boxImg = uiAssets.atlas.get("stat_b");
        if(boxImg != null) {
            GameUtils.importImage(boxImg);
        }

        // SIGN
        g2.drawImage(uiAssets.atlas.get("circle_track_move"), offsetX - 15, offsetY - 8, gp);
        for (int i = 1; i <= 6; i++) {
            g2.drawImage(uiAssets.atlas.get("circle_track_move"), offsetX - 15, ((offsetY - 8)) + i * spaceRow, gp);
        }

        // TITLE
        g2.setFont(uiAssets.getFont("DejaVu", 12f));
        g2.drawString("HP IV:", offsetX, offsetY);
        g2.drawString("Attack IV:", offsetX, offsetY + spaceRow);
        g2.drawString("Defense IV:", offsetX, offsetY + spaceRow * 2);
        g2.drawString("Sp. Atk IV:", offsetX, offsetY + spaceRow * 3);
        g2.drawString("Sp. Def IV:", offsetX, offsetY + spaceRow * 4);
        g2.drawString("Speed IV:", offsetX, offsetY + spaceRow * 5);
        g2.drawString("Total:", offsetX, offsetY + spaceRow * 6);

        // BOX
        g2.drawImage(uiAssets.atlas.get("stat_b"), offsetX + 90, (offsetY - 17), gp);
        if (boxImg != null) {
            int yBox3 = offsetY - 17;
            int boxHeight = GameUtils.getOriginHeight();
            int c = 7;
            for (int i = 1; i <= 6; i++) {
                g2.drawImage(uiAssets.atlas.get("stat_b"), offsetX + 90, yBox3 + (boxHeight + c) * i, gp);
            }
            // STAT
//            g2.setFont(uiAssets.getFont("Roboto-Regular", 12f));

            // 1. Gom tất cả 6 chỉ số IV vào một mảng theo đúng thứ tự
            int[] ivs = {
                    currentPokemon.ivHP,    // Index 0
                    currentPokemon.ivAtk,   // Index 1
                    currentPokemon.ivDef,   // Index 2
                    currentPokemon.ivSpAtk, // Index 3
                    currentPokemon.ivSpDef, // Index 4
                    currentPokemon.ivSpd    // Index 5
            };

            // 2. Dùng vòng lặp để vẽ 6 chỉ số
            for (int i = 0; i < ivs.length; i++) {
                // Nếu IV max (31) thì màu Xanh, không thì Trắng
                g2.setColor(ivs[i] == 31 ? Color.GREEN : ivs[i] == 0? Color.RED : Color.WHITE);

                // Xử lý tọa độ Y: Dòng đầu (HP, i=0) dùng offsetY, các dòng còn lại dùng yBox3 theo cấp số nhân
                int drawY = (i == 0) ? (offsetY + 1) : ((yBox3 + 18) + (boxHeight + c) * i);

                g2.drawString(String.format("%3d", ivs[i]), offsetX + 98, drawY);
            }

            // 3. Xử lý riêng dòng Total IV ở dưới cùng (Vị trí số 6)
            int totalIV = currentPokemon.getTotalIV();
            g2.setColor(totalIV == 186 ? Color.GREEN : Color.WHITE);

            // Gộp chuỗi "/ 186" thẳng vào String.format cho gọn
            g2.drawString(String.format("%3d / 186", totalIV), offsetX + 98, (yBox3 + 18) + (boxHeight + c) * 6);
        }
    }

    public void movePage(Graphics2D g2, Pokemon currentPokemon){
        int offsetX = x + 30;
        int offsetY = y + 60;
        int spaceRow = 33;

        BufferedImage boxImg = uiAssets.atlas.get("stat_b");
        BufferedImage slotImg = uiAssets.atlas.get("move_slot_outline");
        BufferedImage skillTypeImg = null;

        // =======================================================
        // 1. GIAO DIỆN BÊN TRÁI (4 CHIÊU HIỆN TẠI & ABILITY)
        // =======================================================
        // SIGN
        g2.drawImage(uiAssets.atlas.get("circle_track_move"), offsetX - 15, offsetY, gp);
        for (int i = 1; i <= 3; i++) {
            g2.drawImage(uiAssets.atlas.get("circle_track_move"), offsetX - 15, ((offsetY)) + i * (spaceRow + 13), gp);
        }
        g2.drawImage(uiAssets.atlas.get("circle_track_move"), offsetX - 15, ((offsetY)) + 4 * (spaceRow + 11), gp);

        // SLOT MOVE
        if (slotImg != null) {
            GameUtils.importImage(slotImg);
            int slotWidth = GameUtils.getOriginWidth();
            int slotHeight = GameUtils.getOriginHeight();

            GameUtils.importImage(boxImg);

            g2.drawImage(uiAssets.atlas.get("move_slot_outline"), offsetX + 26, (offsetY - 15), slotWidth, slotHeight, gp);
            int yBox3 = offsetY - 15;
            int boxHeight = GameUtils.getOriginHeight();
            int c = 20;
            for (int i = 1; i <= 3; i++) {
                g2.drawImage(uiAssets.atlas.get("move_slot_outline"), offsetX + 26, yBox3 + (boxHeight + c) * i, slotWidth, slotHeight, gp);
            }

            skillTypeImg = uiAssets.atlas.get("s_t_"+toLowerCaseString(currentPokemon.moves[0].type.name()));
            if(skillTypeImg != null){
                g2.drawImage(skillTypeImg, offsetX + slotWidth - 26, (offsetY - 13), gp);
                for (int i = 1; i <= 3; i++) {
                    if(currentPokemon.moves[i] == null) break;
                    skillTypeImg = uiAssets.atlas.get("s_t_"+toLowerCaseString(currentPokemon.moves[i].type.name()));
                    g2.drawImage(skillTypeImg, offsetX + slotWidth - 26, (offsetY - 13) + (slotHeight + 10) * i, gp);
                }
            }
        }

        // TITLE
        g2.setFont(uiAssets.getFont("DejaVu", 11f));
        for (int i = 0; i < 4; i++) {
            if(currentPokemon.moves[i] == null) break;
            g2.drawString(currentPokemon.moves[i].name, offsetX + 40, offsetY + (spaceRow+13) * i);
            g2.drawString("PP: " + currentPokemon.currentPP[i] + " / " + currentPokemon.moves[i].maxPP, offsetX + 40, (offsetY + 17) + (spaceRow+13) * i);
        }

        // ABILITY
        g2.drawString("Ability:", offsetX, (offsetY - 14) + (spaceRow * 6));
        g2.drawImage(uiAssets.atlas.get("stat_b"), offsetX + 90, (offsetY - 30) + (spaceRow * 6), gp);

        g2.setFont(uiAssets.getFont("DejaVu", 11f));
        g2.drawString(currentPokemon.ability.name, offsetX + 98, (offsetY - 12) + (spaceRow * 6));
        GameUtils.importImage(boxImg);
        int boxImgWidth = GameUtils.getOriginWidth();
        int boxImgHeight = GameUtils.getOriginHeight();
        g2.drawImage(uiAssets.atlas.get("stat_b"), offsetX - 15, (offsetY - 25) + boxImgWidth + (spaceRow * 3), boxImgWidth * 3/2 + boxImgWidth / 3, boxImgHeight * 3/2, gp);

        g2.setFont(uiAssets.getFont("Roboto-Medium", 11f));
        int maxLengthOfLine = (boxImgWidth * 3/2 + boxImgWidth / 3) - 4;
        String abilityDesc = currentPokemon.ability.description;
        int drawX = offsetX - 5;
        int drawY = (offsetY - 8) + boxImgWidth + (spaceRow * 3);

        if (cachedAbilityDesc == null) {
            cachedAbilityDesc = GameUtils.wrapText(g2, abilityDesc, maxLengthOfLine);
        }
        // Vòng lặp siêu nhẹ: Chỉ lôi mảng chữ đã chẻ ra vẽ, không tính toán gì thêm!
        for (String line : cachedAbilityDesc) {
            g2.drawString(line, drawX, drawY);
            drawY += g2.getFontMetrics().getHeight(); // Xuống dòng
        }

        // =======================================================
        // 2. XỬ LÝ HOVER TOOLTIP CHO 4 CHIÊU BÊN TRÁI
        // =======================================================
        Point mouse = gp.getMousePosition();
//        Point mouse = null;
//        if (gp.mouseH != null) {
//            mouse = new Point(gp.mouseH.mouseX, gp.mouseH.mouseY);
//        }

        Move hoveredMoveToDraw = null;

        if (slotImg != null) {
            GameUtils.importImage(slotImg);
            int slotWidth = GameUtils.getOriginWidth();
            int slotHeight = GameUtils.getOriginHeight();
            int c = 20;

            Rectangle[] moveRects = new Rectangle[4];
            moveRects[0] = new Rectangle(offsetX + 26, offsetY - 15, slotWidth, slotHeight);
            moveRects[1] = new Rectangle(offsetX + 26, (offsetY - 15) + (boxImgHeight + c) * 1, slotWidth, slotHeight);
            moveRects[2] = new Rectangle(offsetX + 26, (offsetY - 15) + (boxImgHeight + c) * 2, slotWidth, slotHeight);
            moveRects[3] = new Rectangle(offsetX + 26, (offsetY - 15) + (boxImgHeight + c) * 3, slotWidth, slotHeight);

            for (int i = 0; i < 4; i++) {
                if (currentPokemon.moves[i] != null && mouse != null && moveRects[i].contains(mouse)) {
                    hoveredMoveToDraw = currentPokemon.moves[i];
                    g2.setColor(GameUtils.getColor(255, 255, 255, 50));
                    g2.fillRoundRect(moveRects[i].x, moveRects[i].y, slotWidth, slotHeight, 10, 10);
                }
            }
        }

        // =======================================================
        // 3. BẢNG LEARNSET HIỆN Ở BÊN PHẢI NGOÀI CÙNG (SCROLLABLE)
        // =======================================================
        int panelX = x + width; // Nằm sát mép ngoài cùng bên phải của bảng chính
        int panelY = y + 40;
        int panelW = 210;
        int panelH = height - 50; // Kéo dài sát đáy

        // Vẽ nền bảng phụ
        g2.setColor(GameUtils.getColor(20, 25, 30, 220));
        g2.fillRoundRect(panelX, panelY, panelW, panelH, 15, 15);
        g2.setColor(GameUtils.getColor(100, 150, 200, 100));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(panelX, panelY, panelW, panelH, 15, 15);

        // =======================================================
        // [CẬP NHẬT] VẼ TIÊU ĐỀ "LEARNSET" CỐ ĐỊNH (FIXED HEADER)
        // =======================================================
        if (cachedBold12 == null) cachedBold12 = uiAssets.getFont("DejaVu", 12f).deriveFont(Font.BOLD);
        g2.setFont(cachedBold12);
        g2.setColor(GameUtils.getColor(255, 215, 0));
        g2.drawString("LEARNSET", panelX + 20, panelY + 25);

        // Kẻ một đường line mờ ngang bảng để ngăn cách Tiêu đề và Danh sách
        g2.setColor(GameUtils.getColor(100, 150, 200, 100));
        g2.drawLine(panelX, panelY + 35, panelX + panelW, panelY + 35);

        // Khóa vùng vẽ (Clip) TỪ ĐƯỜNG GẠCH NGANG TRỞ XUỐNG
        // Nhờ vậy khi cuộn, danh sách sẽ chui tuột xuống gầm tiêu đề mà không bị đè chữ
        Shape oldClip = g2.getClip();
        g2.setClip(panelX, panelY + 36, panelW, panelH - 36);

        // Khởi tạo tọa độ cho dòng chiêu đầu tiên (Cách đường line 10px)
        int listY = (int) (panelY + 45 + moveScrollY);
        int rowGap = 38; // Khoảng cách giữa các hộp chiêu thức

        // [THÊM MỚI]: Tạo cái khung an toàn (bằng đúng kích thước vùng cắt Clip) để truyền cho hàm vẽ
        Rectangle visibleArea = new Rectangle(panelX, panelY + 36, panelW, panelH - 36);

        // A. Quét chiêu học theo Level
        if (currentPokemon.base.learnset != null && !currentPokemon.base.learnset.isEmpty()) {
            if (cachedLearnsetLevels == null) {
                cachedLearnsetLevels = new ArrayList<>(currentPokemon.base.learnset.keySet());
                Collections.sort(cachedLearnsetLevels);
            }

            for (int lvl : cachedLearnsetLevels) {
                for (int moveId : currentPokemon.base.learnset.get(lvl)) {
                    Move m = MoveRegistry.getMove(moveId);
                    if (m != null) {
                        hoveredMoveToDraw = drawLearnsetRow(g2, "Lv." + lvl, m, panelX + 5, listY, mouse, hoveredMoveToDraw, visibleArea);
                        listY += rowGap;
                    }
                }
            }
        }

        // B. Quét chiêu TM/HM
        if (currentPokemon.base.learnableMachines != null && !currentPokemon.base.learnableMachines.isEmpty()) {
            for (int moveId : currentPokemon.base.learnableMachines) {
                Move m = MoveRegistry.getMove(moveId);
                if (m != null) {
                    hoveredMoveToDraw = drawLearnsetRow(g2, "TM", m, panelX + 5, listY, mouse, hoveredMoveToDraw, visibleArea);
                    listY += rowGap;
                }
            }
        }

        // C. Quét Egg Moves
        if (currentPokemon.base.eggMoves != null && !currentPokemon.base.eggMoves.isEmpty()) {
            for (int moveId : currentPokemon.base.eggMoves) {
                Move m = MoveRegistry.getMove(moveId);
                if (m != null) {
                    hoveredMoveToDraw = drawLearnsetRow(g2, "EGG", m, panelX + 5, listY, mouse, hoveredMoveToDraw, visibleArea);
                    listY += rowGap;
                }
            }
        }

        // =======================================================
        // [CẬP NHẬT] KHỐNG CHẾ CUỘN BẢNG THEO TỌA ĐỘ MỚI
        // =======================================================
        // Tính tổng chiều cao thực tế của tất cả các dòng chiêu thức
        int totalContentHeight = listY - (int)(panelY + 45 + moveScrollY);
        int visibleHeight = panelH - 36; // Chiều cao thực tế có thể nhìn thấy (Đã trừ cái Header)

        // Chừa lề đáy 15px để khi cuộn kịch kim không bị dính sát viền
        int maxScroll = -(totalContentHeight - visibleHeight + 15);

        if (maxScroll > 0) maxScroll = 0;
        if (moveScrollY > 0) moveScrollY = 0;
        if (moveScrollY < maxScroll) moveScrollY = maxScroll;

        g2.setClip(oldClip); // Trả lại Clip cũ

        // =======================================================
        // 4. VẼ TOOLTIP CUỐI CÙNG
        // Phải nằm dưới cùng để Tooltip luôn nổi đè lên trên mọi Layer
        // =======================================================
        if (hoveredMoveToDraw != null && mouse != null && !isDraggingScroll) {
            drawMoveTooltip(g2, hoveredMoveToDraw, mouse.x, mouse.y);
        }
    }

    public void infoPage(Graphics2D g2, Pokemon currentPokemon) {
        // --- THIẾT LẬP VÙNG CẮT (CLIPPING) ---
        Shape oldClip = g2.getClip();
        // Cho phép vẽ rộng ra một chút đến sát ranh giới với ảnh Pokemon
        g2.setClip(x + 5, y + 40, (width / 2) + 20, height - 50);

        int offsetX = x + 30;
        int leftCenterX = offsetX + 100;

        // Tọa độ Y bắt đầu, cộng thêm giá trị cuộn chuột
        int currentY = (int) (y + 40 + infoScrollY);

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // =======================================================
        // 1. KHUNG MÔ TẢ POKÉDEX (ĐƯA LÊN ĐẦU)
        // =======================================================
        int boxW = 230;
        int boxH = 95;
        int drawTextX = leftCenterX - boxW / 2 + 5;

        g2.setColor(GameUtils.getColor(0, 0, 0, 120));
        g2.fillRoundRect(drawTextX + 3, currentY + 3, boxW, boxH, 15, 15);

        GradientPaint bgPaint = new GradientPaint(drawTextX, currentY, GameUtils.getColor(40, 45, 55, 240), drawTextX, currentY + boxH, GameUtils.getColor(15, 20, 25, 240));
        g2.setPaint(bgPaint);
        g2.fillRoundRect(drawTextX, currentY, boxW, boxH, 15, 15);

        g2.setColor(GameUtils.getColor(120, 150, 180, 200));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(drawTextX, currentY, boxW, boxH, 15, 15);
        g2.setColor(GameUtils.getColor(200, 230, 255, 60));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(drawTextX + 2, currentY + 2, boxW - 4, boxH - 4, 12, 12);

        g2.setColor(GameUtils.getColor(100, 200, 255, 180));
        g2.fillOval(drawTextX + 6, currentY + 6, 4, 4);
        g2.fillOval(drawTextX + boxW - 10, currentY + 6, 4, 4);
        g2.fillOval(drawTextX + 6, currentY + boxH - 10, 4, 4);
        g2.fillOval(drawTextX + boxW - 10, currentY + boxH - 10, 4, 4);

        g2.setColor(GameUtils.getColor(240, 240, 240));
        g2.setFont(uiAssets.getFont("DejaVu", 11f));

        String lore = currentPokemon.base.description;
        if (lore == null || lore.isEmpty()) lore = "No Pokédex data available for this Pokémon.";

        if (cachedPokedexLore == null) {
            cachedPokedexLore = GameUtils.wrapText(g2, lore, boxW - 28);
        }
        int loreY = currentY + 22;
        // Quét mảng đã chẻ sẵn ra vẽ
        for (String line : cachedPokedexLore) {
            g2.drawString(line, drawTextX + 14, loreY);
            loreY += g2.getFontMetrics().getHeight(); // Xuống dòng
        }

        // Đẩy Y xuống dưới hộp mô tả, chừa một khoảng trống 25px
        currentY += boxH + 25;

        // =======================================================
        // 2. BIỂU ĐỒ NĂNG LỰC (RADAR CHART) NẰM GIỮA
        // =======================================================
        int cx = leftCenterX;
        int cy = currentY + 50; // Tâm biểu đồ cách viền trên 50px
        int maxRadius = 45;

        double[] angles = {
                -Math.PI / 2, -Math.PI / 6, Math.PI / 6,
                Math.PI / 2, 5 * Math.PI / 6, -5 * Math.PI / 6
        };
        String[] labels = {"HP", "ATK", "DEF", "SPE", "SPD", "SPA"};

        int[] baseStats = {
                currentPokemon.base.baseHP, currentPokemon.base.baseAtk,
                currentPokemon.base.baseDef, currentPokemon.base.baseSpd,
                currentPokemon.base.baseSpDef, currentPokemon.base.baseSpAtk
        };
        int MAX_STAT = 130;

        g2.setColor(GameUtils.getColor(255, 255, 255, 60));
        g2.setStroke(new BasicStroke(1f));
        for (int level = 1; level <= 3; level++) {
            Polygon web = new Polygon();
            double r = maxRadius * (level / 3.0);
            for (int i = 0; i < 6; i++) {
                web.addPoint((int) (cx + r * Math.cos(angles[i])), (int) (cy + r * Math.sin(angles[i])));
            }
            g2.drawPolygon(web);
        }

        for (int i = 0; i < 6; i++) {
            g2.drawLine(cx, cy, (int) (cx + maxRadius * Math.cos(angles[i])), (int) (cy + maxRadius * Math.sin(angles[i])));
            g2.setFont(uiAssets.getFont("DejaVu", 9f).deriveFont(Font.BOLD));
            g2.setColor(GameUtils.getColor(180, 220, 255));
            int lx = (int) (cx + (maxRadius + 14) * Math.cos(angles[i])) - 8;
            int ly = (int) (cy + (maxRadius + 12) * Math.sin(angles[i])) + 4;

            if (i == 1 || i == 2) lx += 2;
            if (i == 4 || i == 5) lx -= 2;
            if (i == 0) { lx += 2; ly -= 2; }
            if (i == 3) { lx += 2; ly += 2; }

            g2.drawString(labels[i], lx, ly);
        }

        // =======================================================
        // [THÊM MỚI] VẼ LỚP ACTUAL STATS (CHỈ SỐ HIỆN TẠI - MÀU CAM)
        // =======================================================
        // 1. Gom 6 chỉ số thực tế theo ĐÚNG thứ tự của nhãn (HP, ATK, DEF, SPE, SPD, SPA)
        int[] actualStats = {
                currentPokemon.maxHp, currentPokemon.statAtk,
                currentPokemon.statDef, currentPokemon.statSpd,
                currentPokemon.statSpDef, currentPokemon.statSpAtk
        };

        // 2. Thuật toán co giãn: Tìm chỉ số thực tế cao nhất để làm giới hạn (Max Boundary)
        int maxActualStat = 10; // Đặt mốc tối thiểu chống chia cho 0
        for (int s : actualStats) {
            if (s > maxActualStat) maxActualStat = s;
        }

        Polygon actualPoly = new Polygon();
        for (int i = 0; i < 6; i++) {
            // Ép kiểu (double) để chia lấy tỷ lệ %, sau đó nhân với bán kính max lưới nhện
            double r = maxRadius * ((double) actualStats[i] / maxActualStat);
            actualPoly.addPoint((int) (cx + r * Math.cos(angles[i])), (int) (cy + r * Math.sin(angles[i])));
        }

        // 3. Tô màu khối (Xanh dương trong suốt - Cyan/Sky Blue)
        g2.setColor(GameUtils.getColor(30, 144, 255, 160)); // Màu Dodger Blue trong suốt
        g2.fillPolygon(actualPoly);

        // 4. Vẽ viền (Xanh dương đậm sắc nét)
        g2.setColor(GameUtils.getColor(0, 191, 255, 220)); // Màu Deep Sky Blue trong suốt
        g2.setStroke(new BasicStroke(2f));
        g2.drawPolygon(actualPoly);

        // 5. Vẽ các chấm tròn ở đỉnh mạng nhện (Màu xanh lam nhạt)
        g2.setColor(GameUtils.getColor(200, 240, 255)); // Màu lơ nhạt để nổi lên trên nền viền
        for (int i = 0; i < 6; i++) {
            g2.fillOval(actualPoly.xpoints[i] - 2, actualPoly.ypoints[i] - 2, 4, 4);
        }


        Polygon statPoly = new Polygon();
        for (int i = 0; i < 6; i++) {
            double statVal = Math.min(baseStats[i], MAX_STAT);
            double r = maxRadius * (statVal / MAX_STAT);
            statPoly.addPoint((int) (cx + r * Math.cos(angles[i])), (int) (cy + r * Math.sin(angles[i])));
        }
        g2.setColor(GameUtils.getColor(40, 255, 150, 120));
        g2.fillPolygon(statPoly);
        g2.setColor(GameUtils.getColor(20, 255, 120, 200));
        g2.setStroke(new BasicStroke(2f));
        g2.drawPolygon(statPoly);
        g2.setColor(Color.WHITE);
        for (int i = 0; i < 6; i++) g2.fillOval(statPoly.xpoints[i] - 2, statPoly.ypoints[i] - 2, 4, 4);
        // Tính toán tọa độ Y sau khi vẽ biểu đồ (Từ tâm cộng thêm bán kính và khoảng cách)
        currentY = cy + maxRadius + 35;

        // =======================================================
        // 3. LƯỚI ĐIỂM YẾU (WEAKNESSES) NẰM CUỐI CÙNG
        // =======================================================
        g2.setColor(GameUtils.getColor(255, 120, 120));
        g2.setFont(uiAssets.getFont("DejaVu", 10f).deriveFont(Font.BOLD));

        int weakLabelW = g2.getFontMetrics().stringWidth("WEAKNESSES");
        g2.drawString("WEAKNESSES", leftCenterX - weakLabelW / 2, currentY + 10);

        currentY += 20;

        int iconCol = 0;
        int iconRow = 0;
        int startIconX = leftCenterX - 75;
        int iconGapX = 90;

        for (PokemonType type : PokemonType.values()) {
            if (type == PokemonType.NONE) continue;
            double totalDamage = TypeChart.getMultiplier(type, currentPokemon.base.type1) * TypeChart.getMultiplier(type, currentPokemon.base.type2);

            if (totalDamage > 1.0) {
                BufferedImage typeImg = uiAssets.atlas.get("t_" + type.name().toLowerCase());
                if (typeImg != null) {
                    int drawX = startIconX + (iconCol * iconGapX);
                    int drawY = currentY + (iconRow * 25);

                    GameUtils.importImage(typeImg);
                    int w = GameUtils.upScaleWidth(5/4);
                    int h = GameUtils.upScaleHeight(5/4);
                    g2.drawImage(typeImg, drawX, drawY, w, h, gp);

                    if (totalDamage >= 4.0) {
                        g2.setColor(GameUtils.getColor(255, 77, 77));
                        g2.setFont(new Font("Arial", Font.BOLD, 11));
                        g2.drawString("x4", drawX + 67, drawY + 13);
                    }

                    iconCol++;
                    if (iconCol >= 2) {
                        iconCol = 0;
                        iconRow++;
                    }
                }
            }
        }

        int rows = iconRow + (iconCol > 0 ? 1 : 0);
        currentY += (rows * 25) + 20;

        // =======================================================
        // 4. KHỐNG CHẾ CUỘN TRANG (SCROLL LIMITS)
        // =======================================================
        // Trừ đi tọa độ bắt đầu chính xác (y + 60 + weaknessScrollY) để tính chiều cao nội dung
        int totalContentHeight = currentY - (int)(y + 60 + infoScrollY);
        int maxScroll = -(totalContentHeight - (height - 60));

        if (maxScroll > 0) maxScroll = 0;
        if (infoScrollY > 0) infoScrollY = 0;
        if (infoScrollY < maxScroll) infoScrollY = maxScroll;

        g2.setClip(oldClip);
    }

    // =======================================================
    // [THÊM MỚI] HÀM VẼ BONG BÓNG THOẠI CHO TAB
    // =======================================================
    private void drawTabTooltip(Graphics2D g2, String tabName, Rectangle tabRect) {
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setFont(uiAssets.getFont("Noto-Bold", 11f));
        FontMetrics fm = g2.getFontMetrics();

        // Viết hoa chữ cái đầu cho đẹp (summary -> Summary)
        String displayName = capitalizeString(tabName);

        // 1. Tính toán kích thước hộp
        int paddingX = 10;
        int paddingY = 6;
        int textW = fm.stringWidth(displayName);
        int textH = fm.getHeight();

        int boxW = textW + paddingX * 2;
        int boxH = textH + paddingY * 2;

        // 2. Tính tọa độ Căn Giữa đè lên trên Tab
        int boxX = tabRect.x + (tabRect.width / 2) - (boxW / 2);
        int boxY = tabRect.y - boxH - 8; // Cách Tab 8px để nhường chỗ cho cái đuôi nhọn

        // 3. Tính toán hình Tam giác chỉ xuống (Pointer)
        int tipX = tabRect.x + (tabRect.width / 2);
        int tipY = tabRect.y - 1; // Chỉ sát vào đầu Tab
        int baseY = boxY + boxH;

        Polygon pointer = new Polygon();
        pointer.addPoint(tipX - 6, baseY); // Chân trái
        pointer.addPoint(tipX + 6, baseY); // Chân phải
        pointer.addPoint(tipX, tipY);      // Đỉnh nhọn

        // 4. Hàn Khối (Hộp bo góc + Tam giác)
        java.awt.geom.RoundRectangle2D.Float rect = new java.awt.geom.RoundRectangle2D.Float(boxX, boxY, boxW, boxH, 8, 8);
        java.awt.geom.Area bubble = new java.awt.geom.Area(rect);
        bubble.add(new java.awt.geom.Area(pointer));

        // 5. Vẽ Khối
        g2.setColor(GameUtils.getColor(20, 20, 20, 220)); // Nền đen mờ
        g2.fill(bubble);

        g2.setColor(GameUtils.getColor(200, 200, 200));   // Viền sáng
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(bubble);

        // 6. Vẽ chữ
        g2.setColor(Color.WHITE);
        g2.drawString(displayName, boxX + paddingX, boxY + paddingY + fm.getAscent());
    }
    // =======================================================
    // [THÊM MỚI] HÀM VẼ TOOLTIP CHO CÁC ICON NHỎ Ở GÓC BẢNG
    // =======================================================
    private void drawIconTooltip(Graphics2D g2, String text, int mouseX, int mouseY) {
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(uiAssets.getFont("Noto-Bold", 12f));
        FontMetrics fm = g2.getFontMetrics();

        // 1. Tính toán kích thước hộp vừa khít với chữ
        int paddingX = 12;
        int paddingY = 8;
        int textW = fm.stringWidth(text);
        int textH = fm.getHeight();

        int boxW = textW + paddingX * 2;
        int boxH = textH + paddingY * 2;

        // 2. Tọa độ (Đẩy sang bên TRÁI chuột để không bị tràn màn hình)
        int drawX = mouseX - boxW - 15;
        int drawY = mouseY - (boxH / 2); // Căn giữa theo trục Y của chuột

        // Chốt chặn an toàn (Lỡ tay kéo bảng sát lề trái quá thì đẩy sang phải lại)
        if (drawX < 0) drawX = mouseX + 15;
        if (drawY < 0) drawY = 10;

        // 3. Vẽ nền hộp (Đen mờ)
        g2.setColor(GameUtils.getColor(20, 20, 20, 230));
        g2.fillRoundRect(drawX, drawY, boxW, boxH, 8, 8);

        // Vẽ viền hộp (Bạc sáng)
        g2.setColor(GameUtils.getColor(180, 180, 180));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(drawX, drawY, boxW, boxH, 8, 8);

        // 4. Vẽ chữ (Trắng)
        g2.setColor(Color.WHITE);
        g2.drawString(text, drawX + paddingX, drawY + paddingY + fm.getAscent());
    }
    // =======================================================
    // HÀM HỖ TRỢ VẼ TỪNG DÒNG LEARNSET BÊN BẢNG PHỤ
    // =======================================================
    private Move drawLearnsetRow(Graphics2D g2, String label, Move m, int dx, int dy, Point mouse, Move currentHover, Rectangle visibleArea) {
        int boxW = 200;
        int boxH = 28;

        // Vẽ nền hộp
        g2.setColor(GameUtils.getColor(20, 25, 30, 200));
        g2.fillRoundRect(dx, dy, boxW, boxH, 8, 8);
        g2.setColor(GameUtils.getColor(100, 150, 200, 100));
        g2.drawRoundRect(dx, dy, boxW, boxH, 8, 8);

        // Khung màu xám cho Label (Lv. 15, TM, EGG)
        g2.setColor(GameUtils.getColor(60, 70, 80));
        g2.fillRoundRect(dx, dy, 40, boxH, 8, 8);
        g2.setColor(Color.WHITE);
        g2.setFont(uiAssets.getFont("DejaVu", 9f));

        int labelW = g2.getFontMetrics().stringWidth(label);
        g2.drawString(label, dx + (40 - labelW)/2, dy + 18);

        // Tên Move
        if (cachedBold11 == null) cachedBold11 = uiAssets.getFont("DejaVu", 11f).deriveFont(Font.BOLD);
        g2.setFont(cachedBold11);
        g2.drawString(m.name, dx + 48, dy + 19);

        // Icon Hệ
        BufferedImage typeImg = uiAssets.atlas.get("t_" + m.type.toString().toLowerCase());
        if (typeImg != null) {
            GameUtils.importImage(typeImg);
            int w = GameUtils.getOriginWidth();
            g2.drawImage(typeImg, dx + boxW - w - 5, dy + 6, null);
        }

        // Bắt Hover
        Rectangle rowRect = new Rectangle(dx, dy, boxW, boxH);

        // [TỐI ƯU HÓA]: Chỉ nhận Hover khi Chuột nằm TRONG VÙNG HIỂN THỊ (visibleArea) VÀ nằm TRONG Ô CHIÊU THỨC (rowRect)
        if (mouse != null && visibleArea.contains(mouse) && rowRect.contains(mouse)) {
            g2.setColor(GameUtils.getColor(255, 255, 255, 50));
            g2.fillRoundRect(dx, dy, boxW, boxH, 8, 8);
            return m;
        }
        return currentHover;
    }
    // =======================================================
    // [THÊM MỚI] HÀM VẼ TOOLTIP THÔNG TIN TÍNH CÁCH (NATURE)
    // =======================================================
    private void drawNatureTooltip(Graphics2D g2, Pokemon p, int mouseX, int mouseY) {
        if (p == null || p.nature == null) return;

        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // 1. Quét xem Tính cách này tăng/giảm chỉ số nào
        String buffStat = null;
        String nerfStat = null;

        if (p.nature.atkMult > 1) buffStat = "Attack"; else if (p.nature.atkMult < 1) nerfStat = "Attack";
        if (p.nature.defMult > 1) buffStat = "Defense"; else if (p.nature.defMult < 1) nerfStat = "Defense";
        if (p.nature.spAMult > 1) buffStat = "Sp. Atk"; else if (p.nature.spAMult < 1) nerfStat = "Sp. Atk";
        if (p.nature.spDMult > 1) buffStat = "Sp. Def"; else if (p.nature.spDMult < 1) nerfStat = "Sp. Def";
        if (p.nature.spdMult > 1) buffStat = "Speed"; else if (p.nature.spdMult < 1) nerfStat = "Speed";

        // 2. Kích thước bảng
        int boxWidth = 130;
        int boxHeight = 65;
        if (buffStat == null && nerfStat == null) boxHeight = 40; // Nếu là Nature trung tính (không tăng giảm) thì thu nhỏ bảng lại

        // 3. Tọa độ vẽ (Neo theo chuột)
        int drawX = mouseX + 15;
        int drawY = mouseY - boxHeight - 10;

        // Chống tràn màn hình
        if (drawX + boxWidth > gp.getWidth()) drawX = gp.getWidth() - boxWidth - 10;
        if (drawY < 0) drawY = mouseY + 20;

        // 4. Vẽ nền bảng
        g2.setColor(GameUtils.getColor(20, 20, 20, 240));
        g2.fillRoundRect(drawX, drawY, boxWidth, boxHeight, 10, 10);
        g2.setColor(GameUtils.getColor(100, 100, 100));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(drawX, drawY, boxWidth, boxHeight, 10, 10);

        // 5. Vẽ Chữ (+ và -)
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        int textX = drawX + 15;
        int textY = drawY + 24;

        if (buffStat == null && nerfStat == null) {
            g2.setColor(Color.WHITE);
            g2.drawString("No stat changes", textX, textY);
        } else {
            // Dòng tăng (Màu xanh lá)
            g2.setColor(GameUtils.getColor(22, 255, 69));
            g2.drawString("+ " + buffStat, textX, textY);

            // Dòng giảm (Màu đỏ)
            textY += 24;
            g2.setColor(GameUtils.getColor(255, 120, 120));
            g2.drawString("- " + nerfStat, textX, textY);
        }
    }
    // =======================================================
    // [THÊM MỚI] HÀM VẼ TOOLTIP THÔNG TIN CHIÊU THỨC (SAO CHÉP TỪ BATTLE UI)
    // =======================================================
    private void drawMoveTooltip(Graphics2D g2, Move move, int mouseX, int mouseY) {
        if (move == null) return;

        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // 1. TÍNH TOÁN KÍCH THƯỚC BOX DỰA VÀO TEXT (AUTO-RESIZE)
        int paddingX = 15;
        int paddingY = 20;
        int lineH = 26;

        int boxWidth = 320;
        int boxHeight = paddingY * 2 + (lineH * 4);

        g2.setFont(uiAssets.getFont("DejaVu", 12f));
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
        int drawX = mouseX + 15;
        int drawY = mouseY - boxHeight - 10;

        // Ép Box không được trào ra ngoài lề màn hình
        if (drawX + boxWidth > gp.getWidth()) drawX = gp.getWidth() - boxWidth - 10;
        if (drawY < 0) drawY = mouseY + 20;

        // 3. VẼ NỀN TOOLTIP VỪA KHÍT
        boolean drawnImage = false;
        try {
            if (uiAssets != null && uiAssets.atlas != null) {
                BufferedImage tooltipImg = uiAssets.atlas.get("black_box");
                if (tooltipImg != null) {
                    g2.drawImage(tooltipImg, drawX, drawY, boxWidth, boxHeight, gp);
                    drawnImage = true;
                }
            }
        } catch (Exception e) {}

        if (!drawnImage) {
            g2.setColor(GameUtils.getColor(20, 20, 20, 240)); // Nền đen dự phòng
            g2.fillRoundRect(drawX, drawY, boxWidth, boxHeight, 15, 15);
            g2.setColor(GameUtils.getColor(100, 100, 100));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(drawX, drawY, boxWidth, boxHeight, 15, 15);
        }

        // 4. BẮT ĐẦU VẼ CHỮ
        int textX = drawX + paddingX;
        int textY = drawY + paddingY + 10;

        // ===========================================
        // DÒNG 1: TÊN CHIÊU & HỆ
        // ===========================================
        g2.setFont(new Font("Arial", Font.BOLD, 15));
        g2.setColor(Color.WHITE);
        g2.drawString(move.name, textX, textY);

        BufferedImage moveTypeImg = uiAssets.atlas.get("t_" + move.type.toString().toLowerCase());
        if (moveTypeImg != null) {
            GameUtils.importImage(moveTypeImg);
            int moveTypeImgW = GameUtils.upScaleWidth(3/2);
            int moveTypeImgH = GameUtils.upScaleHeight(3/2);
            g2.drawImage(moveTypeImg, drawX + boxWidth - 95, textY - 15, moveTypeImgW, moveTypeImgH, gp);
        }
        textY += lineH;

        // ===========================================
        // DÒNG 2: CATEGORY
        // ===========================================
        g2.setFont(new Font("Arial", Font.BOLD, 15));
        g2.setColor(GameUtils.getColor(218, 218, 218));
        g2.drawString("Cat: ", textX, textY);
        int catW = g2.getFontMetrics().stringWidth("Cat: ");

        BufferedImage moveCateImg = uiAssets.atlas.get("s_dmg_" + move.category.toString().toLowerCase());
        if (moveCateImg != null) {
            GameUtils.importImage(moveCateImg);
            int moveCateImgW = GameUtils.upScaleWidth(3/2);
            int moveCateImgH = GameUtils.upScaleHeight(3/2);
            g2.drawImage(moveCateImg, textX + catW + 3, textY - 16, moveCateImgW, moveCateImgH, gp);
        } else {
            g2.setFont(new Font("Arial", Font.PLAIN, 15));
            g2.setColor(Color.WHITE);
            g2.drawString(move.category.toString(), textX + catW, textY);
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
        int powValW = g2.getFontMetrics().stringWidth(powStr + "     ");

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
        // DÒNG 4: PRIORITY
        // ===========================================
        g2.setFont(new Font("Arial", Font.BOLD, 15));
        g2.setColor(GameUtils.getColor(218, 218, 218));
        g2.drawString("Prior: ", textX, textY);
        int priW = g2.getFontMetrics().stringWidth("Prior: ");

        g2.setFont(new Font("Arial", Font.BOLD, 15));
        if (move.priority > 0) g2.setColor(GameUtils.getColor(100, 255, 100));
        else if (move.priority < 0) g2.setColor(GameUtils.getColor(255, 100, 100));
        else g2.setColor(Color.WHITE);

        String priStr = (move.priority > 0) ? "+" + move.priority : String.valueOf(move.priority);
        g2.drawString(priStr, textX + priW, textY);
        textY += lineH;

        // ===========================================
        // DÒNG 5: DESCRIPTION
        // ===========================================
        g2.setColor(Color.WHITE);
        g2.setFont(uiAssets.getFont("DejaVu", 12f));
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

    public String formatThousand(int number) {
        // [TỐI ƯU HÓA]: Dùng chung 1 cỗ máy static, không new liên tục nữa!
        return THOUSAND_FORMATTER.format(number);
    }

    // Hàm format số ID thành 3 chữ số (ví dụ: 7 -> "007", 25 -> "025", 150 -> "150")
    public String formatPokedexId(int id) {
        // [TỐI ƯU HÓA]: String.format cực kỳ chậm!
        // Viết IF-ELSE tay như thế này tốc độ xử lý nhanh gấp 100 lần!
        if (id < 10) return "00" + id;
        if (id < 100) return "0" + id;
        return String.valueOf(id);
    }

    // Hàm chuyển đổi chuỗi: "PIKACHU" -> "Pikachu"
    public String capitalizeString(String str) {
        // Chốt chặn an toàn: Nếu chuỗi rỗng hoặc null thì trả về nguyên bản
        if (str == null || str.isEmpty()) {
            return str;
        }

        // Cắt ký tự đầu tiên (index 0 đến 1) in hoa + Cắt từ ký tự thứ 2 (index 1) đến cuối in thường
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    // Hàm chuyển toàn bộ chuỗi thành chữ thường (Ví dụ: "PIKACHU" -> "pikachu")
    public String toLowerCaseString(String str) {
        // Chốt an toàn: Nếu chuỗi rỗng hoặc null thì trả về nguyên bản để khỏi crash game
        if (str == null || str.isEmpty()) {
            return str;
        }

        // Ép toàn bộ thành chữ thường
        return str.toLowerCase();
    }

    private void resetState(){
        isVisible = false;
        gp.activeGUIs.remove(this);
        currentTabIndex = 0;
        showBackSprite = false;
        flipScale = 100;
        isFlippingOut = false;
        isFlippingIn = false;
        moveScrollY = 0;
        infoScrollY = 0;
        weaknessScrollY = 0;
        gp.mouseH.mousePressed = false;
        gp.mouseClaimedThisFrame = false; // Bắt buộc nhả cờ ngay lập tức
        cachedAbilityDesc = null;
        cachedPokedexLore = null;
        cachedLearnsetLevels = null;
        centerOnScreen();
    }

    // Hàm này dùng để ép cái bảng quay về lại chính giữa màn hình
    public void centerOnScreen() {
        this.x = (gp.uiWidth - this.width) / 2;
        this.y = (gp.uiHeight - this.height) / 2;
    }
}