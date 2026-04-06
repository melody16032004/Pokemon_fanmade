package Pokemon;

import Battle.BattleManager;
import Battle.Weather;
import utils.GameUtils;

import java.util.HashMap;
import java.util.Map;

public class AbilityRegistry {
    public static Map<Integer, AbilityLogic> logics = new HashMap<>();

    public static void init() {
        /// ==========================================
        /// NHÓM 1: CÁC ABILITY RA SÂN LÀ KÍCH HOẠT (On Switch In)
        /// ==========================================
        // ID 46: Dauntless Shield (Khiên vương - Tăng 1 bậc Defense ngay khi ra sân)
        logics.put(46, new AbilityLogic() {
            @Override
            public void onSwitchIn(Pokemon self, Pokemon foe, BattleManager battle) {
                if (self.defStage < 6) {
                    self.defStage += 1;
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    battle.setDialog(self.base.name + "'s Dauntless Shield raised its Defense!");
                }
            }
        });

        // ID 53: Download (Tải dữ liệu - Porygon)
        // Quét chỉ số phòng thủ của địch: Nếu Def địch thấp hơn SpDef -> Tăng Attack. Ngược lại -> Tăng Sp.Atk
        logics.put(53, new AbilityLogic() {
            @Override
            public void onSwitchIn(Pokemon self, Pokemon foe, BattleManager battle) {
                if (foe.statDef < foe.statSpDef) {
                    if (self.atkStage < 6) {
                        self.atkStage += 1;
                        battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                        battle.setDialog(self.base.name + "'s Download raised its Attack!");
                    }
                } else {
                    if (self.spAStage < 6) {
                        self.spAStage += 1;
                        battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                        battle.setDialog(self.base.name + "'s Download raised its Sp. Atk!");
                    }
                }
            }
        });

        // ID 55: Drizzle (Gọi Mưa)
        logics.put(55, new AbilityLogic() {
            @Override
            public void onSwitchIn(Pokemon self, Pokemon foe, BattleManager battle) {
                if (battle.weather != Weather.RAIN) {
                    battle.weather = Weather.RAIN;
                    battle.weatherTurns = 5; // Kéo dài 5 hiệp
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    battle.setDialog(self.base.name + "'s Drizzle made it rain!");
                }
            }
        });

        // ID 56: Drought (Gọi Nắng gắt)
        logics.put(56, new AbilityLogic() {
            @Override
            public void onSwitchIn(Pokemon self, Pokemon foe, BattleManager battle) {
                if (battle.weather != Weather.SUN) {
                    battle.weather = Weather.SUN;
                    battle.weatherTurns = 5;
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    battle.setDialog(self.base.name + "'s Drought made the sunlight harsh!");
                }
            }
        });

        // ID 114: Intimidate (Trừ 1 bậc Attack)
        logics.put(114, new AbilityLogic() {
            @Override
            public void onSwitchIn(Pokemon self, Pokemon foe, BattleManager battle) {
                if (foe.currentHp > 0) {
                    int foeAbId = (foe.ability != null) ? foe.ability.id : -1;
                    AbilityLogic foeLogic = AbilityRegistry.getLogic(foeAbId);

                    // 1. Kích hoạt Popup của bản thân
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);

                    String textToSay = "";

                    // 2. Kiểm tra đối thủ có Đặc tính chống trừ Attack không
                    if (!foeLogic.onPreventStatDrop(foe, "attack", battle)) {
                        foe.atkStage -= 1;
                        textToSay = self.base.name + "'s Intimidate cuts " + foe.base.name + "'s Attack!";
                        foeLogic.onStatDecreased(foe, self, "attack", battle);
                    } else {
                        // Kích hoạt LUÔN thanh Ability của kẻ địch cản đòn (VD: Clear Body)
                        battle.updateHandler.triggerAbilityPopup(foe.ability.name, foe == battle.playerPokemon);
                        textToSay = foe.base.name + "'s " + foe.ability.name + " prevents Attack loss!";
                    }

                    // 3. Nối đuôi hội thoại nếu cả 2 bên cùng Intimidate 1 lúc
                    String currentTxt = battle.currentDialogText;
                    if (currentTxt != null && (currentTxt.contains("Intimidate") || currentTxt.contains("prevents"))) {
                        battle.setDialog(currentTxt + "\n" + textToSay);
                    } else {
                        battle.setDialog(textToSay);
                    }
                }
            }
        });

        // ID 115: Intrepid Sword (Kiếm vương - Tăng 1 bậc Attack ngay khi ra sân)
        logics.put(115, new AbilityLogic() {
            @Override
            public void onSwitchIn(Pokemon self, Pokemon foe, BattleManager battle) {
            if (self.atkStage < 6) {
                self.atkStage += 1;
                battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                battle.setDialog(self.base.name + "'s Intrepid Sword raised its Attack!");
            }
            }
        });

        // ID 208: Sand Stream (Gọi Bão Cát - Tyranitar, Hippowdon)
        logics.put(208, new AbilityLogic() {
            @Override
            public void onSwitchIn(Pokemon self, Pokemon foe, BattleManager battle) {
            if (battle.weather != Weather.SANDSTORM) {
                battle.weather = Weather.SANDSTORM;
                battle.weatherTurns = 5;
                battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                battle.setDialog(self.base.name + "'s Sand Stream whipped up a sandstorm!");
            }
            }
        });

        // ID 230: Snow Warning (Gọi Mưa Đá - Abomasnow, Alolan Ninetales)
        logics.put(230, new AbilityLogic() {
            @Override
            public void onSwitchIn(Pokemon self, Pokemon foe, BattleManager battle) {
                if (battle.weather != Weather.HAIL) {
                    battle.weather = Weather.HAIL;
                    battle.weatherTurns = 5;
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    battle.setDialog(self.base.name + "'s Snow Warning whipped up a hailstorm!");
                }
            }
        });

        /// ==========================================
        /// NHÓM 2: TĂNG CƯỜNG SÁT THƯƠNG GÂY RA (Damage Dealt)
        /// ==========================================

        // ID 1: Adaptability (Thích ứng - Tăng STAB từ x1.5 lên x2.0)
        logics.put(1, new AbilityLogic() {
            @Override
            public float onModifyDamageDealt(Pokemon self, Pokemon foe, Move move, float baseDamage) {
                // Kiểm tra xem chiêu thức có cùng hệ với Pokemon không (nghĩa là có kích hoạt STAB)
                if (move.type == self.base.type1 || move.type == self.base.type2) {
                    // Mặc định DamageCalculator đã nhân x1.5.
                    // Ta nhân thêm (2.0 / 1.5) ở đây để hệ số cuối cùng tự động biến thành x2.0
                    return baseDamage * (2.0f / 1.5f);
                }
                return baseDamage;
            }
        });

