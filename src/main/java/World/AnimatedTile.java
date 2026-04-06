package World;

import java.awt.image.BufferedImage;

public class AnimatedTile {
    TileManager tm; // Biến lưu trữ cỗ máy mẹ
    int tsId;
    int targetId;
    BufferedImage[] frames;
    int speed;

    int counter = 0;
    int frameIndex = 0;

    public AnimatedTile(TileManager tm, int tsId, int targetId, int speed, BufferedImage[] frames) {
        this.tm = tm;
        this.tsId = tsId;
        this.targetId = targetId;
        this.speed = speed;
        this.frames = frames;
    }

    public void update() {
        counter++;
        if (counter > speed) {
            frameIndex++;
            if (frameIndex >= frames.length) {
                frameIndex = 0;
            }
            counter = 0;
            // Tráo ảnh trực tiếp trong mảng tile tổng của World.TileManager
            tm.tile[tsId][targetId].image = frames[frameIndex];
        }
    }
}