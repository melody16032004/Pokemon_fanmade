package Pokemon;

public enum GrowthRate {
    FAST {
        @Override
        public int getExpForLevel(int level) {
            // Nhanh: Cần ít EXP để đạt cấp 100 (Khoảng 800,000 EXP)
            return (int) (4.0 * Math.pow(level, 3) / 5.0);
        }
    },
    MEDIUM_FAST {
        @Override
        public int getExpForLevel(int level) {
            // Trung bình nhanh: Chuẩn mực nhất (1,000,000 EXP cho cấp 100)
            return (int) Math.pow(level, 3);
        }
    },
    MEDIUM_SLOW {
        @Override
        public int getExpForLevel(int level) {
            // Trung bình chậm: Cần nhiều EXP ở đầu nhưng chậm dần (1,059,860 EXP)
            if (level == 1) return 0;
            return (int) ((6.0 / 5.0) * Math.pow(level, 3) - 15 * Math.pow(level, 2) + 100 * level - 140);
        }
    },
    SLOW {
        @Override
        public int getExpForLevel(int level) {
            // Chậm: Rất cực để cày cuốc, thường dành cho rồng/huyền thoại (1,250,000 EXP)
            return (int) (5.0 * Math.pow(level, 3) / 4.0);
        }
    };

    // Khai báo một hàm trừu tượng bắt buộc các giá trị enum phải implement
    public abstract int getExpForLevel(int level);
}