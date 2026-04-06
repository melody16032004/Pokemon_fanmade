package Pokemon;

import Battle.BattleManager;

public interface AbilityLogic {
    /// ==========================================
    /// 1. KHI VỪA RA SÂN (On Switch In)
    /// VD: Intimidate (Trừ Atk), Drizzle (Gọi mưa)
    /// ==========================================
    default void onSwitchIn(Pokemon self, Pokemon foe, BattleManager battle) {}

    /// ==========================================
    /// 2. TRƯỚC KHI TẤN CÔNG (Damage Dealt Modifier)
    /// VD: Adaptability (Tăng STAB), Technician (Tăng damage chiêu yếu)
    /// ==========================================
    default float onModifyDamageDealt(Pokemon self, Pokemon foe, Move move, float baseDamage) {
        return baseDamage;
    }

    /// ==========================================
    /// 3. TRƯỚC KHI BỊ ĐÁNH (Damage Taken Modifier)
    /// VD: Levitate (Né đất), Multiscale (Giảm sát thương lúc đầy máu)
    /// ==========================================
    default float onModifyDamageTaken(Pokemon self, Pokemon attacker, Move move, float incomingDamage) {
        return incomingDamage;
    }

    /// ==========================================
    /// 4. KHI BỊ ÉP TRÚNG HIỆU ỨNG (Status Prevention)
    /// VD: Immunity (Chống độc), Limber (Chống tê liệt)
    /// ==========================================
    default boolean onPreventStatus(Pokemon self, StatusCondition incomingStatus) {
        return false;
    }

    /// ==========================================
    /// 5. KHI BỊ TRỪ BẬC CHỈ SỐ (Stat Drop Prevention)
    /// VD: Clear Body (Chống giảm stat), Hyper Cutter (Chống giảm Atk)
    /// ==========================================
    default boolean onPreventStatDrop(Pokemon self, String statName, BattleManager battle) {
        return false;
    }

    /// ==========================================
    /// 6. KHI KẾT THÚC LƯỢT (End of Turn)
    /// VD: Speed Boost (Tăng tốc độ mỗi lượt)
    /// ==========================================
    default void onEndTurn(Pokemon self, BattleManager battle) {}

    /// ==========================================
    /// 7. KHI BỊ ĐÁNH BẰNG CHIÊU TIẾP XÚC (On Hit By Contact)
    /// Dùng cho: Rough Skin, Iron Barbs, Flame Body, Static, Effect Spore...
    /// ==========================================
    default void onHitByContactMove(Pokemon self, Pokemon attacker, Move move, BattleManager battle) {}

    /// ==========================================
    /// 8. KHI TIÊU DIỆT ĐƯỢC KẺ ĐỊCH (On Knock Out Foe)
    /// Dùng cho: Moxie (Hạ địch tăng Atk), Beast Boost (Hạ địch tăng stat cao nhất)...
    /// ==========================================
    default void onKnockOutFoe(Pokemon self, Pokemon foe, BattleManager battle) {}

    /// ==========================================
    /// 9. KHI BẢN THÂN BỊ HẠ GỤC (On Faint)
    /// Dùng cho: Aftermath (Nổ bùm mất 1/4 máu kẻ địch khi chết)
    /// ==========================================
    default void onFaint(Pokemon self, Pokemon attacker, BattleManager battle) {}

    /// ==========================================
    /// 10. SAU KHI BẢN THÂN TẤN CÔNG XONG (After Attack)
    /// Dùng cho: Poison Touch (Đấm địch có tỉ lệ gây độc)
    /// ==========================================
    default void onAfterAttack(Pokemon self, Pokemon target, Move move, BattleManager battle) {}

    /// ==========================================
    /// 11. CHỐNG LẠI HIỆU ỨNG TẠM THỜI (Volatile Status)
    /// VD: Own Tempo (Chống lú lẫn), Inner Focus (Chống choáng)
    /// ==========================================
    default boolean onPreventVolatile(Pokemon self, String volatileName) {
        return false; // Mặc định là không chặn
    }

    /// ==========================================
    /// 12. HIỆU ỨNG SAU KHI BỊ TRÚNG ĐÒN
    /// ==========================================
    default void onAfterBeingHit(Pokemon self, Pokemon attacker, Move move, boolean isCritical, BattleManager battle) {
        // Mặc định không làm gì cả
    }

    /// ==========================================
    /// 13. CHỐNG LẠI CHIÊU THỨC 1-HIT KO
    /// VD: Sturdy (Cứng cáp - Chống Fissure, Sheer Cold...)
    /// ==========================================
    default boolean onPreventOHKO(Pokemon self) {
        return false; // Mặc định là ăn đấm vẫn chết bình thường
    }

    /// ==========================================
    /// 14. TRƯỚC KHI TÍNH TOÁN ĐỘ CHÍNH XÁC (Accuracy Modifier)
    /// VD: Compound Eyes (Tăng x1.3 Accuracy)
    /// ==========================================
    default float onModifyAccuracy(Pokemon self, Move move, float baseAccuracy) {
        return baseAccuracy;
    }

