package com.minesweeper.game.controller;

import com.minesweeper.game.exception.GlobalExceptionHandler;
import com.minesweeper.game.service.MinesweeperService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MinesweeperControllerV1.class)
@Import(GlobalExceptionHandler.class)
class MinesweeperControllerExceptionTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MinesweeperService minesweeperService;

    @Test
    void createGame_shouldReturnBadRequest_whenServiceThrowsIllegalArgumentException() throws Exception {
        when(minesweeperService.createGame(any()))
                .thenThrow(new IllegalArgumentException("Invalid mine count"));

        mockMvc.perform(post("/api/minesweeper/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "rows": 2,
                                  "cols": 2,
                                  "mines": 4
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid mine count"));
    }

    @Test
    void revealCell_shouldReturnBadRequest_whenGameNotFound() throws Exception {
        when(minesweeperService.revealCell(eq("missing-game"), any()))
                .thenThrow(new IllegalArgumentException("Game not found"));

        mockMvc.perform(post("/api/minesweeper/games/missing-game/reveal")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "row": 1,
                                  "col": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Game not found"));
    }

    @Test
    void toggleFlag_shouldReturnBadRequest_whenCoordinatesInvalid() throws Exception {
        when(minesweeperService.toggleFlag(eq("game-123"), any()))
                .thenThrow(new IllegalArgumentException("Invalid cell coordinates"));

        mockMvc.perform(post("/api/minesweeper/games/game-123/flag")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "row": -1,
                                  "col": 99
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid cell coordinates"));
    }

    @Test
    void createGame_shouldReturnInternalServerError_whenUnexpectedExceptionOccurs() throws Exception {
        when(minesweeperService.createGame(any()))
                .thenThrow(new RuntimeException("Database down"));

        mockMvc.perform(post("/api/minesweeper/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "rows": 5,
                                  "cols": 5,
                                  "mines": 2
                                }
                                """))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("An unexpected error occurred"));
    }
}
