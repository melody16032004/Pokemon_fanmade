package World;

import java.awt.image.BufferedImage;

public class Tile {
    public BufferedImage image; // Ảnh của ô đất (nếu có)
    public boolean collision = false; // Có bị chặn lại không (vách đá, cây...)
}