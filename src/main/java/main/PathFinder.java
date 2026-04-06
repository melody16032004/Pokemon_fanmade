package main;

import World.MapChunk;
import World.TileManager;
import utils.GameUtils;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

public class PathFinder {
    GamePanel gp;

    public List<PathNode> pathList = new CopyOnWriteArrayList<>();
    public List<PathNode> hoverPathList = new CopyOnWriteArrayList<>();

    int step = 0;

    public boolean showTarget = false;
    public int targetGlobalCol = -1;
    public int targetGlobalRow = -1;

    public boolean showHover = false;
    public int hoverGlobalCol = -1;
    public int hoverGlobalRow = -1;

    public boolean isHoverValid = true;

    public PathFinder(GamePanel gp) {
        this.gp = gp;
    }

    public boolean search(int startGlobalCol, int startGlobalRow, int goalGlobalCol, int goalGlobalRow, boolean isHover) {
        if (isHover) hoverPathList.clear();
        else pathList.clear();

        step = 0;
        isHoverValid = true;

        int targetGridX = Math.floorDiv(goalGlobalCol, gp.maxWorldCol);
        int targetGridY = Math.floorDiv(goalGlobalRow, gp.maxWorldRow);
        if (gp.tileM.getChunkAt(targetGridX, targetGridY) == null) {
            isHoverValid = false;
            return false;
        }

        // Chống kẹt gót chân
        if (isRawSolid(startGlobalCol, startGlobalRow)) {
            if (!isRawSolid(startGlobalCol, startGlobalRow - 1)) startGlobalRow -= 1;
            else if (!isRawSolid(startGlobalCol - 1, startGlobalRow)) startGlobalCol -= 1;
            else if (!isRawSolid(startGlobalCol + 1, startGlobalRow)) startGlobalCol += 1;
        }

        Map<String, PathNode> allNodes = new HashMap<>();
        String startDir = gp.player.direction;
        PathNode startNode = getNode(startGlobalCol, startGlobalRow, startDir, allNodes);
        startNode.solid = false;

        if (isPaddedSolid(goalGlobalCol, goalGlobalRow)) {
            isHoverValid = false;
            if (!isHover) return false;
        }

        List<PathNode> openList = new ArrayList<>();
        List<PathNode> checkedList = new ArrayList<>();
        openList.add(startNode);

        PathNode bestNode = startNode;

        while (!openList.isEmpty() && step < 1000) {
            PathNode current = openList.get(0);
            for (int i = 1; i < openList.size(); i++) {
                if (openList.get(i).fCost < current.fCost || (openList.get(i).fCost == current.fCost && openList.get(i).hCost < current.hCost)) {
                    current = openList.get(i);
                }
            }

            openList.remove(current);
            checkedList.add(current);

            if (current.hCost < bestNode.hCost) {
                bestNode = current;
            }

            if (current.col == goalGlobalCol && current.row == goalGlobalRow) {
                trackThePath(startNode, current, isHover);
                return true;
            }

            int col = current.col;
            int row = current.row;

            checkNeighbor(col, row - 1, "up", current, startNode, goalGlobalCol, goalGlobalRow, openList, checkedList, allNodes);
            checkNeighbor(col, row + 1, "down", current, startNode, goalGlobalCol, goalGlobalRow, openList, checkedList, allNodes);
            checkNeighbor(col - 1, row, "left", current, startNode, goalGlobalCol, goalGlobalRow, openList, checkedList, allNodes);
            checkNeighbor(col + 1, row, "right", current, startNode, goalGlobalCol, goalGlobalRow, openList, checkedList, allNodes);

            step++;
        }

        isHoverValid = false;
        if (isHover) {
            trackThePath(startNode, bestNode, isHover);
        }
        return false;
    }

    private PathNode getNode(int col, int row, String dir, Map<String, PathNode> allNodes) {
        String key = col + "," + row + "," + dir;
        if (!allNodes.containsKey(key)) allNodes.put(key, new PathNode(col, row, dir));
        return allNodes.get(key);
    }

