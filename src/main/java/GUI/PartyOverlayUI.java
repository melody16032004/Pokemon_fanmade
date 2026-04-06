package GUI;

import Pokemon.Pokemon;
import Pokemon.SpriteAnim;
import Pokemon.StatusCondition; // THÊM IMPORT NÀY
import main.GamePanel;
import utils.GameUtils;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Objects;
import javax.imageio.ImageIO;

public class PartyOverlayUI {
    GamePanel gp;
    BufferedImage slotBg;

    // Cấu hình kích thước
    private final int slotW = 48;
    private final int slotH = 50;
    private final int spacing = 5;

    // =======================================================
    // CÁC BIẾN QUẢN LÝ TRẠNG THÁI KÉO THẢ (DRAG & DROP)
    // =======================================================
    private boolean isDragging = false;
    private int draggedSlotIndex = -1;
    private int mouseX, mouseY; // Tọa độ chuột hiện tại để vẽ Pokemon bay theo

    public PartyOverlayUI(GamePanel gp) {
        this.gp = gp;
        loadImages();
    }

    private void loadImages() {
        try {
            slotBg = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/battle/menu/team_party_slot.png")));
        } catch (Exception e) {
            System.out.println("Lỗi load ảnh team_party_slot: " + e.getMessage());
        }
    }

    // =======================================================
    // HÀM TIỆN ÍCH: LẤY ẢNH POKEMON CHUẨN
    // =======================================================
    private Image getPokemonImage(Pokemon p) {
        int pId = p.base.id;
        SpriteAnim pkmAnim = p.isShiny ? gp.spriteM.animEnemyShiny.get(pId) : gp.spriteM.animEnemyNormal.get(pId);

        if (pkmAnim != null) {
//            pkmAnim.update();
            return pkmAnim.getCurrentFrame();
        } else {
            return p.isShiny ? gp.spriteM.pkmEnemyShiny.get(pId) : gp.spriteM.pkmEnemyNormal.get(pId);
        }
    }

