package Entity;

import main.GamePanel;
import Pokemon.Pokemon;
import Pokemon.PokemonType;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.LinkedList;

public class PokemonFollower {
    /// =========================================================
    /// 1. THÀNH PHẦN HỆ THỐNG & DỮ LIỆU (CORE & DATA)
    /// =========================================================
    GamePanel gp;
    public Pokemon currentPokemon;     // Dữ liệu con quái đang được gọi ra ngoài
    public boolean isFireType = false; // Phục vụ vẽ đốm lửa ở đuôi (Charmander, Cyndaquil...)

    /// =========================================================
    /// 2. TỌA ĐỘ VÀ HƯỚNG NHÌN (POSITION & DIRECTION)
    /// =========================================================
    public int worldX, worldY;
    public String direction = "down";

    /// =========================================================
    /// 3. ĐIỀU KHIỂN HOẠT ẢNH (SPRITES & ANIMATION)
    /// =========================================================
    public BufferedImage[][] sprites;
    public int spriteCounter = 0;
    public int spriteNum = 1;          // Frame bước chân (1 -> 2 -> 1)

    /// =========================================================
    /// 4. THUẬT TOÁN BÁM ĐUÔI (FOLLOWING HISTORY LOGIC)
    /// Queue lưu lại từng bước chân của Player để đi theo đúng vết
    /// =========================================================
    private final LinkedList<PositionRecord> history = new LinkedList<>();
    private int lastPlayerX = -1;
    private int lastPlayerY = -1;

    /// =========================================================
    /// 5. TRÍ TUỆ NHÂN TẠO NHÀN RỖI (IDLE AI & WANDERING)
    /// Tự động đi dạo loanh quanh vờn hoa bắt bướm khi chủ đứng im
    /// =========================================================
    private boolean isIdle = false;
    private int idleTimer = 0;         // Đếm thời gian chủ đứng im để bắt đầu đi dạo
    private int actionLockCounter = 0; // Đếm thời gian đứng lại trước khi đổi hướng đi dạo
    private int anchorX, anchorY;      // Mỏ neo (Tọa độ nơi chủ nhân đang đứng để không đi quá xa)

    // --- Tọa độ mục tiêu đi dạo (Tuyệt đối, chống lỗi dịch chuyển tức thời) ---
    private int targetWanderX = -1;
    private int targetWanderY = -1;
    private final int wanderSpeed = 2; // Tốc độ lững thững dạo chơi (Đi chậm hơn chủ nhân)

    public PokemonFollower(GamePanel gp) {
        this.gp = gp;
    }

    public void setFollower(Pokemon p) {
        this.currentPokemon = p;
        if (p != null) {
            this.sprites = gp.spriteM.getFollowerSprites(p);

            this.isFireType = (p.base.type1 == PokemonType.FIRE || p.base.type2 == PokemonType.FIRE);

            resetPosition(); // Gọi chung 1 hàm cho đồng bộ
        } else {
            this.sprites = null;
        }
    }

    // =======================================================
    // HÀM DỊCH CHUYỂN TỨC THỜI (DÙNG KHI QUA MAP / VÀO NHÀ)
    // =======================================================
    public void resetPosition() {
        if (currentPokemon == null) return;

        // BỎ VIỆC CỘNG/TRỪ OFFSET Ở ĐÂY!
        // Ép Pokémon đứng chung đúng 1 viên gạch với Player tại cửa
        this.worldX = gp.player.worldX;
        this.worldY = gp.player.worldY;
        this.direction = gp.player.direction;

        // Xóa sạch trí nhớ về đường đi ở Map cũ
        history.clear();
        // Cố tình không thêm tọa độ mới vào history ở đây.
        // Khi Player autoWalk, history sẽ tự sinh ra và nó sẽ tự bám theo sau lưng!

        // Cập nhật lại tọa độ gốc để AI không bị giật
        lastPlayerX = gp.player.worldX;
        lastPlayerY = gp.player.worldY;

        // Reset AI
        isIdle = false;
        idleTimer = 0;
        targetWanderX = this.worldX;
        targetWanderY = this.worldY;
    }

    // =======================================================
    // HÀM ÉP BUỘC CHỈ ĐI GÓC VUÔNG (CHỮ L) ĐỂ TÌM ĐƯỜNG VỀ CHỦ
    // =======================================================
    private void moveOrthogonalTo(int tx, int ty, int speed) {
        boolean isMoving = false;

        // Ưu tiên đi hết trục X
        if (this.worldX != tx) {
            if (this.worldX < tx) {
                this.worldX += speed;
                if (this.worldX > tx) this.worldX = tx; // Chống lố
                direction = "right";
            } else {
                this.worldX -= speed;
                if (this.worldX < tx) this.worldX = tx;
                direction = "left";
            }
            isMoving = true;
        }
        // Sau đó mới đi trục Y
        else if (this.worldY != ty) {
            if (this.worldY < ty) {
                this.worldY += speed;
                if (this.worldY > ty) this.worldY = ty;
                direction = "down";
            } else {
                this.worldY -= speed;
                if (this.worldY < ty) this.worldY = ty;
                direction = "up";
            }
            isMoving = true;
        }

        // Hoạt ảnh đảo chân nhịp nhàng theo gia tốc
        if (isMoving) {
            spriteCounter++;

            // Vận tốc càng cao, delay giữa 2 frame càng ngắn (Chân bước càng nhanh)
            // Tốc độ gốc = delay 8. Tốc độ cao = delay ép xuống tận 2.
            int animDelay = Math.max(2, 8 - (speed - gp.player.speed));

            if (spriteCounter > animDelay) {
                spriteNum++;
                if (spriteNum > 4) spriteNum = 1;
                spriteCounter = 0;
            }
        } else {
            if (isIdle) spriteNum = 1;
        }
    }

