package World;

import Pokemon.*;
import Pokemon.Move;
import Pokemon.Pokemon;
import Pokemon.PokemonBase;
import Pokemon.PokemonType;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;

public class EncounterManager {

    private final Map<Integer, List<SpawnData>> areaSpawns = new HashMap<>();
    private final PokemonPokedex pokedex;
    private final Random random = new Random();

    public EncounterManager(PokemonPokedex pokedex) {
        this.pokedex = pokedex;
        loadEncounters();
    }

    // Hàm tiện ích: Nếu chuỗi rỗng thì lấy giá trị mặc định
    private int parseIntOrDefault(String str, int defaultVal) {
        if (str == null || str.trim().isEmpty()) return defaultVal;
        try {
            return Integer.parseInt(str.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return defaultVal;
        }
    }

    private void loadEncounters() {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(
                    Objects.requireNonNull(getClass().getResourceAsStream("/guide/encounters.csv"))));
            String line;
            br.readLine(); // Bỏ qua Header

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // [QUAN TRỌNG] limit -1 để giữ lại các cột rỗng (,,,)
                String[] parts = line.split(",", -1);

                if (parts.length >= 5) {
                    try {
                        int areaId = parseIntOrDefault(parts[0], 1);
                        int pokeId = parseIntOrDefault(parts[1], 18);
                        int minLv = parseIntOrDefault(parts[2], 2);
                        int maxLv = parseIntOrDefault(parts[3], 5);
                        int rate = parseIntOrDefault(parts[4], 50);

                        // Nếu để trống (,) thì lấy giá trị mặc định
                        int mRate = (parts.length > 5) ? parseIntOrDefault(parts[5], 50) : 50;
                        int fRate = (parts.length > 6) ? parseIntOrDefault(parts[6], 50) : 50;
                        int catchRate = (parts.length > 7) ? parseIntOrDefault(parts[7], 150) : 150;
                        int runAwayRate = (parts.length > 8) ? parseIntOrDefault(parts[8], 10) : 10;
                        int expGain = (parts.length > 9) ? parseIntOrDefault(parts[9], 45) : 45;

                        // [CẬP NHẬT] Đọc Method từ cột số 11 (index 10). Mặc định là GRASS nếu không ghi gì
                        EncounterMethod method = EncounterMethod.GRASS;
                        if (parts.length > 10 && !parts[10].trim().isEmpty()) {
                            try {
                                method = EncounterMethod.valueOf(parts[10].trim().toUpperCase());
                            } catch (IllegalArgumentException e) {
                                System.out.println("Cảnh báo: Không nhận diện được Method '" + parts[10] + "' ở dòng: " + line + ". Dùng mặc định là GRASS.");
                            }
                        }

                        areaSpawns.putIfAbsent(areaId, new ArrayList<>());
                        areaSpawns.get(areaId).add(new SpawnData(pokeId, minLv, maxLv, rate, mRate, fRate, catchRate, runAwayRate, expGain, method));

                    } catch (Exception ex) {
                        System.out.println("Lỗi Parse dòng: " + line);
                    }
                }
            }
            br.close();
            System.out.println("Load encounters thành công!");
        } catch (Exception e) {
            System.out.println("Lỗi load encounters.csv: " + e.getMessage());
        }
    }

    // [CẬP NHẬT] Yêu cầu truyền thêm EncounterMethod
    public Pokemon getRandomEncounter(int areaId, EncounterMethod currentMethod) {
        List<SpawnData> allSpawns = areaSpawns.get(areaId);
        if (allSpawns == null || allSpawns.isEmpty()) return null;

        // Lọc danh sách theo Method
        List<SpawnData> validSpawns = new ArrayList<>();
        int totalWeight = 0;

        for (SpawnData spawn : allSpawns) {
            if (spawn.method == currentMethod) {
                validSpawns.add(spawn);
                totalWeight += spawn.spawnRate;
            }
        }

        if (validSpawns.isEmpty() || totalWeight <= 0) return null;

        int roll = random.nextInt(totalWeight);
        int cursor = 0;
        SpawnData selectedSpawn = null;
        for (SpawnData spawn : validSpawns) {
            cursor += spawn.spawnRate;
            if (roll < cursor) {
                selectedSpawn = spawn;
                break;
            }
        }
        if (selectedSpawn == null) return null;

        PokemonBase base = pokedex.getBase(selectedSpawn.pokemonId);
        if (base == null) return null;

        int level = selectedSpawn.minLevel;
        if (selectedSpawn.maxLevel > selectedSpawn.minLevel) {
            level += random.nextInt((selectedSpawn.maxLevel - selectedSpawn.minLevel) + 1);
        }

        // Tính Giới tính
        int gender = 2; // Mặc định không giới tính
        int totalGender = selectedSpawn.mRate + selectedSpawn.fRate;
        if (totalGender > 0) {
            int gRoll = random.nextInt(totalGender);
            if (gRoll < selectedSpawn.mRate) gender = 0; // Đực
            else gender = 1; // Cái
        }

        boolean isShiny = (random.nextInt(100) == 0); // Tỷ lệ 1% ra Shiny

        Pokemon wildPokemon = new Pokemon(base, level, gender, isShiny, false);

        // =========================================================
        // [THÊM MỚI] GÁN ABILITY (ĐẶC TÍNH) KÈM TỈ LỆ RA HA
        // =========================================================
        int chosenAbilityId = base.ability1Id; // Mặc định lấy Ability 1

        // Tỉ lệ 5% rơi ra Hidden Ability (HA)
        if (base.hiddenAbilityId != -1 && random.nextInt(100) < 5) {
            chosenAbilityId = base.hiddenAbilityId;
        }
        // Nếu trượt HA, xem loài này có Ability 2 không -> Xoay 50/50
        else if (base.ability2Id != -1) {
            if (random.nextBoolean()) {
                chosenAbilityId = base.ability2Id;
            }
        }

        // Gán object Ability cho Pokemon hoang dã
        wildPokemon.ability = AbilityManager.getAbilityById(chosenAbilityId);
        // =========================================================

        // Gán chỉ số phụ
        wildPokemon.catchRate = selectedSpawn.catchRate;
        wildPokemon.runAwayRate = selectedSpawn.runAwayRate;
        wildPokemon.expGain = selectedSpawn.expGain;

        // GÁN CHIÊU THỨC TỰ ĐỘNG DỰA THEO LEVEL VÀ LEARNSET
        if (base.learnset != null && !base.learnset.isEmpty()) {
            List<Integer> learnedMoves = new ArrayList<>();

            for (int lvl = 1; lvl <= level; lvl++) {
                if (base.learnset.containsKey(lvl)) {
                    learnedMoves.addAll(base.learnset.get(lvl));
                }
            }

            int startIndex = Math.max(0, learnedMoves.size() - 4);
            int slot = 0;

            for (int i = startIndex; i < learnedMoves.size(); i++) {
                int moveId = learnedMoves.get(i);
                Move move = MoveRegistry.getMove(moveId);
                if (move != null) {
                    wildPokemon.setMove(slot, move);
                    wildPokemon.currentPP[slot] = move.maxPP;
                    slot++;
                }
            }
        } else {
            Move fallbackMove = MoveRegistry.getMove(33);
            if (fallbackMove != null) {
                wildPokemon.setMove(0, fallbackMove);
                wildPokemon.currentPP[0] = fallbackMove.maxPP;
            }
        }

        return wildPokemon;
    }

    public List<Integer> getAllPossiblePokemonIdsInArea(int areaId) {
        List<SpawnData> allSpawns = areaSpawns.get(areaId);
        List<Integer> possiblePokemonIds = new ArrayList<>();

        // [QUAN TRỌNG] Kiểm tra null để tránh crash khi đi vào Thành phố (không có quái)
        if (allSpawns != null) {
            for (SpawnData spawn : allSpawns) {
                // Chỉ thêm vào danh sách nếu ID này chưa có (tránh nạp trùng 1 con)
                if (!possiblePokemonIds.contains(spawn.pokemonId)) {
                    possiblePokemonIds.add(spawn.pokemonId);
                }
            }
        }
        return possiblePokemonIds;
    }

    /**
     * Lấy tỉ lệ xuất hiện của một Pokemon cụ thể tại một khu vực.
     * Mặc định ưu tiên tìm trong phương thức đi bộ (GRASS) vì Radar thường quét quái cỏ.
     */
    public int getSpawnRate(int areaId, int idPkm) {
        List<SpawnData> allSpawns = areaSpawns.get(areaId);

        if (allSpawns != null) {
            for (SpawnData spawn : allSpawns) {
                // Tìm đúng ID Pokemon
                if (spawn.pokemonId == idPkm) {
                    // Trả về spawnRate từ file CSV (Ví dụ: 20, 50...)
                    return spawn.spawnRate;
                }
            }
        }
        return 0; // Không tìm thấy thì tỉ lệ là 0%
    }
}