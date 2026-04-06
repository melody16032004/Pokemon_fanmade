package main;

import utils.GameUtils;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

public class MouseHandler implements MouseListener, MouseMotionListener {

    GamePanel gp;

    public boolean mousePressed;
    private int prevHoverCol = -1;
    private int prevHoverRow = -1;

    public MouseHandler(GamePanel gp) {
        this.gp = gp;
    }

    @Override
    public void mouseClicked(MouseEvent e) {}

    @Override
    public void mousePressed(MouseEvent e) {
        mousePressed = true;

        // 1. Gọi hệ thống tính toán chuột 1 LẦN DUY NHẤT
        GameUtils.updateMousePosition(e, gp);

        // 2. Kiểm tra điều kiện cấm tìm đường
        if (!gp.eManager.showGrid) return;
        if (gp.battleM.isEncountering || gp.battleM.inBattle || gp.battleM.isExitingBattle || gp.dialogM.isActive) return;

        // Lấy tọa độ Bản đồ (World) để xử lý tìm đường
        int wMx = GameUtils.getWorldMouseX();
        int wMy = GameUtils.getWorldMouseY();

        Rectangle partyUIArea = new Rectangle(gp.screenWidth - 100, 0, 100, gp.screenHeight);

        // Nếu click vào UI Party hoặc có bảng Summary nào đang mở thì chặn luôn
        if (partyUIArea.contains(wMx, wMy) || (gp.activeGUIs != null && !gp.activeGUIs.isEmpty()) || gp.caughtGUI != null) {
            return;
        }

        // TÍNH TOÁN GRID (Dùng wMx và wMy)
        int cameraWorldX = gp.player.worldX - gp.player.screenX;
        int cameraWorldY = gp.player.worldY - gp.player.screenY;

        int worldPixelX = cameraWorldX + wMx;
        int worldPixelY = cameraWorldY + wMy;

        int targetCol = Math.floorDiv(worldPixelX, gp.tileSize);
        int targetRow = Math.floorDiv(worldPixelY, gp.tileSize);

        int startCol = Math.floorDiv(gp.player.worldX + (gp.tileSize / 2), gp.tileSize);
        int startRow = Math.floorDiv(gp.player.worldY + (gp.tileSize / 2), gp.tileSize);

        if (targetCol == startCol && targetRow == startRow) return;

        gp.pathFinder.targetGlobalCol = targetCol;
        gp.pathFinder.targetGlobalRow = targetRow;
        gp.pathFinder.showTarget = true;
        gp.pathFinder.showHover = false;

        boolean pathFound = gp.pathFinder.search(startCol, startRow, targetCol, targetRow, false);

        if (pathFound) {
            gp.pathFinder.hoverPathList.clear();
            gp.player.onPath = true;
        } else {
            gp.dialogM.startDialog("There is no path to go there!");
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        mousePressed = false;
        gp.pathFinder.showHover = false;
        GameUtils.updateMousePosition(e, gp); // Cập nhật lại lần cuối khi nhả chuột
    }

    @Override
    public void mouseEntered(MouseEvent e) {}

    @Override
    public void mouseExited(MouseEvent e) {
        gp.pathFinder.showHover = false;
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        updateHoverArea(e);
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        updateHoverArea(e);
    }

    private void updateHoverArea(MouseEvent e) {
        // Cập nhật tọa độ liên tục vào hệ thống
        GameUtils.updateMousePosition(e, gp);

        if (!gp.eManager.showGrid) {
            gp.pathFinder.showHover = false;
            return;
        }

        if (gp.battleM.isEncountering || gp.battleM.inBattle || gp.battleM.isExitingBattle || gp.dialogM.isActive) {
            gp.pathFinder.showHover = false;
            return;
        }

        // Dùng tọa độ World để check Grid
        int wMx = GameUtils.getWorldMouseX();
        int wMy = GameUtils.getWorldMouseY();

        Rectangle partyUIArea = new Rectangle(gp.screenWidth - 100, 0, 100, gp.screenHeight);

        if (partyUIArea.contains(wMx, wMy) || (gp.activeGUIs != null && !gp.activeGUIs.isEmpty()) || gp.caughtGUI != null) {
            gp.pathFinder.showHover = false;
            return;
        }

        int worldPixelX = (gp.player.worldX - gp.player.screenX) + wMx;
        int worldPixelY = (gp.player.worldY - gp.player.screenY) + wMy;

        int hoverCol = Math.floorDiv(worldPixelX, gp.tileSize);
        int hoverRow = Math.floorDiv(worldPixelY, gp.tileSize);

        if (hoverCol != prevHoverCol || hoverRow != prevHoverRow) {
            prevHoverCol = hoverCol;
            prevHoverRow = hoverRow;

            gp.pathFinder.hoverGlobalCol = hoverCol;
            gp.pathFinder.hoverGlobalRow = hoverRow;
            gp.pathFinder.showHover = true;

            int startCol = Math.floorDiv(gp.player.worldX + (gp.tileSize / 2), gp.tileSize);
            int startRow = Math.floorDiv(gp.player.worldY + (gp.tileSize / 2), gp.tileSize);

            gp.pathFinder.search(startCol, startRow, hoverCol, hoverRow, true);
        }
    }
}