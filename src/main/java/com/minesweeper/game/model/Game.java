package com.minesweeper.game.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import com.minesweeper.game.common.enums.GameStatus;

import java.util.UUID;

@Data
@NoArgsConstructor
public class Game {

    private String gameId;
    private int rows;
    private int cols;
    private int mineCount;
    private GameStatus status;
    private Cell[][] board;

    // Constructor to create a new game
    public Game(int rows, int cols, int mineCount) {
        this.gameId = UUID.randomUUID().toString();
        this.rows = rows;
        this.cols = cols;
        this.mineCount = mineCount;
        this.status = GameStatus.IN_PROGRESS;
        this.board = new Cell[rows][cols];

        initializeBoard();
    }

    private void initializeBoard() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                board[i][j] = new Cell();
            }
        }
    }
}
