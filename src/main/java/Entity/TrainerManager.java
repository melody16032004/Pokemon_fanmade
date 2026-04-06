package Entity;

import Pokemon.AbilityManager;
import Pokemon.MoveRegistry;
import Pokemon.Pokemon;
import Pokemon.PokemonBase;
import Pokemon.Nature;
import main.GamePanel;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class TrainerManager {
    GamePanel gp;
    public Map<String, Trainer> trainers = new HashMap<>();

    public TrainerManager(GamePanel gp) {
        this.gp = gp;
        loadTrainers("/guide/trainers.csv");
        loadTrainerParty("/guide/trainer_party.csv");
    }

    private void loadTrainers(String path) {
        try {
            InputStream is = getClass().getResourceAsStream(path);
            if (is == null) return;
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line;
            br.readLine(); // Bỏ qua Header

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] data = line.split(",", -1);

                // [ĐÃ SỬA] Đọc 10 cột thay vì 6
                if (data.length >= 10) {
                    String id = data[0].trim();
                    String tClass = data[1].trim();
                    String name = data[2].trim();
                    int reward = Integer.parseInt(data[3].trim());
                    String defeatDialog = data[4].trim();
                    boolean isDefeated = Boolean.parseBoolean(data[5].trim());

                    // Đọc 4 cột tầm nhìn (Nếu để trống thì mặc định là 0)
                    int sUp = data[6].trim().isEmpty() ? 0 : Integer.parseInt(data[6].trim());
                    int sDown = data[7].trim().isEmpty() ? 0 : Integer.parseInt(data[7].trim());
                    int sLeft = data[8].trim().isEmpty() ? 0 : Integer.parseInt(data[8].trim());
                    int sRight = data[9].trim().isEmpty() ? 0 : Integer.parseInt(data[9].trim());

                    Trainer t = new Trainer(id, name, tClass, reward, defeatDialog, isDefeated, sUp, sDown, sLeft, sRight);
                    trainers.put(id, t);
                }
            }
            br.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadTrainerParty(String path) {
        java.util.List<String> updatedLines = new java.util.ArrayList<>();
        String header = "TrainerID,BaseID,Level,CurrentHP,CurrentExp,Gender,IsShiny,ivHP,ivAtk,ivDef,ivSpA,ivSpD,ivSpd,evHP,evAtk,evDef,evSpA,evSpD,evSpd,AbilityID,AbilitySlot,Nature,M1_ID,PP1,M2_ID,PP2,M3_ID,PP3,M4_ID,PP4";
        updatedLines.add(header);

        boolean fileNeedsUpdate = false;

        try {
            InputStream is = getClass().getResourceAsStream(path);
            if (is == null) return;
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line;
            br.readLine(); // Bỏ qua Header cũ

            java.util.Random rand = new java.util.Random();

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                // Cắt chuỗi và giữ lại khoảng trống
                String[] data = line.split(",", -1);

                // Tự động đệm cho đủ 30 cột để tránh lỗi OutOfBounds
                String[] safeData = new String[30];
                for (int i = 0; i < 30; i++) {
                    safeData[i] = (i < data.length) ? data[i].trim() : "";
                }

                String trainerId = safeData[0];
                Trainer t = trainers.get(trainerId);

                if (t != null) {
                    int baseId = Integer.parseInt(safeData[1]);
                    int level = Integer.parseInt(safeData[2]);
                    PokemonBase base = gp.pokedex.getBase(baseId);
                    if (base == null) continue;

                    // =======================================================
                    // [CÔNG NGHỆ SMART LOAD]: ĐỌC TỪNG Ô, RỖNG THÌ RANDOM!
                    // =======================================================
                    int gender = safeData[5].isEmpty() ? rand.nextInt(2) : Integer.parseInt(safeData[5]);
                    boolean isShiny = safeData[6].isEmpty() ? (rand.nextInt(4096) == 0) : Boolean.parseBoolean(safeData[6]);

                    int ivHP = safeData[7].isEmpty() ? rand.nextInt(32) : Integer.parseInt(safeData[7]);
                    int ivAtk = safeData[8].isEmpty() ? rand.nextInt(32) : Integer.parseInt(safeData[8]);
                    int ivDef = safeData[9].isEmpty() ? rand.nextInt(32) : Integer.parseInt(safeData[9]);
                    int ivSpA = safeData[10].isEmpty() ? rand.nextInt(32) : Integer.parseInt(safeData[10]);
                    int ivSpD = safeData[11].isEmpty() ? rand.nextInt(32) : Integer.parseInt(safeData[11]);
                    int ivSpd = safeData[12].isEmpty() ? rand.nextInt(32) : Integer.parseInt(safeData[12]);

                    int evHP = safeData[13].isEmpty() ? 0 : Integer.parseInt(safeData[13]);
                    int evAtk = safeData[14].isEmpty() ? 0 : Integer.parseInt(safeData[14]);
                    int evDef = safeData[15].isEmpty() ? 0 : Integer.parseInt(safeData[15]);
                    int evSpA = safeData[16].isEmpty() ? 0 : Integer.parseInt(safeData[16]);
                    int evSpD = safeData[17].isEmpty() ? 0 : Integer.parseInt(safeData[17]);
                    int evSpd = safeData[18].isEmpty() ? 0 : Integer.parseInt(safeData[18]);

                    int abilitySlot = safeData[20].isEmpty() ? (rand.nextInt(2) + 1) : Integer.parseInt(safeData[20]);
                    int abilityId;
                    if (safeData[19].isEmpty()) {
                        abilityId = (abilitySlot == 1) ? base.ability1Id : (base.ability2Id != -1 ? base.ability2Id : base.ability1Id);
                    } else {
                        abilityId = Integer.parseInt(safeData[19]);
                    }

                    String natureName;
                    if (safeData[21].isEmpty()) {
                        Nature[] natures = Nature.values();
                        natureName = natures[rand.nextInt(natures.length)].name().toUpperCase();
                    } else {
                        natureName = safeData[21].toUpperCase();
                    }

                    // --- XỬ LÝ CHIÊU THỨC ---
                    int m1 = -1, pp1 = 0, m2 = -1, pp2 = 0, m3 = -1, pp3 = 0, m4 = -1, pp4 = 0;

                    // Nếu chưa có chiêu 1 (Cột 22), hệ thống sẽ tự dò Learnset
                    if (safeData[22].isEmpty() || safeData[22].equals("-1")) {
                        java.util.List<Integer> recentMoves = new java.util.ArrayList<>();
                        if (base.learnset != null && !base.learnset.isEmpty()) {
                            for (int l = level; l >= 1; l--) {
                                if (base.learnset.containsKey(l)) {
                                    java.util.List<Integer> movesAtLevel = base.learnset.get(l);
                                    for (int i = movesAtLevel.size() - 1; i >= 0; i--) {
                                        int moveId = movesAtLevel.get(i);
                                        if (!recentMoves.contains(moveId)) {
                                            recentMoves.add(moveId);
                                            if (recentMoves.size() == 4) break;
                                        }
                                    }
                                }
                                if (recentMoves.size() == 4) break;
                            }
                        }
                        if (recentMoves.isEmpty()) recentMoves.add(33); // Tackle

                        if (recentMoves.size() > 0) { m1 = recentMoves.get(0); pp1 = MoveRegistry.getMove(m1).maxPP; }
                        if (recentMoves.size() > 1) { m2 = recentMoves.get(1); pp2 = MoveRegistry.getMove(m2).maxPP; }
                        if (recentMoves.size() > 2) { m3 = recentMoves.get(2); pp3 = MoveRegistry.getMove(m3).maxPP; }
                        if (recentMoves.size() > 3) { m4 = recentMoves.get(3); pp4 = MoveRegistry.getMove(m4).maxPP; }
                    } else {
                        // Nếu đã có điền chiêu thì nạp vào
                        m1 = Integer.parseInt(safeData[22]);
                        pp1 = safeData[23].isEmpty() ? MoveRegistry.getMove(m1).maxPP : Integer.parseInt(safeData[23]);

                        if (!safeData[24].isEmpty() && !safeData[24].equals("-1")) {
                            m2 = Integer.parseInt(safeData[24]);
                            pp2 = safeData[25].isEmpty() ? MoveRegistry.getMove(m2).maxPP : Integer.parseInt(safeData[25]);
                        }
                        if (!safeData[26].isEmpty() && !safeData[26].equals("-1")) {
                            m3 = Integer.parseInt(safeData[26]);
                            pp3 = safeData[27].isEmpty() ? MoveRegistry.getMove(m3).maxPP : Integer.parseInt(safeData[27]);
                        }
                        if (!safeData[28].isEmpty() && !safeData[28].equals("-1")) {
                            m4 = Integer.parseInt(safeData[28]);
                            pp4 = safeData[29].isEmpty() ? MoveRegistry.getMove(m4).maxPP : Integer.parseInt(safeData[29]);
                        }
                    }

                    // 4. KIỂM TRA XEM CÓ CẦN GHI ĐÈ FILE KHÔNG
                    String newDataRow = String.format("%s,%d,%d,,,%d,%b,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%s,%d,%d,%d,%d,%d,%d,%d,%d",
                            trainerId, baseId, level,
                            gender, isShiny,
                            ivHP, ivAtk, ivDef, ivSpA, ivSpD, ivSpd,
                            evHP, evAtk, evDef, evSpA, evSpD, evSpd,
                            abilityId, abilitySlot, natureName,
                            m1, pp1, m2, pp2, m3, pp3, m4, pp4);

                    // Nếu chuỗi mới được tạo ra dài và có dữ liệu khác chuỗi gốc của sếp -> Cập nhật file
                    if (!line.trim().equals(newDataRow)) {
                        fileNeedsUpdate = true;
                    }
                    updatedLines.add(newDataRow);

                    // =======================================================
                    // KHỞI TẠO POKEMON THỰC TẾ TRÊN SÂN
                    // =======================================================
                    Pokemon pkm = new Pokemon(base, level, gender, isShiny, false);

                    try { pkm.nature = Nature.valueOf(natureName); }
                    catch (Exception e) { pkm.nature = Nature.HARDY; }

                    pkm.ivHP = ivHP; pkm.ivAtk = ivAtk; pkm.ivDef = ivDef; pkm.ivSpAtk = ivSpA; pkm.ivSpDef = ivSpD; pkm.ivSpd = ivSpd;
                    pkm.evHP = evHP; pkm.evAtk = evAtk; pkm.evDef = evDef; pkm.evSpAtk = evSpA; pkm.evSpDef = evSpD; pkm.evSpd = evSpd;

                    pkm.abilitySlot = abilitySlot;
                    pkm.ability = AbilityManager.getAbilityById(abilityId);

                    if (m1 != -1) { pkm.setMove(0, MoveRegistry.getMove(m1)); pkm.currentPP[0] = pp1; }
                    if (m2 != -1) { pkm.setMove(1, MoveRegistry.getMove(m2)); pkm.currentPP[1] = pp2; }
                    if (m3 != -1) { pkm.setMove(2, MoveRegistry.getMove(m3)); pkm.currentPP[2] = pp3; }
                    if (m4 != -1) { pkm.setMove(3, MoveRegistry.getMove(m4)); pkm.currentPP[3] = pp4; }

                    pkm.calculateStats();
                    pkm.currentHp = pkm.maxHp;

                    t.addPokemon(pkm);
                }
            }
            br.close();

            if (fileNeedsUpdate) {
                java.io.File targetFile = new java.io.File("src/main/resources/guide/trainer_party.csv");
                if (targetFile.exists()) {
                    java.io.BufferedWriter bw = new java.io.BufferedWriter(new java.io.FileWriter(targetFile));
                    for (String outLine : updatedLines) {
                        bw.write(outLine); bw.newLine();
                    }
                    bw.close();
                    System.out.println(">>> TỰ ĐỘNG BỔ SUNG DỮ LIỆU CÒN THIẾU TẠI: " + targetFile.getAbsolutePath());
                }
            }

        } catch (Exception e) { e.printStackTrace(); }
    }

    // =======================================================
    // GHI LƯU TRẠNG THÁI THẮNG/THUA VÀO FILE TRAINERS.CSV
    // =======================================================
    public void saveTrainersState() {
        java.util.List<String> updatedLines = new java.util.ArrayList<>();
        java.io.File file = new java.io.File("src/main/resources/guide/trainers.csv");

        if (!file.exists()) {
            System.out.println("❌ LỖI: Không tìm thấy file trainers.csv để lưu!");
            return;
        }

        try {
            java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(file));
            String line;
            String header = br.readLine();
            updatedLines.add(header); // Giữ lại dòng tiêu đề

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] data = line.split(",", -1);

                if (data.length >= 6) {
                    String id = data[0].trim();
                    Trainer t = trainers.get(id);

                    if (t != null) {
                        // [ĐÃ SỬA] Ghi đè lại dòng này với 4 thông số tầm nhìn
                        String newLine = String.format("%s,%s,%s,%d,%s,%b,%d,%d,%d,%d",
                                id, t.trainerClass, t.name, t.baseMoneyReward, t.defeatDialogId, t.isDefeated,
                                t.sightUp, t.sightDown, t.sightLeft, t.sightRight);
                        updatedLines.add(newLine);
                    } else {
                        updatedLines.add(line);
                    }
                } else {
                    updatedLines.add(line);
                }
            }
            br.close();

            java.io.BufferedWriter bw = new java.io.BufferedWriter(new java.io.FileWriter(file));
            for (String outLine : updatedLines) {
                bw.write(outLine);
                bw.newLine();
            }
            bw.close();
            System.out.println(">>> Đã lưu trạng thái Thắng/Thua vào trainers.csv thành công!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =======================================================
    // 1. Reset một Trainer cụ thể (Dùng khi sếp gọi điện rủ tái đấu)
    // =======================================================
    public void resetTrainerForRematch(String trainerId) {
        if (trainers.containsKey(trainerId)) {
            Trainer t = trainers.get(trainerId);
            t.isDefeated = false;
            System.out.println(">>> " + t.name + " đã sẵn sàng tái đấu!");
        }
    }

    // =======================================================
    // 2. Reset TOÀN BỘ Trainer trong một Map (Dùng khi sếp làm giải đấu)
    // =======================================================
    public void resetAllTrainers() {
        for (Trainer t : trainers.values()) {
            t.isDefeated = false;
        }
        System.out.println(">>> Toàn bộ NPC đã bị tẩy não, sẵn sàng ăn đập lần 2!");
    }
}