        // ID 23: Blaze | ID 161: Overgrow | ID 274: Torrent | ID 256: Swarm (Yếu máu tăng damage)
        AbilityLogic pinchBoost = new AbilityLogic() {
            @Override
            public float onModifyDamageDealt(Pokemon self, Pokemon foe, Move move, float baseDamage) {
                if (self.currentHp <= self.maxHp / 3) {
                    int id = self.ability.id;
                    if ((id == 23 && move.type == PokemonType.FIRE) ||
                            (id == 161 && move.type == PokemonType.GRASS) ||
                            (id == 274 && move.type == PokemonType.WATER) ||
                            (id == 256 && move.type == PokemonType.BUG)) {
                        return baseDamage * 1.5f;
                    }
                }
                return baseDamage;
            }
        };

        // ID 23: Blaze (Hệ Lửa)
        logics.put(23, pinchBoost);
        logics.put(161, pinchBoost);
        logics.put(274, pinchBoost);
        logics.put(256, pinchBoost);

        // ID 90: Guts (Tăng 50% sát thương Vật lý khi bị trạng thái bất thường)
        logics.put(90, new AbilityLogic() {
            @Override
            public float onModifyDamageDealt(Pokemon self, Pokemon foe, Move move, float baseDamage) {
                if (self.status != StatusCondition.NONE && move.category == MoveCategory.PHYSICAL) {
                    return baseDamage * (self.status == StatusCondition.BURN ? 3.0f : 1.5f);
                }
                return baseDamage;
            }
        });

        // ID 265: Technician (Kỹ thuật viên - Tăng 50% sát thương cho chiêu có Power <= 60)
        logics.put(265, new AbilityLogic() {
            @Override
            public float onModifyDamageDealt(Pokemon self, Pokemon foe, Move move, float baseDamage) {
                if (move.power > 0 && move.power <= 60) {
                    return baseDamage * 1.5f;
                }
                return baseDamage;
            }
        });

        // ID 34: Compound Eyes (Mắt kép - Butterfree, Venonat, Nincada...)
        // Tăng 30% độ chính xác (Accuracy) cho mọi chiêu thức (Base Accuracy * 1.3)
        logics.put(34, new AbilityLogic() {
            @Override
            public float onModifyAccuracy(Pokemon self, Move move, float baseAccuracy) {
                // Tăng 30%, nhưng không vượt quá 100% (trừ các chiêu có cơ chế đặc biệt)
                return baseAccuracy * 1.3f;
            }
        });

        // ID 199: Rivalry (Kình địch - Nidoran, Nidoking, Nidoqueen, Shinx...)
        // Tăng 25% sát thương nếu cùng giới tính, giảm 25% nếu khác giới tính. Cả 2 phải có giới tính (0 hoặc 1).
        logics.put(199, new AbilityLogic() {
            @Override
            public float onModifyDamageDealt(Pokemon self, Pokemon foe, Move move, float baseDamage) {
                // Kiểm tra xem cả 2 có giới tính rõ ràng không (0 = Đực, 1 = Cái, 2 = Vô tính)
                if (self.gender != 2 && foe.gender != 2) {
                    if (self.gender == foe.gender) {
                        // Cùng giới tính -> Cáu tiết đấm đau hơn 25%
                        return baseDamage * 1.25f;
                    } else {
                        // Khác giới tính -> Nương tay giảm 25%
                        return baseDamage * 0.75f;
                    }
                }
                // Nếu 1 trong 2 đứa là Vô tính -> Đánh bình thường
                return baseDamage;
            }
        });

        // ID 220: Sheer Force (Sức mạnh tuyệt đối - Nidoking, Nidoqueen, Feraligatr...)
        // Tăng 30% sát thương cho các chiêu thức có hiệu ứng phụ (EffectChance > 0)
        logics.put(220, new AbilityLogic() {
            @Override
            public float onModifyDamageDealt(Pokemon self, Pokemon foe, Move move, float baseDamage) {
                // Kiểm tra xem chiêu thức có tỉ lệ gây hiệu ứng phụ hay không
                if (move.effectChance > 0) {
                    // Sếp có thể bỏ comment dòng dưới nếu muốn game báo pop-up liên tục,
                    // nhưng Sheer Force đánh thường xuyên nên báo nhiều có thể hơi spam.
                    // battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);

                    return baseDamage * 1.3f; // Tăng 30% sát thương
                }
                return baseDamage; // Các chiêu không có hiệu ứng phụ (như Earthquake) thì đánh bình thường
            }
        });

        /// ==========================================
        /// NHÓM 3: MIỄN NHIỄM VÀ HẤP THỤ SÁT THƯƠNG (Immunities / Absorb)
        /// ==========================================

        // ID 78: Fur Coat (Giảm 50% sát thương Vật lý)
        logics.put(78, new AbilityLogic() {
            @Override
            public float onModifyDamageTaken(Pokemon self, Pokemon attacker, Move move, float incomingDamage) {
                if (move.category == MoveCategory.PHYSICAL) return incomingDamage * 0.5f;
                return incomingDamage;
            }
        });

        // ID 105: Ice Scales (Giảm 50% sát thương Phép thuật)
        logics.put(105, new AbilityLogic() {
            @Override
            public float onModifyDamageTaken(Pokemon self, Pokemon attacker, Move move, float incomingDamage) {
                if (move.category == MoveCategory.SPECIAL) return incomingDamage * 0.5f;
                return incomingDamage;
            }
        });

        // ID 122: Levitate (Né hệ Đất)
        logics.put(122, new AbilityLogic() {
            @Override
            public float onModifyDamageTaken(Pokemon self, Pokemon attacker, Move move, float incomingDamage) {
                if (move.type == PokemonType.GROUND) {
                    System.out.println(self.base.name + " makes Ground moves miss with Levitate!");
                    return 0;
                }
                return incomingDamage;
            }
        });

        // ID 148: Multiscale (Giảm 50% sát thương nếu đang đầy HP - Đặc trưng của Dragonite)
        logics.put(148, new AbilityLogic() {
            @Override
            public float onModifyDamageTaken(Pokemon self, Pokemon attacker, Move move, float incomingDamage) {
                if (self.currentHp == self.maxHp) {
                    return incomingDamage * 0.5f;
                }
                return incomingDamage;
            }
        });

        // ID 272: Thick Fat (Giảm 50% sát thương Lửa và Băng)
        logics.put(272, new AbilityLogic() {
            @Override
            public float onModifyDamageTaken(Pokemon self, Pokemon attacker, Move move, float incomingDamage) {
                if (move.type == PokemonType.FIRE || move.type == PokemonType.ICE) {
                    return incomingDamage * 0.5f;
                }
                return incomingDamage;
            }
        });

