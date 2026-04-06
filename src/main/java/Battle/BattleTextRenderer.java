package Battle;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Map;

public class BattleTextRenderer {
    BattleAssets assets;

    public BattleTextRenderer(BattleAssets assets) {
        this.assets = assets;
    }

    public void drawCustomText(Graphics2D g2, String text, int x, int y, float scale, boolean isBlackFont, Color fallbackColor) {
        // Cắt toàn bộ text hiện tại thành các dòng riêng biệt
        String[] lines = text.split("\n", -1);

        // [CÔNG NGHỆ CUỘN]: Bất kể text dài bao nhiêu, chỉ lấy TỐI ĐA 2 DÒNG CUỐI CÙNG để vẽ!
        int startLine = Math.max(0, lines.length - 2);

        int currentY = y;
        int letterSpacing = (int) (0.0f * scale);
        int spaceWidth = (int) (4 * scale);
        Map<Character, BufferedImage> currentFontMap = (isBlackFont && !assets.spriteFontBlack.isEmpty()) ? assets.spriteFontBlack : assets.spriteFontWhite;

        for (int l = startLine; l < lines.length; l++) {
            String line = lines[l];
            int currentX = x;

            for (int i = 0; i < line.length(); i++) {
                char c = line.charAt(i);
                if (c == ' ') { currentX += spaceWidth; continue; }

                if (currentFontMap.containsKey(c)) {
                    BufferedImage img = currentFontMap.get(c);
                    int w = (int) (img.getWidth() * scale);
                    int h = (int) (img.getHeight() * scale);
                    g2.drawImage(img, currentX, currentY, w, h, null);
                    currentX += w + letterSpacing;
                } else {
                    int fontSize = Math.max(1, (int) (10 * scale));
                    g2.setFont(new Font("Arial", Font.BOLD, fontSize));
                    g2.setColor(fallbackColor);
                    g2.drawString(String.valueOf(c), currentX, currentY + (int) (8 * scale));
                    currentX += g2.getFontMetrics().charWidth(c) + letterSpacing;
                }
            }
            currentY += (int) (18 * scale);
        }
    }

    // Hàm phụ đo chiều rộng chữ giúp Wrap siêu chuẩn
    private int getStringWidth(Graphics2D g2, String text, float scale, int letterSpacing) {
        int width = 0;
        for (int k = 0; k < text.length(); k++) {
            char c = text.charAt(k);
            if (assets.spriteFontWhite.containsKey(c)) {
                width += (int)(assets.spriteFontWhite.get(c).getWidth() * scale) + letterSpacing;
            } else {
                width += g2.getFontMetrics().charWidth(c) + letterSpacing;
            }
        }
        return width;
    }

    public String calculateWrap(Graphics2D g2, String text, float scale, int maxWidth) {
        if (text == null || text.isEmpty()) return "";
        String[] words = text.split(" ");
        StringBuilder result = new StringBuilder();
        int currentX = 0;
        int letterSpacing = (int) (0.0f * scale);
        int spaceWidth = (int) (4 * scale);

        for (int i = 0; i < words.length; i++) {
            String word = words[i];

            if (word.contains("\n")) {
                String[] splitByNewLine = word.split("\n", -1);
                for (int j = 0; j < splitByNewLine.length; j++) {
                    String subWord = splitByNewLine[j];
                    int subWordWidth = getStringWidth(g2, subWord, scale, letterSpacing);

                    if (currentX + subWordWidth > maxWidth && currentX > 0) {
                        result.append("\n").append(subWord);
                        currentX = subWordWidth;
                    } else {
                        result.append(subWord);
                        currentX += subWordWidth;
                    }

                    if (j < splitByNewLine.length - 1) {
                        result.append("\n");
                        currentX = 0;
                    }
                }
                if (i < words.length - 1) { result.append(" "); currentX += spaceWidth; }
                continue;
            }

            int wordWidth = getStringWidth(g2, word, scale, letterSpacing);

            if (currentX + wordWidth > maxWidth && currentX > 0) {
                result.append("\n").append(word);
                currentX = wordWidth + ((i < words.length - 1) ? spaceWidth : 0);
            } else {
                result.append(word);
                currentX += wordWidth + ((i < words.length - 1) ? spaceWidth : 0);
            }
            if (i < words.length - 1) result.append(" ");
        }
        return result.toString();
    }
}