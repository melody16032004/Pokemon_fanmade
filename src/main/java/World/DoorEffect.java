package World;

public class DoorEffect {
    public MapChunk chunk;
    public int layerIndex;

    // Tọa độ của góc TRÊN BÊN TRÁI của cửa (Ví dụ ô ID 0)
    public int localCol, localRow;
    public int globalCol, globalRow;

    public int baseIdTopLeft; // ID của ô trên trái (Ví dụ 0)
    public int cols;          // Chiều rộng tileset (Ví dụ 48)

    public boolean isPlayerNear = true;
    public int frameIndex = 0; // 0 (đóng) -> 1 -> 2 -> 3 (mở hoàn toàn)
    private int counter = 0;

    private final int ANIM_SPEED = 6;

    public DoorEffect(MapChunk chunk, int layerIndex, int localCol, int localRow, int baseIdTopLeft, int cols, int globalCol, int globalRow) {
        this.chunk = chunk;
        this.layerIndex = layerIndex;
        this.localCol = localCol;
        this.localRow = localRow;
        this.baseIdTopLeft = baseIdTopLeft;
        this.cols = cols;
        this.globalCol = globalCol;
        this.globalRow = globalRow;
    }

    public void update() {
        counter++;
        if (counter >= ANIM_SPEED) {
            counter = 0;

            if (isPlayerNear) {
                if (frameIndex < 3) {
                    frameIndex++;
                    updateMapTile();
                }
            } else {
                if (frameIndex > 0) {
                    frameIndex--;
                    updateMapTile();
                }
            }
        }
    }

    private void updateMapTile() {
        // Thuật toán tìm ID dựa trên frame
        // Mỗi frame tiến lên, y tăng lên 2 dòng (2 * cols)
        int currentFrameTopLeftId = baseIdTopLeft + (frameIndex * 2 * cols);

        // 1. Cập nhật ô Trên - Trái
        chunk.mapTileNum[layerIndex][localCol][localRow] = currentFrameTopLeftId;

        // 2. Cập nhật ô Trên - Phải
        if (localCol + 1 < chunk.mapTileNum[layerIndex].length) {
            chunk.mapTileNum[layerIndex][localCol + 1][localRow] = currentFrameTopLeftId + 1;
        }

        // 3. Cập nhật ô Dưới - Trái
        if (localRow + 1 < chunk.mapTileNum[layerIndex][0].length) {
            chunk.mapTileNum[layerIndex][localCol][localRow + 1] = currentFrameTopLeftId + cols;
        }

        // 4. Cập nhật ô Dưới - Phải
        if (localCol + 1 < chunk.mapTileNum[layerIndex].length && localRow + 1 < chunk.mapTileNum[layerIndex][0].length) {
            chunk.mapTileNum[layerIndex][localCol + 1][localRow + 1] = currentFrameTopLeftId + cols + 1;
        }
    }

    public boolean isFinished() {
        return !isPlayerNear && frameIndex == 0;
    }
}