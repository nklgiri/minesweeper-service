package com.minesweeper.game.controller;

import com.minesweeper.game.model.response.GameResponse;
import com.minesweeper.game.service.MinesweeperService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@WebMvcTest(MinesweeperControllerV1.class)
class MinesweeperControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MinesweeperService minesweeperService;

    @Test
    void createGame_shouldReturnCreatedBoard() throws Exception {
        String[][] board = {
                {"H", "H"},
                {"H", "H"}
        };

        GameResponse response = new GameResponse("game-123", "IN_PROGRESS", board);

        when(minesweeperService.createGame(any())).thenReturn(response);

        mockMvc.perform(post("/api/minesweeper/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "rows": 2,
                                  "cols": 2,
                                  "mines": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameId").value("game-123"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.board[0][0]").value("H"))
                .andExpect(jsonPath("$.board[1][1]").value("H"));
    }

    @Test
    void revealCell_shouldReturnUpdatedBoard() throws Exception {
        String[][] board = {
                {"H", "1"},
                {"H", "H"}
        };

        GameResponse response = new GameResponse("game-123", "IN_PROGRESS", board);

        when(minesweeperService.revealCell(eq("game-123"), any())).thenReturn(response);

        mockMvc.perform(post("/api/minesweeper/games/game-123/reveal")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "row": 0,
                                  "col": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameId").value("game-123"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.board[0][1]").value("1"));
    }

    @Test
    void toggleFlag_shouldReturnFlaggedBoard() throws Exception {
        String[][] board = {
                {"F", "H"},
                {"H", "H"}
        };

        GameResponse response = new GameResponse("game-123", "IN_PROGRESS", board);

        when(minesweeperService.toggleFlag(eq("game-123"), any())).thenReturn(response);

        mockMvc.perform(post("/api/minesweeper/games/game-123/flag")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "row": 0,
                                  "col": 0
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameId").value("game-123"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.board[0][0]").value("F"));
    }
    @Test
    void getGame_shouldReturnCurrentBoard() throws Exception {
        String[][] board = {
                {"H", "H"},
                {"B", "1"}
        };

        GameResponse response = new GameResponse("game-123", "IN_PROGRESS", board);

        when(minesweeperService.getGame("game-123")).thenReturn(response);

        mockMvc.perform(get("/api/minesweeper/games/game-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameId").value("game-123"))
                .andExpect(jsonPath("$.board[1][0]").value("B"))
                .andExpect(jsonPath("$.board[1][1]").value("1"));
    }
}