package main;

import utils.GameConfig;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener {
    // =========================================================
    // 1. THÀNH PHẦN HỆ THỐNG (CORE SYSTEM)
    // =========================================================
    GamePanel gp; // Liên kết với GamePanel để điều khiển các trạng thái game

    // =========================================================
    // 2. PHÍM ĐIỀU HƯỚNG (D-PAD / MOVEMENT KEYS)
    // =========================================================
    public boolean upPressed, downPressed, leftPressed, rightPressed;

    // =========================================================
    // 3. PHÍM HÀNH ĐỘNG (ACTION BUTTONS: A / B / SELECT)
    // =========================================================
    public boolean cPressed;     // Nút Chọn / Tương tác (Tương đương nút A)
    public boolean xPressed;     // Nút Hủy / Quay lại (Tương đương nút B)
    public boolean spacePressed; // Nút chức năng phụ (Ví dụ: Mở Menu, Lên xe đạp...)
    public boolean enterPressed;
    public boolean cancelPressed;

    // =========================================================
    // 4. KIỂM SOÁT TRẠNG THÁI & CHỐNG SPAM (KEY LOCKS & TOGGLES)
    // =========================================================
    // --- Nút C (Confirm) ---
    private boolean cReady = true; // Ổ khóa: Bắt buộc người chơi phải nhả phím C ra mới được bấm tiếp

    // --- Nút X (Cancel / Running Shoes) ---
    public boolean runToggled = GameConfig.getBoolean("player_is_running", false); // Trạng thái: Đang đi bộ (False) hay đang chạy nhanh (True)
    private boolean xReady = true;     // Ổ khóa: Chống việc đè phím X làm trạng thái chạy bị bật/tắt liên tục

    // Constructor để nhận main.GamePanel truyền vào
    public KeyHandler(GamePanel gp) {
        this.gp = gp;
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // Không dùng
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        // 1. CÁC PHÍM HỆ THỐNG/DEBUG HOẠT ĐỘNG MỌI LÚC (Nên để trên cùng)
        if (code == KeyEvent.VK_SPACE) spacePressed = true;
        if (code == KeyEvent.VK_1) gp.eManager.dayNightEnabled = !gp.eManager.dayNightEnabled;
        if (code == KeyEvent.VK_2) gp.eManager.weatherEnabled = !gp.eManager.weatherEnabled;
        if (code == KeyEvent.VK_3) gp.battleM.uiDebugger.isActive = !gp.battleM.uiDebugger.isActive;
        if (code == KeyEvent.VK_4) gp.eManager.showHitbox = !gp.eManager.showHitbox;
        if (code == KeyEvent.VK_5) {
            gp.eManager.showGrid = !gp.eManager.showGrid;

            // Nếu người chơi vừa TẮT Lưới -> Hủy ngay mọi đường đi chuột hiện tại!
            if (!gp.eManager.showGrid) {
                if (gp.pathFinder != null) {
                    gp.pathFinder.pathList.clear();      // Xóa đường đi thật
                    gp.pathFinder.hoverPathList.clear(); // Xóa đường đi xem trước
                }
                gp.player.autoWalking = false; // Bắt nhân vật đứng lại
            }
        }
        if (code == KeyEvent.VK_6) {
            gp.showSystemInfo = !gp.showSystemInfo;
        }

        // 2. NẾU ĐANG TRONG TRẬN THÌ ĐIỀU KHIỂN MENU BATTLE
        if (gp.battleM.inBattle) {
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) gp.battleM.movePointer("up");
            if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) gp.battleM.movePointer("down");
            if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) gp.battleM.movePointer("left");
            if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) gp.battleM.movePointer("right");

            // XỬ LÝ NÚT CHỌN VÀ HỦY TRONG TRẬN
            if (code == KeyEvent.VK_C || code == KeyEvent.VK_ENTER) {
                // Chỉ nhận lệnh nếu phím đang sẵn sàng (chưa bị đè)
                if (cReady) {
                    enterPressed = true; // [THÊM] Bật cờ Confirm cho UI Renderer đọc
                    gp.battleM.selectAction(); // C: Chọn / Tiếp tục thoại
                    cReady = false; // Lập tức khóa phím!
                }
            }
            if (code == KeyEvent.VK_X || code == KeyEvent.VK_ESCAPE) {
                cancelPressed = true; // [THÊM] Bật cờ Cancel cho UI Renderer đọc
                gp.battleM.cancelAction(); // X: Hủy / Quay lại Menu
            }

            // Khóa phím di chuyển của Entity.Player
            upPressed = false; downPressed = false; leftPressed = false; rightPressed = false;
            cPressed = false; // Đảm bảo trạng thái phím C của Map cũng tắt
            return; // Ngăn không cho chạy xuống đoạn điểu khiển Entity.Player ở dưới
        }

        // 3. NẾU ĐANG Ở MAP BÌNH THƯỜNG (Điều khiển nhân vật)
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) upPressed = true;
        if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) downPressed = true;
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) leftPressed = true;
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) rightPressed = true;

        if (code == KeyEvent.VK_C) {
            // Chỉ bật cPressed nếu phím C đang sẵn sàng
            if (cReady) {
                cPressed = true;
                cReady = false; // Lập tức khóa lại!
            }
        }

        // [SỬA LẠI] Cơ chế Toggle cho phím X
        if (code == KeyEvent.VK_X) {
            xPressed = true; // Vẫn giữ biến này cho UI nếu cần
            if (xReady) {
                runToggled = !runToggled; // Đảo ngược trạng thái bật/tắt chạy
                xReady = false; // Lập tức khóa lại chống đè phím
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) upPressed = false;
        if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) downPressed = false;
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) leftPressed = false;
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) rightPressed = false;

        if (code == KeyEvent.VK_C || code == KeyEvent.VK_ENTER) {
            cPressed = false;
            enterPressed = false; // [THÊM] Xóa cờ an toàn
            cReady = true; // [QUAN TRỌNG] Khi nhả phím C ra, mở khóa để bấm lần tiếp theo!
        }

        if (code == KeyEvent.VK_X || code == KeyEvent.VK_ESCAPE) {
            xPressed = false;
            cancelPressed = false; // [THÊM] Xóa cờ an toàn
            xReady = true;
        }

        if (code == KeyEvent.VK_SPACE) spacePressed = false;
    }
}