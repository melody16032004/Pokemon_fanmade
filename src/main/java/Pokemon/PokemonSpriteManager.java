package Pokemon;

import utils.GameUtils;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.FilteredImageSource;
import java.awt.image.RGBImageFilter;
import java.io.File;
import java.net.URL;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.*;

public class PokemonSpriteManager {

    // =========================================================
    // 1. KHO LƯU TRỮ ẢNH TĨNH (STATIC SPRITES CACHE)
    // =========================================================
    // [TỐI ƯU HÓA] Lưu giữ tấm ảnh gốc khổng lồ trong RAM để không phải đọc ổ cứng nhiều lần!
    private BufferedImage masterStaticSheet = null;

    public Map<Integer, BufferedImage> pkmEnemyNormal = new java.util.concurrent.ConcurrentHashMap<>();
    public Map<Integer, BufferedImage> pkmEnemyShiny = new java.util.concurrent.ConcurrentHashMap<>();
    public Map<Integer, BufferedImage> pkmPlayerNormal = new java.util.concurrent.ConcurrentHashMap<>();
    public Map<Integer, BufferedImage> pkmPlayerShiny = new java.util.concurrent.ConcurrentHashMap<>();

    // =========================================================
    // 2. KHO LƯU TRỮ ẢNH ĐỘNG TRUYỀN THỐNG (GIF CACHE)
    // =========================================================
    public Map<Integer, Image> gifEnemyNormal = new java.util.concurrent.ConcurrentHashMap<>();
    public Map<Integer, Image> gifEnemyShiny = new java.util.concurrent.ConcurrentHashMap<>();
    public Map<Integer, Image> gifPlayerNormal = new java.util.concurrent.ConcurrentHashMap<>();
    public Map<Integer, Image> gifPlayerShiny = new java.util.concurrent.ConcurrentHashMap<>();

    // =========================================================
    // 3. KHO LƯU TRỮ HOẠT ẢNH LƯỚI (SPRITE SHEET ANIM CACHE)
    // =========================================================
    public Map<Integer, SpriteAnim> animEnemyNormal = new java.util.concurrent.ConcurrentHashMap<>();
    public Map<Integer, SpriteAnim> animEnemyShiny = new java.util.concurrent.ConcurrentHashMap<>();
    public Map<Integer, SpriteAnim> animPlayerNormal = new java.util.concurrent.ConcurrentHashMap<>();
    public Map<Integer, SpriteAnim> animPlayerShiny = new java.util.concurrent.ConcurrentHashMap<>();

    public PokemonSpriteManager() {}

    // =========================================================
    // 4. HỆ THỐNG LAZY LOAD & XỬ LÝ ẢNH (LOADING & PROCESSING)
    // =========================================================

