package World;

import main.GamePanel;

public class MapChunk {

    public int mapId, gridX, gridY;
    public MapLayer[] layers;
    public int[][][] mapTileNum;
    public int collisionLayerIndex = -1;
    public boolean clampCamera;

    public MapChunk(int id, int gx, int gy, MapLayer[] lays, boolean clamp, GamePanel gp) {
        this.mapId = id; this.gridX = gx; this.gridY = gy;
        this.layers = lays;
        this.clampCamera = clamp;
        this.mapTileNum = new int[layers.length][gp.maxWorldCol][gp.maxWorldRow];
    }
}
