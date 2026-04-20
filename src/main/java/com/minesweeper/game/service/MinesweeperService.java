package com.minesweeper.game.service;

import com.minesweeper.game.model.request.FlagCellRequest;
import com.minesweeper.game.model.request.GameRequest;
import com.minesweeper.game.model.Game;
import com.minesweeper.game.model.request.RevealCellRequest;
import com.minesweeper.game.model.response.GameResponse;

public interface MinesweeperService {

    GameResponse createGame(GameRequest request);
    GameResponse revealCell(String gameId, RevealCellRequest request);
    GameResponse toggleFlag(String gameId, FlagCellRequest request);
    GameResponse getGame(String gameId);
    void saveGame(Game game);
}
