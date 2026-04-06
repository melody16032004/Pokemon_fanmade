package Entity;

import Pokemon.EncounterMethod;
import Pokemon.Pokemon;
import Pokemon.MoveRegistry;
import Pokemon.AbilityManager;
import World.MapChunk;
import World.TeleportData;
import World.TileManager;
import World.WorldLayoutData;
import main.GamePanel;

import java.awt.*;

public class PlayerMovementHandler {
    Player player;
    GamePanel gp;

    // =========================================================
    // [MỚI] BIẾN QUẢN LÝ ĐỘ TRỄ QUAY MẶT (TURN DELAY)
    // =========================================================
    int turnDelayCounter = 0;
    final int TURN_DELAY = 4; // Cần giữ phím 6 frame (khoảng 0.1s) thì mới bắt đầu đi

    public PlayerMovementHandler(Player player) {
        this.player = player;
        this.gp = player.gp;
    }

    // =========================================================
    // [THUẬT TOÁN MỚI] ĐI BỘ CƯỠNG CHẾ THEO HÌNH CHỮ L
    // =========================================================
    private void handleTrainerApproach() {
        // Đang lỡ dở bước đi thì đi cho nốt vào trọn vẹn 1 ô gạch
        if (player.moving) {
            int activeSpeed = 4; // Bắt buộc đi bộ từ từ (Cinematic)
            switch(player.direction) {
                case "up": player.worldY -= activeSpeed; break;
                case "down": player.worldY += activeSpeed; break;
                case "left": player.worldX -= activeSpeed; break;
                case "right": player.worldX += activeSpeed; break;
            }
            player.pixelCounter += activeSpeed;
            if (player.pixelCounter >= gp.tileSize) {
                player.moving = false;
                player.pixelCounter = 0;
            }
            return; // Chưa đi xong ô gạch thì khoan tính toán tiếp
        }

        // Đã đứng gọn trong 1 ô, bắt đầu tính toán định hướng
        NPC trainer = gp.npcM.targetTrainer;
        int tCol = Math.floorDiv(trainer.worldX, gp.tileSize);
        int tRow = Math.floorDiv(trainer.worldY, gp.tileSize);
        int pCol = Math.floorDiv(player.worldX, gp.tileSize);
        int pRow = Math.floorDiv(player.worldY, gp.tileSize);

        int targetCol = tCol;
        int targetRow = tRow;

        // Điểm mục tiêu: Cách Trainer đúng 2 ô gạch (để vừa khít kích thước 2x2)
        if (trainer.direction.equals("up")) targetRow = tRow - 2;
        else if (trainer.direction.equals("down")) targetRow = tRow + 2;
        else if (trainer.direction.equals("left")) targetCol = tCol - 2;
        else if (trainer.direction.equals("right")) targetCol = tCol + 2;

        // KIỂM TRA ĐÃ ĐẾN ĐÍCH CHƯA
        if (pCol == targetCol && pRow == targetRow) {
            // Tới nơi! Ép quay mặt đối diện để nhìn nhau đắm đuối
            if (trainer.direction.equals("up")) player.direction = "down";
            else if (trainer.direction.equals("down")) player.direction = "up";
            else if (trainer.direction.equals("left")) player.direction = "right";
            else if (trainer.direction.equals("right")) player.direction = "left";

            // =========================================================
            // [ĐÃ SỬA] Hủy trạng thái cưỡng chế và KÍCH HOẠT HỘI THOẠI!
            // =========================================================
            gp.npcM.isApproachingTrainer = false;
            gp.npcM.targetTrainer = null;

            // Mở khung thoại lên thay vì vào Battle trực tiếp!
            if (trainer.dialogId != null && !trainer.dialogId.isEmpty()) {
                gp.dialogM.startDialogNode(trainer.dialogId);
            }
            return;
        }

        // TÌM HƯỚNG BƯỚC TIẾP THEO (ZÍCH DẮC CHỮ L CHUẨN XÁC)
        String nextDir = "";
        if (trainer.direction.equals("left") || trainer.direction.equals("right")) {
            // NPC nhìn ngang -> Player phải căn chỉnh Y (Row) trước cho thẳng hàng
            if (pRow > targetRow) nextDir = "up";
            else if (pRow < targetRow) nextDir = "down";
                // Y chuẩn rồi thì mới tiến lại gần theo X
            else if (pCol > targetCol) nextDir = "left";
            else if (pCol < targetCol) nextDir = "right";
        } else {
            // NPC nhìn dọc -> Player phải căn chỉnh X (Col) trước cho thẳng hàng
            if (pCol > targetCol) nextDir = "left";
            else if (pCol < targetCol) nextDir = "right";
                // X chuẩn rồi thì mới tiến lại gần theo Y
            else if (pRow > targetRow) nextDir = "up";
            else if (pRow < targetRow) nextDir = "down";
        }

        // Khởi động bước chân
        if (!nextDir.isEmpty()) {
            player.direction = nextDir;
            player.moving = true;
            if (player.spriteNum == 1) player.spriteNum = 2; else player.spriteNum = 1;
        }
    }

