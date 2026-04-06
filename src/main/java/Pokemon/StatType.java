package Pokemon;

public enum StatType {
    HP {
        @Override
        public int calculateStat(int baseStat, int level, int iv, int ev) {
            // Công thức tính HP có cộng thêm Level và hằng số 10
            return ((2 * baseStat + iv + (ev / 4)) * level) / 100 + level + 10;
        }
    },
    OTHER_STAT { // Dùng chung cho Attack, Defense, Speed...
        @Override
        public int calculateStat(int baseStat, int level, int iv, int ev) {
            // Công thức tính các chỉ số khác cộng hằng số 5, không cộng Level
            return ((2 * baseStat + iv + (ev / 4)) * level) / 100 + 5;
        }
    };

    // iv: Individual Values (0-31), ev: Effort Values (0-255)
    // Tạm thời bạn có thể truyền iv = 0 và ev = 0 nếu chưa làm hệ thống IV/EV
    public abstract int calculateStat(int baseStat, int level, int iv, int ev);
}