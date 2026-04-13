package com.epsi.rpg.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class PlayerService {

    private static final String PLAYER_ID = "playerId";

    private final JdbcTemplate db;
    private final GameLogService logService;
    private final StateService stateService;

    public PlayerService(JdbcTemplate db, GameLogService logService, StateService stateService) {
        this.db = db;
        this.logService = logService;
        this.stateService = stateService;
    }

    public List<Map<String, Object>> getAllPlayers() {
        return db.queryForList("SELECT id, name, class, level, hp, max_hp FROM players");
    }

    public Map<String, Object> setupHero(Map<String, String> body) {
        String playerId = body.get(PLAYER_ID);
        String name = body.get("name");
        String heroClass = body.get("class");
        String mode = body.get("mode");

        if (mode != null && !mode.isBlank()) {
            db.update("UPDATE players SET name = ?, class = ?, mode = ? WHERE id = ?", name, heroClass, mode, playerId);
        } else {
            db.update("UPDATE players SET name = ?, class = ? WHERE id = ?", name, heroClass, playerId);
        }

        logService.saveLog("Le héros " + name + " a commencé sa quête.");
        return stateService.getState(playerId);
    }

    public Map<String, Object> heal(Map<String, String> body) {
        String playerId = body.get(PLAYER_ID);
        db.update("UPDATE players SET hp = max_hp WHERE id = ?", playerId);
        logService.saveLog("Système restauré pour " + safePlayerPrefix(playerId));
        return stateService.getState(playerId);
    }

    public ResponseEntity<?> upgradeAuto(Map<String, String> body) {
        String playerId = body.get(PLAYER_ID);
        Map<String, Object> player = db.queryForMap("SELECT xp, auto_lvl FROM players WHERE id = ?", playerId);
        int currentXp = ((Number) player.get("xp")).intValue();
        int currentAutoLevel = ((Number) player.get("auto_lvl")).intValue();
        int cost = (int) Math.round(100 * Math.pow(1.3d, currentAutoLevel));

        if (currentXp < cost) {
            return ResponseEntity.badRequest().body("Pas assez d'XP");
        }

        db.update("UPDATE players SET xp = xp - ?, auto_lvl = auto_lvl + 1 WHERE id = ?", cost, playerId);
        logService.saveLog("Auto-attaque améliorée au niveau " + (currentAutoLevel + 1));
        return ResponseEntity.ok().build();
    }

    public Map<String, Object> useItem(Map<String, Object> body) {
        String playerId = (String) body.get(PLAYER_ID);
        int itemIndex = ((Number) body.get("itemIndex")).intValue();
        Map<String, Object> player = db.queryForMap("SELECT inv FROM players WHERE id = ?", playerId);
        List<String> inventory = new ArrayList<>(Arrays.asList(((String) player.get("inv")).split(",")));

        if (itemIndex >= 0 && itemIndex < inventory.size()) {
            String item = inventory.get(itemIndex);
            applyItemEffect(playerId, item);
            inventory.remove(itemIndex);
            db.update("UPDATE players SET inv = ? WHERE id = ?", String.join(",", inventory), playerId);
        }

        return stateService.getState(playerId);
    }

    private void applyItemEffect(String playerId, String item) {
        if (item.contains("🧪") || item.contains("POTION")) {
            db.update("UPDATE players SET hp = max_hp WHERE id = ?", playerId);
        }

        if (item.contains("🛡️") || item.contains("SHIELD")) {
            db.update("UPDATE players SET max_hp = max_hp + 50, hp = hp + 50 WHERE id = ?", playerId);
        }
    }

    private String safePlayerPrefix(String playerId) {
        return playerId.substring(0, Math.min(5, playerId.length()));
    }
}
