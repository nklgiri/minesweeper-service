package com.minesweeper.game.model.request;

import jakarta.validation.constraints.Min;

public record GameRequest(
        @Min(1) int rows,
        @Min(1) int cols,
        @Min(1) int mines
) {
}
