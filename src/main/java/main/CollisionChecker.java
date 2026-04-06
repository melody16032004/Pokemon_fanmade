package main;

import Entity.Player;
import World.MapChunk;
import World.TileManager;

public class CollisionChecker {
    GamePanel gp;

    public CollisionChecker(GamePanel gp) {
        this.gp = gp;
    }

    public void checkTile(Player entity) {
        int entityLeftWorldX = entity.worldX + entity.solidArea.x;
        int entityRightWorldX = entity.worldX + entity.solidArea.x + entity.solidArea.width - 1;
        int entityTopWorldY = entity.worldY + entity.solidArea.y;
        int entityBottomWorldY = entity.worldY + entity.solidArea.y + entity.solidArea.height - 1;

        // PHẢI DÙNG Math.floorDiv ĐỂ TOÁN HỌC CHÍNH XÁC KHI Ở TỌA ĐỘ ÂM
        int entityLeftCol = Math.floorDiv(entityLeftWorldX, gp.tileSize);
        int entityRightCol = Math.floorDiv(entityRightWorldX, gp.tileSize);
        int entityTopRow = Math.floorDiv(entityTopWorldY, gp.tileSize);
        int entityBottomRow = Math.floorDiv(entityBottomWorldY, gp.tileSize);

        switch (entity.direction) {
            case "up":
                entityTopRow = Math.floorDiv(entityTopWorldY - gp.tileSize, gp.tileSize);
                if (checkCollisionAt(entityLeftCol, entityTopRow) || checkCollisionAt(entityRightCol, entityTopRow)) {
                    entity.collisionOn = true;
                }
                break;
            case "down":
                entityBottomRow = Math.floorDiv(entityBottomWorldY + gp.tileSize, gp.tileSize);
                if (checkCollisionAt(entityLeftCol, entityBottomRow) || checkCollisionAt(entityRightCol, entityBottomRow)) {
                    entity.collisionOn = true;
                }
                break;
            case "left":
                entityLeftCol = Math.floorDiv(entityLeftWorldX - gp.tileSize, gp.tileSize);
                if (checkCollisionAt(entityLeftCol, entityTopRow) || checkCollisionAt(entityLeftCol, entityBottomRow)) {
                    entity.collisionOn = true;
                }
                break;
            case "right":
                entityRightCol = Math.floorDiv(entityRightWorldX + gp.tileSize, gp.tileSize);
                if (checkCollisionAt(entityRightCol, entityTopRow) || checkCollisionAt(entityRightCol, entityBottomRow)) {
                    entity.collisionOn = true;
                }
                break;
        }
    }

    private boolean checkCollisionAt(int globalCol, int globalRow) {
        // Tìm xem tọa độ này rơi vào Mảnh (Grid) nào, và tọa độ địa phương (Local) trong mảnh đó
        int gridX = Math.floorDiv(globalCol, gp.maxWorldCol);
        int gridY = Math.floorDiv(globalRow, gp.maxWorldRow);
        int localCol = Math.floorMod(globalCol, gp.maxWorldCol);
        int localRow = Math.floorMod(globalRow, gp.maxWorldRow);

        MapChunk chunk = gp.tileM.getChunkAt(gridX, gridY);

        // Bức tường Vô hình: Nếu mảnh đó chưa load (đi ra rìa thế giới), CHẶN LẠI!
        if (chunk == null) return true;
        if (chunk.collisionLayerIndex == -1) return false;

        int tileNum = chunk.mapTileNum[chunk.collisionLayerIndex][localCol][localRow];
        return (tileNum == 238);
    }

    public int getCollisionIdAt(int globalCol, int globalRow) {
        int gridX = Math.floorDiv(globalCol, gp.maxWorldCol);
        int gridY = Math.floorDiv(globalRow, gp.maxWorldRow);
        int localCol = Math.floorMod(globalCol, gp.maxWorldCol);
        int localRow = Math.floorMod(globalRow, gp.maxWorldRow);

        MapChunk chunk = gp.tileM.getChunkAt(gridX, gridY);
        if (chunk == null || chunk.collisionLayerIndex == -1) return -1;

        return chunk.mapTileNum[chunk.collisionLayerIndex][localCol][localRow];
    }
}