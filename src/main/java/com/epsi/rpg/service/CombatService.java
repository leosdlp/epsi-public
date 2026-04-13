package com.epsi.rpg.service;

import java.util.Map;
import java.util.Random;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class CombatService {

    private static final String WORLD_BOSS_QUERY = "SELECT * FROM world_boss WHERE id = 1";
    private static final String LEVEL = "level";

    private final JdbcTemplate db;
    private final StateService stateService;
    private final GameLogService logService;
    private final Random random;

    public CombatService(JdbcTemplate db, StateService stateService, GameLogService logService) {
        this.db = db;
        this.stateService = stateService;
        this.logService = logService;
        this.random = new Random();
    }

    public Map<String, Object> attack(Map<String, String> body) {
        String playerId = body.get("playerId");
        String mode = body.get("mode");
        String targetId = body.get("targetId");
        int damage = 10 + random.nextInt(15);
        return processCombat(playerId, mode, targetId, damage, true);
    }

    public Map<String, Object> autoTick(Map<String, String> body) {
        String playerId = body.get("playerId");
        Map<String, Object> player = db.queryForMap("SELECT auto_lvl, mode FROM players WHERE id = ?", playerId);
        int autoLevel = ((Number) player.get("auto_lvl")).intValue();

        if (autoLevel <= 0) {
            return stateService.getState(playerId);
        }

        return processCombat(playerId, (String) player.get("mode"), null, autoLevel * 5, false);
    }

    private Map<String, Object> processCombat(String playerId, String mode, String targetId, int damage, boolean riposte) {
        Map<String, Object> player = db.queryForMap("SELECT name, hp FROM players WHERE id = ?", playerId);

        if (((Number) player.get("hp")).intValue() <= 0) {
            return stateService.getState(playerId);
        }

        if ("PVP".equals(mode) && targetId != null) {
            handlePvpCombat((String) player.get("name"), targetId, damage);
            return stateService.getState(playerId);
        }

        if ("COOP".equals(mode)) {
            handleCoopCombat(playerId, damage, riposte);
            return stateService.getState(playerId);
        }

        handleSoloCombat(playerId, damage, riposte);
        return stateService.getState(playerId);
    }

    private void handlePvpCombat(String playerName, String targetId, int damage) {
        db.update("UPDATE players SET hp = hp - ? WHERE id = ?", damage, targetId);
        logService.saveLog("[PVP] " + playerName + " attaque Player_" + targetId.substring(0, Math.min(4, targetId.length())));
    }

    private void handleCoopCombat(String playerId, int damage, boolean riposte) {
        Map<String, Object> boss = db.queryForMap(WORLD_BOSS_QUERY);
        int remainingHp = ((Number) boss.get("hp")).intValue() - damage;

        if (remainingHp <= 0) {
            int nextLevel = ((Number) boss.get(LEVEL)).intValue() + 1;
            int nextHp = (int) Math.round(((Number) boss.get("max_hp")).intValue() * 1.25d);
            db.update("UPDATE world_boss SET hp = ?, max_hp = ?, level = ? WHERE id = 1", nextHp, nextHp, nextLevel);
            db.update("UPDATE players SET xp = xp + (level * 20) WHERE id = ?", playerId);
            logService.saveLog("Boss mondial terrassé ! Difficulté augmentée.");
            return;
        }

        db.update("UPDATE world_boss SET hp = ? WHERE id = 1", remainingHp);
        if (riposte) {
            db.update("UPDATE players SET hp = hp - 12 WHERE id = ?", playerId);
        }
    }

    private void handleSoloCombat(String playerId, int damage, boolean riposte) {
        Map<String, Object> enemy = db.queryForMap("SELECT * FROM solo_enemies WHERE player_id = ?", playerId);
        int remainingHp = ((Number) enemy.get("hp")).intValue() - damage;

        if (remainingHp <= 0) {
            int nextLevel = ((Number) enemy.get(LEVEL)).intValue() + 1;
            db.update("UPDATE players SET xp = xp + (30 + level * 5) WHERE id = ?", playerId);
            spawnSoloEnemy(playerId, nextLevel);
            return;
        }

        db.update("UPDATE solo_enemies SET hp = ? WHERE player_id = ?", remainingHp, playerId);
        if (riposte) {
            int counterDamage = 5 + (((Number) enemy.get(LEVEL)).intValue() / 2);
            db.update("UPDATE players SET hp = hp - ? WHERE id = ?", counterDamage, playerId);
        }
    }

    private void spawnSoloEnemy(String playerId, int level) {
        String enemyName = (level % 10 == 0) ? "INSTANCE BOSS #" + (level / 10) : "Processus Malveillant";
        String sprite = (level % 10 == 0) ? "👹" : "👾";
        int hp = (int) Math.round(60 * Math.pow(1.15d, level));

        db.update(
                "UPDATE solo_enemies SET name = ?, hp = ?, max_hp = ?, level = ?, sprite = ? WHERE player_id = ?",
                enemyName,
                hp,
                hp,
                level,
                sprite,
                playerId);
    }
}