        // ID 293: Water Absorb & ID 291: Volt Absorb (Hấp thụ hồi máu)
        AbilityLogic absorbLogic = new AbilityLogic() {
            @Override
            public float onModifyDamageTaken(Pokemon self, Pokemon attacker, Move move, float incomingDamage) {
                int id = self.ability.id;
                if ((id == 293 && move.type == PokemonType.WATER) || (id == 291 && move.type == PokemonType.ELECTRIC)) {
                    self.currentHp = Math.min(self.maxHp, self.currentHp + (self.maxHp / 4));
                    System.out.println(self.base.name + " absorbed the move!"); return 0;
                }
                return incomingDamage;
            }
        };
        logics.put(291, absorbLogic);
        logics.put(293, absorbLogic);

        // ID 75: Friend Guard (Bạn bè che chở - Clefairy, Jigglypuff...)
        // Nguyên tác: Giảm 25% sát thương cho đồng đội.
        // Custom 1v1: Giảm trực tiếp 25% mọi nguồn sát thương (Vật lý lẫn Phép thuật) cho bản thân!
        logics.put(75, new AbilityLogic() {
            @Override
            public float onModifyDamageTaken(Pokemon self, Pokemon attacker, Move move, float incomingDamage) {
                // Sếp muốn có pop-up hiện lên báo hiệu thì bỏ comment dòng dưới:
                // battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);

                return incomingDamage * 0.75f; // Nhận 75% sát thương (Giảm 25%)
            }
        });

        /// ==========================================
        /// NHÓM 4: CHỐNG LẠI TRẠNG THÁI BẤT THƯỜNG (Status Prevention)
        /// ==========================================

