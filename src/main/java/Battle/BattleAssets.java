package Battle;

import GUI.UIAssets;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class BattleAssets {
    public BufferedImage bg, enemyHpBox, enemySlot, playerHpBox,
            playerSlot,
            dialogBox,
            menuBox,
            battleField,
            pointer,
            pointerRed,
            slotLive, slotHalf, slotDie, expBar, skill, male, female;
    public BufferedImage enemyTrainerImg;

    public BufferedImage[] blinkIcons = new BufferedImage[2]; // 0: Sao, 1: Tim
    public BufferedImage[][] catchPokeballs = new BufferedImage[5][3]; // [5 loại bóng][3 frames]
    public Map<Character, BufferedImage> spriteFontWhite = new HashMap<>();
    public Map<Character, BufferedImage> spriteFontBlack = new HashMap<>();
    public BufferedImage[] throwBallAnim = new BufferedImage[5];

//    public Map<Integer, BufferedImage> pkmEnemyNormal = new HashMap<>();
//    public Map<Integer, BufferedImage> pkmEnemyShiny = new HashMap<>();
//    public Map<Integer, BufferedImage> pkmPlayerNormal = new HashMap<>();
//    public Map<Integer, BufferedImage> pkmPlayerShiny = new HashMap<>();

    public Map<String, String> battleDialogs = new HashMap<>();

    public BattleAssets() {
        loadBattleImages();
        loadDialogs();
    }

    public void loadBattleImages() {
        try {
            enemyHpBox = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/enemy_frame_info.png")));
            playerHpBox = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/boy_frame_info.png")));
            dialogBox = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/script_frame.png")));
            menuBox = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/menu_control.png")));
//            battleField = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/field/grass.png")));
            enemySlot = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/enemy_list_pkm.png")));
            playerSlot = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/boy_list_pkm.png")));
//            bg = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/background/grass.png")));
            pointer = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/pointer.png")));
            pointerRed = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/script_pointer.png")));
            slotLive = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/slot_live.png")));
            slotHalf = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/slot_half.png")));
            slotDie = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/slot_die.png")));
            expBar = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/exp_bar.png")));
            skill = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/battle_frame.png")));
            male = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/male.png")));
            female = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/female.png")));
//            enemyTrainerImg = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/trainer/bugcatcher.png")));

            try {
                for (int i = 0; i <= 4; i++) {
                    throwBallAnim[i] = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/throw/throwball_0" + i + ".png")));
                }
            } catch (Exception ex) {
                System.out.println("Lỗi load ảnh throwball: " + ex.getMessage());
            }

            try {
                BufferedImage fontWhite = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/font_white.png")));
                int charW = 6, charH = 11;
                String row0 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ.,";
                String row1 = "abcdefghijklmnopqrstuvwxyz.,";
                String row2 = "0123456789!?MF/\"\"''E-:{}";

                for (int i = 0; i < row0.length(); i++) spriteFontWhite.put(row0.charAt(i), fontWhite.getSubimage(i * charW, 0, charW, charH));
                for (int i = 0; i < row1.length(); i++) spriteFontWhite.put(row1.charAt(i), fontWhite.getSubimage(i * charW, charH, charW, charH));
                for (int i = 0; i < row2.length(); i++) {
                    if (row2.charAt(i) != 'M' && row2.charAt(i) != 'F' && row2.charAt(i) != 'E')
                        spriteFontWhite.put(row2.charAt(i), fontWhite.getSubimage(i * charW, 2 * charH, charW, charH));
                }

                try {
                    BufferedImage fontBlack = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/font_black.png")));
                    for (int i = 0; i < row0.length(); i++) spriteFontBlack.put(row0.charAt(i), fontBlack.getSubimage(i * charW, 0, charW, charH));
                    for (int i = 0; i < row1.length(); i++) spriteFontBlack.put(row1.charAt(i), fontBlack.getSubimage(i * charW, charH, charW, charH));
                    for (int i = 0; i < row2.length(); i++) {
                        if (row2.charAt(i) != 'M' && row2.charAt(i) != 'F' && row2.charAt(i) != 'E')
                            spriteFontBlack.put(row2.charAt(i), fontBlack.getSubimage(i * charW, 2 * charH, charW, charH));
                    }
                } catch (Exception eBlack) { }
            } catch (Exception ex) { }

//            try {
//                BufferedImage pkmSheet = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/pokemon/Pokemon.png")));
//                int pkmSize = 64;
//                for (int id = 0; id < 151; id++) {
//                    int rowGroup = (id / 15) * 2;
//                    int colBase = (id % 15) * 2;
//                    pkmEnemyNormal.put(id, pkmSheet.getSubimage(colBase * pkmSize, rowGroup * pkmSize, pkmSize, pkmSize));
//                    pkmEnemyShiny.put(id, pkmSheet.getSubimage((colBase + 1) * pkmSize, rowGroup * pkmSize, pkmSize, pkmSize));
//                    pkmPlayerNormal.put(id, pkmSheet.getSubimage(colBase * pkmSize, (rowGroup + 1) * pkmSize, pkmSize, pkmSize));
//                    pkmPlayerShiny.put(id, pkmSheet.getSubimage((colBase + 1) * pkmSize, (rowGroup + 1) * pkmSize, pkmSize, pkmSize));
//                }
//            } catch (Exception ex) { }

            // ==========================================
            // [THÊM MỚI] CẮT ẢNH BLINK VÀ POKEBALL
            // ==========================================
            try {
                BufferedImage blinkSheet = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/utils/blink.png")));
                blinkIcons[0] = blinkSheet.getSubimage(0, 0, 9, 9); // Ngôi sao
                blinkIcons[1] = blinkSheet.getSubimage(9, 0, 9, 9); // Trái tim
            } catch (Exception ex) { System.out.println("Lỗi load blink.png: " + ex.getMessage()); }

            try {
                BufferedImage ballSheet = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/utils/pokeball.png")));
                for (int row = 0; row < 5; row++) {
                    for (int col = 0; col < 3; col++) {
                        catchPokeballs[row][col] = ballSheet.getSubimage(col * 16*3, row * 16*3, 16*3, 16*3);
                    }
                }
            } catch (Exception ex) { System.out.println("Lỗi load pokeball.png: " + ex.getMessage()); }

        } catch (Exception e) { }
    }

    // ==========================================
    // [THÊM MỚI] HÀM NẠP ẢNH TRAINER LINH HOẠT
    // ==========================================
    public void loadTrainerImage(String path) {
        if (path == null || path.isEmpty()) {
            enemyTrainerImg = null; // Trống thì không load
            return;
        }
        try {
            enemyTrainerImg = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream(path)));
        } catch (Exception e) {
            System.out.println("❌ LỖI: Không tìm thấy ảnh Trainer tại đường dẫn: " + path);
            enemyTrainerImg = null;
        }
    }

    // ==========================================
    // HÀM TRẢI THẢM SÀN ĐẤU + DÁN TƯỜNG BACKGROUND ĐỘNG
    // ==========================================
    public void loadBattleField(String fieldType) {
        try {
            // 1. Tải Sàn đấu (Battle Field)
            String fieldPath = "/battle/field/" + fieldType + ".png";
            battleField = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream(fieldPath)));

            // 2. Tải Hình nền (Background)
            String bgPath = "/battle/background/" + fieldType + ".png";
            bg = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream(bgPath)));

            System.out.println(">>> Đã load trọn bộ Sàn đấu & Nền: " + fieldType);

        } catch (Exception e) {
            System.out.println("LỖI: Không tìm thấy bộ ảnh cho " + fieldType + "! Đang dùng thảm cỏ mặc định.");
            // Backup an toàn: Trở về bãi cỏ thân thương nếu sếp lỡ gõ sai tên file hoặc thiếu file
            try {
                battleField = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/field/grass.png")));
                bg = javax.imageio.ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/background/grass.png")));
            } catch (Exception ex) {}
        }
    }

    public void loadDialogs() {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(
                    Objects.requireNonNull(getClass().getResourceAsStream("/battle/battle_dialogs.csv"))
            ));
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", 2);
                if (parts.length == 2) {
                    battleDialogs.put(parts[0], parts[1].replace("\\n", "\n"));
                }
            }
            br.close();
        } catch (Exception e) { }
    }
}