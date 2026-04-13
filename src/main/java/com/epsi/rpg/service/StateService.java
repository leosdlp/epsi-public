package com.epsi.rpg.service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class StateService {

    private static final String WORLD_BOSS_QUERY = "SELECT * FROM world_boss WHERE id = 1";
    private static final String LEVEL = "level";

    private final JdbcTemplate db;
    private final GameLogService logService;

    public StateService(JdbcTemplate db, GameLogService logService) {
        this.db = db;
        this.logService = logService;
    }

    public Map<String, Object> getState(String playerId) {
        Map<String, Object> player = db.queryForMap("SELECT * FROM players WHERE id = ?", playerId);

        int xp = ((Number) player.get("xp")).intValue();
        int level = ((Number) player.get(LEVEL)).intValue();
        int nextLevelXp = computeNextLevelXp(level);

        if (xp >= nextLevelXp) {
            levelUpPlayer(playerId, nextLevelXp, level + 1);
            return getState(playerId);
        }

        String mode = (String) player.get("mode");
        Map<String, Object> enemy = loadEnemy(playerId, mode);

        Map<String, Object> response = new HashMap<>();
        response.put("player", buildPlayerData(player, mode, nextLevelXp));
        response.put("enemy", buildEnemyData(enemy));
        return response;
    }

    private int computeNextLevelXp(int level) {
        return (int) Math.round(100 * Math.pow(1.4d, level - 1d));
    }

    private void levelUpPlayer(String playerId, int nextLevelXp, int nextLevel) {
        db.update(
                "UPDATE players SET level = level + 1, xp = xp - ?, hp = max_hp + 30, max_hp = max_hp + 30 WHERE id = ?",
                nextLevelXp,
                playerId);
        logService.saveLog("Montée de niveau ! Niveau " + nextLevel);
    }

    private Map<String, Object> loadEnemy(String playerId, String mode) {
        try {
            if ("COOP".equals(mode)) {
                return db.queryForMap(WORLD_BOSS_QUERY);
            }
            return db.queryForMap("SELECT * FROM solo_enemies WHERE player_id = ?", playerId);
        } catch (RuntimeException exception) {
            return db.queryForMap(WORLD_BOSS_QUERY);
        }
    }

    private Map<String, Object> buildPlayerData(Map<String, Object> player, String mode, int nextLevelXp) {
        Map<String, Object> playerData = new HashMap<>();
        playerData.put("name", player.get("name"));
        playerData.put("hp", player.get("hp"));
        playerData.put("maxHp", player.get("max_hp"));
        playerData.put(LEVEL, player.get(LEVEL));
        playerData.put("xp", player.get("xp"));
        playerData.put("class", player.get("class"));
        playerData.put("nextLevelXp", nextLevelXp);
        playerData.put("autoAttackLevel", player.get("auto_lvl"));
        playerData.put("mode", mode);
        playerData.put("inventory", parseInventory((String) player.get("inv")));
        return playerData;
    }

    private List<String> parseInventory(String rawInventory) {
        return Arrays.stream(rawInventory.split(","))
                .filter(item -> !item.trim().isEmpty())
                .collect(Collectors.toList());
    }

    private Map<String, Object> buildEnemyData(Map<String, Object> enemy) {
        Map<String, Object> enemyData = new HashMap<>();
        enemyData.put("name", enemy.get("name"));
        enemyData.put("hp", enemy.get("hp"));
        enemyData.put("maxHp", enemy.get("max_hp"));
        enemyData.put("sprite", enemy.get("sprite"));
        enemyData.put(LEVEL, enemy.get(LEVEL));
        return enemyData;
    }
}
