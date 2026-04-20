package com.minesweeper.game.model.request;

public record RevealCellRequest(
        int row,
        int col
) {
}