    /// ==========================================
    /// 15. TRƯỚC KHI BỊ ĐÁNH TRÚNG (Incoming Accuracy Modifier)
    /// VD: Tangled Feet (Giảm 50% chính xác của địch khi bị lú), Sand Veil (Né bão cát)
    /// ==========================================
    default float onModifyIncomingAccuracy(Pokemon self, Pokemon attacker, Move move, float baseAccuracy, BattleManager battle) {
        return baseAccuracy;
    }

    /// ==========================================
    /// 16. CHỐNG LẠI HIỆU ỨNG PHỤ TỪ ĐÒN TẤN CÔNG (Secondary Effect Immunity)
    /// VD: Shield Dust (Bụi phấn bảo vệ)
    /// ==========================================
    default boolean onPreventSecondaryEffects(Pokemon self) {
        return false; // Mặc định là vẫn dính hiệu ứng phụ bình thường
    }

    /// ==========================================
    /// 17. CAN THIỆP SÁT THƯƠNG THEO ĐỘ HIỆU QUẢ HỆ (Type Effectiveness)
    /// VD: Tinted Lens (x2 sát thương khi Not Very Effective)
    /// ==========================================
    default float onModifyDamageWithEffectiveness(Pokemon self, Pokemon foe, Move move, float baseDamage, double effectiveness, BattleManager battle) {
        return baseDamage;
    }

    /// ==========================================
    /// 18. CAN THIỆP SÁT THƯƠNG KHI CHÍ MẠNG (Critical Hit Damage Modifier)
    /// VD: Sniper (Tăng sát thương chí mạng từ 1.5x lên 2.25x)
    /// ==========================================
    default float onModifyCriticalDamage(Pokemon self, Pokemon foe, Move move, float baseDamage, boolean isCritical, BattleManager battle) {
        return baseDamage;
    }

    /// ==========================================
    /// 19. SAU KHI BỊ GIẢM CHỈ SỐ (After Stat is Lowered)
    /// VD: Defiant (Tăng 2 bậc Atk), Competitive (Tăng 2 bậc Sp.Atk)
    /// ==========================================
    default void onStatDecreased(Pokemon self, Pokemon attacker, String statName, BattleManager battle) {}

    /// ==========================================
    /// 20. KHẢ NĂNG XUYÊN MÀN CHẮN VÀ THẾ THÂN (Infiltrator)
    /// ==========================================
    default boolean onIgnoresScreens(Pokemon self) {
        return false; // Mặc định các Pokemon không có khả năng này
    }

    /// ==========================================
    /// 21. CHỐNG SÁT THƯƠNG DỘI LẠI (Recoil Immunity)
    /// VD: Rock Head (Đầu đá - Chống recoil từ Double-Edge, Take Down...)
    /// ==========================================
    default boolean onPreventRecoil(Pokemon self, BattleManager battle) {
        return false; // Mặc định là vẫn phải chịu sát thương dội lại
    }

    /// ==========================================
    /// 22. KHI CHỊU SÁT THƯƠNG SỐC CHÍ MẠNG (Lethal Damage)
    /// VD: Sturdy (Cứng cáp) - Giữ lại 1 HP nếu đang đầy máu
    /// ==========================================
    default int onLethalDamage(Pokemon self, int currentTempHp, int incomingDamage, BattleManager battle) {
        return incomingDamage;
    }

    /// ==========================================
    /// 23. CHỐNG MỌI SÁT THƯƠNG GIÁN TIẾP (Indirect Damage Immunity)
    /// VD: Magic Guard (Miễn nhiễm sát thương từ Độc, Bỏng, Leech Seed, Hazard...)
    /// ==========================================
    default boolean onPreventIndirectDamage(Pokemon self, BattleManager battle) {
        return false;
    }

    /// ==========================================
    /// 24. KHẢ NĂNG BỎ QUA BẬC CHỈ SỐ CỦA ĐỊCH (Ignore Opponent's Stat Stages)
    /// VD: Unaware (Ngây ngô / Không nhận thức - Clefable, Quagsire...)
    /// ==========================================
    default boolean onIgnoreOpponentStatStages(Pokemon self) {
        return false; // Mặc định là vẫn phải tính toán chỉ số của địch
    }

    /// ==========================================
    /// 25. CAN THIỆP CHỈ SỐ NGAY TỪ ĐẦU LƯỢT (Stat Modifier)
    /// VD: Sand Rush (Tăng x2 Tốc độ trong Bão cát), Chlorophyll (x2 Tốc độ trời Nắng)
    /// ==========================================
    default float onModifyStat(Pokemon self, String statName, float baseStat, BattleManager battle) {
        return baseStat; // Mặc định trả về chỉ số gốc không thay đổi
    }
}