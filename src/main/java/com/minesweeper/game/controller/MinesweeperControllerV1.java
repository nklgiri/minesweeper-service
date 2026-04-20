package com.minesweeper.game.controller;

import com.minesweeper.game.model.request.FlagCellRequest;
import com.minesweeper.game.model.request.GameRequest;
import com.minesweeper.game.model.Game;
import com.minesweeper.game.model.request.RevealCellRequest;
import com.minesweeper.game.model.response.GameResponse;
import com.minesweeper.game.service.MinesweeperService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/minesweeper")
@RequiredArgsConstructor
public class MinesweeperControllerV1 {

    private final MinesweeperService minesweeperService;

    @PostMapping("/games")
    public ResponseEntity<GameResponse> createGame(@RequestBody GameRequest request) {
        log.info("Create Game");
        GameResponse response = minesweeperService.createGame(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/games/{gameId}/reveal")
    public ResponseEntity<GameResponse> revealCell(@PathVariable String gameId,
                                                   @RequestBody RevealCellRequest request) {
        GameResponse response = minesweeperService.revealCell(gameId, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/games/{gameId}/flag")
    public ResponseEntity<GameResponse> toggleFlag(@PathVariable String gameId,
                                                   @RequestBody FlagCellRequest request) {
        GameResponse response = minesweeperService.toggleFlag(gameId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/games/{gameId}")
    public ResponseEntity<GameResponse> getGame(@PathVariable String gameId) {
        GameResponse response = minesweeperService.getGame(gameId);
        return ResponseEntity.ok(response);
    }
}