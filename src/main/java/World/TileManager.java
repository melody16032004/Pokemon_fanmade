package World;

import Entity.NPC;
import main.GamePanel;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.imageio.ImageIO;
import java.util.HashMap;
import java.util.Map;

public class TileManager {
    // =========================================================
    // 1. THÀNH PHẦN HỆ THỐNG (CORE SYSTEM)
    // =========================================================
    GamePanel gp;
    public int idOffset = 0; // Độ lệch ID khi ghép nhiều tileset lại với nhau

    // =========================================================
    // 2. KHO DỮ LIỆU GẠCH & ĐỒ HỌA (TILE DATABASE)
    // Chứa thông tin gốc của toàn bộ các loại gạch (Tiles)
    // =========================================================
    public Tile[][] tile;
    public List<Integer> widthTileset = new ArrayList<>(); // Lưu chiều rộng (số cột) của từng tileset để tính ID

    // =========================================================
    // 3. QUẢN LÝ BẢN ĐỒ & DỊCH CHUYỂN (WORLD & CHUNK MANAGEMENT)
    // Phụ trách việc ghép nối các Map nhỏ thành 1 World lớn
    // =========================================================
    // --- Cấu hình Bản đồ (Map Configs) ---
    public Map<Integer, List<MapLayer>> mapDefinitions = new HashMap<>(); // Định nghĩa các layer của từng Map ID
    public Map<Integer, WorldLayoutData> worldLayouts = new HashMap<>();  // Vị trí (Grid X, Y) của từng Map trên thế giới

    // --- Quản lý hiển thị (Chunk Loading) ---
    public List<MapChunk> activeChunks = new ArrayList<>(); // Các chunk (khu vực) đang được load quanh Player

    // --- Cổng dịch chuyển (Warp / Teleport) ---
    public List<TeleportData> teleports = new ArrayList<>(); // Dữ liệu các điểm bước vào là dịch chuyển (Cửa, cầu thang)

    // =========================================================
    // 4. HIỆU ỨNG TƯƠNG TÁC & HOẠT ẢNH (VFX & ANIMATIONS)
    // =========================================================
    // --- Hằng số Tốc độ (Animation Speeds) ---
    public final int ANIM_SPEED_VERY_FAST = 5;
    public final int ANIM_SPEED_FAST = 10;
    public final int ANIM_SPEED_NORMAL = 20;
    public final int ANIM_SPEED_SLOW = 40;
    public final int ANIM_SPEED_VERY_SLOW = 60;

    // --- Quản lý Thực thể Động (Dynamic Visuals) ---
    public List<AnimatedTile> animatedTiles = new ArrayList<>(); // Nước chảy, hoa đung đưa...
    public List<GrassEffect> grassEffects = new ArrayList<>();   // Hiệu ứng lá xước khi bước vào cỏ
    public List<DoorEffect> activeDoors = new ArrayList<>();     // Cánh cửa đang mở ra/đóng lại

    public TileManager(GamePanel gp) {
        this.gp = gp;
        tile = new Tile[27][16384];

        getTileImage();
        loadMapDefinitions("/guide/maps.csv");
        loadWorldLayout("/guide/world_layout.csv");
        loadTeleports("/guide/teleports.csv");

        setupAnimations();
    }

