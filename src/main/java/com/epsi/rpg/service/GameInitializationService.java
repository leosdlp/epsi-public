package com.epsi.rpg.service;

import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class GameInitializationService {

    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);

    private static final String CREATE_PLAYERS_TABLE = "CREATE TABLE IF NOT EXISTS players ("
            + "id VARCHAR(255) PRIMARY KEY, "
            + "name VARCHAR(100), "
            + "class VARCHAR(50), "
            + "hp INT, "
            + "max_hp INT, "
            + "level INT, "
            + "xp INT, "
            + "auto_lvl INT, "
            + "mode VARCHAR(50), "
            + "inv VARCHAR(500))";

    private static final String CREATE_WORLD_BOSS_TABLE = "CREATE TABLE IF NOT EXISTS world_boss ("
            + "id INT PRIMARY KEY, "
            + "name VARCHAR(255), "
            + "hp INT, "
            + "max_hp INT, "
            + "level INT, "
            + "sprite VARCHAR(10))";

    private static final String CREATE_SOLO_ENEMIES_TABLE = "CREATE TABLE IF NOT EXISTS solo_enemies ("
            + "player_id VARCHAR(255) PRIMARY KEY, "
            + "name VARCHAR(255), "
            + "hp INT, "
            + "max_hp INT, "
            + "level INT, "
            + "sprite VARCHAR(10))";

    private static final String CREATE_LOGS_TABLE = "CREATE TABLE IF NOT EXISTS game_logs ("
            + "id INT AUTO_INCREMENT PRIMARY KEY, "
            + "msg VARCHAR(500), "
            + "ts TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

    private static final String CREATE_DEFAULT_PLAYER =
            "INSERT INTO players (id, name, class, hp, max_hp, level, xp, auto_lvl, mode, inv) "
                    + "VALUES (?, 'Invité', 'Guerrier', 100, 100, 1, 0, 0, 'SOLO', '🧪,🛡️')";

    private static final String CREATE_DEFAULT_SOLO_ENEMY =
            "INSERT INTO solo_enemies (player_id, name, hp, max_hp, level, sprite) VALUES (?, 'Bug Racine', 80, 80, 1, '👾')";

    private final JdbcTemplate db;
    private final GameLogService logService;

    public GameInitializationService(JdbcTemplate db, GameLogService logService) {
        this.db = db;
        this.logService = logService;
    }

    public void ensureReady() {
        if (INITIALIZED.get()) {
            return;
        }

        synchronized (INITIALIZED) {
            if (INITIALIZED.get()) {
                return;
            }

            db.execute(CREATE_PLAYERS_TABLE);
            db.execute(CREATE_WORLD_BOSS_TABLE);
            db.execute("MERGE INTO world_boss KEY(id) VALUES (1, 'LE MONOLITHE EPSI', 2000, 2000, 10, '👹')");
            db.execute(CREATE_SOLO_ENEMIES_TABLE);
            db.execute(CREATE_LOGS_TABLE);

            INITIALIZED.set(true);
            logService.saveLog("Système RPG initialisé (XP Exponentielle activée).");
        }
    }

    public void ensurePlayerExists(String playerId) {
        if (!db.queryForList("SELECT id FROM players WHERE id = ?", playerId).isEmpty()) {
            return;
        }

        db.update(CREATE_DEFAULT_PLAYER, playerId);
        db.update(CREATE_DEFAULT_SOLO_ENEMY, playerId);
    }

    public void reset() {
        INITIALIZED.set(false);
        db.execute("DROP TABLE IF EXISTS players");
        db.execute("DROP TABLE IF EXISTS world_boss");
        db.execute("DROP TABLE IF EXISTS solo_enemies");
        db.execute("DROP TABLE IF EXISTS game_logs");
        ensureReady();
    }
}
