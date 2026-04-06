package Battle;

import utils.GameUtils;

import java.awt.Color;

public class DamagePopup {
    public float x, y;
    public float velX, velY; // Vận tốc bay (Để làm hiệu ứng vòi phun)
    public int damage;
    public int lifeTime = 0;
    public int maxLife = 50;
    public boolean isCrit;
    public boolean isHeal;

    // Các thuộc tính hiển thị động
    public int fontSize;
    public Color mainColor;
    public Color outlineColor;

    public DamagePopup(int x, int y, int damage, boolean isCrit, boolean isHeal) {
        this.x = x;
        this.y = y;
        this.damage = damage;
        this.isCrit = isCrit;
        this.isHeal = isHeal;

        // Vận tốc ngẫu nhiên: Văng nhẹ sang trái/phải và nảy vọt lên trên
        this.velX = (float) (Math.random() * 4 - 2);
        this.velY = -7f; // Lực nảy ban đầu

        setupVisuals();
    }

    // Hàm tự động phân loại sát thương để đổi màu và kích thước
    private void setupVisuals() {
        if (isHeal) {
            fontSize = Math.min(45, 30 + (damage / 5)); // Bơm máu nhiều thì chữ to hơn chút
            mainColor = GameUtils.getColor(100, 255, 100);       // Xanh lá sáng
            outlineColor = GameUtils.getColor(0, 100, 0);        // Viền xanh lá đậm
        } else {
            // Phân cấp sát thương (Damage Tiers)
            if (damage < 20) {
                fontSize = 28; // Nhỏ
                mainColor = GameUtils.getColor(240, 240, 240); // Trắng
                outlineColor = GameUtils.getColor(50, 50, 50); // Viền xám đen
                velY = -5f; // Nảy nhẹ thôi
            }
            else if (damage <= 50) {
                fontSize = 38; // Vừa
                mainColor = GameUtils.getColor(255, 220, 50);  // Vàng
                outlineColor = GameUtils.getColor(150, 60, 0); // Viền cam đậm
            }
            else if (damage <= 100) {
                fontSize = 50; // To
                mainColor = GameUtils.getColor(255, 100, 0);   // Cam Đỏ
                outlineColor = GameUtils.getColor(100, 0, 0);  // Viền đỏ mận
            }
            else { // Damage > 100 (SÁT THƯƠNG KHỦNG BỐ)
                fontSize = 65; // Khổng lồ
                mainColor = GameUtils.getColor(255, 50, 255);  // Tím hồng dạ quang
                outlineColor = GameUtils.getColor(50, 0, 100); // Viền tím đen
                velY = -9f; // Nảy cực mạnh vọt lên cao!
            }

            // Chí mạng (Critical) ghi đè toàn bộ: Phóng to thêm và chói lóa
            if (isCrit) {
                fontSize += 15; // To hơn bình thường 15 size
                mainColor = GameUtils.getColor(255, 255, 0);   // Vàng chói rực
                outlineColor = Color.RED;             // Viền đỏ máu
            }
        }
    }
}