    public void loadWorldLayout(String filePath) {
        try {
            InputStream is = getClass().getResourceAsStream(filePath);
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line; br.readLine();
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] data = line.split(",");

                // CHỈ ĐỌC 3 CỘT: MapId, GridX, GridY
                worldLayouts.put(Integer.parseInt(data[0].trim()),
                        new WorldLayoutData(Integer.parseInt(data[1].trim()), Integer.parseInt(data[2].trim())));
            }
            br.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void updateChunks(int playerWorldX, int playerWorldY) {
        int pGridX = Math.floorDiv(playerWorldX, gp.tileSize * gp.maxWorldCol);
        int pGridY = Math.floorDiv(playerWorldY, gp.tileSize * gp.maxWorldRow);

        List<String> requiredChunks = new ArrayList<>();
        for (int x = pGridX - 1; x <= pGridX + 1; x++) {
            for (int y = pGridY - 1; y <= pGridY + 1; y++) {
                requiredChunks.add(x + "," + y);
            }
        }

        activeChunks.removeIf(chunk -> !requiredChunks.contains(chunk.gridX + "," + chunk.gridY));

        for (int x = pGridX - 1; x <= pGridX + 1; x++) {
            for (int y = pGridY - 1; y <= pGridY + 1; y++) {
                if (getChunkAt(x, y) == null) {
                    for (Map.Entry<Integer, WorldLayoutData> entry : worldLayouts.entrySet()) {
                        if (entry.getValue().gridX == x && entry.getValue().gridY == y) {
                            loadSingleChunk(entry.getKey(), x, y);
                            break;
                        }
                    }
                }
            }
        }
    }

    private void loadSingleChunk(int mapId, int gridX, int gridY) {
        if (!mapDefinitions.containsKey(mapId)) return;
        List<MapLayer> layerList = mapDefinitions.get(mapId);
        MapLayer[] chunkLayers = layerList.toArray(new MapLayer[0]);

        // Lấy thông tin Clamp từ WorldLayouts
        boolean clamp = worldLayouts.get(mapId).clampCamera;

        MapChunk newChunk = new MapChunk(mapId, gridX, gridY, chunkLayers, clamp, gp);

        Arrays.sort(newChunk.layers);
        for(int i = 0; i < newChunk.layers.length; i++) {
            if(newChunk.layers[i].priority == 99) {
                newChunk.collisionLayerIndex = i; break;
            }
        }
        for (int i = 0; i < newChunk.layers.length; i++) {
            readCsvToChunk(newChunk.layers[i].filePath, i, newChunk);
        }
        activeChunks.add(newChunk);
        System.out.println(">>> Đã tự động tải Map " + mapId + " tại [" + gridX + ", " + gridY + "]");
    }

