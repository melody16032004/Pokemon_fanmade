package Battle;

public enum BattleState {
    // =========================================
    // 1. KHỞI ĐỘNG TRẬN ĐẤU (INTRO SEQUENCE)
    // =========================================
    TRAINER_INTRO,      // Hiện thoại thách đấu đầu trận của Trainer địch ("Wants to battle!")
    INTRO,              // Nháy màn hình đen, trượt UI 2 bên ra sân (Wild/Trainer)
    TRAINER_THROWING,   // Hoạt ảnh Trainer địch/ta ném bóng Pokeball ra sân đầu trận
    INTRO_SWITCH,       // Hoạt ảnh ném bóng khi đưa Pokemon mới ra sân thay cho con vừa gục

    // =========================================
    // 2. CHỜ LỆNH TỪ NGƯỜI CHƠI (INPUT / MENU)
    // =========================================
    WAIT_FOR_INPUT,     // Trạng thái đệm: Tạm dừng để chờ người chơi bấm phím (C) đọc thoại
    MAIN_MENU,          // Hiển thị Bảng chọn chính (Fight, Bag, Pokemon, Run)
    SKILL_MENU,         // Hiển thị Bảng chọn 4 chiêu thức (Moves)
    PARTY_SCREEN,       // Mở danh sách đội hình Pokemon để chọn đổi người ra sân

    // =========================================
    // 3. DIỄN BIẾN HIỆP ĐẤU (COMBAT / TURN PHASE)
    // =========================================
    PLAYER_ATTACKING,   // Tính toán sát thương & phát hoạt ảnh VFX Phe Ta tung chiêu
    ENEMY_ATTACKING,    // Tính toán sát thương & phát hoạt ảnh VFX Phe Địch tung chiêu
    END_TURN_EFFECTS,   // Xử lý cuối hiệp (Trúng độc, Bỏng, Leech Seed, Thời tiết cào máu...)

    // =========================================
    // 4. GỤC NGÃ & THAY TƯỚNG (FAINT & SWITCH)
    // =========================================
    FAINT_SEQ,          // Chuỗi hoạt ảnh Pokemon tụt máu về 0, khóc lên 1 tiếng và chìm xuống đất
    PLAYER_SEND_NEXT,   // Chuẩn bị đưa con Pokemon tiếp theo của Phe Ta ra sân
    ENEMY_SEND_NEXT,    // Chuẩn bị đưa con Pokemon tiếp theo của Phe Địch ra sân
    SWITCH_POKEMON,     // Hoạt ảnh thu hồi Pokemon hiện tại và tung Pokemon mới ra sân

    // =========================================
    // 5. BẮT POKEMON (CATCHING SEQUENCE)
    // =========================================
    CATCH_TRAINER_THROWING, // Hoạt ảnh người chơi vung tay ném bóng
    CATCH_THROW,            // Quả bóng bay theo đường vòng cung Parabol về phía mục tiêu
    CATCH_OPEN_FLASH,       // Bóng mở ra, chớp sáng trắng hút mục tiêu vào trong
    CATCH_SHAKE,            // Bóng rớt xuống đất và lắc lư (1, 2, 3 nhịp)
    CATCH_RESULT,           // Chốt kết quả: Bắt dính (Bắn sao lấp lánh) hay Xịt (Vỡ bóng, thú xổng ra)

    // =========================================
    // 6. PHẦN THƯỞNG & KINH NGHIỆM (REWARDS)
    // =========================================
    EXP_GAIN,           // Tính toán EXP nhận được sau khi hạ 1 con địch
    EXP_ANIMATING,      // Thanh EXP màu xanh trượt tăng dần lên
    LEVEL_UP_ANIMATING, // Hoạt ảnh nhấp nháy chớp sáng báo hiệu Pokemon Lên Cấp
    MONEY_GAIN,         // Bảng hiển thị Tiền thưởng nhận được sau khi thắng Trainer

    // =========================================
    // 7. TIẾN HÓA & HỌC CHIÊU (EVOLUTION & MOVES)
    // =========================================
    LEARNING_MOVE,          // Hiện thoại thông báo "Sắp học chiêu mới nhưng đã đầy 4 slot"
    LEARNING_MOVE_SELECT,   // Mở bảng chọn đè chiêu (Quên chiêu cũ)
    LEARNING_MOVE_CONFIRM,  // Xác nhận chắc chắn muốn đè chiêu không (Yes/No)
    EVOLVE_START,           // Bắt đầu chuỗi Tiến hóa (Nháy màn hình trắng)
    EVOLVE_ANIM,            // Đổi Sprite dạng mới, bung sao lấp lánh và hiện thông báo

    // =========================================
    // 8. KẾT THÚC (TERMINATION)
    // =========================================
    REVERT_TRANSFORM,
    RUN_AWAY,           // Bỏ chạy thành công khỏi Wild Battle (Trượt màn hình)
    BATTLE_END,          // Dọn dẹp tàn cuộc, đóng cửa sổ Battle, load lại màn hình Map đi bộ
}