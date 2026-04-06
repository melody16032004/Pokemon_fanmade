package main;

import Entity.Trainer;
import Pokemon.Pokemon;
import utils.GameUtils;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.imageio.ImageIO;

public class DialogManager {
    // =========================================================
    // 1. THÀNH PHẦN HỆ THỐNG & ĐỒ HỌA (CORE & UI ASSETS)
    // =========================================================
    GamePanel gp;
    public BufferedImage dialogBox;
    public BufferedImage dialogOptionBox;
    public BufferedImage pointerRed;
    public BufferedImage pointerBlack;
    public Map<Character, BufferedImage> spriteFontBlack = new HashMap<>();

    // =========================================================
    // 2. TRẠNG THÁI HIỂN THỊ CƠ BẢN (BASIC STATE & DELAYS)
    // =========================================================
    public boolean isActive = false;     // Có đang mở hộp thoại không?
    private String currentDialog = "";   // Chuỗi văn bản thô đang được xử lý
    public int postDialogDelay = 0;      // Độ trễ (chống spam phím) sau khi đóng hộp thoại

    // =========================================================
    // 3. HIỆU ỨNG ĐÁNH CHỮ (TYPEWRITER EFFECT)
    // =========================================================
    private final int TEXT_SPEED = 2;    // Tốc độ nhả chữ (Số frame chờ để nhả 1 chữ)
    private int textSpeedCounter = 0;    // Bộ đếm tốc độ đánh chữ
    private int charIndex = 0;           // Vị trí con trỏ chữ cái đang được in ra
    private int pauseDelayCounter = 0;   // Bộ đếm thời gian nghỉ (dấu chấm, phẩy, xuống dòng)
    private int pointerAnimCounter = 0;  // Bộ đếm hoạt ảnh nảy lên xuống của mũi tên đỏ

    // =========================================================
    // 4. QUẢN LÝ CUỘN TRANG & XUỐNG DÒNG (PAGINATION & WRAPPING)
    // =========================================================
    private List<Integer> lineEnds = new ArrayList<>(); // Lưu vị trí các ký tự xuống dòng (\n)
    private int lineOffset = 0;                         // Dòng hiện tại đang hiển thị ở trên cùng
    private boolean isWaitingForNextPage = false;       // Báo hiệu đang đợi người chơi bấm C để cuộn trang

    // =========================================================
    // 5. ĐỘNG CƠ KỊCH BẢN (SCRIPTING ENGINE & NODE GRAPH)
    // =========================================================
    public Map<String, DialogNode> dialogNodes = new HashMap<>(); // Kho chứa toàn bộ các câu thoại
    public Map<String, String> mapTriggers = new HashMap<>();     // Key: MapID_Col_Row -> Value: Node ID
    public DialogNode currentNode = null;                         // Câu thoại hiện tại đang đọc

    // =========================================================
    // 6. HỆ THỐNG LỰA CHỌN ĐÁP ÁN (CHOICE SYSTEM)
    // =========================================================
    public boolean isChoosing = false;     // Có đang mở bảng chọn Yes/No không?
    public String[] currentOptions = null; // Danh sách các đáp án
    public int currentOptionIndex = 0;     // Vị trí con trỏ đang trỏ vào đáp án nào

    public DialogManager(GamePanel gp) {
        this.gp = gp;
        loadAssets();
        loadInteractions("/guide/interactions.csv");
    }

    private void loadAssets() {
        try {
            dialogBox = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/dialog_box.png")));
            dialogOptionBox = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/dialog_option_box.png")));
            pointerRed = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/script_pointer.png")));
            pointerBlack = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/pointer.png")));

            BufferedImage fontBlack = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/font_black.png")));
            int charW = 6, charH = 11;
            String row0 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ.,";
            String row1 = "abcdefghijklmnopqrstuvwxyz.,";
            String row2 = "0123456789!?MF/\"\"''E-:{}";

            for (int i = 0; i < row0.length(); i++) spriteFontBlack.put(row0.charAt(i), fontBlack.getSubimage(i * charW, 0, charW, charH));
            for (int i = 0; i < row1.length(); i++) spriteFontBlack.put(row1.charAt(i), fontBlack.getSubimage(i * charW, charH, charW, charH));
            for (int i = 0; i < row2.length(); i++) {
                if (row2.charAt(i) != 'M' && row2.charAt(i) != 'F' && row2.charAt(i) != 'E')
                    spriteFontBlack.put(row2.charAt(i), fontBlack.getSubimage(i * charW, 2 * charH, charW, charH));
            }
            spriteFontBlack.put(' ', new BufferedImage(charW, charH, BufferedImage.TYPE_INT_ARGB));

        } catch (Exception e) { e.printStackTrace(); }
    }

