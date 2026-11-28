package com.gameflix.game;

import static org.junit.jupiter.api.Assertions.*;

import com.gameflix.exception.game.GameNotFoundException;
import com.gameflix.model.Game;
import com.gameflix.service.GameService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;

import java.util.UUID;

@SpringBootTest
class GameServiceIntegrationTest {

    @Autowired
    private GameService gameService;

    @Test
    void getGames_ReturnsList() {
        var games = gameService.getGames(PageRequest.of(0, 10));
        assertFalse(games.isEmpty());
    }

    @Test
    void getGameById_WhenExists_ReturnsGame() {
        UUID id = UUID.fromString("76a382f6-ac5f-4dac-af17-5b6f6caedb27");

        Game game = gameService.getGameById(id);

        assertNotNull(game);
        assertEquals(id, game.getId());
        assertEquals("Grand Theft Auto 6", game.getTitle());
    }

    @Test
    void getGameById_WhenMissing_ThrowsGameNotFoundException() {
        assertThrows(GameNotFoundException.class, () -> {
            gameService.getGameById(UUID.randomUUID());
        });
    }

    @Test
    void existsById_WhenExists_ReturnsTrue() {
        UUID id = UUID.fromString("76a382f6-ac5f-4dac-af17-5b6f6caedb27");

        boolean exists = gameService.existsById(id);

        assertTrue(exists);
    }

    @Test
    void existsById_WhenMissing_ReturnsFalse() {
        UUID id = UUID.randomUUID();

        boolean exists = gameService.existsById(id);

        assertFalse(exists);
    }
}