    private void checkNeighbor(int nextCol, int nextRow, String nextDir, PathNode current, PathNode startNode, int goalCol, int goalRow, List<PathNode> openList, List<PathNode> checkedList, Map<String, PathNode> allNodes) {

        if (!current.dir.equals(nextDir)) {
            if (current != startNode) {
                if (isDirectionalSolid(current.col, current.row, nextDir)) return;
            }
        }

        if (isDirectionalSolid(nextCol, nextRow, nextDir)) return;

        PathNode neighbor = getNode(nextCol, nextRow, nextDir, allNodes);

        if (!checkedList.contains(neighbor)) {
            int moveCost = 10;
            boolean isTurning = !current.dir.equals(nextDir);

            if (isTurning) {
                moveCost += 10;
            }

            // =========================================================
            // [CÔNG NGHỆ LÕI] NÉ VẬT CẢN TỰ ĐỘNG
            // Thuật toán sẽ quét quanh ô sắp bước tới.
            // Càng gần tường/bảng/cây -> Càng bị phạt nặng.
            // Kết quả: Tự động lách ra GIỮA ĐƯỜNG để đi mà không cần sếp phải dịch tọa độ bằng tay!
            // =========================================================
            moveCost += getClearancePenalty(nextCol, nextRow);

            int tentativeGCost = current.gCost + moveCost;

            if (!openList.contains(neighbor) || tentativeGCost < neighbor.gCost) {
                neighbor.parent = current;
                neighbor.gCost = tentativeGCost;

                int hCostX = Math.abs(neighbor.col - goalCol);
                int hCostY = Math.abs(neighbor.row - goalRow);
                neighbor.hCost = (hCostX + hCostY) * 10;

                int dx1 = neighbor.col - goalCol;
                int dy1 = neighbor.row - goalRow;
                int dx2 = startNode.col - goalCol;
                int dy2 = startNode.row - goalRow;
                neighbor.hCost += Math.abs(dx1 * dy2 - dx2 * dy1) / 5;

                neighbor.fCost = neighbor.gCost + neighbor.hCost;

                if (!openList.contains(neighbor)) openList.add(neighbor);
            }
        }
    }

    // =========================================================
    // HỆ THỐNG PHẠT TỌA ĐỘ KHI ĐI SÁT TƯỜNG
    // =========================================================
    private int getClearancePenalty(int col, int row) {
        int penalty = 0;

        // Cạ sát 4 mặt (Trên, Dưới, Trái, Phải) -> Phạt 40 điểm
        if (isRawSolid(col - 1, row)) penalty += 40;
        if (isRawSolid(col + 1, row)) penalty += 40;
        if (isRawSolid(col, row - 1)) penalty += 40;
        if (isRawSolid(col, row + 1)) penalty += 40;

        // Cạ góc xéo -> Phạt 15 điểm (Bo cua mượt hơn)
        if (isRawSolid(col - 1, row - 1)) penalty += 15;
        if (isRawSolid(col + 1, row - 1)) penalty += 15;
        if (isRawSolid(col - 1, row + 1)) penalty += 15;
        if (isRawSolid(col + 1, row + 1)) penalty += 15;

        return penalty;
    }

    private boolean isDirectionalSolid(int col, int row, String dir) {
        if (dir.equals("up") || dir.equals("down")) {
            return isRawSolid(col, row) || isRawSolid(col, row - 1);
        } else {
            return isRawSolid(col, row) || isRawSolid(col + 1, row);
        }
    }

    private boolean isRawSolid(int globalCol, int globalRow) {
        int gridX = Math.floorDiv(globalCol, gp.maxWorldCol);
        int gridY = Math.floorDiv(globalRow, gp.maxWorldRow);
        int localCol = Math.floorMod(globalCol, gp.maxWorldCol);
        int localRow = Math.floorMod(globalRow, gp.maxWorldRow);

        MapChunk chunk = gp.tileM.getChunkAt(gridX, gridY);
        if (chunk == null) return true;

        for (int i = 0; i < chunk.layers.length; i++) {
            int tsId = chunk.layers[i].tilesetId;
            int originalId = chunk.mapTileNum[i][localCol][localRow];
            int actualId = originalId - gp.tileM.idOffset;

            if (actualId >= 0) {
                if (originalId == 16078) continue; // Whitelist Cỏ
                if (i == chunk.collisionLayerIndex) return true;
                if (gp.tileM.tile[tsId][actualId] != null) {
                    if (gp.tileM.tile[tsId][actualId].collision) return true;
                }
            }
        }
        return false;
    }

    private boolean isPaddedSolid(int globalCol, int globalRow) {
        for (int j = 0; j <= 1; j++) {
            if (isRawSolid(globalCol, globalRow + j)) return true;
        }
        return false;
    }

