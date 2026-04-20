package com.minesweeper.game.model.response;

public record GameResponse(
        String gameId,
        String status,
        String[][] board
) {
}