    public void update() {
        if (gp.battleM.isEncountering || gp.battleM.inBattle || gp.battleM.isExitingBattle) {
            return;
        }

        // NẾU BỊ BẮT -> ĐÓNG BĂNG HOÀN TOÀN BỘ ĐIỀU KHIỂN ĐỂ ĐI BỘ CUTSCENE
        if (gp.npcM.isApproachingTrainer && gp.npcM.targetTrainer != null) {
            handleTrainerApproach();
            player.updateCamera();
            return;
        }

        if (!player.moving) {
            if (player.keyH.cPressed) {
                player.keyH.cPressed = false;

                if (gp.dialogM.postDialogDelay > 0) return;

                for (int distance = 1; distance <= 2; distance++) {
                    int targetGlobalCol = Math.floorDiv(player.worldX, gp.tileSize);
                    int targetGlobalRow = Math.floorDiv(player.worldY, gp.tileSize);

                    switch (player.direction) {
                        case "up": targetGlobalRow -= distance; break;
                        case "down": targetGlobalRow += distance; break;
                        case "left": targetGlobalCol -= distance; break;
                        case "right": targetGlobalCol += distance; break;
                    }

                    int currentGridX = Math.floorDiv(targetGlobalCol, gp.maxWorldCol);
                    int currentGridY = Math.floorDiv(targetGlobalRow, gp.maxWorldRow);

                    int targetLocalCol = Math.floorMod(targetGlobalCol, gp.maxWorldCol);
                    int targetLocalRow = Math.floorMod(targetGlobalRow, gp.maxWorldRow);

                    MapChunk currentChunk = gp.tileM.getChunkAt(currentGridX, currentGridY);
                    int currentMapId = (currentChunk != null) ? currentChunk.mapId : -1;

                    if (currentMapId != -1) {
                        boolean foundNPC = false;
                        for (Entity.NPC npc : gp.npcM.npcs) {
                            int npcGlobalCol = Math.floorDiv(npc.worldX, gp.tileSize);
                            int npcGlobalRow = Math.floorDiv(npc.worldY, gp.tileSize);

                            int npcLocalCol = Math.floorMod(npcGlobalCol, gp.maxWorldCol);
                            int npcLocalRow = Math.floorMod(npcGlobalRow, gp.maxWorldRow);

                            if (npc.mapId == currentMapId && npcLocalCol == targetLocalCol && npcLocalRow == targetLocalRow) {
                                foundNPC = true;

                                switch (player.direction) {
                                    case "up": npc.direction = "down"; break;
                                    case "down": npc.direction = "up"; break;
                                    case "left": npc.direction = "right"; break;
                                    case "right": npc.direction = "left"; break;
                                }

                                if (npc.dialogId != null && !npc.dialogId.isEmpty()) {
                                    Trainer t = gp.trainerM.trainers.get(npc.dialogId);
                                    if (t != null && t.isDefeated) {
                                        gp.dialogM.startDialogNode(t.defeatDialogId);
                                    } else {
                                        gp.dialogM.startDialogNode(npc.dialogId);
                                    }
                                } else {
                                    if (npc.cutType == 1) gp.dialogM.startDialog("Welcome to Pokemon Center!");
                                    else gp.dialogM.startDialog("Xin chao! Toi la NPC.");
                                }
                                return;
                            }
                        }

                        if (!foundNPC) {
                            if (gp.dialogM.startDialogByKey(currentMapId, targetLocalCol, targetLocalRow)) {
                                return;
                            }
                        }
                    }
                }
            }

            if (player.onPath && gp.pathFinder.pathList.size() > 0) {
                int nextGlobalCol = gp.pathFinder.pathList.get(0).col;
                int nextGlobalRow = gp.pathFinder.pathList.get(0).row;

                int currentGlobalCol = Math.floorDiv(player.worldX, gp.tileSize);
                int currentGlobalRow = Math.floorDiv(player.worldY, gp.tileSize);

                if (currentGlobalRow > nextGlobalRow) player.direction = "up";
                else if (currentGlobalRow < nextGlobalRow) player.direction = "down";
                else if (currentGlobalCol > nextGlobalCol) player.direction = "left";
                else if (currentGlobalCol < nextGlobalCol) player.direction = "right";

                player.collisionOn = false;
                gp.cChecker.checkTile(player);

                if (player.collisionOn) {
                    player.onPath = false;
                    gp.pathFinder.showTarget = false;
                    gp.pathFinder.pathList.clear();
                    turnDelayCounter = 0;
                } else {
                    int destColId = gp.cChecker.getCollisionIdAt(nextGlobalCol, nextGlobalRow);

                    if (destColId == 16078) {
                        gp.tileM.spawnGrassEffect(nextGlobalCol * gp.tileSize, nextGlobalRow * gp.tileSize);
                        if (new java.util.Random().nextInt(100) < 10) player.pendingEncounter = true;
                    } else if (destColId == 16079) {
                        if (new java.util.Random().nextInt(100) < 5) player.pendingEncounter = true;
                    }

                    turnDelayCounter = TURN_DELAY;
                    player.moving = true;

                    if (player.keyH.runToggled) {
                        player.speed = 8;
                        player.isRunning = true;
                    } else {
                        player.speed = 4;
                        player.isRunning = false;
                    }

                    if (player.spriteNum == 1) player.spriteNum = 2; else player.spriteNum = 1;

                    if (!gp.pathFinder.pathList.isEmpty()) {
                        gp.pathFinder.pathList.removeFirst();
                    }
                    if (player.pendingEncounter) {
                        gp.pathFinder.pathList.clear();
                    }
                    if (gp.pathFinder.pathList.isEmpty()) {
                        player.onPath = false;
                        gp.pathFinder.showTarget = false;
                    }
                }
            }
            else if (player.autoWalking) {
                player.moving = true;
                player.direction = gp.nextForceDirection;
                if (player.spriteNum == 1) player.spriteNum = 2;
                else player.spriteNum = 1;
            }
            else if (player.keyH.upPressed || player.keyH.downPressed || player.keyH.leftPressed || player.keyH.rightPressed) {
                player.onPath = false;
                gp.pathFinder.showTarget = false;

                String intendedDirection = player.direction;
                if (player.keyH.upPressed) intendedDirection = "up";
                else if (player.keyH.downPressed) intendedDirection = "down";
                else if (player.keyH.leftPressed) intendedDirection = "left";
                else if (player.keyH.rightPressed) intendedDirection = "right";

                if (!player.direction.equals(intendedDirection)) {
                    player.direction = intendedDirection;
                    turnDelayCounter = 0;
                }
                else {
                    turnDelayCounter++;

                    if (turnDelayCounter >= TURN_DELAY) {

                        if (player.keyH.runToggled) {
                            player.speed = 8;
                            player.isRunning = true;
                        } else {
                            player.speed = 4;
                            player.isRunning = false;
                        }

                        int destGlobalCol = Math.floorDiv(player.worldX, gp.tileSize);
                        int destGlobalRow = Math.floorDiv(player.worldY, gp.tileSize);

                        switch (player.direction) {
                            case "up": destGlobalRow--; break;
                            case "down": destGlobalRow++; break;
                            case "left": destGlobalCol--; break;
                            case "right": destGlobalCol++; break;
                        }

                        int currentGridX = Math.floorDiv(destGlobalCol, gp.maxWorldCol);
                        int currentGridY = Math.floorDiv(destGlobalRow, gp.maxWorldRow);
                        int localCol = Math.floorMod(destGlobalCol, gp.maxWorldCol);
                        int localRow = Math.floorMod(destGlobalRow, gp.maxWorldRow);

                        MapChunk currentChunk = gp.tileM.getChunkAt(currentGridX, currentGridY);
                        if (currentChunk != null) {
                            for (TeleportData tp : gp.tileM.teleports) {
                                if (currentChunk.mapId == tp.mapId && localCol == tp.col && localRow == tp.row) {
                                    WorldLayoutData targetLayout = gp.tileM.worldLayouts.get(tp.targetMapId);
                                    if (targetLayout != null) {
                                        int globalTargetX = (targetLayout.gridX * gp.maxWorldCol + tp.targetCol) * gp.tileSize;
                                        int globalTargetY = (targetLayout.gridY * gp.maxWorldRow + tp.targetRow) * gp.tileSize;
                                        gp.startTransition(tp.targetMapId, globalTargetX, globalTargetY, tp.forceDirection);
                                        return;
                                    }
                                }
                            }
                        }

                        player.collisionOn = false;
                        gp.cChecker.checkTile(player);

                        int destColId = gp.cChecker.getCollisionIdAt(destGlobalCol, destGlobalRow);

                        if (destColId == 239) {
                            if (player.direction.equals("down")) {
                                player.isJumping = true;
                                player.collisionOn = false;
                            } else {
                                player.collisionOn = true;
                            }
                        }

                        int destChunkX = Math.floorDiv(destGlobalCol, gp.maxWorldCol);
                        int destChunkY = Math.floorDiv(destGlobalRow, gp.maxWorldRow);
                        MapChunk destChunk = gp.tileM.getChunkAt(destChunkX, destChunkY);
                        int destMapId = (destChunk != null) ? destChunk.mapId : -1;
                        int localCol_clone = localCol, localRow_clone =  localRow;
                        switch (player.direction) {
                            case "up": localRow_clone--; break;
                            case "down": localRow_clone++; break;
                            case "left": localCol_clone--; break;
                            case "right": localCol_clone++; break;
                        }

                        if (destMapId != -1) {
                            // =========================================================
                            // [ĐÃ TRẢ LẠI] LOG GHI ID MAP VÀ TỌA ĐỘ
                            // =========================================================
                            System.out.println("Map: [" + destMapId + " | " + localCol_clone + "," + localRow_clone + "]");

                            Rectangle currentPlayerHitbox = new Rectangle();
                            currentPlayerHitbox.width = gp.tileSize * 2;
                            currentPlayerHitbox.height = gp.tileSize * 2;

                            currentPlayerHitbox.x = player.worldX;
                            if (player.direction.equals("right")) {
                                currentPlayerHitbox.x -= 0;
                            }

                            currentPlayerHitbox.y = player.worldY + gp.tileSize;
                            if (player.direction.equals("down")){
                                currentPlayerHitbox.y = player.worldY + gp.tileSize;
                            }

                            Rectangle futurePlayerHitbox = new Rectangle(currentPlayerHitbox);
                            int epsilon = 2;
                            switch (player.direction) {
                                case "up":
                                    futurePlayerHitbox.y -= (gp.tileSize + epsilon);
                                    futurePlayerHitbox.height += epsilon;
                                    break;
                                case "down":
                                    futurePlayerHitbox.y += gp.tileSize;
                                    futurePlayerHitbox.height += epsilon;
                                    break;
                                case "left":
                                    futurePlayerHitbox.x -= (gp.tileSize + epsilon);
                                    futurePlayerHitbox.width += epsilon;
                                    break;
                                case "right":
                                    futurePlayerHitbox.x += gp.tileSize;
                                    futurePlayerHitbox.width += epsilon;
                                    break;
                            }

                            for (Entity.NPC npc : gp.npcM.npcs) {
                                if (npc.mapId == destMapId) {
                                    Rectangle npcHitbox = new Rectangle();
                                    if (npc.solidArea != null) {
                                        npcHitbox.x = npc.worldX + npc.solidArea.x;
                                        npcHitbox.y = npc.worldY + npc.solidArea.y;
                                        npcHitbox.width = npc.solidArea.width;
                                        npcHitbox.height = npc.solidArea.height;
                                    } else {
                                        npcHitbox.x = npc.worldX;
                                        npcHitbox.y = npc.worldY;
                                        npcHitbox.width = gp.tileSize;
                                        npcHitbox.height = gp.tileSize;
                                    }

                                    if (futurePlayerHitbox.intersects(npcHitbox)) {
                                        player.collisionOn = true;
                                        break;
                                    }
                                }
                            }
                        }

                        if (!player.collisionOn) {
                            player.moving = true;

                            if (destColId == 16078 || destColId == 16079) {
                                if (destColId == 16078) {
                                    gp.tileM.spawnGrassEffect(destGlobalCol * gp.tileSize, destGlobalRow * gp.tileSize);
                                    if (new java.util.Random().nextInt(100) < 10) player.pendingEncounter = true;
                                }
                                else if (destColId == 16079) {
                                    if (new java.util.Random().nextInt(100) < 5) player.pendingEncounter = true;
                                }
                            }

                            if (player.spriteNum == 1) player.spriteNum = 2;
                            else player.spriteNum = 1;
                        }
                    }
                }
            }
            else {
                turnDelayCounter = 0;
            }
        }

        if (player.moving) {
            int activeSpeed = player.isJumping ? 2 : player.speed;

            switch(player.direction) {
                case "up": player.worldY -= activeSpeed; break;
                case "down": player.worldY += activeSpeed; break;
                case "left": player.worldX -= activeSpeed; break;
                case "right": player.worldX += activeSpeed; break;
            }

            player.pixelCounter += activeSpeed;
            int targetDistance = player.isJumping ? (gp.tileSize * 3) : gp.tileSize * 1;

            if (player.pixelCounter >= targetDistance) {
                player.moving = false;
                player.pixelCounter = 0;
                if (player.autoWalking) player.autoWalking = false;
                if (player.isJumping) player.isJumping = false;

                if (player.pendingEncounter) {
                    player.pendingEncounter = false;
                    player.onPath = false;
                    gp.pathFinder.showTarget = false;
                    gp.pathFinder.pathList.clear();

                    int globalCol = Math.floorDiv(player.worldX, gp.tileSize);
                    int globalRow = Math.floorDiv(player.worldY, gp.tileSize);
                    int gridX = Math.floorDiv(globalCol, gp.maxWorldCol);
                    int gridY = Math.floorDiv(globalRow, gp.maxWorldRow);

                    MapChunk chunk = gp.tileM.getChunkAt(gridX, gridY);
                    int currentMapId = (chunk != null) ? chunk.mapId : 1;

                    int currentTileId = gp.cChecker.getCollisionIdAt(globalCol, globalRow);
                    EncounterMethod method = EncounterMethod.GRASS;

                    if (currentTileId == 16079) method = EncounterMethod.CAVE;

                    Pokemon wildPkm = gp.encounterManager.getRandomEncounter(currentMapId, method);

                    if (wildPkm != null) {
                        gp.battleM.setupWildBattle(wildPkm);
//                        DemoTrainer();
                        player.keyH.upPressed = false; player.keyH.downPressed = false;
                        player.keyH.leftPressed = false; player.keyH.rightPressed = false;
                    }
                }
            }
        }
        player.updateCamera();
    }
    // 0559067404
    public void DemoTrainer() {
        Trainer bugCatcher = new Trainer("id_demo", "Timmy", "Bug Catcher", 15, "", false,0,0,0,0);

        // ==========================================
        // 1. Caterpie (ID: 10)
        // ==========================================
        Pokemon p1 = new Pokemon(gp.pokedex.getBase(10), 6, 0, false, false);

        // [THÊM MỚI] Gắn Ability mặc định (Sẽ tự động lấy Shield Dust)
        p1.ability = AbilityManager.getAbilityById(p1.base.ability1Id);

        p1.setMove(0, MoveRegistry.getMove(33)); // 33: TACKLE
        p1.currentPP[0] = p1.moves[0].maxPP;
        p1.setMove(1, MoveRegistry.getMove(81)); // 81: STRING SHOT
        p1.currentPP[1] = p1.moves[1].maxPP;
        bugCatcher.addPokemon(p1);

        // ==========================================
        // 2. Weedle (ID: 13)
        // ==========================================
        Pokemon p2 = new Pokemon(gp.pokedex.getBase(13), 6, 0, false, false);

        // [THÊM MỚI] Gắn Ability mặc định (Sẽ tự động lấy Shield Dust)
        p2.ability = AbilityManager.getAbilityById(p2.base.ability1Id);

        p2.setMove(0, MoveRegistry.getMove(40)); // 40: POISON STING
        p2.currentPP[0] = p2.moves[0].maxPP;
        p2.setMove(1, MoveRegistry.getMove(81)); // 81: STRING SHOT
        p2.currentPP[1] = p2.moves[1].maxPP;
        bugCatcher.addPokemon(p2);

        // ==========================================
        // 3. Kakuna (ID: 14)
        // ==========================================
        Pokemon p3 = new Pokemon(gp.pokedex.getBase(14), 6, 0, false, false);

        // [THÊM MỚI] Gắn Ability mặc định (Sẽ tự động lấy Shed Skin)
        p3.ability = AbilityManager.getAbilityById(p3.base.ability1Id);

        p3.setMove(0, MoveRegistry.getMove(106)); // 106: HARDEN
        p3.currentPP[0] = p3.moves[0].maxPP;
        bugCatcher.addPokemon(p3);

        // Kích hoạt trận đấu
        gp.battleM.setupTrainerBattle(bugCatcher);
    }
}