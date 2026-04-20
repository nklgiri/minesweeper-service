package com.minesweeper.game.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cell {

    private boolean isMine;
    private boolean isRevealed;
    private boolean isFlagged;
    private int adjacentMineCount;
}
