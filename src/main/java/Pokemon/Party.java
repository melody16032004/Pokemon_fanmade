package Pokemon;

import main.GamePanel;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Party {
    GamePanel gp;

    // Đổi tên mảng thành 'members' để tránh trùng lặp gọi gp.player.party.party
    public Pokemon[] members = new Pokemon[6];
    public List<Pokemon> pcBox = new ArrayList<>();
    public boolean[] pokedexCaught = new boolean[1000];
    public boolean[] pokedexSeen = new boolean[1000];

    public Party(GamePanel gp) {
        this.gp = gp;
        loadParty();
    }

    public void addPokemon(Pokemon p) {
        for (int i = 0; i < 4; i++) {
            if (p.moves[i] != null) p.currentPP[i] = p.moves[i].maxPP;
        }

        boolean addedToParty = false;
        for (int i = 0; i < members.length; i++) {
            if (members[i] == null) {
                members[i] = p;
                addedToParty = true;
                System.out.println("Đã thêm " + p.base.name + " vào Đội hình!");
                break;
            }
        }
        // =======================================================
        // [NÂNG CẤP] NẾU ĐỘI HÌNH ĐẦY -> TỰ ĐỘNG HỒI MÁU TRƯỚC KHI VÀO PC
        // =======================================================
        if (!addedToParty) {
            // 1. Hồi đầy HP
            p.currentHp = p.maxHp;

            // 2. Hồi đầy PP cho toàn bộ chiêu thức
            for (int i = 0; i < 4; i++) {
                if (p.moves[i] != null) {
                    p.currentPP[i] = p.moves[i].maxPP;
                }
            }

            // 3. Xóa toàn bộ trạng thái xấu (Bỏng, Độc, Tê liệt...)
            p.status = StatusCondition.NONE;

            // 4. Reset luôn mấy cái chỉ số ẩn trong trận (như Lú lẫn, Hút máu) cho chắc ăn
            p.resetVolatileStatuses();

            // Gửi vào PC
            pcBox.add(p);
            System.out.println("Đội hình đầy! Đã hồi máu hoàn toàn và gửi " + p.base.name + " vào PC Box.");
        }
    }

    // =======================================================
    // HÀM HỒI MÁU TOÀN BỘ ĐỘI HÌNH
    // =======================================================
    public void healAll() {
        for (int i = 0; i < members.length; i++) {
            if (members[i] != null) {
                // 1. Hồi đầy HP
                members[i].currentHp = members[i].maxHp;

                // 2. [THÊM MỚI] Xóa bỏ mọi trạng thái xấu (Độc, Tê liệt, Bỏng...)
                members[i].status = StatusCondition.NONE;

                // 3. [THÊM MỚI] Reset các chỉ số tạm thời (Lú lẫn, Leech Seed...)
                members[i].resetVolatileStatuses();

                // 4. Hồi đầy PP cho các chiêu thức
                for (int j = 0; j < 4; j++) {
                    if (members[i].moves[j] != null) {
                        members[i].currentPP[j] = members[i].moves[j].maxPP;
                    }
                }
            }
        }
        saveParty(); // Tự động Save lại sau khi hồi máu!
        System.out.println(">>> Đã hồi máu và PP toàn bộ Pokemon thành công!");
    }

    public Pokemon getFirstAlivePokemon() {
        for (int i = 0; i < members.length; i++) {
            if (members[i] != null && members[i].currentHp > 0) {
                return members[i];
            }
        }
        return null;
    }

    public boolean isPartyWipedOut() {
        return getFirstAlivePokemon() == null;
    }

    public void loadParty() {
        try {
            File file = new File("saves/party_save.csv");
            if (file.exists()) {
                BufferedReader br = new BufferedReader(new FileReader(file));
                String line;
                int index = 0;

                br.readLine(); // Bỏ qua Header

                // ===============================================
                // [ĐÃ SỬA] ĐỌC CẢ DÒNG CAUGHT VÀ DÒNG SEEN
                // ===============================================
                line = br.readLine();
                if (line != null && line.startsWith("CAUGHT")) {
                    String[] caughtIds = line.split(",");
                    for (int i = 1; i < caughtIds.length; i++) {
                        if (!caughtIds[i].isEmpty()) {
                            int id = Integer.parseInt(caughtIds[i]);
                            if (id >= 0 && id < pokedexCaught.length) pokedexCaught[id] = true;
                        }
                    }
                }

                line = br.readLine(); // Đọc thêm dòng SEEN
                if (line != null && line.startsWith("SEEN")) {
                    String[] seenIds = line.split(",");
                    for (int i = 1; i < seenIds.length; i++) {
                        if (!seenIds[i].isEmpty()) {
                            int id = Integer.parseInt(seenIds[i]);
                            if (id >= 0 && id < pokedexSeen.length) pokedexSeen[id] = true;
                        }
                    }
                }

                pcBox.clear();
                while ((line = br.readLine()) != null) {
                    String[] data = line.split(",", -1);

                    if (data.length < 20) continue;

                    int baseId = Integer.parseInt(data[0]); int level = Integer.parseInt(data[1]);
                    int currentHp = Integer.parseInt(data[2]); int currentExp = Integer.parseInt(data[3]);
                    int gender = Integer.parseInt(data[4]); boolean isShiny = Boolean.parseBoolean(data[5]);

                    int ivHp = Integer.parseInt(data[6]); int ivAtk = Integer.parseInt(data[7]); int ivDef = Integer.parseInt(data[8]);
                    int ivSpA = Integer.parseInt(data[9]); int ivSpD = Integer.parseInt(data[10]); int ivSpd = Integer.parseInt(data[11]);

                    int evHp = Integer.parseInt(data[12]); int evAtk = Integer.parseInt(data[13]); int evDef = Integer.parseInt(data[14]);
                    int evSpA = Integer.parseInt(data[15]); int evSpD = Integer.parseInt(data[16]); int evSpd = Integer.parseInt(data[17]);

                    int abilityId = Integer.parseInt(data[18]);
                    int abilitySlot = Integer.parseInt(data[19]);

                    Nature savedNature = Nature.valueOf(data[20]);

                    // =======================================================
                    // [THÊM MỚI] THUẬT TOÁN ĐỌC STATUS (CÓ TƯƠNG THÍCH NGƯỢC VỚI SAVE CŨ)
                    // =======================================================
                    StatusCondition savedStatus = StatusCondition.NONE;
                    int savedStatusTurns = 0;
                    int moveStartIndex = 21; // Vị trí cột Move của Save cũ

                    try {
                        // Cố gắng đọc cột 21 xem có phải là chữ (Tên Status) không
                        savedStatus = StatusCondition.valueOf(data[21]);
                        savedStatusTurns = Integer.parseInt(data[22]);

                        // Nếu đọc thành công -> Đây là file Save mới -> Dịch cột Move sang ô 23
                        moveStartIndex = 23;
                    } catch (Exception e) {
                        // Nếu bị lỗi (tức là cột 21 là một con số ID của chiêu thức ở Save cũ)
                        // Bỏ qua lỗi này và giữ nguyên mọi thứ, mặc định là khỏe mạnh (NONE).
                    }

                    PokemonBase base = gp.pokedex.getBase(baseId);
                    if (base != null) {
                        Pokemon pkm = new Pokemon(base, level, currentHp, currentExp, gender, isShiny,
                                ivHp, ivAtk, ivDef, ivSpA, ivSpD, ivSpd, evHp, evAtk, evDef, evSpA, evSpD, evSpd,
                                savedNature.getDisplayName());

                        pkm.ability = AbilityManager.getAbilityById(abilityId);
                        pkm.abilitySlot = abilitySlot;

                        // =======================================================
                        // [THÊM MỚI] GẮN BỆNH VÀO NGƯỜI POKEMON VỪA LOAD LÊN
                        // =======================================================
                        pkm.status = savedStatus;
                        if (savedStatus == StatusCondition.SLEEP) pkm.sleepTurns = savedStatusTurns;
                        if (savedStatus == StatusCondition.BADLY_POISONED) pkm.toxicTurns = savedStatusTurns;

                        for (int i = 0; i < 4; i++) {
                            if (moveStartIndex + (i * 2) < data.length) {
                                String moveStr = data[moveStartIndex + (i * 2)];
                                String ppStr = data[moveStartIndex + 1 + (i * 2)];

                                if (!moveStr.equals("-") && !moveStr.equals("-1") && !moveStr.isEmpty()) {
                                    try {
                                        int moveId = Integer.parseInt(moveStr);
                                        Move m = MoveRegistry.getMove(moveId);
                                        if (m != null) {
                                            pkm.setMove(i, m);
                                            pkm.currentPP[i] = Integer.parseInt(ppStr);
                                        }
                                    } catch (NumberFormatException e) {
                                        System.out.println("Lỗi nạp Move.");
                                    }
                                }
                            }
                        }

                        if (index < 6) { members[index] = pkm; }
                        else { pcBox.add(pkm); }
                        index++;
                    }
                }
                br.close();
            }
            else {
                giveStarterPokemon();
            }
        } catch (Exception e) {
            e.printStackTrace();
            giveStarterPokemon();
        }
    }

    public void saveParty() {
        try {
            File saveFolder = new File("saves"); if (!saveFolder.exists()) saveFolder.mkdirs();
            BufferedWriter bw = new BufferedWriter(new FileWriter("saves/party_save.csv"));

            bw.write("BaseID,Level,CurrentHP,CurrentExp,Gender,IsShiny,ivHP,ivAtk,ivDef,ivSpA,ivSpD,ivSpd,evHP,evAtk,evDef,evSpA,evSpD,evSpd,AbilityID,AbilitySlot,Nature,Status,StatusTurns,M1_ID,PP1,M2_ID,PP2,M3_ID,PP3,M4_ID,PP4\n");

            // Ghi dòng CAUGHT
            StringBuilder caughtStr = new StringBuilder("CAUGHT");
            for(int i = 0; i < pokedexCaught.length; i++) {
                if (pokedexCaught[i]) caughtStr.append(",").append(i);
            }
            bw.write(caughtStr.toString() + "\n");

            // ===============================================
            // [THÊM MỚI] GHI DÒNG SEEN NGAY BÊN DƯỚI CAUGHT
            // ===============================================
            StringBuilder seenStr = new StringBuilder("SEEN");
            for(int i = 0; i < pokedexSeen.length; i++) {
                if (pokedexSeen[i]) seenStr.append(",").append(i);
            }
            bw.write(seenStr.toString() + "\n");

            for (Pokemon member : members) {
                if (member != null) writePokemonLine(bw, member);
            }
            for (Pokemon p : pcBox) {
                if (p != null) writePokemonLine(bw, p);
            }
            bw.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void writePokemonLine(BufferedWriter bw, Pokemon p) throws IOException {
        int abilityIdToSave = (p.ability != null) ? p.ability.id : p.base.ability1Id;
        int abilitySlotToSave = Math.max(1, p.abilitySlot);

        // =======================================================
        // [THÊM MỚI] XUẤT DỮ LIỆU STATUS ĐỂ LƯU VÀO Ổ CỨNG
        // =======================================================
        String statusName = (p.status != null) ? p.status.name() : "NONE";
        int statusTurns = 0;

        // Lưu lại số đếm để lỡ nó ngủ được 2 hiệp rồi thì lần sau rút ra chỉ cần ngủ 1 hiệp nữa là tỉnh
        if (p.status == StatusCondition.SLEEP) statusTurns = p.sleepTurns;
        else if (p.status == StatusCondition.BADLY_POISONED) statusTurns = p.toxicTurns;

        // Bơm statusName và statusTurns vào chuỗi
        String line = p.base.id + "," + p.level + "," + p.currentHp + "," + p.currentExp + "," + p.gender + "," + p.isShiny + "," +
                p.ivHP + "," + p.ivAtk + "," + p.ivDef + "," + p.ivSpAtk + "," + p.ivSpDef + "," + p.ivSpd + "," +
                p.evHP + "," + p.evAtk + "," + p.evDef + "," + p.evSpAtk + "," + p.evSpDef + "," + p.evSpd + "," +
                abilityIdToSave + "," + abilitySlotToSave + "," + p.nature.name() + "," + statusName + "," + statusTurns;

        for (int j = 0; j < 4; j++) {
            if (p.moves[j] != null) {
                line += "," + p.moves[j].id + "," + p.currentPP[j];
            } else {
                line += ",-1,0";
            }
        }
        bw.write(line + "\n");
    }

    private void giveStarterPokemon() {
        // ID của 3 Pokemon: 1 (Bulbasaur), 4 (Charmander), 7 (Squirtle)
        int[] starterIds = {1, 4, 7};

        // ID Chiêu thức 1 cho từng con: 33 (Tackle), 10 (Scratch), 33 (Tackle)
        int[] move1Ids = {33, 10, 33};

        // ID Chiêu thức 2 cho từng con: 45 (Growl), 45 (Growl), 39 (Tail Whip)
        int[] move2Ids = {45, 45, 39};

        java.util.Random random = new java.util.Random();

        // Dùng vòng lặp tạo 3 con nhét vào Slot 0, 1, 2 của Party
        for (int i = 0; i < 3; i++) {
            int pkmId = starterIds[i];
            PokemonBase baseData = gp.pokedex.getBase(pkmId);

            if (baseData != null) {
                // Random lại toàn bộ chỉ số riêng biệt cho từng con
                int gender = (random.nextInt(8) == 0) ? 1 : 0; // 87.5% Đực, 12.5% Cái
                boolean isShiny = (random.nextInt(8192) == 0);

                int ivHp = random.nextInt(32);
                int ivAtk = random.nextInt(32);
                int ivDef = random.nextInt(32);
                int ivSpA = random.nextInt(32);
                int ivSpD = random.nextInt(32);
                int ivSpd = random.nextInt(32);

                // ==========================================
                // GÁN ABILITY VÀ ĐÁNH DẤU SLOT
                // ==========================================
                int chosenAbilityId = baseData.ability1Id;
                int chosenSlot = 1; // Mặc định là Slot 1

                if (baseData.hiddenAbilityId != -1 && random.nextInt(100) < 5) {
                    chosenAbilityId = baseData.hiddenAbilityId;
                    chosenSlot = 3; // Slot 3 = Hidden Ability
                }
                else if (baseData.ability2Id != -1) {
                    if (random.nextBoolean()) {
                        chosenAbilityId = baseData.ability2Id;
                        chosenSlot = 2; // Slot 2 = Ability Thường 2
                    }
                }

                Ability chosenAbility = AbilityManager.getAbilityById(chosenAbilityId);

                // ==========================================
                // TẠO POKEMON VÀ NHÉT VÀO PARTY
                // ==========================================
                members[i] = new Pokemon(baseData, 5, 0, 0, gender, isShiny,
                        ivHp, ivAtk, ivDef, ivSpA, ivSpD, ivSpd,
                        0, 0, 0, 0, 0, 0, Nature.getRandomNature().getDisplayName());

                members[i].currentHp = members[i].maxHp;
                members[i].ability = chosenAbility;
                members[i].abilitySlot = chosenSlot;

                // ==========================================
                // HỌC CHIÊU THỨC
                // ==========================================
                Move move1 = MoveRegistry.getMove(move1Ids[i]);
                Move move2 = MoveRegistry.getMove(move2Ids[i]);

                if (move1 != null) {
                    members[i].setMove(0, move1);
                    members[i].currentPP[0] = move1.maxPP;
                }
                if (move2 != null) {
                    members[i].setMove(1, move2);
                    members[i].currentPP[1] = move2.maxPP;
                }

                // ==========================================
                // LƯU POKEDEX
                // ==========================================
                pokedexCaught[pkmId] = true;
                pokedexSeen[pkmId] = true;

                System.out.println("Đã tặng Pokemon: " + baseData.name +
                        " | Shiny: " + isShiny +
                        " | Giới tính: " + (gender == 0 ? "Đực" : "Cái") +
                        " | Ability: " + chosenAbility.name + " (Slot " + chosenSlot + ")");
            }
        }

        System.out.println("====== ĐÃ NHẬN ĐỦ BỘ 3 STARTER KANTO! ======");
    }
}