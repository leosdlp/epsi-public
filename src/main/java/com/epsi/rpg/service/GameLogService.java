package com.epsi.rpg.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class GameLogService {

    private final JdbcTemplate db;

    public GameLogService(JdbcTemplate db) {
        this.db = db;
    }

    public void saveLog(String message) {
        db.update("INSERT INTO game_logs (msg) VALUES (?)", message);
    }

    public List<Map<String, Object>> getLogs() {
        List<Map<String, Object>> rows = db.queryForList("SELECT msg, ts FROM game_logs ORDER BY ts");
        List<Map<String, Object>> logs = new ArrayList<>();

        for (Map<String, Object> row : rows) {
            Map<String, Object> log = new HashMap<>();
            log.put("msg", row.get("MSG"));
            log.put("ts", row.get("TS"));
            logs.add(log);
        }

        return logs;
    }
}
