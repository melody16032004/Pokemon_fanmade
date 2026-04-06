package Pokemon;

public class MoveEffect {
    public EffectTarget target;     // Ai nhận hiệu ứng này?
    public Stat statToChange;       // Chỉ số nào bị thay đổi? (Có thể null nếu là hiệu ứng gây độc/bỏng)
    public int stageChange;         // Thay đổi mấy bậc? (VD: -1 là giảm 1 bậc, +2 là tăng 2 bậc)
    public StatusCondition status;  // Hiệu ứng trạng thái gây ra (Bỏng, Độc...)
    public int chance;              // Tỷ lệ xảy ra hiệu ứng (0 - 100%)

    // Constructor cho Buff/Debuff chỉ số (VD: Tail Whip, Growl)
    public MoveEffect(EffectTarget target, Stat statToChange, int stageChange, int chance) {
        this.target = target;
        this.statToChange = statToChange;
        this.stageChange = stageChange;
        this.chance = chance;
        this.status = StatusCondition.NONE;
    }

    // Constructor cho Gây hiệu ứng trạng thái (VD: Poison Powder, Will-O-Wisp)
    public MoveEffect(EffectTarget target, StatusCondition status, int chance) {
        this.target = target;
        this.status = status;
        this.chance = chance;
        this.statToChange = null;
        this.stageChange = 0;
    }
}