package main;

import utils.GameUtils;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class UIDebugger {
    // =========================================================
    // 1. THÀNH PHẦN HỆ THỐNG & TRẠNG THÁI (CORE & STATE)
    // =========================================================
    GamePanel gp;
    public boolean isActive = false; // Trạng thái Bật/Tắt chế độ Debug UI trên màn hình

    // =========================================================
    // 2. TƯƠNG TÁC PHẦN TỬ UI (UI ELEMENT MANIPULATION)
    // Phục vụ việc nắm kéo (Drag) và thay đổi kích thước (Resize) các khung UI
    // =========================================================
    private int draggingIndex = -1;       // ID của phần tử đang bị nắm kéo (-1 là không có)
    private int resizingIndex = -1;       // ID của phần tử đang bị kéo dãn kích thước
    private int dragOffsetX, dragOffsetY; // Độ lệch chuột so với góc của phần tử để kéo không bị giật cụng

    private float initialAspectRatio = 1.0f; // Khóa tỷ lệ khung hình khi kéo dãn (giữ form không bị méo ảnh)
    private final int snapGridSize = 10;     // Lưới nam châm (Tự động hít tọa độ chẵn 10px cho vuông vức)

    // =========================================================
    // 3. TƯƠNG TÁC DANH SÁCH & CUỘN (LIST SCROLLING LOGIC)
    // Phục vụ việc vuốt/cuộn cái Menu danh sách các phần tử bên trong Debugger
    // =========================================================
    private final int ITEM_HEIGHT = 25;   // Chiều cao cố định của 1 dòng chữ trong danh sách
    private final int VISIBLE_ITEMS = 25; // Số dòng hiển thị tối đa cùng lúc trên màn hình
    private int scrollOffset = 0;         // Độ trượt hiện tại của danh sách (Trượt lên/xuống)

    private boolean isDraggingList = false; // Cờ báo hiệu có đang nắm kéo cuộn danh sách không
    private int listDragStartY = 0;         // Tọa độ Y lúc bấm chuột xuống để bắt đầu cuộn
    private int listDragStartOffset = 0;    // Độ trượt ban đầu trước khi vuốt (để cộng dồn cho chuẩn xác)

    // --- BÂY GIỜ CÓ 33 KHỐI UI ---
    public Rectangle[] uiElements = new Rectangle[]{
            new Rectangle(60, 110, 405, 111),  // 0: Enemy_Box
            new Rectangle(218, 175, 195, 12),  // 1: Enemy_HP
            new Rectangle(510, 330, 420, 140), // 2: Player_Box
            new Rectangle(704, 395, 194, 12),  // 3: Player_HP
            new Rectangle(70, 150, 280, 30),   // 4: Enemy_Slot
            new Rectangle(570, 390, 310, 30),  // 5: Player_Slot
            new Rectangle(0, -2, 960, 680),    // 6: Background
            new Rectangle(745, 595, 23, 34),   // 7: Pointer
            new Rectangle(639, 454, 259, 7),   // 8: EXP_Bar
            new Rectangle(391, 133, 20, 30),   // 9: Enemy_Lv
            new Rectangle(878, 352, 20, 30),   // 10: Player_Lv
            new Rectangle(753, 414, 130, 30),  // 11: Player_HP_Text
            new Rectangle(84, 131, 150, 30),   // 12: Enemy_Name
            new Rectangle(570, 351, 160, 30),  // 13: Player_Name

            // --- KHU VỰC SKILL MENU ---
            new Rectangle(0, 480, 960, 194),   // 14: Skill_Menu
            new Rectangle(70, 530, 164, 32),   // 15: Skill_1
            new Rectangle(340, 530, 164, 32),  // 16: Skill_2
            new Rectangle(70, 600, 164, 32),   // 17: Skill_3
            new Rectangle(340, 600, 164, 32),  // 18: Skill_4
            new Rectangle(797, 529, 60, 40),   // 19: PP_Current (Bên trái dấu /)
            new Rectangle(883, 529, 60, 40),   // 20: PP_Max (Bên phải dấu /)

            // --- KHU VỰC POKEMON SPRITES ---
            new Rectangle(570, 130, 192, 192), // 21: Enemy_Sprite
            new Rectangle(160, 339, 192, 192), // 22: Player_Sprite
            new Rectangle(120, 260, 256, 256), // 23: Player_Trainer_Sprite

            // --- KHU VỰC GIỚI TÍNH & BẮT QUÁI ---
            new Rectangle(345, 138, 16, 24),   // 24: Enemy_Gender
            new Rectangle(830, 356, 16, 24),   // 25: Player_Gender
            new Rectangle(60, 135, 20, 20),    // 26: Enemy_Caught_Mark
            new Rectangle(630, 240, 48, 48),   // 27: Catch_Pokeball
            new Rectangle(640, 220, 27, 27),   // 28: Catch_Star_Or_Shiny
            new Rectangle(320, 138, 27, 27),   // 29: Heart_Icon (Debug)
            new Rectangle(560, 110, 220, 220), // 30: Enemy_Trainer_Sprite

            // --- KHU VỰC STATUS ---
            new Rectangle(130, 175, 48, 16),   // 31: Enemy_Status_Icon
            new Rectangle(600, 395, 48, 16),    // 32: Player_Status_Icon

            // --- KHU VỰC ABILITY BAR ---
            new Rectangle(550, 150, 410, 40),  // 33: Enemy_Ability_Bar (Kéo từ phải ra)
            new Rectangle(0, 300, 410, 40),     // 34: Player_Ability_Bar (Kéo từ trái ra)
    };

    public String[] uiNames = {
            "0: Enemy_Box", "1: Enemy_HP",
            "2: Player_Box", "3: Player_HP",
            "4: Enemy_Slot", "5: Player_Slot",
            "6: Background", "7: Pointer",
            "8: EXP_Bar", "9: Enemy_Lv",
            "10: Player_Lv", "11: P_HP_Text",
            "12: Enemy_Name", "13: Player_Name",
            "14: Skill_Menu", "15: Skill_1",
            "16: Skill_2", "17: Skill_3", "18: Skill_4",
            "19: PP_Current", "20: PP_Max",
            "21: Enemy_Sprite", "22: Player_Sprite",
            "23: Trainer_Throw",
            "24: Enemy_Gender", "25: Player_Gender",
            "26: Enemy_Caught",
            "27: Catch_Pokeball", "28: Star_Shiny",
            "29: Heart_Icon", "30: Enemy_Trainer",
            "31: Enemy_Status", "32: Player_Status",
            "33: Enemy_Ability", "34: Player_Ability",
    };

    public boolean[] isVisible = new boolean[]{
            true, true, true, true, true, true, true, true, true, true,
            true, true, true, true, true, true, true, true, true, true,
            true, true, true, true, true, true, true, true, true, true,
            true, true, true, true, true,
    };

    public UIDebugger(GamePanel gp) {
        this.gp = gp;
        loadLayout();
        setupMouseController();
    }

    private Image getSpriteImage(int index) {
        if (gp == null || gp.battleM == null || gp.spriteM == null) return null;

        // =======================================================
        // XỬ LÝ ẢNH KẺ ĐỊCH (ENEMY)
        // =======================================================
        if (index == 21 && gp.battleM.enemyPokemon != null) {
            int id = gp.battleM.enemyPokemon.base.id;

            // 1. Ưu tiên đọc ảnh động xịn (SpriteAnim) trước
            Pokemon.SpriteAnim anim = gp.battleM.enemyPokemon.isShiny ?
                    gp.spriteM.animEnemyShiny.get(id) : gp.spriteM.animEnemyNormal.get(id);

            if (anim != null && anim.getCurrentFrame() != null) {
                return anim.getCurrentFrame();
            }

            // 2. Nếu chưa làm SpriteAnim thì fallback về đọc ảnh GIF
            return gp.battleM.enemyPokemon.isShiny ?
                    gp.spriteM.gifEnemyShiny.get(id) : gp.spriteM.gifEnemyNormal.get(id);
        }

        // =======================================================
        // XỬ LÝ ẢNH PHE TA (PLAYER)
        // =======================================================
        if (index == 22 && gp.battleM.playerPokemon != null) {
            int id = gp.battleM.playerPokemon.base.id;

            // 1. Ưu tiên đọc ảnh động xịn (SpriteAnim) trước
            Pokemon.SpriteAnim anim = gp.battleM.playerPokemon.isShiny ?
                    gp.spriteM.animPlayerShiny.get(id) : gp.spriteM.animPlayerNormal.get(id);

            if (anim != null && anim.getCurrentFrame() != null) {
                return anim.getCurrentFrame();
            }

            // 2. Nếu chưa làm SpriteAnim thì fallback về đọc ảnh GIF
            return gp.battleM.playerPokemon.isShiny ?
                    gp.spriteM.gifPlayerShiny.get(id) : gp.spriteM.gifPlayerNormal.get(id);
        }

        return null;
    }

    // =======================================================
    // [ĐÃ SỬA] CẬP NHẬT KÍCH THƯỚC KHUNG THEO ẢNH THẬT
    // =======================================================
    public void updateSpriteBounds() {
        if (gp.battleM == null || !gp.battleM.inBattle) return;

        // HỆ SỐ PHÓNG TO CHUNG BẮT BUỘC (Sếp chỉnh 2, 3 hoặc 4 tùy độ to mong muốn)
        int GLOBAL_SCALE = 1;

        for (int i = 21; i <= 22; i++) {
            Image img = getSpriteImage(i);
            if (img != null) {
                int realW = img.getWidth(null);
                int realH = img.getHeight(null);

                if (realW > 0 && realH > 0) {
                    Rectangle r = uiElements[i];

                    // Lấy kích thước thật nhân với hệ số phóng to
                    int targetWidth = realW * GLOBAL_SCALE;
                    int targetHeight = realH * GLOBAL_SCALE;

                    if (r.width != targetWidth || r.height != targetHeight) {
                        // CỐ ĐỊNH GỐC TỌA ĐỘ Ở ĐIỂM GIỮA CHÂN (BOTTOM-CENTER)
                        // Để khi quái to hay nhỏ đổi chỗ cho nhau, chân nó vẫn đạp đúng bãi cỏ!
                        int bottomY = r.y + r.height;
                        int centerX = r.x + r.width / 2;

                        r.width = targetWidth;
                        r.height = targetHeight;

                        r.x = centerX - (targetWidth / 2);
                        r.y = bottomY - targetHeight;
                    }
                }
            }
        }
    }

    public void loadLayout() {
        try {
            File file = new File("saves/ui_layout.csv");
            if (file.exists()) {
                BufferedReader br = new BufferedReader(new FileReader(file));
                String line;
                int i = 0;
                while ((line = br.readLine()) != null && i < uiElements.length) {
                    String[] data = line.split(",");
                    if (data.length == 4) {
                        uiElements[i].x = Integer.parseInt(data[0]);
                        uiElements[i].y = Integer.parseInt(data[1]);
                        uiElements[i].width = Integer.parseInt(data[2]);
                        uiElements[i].height = Integer.parseInt(data[3]);
                    }
                    i++;
                }
                br.close();
                System.out.println("Đã nạp thành công Layout UI từ file Save!");
            }
        } catch (Exception e) {
            System.out.println("Lỗi nạp Layout UI, sử dụng tọa độ mặc định!");
            e.printStackTrace();
        }
    }

    public void saveLayout() {
        try {
            File saveFolder = new File("saves");
            if (!saveFolder.exists()) saveFolder.mkdirs();

            BufferedWriter bw = new BufferedWriter(new FileWriter("saves/ui_layout.csv"));
            for (int i = 0; i < uiElements.length; i++) {
                Rectangle r = uiElements[i];
                bw.write(r.x + "," + r.y + "," + r.width + "," + r.height);
                bw.newLine();
            }
            bw.close();
            System.out.println("Đã Auto-Save Layout UI thành công!");
        } catch (Exception e) {
            System.out.println("Lỗi khi lưu Layout UI!");
            e.printStackTrace();
        }
    }

    private void setupMouseController() {
        gp.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!isActive) return;

                int mx = e.getX();
                int my = e.getY();
                int panelX = 960 - 160;
                int panelY = 20;

                // 1. KIỂM TRA CLICK VÀO BẢNG DANH SÁCH BÊN PHẢI
                if (mx >= panelX && mx <= panelX + 155 && my >= panelY && my <= panelY + VISIBLE_ITEMS * ITEM_HEIGHT + 10) {

                    // Kiểm tra xem chuột có click chính xác vào cái ô vuông Checkbox không (Từ lề trái panel + 5px đến + 25px)
                    if (mx >= panelX + 5 && mx <= panelX + 25) {
                        int clickedIndex = scrollOffset + (my - panelY - 5) / ITEM_HEIGHT;
                        if (clickedIndex >= 0 && clickedIndex < uiElements.length) {
                            isVisible[clickedIndex] = !isVisible[clickedIndex];
                        }
                    } else {
                        // Click trượt ra ngoài ô vuông (trúng phần chữ) -> Chuyển sang chế độ GRAB để kéo cuộn
                        isDraggingList = true;
                        listDragStartY = my;
                        listDragStartOffset = scrollOffset;
                    }
                    return;
                }

                // 2. XỬ LÝ KÉO THẢ KHUNG UI BÌNH THƯỜNG TRÊN MÀN HÌNH
                for (int i = uiElements.length - 1; i >= 0; i--) {
                    if (!isVisible[i]) continue;

                    Rectangle r = uiElements[i];
                    if (mx >= r.x + r.width - 15 && mx <= r.x + r.width + 15 &&
                            my >= r.y + r.height - 15 && my <= r.y + r.height + 15) {
                        resizingIndex = i;
                        initialAspectRatio = (float) r.height / r.width;
                        return;
                    }
                    if (r.contains(mx, my)) {
                        draggingIndex = i;
                        dragOffsetX = mx - r.x;
                        dragOffsetY = my - r.y;
                        return;
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (isDraggingList) {
                    isDraggingList = false;
                    return; // Thả chuột cuộn danh sách thì xong việc
                }

                if (draggingIndex != -1 || resizingIndex != -1) saveLayout();
                draggingIndex = -1;
                resizingIndex = -1;
            }
        });

        gp.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (!isActive) return;

                int mx = e.getX();
                int my = e.getY();

                // ========================================================
                // NẾU ĐANG GRAB DANH SÁCH -> CUỘN LÊN XUỐNG
                // ========================================================
                if (isDraggingList) {
                    int deltaY = my - listDragStartY;

                    // Cứ kéo chuột quá 15 pixel thì danh sách nhích 1 dòng cho nó "đầm" tay
                    int offsetChange = deltaY / 15;

                    scrollOffset = listDragStartOffset - offsetChange;

                    // Khóa đầu, khóa đuôi không cho kéo tuột mất danh sách
                    int maxOffset = uiElements.length - VISIBLE_ITEMS;
                    if (maxOffset < 0) maxOffset = 0;
                    if (scrollOffset > maxOffset) scrollOffset = maxOffset;
                    if (scrollOffset < 0) scrollOffset = 0;

                    return; // Ngắt hàm, không xử lý di chuyển ô UI ở dưới nữa
                }

                boolean snapToGrid = e.isControlDown();
                boolean uniformScale = e.isShiftDown();

                if (resizingIndex != -1) {
                    Rectangle r = uiElements[resizingIndex];
                    int newW = Math.max(10, mx - r.x);

                    if (resizingIndex == 21 || resizingIndex == 22) {
                        Image img = getSpriteImage(resizingIndex);
                        if (img != null && img.getWidth(null) > 0 && img.getHeight(null) > 0) {
                            int realW = img.getWidth(null);
                            int realH = img.getHeight(null);
                            float scale = (float) newW / realW;
                            int oldBottomY = r.y + r.height;
                            r.width = newW;
                            r.height = (int) (realH * scale);
                            r.y = oldBottomY - r.height;
                        }
                    }
                    else {
                        int newH = Math.max(10, my - r.y);
                        if (snapToGrid) newW = Math.round((float) newW / snapGridSize) * snapGridSize;
                        if (uniformScale) newH = (int) (newW * initialAspectRatio);
                        else if (snapToGrid) newH = Math.round((float) newH / snapGridSize) * snapGridSize;
                        r.width = newW; r.height = newH;
                    }

                } else if (draggingIndex != -1) {
                    Rectangle r = uiElements[draggingIndex];
                    int newX = mx - dragOffsetX;
                    int newY = my - dragOffsetY;

                    if (snapToGrid) {
                        newX = Math.round((float) newX / snapGridSize) * snapGridSize;
                        newY = Math.round((float) newY / snapGridSize) * snapGridSize;
                    }
                    r.x = newX; r.y = newY;
                }
            }
        });
    }

    public void draw(Graphics2D g2) {
        if (!isActive || gp.keyH.spacePressed) return;

        int panelX = 960 - 160;
        int panelY = 20;

        g2.setColor(GameUtils.getColor(0, 0, 0, 180));
        g2.fillRect(panelX, panelY, 155, VISIBLE_ITEMS * ITEM_HEIGHT + 10);

        // VẼ DANH SÁCH THEO SCROLL OFFSET (Tự động cập nhật khi kéo thả)
        for (int i = 0; i < VISIBLE_ITEMS; i++) {
            int index = scrollOffset + i;
            if (index >= uiElements.length) break;

            int ty = panelY + 5 + i * ITEM_HEIGHT;
            g2.setColor(Color.WHITE);
            g2.drawRect(panelX + 5, ty, 16, 16);
            if (isVisible[index]) {
                g2.setColor(Color.GREEN);
                g2.fillRect(panelX + 7, ty + 2, 12, 12);
            }
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.PLAIN, 14));
            g2.drawString(uiNames[index].substring(3), panelX + 27, ty + 13);
        }

        // Vẽ Khung chữ nhật để điều chỉnh
        g2.setStroke(new BasicStroke(2));
        for (int i = 0; i < uiElements.length; i++) {
            if (!isVisible[i]) continue;

            Rectangle rect = uiElements[i];

            if (draggingIndex == i || resizingIndex == i) g2.setColor(Color.YELLOW);
            else g2.setColor(GameUtils.getColor(255, 0, 0, 150));

            g2.drawRect(rect.x, rect.y, rect.width, rect.height);
            g2.setColor(GameUtils.getColor(0, 100, 255, 200));
            g2.fillRect(rect.x + rect.width - 10, rect.y + rect.height - 10, 10, 10);

            g2.setColor(Color.YELLOW);
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            String info = uiNames[i] + " (" + rect.x + ", " + rect.y + " | " + rect.width + "x" + rect.height + ")";
            g2.setColor(Color.BLACK); g2.drawString(info, rect.x + 1, rect.y - 4);
            g2.setColor(Color.YELLOW); g2.drawString(info, rect.x, rect.y - 5);
        }
    }
}