    public void draw(Graphics2D g2) {
        if (gp.battleM != null && gp.battleM.inBattle) return;

        int totalHeight = (6 * slotH) + (5 * spacing);
        int startY = (gp.uiHeight - totalHeight) / 2;
        int startX = gp.uiWidth - slotW - 15;

        // VẼ 6 Ô POKEMON
        for (int i = 0; i < 6; i++) {
            int currentY = startY + (i * (slotH + spacing));

            // 1. Vẽ Background của Slot
            if (slotBg != null) {
                g2.drawImage(slotBg, startX, currentY, slotW, slotH, null);
            } else {
                g2.setColor(GameUtils.getColor(0, 0, 0, 150));
                g2.fillRoundRect(startX, currentY, slotW, slotH, 10, 10);
            }

            // 2. Lấy Pokemon từ trong Party ra
            if (gp.player != null && gp.player.party != null && gp.player.party.members[i] != null) {
                Pokemon p = gp.player.party.members[i];

                // [KÉO THẢ]: Nếu con này đang bị "cầm" lên, làm mờ cái ô gốc của nó
                if (isDragging && i == draggedSlotIndex) {
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
                }

                Image pkmImg = getPokemonImage(p);

                // --- VẼ ẢNH POKEMON CÓ ÉP TỶ LỆ CHUẨN ---
                if (pkmImg != null) {
                    int imgW = pkmImg.getWidth(null);
                    int imgH = pkmImg.getHeight(null);

                    if (imgW > 0 && imgH > 0) {
                        float baseScale = Math.min(40f / imgW, 40f / imgH);
                        float customScale = 1.5f;
                        float finalScale = baseScale * customScale;

                        int drawW = (int) (imgW * finalScale);
                        int drawH = (int) (imgH * finalScale);

                        int drawX = startX + (slotW - drawW) / 2;
                        int drawY = currentY + (slotH - drawH) / 2 - 16;

                        Object originalInterpolationHint = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
                        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

                        g2.drawImage(pkmImg, drawX, drawY, drawW, drawH, gp);

                        if (originalInterpolationHint != null) {
                            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, originalInterpolationHint);
                        }
                    }
                }

                // --- VẼ THANH MÁU NHỎ (HP BAR) ---
                int barW = slotW - 16;
                int barH = 3;
                int barX = startX + 8;
                int barY = currentY + slotH - barH - 8;

                g2.setColor(Color.DARK_GRAY);
                g2.fillRect(barX, barY, barW, barH);

                float hpPercent = Math.max(0f, Math.min(1.0f, (float) p.currentHp / p.maxHp));
                int hpFillW = (int) (barW * hpPercent);

                if (hpPercent > 0.5f) g2.setColor(Color.GREEN);
                else if (hpPercent > 0.2f) g2.setColor(Color.YELLOW);
                else g2.setColor(Color.RED);

                if (hpFillW > 0) {
                    g2.fillRect(barX, barY, hpFillW, barH);
                }

                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(1));
                g2.drawRect(barX, barY, barW, barH);

                // =======================================================
                // [THÊM MỚI] HIỆU ỨNG OVERLAY TRẠNG THÁI (STATUS / FAINTED)
                // =======================================================
                if (p.currentHp <= 0) {
                    // Ưu tiên cao nhất: Ngất xỉu (Màu Đỏ)
                    g2.setColor(GameUtils.getColor(255, 0, 0, 100));
                    g2.fillRoundRect(startX, currentY, slotW, slotH, 5, 5);
                }
                else if (p.status != null) {
                    // Kiểm tra các bệnh vĩnh viễn
                    Color statusColor = null;
                    switch (p.status) {
                        case POISON:
                        case BADLY_POISONED:
                            statusColor = GameUtils.getColor(160, 64, 160, 100); // Tím (Độc)
                            break;
                        case BURN:
                            statusColor = GameUtils.getColor(255, 100, 0, 100); // Cam (Bỏng)
                            break;
                        case PARALYZE:
                            statusColor = GameUtils.getColor(255, 215, 0, 100); // Vàng (Tê liệt)
                            break;
                        case SLEEP:
                            statusColor = GameUtils.getColor(100, 149, 237, 100); // Xanh xám (Ngủ)
                            break;
                        case FREEZE:
                            statusColor = GameUtils.getColor(0, 255, 255, 100); // Xanh ngọc (Đóng băng)
                            break;
                        case NONE:
                        default:
                            break;
                    }

                    // Nếu có màu thì đổ overlay lên ô
                    if (statusColor != null) {
                        g2.setColor(statusColor);
                        g2.fillRoundRect(startX, currentY, slotW, slotH, 5, 5);
                    }
                }

                // Trả độ sáng lại bình thường cho các vòng lặp sau
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            }
        }

        // =======================================================
        // [KÉO THẢ] VẼ CON POKEMON BAY LƠ LỬNG TRÊN ĐẦU CHUỘT TẠI ĐÂY
        // =======================================================
        if (isDragging && draggedSlotIndex != -1) {
            Pokemon draggedPkm = gp.player.party.members[draggedSlotIndex];
            if (draggedPkm != null) {
                Image dragImg = getPokemonImage(draggedPkm);
                if (dragImg != null) {
                    int imgW = dragImg.getWidth(null);
                    int imgH = dragImg.getHeight(null);
                    float finalScale = Math.min(40f / imgW, 40f / imgH) * 1.5f;

                    int drawW = (int) (imgW * finalScale);
                    int drawH = (int) (imgH * finalScale);

                    // Căn giữa hình ảnh vào chính giữa mũi tên chuột
                    g2.drawImage(dragImg, mouseX - (drawW / 2), mouseY - (drawH / 2), drawW, drawH, gp);
                }
            }
        }
    }

    public void update() {
        if (gp.battleM != null && gp.battleM.inBattle) return;

        // =======================================================
        // [ĐÃ FIX LỖI TỐC ĐỘ CỘNG DỒN]
        // Quét qua party, update mỗi loài đúng 1 lần duy nhất mỗi frame!
        // =======================================================
        java.util.ArrayList<String> updatedAnims = new java.util.ArrayList<>();
        for (int i = 0; i < 6; i++) {
            if (gp.player.party.members[i] != null) {
                Pokemon p = gp.player.party.members[i];
                int pId = p.base.id;
                // Tạo key phân biệt giữa bản thường và bản Shiny
                String animKey = pId + (p.isShiny ? "_shiny" : "_normal");

                if (!updatedAnims.contains(animKey)) {
                    SpriteAnim pkmAnim = p.isShiny ? gp.spriteM.animEnemyShiny.get(pId) : gp.spriteM.animEnemyNormal.get(pId);
                    if (pkmAnim != null) {
                        pkmAnim.update(); // Cung cấp oxy chuẩn 60FPS
                    }
                    updatedAnims.add(animKey); // Đánh dấu là loài này đã được update
                }
            }
        }
        // =======================================================

        Point mouse = gp.getMousePosition();
        if (mouse == null) return;

        mouseX = mouse.x;
        mouseY = mouse.y;

        int totalHeight = (6 * slotH) + (5 * spacing);
        int startY = (gp.uiHeight - totalHeight) / 2;
        int startX = gp.uiWidth - slotW - 15;

        // Tạo mảng vùng Hitbox của 6 slot để kiểm tra chuột
        Rectangle[] slots = new Rectangle[6];
        for (int i = 0; i < 6; i++) {
            slots[i] = new Rectangle(startX, startY + (i * (slotH + spacing)), slotW, slotH);
        }

        boolean mousePressed = gp.mouseH.mousePressed;

        if (mousePressed) {
            // 1. NGƯỜI CHƠI NHẤN GIỮ CHUỘT: Bắt đầu cầm Pokemon lên
            if (!isDragging) {
                for (int i = 0; i < 6; i++) {
                    // Nếu click trúng 1 ô có Pokemon
                    if (slots[i].contains(mouseX, mouseY) && gp.player.party.members[i] != null) {
                        isDragging = true;
                        draggedSlotIndex = i;
                        break;
                    }
                }
            }
        }
        else {
            // 2. NGƯỜI CHƠI BUÔNG CHUỘT: Thực hiện Đổi chỗ, Mở bảng, hoặc Ném ra ngoài
            if (isDragging) {
                int targetSlotIndex = -1;

                // Kiểm tra xem chuột đang thả ở ô nào
                for (int i = 0; i < 6; i++) {
                    if (slots[i].contains(mouseX, mouseY)) {
                        targetSlotIndex = i;
                        break;
                    }
                }

                // TRƯỜNG HỢP A: Kéo sang một ô KHÁC -> THỰC HIỆN ĐỔI CHỖ (SWAP)
                if (targetSlotIndex != -1 && targetSlotIndex != draggedSlotIndex) {

                    // Thực hiện tráo đổi (Kể cả ô đích là khoảng trống null)
                    Pokemon temp = gp.player.party.members[draggedSlotIndex];
                    gp.player.party.members[draggedSlotIndex] = gp.player.party.members[targetSlotIndex];
                    gp.player.party.members[targetSlotIndex] = temp;

                    // Dồn đội hình lại để tránh bị lỗ hổng (Ví dụ: [A, B, null, C] -> [A, B, C, null])
                    compressParty();

                    // Tắt hết toàn bộ bảng Summary để tránh lỗi hiển thị râu ông nọ cắm cằm bà kia
                    for (int i = 0; i < 6; i++) {
                        gp.summaryGUIs[i].isVisible = false;
                        gp.activeGUIs.remove(gp.summaryGUIs[i]);
                    }

                    // TỰ ĐỘNG LƯU VÀO FILE CSV NGAY LẬP TỨC!
                    gp.player.party.saveParty();
                    System.out.println(">>> Đã đổi vị trí và Lưu đội hình thành công!");

                }
                // TRƯỜNG HỢP B: Thả ngay tại chỗ cũ -> CHỈ LÀ CÚ CLICK MỞ SUMMARY
                else if (targetSlotIndex == draggedSlotIndex) {
                    PokemonSummaryGUI targetGui = gp.summaryGUIs[draggedSlotIndex];

                    if (!targetGui.isVisible) {
                        targetGui.isVisible = true;
                        gp.activeGUIs.remove(targetGui);
                        gp.activeGUIs.add(targetGui);
                    } else {
                        targetGui.isVisible = false;
                        gp.activeGUIs.remove(targetGui);
                    }
                }
                // =================================================================
                // TRƯỜNG HỢP C: Thả ra ngoài vùng (targetSlotIndex == -1) -> GỌI ĐI THEO
                // =================================================================
                else if (targetSlotIndex == -1) {
                    Pokemon draggedPkm = gp.player.party.members[draggedSlotIndex];

                    if (draggedPkm != null) {
                        // Sếp lưu ý: Biến gọi Follower của sếp trong GamePanel có thể là gp.follower
                        // Nếu sếp đặt tên khác (như gp.pokemonFollower) thì đổi lại dòng này cho khớp nhé!
                        if (gp.follower != null) {
                            gp.follower.setFollower(draggedPkm);
                            System.out.println(">>> Đã ném " + draggedPkm.base.name + " ra ngoài đi theo!");
                        }
                    }
                }

                // Dọn dẹp trạng thái sau khi thả tay
                isDragging = false;
                draggedSlotIndex = -1;
            }
        }
    }

    // =======================================================
    // HÀM DỒN ĐỘI HÌNH
    // Khi thả vào ô trống, Pokemon sẽ tự động trôi lên trên cùng
    // =======================================================
    private void compressParty() {
        Pokemon[] newMembers = new Pokemon[6];
        int index = 0;

        // Quét lấy những con có thật
        for (int i = 0; i < 6; i++) {
            if (gp.player.party.members[i] != null) {
                newMembers[index] = gp.player.party.members[i];
                index++;
            }
        }

        // Gán đè lại mảng
        gp.player.party.members = newMembers;
    }
}