package com.minesweeper.game.service.impl;

import com.minesweeper.game.model.request.FlagCellRequest;
import com.minesweeper.game.model.request.GameRequest;
import com.minesweeper.game.model.response.GameResponse;
import com.minesweeper.game.model.request.RevealCellRequest;
import com.minesweeper.game.model.Cell;
import com.minesweeper.game.model.Game;
import com.minesweeper.game.common.enums.GameStatus;
import com.minesweeper.game.service.MinesweeperService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MinesweeperServiceImpl implements MinesweeperService {

    private final Map<String, Game> games = new ConcurrentHashMap<>();
    private final Random random = new Random();

    @Override
    public GameResponse createGame(GameRequest request) {
        validateCreateGameRequest(request);

        Game game = new Game(request.rows(), request.cols(), request.mines());

        placeMines(game);
        calculateAdjacentMineCounts(game);

        games.put(game.getGameId(), game);

        return buildGameResponse(game);
    }

    @Override
    public GameResponse revealCell(String gameId, RevealCellRequest request) {
        Game game = games.get(gameId);

        if (game == null) {
            throw new IllegalArgumentException("Game not found");
        }

        if (game.getStatus() != GameStatus.IN_PROGRESS) {
            throw new IllegalArgumentException("Game is already finished");
        }

        if (!isValid(game, request.row(), request.col())) {
            throw new IllegalArgumentException("Invalid cell coordinates");
        }

        Cell cell = game.getBoard()[request.row()][request.col()];

        if (cell.isRevealed() || cell.isFlagged()) {
            return buildGameResponse(game);
        }

        if (cell.isMine()) {
            cell.setRevealed(true);
            game.setStatus(GameStatus.LOST);
            revealAllMines(game);
            return buildGameResponse(game);
        }

        if (cell.getAdjacentMineCount() > 0) {
            cell.setRevealed(true);
        } else {
            revealBlankArea(game, request.row(), request.col());
        }

        checkWin(game);

        return buildGameResponse(game);
    }

    @Override
    public GameResponse toggleFlag(String gameId, FlagCellRequest request) {
        Game game = games.get(gameId);

        if (game == null) {
            throw new IllegalArgumentException("Game not found");
        }

        if (game.getStatus() != GameStatus.IN_PROGRESS) {
            return buildGameResponse(game);
        }

        if (!isValid(game, request.row(), request.col())) {
            throw new IllegalArgumentException("Invalid cell coordinates");
        }

        Cell cell = game.getBoard()[request.row()][request.col()];

        if (cell.isRevealed()) {
            return buildGameResponse(game);
        }

        cell.setFlagged(!cell.isFlagged());

        return buildGameResponse(game);
    }

    @Override
    public GameResponse getGame(String gameId) {
        Game game = games.get(gameId);

        if (game == null) {
            throw new IllegalArgumentException("Game not found");
        }

        return buildGameResponse(game);
    }

    @Override
    public void saveGame(Game game) {
        games.put(game.getGameId(), game);
    }

    private void validateCreateGameRequest(GameRequest request) {
        if (request.rows() <= 0 || request.cols() <= 0) {
            throw new IllegalArgumentException("Rows and cols must be greater than 0");
        }

        int totalCells = request.rows() * request.cols();
        if (request.mines() <= 0 || request.mines() >= totalCells) {
            throw new IllegalArgumentException("Invalid mine count");
        }
    }

    private void placeMines(Game game) {
        int placed = 0;
        Cell[][] board = game.getBoard();

        while (placed < game.getMineCount()) {
            int rowInt = random.nextInt(game.getRows());
            int colInt = random.nextInt(game.getCols());

            if (!board[rowInt][colInt].isMine()) {
                board[rowInt][colInt].setMine(true);
                placed++;
            }
        }
    }

    private void calculateAdjacentMineCounts(Game game) {
        Cell[][] board = game.getBoard();

        for (int rowInt = 0; rowInt < game.getRows(); rowInt++) {
            for (int colInt = 0; colInt < game.getCols(); colInt++) {
                if (board[rowInt][colInt].isMine()) {
                    continue;
                }

                int count = countAdjacentMines(game, rowInt, colInt);
                board[rowInt][colInt].setAdjacentMineCount(count);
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

                if (isValid(game, rowInt, colInt) && board[rowInt][colInt].isMine()) {
                    count++;
                }
            }
        }

        return count;
    }

    private boolean isValid(Game game, int rowInt, int colInt) {
        return rowInt >= 0 && rowInt < game.getRows() && colInt >= 0 && colInt < game.getCols();
    }

    private void revealBlankArea(Game game, int row, int col) {
        if (!isValid(game, row, col)) {
            return;
        }

        Cell cell = game.getBoard()[row][col];

        if (cell.isRevealed() || cell.isFlagged() || cell.isMine()) {
            return;
        }

        cell.setRevealed(true);

        if (cell.getAdjacentMineCount() > 0) {
            return;
        }

        for (int rowInt = row - 1; rowInt <= row + 1; rowInt++) {
            for (int colInt = col - 1; colInt <= col + 1; colInt++) {
                if (rowInt == row && colInt == col) {
                    continue;
                }
                revealBlankArea(game, rowInt, colInt);
            }
        }
    }

    private void checkWin(Game game) {
        Cell[][] board = game.getBoard();

        for (int rowInt = 0; rowInt < game.getRows(); rowInt++) {
            for (int colInt = 0; colInt < game.getCols(); colInt++) {
                Cell cell = board[rowInt][colInt];

                if (!cell.isMine() && !cell.isRevealed()) {
                    return;
                }
            }
        }

        game.setStatus(GameStatus.WON);
    }

    private GameResponse buildGameResponse(Game game) {
        String[][] visibleBoard = new String[game.getRows()][game.getCols()];
        Cell[][] board = game.getBoard();

        for (int rowInt = 0; rowInt < game.getRows(); rowInt++) {
            for (int colInt = 0; colInt < game.getCols(); colInt++) {
                visibleBoard[rowInt][colInt] = getVisibleCellValue(board[rowInt][colInt], game);
            }
        }

        return new GameResponse(
                game.getGameId(),
                game.getStatus().name(),
                visibleBoard
        );
    }

    private String getVisibleCellValue(Cell cell, Game game) {

        if (cell.isFlagged()) {
            return "F";
        }

        if (!cell.isRevealed()) {
            return "H";
        }

        if (cell.isMine()) {
            return game.getStatus() == GameStatus.LOST ? "X" : "H";
        }

        if (cell.getAdjacentMineCount() == 0) {
            return "B";
        }

        return String.valueOf(cell.getAdjacentMineCount());
    }
    private void revealAllMines(Game game) {
        Cell[][] board = game.getBoard();

        for (int rowInt = 0; rowInt < game.getRows(); rowInt++) {
            for (int colInt = 0; colInt < game.getCols(); colInt++) {
                if (board[rowInt][colInt].isMine()) {
                    board[rowInt][colInt].setRevealed(true);
                }
            }
        }
    }
}