    public void update() {
        if (currentPokemon == null || sprites == null) return;

        int safeSpeed = Math.max(1, gp.player.speed); // Lá chắn chia cho 0
        int targetDelayFrames = Math.max(1, (gp.tileSize * 2) / safeSpeed); // Khoảng cách chuẩn 1 ô

        // 1. GHI VẾT CHÂN VÀO LỊCH SỬ NẾU PLAYER DI CHUYỂN
        if (gp.player.worldX != lastPlayerX || gp.player.worldY != lastPlayerY) {
            history.add(new PositionRecord(gp.player.worldX, gp.player.worldY, gp.player.direction));
            lastPlayerX = gp.player.worldX;
            lastPlayerY = gp.player.worldY;

            isIdle = false;
            idleTimer = 0;
        }

        // =======================================================
        // 2. LOGIC ĐI THEO CHỦ (PERFECT FOLLOWER)
        // =======================================================
        if (!isIdle) {
            if (history.size() > targetDelayFrames) {
                PositionRecord target = history.peek();

                // Tính khoảng cách xem quái có đang bị lệch khỏi quỹ đạo không (do vừa đi chơi về)
                int distToTarget = Math.abs(this.worldX - target.x) + Math.abs(this.worldY - target.y);

                // A. NẾU BỊ LỆCH QUỸ ĐẠO (Đang ở xa) -> CO GIÒ CHẠY VỀ QUỸ ĐẠO
                if (distToTarget > safeSpeed) {
                    moveOrthogonalTo(target.x, target.y, safeSpeed * 2); // Chạy nhanh gấp đôi để vào hàng
                }
                // B. NẾU ĐÃ NẰM TRÊN QUỸ ĐẠO -> COPY Y CHANG BƯỚC ĐI CỦA PLAYER
                else {
                    PositionRecord step = history.poll(); // Rút hẳn vết chân ra
                    this.worldX = step.x;
                    this.worldY = step.y;
                    this.direction = step.direction;

                    // Chạy hoạt ảnh đảo chân bình thường
                    spriteCounter++;
                    if (spriteCounter > 8) {
                        spriteNum++;
                        if (spriteNum > 4) spriteNum = 1;
                        spriteCounter = 0;
                    }
                }
            }
            // Khi player dừng lại, hoặc hàng đợi chưa đủ 1 ô
            else if (!history.isEmpty()) {
                PositionRecord target = history.peek();
                int distToTarget = Math.abs(this.worldX - target.x) + Math.abs(this.worldY - target.y);

                // Nếu đang mải chơi xa -> Phóng về đúng điểm sát đít Player
                if (distToTarget > safeSpeed) {
                    moveOrthogonalTo(target.x, target.y, safeSpeed * 2);
                }
                // Đã đứng sát đít -> Đứng im chờ Player đi tiếp, hoặc đếm giờ để đi dạo (Idle)
                else {
                    spriteNum = 1;
                    idleTimer++;
                    if (idleTimer > 90) { // Đứng im 1.5 giây thì bật Idle
                        isIdle = true;
                        anchorX = this.worldX;
                        anchorY = this.worldY;
                        targetWanderX = this.worldX;
                        targetWanderY = this.worldY;
                    }
                }
            }
        }
        // =======================================================
        // 3. LOGIC AI TỰ ĐỘNG (KHI IDLE)
        // =======================================================
        else {
            actionLockCounter++;
            if (actionLockCounter > 90) {
                actionLockCounter = 0;
                java.util.Random random = new java.util.Random();
                int action = random.nextInt(100);

                if (action < 40) {
                    String[] dirs = {"up", "down", "left", "right"};
                    direction = dirs[random.nextInt(4)];
                    targetWanderX = this.worldX;
                    targetWanderY = this.worldY;
                } else if (action < 80) {
                    int maxDist = gp.tileSize * 2;
                    targetWanderX = anchorX + (random.nextInt(maxDist * 2 + 1) - maxDist);
                    targetWanderY = anchorY + (random.nextInt(maxDist * 2 + 1) - maxDist);
                } else {
                    direction = gp.player.direction;
                    targetWanderX = this.worldX;
                    targetWanderY = this.worldY;
                }
            }

            moveOrthogonalTo(targetWanderX, targetWanderY, wanderSpeed);
        }
    }

    public void draw(Graphics2D g2) {
        if (currentPokemon == null || sprites == null) return;

        int dirIndex = 0;
        switch (direction) {
            case "down": dirIndex = 0; break;
            case "left": dirIndex = 1; break;
            case "right": dirIndex = 2; break;
            case "up": dirIndex = 3; break;
        }

        int frameIndex = spriteNum - 1;
        BufferedImage image = sprites[dirIndex][frameIndex];

        int screenX = worldX - gp.player.worldX + gp.player.screenX - gp.tileSize;
        int screenY = worldY - gp.player.worldY + gp.player.screenY - gp.tileSize * 3 + gp.tileSize / 8;

        g2.drawImage(image, screenX, screenY, gp.tileSize * 4, gp.tileSize * 4, null);
    }

    private static class PositionRecord {
        int x, y; String direction;
        public PositionRecord(int x, int y, String dir) {
            this.x = x; this.y = y; this.direction = dir;
        }
    }
}