    private void trackThePath(PathNode startNode, PathNode goalNode, boolean isHover) {
        PathNode current = goalNode;
        while (current != startNode) {
            if (isHover) hoverPathList.add(0, current);
            else pathList.add(0, current);
            current = current.parent;
        }
    }

    public void draw(Graphics2D g2) {
        if (!pathList.isEmpty() && gp.player.onPath) {
            g2.setColor(GameUtils.getColor(255, 255, 0, 100));
            for (PathNode node : pathList) drawCustomTrail(g2, node.col, node.row, node.dir);
        }

        if (showHover && !showTarget && !hoverPathList.isEmpty()) {
            if (isHoverValid) g2.setColor(GameUtils.getColor(0, 255, 255, 120));
            else g2.setColor(GameUtils.getColor(255, 0, 0, 120));
            for (PathNode node : hoverPathList) drawCustomTrail(g2, node.col, node.row, node.dir);
        }

        String targetDir = gp.player.direction;
        if (!hoverPathList.isEmpty()) targetDir = hoverPathList.get(hoverPathList.size() - 1).dir;
        else if (!pathList.isEmpty()) targetDir = pathList.get(pathList.size() - 1).dir;

        if (showTarget) {
            g2.setColor(new java.awt.Color(255, 0, 0, 150));
            drawDirectionalRect(g2, targetGlobalCol, targetGlobalRow, targetDir, false);
        }

        if (showHover && !showTarget) {
            if (isHoverValid) g2.setColor(new java.awt.Color(0, 255, 255, 200));
            else g2.setColor(new java.awt.Color(255, 0, 0, 200));
            drawDirectionalRect(g2, hoverGlobalCol, hoverGlobalRow, targetDir, false);
        }
    }

    private void drawCustomTrail(Graphics2D g2, int col, int row, String dir) {
        int worldX = col * gp.tileSize;
        int worldY = row * gp.tileSize;
        int screenX = worldX - gp.player.worldX + gp.player.screenX;
        int screenY = worldY - gp.player.worldY + gp.player.screenY;

        int extraLength = gp.tileSize / 2;

        if (worldX + (gp.tileSize * 2) > gp.player.worldX - gp.player.screenX &&
                worldX - (gp.tileSize * 2) < gp.player.worldX + gp.player.screenX &&
                worldY + (gp.tileSize * 2) > gp.player.worldY - gp.player.screenY &&
                worldY - (gp.tileSize * 2) < gp.player.worldY + gp.player.screenY) {

            if (dir.equals("up")) g2.fillRect(screenX, screenY - extraLength, gp.tileSize, gp.tileSize + extraLength);
            else if (dir.equals("down")) g2.fillRect(screenX, screenY, gp.tileSize, gp.tileSize + extraLength);
            else if (dir.equals("left")) g2.fillRect(screenX - extraLength, screenY, gp.tileSize + extraLength, gp.tileSize);
            else if (dir.equals("right")) g2.fillRect(screenX, screenY, gp.tileSize + extraLength, gp.tileSize);
        }
    }

    private void drawDirectionalRect(Graphics2D g2, int col, int row, String dir, boolean isFill) {
        int worldX = col * gp.tileSize;
        int worldY = row * gp.tileSize;
        int screenX = worldX - gp.player.worldX + gp.player.screenX;
        int screenY = worldY - gp.player.worldY + gp.player.screenY;

        if (worldX + (gp.tileSize * 2) > gp.player.worldX - gp.player.screenX &&
                worldX - gp.tileSize < gp.player.worldX + gp.player.screenX &&
                worldY + (gp.tileSize * 2) > gp.player.worldY - gp.player.screenY &&
                worldY - (gp.tileSize * 2) < gp.player.worldY + gp.player.screenY) {

            if (isFill) {
                if (dir.equals("up") || dir.equals("down")) g2.fillRect(screenX, screenY - gp.tileSize, gp.tileSize, gp.tileSize * 2);
                else g2.fillRect(screenX, screenY, gp.tileSize * 2, gp.tileSize);
            } else {
                g2.setStroke(new java.awt.BasicStroke(4));
                if (dir.equals("up") || dir.equals("down")) g2.drawRoundRect(screenX + 4, screenY - gp.tileSize + 4, gp.tileSize - 8, (gp.tileSize * 2) - 8, 10, 10);
                else g2.drawRoundRect(screenX + 4, screenY + 4, (gp.tileSize * 2) - 8, gp.tileSize - 8, 10, 10);
                g2.setStroke(new java.awt.BasicStroke(1));
            }
        }
    }
}