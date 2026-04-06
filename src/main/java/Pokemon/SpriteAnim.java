package Pokemon;

import java.awt.image.BufferedImage;

public class SpriteAnim {
    public BufferedImage[] frames;

    // ĐỔI SANG SỐ THỰC: Cho phép chuyển frame mượt mà và vượt giới hạn
    public double currentFrame = 0;

    // =======================================================
    // HỆ SỐ TỐC ĐỘ (ANIMATION SPEED)
    // 1.0 = Tốc độ chuẩn 60 FPS (Mỗi tick nhảy 1 frame)
    // 1.5 = Nhanh gấp rưỡi (90 FPS)
    // 2.0 = Nhanh gấp đôi (120 FPS)
    // 0.5 = Chậm bằng một nửa (30 FPS)
    // =======================================================
    public double animationSpeed = 0.6;

    public SpriteAnim(BufferedImage spriteSheet, int totalFrames) {
        this.frames = new BufferedImage[totalFrames];

        // ==========================================
        // CỐ ĐỊNH 7 CỘT THEO ĐÚNG CHUẨN CỦA PISKEL
        // ==========================================
        int columns = 7;

        // Tự động tính số hàng (VD: 45 frame / 7 cột = 7 hàng)
        // Dùng Math.ceil để làm tròn lên
        int rows = (int) Math.ceil((double) totalFrames / columns);

        int frameWidth = spriteSheet.getWidth() / columns;
        int frameHeight = spriteSheet.getHeight() / rows;

        int frameIndex = 0;

        // Quét từng hàng từ trên xuống
        for (int y = 0; y < rows; y++) {
            // Quét từng cột từ trái sang
            for (int x = 0; x < columns; x++) {

                // LÁ CHẮN THÉP: Đủ frame thì dừng, bỏ qua các ô trống thừa
                if (frameIndex >= totalFrames) break;

                // Cắt ảnh
                frames[frameIndex] = spriteSheet.getSubimage(x * frameWidth, y * frameHeight, frameWidth, frameHeight);
                frameIndex++;
            }
        }
    }

    public void update() {
        currentFrame += animationSpeed;
        if (currentFrame >= frames.length) {
            currentFrame = 0;
        }
    }

    public BufferedImage getCurrentFrame() {
        return frames[(int) currentFrame];
    }
}