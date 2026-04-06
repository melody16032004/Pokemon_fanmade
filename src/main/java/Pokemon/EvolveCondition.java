package Pokemon;

public enum EvolveCondition {
    NONE,       // Không tiến hóa
    LEVEL_UP,   // Tiến hóa khi đạt đủ cấp độ
    ITEM,       // Tiến hóa khi dùng đá (Đá sét, Đá nước...)
    TRADE,       // Tiến hóa khi trao đổi
    FRIENDSHIP,
}