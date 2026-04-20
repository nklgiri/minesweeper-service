package com.minesweeper.game.service.impl;

import com.minesweeper.game.model.request.GameRequest;
import com.minesweeper.game.model.request.FlagCellRequest;
import com.minesweeper.game.model.response.GameResponse;
import com.minesweeper.game.model.request.RevealCellRequest;
import com.minesweeper.game.model.Cell;
import com.minesweeper.game.model.Game;
import com.minesweeper.game.common.enums.GameStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MinesweeperServiceImplTest {

    private MinesweeperServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new MinesweeperServiceImpl();
    }

    @Test
    void createGame_shouldCreateHiddenBoard() {
        GameRequest request = new GameRequest(5, 5, 5);

        GameResponse response = service.createGame(request);

        assertNotNull(response);
        assertNotNull(response.gameId());
        assertEquals("IN_PROGRESS", response.status());
        assertEquals(5, response.board().length);
        assertEquals(5, response.board()[0].length);

        for (String[] row : response.board()) {
            for (String cell : row) {
                assertEquals("H", cell);
            }
        }
    }

    @Test
    void createGame_shouldThrowExceptionForInvalidMineCount() {
        GameRequest request = new GameRequest(2, 2, 4);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.createGame(request)
        );

        assertEquals("Invalid mine count", ex.getMessage());
    }

    @Test
    void revealCell_shouldRevealNumberedCell() {
        Game game = createControlledGame();
        game.getBoard()[1][1].setMine(true);
        setCounts(game);
        service.saveGame(game);

        GameResponse response = service.revealCell(
                game.getGameId(),
                new RevealCellRequest(0, 0)
        );

        assertEquals("IN_PROGRESS", response.status());
        assertEquals("1", response.board()[0][0]);
        assertEquals("H", response.board()[0][1]);
        assertEquals("H", response.board()[1][1]);
    }

    @Test
    void revealCell_shouldLoseWhenMineClicked() {
        Game game = createControlledGame();
        game.getBoard()[1][1].setMine(true);
        setCounts(game);
        service.saveGame(game);

        GameResponse response = service.revealCell(
                game.getGameId(),
                new RevealCellRequest(1, 1)
        );

        assertEquals("LOST", response.status());
        assertEquals("X", response.board()[1][1]);
    }

    @Test
    void revealCell_shouldExpandBlankArea() {
        Game game = createControlledGame();
        game.getBoard()[0][0].setMine(true);
        setCounts(game);
        service.saveGame(game);

        GameResponse response = service.revealCell(
                game.getGameId(),
                new RevealCellRequest(3, 3)
        );

        assertEquals("WON", response.status());
        assertEquals("B", response.board()[3][3]);
        assertEquals("1", response.board()[0][1]);
        assertEquals("1", response.board()[1][0]);
        assertEquals("H", response.board()[0][0]); // mine remains hidden while in progress
    }

    @Test
    void toggleFlag_shouldMarkAndUnmarkHiddenCell() {
        Game game = createControlledGame();
        setCounts(game);
        service.saveGame(game);

        GameResponse flagged = service.toggleFlag(
                game.getGameId(),
                new FlagCellRequest(2, 2)
        );

        assertEquals("F", flagged.board()[2][2]);

        GameResponse unflagged = service.toggleFlag(
                game.getGameId(),
                new FlagCellRequest(2, 2)
        );

        assertEquals("H", unflagged.board()[2][2]);
    }

    @Test
    void revealCell_shouldDoNothingForFlaggedCell() {
        Game game = createControlledGame();
        game.getBoard()[2][2].setFlagged(true);
        setCounts(game);
        service.saveGame(game);

        GameResponse response = service.revealCell(
                game.getGameId(),
                new RevealCellRequest(2, 2)
        );

        assertEquals("F", response.board()[2][2]);
        assertEquals("IN_PROGRESS", response.status());
    }

    @Test
    void revealCell_shouldNotProceedWhenGameAlreadyLost() {
        Game game = createControlledGame();
        game.setStatus(GameStatus.LOST);
        setCounts(game);
        service.saveGame(game);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.revealCell(
                        game.getGameId(),
                        new RevealCellRequest(0, 0)
                )
        );

        assertEquals("Game is already finished", exception.getMessage());
    }

    private Game createControlledGame() {
        return new Game(4, 4, 1);
    }

    private void setCounts(Game game) {
        Cell[][] board = game.getBoard();

        for (int rowInt = 0; rowInt < game.getRows(); rowInt++) {
            for (int colInt = 0; colInt < game.getCols(); colInt++) {
                if (board[rowInt][colInt].isMine()) {
                    continue;
                }
                board[rowInt][colInt].setAdjacentMineCount(countAdjacentMines(game, rowInt, colInt));
            }
        }
    }

    private int countAdjacentMines(Game game, int row, int col) {
        int count = 0;
        Cell[][] board = game.getBoard();

        for (int rowInt = row - 1; rowInt <= row + 1; rowInt++) {
            for (int colInt = col - 1; colInt <= col + 1; colInt++) {
                if (rowInt == row && colInt == col) {
                    continue;
                }
                if (rowInt >= 0 && rowInt < game.getRows() && colInt >= 0 && colInt < game.getCols() && board[rowInt][colInt].isMine()) {
                    count++;
                }
            }
        }
        return count;
    }
}
