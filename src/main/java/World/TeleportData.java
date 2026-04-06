package World;

public class TeleportData {
    public int mapId, col, row, targetMapId, targetCol, targetRow;
    public String forceDirection;

    public TeleportData(int m, int c, int r, int tm, int tc, int tr, String forceDir) {
        this.mapId = m;
        this.col = c;
        this.row = r;
        this.targetMapId = tm;
        this.targetCol = tc;
        this.targetRow = tr;
        this.forceDirection = forceDir;
    }
}