    private void readCsvToChunk(String filePath, int layerIndex, MapChunk chunk) {
        try {
            // =========================================================
            // BƯỚC 1: KHỞI TẠO MẶC ĐỊNH LÀ -1 (QUAN TRỌNG NHẤT)
            // =========================================================
            // Nếu không làm bước này, phần map chưa đọc sẽ biến thành World.Tile 0 (Cỏ/Đất)
            for (int x = 0; x < gp.maxWorldCol; x++) {
                for (int y = 0; y < gp.maxWorldRow; y++) {
                    chunk.mapTileNum[layerIndex][x][y] = -1;
                }
            }

            InputStream is = getClass().getResourceAsStream(filePath);
            BufferedReader br = new BufferedReader(new InputStreamReader(is));

            int col = 0;
            int row = 0;

            // =========================================================
            // BƯỚC 2: ĐỌC FILE VÀ DỪNG NGAY KHI HẾT DỮ LIỆU
            // =========================================================
            while (col < gp.maxWorldCol && row < gp.maxWorldRow) {
                String line = br.readLine();

                // NẾU HẾT DÒNG TRONG FILE CSV (DÙ CHƯA ĐỦ 64 DÒNG) -> DỪNG LUÔN!
                if (line == null) {
                    break;
                }

                String[] numbers = line.replaceAll(",", " ").trim().split("\\s+");

                while (col < gp.maxWorldCol && col < numbers.length) {
                    int num = Integer.parseInt(numbers[col]);
                    chunk.mapTileNum[layerIndex][col][row] = num;
                    col++;
                }

                if (col >= gp.maxWorldCol || col >= numbers.length) {
                    col = 0;
                    row++;
                }
            }
            br.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public MapChunk getChunkAt(int gridX, int gridY) {
        for (MapChunk chunk : activeChunks) {
            if (chunk.gridX == gridX && chunk.gridY == gridY) return chunk;
        }
        return null;
    }

    // [THÊM MỚI] Hàm kích hoạt cửa
    private void activateDoor(MapChunk chunk, int layerIndex, int localCol, int localRow, int baseId, int globalCol, int globalRow) {
        // Kiểm tra xem cửa này đã đang được mở trước đó chưa
        for (DoorEffect d : activeDoors) {
            if (d.globalCol == globalCol && d.globalRow == globalRow && d.layerIndex == layerIndex) {
                return; // Nếu có rồi thì thôi không tạo thêm
            }
        }

        // Lấy chiều rộng của tileset cửa (để tính frame dọc)
        int cols = widthTileset.get(25);
        activeDoors.add(new DoorEffect(chunk, layerIndex, localCol, localRow, baseId, cols, globalCol, globalRow));
    }

    // =======================================================
    // HÀM KIỂM TRA MẶT NƯỚC CHO HIỆU ỨNG BÓNG MỜ
    // =======================================================
    public boolean isWaterTile(int globalCol, int globalRow) {
        int gridX = Math.floorDiv(globalCol, gp.maxWorldCol);
        int gridY = Math.floorDiv(globalRow, gp.maxWorldRow);
        int localCol = Math.floorMod(globalCol, gp.maxWorldCol);
        int localRow = Math.floorMod(globalRow, gp.maxWorldRow);

        MapChunk chunk = getChunkAt(gridX, gridY);
        if (chunk == null) return false;

        // Quét qua các layer của ô đất này
        for (int i = 0; i < chunk.layers.length; i++) {
            if (i == chunk.collisionLayerIndex) continue;

            int tsId = chunk.layers[i].tilesetId;
            int actualId = chunk.mapTileNum[i][localCol][localRow] - idOffset;

            // KIỂM TRA ID CỦA NƯỚC
            // Dựa theo hàm setupAnimations của bạn, Nước biển ở Tileset 2, ID bắt đầu từ 48
            // Bạn có thể mở rộng danh sách ID này nếu bạn có thêm hồ/ao ở các tileset khác
            if ((tsId == 0 && ( actualId == 2818 || actualId == 2819 || actualId == 2978 || actualId == 2979))) {
                return true;
            }
        }
        return false;
    }

    // =======================================================
    // HÀM KIỂM TRA XEM CÓ ĐANG Ở TRONG NHÀ KHÔNG
    // (Dựa trên quy ước: Map trong nhà luôn nằm ở Grid X >= 10)
    // =======================================================
    public boolean isIndoor(int worldX, int worldY) {
        int gridX = Math.floorDiv(worldX, gp.tileSize * gp.maxWorldCol);

        // Nếu GridX lớn hơn hoặc bằng 10 -> Chắc chắn là đang ở trong nhà
        return gridX >= 10 && (gridX != 24 && gridX != 25);
    }

    // Hàm hỗ trợ kiểm tra xem có Map nào tồn tại ở tọa độ Grid đó không
    public boolean hasMapAtGrid(int gridX, int gridY) {
        for (WorldLayoutData data : worldLayouts.values()) {
            if (data.gridX == gridX && data.gridY == gridY) {
                return true; // Có map nằm đây!
            }
        }
        return false; // Khoảng không vũ trụ (không có map)
    }

    public void spawnGrassEffect(int worldX, int worldY) {
        GrassEffect ge = new GrassEffect();
        ge.worldX = worldX - (gp.tileSize / 2);
        ge.worldY = worldY - (gp.tileSize / 2);
        grassEffects.add(ge);
    }

    public void loadTeleports(String filePath) {
        try {
            InputStream is = getClass().getResourceAsStream(filePath);
            assert is != null;
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line;
            br.readLine();

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] data = line.split(",");
                if (data.length >= 6) {
                    int mId = Integer.parseInt(data[0].trim());
                    int c = Integer.parseInt(data[1].trim());
                    int r = Integer.parseInt(data[2].trim());
                    int tmId = Integer.parseInt(data[3].trim());
                    int tc = Integer.parseInt(data[4].trim());
                    int tr = Integer.parseInt(data[5].trim());

                    String forceDir = "none";
                    if (data.length >= 7) forceDir = data[6].trim().toLowerCase();

                    teleports.add(new TeleportData(mId, c, r, tmId, tc, tr, forceDir));
                }
            }
            br.close();
            System.out.println("Đã load thành công " + teleports.size() + " trạm dịch chuyển!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void loadMapDefinitions(String filePath) {
        try {
            InputStream is = getClass().getResourceAsStream(filePath);
            assert is != null;
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line;
            br.readLine();

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] data = line.split(",");

                if (data.length >= 4) {
                    int mapId = Integer.parseInt(data[0].trim());
                    String path = data[1].trim();
                    int priority = Integer.parseInt(data[2].trim());
                    int tilesetId = Integer.parseInt(data[3].trim());

                    if (!mapDefinitions.containsKey(mapId)) {
                        mapDefinitions.put(mapId, new ArrayList<>());
                    }
                    mapDefinitions.get(mapId).add(new MapLayer(path, priority, tilesetId));
                }
            }
            br.close();
            System.out.println("Đã load thành công cấu hình cho " + mapDefinitions.size() + " bản đồ!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void getTileImage() {
        try {
            for (int i = 0; i < tile.length; i++) {
                String imagePath = (i == 0) ? "/tileset_0.png" : "/tileset_" + i + ".png";
                InputStream is = getClass().getResourceAsStream(imagePath);

                if (is == null) {
                    System.out.println("Cảnh báo: Không tìm thấy file " + imagePath);
                    widthTileset.add(0);
                    continue;
                }

                BufferedImage tileset = ImageIO.read(is);
                int cols = tileset.getWidth() / 16;
                int rows = tileset.getHeight() / 16;

                widthTileset.add(cols);

                int id = 0;
                for (int y = 0; y < rows; y++) {
                    for (int x = 0; x < cols; x++) {
                        tile[i][id] = new Tile();
                        tile[i][id].image = tileset.getSubimage(x * 16, y * 16, 16, 16);
                        tile[i][id].collision = false;
                        id++;
                    }
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void setupAnimations() {
        addAnim(2, 400, 2, 2, ANIM_SPEED_NORMAL, 4);
        addAnim(2, 48, 2, 2, ANIM_SPEED_NORMAL, 8);
    }

    private void addAnim(int tsId, int targetId, int row, int col, int speed, int frameNum) {
        int offset = widthTileset.get(tsId);
        for (int r = 0; r < row; r++) {
            for (int c = 0; c < col; c++) {
                int currentPieceTargetId = targetId + (r * offset) + c;
                BufferedImage[] frames = new BufferedImage[frameNum];

                for (int f = 0; f < frameNum; f++) {
                    int frameId = currentPieceTargetId + (f * col);
                    if (tile[tsId][frameId] != null && tile[tsId][frameId].image != null) {
                        frames[f] = tile[tsId][frameId].image;
                    } else {
                        return;
                    }
                }
                animatedTiles.add(new AnimatedTile(this, tsId, currentPieceTargetId, speed, frames));
            }
        }
    }

    public void draw(Graphics2D g2, boolean isForegroundPass) {
        int cameraX = gp.player.worldX - gp.player.screenX;
        int cameraY = gp.player.worldY - gp.player.screenY;

        int startGlobalCol = Math.floorDiv(cameraX, gp.tileSize) - 2;
        int endGlobalCol = Math.floorDiv(cameraX + gp.screenWidth, gp.tileSize) + 2;
        int startGlobalRow = Math.floorDiv(cameraY, gp.tileSize) - 2;
        int endGlobalRow = Math.floorDiv(cameraY + gp.screenHeight, gp.tileSize) + 2;

        int playerGlobalRow = Math.floorDiv(gp.player.worldY, gp.tileSize);

        // ====================================================================
        // [TỐI ƯU FPS SIÊU TỐC] LỌC TRƯỚC DANH SÁCH NPC TRÊN MÀN HÌNH
        // Lọc 1 lần duy nhất thay vì lọc chục ngàn lần ở mỗi ô gạch!
        // ====================================================================
        java.util.List<Entity.NPC> visibleNPCs = new java.util.ArrayList<>();
        for (Entity.NPC npc : gp.npcM.npcs) {
            if (npc != null) {
                int npcCol = Math.floorDiv(npc.worldX, gp.tileSize);
                int npcRow = Math.floorDiv(npc.worldY, gp.tileSize);
                // Chỉ đưa vào danh sách nếu NPC nằm trong tầm nhìn Camera
                if (npcCol >= startGlobalCol && npcCol <= endGlobalCol &&
                        npcRow >= startGlobalRow && npcRow <= endGlobalRow) {
                    visibleNPCs.add(npc);
                }
            }
        }
        // ====================================================================

        for (int globalRow = startGlobalRow; globalRow < endGlobalRow; globalRow++) {
            for (int globalCol = startGlobalCol; globalCol < endGlobalCol; globalCol++) {

                int gridX = Math.floorDiv(globalCol, gp.maxWorldCol);
                int gridY = Math.floorDiv(globalRow, gp.maxWorldRow);
                int localCol = Math.floorMod(globalCol, gp.maxWorldCol);
                int localRow = Math.floorMod(globalRow, gp.maxWorldRow);

                MapChunk chunk = getChunkAt(gridX, gridY);
                if (chunk == null) continue;

                int screenX = (globalCol * gp.tileSize) - cameraX;
                int screenY = (globalRow * gp.tileSize) - cameraY;

                for (int i = 0; i < chunk.layers.length; i++) {
                    if (i == chunk.collisionLayerIndex) continue;

                    int priority = chunk.layers[i].priority;
                    int tsId = chunk.layers[i].tilesetId;
                    int actualId = chunk.mapTileNum[i][localCol][localRow] - idOffset;

                    boolean isHighObject = (priority >= 6 && priority != 99);
                    boolean shouldDraw = false;
                    boolean isForegroundObject = false;

                    // 1. Kiểm tra với Player
                    if (globalRow >= playerGlobalRow - 1) {
                        isForegroundObject = true;
                    } else {
                        // 2. [CHỈ KIỂM TRA VỚI CÁC NPC HIỂN THỊ]
                        // Thay vì foreach chậm chạp, dùng for thường cho danh sách cực ngắn (thường chỉ 0-5 NPC)
                        for (NPC visibleNPC : visibleNPCs) {
                            int npcRow = Math.floorDiv(visibleNPC.worldY, gp.tileSize);
                            if (globalRow >= npcRow - 1) {
                                isForegroundObject = true;
                                break;
                            }
                        }
                    }

                    // Quyết định vẽ vào pass 1 hay pass 2
                    if (isForegroundPass) {
                        if (isHighObject && isForegroundObject) {
                            shouldDraw = true;
                        }
                    } else {
                        if (!isHighObject || (isHighObject && !isForegroundObject)) {
                            shouldDraw = true;
                        }
                    }

                    if (shouldDraw && actualId >= 0 && tile[tsId][actualId] != null && tile[tsId][actualId].image != null) {
                        g2.drawImage(tile[tsId][actualId].image, screenX, screenY, gp.tileSize, gp.tileSize, null);
                    }
                }
            }
        }

        // --- VẼ HIỆU ỨNG CỎ ---
        int tsId = 3;
        int targetId = 0;
        int col = 2;
        int row = 2;
        int offset = widthTileset.get(tsId);

        int adjustX = gp.tileSize / 2 - 16;
        int adjustY = gp.tileSize / 2 + 4;

        for (GrassEffect ge : grassEffects) {
            int screenX = ge.worldX - gp.player.worldX + gp.player.screenX + adjustX;
            int screenY = ge.worldY - gp.player.worldY + gp.player.screenY - adjustY;

            for (int r = 0; r < row; r++) {
                boolean shouldDraw = false;
                if (isForegroundPass && r == 1) shouldDraw = true;
                else if (!isForegroundPass && r == 0) shouldDraw = true;

                if (shouldDraw) {
                    for (int c = 0; c < col; c++) {
                        int pieceId = targetId + (r * offset) + c;
                        int frameId = pieceId + (ge.frameIndex * col);

                        if (tile[tsId][frameId] != null && tile[tsId][frameId].image != null) {
                            g2.drawImage(tile[tsId][frameId].image,
                                    screenX + (c * gp.tileSize),
                                    screenY + (r * gp.tileSize),
                                    gp.tileSize, gp.tileSize, null);
                        }
                    }
                }
            }
        }

        // ====================================================================
        // [THÊM MỚI] VẼ LƯỚI GRID DEBBUG BẰNG PHÍM SỐ 5
        // Chỉ vẽ ở pass cuối cùng (isForegroundPass) để đè lên mọi thứ trên map
        // ====================================================================
        if (isForegroundPass && gp.eManager != null && gp.eManager.showGrid) {
            // 1. VẼ LƯỚI BÌNH THƯỜNG (Màu đen mờ)
            g2.setColor(new java.awt.Color(0, 0, 0, 80));
            g2.setStroke(new java.awt.BasicStroke(1));

            int startCol = Math.floorDiv(cameraX, gp.tileSize);
            int endCol = Math.floorDiv(cameraX + gp.screenWidth, gp.tileSize) + 1;
            int startRow = Math.floorDiv(cameraY, gp.tileSize);
            int endRow = Math.floorDiv(cameraY + gp.screenHeight, gp.tileSize) + 1;

            // Vẽ các đường kẻ dọc (Cột)
            for (int colGrid = startCol; colGrid <= endCol; colGrid++) {
                int worldX = colGrid * gp.tileSize;
                int screenX = worldX - cameraX;
                g2.drawLine(screenX, 0, screenX, gp.screenHeight);
            }
            // Vẽ các đường kẻ ngang (Hàng)
            for (int rowGrid = startRow; rowGrid <= endRow; rowGrid++) {
                int worldY = rowGrid * gp.tileSize;
                int screenY = worldY - cameraY;
                g2.drawLine(0, screenY, gp.screenWidth, screenY);
            }

            // 2. VẼ ĐƯỜNG RANH GIỚI CỦA CÁC CHUNK MAP (Màu Đỏ nổi bật)
            // Cực kỳ hữu ích để sếp biết mình đang đứng ở mép Map nào!
            g2.setColor(new java.awt.Color(255, 0, 0, 150));
            g2.setStroke(new java.awt.BasicStroke(2));

            int startGridX = Math.floorDiv(startCol, gp.maxWorldCol);
            int endGridX = Math.floorDiv(endCol, gp.maxWorldCol);
            int startGridY = Math.floorDiv(startRow, gp.maxWorldRow);
            int endGridY = Math.floorDiv(endRow, gp.maxWorldRow);

            // Ranh giới dọc
            for(int gx = startGridX; gx <= endGridX; gx++) {
                int worldX = gx * gp.maxWorldCol * gp.tileSize;
                int screenX = worldX - cameraX;
                g2.drawLine(screenX, 0, screenX, gp.screenHeight);
            }
            // Ranh giới ngang
            for(int gy = startGridY; gy <= endGridY; gy++) {
                int worldY = gy * gp.maxWorldRow * gp.tileSize;
                int screenY = worldY - cameraY;
                g2.drawLine(0, screenY, gp.screenWidth, screenY);
            }

            // Trả lại nét liền mặc định
            g2.setStroke(new java.awt.BasicStroke(1));
        }
    }

    public void update() {
        updateChunks(gp.player.worldX, gp.player.worldY);

        for (AnimatedTile anim : animatedTiles) anim.update();
        for (GrassEffect ge : grassEffects) {
            ge.counter++;
            if (ge.counter > ANIM_SPEED_FAST) {
                ge.frameIndex++;
                if (ge.frameIndex >= 4) ge.alive = false;
                ge.counter = 0;
            }
        }
        grassEffects.removeIf(ge -> !ge.alive);

        // =============================================================
        // [THÊM MỚI] HỆ THỐNG RADAR HƯỚNG NHÌN ĐỘNG (DIRECTIONAL RADAR)
        // =============================================================
        int pGlobalCol = Math.floorDiv(gp.player.worldX, gp.tileSize);
        int pGlobalRow = Math.floorDiv(gp.player.worldY, gp.tileSize);

        int startCol = pGlobalCol;
        int endCol = pGlobalCol;
        int startRow = pGlobalRow;
        int endRow = pGlobalRow;

        // 1. Dịch chuyển vùng radar tùy theo hướng nhân vật đang nhìn
        switch (gp.player.direction) {
            case "up":
                startCol = pGlobalCol - 1; endCol = pGlobalCol + 1; // 2 bên: 1 ô
                startRow = pGlobalRow - 2; endRow = pGlobalRow + 1; // Trước: 2 ô (trừ Y), Sau: 1 ô (cộng Y)
                break;
            case "down":
                startCol = pGlobalCol - 1; endCol = pGlobalCol + 1; // 2 bên: 1 ô
                startRow = pGlobalRow - 1; endRow = pGlobalRow + 2; // Trước: 2 ô (cộng Y), Sau: 1 ô (trừ Y)
                break;
            case "left":
                startCol = pGlobalCol - 2; endCol = pGlobalCol + 1; // Trước: 2 ô (trừ X), Sau: 1 ô (cộng X)
                startRow = pGlobalRow - 1; endRow = pGlobalRow + 1; // 2 bên: 1 ô
                break;
            case "right":
                startCol = pGlobalCol - 1; endCol = pGlobalCol + 2; // Trước: 2 ô (cộng X), Sau: 1 ô (trừ X)
                startRow = pGlobalRow - 1; endRow = pGlobalRow + 1; // 2 bên: 1 ô
                break;
        }

        // 2. Quét các ô nằm trong vùng radar đã được tính toán ở trên
        for (int c = startCol; c <= endCol; c++) {
            for (int r = startRow; r <= endRow; r++) {

                int gridX = Math.floorDiv(c, gp.maxWorldCol);
                int gridY = Math.floorDiv(r, gp.maxWorldRow);
                int localCol = Math.floorMod(c, gp.maxWorldCol);
                int localRow = Math.floorMod(r, gp.maxWorldRow);

                MapChunk chunk = getChunkAt(gridX, gridY);
                if (chunk != null) {
                    for (int i = 0; i < chunk.layers.length; i++) {
                        if (chunk.layers[i].tilesetId == 25) {
                            int actualId = chunk.mapTileNum[i][localCol][localRow] - idOffset;
                            int cols = widthTileset.get(25);

                            // Chỉ bắt ô góc DƯỚI BÊN TRÁI của cửa
                            if (actualId >= cols && actualId < cols * 2 && actualId % 2 == 0) {
                                int topLeftId = actualId - cols;
                                int topLocalRow = localRow - 1;
                                int topGlobalRow = r - 1;

                                activateDoor(chunk, i, localCol, topLocalRow, topLeftId, c, topGlobalRow);
                            }
                        }
                    }
                }
            }
        }

        // 3. Cập nhật các cánh cửa đang chạy Animation
        for (int i = activeDoors.size() - 1; i >= 0; i--) {
            DoorEffect door = activeDoors.get(i);

            // BỞI VÌ CỬA LÀ HÌNH CHỮ NHẬT 2x2 (CHIẾM 2 Ô NGANG, 2 Ô DỌC)
            // Ta tính toán xem hình chữ nhật của CỬA có giao (chạm) với hình chữ nhật của RADAR không
            int doorStartCol = door.globalCol;
            int doorEndCol = door.globalCol + 1;
            int doorStartRow = door.globalRow;
            int doorEndRow = door.globalRow + 1;

            // Thuật toán kiểm tra 2 hình chữ nhật giao nhau (AABB Collision)
            boolean isIntersecting = (doorStartCol <= endCol && doorEndCol >= startCol &&
                    doorStartRow <= endRow && doorEndRow >= startRow);

            door.isPlayerNear = isIntersecting;
            door.update();

            // Nếu cửa đã đóng kín và nhân vật đi ra khỏi radar
            if (door.isFinished()) {
                activeDoors.remove(i);
            }
        }
    }
}