        // Immunity
        logics.put(108, new AbilityLogic() { @Override public boolean onPreventStatus(Pokemon self, StatusCondition s)
            { return s == StatusCondition.POISON || s == StatusCondition.BADLY_POISONED; } });
        // Limber
        logics.put(126, new AbilityLogic() { @Override public boolean onPreventStatus(Pokemon self, StatusCondition s)
            { return s == StatusCondition.PARALYZE; } });
        // ID 112: Inner Focus (Tinh thần thép - Miễn nhiễm hoàn toàn Choáng/Flinch)
        logics.put(112, new AbilityLogic() { @Override public boolean onPreventVolatile(Pokemon self, String volatileName)
            { return volatileName.equals("flinch"); }});
        // Insomnia
        logics.put(113, new AbilityLogic() { @Override public boolean onPreventStatus(Pokemon self, StatusCondition s)
            { return s == StatusCondition.SLEEP; } });
        // Magma Armor
        logics.put(134, new AbilityLogic() { @Override public boolean onPreventStatus(Pokemon self, StatusCondition s)
            { return s == StatusCondition.FREEZE; } });
        // ID 162: Own Tempo (Nhịp độ riêng - Miễn nhiễm hoàn toàn Lú lẫn)
        logics.put(162, new AbilityLogic() { @Override public boolean onPreventVolatile(Pokemon self, String volatileName)
            { return volatileName.equals("confusion"); }});
        /// ==========================================
        /// ID 250: STURDY (CỨNG CÁP - Geodude, Onix, Skarmory...)
        /// ==========================================
        logics.put(250, new AbilityLogic() {
            // 1. Chống chiêu 1-Hit KO (Fissure, Sheer Cold...)
            @Override
            public boolean onPreventOHKO(Pokemon self) {
                return true;
            }

            // 2. Chống sốc sát thương (Survive with 1 HP)
            @Override
            public int onLethalDamage(Pokemon self, int currentTempHp, int incomingDamage, BattleManager battle) {
                // Nếu đang đầy máu (Max HP) và sát thương nhận vào đủ để hạ gục
                if (currentTempHp == self.maxHp && incomingDamage >= currentTempHp) {
                    // Kích hoạt Pop-up
                    boolean isPlayer = (self == battle.playerPokemon);
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, isPlayer);

                    // In dòng thoại ngầu lòi
                    GameUtils.appendLog("\n%s endured the hit!", self.base.name);

                    // Ép mức sát thương sao cho máu tụt xuống vừa đúng 1 giọt!
                    return currentTempHp - 1;
                }
                return incomingDamage;
            }
        });
        // Vital Spirit
        logics.put(290, new AbilityLogic() { @Override public boolean onPreventStatus(Pokemon self, StatusCondition s)
            { return s == StatusCondition.SLEEP; } });
        // Water Veil
        logics.put(296, new AbilityLogic() { @Override public boolean onPreventStatus(Pokemon self, StatusCondition s)
            { return s == StatusCondition.BURN; } });

        /// ==========================================
        /// NHÓM 5: CHỐNG GIẢM BẬC CHỈ SỐ (Stat Drop Prevention)
        /// ==========================================

        // ID 28: Clear Body | ID 77: Full Metal Body | ID 299: White Smoke (Chống giảm MỌI chỉ số)
        AbilityLogic clearBodyLogic = new AbilityLogic() {
            @Override public boolean onPreventStatDrop(Pokemon self, String statName, BattleManager battle) {
                battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                return true;
            }
        };
        logics.put(28, clearBodyLogic);
        logics.put(77, clearBodyLogic);
        logics.put(299, clearBodyLogic);

        // ID 102: Hyper Cutter (Chống giảm Atk)
        logics.put(102, new AbilityLogic() {
            @Override public boolean onPreventStatDrop(Pokemon self, String stat, BattleManager battle) {
                if (stat.equals("attack")) {
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    return true;
                }
                return false;
            }
        });
        // ID 22: Big Pecks (Chống giảm Def)
        logics.put(22, new AbilityLogic() {
            @Override public boolean onPreventStatDrop(Pokemon self, String stat, BattleManager battle) {
                if (stat.equals("defense")) {
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    return true;
                }
                return false;
            }
        });
        // ID 119: Keen Eye (Chống giảm Accuracy)
        logics.put(119, new AbilityLogic() {
            @Override public boolean onPreventStatDrop(Pokemon self, String stat, BattleManager battle) {
                // Chỉ bật Popup và chặn lại NẾU ĐÚNG LÀ bị giảm "accuracy"
                if (stat.equals("accuracy")) {
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    return true;
                }
                // Còn lại (giảm attack, defense, speed...) thì bơ đi, không làm gì cả
                return false;
            }
        });

        /// ==========================================
        /// NHÓM 6: TỰ ĐỘNG TĂNG BẬC CHỈ SỐ (Stat Boost Abilities)
        /// ==========================================

        // ID 235: Speed Boost (Tăng tốc - Đặc trưng của Blaziken, Ninjask)
        // Tăng 1 bậc Tốc độ vào CUỐI mỗi hiệp đấu
        logics.put(235, new AbilityLogic() {
            @Override
            public void onEndTurn(Pokemon self, BattleManager battle) {
                if (self.currentHp > 0 && self.spdStage < 6) {
                    self.spdStage += 1;
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    battle.setDialog(self.base.name + "'s Speed Boost raised its Speed!");

                    // Kích hoạt hiệu ứng chớp sáng/âm thanh nếu sếp muốn
                    if (self == battle.playerPokemon) battle.isPlayerHit = true;
                    else battle.isEnemyHit = true;
                }
            }
        });

        /// ==========================================
        /// [THÊM MỚI] NHÓM 7: PHẢN ĐÒN KHI BỊ CHẠM VÀO NGƯỜI (Hit By Contact)
        /// Áp dụng cho các chiêu Vật lý (hoặc Contact moves)
        /// ==========================================

        // ID 203: Rough Skin (Da nhám) & ID 116: Iron Barbs (Gai sắt)
        // Trừ 1/8 Max HP của kẻ địch dám chạm vào
        AbilityLogic recoilContact = new AbilityLogic() {
            @Override
            public void onHitByContactMove(Pokemon self, Pokemon attacker, Move move, BattleManager battle) {
                if (attacker.currentHp > 0) {
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    int recoilDamage = Math.max(1, attacker.maxHp / 8);
                    attacker.currentHp = Math.max(0, attacker.currentHp - recoilDamage);
                    battle.setDialog(attacker.base.name + " was hurt by " + self.base.name + "'s " + self.ability.name + "!");
                }
            }
        };
        logics.put(203, recoilContact);
        logics.put(116, recoilContact);

        // ID 241: Static (Tĩnh điện) - 30% gây Tê Liệt
        logics.put(241, new AbilityLogic() {
            @Override
            public void onHitByContactMove(Pokemon self, Pokemon attacker, Move move, BattleManager battle) {
                if (attacker.currentHp > 0 && attacker.status == StatusCondition.NONE && Math.random() < 0.3) {
                    // Check Hệ Điện (Electric) được miễn nhiễm Tê liệt
                    boolean isElectricType = (attacker.base.type1 == PokemonType.ELECTRIC || attacker.base.type2 == PokemonType.ELECTRIC);

                    int atkAbId = (attacker.ability != null) ? attacker.ability.id : -1;

                    if (!isElectricType && !AbilityRegistry.getLogic(atkAbId).onPreventStatus(attacker, StatusCondition.PARALYZE)) {
                        battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                        attacker.status = StatusCondition.PARALYZE;
                        battle.setDialog(attacker.base.name + " was paralyzed by Static!");
                    }
                }
            }
        });

        // ID 67: Flame Body (Thân nhiệt) - 30% gây Bỏng
        logics.put(67, new AbilityLogic() {
            @Override
            public void onHitByContactMove(Pokemon self, Pokemon attacker, Move move, BattleManager battle) {
                if (attacker.currentHp > 0 && attacker.status == StatusCondition.NONE && Math.random() < 0.3) {
                    // [BỔ SUNG] Check Hệ Lửa (Fire) được miễn nhiễm Bỏng
                    boolean isFireType = (attacker.base.type1 == PokemonType.FIRE || attacker.base.type2 == PokemonType.FIRE);

                    int atkAbId = (attacker.ability != null) ? attacker.ability.id : -1;

                    if (!isFireType && !AbilityRegistry.getLogic(atkAbId).onPreventStatus(attacker, StatusCondition.BURN)) {
                        battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                        attacker.status = StatusCondition.BURN;
                        battle.setDialog(attacker.base.name + " was burned by Flame Body!");
                    }
                }
            }
        });

        // ID 171: Poison Point (Điểm độc) - 30% gây Độc
        logics.put(171, new AbilityLogic() {
            @Override
            public void onHitByContactMove(Pokemon self, Pokemon attacker, Move move, BattleManager battle) {
                if (attacker.currentHp > 0 && attacker.status == StatusCondition.NONE && Math.random() < 0.3) {
                    // [BỔ SUNG] Check Hệ Độc (Poison) hoặc Thép (Steel) miễn nhiễm Độc
                    boolean isPoisonOrSteel = (attacker.base.type1 == PokemonType.POISON || attacker.base.type2 == PokemonType.POISON ||
                            attacker.base.type1 == PokemonType.STEEL || attacker.base.type2 == PokemonType.STEEL);

                    int atkAbId = (attacker.ability != null) ? attacker.ability.id : -1;

                    if (!isPoisonOrSteel && !AbilityRegistry.getLogic(atkAbId).onPreventStatus(attacker, StatusCondition.POISON)) {
                        battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                        attacker.status = StatusCondition.POISON;
                        battle.setDialog(attacker.base.name + " was poisoned by Poison Point!");
                    }
                }
            }
        });

        // ID 42: Cute Charm (Điểm duyên dáng - Clefairy, Jigglypuff...)
        // Bị đấm bằng chiêu tiếp xúc -> 30% khiến kẻ địch bị Attract (Say đắm)
        // Điều kiện: Kẻ địch phải KHÁC giới tính với mình (Nam <-> Nữ). Đứa vô giới tính (Gender = 2) thì miễn nhiễm!
        logics.put(42, new AbilityLogic() {
            @Override
            public void onHitByContactMove(Pokemon self, Pokemon attacker, Move move, BattleManager battle) {
                // 1. Kiểm tra 30% tỉ lệ kích hoạt và kẻ địch chưa bị Attract
                if (attacker.currentHp > 0 && !attacker.isAttracted && Math.random() < 0.3) {

                    // 2. Check giới tính: Phải là Đực (0) - Cái (1) lẫn nhau
                    // Vô tính (2) đánh Đực/Cái -> Xịt. Đực đánh Đực -> Xịt.
                    boolean isOppositeGender = (self.gender == 0 && attacker.gender == 1) ||
                            (self.gender == 1 && attacker.gender == 0);

                    // 3. Nếu khác giới tính, dính thính ngay!
                    if (isOppositeGender) {
                        battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);

                        attacker.isAttracted = true;
                        // Lưu lại đối tượng mà kẻ địch đang say đắm (để lỡ Pokemon mình switch ra thì kẻ địch hết say)
                        attacker.attractedTo = self;

                        // =======================================================
                        // BẬT CÔNG TẮC VFX MƯA TRÁI TIM NGAY LẬP TỨC!
                        // =======================================================
                        battle.isShowingStatusVFX = true;
                        battle.statusAnimCounter = 0;
                        battle.statusTarget = attacker;

                        battle.setDialog(attacker.base.name + " became infatuated by Cute Charm!");
                    }
                }
            }
        });

        /// ==========================================
        /// [THÊM MỚI] NHÓM 8: LĂN CẦU TUYẾT SAU KHI HẠ ĐỊCH (Knock Out Foe)
        /// ==========================================

        // ID 147: Moxie (Sự kiêu hãnh - Gyarados, Krookodile...)
        // Hạ được 1 địch -> Tăng 1 bậc Attack
        logics.put(147, new AbilityLogic() {
            @Override
            public void onKnockOutFoe(Pokemon self, Pokemon foe, BattleManager battle) {
                if (self.currentHp > 0 && self.atkStage < 6) {
                    self.atkStage += 1;
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    battle.setDialog(self.base.name + "'s Moxie raised its Attack!");
                }
            }
        });

        // ID 26: Chilling Neigh (Glastrier) - Tăng 1 bậc Attack
        logics.put(26, new AbilityLogic() {
            @Override
            public void onKnockOutFoe(Pokemon self, Pokemon foe, BattleManager battle) {
                if (self.currentHp > 0 && self.atkStage < 6) {
                    self.atkStage += 1;
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    battle.setDialog(self.base.name + "'s Chilling Neigh raised its Attack!");
                }
            }
        });

        // ID 87: Grim Neigh (Spectrier) - Tăng 1 bậc Sp. Atk
        logics.put(87, new AbilityLogic() {
            @Override
            public void onKnockOutFoe(Pokemon self, Pokemon foe, BattleManager battle) {
                if (self.currentHp > 0 && self.spAStage < 6) {
                    self.spAStage += 1;
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    battle.setDialog(self.base.name + "'s Grim Neigh raised its Sp. Atk!");
                }
            }
        });


        /// ==========================================
        /// [THÊM MỚI] NHÓM 9: ÔM BƠM CẢM TỬ (On Faint)
        /// ==========================================

        // ID 3: Aftermath (Hậu quả - Voltorb, Electrode)
        // Khi chết, phát nổ gây sát thương bằng 1/4 Max HP của kẻ vừa giết mình
        logics.put(3, new AbilityLogic() {
            @Override
            public void onFaint(Pokemon self, Pokemon attacker, BattleManager battle) {
                // Quét xem trên sân có ai mang Damp (ID 43) không
                int pAbId = (battle.playerPokemon.ability != null) ? battle.playerPokemon.ability.id : -1;
                int eAbId = (battle.enemyPokemon.ability != null) ? battle.enemyPokemon.ability.id : -1;

                // Nếu có Damp thì thuốc nổ bị xịt, chết trong im lặng
                if (pAbId == 43 || eAbId == 43) {
                    return;
                }

                if (attacker != null && attacker.currentHp > 0) {
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    int blastDamage = Math.max(1, attacker.maxHp / 4);
                    attacker.currentHp = Math.max(0, attacker.currentHp - blastDamage);
                    battle.setDialog(attacker.base.name + " was caught in the Aftermath!");
                }
            }
        });


        /// ==========================================
        /// [THÊM MỚI] NHÓM 10: HIỆU ỨNG PHỤ SAU KHI ĐÁNH (After Attack)
        /// ==========================================

        // ID 173: Poison Touch (Bàn tay độc - Muk, Toxicroak...)
        // Đấm địch bằng chiêu Vật lý có 30% khiến địch trúng Độc
        logics.put(173, new AbilityLogic() {
            @Override
            public void onAfterAttack(Pokemon self, Pokemon target, Move move, BattleManager battle) {
                if (move.category == MoveCategory.PHYSICAL && target.currentHp > 0 && target.status == StatusCondition.NONE && Math.random() < 0.3) {
                    int targetAbId = (target.ability != null) ? target.ability.id : -1;
                    if (!AbilityRegistry.getLogic(targetAbId).onPreventStatus(target, StatusCondition.POISON)) {
                        battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                        target.status = StatusCondition.POISON;
                        battle.setDialog(target.base.name + " was poisoned by Poison Touch!");
                    }
                }
            }
        });

        /// ==========================================
        /// [THÊM MỚI] NHÓM 11: HIỆU ỨNG SAU KHI BỊ TRÚNG ĐÒN (After Being Hit)
        /// ==========================================

        // ID 8: Anger Point (Huyệt nộ - Primeape, Tauros, Krookodile...)
        // Bị đánh trúng bằng đòn Chí mạng (Critical Hit) -> Tối đa hóa Attack (+6)
        logics.put(8, new AbilityLogic() {
            @Override
            public void onAfterBeingHit(Pokemon self, Pokemon attacker, Move move, boolean isCritical, BattleManager battle) {
                if (isCritical && self.currentHp > 0 && self.atkStage < 6) {
                    self.atkStage = 6; // Max Attack luôn
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    battle.setDialog(self.base.name + "'s Anger Point maxed its Attack!");
                }
            }
        });

        // ID 263: Tangled Feet (Bước chân lảo đảo - Pidgey, Spinda...)
        // Nhận đôi Né tránh khi bị Lú lẫn -> Tương đương việc giảm 50% Accuracy của địch
        logics.put(263, new AbilityLogic() {
            @Override
            public float onModifyIncomingAccuracy(Pokemon self, Pokemon attacker, Move move, float baseAccuracy, BattleManager battle) {
                if (self.isConfused) {
                    // Nếu sếp muốn có pop-up hiện lên báo hiệu thì bỏ comment dòng dưới:
                    // battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    return baseAccuracy * 0.5f;
                }
                return baseAccuracy;
            }
        });

        // ==========================================
        // ID 209: SAND VEIL (BỨC MÀN CÁT - Sandshrew, Garchomp, Cacturne...)
        // Giảm 20% độ chính xác của mọi đòn đánh bay vào mặt mình khi có Bão Cát
        // ==========================================
        logics.put(209, new AbilityLogic() {
            @Override
            public float onModifyIncomingAccuracy(Pokemon self, Pokemon attacker, Move move, float baseAccuracy, BattleManager battle) {
                // Kiểm tra xem thời tiết có đang là Bão Cát không
                if (battle.weather == Weather.SANDSTORM) {
                    // Nếu sếp muốn nẩy Pop-up Ability lên chọc tức địch thì bỏ comment dòng dưới:
                    // battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);

                    // Trừ đi 20% độ chính xác của chiêu thức (Accuracy x 0.8)
                    return baseAccuracy * 0.8f;
                }
                return baseAccuracy; // Trời quang mây tạnh thì không né được
            }
        });

        // ID 100: Hustle (Lăng xăng / Làm liều - Rattata, Togepi...)
        // Tăng 50% sát thương Vật lý (x1.5), nhưng giảm 20% độ chính xác của chiêu Vật lý (x0.8)
        logics.put(100, new AbilityLogic() {

            // 1. BUFF 50% SÁT THƯƠNG VẬT LÝ
            @Override
            public float onModifyDamageDealt(Pokemon self, Pokemon foe, Move move, float baseDamage) {
                if (move.category == MoveCategory.PHYSICAL) {
                    return baseDamage * 1.5f;
                }
                return baseDamage; // Chiêu phép (Special) thì không được tăng
            }

            // 2. NERF 20% ĐỘ CHÍNH XÁC CHIÊU VẬT LÝ
            @Override
            public float onModifyAccuracy(Pokemon self, Move move, float baseAccuracy) {
                if (move.category == MoveCategory.PHYSICAL) {
                    return baseAccuracy * 0.8f;
                }
                return baseAccuracy; // Chiêu phép hoặc Status thì vẫn giữ nguyên Accuracy
            }
        });

        // ID 222: Shield Dust (Bụi phấn bảo vệ - Caterpie, Weedle, Venomoth...)
        // Chặn hoàn toàn hiệu ứng phụ từ các chiêu GÂY SÁT THƯƠNG của kẻ địch
        logics.put(222, new AbilityLogic() {
            @Override
            public boolean onPreventSecondaryEffects(Pokemon self) {
                return true; // Bật khiên bụi phấn lên!
            }
        });

        // ID 219: Shed Skin (Lột xác - Metapod, Kakuna, Dratini...)
        // Cuối mỗi hiệp, có 33% cơ hội tự chữa khỏi trạng thái bất thường
        // (Sếp nhớ check lại file ability.csv xem ID của Shed Skin là số mấy rồi sửa lại nhé, tôi đang để tạm 61)
        logics.put(219, new AbilityLogic() {
            @Override
            public void onEndTurn(Pokemon self, BattleManager battle) {
                // Chỉ kích hoạt nếu Pokemon còn sống và ĐANG BỊ trạng thái bất thường
                if (self.currentHp > 0 && self.status != StatusCondition.NONE) {

                    // Tung xúc xắc tỉ lệ 33% (1/3)
                    if (Math.random() < 0.33) {
                        self.status = StatusCondition.NONE;

                        // Xóa luôn các bộ đếm ẩn cho chắc ăn
                        self.sleepTurns = 0;
                        self.toxicTurns = 0;

                        // Bật Pop-up tên Ability và thông báo lên màn hình
                        battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                        battle.setDialog(self.base.name + "'s Shed Skin cured its status problem!");

                        // Kích hoạt hiệu ứng chớp nháy nhẹ (Tùy chọn)
                        if (self == battle.playerPokemon) battle.isPlayerHit = true;
                        else battle.isEnemyHit = true;
                    }
                }
            }
        });

        // ID 273: Tinted Lens (Lăng kính màu - Venonat, Butterfree...)
        // Tăng gấp đôi (x2) sát thương nếu chiêu thức bị hệ của địch kháng (Not Very Effective)
        logics.put(273, new AbilityLogic() {
            @Override
            public float onModifyDamageWithEffectiveness(Pokemon self, Pokemon foe, Move move, float baseDamage, double effectiveness, BattleManager battle) {
                // Nếu độ hiệu quả < 1.0 (tức là x0.5 hoặc x0.25 do bị kháng hệ)
                if (effectiveness < 1.0) {
                    // Hiện Pop-up bao ngầu lên màn hình
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);

                    // X2 sát thương để bù đắp
                    return baseDamage * 2.0f;
                }
                return baseDamage; // Đánh bình thường hoặc Super Effective thì không tăng
            }
        });

        // ID 228: Sniper (Xạ thủ - Beedrill, Fearow, Kingdra...)
        // Tăng cường độ sát thương của đòn Chí mạng.
        // Vì hệ thống mặc định đã nhân x1.5 cho đòn Chí mạng rồi, ta nhân thêm x1.5 nữa sẽ thành x2.25
        logics.put(228, new AbilityLogic() {
            @Override
            public float onModifyCriticalDamage(Pokemon self, Pokemon foe, Move move, float baseDamage, boolean isCritical, BattleManager battle) {
                if (isCritical) {
                    // Hiện Pop-up báo hiệu đặc tính kích hoạt
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);

                    // Khuếch đại sát thương
                    return baseDamage * 1.5f;
                }
                return baseDamage; // Không chí mạng thì sát thương giữ nguyên
            }
        });

        // ID 125: Lightning Rod (Cột thu lôi - Pikachu, Raichu, Cubone, Marowak...)
        // Hút mọi sát thương hệ Điện và biến nó thành 1 bậc Sp. Atk
        logics.put(125, new AbilityLogic() {

            // BƯỚC 1: DẬP TẮT SÁT THƯƠNG
            @Override
            public float onModifyDamageTaken(Pokemon self, Pokemon attacker, Move move, float incomingDamage) {
                if (move.type == PokemonType.ELECTRIC) {
                    return 0f; // Triệt tiêu toàn bộ sát thương về 0
                }
                return incomingDamage; // Các hệ khác thì vẫn ăn đòn bình thường
            }

            // BƯỚC 2: BẬT POP-UP VÀ TĂNG CHỈ SỐ SAU KHI (BỊ) TRÚNG ĐÒN
            @Override
            public void onAfterBeingHit(Pokemon self, Pokemon attacker, Move move, boolean isCritical, BattleManager battle) {
                if (move.type == PokemonType.ELECTRIC) {
                    // Kéo Pop-up tên Ability ra cho ngầu
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);

                    // Kiểm tra và tăng bậc Sp. Atk
                    if (self.spAStage < 6) {
                        self.spAStage += 1;
                        battle.setDialog(self.base.name + "'s Lightning Rod raised its Sp. Atk!");
                    } else {
                        // Nếu Sp.Atk đã max +6 thì chỉ báo hấp thụ thôi
                        battle.setDialog(self.base.name + " took no damage thanks to Lightning Rod!");
                    }
                }
            }
        });

        // ID 49: Defiant (Bất khuất / Thách thức - Bisharp, Primeape, Braviary...)
        // Tăng 2 bậc Attack khi bị đối thủ làm giảm bất kỳ chỉ số nào
        logics.put(49, new AbilityLogic() {
            @Override
            public void onStatDecreased(Pokemon self, Pokemon attacker, String statName, BattleManager battle) {
                // Chỉ kích hoạt nếu người làm giảm chỉ số là KẺ ĐỊCH (attacker != self)
                // và Attack vẫn chưa chạm nóc (+6)
                if (attacker != null && attacker != self && self.atkStage < 6) {
                    self.atkStage += 2;
                    if (self.atkStage > 6) self.atkStage = 6; // Khóa trần ở mức +6

                    // Hiện Pop-up bao ngầu lên màn hình
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    battle.setDialog(self.base.name + "'s Defiant sharply raised its Attack!");
                }
            }
        });

        // ID 33: Competitive (Hiếu thắng - Wigglytuff, Milotic, Gothitelle...)
        // Tăng 2 bậc Sp. Atk khi bị đối thủ làm giảm bất kỳ chỉ số nào
        logics.put(33, new AbilityLogic() {
            @Override
            public void onStatDecreased(Pokemon self, Pokemon attacker, String statName, BattleManager battle) {
                // Chỉ kích hoạt nếu người làm giảm chỉ số là KẺ ĐỊCH (attacker != self)
                // và Sp. Atk vẫn chưa chạm nóc (+6)
                if (attacker != null && attacker != self && self.spAStage < 6) {
                    self.spAStage += 2;
                    if (self.spAStage > 6) self.spAStage = 6; // Khóa trần ở mức +6

                    // Hiện Pop-up bao ngầu lên màn hình
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    battle.setDialog(self.base.name + "'s Competitive sharply raised its Sp. Atk!");
                }
            }
        });

        /// ==========================================
        /// ID 297: WEAK ARMOR (GIÁP YẾU - Garbodor, Ceruledge, Mandibuzz...)
        /// Bị đánh trúng bằng chiêu Vật lý -> Giảm 1 bậc Defense, Tăng 2 bậc Speed
        /// ==========================================
        logics.put(297, new AbilityLogic() {
            @Override
            public void onAfterBeingHit(Pokemon self, Pokemon attacker, Move move, boolean isCritical, BattleManager battle) {
                // Chỉ kích hoạt nếu vẫn còn sống và chiêu đánh vào là hệ VẬT LÝ
                if (self.currentHp > 0 && move.category == MoveCategory.PHYSICAL) {

                    boolean defLowered = (self.defStage > -6);
                    boolean spdRaised = (self.spdStage < 6);

                    // Nếu có ít nhất 1 trong 2 chỉ số có thể thay đổi được (chưa chạm trần/đáy)
                    if (defLowered || spdRaised) {
                        // Kích hoạt thanh Pop-up tên Ability lên màn hình
                        battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);

                        // Áp dụng trừ Defense
                        if (defLowered) {
                            self.defStage -= 1;
                        }

                        // Áp dụng cộng Speed (+2 bậc)
                        if (spdRaised) {
                            self.spdStage += 2;
                            if (self.spdStage > 6) self.spdStage = 6; // Khóa trần ở mức +6
                        }

                        // In dòng thoại tương ứng
                        if (defLowered && spdRaised) {
                            battle.setDialog(self.base.name + "'s Weak Armor lowered its Defense\nand sharply raised its Speed!");
                        } else if (defLowered) {
                            battle.setDialog(self.base.name + "'s Weak Armor lowered its Defense!");
                        } else if (spdRaised) {
                            battle.setDialog(self.base.name + "'s Weak Armor sharply raised its Speed!");
                        }
                    }
                }
            }
        });

        /// ==========================================
        /// ID 57: DRY SKIN (DA KHÔ - Paras, Croagunk, Jynx...)
        /// ==========================================
        logics.put(57, new AbilityLogic() {

            // 1 & 2: SỬA ĐỔI SÁT THƯƠNG NHẬN VÀO (NƯỚC & LỬA)
            @Override
            public float onModifyDamageTaken(Pokemon self, Pokemon attacker, Move move, float incomingDamage) {
                // Trúng chiêu hệ Nước -> Miễn nhiễm sát thương và hồi 25% máu
                if (move.type == PokemonType.WATER) {
                    if (self.currentHp < self.maxHp) {
                        self.currentHp = Math.min(self.maxHp, self.currentHp + (self.maxHp / 4));
                        System.out.println(self.base.name + "'s Dry Skin absorbed the Water move and restored HP!");
                    } else {
                        System.out.println(self.base.name + "'s Dry Skin absorbed the Water move!");
                    }
                    return 0f; // Sát thương nhận vào = 0
                }
                // Trúng chiêu hệ Lửa -> Nhận thêm 25% sát thương (x1.25)
                else if (move.type == PokemonType.FIRE) {
                    return incomingDamage * 1.25f;
                }

                return incomingDamage; // Các hệ khác ăn đòn bình thường
            }

            // 3 & 4: HỒI/MẤT MÁU CUỐI LƯỢT THEO THỜI TIẾT
            @Override
            public void onEndTurn(Pokemon self, BattleManager battle) {
                // Chỉ kích hoạt nếu Pokemon còn sống
                if (self.currentHp > 0) {
                    // Nếu trời Mưa -> Hồi 1/8 Max HP
                    if (battle.weather == Weather.RAIN && self.currentHp < self.maxHp) {
                        int healAmount = Math.max(1, self.maxHp / 8);
                        self.currentHp = Math.min(self.maxHp, self.currentHp + healAmount);

                        // Kích hoạt Pop-up báo hiệu
                        battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                        battle.setDialog(self.base.name + " restored HP using its Dry Skin!");
                    }
                    // Nếu trời Nắng -> Mất 1/8 Max HP
                    else if (battle.weather == Weather.SUN) {
                        int damageAmount = Math.max(1, self.maxHp / 8);
                        self.currentHp = Math.max(0, self.currentHp - damageAmount);

                        // Kích hoạt Pop-up báo lỗi
                        battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                        battle.setDialog(self.base.name + " was hurt by the sunlight because of its Dry Skin!");

                        // Cập nhật trạng thái "bị đánh trúng" để nhấp nháy đỏ trên UI
                        if (self == battle.playerPokemon) {
                            battle.isPlayerHit = true;
                            battle.targetPlayerHp = self.currentHp;
                        } else {
                            battle.isEnemyHit = true;
                            battle.targetEnemyHp = self.currentHp;
                        }
                    }
                }
            }
        });

        // (Tùy chọn) Sếp có thể nhét thêm 1 dòng trống cho ID 43 vào file để hệ thống
        // không bị lỗi Null nếu có gọi tới, dù logic chính đã nằm ở 2 chỗ trên:
        logics.put(43, new AbilityLogic() {});

        /// ==========================================
        /// XUYÊN THỦNG PHÒNG NGỰ (Bypass Defenses)
        /// ==========================================
        // ID 110: Infiltrator (Kẻ xâm nhập - Crobat, Chandelure, Noivern...)
        // Bỏ qua hoàn toàn Reflect, Light Screen, Aurora Veil, Safeguard, Mist và Substitute
        logics.put(110, new AbilityLogic() {
            @Override
            public boolean onIgnoresScreens(Pokemon self) {
                return true; // Bật cờ xuyên giáp!
            }
        });

        /// ==========================================
        /// ID 201: ROCK HEAD (ĐẦU ĐÁ - Geodude, Onix, Aerodactyl...)
        /// Miễn nhiễm sát thương dội lại (Recoil damage) từ chiêu thức
        /// ==========================================
        logics.put(201, new AbilityLogic() {
            @Override
            public boolean onPreventRecoil(Pokemon self, BattleManager battle) {
                return true; // Bật cờ miễn nhiễm Recoil!
            }
        });

        /// ==========================================
        /// ID 132: MAGIC GUARD (PHÉP THUẬT BẢO VỆ - Clefairy, Alakazam...)
        /// ==========================================
        logics.put(132, new AbilityLogic() {
            // 1. Chặn đứng sát thương gián tiếp (Chỉ hiện Pop-up nếu THỰC SỰ chặn được sát thương)
            @Override
            public boolean onPreventIndirectDamage(Pokemon self, BattleManager battle) {
                boolean wouldTakeDamage = false;

                // A. Kiểm tra sát thương từ Trạng thái (Độc / Bỏng)
                if (self.status == StatusCondition.BURN ||
                        self.status == StatusCondition.POISON ||
                        self.status == StatusCondition.BADLY_POISONED) {
                    wouldTakeDamage = true;
                }

                // B. Kiểm tra sát thương từ Hạt giống Ký sinh (Leech Seed)
                if (self.isSeeded) {
                    wouldTakeDamage = true;
                }

                // C. Kiểm tra sát thương Thời tiết (Nếu không có hệ kháng thời tiết)
                if (battle.weather == Weather.SANDSTORM) {
                    if (self.base.type1 != PokemonType.ROCK && self.base.type2 != PokemonType.ROCK &&
                            self.base.type1 != PokemonType.GROUND && self.base.type2 != PokemonType.GROUND &&
                            self.base.type1 != PokemonType.STEEL && self.base.type2 != PokemonType.STEEL) {
                        wouldTakeDamage = true;
                    }
                } else if (battle.weather == Weather.HAIL) {
                    if (self.base.type1 != PokemonType.ICE && self.base.type2 != PokemonType.ICE) {
                        wouldTakeDamage = true;
                    }
                }

                // Nếu thực sự đang mang mầm bệnh/thời tiết gây mất máu -> Bật Pop-up khoe độ ngầu!
                if (wouldTakeDamage) {
                    // =======================================================
                    // [ĐÃ SỬA LỖI]: KIỂM TRA ĐÚNG BÊN (PLAYER HOẶC ENEMY)
                    // =======================================================
                    boolean isPlayer = (self == battle.playerPokemon);
                    boolean isShowing = isPlayer ? battle.isShowingPlayerAbility : battle.isShowingEnemyAbility;
                    String currentName = isPlayer ? battle.pAbilityName : battle.eAbilityName;

                    // Để tránh việc Pop-up bị gọi liên tục mỗi frame do hàm update chạy liên tục,
                    // ta chỉ bật Pop-up khi hoạt ảnh Ability chưa được hiển thị
                    if (!isShowing || !currentName.equals(self.ability.name)) {
                        battle.updateHandler.triggerAbilityPopup(self.ability.name, isPlayer);
                    }
                }

                // LUÔN LUÔN trả về true (Bật khiên) để chặn mọi sát thương gián tiếp
                return true;
            }

            // 2. Khuyến mãi thêm: Chặn luôn sát thương dội lại (Recoil) giống hệt Rock Head!
            @Override
            public boolean onPreventRecoil(Pokemon self, BattleManager battle) {
                battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                return true;
            }
        });

        /// ==========================================
        /// ID 284: UNAWARE (NGÂY NGÔ / KHÔNG NHẬN THỨC - Clefable, Quagsire...)
        /// Bỏ qua mọi sự thay đổi bậc chỉ số (Stat Stages) của đối thủ
        /// ==========================================
        logics.put(284, new AbilityLogic() {
            @Override
            public boolean onIgnoreOpponentStatStages(Pokemon self) {
                return true; // Bật cờ điếc không sợ súng!
            }
        });

        // ==========================================
        // KHẢ NĂNG NHÂN ĐÔI TỐC ĐỘ THEO THỜI TIẾT
        // ==========================================
        /// ==========================================
        /// ID 206: SAND RUSH (CÁT VỘI - Sandshrew, Excadrill, Stoutland...)
        /// Nhân đôi (x2) Tốc độ khi thời tiết đang là Bão Cát (Sandstorm)
        /// Thêm cả miễn nhiễm sát thương Bão Cát cho chuẩn nguyên tác!
        /// ==========================================
        logics.put(206, new AbilityLogic() {
            // 1. Tăng gấp đôi Tốc độ trong Bão Cát
            @Override
            public float onModifyStat(Pokemon self, String statName, float baseStat, BattleManager battle) {
                // Kiểm tra xem chỉ số đang tính có phải là Speed không, và trời có đang bão cát không
                if (statName.equals("speed") && battle.weather == Weather.SANDSTORM) {
                    return baseStat * 2.0f;
                }
                return baseStat;
            }

            // 2. Bonus: Cư dân sa mạc thì dĩ nhiên miễn nhiễm sát thương Bão Cát rồi!
            @Override
            public boolean onPreventIndirectDamage(Pokemon self, BattleManager battle) {
                // Chỉ chặn sát thương NẾU nguồn sát thương đó là Bão Cát
                if (battle.weather == Weather.SANDSTORM) {
                    // Nếu Pokemon không mang hệ Đất/Đá/Thép (vốn đã miễn nhiễm sẵn)
                    // thì Ability này sẽ đứng ra đỡ đòn thay và nhá Pop-up!
                    if (self.base.type1 != PokemonType.ROCK && self.base.type2 != PokemonType.ROCK &&
                            self.base.type1 != PokemonType.GROUND && self.base.type2 != PokemonType.GROUND &&
                            self.base.type1 != PokemonType.STEEL && self.base.type2 != PokemonType.STEEL) {

                        // =======================================================
                        // [ĐÃ SỬA LỖI]: KIỂM TRA ĐÚNG BÊN (PLAYER HOẶC ENEMY)
                        // =======================================================
                        boolean isPlayer = (self == battle.playerPokemon);
                        boolean isShowing = isPlayer ? battle.isShowingPlayerAbility : battle.isShowingEnemyAbility;
                        String currentName = isPlayer ? battle.pAbilityName : battle.eAbilityName;

                        if (!isShowing || !currentName.equals(self.ability.name)) {
                            battle.updateHandler.triggerAbilityPopup(self.ability.name, isPlayer);
                        }
                        return true;
                    }
                }
                return false; // Trạng thái Độc, Bỏng... thì vẫn mất máu bình thường
            }
        });

        // ID 258: Swift Swim (Bơi Nhanh) - x2 Speed khi trời Mưa (Rain)
        logics.put(258, new AbilityLogic() {
            @Override
            public float onModifyStat(Pokemon self, String statName, float baseStat, BattleManager battle) {
                if (statName.equalsIgnoreCase("speed") && battle.weather == Weather.RAIN) {
                    return baseStat * 2.0f;
                }
                return baseStat;
            }
        });

        // ID 27: Chlorophyll (Diệp Lục) - x2 Speed khi trời Nắng (Sun)
        logics.put(27, new AbilityLogic() {
            @Override
            public float onModifyStat(Pokemon self, String statName, float baseStat, BattleManager battle) {
                if (statName.equals("speed") && battle.weather == Weather.SUN) {
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    return baseStat * 2.0f;
                }
                return baseStat;
            }
        });

        // ID 227: Slush Rush (Băng Cuốn) - x2 Speed khi có Mưa Đá (Hail)
        logics.put(227, new AbilityLogic() {
            @Override
            public float onModifyStat(Pokemon self, String statName, float baseStat, BattleManager battle) {
                if (statName.equals("speed") && battle.weather == Weather.HAIL) {
                    battle.updateHandler.triggerAbilityPopup(self.ability.name, self == battle.playerPokemon);
                    return baseStat * 2.0f;
                }
                return baseStat;
            }
        });
    }

    // 286: Unnerve |
    public static AbilityLogic getLogic(int abilityId) {
        return logics.getOrDefault(abilityId, new AbilityLogic() {});
    }
}