    public void loadInteractions(String path) {
        try {
            InputStream is = getClass().getResourceAsStream(path);
            if(is == null) return;
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line;
            br.readLine(); // Bỏ qua Header

            while ((line = br.readLine()) != null) {
                // [NÂNG CẤP] Regex siêu việt: Cắt theo dấu phẩy, nhưng BỎ QUA dấu phẩy nằm trong ngoặc kép
                String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);

                if (parts.length >= 6) {
                    String id = parts[0].trim();
                    String mapId = parts[1].trim();
                    String col = parts[2].trim();
                    String row = parts[3].trim();

                    String text = parts[4].replace("\\n", "\n").trim();
                    if (text.startsWith("\"") && text.endsWith("\"") && text.length() >= 2) {
                        text = text.substring(1, text.length() - 1);
                        text = text.replace("\"\"", "\"");
                    }

                    String nextIdsRaw = parts[5].trim();
                    String[] nextIds = null;
                    if (!nextIdsRaw.isEmpty()) {
                        nextIds = nextIdsRaw.split("\\|"); // Tách các option bằng dấu gạch đứng |
                        for (int i = 0; i < nextIds.length; i++) nextIds[i] = nextIds[i].trim();
                    }

                    // [THÊM MỚI] Đọc cột thứ 7 làm tên người nói (Nếu có)
                    String speakerName = "";
                    if (parts.length >= 7) {
                        speakerName = parts[6].replace("\"", "").trim();
                    }

                    DialogNode node = new DialogNode(id, text, nextIds, speakerName);
                    dialogNodes.put(id, node);

                    // Nếu có tọa độ thì nạp vào Map Trigger để bấm C gọi ra
                    if (!mapId.isEmpty() && !col.isEmpty() && !row.isEmpty()) {
                        String key = mapId + "_" + col + "_" + row;
                        mapTriggers.put(key, id);
                    }
                }
            }
            br.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private String applyWordWrap(String text) {
        int maxWidth = gp.uiWidth - (gp.tileSize * 2);
        int fontScale = gp.scale + 1;

        StringBuilder wrappedText = new StringBuilder();
        String[] manualLines = text.split("\n");

        for (int i = 0; i < manualLines.length; i++) {
            String[] words = manualLines[i].split(" ");
            int currentLineWidth = 0;

            for (String word : words) {
                int wordWidth = 0;
                for (char c : word.toCharArray()) {
                    BufferedImage charImg = spriteFontBlack.get(c);
                    int charW = (charImg != null) ? charImg.getWidth() : 6;
                    wordWidth += (charW * fontScale) + 2;
                }
                int spaceWidth = (6 * fontScale) + 2;

                if (currentLineWidth + wordWidth > maxWidth && currentLineWidth > 0) {
                    wrappedText.append("\n").append(word).append(" ");
                    currentLineWidth = wordWidth + spaceWidth;
                } else {
                    wrappedText.append(word).append(" ");
                    currentLineWidth += wordWidth + spaceWidth;
                }
            }

            if (wrappedText.length() > 0 && wrappedText.charAt(wrappedText.length() - 1) == ' ') {
                wrappedText.setLength(wrappedText.length() - 1);
            }
            if (i < manualLines.length - 1) {
                wrappedText.append("\n");
            }
        }
        return wrappedText.toString();
    }

    // =========================================================
    // HÀM KHỞI ĐỘNG HỘI THOẠI TỪ TỌA ĐỘ MAP
    // =========================================================
    public boolean startDialogByKey(int mapId, int col, int row) {
        String key = mapId + "_" + col + "_" + row;
        if (mapTriggers.containsKey(key)) {
            startDialogNode(mapTriggers.get(key));
            return true; // Bắt được tương tác thành công
        }
        return false;
    }

    // Khởi động hội thoại theo ID của Node
    public void startDialogNode(String nodeId) {
        currentNode = dialogNodes.get(nodeId);
        if (currentNode == null) return;

        isActive = true;
        currentDialog = applyWordWrap(currentNode.text);

        isChoosing = false;
        currentOptions = null;
        currentOptionIndex = 0;

        lineEnds.clear();
        for (int i = 0; i < currentDialog.length(); i++) {
            if (currentDialog.charAt(i) == '\n') lineEnds.add(i);
        }
        lineEnds.add(currentDialog.length());

        charIndex = 0;
        lineOffset = 0;
        isWaitingForNextPage = false;
        pointerAnimCounter = 0;

        gp.keyH.cPressed = false;
        gp.keyH.upPressed = false;
        gp.keyH.downPressed = false;
    }

    // (Giữ lại hàm cũ để gọi thủ công NPC nếu cần)
    public void startDialog(String text) {
        DialogNode tempNode = new DialogNode("temp", text, null, "");
        dialogNodes.put("temp", tempNode);
        startDialogNode("temp");
    }

    // [THÊM MỚI] Hàm gọi thoại thủ công CÓ TÊN
    public void startDialog(String text, String speakerName) {
        DialogNode tempNode = new DialogNode("temp", text, null, speakerName);
        dialogNodes.put("temp", tempNode);
        startDialogNode("temp");
    }

    public void update() {
        if (postDialogDelay > 0) {
            postDialogDelay--;
        }

        if (!isActive) return;

        pointerAnimCounter++;

        // 1. TRẠNG THÁI CHỜ CUỘN TRANG (Đã hiện đủ 2 dòng)
        if (isWaitingForNextPage) {
            if (gp.keyH.cPressed) {
                gp.keyH.cPressed = false;
                isWaitingForNextPage = false;
                lineOffset++;
                charIndex++;
            }
            return;
        }

        // 2. TRẠNG THÁI ĐANG CHẠY CHỮ
        if (charIndex < currentDialog.length()) {
            // [THÊM MỚI] NẾU ĐANG BỊ BẮT NGHỈ (PAUSE) THÌ ĐẾM NGƯỢC
            if (pauseDelayCounter > 0) {
                pauseDelayCounter--;

                // Vẫn cho phép bấm C để skip thời gian nghỉ
                if (gp.keyH.cPressed) {
                    gp.keyH.cPressed = false;
                    pauseDelayCounter = 0; // Hủy bỏ ngay lập tức thời gian nghỉ
                }
                return; // Ngừng vòng lặp tại đây, không in thêm chữ mới
            }

            textSpeedCounter++;
            if (textSpeedCounter >= TEXT_SPEED) {
                charIndex++;
                textSpeedCounter = 0;

                // Kiểm tra ký tự vừa mới được in ra
                if (charIndex < currentDialog.length()) {
                    char justPrintedChar = currentDialog.charAt(charIndex - 1);

                    // =======================================================
                    // [THÊM MỚI] GÁN THỜI GIAN NGHỈ (DELAY) DỰA VÀO KÝ TỰ
                    // =======================================================
                    if (justPrintedChar == '\n') {
                        // Nghỉ khá lâu khi xuống dòng (khoảng nửa giây - 30 frames)
                        pauseDelayCounter = 30;
                    } else if (justPrintedChar == '.' || justPrintedChar == '!' || justPrintedChar == '?') {
                        // Nghỉ vừa khi hết một câu
                        pauseDelayCounter = 15;
                    } else if (justPrintedChar == ',') {
                        // Nghỉ nhẹ khi gặp dấu phẩy
                        pauseDelayCounter = 8;
                    }

                    // XỬ LÝ CHUYỂN TRANG (ĐỢI BẤM PHÍM) NHƯ CŨ
                    if (currentDialog.charAt(charIndex) == '\n') {
                        int currentLine = 0;
                        for (int i = 0; i < charIndex; i++) {
                            if (currentDialog.charAt(i) == '\n') currentLine++;
                        }
                        if (currentLine == lineOffset + 1) {
                            isWaitingForNextPage = true;
                            pauseDelayCounter = 0; // Nếu phải đợi cuộn trang thì xóa sạch thời gian nghỉ
                        }
                    }
                }
            }

            if (gp.keyH.cPressed) {
                gp.keyH.cPressed = false;
                int targetIndex = currentDialog.length();
                if (lineOffset + 1 < lineEnds.size()) {
                    targetIndex = lineEnds.get(lineOffset + 1);
                }
                charIndex = targetIndex;
                if (charIndex < currentDialog.length()) isWaitingForNextPage = true;
            }
        }
        // 3. ĐÃ HIỂN THỊ XONG TOÀN BỘ TEXT
        else {
            if (currentNode.nextIds != null && currentNode.nextIds.length > 0) {
                if (currentNode.nextIds.length == 1) {
                    // Hội thoại nối tiếp (Chờ bấm C để sang câu tiếp theo)
                    if (gp.keyH.cPressed) {
                        gp.keyH.cPressed = false;
                        startDialogNode(currentNode.nextIds[0]);
                    }
                } else {
                    // Có nhiều hơn 1 NextID -> Bật chế độ Chọn Đáp Án
                    if (!isChoosing) {
                        isChoosing = true;
                        currentOptionIndex = 0;
                        currentOptions = new String[currentNode.nextIds.length];
                        for (int i = 0; i < currentNode.nextIds.length; i++) {
                            DialogNode optNode = dialogNodes.get(currentNode.nextIds[i]);
                            currentOptions[i] = (optNode != null) ? optNode.text : "???";
                        }
                    } else {
                        // Di chuyển con trỏ lên xuống
                        if (gp.keyH.upPressed) {
                            currentOptionIndex--;
                            if (currentOptionIndex < 0) currentOptionIndex = currentOptions.length - 1;
                            gp.keyH.upPressed = false;
                        }
                        if (gp.keyH.downPressed) {
                            currentOptionIndex++;
                            if (currentOptionIndex >= currentOptions.length) currentOptionIndex = 0;
                            gp.keyH.downPressed = false;
                        }
                        // Chọn đáp án
                        if (gp.keyH.cPressed) {
                            gp.keyH.cPressed = false;
                            String chosenOptId = currentNode.nextIds[currentOptionIndex];
                            DialogNode chosenOptNode = dialogNodes.get(chosenOptId);

                            // Load câu trả lời (kết quả của đáp án đó)
                            if (chosenOptNode != null && chosenOptNode.nextIds != null && chosenOptNode.nextIds.length > 0) {
                                startDialogNode(chosenOptNode.nextIds[0]);
                            } else {
                                isActive = false;
                            }
                        }
                    }
                }
            } else {
                // Không có NextID -> Bấm C để kết thúc
                if (gp.keyH.cPressed) {
                    isActive = false;
                    gp.keyH.cPressed = false;

                    // [THÊM MỚI] Gọi hàm check sự kiện và truyền ID của câu thoại vừa kết thúc vào
                    checkPostDialogEvent(currentNode.id);
                }
            }
        }
    }

    public void draw(Graphics2D g2) {
        if (!isActive) return;

        int boxWidth = gp.uiWidth;
        int boxHeight = gp.tileSize * 4;
        int drawX = 0;
        int drawY = gp.uiHeight - boxHeight;

        g2.drawImage(dialogBox, drawX, drawY, boxWidth, boxHeight, null);

        int textX = drawX + gp.tileSize;
        int textY = drawY + gp.tileSize;

        int currentX = textX;
        int currentY = textY;
        int fontScale = gp.scale + 1;

        int startIndex = (lineOffset == 0) ? 0 : lineEnds.get(lineOffset - 1) + 1;
        String visibleText = currentDialog.substring(startIndex, charIndex);

        for (int i = 0; i < visibleText.length(); i++) {
            char c = visibleText.charAt(i);

            if (c == '\n') {
                currentX = textX;
                currentY += 15 * fontScale;
                continue;
            }

            BufferedImage charImage = spriteFontBlack.get(c);
            if (charImage != null) {
                g2.drawImage(charImage, currentX, currentY, charImage.getWidth() * fontScale, charImage.getHeight() * fontScale, null);
                currentX += charImage.getWidth() * fontScale + 2;
            }
        }

        // VẼ MŨI TÊN ĐỎ (Chỉ vẽ nếu đang không chọn đáp án)
        if (!isChoosing && (isWaitingForNextPage || (charIndex >= currentDialog.length() && (currentNode.nextIds == null || currentNode.nextIds.length <= 1)))) {
            if (pointerRed != null) {
                int bounceOffset = (pointerAnimCounter % 40 < 20) ? 0 : 4;
                int pWidth = pointerRed.getWidth() * fontScale;
                int pHeight = pointerRed.getHeight() * fontScale;

                int pX = currentX + 5;
                int pY = currentY + (11 * fontScale) / 2 - (pHeight / 2) + 2 - 4;

                g2.drawImage(pointerRed, pX, pY + bounceOffset, pWidth, pHeight, null);
            }
        }

        // VẼ BẢNG CHỌN ĐÁP ÁN (CO DÃN LINH HOẠT)
        if (isChoosing && currentOptions != null) {

            int pWidth = (pointerBlack != null) ? (pointerBlack.getWidth() * fontScale) : 20;
            int pHeight = (pointerBlack != null) ? (pointerBlack.getHeight() * fontScale) : 20;

            // 1. Tính toán độ rộng lớn nhất của các đáp án
            int maxTextWidth = 0;
            for (String opt : currentOptions) {
                int w = 0;
                for (char c : opt.toCharArray()) {
                    BufferedImage ci = spriteFontBlack.get(c);
                    w += ((ci != null ? ci.getWidth() : 6) * fontScale) + 2;
                }
                if (w > maxTextWidth) maxTextWidth = w;
            }

            // 2. Co dãn Kích thước bảng (Width theo chữ, Height theo số lượng câu)
            int optBoxW = maxTextWidth + pWidth + 40; // Lề trái cho con trỏ + lề phải
            int lineSpacing = 36; // Khoảng cách giữa các dòng
            int optBoxH = (currentOptions.length * lineSpacing) + 30; // Padding trên dưới

            // 3. Vị trí vẽ (Góc dưới cùng bên phải)
            int optBoxX = gp.uiWidth - optBoxW - 60;
            int optBoxY = drawY - optBoxH - 5;

            // VẼ ẢNH KHUNG CHỌN
            if (dialogOptionBox != null) {
                g2.drawImage(dialogOptionBox, optBoxX, optBoxY, optBoxW, optBoxH, null);
            } else {
                drawOptionWindow(g2, optBoxX, optBoxY, optBoxW, optBoxH); // Fallback
            }

            // 4. Tọa độ chữ chuẩn xác
            int optTextX = optBoxX + pWidth + 55; // Lùi vào nhường chỗ cho mũi tên
            int optTextY = optBoxY + 30; // Cắt lề trên cho dòng đầu tiên

            for (int i = 0; i < currentOptions.length; i++) {
                String opt = currentOptions[i];
                int currX = optTextX;

                int currentLineY = optTextY + (i * (lineSpacing/2 + 9));

                // Vẽ từng chữ cái của Đáp án
                for (char c : opt.toCharArray()) {
                    BufferedImage ci = spriteFontBlack.get(c);
                    if (ci != null) {
                        g2.drawImage(ci, currX, currentLineY, ci.getWidth() * 2, ci.getHeight() * 2, null);
                        currX += ci.getWidth() * 2;
                    }
                }

                // Vẽ con trỏ màu đen bên cạnh
                if (i == currentOptionIndex && pointerBlack != null) {
                    g2.drawImage(pointerBlack, optTextX - pWidth, currentLineY, pWidth/2, pHeight/2, null);
                }
            }
        }

        // =========================================================
        // VẼ BẢNG TÊN NGƯỜI NÓI (CỐ ĐỊNH Ở GÓC TRÁI)
        // =========================================================
        if (currentNode != null && currentNode.speakerName != null && !currentNode.speakerName.isEmpty()) {
            // 1. Tính toán độ dài của tên
            int nameWidth = 0;
            for (char c : currentNode.speakerName.toCharArray()) {
                BufferedImage ci = spriteFontBlack.get(c);
                nameWidth += ((ci != null ? ci.getWidth() : 6) * fontScale) + 2;
            }

            // 2. Kích thước bảng tên
            int nameBoxW = nameWidth + gp.tileSize;
            int nameBoxH = (16 * fontScale) + 12;

            // 3. Vị trí bảng tên
            // [ĐÃ SỬA LỖI] Khóa cứng ở lề trái (Cách lề 10 pixel), không bị bảng Option đẩy văng nữa!
            int nameBoxX = 10;
            int nameBoxY = drawY - nameBoxH - 8;

            // 4. Vẽ khung
            drawOptionWindow(g2, nameBoxX, nameBoxY, nameBoxW, nameBoxH);

            // 5. Vẽ chữ
            int nameTextX = nameBoxX + (gp.tileSize / 2);
            int nameTextY = nameBoxY + 15;

            int currX = nameTextX;
            for (char c : currentNode.speakerName.toCharArray()) {
                BufferedImage ci = spriteFontBlack.get(c);
                if (ci != null) {
                    g2.drawImage(ci, currX, nameTextY, ci.getWidth() * fontScale, ci.getHeight() * fontScale, null);
                    currX += ci.getWidth() * fontScale + 2;
                }
            }
        }
    }

    // =========================================================
    // HÀM VẼ KHUNG LỰA CHỌN (CUSTOM WINDOW) ĐỒNG BỘ VỚI DIALOG
    // =========================================================
    private void drawOptionWindow(Graphics2D g2, int x, int y, int width, int height) {
        // 1. Vẽ nền trắng bo góc
        g2.setColor(GameUtils.getColor(255, 255, 255, 245)); // Trắng đục, hơi trong suốt nhẹ
        g2.fillRoundRect(x, y, width, height, 15, 15);

        // 2. Vẽ viền ngoài cùng (Đen/Xám đậm để nổi bật)
        g2.setColor(GameUtils.getColor(60, 60, 60));
        g2.setStroke(new BasicStroke(4));
        g2.drawRoundRect(x + 2, y + 2, width - 4, height - 4, 12, 12);

        // 3. Vẽ viền trong (Đỏ nhạt/Cam - Copy y xì tone màu của dialogBox gốc)
//        g2.setColor(GameUtils.getColor(220, 100, 100));
//        g2.setStroke(new BasicStroke(3));
//        g2.drawRoundRect(x + 6, y + 6, width - 12, height - 12, 8, 8);
    }

    // =========================================================
    // HÀM XỬ LÝ SỰ KIỆN SAU KHI ĐÓNG HỘP THOẠI
    // =========================================================
    public void checkPostDialogEvent(String dialogId) {
        // [THÊM MỚI] Đặt delay mặc định 15 frame (khoảng 0.25s) cho mọi loại hội thoại chống kẹt phím
        postDialogDelay = 15;

        // =======================================================
        // [THÊM MỚI] LUÔN TẮT CỜ MỤC TIÊU CHUỘT NẾU CÓ THOẠI VỪA ĐÓNG
        // (Áp dụng cho cái thoại báo lỗi "There is no path")
        // =======================================================
        if (gp.pathFinder.showTarget && !gp.player.onPath) {
            gp.pathFinder.showTarget = false;
        }

        if (dialogId != null && dialogId.equals("heal_yes")) {
            for (Entity.NPC npc : gp.npcM.npcs) {
                if (npc.cutType == 1) {
                    npc.isBowing = true;
                    npc.bowCounter = 0;
                }
            }

            // [THÊM MỚI] Ghi đè delay thành 50 frame (khoảng 0.8s) để chờ Y tá cúi chào xong
            postDialogDelay = 50;
            System.out.println(">>> Đã hồi máu toàn bộ Pokemon thành công!");
            // =======================================================
            // [CẬP NHẬT] GỌI HÀM HỒI MÁU THẬT SỰ TỪ CLASS PARTY
            // =======================================================
            gp.player.party.healAll();
            gp.player.updateCheckpoint();
        }

        // =======================================================
        // [THÊM MỚI] KIỂM TRA XEM CÓ PHẢI LÀ TRAINER RỦ ĐÁNH NHAU KHÔNG
        // =======================================================
        if (dialogId != null && gp.trainerM.trainers.containsKey(dialogId)) {
            Trainer enemyTrainer = gp.trainerM.trainers.get(dialogId);

            // Nếu Trainer này chưa bị đánh bại -> KÉO VÀO TRẬN ĐẤU!
            if (!enemyTrainer.isDefeated) {
                // Reset máu cho team địch để mỗi lần đánh nhau tụi nó đều đầy máu (phòng hờ)
                for (Pokemon p : enemyTrainer.party) {
                    if (p != null) p.currentHp = p.maxHp;
                }

                System.out.println(">>> Vào trận đấu với Trainer: " + enemyTrainer.name);
                gp.battleM.setupTrainerBattle(enemyTrainer);

                // Kéo dài delay một chút để màn hình có thời gian chuyển cảnh (Transition)
                postDialogDelay = 30;
            }
        }
    }
}