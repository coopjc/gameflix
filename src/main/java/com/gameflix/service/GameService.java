package com.gameflix.service;


import com.gameflix.exception.game.GameNotFoundException;
import com.gameflix.model.Game;
import com.gameflix.repository.GameRepository;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;


@Service
public class GameService {

    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }


    public Page<Game> getGames(Pageable pageable) {
        return gameRepository.findAll(pageable);
    }

    public Game getGameById(UUID id) {
        Optional<Game> game = gameRepository.findById(id);

        if(game.isEmpty()) {
            throw new GameNotFoundException("Game not found");
        }

        return game.get();
    }

    public boolean existsById(UUID id) {
        return gameRepository.existsById(id);
    }
}