    public void loadSpriteForPokemon(int id) {
        // Nếu ảnh tĩnh bình thường của con này đã có rồi -> Khỏi nạp lại
        if (pkmEnemyNormal.containsKey(id)) return;

        System.out.println("Lazy-Loading ảnh cho Pokemon ID: " + id);

        // --- 1. NẠP ẢNH TĨNH ---
        if (masterStaticSheet == null) {
            masterStaticSheet = GameUtils.loadImage("/battle/pokemon/Pokemon.png");
        }

        if (masterStaticSheet != null) {
            int pkmSize = 64;
            int actualIndex = id - 1;
            int rowGroup = (actualIndex / 15) * 2;
            int colBase = (actualIndex % 15) * 2;

            pkmEnemyNormal.put(id, masterStaticSheet.getSubimage(colBase * pkmSize, rowGroup * pkmSize, pkmSize, pkmSize));
            pkmEnemyShiny.put(id, masterStaticSheet.getSubimage((colBase + 1) * pkmSize, rowGroup * pkmSize, pkmSize, pkmSize));
            pkmPlayerNormal.put(id, masterStaticSheet.getSubimage(colBase * pkmSize, (rowGroup + 1) * pkmSize, pkmSize, pkmSize));
            pkmPlayerShiny.put(id, masterStaticSheet.getSubimage((colBase + 1) * pkmSize, (rowGroup + 1) * pkmSize, pkmSize, pkmSize));
        }

        // --- 2. NẠP ẢNH ĐỘNG LƯỚI (Sprite Sheet Anim) ---
        String formattedId = String.format("%03d", id);
        try {
            URL folderUrl = getClass().getResource("/battle/pokemon/sprite_sheet_anim/");
            if (folderUrl != null) {
                File folder = new File(folderUrl.toURI());
                File[] files = folder.listFiles((dir, name) -> name.startsWith(formattedId + "-"));

                if (files != null) {
                    for (File file : files) {
                        String fileName = file.getName().replace(".png", "");
                        String[] parts = fileName.split("-");

                        if (parts.length == 4) {
                            String side = parts[1];
                            String type = parts[2];
                            int totalFrames = Integer.parseInt(parts[3]);

                            BufferedImage sheet = ImageIO.read(file);
                            SpriteAnim anim = new SpriteAnim(sheet, totalFrames);

                            if (side.equals("front") && type.equals("n")) animEnemyNormal.put(id, anim);
                            else if (side.equals("front") && type.equals("s")) animEnemyShiny.put(id, anim);
                            else if (side.equals("back") && type.equals("n")) animPlayerNormal.put(id, anim);
                            else if (side.equals("back") && type.equals("s")) animPlayerShiny.put(id, anim);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Không có Sprite Sheet lưới cho ID " + id);
        }

        // --- 3. NẠP ẢNH GIF TRUYỀN THỐNG ---
        try {
            URL fN = getClass().getResource("/battle/pokemon/sprite/" + formattedId + "-front-n.gif");
            URL fS = getClass().getResource("/battle/pokemon/sprite/" + formattedId + "-front-s.gif");
            URL bN = getClass().getResource("/battle/pokemon/sprite/" + formattedId + "-back-n.gif");
            URL bS = getClass().getResource("/battle/pokemon/sprite/" + formattedId + "-back-s.gif");

            if (fN != null) gifEnemyNormal.put(id, GameUtils.smoothGif(new ImageIcon(fN).getImage()));
            if (fS != null) gifEnemyShiny.put(id, GameUtils.smoothGif(new ImageIcon(fS).getImage()));
            if (bN != null) gifPlayerNormal.put(id, GameUtils.smoothGif(new ImageIcon(bN).getImage()));
            if (bS != null) gifPlayerShiny.put(id, GameUtils.smoothGif(new ImageIcon(bS).getImage()));
        } catch (Exception e) {
            // Im lặng bỏ qua nếu không có GIF
        }
    }

    public void clearAllSpritesExcept(java.util.List<Integer> keepIds) {
        System.out.println(">>> Bắt đầu xả rác RAM (Giữ lại " + keepIds.size() + " Pokemon trong Party)...");

        cleanMapExcept(pkmEnemyNormal, keepIds);
        cleanMapExcept(pkmEnemyShiny, keepIds);
        cleanMapExcept(pkmPlayerNormal, keepIds);
        cleanMapExcept(pkmPlayerShiny, keepIds);

        cleanMapExcept(gifEnemyNormal, keepIds);
        cleanMapExcept(gifEnemyShiny, keepIds);
        cleanMapExcept(gifPlayerNormal, keepIds);
        cleanMapExcept(gifPlayerShiny, keepIds);

        cleanMapExcept(animEnemyNormal, keepIds);
        cleanMapExcept(animEnemyShiny, keepIds);
        cleanMapExcept(animPlayerNormal, keepIds);
        cleanMapExcept(animPlayerShiny, keepIds);

        // Ép Java thu gom rác ngay lập tức
        System.gc();

        System.out.println(">>> Đã dọn dẹp sạch sẽ RAM!");
    }

    private void cleanMapExcept(Map<Integer, ?> map, java.util.List<Integer> keepIds) {
        map.keySet().removeIf(id -> !keepIds.contains(id));
    }

    public BufferedImage[][] getFollowerSprites(Pokemon p) {
        if (p == null) return null;

        int id = p.base.id;
        String formatId = String.format("%03d", id);
        String type = p.isShiny ? "s" : "n";
        String[] gendersToTry = {"b", "m", "f"};

        BufferedImage sheet = null;
        String pathLoaded = "";

        for (String g : gendersToTry) {
            String path = "/battle/pokemon/sprite_sheet_anim_follower/" + formatId + "-" + g + "-" + type + ".png";
            URL url = getClass().getResource(path);
            if (url != null) {
                try {
                    sheet = GameUtils.loadImage(path);
                    pathLoaded = path;
                    break;
                } catch (Exception e) {
                    System.out.println("Lỗi đọc file: " + path);
                }
            }
        }

        if (sheet == null) {
            System.out.println(">>> LỖI CẢNH BÁO: Không tồn tại file Follower cho ID " + id + " (Đã quét b, m, f)");
            return null;
        }

        System.out.println(">>> Đã Lazy-Load thành công Follower: " + pathLoaded);

        BufferedImage[][] followerFrames = new BufferedImage[4][4];
        int frameW = sheet.getWidth() / 4;
        int frameH = sheet.getHeight() / 4;

        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                followerFrames[row][col] = sheet.getSubimage(col * frameW, row * frameH, frameW, frameH);
            }
        }
        return followerFrames;
    }
}