package GUI;

import main.GamePanel;
import utils.GameUtils;
import java.awt.*;

public class TooltipUI {

    public static void drawIconTooltip(Graphics2D g2, GamePanel gp, String text, int mouseX, int mouseY) {
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(gp.uiAssets.getFont("Noto-Bold", 12f));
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
}