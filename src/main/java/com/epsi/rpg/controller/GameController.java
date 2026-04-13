package com.epsi.rpg.controller;

import com.epsi.rpg.service.CombatService;
import com.epsi.rpg.service.GameInitializationService;
import com.epsi.rpg.service.GameLogService;
import com.epsi.rpg.service.PlayerService;
import com.epsi.rpg.service.StateService;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class GameController {

    private final GameInitializationService initializationService;
    private final PlayerService playerService;
    private final StateService stateService;
    private final CombatService combatService;
    private final GameLogService logService;

    public GameController(
            GameInitializationService initializationService,
            PlayerService playerService,
            StateService stateService,
            CombatService combatService,
            GameLogService logService) {
        this.initializationService = initializationService;
        this.playerService = playerService;
        this.stateService = stateService;
        this.combatService = combatService;
        this.logService = logService;
    }

    @GetMapping("/hero/{id}")
    public Map<String, Object> getHero(@PathVariable String id) {
        initializationService.ensureReady();
        initializationService.ensurePlayerExists(id);
        return stateService.getState(id);
    }

    @GetMapping("/players")
    public List<Map<String, Object>> getAllPlayers() {
        initializationService.ensureReady();
        return playerService.getAllPlayers();
    }

    @PostMapping("/hero/setup")
    public Map<String, Object> setupHero(@RequestBody Map<String, String> body) {
        initializationService.ensureReady();
        return playerService.setupHero(body);
    }

    @GetMapping("/logs")
    public List<Map<String, Object>> getLogs() {
        initializationService.ensureReady();
        return logService.getLogs();
    }

    @PostMapping("/battle/attack")
    public Map<String, Object> attack(@RequestBody Map<String, String> body) {
        initializationService.ensureReady();
        return combatService.attack(body);
    }

    @PostMapping("/battle/auto-tick")
    public Map<String, Object> autoTick(@RequestBody Map<String, String> body) {
        initializationService.ensureReady();
        return combatService.autoTick(body);
    }

    @PostMapping("/hero/heal")
    public Map<String, Object> heal(@RequestBody Map<String, String> body) {
        initializationService.ensureReady();
        return playerService.heal(body);
    }

    @PostMapping("/hero/upgrade-auto")
    public ResponseEntity<?> upgradeAuto(@RequestBody Map<String, String> body) {
        initializationService.ensureReady();
        return playerService.upgradeAuto(body);
    }

    @PostMapping("/hero/use-item")
    public Map<String, Object> useItem(@RequestBody Map<String, Object> body) {
        initializationService.ensureReady();
        return playerService.useItem(body);
    }

    @PostMapping("/hero/reset")
    public void reset() {
        initializationService.reset();
    }
}
