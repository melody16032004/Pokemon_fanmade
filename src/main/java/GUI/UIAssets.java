package GUI;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javax.imageio.ImageIO;

public class UIAssets {
    // Kho chứa các mảnh cắt GUI
    public Map<String, BufferedImage> atlas = new HashMap<>();

    public Map<String, Font> fonts = new HashMap<>();

    public UIAssets() {
        loadAtlas("/guide/monster_info_atlas.csv"); // Đường dẫn tới file CSV
        loadAtlas("/guide/user_interface_atlas.csv"); // Đường dẫn tới file CSV
        loadAtlas("/guide/main_atlas.csv"); // Đường dẫn tới file CSV
        loadAtlas("/guide/tooltip_bubble_atlas.csv");
        loadAtlas("/guide/battle_hud_atlas.csv");
        loadAtlas("/guide/main_hud_atlas.csv");
        loadAtlas("/guide/pc_slot_atlas.csv");
        loadAtlas("/guide/shiny_atlas.csv");

        loadFont("DejaVu", "/res/gui/font/DejaVuLGCSans.ttf");
        loadFont("Noto-Bold", "/res/gui/font/NotoSans-Bold.ttf");
        loadFont("Noto-Medium", "/res/gui/font/NotoSans-Medium.ttf");
        loadFont("Noto-Black", "/res/gui/font/NotoSans-SemiCondensedBlack.ttf");
        // File .ttc (TrueType Collection) Java vẫn đọc được bằng hằng số TRUETYPE_FONT
        loadFont("NotoCJK-Bold", "/res/gui/font/NotoSansCJK-Bold.ttc");
        loadFont("NotoCJK-Medium", "/res/gui/font/NotoSansCJK-Medium.ttc");
        loadFont("Roboto-Medium", "/res/gui/font/Roboto-Medium.ttf");
        loadFont("Roboto-Bold", "/res/gui/font/Roboto-Bold.ttf");
        loadFont("Roboto-ExtraBold", "/res/gui/font/Roboto-ExtraBold.ttf");
        loadFont("Roboto-Black", "/res/gui/font/Roboto-Black.ttf");
        loadFont("Roboto-Regular", "/res/gui/font/Roboto-Regular.ttf");
        loadFont("Roboto-Light", "/res/gui/font/Roboto-Light.ttf");
//        loadFont("Battle", "/gui/font/battle.ttf");
    }

    private void loadFont(String key, String path) {
        try {
            InputStream is = getClass().getResourceAsStream(path);
            if (is == null) {
                System.out.println("⚠️ Cảnh báo: Không tìm thấy file font tại " + path);
                return;
            }
            // Mặc định load font size 12, lúc nào xài sẽ scale lên sau
            Font customFont = Font.createFont(Font.TRUETYPE_FONT, is);
            fonts.put(key, customFont);
            System.out.println(">>> Đã nạp xong Font: " + key);
        } catch (Exception e) {
            System.out.println("❌ Lỗi khi nạp font " + key);
            e.printStackTrace();
        }
    }

    public Font getFont(String key, float size) {
        Font f = fonts.get(key);
        if (f != null) {
            return f.deriveFont(size); // Scale font lên đúng size sếp cần
        }
        // Nếu sếp gõ sai tên font, nó tự động trả về Arial chữa cháy
        return new Font("Arial", Font.PLAIN, (int)size);
    }

    private void loadAtlas(String csvPath) {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(Objects.requireNonNull(getClass().getResourceAsStream(csvPath))));

            // Đọc dòng 1: Bỏ qua Header (Tên_Icon,X,Y,Width,Height)
            br.readLine();

            // Đọc dòng 2: Lấy đường dẫn file ảnh (/res/gui/monster-info.png)
            String imagePath = br.readLine().trim();
            BufferedImage spriteSheet = ImageIO.read(getClass().getResourceAsStream(imagePath));

            // Đọc từ dòng 3 trở đi để cắt ảnh
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue; // Bỏ qua dòng trống

                String[] data = line.split(",");
                if (data.length >= 5) {
                    String name = data[0].trim();
                    int x = Integer.parseInt(data[1].trim());
                    int y = Integer.parseInt(data[2].trim());
                    int w = Integer.parseInt(data[3].trim());
                    int h = Integer.parseInt(data[4].trim());

                    // Cắt và lưu vào kho Atlas
                    atlas.put(name, spriteSheet.getSubimage(x, y, w, h));
                }
            }
            br.close();
            System.out.println("Đã nạp xong UI Atlas từ: " + csvPath);

        } catch (Exception e) {
            System.out.println("Lỗi nạp UI Atlas!");
            e.printStackTrace();
        }
    }
}